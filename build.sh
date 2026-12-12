#!/usr/bin/env bash
# 鸿蒙版富士打印 —— 未签名 HAP 构建脚本
#
# 每次默认构建两份未签名 HAP（功能逻辑完全一致，仅调试能力不同）：
#   - debug 包：保留全部 DebugLog 调试日志，设置页含「调试日志」开关/导出入口；
#   - release 包：编译期剥离所有日志调用与调试 UI，DebugLog 替换为空实现，零开销、包更小。
#
# 产物自动带版本号与构建时间戳，避免文件名相同分不清新旧。
# 也可用 BUILD_MODE/BUILD_VARIANT 单独打某一种：
#   BUILD_VARIANT=debug  bash build.sh   # 只打调试包
#   BUILD_VARIANT=release bash build.sh  # 只打正式包
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
# 输出目录可用 DIST_DIR 环境变量覆盖，默认放在项目内 dist/，便于移植
DIST_DIR="${DIST_DIR:-$PROJECT_DIR/dist}"

# 从 app.json5 读取 versionName（兼容空格/引号差异）
VERSION="$(grep -oE '"versionName"[[:space:]]*:[[:space:]]*"[^"]+"' "$PROJECT_DIR/AppScope/app.json5" | head -1 | sed -E 's/.*"versionName"[[:space:]]*:[[:space:]]*"([^"]+)".*/\1/')"
VERSION="${VERSION:-unknown}"

# 构建时间戳（秒级，保证唯一）
STAMP="$(date +%Y%m%d-%H%M%S)"

# 构建模式只允许 build-profile.json5 中已声明的 debug / release，杜绝拼错模式名
BUILD_MODE="${BUILD_MODE:-debug}"
case "$BUILD_MODE" in
  debug|release) ;;
  *) echo "!! BUILD_MODE 仅支持 debug|release，当前为: ${BUILD_MODE}" >&2; exit 1 ;;
esac

# 构建变体：both(默认，两份都打) / debug / release
BUILD_VARIANT="${BUILD_VARIANT:-both}"
case "$BUILD_VARIANT" in
  both|debug|release) ;;
  *) echo "!! BUILD_VARIANT 仅支持 both|debug|release，当前为: ${BUILD_VARIANT}" >&2; exit 1 ;;
esac

echo "==> 版本: ${VERSION}  时间戳: ${STAMP}  构建模式: ${BUILD_MODE}  变体: ${BUILD_VARIANT}"

# 工具链从环境变量读取，不再硬编码构建机私有路径。
if [ -n "${DEVECO_SDK_HOME:-}" ]; then
  SDK_HOME="$DEVECO_SDK_HOME"
elif [ -n "${TOOLCHAIN:-}" ]; then
  if [ -d "$TOOLCHAIN/sdk" ]; then
    SDK_HOME="$TOOLCHAIN/sdk"
  else
    SDK_HOME="$TOOLCHAIN"
  fi
else
  echo "!! 未设置 DEVECO_SDK_HOME。" >&2
  echo "   请先安装 DevEco Studio 命令行工具，然后示例：" >&2
  echo "     export DEVECO_SDK_HOME=/path/to/command-line-tools/sdk" >&2
  echo "     export JAVA_HOME=/path/to/jdk21" >&2
  exit 1
fi

if [ -z "${JAVA_HOME:-}" ]; then
  for candidate in /opt/jdk21 /usr/lib/jvm/java-21-openjdk /usr/lib/jvm/java-21-openjdk-amd64; do
    if [ -x "$candidate/bin/java" ]; then
      export JAVA_HOME="$candidate"
      break
    fi
  done
fi

export DEVECO_SDK_HOME="$SDK_HOME"
TOOL_ROOT="$(dirname "$SDK_HOME")"
export PATH="${JAVA_HOME:+$JAVA_HOME/bin:}$SDK_HOME/tool/node/bin:$SDK_HOME/bin:$SDK_HOME/hvigor/bin:$SDK_HOME/ohpm/bin:$TOOL_ROOT/hvigor/bin:$TOOL_ROOT/ohpm/bin:$PATH"

echo "==> SDK: $SDK_HOME  JAVA_HOME: ${JAVA_HOME:-<系统默认>}"

cd "$PROJECT_DIR"
SRC="$PROJECT_DIR/entry/build/default/outputs/default/entry-default-unsigned.hap"
mkdir -p "$DIST_DIR"

# 打一次 HAP；产物由调用方立即拷走（下一次构建会覆盖同一路径）
build_once() {
  local mode="$1"
  rm -f "$SRC"
  hvigorw assembleHap --mode module -p product=default -p module=entry@default -p buildMode="${mode}" --no-daemon
  if [ ! -f "$SRC" ]; then
    echo "!! 未找到编译产物: $SRC" >&2
    return 1
  fi
}

# ---- 调试包：源码原样（带全部日志），注入「默认开启日志」 ----
build_debug() {
  echo "==> [1/2] 构建 debug 调试包（保留日志，默认开启）"
  local ets="$PROJECT_DIR/entry/src/main/ets"
  local settings="$ets/utils/SettingsStore.ets"
  local backup
  backup="$(mktemp -d)"
  cp -a "$ets/." "$backup/"
  # 无论构建成功失败都要还原源码，保证仓库永远是「默认关闭」的干净态
  trap 'rm -rf "$ets"; mkdir -p "$ets"; cp -a "$backup/." "$ets/"; rm -rf "$backup"' RETURN
  # 调试包：全新安装默认开启日志（用户仍可在设置页手动关闭）。
  # 正式包由 strip_debug.py 整体剥离日志与调试 UI，无需注入。
  python3 - "$settings" <<'PY'
import sys
p = sys.argv[1]
s = open(p, encoding='utf-8').read()
old = "{ key: 'debugEnabled', def: false }"
new = "{ key: 'debugEnabled', def: true }"
if old not in s:
    raise SystemExit('!! 未找到 debugEnabled 默认值定义，注入失败')
open(p, 'w', encoding='utf-8').write(s.replace(old, new, 1))
print('[inject_debug] 调试包默认开启日志')
PY
  build_once debug
  local out="$DIST_DIR/fuji-print-v${VERSION}-debug-build${STAMP}-unsigned.hap"
  cp "$SRC" "$out"
  echo "==> 调试包: $out ($(du -h "$out" | cut -f1))"
  sha256sum "$out"
  ln -sfn "$(basename "$out")" "$DIST_DIR/fuji-print-debug-latest.hap"
}

# ---- 正式包：临时裁剪源码（剥离日志）→ 构建 → 还原 ----
build_release() {
  echo "==> [2/2] 构建 release 正式包（编译期剥离日志）"
  local ets="$PROJECT_DIR/entry/src/main/ets"
  local backup
  backup="$(mktemp -d)"
  cp -a "$ets/." "$backup/"
  # 无论构建成功失败都要还原源码
  trap 'rm -rf "$ets"; mkdir -p "$ets"; cp -a "$backup/." "$ets/"; rm -rf "$backup"' RETURN
  python3 "$PROJECT_DIR/tools/strip_debug.py" "$ets"
  build_once release
  local out="$DIST_DIR/fuji-print-v${VERSION}-release-build${STAMP}-unsigned.hap"
  cp "$SRC" "$out"
  echo "==> 正式包: $out ($(du -h "$out" | cut -f1))"
  sha256sum "$out"
  ln -sfn "$(basename "$out")" "$DIST_DIR/fuji-print-release-latest.hap"
}

case "$BUILD_VARIANT" in
  debug)   build_debug ;;
  release) build_release ;;
  both)    build_debug; build_release ;;
esac

# 通用 latest 软链：默认指向正式包（若只打了 debug 则指向 debug）
if [ -f "$DIST_DIR/fuji-print-v${VERSION}-release-build${STAMP}-unsigned.hap" ]; then
  ln -sfn "fuji-print-v${VERSION}-release-build${STAMP}-unsigned.hap" "$DIST_DIR/fuji-print-latest.hap"
else
  ln -sfn "fuji-print-v${VERSION}-debug-build${STAMP}-unsigned.hap" "$DIST_DIR/fuji-print-latest.hap"
fi

echo "==> 完成。产物目录: $DIST_DIR"

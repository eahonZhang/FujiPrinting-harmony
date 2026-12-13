#!/usr/bin/env bash
# 鸿蒙版富士打印 —— 未签名 HAP 构建脚本
#
# 每次默认构建两份未签名 HAP（功能逻辑完全一致，仅调试能力不同）：
#   - debug 包：保留全部 DebugLog 调试日志，设置页含「调试日志」开关/导出入口，默认开启；
#   - release 包：编译期剥离所有日志调用与调试 UI，DebugLog 替换为空实现，零开销、包更小。
#
# 【双版本独立叠加】两套版本各自计数，互不干扰：
#   - 调试包版本存 tools/version-debug.txt   （0.0.xx），versionCode = 10000000 + patch
#   - 正式包版本存 tools/version-release.txt （1.0.xx），versionCode = 20000000 + patch
#   版本文件里存的是「本次要构建的版本」，构建成功后自动 patch+1 写回，作为下次版本。
#   构建时临时把版本注入 AppScope/app.json5，构建后还原；版本文件的 +1 持久保留。
#
# 产物自动带版本号与构建时间戳，避免文件名相同分不清新旧。
# 也可用 BUILD_VARIANT 单独打某一种：
#   BUILD_VARIANT=debug  bash build.sh   # 只打调试包
#   BUILD_VARIANT=release bash build.sh  # 只打正式包
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
# 输出目录可用 DIST_DIR 环境变量覆盖，默认放在项目内 dist/，便于移植
DIST_DIR="${DIST_DIR:-$PROJECT_DIR/dist}"

APP_JSON="$PROJECT_DIR/AppScope/app.json5"
VER_DEBUG_FILE="$PROJECT_DIR/tools/version-debug.txt"
VER_RELEASE_FILE="$PROJECT_DIR/tools/version-release.txt"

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

# ---- 版本管理辅助函数 ----
version_file_for() {
  if [ "$1" = debug ]; then echo "$VER_DEBUG_FILE"; else echo "$VER_RELEASE_FILE"; fi
}

# 读取某变体「本次要构建」的版本号
read_version() {
  local f; f="$(version_file_for "$1")"
  if [ ! -f "$f" ]; then echo "!! 缺版本文件: $f" >&2; return 1; fi
  local v; v="$(tr -d ' \t\r\n' < "$f")"
  if [ -z "$v" ]; then echo "!! 版本文件为空: $f" >&2; return 1; fi
  echo "$v"
}

# 由 versionName 算 versionCode：debug=10000000+patch，release=20000000+patch
version_code() {
  python3 - "$1" "$2" <<'PY'
import sys
variant, ver = sys.argv[1], sys.argv[2]
patch = int(ver.rsplit('.', 1)[-1])
base = 10000000 if variant == 'debug' else 20000000
print(base + patch)
PY
}

# 构建成功后把对应版本文件的 patch+1（持久保留，不受源码还原影响）
bump_version() {
  local f; f="$(version_file_for "$1")"
  python3 - "$f" <<'PY'
import sys
p = sys.argv[1]
ver = open(p, encoding='utf-8').read().strip()
head, _, patch = ver.rpartition('.')
open(p, 'w', encoding='utf-8').write(f'{head}.{int(patch) + 1}')
PY
}

# 把本次版本临时注入 app.json5（调用方负责还原）
inject_app_version() {
  python3 - "$APP_JSON" "$1" "$2" <<'PY'
import sys, re
p, ver, code = sys.argv[1], sys.argv[2], sys.argv[3]
s = open(p, encoding='utf-8').read()
s = re.sub(r'("versionCode"\s*:\s*)\d+', r'\g<1>' + code, s, count=1)
s = re.sub(r'("versionName"\s*:\s*")[^"]+(")', r'\g<1>' + ver + r'\g<2>', s, count=1)
open(p, 'w', encoding='utf-8').write(s)
PY
}

DBG_VER_SHOWN="$(read_version debug)"
REL_VER_SHOWN="$(read_version release)"
echo "==> 时间戳: ${STAMP}  构建模式: ${BUILD_MODE}  变体: ${BUILD_VARIANT}"
echo "==> 本次版本: debug=${DBG_VER_SHOWN} / release=${REL_VER_SHOWN}（构建后各自 +1 写回版本文件）"

# ---- 单测门禁：每次构建/修复前必须通过全部单测，失败即不出包 ----
# 含协议层真实源码函数 + 真机日志报文单测（test/protocol_test.js），
# 防止"文本 grep 测不出协议语义 bug"（如 SEND_DATA ACK 超时语义漏检）。
echo "==> [单测门禁] 运行 node test/run_all.js"
if ! node "$PROJECT_DIR/test/run_all.js"; then
  echo "!! 单测未通过，中止构建（修复后请重跑单测）" >&2
  exit 1
fi
echo "==> [单测门禁] 全部通过"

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

# ---- 调试包：源码原样（带全部日志），注入「默认开启日志」+ 本次 debug 版本 ----
build_debug() {
  local ver code
  ver="$(read_version debug)"
  code="$(version_code debug "$ver")"
  echo "==> [debug] 调试包 版本=${ver} versionCode=${code}"
  local ets="$PROJECT_DIR/entry/src/main/ets"
  local settings="$ets/utils/SettingsStore.ets"
  local backup
  backup="$(mktemp -d)"
  cp -a "$ets/." "$backup/ets/"
  cp "$APP_JSON" "$backup/app.json5"
  # 无论构建成功失败都还原源码与 app.json5；版本文件的 +1 不受影响
  trap 'rm -rf "$ets"; mkdir -p "$ets"; cp -a "$backup/ets/." "$ets/"; cp "$backup/app.json5" "$APP_JSON"; rm -rf "$backup"' RETURN
  # 注入版本
  inject_app_version "$ver" "$code"
  # 调试包：全新安装默认开启日志（用户仍可在设置页手动关闭）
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
  local out="$DIST_DIR/fuji-print-v${ver}-debug-build${STAMP}-unsigned.hap"
  cp "$SRC" "$out"
  echo "==> 调试包: $out ($(du -h "$out" | cut -f1))"
  sha256sum "$out"
  ln -sfn "$(basename "$out")" "$DIST_DIR/fuji-print-debug-latest.hap"
  # 构建成功后版本 +1（持久保留）
  bump_version debug
  echo "==> debug 版本文件已递增为 $(read_version debug)"
}

# ---- 正式包：临时裁剪源码（剥离日志）+ 注入本次 release 版本 → 构建 → 还原 ----
build_release() {
  local ver code
  ver="$(read_version release)"
  code="$(version_code release "$ver")"
  echo "==> [release] 正式包 版本=${ver} versionCode=${code}"
  local ets="$PROJECT_DIR/entry/src/main/ets"
  local backup
  backup="$(mktemp -d)"
  cp -a "$ets/." "$backup/ets/"
  cp "$APP_JSON" "$backup/app.json5"
  trap 'rm -rf "$ets"; mkdir -p "$ets"; cp -a "$backup/ets/." "$ets/"; cp "$backup/app.json5" "$APP_JSON"; rm -rf "$backup"' RETURN
  python3 "$PROJECT_DIR/tools/strip_debug.py" "$ets"
  inject_app_version "$ver" "$code"
  build_once release
  local out="$DIST_DIR/fuji-print-v${ver}-release-build${STAMP}-unsigned.hap"
  cp "$SRC" "$out"
  echo "==> 正式包: $out ($(du -h "$out" | cut -f1))"
  sha256sum "$out"
  ln -sfn "$(basename "$out")" "$DIST_DIR/fuji-print-release-latest.hap"
  bump_version release
  echo "==> release 版本文件已递增为 $(read_version release)"
}

case "$BUILD_VARIANT" in
  debug)   build_debug ;;
  release) build_release ;;
  both)    build_debug; build_release ;;
esac

# 通用 latest 软链：默认指向正式包（若本次只打了 debug 则指向 debug）
if [ -n "${REL_VER_SHOWN:-}" ] && [ -f "$DIST_DIR/fuji-print-v${REL_VER_SHOWN}-release-build${STAMP}-unsigned.hap" ]; then
  ln -sfn "fuji-print-v${REL_VER_SHOWN}-release-build${STAMP}-unsigned.hap" "$DIST_DIR/fuji-print-latest.hap"
else
  ln -sfn "fuji-print-v${DBG_VER_SHOWN}-debug-build${STAMP}-unsigned.hap" "$DIST_DIR/fuji-print-latest.hap"
fi

echo "==> 完成。产物目录: $DIST_DIR"

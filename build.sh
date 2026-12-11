#!/usr/bin/env bash
# 鸿蒙版富士打印 —— 未签名 HAP 构建脚本
# 产物自动带上版本号与构建时间戳，避免每次文件名相同而分不清新旧。
# 构建模式：默认 debug；用 BUILD_MODE=release bash build.sh 打发布包（对应 build-profile.json5 的 release buildModeSet）。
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

echo "==> 版本: ${VERSION}  时间戳: ${STAMP}  模式: ${BUILD_MODE}"

# 工具链从环境变量读取，不再硬编码构建机私有路径。
# DEVECO_SDK_HOME 指向 DevEco Studio 的 sdk 目录（其中包含 hvigor/ohpm 等命令行工具）。
if [ -n "${DEVECO_SDK_HOME:-}" ]; then
  SDK_HOME="$DEVECO_SDK_HOME"
elif [ -n "${TOOLCHAIN:-}" ]; then
  # 兼容旧的 TOOLCHAIN 变量：既可能是 command-line-tools 根目录，也可能是其下的 sdk
  if [ -d "$TOOLCHAIN/sdk" ]; then
    SDK_HOME="$TOOLCHAIN/sdk"
  else
    SDK_HOME="$TOOLCHAIN"
  fi
else
  echo "!! 未设置 DEVECO_SDK_HOME。" >&2
  echo "   请先安装 DevEco Studio 命令行工具，然后示例：" >&2
  echo "     export DEVECO_SDK_HOME=/path/to/command-line-tools/sdk" >&2
  echo "     export JAVA_HOME=/path/to/jdk21   # 若系统 JDK 非 21 才需要" >&2
  echo "   （可选）也可用 TOOLCHAIN 指向 command-line-tools 根目录。" >&2
  exit 1
fi

# JAVA_HOME 尊重环境已有值；仅在未设置且系统存在常见 JDK 21 时兜底
if [ -z "${JAVA_HOME:-}" ]; then
  for candidate in /opt/jdk21 /usr/lib/jvm/java-21-openjdk /usr/lib/jvm/java-21-openjdk-amd64; do
    if [ -x "$candidate/bin/java" ]; then
      export JAVA_HOME="$candidate"
      break
    fi
  done
fi

export DEVECO_SDK_HOME="$SDK_HOME"
# 兼容两种常见布局：sdk 直接含 hvigor/ohpm，或 sdk 上级 command-line-tools 含它们
TOOL_ROOT="$(dirname "$SDK_HOME")"
export PATH="${JAVA_HOME:+$JAVA_HOME/bin:}$SDK_HOME/tool/node/bin:$SDK_HOME/bin:$SDK_HOME/hvigor/bin:$SDK_HOME/ohpm/bin:$TOOL_ROOT/hvigor/bin:$TOOL_ROOT/ohpm/bin:$PATH"

echo "==> SDK: $SDK_HOME  JAVA_HOME: ${JAVA_HOME:-<系统默认>}"

cd "$PROJECT_DIR"
hvigorw assembleHap --mode module -p product=default -p module=entry@default -p buildMode="${BUILD_MODE}" --no-daemon

SRC="$PROJECT_DIR/entry/build/default/outputs/default/entry-default-unsigned.hap"
if [ ! -f "$SRC" ]; then
  echo "!! 未找到编译产物: $SRC" >&2
  exit 1
fi

mkdir -p "$DIST_DIR"
# release 产物名带 -release 标记，便于与 debug 包区分；两者均为未签名 HAP
SUFFIX=""
if [ "$BUILD_MODE" = "release" ]; then
  SUFFIX="-release"
fi
OUT="$DIST_DIR/fuji-print-v${VERSION}${SUFFIX}-build${STAMP}-unsigned.hap"
cp "$SRC" "$OUT"

# 同时维护一个指向最新产物的软链，便于始终取最新版
ln -sfn "$(basename "$OUT")" "$DIST_DIR/fuji-print-latest.hap"

echo "==> 产物: $OUT"
echo "==> 大小: $(du -h "$OUT" | cut -f1)"
echo "==> 最新软链: $DIST_DIR/fuji-print-latest.hap"
sha256sum "$OUT"

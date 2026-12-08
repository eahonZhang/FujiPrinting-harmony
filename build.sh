#!/usr/bin/env bash
# 鸿蒙版富士打印 —— 未签名 HAP 构建脚本
# 产物自动带上版本号与构建时间戳，避免每次文件名相同而分不清新旧。
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
TOOLCHAIN="/root/.codebuddy/artifact/2f8a7d30-9c21-4f0b-1d8e-82062008b000/sdkdl/cmdline-tools/command-line-tools"
DIST_DIR="/workspace/dist"

# 从 app.json5 读取 versionName（兼容空格/引号差异）
VERSION="$(grep -oE '"versionName"[[:space:]]*:[[:space:]]*"[^"]+"' "$PROJECT_DIR/AppScope/app.json5" | head -1 | sed -E 's/.*"versionName"[[:space:]]*:[[:space:]]*"([^"]+)".*/\1/')"
VERSION="${VERSION:-unknown}"

# 构建时间戳（秒级，保证唯一）
STAMP="$(date +%Y%m%d-%H%M%S)"

echo "==> 版本: ${VERSION}  时间戳: ${STAMP}"

export JAVA_HOME=/opt/jdk21
export DEVECO_SDK_HOME="$TOOLCHAIN/sdk"
export PATH="$JAVA_HOME/bin:$TOOLCHAIN/tool/node/bin:$TOOLCHAIN/bin:$TOOLCHAIN/hvigor/bin:$TOOLCHAIN/ohpm/bin:$PATH"

cd "$PROJECT_DIR"
hvigorw assembleHap --mode module -p product=default -p module=entry@default -p buildMode=debug --no-daemon

SRC="$PROJECT_DIR/entry/build/default/outputs/default/entry-default-unsigned.hap"
if [ ! -f "$SRC" ]; then
  echo "!! 未找到编译产物: $SRC" >&2
  exit 1
fi

mkdir -p "$DIST_DIR"
OUT="$DIST_DIR/fuji-print-v${VERSION}-build${STAMP}-unsigned.hap"
cp "$SRC" "$OUT"

# 同时维护一个指向最新产物的软链，便于始终取最新版
ln -sfn "$(basename "$OUT")" "$DIST_DIR/fuji-print-latest.hap"

echo "==> 产物: $OUT"
echo "==> 大小: $(du -h "$OUT" | cut -f1)"
echo "==> 最新软链: $DIST_DIR/fuji-print-latest.hap"
sha256sum "$OUT"

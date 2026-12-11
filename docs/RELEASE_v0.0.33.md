# Release v0.0.33（HarmonyOS NEXT · 未签名发布包）

> 构建时间：2026-12-11　bundleName：`com.harmony.fujiprint`
> versionName `0.0.33` / versionCode `10000033` / compileSdk `26.0.0.105` / targetAPIVersion 26

## 1. 产物

| 项 | 值 |
|---|---|
| 文件 | `dist/fuji-print-v0.0.33-release-build20261211-175226-unsigned.hap` |
| 大小 | 1,164,605 字节（1.2M） |
| SHA-256 | `d0ca1e9317b1c3752d88589a58dc8fd349eb0c988b9021a513b9424fe9eb4b3e` |
| zip 完整性 | `unzip -t`：No errors detected |
| 构建命令 | `BUILD_MODE=release bash build.sh`（`hvigorw assembleHap ... -p buildMode=release`） |
| 签名 | **未签名**（`signingConfigs: []`，工程内无 p12/cer 证书） |

`dist/` 在 `.gitignore` 中，HAP 不入库，通过产物文件交付。

## 2. 这是真实 release 构建，不是改文件名

对比同版本 debug 包 `fuji-print-v0.0.33-build20261211-170923-unsigned.hap`（2,449,944 字节 / SHA-256 `c24ffccc…`）：

| 证据 | debug | release |
|---|---|---|
| `module.json` → `app.buildMode` | `debug` | **`release`** |
| `module.json` → `app.debug` | `true` | **`false`** |
| `ets/modules.abc` | 1,538,040 B | **857,212 B** |
| `ets/sourceMaps.map` | 604,402 B | **不存在** |
| HAP 条目数 / 解压总大小 | 35 / 2,444,786 B | 34 / 1,159,559 B |
| 哈希 | `c24ffccc…` | `d0ca1e93…`（完全不同） |

`hvigor` 日志：`CompileArkTS` 与 `PackageHap` 均重新执行，`BUILD SUCCESSFUL in 9 s 499 ms`。

## 3. 构建脚本改动

`build.sh` 原先写死 `-p buildMode=debug`。本次新增 `BUILD_MODE` 环境变量（仅允许 `debug|release`，拼错即报错），release 产物名追加 `-release` 标记，**默认行为仍是 debug**，不影响既有流程：

```bash
BUILD_MODE=release bash build.sh   # 发布包
bash build.sh                      # 调试包（默认，产物命名不变）
```

## 4. 本版包含内容

- **v0.0.33**：修复 7 个页面全宽卡片 `width('100%') + 左右 margin` 导致右边界被裁，改用 `calc(100% - 32vp)`；内置相册网格列宽 103.5% → 99%。只动宽度，文案/连接门槛/数据源/光感零改动。详见 `SCREEN_FIT_FIX_20261211.md`。
- **v0.0.32**：全站光感 UI 升级（LightStyle 四档强度、AmbientLight 柔光、玻璃卡片、AddDatePage 实时预览与可视化直选）。详见 `LIGHT_UI_REDESIGN_20261211.md`。
- **v0.0.31**：按源码纠偏设置域连接门槛（`toast6` 入口硬拦截）、删除隐藏/臆造入口、文案全量收敛到 `strings.xml`、I2 单数据源。详见 `FULL_SOURCE_COMPLIANCE_AUDIT.md`。

## 5. 验证

| 项 | 结果 |
|---|---|
| `full_flow_test.js` | 266 通过 / 0 失败（含 M1–M5 屏幕适配断言） |
| `click_regression.js` | 98 通过 / 0 失败 |
| `theme_statemachine_test.js` | 78 通过 / 0 失败 |
| `assembleHap`（release） | BUILD SUCCESSFUL |
| HAP 完整性 | `unzip -t` 通过 |

## 6. 如实说明的边界

1. **未签名**：工程 `build-profile.json5` 的 `signingConfigs` 为空，仓库内也没有证书文件，因此产物是 `unsigned.hap`。HarmonyOS 真机安装/分发需用 DevEco Studio 配置自动签名，或提供 `.p12`/`.cer` 等签名材料后再打签名包。此前交付的 debug 包同样是未签名的。
2. **未混淆**：沿用工程既有 `entry/build-profile.json5` 中 release 的 `obfuscation.ruleOptions.enable: false`。release 构建时 hvigor 提示「如需混淆请开启并正确配置规则」，本次不擅自开启，避免缺少白名单规则引发运行时问题。
3. **既有编译告警（非错误）**：`Index.ets:714` `animateTo` 已废弃、`Index.ets:804` `.key()` 提示仅用于测试目录、无签名配置提示。这些在 debug 构建中同样存在，不影响编译与运行。
4. `calc()` / `backdropBlur` 的最终真机观感仍需 HarmonyOS NEXT 设备确认；静态断言与编译只能验证语法与逻辑。

## 7. 发布标记

- 本地与远端 `main` 均为该版本代码；同步后 `origin/main` = `HEAD`。
- Git tag：`v0.0.33`（annotated），指向包含本次 `build.sh` 改动的提交。

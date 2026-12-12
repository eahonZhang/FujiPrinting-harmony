# 富士打印 · 鸿蒙版（学习 / 互操作性研究用途）

一个用 **ArkTS / ArkUI** 编写的 HarmonyOS NEXT 应用工程，高保真复刻了「富士打印」安卓版的三个主要界面，并通过 **参考安卓版实现了 PPR 打印协议**，串通了「选照片 → JPEG 转码 → 发送打印任务」的完整链路。

> **产物命名规则**：`./build.sh` 每次默认构建**两份**未签名 HAP——调试包 `fuji-print-v<0.0.xx>-debug-build<时间戳>-unsigned.hap` 与正式包 `fuji-print-v<1.0.xx>-release-build<时间戳>-unsigned.hap`，版本号取各自版本文件（`tools/version-debug.txt` / `tools/version-release.txt`，构建后自动 +1），加秒级时间戳不会重名。软链 `fuji-print-debug-latest.hap` / `fuji-print-release-latest.hap` 分别指向各自最新包，`fuji-print-latest.hap` 默认指向正式包。详见「二、双包构建」。
>
> 编译环境：HarmonyOS Command Line Tools（SDK API 26 + hvigor 6.26.4 + JDK 21），完整复现步骤见下方「二」。
>
> ✅ 协议报文已参考安卓版实现，并已在**小俏印一代（P462）真机上验证通过**（选片 → 转码 → 打印 → 状态查询全链路）。未签名 HAP 需手动签名后才能装真机；其它机型未在真机实测，见下方「真机测试范围」。
>
> 🧪 **真机测试范围**：作者仅有**小俏印一代（P462）**作为真机测试设备；其余机型（小俏印 2 / 2Pro 等）**未在真机上实测**，相关协议与行为仅依据官方源码参考 / 固件分析实现，不保证在其它机型上一次成功。多处标注 ⚠️ 的条目同理。

## 界面预览

| 我的 | 首页 |
| --- | --- |
| ![我的页](docs/screenshots/02-profile.jpg) | ![首页](docs/screenshots/03-home.jpg) |

## 一、目录结构

```
fuji-print-harmony/
├── AppScope/
│   ├── app.json5                         # 应用包名/版本（当前 0.0.46）
│   └── resources/base/media/app_icon.png # 应用图标
├── build-profile.json5                   # 构建配置（SDK 26，无签名配置 → 未签名 HAP）
├── hvigor/hvigor-config.json5            # hvigor 6.26.4 + modelVersion 6.0.0
├── hvigorfile.ts / oh-package.json5      # 构建脚本与依赖
├── build.sh                              # ★ 一键构建两份未签名 HAP（debug 调试包 + release 正式包，见 BUILD_VARIANT）
├── tools/                                # 构建工具：日志剥离脚本（strip_debug.py + DebugLog.release.ets）+ 双版本计数文件（version-debug.txt / version-release.txt）
├── REVERSE_ENGINEERING.md                # ★ APK 协议参考分析报告
├── docs/PROJECT_CONVENTIONS.md           # ★ 项目约定：排查/修复先查安卓源码再查鸿蒙 SDK
└── entry/src/main/
    ├── module.json5                      # 权限声明（网络/Wi-Fi/蓝牙/位置/相册）
    ├── resources/base/                   # 字符串、颜色、图标
    └── ets/
        ├── entryability/EntryAbility.ets
        ├── pages/                        # 共 31 个页面，主要如下
        │   ├── Index.ets                 # 主入口/页面切换/全局状态/悬浮 Tab/沉浸式布局
        │   ├── ModelSelectPage.ets       # 界面①：机型选择
        │   ├── HomePage.ets              # 界面②：功能主页
        │   ├── ProfilePage.ets           # 界面③：「我的」入口页
        │   ├── ThemePage.ets             # 主题：浅色/深色/跟随系统
        │   ├── AboutPage.ets             # 关于页
        │   ├── SettingsPage.ets          # 打印设置全屏页
        │   ├── GeneralSettingsPage.ets   # 通用设置全屏页
        │   ├── PrintPage.ets             # ★ 一般打印：多选照片→批量打→进度轮询
        │   ├── ComposePage.ets           # ★ 拼图/证件照/模板：网格合成后打印
        │   ├── AlbumPickerPage.ets       # ★ 自建相册：按日期分组网格 + 多选
        │   ├── PhotoEditPage.ets         # ★ 照片编辑：裁剪/旋转/滤镜/调色/水印
        │   ├── PrintAlbumPage.ets        # ★ 打印机内置相册（Albums）浏览
        │   ├── WebDocPage.ets            # ★ 内置帮助/隐私/协议/许可（Web 组件）
        │   ├── ConnectPrinterPage.ets    # 连接/发现设备流程
        │   ├── WifiPage.ets              # ★ Wi-Fi 配网（路由器 SSID/密码下发）
        │   ├── MaintenancePage.ets       # ★ 维护：清洁/卡纸/复位/自动关机/机型能力
        │   └── …（其余为拼图/证件照/模板的编辑与预览子页，如 PuzzleEditPage、PrintPreviewPage、TemplateEditPage、IdLayoutPreviewPage 等）
        ├── components/
        │   ├── AmbientLight.ets          # ★ 环境光晕背景（红/蓝光斑，沉浸式光感来源）
        │   ├── NavBar.ets                # 通用导航栏
        │   ├── BrandLogo.ets
        │   ├── PrinterIllustration.ets
        │   └── PrintModeIcon.ets
        ├── dialogs/NearbyPermissionDialog.ets  # 「发现附近设备」权限弹窗
        └── utils/                        # 共 18 个工具类，主要如下
            ├── SystemBarHelper.ets       # ★ 状态栏/导航栏沉浸式（全屏+透明系统栏+光晕延伸+状态栏高度）
            ├── ImmersiveHelper.ets       # ★ 光感特效（悬浮材质/流光/Toast/动画，四档可调）
            ├── LightStyle.ets            # 光感强度样式计算
            ├── ThemeHelper.ets           # 主题配色（含系统栏图标色）
            ├── ThemeStore.ets            # 主题持久化
            ├── SettingsStore.ets         # 用户偏好统一持久化
            ├── AppVersion.ets            # 版本读取（兜底 0.0.35）
            ├── PermissionHelper.ets      # 动态权限申请
            ├── NotificationHelper.ets    # ★ 打印任务通知（开始/进度/完成/失败）
            ├── ImageUtil.ets             # ★ 相册多选 + JPEG 转码 + 网格排版合成
            ├── ImageEditor.ets           # ★ 纯 ArkTS 图像引擎（旋转/裁剪/滤镜/AI修正/水印）
            └── PrinterDiscovery.ets      # ★ mDNS 发现 + PPR 协议客户端（含状态轮询）
```

## 二、构建未签名 HAP（重点）

工程已去掉 `signingConfigs`，product 不带签名配置，构建出的即**未签名 HAP**。

### 已完成的构建（本次实际执行）

用 **HarmonyOS Command Line Tools**（无需 DevEco Studio IDE）在 Linux 沙箱内真实编译成功：

- 工具链：`ErBWs/ohos-sdk` Release 分片包 `26.0.0.821`（`.aa`/`.ab` 合并 + sha256 校验通过）
- 组成：SDK API 26.0.0.105 + hvigor 6.26.4 + ohpm 26.0.0 + 自带 Node 24
- JDK：Temurin/OpenJDK 21（华为云镜像）
- npm 源：`registry=npmmirror` + `@ohos:registry=repo.harmonyos.com`（pnpm 只在前者，@ohos 包只在后者）

编译产物：`entry/build/default/outputs/default/entry-default-unsigned.hap`，由 `./build.sh` 自动复制为带版本号+时间戳的 HAP 到项目内 `dist/`（可用 `DIST_DIR` 环境变量覆盖输出目录）。HAP 内含 `ets/modules.abc`（ArkTS 字节码）、`module.json`、`resources.index` 等标准结构，`unzip -t` 校验通过。

### 双包构建（v0.0.46 起）

**双版本独立叠加**：两套版本各自计数、互不干扰，版本文件里存的是"本次要构建的版本"，构建成功后自动 `patch + 1` 写回，作为下次版本。

| 变体 | 版本文件 | 版本规则 | versionCode 编码 | 示例 |
| --- | --- | --- | --- | --- |
| debug 调试包 | `tools/version-debug.txt` | `0.0.xx`（当前从 0.0.47 起） | `10000000 + patch` | `0.0.47` → `10000047` |
| release 正式包 | `tools/version-release.txt` | `1.0.xx`（首个正式版 1.0.0） | `20000000 + patch` | `1.0.0` → `20000000` |

> 例：打一次双包后，debug 版本文件从 `0.0.47` 变 `0.0.48`，release 从 `1.0.0` 变 `1.0.1`。构建时临时把版本注入 `AppScope/app.json5`，构建后还原；`versionCode` 两套数量级不同（1 千万 / 2 千万），正式版始终高于调试版，覆盖安装无 versionCode 回退问题。`app.json5` 里保留的 `0.0.46` 只是源码基准值，实际版本以两个版本文件为准。

`./build.sh` 每次默认构建**两份功能完全一致、仅调试能力不同**的未签名 HAP：

| 变体 | 产物名 | 日志 | 默认日志开关 | `modules.abc` |
| --- | --- | --- | --- | --- |
| debug 调试包 | `fuji-print-v<版本>-debug-build<时间戳>-unsigned.hap` | 保留全部 `DebugLog` 调用 + 设置页调试开关/导出入口 | 开启（可在设置里关） | 约 1.5 MB |
| release 正式包 | `fuji-print-v<版本>-release-build<时间戳>-unsigned.hap` | 构建期剥离全部日志调用与调试 UI，`DebugLog` 替换为空实现，零开销 | 无（日志代码不存在） | 约 0.8 MB |

正式包的剥离由 `tools/strip_debug.py` 完成：构建时临时删除所有单行 `DebugLog.log/section` 调用、删除 `#debug-ui-begin … #debug-ui-end` 标记的调试 UI 块、用 `tools/DebugLog.release.ets` 空实现替换 `utils/DebugLog.ets`，构建后自动还原源码。`build.sh` 用 `trap` 保证还原，仓库源码始终保持"默认关闭日志"的干净态。

**使用方式**：

```bash
# 一次打两份（默认）—— debug + release 各一，产物带版本号 + 时间戳
./build.sh

# 只打其中一种（BUILD_VARIANT: both | debug | release）
BUILD_VARIANT=debug   ./build.sh   # 仅调试包
BUILD_VARIANT=release ./build.sh   # 仅正式包

# 覆盖输出目录（默认项目内 dist/）
DIST_DIR=/path/to/out ./build.sh

# 使用 DevEco/Hvigor 原生的 debug/release 构建模式（非双变体，仅单次）
BUILD_MODE=release ./build.sh
```

产物软链：`fuji-print-debug-latest.hap` / `fuji-print-release-latest.hap` 分别指向各自最新包；`fuji-print-latest.hap` 默认指向正式包（若本次只打了 debug 则指向 debug）。

> 注意：两份包 `bundleName` 相同、不能同时安装，换包需先卸载；调试包"默认开启"仅对全新安装生效（若已持久化过 `debugEnabled=false`，升级后仍按旧偏好走，需手动打开）。

> 环境变量：`DEVECO_SDK_HOME`（命令行工具 sdk 路径）与 `JAVA_HOME`（JDK 21）需先配置，完整配置见下方「复现步骤」。

### 复现步骤（命令行，无 DevEco）

```bash
# 1. 下载 HarmonyOS Command Line Tools（分片包，约 2.27GB）
#    从 https://github.com/ErBWs/ohos-sdk/releases/tag/26.0.0.821
#    下载 ohos-sdk-linux-amd64.tar.gz.aa / .ab，合并后 sha256 校验
cat ohos-sdk-linux-amd64.tar.gz.a* > ohos-sdk-linux-amd64.tar.gz
sha256sum -c <(echo "0cbdf7ac5c1be1e42694d448ffaee0c0be0ba9a948197e2bc5b61ca5bdc481f2  ohos-sdk-linux-amd64.tar.gz")
mkdir -p cmdline-tools && tar -xzf ohos-sdk-linux-amd64.tar.gz -C cmdline-tools
TOOL=$(pwd)/cmdline-tools/command-line-tools

# 2. 配置环境变量
export JAVA_HOME=/path/to/jdk21
export DEVECO_SDK_HOME="$TOOL/sdk"
export PATH="$JAVA_HOME/bin:$TOOL/tool/node/bin:$TOOL/bin:$TOOL/hvigor/bin:$TOOL/ohpm/bin:$PATH"

# 3. 配置 npm 源并安装 pnpm
printf 'registry=https://registry.npmmirror.com\n@ohos:registry=https://repo.harmonyos.com/npm/\n' > ~/.npmrc
npm install -g pnpm

# 4. 安装依赖 + 构建
cd fuji-print-harmony
ohpm install --all

# 推荐：一键打双包（debug + release 两份，产物自动带版本号/时间戳到 dist/）
./build.sh

# 或：仅想验证单包编译，用原生 hvigorw
hvigorw clean --no-daemon
hvigorw assembleHap --mode module -p product=default -p module=entry@default -p buildMode=debug --no-daemon
# 产物：entry/build/default/outputs/default/entry-default-unsigned.hap
```


### 构建与运行

- 环境要求：DevEco Studio、HarmonyOS SDK `26.0.0`（API 26）、ArkTS / ArkUI、hvigor。
- 配置 SDK 路径：

```powershell
$env:DEVECO_SDK_HOME = "C:\Program Files\Huawei\DevEco Studio\sdk"
```

- 构建调试 HAP：

```powershell
& "C:\Program Files\Huawei\DevEco Studio\tools\hvigor\bin\hvigorw.bat" `
  --mode module -p module=entry@default -p product=default assembleHap --no-daemon
```

- 构建默认 APP / release APP：

```powershell
& "C:\Program Files\Huawei\DevEco Studio\tools\hvigor\bin\hvigorw.bat" assembleApp --no-daemon
& "C:\Program Files\Huawei\DevEco Studio\tools\hvigor\bin\hvigorw.bat" `
  --mode project -p product=release assembleApp --no-daemon
```

- 常用产物位置：调试 HAP 在 `entry/build/default/outputs/default/entry-default-signed.hap`，release APP 在 `build/outputs/release/legado-harmony-release-signed.app`。
- release 构建依赖本机有效的签名证书、Profile 和 keystore，不要向仓库提交私钥/密码/个人绝对路径；`build`、`oh_modules` 等中间目录不应提交。

> 若用 DevEco Studio：`File > Open` 打开工程，等 Sync 完成后 `Build > Build HAP(s)/APP(s) > Build HAP(s)`，产物路径相同。

### 编译时修正的 API 兼容性问题（API 12 → 26）

首次编译暴露并已修复的问题，供参考：
- `main_pages.json` 路径：API 26 要求 `pages/Index`（相对 `ets/`），旧写法 `ets/pages/Index` 会重复拼接。
- mDNS：`createMDNSService`/`ServiceDescriptor`/`ServiceInfo` 已废弃，改用 `createDiscoveryService` + `resolveLocalService` + `LocalServiceInfo`。
- Socket：`SocketMessage` → `SocketMessageInfo`；`connect()` 需传 `TCPConnectOptions`（含 `NetAddress`）；`send()` 需传 `TCPSendOptions`。
- `checkAccessToken` → `checkAccessTokenSync`（前者返回 Promise）。
- `image.PackingOptions` → `image.PackingOption`。
- `@Prop size` 与 CustomComponent 基类冲突 → 改名 `logoSize`。
- `let x?: T` 可选变量声明非法 → 改为 `let x: T | undefined`。

## 三、手动签名未签名 HAP

未签名 HAP 无法直接安装到真机，需要你用自己的证书签名。步骤：

1. **准备签名材料**（ Huawei 开发者后台 → AppGallery Connect → 用户与权限 → 证书管理 /  profiles）：
   - 密钥库 `.p12`（含私钥）
   - 证书 `.cer`
   - 调试/发布 profile `.p7b`（需登记设备 UDID）
2. **用 DevEco Studio 图形签名**：
   `File > Project Structure > Project > Signing Configs` → 取消 "Automatically generate signature" → 分别选择 Store File(.p12)/Password/Key Alias、Sign Alg、Profile File(.p7b)、Certpath File(.cer) → Apply。
   然后重新 `Build HAP(s)`，产物即为已签名 HAP。
3. **或命令行用 `hap-toolkit` / `jarsigner` 风格的华为签名工具**（`hapsigntool` 位于 SDK 的 `toolchains/lib/` 下）自行对 unsigned HAP 签名，具体参数华为文档有详细说明。

## 四、已实现的功能

> 已覆盖安卓版的核心打印与设置能力，但并非全部对齐：固件升级需官方签名固件包、风险高，未开放；NFC 碰一碰快速连接依赖安卓独有的 NDEF 触碰唤醒机制，HarmonyOS 无对等能力，暂未移植。

| 功能 | 对应模块 | 状态 |
| --- | --- | --- |
| 机型选择（小俏印一代 P462 / 2Pro / 2，同屏列表 + 选中高亮角标，默认一代） | `ModelSelectPage` | ✅ |
| 纸张尺寸（3/6 英寸）、四种打印模式入口 | `HomePage` | ✅ |
| 底部光感悬浮 Tab（首页 / 我的，HdsTabs + 系统材质，低版本回退） | `Index.ets` | ✅ 新增 |
| 「我的」页：打印设置 / 通用设置 / 主题 / 关于 四个入口 | `ProfilePage` | ✅ 新增 |
| 主题系统：浅色 / 深色 / 跟随系统（默认跟随，实时监听系统深浅色） | `ThemePage` + `ThemeHelper` + `EntryAbility` | ✅ 新增 |
| 关于页：项目说明 / 功能范围 / 重要提示 / 文档入口 | `AboutPage` | ✅ 新增 |
| 打印设置全屏页（机型、连接、Wi-Fi、配网、固件、日期、富士修正，入口「我的 → 打印设置」） | `SettingsPage` | ✅ |
| 通用设置全屏页（消息通知、光感强度、清理缓存、使用帮助、开源许可，入口「我的 → 通用设置」） | `GeneralSettingsPage` | ✅ 新增 |
| **消息通知**（打印提交/进度/完成/失败推送，点击回应用，开关可关，系统授权 + try/catch 静默降级） | `NotificationHelper` + `PrintPage` | ✅ 新增 |
| 全屏子页面层：机型/设置/打印等子页脱离悬浮 Tab，确定按钮不再被遮挡 | `Index.FullScreenPage` | ✅ 新增 |
| 光感特效：HDS 悬浮材质 + thermoCtrl + 双边缘流光 + 光感 Toast/SnackBar + 组件沉浸材质 + 弹簧滚动/动画（四档可调，API 兼容回退） | `ImmersiveHelper` | ✅ 新增 |
| **状态栏 / 导航栏沉浸**：全屏布局 + 系统栏透明，页面背景与光晕延伸至安全区，消除状态栏/底部与内容区的色差；图标色随深浅主题切换（顶部内容下移一个状态栏高度避让） | `SystemBarHelper` + `Index` | ✅ 新增（⚠️ 观感待真机确认） |
| 「发现附近设备」权限说明弹窗 + 系统权限申请 | `NearbyPermissionDialog` | ✅ |
| 设备发现：mDNS（`_htipp._tcp`/`_htconf._tcp`）+ 直连 `192.168.5.1` | `PrinterDiscovery` | ✅ 双模式 |
| PPR 协议：认证 / 建作业 / 开始作业 / 发数据 | `PrinterDiscovery` | ✅ 参考安卓版实现 |
| 打印进度轮询 + 完成判定（`Get_Print_Frame`） | `PrinterDiscovery` | ✅ |
| 打印机信息（型号 / 固件 / 序列号） | `PrinterDiscovery` | ✅ |
| 打印机状态 / 缺纸 / 错误码 | `PrinterDiscovery` | ✅ |
| 机型 ID / 能力集（`Get_Product_ID` / `Get_Printer_Capabilities`） | `PrinterDiscovery` | ✅ 新增 |
| 作业状态查询（`Get_Job_Status`） | `PrinterDiscovery` | ✅ 新增 |
| **自建相册网格**（媒体库按日期分组、编号多选、最多 9 张） | `AlbumPickerPage` | ✅ 新增 |
| **照片编辑**（裁剪比例 / 旋转 / 水平垂直镜像） | `PhotoEditPage` + `ImageEditor` | ✅ 新增 |
| **滤镜**（鲜艳/柔和/清新/暖调/冷调/黑白/复古/胶片） | `ImageEditor` | ✅ 新增（颜色矩阵） |
| **富士自动修正**（灰度世界 AWB + 直方图拉伸 + 轻锐化） | `ImageEditor` | ✅ 新增（等价实现） |
| **手动调色**（亮度/对比度/饱和度/色温/锐化 0-3） | `PhotoEditPage` | ✅ 新增 |
| **日期水印**（关闭/日期/日期+时间，白/橙两色，可烧录进图） | `ImageEditor` + 通用设置 | ✅ 新增 |
| 多选照片批量打印 + 队列进度 + 质量（标准/高清） | `PrintPage` | ✅ |
| 拼图排版（2/3/4/6/9 宫格） | `ComposePage` | ✅ 扩充 |
| 证件照排版（一寸×8 / 二寸×4 / 小一寸×6 / 护照×4） | `ComposePage` | ✅ 扩充 |
| 模板排版（双联 / 三联 / 四联 / 日期模板） | `ComposePage` | ✅ 扩充 |
| Wi-Fi 配网（SSID/密码下发） | `WifiPage` | ✅ |
| 维护：清洁 / 卡纸恢复 / 复位 / 自动关机 | `MaintenancePage` | ✅ |
| **打印机内置相册（Albums）**：存储 ID / 相册元信息 / 条目 / 缩略图 / 原图 | `PrintAlbumPage` | ⚠️ 报文按规范补全，未真机校验 |
| **帮助 / 隐私政策 / 用户协议 / 开源许可**（本地 HTML，离线可读） | `WebDocPage` + `resources/rawfile` | ✅ 新增 |
| 固件升级（`BurnFirmware`） | — | ❌ 需完整固件包，风险高未开放 |

> 图像算法测试：`ImageEditor` 的旋转/镜像/裁剪/重采样/调色/锐化已用 Node + tsc 做过数值验证（旋转像素映射、1:1 裁剪、身份调色不偏色、1200×1800 全流程约 107ms）。
>
> **三套测试（均可 `node test/xxx.js` 直接跑）**：`theme_statemachine_test.js`（26 项，**可执行**主题状态机：模拟三档切换/跟随系统/重启恢复/setColorMode 去重 + 源码机制一致性校验）、`full_flow_test.js`（129 项，全流程 + 源码结构）、`click_regression.js`（82 项，点击/页面栈 + 源码结构）。注意：后两套是源码文本/结构断言，**无法验证运行时 UI 是否真的重绘**；主题判定与持久化链路的正确性由 `theme_statemachine_test.js` 覆盖，最终观感仍需签名安装后真机确认。

## 五、协议参考安卓版实现成果

富士打印，使用台湾 HiTi（诚研）打印引擎，富士只做封装。详见 **`REVERSE_ENGINEERING.md`**（协议参考分析报告）：

| 项目 | 参考安卓版实现结果 |
| --- | --- |
| 打印机地址 | `192.168.5.1:54321`（直连热点网关 + TCP 端口） |
| 协议 | TCP Socket + 自定义二进制报文（PPR），非标准 IPP |
| 报文头 | `00 09 80 00` 四字节固定头，TLV 参数，`0xFF` 结尾 |
| 认证秘钥 | `hiti` |
| 设备发现 | mDNS `_htipp._tcp` / `_htconf._tcp`（HiTi 机型） |
| 打印流程 | 认证 → 创建作业 → 开始作业 → 发送数据 → 查询状态 |

**风险提示**：
- 报文个别字节（计数器/校验）是协议还原的，**已在一代 P462 真机验证**；其它机型如需适配仍可能要抓包微调。
- 图像编码原本依赖富士 native 库（`libffaipii.so`），鸿蒙侧已用 `ImageUtil` 自实现 JPEG 转换，尺寸/画质参数在一代 P462 上已验证，其它相纸可能需按实际调整。
- **一代 P462 已真机验证通过**；其它机型未实测，不能保证一次成功（见开头「真机测试范围」）。

## 六、可考虑的替代方案

- **系统打印服务**：小俏印支持 AirPrint / 系统默认打印服务。鸿蒙若提供标准 IPP 打印框架，走系统打印可能是比参考安卓版实现私有协议更稳的路子。
- **等待官方**：关注华为应用市场，看富士是否上架鸿蒙原生版。
- **双机方案**：保留一台安卓设备跑官方 App。

## 七、合规提醒

本项目仅用于个人学习与互操作性研究（让自家的鸿蒙设备连接自家的打印机）。FUJIFILM、Princiao SMART 等商标归富士胶片所有；协议与图像算法归富士/HiTi 所有。图标与 logo 为近似绘制的示意图，商用需替换为官方授权素材并遵守相关法规。不用于重打包或分发盗版应用。

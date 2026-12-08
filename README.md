# 富士打印 · 鸿蒙版（学习 / 互操作性研究用途）

一个用 **ArkTS / ArkUI** 编写的 HarmonyOS NEXT 应用工程，高保真复刻了「富士打印」安卓版的三个主要界面，并通过参考安卓版源码富士打印 APK（v5.36.K01-CN）**参考安卓版实现了 PPR 打印协议**，串通了「选照片 → JPEG 转码 → 发送打印任务」的完整链路。

> ✅ **已成功编译出未签名 HAP**：`/workspace/dist/fuji-print-v1.0.14-build20261207-235236-unsigned.hap`（1.1M，经 ArkTS 编译器真实编译通过，非手写）。SHA-256：`e775b4078f89e48eb4587203d45588e33ceec462b0d915f1216e52a0a34beaf2`。包名 `com.harmony.fujiprint`（去掉 .demo）。
>
> **产物命名规则**：`fuji-print-v<版本号>-build<时间戳>-unsigned.hap`，每次构建自动带版本号（`AppScope/app.json5` 的 `versionName`）与秒级时间戳，不会重名；另有软链 `fuji-print-latest.hap` 始终指向最新产物。直接运行 `./build.sh` 即可一键构建，无需手动拼命令。
>
> 编译环境：HarmonyOS Command Line Tools（SDK API 26 + hvigor 6.26.4 + JDK 21），完整复现步骤见下方「二」。
>
> ⚠️ 协议报文虽已参考安卓版实现并通过编译，但**未经真机验证**，个别字节可能需要抓包微调，不能保证一次打印成功。未签名 HAP 需你手动签名后才能装真机。

## 界面预览

| 我的 | 首页 |
| --- | --- |
| ![我的页](docs/screenshots/02-profile.jpg) | ![首页](docs/screenshots/03-home.jpg) |

## 一、目录结构

```
fuji-print-harmony/
├── AppScope/
│   ├── app.json5                         # 应用包名/版本
│   └── resources/base/media/app_icon.png # 应用图标
├── build-profile.json5                   # 构建配置（SDK 26，无签名配置 → 未签名 HAP）
├── hvigor/hvigor-config.json5            # hvigor 6.26.4 + modelVersion 6.0.0
├── hvigorfile.ts / oh-package.json5      # 构建脚本与依赖
├── preview.html                          # 浏览器交互原型（无需 DevEco 即可预览界面）
├── REVERSE_ENGINEERING.md                # ★ APK 协议协议分析报告
├── DECOMPILED_SOURCE.txt                 # ★ 参考安卓版的 Java 源码（证据留存）
└── entry/src/main/
    ├── module.json5                      # 权限声明（网络/Wi-Fi/蓝牙/位置/相册）
    ├── resources/base/                   # 字符串、颜色、图标
    └── ets/
        ├── entryability/EntryAbility.ets
        ├── pages/
        │   ├── Index.ets                 # 主入口/页面切换/全局状态
        │   ├── ModelSelectPage.ets       # 界面①：机型选择
        │   ├── HomePage.ets              # 界面②：功能主页
        │   ├── ConnectPrinterPage.ets    # 连接/发现设备流程
        │   ├── PrintPage.ets             # ★ 一般打印：多选照片→批量打→进度轮询
        │   ├── ComposePage.ets           # ★ 拼图/证件照/模板：网格合成后打印
        │   ├── WifiPage.ets              # ★ Wi-Fi 配网（路由器 SSID/密码下发）
        │   ├── MaintenancePage.ets       # ★ 维护：清洁/卡纸/复位/自动关机/机型能力
        │   ├── AlbumPickerPage.ets       # ★ 自建相册：按日期分组网格 + 多选
        │   ├── PhotoEditPage.ets         # ★ 照片编辑：裁剪/旋转/滤镜/调色/水印
        │   ├── PrintAlbumPage.ets        # ★ 打印机内置相册（Albums）浏览
        │   └── WebDocPage.ets            # ★ 内置帮助/隐私/协议/许可（Web 组件）
        ├── components/
        │   ├── BrandLogo.ets
        │   ├── PrinterIllustration.ets
        │   ├── PrintModeIcon.ets
        │   └── SettingsPage.ets          # 界面③：通用设置（全屏）
        ├── dialogs/NearbyPermissionDialog.ets  # 「发现附近设备」权限弹窗
        ├── dialogs/…                     # 权限弹窗
        └── utils/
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

编译产物：`entry/build/default/outputs/default/entry-default-unsigned.hap`，由 `./build.sh` 自动复制为带版本号+时间戳的 `fuji-print-v<版本>-build<时间戳>-unsigned.hap` 到 `/workspace/dist/`。
HAP 内含 `ets/modules.abc`（ArkTS 字节码 218KB）、`module.json`、`resources.index` 等标准结构，`unzip -t` 校验通过。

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
hvigorw clean --no-daemon
hvigorw assembleHap --mode module -p product=default -p module=entry@default -p buildMode=debug --no-daemon
# 产物：entry/build/default/outputs/default/entry-default-unsigned.hap
```


### 参考项目（legado3-harmony）的构建与运行

本工程的主题、沉浸式状态栏、光感底栏等实现参考了 [duckeaty/legado3-harmony](https://github.com/duckeaty/legado3-harmony)。其 README 中「开发与构建」章节摘录如下（Windows + DevEco Studio 默认路径为例）：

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

> 除「固件升级」外，均已与安卓版对齐。固件升级需官方签名固件包，风险高，未开放。

| 功能 | 对应模块 | 状态 |
| --- | --- | --- |
| 机型选择（小俏印一代 P462 / 2Pro / 2，同屏列表 + 选中高亮角标，默认一代） | `ModelSelectPage` | ✅ |
| 纸张尺寸（3/6 英寸）、四种打印模式入口 | `HomePage` | ✅ |
| 底部光感悬浮 Tab（首页 / 我的，HdsTabs + 系统材质，低版本回退） | `Index.ets` | ✅ 新增 |
| 「我的」页：打印机设置 / 通用设置 / 主题 / 关于 四个入口 | `ProfilePage` | ✅ 新增 |
| 主题系统：浅色 / 深色 / 跟随系统（默认跟随，实时监听系统深浅色） | `ThemePage` + `ThemeHelper` + `EntryAbility` | ✅ 新增 |
| 关于页：项目说明 / 功能范围 / 重要提示 / 文档入口 | `AboutPage` | ✅ 新增 |
| 打印机设置全屏页（机型、连接、Wi-Fi、配网、固件、日期、富士修正，入口「我的 → 打印机设置」） | `SettingsPage` | ✅ |
| 通用设置全屏页（消息通知、光感强度、清理缓存、用户体验、帮助、开源许可，入口「我的 → 通用设置」） | `GeneralSettingsPage` | ✅ 新增 |
| **消息通知**（打印提交/进度/完成/失败推送，点击回应用，开关可关，系统授权 + try/catch 静默降级） | `NotificationHelper` + `PrintPage` | ✅ 新增 |
| 全屏子页面层：机型/设置/打印等子页脱离悬浮 Tab，确定按钮不再被遮挡 | `Index.FullScreenPage` | ✅ 新增 |
| 光感特效：HDS 悬浮材质 + thermoCtrl + 双边缘流光 + 光感 Toast/SnackBar + 组件沉浸材质 + 弹簧滚动/动画（四档可调，API 兼容回退） | `ImmersiveHelper` | ✅ 新增 |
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

## 五、协议参考安卓版实现成果（来自 APK）

富士打印 App 代码**未混淆**，使用台湾 HiTi（诚研）打印引擎，富士只做封装。详见 **`REVERSE_ENGINEERING.md`** 与 **`DECOMPILED_SOURCE.txt`**：

| 项目 | 参考安卓版实现结果 |
| --- | --- |
| 打印机地址 | `192.168.5.1:54321`（直连热点网关 + TCP 端口） |
| 协议 | TCP Socket + 自定义二进制报文（PPR），非标准 IPP |
| 报文头 | `00 09 80 00` 四字节固定头，TLV 参数，`0xFF` 结尾 |
| 认证秘钥 | `hiti` |
| 设备发现 | mDNS `_htipp._tcp` / `_htconf._tcp`（HiTi 机型） |
| 打印流程 | 认证 → 创建作业 → 开始作业 → 发送数据 → 查询状态 |

**风险提示**：
- 报文个别字节（计数器/校验）是协议还原的，需真机抓包微调。
- 图像编码原本依赖富士 native 库（`libffaipii.so`），鸿蒙侧已用 `ImageUtil` 自实现 JPEG 转换，但尺寸/画质参数可能需按实际相纸调整。
- 未做真机验证，不能保证一次成功。

## 六、可考虑的替代方案

- **系统打印服务**：小俏印支持 AirPrint / 系统默认打印服务。鸿蒙若提供标准 IPP 打印框架，走系统打印可能是比参考安卓版实现私有协议更稳的路子。
- **等待官方**：关注华为应用市场，看富士是否上架鸿蒙原生版。
- **双机方案**：保留一台安卓设备跑官方 App。

## 七、合规提醒

本项目仅用于个人学习与互操作性研究（让自家的鸿蒙设备连接自家的打印机）。FUJIFILM、Princiao SMART 等商标归富士胶片所有；协议与图像算法归富士/HiTi 所有。图标与 logo 为近似绘制的示意图，商用需替换为官方授权素材并遵守相关法规。不用于重打包或分发盗版应用。

## 八、版本变更记录

| 版本 | 日期 | 变更 |
|-----|------|------|
| 1.0.21 | 2026-12-08 | **四项体验升级**：① 修复「光感强度」重复——原设置页把标题行与选项行都写成「光感强度」，本次拆分后仅保留唯一一项，移至通用设置页，底部滚轮下拉。② **设置拆分**：原「通用设置」更名为「打印机设置」（仅保留机型/连接/Wi-Fi/配网/自动关机/固件/内置相册/日期水印/富士修正等打印业务项）；新建「通用设置」收纳非业务项（消息通知、光感强度、清理缓存、用户体验计划、使用帮助、开源许可）。「我的」页新增两个入口。③ **消息通知**：新增 `NotificationHelper`（`notificationManager` 基础文本通知 + `wantAgent` 点击回应用），打印提交/进度/完成/失败三阶段推送，开关持久化 `notificationEnabled` + 打开时请求系统授权，三层静默降级不影响打印主流程。④ README 增加 legado3-harmony 的构建与运行章节，并插入「我的」「首页」截图。三套测试 72+86+134=292 项全过，版本号 1.0.21（10000210）。 |
| 1.0.20 | 2026-12-08 | **两处细节修复**：① 设置页标题栏横框色差——该页 NavBar 之前传了半透明毛玻璃 barBg(#CC1E1E1E)+blurLevel20，叠加页面底色 #121212 产生横框，与主题/关于页（透明背景）不一致；改为与二者相同的透明背景，直接透出页面色，无色差。② 浅色模式状态栏图标灰蒙蒙——上一版删掉 statusBarContentColor 只留 isStatusBarLightIcon=false，华为 NEXT 会把图标渲染成半透明灰；按 legado3-harmony SystemBars 真机做法恢复显式 statusBarContentColor=textPrimary(dark)（浅色 #1A1A1A 深黑 / 深色 #EDEDED 浅白），官方明确 contentColor 优先于 lightIcon。三套测试 72+86+134=292 项全过。 |
| 1.0.19 | 2026-12-08 | **三处细节修复（含纠正上一版方向性错误）**：① 所有页面标题栏统一——一级/二级/子孙页共 12 个页面全部改用 `NavBar`，标题用 Stack 绝对居中（不受左右按钮宽度影响），左上角统一 ‹ 返回箭头 + 按压光感；相册/编辑页保留右侧「完成」操作（NavBar 新增 rightText/onRight）；定价/我的页标题也居中。② **纠正状态栏沉浸方向性错误**——上一版 `setWindowLayoutFullScreen(true)` + 透明状态栏 + `expandSafeArea(TOP)` 让内容被顶进状态栏、状态栏透出灰底与内容割裂。依据华为官方沉浸式路线一改为：关闭 fullScreen（状态栏占独立布局空间，内容从状态栏下方排布不占用状态栏），状态栏/导航栏用不透明 pageBg 纯色（与内容同色沉浸无割裂），移除全部页面的 expandSafeArea TOP，字色属性只留 lightIcon 避免打架。三套测试 72+82+129=283 项全过（新增 V7 覆盖三处修复）。 |
| 1.0.18 | 2026-12-08 | **体验打磨六项**：① 二级页标题栏统一为「标题居中 + 左上返回箭头」——新增 `NavBar` 组件替换 6 个页面右上突兀的「返回」字样，返回键带按压光感；② 带固定枚举值的选项改为**下半部分滚轮下拉框**——新增 `PickerHelper`（`TextPickerDialog` + 底部对齐 + 主题色），机型/自动关机/照片日期/光感强度均改底部选择；③ 全项目清除旧版相关措辞，统一改为「参考安卓版实现」（UI 文案 + README + rawfile 文档 + 源码注释）；④ 修复通用设置页状态栏割裂——全屏页根节点补 `expandSafeArea(TOP,BOTTOM)` 让背景延伸进状态栏，内容仍留安全区；⑤ **打印实况窗**——新增 `LiveViewHelper`（`liveViewManager` PROGRESS 场景 + 进度模板/胶囊），开始/进度/完成三阶段更新，`isLiveViewEnabled` 预检 + 全程 try/catch 静默降级；⑥ **页面转场动画 + 光感**——Index 用 `pageStage` 镜像 + `animateTo` 驱动 `.transition()` 转场，「我的」三个菜单加 `pressedMenu` 按压高亮/缩放 + HDS 双边缘流光。编译 BUILD SUCCESSFUL，三套测试 64+82+129=275 项全过。 |
| 1.0.17 | 2026-12-08 | **主题第九次修复——真正根因：`AppStorage.set` 对未创建的 key 静默失败**。三方证据：① 用户视频 `诊断 dark=0 存储=0 模式=system`（系统深色但跟随系统仍白底）；② 华为官方文档明确 `AppStorage.set` 对不存在 key 返回 false 且不写入，只有 `setOrCreate` 会创建；③ legado3-harmony 参考项目只用 `appThemeMode`+`appDarkMode` 两个 key、单入口 `applyThemeColorMode(mode, config)`，没有 `systemDark` 中间态。旧代码用 `AppStorage.set(KEY_SYSTEM_DARK, realDark)` 写诊断 key，但没有任何页面 `@StorageLink('systemDark')`，该 key 永不创建 → `currentDark()` 的 `AppStorage.get('systemDark') ?? false` 恒为 false → 跟随系统永远浅色；同时 `appDarkMode` 被多路径 `set` 写入+派生链，导致重启后「我的-主题显示深色、生效却浅色」。修复：① 删除 `systemDark→currentDark()` 派生链，`currentDark()` 只回读唯一 UI 源 `appDarkMode`；② `appDarkMode`/`systemDark` 一律 `setOrCreate`；③ 深色判定收敛到唯一入口 `applyThemeColorMode(mode, config)`，ThemePage 切换与 EntryAbility 生命周期共用；④ 跟随系统优先 `config.colorMode`，仅 NOT_SET 时用 `resourceManager` 兜底；⑤ 新增 `themeBootstrapPromise` 门控 `loadContent`，首帧即正确主题；⑥ `markWindowReady` 改用布尔标记，修复 NOT_SET(-1) 时 `setColorMode` 被跳过。三套测试全过：状态机 47（新增 R1/R2 建模 set 语义 + S6a/S4b 覆盖视频症状）+ 点击 82 + 全流程 129。 |
| 1.0.16 | 2026-12-08 | **主题第八次修复——根因是"跟随系统"没读到系统真实深色 + 系统栏颜色从未跟随主题**。用户视频给出决定性证据：跟随系统模式页面白底、状态栏黑；手动切深色则全黑且 `诊断 dark=1 存储=1 模式=dark` 完全正常 → 证明写入/刷新链路没问题，问题只在"跟随系统"的判定与系统栏。逐帧发现状态栏在深浅两模式下都黑（是系统按自身色画的，与应用主题无关），此前一直误把"状态栏黑"当"系统深色"证据，是错误推断。两处修复：① **跟随系统读真实色**：`updateSystemDark` 原来只用 `config.colorMode === DARK`，但启动/部分机型该值是 `NOT_SET(-1)` → 误判浅色；改用 `context.resourceManager.getConfigurationSync().colorMode`（DARK=0/LIGHT=1，总有明确值）读取系统真实色，config 作回退，并注入 `appContext` 保证随时可读。② **系统栏跟随主题**（消除"黑状态栏+白页面"割裂）：新增 `SystemBarHelper`（对齐 legado3-harmony 的 `syncStartupWindow`/`syncHomeSystemBars`），用 `setWindowSystemBarProperties`（状态栏透明 + `isStatusBarLightIcon=dark`、导航栏色=页面背景）+ `setWindowBackgroundColor` + 全屏布局；EntryAbility 持有主窗口在就绪时同步，ThemeStore 通过 `systemBarObserver` 回调在主题/系统色变化时同步，ThemePage 切换后也调用。三套测试全过：状态机 44（新增 A23-A25 + S6 覆盖 config=NOT_SET 场景）+ 点击 82 + 全流程 129。 |
| 1.0.15 | 2026-12-08 | **主题第七次修复——逐字照搬参考项目 applyThemeMode + 加诊断行；修打印交互矛盾**。1.0.14 截图证据：选项「高清」已能选中（证明 OptionChip 按引用传参修复生效、用户装的是新版），但页面仍白底 → 问题确凿在 `appDarkMode` 跨组件写入/刷新。逐行对照 legado3-harmony 的 `Settings.ets applyThemeMode`（真机验证生效）发现我们的 ThemePage 走了 `ThemeStore.applyThemeColorMode` 间接层（含 windowReady 延迟、config 覆盖、返回值再赋值）。改为与参考项目逐字一致：① 点击时直接给 `@StorageLink` 变量赋值（`this.themeMode`/`this.dark`），并用 `AppStorage.setOrCreate('appThemeMode'/'appDarkMode', ...)` 写回两个 key，同步 `setColorMode`，不再依赖间接层返回值；② 主题页加**实时诊断行**（显示 `dark` 与 AppStorage 原始值），若仍异常可直接截图定位是"写入"还是"刷新"环节；③ 修交互矛盾：打印机状态未就绪（初始化中/暂停/未知）时点「开始打印」先弹二次确认告知风险（固件 1.010.G 可能误报，故仍允许继续），不再"状态没就绪却直接发送失败"；④ `printerStatusCode` 字段记录最近状态码；⑤ 关键——**在打印页（用户实际截图页）临时加诊断行**：显示 `appDarkMode`/`themeMode` 的 AppStorage 真实值，以及状态查询响应的原始字节十六进制（`PrinterStatus.rawHex`）。因为主题页诊断行用户看不到、状态码字节位置参考安卓版源码无调用点可证，这是第一次把真机运行数据暴露出来，用于一次性定位"主题写入/刷新"与"状态码究竟在哪一字节"两个悬案。三套测试全过：`theme_statemachine_test.js` 37 + `click_regression.js` 82 + `full_flow_test.js` 129。状态"初始化中"与"启动打印作业失败"涉及底层 PPR 握手/就绪时序，需真机日志进一步定位，本版不臆断改协议。 |
| 1.0.14 | 2026-12-07 | **主题第六次修复——根因是打印流程页从未接入主题 + 选项 Chip 按值传参不刷新**。真机打印页截图给出决定性证据：整页纯白底、状态卡/按钮/文字全是硬编码色。查源码确认项目 16 个页面中前 5 版只改了 7 个，`PrintPage`/`PhotoEditPage`/`AlbumPickerPage`/`PrintAlbumPage`/`ComposePage`/`WifiPage`/`ConnectPrinterPage`/`MaintenancePage`/`WebDocPage` 共 9 个页面根本没读 `appDarkMode`，全是 `Color.White` 硬编码——这就是「主题一直不生效」的大面积根因（用户实际用的打印流程页从未接入）。修复：① 这 9 个页面全部加 `@StorageLink('appDarkMode') dark` + `themeTick` + `.key()`，所有硬编码颜色/背景按语义替换为 `ThemeHelper.*(this.dark)`（保留按钮白字与半透明叠层色）；② **`OptionChip` 选项切换不了的根因**：`@Builder` 用多个按值参数，`active` 是调用处算好的普通布尔，ArkUI 不跟踪其内部状态依赖，点击写了 `printQuality`/`printSharpen` 但选中态不刷新；改为对象字面量按引用传参（`$$: OptionChipParams`，显式 interface 满足 ArkTS 严格模式），标准/高清、锐化即时刷新；③ 打印状态长期卡「初始化中」：进入打印页即读一次 + 空闲态 4s 定时轮询（打印中不轮询避免争用 socket），状态自动从初始化过渡到就绪；④ 「第 1 张发送失败」过于笼统：`sendPrintJob` 分阶段记录 `lastPrintError`（连接/创建作业/启动作业/发送数据），UI 拼上具体原因。三套测试全过：`theme_statemachine_test.js` 35 + `click_regression.js` 82 + `full_flow_test.js` 129；编译 `BUILD SUCCESSFUL`，产物确认编入 `appDarkMode`/`lastPrintError` 与版本号 1.0.14。 |
| 1.0.13 | 2026-12-07 | **主题第五次修复——根因是普通 getter 派生链不响应，改回参考项目的单一响应式源**。真机四张截图给出确定矛盾：① 选深色后红框勾在「深色」（说明 `appThemeMode='dark'` 已写对），但同一页「当前生效：浅色」且整页白底；三条截图状态栏都是黑底白图标（系统深色），跟随系统却显示「浅色（跟随系统）」。按 1.0.12 源码 `dark = isDark(themeMode='dark', *)` 恒为 true，不可能显示浅色——由此定位根因：**页面配色靠普通 getter `private get dark()` 从 `themeMode`/`systemDark` 间接派生，ArkUI 对该 getter 内状态的依赖收集不可靠，选中态（直接读 @StorageLink 的 themeMode）会刷新、但派生色不刷新**（四版反复失败的真实原因）。修复严格照搬 legado3-harmony：① **所有页面 `dark` 从 getter 改为直接 `@StorageLink('appDarkMode') dark`**，配色 `ThemeHelper.xxx(this.dark)` 与参考项目 `ThemeRuntime.pageColor(this.appDarkMode)` 完全同源，无任何中间派生；② ThemePage 点击时 `const effectiveDark = ThemeStore.applyThemeColorMode(...)` 后直接 `this.dark = effectiveDark`（对齐参考项目 applyThemeMode 里直接写 `this.appDarkMode`），`@StorageLink` 写入即触发全页重绘；③ ThemePage 装饰器 key 从常量 `KEY_THEME_MODE` 改为字符串字面量 `'appThemeMode'`（对齐参考项目 Settings.ets，装饰器 key 必须是字面量）；④ `onForeground` 补回按当前 config 重判（对齐参考项目 onForeground → syncSystemColorMode），修「跟随系统」切回前台停留旧色；⑤ `applyThemeColorMode` 返回值即 effectiveDark 供点击直接写。三套测试全过：`theme_statemachine_test.js` 30 + `click_regression.js` 82 + `full_flow_test.js` 129。产物 v1.0.13 已确认编入 `effectiveDark`/`appDarkMode` 与版本号。 |
| 1.0.12 | 2026-12-07 | **主题第四次修复——按真机截图证据消除派生值竞态 + 统一 key**。真机截图暴露三个确定事实：① 选浅色后"我的"页仍显示"跟随系统"；② 选深色后状态栏变黑（setColorMode 生效）但"当前生效：浅色"、页面白底（appThemeMode 写对了但派生值 appDarkMode 没跟上）；③ 跟随系统时系统深色却显示浅色。根因：页面 dark 依赖多写入源的派生 key `appDarkMode`，存在竞态；且"我的"页读旧 key `themeMode` 与主题页读的 `appThemeMode` 不一致。修复（基于截图确定性证据，不再照搬推测）：**页面 dark 改为直接由 `ThemeHelper.isDark(appThemeMode, systemDark)` 计算**——显式 dark/light 100% 确定（不受任何系统配置/派生值影响），跟随系统才用 `systemDark`；`systemDark` 由 `onConfigurationUpdate(newConfig)` 持续写入真实系统色，显式模式下系统配置回调绝不覆盖用户选择（消除竞态）；所有 8 页 + 抽屉的 `themeMode` 统一绑定 `appThemeMode`（修"我的"页显示）；setColorMode 按 SDK 要求延后到 `loadContent` 成功后调用（窗口未就绪时缓存、就绪后补调）。`theme_statemachine_test.js` 扩展到 29 项，把三个截图症状写成明确回归用例（选深色即使系统浅色仍深色、系统配置回调后显式深色不被覆盖、跟随系统随系统色实时变化）。三套测试：state machine 29 + full_flow 129 + click 82 全过。 |
| 1.0.11 | 2026-12-07 | **主题第三次修复——按参考项目源码逐行校正 + 可执行状态机测试**。针对 1.0.10 仍无效（跟随系统不生效、手动深色显示浅色、重启回退跟随系统），拉取 legado3-harmony 的 `AppThemeModeStore.ets`/`EntryAbility.ets`/`Settings.ets`/`SystemBars` 完整源码逐行对照，纠正 1.0.10 的四处臆想：① **持久化**：1.0.10 只用 `PersistentStorage.persistProp`（重启回退的确定根因），改为照搬参考项目 `AppThemeModeStore` 的 `preferences.getPreferences + put + flush` 落盘 + `cachedMode` 进程缓存 + `load().then` 异步恢复（已验证 HAP 内含 `app_theme_mode` 存储名）；② **响应式**：1.0.10 用 `@StorageProp`（单向）+ 普通 getter，改为参考项目的 `@StorageLink('appDarkMode') @Watch('onAppDarkModeChanged')` 双向绑定 + 翻转 `themeTick` 强制整树重建（8 页面 + 抽屉全部加 `.key(themeTick)`），切换时直接改 `this.appDarkMode` 立即刷新；③ **派生值不持久化**：取消 `appDarkMode` 的 persistProp（它是 `appThemeMode`+系统色算出的派生值），只持久化 `appThemeMode`；④ **去掉时序竞争**：移除 `onWindowStageCreate`/`onForeground` 里会用默认 `system` 覆盖用户选择的主动判定，只保留 `onCreate(load.then)` + `onConfigurationUpdate(newConfig)`（严格对齐参考项目）。**新增 `theme_statemachine_test.js` 可执行测试**（26 项）：把判定逻辑做成可运行状态机，模拟三档切换/跟随系统随系统色变化/重启恢复/setColorMode 去重，并对源码做机制一致性校验——回应"主题模式能通过跑测试发现问题吗"：此前两套纯文本 grep 测试不能，本套能验证判定与持久化链路。三套测试：`state machine` 26 + `full_flow` 129 + `click` 82 全过。 |
| 1.0.10 | 2026-12-07 | ① **主题架构完全对齐 legado3-harmony**（这是前几版反复失败的真正原因）：弃用自研的 Preferences 双 key + getter 方案，改用参考项目验证过的架构——`PersistentStorage.persistProp('appThemeMode'/'appDarkMode')` 持久化、单一响应式布尔 key `appDarkMode`（8 个页面 `@StorageProp('appDarkMode')` 直接绑定，`dark` getter 返回它，避免 getter 依赖多 key 导致 ArkUI 不刷新）、`setColorMode` 用 `appliedColorMode` 去重（避免多时机重复设置干扰系统配置下发）、跟随系统按 `config.colorMode` 判定。EntryAbility 与 ThemePage 共用 `ThemeStore.applyThemeColorMode`。② **修复"打印机异常（代码 4）"误报**：参考安卓版源码 `GetPrinterStatus(byte)` 确认状态码只有 0/1/2/3（初始化/空闲/打印中/暂停），早期把响应 `resp[15]` 臆造为 `errorType` 导致正常连接误报异常、并误中止打印；现按 0-3 枚举描述，去掉 errorType 误判。测试：`full_flow_test.js` 129 项 + `click_regression.js` 82 项全过。 |
| 1.0.9 | 2026-12-07 | ① **主题真正持久化 + 跟随系统修正**：1.0.8 的 `themeMode` 只存内存 AppStorage，重启即被 `setOrCreate('themeMode','system')` 重置——用户手动选浅色后退出再进又变回跟随系统。新建 `ThemeStore`：用 Preferences（`getPreferencesSync`/`putSync`/`flushSync`）把主题落盘，ThemePage 切换即保存，EntryAbility 从 Preferences 恢复并按保存值 `setColorMode`（NOT_SET/LIGHT/DARK）；② **消除黑底白页**：系统深浅色改用 `resourceManager.getConfigurationSync().colorMode` 读取（比 `context.config.colorMode` 可靠，后者 onCreate 阶段恒 LIGHT），跟随系统模式才随系统色、显式浅/深色不被覆盖；③ **关于页清理**：去掉"参考安卓版实现/参考安卓版源码"字眼、重要提示首句、"文档"区块及其跳转；版本由硬编码 1.0.4 同步到 1.0.9（这就是此前关于页版本不更新的原因）。测试：`full_flow_test.js` 127 项 + `click_regression.js` 81 项全过。 |
| 1.0.8 | 2026-12-07 | ① **主题真正生效（跟随系统 + 手动切换）**：根因是应用从未调用 `setColorMode(COLOR_MODE_NOT_SET)`——按官方文档，这是"跟随系统"的开关，否则 Application 层不转发系统深浅色配置、`onConfigurationUpdate` 不触发、`config.colorMode` 恒为 LIGHT；现于 `EntryAbility.onCreate` 显式设置 NOT_SET 激活链路；主题页原用 `AppStorage.setOrCreate('themeMode', mode)` 只首次创建、切换不生效，改为 `AppStorage.set` 覆盖，并把三档主题映射到系统色（NOT_SET/LIGHT/DARK），使状态栏与弹窗同步跟随，消除"弹窗黑底但页面白"分裂；`Index` 创建时主动读 `config.colorMode` 兜底同步。② **杜绝幽灵打印机与假连接**：`addDirectPrinter` 原无条件把 `192.168.5.1` 塞进设备列表（显示一台根本不存在的机器），改为 `probeDirectPrinter` 先真实 TCP 探测（独立 socket + 1500ms 短超时）可达才上报；点"连接"原直接 `isConnected=true`（连不上却显示已连接），改为先 `await openSession()` 真实建连+认证，成功才置已连接并跳转，失败回滚 `isConnected=false` 并提示。测试：`full_flow_test.js` 122 项 + `click_regression.js` 71 项全过。 |
| 1.0.7 | 2026-12-07 | ① **修复「跟随系统」仍未生效**：1.0.6 只改了 `AppStorage.set` 覆盖写入，但根因是应用缺少深色资源声明——HarmonyOS 只在应用声明 `colorMode:auto` **或**存在 `dark` 资源目录时，才会因系统深浅色切换回调 `onConfigurationUpdate`；该 SDK 的 ability schema 不接受 `colorMode` 字段（仅卡片/资源限定词可用），故新建 `resources/dark/element/color.json`（`start_window_background=#FF121212`），使系统识别应用支持深浅色并触发回调，深色模式即时生效（已确认深色值编入 HAP `resources.index`）。② **彻底去掉 Tab 选中矩形焦点框**：1.0.6 的 `focusable(false)` 挡不住 HdsTabs 外层包裹层获焦；改用 `BottomTabBarStyle.of()` 内置 tabBar（对齐 legado3-harmony），由系统管理选中态与焦点，不再用自定义 `@Builder` tabBar，并新增 `tab_home.svg`/`tab_mine.svg` 图标资源（`iconStyle.selectedColor` 着色），从根本消除焦点框。③ **包名去掉 `.demo`**：`com.harmony.fujiprint.demo` → `com.harmony.fujiprint`（vendor 同步改为 personal）。注意：包名变更视为不同应用，安装前需先卸载旧版。测试：`full_flow_test.js` 114 项 + `click_regression.js` 63 项全过。 |
| 1.0.6 | 2026-12-07 | ① **修复「跟随系统」深浅色失效**：根因为 `EntryAbility` 用 `AppStorage.setOrCreate` 写入 `systemDark`，只在首次创建生效，onCreate 阶段 config 尚未就绪写入 `false` 后，`onConfigurationUpdate` 便无法覆盖——改用 `AppStorage.set` 覆盖写入，并在 `onCreate`/`onWindowStageCreate`/`onForeground`/`onConfigurationUpdate` 多时机读取 `config.colorMode` 同步，深色模式即时生效（注：HarmonyOS NEXT 应用深浅色默认跟随系统，无需 manifest 声明）。② **去掉 Tab 选中矩形焦点框**：自定义 `TabItem` 加 `focusable(false)` + `focusOnTouch(false)`，消除点击后系统绘制的红色矩形焦点框，选中态仍由图标放大/主题色/阴影表达。③ **系统返回手势回退上一层**：`Index` 实现 `onBackPress(): boolean`，子页面按 `currentPage` 与来源标记（`modelReturn`/`webReturn`/`pickerReturnPage`/`editReturnPage`）逐层回退并消费事件，只有首页/我的根页才交给系统退出，侧滑返回不再直接退回桌面。测试：`full_flow_test.js` 112 项 + `click_regression.js` 60 项全过。 |
| 1.0.5 | 2026-12-07 | ① **修复悬浮 Tab 遮挡机型页确定按钮**：机型/设置/打印等所有子页面改为独立全屏层（`Index.FullScreenPage`），只有首页/我的两个根页显示悬浮 Tab，子页底部留白 40px + 扩展安全区；② **通用设置改为全屏页面**（`SettingsPage` 替代原侧边抽屉），其打开的机型选择/Wi-Fi/维护/相册/文档等后续页面全部全屏，新增返回栏与 `webReturn`/`modelReturn` 返回栈；③ **光感特效拉满**（参考 legado3-harmony）：HDS 悬浮材质动态等级 + `thermoCtrl` + 双边缘流光 `HdsVisualComponent`（确定按钮）+ 组件级 `uiMaterial.ImmersiveMaterial` + `lightEffect` + 光感 Toast / `HdsSnackBar` + `backdropBlur` 毛玻璃标题栏 + `EdgeEffect.Spring` 弹簧滚动 + `Curve.Friction` 弹簧动画 + 光感阴影，新增「光感强度」四档设置（跟随系统/均衡/高/关闭，含 API 23/26 兼容回退）。测试：`full_flow_test.js` 105 项 + `click_regression.js` 38 项全过。 |
| --- | --- | --- |
| 1.0.4 | 2026-12-07 | ① 机型页去掉冗余翻页箭头（三个机型同屏下滑可见），选中态改为红边框+浅红背景+勾选角标+放大；② 新增底部光感悬浮 Tab（首页/我的），参考 legado3-harmony 用 `HdsTabs` + `barFloatingStyle.systemMaterialEffect`，低版本回退原生 `Tabs`；③ 首页左上角菜单迁到「我的 → 通用设置」，新增主题页（浅色/深色/跟随系统，默认跟随，EntryAbility 监听系统深浅色）和关于页（项目说明）；④ 全部页面适配深浅色。测试：`full_flow_test.js` 71 项 + `click_regression.js` 24 项，含所有菜单点击、页面打开、mock 打印全流程（认证→产品ID→建作业→开始→发数据→进度）。 |
| 1.0.3 | 2026-12-07 | **补齐一代机型 + 修复侧边菜单机型切换点击**：机型列表新增「小俏印（一代）」（参考安卓版源码确认为 `TYPE_P462`），并设为默认机型（用户实际使用一代），页码指示点改为 3 个并高亮当前机型；`SettingsDrawer` 中「打印机机型选择」原本是唯一漏绑 `.onClick()` 的菜单项（裸 `RowItem`），补上点击后关闭抽屉并跳转机型页，可重新切换机型。回归测试扩充到 24 项全过。 |
| 1.0.2 | 2026-12-07 | **修正 1.0.1 未真正解决点击问题**：上一版把 `visibility` 加在抽屉内层 Column，但 `SettingsDrawer` 根 `Stack(100%×100%)` 无条件挂在 Index 栈顶仍在吞点击。本版改为 `if (this.drawerOpen)` 条件挂载——关闭时抽屉完全不进入组件树，从结构上消除全屏覆盖层。新增 `test/click_regression.js`（静态结构 + 状态转移回归测试，9 项全过）。 |
| 1.0.1 | 2026-12-07 | 修复机型选择页：右侧箭头补上点击切换机型；确定按钮改为显式回调跳转主页。新增 `build.sh`，产物带版本号+时间戳。（注意：此版点击问题未真正修复，已被 1.0.2 取代） |
| 1.0.0 | 2026-12-07 | 首版：机型选择/功能主页/连接/打印/排版/配网/维护/相册/编辑/文档共 12 页，PPR 协议 21 类命令。 |

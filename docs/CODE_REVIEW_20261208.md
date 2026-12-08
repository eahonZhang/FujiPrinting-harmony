# 富士小俏印 HarmonyOS 客户端 —— 源码 Review 报告

- 审查日期：2026-12-08
- 审查基准：本地 HEAD `3e82196`（v0.0.1），33 个 `.ets` 源文件 / 8361 行
- 验证状态：三套测试全过（theme 73 + click 89 + full_flow 139 = 301 项），`BUILD SUCCESSFUL`
- 说明：本报告基于源码静态审查，不臆测；标注"条件性"的项需结合真机操作路径确认。

---

## 一、NFC 功能核查结论：确实未移植（用户判断正确）

### 证据链（来自原始 APK `/tmp/fushi.apk`）

| 证据 | 内容 |
| --- | --- |
| DEX 类 | `com.hiti.nfc.Nfc`、`DataParser`、`ByteUtility`、`mifare.MifareCommand`、`mifare.MifareUltraTech`、`nfcv.NfcVCommand`、`nfcv.NfcvTech` |
| Android API 引用 | `android/nfc/NfcAdapter`、`NdefMessage`、`NdefRecord`、`NfcManager`、`Tag`、`tech/MifareUltralight`、`tech/NfcV` |
| 资源 | `assets/INFO_PRINGO/images/NFC.jpg` + `activity_write_nfc`、`b_WriteNfc` |
| 权限 | `android.permission.NFC`、`android.hardware.nfc` |
| 官方说明文案（原文） | 「以 NFC 快速连接富士打印：(此功能仅支持 Android 系统。) ①开启手机 NFC ②触碰打印机上带 N 标记处 ③NFC 连线成功后会自动连接打印机并唤醒富士打印 APP」 |

### 现状

- 鸿蒙工程 33 个源文件 **零 NFC 代码**；`module.json5` 无 `ohos.permission.NFC...`（实际上 HarmonyOS NFC 标签读写能力也远弱于 Android，见下）。
- 反编译落盘文件 `DECOMPILED_SOURCE.txt` 只保留 6 个 PPR 协议类，**不含 NFC 类**——历史上"分析过但没落盘、也没移植"。

### 可行性提示（不是简单照搬）

安卓版的 NFC 是「**用手机读打印机上的 NFC Tag → 拿到连接信息 → 唤醒 App 并自动连接**」。HarmonyOS 的 NFC 能力主要是卡模拟/读卡（`@ohos.nfc.tag`），**没有 Android 的 Android Beam / NDEF 推送唤醒机制**，也无法像安卓那样通过触碰直接拉起并传参。因此：
- 若目标是"碰一碰连接"，需要用鸿蒙的 **NFC 标签读取能力**（`@ohos.nfc.tag` + `NFC_CARD_EMULATION` 等）自行实现，且**依赖打印机 NDEF 标签内容格式**（需实机读取标签确认）。
- 若打印机标签里只是 Wi‑Fi 配网信息，可退化为"读标签 → 显示 SSID/密码 → 引导配网"，体验弱于安卓。
- 结论：**这是功能缺口，但属于"需要真机 NFC 标签数据 + 重新设计"的移植，不是加几行代码能补齐**。

---

## 二、代码 Review 发现（按严重程度）

### 高

| # | 文件:行 | 问题 |
| --- | --- | --- |
| H1 | `PrintPage.ets:67-69, 204-207, 419-423` | **残留"临时诊断行"**——注释明确写"稳定后移除"，但 UI 上仍显示 `[诊断] dark=… 存储=… 模式=…` 与 `[状态字节] …` 两行。与上一轮"删除主题页诊断文字"的意图一致，此处是遗漏。测试只覆盖了 ThemePage，未覆盖 PrintPage。 |

### 中

| # | 文件:行 | 问题 |
| --- | --- | --- |
| M1 | `SettingsPage.ets:45-49, 127` | **自动关机设置无效**：`pickAutoOff()` 仅 `showToast`，不写入任何 AppStorage/持久化；列表显示值写死 `'10 分钟'`，用户切换后不更新。属"能点但没用"的假设置。 |
| M2 | `PhotoEditPage.ets:157` + `ComposePage.ets:216-221` | **条件性双水印**：`confirm()` 把 `dateStampMode` 写成全局且图已烧录日期；若编辑页返回来源是 compose，合成时又按 `dateStampMode` 再叠加一次。PrintPage 用 `stamped` 字段规避了此问题，ComposePage 缺少同等防护。 |
| M3 | `PrintAlbumPage.ets:272`（+ `Index.ets:138-139`） | **来源页丢失**：内置相册从「维护」页进入，但返回硬编码 `settings`，用户被丢到打印设置页而非维护页。 |
| M4 | `PrintAlbumPage.ets:56-62/134-181`、`PhotoEditPage.ets:44-50/90-117` | **在途异步 PixelMap 泄漏**：销毁时释放了当前 PixelMap，但未作废已发出的 `loadThumbs`/`openFull`/`refreshPreview` 请求；回调在组件销毁后仍写入新 PixelMap，此后无人释放。 |

### 低

| # | 文件:行 | 问题 |
| --- | --- | --- |
| L1 | `SettingsPage.ets:20, 29-32` | `openModel()` 为死代码（无调用），`modelReturn='settings'` 写入永远不生效。 |
| L2 | `SettingsDrawer.ets`（整文件，366 行） | 该组件已不被 Index 挂载，为迁移遗留死代码；内部还残留旧文案 `APP版本：1.0.20（鸿蒙版）`（L331）、`openDoc` 不设 `webReturn`（L101-105）、自动关机误跳维护页（L224-231）。建议整体删除以免误导。 |
| L3 | `GeneralSettingsPage.ets:248`、`AlbumPickerPage.ets:201/265/302`、`PrintAlbumPage.ets:280-281` | 硬编码颜色（`#7B9CE8`、`#33E60012`、`#FFF8E1/#B08900` 等）未走 `ThemeHelper`，暗色主题一致性差。 |
| L4 | `WifiPage.ets:4,7-8`、`MaintenancePage.ets:4,7-8` | `hilog`/`TAG`/`DOMAIN` 导入后未使用，死代码。 |
| L5 | `ThemePage.ets:68`、`AboutPage.ets:40` | NavBar 未设 height（默认 48），而 Settings/GeneralSettings 为 52，标题栏高度不统一。 |
| L6 | `README.md:162` | 「除固件升级外，均已与安卓版对齐」表述不准确——NFC 明确未移植。 |

---

## 三、结论与建议

1. **NFC 确实漏了**，但无法照搬：安卓靠 NDEF 触碰唤醒，鸿蒙无对等机制，需读打印机 NDEF 标签数据后重新设计；建议作为独立需求，先取得真机标签内容。
2. **优先修复**：H1（诊断行，与既有需求冲突）、M1（假设置）、M3（返回错页）——都是低成本、确定性的缺陷。
3. **次优先**：M2 双水印、M4 PixelMap 泄漏（需结合真机路径与生命周期确认）。
4. **清理项**：L1/L2/L4 死代码建议删除；L3/L5 统一到 `ThemeHelper` 与统一 NavBar 高度；L6 修正 README 表述。
5. **整体质量**：主题状态机、通知权限、设备发现去重、返回栈等核心链路实现扎实，测试覆盖较完整；问题集中在"迁移遗留"与"交互细节"，无架构性缺陷。

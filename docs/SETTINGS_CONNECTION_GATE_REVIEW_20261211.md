# 设置域「连接门槛 / 下发时机」专项审查（2026-12-11）

> 触发：用户反馈「观察到多了一个色带提醒的设置，这是原有功能吗，如果是你新做的你是怎么判断的；另外原版中很多设置比如清洁模式、自动关机等等，都需要连接打印机后才可以，否则直接提醒请先连接打印机，审查一下我们当前实现哪些配置是对齐的，哪些是持久化后连接打印机时才下发的」。
>
> 方法：以 `activity_printer_settings.xml`（设置侧栏 17 项）为全量清单，逐项对照 `MainActivity.onClick` 的入口拦截、各 Setting Activity 的下发时机，再对照鸿蒙 `SettingsPage / WifiPage / CleanModePage / ColorBandRemindPage / AddDatePage / MaintenancePage / Index / ConnectPrinterPage / SettingsStore` 的当前实现。**结论只写有源码行号支撑的判断。**

---

## 一、色带提醒：是不是原有功能？我当时怎么判断的？

### 1.1 源码里确实存在这个功能（不是凭空造的页面）

| 证据 | 位置 |
|---|---|
| Activity 类 | `ui/setting/ColorBandRemindActivity.java`（102 行） |
| 布局 | `res/layout/activity_save_number_pictures.xml` |
| 菜单项 | `activity_printer_settings.xml:37-39` `ribbon_reminding_layout` / `@string/ribbon_reminding` |
| 中文文案 | `values-zh-rCN/strings.xml`：`ribbon_reminding` = `剩余色带提醒设置`、`ribbon_reminding_title` 同值、`leftover_printed_remind` = `（请及时更换色带）`、`ribbon_reminding_Zero` = `色带即将耗尽，请及时更换色带！` |
| 业务数据 | `ShareDataLocal.getColorBandRemine()` / `getPrintedPhotosNumber()` / `setColorBandRemine()` / `setPrintedPhotosNumber(0)` |
| 打印流程真实使用 | `PrintActivity:1168`、`Print2Activity:1486`、`Print2ProActivity:1573` 弹 `ribbon_reminding_Zero` |
| 入口分支 | `MainActivity:1143-1149` `case R.id.ribbon_reminding_layout → ColorBandRemindActivity` |

第三批新建 `ColorBandRemindPage.ets` 时，判断依据就是上面这张表：**Activity + 布局 + strings.xml 文案 + MainActivity 入口分支都存在**。这一点站得住。

### 1.2 但我漏看了两处关键事实 —— 这是偏差

**偏差 A：该菜单项在源码里是恒隐藏的死入口。**

```
activity_printer_settings.xml:37
<RelativeLayout android:id="@id/ribbon_reminding_layout" ... android:visibility="gone" ...>
```

- 全布局仅两项带 `visibility="gone"`：`ribbon_reminding_layout` 与 `update_layout_roll`。
- `update_layout_roll` 在 `MainActivity:805-809` 有 `setVisibility(0)` 按条件置可见。
- `ribbon_reminding_layout` 在 `MainActivity` 全文**只有两处引用**：`:366 setOnClickListener(this)`、`:1143 onClick 分支`，**无任何 `setVisibility(0)`**。
- `MainActivity.onResume():435-488` 的可见性控制只涉及 `cleanModeLayout / mobileDeviceLayout / helpLayout`（一代机显示、二代机隐藏），不含色带项。

→ 源码结论：**正常用户在设置侧栏看不到「剩余色带提醒设置」**，`ColorBandRemindActivity` 是保留但无可见入口的遗留页。我把它做成常驻可见的菜单项，属于「把隐藏入口当常规入口复刻」。

**偏差 B：页面内多了一次协议读序列号。**

- 源码 `:46` 是 `this.binding.printerNumber.setText(MainActivity.serialNumber)`，显示**连接时已缓存的静态序列号**，整页纯 `ShareDataLocal`，无 `isConnecting` 判断、无任何命令下发。
- 鸿蒙 `ColorBandRemindPage.aboutToAppear()` 调 `discovery.getPrinterInfo()` 即时发 `Get_Printer_Info_Request` 读序列号 → 多了一次源码不存在的协议交互。

---

## 二、源码里各设置项的「连接门槛」全量清单

拦截文案：`toast6` = `请先连接打印机`（`MainActivity` 入口统一 `Toast.makeText(..., R.string.toast6, 0)`）；`toast78` 同为 `请先连接打印机`（固件分支）；`toast42` = `请连接打印机，再进行设置`（AutoPoweroffSetting 页内）；`toast47` = `打印机未连接`（RouteSettingsActivity 配网失败）。

| # | 设置项（布局 id） | 入口拦截（`MainActivity.onClick`） | 页面内 / 下发时机 |
|---|---|---|---|
| 1 | `auto_power_off_layout` 自动关机设置 | `:1019-1028` **`!isConnecting` → toast6，return，不进页** | `AutoPoweroffSetting:83` 未连接禁用开关 + `disconnectText`；`:175` 确认时 `mPhPrinterManager.setAutoPowerOffTime(...)` **即时下发**；完成 `toast43`「设置完成」 |
| 2 | `clean_mode_layout` 清洁模式 | `:1030-1036` **`!isConnecting` → toast6，return** | `CleanModeActivity:76 CleanStep()` 走 4 步引导，第 4 步经 `mPHPrinterManager` 下发清洁命令（`CleanCallBack`），完成 `toast44` |
| 3 | `wifi_setting_layout` 打印机 Wi-Fi 热点设置 | `:1207-1211` **`!isConnecting` → toast6，return** | `WifiSettingsActivity` 点保存 `modifyPrinterSecurityInfo`（mode=0 带 SSID/密码，密码仅 0/5/13 位） |
| 4 | `router_setting_layout` 路由器模式设置 | `:1151-1163` **一代** `!isConnecting` → toast6；**2Pro 无拦截**（BLE 配网） | 点配网按钮下发 `Configure_Infra_NetWork_Setting_Request`（mode=1）；`route_info` 本地存历史 SSID/密码 |
| 5 | `ribbon_reminding_layout` 剩余色带提醒 | **布局 `gone` 恒隐藏**；分支 `:1143-1149` 仍有 **`!isConnecting` → toast6** | 纯本地 `ShareDataLocal`；显示 `MainActivity.serialNumber` 缓存值；无下发 |
| 6 | `update_layout` 固件更新 / `update_layout_roll` 固件降级 | `:1270-1308` **`!isConnecting` → toast78，return** | 需官方固件包；鸿蒙已标注「需官方固件包，暂未开放」 |
| 7 | `add_date_setting_layout` 照片增加日期设置 | `:1016-1017` **无拦截**，直接 `startActivity(AddDateActivity)` | `AddDateActivity:130-136` **纯本地**：`setDateFormat / setDateTextPosition / setDateTextColor` 写 `ShareDataLocal`，打印时作水印参数 |
| 8 | `clear_cache` 清理缓存 | `:1038` **无拦截** | `cleanCacheDialog()`，`toast7`「是否清除缓存？」 |
| 9 | `i2_layout` 富士自动修正开关 | 本地 `SwitchButton`，无拦截 | 写 `I2SharedPreference`，`PhotoPreviewActivity` / `PrintActivity` 读取 |
| 10 | `user_layout` 用户体验计划开关 | 本地开关，无拦截 | 本地 |
| 11 | `switch_printer_layout` / `switch_printer_type_layout` | 无拦截（本来就是去连接/选机型） | — |
| 12 | `help_layout` / 6 个 `textview_*` 文档入口 | 无拦截 | `WebviewActivity` 本地 HTML |
| 13 | `mobile_device_layout`（NFC 设置） | 无拦截；`onResume` 二代机隐藏 | 跳系统 NFC 设置（用户已明确跳过） |

**关键结论（回答「哪些是持久化后连接打印机时才下发的」）：**

> 源码 **不存在**「未连接时把设置持久化、等连上打印机再补发」这一机制。
> - 凡是**需要打印机执行**的设置，一律是**入口级硬拦截**：未连接直接弹 `toast6` 并 `return`，根本不允许进设置页，也不产生任何待下发值。
> - 只有**纯本地偏好**会持久化（日期三项、I2 开关、色带统计、配网历史 SSID/密码、份数/水印/光面绒面等），它们不是「补发给打印机」，而是在**打印/配网那一刻作为参数随命令使用**（`AddDateActivity` 的水印、`PrintActivity` 的 `issavepicture`、`RouteSettingsActivity` 的 `route_info`）。

---

## 三、鸿蒙当前实现逐项对照

| 设置项 | 鸿蒙落点 | 未连接时行为 | 下发时机 | 判定 |
|---|---|---|---|---|
| 清洁模式 | `SettingsPage:294-305` → `CleanModePage` | `if (!isConnected) showToast(TOAST6_CONNECT_FIRST); return` | 进页第 4 步 `discovery.runCleanMode()` | ✅ **对齐**（唯一做了入口硬拦截的项） |
| 自动关机 | `SettingsPage:89-123` `pickAutoOff → applyAutoOff` | **不拦截**，直接改 `autoOffSec` 并弹自造文案 `'已保存，连接打印机后生效：' + label` | 仅「已连接」分支才 `openSession + setAutoPowerOff` | ❌ **未对齐**（详见 §4） |
| 打印机 Wi-Fi 热点设置 | `SettingsPage:236-241` → `WifiPage` | 入口无拦截 | 进页后点「Wi-Fi设置」才 `configure()`，内部 `openSession` 失败 → `TOAST6_CONNECT_FIRST` | △ **时机后置**：源码在入口拦，鸿蒙在按钮处才拦 |
| 路由器模式设置 | `SettingsPage:242-247` → `WifiPage(isRouter)` | 入口无拦截（一代也应 toast6） | 同上，失败 → `TOAST_PRINTER_NOT_CONNECTED`（toast47） | △ **同上**，且一代/二代未分流 |
| 剩余色带提醒 | `SettingsPage:288-293` → `ColorBandRemindPage` | **入口常驻可见 + 无拦截** | 进页 `getPrinterInfo()` 额外读序列号 | ❌ **双重偏差**（§1.2） |
| 照片增加日期设置 | `SettingsPage:281-287` → `AddDatePage` | 无拦截 | `AddDatePage` 写 `dateFormat/datePosition/dateColor` 落盘 → `PrintPage:300-306` 渲染水印 | ✅ **对齐**（源码本就无门槛、纯本地） |
| 清理缓存 | `SettingsPage:322-327` | 无拦截 | 本地对话框 / `clearCache()` | ✅ **对齐** |
| 固件更新 / 降级 | 跳 `maintenance` 并标注「暂未开放」 | 无 toast78 拦截 | 未实现 | △ 已知边界（需官方固件包），但门槛提示缺失 |
| 富士自动修正开关 | `SettingsPage:329-339` `fujiAutoFix` | 无拦截 | 本地；`PrintPage:299 opt.autoEnhance` | ✅ 语义对齐（注：第四批另建了 `I2Switch` 五套开关，与 `fujiAutoFix` 存在两套数据源，建议后续统一） |
| 连接打印机 / 添加打印机 / 机型选择 / 帮助 / 文档 | 各入口 | 无拦截 | — | ✅ 对齐 |

---

## 四、最严重的问题：一句「连接后生效」是空头承诺

`SettingsPage.applyAutoOff():104-109` 在未连接时把值写进 `autoOffSec`（`@StorageLink` → `SettingsStore` 持久化），并提示 `已保存，连接打印机后生效：<label>`。但全工程**没有任何「连接成功后重放待生效设置」的逻辑**：

- `Index.onConnectedChanged():244-262`：连接成功只做 `readCurrentSsid()` 记录热点 SSID + 重启 `connGuard` 轮询定时器，**不读取 `autoOffSec`、不调 `setAutoPowerOff`**。
- `ConnectPrinterPage.afterConnected():50-...`：只按 `pendingMode` 做选图页分流（`pickerMax / pickerReturnPage / pickerTitle`），**不下发任何设置**。
- `SettingsStore` 中 `autoOffSec` 默认值 `600`，仅作为 UI 显示值（`MaintenancePage:232-235`）与 `MaintenancePage.setAutoOff()` 的即时下发结果保存。

→ 用户若在未连接时改自动关机，**该值永远不会下发到打印机**，且 `applyAutoOff` 里的 `'已保存，连接打印机后生效：'`、`'自动关机已设置：'` 都是自造文案，源码对应位置是 `toast6`「请先连接打印机」/ `toast42`「请连接打印机，再进行设置」/ `toast43`「设置完成」。这同时违反了「所有交互提示逐字取自 strings.xml」的既定约束。

> 补充：`MaintenancePage:101/119/136` 的 `'清洁指令已执行，等待打印机完成'`、`'卡纸恢复指令已执行'`、`'打印机已复位'`，以及 `readStatus()` 的 `'正在读取打印机状态…'` 同属自造状态文案，建议一并按源码 toast 收敛。

---

## 五、偏差汇总

| 级别 | 问题 | 源码依据 | 当前实现 |
|---|---|---|---|
| P0 | 「剩余色带提醒设置」被做成常驻可见入口，源码是恒隐藏死入口 | `activity_printer_settings.xml:37 visibility="gone"`；`MainActivity` 无 `setVisibility(0)` | `SettingsPage:288-293` 常驻 `RowItem` |
| P0 | 自动关机未连接时既无 toast6 硬拦截，「连接后生效」又永不重放，等于设置丢失 | `MainActivity:1019-1028`；`AutoPoweroffSetting:83/175` | `SettingsPage:104-109` |
| P1 | Wi-Fi 热点设置 / 路由器模式（一代）缺入口 toast6 硬拦截 | `MainActivity:1207-1211`、`:1151-1156` | 仅 `WifiPage.configure()` 内 `openSession` 失败才提示 |
| P1 | 色带提醒页多了一次 `getPrinterInfo()` 协议读序列号 | `ColorBandRemindActivity:46` 显示 `MainActivity.serialNumber` 缓存 | `ColorBandRemindPage.readSerial()` |
| P1 | 固件更新/降级缺 `toast78`「请先连接打印机」门槛 | `MainActivity:1270-1308` | 直接跳维护页 |
| P2 | 设置域多处自造提示/状态文案 | `toast6/42/43/44/47/78` | `applyAutoOff`、`MaintenancePage` 状态串 |
| P2 | `fujiAutoFix` 与 `I2Switch` 五套开关双数据源 | `I2SharedPreference.java` | 待统一 |

## 六、建议修复顺序（待用户确认后执行）

1. **P0-a**：按源码隐藏「剩余色带提醒设置」入口（或保留页面但去掉常驻菜单项）；`ColorBandRemindPage` 去掉 `getPrinterInfo()`，序列号改读连接时缓存值。
2. **P0-b**：自动关机按 `MainActivity:1019` 加入口 `toast6` 硬拦截；删除「已保存，连接打印机后生效」空头承诺；已连接走 `MaintenancePage.setAutoOff()` 同款即时下发；提示统一 `toast6/toast42/toast43`。
3. **P1**：`WIFI_MODE_SETTINGS` 入口加 `toast6`；`ROUTER_MODE_SETTINGS` 按一代/2Pro 分流（一代 `toast6`、2Pro 不拦）；固件两项加 `toast78`。
4. **P2**：自造文案收敛到 `PrinterText` 源码常量；`fujiAutoFix` 与 `I2Switch` 数据源统一。
5. 断言补 H48+ 锚定 `visibility="gone"` 与 `toast6` 拦截点 → 三套件 → 编译冒烟 → 升版 → 提交 → 交付。

## 七、执行结果（v0.0.31）

用户指令「全部按源码修，杜绝一切自造文案，口头承诺，空实现」，上述 5 批**全部执行完毕**：

1. 色带提醒入口按源码隐藏；`ColorBandRemindPage` 删 `getPrinterInfo()`，序列号改读 `printerSerial` 缓存。
2. 自动关机加 `toast6` 入口硬拦截；删除「已保存，连接打印机后生效」空头承诺，改即时下发 + `toast43`。
3. Wi-Fi 热点 / 路由器模式（一代）/ 清洁模式 / 固件入口补齐门槛或按可见性收敛；移除固件更新等空实现入口。
4. 交互提示、状态、进度、报错、对话框、按钮文案全部锚定 `strings.xml`；删除鸿蒙工具能力 11 条自造反馈 Toast；统一 I2 单数据源。
5. H48–H50 断言 + 旧断言重写；三套件 252/98/78 全绿；两次编译冒烟成功；升版 0.0.31。

详见 `docs/FULL_SOURCE_COMPLIANCE_AUDIT.md` 的 v0.0.31 章节。

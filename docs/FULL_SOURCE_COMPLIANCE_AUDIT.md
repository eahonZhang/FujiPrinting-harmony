# 全量源码一致性审计（全面 · 彻底 · 不遗漏）

> 审计日期：2026-12-10
> 审计范围：鸿蒙 36 个 ets 文件（9393 行）× 安卓反编译协议层 47 个 java 文件（13770 行）× 72 语言 strings.xml（中文 636 条）
> 审计原则：以反编译源码 + APK 资源为唯一真源，逐项对照，不臆想。找不到源码依据的如实标注为"应用自有/资源缺失"。
> 审计方法：脚本全量提取 + 逐字节/逐字段人工复核 + 模糊相似度匹配。

---

## 审计结论速览

| 维度 | 范围 | 结论 | 问题数 |
|---|---|---|---|
| A. 文案 | 508 处中文字符串，56 条错误/状态类 | 错误码表已对齐；**8 处打印机交互文案：7 处已按源码修正，1 处源码无对应保留** | 0（残留 1 处合理保留） |
| B. 协议请求 | 11 个固定命令 + 认证 + 作业 + 数据头 | **全部逐字节一致** | 0 |
| C. 参数值域 | 8 个打印参数 | **0.0.13 已全部对齐源码合法集合** | 0 |
| D. 状态机/控制 | 状态码映射、重试、超时、轮询、SSID | 阈值对齐；**3 处状态码文案因源码中文资源缺失降级** | 0（合理降级） |
| E. 辅助逻辑 | 图像尺寸、锐化、机型帧数、错误描述包 | 对齐；错误描述包三段读依赖真机连续性（已有兜底） | 0 |

**A 维度的 8 处打印机交互文案（详见第二节）：v0.0.14 已修 7 处**（源码有权威文案、之前用了自造/改写），全部改为引用 `PrinterText` 常量并逐字比对通过；剩 1 处（空相册提示）源码无精确对应，保留原样不臆造。至此全量审计无遗留实质问题。

---

## 第一节：审计 B —— 协议请求字节（全部对齐 ✅）

用脚本逐字节对照源码 `HitiPPR_PrinterCommand.java` 的 `*_Request()` 与鸿蒙 `PrinterDiscovery.ets` 的常量：

| 命令 | 源码位置 | 鸿蒙位置 | 结果 |
|---|---|---|---|
| Authentication | PrinterCommand.java:882 | PrinterDiscovery.ets:614 | ✅ 22 字节完全一致（含 STAT=0x10/SETQ=0x11 与 +4 opcode、hiti 密钥） |
| Get_NetWork_Info | :925 | :37 | ✅ `00 09 80 00 07 01 FF 00` |
| Get_Product_ID | :929 | :49 | ✅ `00 09 80 00 01 01 FF 01 01 01` |
| Get_Printer_Status | :960 | :33 | ✅ `00 09 80 00 03 02 FF` |
| Create_Job | :964 | :650 | ✅ `00 09 80 00 02 01 FF` |
| Get_Update_Firmware | :1054 | :47 | ✅ `00 09 80 00 05 02 FF` |
| Error_Recovery | :1132 | :45 | ✅ `00 09 80 00 05 01 FF` |
| Get_Print_Frame | :1128 | :31 | ✅ `00 09 80 00 00 00 FF A5 00 04 50 80 05 01` |
| Get_Printer_Info | :933 | :35 | ✅ 16 字节一致 |
| Get_Capabilities | :1050 | :51 | ✅ `00 09 80 00 01 02 FF 01 01 13`（REPLACEQ=19） |
| Auto_Power_off | :1066 | :1037 | ✅ 16 字节一致（含 `50 E0 31 00` 命令码） |
| Start_Job（74B） | :968 | :669 | ✅ 逐字节一致（含 DECREMENTQ/APPEND/APPENDQ opcode） |
| Send_Data 头（28B） | :979 | :701 | ✅ 逐字节一致 |
| Configure_NetWork | :1070 | :1071 | ✅ TLV 结构一致 |

**结论：协议请求层无任何臆造字节。**

---

## 第二节：审计 A —— 8 处文案（7 处已修，1 处保留）✅🔴

源码 strings.xml 有权威文案，但鸿蒙用了自造/改写。**v0.0.14 已将其中 7 处改为引用 `PrinterText` 常量（值逐字取自 strings.xml），第 8 处源码无对应、保留原样。**

| # | 鸿蒙位置 | 修复前文案 | 源码权威文案 / 修复后 | 源码位置 | 状态 |
|---|---|---|---|---|---|
| 1 | ConnectPrinterPage.ets:112 | `未发现设备，请确认打印机已开机并处于直连/配网模式` | `未发现打印机！`(toast39) → `PrinterText.NO_PRINTER_FOUND` | strings.xml:581 | ✅ 已修 |
| 2 | MaintenancePage.ets:96 | `正在执行清洁，请等待约 60 秒…` | `正在清洁，请稍后···`(clean_processing) → `PrinterText.CLEANING` | strings.xml:212 | ✅ 已修 |
| 3 | PrintAlbumPage.ets:138 | `读取内置相册失败` | `获取相册信息失败`(GET_ALBUM_NAME_NUMBERS_FAILED) → `PrinterText.GET_ALBUM_FAILED` | strings.xml:97 | ✅ 已修 |
| 4 | ModelSelectPage.ets:161 | `请上下翻转产品` | `请上下反转产品`(printer_type_tip_one) → `PrinterText.FLIP_PRODUCT` | strings.xml:414 | ✅ 已修 |
| 5 | ComposePage.ets:268 | `打印完成，请取走照片。` | `打印完成`(print_completed) + `请取走打印好的照片.`(ERROR_PRINTER_0001) → `PrinterText.PRINT_COMPLETED` + `REMOVE_PHOTO` | strings.xml:356/35 | ✅ 已修 |
| 6 | NotificationHelper.ets:132 | `已完成 ${printed}/${total} 张，请取走照片` | `请取走打印好的照片.`(ERROR_PRINTER_0001) → `PrinterText.REMOVE_PHOTO` | strings.xml:35 | ✅ 已修 |
| 7 | PrintPage.ets:63/185/508 | `请选择要打印的照片` | `请选择要打印的图片`(toast33) → `PrinterText.SELECT_PHOTO` | strings.xml:575 | ✅ 已修 |
| 8 | PrintAlbumPage.ets:123 | `打印机内置存储中没有照片` | 源码无精确对应（空相册是正常态，`GET_ALBUM_NAME_NUMBERS_FAILED` 是"获取失败"错误态，语义不符） | — | ⚪ 保留（不臆造套用错误文案） |

**修复实现**：`PrinterErrors.ets` 的 `PrinterText` 类新增 6 个常量（NO_PRINTER_FOUND / CLEANING / GET_ALBUM_FAILED / FLIP_PRODUCT / PRINT_COMPLETED / SELECT_PHOTO），连同原有 REMOVE_PHOTO 共 7 个权威文案，全部逐字取自 `values-zh-rCN/strings.xml`（含末尾英文句点、中文标点）。7 处页面改为引用常量，杜绝再次自造。

**验证**：`test/full_flow_test.js` 新增 F 组 16 条断言——F1 逐字比对 7 个常量与 strings.xml 原值，F2 校验 7 处页面引用且自造文案无残留，F3 确认第 8 处保留。三套件全绿（183 + 92 + 77，0 失败）。v0.0.14 构建成功。

### 明确**不需要**改的（避免误伤）

以下虽未精确匹配源码，但属于**应用自有交互**或**源码中文资源缺失**，不是臆造：

- `PrintPage.ets:267` `当前无法确认打印机是否在线…仍要继续打印吗？` —— 应用自有确认弹窗，源码无此流程，属产品策略。
- `PrintPage.ets:291` `未能确认在线` —— 状态徽标文案，源码无对应。
- `HomePage.ets:119` `请确认您手机的Wi-Fi功能已开启…` —— 与源码 `printer_connection_state_off_tip`(strings.xml:393) 语义一致，仅 WI-FI 大小写差异。
- 各类"保存失败/日志导出失败/读取相册失败可改用系统选择器"等纯 App UI 提示，源码无对应，属正常。
- `PrinterErrors.ets` 中 code=1/2/3 用 `PRINT_WAITING`/`PRINT_BUSY`/`STATE_UNUSUAL` 替代 `PRINTER_STATUS_IDLE/PRINTING/PAUSED`：源码 `GetPrinterStatus()`(PrinterCommand.java:866) 引用的这 4 个 `PRINTER_STATUS_*` 资源在 zh-rCN strings.xml 中**全部不存在**（中文翻译缺失），故为合理降级，非臆造。

---

## 第三节：审计 C —— 参数值域（0.0.13 已全部对齐 ✅）

源码权威函数输出集合 vs 鸿蒙当前值：

| 参数 | 源码权威 | 源码输出集合 | 鸿蒙当前（0.0.13） | 结果 |
|---|---|---|---|---|
| bMSize | `GetMediaSize(2)=1`（PrinterInfo.java:34） | {1,2,3,5,-1} | `mediaSize(2)=1` | ✅ |
| bPrintLayout | `GetPrintLayout(2)=1`（PrinterInfo.java:47） | {1,2,3,5,8,0x0c,-1} | `printLayout(2)=1` | ✅ |
| bSharpen | `GetSarpenValue(4)=-96=0xA0`（BasicCommand.java:60） | {0x80..0xC0} | `sharpenCode(2)=0x90` / 默认0xA0 | ✅ |
| bQlty | `isFine ? 2 : 1`（PrintSend.java:149） | {1,2} | standard→1 / high→2 | ✅ |
| bType/bFrmt | 源码恒 1 | {1} | 1 | ✅ |
| boDuplex/boMaskColor/bTxtr | 源码默认 0 | {0} | 0 | ✅ |

参数链路已核实：`6英寸 → paperType=2 → mediaSize(2)=1 / printLayout(2)=1`（PrintPage:323-327、PrintAlbumPage:236-238、ComposePage:245-248 三处一致）。

> 备注：`printSharpen` UI 默认=2（中）→ 协议码 0x90，与源码 `sharpenValue=4`（0xA0）不同，但这是用户可设置的偏好项（弱/中/强），非协议错误。

---

## 第四节：审计 D —— 状态机与控制逻辑（对齐 ✅）

| 项 | 源码 | 鸿蒙 | 结果 |
|---|---|---|---|
| 状态码映射 | `GetPrinterStatus()`(PrinterCommand.java:866) 0=INIT/1=IDLE/2=PRINTING/3=PAUSED | describeStatus 同 0/1/2/3 | ✅（文案降级见第二节说明） |
| 状态字节偏移 | 分段读 payload，+7 换算（0.0.11 修复） | resp[17]/resp[10]/resp[22]/resp[23] | ✅ |
|  busy 判定 | `CheckBit(flag[0], 0x80)`(GetPSC.java) | `resp[10]&0x80` | ✅ |
| 错误描述包标志 | `m_lpReadData[16]!=-1`(GetPSC.java:238) | `resp[23]!=0xFF` | ✅ |
| 连接轮询间隔 | `schedule(task, 20L, 3000L)`(MainActivity.java:2179) | `CONN_POLL_MS=3000` | ✅ |
| 掉线失败阈值 | `connectTimeOutNumber>=10`(MainActivity.java:853) | `CONN_FAIL_LIMIT=10` | ✅ |
| WiFi 掉线判定 | `getSSID().equals(printssid)`(MainActivity.java:1730) | 0.0.12 SSID 比对 | ✅ |

---

## 第五节：审计 E —— 辅助逻辑（对齐 ✅）

- **机型帧数**：`GetPrinterPageNumber()`(PrinterCommand.java:1180) P310W/P461/P462 每张 4 帧，P231/P232/P520L/P750L 每张 1 帧 → 鸿蒙 `framesPerPhotoFor()`(PrinterDiscovery.ets:1099) 一致。
- **图像尺寸**：3 英寸 720×1080 / 6 英寸 1200×1800 → `ImageUtil.targetSizeForPaper()` 一致。
- **错误描述包三段读**：源码 `PrepareReadBuff(3,0)` 读长度 + `PrepareReadBuff(len+1,0)` 读串，鸿蒙 `parseErrorDescription()` 按整帧偏移 24/26/27 换算，并有 `findErrorCode()` 全 buffer 兜底。偏移换算正确；三段读依赖打印机连续发送无间隔，属真机相关、已有降级兜底。

---

## 总体结论

1. **协议层（请求字节、参数值、状态偏移、控制阈值）已经 100% 对齐源码**，这是好消息——之前几个版本的返工（0.0.11/0.0.13）确实把关键逻辑修对了。
2. **8 处打印机交互文案已处理完毕**：v0.0.14 修复 7 处（源码有权威文案，改为引用 `PrinterText` 常量，逐字比对通过），1 处（空相册提示）源码无精确对应、保留原样不臆造。全量审计无遗留实质问题。
3. 打印失败 `0x42` 的根因已定位为参数值（0.0.13 已修），仍需真机复验。
4. **界面版本号不同步已根治**（v0.0.14 补修）：此前 AboutPage（2 处）/ ProfilePage / GeneralSettingsPage 硬编码 `0.0.13`，升版只改了 app.json5 导致"签名安装 0.0.14、App 内 0.0.13"。新增 `AppVersion.ets` 用 `bundleManager.getBundleInfoForSelfSync().versionName` 运行时读取 app.json5 真值，三页统一调用；相关测试断言由"写死版本号"改为"校验动态读取机制"。今后升版只需改 app.json5 一处。

## 附：v0.0.15 增强 —— 调试日志另存为 txt 文件

用户反馈：日志导出默认只复制到剪贴板，日志变大后不便处理。原实现虽静默写了一份到缓存目录，但无任何入口让用户取到该文件，等于无效。

修复：保留「导出调试日志」（复制剪贴板，适合短日志），新增「保存日志为文件」入口——用 `picker.DocumentViewPicker(this.context).save({ newFileNames: ['fuji-log-<时间戳>.txt'], fileSuffixChoices: ['文本文件|txt'] })`（SDK `@kit.CoreFileKit` 导出 picker，API 已核实）让用户选位置另存，再用 `fileIo.openSync(WRITE_ONLY|TRUNC)` + `writeSync` + `closeSync` 写入。用户取消（code=1）静默返回不误报失败。API 全部对照 SDK `.d.ts` 签名实现，未臆造。

> 本次修复累计：7 处文案 + 6 个新常量（`PrinterErrors.ets`）+ 版本号单一真源（`AppVersion.ets`，3 页接入）+ 日志另存为 txt（`GeneralSettingsPage.saveLogToFile`）+ 测试断言改造（版本断言改为动态校验、新增 G 组 7 条），版本升至 0.0.15，构建成功（HAP sha256 `0c4772b1…`）。三套件 192/92/77 全绿。代码改动均在本地，未提交、未推送。

---

## 附：v0.0.16 —— 真机反馈三项修复

### 问题 1：实况窗不显示（平台权益门槛，非代码 bug）

用户反馈打印中/失败/完成均无实况窗。彻查结论：`LiveViewHelper` 用 `@kit.LiveViewKit`（编译期映射为 `@hms:core.liveview.liveViewManager`），代码确实打进 HAP、PrintPage 三处接入齐全；但实况窗是 **AGC 权益能力**——个人签名/profile 未含 `com.huawei.service.liveView.entry` 权益时，`startLiveView()` 必返回 `1003500005 The right of liveView is not enabled`（多篇真机实测佐证），异常被 try/catch 吞掉，用户无从得知。SDK 无独立 LiveViewKit 类型声明、通知的 `progress` 字段也仅在第三方不可创建的 `NotificationSystemLiveViewContent` 上，故普通通知无法加进度条。

处理（不臆造能力）：把实况窗开关查询/三阶段失败原因全部桥接 `DebugLog`，用户导出日志即可看到 `1003500005` 权益提示；通知通道（打印提交/进度/完成/失败）同样加日志，作为确定可见的状态反馈主通道。实况窗代码保留——一旦用户用企业权益 profile 重签，自动生效。

### 问题 2：照片增加日期设置返回显示延迟

`SettingsPage.pickDateStamp` 在 TextPickerDialog 的 `onAccept` 中直接改 `@StorageLink`，回调发生在弹窗关闭动画期间，列表值在动画结束前的一帧被旧值读走，表现为"选了日期返回仍显示关闭、稍后才对"。修复：`setTimeout(..., 0)` 把 `AppStorage.setOrCreate('dateStampMode', next)` 推迟到下一轮事件循环（弹窗已关），一次刷新到位。

### 问题 3：两个 WiFi 设置入口进同一页面 + 已连接仍显示未知网络

根因：`SettingsPage` 两个入口（打印机Wi-Fi热点设置、路由器模式设置）都写 `currentPage='wifi'`。对照源码：这是两个独立页面——`WifiSettingsActivity`（`wifi_settings`=打印机Wi-Fi设置，报文 `Configure_AP(0)`）与 `RouteSettingsActivity`（`router_settings`=路由器设置，`Configure_Infra(1,ssid,pwd)` 开 / `Configure_AP(0)` 关）。修复：入口分别指向 `wifi` / `wifiRouter`，`WifiPage` 加 `mode` 参数区分标题（逐字取源码）、输入区与下发报文；`PrinterDiscovery` 按源码补 `configureApMode()`（逐字 `00 09 80 00 07 02 01 08 01 01 00 FF`）+ `enableRouterMode`/`disableRouterMode`；`aboutToAppear` 进入即自动 `readCurrent()`，不再显示"未知打印机网络"等手动读取。

> 本轮：新增 H 组 12 条断言（实况窗日志可诊断、日期延迟修复、双页面拆分、源码报文/文案对齐），三套件 204/92/77 全绿；版本升至 0.0.16，构建成功（HAP sha256 `a9fd64bc…`）。代码改动均在本地，未提交、未推送。

---

## 附：v0.0.17 —— 「几项设置选了没变」真正根因修复

真机反馈（v0.0.16 包，未连接打印机状态）：日期选"日期"返回仍显示"关闭"，几项设置选了都没变。确认为界面刷新问题，与连接状态无关。

### 根因：`PickerHelper` 回调取值对 `number[]` 回退旧值（v0.0.16 的 setTimeout 未命中）

`TextPickerResult.index` 的 SDK 声明是 `number | number[]`。`PickerHelper.showSingle` 的 `onAccept` 原逻辑 `typeof value.index === 'number' ? value.index : selected`：一旦真机单列滚轮返回数组 `[n]`，`typeof` 判断失败即回退到 `selected`（打开弹窗时的旧值），于是"选了日期"仍写入旧的"关闭"。这同时影响日期、机型、自动关机、光感 4 个选择器——正好对应"几项设置都没变"。v0.0.16 只在 `SettingsPage.pickDateStamp` 上层加了 `setTimeout(0)` 改写入时机，没有修到取值，所以真机仍复现。

### 修复（两处根因一起修）

1. **取值**：`PickerHelper.resolveIndex()` 兼容 `number` 与 `number[]`（`Array.isArray(raw)` 取 `raw[0]`），越界回退；4 个选择器全部受益。
2. **时机**：`onAccept` 只暂存下标，`onDidDisappear`（弹窗完全消失，生命周期在关闭动画之后）才提交业务写入；`onCancel` 不写入。上层所有 `setTimeout` 移除。
3. **持久化**：`dateStampMode`/`fujiAutoFix` 加入 `PersistentStorage`，跨重启保留用户选择（此前未持久化，冷启动丢失）。
4. **可诊断**：选择器 accept/index/cancel/disappear 全链路写 `DebugLog`，下次可从导出日志直接看到 `value.index` 的真实形态与提交值。

> 本轮：H5 断言改造为根因验证（index 双形态兼容、onDidDisappear 提交、无 setTimeout、持久化），三套件 207/92/77 全绿；版本升至 0.0.17，构建成功（HAP sha256 `746d0564…`）。代码改动均在本地，未提交、未推送。

---

## 附：v0.0.18 —— 「重进才变、当下不刷新」的真正根因：`@Builder` 按值传参

真机反馈（v0.0.17 包）：三项设置的导出日志显示 `PickerHelper` 回调链路完全正常（`onAccept → onDidDisappear 提交 pending=1`），且**返回「我的」再进入打印设置，值确实变了**——但设置的当下当前页不刷新。这排除了 v0.0.16/v0.0.17 修的"取值/时机/持久化"问题（那些都已修好，数据确实写进 AppStorage 了）。

### 根因：动态值经 `@Builder` 的 value/sub 参数按值传递，状态变化不驱动内部 Text 刷新

`SettingsPage.RowItem(label, sub, hasArrow, value)` 与 `GeneralSettingsPage.RowItem/SwitchItem` 都是 `@Builder` 方法。ArkUI 中 `@Builder` 的参数默认**按值传递**：调用处写 `this.RowItem('自动关机设置', '', true, this.autoOffLabel())` 时，`value` 拿到的是当时的字符串快照。之后 `@StorageLink`（`autoOffSec`/`dateStampMode`/`selectedModel`）变化，**不会让 `@Builder` 内部已渲染的 `Text(value)` 刷新**。退出页面再进入时组件重建、`@Builder` 用新值重新求值，才显示正确——这正是"当下不变、重进才变"。

反证：同页「富士自动修正」用 `Toggle({ isOn: this.fujiAutoFix })` 直接绑定状态变量（不经 `@Builder` 参数），一直是即时刷新的。

### 修复：动态值行内联为普通 Row，Text 直接读 `@StorageLink`

把带动态显示值的 6 处从 `RowItem(...)` 改为内联 Row，让 `Text` 在 build 中直接读取状态表达式（天然响应式）：
- `SettingsPage`：打印机软件版本（`isConnected`/`firmwareVersion`）、机型选择（`selectedModel`）、自动关机（`autoOffLabel()`）、照片日期（`dateStampMode` 三态）。
- `GeneralSettingsPage`：光感强度（`lightLabel()`）、清理缓存（`clearing`/`cacheSize`）、导出日志行数（`logLines`）。
- `SwitchItem` 的 Toggle 有自身内部状态、点击即时反馈，不受影响，保持不变。
- 写入链路（`selectedModel = models[idx]`、`dateStampMode = next`、`autoOffSec = seconds`）一律未动，纯改展示层。

### 关于打印机设置的"下发时机"（本次同步澄清）

对照安卓源码逐页核实：
- **日期水印**（`AddDateActivity`）：只写本地 `ShareDataLocal`，**不下发打印机**，打印时在照片上叠加。
- **机型**（`PrinterTypeActivity`）：只写 `setPrinterType()` + 断开连接，**不下发**，用于选择协议栈。
- **自动关机**（`AutoPoweroffSetting2`）：点确认时 `setSleepTime()` 立即下发一帧（`currentPrinter==21` 时 `*60`）。
- **Wi-Fi 热点**（`WifiSettingsActivity`）：点确认时 `modifyPrinterSecurityInfo()`。
- **路由器模式**（`RouteSettingsActivity`）：点 save 时 `openInfraMode`/`closeInfraMode`，成功后主动断 Wi-Fi。
- 三者下发前均有 `isConnecting` 判断，未连接只持久化/提示，不发报文。鸿蒙侧 `setAutoPowerOff`/`configureApMode`/`enableRouterMode` 时机与源码一致。故本次"没生效"与下发无关，纯粹是展示刷新。

> 本轮：新增 H13-H15 断言（动态值内联直读状态、写入链路未变），改造 A1/D/D2/D3/D-G/G6 断言兼容内联写法；三套件 210/92/77 全绿；版本升至 0.0.18，构建成功（HAP sha256 `7f8d4d5c…`）。代码改动均在本地，未提交、未推送。

---

## 附：v0.0.19 —— 冷启动后设置全部回默认的真正根因：`setOrCreate` 覆盖持久化值

真机反馈（v0.0.18 包）：设置当下已即时生效（v0.0.18 修好展示刷新），但**结束应用进程再进入**后，机型、自动关机、日期、调试开关等全部回默认，且用户感觉是"又选了一遍机型后变的"。

### 根因：`Index.aboutToAppear()` 的 `setOrCreate` 覆盖了 `PersistentStorage` 恢复的偏好值

查 SDK `common_ts_ets_api.d.ts:361-386` 官方定义：`AppStorage.setOrCreate(key, newValue)` 的语义是"**属性存在则写入新值**，不存在才创建"，并非注释里误以为的"仅不存在时创建"。因此冷启动链路变成：

1. `EntryAbility.onCreate()` 用 `PersistentStorage.persistProp()` 从磁盘恢复上次偏好值；
2. `loadContent` → `Index.aboutToAppear()` 紧接着用 `setOrCreate('selectedModel','小俏印（一代）')`、`setOrCreate('dateStampMode','off')`、`setOrCreate('fujiAutoFix',false)`、`setOrCreate('immersiveLightLevel','adaptive')` 把刚恢复的值**又覆盖成默认值**；
3. 用户看到的就是"重进后全回默认"。机型被重置为一代后首屏机型选择页显示默认项，于是出现"又选了一遍机型"的观感。

### 修复

1. **删除 Index 的覆盖写入**：`aboutToAppear()` 不再对 `selectedModel`/`dateStampMode`/`fujiAutoFix`/`immersiveLightLevel` 调 `setOrCreate`，这些键的默认值由 `persistProp` 在首次安装时提供，之后由持久化恢复。
2. **补全持久化**：`selectedModel`、`immersiveLightLevel` 此前未在 EntryAbility 注册 persistProp（只靠 Index 默认值），现补上；连同已有的 `debugEnabled`/`autoOffSec`/`dateStampMode`/`fujiAutoFix`，六个用户偏好全部跨重启保留。
3. 全局核对 6 个键的所有写入点，确认无任何其它默认值覆盖残留。

> 本轮：新增 H5e/H5f 断言（六键全部持久化、Index 不再覆盖），C6 断言改造为校验持久化恢复；三套件 212/92/77 全绿；版本升至 0.0.19，构建成功（HAP sha256 `86aafd5c…`）。代码改动均在本地，未提交、未推送。

---

## 附：v0.0.20 —— 全量键审计：通知开关被覆盖 + 机型页应仅首次进入

用户追问"只有这几个吗，其他设置不影响吗"+"机型页不该每次冷启动都弹"。对 Index.aboutToAppear 全部 22 个 setOrCreate 键与 EntryAbility 8 个 persistProp 键做了逐一比对，新增两处修复。

### 问题1：通知开关（notificationEnabled）被 Index 覆盖

- `notificationEnabled` 在 EntryAbility 已 persistProp 持久化、GeneralSettingsPage 有开关入口（第 292 行），但 `Index.aboutToAppear()` 第 88 行仍 `setOrCreate('notificationEnabled', true)`。
- 因 SDK `setOrCreate` 对已存在 key 也写新值，用户关掉通知后冷启动被改回 true——与 v0.0.19 修的机型/日期丢设置是同一根因，之前审计漏了这个键。
- 修复：删除 Index 的覆盖行。
- 其余 21 个键（纸张/质量/锐化/印章色/打印模式、连接态、导航返回栈、编辑临时态）全局核对确认**无任何 UI 修改入口**（只有 Index 默认值 + 各页 @StorageLink 读取），是纯运行时默认值，冷启动重置属预期，不涉及用户偏好，故不动。

### 问题2：机型选择页应仅首次进入（对齐安卓 SplashActivity）

- 源码 `SplashActivity.java:44-49`：`getUserAgreed()` 后仅当 `getPrinterType()==0`（从未选过机型）才设默认机型 2，随后 `pageTurn()` 直接进 MainActivity——机型选择不该每次启动都弹。
- 鸿蒙侧原本 `Index.aboutToAppear()` 无条件 `setOrCreate('currentPage','model')`，每次冷启动都进机型页。
- 修复：
  1. EntryAbility 新增 `persistProp('modelSelected', false)`（首次标记，跨重启保留）。
  2. Index 首屏按 `firstLaunch`（= `!modelSelected`）决定 `startPage`：首次进 model，否则进 home。
  3. ModelSelectPage.confirm() 点确定时写 `setOrCreate('modelSelected', true)`，之后冷启动直达主页。
- 设置页机型选择是底部下拉（pickModel），不跳机型页，不受影响。

> 本轮：E-N6 断言改为"Index 不再覆盖 notificationEnabled"，新增 H5g（通知开关不被覆盖）、H5h（首屏按 modelSelected 决定页面）、H5i（确定写标记）；B3 断言窗口放宽以容纳 confirm 新增行。三套件 215/92/77 全绿；版本升至 0.0.20，构建成功（HAP sha256 `f446d6ef…`）。代码改动均在本地，未提交、未推送。

---

## 附：v0.0.21 —— 冷启动丢设置的真正根因：`PersistentStorage` 不可靠，全面改用 `preferences`

### 前两版（v0.0.19/0.0.20）为何失败

v0.0.19 修了「Index.setOrCreate 覆盖偏好」，v0.0.20 修了「notificationEnabled 被覆盖 + 机型页仅首次」，但真机反馈**所有偏好仍在结束进程后全部重置**（机型、通知、光感、自动关机、日期、调试开关）。原因是我一直在「哪个键被覆盖」层面打转，没触及根因。

### 真正根因：`PersistentStorage.persistProp` 在此环境未真正落盘

决定性证据对比：
- 项目里**唯一从不丢**的持久化数据是**主题模式**——它用 `ThemeStore` 的 `preferences.getPreferences` + `await store.put` + `await store.flush()`（显式同步落盘）。
- 所有用 `PersistentStorage.persistProp` 的偏好在结束进程后全丢。
- SDK 定义（`common_ts_ets_api.d.ts:878-880`）明确：`persistProp` 遇到 AppStorage 已存在的 key 时，用内存值覆盖磁盘值，且该属性变为「非持久化」。多页面 `@StorageLink` 默认值在 UI 加载时抢先创建这些 key，正是触发该退化的典型场景。

参考佐证：
- 安卓原版 `ShareDataLocal`（反编译源码）每个 setter 都是 `editor.putXxx()` + `editor.commit()`（写入即同步落盘）。
- 用户提供的鸿蒙参考项目 `duckeaty/legado3-harmony` 的 `AppThemeSettingsStore.ets`：`load(context)` 用 `store.get(key, fallback)` 读，`save()` 用 `await store.put` + `flush` 落盘——与本方案完全一致。

### 修复：新建 `utils/SettingsStore.ets`（与 ThemeStore / 参考项目同款）

1. **PREF_SPECS** 统一登记 9 个偏好键及默认值：debugEnabled / notificationEnabled / notifPermissionAsked / autoOffSec / dateStampMode / fujiAutoFix / selectedModel / modelSelected / immersiveLightLevel。
2. **load(context)**：`await preferences.getPreferences` → 逐键 `store.get(key, def)` → `AppStorage.setOrCreate`。
3. **persist()**：把当前 AppStorage 中全部偏好 `await store.put` → `await store.flush()` 落盘。
4. **EntryAbility.onCreate**：删除全部 `PersistentStorage.persistProp`；改为 `Promise.all([ThemeStore.load, SettingsStore.load])` 纳入 `themeBootstrapPromise`，保证首帧前恢复完成。
5. **落盘触发（三重保险）**：
   - Index 常驻组件给每个偏好键加 `@StorageLink + @Watch('onPrefChanged')`，任一页面改动 AppStorage 即触发 persist；
   - `@StorageProp('immersiveLightLevel')` 的 `onLightChanged` 补 persist；
   - `onBackground` / `onDestroy` 兜底 persist（覆盖「结束程序」场景）。
6. **首屏机型页**：沿用 v0.0.20 的 `modelSelected` 标记（现已纳入 SettingsStore 持久化），首次进机型页、之后直达主页。

> 本轮：新增/改造 H5d-H5i、E-N6/E-N7、C6/E0c 断言以校验 SettingsStore 方案；三套件 215/92/77 全绿；版本升至 0.0.21，编译构建成功（HAP sha256 `f388c8b8…`）。代码改动均在本地，未提交、未推送。

---

## 附：v0.0.22 —— 切回「跟随系统」仍停留浅色的真正根因：判定顺序错误 + config 污染

真机反馈（v0.0.21 包）：手机系统深色，进入程序跟随系统显示黑色；手动切浅色后再切回「跟随系统」仍是浅色；只有切应用后重新进入才变黑。

### 根因：`applyThemeColorMode` 跟随系统分支先判色、后 setColorMode，读到被污染的 config

确凿证据链：
1. SDK `ConfigurationConstant.ColorMode`：`DARK=0 / LIGHT=1 / NOT_SET=-1`。
2. 手动切浅色时 `setColorMode(LIGHT=1)` 会把应用 `ctx.config.colorMode` **污染成 LIGHT(1)**（官方 `ApplicationContext.setColorMode`：设置应用深浅色模式，同步改应用 configuration）。
3. 切回跟随系统时，`ThemePage` 第 52 行把 `ctx.config` 传入 `applyThemeColorMode`，旧代码顺序是：
   ```
   colorMode = NOT_SET;
   dark = systemIsDark(config);   // ← 用的是被污染的 ctx.config(LIGHT) → 判成浅色
   setColorMode(context, NOT_SET); // ← setColorMode 反而在判定之后
   ```
4. `setColorMode(NOT_SET)` 后的系统配置回调不保证及时 → 错误浅色值保持；只有 `onForeground`（切应用重进）用已恢复的 config 重判才变黑——与用户描述完全吻合。
5. 参考项目 `duckeaty/legado3-harmony` 的 `Settings.ets applyThemeMode()` 佐证：切「跟随系统」分支**只调 setColorMode(NOT_SET)，不自己用当前 config 判深色**，深色判定交给 `onConfigurationUpdate`/`onForeground` 的系统下发 config。

### 修复（对齐参考项目「切换时不信当前 config」原则 + 即时生效兜底）

1. **调整顺序**：跟随系统分支先 `setColorMode(NOT_SET)` 恢复跟随系统，**再**读系统真实色判定——`readSystemDarkAfterReset()` 重新读 `(context as UIAbilityContext).config`（此时已恢复跟随）；若其为 NOT_SET/未定，`systemIsDark` 走 `resourceManager.getConfigurationSync()` 兜底读系统真实配置。两者都不再是被显式 LIGHT/DARK 覆盖前的污染值。
2. **延迟复核兜底**：`deferredSystemDarkRecheck()` 200ms 后用最新 config 再判一次，覆盖部分机型 `setColorMode(NOT_SET)` 异步刷新 config 的情况；仅当前仍为 system 模式且与现值不同才写，避免干扰显式模式。
3. dark/light 两档保持原逻辑（写死 true/false + setColorMode），不受影响。
4. ThemePage 调用签名不变；`KEY_SYSTEM_DARK` 诊断镜像仍用传入 config（仅供截图核对，不驱动 UI）。

> 本轮：A9 断言随新顺序更新并新增 A9b、D11-4b 锁定「先恢复 NOT_SET 再判真实系统色 + 延迟复核」；三套件 216/92/78 全绿；版本升至 0.0.22，ArkTS 编译构建成功（HAP sha256 `e1ff3791…`）。代码改动均在本地，未提交、未推送。

---

## 附：v0.0.23 施工蓝图 —— 全套页面按源码对齐（审计阶段）

用户要求"全套补齐、所有页面彻底仔细与源码对齐、不臆想、所有结论有依据"。本轮先做逐页源码取证，形成施工蓝图（本记录），再据此实现。所有结论均标注源码文件/行号或布局/字符串资源名。

### 一、纸张尺寸（用户点名质疑）—— 鸿蒙做错了

源码依据：
- `fragment_main_new3.xml:7-11`：`layout_paper_size` 内 `txt_paper_size_3`/`txt_paper_size_6` 均为 **TextView**，无 click 属性；文案 `@string/paper_size_three`(3英寸)/`@string/paper_size_six`(6英寸)。
- `MainActivity.java:911-940 resetViewByPaperSize(str)`：仅根据 `str` 设置两个 TextView 的背景/文字颜色高亮，**无任何点击处理**。
- `MainActivity.java:967-982 getPrinterPaperSize()`：值来自 `mPSPrinterManager.getDeviceInfo()` 的 `psPrinterInfo.getPaper_size()`（`4x6`/`3x3`），轮询读取；未连接/无纸仓时 `setVisibility(4)` 隐藏。
- `MainActivity.java:216-237 initPrinterSDK()`：一代(type1)/二代(type2) `layoutPaperSize.setVisibility(4)` 隐藏，仅 2pro 显示。
- `PSPrinterManager.java:173 isPaperSizeHalf()`：`"3x3".equals(paperSize)`。
- 纸尺寸还决定入口可见性：`resetViewByPaperSize` 中 `3x3` 时 `stencilPrinting.setVisibility(4)`（模板入口隐藏）。

结论：源码中纸张尺寸是**打印机上报的只读状态展示**，用户不能点选，且只 2pro 机型显示。鸿蒙 `HomePage.ets:48-73` 做成"用户点选 3/6 英寸并写入 paperSize 当打印参数"属臆造交互，需改为只读展示（或按机型隐藏）。

### 二、主页入口 —— 勘误：鸿蒙 4 个是对的，不补"快速打印"

初判"鸿蒙少快速打印"经深查为**误判**，纠正如下：
- 当前主页布局 `activity_main.xml:5` 固定 `include @layout/fragment_main_new3`，MainActivity 从不切换 fragment 布局。
- `fragment_main_new3.xml:16-33` 仅 4 个入口：`general_printing`/`puzzle_printing`/`document_printing`/`stencil_printing`，**不含 rapid_printing**。
- `rapid_printing` 仅存在于旧版 `fragment_main.xml`/`fragment_main_new.xml`/`fragment_main_new2.xml`（当前未使用）；MainActivity:1125 的对应 onClick 为残留死代码。
- 结论：鸿蒙 4 入口与源码当前版本一致，不臆造第五个入口。

### 三、权威功能分流链（PhotoPreviewActivity.java:382-445）

- 一般/快速(NormalPrint=2/QuickPrint=1) → `LocalAlbumEditActivity`(编辑) → `PrintPreViewActivity`(预览) → `PrintActivity`(一代)/`Print2Activity`(二代)/`Print2ProActivity`(2pro) 打印确认。
- 证件照(IdcardPrint=3) → `DocumentLayoutActivity`(排版) → `LayoutPreviewActivity`/`HalfLayoutPreviewActivity`(预览) → 打印。
- 模板(TemplatePrint=4) → `StencilPrintingActivity`(模板选择) → `StencilPreViewActivity`(预览) → 打印。
- 拼图(PuzzlePrint=5) → `PuzzlueActivity`/`PuzzlueHalfActivity`(拼图) → `PuzzlePreViewActivity`(预览) → 打印。

### 四、逐页差异矩阵（结论：此前为"能跑通核心打印"的简化版，未逐页复刻）

| 源码页面 | 职责 | 鸿蒙现状 |
|---|---|---|
| MainActivity 主页 | 纸张尺寸只读展示(2pro) + 5入口 + 连接态 | HomePage：4入口、纸尺寸可点选(错) |
| LocalAlbumActivity 选图 | 按 classType 分流 | AlbumPickerPage：选图，无 classType 概念 |
| PhotoPreviewActivity | 选图/全选/自动修正/编辑入口/份数 | 简化，份数挪到打印页 |
| LocalAlbumEditActivity + Crop/Filter/Typography | 一般打印编辑(裁剪/滤镜/文字) | PhotoEditPage：简化编辑 |
| PrintPreViewActivity | 独立打印预览(多图左右翻页) | ❌ 无独立预览页 |
| PrintActivity/Print2/Print2Pro | 打印确认(画质 fine/normal=HOD、份数、加日期、状态) | PrintPage：合并页，无 HOD/光面绒面 |
| DocumentLayoutActivity | 证件照排版(两级下拉 8 类型+尺寸+校验) | ComposePage：4 固定版式 |
| IDPhotoEditActivity + 3 fragment | 证件照编辑 | ❌ 缺失 |
| DocumentReplace/IdPhotoReplaceBack/BackgroundReplacement | 证件照换背景 | ❌ 缺失 |
| LayoutPreview/IDPhotoPreView/HalfLayoutPreview | 证件照预览 | ❌ 缺失 |
| PuzzleSelectActivity | 拼图模式选择(整张/半张等) | ❌ 缺失(ComposePage 直接进网格) |
| PuzzlueActivity/PuzzlueHalf + Crop2/Filter2/Typography2 | 拼图编辑 | ❌ 缺失 |
| PuzzlePreViewActivity | 拼图预览 | ❌ 缺失 |
| StencilPrintingActivity + TemplateAlbumEdit | 模板选择/编辑(文字/滤镜/贴图) | ComposePage：4 固定网格 |
| StencilPreViewActivity | 模板预览 | ❌ 缺失 |

待用户确认施工范围后逐页实现。

### 五、第一批落地（v0.0.23）：纸张尺寸只读化 + 画质文案对齐源码

**改动1 — 纸张尺寸改为只读状态展示（HomePage.ets）**
- 依据：`fragment_main_new3.xml:7-11` txt_paper_size_3/6 为纯 TextView 无 click；`MainActivity.resetViewByPaperSize(911-940)` 仅按 `getDeviceInfo().getPaper_size()`(4x6/3x3) 设高亮；`initPrinterSDK/onResume` 中一代(type1)/二代(type2) `setVisibility(4)`，仅 2pro 显示。
- 实现：去掉两个 Text 的 onClick（用户不可点选），新增 `paperSizeVisible()` 按机型判断——仅 `小俏印 2Pro`（对应源码 type21）显示该区域。
- 说明：鸿蒙协议层 `PrinterDiscovery.bMSize=1` 恒为 4x6，无读纸仓接口，故保留 paperSize 展示值但不提供切换，避免切断打印参数来源。

**改动2 — 画质文案"标准/高清"改为"标准/HOD"（PrintPage.ets + PrinterErrors.ets）**
- 依据：`activity_print2.xml:40-42` normal_quality / fine_quality；`values-zh-rCN/strings.xml` normal_quality=标准、fine_quality=HOD；`Print2ProActivity:988` fine→isHOD=true→`PrintActivity:531` job.isFine→setPrintSetting。
- 实现：PrinterText 新增 `QUALITY_NORMAL='标准'`/`QUALITY_FINE_HOD='HOD'`，PrintPage OptionChip 引用常量。

**勘误 — "快速打印"入口：初判"鸿蒙缺失"错误**
- 深查：`activity_main.xml:5` 固定 include fragment_main_new3，MainActivity 从不切换 fragment；`fragment_main_new3.xml:16-33` 仅 4 入口，不含 rapid_printing；rapid_printing 仅在旧版 fragment_main/new/new2（当前未使用），MainActivity:1125 对应 onClick 为残留死代码。
- 结论：鸿蒙 4 入口与源码当前版本一致，**不补第五个入口**（避免臆造）。已回退误加的 rapid 图标。

> 三套件 216/92/78 全绿；A18 断言随画质常量更新。

---

## 附：v0.0.24 —— 第二批：独立打印预览页 + 打印确认页参数（主打印链公共骨架）

用户确认"分批逐页验证 + 优先主打印链"。本批补齐所有打印模式共用的预览/确认骨架。

### 新增：独立打印预览页 `utils/../pages/PrintPreviewPage.ets`
源码依据 `PrintPreViewActivity.java`：
- :35 布局 activity_stencil_preview；:47 标题 print_preview="打印预览"；
- :56-70 多图显示左右翻页，单张(size==1)隐藏按钮；:81-100 循环翻页；
- :104-124 top_next 按机型跳打印页。
鸿蒙实现：读 AppStorage('printPhotos')，Image 显示 uri，左右循环翻页（单张隐藏），页码指示，"下一步"回打印页。空列表直接回打印页（对齐 :59-60 finish）。PrinterText 新增 PRINT_PREVIEW。

### 打印确认页补参数
- 光面/绒面：源码 activity_print2.xml:32-33 smooth/suede → Print2Activity:1093-1097 isTexture → SendPhotoPrinbiz.SetTextTurePrint(585-589) bTxtr=1(绒面)/0(光面)。鸿蒙新增 printTexture 状态 + UI 两选项 + doPrint 映射 opt.bTxtr，Index 默认 smooth。
- 画质文案：v0.0.23 已改标准/HOD（本批延续）。
- PrinterText 新增 TEXTURE_SMOOTH='光面效果' / TEXTURE_SUEDE='绒面效果'。

### 链路说明
源码三段：编辑→PrintPreView→Print。鸿蒙因 PhotoEditPage 保存需先由 PrintPage.consumeEdited 消费 editedUri（否则编辑结果丢失），故保留"编辑→打印页"，并在打印页新增"预览"按钮进入独立预览页，再"下一步"回打印页执行。避免臆造导致的数据丢失。

> 三套件 220/92/78 全绿（D10-6/G9 返回栈断言窗口放宽以容纳 preview 分支；新增 H16-H19 锁定纸尺寸只读/画质文案/预览页/光面绒面）。

> 构建插曲：PrintPreviewPage 初用 `@State position` 与 ArkUI CustomComponent 基类保留属性 position 冲突（ArkTS 编译错误 10505001），更名 curIndex 后 ArkTS 编译通过。v0.0.24 构建成功（HAP sha256 `4326f919…`）。

---

## 附：v0.0.25 —— 第三批（证件照链·数据层）：8 类型版式对齐源码

用户确认分批 + 优先主链。主链（v0.0.24）完成后进入证件照链。经逐页取证，证件照排版分两层：

### 可靠数据层（本批已精确对齐）
- **类型/尺寸名**：`values-zh-rCN/strings.xml` template1-8 = 签证/一寸(25×35)/二寸(35×45)/二代身份证(33×48)/中国护照(33×48)/驾驶证(25×35)/结婚证(53×35)/ICAO(35×45)。
- **张数**：`DocumentLayoutActivity:207-261` mDoucmentType 赋值（GPS_MEASUREMENT_2D/3D 经核实为 jadx 把字符串常量"2"/"3"替换为引用，真实即 2/3 张）。签证=2、一寸/驾驶证=12、二寸/身份证/护照/ICAO=6、结婚证=3。
- **宽高比**：`LayoutPreviewActivity.initBiLi(461-491)` 尺寸码→bi（2535→1.4、3545→1.2857、3348→1.4545、5335→0.6604、5151→1.0），ratio=1/bi 为宽/高比。
- 实现：ComposePage.ID_LAYOUTS 从旧 4 固定版式替换为源码 8 类型，每项带 printType（尺寸码）+ ratio（宽高比）+ 张数网格；LayoutOption 新增 ratio/printType 可选字段。H20 断言锁定。

### 不可逐字复刻层（如实说明，未臆造）
- 源码排版渲染依赖自定义绘制引擎 `com/xiaopo/flying/puzzle/PuzzleView.java`（1451 行），鸿蒙无对应控件；本批渲染沿用 contain 网格近似（照片不失真），不逐像素复刻 PuzzleView。
- `DocumentLayoutActivity:195-290` 的组合校验逻辑存在**反编译控制流失真**：分支内赋值的 `i3/i2` 在分支外被 `i3=3545;i2=2` / `i3=5151;i2=2` 无条件覆盖，逐字照抄会引入错误。故校验只按可靠的类型→尺寸→张数映射实现，不照抄失真片段。
- 证件照编辑（IDPhotoEdit + Crop/Filter/Typography）、换背景（BackgroundReplacement）、独立预览（LayoutPreview）页面尚未补齐，留待后续批次。

> 三套件 221/92/78 全绿。版本升至 0.0.25。

---

## 附：v0.0.26 —— 第三批续：证件照换背景页（数据/结构对齐，算法标注近似）

新增 `IdPhotoBackgroundPage.ets`，对齐源码 `IdPhotoReplaceBackActivity`：
- 标题 replace_background="更换背景"（:24）；
- 四按钮 original_photo_but/white_photo_but/blue_photo_but/red_photo_but（:34-37 + activity_id_photo_replace_back.xml:7-10）= 原图/白色/蓝色/红色；
- 右上 topNext（:25）；ComposePage 证件照模式加入口，Index 加 idBackground 路由 + composeReturnPage 返回栈。

边界：源码 `IdPhotoReplaceBackActivity.onClick(:42-44)` 方法体为空（反编译丢失），真实抠图换背景算法无源码依据；本页以 ArkUI 纯色预览近似，代码中已标注，不臆造算法。

> 三套件 222/92/78 全绿，H21 断言锁定。版本升至 0.0.26。

---

## 附：v0.0.27 —— 第三批完结：证件照排版预览页

新增 `IdLayoutPreviewPage.ets`，对齐源码 `LayoutPreviewActivity`：
- 标题 layout_preview="证件照预览"（:226）；右上 topNext→打印预览页（:519，源码生成合成图后进 IDPhotoPreViewActivity，鸿蒙复用已实现的 PrintPreviewPage）；
- 四按钮 document_pre_fang/suo/replace/xuan（:142-145 + activity_layout_preview.xml:6-9）= 放大/缩小/替换/旋转；替换→换背景页。
- ComposePage 证件照模式加"预览"入口，Index 加 idLayoutPreview 路由 + 返回栈。

边界：排版网格绘制由 PuzzleView（1451 行）完成，鸿蒙用 ArkUI Grid + 视图变换（scale/rotate）近似，不逐像素复刻。

> 证件照链至此：排版8类型(v0.0.25) + 换背景(v0.0.26) + 排版预览(v0.0.27)。三套件 223/92/78 全绿，H22 断言锁定。版本升至 0.0.27。

---

## 附：v0.0.28 —— 第四批：拼图打印链全链路（PuzzleSelect → Puzzlue → PuzzlePreView）

用户确认「分批逐页验证 + 主链优先 + 数据对齐/渲染近似 + 继续分批推进」。主打印链(v0.0.24)、证件照链(v0.0.25–27)完成后，本批补齐审计矩阵中「拼图打印」整条缺失链。

### 先修复上一轮遗留的构建失败（重要）

- v0.0.27 后台构建 `HLPolj` 实际为 **BUILD FAILED**：`10505001 Property 'scale' in type 'IdLayoutPreviewPage' is not assignable to the same property in base type 'CustomComponent'`。三套件当时是全绿的（静态测试查不出 ArkTS 类型冲突），上一轮助手因 429 未读取构建结果，故未暴露。
- 修复：`@State scale` → `@State zoomScale`（与 v0.0.24 `position`→`curIndex` 同类问题），并全局扫描所有页面 `@State` 变量名，确认无其它与 ArkUI 内置属性（position/scale/rotate/translate/opacity/width/height…）冲突者。
- 重新构建成功：`fuji-print-v0.0.27-build20261210-234632-unsigned.hap`。

### 一、拼图链源码取证（逐条行号，无臆造）

分流链（权威）：
- `MainActivity.java:1120` 拼图入口 → `PuzzleSelectActivity`，`putExtra("classType", FunctionConstant.PuzzlePrint)`；
- `PuzzleSelectActivity.gotoNextActivity(:148-296)` → `LocalAlbumActivity`（带 `puzzlenum` / `themeId`）；
- `PhotoPreviewActivity.gotoPrintActivity(:421-432)` → `PuzzlueActivity`（带 puzzlenum/themeId/listUrl/diff/preActivity）；
- `PuzzlueActivity:353-360` top_next → 合成 1 张位图 → `PuzzlePreViewActivity`；
- `PuzzlePreViewActivity:104-119` top_next → PrintActivity / Print2Activity / Print2ProActivity。

| 源码页面 | 布局 | 标题 | 关键行为 |
|---|---|---|---|
| `PuzzleSelectActivity`(298行) | `puzzle_photoselect_layout.xml`（GridView） | `puzzle_printing`=拼图打印(:46) | `:39` topNext **GONE**；`:47-49` `isPaperSizeHalf()`；`:55-122` 全张 8 组/半张 1 组；`:148-296` 模板→puzzlenum+themeId |
| `PuzzlueActivity`(672行) / `PuzzlueHalfActivity`(665行) | `activity_preview.xml` | `printer_template`=拼图(:143/:148) | topNext 可见；四按钮 放大/缩小/替换/旋转；`:104-130` 照片不足按张数补齐；`:324-360` 合成 1 张图 |
| `PuzzlePreViewActivity`(143行) | `activity_stencil_preview.xml` | `print_preview`=打印预览(:47) | 合成图仅 1 张 → 翻页按钮隐藏(:61-66)；top_next → 打印确认页 |

补充取证：
- `PuzzleAdapter:37-45` `getCount()` 全张 = `Mapkey.size()+1`；`:71-80` 首组(i==0)标题 GONE，内容取 `PuzzleSelectActivity.getInchesPuzzle(:135-142)` = **3寸/4寸/5寸/人生四格**；`PuzzleNestingAdapter:55-60` 英寸组显示名称、拼数组隐藏名称；`puzzleselect_title_items_layout.xml:5` `numColumns=3`。故全张实为 **9 组**（1 个无标题英寸组 + 二拼~九拼 8 组），半张仅「二拼」1 组（`:58-65`，图标 `icon2_num_2_*_200`）。
- `PuzzleNestingAdapter:62-66` 点击图标 → `gotoNextActivity(name)`；`gotoNextActivity` 中 `ExifInterface.GPS_MEASUREMENT_2D/3D` 即字符串 `"2"/"3"`（v0.0.25 已确认的 jadx 常量还原失真），故模板名为「二拼1/二拼2」「三拼1~三拼4」等。
- `PuzzlueActivity.onClick(:369-407)`：未选中(mPosition==-1) → toast14=请先选择放大图片 / toast15=请先选择缩小图片 / toast8=请选择图片；放大 `zoombyButton(1.25f)`、缩小 `0.8f`，越界 → toast59=暂无法缩放；替换 → LocalAlbumActivity(`isreplace=true`, `puzzlenum=1`)；旋转 `rotate(90.0f)`。异常 → `imageSaveFailureDialog(:616-624)` → `idcard_imagesave_failure`=图片未保存成功，是否返回首页重新编辑？
- `PuzzlueActivity:104-130` 补齐：普通模板不足时重复第 1 张；`isLifeFourFold()`（人生四格）用 `i % size` 循环补齐。
- 文案全部取自 `values-zh-rCN/strings.xml`：拼图打印(430)、拼图(413)、下一步 next_step(294)、二拼~九拼、3/4/5寸、人生四格(331)、放大/缩小/替换/旋转。

### 二、本批落地

1. 新增 `PuzzleSelectPage.ets`：9 组（全张）/1 组（半张）模板，`PUZZLE_FULL_GROUPS` 逐条按 `:151-295` 写入 `puzzlenum` + `themeId`（如 二拼1→(2,0)、三拼2→(3,5)、五拼1→(5,17)、七拼6→(7,4)、八拼2→(8,6)、九拼4→(9,10)、3寸→(1,8)、4寸→(1,10)、5寸→(1,9)、人生四格→(8,15)）；标题「拼图打印」、**无「下一步」**；点模板写 AppStorage 后进选图页。
2. 新增 `PuzzleEditPage.ets`：合并 `PuzzlueActivity`/`PuzzlueHalfActivity`（两者除半张绘制外结构完全相同，用 `paperSize` 分流，不臆造第二页）；标题「拼图」+「下一步」；四按钮按源码逐个绑定 toast14/15/8/59 与 1.25/0.8/90° 行为；实现 `:104-130` 两种补齐与 `isreplace` 单格替换；「下一步」用 `ImageUtil.composeGridToJpeg` 生成 **1 张**合成图并落盘 → `printPhotos` → 复用 `PrintPreviewPage`。
3. 预览页复用（有源码依据）：`PuzzlePreViewActivity` 与 `PrintPreViewActivity`/`StencilPreViewActivity` **共用 `activity_stencil_preview.xml`**，标题同为 `print_preview`，合成后 list 仅 1 张故翻页隐藏。为区分 `top_left=finish()` 与 `top_next→Print*Activity`，给 `PrintPreviewPage` 增加 `previewBackPage`（默认 `print`，拼图链写 `puzzleEdit`，证件照链写 `idLayoutPreview`），并同步 `PrintPage`/`IdLayoutPreviewPage` 的入口。
4. 路由：`Index.gotoMode('拼图打印')` 与 `ConnectPrinterPage.afterConnected()` 均改为 `puzzleSelect`；新增 `puzzleSelect`/`puzzleEdit` 全屏路由与返回栈（`puzzleEdit→puzzleSelect→home`）。
5. **旧简化页处置**：`ComposePage.aboutToAppear()` 在 `composeMode === 'puzzle'` 时直接重定向到 `puzzleSelect`，使历史自造的 `PUZZLE_LAYOUTS`（上下2格/四宫格等，源码不存在）不再可见；常量保留仅为重定向当帧 build 不空指针，已注释标注停用。主链与旧路径统一汇入源码三页链。
6. `PrinterText` 新增 20 项源码文案常量（含 4 条 toast 与图片保存失败），不在页面里硬编码提示语。

### 三、渲染边界（如实标注，未臆造）

- 源码模板为 drawable 图标（`icon_num_*`/`icon2_num_2_*_200`），图片资源按要求不入库 → 选择页用**文字标签**展示模板名与张数；名称/张数/themeId 均为源码真实数据。
- 源码网格由 `SquarePuzzleView` + `PuzzleLayout(themeId)` 自定义绘制（1451 行引擎），鸿蒙无对应控件 → 编辑页用 ArkUI Grid 均匀网格近似，themeId 仅作数据保留；缩放/旋转作用于整张视图（源码作用于选中单格 PuzzlePiece），属视图变换近似。
- 源码 `isPaperSizeHalf()` 读打印机纸仓；鸿蒙 `paperSize` 是 v0.0.23 起的只读展示值，以 `'3英寸'` 对应半张、`'6英寸'` 对应全张分流。
- 源码「替换」经 `LocalAlbumActivity(isreplace)` → `UndeterminedPhotosActivity` 回编辑页；鸿蒙按选中格替换 `pickedUris[0]`，语义对齐、路径简化。
- **不补** `AlbumEditActivity` / `Crop2/Filter2/Typography2` 等拼图单图编辑子页：本批范围为分流链的三个主页面，子页留待后续批次逐页取证（见差异矩阵）。

> 三套件 226/97/78 全绿（新增 H23–H25、H11–H15；D10-6/G9 正则窗口随返回栈增长放宽至 2600 字符）。版本升至 0.0.28。

---

## 附：v0.0.29 —— 真机反馈两项：多页文字挤压 + 路由器模式/Wi-Fi 热点设置按源码纠偏

用户真机粗略点检后反馈两点：①「很多页面文字都挤成这一堆了」；②「用路由器模式设置家里 wifi 后，路由器模式开关直接关闭，且打印机的热点没有关闭，看起来貌似没有作用，另外也一块排查一下 wifi 热点设置」，并补发 2026-12-11 07:46:53–07:47:31 完整调试日志。

### 一、日志实证（不臆测，逐字节对源码）

```
07:47:18.510 TX reqLen=12 req=00 09 80 00 07 02 01 08 01 01 00 ff
07:47:18.xxx RX len=7  ... 00 09 40 00 07 02 ff
```

- 该 12 字节报文 = `HitiPPR_PrinterCommandNew.java:257-259` `Configure_AP_NetWork_Setting_Request(0)` 的 `byte[]{0,9,0x80,0,7,2,1,8,1,1,0,0xFF}`，**不带 SSID/密码 TLV**；
- 整段日志中**没有**出现 `mode=1` 且带 `07 08 02 <len> <SSID>` 的 `Configure_Infra_NetWork_Setting_Request`，说明用户填的家里 Wi-Fi 从未下发；
- 日志中的 `00 09 80 00 07 01 ff 00` 读取响应 `FUJIPS-26ABE4` 是 `Get_NetWork_Info_Request` 返回的**打印机自身热点 SSID**（`HitiPPR_PrinterCommand.java:925-926`；`HitiPPR_GetWifiSetting.java:88-115` 解析 SSID/安全密钥），AP 与 Infra 模式都会返回；
- 源码判定当前连接模式用的是**另一条命令** `Get_NetWork_Current_Config_Request` + `GetAttrWifiMode()`（`HitiPPR_GetWifiConfig.java:98` 读 `m_lpReadData[3]`），本应用未实现该读取。

### 二、根因与勘误（承认此前实现偏离源码）

| 项 | 此前实现 | 源码依据 | 结论 |
|---|---|---|---|
| 开关初值 | `readCurrent()` 用 `getNetworkInfo()` 的 SSID 非空推断 `routeEnabled = true` | `RouteSettingsActivity.initView()` 的 `routeSetting` SwitchButton 默认未选中，仅 `onCheckedChanged(:60-68)` 控制 `inputBoxLayout` 显隐；`getHistoryRouterInfo()` 只读 `route_info` 的 SSID/PWD | **误用响应语义**：开关一进页面被置为「开」 |
| 配网分支 | `!routeEnabled` → `enableRouterMode`（开路由）；`routeEnabled` → `disableRouterMode`（关路由） | `RouteSettingsActivity.onClick(:96-113)`：未 checked → `closeInfraMode`；checked → `openInfraMode(ssid,pwd)` | **分支写反**，叠加开关初值错误后，填家里 Wi-Fi 点按钮实际下发 `Configure_AP(0)` |
| 按钮文案 | 随开关动态变「开启路由模式 / 关闭路由模式 / 下发热点设置」 | `activity_route_settings.xml:27` `save` 固定 `@string/config_network`=配网；`activity_wifi_settings.xml` confirm 固定 `@string/wifi_setting`=Wi-Fi设置 | **自造动态文案** |
| 开成功后置 false | 成功后把 `routeEnabled = false` | 源码成功后 `isRouteModeUpdata=true` → `settingFinishedDialog`（router_setting_completed + understand_the_message），随后 `finish()`；不改开关 | 造成用户看到「开关直接关闭」 |
| 协议层 | `configureNetwork()` 第 11 字节 `mode=0`，与 `configureApMode()` 同值 | `HitiPPR_PrinterCommandNew.java:199-255` `Configure_Infra_NetWork_Setting_Request(1,ssid,pwd)` 用 `mode=1`；`HitiPPR_PrinterCommand.java:1070-1120` `Configure_NetWork_Setting_Request(ssid,pwd)` 用 `mode=0` 且带 SSID/密码 | **mode 值错**，即使调用也不是 Infra |
| 「打印机Wi-Fi热点设置」语义 | 当作「关闭热点/切回 AP」，调 `configureApMode()` | `WifiSettingsActivity.onClick(:155-196)` → `PHPrinterManager.modifyPrinterSecurityInfo` → `PrintCommand.setSecurityInfo(job)` → `HitiPPR_SetWifiSetting(:319-324)`，即**修改打印机热点的 SSID/密码**，密码只接受 0/5/13 位 | **整页语义判错**：不是关热点，也不是切 AP |
| 当前网络名/重新读取区块 | 自造区块，右侧用「配网」当刷新按钮 | 两个布局 XML 均无此元素 | **臆造 UI + 语义错配**，本批删除 |

### 三、逐条对齐源码

`PrinterDiscovery.ets`
- `getNetworkInfo()` 注释明确为 `Get_NetWork_Info_Request`，标注**不得**用 SSID 推断路由模式；
- 新增私有 `writeNetworkSetting(mode, ssid, password)` 统一组装 `00 09 80 00 07 02 01 08 01 01 <mode> 07 08 02 <len> <SSID> [01 08 03 01 00 08 08 04 <len> <PWD>] FF`；
- `configureNetwork()` → `writeNetworkSetting(1, ...)`（Infra 配网）；`modifyPrinterSecurityInfo()` → `writeNetworkSetting(0, ...)`（热点安全数据）；`configureApMode()` 保持 12 字节无 SSID/密码，仅用于**切回 AP**；`enableRouterMode`/`disableRouterMode` 分别转调前两者。

`WifiPage.ets`（完整重写，逐行对两个 Activity）
- `routeEnabled` 改 `@StorageLink('routeEnabled')` 持久化，不再由 SSID 推断；
- `aboutToAppear()` 从 `routerSsid`/`routerPwd` 回填历史路由器信息（对齐 `getHistoryRouterInfo`），`readCurrent()` **仅 ap 模式**执行用于预填 `ssidCache`；删除源码不存在的「当前网络名/重新读取」区块与 `currentSsid` 状态；
- `buttonText()` 固定 `PrinterText.CONFIG_NETWORK` / `PrinterText.WIFI_SETTING`；
- `configure()`：ap → 密码 0/5/13 校验 → `modifyPrinterSecurityInfo`，提示取 `toast50/51/53/54`；router → `!routeEnabled` 调 `disableRouterMode()`（成功 `toast58`、失败 `toast45`），`routeEnabled` 调 `enableRouterMode(ssid,pwd)`（成功 `router_setting_completed`、失败 `toast46`），成功后 `saveRouterInfo()`；
- 未连接分别用 `toast47`（路由）/ `toast6`（热点）；输入区显隐、标签、hint、密码提示全部改源码常量；删除全部自造说明文字与状态文案。

`PrinterErrors.ets` 新增 18 项逐字取自 `values-zh-rCN/strings.xml` 的常量：`config_network`、`wifi_setting`、`open_router_mode`、`printer_wifi_ssid`、`password`、`password_wifi`、`please_enter`、`please_input_a_password`、`this_password_accepts_only_5_or_13_characters`、`toast6`、`toast48/49/50/51/53/54/58`、`understand_the_message`。

`SettingsStore.ets` / `Index.ets` 新增 `routeEnabled`/`routerSsid`/`routerPwd` 三个键与 `@StorageLink + @Watch('onPrefChanged')`，沿用 `preferences + flush` 方案，避免冷启动丢失（用户此前明确要求设置不丢）。

`SettingsPage.ets` 两个入口由自造的「打印机Wi-Fi热点设置」「路由器模式(Infra Mode)设置」改为源码标题 `wifi_settings`=打印机Wi-Fi设置、`router_settings`=路由器设置。

### 四、文字挤压修复（ArkUI 布局，无源码页面语义改动）

- `ComposePage.ets`：版式卡片宽 72→100，名称 `fontSize(9)` + `width('100%')` + `maxLines(2)` + `lineHeight(12)` + 居中；三按钮拆为等宽一行（`layoutWeight(1)`），份数/日期、相纸/排版另起两行；
- `PrintPage.ets`：三按钮等权；份数+画质、锐化+日期、光面/绒面三行改 `Flex({ wrap: FlexWrap.Wrap })`，`OptionChip` 用 `.margin({ right: 6, bottom: 6 })` 补子项间距（FlexWrap 无 space 参数）；
- `components/BrandLogo.ets`：`FujiLogo` / `PrinciaoLogo` 加 `@StorageLink('appDarkMode') dark`，深色时文字用 `#E8E8E8`，修复深色主题下 `FUJIFILM` 只剩红色 `I` 的观感问题；
- `WifiPage.ets` 开关长标签 `maxLines(2)`。

### 五、边界（如实标注）

- `printerType==21`（小俏印 2Pro）源码走 `RouteSettings2Activity` / `WifiSettings2Activity`，用 `AvocadoManager` BLE 配网、`setApPwd`（WLAN HTTP）与 NFC 写标签区（`WifiSettingsActivity:171-196`）；鸿蒙侧无该库，**未复刻**。本页按真机日志实证的 hiti TCP 协议栈（`192.168.5.1:54321` + `00 09 80` 报文）对齐一代链路。
- 源码用 `Get_NetWork_Current_Config_Request` 读取当前 Wi-Fi 模式；本版开关以本地持久化为准，未实现该读取命令（属后续批次可补项）。
- 文字挤压只改 ArkUI 布局属性，不改动任何页面结构、文案与打印流程语义；拼图模板网格、滤镜/换背景算法等渲染近似边界同 v0.0.28 记录。

> 三套件 230/97/78 全绿（新增 H26–H29 覆盖 mode 分离、开关分支、文案逐字校验、持久化、布局防挤压；D11-29 断言随 Wi-Fi 页改用 toast50/45/46 更新；两个套件的 `menuLabels` 与 H7 正则随入口文案改源码标题同步更新）。版本升至 0.0.29。

---

## v0.0.30：按《FULL_FUNCTIONAL_REVIEW_20261211》五批顺序回填

背景：用户指出此前"完整 review"仍漏页，要求重新以**全量 Activity 清单**为单位审计，产出 `docs/FULL_FUNCTIONAL_REVIEW_20261211.md`（45 个 `*Activity.java` + 3 个非 Activity 页面类 + 17 个编辑承载类、158 个布局 XML、636 条中文文案、43 个鸿蒙 ets 文件，58 行逐页结论）。用户指令「除了 nfc 没法实现，其他的按顺序修吧」，本版按报告 §5 的五批顺序逐批推进，NFC 相关能力跳过。

通用纪律：每批「先取证 → 再实现 → 断言锚定源码 → 编译 → 交付」；断言一律用 `xmlText('resource_name')` / `xmlDisplay()` 直接锚定 `values-zh-rCN/strings.xml`，**不再把实现文案写进断言**（此前 P0-1 的根因）。

### 第一批（纠偏）

- P0-1：设置菜单项曾被误改成 Activity 标题（「打印机Wi-Fi设置」「路由器设置」），按 `activity_printer_settings.xml:26/30` 恢复为 `wifi_mode_settings`=打印机Wi-Fi热点设置 / `router_mode_settings`=路由器模式(Infra Mode)设置；长文案用 `fontSize(15)` + `width('100%')` + `maxLines(2)` + `textOverflow(Ellipsis)` 在布局层解决挤压，**不缩短资源值**。
- `test/full_flow_test.js` / `test/click_regression.js` 新增 `stringsXml` / `xmlText()`，`menuLabels` / `textConst` 动态化，H7/H12/H28/H30 改锚资源名。

### 第二批（模板打印链）

- 停用自造 `TEMPLATE_LAYOUTS` 版式网格：`ComposePage.aboutToAppear()` 中 `composeMode==='template'` 改走 `album → templatePreview`（同 v0.0.28 处置拼图的方式）。
- 新建 `TemplateCatalog.ets`：按 `StencilPrintingActivity.initView():281-290` 从 `rawfile/template` 与 `rawfile/template2` 读清单，资源不存在返回空数组由页面按 `toast60` 提示，**不臆造模板名**。
- 新建 `TemplatePreviewPage`（`PhotoPreviewActivity` TemplatePrint 分支）、`TemplateEditPage`（`TemplateAlbumEditActivity` 三 Fragment）、`StencilSelectPage`（`StencilPrintingActivity`）；`Index` / `ConnectPrinterPage` / 返回栈 / `SettingsStore` 全链接入；`PrinterErrors` 补齐模板链文案。

### 第三批（设置/维护域）

- 新建 `AddDatePage`（6 种格式 / 2 种位置 / 4 种颜色）、`CleanModePage`（4 步引导）、`ColorBandRemindPage`（一代 60 / 其他 40）、`WifiJumpPage`（`ohos.settings.wifi`）、`AddPrinterPage`（mDNS 列表）五页并接入路由与返回栈。
- `ImageEditor.EditOptions` 新增 `dateFormat` / `datePosition` / `dateColor`，`dateText()` 实现 `AddDateActivity:56-61` 六种格式，`drawDateStamp()` 按位置/颜色落水印；`PrintPage.encodeOne()` 注入三项。
- 自动关机时长统一源码 `twenty_minutes`/`sixty_minutes`（20/60 分钟 + 从不）；`GeneralSettingsPage` 六个文档入口、`WebDocPage` 六个源码 HTML、`HomePage` 帮助浮层 5 项、首开隐私对话框；从 `reference/android/resources/assets/INFO_PRINGO` 复制 20 个文本资源到 rawfile。
- `xmlDisplay()` 处理 Android 多行资源外层双引号与 `\n`（`step4_content` / `protect_dialog_content`）。

### 第四批（编辑与预览）

- 新建 `I2Switch.ets` 复刻 `I2SharedPreference.java`：`fastModeSwitch` / `commonModeSwitch` / `idModeSwitch` / `templateModeSwitch` / `puzzleSwitchKey` + `masterSwitch`，`fixKey/fixGet/fixSet/checkMaster/setMaster` 与 `saveKey/saveGet/saveSet`（`PrintActivity:1171-1236` 的 issavepicture 五键；**按源码保留 TemplatePrint 分支恒写 0**）。
- 新建 `PhotoPreviewPage`（独立 `PhotoPreviewActivity`），`copiesVisible()` 仅 Quick/Normal，`changeCopies()` 1..20 用 `toast16`/`toast17`，`next()` 按 `gotoPrintActivity(:412-418)` 分流；`Index.gotoMode('一般打印')` 与 `ConnectPrinterPage.afterConnected()` 改走源码链 `album → photoPreview → preview → print`。
- `PrintPage` 补 `activity_print.xml:53-67` 统计区：`文件数量：` / `合计：`(`total` 6 个 U+00A0) / `打印状态：` / `已 打 印：`(`send` 用 U+00A0)，数值按 `:186-188`、`:444-445`、`:742`；`print_state` 状态机初值 `notprint`，阶段文案 `printing` / `print_completed` / 错误 message；`is_save_picture_button` 按 `isSave()` 写入偏好。
- `PhotoEditPage` 按 `editSource` 分流 4 套 Fragment 组合，前三 tab 文案改源码 `shear`/`filter`/`Coloring`，侧栏 `reset`/`rotate`/`save` 与证件照 `replace_background`；`TemplateEditPage` 的 `AddTextFragment` 面板按 `toast743/744/745/746` 补标签，文字对象用 ArkUI 叠加层做 `StickerView`/`TextObject` 渲染近似。

### 第五批（相册域与 2Pro）

- `AlbumPickerPage` 补 `activity_local_album.xml` / `activity_file_list.xml` 的 `top_file_list`(文件列表) / `top_time_list`(日期列表) 双 Tab：`relative_path` 分组对应 `FolderAdapter`，日期分组对应 `FileListActivity`；`cameraPicker.pick` 实现 `camera_camera`(相机拍照)，权限失败用 `permission_camera_tip`；`memory_card`(打印机记忆卡) 按 `LocalAlbumActivity:135-139` 仅一代机型显示，未连接提示 `printer_connection_state_off`，否则进 `printerAlbum`。
- `PrintPage` 补 `activity_print2.xml` 的 `scenery`(风景色彩，默认 checked) / `figure`(人物色彩) 与 `cancel`(取消)。

### 本版有据边界（如实标注，不臆造）

| 项 | 源码事实 | 鸿蒙处置 |
|---|---|---|
| `photo_coloring` 色彩下发 | `Print2Activity:820` / `Print2ProActivity:822` 只给 `photoSurface` 绑定 `setOnCheckedChangeListener`；`onCheckedChanged` 仅处理 `fine/normal/smooth/suede`，`photo_coloring` 无监听器、无参数下发包 | 只复刻 UI 选中态，不臆造协议字段 |
| `cancel` 取消作业 | `Print2Activity:1619 stopPrinterCommand → cancelJobList(:764) → PSPrinterManager.cancelJob(:447) → AvocadoManager.cancelJob`（`com.hannto.avocado`，报告 §4 已列依赖库缺失） | 保留 UI 与 `cancel` 状态标注、写调试日志，未复刻该 HTTP/JSON 协议 |
| `is_save_picture_layout` | `activity_print.xml:74` 默认 `visibility=gone`，`PrintActivity` 全文无 `setVisibility(0)`，`isSave()` / `getIsSavePictureButton()` 无调用点（反编译失真边界） | 按 P1-6 回填需求仅在存在编辑图时显示；文案与偏好分流严格按源码，未臆造"保存进相册"的下游动作 |
| NFC / 2Pro BLE 配网 / NFC 写标签 | 依赖 `com.hiti.nfc`、`com.hannto.avocado` 与蓝牙栈 | 用户明确跳过，未复刻 |
| 固件升级/降级流程 | `MainActivity:1842/1941` 走 `PHPrinterManager.updateFirmware` 且需官方固件包 | v0.0.30 曾保留"需官方固件包，暂未开放"文案；**v0.0.31 按「杜绝空实现」移除设置页入口**，不保留可点但无实现的假入口 |
| 渲染近似 | `PuzzleView`(1451行)、滤镜/换背景算法、文字对象、`StickerView` | 沿用"数据对齐 + 渲染近似"，代码与文档均标注 |

### 验证

- 三套件 **248 / 97 / 78** 全绿；新增 H30–H47 共 18 条断言，覆盖五批全部关键点，含 `strings.xml` 资源名逐字校验与 U+00A0 解码比对。
- 第四批、第五批各有一次 `hvigorw assembleHap` 冒烟 `BUILD SUCCESSFUL`。
- 版本升至 **0.0.30**（`AppScope/app.json5` versionCode 10000030 / versionName 0.0.30，`AppVersion.FALLBACK` 同步）。

---

## v0.0.31 —— 按「设置域连接门槛」专项审查全部纠偏（2026-12-11）

> 触发：用户发现「多了一个色带提醒的设置」，并要求审查各配置的连接门槛与下发时机；审查报告见
> `docs/SETTINGS_CONNECTION_GATE_REVIEW_20261211.md`。用户指令：**「全部按源码修，杜绝一切自造文案，口头承诺，空实现」**。

### 取证结论（全部有源码行号支撑）

- **色带提醒**：`ColorBandRemindActivity.java`、`activity_save_number_pictures.xml`、`ribbon_reminding` 文案、
  `MainActivity:1143` 分支均真实存在，第三批据此补页本身有据；**但** `activity_printer_settings.xml:37`
  `ribbon_reminding_layout` 为 `android:visibility="gone"`，`MainActivity` 全文只有 `:366 setOnClickListener` 与
  `:1143 onClick`、**无任何 `setVisibility(0)`**，`onResume:435-488` 的可见性控制不含该项 → **源码恒隐藏**。
  另源码 `:46` 显示 `MainActivity.serialNumber`（连接时缓存静态值），整页纯 `ShareDataLocal`、无协议下发。
- **连接门槛**：`MainActivity.onClick` 对需要打印机执行的设置是**入口级硬拦截**——未连接
  `Toast.makeText(..., R.string.toast6 /* 请先连接打印机 */, 0)` + `return`，**根本不进页面**：
  `auto_power_off_layout:1019`、`clean_mode_layout:1030`、`wifi_setting_layout:1207`、
  `router_setting_layout(仅一代):1151`、`ribbon_reminding_layout:1143`、
  `update_layout/roll:1270/1300`(toast78 同值)。`add_date_setting_layout:1016`、`clear_cache:1038`、
  `i2_layout`、`switch_printer*`、文档/帮助入口**无门槛**。
- **源码不存在「先持久化、连接后再补发」机制**：只有纯本地偏好（日期三项、I2 开关、色带统计、
  `route_info` 历史 SSID/密码、份数/水印/光面绒面）会落盘，且在**打印/配网那一刻作为参数随命令使用**。

### 本版修复（审查报告 §6 全部执行）

| 项 | 处置 |
|---|---|
| P0 色带入口 | `SettingsPage` 移除 `RIBBON_REMINDING` 菜单项；`ColorBandRemindPage` 改 `@StorageLink('printerSerial')` 读缓存、删 `getPrinterInfo()` 协议调用，页面作为「不可达但完整实现」保留 |
| P0 自动关机 | 新增 `requireConnected()`（`toast6` 硬拦截）于 `pickAutoOff`；删除 `'已保存，连接打印机后生效'` **空头承诺**（原实现存 `autoOffSec` 后永无重放）；改为 `openSession → setAutoPowerOff → TOAST43_SETTING_DONE` 即时下发，失败 `TOAST42` / `PRINTER_II_SETSLEEPTIME_FAILURE` |
| P1 其他门槛 | `WIFI_MODE_SETTINGS` 加 requireConnected；`ROUTER_MODE_SETTINGS` 用 `isGen1()` 仅一代拦（2Pro 走 BLE 不拦，对齐 `:1151-1163`）；清洁模式复用同一函数 |
| P1 假入口/空实现 | 移除「添加打印机」「打印机内置相册」（设置菜单无对应 id，`AddPrinterActivity` 亦无调用点）、「打印机固件更新」（依赖官方固件包，保留可点即空实现）、「打印机固件降级」（`update_layout_roll` gone）；删除维护页 `'固件升级需完整固件包…暂未开放'` 文案 |
| P2 自造文案 | 新增 40+ `PrinterText` 常量，逐字取自 `strings.xml`；把打印/排版/相册/维护/编辑/机型/首页/我的页**全部交互提示、状态、进度、报错、对话框、按钮文案**收敛到源码常量；删除鸿蒙平台独有工具能力（调试日志导出/复制/清空、通知授权、光感、缓存）的 11 条自造反馈 Toast，改由 UI 状态自反馈 + `hilog`/`DebugLog` 结构化记录 |
| P2 双数据源 | 删除 `fujiAutoFix` 与 `i2MasterSwitch` 冗余键；设置页 `i2_switch` 统一 `I2Switch.setMaster` → `masterSwitch`（同步 5 套 classType 开关），`PrintPage.opt.autoEnhance` 改 `I2Switch.fixGet(classTypeOf(printMode))` |
| 序列号缓存 | `PrinterDiscovery.getPrinterInfo()` 成功时写 `AppStorage('printerSerial'/'firmwareVersion')`；`ConnectPrinterPage.afterConnected()` 触发一次（对齐 `MainActivity.getPrinterInfo2()`） |

### 明确划界（如实标注，不冒充源码文案）

「杜绝自造文案」已覆盖**所有面向用户的交互提示 / 报错 / 状态 / 进度 / 对话框 / 按钮 / Toast**——逐条锚定
`strings.xml` 资源名。仍保留中文的仅为**鸿蒙页面框架标题与平台能力标签**（`关于`/`通用设置`/`主题`/
`机型选择` 等 NavBar 标题、`消息通知`/`光感强度`/`调试日志` 设置项标签、权限弹窗、系统通知与实况窗标题、
`AboutPage` 说明文字）：源码无对应页面/能力，属 UI 结构与平台功能描述，**不是打印机交互文案**；
其中所有「已保存/已完成/已复制」类反馈 Toast 已删除，避免口头承诺。
`DebugLog.section('调试日志已开启'/'调试日志已关闭')` 为真机排查依赖的**日志分节锚点**，属日志内容非 UI 文案，保留并标注。

### 验证

- 三套件 **252 / 98 / 78** 全绿；新增 H48–H50 断言锚定 `visibility="gone"`、`toast6` 拦截点、
  30 组常量逐字比对、I2 单数据源与工具 Toast 清零；同步重写 A1/C2d/C3j/D11-29/H5d/H5e/H7/H13/H30/H36/H39、
  click D/D2/D3/D-G4 等旧断言（原断言把臆造入口与自造文案固化成"正确实现"）。
- 两次 `hvigorw assembleHap` 编译冒烟 `BUILD SUCCESSFUL`（16 s 217 ms / 6 s 402 ms），无新增 ArkTS 错误。
- 版本升至 **0.0.31**（versionCode 10000031 / versionName 0.0.31 / `AppVersion.FALLBACK`）。

## v0.0.32 —— 光感 UI 升级（布局 / 交互 / 光感，语义与门槛零改动）（2026-12-11）

需求：提示文案、连接门槛、语义逻辑继续完整对齐源码；在此前提下按鸿蒙端更优方案升级页面布局与交互，
重点解决「照片增加日期设置页太丑」并加入光感效果；杜绝自造文案、口头承诺、空实现。

### 结论：本次只动「布局 / 交互 / 光感」，业务语义一行未改

- **`LightStyle.ets`**：唯一视觉参数源，`immersiveLightLevel` 四档（adaptive 0.46 / balanced 0.68 /
  high 1.0 / weak 0）派生全部颜色与半径，weak 关闭光感；
- **`AmbientLight.ets`**：页面级柔光叠加层（linearGradient 光带 + 双 radialGradient 冷暖光斑），
  绝对定位 + `hitTestBehavior(None)` 不吞点击，weak 不渲染；页面根 `pageBg` 保留（A17 不变）；
- **`NavBar.ets`**：`@StorageProp` 响应式订阅强度，标题栏柔光即时刷新；Stack 居中 / `stateEffect` 保留；
- **`AddDatePage.ets` 重做**：实时预览卡（按当前三项即时渲染水印）+ 三组可视化直选
  （格式 chip / 位置角标卡 / 颜色色卡）+ 玻璃卡片。`PickerHelper.showSingle` 保留为分组标题 › 的
  源码 `SpinerPopWindow` 单选语义入口，直选与弹窗写同一数据源；`ADD_DATE_CONTENT` / `ADD_DATE_WARN` /
  `DATE_TYPE` / `DISPLAY_POSITION` / `DATE_COLOR` / `BOTTOM_LEFT` / `BOTTOM_RIGHT` / `COLOR_*` 逐字取
  `PrinterText`；三个 `@StorageLink`、SettingsStore 落盘、ImageEditor 水印闭环原样；纯本地项不设门槛；
- **全站 29 页接入柔光 + 10 页玻璃卡片化**；PhotoEditPage 固定暗色画布按设计排除；
- **光感强度不再是空实现**：此前只驱动底栏/Toast，本次接到全站背景、卡片、标题栏、选中辉光。

### 依据与验证

- ArkUI 通用属性（linearGradient / radialGradient / backdropBlur / shadow / hitTestBehavior），
  工程内 NavBar 已用 backdropBlur、ImmersiveHelper 已定义四档强度，非臆造；
- 三套件 **261 / 98 / 78** 全绿，新增 L1–L9 断言固化「语义/门槛/文案零改动」：
  L5 AddDatePage 源码锚点全保留、L6 无硬编码中文 Text、L7 连接门槛零改动且无「连接后生效」空头承诺、
  L8 A17 根背景全保留、L9 玻璃卡片落地 10 页；
- `hvigorw assembleHap` 编译冒烟与正式构建均 `BUILD SUCCESSFUL`；
- 版本升至 **0.0.32**（versionCode 10000032 / versionName 0.0.32 / `AppVersion.FALLBACK`）；
- 详见 `docs/LIGHT_UI_REDESIGN_20261211.md` 与可交互预览 `docs/light-ui-preview.html`。

---

## v0.0.33 —— 屏幕适配修复（全宽卡片右边界被裁）（2026-12-11）

### 触发与结论

用户截图反馈「关于」「通用设置」两页玻璃卡片右边看不到边界，要求排查其他页面是否有同样问题。
排查结论：**同一个 bug 影响 7 个页面**（6 张玻璃卡片 + `WifiJumpPage` 普通卡片），另有 1 处同类宽度累加问题（`PrintAlbumPage` 网格 3 列累计 103.5%）。

### 根因（有官方文档依据，非推测）

v0.0.32 追加玻璃样式链时，把 `.margin({ left: 16, right: 16 })` 加在已为 `.width('100%')` 的容器上。
OpenHarmony《尺寸设置》明确「子组件交叉轴的大小与 margin 的和为整体」「子组件宽大于父宽会画出父组件范围」，
即整体宽度 = 100% + 32vp，右侧 16vp 被裁 —— 左圆角可见、右描边/圆角/阴影不可见，与截图完全一致。
`width('100%') + padding 左右` 不溢出（内边距包含在组件尺寸内），故 `AddDatePage` / `ProfilePage` / `CleanModePage` 等用父级 padding 提供留白的页面不受影响。

### 修复（只动一行宽度）

- 6 张玻璃卡片：`width('100%')` → `width('calc(100% - 32vp)')`（`WifiJumpPage` 为 24vp）；
- 左右 margin、玻璃底/模糊/描边/圆角/阴影、强度联动全部保留，杜绝「删样式假装修好」；
- `PrintAlbumPage` 网格项 `31% + 3.5%` → `30% + 3%`（3 列 99%，不再换行错乱）；
- **零新增文案、零改动语义/门槛/数据源**：所有 `PrinterText`、`requireConnected`、`toast6`、根 `pageBg` 原样。

### 依据与验证

- `calc` 为 ArkUI API 10+ 官方能力（width 支持百分比与 vp 混合运算），`hvigorw assembleHap` 编译通过；
- 三套件 **266 / 98 / 78** 全绿；新增 M1–M5 断言：M1 全量禁止 `width('100%') + 左右 margin` 残留、
  M2/M3 校验 calc 与留白成对保留、M4 网格累计 ≤100%、M5 校验锚点未动；
- 浏览器按 border-box 等价复现并实测三档屏宽：修复前右边界恒 +16px 溢出、边界不可见；
  修复后恒为屏宽 −16px、边界可见且随屏宽自适应（详见 `docs/screen-fit-check.html`）；
- 版本升至 **0.0.33**（versionCode 10000033 / versionName 0.0.33 / `AppVersion.FALLBACK`）；
- 详见 `docs/SCREEN_FIT_FIX_20261211.md`。真机观感（calc / backdropBlur）仍需 HarmonyOS NEXT 设备确认。

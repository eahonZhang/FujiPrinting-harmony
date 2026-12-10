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

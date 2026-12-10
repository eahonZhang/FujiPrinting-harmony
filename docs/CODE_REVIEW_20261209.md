# 鸿蒙版整体逻辑 Review —— 逐项对照安卓反编译源码

> 对照基准：`reference/android/sources/`（jadx 全量反编译 `com.asdc.fushi` 5.36.K01-CN）
> 被审对象：`entry/src/main/ets/`（0.0.6，约 8971 行）
> 日期：2026-12-09　性质：静态源码对照 + 逻辑推演，非真机抓包
> 原则：每条结论都给出双方源码位置；没有源码依据的一律标注"待真机验证"，不做臆断。

---

## 一、逐字节核对通过的部分（对齐良好）

| 项目 | 安卓源码依据 | 鸿蒙实现 | 结论 |
|---|---|---|---|
| 认证帧 | `HitiPPR_PrinterCommand.java:882` `Authentication_Request()`，密码 `m_strInputPassword="hiti"`(L41)，opcode STAT=0x10 / SETQ=0x11 | `authenticate()` L549：hiti/hiti，字节序列一致 | ✅ 一致 |
| 状态查询请求 | L960 `Get_Printer_Status_Request()` = `{0,9,0x80,0,3,2,-1}` | `REQ_PRINTER_STATUS` L29 | ✅ 一致 |
| createJob 请求 | L964 = `{0,9,0x80,0,2,1,-1}` | `createJob()` L580 | ✅ 一致 |
| startJob 请求 | L968 `Start_Job_Request()`，74 字节 TLV，opcode DECREMENTQ=0x16 / APPEND=0x0E / APPENDQ=0x19 | `startJob()` L585-605 逐字段对照 74 字节全部吻合 | ✅ 一致 |
| sendData 数据头 | L978 = 28 字节 `{0,9,0x80,0,4,3,3,2,1,4,<jobId>,1,4,1,1,0,3,4,2,4,<size>,-1}` | `sendData()` L619-625 | ✅ 一致 |
| getJobStatus 请求 | L974 = 15 字节 `{0,9,0x80,0,3,1,3,2,1,4,<jobId>,-1}` | `getJobStatus()` L1021 | ✅ 一致 |
| 成功判据 | L838 `CheckCommandSuccess()`：`resp[2]==0x40 && resp[3]==0x00` | `isSuccess()` L533 | ✅ 一致 |
| 状态码解析 | `HitiPPR_GetPSC.java:238` `m_AttrPrinterStatus=readData[10]`；忙标志 `readData[3]&0x80`(L256)；枚举 0/1/2/3 (`PrinterCommand.java:866`) | `getPrinterStatus()` L694：`statusCode=resp[10]`、`busy=resp[3]&0x80`、`describeStatus` 0-3 | ✅ 一致 |
| 作业参数 bFrmt/bType | `SendPhotoPrinbiz.java:286,290` / `QuickPrint.java:620,623`：bFrmt=1、bType=1 | `PrintJobOptions` L66-70：bFrmt=1、bType=1 | ✅ 一致（含之前修复） |
| 其余请求常量 | PRINT_FRAME / INFO / NETWORK / CLEAN / PAPER_JAM / ERROR_RECOVERY / FIRMWARE / PRODUCT_ID / CAPABILITIES | L27-47 各 `REQ_*` | ✅ 逐字节一致 |
| 设备发现服务类型 | `NsdHelper.java:14-15` `_htipp._tcp` / `_htconf._tcp` | `SERVICE_TYPES` L20-22 | ✅ 一致（尾点差异见 §2.5） |
| 连接守护参数 | 安卓 3s 轮询 + WiFi 广播 + 10 次阈值（历史反编译结论） | `Index.ets` L70/72/74：3000ms / 10 次 / 2000ms | ✅ 对齐 |

---

## 二、发现的差异与风险点

### 🔴 P1-1　createJob 未读回打印机分配的 jobId（有明确源码依据）

- **安卓**：`HitiPPR_SendPhotoPrinbiz.java:355-358`、`:357`，`QuickPrint.java:745`——createJob 成功应答是 **8 字节**，`resp[7]==0xFF` 才算成功，真正的作业号从 `resp[3..6]` 读回：
  ```java
  if (this.m_lpReadData[7] == -1) {
      this.m_OneJob.shJobId = ByteConvertUtility.ByteToInt(this.m_lpReadData, 3, 4);
      ...
  }
  ```
  后续 `startJob / sendData / getJobStatus` 全部使用这个**打印机返回的** jobId。
- **鸿蒙**：`createJob()` L579 只返回 boolean（且 `transact(...,4,...)` 只等 4 字节），`jobId` 恒为本地字段 L156 初值 0，`sendPrintJob()` L675 每次 `this.jobId++`。
- **影响**：如果固件在 createJob 应答里返回非 0 的 jobId，鸿蒙用本地 0 发 startJob/sendData，会出现"作业号不匹配"。这可能与之前真机 `startJob failed / 参数未被打印机接受` 相关（当时把本地 jobId 由 1 改 0 只是碰巧对齐了初值，并非真机制）。
- **建议**：`createJob()` 改为读 8 字节应答，校验 `resp[7]==0xFF` 后 `jobId = byteToInt(resp,3,4)`，并让 startJob/sendData/getJobStatus 统一使用；`sendPrintJob` 不再自增本地 jobId。
- **风险**：需真机确认小俏印 createJob 应答是否真含非 0 jobId——但按安卓源码，这是必经流程，建议修正。

### 🟠 P1-2　sendData 未分段发送 / MaskHeader 算法简化（有源码依据，需真机验证）

- **安卓**：`Send_Data_Request()`(L978-1004) 循环分段，每批最多 `lSize`，`iTotalSize` 递减直到 0，且 `iTotal>1` 时才追加 mask/duplex 段；`MaskHeader()`(L1006) 按总段数构造位图头。
- **鸿蒙**：`sendData()` L616-641 一次性 `send(28字节头) → send(9字节mask) → send(全部imageData)`，mask 固定 `[0x01,0,0,0,1,<segLen>]`（`segLen=len+9`）。
- **影响**：小图可能正常；大图（接近 10MB 阈值）在安卓侧会分段，鸿蒙侧一次性发送，可能触发固件缓冲/超时。
- **建议**：真机用小尺寸 JPEG 验证打印完整性；若大图失败，再按安卓 `iTotalSize` 分段逻辑补齐。

### 🟠 P1-3　打印进度"每张帧数=5"无源码依据（待真机校准）

- **安卓**：`GetPrinterPageNumber()`(`PrinterCommand.java:1181-1202`) 按机型换算——P231/P232 帧数直接等于页数、`P310W/P461/P462` 除以 **4**、P520L/P750L 直接返回帧数。反编译源码里**没有"除 5"**的逻辑。
- **鸿蒙**：`FRAMES_PER_PHOTO = 5`（L17），`waitForPrintComplete()` L920 用 `帧差/5` 算张数。注释称"HaveSilver(1)+4=5"，此说法在反编译源码中未找到直接出处。
- **影响**：进度条张数可能与实际不符（多算或少算张数），影响"是否打完"的判定。
- **建议**：真机打印 1 张，记录 `getPrintFrame()` 的帧差实测值，再据实修正；或改为按机型常量换算。

### 🔴 P2-1【0.0.11 已修复】状态字节偏移错误 —— "长期报 code=0 初始化中"的真正根因

- **根因**：安卓 `HitiPPR_PrinterCommand.java:826` `DecideNextStepAndPrepareReadBuff(i, i2, ...)` 设 `m_offsetRead=i2`；`ReadResponse(L518)` 从 `m_lpReadData[m_offsetRead]` 起读。状态查询是**两段读**：`PrepareReadBuff(7,0)` 读 7 字节头 → `CheckCommandSuccess()` 验 `[2]=0x40 [3]=0x00`；再 `PrepareReadBuff(17,0)` 读 17 字节 payload，**offset=0 覆盖缓冲开头**。
- 所以源码里的下标 `readData[10]`（状态码）、`[3]`（忙标志）、`[15]`（错误类型）、`[16]`（错误描述包标志）都是相对 **17 字节 payload** 的，**不是整帧**。鸿蒙 `transact` 一次收满整帧（7 字节头 + 17 字节 payload = 24 字节），旧版直接套用源码下标，把整帧 `[10]`（其实是 payload[3] 忙标志，恒 0）当成状态码 → 恒报 `code=0 → 初始化中`。
- **真机证据**（2026-12-09 日志）：状态整帧 `00 09 40 00 03 02 08 03 03 03 00 00 00 01 03 04 01 01 01 03 05 01 00 ff`：整帧 `[17]`=payload[10]=`0x01`=IDLE（就绪）；忙标志 payload[3]=整帧[10]=`0x00`；错误描述包标志 payload[16]=整帧[23]=`0xFF`（无描述包）。且打印机能 `createJob` 成功并分配 jobId=1，确证就绪——证明此前"固件恒报 0"的判断本身就是错误偏移导致的误读。
- **修复**（0.0.11）：状态码字段统一 +7 —— `statusCode=resp[17]`、`busy=resp[10]&0x80`、`errorType=resp[22]`、`parseErrorDescription` 的 descFlag/len/内容偏移 = `resp[23]/resp[26]/resp[27]`。就绪文案 code=1 用源码 `PRINT_WAITING` "打印机待机中"（strings.xml 无 PRINTER_STATUS_IDLE 中文，遵用户"不臆造"原则选用源码已有文案）；PrintPage 空文案兜底由 INITIALIZING 改 STANDBY。测试 D11-30/31/32 覆盖。
- 门控策略不变：判定在线只看是否收到有效应答，状态仅作展示、不拦截打印。

### 🟡 P2-2　mDNS 服务类型尾点 / .local. 差异（待真机验证）

- **安卓**：`DiscoverPrinter.java:50-58` 按机型——P462 用 `_ffipp._tcp.local.`/`_ffconf._tcp.local.`，其余用 `_htipp._tcp.local.`/`_htconf._tcp.local.`；而 `NsdHelper.java:14-15` 用不带 `.local.` 的写法。
- **鸿蒙**：固定 `_htipp._tcp.`/`_htconf._tcp.`（L21-22）。
- **影响**：鸿蒙 `createDiscoveryService` 对尾点/`.local.` 的接受度与安卓 NSD 不同；小俏印若属 P462，服务前缀应为 `ff` 而非 `ht`。
- **建议**：真机观察 `serviceFound` 是否触发；若无结果，尝试补 `.local.` 或改用机型对应前缀。

### 🟡 P2-3　NFC 功能未移植（已知缺口）

- **安卓**：存在 `com/hiti/nfc/` 完整 NFC 类，标签为自定义 MIME `application/asdc.fushi` + AAR `android.com:pkg`。
- **鸿蒙**：`entry/src/main/ets/` 中**无任何 NFC/NDEF 代码**，`module.json5` 也无 skills/AppLinking 声明。
- **结论**：与既有分析一致——鸿蒙碰一碰依赖 NDEF URI + skills，原安卓标签无法直接跳转；如需支持，须重写标签并改 App 解析 URI。当前版本等同"未实现"，非回归缺陷。

### 🟢 P3-1　幽灵设备 / 重复搜索修复（本轮新增，已对照确认）

- 直连探测已由纯 TCP 升级为 `probePrinterByProtocol()`（认证+状态双握手），杜绝把网关误判为打印机；`resetDiscovery()` 每轮清空 `found`。两项为鸿蒙侧自行加固，安卓无对应（安卓靠 NSD 不硬编码网关），逻辑方向正确。

---

## 三、整体结论

1. **协议主干高度对齐**：请求常量、认证帧、74 字节 startJob、28 字节 sendData 头、isSuccess 判据、状态码字节位置、作业参数——逐字节与安卓反编译源码吻合，这部分质量高。
2. **最值得修的是 P1-1（jobId 读回）**：这是有强源码依据的机制差异，且可能关联历史 `startJob failed`，建议优先。
3. **P1-2/P1-3 需真机数据校准**：分段发送与每张帧数无法仅靠静态源码定论，建议真机抓 `getPrintFrame()` 与大图打印验证后再定。
4. **P2 项为已知/有意偏离**：初始化中可打印、NFC 未移植均有历史真机/架构依据，非缺陷。

> 本次为静态 review，未修改任何代码，未提交、未推送。是否按上述建议修复（尤其 P1-1），请指示。

---

## 四、0x42 打印失败的源码彻查（2026-12-10，无抓包纯静态）

真机现象：`createJob` 成功（jobId=1）、状态 IDLE、startJob 请求 74 字节，应答恒为 `00 09 42 03 02 02 ff`（`[2]=0x42` 否定应答）。有纸/无纸两次完全一致 → 与纸无关，是作业启动阶段被拒。

### 源码逐层结论

1. **应答处理一致**：`CheckCommandSuccess()`（`HitiPPR_PrinterCommand.java:838`）权威判据 `[2]==0x40 && [3]==0`；`SendPhotoPrinbiz` case16 / `QuickPrint` case23 对 startJob 应答只判此项，非 0x40 一律 `Step_Error`，不读错误描述包。`0x42` 的子码源码只定义 `2`（可继续发帧）、`5`（数据请求），**`3` 无语义定义**。鸿蒙处理与源码一致。
2. **请求结构逐字节一致**：源码 `Start_Job_Request()`（L971）74 字节模板 vs 鸿蒙 `startJob()`（L640-659）逐字段比对，opcode（0x16/0x0E/0x19）与所有常量偏移完全一致。
3. **★根因候选——参数值落在源码合法集合之外**（此前从未核对）：

| 参数 | 源码取值链路（手机打印 `printPhotoFromMobile`） | 合法输出集合 | 鸿蒙真机值 | 是否合法 |
|---|---|---|---|---|
| `bMSize` | `SetPrinterInfo(2,...)` → `GetMediaSize(2)=1` | {1,2,3,5,-1} | **4** | ❌ 源码从不输出4 |
| `bPrintLayout` | `GetPrintLayout(2)=1` | {1,2,3,5,8,12,-1} | **0** | ❌ 源码从不输出0 |
| `bSharpen` | `sharpenValue=4` → `GetSarpenValue(4)=-96=0xA0` | {0x80,0x88,...0xC0} | **2** | ❌ 源码从不输出2 |
| `bQlty` | `isFine=false`→1 / `true`→2 | {1,2} | 2 | ✅ 合法（但对应"高清"，与 UI 选 standard 不符） |
| `bType`/`bFrmt` | 恒 1 | {1} | 1 | ✅ |

   源码链路：`PHPrinterManager.printPhotoFromMobile` → `setJobBasicValue(job,...,sharpenValue=4)` → `PrintSend.setPrintSetting` → `MobileUtility.SetPrinterInfo(2,z,false,isFine?2:1,4)` → `BasicCommand.getPrinterInfo` → `GetMediaSize/GetPrintLayout/GetSarpenValue`。

   鸿蒙 `PrintPage.ets:318-322` 自造映射：`bMSize=6英寸?4:3`、`bQlty=high?3:2`、`bSharpen=printSharpen(1-3)`——三个值都不在源码协议枚举内。`ImageUtil` 注释"4=6寸"亦无源码依据（源码 6寸=type 2→`GetMediaSize=1`）。

### 结论与建议

- 这是目前**唯一有确凿源码依据**的 startJob 被拒原因：打印机在作业启动阶段校验参数，遇到非法介质/锐化码直接 `0x42` 拒绝，故与纸状态无关。
- 受限于无抓包、`0x42 03` 子码源码无定义，**不能 100% 断定**；但参数值违反源码枚举是铁证，符合"有纸无纸同样失败"的现象。
- **修复方向**（待用户拍板）：把 `PrintPage` 的 UI 选项映射改为源码链路值——6寸 `bMSize=1`、`bPrintLayout=1`；锐化 `GetSarpenValue(sharpenValue)`（弱1→0x88/中2→0x90/强3→0x98，默认4→0xA0）；质量 standard=1、high=2。同步修正 `ImageUtil.targetSizeForMSize` 的判定值。

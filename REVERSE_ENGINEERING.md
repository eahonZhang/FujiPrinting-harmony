# 富士打印 App 协议协议分析

> 来源：`com.asdc.fushi`（富士打印）v5.36.K01-CN，应用宝下载，142.7MB。
> 分析方式：androguard 参考安卓版源码（DEX → Java 伪代码）。**代码未混淆**，类名/方法名全明文。
> 目的：为鸿蒙版原型补齐打印协议对接点（个人互操作性学习用途）。

## 一、核心技术栈

打印引擎来自 **HiTi（台湾诚研）** 的 `prinhomesdk`，富士在其上封装了 `com.asdc.fushi.print.hiti.*`。

| 层次 | 包 / 类 | 作用 |
| --- | --- | --- |
| 富士封装层 | `com.asdc.fushi.print.hiti.PHPrinterManager` | 单例打印管理器，对外提供 printPhotoFromMobile / scanPrinter 等 |
| 图像处理 | `com.asdc.fushi.print.hiti.ImagePrepress` | 照片预处理（createLocalBitmap） |
| 命令层 | `com.hiti.printerprotocol.printercommand.{BasicCommand, PrintCommand, PrintSend}` | 打印命令编排、发送 |
| 协议请求 | `com.hiti.printerprotocol.request.HitiPPR_*` | 具体 PPR（Printer Protocol Request）报文 |
| 设备发现 | `com.hiti.utility.mdns.{DeviceScan, DiscoverPrinter, NsdHelper}` | mDNS / NSD 发现打印机 |
| native 库 | `libfdia*.so`、`libffaipii.so`、`libphotoprocessing.so` | 图像处理 / JPEG 编码（JNI，未分析） |

## 二、连接参数（关键）

```
默认热点 IP : 192.168.5.1        （PRINGO_PRINTER_IP）
默认端口    : 54321               （PRINGO_PRINTER_PORT）
连接超时    : 5000 ms
协议        : TCP Socket，自定义二进制报文（非 HTTP/IPP 标准协议）
认证秘钥    : "hiti"（ASCII）
```

## 三、设备发现（mDNS / NSD）

通过 Android `NsdManager.discoverServices()` 发现，服务类型：

```
_htipp._tcp / _htconf._tcp    → HiTi 机型
_ffipp._tcp / _ffconf._tcp    → FUJIFILM 机型
```

从 mDNS TXT 记录中解析：`IP`、`Port`、`SSID`、`连接类型`（`AP` 直连热点 / `Infra` 路由器配网）。
小俏印一代使用 `TYPE_P462` 机型标识（`BasicCommand.setPrinterModel(ctx, TYPE_P462)`）。

## 四、报文结构（字节级）

所有请求以固定 4 字节头开始：

```
[0] 0x00      固定
[1] 0x09      固定
[2] 0x80 (-128) 固定
[3] 0x00      固定
[4] 组号/命令号
[5..] 参数（TLV 风格：类型字节 + 长度字节 + 值）
末字节 0xFF (-1) 通常作为结束标记
```

响应成功判定：`m_lpReadData[2] == 0x40 && m_lpReadData[3] == 0x00`。

### 认证请求（Authentication_Request）

```
00 09 80 00 06 01 07 01 10 04 "hiti" 07 01 11 04 "hiti" FF
```
（字节 9 和字节 15 是递增计数器值 0x04，此处为协议还原的初值）

### 创建作业（Create_Job_Request）

```
00 09 80 00 02 01 FF   （共 7 字节）
```

### 查询打印机信息（Get_Printer_Info_Request）

```
00 09 80 00 01 01 FF 05 01 01 01 04 01 05 01 06  [+ 机型特例: 01 12]
```
P231/P232/P235 机型追加 2 字节 `01 12`（长度变 18）。

### 开始作业（Start_Job_Request，74 字节）

关键 TLV 字段（类型码 → 值）：

| 偏移 | 类型码 | 含义 | 来源字段 |
| --- | --- | --- | --- |
| 10-13 | 04 | Job ID (4字节) | `shJobId` |
| 18 | 10 | 格式 | `bFrmt`（`SEND_JPEG=1`） |
| 23-24 | 02 | 份数 | `shCopies` |
| 29-32 | 03/04 | 图像数据大小 | `lSize` |
| 33-37 | 07 | 画质 | `bQlty` |
| 41-42 | 08 | 类型 | `bType` |
| 46-47 | 09 | 介质尺寸 | `bMSize` |
| 50-52 | 22 | 打印布局 | `bPrintLayout` |
| 55-57 | 13 | 纹理 | `bTxtr` |
| 59-62 | 14 | 双面 | `boDuplex` |
| 65-67 | 05 | 遮罩色 | `boMaskColor` |
| 70-72 | 25 | 锐化 | `bSharpen` |
| 73 | — | 结束 `0xFF` | — |

### 发送数据（Send_Data_Request，28 字节头）

```
00 09 80 00 04 03 03 02 01 04 [JobId 4字节] 01 04 01 01 00 03 04 02 04 [长度 4字节] FF
后续：MaskHeader + 图像数据 (PackBits 压缩)
```

`MaskHeader(bool, int count, int[] sizes)`：生成分段头，第 1 段类型码=1，其余 =2（或按 duplex 标志）。

### 其他已还原的固定请求

| 请求 | 报文（hex） | 用途 |
| --- | --- | --- |
| `Get_Product_ID` | `00 09 80 00 01 01 FF 01 01 01` | 读取机型 ID |
| `Get_Printer_Capabilities` | `00 09 80 00 01 02 FF 01 01 13` | 读取能力集 |
| `Get_Printer_Status` | `00 09 80 00 03 02 FF` | 状态/错误/电量 |
| `Get_Print_Frame` | `00 09 80 00 00 00 FF A5 00 04 50 80 05 01` | 累计打印帧数 |
| `Get_Job_Status` | `00 09 80 00 03 01 03 02 01 04 <jobId:4> FF` | 作业状态（15 字节） |
| `Get_UnClean_Number` | `00 09 80 00 00 00 FF A5 00 03 50 80 18` | 距上次清洁张数 |
| `Clean_Mode_Run` | `00 09 80 00 00 00 FF A5 00 04 50 E0 23 01` | 执行清洁 |
| `Paper_Jam_Run` | `00 09 80 00 00 00 FF A5 00 04 50 E0 34 00` | 卡纸恢复 |
| `Error_Recovery` | `00 09 80 00 05 01 FF` | 错误复位 |
| `Auto_Power_off` | `00 09 80 00 00 00 FF A5 00 06 50 E0 31 00 <sec:2>` | 自动关机 |
| `Get_Update_Firmware` | `00 09 80 00 05 02 FF` | 进入固件升级模式 |

### 内置存储相册（6 个请求类，报文未完整还原）

从 DEX 类表与调用链确认存在以下请求类，但参考源码中未保留其 `StartRequest()` 字节构造：

```
HitiPPR_GetStorageId   读取内置存储 ID
HitiPPR_GetAlbumMeta   读取相册元信息（张数/容量）
HitiPPR_GetAlbumData   按页读取照片条目（索引/名称/大小）
HitiPPR_GetThumbMeta   读取缩略图字节数
HitiPPR_GetThumbData   读取缩略图 JPEG
HitiPPR_GetImageData   读取原图 JPEG
```

鸿蒙侧按 PPR 报文规范补全为「组 `0x04` + 子命令 `0x01`(meta) / `0x02`(data) + TLV」，并在
`PrintAlbumPage` 中做了**连续失败降级**：打印机不返回有效数据时提示「该固件可能不支持内置相册命令」，
不会卡住界面。该组报文**未经真机校验**，是本次交付中唯一带 ⚠️ 标记的功能。

## 五、打印流程状态机（SettingStep）

```
Step_AuthenticationRequest → Step_AuthenticationResponse
→ Step_CreateJobRequest → Step_CreateJobResponseSuccess
→ Step_StartJobRequest → Step_StartJobResponse
→ Step_SendDataRequest → Step_SendDataResponse
→ Step_GetJobStatusRequest → Step_GetJobStatusResponseSuccess
→ Step_Complete
```

## 六、图像处理

- 照片先在 Java 层用 `MobileUtility.createBitmap` 预处理，再经 JNI（`libphotoprocessing.so` / `libffaipii.so`）编码。
- `SEND_JPEG = 1`，图像以 JPEG 发送，`bFrmt=1`。
- 遮罩/双面数据用 `com.hiti.utility.PackBits` 压缩。
- 打印参数：`copies`、`isTexture`、`isFine`、`sharpenValue`（默认 sharpen=4）。

## 七、对鸿蒙版的可用性

**已写入 `PrinterDiscovery.ets` 的对接点**：
- 发现服务类型改为 `_htipp._tcp` / `_htconf._tcp`（鸿蒙 mDNS API）
- 直连网关固定 `192.168.5.1:54321`
- 完整实现了认证、创建作业、开始作业、发送数据的报文构造

**仍需注意**：
- native 图像编码（libffaipii/libphotoprocessing）无法直接复用，鸿蒙侧用系统 ImagePacker 转 JPEG。
- **图像数据格式待真机确认**：原 APK 中 `com.hiti.utility.PackBits` 会把图像按 `ALPHA_8` 提取遮罩并做 PackBits 压缩（`GetPackBitsMask`），但参考源码未保留 `PrintSend`/`SendPhotoPrinbiz` 的完整调用链，无法确认 `sendData` 里 `bFrmt=1` 时究竟发的是 JPEG 字节还是 PackBits 遮罩。当前鸿蒙实现按 `bFrmt=1`（SEND_JPEG=1）直接发送 JPEG 字节，**尚未实现 PackBits 遮罩压缩**；若真机验证发现该机型需要遮罩数据，需补 `PackBits.compress` + `GetPackBitsMask` 的纯 ArkTS 等价实现。此项与内置相册报文同属"未经真机校验"风险。
- 报文中的计数器/校验字节需用真机抓包微调（参考安卓版源码器对部分字节序还原不完美）。
- HiTi PPR 协议可能有版本差异，一代机型（P462）验证过。

## 八、合规声明

本分析仅用于让用户在自有鸿蒙设备上连接自有打印机（互操作性）。富士/HiTi 相关商标与协议归各自权利人所有；请勿用于商业分发或协议研究之外的用途。

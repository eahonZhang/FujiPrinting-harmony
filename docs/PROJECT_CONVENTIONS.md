# 项目约定：问题排查与修复方法

> 适用范围：本项目（富士打印鸿蒙版）后续所有 bug 排查、行为答疑、功能修复。
> 这是团队/个人长期约定，优先级高于临时性判断。

## 一、核心方法：先源码，后 SDK

遇到问题（断线、超时、状态不同步、配网、协议交互等）时，**按以下顺序**处理，不得反过来凭空设计：

1. **先查安卓参考源码**，弄清原版行为与意图：
   - 源码位置：`reference/android/sources/com/asdc/fushi/`
   - 协议/命令层：`print/hiti/PHPrinterManager.java`、`print/hiti/PrinterUtil.java`、`print/hannto/PSPrinterManager.java`
   - Wi-Fi/配网：`print/PrintWifiManager.java`、`ui/setting/RouteSettingsActivity.java`
   - 连接状态机与掉线：`ui/MainActivity.java`（`getPrinterStatus()` / `onDisconnect()` / `onEventMainThread()`）
   - 协议还原报告：`REVERSE_ENGINEERING.md`
   - 先回答三个问题：原版在什么条件下触发？用什么信号判定（广播/轮询/回调）？有没有时序细节（延迟、去抖、重试次数）？

2. **再查鸿蒙 SDK 是否有更优解**，不要盲目照搬安卓：
   - SDK 声明位置：`$DEVECO_SDK_HOME/.../ets/api/@ohos.*.d.ts`（本机 `/root/harmony-sdk/command-line-tools/sdk/default/openharmony/ets/api/`）
   - 关注 `@ohos.wifiManager.d.ts`、`@ohos.net.socket.d.ts`、`@ohos.photoAccessHelper` 等
   - 对照 `@permission` / `@since` / `@syscap` / `@throws`：安卓靠系统权限或广播能做到的事，鸿蒙三方应用**未必有权限**。照搬前先确认权限是否声明、是否普通应用可申请。
   - 若鸿蒙有更贴合的 API（事件订阅、同步读取、系统能力），优先用鸿蒙原生能力；若没有，用等效机制实现并注明差异。

3. **落地时把"源码依据 + SDK 依据 + 权限/版本约束"写进代码注释**，方便后来者追溯，避免重复踩坑。

### 为什么要这样
- 安卓源码是已量产验证的行为基准，很多"看似多余的等待/去抖/重试"其实对应真机时序坑，鸿蒙照搬或直接简化都会出问题。
- 但鸿蒙不是安卓：权限模型、socket 行为、Wi-Fi 事件、后台定时器冻结机制都不同；SDK 常提供比"照搬轮询"更优的事件/同步 API。
- 结论：**源码定语义，SDK 定实现方式**；两者冲突时以权限可申请、真机可验证的一方为准，并在注释里说明取舍。

## 二、已确立的行为基准（源码 + SDK 对照结论）

### 1. 断线判定（直连 / 路由模式统一，源码不分模式）
- 源码：`PrintWifiManager.NetworkConnectChangedReceiver` 监听 `android.net.wifi.STATE_CHANGE`，`DISCONNECTED` → 2s `disconnectTimer` → `WIFI_DISCONNECT` 事件 → `MainActivity.onEventMainThread` → `onDisconnect()`。
- 源码：`MainActivity$34.getPrinterStatus()` 3s 轮询，仅在返回 `"获取信息超时"` 时 `connectTimeOutNumber++`，`>=10` 两阶段（先 `discoverWlanDevice` 重建，再 `onDisconnect`+停定时器）。
- 鸿蒙实现：`Index.ets` 用 `wifiConnectionChange`（对应 STATE_CHANGE）+ 1.5s 状态轮询；路由模式关机会话半开、无 WiFi 广播，靠 `noResponse`（RX len=0）连续 2 次快速判离线。

### 2. 配网切路由后对旧网关的无效重连（2026-12-12 修复）
- **源码做法**（`RouteSettingsActivity`）：点保存 → `openInfraMode()` 下发 Configure_Infra 命令 → 回调 `setWifiModeDone()` 里做三件事：① 起线程 `doDisconnWhenModifyMode()` → `PrintWifiManager.disconnectWifi()`（`removeNetwork` + `disconnect` 主动断开手机 WiFi）② `isConnecting = false` ③ `stopCommand()` + `finish()` 结束页面。即：**主动断网 + 停连接状态 + 停命令 + 关页面**，从源头杜绝守护层继续对旧网关发探测。
- **鸿蒙 SDK 对照**：`wifiManager.disconnect()` 从 API 15 起可用（`@ohos.wifiManager.d.ts:493`），但需 `ohos.permission.SET_WIFI_INFO` + (`MANAGE_WIFI_CONNECTION` / `MANAGE_ENTERPRISE_WIFI_CONNECTION`)，这些是 system_basic 级权限，三方应用拿不到；当前清单只声明了 `GET_WIFI_INFO`。因此**不能照搬源码的主动断网**。
- **鸿蒙等效实现**：切网命令（`Configure_Infra_NetWork_Setting_Request`, mode=1）成功后开启 12s "旧网关抑制窗口"（`PrinterDiscovery.suppressLegacyGateway()`），窗口内 `openSession()` 对 `192.168.5.1` 一律拒绝；`Index.checkConnection()` 在窗口内直接判离线；收到 `wifiConnectionChange connected=1`（手机连上新 WiFi）立即 `clearLegacyGatewaySuppression()`。窗口只作超时兜底。

### 3. 断线显示慢（2026-12-12 修复）
- 源码最快路径是 WiFi 广播（2s 去抖），不是轮询。鸿蒙需同时监听 `wifiConnectionChange`（连接态，0/1）而非只监听 `wifiStateChange`（WiFi 开关态）；路由模式关机无广播时用 `noResponse` 快速路径补齐。

### 4. 判断"手机是否连在打印机热点"——必须用 SSID，不能用手机 IP 段（2026-12-13 修复）
- **源码**：从不用手机 IP 判热点，而是当前 WiFi SSID 与打印机热点名比较：
  - `MainActivity.getWifiName()` = `getConnectionInfo().getSSID().replaceAll("\"","")`；
  - `MainActivity` NFC/配网流程 `getConnectWifi().getSSID().equals("\"" + printssid + "\"")`；
  - `PrintWifiManager.connectPrinterWifi()` = `isWifiConnected() && ssid.equals(当前SSID)`。
  - `printssid`/`mSSID` 由配网/NFC/连接成功(`PRINTER_CONNECT`)/读回设置(`getSettingInfo`)时记录。
- **为什么不能用 IP 段**：`192.168.5.x` 只是打印机热点 DHCP 的默认网段；家用路由器也可能用同网段，届时 IP 段判断会把家用 WiFi 误判成打印机热点。
- **鸿蒙 SDK**（更优）：`wifiManager.getLinkedInfoSync().ssid`（API 18+，本项目 26）同步读取，权限仅需已声明的 `GET_WIFI_INFO`，对标源码 `getWifiName()`。
- **落地**：`PrinterDiscovery.isOnPrinterHotspot()` 改为 **SSID 优先 + IP 段降级 + 协议兜底**：
  - SSID 基准 `printerHotspotSsid` 仅在直连网关 `192.168.5.1` 认证成功时记录当时 SSID（那一刻必在热点；不可用 `getStoredNetworkCredential()` 读回值，路由模式下它可能是家用 WiFi 名，会污染基准）；
  - 有基准且当前 SSID 可读 → 以 SSID 相等为准；冷启动无基准时降级 IP 段；
  - 始终保留 `probePrinterByProtocol` 认证+状态双应答兜底，非打印机通不过握手，不会误加幽灵设备。
  - 3 个调用点（openSession 守卫、扫描开头探测、6s 兜底探测）自动受益。

### 5. 图片资源来源：从参考 APK 提取并入库（2026-12-13）
- 参考 APK（`com.asdc.fushi` v5.36.K01-CN，应用宝下载，MD5 `966563FCFB3283476599C07BA433B598`，142.7MB）从应用宝 CDN 获取；`reference/android/` 的反编译产物只保留源码文本，**不含位图资源**。需要图片时从 APK 解包：
  - `assets/template/*.png`（38 个）、`assets/template2/*.png`（31 个）：模板边框叠加层，1200×1800 / 1800×1200 RGBA，中心 alpha=0、边框 alpha=255；
  - `assets/thumbnail/template/*.png`（38 个）：模板缩略图；
  - `assets/INFO_PRINGO/images/*`（14 张）：使用帮助 HTML 引用的图片（installing_paper_*/installing_ribbon_*/logo/NFC/gotop）。
- 鸿蒙落位：`entry/src/main/resources/rawfile/` 下 `template/`、`template2/`、`thumbnail/template/`、`INFO_PRINGO/images/`（HTML 相对路径 `images/xxx` 需此结构）。
- 模板合成：`StencilPrintingActivity:550 applyStickers()` 的 StickerTask 算法源码不可考；鸿蒙用 `ImageUtil.composeStencilToJpeg`（照片 cover 铺满 + 透明模板 PNG 叠加）近似，`StencilSelectPage.save()` 对齐源码"选模板→保存→下一步"流程。

### 6. 路由模式 SEND_DATA ACK 迟到（2026-12-13 修复）
- 源码 `HitiPPR_SendPhotoPrinbiz:409 ReadResponse(15000)` 是单次 read 超时（读到字节即 StopTimerOut 重置），非整个事务硬上限。
- 真机路由 WiFi 下 489KB 图片 ACK 迟到 ~18~22s；鸿蒙原用 `while(Date.now()-start<15000)` 总时长硬上限，误判"当前网络无法打印"并发 ERROR_RECOVERY 打断正常打印（日志 ACK 实际在超时后到达、status=0x80 busy 表示已在打印）。
- 鸿蒙实现改为"空闲超时(25s，收到任意字节刷新 lastRxTime) + 总上限(60s)"，兼容路由慢速，仍未收齐才判失败。

## 三、测试纪律（2026-12-13 强化）
- **每次修复/构建必须跑单测**：`node test/run_all.js` 是统一入口；`build.sh` 已把它设为门禁，任一测试失败即中止出包。
- **测试分层**：
  - `protocol_test.js`：协议层单测，**从 `PrinterDiscovery.ets` 提取真实函数体**（剥 TS 类型注解后 new Function 执行），用真机日志里的真实报文做夹具——测的是生产代码本身，不是自造副本。
  - `theme_statemachine_test.js`：主题状态机可执行逻辑。
  - `click_regression.js` / `full_flow_test.js`：UI 点击、页面栈、全流程（源码结构 + mock）。
- **为什么曾经漏掉 ACK**：旧测试是"源码文本 grep + 自造 mock"，`full_flow_test.js` 的 `mockPrintOnce()` 自己重写了报文函数，测的是测试文件里的副本；`isSuccess` 只 grep 日志字符串。因此"ACK 15s 是总时长上限还是单次 read 超时"这类**运行时语义** bug 测不出来，直到真机日志+灯闪现象才暴露。教训：**协议逻辑必须测真实源码的执行，不能只测字符串**。
- 新增协议逻辑时，把纯计算部分写成独立方法（如 `ackWaitDone`），便于 `protocol_test.js` 提取执行；夹具优先用真机日志里的真实 hex 报文。
- 测试断言要随源码演进而更新：源码合理重构后（如 v0.0.41 移除 startScan 的 resetDiscovery、AlbumPicker 改 Grid 1fr、SystemBarHelper 改透明沉浸），过期的精确字符串断言必须同步修正，否则门禁会假失败。
- **教训二：解析类逻辑必须用真机报文做「值断言」，不能只测结构 + 字节序**（2026-12-13 机型码）。
  - 机型码 `getProductId` 旧实现 `byteToInt(resp,6,2)` 读的是应答头偏移=513，源码是 `GetWirelessType(payload,3)` 读 payload[3]/[4]（整帧[10]/[11]）=0x50 0x13=P462。P462 恰好与默认回退同为 4 帧才一直没暴露，换 1 帧机型（P520L/P750L）会算错打印进度。
  - 旧 full_flow 测试只断言"调用了 getProductId"（结构），没验证解析出的**值**，所以漏检。修复后 `parseProductId`/`getWirelessType` 抽成纯函数，`protocol_test.js` 用真机 raw 断言 `5013`/`0502` 等具体机型码。
  - 通用原则：凡"从报文某偏移取字段"的逻辑，单测必须喂真机原始 hex 并断言解析结果值；只 grep 函数名/偏移常量不算覆盖。

### 协议层对齐状态清单（2026-12-13 全量 review + 深度排查）
- **已对齐 + 真机验证**：认证、CREATE_JOB(jobId 读回)、START_JOB、SEND_DATA(ACK 空闲超时)、STATUS(偏移+7)、自动关机读回、NET_MODE_READ、断线/配网/SSID 判热点、机型码解析、发数据前错误描述前置检查(P1 本次修)。
- **按源码构造但无真机回证**（带 ⚠️）：内置相册 6 命令、STORED_CRED 密码分步解析、UnClean/Clean/PaperJam、GetPrinterInfo TLV、GetJobStatus。静态能核对的部分已核对（见下），但无真机数据时不得臆造"对齐"。

#### P1 前置状态检查（2026-12-13 修）
- 源码 `SendPhotoPrinbiz case10`：createJob 前 GetPrinterStatus，错误描述非空 → SetErrorMSG → Step_Error。
- 鸿蒙 `sendPrintJob` createJob 前调 `getPrinterStatus()` + `preflightError(st)`，只拦截 4 位错误码（透传源码文案），不拦截无应答（交 createJob 报 CONNECT）。
- **刻意不照搬 BUSY 检查**：源码 BUSY 分支带 `isQueueJobEmpty()` 前提；鸿蒙无作业队列、`printBatch` 逐张 send→wait，照搬会把"上张未取纸"误判 BUSY 中断批量打印。

#### P2 深排结论（不改，有据）
- **自动重试不照搬**：源码 `Reconnection()` = sleep(1000) + `InitSocket()` 重建 socket（`m_bRetry` 默认 true），且只重建 socket、**失败到底层后上层 `BasicCommand` 直接 `setSocket(null)+ShowError`，不重发照片**。它依赖安卓线程 `run()` 的 `while(m_boRun)` 循环 + socket 对象替换；鸿蒙是单例共享会话 + 单次 transact + `connGuard` 守护，架构不同。照搬会破坏共享会话、且重复发整张会产生幽灵作业。真机路由 ACK 迟到已由空闲超时解决，无需重试。
- **MaskHeader 保持 len+9（纠正此前"改9"的粗判）**：用脚本逐字节还原源码 `MaskHeader(false,1,[488910])` = `01 00 00 00 01 00 00 00 09`（第5-8字节 i3=9），但**真机日志 mask = `01 00 00 00 01 00 07 75 d7`（=len+9）**，鸿蒙实现与真机逐字节一致且直连打印成功。按"真机可验证优先于反编译字面值"，判定反编译该字段不可靠（可能丢语句或固件版本差异），不改。`protocol_test.js` G 节固化此结论防误改。

#### P3 深排结论
- **相册请求构造**：鸿蒙常量与源码 `PrinterCommandNew.java` 逐字节一致——`ALBUM_GRP=0x08`、SID 标签 `03 09 01 04`、ID 标签 `03 09 02 04`、相册类型 `30 02`(48,2)、照片类型 `38 01`(56,1)、`GetStorageId=00 09 80 00 08 01 FF`。
- **能静态锁定的响应偏移正确**：`getThumbMeta` 用 `byteToInt(resp,7+4,4)` 对应源码 `getSize()=ByteToInt(payload[4..8])`；`getAlbumMeta` 照片数、STORED_CRED 五步凭据偏移（片3算法 `14+ssidLen`、片4 keyLen `18+ssidLen`、片5 密码 `19+ssidLen`）经推演与源码分片一致。
- **无法真机验证**：依赖分段 buffer 覆盖的复合偏移（storageId/albumId/photoId 列表）、带密码分支的凭据读回、相册 6 命令整体流程（本次日志 `GET_ALBUM_*` 均 0 次，P462 无内置存储）。保持现状，等带存储机型真机再验。
- 文档一致性：`REVERSE_ENGINEERING.md` 曾写相册"组 0x04"，源码 `PrinterCommandNew.java` 与实际代码均为 `0x08`（代码正确，报告旧句过时）。

### 连接/报文/字节流/守护/回调 全维度审查（2026-12-13）
- **连接建立**：`openSession` 在 connectLock 内原子执行"判断→close→connect→auth→登记"；`connectWithHardTimeout` Promise.race 兜底系统 connect 挂起；socketGeneration 隔离旧 socket 迟到 close/error 回调；重连前 800ms 退避（对齐源码 Reconnection sleep1s）；connect 成功后 setExtraOptions(TCPNoDelay+keepAlive)。获 State 活性检测（getState）剔半开连接。**已对齐且真机验证**。
- **事务串行 / 字节流**：`withLock` Promise 队列保证任一时刻只有一个事务占用 responseBuffer（避免守护轮询与打印串包）；`on('message')` 追加字节 + 刷新 lastRxTime；`transact` = 等 minBytes + 静默判定（stable 3×40ms=120ms、600ms 上限兜底）收齐分片。源码用 `m_iNeedRead` 按明确字节数收齐，鸿蒙用"minBytes+静默"是近似——**真机日志所有短帧均完整收齐（AUTH7/STATUS24/NET_MODE45/STORED_CRED24/AUTO_POWER_OFF13），未发现漏收**；风险仅在"分片间隔>120ms 的慢速大包"（相册原图 max800KB，P462 无存储无法验证）。
- **发送开销（可选优化，非对齐问题）**：`sendData` 用 `Array.from(imageData)` 把 488KB 转 number[] 再逐字节写 ArrayBuffer，两层拷贝；源码直接 `WriteRequest(byte[],offset,len)`。真机已跑通，属性能层可优化项，不影响正确性。
- **守护**：1.5s 状态轮询 + `wifiConnectionChange`(连接态) + 被动断链回调 + SSID 判热点 + 旧网关抑制窗口 + connChecking 防重入，三层信号齐备。**已对齐且真机验证**。
- **回调**：`linkLostCallback` 事件驱动复查（`Index.onPassiveLinkLost`）；WiFi 事件复用 netRestoreTimer 2s 去抖。已对齐。
- **更优解一：前后台补查（已落地）**：真机日志多次出现后台冻结导致的轮询空档（93s/7.5min）。SDK `ApplicationContext.on('applicationStateChange')`（API10+、无特殊权限）可订阅前后台，但项目 UIAbility 已有 `onForeground/onBackground` 回调，直接用更简洁。落地：`EntryAbility.onForeground` 写 `AppStorage.foregroundTick=Date.now()`；`Index` 用 `@StorageLink+@Watch('onForegroundTick')` 监听，回前台立即 `checkConnection()` 补一次 STATUS 协议事务（比只看 SSID 的 onNetworkChanged 更彻底，能发现"WiFi 还在但打印机断电"的半开连接）。冷启动时 Watch 不触发，由 aboutToAppear 定时器兜底。
- **更优解二：图像发送零拷贝（已落地）**：源码 `Send_Data_Request` 直接 `WriteRequest(byte[],offset,len)`；旧鸿蒙 `send(Array.from(imageData))` 把 489KB 转 number[] 再逐字节写回 ArrayBuffer（两层拷贝）。`send()` 改为接受 `number[] | Uint8Array`，Uint8Array 走 `data.buffer.slice(byteOffset, byteOffset+byteLength)` 直发；`sendData` 直接传 imageData。小命令帧仍走 number[] 路径不变。属性能层优化，非对齐问题。

## 四、构建相关提醒
- 本地 hvigor 版本与 `hvigor/hvigor-config.json5` 的 `hvigorVersion` schema 不兼容：构建前需临时移除该字段、构建后还原（不要提交还原前的中间态）。
- 新增 `DebugLog.log(...)` **必须单行**：`tools/strip_debug.py` 只剥离单行日志调用，跨行调用会导致 release 构建失败（"跨行日志调用，无法安全剥离"）。
- 每次构建产出 debug + release 两份，版本文件各自 +1；构建失败时 `strip_debug.py` 的临时裁剪可能未还原，提交前用 `git status` 确认工作树只含预期改动。

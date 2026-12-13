import { mdns, socket } from '@kit.NetworkKit';
import { common } from '@kit.AbilityKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { wifiManager } from '@kit.ConnectivityKit';
import { DebugLog } from './DebugLog';
import { PrinterText, getErrorMSG } from './PrinterErrors';

const TAG: string = 'PrinterDiscovery';
const DOMAIN: number = 0x0000;

// ============ 从富士打印 App v5.36.K01-CN 参考安卓版实现得到的协议常量 ============
const PRINGO_PRINTER_IP: string = '192.168.5.1';   // 直连热点网关
const PRINGO_PRINTER_PORT: number = 54321;          // PPR 协议端口
const SOCKET_TIMEOUT_MS: number = 5000;
/** connect 硬超时保险：系统 socket.connect 在 "Operation in progress"（旧连接残留）时会
 *  挂起且不接受自身 timeout 参数，必须用 Promise.race 兜底释放 connectLock，
 *  否则后续所有 openSession 卡在等锁（真机日志：connect start gen=N 后无任何结束日志）。 */
const CONNECT_HARD_TIMEOUT_MS: number = SOCKET_TIMEOUT_MS + 1500;
/** SEND_DATA ACK 等待：源码 HitiPPR_SendPhotoPrinbiz:409 ReadResponse(15000)=单次 read 15s。
 *  鸿蒙路由 WiFi 下真机日志 ACK 迟到约 18~22s（打印机处理 489KB 慢），故放宽为空闲 25s、
 *  总上限 60s，并采用"距最后字节空闲超时"（收到任意字节即重置，对齐源码 Reset-on-Read），
 *  避免迟到的 ACK 被误判为"当前网络无法打印"。 */
const SEND_ACK_IDLE_MS: number = 25000;
const SEND_ACK_TOTAL_MS: number = 60000;
const AUTH_KEY: string = 'hiti';                    // 认证秘钥

// 每张照片占用的打印帧数（默认按小俏印 P462）。
// 依据安卓 GetPrinterPageNumber()（PrinterCommand.java:1181-1202）：P462/P310W/P461 每张 4 帧，
// P231/P232/P520L/P750L 每张 1 帧。本应用绑定机型为小俏印 P462（PHPrinterManager.java:80、
// PrintActivity.java:686 均硬编码 TYPE_P462），故默认 4 帧；按机型换算见 framesPerPhotoFor()。
const FRAMES_PER_PHOTO: number = 4;

// mDNS/NSD 服务类型。
// 反编译实证（REVERSE_ENGINEERING.md §三 / DiscoverPrinter.java:50-58）：
//   _htipp._tcp / _htconf._tcp → HiTi 机型
//   _ffipp._tcp / _ffconf._tcp → FUJIFILM 机型（小俏印即 FUJIFILM 品牌）
// 原实现只搜 ht 前缀，导致「路由器模式」下（直连 IP 192.168.5.1 失效、只能靠 mDNS
// 发现家里 Wi-Fi 网段设备）完全搜不到打印机。现两套前缀都搜，覆盖全部机型。
const SERVICE_TYPES: string[] = [
  '_htipp._tcp.',   // HiTi - IPP 服务
  '_htconf._tcp.',  // HiTi - 配置服务
  '_ffipp._tcp.',   // FUJIFILM - IPP 服务（小俏印一代）
  '_ffconf._tcp.'   // FUJIFILM - 配置服务
];

// ============ 参考安卓版实现得到的固定请求报文（hex 原文） ============
// Get_Print_Frame_Request —— 查询累计打印帧数
const REQ_PRINT_FRAME: number[] = [0x00, 0x09, 0x80, 0x00, 0x00, 0x00, 0xFF, 0xA5, 0x00, 0x04, 0x50, 0x80, 0x05, 0x01];
// Get_Printer_Status_Request —— 打印状态/错误/电量
const REQ_PRINTER_STATUS: number[] = [0x00, 0x09, 0x80, 0x00, 0x03, 0x02, 0xFF];
// Get_Printer_Info_Request —— 产品名/固件/序列号
const REQ_PRINTER_INFO: number[] = [0x00, 0x09, 0x80, 0x00, 0x01, 0x01, 0xFF, 0x05, 0x01, 0x01, 0x01, 0x04, 0x01, 0x05, 0x01, 0x06];
// Get_NetWork_Info_Request —— 当前 Wi-Fi 配置
const REQ_NETWORK_INFO: number[] = [0x00, 0x09, 0x80, 0x00, 0x07, 0x01, 0xFF, 0x00];
/** Get_NetWork_Current_Config_Request：读打印机当前网络模式（源码 HitiPPR_PrinterCommandNew.java:261）
 *  00 09 80 00 07 01 FF 02，与 REQ_NETWORK_INFO 仅末字节不同（02=当前配置 / 00=热点信息）。
 *  响应 payload[3]=连接模式（1=Infra路由 / 0=AP直连），payload[7]=SSID长度；+7 偏移 → 整帧[10]/[14]。 */
const REQ_NETWORK_CURRENT_CONFIG: number[] = [0x00, 0x09, 0x80, 0x00, 0x07, 0x01, 0xFF, 0x02];
// Get_UnClean_Number_Request —— 距上次清洁的张数
const REQ_UNCLEAN_NUMBER: number[] = [0x00, 0x09, 0x80, 0x00, 0x00, 0x00, 0xFF, 0xA5, 0x00, 0x03, 0x50, 0x80, 0x18];
// Clean_Mode_Run_Request —— 执行清洁
const REQ_CLEAN_MODE: number[] = [0x00, 0x09, 0x80, 0x00, 0x00, 0x00, 0xFF, 0xA5, 0x00, 0x04, 0x50, 0xE0, 0x23, 0x01];
// Paper_Jam_Run_Request —— 卡纸恢复
const REQ_PAPER_JAM: number[] = [0x00, 0x09, 0x80, 0x00, 0x00, 0x00, 0xFF, 0xA5, 0x00, 0x04, 0x50, 0xE0, 0x34, 0x00];
// Error_Recovery_Request —— 错误恢复
const REQ_ERROR_RECOVERY: number[] = [0x00, 0x09, 0x80, 0x00, 0x05, 0x01, 0xFF];
// Get_Update_Firmware_Request —— 进入固件升级模式
const REQ_FIRMWARE_MODE: number[] = [0x00, 0x09, 0x80, 0x00, 0x05, 0x02, 0xFF];
// Get_Product_ID_Request —— 读取机型 ID（用于区分 P231/P232/P235 等）
const REQ_PRODUCT_ID: number[] = [0x00, 0x09, 0x80, 0x00, 0x01, 0x01, 0xFF, 0x01, 0x01, 0x01];
// Get_Printer_Capabilities_Request —— 读取打印机能力集
const REQ_CAPABILITIES: number[] = [0x00, 0x09, 0x80, 0x00, 0x01, 0x02, 0xFF, 0x01, 0x01, 0x13];

// ---------------- 内置存储（Albums）协议 ----------------
// 严格对齐反编译源码 com.hiti.printerprotocol.request.HitiPPR_PrinterCommandNew.java:17-51
// 与其 6 个 HitiPPR_GetXxx 状态机。所有请求都属 PPR 组 0x08（存储/对象服务），
// 字节、TLV 标签、响应解析偏移均逐字节取自源码，不使用自造命令。
//
// 源码通用请求（WriteRequest 的 byte[] 字面量）：
//   Get_Storage_Id_Request          : 00 09 80 00 08 01 FF                       (:25-27)
//   Get_Storage_Info_Request(sid)   : 00 09 80 00 08 02 03 09 01 04 <sid4> FF    (:17-19)
//   Get_Object_Number_Request       : 00 09 80 00 08 03 03 09 01 04 <sid4> 02 09 04 02 <type2> 03 09 02 04 <id4> FF (:37-39)
//   Get_Object_Handle_Request       : 00 09 80 00 08 04 ... 2 09 4 2 <type2> 3 9 2 4 <id4> FF (:29-31)
//   Get_Object_Handle_Range_Request : 同上 + 3 9 5 4 <range4>                      (:33-35)
//   Get_Object_Info_Request         : 00 09 80 00 08 05 3 9 1 4 <sid4> 3 9 2 4 <id4> FF (:41-43)
//   Get_Object_Request              : 00 09 80 00 08 06 ...（同 Get_Object_Info）    (:49-51)
//   Get_Thumbnail_Request           : 00 09 80 00 08 07 ...（同 Get_Object_Info）    (:45-47)
// 对象类型标签：album handle = {0x30,0x02}(48,2)；photo object = {0x38,0x01}(56,1)。
// 所有多字节整数均为大端（ByteConvertUtility.ByteToInt/IntToByte:17-31）。
// 响应 framing：源码按分片连续 ReadResponse 读「7字节应答头 + payload」，鸿蒙 transact
// 一次性收整帧，故源码 m_lpReadData[k] 对应鸿蒙 resp[7+k]（+7 偏移，与已验证命令一致）。

const ALBUM_GRP: number = 0x08;
const ALBUM_OBJ_ALBUM: number[] = [0x30, 0x02]; // 48,2：相册句柄类型
const ALBUM_OBJ_PHOTO: number[] = [0x38, 0x01]; // 56,1：照片对象类型
const ALBUM_ALL_ID: number[] = [0xFF, 0xFF, 0xFF, 0xFF]; // 源码 new byte[]{-1,-1,-1,-1}：取全部
const ALBUM_OBJ_TAG_SID: number[] = [0x03, 0x09, 0x01, 0x04]; // 标签 3.9.1.4 = storageId
const ALBUM_OBJ_TAG_ID: number[] = [0x03, 0x09, 0x02, 0x04];  // 标签 3.9.2.4 = 对象ID(album/photo)

export interface FoundPrinter {
  name: string;
  address: string;
  port: number;
  model: string;
  source: 'mdns' | 'lan-scan' | 'manual';
  ssid?: string;
  connType?: 'AP' | 'Infra';
}

/** 打印作业参数（对应参考安卓版的 Job 类） */
export class PrintJobOptions {
  copies: number = 1;
  bFrmt: number = 1;        // SEND_JPEG = 1
  bQlty: number = 1;        // 源码 isFine=false → 1（standard）；true → 2（high）
  // 对齐安卓 HitiPPR_SendPhotoPrinbiz / HitiPPR_QuickPrint：
  // 两条打印流程构造 JobInfo 时都把 bType 设为 1（QuickPrint 里 bType=bFrmt=1）。
  bType: number = 1;
  // ★0.0.13：介质码必须用源码 GetMediaSize(纸张类型) 的输出，不再自造 4=6寸。
  // 源码手机打印链路 PrintSend.SetPrinterInfo(2,...) → GetMediaSize(2)=1（4x6/6寸）。
  bMSize: number = 1;
  bPrintLayout: number = 1; // 源码 GetPrintLayout(2)=1（4x6/6寸）
  bTxtr: number = 0;
  boDuplex: number = 0;
  boMaskColor: number = 0;
  bSharpen: number = 0xA0;  // 源码 sharpenValue=4 → GetSarpenValue(4)=-96=0xA0

  /** 纸张类型 → 介质码 bMSize，逐字对齐安卓 PrinterInfo.GetMediaSize(int)（utility/PrinterInfo.java:34）。
   *  合法输出仅 {1:5, 2:1, 3:2, 4/6/8:3, 其他:-1}；杜绝自造 4=6寸。 */
  static mediaSize(paperType: number): number {
    if (paperType === 1) { return 5; }
    if (paperType === 2) { return 1; }
    if (paperType === 3) { return 2; }
    if (paperType === 4 || paperType === 6 || paperType === 8) { return 3; }
    return -1;
  }

  /** 纸张类型 → 打印布局 bPrintLayout，对齐安卓 PrinterInfo.GetPrintLayout(int)（utility/PrinterInfo.java:47）。 */
  static printLayout(paperType: number): number {
    if (paperType === 1) { return 5; }
    if (paperType === 2) { return 1; }
    if (paperType === 3) { return 2; }
    if (paperType === 4) { return 3; }
    if (paperType === 6) { return 0x0C; }
    if (paperType === 8) { return 8; }
    return -1;
  }

  /** 锐化等级 → 协议码，逐字对齐安卓 BasicCommand.GetSarpenValue(int)（printercommand/BasicCommand.java:60）。
   *  合法输出为负补码 0x80/0x88/.../0xC0，绝不可直接传等级值（如 2）当协议码。 */
  static sharpenCode(level: number): number {
    const table: number[] = [0x80, 0x88, 0x90, 0x98, 0xA0, 0xA8, 0xB0, 0xB8, 0xC0];
    if (level >= 0 && level <= 8) { return table[level]; }
    return 0x88; // 源码 default=-120=0x88
  }
}

/** 打印机状态（来自 Get_Printer_Status 响应） */
export interface PrinterStatus {
  ok: boolean;
  busy: boolean;
  statusCode: number;      // 1 = 空闲
  errorType: number;       // 0x10 = 需取纸
  errorText: string;
  battery: number;         // -1 未知
  /** 状态响应原始字节（十六进制，诊断用：定位状态码究竟在哪个字节） */
  rawHex: string;
  /** 安卓下发的错误描述串（ASCII 错误码，如 "0401"），来自两段式状态查询的错误描述包 */
  errorDesc: string;
}

/** 连接守护状态查询结果：区分「完全无应答」与「有应答但非成功」。
 *  - noResponse=true：共享会话在 1.5s 内 RX len=0（打印机断电/路由模式离线），
 *    可据此快速判掉线，无需再等两阶段 openSession（其 6.5s 硬超时反而更慢）。
 *  - 无共享会话（切网/重连中）时 noResponse=false，仍交给两阶段逻辑处理，避免自伤误判。 */
export interface GuardQueryResult {
  ok: boolean;
  noResponse: boolean;
}

/** 打印机信息（来自 Get_Printer_Info 响应） */
export interface PrinterInfo {
  ok: boolean;
  productName: string;
  firmware: string;
  serial: string;
}

/** 打印机当前网络配置（来自 Get_NetWork_Current_Config 响应）
 *  mode: 1=Infra路由器模式 / 0=AP直连模式 / -1=读取失败
 *  ssid: 当前连接的网络 SSID（Infra 下为家用 WiFi，AP 下为打印机热点） */
export interface CurrentNetworkMode {
  mode: number;
  ssid: string;
}

/** 打印机存储的网络凭据（来自 Get_NetWork_Info / FF 00 五步状态机）
 *  对齐 HitiPPR_GetWifiSetting / GetAllSetting case4-6 解析出的
 *  m_AttrSSID / m_AttrSecurityAlgorithm / m_AttrSecurityKey。
 *  源码用途：MainActivity.getSettingInfo(ssid,pwd,...) 存 mSSID/mPWD，
 *  供关闭路由模式时写回打印机（closeInfraMode）与首次配网。
 *  ok=false 表示应答无效或解析失败，调用方应保留本地值。 */
export interface StoredNetworkCredential {
  ok: boolean;
  ssid: string;
  securityAlgorithm: number;  // -1 未解析
  password: string;
}

/** 打印进度 */
export interface PrintProgress {
  printed: number;
  total: number;
  done: boolean;
  error: string;
}

/** 打印机内置存储中的一张照片 */
export interface AlbumImage {
  index: number;
  name: string;
  size: number;
}

/** 内置存储相册信息 */
export interface AlbumMeta {
  ok: boolean;
  storageId: number;
  count: number;
  raw: number[];
}

function sleep(ms: number): Promise<void> {
  return new Promise<void>((resolve: () => void) => {
    setTimeout(() => resolve(), ms);
  });
}

/**
 * HiTi PPR 协议客户端（从 com.hiti.printerprotocol.request.HitiPPR_* 参考安卓版实现）。
 * 报文头固定 4 字节: 00 09 80 00，随后组号+TLV 参数，0xFF 结尾。
 * 响应成功判定: resp[2]==0x40 && resp[3]==0x00，数值字段为大端序。
 */
export class PrinterDiscovery {
  /**
   * 全局共享实例（方案1）：连接守护与所有业务页面（打印/配网/维护/设置/相册）
   * 共用同一条已认证 TCP 会话。打印机协议只允许一个 TCP 会话，多实例各自建连
   * 会互抢唯一连接；单例 + openSession 的 sessionKey 复用 + txLock 串行，
   * 保证任意时刻只有一条连接，且守护查询不再反复建连断连。
   */
  private static sharedInstance: PrinterDiscovery | undefined = undefined;
  static getInstance(): PrinterDiscovery {
    if (PrinterDiscovery.sharedInstance === undefined) {
      PrinterDiscovery.sharedInstance = new PrinterDiscovery();
    }
    return PrinterDiscovery.sharedInstance;
  }

  private mdnsServices: mdns.DiscoveryService[] = [];
  private found: Map<string, FoundPrinter> = new Map();
  /**
   * 当前发现页的回调缓存（v0.0.41）：mDNS 服务在页面存活期间持续运行，不随每轮
   * startScan 停掉重建（真机日志：家用 WiFi 下 mDNS 首次解析到设备常需 6~9 秒，
   * 而旧逻辑每轮刷新都 resetDiscovery→stopSearchingMDNS，把快到的结果从零计时，
   * 表现为"刷新几次才出来"）。新回调进来时先重放 found 里已发现的设备，
   * 页面再用自身 address 去重，避免"重进页面设备消失"。
   */
  private mdnsOnFound: ((printer: FoundPrinter) => void) | undefined = undefined;
  private tcpClient: socket.TCPSocket | undefined = undefined;
  private responseBuffer: number[] = [];
  /** 最近一次收到任意字节的时间戳（ms），由 on('message') 刷新。
   *  用于 SEND_DATA ACK 的"空闲超时"判定：对齐源码 ReadResponse(15000) 的
   *  StartTimerOut/StopTimerOut（每读到字节重置计时），而非总时长硬上限。 */
  private lastRxTime: number = 0;

  /** SEND_DATA ACK 等待是否该结束（超时）。对齐源码单次 read 超时语义：
   *  距最后字节超过 idleMs 或总时长超过 totalMs 才判超时。纯函数，供单测提取验证。
   *  @param now 当前时刻 / @param start 等待起点 / @param lastRx 最后一次收字节时刻 */
  private ackWaitDone(now: number, start: number, lastRx: number, idleMs: number, totalMs: number): boolean {
    return (now - lastRx >= idleMs) || (now - start >= totalMs);
  }
  /** 切网类命令（Configure_Infra/AP）专用：打印机切网时会先回成功帧再主动断链，
   *  而 close 回调会清空 responseBuffer，导致 transact 读到空响应误判失败。
   *  这里在 handleLinkLost 清空 buffer 前把已收到的字节快照留一份，供当前切网事务收尾读取。
   *  仅当 switchNetPending=true 时写入，避免污染普通事务。 */
  private switchNetPending: boolean = false;
  private switchNetResponse: number[] = [];
  /** 切网抑制窗口截止时间戳（Date.now()+ms）。
   *  真机日志：Configure_Infra 成功返回后，打印机主动 close socket，但手机 IP 仍短暂停在
   *  192.168.5.x（热点 DHCP 尚未释放、家里 WiFi 尚未连上），此时 openSession 的
   *  isOnPrinterHotspot() 守卫失效，守护层会对旧网关 192.168.5.1 反复重连：
   *  AUTH 无应答→6.5s connect 硬超时残留，期间还误判过一次 isConnected=false。
   *  切网成功后置此窗口，窗口内一律拒绝旧网关建连；由守护层在 wifiConnectionChange
   *  连上新 WiFi 后清除（clearLegacyGatewaySuppression），并保留超时兜底。 */
  private suppressLegacyGatewayUntil: number = 0;
  /** 作业号：对齐安卓 JobInfo.<init> 里 shJobId=0（SendPhoto 初始化阶段也置 0）。
   *  旧值 1 无源码依据；各打印事务均用此值，保持一致。 */
  private jobId: number = 0;
  private sessionKey: string = '';
  /**
   * 被动断链回调（方案2）：socket 的 close/error 事件触发时通知守护层，
   * 让掉线判定从"每 3 秒盲轮询"升级为"事件驱动 + 立即复查"。
   */
  private linkLostCallback: (() => void) | undefined = undefined;
  /**
   * 打印阶段回调（UI 反馈）：SEND_DATA 发完数据到收到 ACK 之间，路由模式可能静默 20+ 秒，
   * 期间没有帧进度可报，UI 会停在"正在发送"看似卡死。此回调在关键阶段通知页面更新文案，
   * 只做 UI 反馈、不参与协议时序（对齐源码 PrintActivity:870 sending 状态的阶段提示）。
   */
  private printPhaseCallback: ((phase: 'sent_wait_ack' | 'ack_received') => void) | undefined = undefined;
  /**
   * 事务串行锁。状态轮询（每 4s）与打印流程共用同一实例和 responseBuffer，
   * 若两条异步链交错，会出现"清空—发送—读响应"互相串台。此锁保证任一时刻
   * 只有一个收发事务在跑，responseBuffer 不会被并发清空/读取。
   */
  private txLock: Promise<void> = Promise.resolve();
  /**
   * 建连串行锁（对齐安卓单连接设计 / HitiPPR_PrinterCommand.Reconnection sleep1000）：
   * 守护重连(onPassiveLinkLost)、connGuard 失败重连、打印 openSession 可能并发进入，
   * 若两条链同时执行 close→connect→authenticate，会对同一网络栈发起重复 connect，
   * 真机日志表现为 socket.connect 返回 2301115 "Operation in progress"。
   * 此锁把"判断复用→关闭→建连→认证→登记会话"整体串行化：后到者等前者完成后
   * 命中 sessionKey 复用，不再重复建连。必须用独立锁而非 txLock：因为内部
   * authenticate() 会获取 txLock，若 openSession 本身也用 txLock 就会自嵌套死锁。
   * 当前锁序为 connectLock→txLock 单向，不存在 txLock→connectLock 的反向路径，安全。
   */
  private connectLock: Promise<void> = Promise.resolve();
  /** 最近一次打印失败的具体阶段（供 UI 精确提示，避免笼统的"发送失败"） */
  lastPrintError: string = '';

  // ---------------- 设备发现 ----------------

  /**
   * mDNS 发现（API 10+ 新接口：createDiscoveryService + resolveLocalService）。
   */
  startMdnsDiscovery(context: common.UIAbilityContext, onFound: (printer: FoundPrinter) => void): void {
    // 更新当前页回调：serviceFound 是异步的，必须用可变引用指向最新页面，
    // 否则刷新/重进页面后回调仍打向已销毁的旧页面实例。
    this.mdnsOnFound = onFound;
    if (this.mdnsServices.length > 0) {
      // v0.0.41：服务已在搜索，不再 stop 重建（那会把快到的解析结果从零计时）。
      // 只需把已缓存的设备重放给当前页，页面自身按 address 去重。
      DebugLog.log(TAG, `MDNS already searching (${this.mdnsServices.length} svc), replay ${this.found.size} cached`);
      this.found.forEach((printer: FoundPrinter) => {
        onFound(printer);
      });
      return;
    }
    for (const type of SERVICE_TYPES) {
      try {
        const svc: mdns.DiscoveryService = mdns.createDiscoveryService(context, type);
        svc.on('serviceFound', (info: mdns.LocalServiceInfo) => {
          DebugLog.log(TAG, `MDNS found type=${type} name=${info.serviceName}`);
          mdns.resolveLocalService(context, info).then((resolved: mdns.LocalServiceInfo) => {
            const host: socket.NetAddress | undefined = resolved.host;
            const address: string = host?.address ?? '';
            if (address.length === 0) {
              DebugLog.log(TAG, `MDNS resolved no address name=${resolved.serviceName}`);
              return;
            }
            const printer: FoundPrinter = {
              name: resolved.serviceName || 'FUJIFILM Printer',
              address: address,
              port: resolved.port || PRINGO_PRINTER_PORT,
              model: '小俏印',
              source: 'mdns',
              connType: 'Infra'
            };
            DebugLog.log(TAG, `MDNS resolved ${address}:${printer.port} name=${printer.name}`);
            const cb: ((printer: FoundPrinter) => void) | undefined = this.mdnsOnFound;
            this.addPrinter(printer, cb ?? (() => { /* 页面已销毁 */ }));
          }).catch((err: BusinessError) => {
            DebugLog.log(TAG, `MDNS resolve FAIL name=${info.serviceName} ${JSON.stringify(err)}`);
            hilog.error(DOMAIN, TAG, 'resolve failed: %{public}s', JSON.stringify(err));
          });
        });
        svc.on('serviceLost', (info: mdns.LocalServiceInfo) => {
          DebugLog.log(TAG, `MDNS lost name=${info.serviceName}`);
          hilog.info(DOMAIN, TAG, 'service lost: %{public}s', info.serviceName);
        });
        svc.startSearchingMDNS();
        DebugLog.log(TAG, `MDNS startSearching type=${type}`);
        this.mdnsServices.push(svc);
      } catch (err) {
        DebugLog.log(TAG, `MDNS start FAIL type=${type} ${JSON.stringify(err)}`);
        hilog.error(DOMAIN, TAG, 'mdns start failed: %{public}s', JSON.stringify(err));
      }
    }
  }

  /**
   * 判断本机当前是否连在「打印机自身热点」（AP 直连模式）。用于决定 mDNS 扫描时
   * 是否在开头立即协议探测网关（热点下 mDNS 组播常被隔离，安卓需 MulticastLock）。
   *
   * 【严格对齐源码，SSID 优先 + IP 段降级 + 协议兜底】
   *  - 安卓从不用手机 IP 段判热点，而是当前 WiFi SSID 与打印机热点名比较
   *    （MainActivity.getWifiName / getConnectWifi().getSSID().equals(printssid)）。
   *    这样即使家用路由器也用 192.168.5.x 网段，只要 SSID 不是打印机热点名就不会误判。
   *  - 冷启动无 SSID 基准/读不到 SSID 时，降级到 IP 段（旧行为）；并始终保留
   *    probePrinterByProtocol 认证+状态双应答兜底，非打印机通不过 → 不会误加幽灵设备。
   * getIpInfo()/getLinkedInfoSync() 均为 @throws 同步 API，必须 try/catch。
   */
  /** 读取当前连接的 WiFi SSID，严格对齐安卓 MainActivity.getWifiName()：
   *   getConnectionInfo().getSSID().replaceAll("\"","")
   * 鸿蒙用 wifiManager.getLinkedInfoSync().ssid（API 18+，本项目 SDK26）；
   * SDK 更优：同步调用，权限仅需已声明的 GET_WIFI_INFO。读不到返回空串，由调用方降级。 */
  private readCurrentSsid(): string {
    try {
      const info: wifiManager.WifiLinkedInfo = wifiManager.getLinkedInfoSync();
      const raw: string = (info === undefined || info.ssid === undefined) ? '' : info.ssid;
      return raw.split('"').join('').trim();
    } catch (_e) {
      return '';
    }
  }

  /** 打印机自身热点 SSID 基准（对齐安卓 printssid/mSSID）。
   *  仅在【直连网关 192.168.5.1 认证成功】时记录当时的当前 SSID —— 那一刻手机必然连着
   *  打印机热点，基准最可靠。不可用 getStoredNetworkCredential 读回的 SSID 作基准：
   *  路由模式下它可能是家用 WiFi 名，会污染判断。冷启动无基准时降级 IP 段，直连成功后自动补齐。 */
  private printerHotspotSsid: string = '';

  isOnPrinterHotspot(): boolean {
    // 源码对齐：安卓从不用手机 IP 判热点，而是 SSID 比较
    // （MainActivity getConnectWifi().getSSID().equals("\"" + printssid + "\"")、
    //  PrintWifiManager.connectPrinterWifi()）。SSID 权威：家用网关即便恰是 192.168.5.x，
    //  当前 SSID 是家用 WiFi 名 ≠ 打印机热点名 → 不再误判。
    const current: string = this.readCurrentSsid();
    if (this.printerHotspotSsid.length > 0 && current.length > 0) {
      const bySsid: boolean = (current === this.printerHotspotSsid);
      DebugLog.log(TAG, `isOnPrinterHotspot by SSID current="${current}" base="${this.printerHotspotSsid}" -> ${bySsid}`);
      return bySsid;
    }
    // 降级：基准未建立（冷启动/读不到 SSID）时用 IP 段旁证，
    // 保留协议级认证兜底（probePrinterByProtocol 双应答，非打印机通不过）。
    try {
      const info: wifiManager.IpInfo = wifiManager.getIpInfo();
      // ipAddress 是 32 位有符号数：192.x 首字节>127，直接看会是负数，>>>0 转无符号再取字节
      const ip: number = info.ipAddress >>> 0;
      const b1: number = (ip >>> 24) & 0xFF;
      const b2: number = (ip >>> 16) & 0xFF;
      const b3: number = (ip >>> 8) & 0xFF;
      const hotspot: boolean = (b1 === 192 && b2 === 168 && b3 === 5);
      DebugLog.log(TAG, `isOnPrinterHotspot by IP ${b1}.${b2}.${b3}.${ip & 0xFF} -> ${hotspot} (no SSID baseline)`);
      return hotspot;
    } catch (err) {
      DebugLog.log(TAG, `isOnPrinterHotspot getIpInfo FAIL ${JSON.stringify(err)} -> false(home path)`);
      return false;
    }
  }

  /** 切网成功后开启旧网关抑制窗口：窗口内 openSession 拒绝连 192.168.5.1。
   *  时长取 12s，覆盖真机日志观察到的 ~3.5s 切网空档并留足余量；WiFi 切换完成后
   *  由守护层 early-clear，不会实际等满。 */
  suppressLegacyGateway(ms: number = 12000): void {
    this.suppressLegacyGatewayUntil = Date.now() + ms;
    DebugLog.log(TAG, `suppressLegacyGateway ON until +${ms}ms`);
  }

  /** 手机已连上新 WiFi：立即解除旧网关抑制，恢复正常建连判定。 */
  clearLegacyGatewaySuppression(): void {
    if (this.suppressLegacyGatewayUntil !== 0) {
      this.suppressLegacyGatewayUntil = 0;
      DebugLog.log(TAG, 'suppressLegacyGateway CLEARED (wifi connected)');
    }
  }

  isLegacyGatewaySuppressed(): boolean {
    return Date.now() < this.suppressLegacyGatewayUntil;
  }

  /** 直连热点模式：网关固定 192.168.5.1:54321。
   *  必须做【协议级握手】才加入列表——纯 TCP connect 只能证明该 IP:端口有服务监听，
   *  无法区分真打印机与路由网关/其他开放端口的设备。真实反馈：手机连普通 Wi-Fi 时
   *  192.168.5.1 恰好可达（网关），却显示一台根本不存在的"FUJIFILM 小俏印 (直连)"
   *  幽灵设备。现改为建连+认证+状态查询三项都按 PPR 协议正确应答才认定为真打印机。 */
  async probeDirectPrinter(onFound: (printer: FoundPrinter) => void): Promise<boolean> {
    const reachable: boolean = await this.probePrinterByProtocol(PRINGO_PRINTER_IP, PRINGO_PRINTER_PORT);
    if (!reachable) {
      DebugLog.log(TAG, `PROBE direct ${PRINGO_PRINTER_IP}:${PRINGO_PRINTER_PORT} handshake FAIL, skip`);
      hilog.info(DOMAIN, TAG, 'probeDirectPrinter: 192.168.5.1 protocol handshake failed, skip');
      return false;
    }
    DebugLog.log(TAG, `PROBE direct ${PRINGO_PRINTER_IP}:${PRINGO_PRINTER_PORT} handshake OK`);
    this.addPrinter({
      name: 'FUJIFILM 小俏印 (直连)',
      address: PRINGO_PRINTER_IP,
      port: PRINGO_PRINTER_PORT,
      model: '小俏印',
      source: 'lan-scan',
      connType: 'AP'
    }, onFound);
    return true;
  }

  /**
   * 协议级可达性探测（搜索设备专用）：独立 socket 完成 建连 + 认证 + 状态查询，
   * 只有对端按富士 PPR 协议正确应答（isSuccess）才认定为真打印机。
   *
   * 与 probe() 的区别：probe() 只做 TCP connect，用于守护掉线快速探测；
   * 本方法用于"这台设备是不是打印机"的身份判定，杜绝把网关误报成打印机。
   *
   * 全程使用局部 socket / buffer，绝不触碰共享会话单例状态（tcpClient/txLock/
   * responseBuffer），因此不会干扰已建立的打印会话或被守护轮询串台。
   */
  private async probePrinterByProtocol(host: string, port: number): Promise<boolean> {
    let client: socket.TCPSocket | undefined = undefined;
    let buffer: number[] = [];
    try {
      client = socket.constructTCPSocketInstance();
      const sock: socket.TCPSocket = client;
      sock.on('message', (msg: socket.SocketMessageInfo) => {
        const bytes = new Uint8Array(msg.message);
        for (let i = 0; i < bytes.length; i++) {
          buffer.push(bytes[i]);
        }
      });
      const netAddr: socket.NetAddress = { address: host, port: port, family: 1 };
      const opts: socket.TCPConnectOptions = { address: netAddr, timeout: 1500 };
      await sock.connect(opts);

      const sendRaw = async (data: number[]): Promise<void> => {
        const buf = new ArrayBuffer(data.length);
        const view = new Uint8Array(buf);
        for (let i = 0; i < data.length; i++) {
          view[i] = data[i] & 0xFF;
        }
        await sock.send({ data: buf });
      };
      const waitFor = async (minBytes: number, waitMs: number): Promise<number[]> => {
        const deadline = Date.now() + waitMs;
        while (buffer.length < minBytes && Date.now() < deadline) {
          await sleep(40);
        }
        const r: number[] = buffer.slice();
        buffer = [];
        return r;
      };
      const toHex = (r: number[]): string =>
        r.map((b: number) => (b & 0xFF).toString(16).padStart(2, '0')).join(' ');

      // 第 1 步：认证帧，字节与 authenticate() 完全一致（hiti/hiti）
      const keyBytes: number[] = [];
      for (let i = 0; i < AUTH_KEY.length; i++) {
        keyBytes.push(AUTH_KEY.charCodeAt(i));
      }
      const authReq: number[] = [0x00, 0x09, 0x80, 0x00, 0x06, 0x01, 0x07, 0x01, 0x10, 0x04];
      for (const b of keyBytes) {
        authReq.push(b);
      }
      authReq.push(0x07, 0x01, 0x11, 0x04);
      for (const b of keyBytes) {
        authReq.push(b);
      }
      authReq.push(0xFF);

      buffer = [];
      await sendRaw(authReq);
      const authResp: number[] = await waitFor(4, 2500);
      if (!this.isSuccess(authResp)) {
        DebugLog.log(TAG, `probeProtocol AUTH invalid ${host}:${port} raw=${toHex(authResp)}`);
        return false;
      }

      // 第 2 步：状态查询帧，确认对端真的按 PPR 协议应答
      buffer = [];
      await sendRaw(REQ_PRINTER_STATUS);
      const stResp: number[] = await waitFor(7, 2000);
      const ok: boolean = this.isSuccess(stResp);
      DebugLog.log(TAG, `probeProtocol ${host}:${port} ok=${ok} authRaw=${toHex(authResp)} statusRaw=${toHex(stResp)}`);
      return ok;
    } catch (err) {
      DebugLog.log(TAG, `probeProtocol FAIL ${host}:${port} ${JSON.stringify(err)}`);
      return false;
    } finally {
      try {
        client?.close();
      } catch (_e) {
        /* ignore */
      }
    }
  }

  /** 对外暴露的可达性探测，供连接守护（Index）做掉线检测。
   *  内部仍是独立 socket 的 probe，不影响业务会话。 */
  async probeReachable(host: string, port: number): Promise<boolean> {
    return await this.probe(host, port);
  }

  /** 连接守护专用：在【共享会话】上真实查询一次打印机状态（对齐安卓 MainActivity 3 秒 getDeviceStatus）。
   *  方案1：守护与业务共用同一条已认证连接——此处只校验会话是否仍指向目标打印机，
   *  然后直接 getPrinterStatus()，不再 openSession/close。这样既满足"打印机只允许一个 TCP 会话"，
   *  又彻底消除"每 3 秒建连+认证+断开"的抖动与抢连接。若会话尚未建立或已指向别的地址，
   *  返回 false 计入一次失败，由守护层的两阶段重连负责恢复。 */
  async queryStatusOnce(host: string, port: number): Promise<boolean> {
    const result: GuardQueryResult = await this.queryStatusOnceDetailed(host, port);
    return result.ok;
  }

  /** 同 queryStatusOnce，但额外区分「完全无应答」（RX len=0）与「有应答但非成功」。
   *  路由模式打印机关机时手机 WiFi 不变、socket 半开无 error，只有 STATUS 1.5s 无应答
   *  能证明设备离线；此时可跳过两阶段重连直接判掉线，避免再等 6.5s 硬超时。 */
  async queryStatusOnceDetailed(host: string, port: number): Promise<GuardQueryResult> {
    const key: string = `${host}:${port}`;
    if (this.tcpClient === undefined || this.sessionKey !== key) {
      DebugLog.log(TAG, `guard queryStatus no shared session for ${key} (session=${this.sessionKey})`);
      return { ok: false, noResponse: false };
    }
    const st: PrinterStatus = await this.getPrinterStatus();
    const noResponse: boolean = !st.ok && st.rawHex.length === 0;
    DebugLog.log(TAG, `guard queryStatus ok=${st.ok} noResponse=${noResponse} code=${st.statusCode} text=${st.errorText} (shared)`);
    return { ok: st.ok, noResponse: noResponse };
  }

  /** 方案2：注册 socket 被动断链回调（close/error）。守护据此立即复查，而非只靠 3 秒轮询。 */
  setLinkLostCallback(cb: (() => void) | undefined): void {
    this.linkLostCallback = cb;
  }

  /** 注册打印阶段反馈回调（打印前设置、打印完成/失败后传 undefined 清除） */
  setPrintPhaseCallback(cb: ((phase: 'sent_wait_ack' | 'ack_received') => void) | undefined): void {
    this.printPhaseCallback = cb;
  }

  /** 当前是否已持有指向指定打印机的有效会话（守护重连阶段判断是否需重建） */
  hasSession(host: string, port: number): boolean {
    return this.tcpClient !== undefined && this.sessionKey === `${host}:${port}`;
  }

  /** 纯 TCP 可达性探测，用独立 socket，探测后即关闭，不占用业务会话 */
  private async probe(host: string, port: number): Promise<boolean> {
    let client: socket.TCPSocket | undefined = undefined;
    try {
      client = socket.constructTCPSocketInstance();
      const netAddr: socket.NetAddress = { address: host, port: port, family: 1 };
      // 探测用短超时，避免搜索页面长时间等待一个不存在的地址
      const opts: socket.TCPConnectOptions = { address: netAddr, timeout: 1500 };
      await client.connect(opts);
      client.close();
      DebugLog.log(TAG, `probe ok ${host}:${port}`);
      return true;
    } catch (err) {
      hilog.info(DOMAIN, TAG, 'probe failed: %{public}s', JSON.stringify(err));
      DebugLog.log(TAG, `probe FAIL ${host}:${port} ${JSON.stringify(err)}`);
      try { client?.close(); } catch (_e) { /* ignore */ }
      return false;
    }
  }

  private addPrinter(printer: FoundPrinter, onFound: (printer: FoundPrinter) => void): void {
    const key = `${printer.address}:${printer.port}`;
    if (!this.found.has(key)) {
      this.found.set(key, printer);
      onFound(printer);
    }
  }

  // ---------------- 连接与收发 ----------------

  /** socket 代数令牌：每次新建连接自增。close/error 回调捕获建连时的代数，
   *  触发时若与当前代数不符，说明是旧 socket 的迟到事件（如重连时主动 close 的
   *  异步回调），直接忽略，杜绝"重连被误判为被动掉线"。 */
  private socketGeneration: number = 0;

  /**
   * socket.connect 的硬超时包装。系统 socket.connect 的 timeout 参数在
   * "Operation in progress"（半开/旧连接残留）时可能不生效而永久挂起，
   * 这里用 Promise.race 兜底：超时即 resolve(false)，并交给调用方 close() 释放 socket。
   * 注意：不在这里直接 close——connect() 的 catch/调用链统一处理，避免 gen 竞态误伤。
   */
  private async connectWithHardTimeout(client: socket.TCPSocket, opts: socket.TCPConnectOptions): Promise<boolean> {
    let timer: number = -1;
    const timeout = new Promise<boolean>((resolve: (v: boolean) => void): void => {
      timer = setTimeout((): void => {
        DebugLog.log(TAG, `connect hard timeout after ${CONNECT_HARD_TIMEOUT_MS}ms`);
        resolve(false);
      }, CONNECT_HARD_TIMEOUT_MS);
    });
    const attempt = (async (): Promise<boolean> => {
      try {
        await client.connect(opts);
        return true;
      } catch (err) {
        DebugLog.log(TAG, `connect throw ${JSON.stringify(err)}`);
        return false;
      }
    })();
    try {
      return await Promise.race([attempt, timeout]);
    } finally {
      if (timer >= 0) {
        clearTimeout(timer);
      }
    }
  }

  private async connect(host: string, port: number): Promise<boolean> {
    const t0: number = Date.now();
    DebugLog.log(TAG, `connect start ${host}:${port} gen=${this.socketGeneration + 1}`);
    try {
      this.tcpClient = socket.constructTCPSocketInstance();
      const gen: number = ++this.socketGeneration;
      this.responseBuffer = [];
      this.tcpClient.on('message', (msg: socket.SocketMessageInfo) => {
        const bytes = new Uint8Array(msg.message);
        for (let i = 0; i < bytes.length; i++) {
          this.responseBuffer.push(bytes[i]);
        }
        if (bytes.length > 0) {
          this.lastRxTime = Date.now();
        }
      });
      // 方案2：订阅被动断链。close=对端/网络关闭连接；error=收发异常（如 Wi-Fi 断开后 send 失败）。
      // 捕获 gen：仅当前 socket 的事件才算被动掉线，旧 socket 的迟到回调忽略。
      this.tcpClient.on('close', () => {
        if (gen !== this.socketGeneration) {
          return;
        }
        DebugLog.log(TAG, `socket close gen=${gen} session=${this.sessionKey}`);
        this.handleLinkLost('close');
      });
      this.tcpClient.on('error', (err: BusinessError) => {
        if (gen !== this.socketGeneration) {
          return;
        }
        DebugLog.log(TAG, `socket error gen=${gen} ${JSON.stringify(err)}`);
        this.handleLinkLost('error');
      });
      const netAddr: socket.NetAddress = { address: host, port: port, family: 1 };
      const opts: socket.TCPConnectOptions = { address: netAddr, timeout: SOCKET_TIMEOUT_MS };
      // 硬超时保险：系统 connect 在 Operation in progress 时可能挂起，必须兜底释放 connectLock。
      const connected: boolean = await this.connectWithHardTimeout(this.tcpClient, opts);
      if (!connected) {
        DebugLog.log(TAG, `connect TIMEOUT/FAIL ${host}:${port}, closing stale socket to release lock`);
        this.close();
        return false;
      }
      // SDK 增强（审查报告 4.2）：connect 成功后设置 TCP 选项（d.ts:2180 要求 connect/bind 后调用）。
      // - TCPNoDelay=true：禁用 Nagle，PPR 命令帧多为 7~74 字节小包，立即发出降低交互延迟；
      // - keepAlive=true：TCP 层保活，配合被动断链回调更早发现打印机掉电/离线。
      // - socketLinger 刻意不启用：项目在 openSession 重建前同步调用 close()，启用 linger 会让
      //   close 阻塞等待未发数据（主线程卡顿风险），且与 800ms 退避快速重连设计冲突；
      //   本项目事务均为请求-应答、收敛后才 close，正常无尾包，收益低于风险。
      await this.trySetExtraOptions();
      DebugLog.log(TAG, `connect OK ${host}:${port} cost=${Date.now() - t0}ms`);
      return true;
    } catch (err) {
      hilog.error(DOMAIN, TAG, 'connect failed: %{public}s', JSON.stringify(err));
      DebugLog.log(TAG, `connect FAIL ${host}:${port} ${JSON.stringify(err)}`);
      return false;
    }
  }

  /** 被动断链统一处理：清理失效会话，回调守护层立即复查。 */
  private handleLinkLost(reason: string): void {
    DebugLog.log(TAG, `passive link lost (${reason}), clear session ${this.sessionKey}`);
    // 切网命令竞态保护：close 回调会清空 responseBuffer，但打印机切网前可能已回成功帧。
    // 若当前有切网事务在途，先把已收字节快照留存，让该事务能以真实应答判定成败。
    if (this.switchNetPending && this.responseBuffer.length > 0) {
      this.switchNetResponse = this.responseBuffer.slice();
      DebugLog.log(TAG, `switchNet snapshot before clear len=${this.switchNetResponse.length}`);
    }
    this.tcpClient = undefined;
    this.sessionKey = '';
    this.responseBuffer = [];
    if (this.linkLostCallback !== undefined) {
      try {
        this.linkLostCallback();
      } catch (err) {
        DebugLog.log(TAG, `linkLostCallback error ${JSON.stringify(err)}`);
      }
    }
  }

  /**
   * SDK 增强（审查报告 4.1，依据本地 d.ts:2119 SocketStateBase / :339 getState）：
   * 用内核 socket 真实状态校验链路，补本地标记（tcpClient/sessionKey）的盲区。
   * 对端静默断电、TCP 尚未上报 close/error 的半开窗口内，本地标记仍显示"已连接"，
   * 事务会白等一个完整超时；getState() 直接读内核 isConnected/isClose，可提前发现。
   *
   * 保守策略（best-effort）：仅当内核明确报告"未连接或已关闭"才判定失效；
   * getState() 自身异常（机型兼容/API 限制）时返回 true，退回原有超时+被动回调兜底，
   * 绝不因校验 API 不可用而误伤本可用的连接。
   */
  private async isLinkAlive(): Promise<boolean> {
    const client: socket.TCPSocket | undefined = this.tcpClient;
    if (client === undefined) {
      return false;
    }
    try {
      const state: socket.SocketStateBase = await client.getState();
      const alive: boolean = state.isConnected && !state.isClose;
      if (!alive) {
        DebugLog.log(TAG, `getState STALE isConnected=${state.isConnected} isClose=${state.isClose} isBound=${state.isBound} session=${this.sessionKey}`);
      }
      return alive;
    } catch (err) {
      DebugLog.log(TAG, `getState skip (best-effort) ${JSON.stringify(err)}`);
      return true;
    }
  }

  /**
   * 发送原始字节。返回是否发送成功。
   * SDK 的 TCPSocket.send() 带 @throws（参数错误/权限/系统内部错误，见 d.ts:2034），
   * ArkTS 对未处理的抛异常调用会告警。这里把异常转为受控的 false：
   * - 消除 "Function may throw exceptions" 告警；
   * - 避免未捕获的 Promise rejection 冒到 UI 层（本项目无 unhandledrejection 捕获）；
   * - 让调用方走既有失败路径（空响应/超时文案），不因异常中断事务锁。
   */
  private async send(data: number[] | Uint8Array): Promise<boolean> {
    if (!this.tcpClient) {
      return false;
    }
    // 优化：图像数据（~489KB）直接以 Uint8Array 传入，取其底层 ArrayBuffer 的精确区间发出，
    // 省去 Array.from 逐字节转 number[] 再逐字节写回的两层拷贝；
    // 小命令帧仍走 number[] → ArrayBuffer 转换（保留原有调用方式不变）。
    // 对齐源码 Send_Data_Request 的 WriteRequest(byte[], offset, len) 直接写字节数组语义。
    let buf: ArrayBuffer;
    if (data instanceof Uint8Array) {
      buf = data.buffer.slice(data.byteOffset, data.byteOffset + data.byteLength) as ArrayBuffer;
    } else {
      buf = new ArrayBuffer(data.length);
      const view = new Uint8Array(buf);
      for (let i = 0; i < data.length; i++) {
        view[i] = data[i] & 0xFF;
      }
    }
    const opts: socket.TCPSendOptions = { data: buf };
    try {
      await this.tcpClient.send(opts);
      return true;
    } catch (err) {
      DebugLog.log(TAG, `send FAIL len=${data.length} ${JSON.stringify(err)}`);
      return false;
    }
  }

  /**
   * 把建连关键区串行化：与 withLock 同构，但用独立的 connectLock，
   * 避免与事务锁互相嵌套。后到者排队，前者完成后命中 sessionKey 直接复用。
   */
  private async withConnectLock<T>(fn: () => Promise<T>): Promise<T> {
    const previous: Promise<void> = this.connectLock;
    let release: () => void = () => {};
    this.connectLock = new Promise<void>((resolve: () => void): void => {
      release = resolve;
    });
    await previous;
    try {
      return await fn();
    } finally {
      release();
    }
  }

  /**
   * 打开会话：建连 + 认证。已连接同一台设备则复用。
   * 会话保持不关闭，供打印后继续轮询状态。
   * 整个"判断→关闭→建连→认证→登记"在 connectLock 内原子执行，杜绝并发重复建连。
   */
  async openSession(printer: FoundPrinter): Promise<boolean> {
    const key = `${printer.address}:${printer.port}`;
    // 配网切到家用 WiFi 后，守护层可能仍持有旧的目标地址（直连热点网关 192.168.5.1）。
    // 此时手机已不在打印机热点，去连该网关必然失败且系统 socket 会挂死
    // （真机日志：Operation in progress + connect 无结束日志 → connectLock 永久锁死）。
    // 直接拒绝这种无效建连，等守护 markOffline 后由用户重新搜索新地址。
    // 切网窗口内手机 IP 可能尚未从 192.168.5.x 切走，isOnPrinterHotspot() 仍为 true，
    // 单靠它守卫会漏判；叠加抑制窗口，切网成功后一律暂拒旧网关建连。
    if (printer.address === PRINGO_PRINTER_IP &&
        (!this.isOnPrinterHotspot() || this.isLegacyGatewaySuppressed())) {
      DebugLog.log(TAG, `openSession SKIP stale hotspot address ${key} (onHotspot=${this.isOnPrinterHotspot()}, suppressed=${this.isLegacyGatewaySuppressed()})`);
      return false;
    }
    return await this.withConnectLock(async (): Promise<boolean> => {
      // 双检：锁内再判一次，可能前一个排队者已经建好同一会话。
      if (this.tcpClient !== undefined && this.sessionKey === key) {
        DebugLog.log(TAG, `openSession reuse ${key}`);
        return true;
      }
      // 需要重建时先退避，避免刚被动断链的 socket 尚未从系统网络栈释放就立即重连。
      // 依据：安卓 HitiPPR_PrinterCommand.Reconnection() 的 sleep(1000)/InitSocket()。
      // 这里首次建连（无会话、非被动掉线）不退避，仅"曾有会话被清掉"的重连场景退避，
      // 避免拖慢首次连接。socketGeneration>0 表示此前建过连。
      if (this.sessionKey.length === 0 && this.socketGeneration > 0) {
        DebugLog.log(TAG, `openSession backoff 800ms before reconnect ${key}`);
        await sleep(800);
      }
      this.close();
      DebugLog.log(TAG, `openSession start ${key}`);
      if (!(await this.connect(printer.address, printer.port))) {
        DebugLog.log(TAG, `openSession connect failed ${key}`);
        return false;
      }
      if (!(await this.authenticate())) {
        hilog.error(DOMAIN, TAG, 'auth failed');
        DebugLog.log(TAG, `openSession AUTH FAILED ${key}`);
        this.close();
        return false;
      }
      this.sessionKey = key;
      // 直连网关认证成功 → 此刻手机必连打印机热点，记录其 SSID 作为后续 isOnPrinterHotspot 基准
      // （对齐安卓 PRINTER_CONNECT 事件存 mSSID / 配网存 printssid）。路由模式地址不记录，
      // 避免把家用 WiFi 名误当热点基准。
      if (printer.address === PRINGO_PRINTER_IP) {
        const ssid: string = this.readCurrentSsid();
        if (ssid.length > 0) {
          this.printerHotspotSsid = ssid;
          DebugLog.log(TAG, `record printerHotspotSsid="${ssid}" (直连认证成功)`);
        }
      }
      DebugLog.log(TAG, `openSession OK ${key}`);
      return true;
    });
  }

  /**
   * 用 Promise 队列把事务串行化：每个调用先排到队尾，等前一个事务释放后再执行，
   * 执行完在 finally 中释放自己。这样保证同一实例任一时刻只有一个事务占用
   * responseBuffer / tcpClient，杜绝轮询与打印并发时的响应串台。
   */
  private async withLock<T>(fn: () => Promise<T>): Promise<T> {
    const previous: Promise<void> = this.txLock;
    let release: () => void = () => {};
    this.txLock = new Promise<void>((resolve: () => void): void => {
      release = resolve;
    });
    await previous;
    try {
      return await fn();
    } finally {
      release();
    }
  }

  /**
   * 通用事务：发送请求并收集响应。
   * 先等到最少 minBytes，再等数据静默（120ms 无新增）以确保分片收齐。
   * 整体在事务锁内执行，避免与其他事务（状态轮询 / 打印）交错。
   */
  private async transact(req: number[], minBytes: number, waitMs: number, silent: boolean = false,
    switchNetwork: boolean = false): Promise<number[]> {
    return await this.withLock(async (): Promise<number[]> => {
      const t0: number = Date.now();
      // 切网命令：开启断链快照，close 回调清 buffer 前会保留已收应答（对齐安卓 Configure_Infra
      // 成功后主动断链的行为：成功帧可能先到、随即 socket 被打印机关闭）。
      if (switchNetwork) {
        this.switchNetPending = true;
        this.switchNetResponse = [];
      }
      // SDK 增强（审查报告 4.1）：发送前用 getState() 校验内核 socket 活性。
      // 半开连接（对端静默断电、close/error 回调未到）时不再白等一个事务超时，
      // 立即走既有被动断链处理：清 sessionKey + 回调守护层重建。
      // 事务锁内只做本地清理与注册异步回调，不进入 connectLock，锁序仍 connectLock→txLock 单向。
      if (!(await this.isLinkAlive())) {
        DebugLog.log(TAG, `TX abort: kernel socket stale, reqLen=${req.length}`);
        // 先 close 释放旧 socket fd（close 内自增代数使迟到的 close/error 回调作废），
        // 否则半开 socket 残留 + 立即重连会撞上 "Operation in progress"。
        this.close();
        this.handleLinkLost('getState-stale');
        return [];
      }
      this.responseBuffer = [];
      if (!(await this.send(req))) {
        // 发送失败按"无应答"处理：返回空响应，上层 isSuccess=false 走既有失败文案，
        // 不在这里等满 waitMs（避免白等一个事务超时）。
        DebugLog.log(TAG, `TX abort: send failed reqLen=${req.length}`);
        return [];
      }
      if (!silent) {
        DebugLog.log(TAG, `TX reqLen=${req.length} req=${this.toHex(req, 32)}`);
      }
      const deadline = Date.now() + waitMs;
      while (this.responseBuffer.length < minBytes && Date.now() < deadline) {
        // 切网命令：对端在回帧后主动断链（切 Infra/AP 预期行为），快照已留存即提前收尾，
        // 不必空等满 waitMs（否则配网 UI 卡 10 秒）。
        if (switchNetwork && this.switchNetResponse.length >= minBytes) {
          break;
        }
        await sleep(40);
      }
      let last: number = this.responseBuffer.length;
      let stable: number = 0;
      const quietDeadline = Date.now() + 600;
      while (stable < 3 && Date.now() < quietDeadline) {
        await sleep(40);
        if (this.responseBuffer.length === last) {
          stable++;
        } else {
          stable = 0;
          last = this.responseBuffer.length;
        }
      }
      let result: number[] = this.responseBuffer.slice();
      this.responseBuffer = [];
      // 切网命令：常规 buffer 因对端断链被清空时，回退到 handleLinkLost 留存的快照。
      if (switchNetwork && result.length === 0 && this.switchNetResponse.length > 0) {
        result = this.switchNetResponse.slice();
        DebugLog.log(TAG, `RX from switchNet snapshot len=${result.length} raw=${this.toHex(result)}`);
      }
      if (switchNetwork) {
        this.switchNetPending = false;
        this.switchNetResponse = [];
      }
      if (!silent) {
        DebugLog.log(TAG, `RX len=${result.length} cost=${Date.now() - t0}ms raw=${this.toHex(result)}`);
      }
      return result;
    });
  }

  private isSuccess(resp: number[]): boolean {
    return resp.length >= 4 && resp[2] === 0x40 && resp[3] === 0x00;
  }

  /** 大端读取整数（对应 ByteConvertUtility.ByteToInt） */
  private byteToInt(data: number[], offset: number, len: number): number {
    let v = 0;
    for (let i = 0; i < len; i++) {
      v = v * 256 + (data[offset + i] & 0xFF);
    }
    return v;
  }

  /** 字节数组转十六进制串，供日志用。maxBytes>0 时只取前 N 字节并标注省略总数，避免长报文刷屏 */
  private toHex(data: number[], maxBytes: number = 0): string {
    const n: number = maxBytes > 0 ? Math.min(data.length, maxBytes) : data.length;
    let s: string = '';
    for (let i = 0; i < n; i++) {
      s += (data[i] & 0xFF).toString(16).padStart(2, '0') + ' ';
    }
    const hex: string = s.trim();
    return (maxBytes > 0 && data.length > maxBytes) ? `${hex}...(+${data.length - maxBytes}B)` : hex;
  }

  // ---------------- 打印作业 ----------------

  /** 认证: 00 09 80 00 06 01 07 01 10 04 "hiti" 07 01 11 04 "hiti" FF */
  private async authenticate(): Promise<boolean> {
    return await this.withLock(async (): Promise<boolean> => {
      const keyBytes: number[] = [];
      for (let i = 0; i < AUTH_KEY.length; i++) {
        keyBytes.push(AUTH_KEY.charCodeAt(i));
      }
      const req: number[] = [0x00, 0x09, 0x80, 0x00, 0x06, 0x01, 0x07, 0x01, 0x10, 0x04];
      for (const b of keyBytes) {
        req.push(b);
      }
      req.push(0x07, 0x01, 0x11, 0x04);
      for (const b of keyBytes) {
        req.push(b);
      }
      req.push(0xFF);
      this.responseBuffer = [];
      if (!(await this.send(req))) {
        DebugLog.log(TAG, `AUTH abort: send failed`);
        return false;
      }
      const start = Date.now();
      while (this.responseBuffer.length < 4 && Date.now() - start < 3000) {
        await sleep(50);
      }
      const resp: number[] = this.responseBuffer.slice();
      this.responseBuffer = [];
      const ok: boolean = this.isSuccess(resp);
      DebugLog.log(TAG, `AUTH resp len=${resp.length} ok=${ok} raw=${resp.map((b: number) => (b & 0xFF).toString(16).padStart(2, '0')).join(' ')}`);
      return ok;
    });
  }

  /** 创建作业: 00 09 80 00 02 01 FF
   *  对齐安卓 SendPhotoPrinbiz.java:331-358：createJob 应答分两段——
   *   1) 7 字节通用 ACK：resp[2]=0x40, resp[3]=0x00（isSuccess 判据）；
   *   2) 8 字节作业号包：末字节 0xFF 才算成功，jobId=ByteToInt(pkg,3,4)。
   *  安卓分两次 ReadResponse(7)/ReadResponse(8) 读；鸿蒙单次事务会把两段收进
   *  同一 buffer（共 15 字节），第二段从偏移 7 起，故 jobId 在 resp[10..13]、标志在 resp[14]。
   */
  private async createJob(): Promise<boolean> {
    const resp = await this.transact([0x00, 0x09, 0x80, 0x00, 0x02, 0x01, 0xFF], 15, 3000);
    const ok: boolean = this.isSuccess(resp);
    DebugLog.log(TAG, `CREATE_JOB resp ok=${ok} len=${resp.length} raw=${resp.map((b: number) => (b & 0xFF).toString(16).padStart(2, '0')).join(' ')}`);
    if (!ok) {
      return false;
    }
    // 读回打印机分配的作业号（安卓 ByteToInt(readData,3,4)），后续 startJob/sendData 统一使用。
    if (resp.length >= 15 && (resp[14] & 0xFF) === 0xFF) {
      this.jobId = this.byteToInt(resp, 10, 4);
      DebugLog.log(TAG, `CREATE_JOB jobId=${this.jobId} (打印机分配)`);
    } else {
      // 真机兼容：若固件只回 ACK 未单独下发作业号包，沿用当前值（首次为 0，历史行为）。
      DebugLog.log(TAG, `CREATE_JOB 无作业号包，沿用 jobId=${this.jobId}`);
    }
    return true;
  }

  /** 开始作业（74 字节，TLV 参数） */
  private async startJob(imageSize: number, opt: PrintJobOptions): Promise<boolean> {
    const req: number[] = new Array(74).fill(0);
    req[0] = 0x00; req[1] = 0x09; req[2] = 0x80; req[3] = 0x00;
    req[4] = 0x02; req[5] = 0x02; req[6] = 0x03; req[7] = 0x02; req[8] = 0x01; req[9] = 0x04;
    req[10] = (this.jobId >>> 24) & 0xFF; req[11] = (this.jobId >>> 16) & 0xFF;
    req[12] = (this.jobId >>> 8) & 0xFF; req[13] = this.jobId & 0xFF;
    req[14] = 0x01; req[15] = 0x01; req[16] = 0x0A; req[17] = 0x01; req[18] = opt.bFrmt;
    req[19] = 0x02; req[20] = 0x02; req[21] = 0x02; req[22] = 0x02;
    req[23] = (opt.copies >>> 8) & 0xFF; req[24] = opt.copies & 0xFF;
    req[25] = 0x03; req[26] = 0x02; req[27] = 0x03; req[28] = 0x04;
    req[29] = (imageSize >>> 24) & 0xFF; req[30] = (imageSize >>> 16) & 0xFF;
    req[31] = (imageSize >>> 8) & 0xFF; req[32] = imageSize & 0xFF;
    req[33] = 0x01; req[34] = 0x01; req[35] = 0x07; req[36] = 0x01; req[37] = opt.bQlty;
    req[38] = 0x01; req[39] = 0x01; req[40] = 0x08; req[41] = 0x01; req[42] = opt.bType;
    req[43] = 0x01; req[44] = 0x01; req[45] = 0x09; req[46] = 0x01; req[47] = opt.bMSize;
    req[48] = 0x01; req[49] = 0x01; req[50] = 0x16; req[51] = 0x01; req[52] = opt.bPrintLayout;
    req[53] = 0x09; req[54] = 0x01; req[55] = 0x0D; req[56] = 0x01; req[57] = opt.bTxtr;
    req[58] = 0x09; req[59] = 0x01; req[60] = 0x0E; req[61] = 0x01; req[62] = opt.boDuplex;
    req[63] = 0x01; req[64] = 0x02; req[65] = 0x05; req[66] = 0x01; req[67] = opt.boMaskColor;
    req[68] = 0x01; req[69] = 0x01; req[70] = 0x19; req[71] = 0x01; req[72] = opt.bSharpen;
    req[73] = 0xFF;
    DebugLog.log(TAG, `START_JOB req jobId=${this.jobId} size=${imageSize} bType=${opt.bType} bFrmt=${opt.bFrmt} bQlty=${opt.bQlty} bMSize=${opt.bMSize} copies=${opt.copies}`);
    const resp = await this.transact(req, 4, 5000);
    const ok: boolean = this.isSuccess(resp);
    // 关键诊断：startJob 应答记录原始字节（resp[2]/resp[3]）。
    // 安卓 CheckCommandSuccess 要求 resp[2]==0x40 && resp[3]==0x00；0x42 为否定应答
    // （resp[3]==2 表示作业已完成，其余走 Step_Error → ERROR_PRINTER_CONNECT）。
    DebugLog.log(TAG, `START_JOB resp ok=${ok} len=${resp.length} raw=${resp.map((b: number) => (b & 0xFF).toString(16).padStart(2, '0')).join(' ')}`);
    return ok;
  }

  /** 发送数据头（28 字节）+ MaskHeader + 图像数据 */
  private async sendData(imageData: Uint8Array): Promise<boolean> {
    return await this.withLock(async (): Promise<boolean> => {
      const t0: number = Date.now();
      const len = imageData.length;
      const req: number[] = [
        0x00, 0x09, 0x80, 0x00, 0x04, 0x03, 0x03, 0x02, 0x01, 0x04,
        (this.jobId >>> 24) & 0xFF, (this.jobId >>> 16) & 0xFF,
        (this.jobId >>> 8) & 0xFF, this.jobId & 0xFF,
        0x01, 0x04, 0x01, 0x01, 0x00, 0x03, 0x04, 0x02, 0x04,
        (len >>> 24) & 0xFF, (len >>> 16) & 0xFF, (len >>> 8) & 0xFF, len & 0xFF, 0xFF
      ];
      DebugLog.log(TAG, `SEND_DATA start jobId=${this.jobId} len=${len} header=${this.toHex(req)}`);
      this.responseBuffer = [];
      if (!(await this.send(req))) {
        DebugLog.log(TAG, `SEND_DATA abort: header send failed`);
        return false;
      }
      const segLen = len + 9;
      const mask: number[] = [0x01, 0x00, 0x00, 0x00, 0x01,
        (segLen >>> 24) & 0xFF, (segLen >>> 16) & 0xFF, (segLen >>> 8) & 0xFF, segLen & 0xFF];
      DebugLog.log(TAG, `SEND_DATA mask=${this.toHex(mask)}`);
      if (!(await this.send(mask))) {
        DebugLog.log(TAG, `SEND_DATA abort: mask send failed`);
        return false;
      }
      if (!(await this.send(imageData))) {
        DebugLog.log(TAG, `SEND_DATA abort: image send failed`);
        return false;
      }
      // 数据已全部发出，进入等 ACK 阶段（路由模式可能静默 20+ 秒）→ 通知 UI 更新阶段文案，
      // 避免界面停在"正在发送"看似卡死。仅 UI 反馈，不改协议等待逻辑。
      if (this.printPhaseCallback !== undefined) {
        try { this.printPhaseCallback('sent_wait_ack'); } catch (_e) { /* UI 回调异常不影响协议 */ }
      }
      // 数据已全部发出。源码 HitiPPR_SendPhotoPrinbiz:409 ReadResponse(15000) 是单次 read
      // 超时，读到字节就重置（StartTimerOut/StopTimerOut）。鸿蒙端改用"空闲超时 + 总上限"：
      // 发完数据后以当前时刻为基线，收到任意字节刷新 lastRxTime，只要空闲未超 25s 且总时长
      // 未超 60s 就继续等 ACK。真机路由模式 ACK 迟到 ~18~22s 也能正确接收，不再误报断网。
      const start: number = Date.now();
      this.lastRxTime = start;
      while (this.responseBuffer.length < 4 &&
             !this.ackWaitDone(Date.now(), start, this.lastRxTime, SEND_ACK_IDLE_MS, SEND_ACK_TOTAL_MS)) {
        await sleep(50);
      }
      const resp: number[] = this.responseBuffer.slice();
      this.responseBuffer = [];
      const ok: boolean = this.isSuccess(resp);
      DebugLog.log(TAG, `SEND_DATA resp ok=${ok} len=${resp.length} waitAck=${Date.now() - start}ms idle=${Date.now() - this.lastRxTime}ms cost=${Date.now() - t0}ms raw=${this.toHex(resp)}`);
      if (this.printPhaseCallback !== undefined) {
        try { this.printPhaseCallback('ack_received'); } catch (_e) { /* UI 回调异常不影响协议 */ }
      }
      return ok;
    });
  }

  /**
   * 发送单张打印任务（完整 PPR 流程），会话保持不关闭。
   * 注意：只负责把数据交给打印机，是否打完需用 waitForPrintComplete 判断。
   */
  /**
   * 发数据前的错误描述前置检查（对齐源码 SendPhotoPrinbiz case10 的
   * m_AttrErrorDescription 判定：错误描述非空 → SetErrorMSG → Step_Error 中止）。
   *
   * 【只拦截明确的 4 位错误码，不做 BUSY 拦截】源码 case10 的 BUSY 分支带
   * `isQueueJobEmpty()` 前提（仅当作业队列空时才判 BUSY）；鸿蒙没有作业队列概念，
   * printBatch 是逐张 send→wait 完成，照搬 BUSY 拦截会把"上一张刚发完尚未取纸"
   * 误判为 BUSY 而中断整个批量打印。故只取源码"错误描述"这一道，稳妥且对齐语义。
   *
   * 纯函数（无 this/无 IO）便于 protocol_test.js 从源码提取执行、用真机报文做值断言。
   * @returns 源码错误文案（表示需中止）；空串=状态正常，继续创建作业。
   */
  private preflightError(st: PrinterStatus): string {
    if (st.errorDesc.length === 4) {
      return st.errorText.length > 0 ? st.errorText : getErrorMSG(st.errorDesc);
    }
    return '';
  }

  async sendPrintJob(printer: FoundPrinter, imageData: Uint8Array, opt: PrintJobOptions): Promise<boolean> {
    hilog.info(DOMAIN, TAG, `sendPrintJob -> ${printer.address}:${printer.port}, ${imageData.length}B`);
    DebugLog.log(TAG, `PRINT job start ${printer.address}:${printer.port} bytes=${imageData.length} copies=${opt.copies}`);
    this.lastPrintError = '';
    // 所有失败文案均取自安卓原版 strings.xml（经 PrinterErrors.ets），不臆造。
    // 安卓各命令失败统一进 Step_Error → GetErrorMSGConnectFail() = ERROR_PRINTER_CONNECT。
    if (!(await this.openSession(printer))) {
      this.lastPrintError = PrinterText.CONNECT;
      DebugLog.log(TAG, `PRINT abort: openSession failed`);
      return false;
    }
    // 对齐源码 SendPhotoPrinbiz case8-10：createJob 前先读一次 STATUS，
    // 若打印机已处于明确错误（色带耗尽/卡纸/缺纸等 4 位错误码），直接中止并透传源码文案，
    // 避免继续 createJob/startJob/sendData 把 488KB 数据发给一台无法打印的机器。
    // 无应答（st.ok=false）不拦截——交 createJob 按原路径报 CONNECT，避免瞬时抖动误伤。
    const pre: PrinterStatus = await this.getPrinterStatus();
    const preErr: string = this.preflightError(pre);
    if (preErr.length > 0) {
      this.lastPrintError = preErr;
      DebugLog.log(TAG, `PRINT abort: preflight errorDesc=${pre.errorDesc} text=${preErr}`);
      return false;
    }
    if (!(await this.createJob())) {
      this.lastPrintError = PrinterText.CONNECT;
      hilog.error(DOMAIN, TAG, 'createJob failed');
      DebugLog.log(TAG, `PRINT abort: createJob failed`);
      return false;
    }
    if (!(await this.startJob(imageData.length, opt))) {
      this.lastPrintError = PrinterText.CONNECT;
      hilog.error(DOMAIN, TAG, 'startJob failed');
      DebugLog.log(TAG, `PRINT abort: startJob failed`);
      return false;
    }
    if (!(await this.sendData(imageData))) {
      this.lastPrintError = PrinterText.CONNECT;
      hilog.error(DOMAIN, TAG, 'sendData failed');
      DebugLog.log(TAG, `PRINT abort: sendData failed`);
      return false;
    }
    // 对齐安卓：jobId 由 createJob 应答读回并全程沿用，不在本地自增。
    DebugLog.log(TAG, `PRINT job sent OK jobId=${this.jobId}`);
    return true;
  }

  // ---------------- 状态查询 ----------------

  /** 查询累计打印帧数（对应 Get_Print_Frame_Request） */
  async getPrintFrame(): Promise<number> {
    // 帧轮询每 1.5s 一次，底层 TX/RX 静默；帧值由 waitForPrintComplete 按变化记录，避免刷屏。
    const resp = await this.transact(REQ_PRINT_FRAME, 7, 1500, true);
    if (resp.length < 7) {
      return -1;
    }
    return this.byteToInt(resp, 3, 4);
  }

  /**
   * 查询打印机状态（对应 Get_Printer_Status_Request）。
   *
   * 【字节偏移基准 —— 0.0.11 关键修复】
   * 安卓 HitiPPR_PrinterCommand.java:826 DecideNextStepAndPrepareReadBuff(i, i2, ...)
   * 设置 m_iNeedRead=i、m_offsetRead=i2；ReadResponse(L518) 从 m_lpReadData[m_offsetRead]
   * 读 i 字节。GetPSC/L216 状态查询分两段读：
   *   ① PrepareReadBuff(7, 0) 读 7 字节协议头 → CheckCommandSuccess() 校验 [2]=40 [3]=00；
   *   ② PrepareReadBuff(17, 0) 读 17 字节状态 payload，offset=0 覆盖缓冲开头。
   * 因此源码里 `readData[10]` 等下标是相对「17 字节 payload」的，不是相对整帧。
   * 鸿蒙 transact 一次收满整帧（7 字节头 + 17 字节 payload = 24 字节），
   * 故源码下标需 +7 才是整帧下标：
   *   busy   = payload[3]  = 整帧[10] 的 bit7
   *   status = payload[10] = 整帧[17]   （1=空闲/就绪, 0=初始化, 2=打印中, 3=暂停）
   *   errType= payload[15] = 整帧[22]
   *   descFlag=payload[16] = 整帧[23]   （!=0xFF 表示后续有错误描述包）
   * 0.0.6~0.0.10 误用整帧[10]（=payload[3] 忙标志=0）当状态码，导致恒报"初始化中"。
   * 真机 status 整帧[17]=0x01=IDLE 且能 createJob/startJob，证明此修复正确。
   *
   * 文案来源：全部取自安卓原版 APK 的 values-zh-rCN/strings.xml（见 PrinterErrors.ets）。
   * 状态码按安卓 GetPrinterStatus(byte) 映射：0=初始化, 1=空闲, 2=打印中, 3=暂停。
   */
  async getPrinterStatus(): Promise<PrinterStatus> {
    const st: PrinterStatus = {
      ok: false, busy: false, statusCode: -1, errorType: -1,
      errorText: '', battery: -1, rawHex: '', errorDesc: ''
    };
    const resp = await this.transact(REQ_PRINTER_STATUS, 7, 1500);
    // 原始响应字节转成十六进制串，供诊断
    st.rawHex = resp.map((b: number) => (b & 0xFF).toString(16).padStart(2, '0')).join(' ');
    if (resp.length < 7) {
      // 安卓 GetErrorMSGConnectFail() = ERROR_PRINTER_CONNECT（无应答视作链路不可达）
      st.errorText = PrinterText.CONNECT;
      return st;
    }
    st.ok = this.isSuccess(resp);
    DebugLog.log(TAG, `STATUS resp len=${resp.length} ok=${st.ok} raw=${st.rawHex}`);
    if (!st.ok) {
      // 否定应答 0x42 → 安卓 Step_Error → GetErrorMSGConnectFail()
      st.errorText = PrinterText.CONNECT;
      DebugLog.log(TAG, `STATUS not success (期望 resp[2]=40 resp[3]=00)`);
      return st;
    }
    // 状态码等字段相对 17 字节 payload，整帧需 +7（见方法头注释）。
    // 真机整帧 24 字节：status=payload[10]=整帧[17], busy=payload[3]=整帧[10],
    // errType=payload[15]=整帧[22], descFlag=payload[16]=整帧[23]。
    if (resp.length >= 18) {
      st.busy = (resp[10] & 0x80) !== 0;
      st.statusCode = resp[17];
    }
    if (resp.length >= 23) {
      st.errorType = resp[22];
    }
    st.errorText = this.describeStatus(st);
    // 对齐安卓 GetPSC Step10-12：优先按源码偏移读两段式错误描述串；
    // 若真机未按该格式下发（如本次无纸时仅回 24 字节 TLV），降级为全 buffer 扫描兜底。
    // 两段式是"缺纸/卡纸/色带"具体文案的源码来源；均无错误码时保持状态码文案。
    let code: string = this.parseErrorDescription(resp);
    if (code.length !== 4) {
      code = this.findErrorCode(resp);
    }
    if (code.length === 4) {
      const mapped: string = getErrorMSG(code);
      if (mapped !== PrinterText.UNKNOWN) {
        st.errorDesc = code;
        st.errorText = mapped;
        DebugLog.log(TAG, `STATUS errorCode=${code} -> ${mapped}`);
      }
    }
    DebugLog.log(TAG, `STATUS parsed code=${st.statusCode} busy=${st.busy} errorType=${st.errorType} text=${st.errorText}`);
    return st;
  }

  /**
   * 状态描述。
   * 参考安卓 GetPrinterStatus(byte)(PrinterCommand.java:866) 状态码只取 0/1/2/3：
   *   0=初始化中, 1=空闲/就绪, 2=打印中, 3=已暂停。
   * 状态码来自整帧[17]（payload[10]，见 getPrinterStatus 偏移注释）——真机空闲时为 1。
   */
  private describeStatus(st: PrinterStatus): string {
    const code: number = st.statusCode;
    // 状态码文案逐字取自安卓 strings.xml（经 PrinterText）：
    //   GetPrinterStatus(0)=ERROR_PRINTER_INITIALIZING, 2=PRINT_BUSY
    if (code === 0) {
      return PrinterText.INITIALIZING;
    }
    // code===1(空闲/就绪)：源码 PRINTER_STATUS_IDLE 无中文资源，
    // 用 PRINT_WAITING "打印机待机中"（values-zh-rCN:129）展示，绝不臆造。
    if (code === 1) {
      return PrinterText.STANDBY;
    }
    if (code === 2 || st.busy) {
      return PrinterText.PRINTING;
    }
    // 3=已暂停：strings.xml 无独立 PAUSED 中文文案，不臆造，回落 STATE_UNUSUAL。
    if (code === 3) {
      return PrinterText.STATE_UNUSUAL;
    }
    // 非 0-3：无源码文案，返回空串由页面层兜底。
    return '';
  }

  /**
   * 查询打印机信息（对应 Get_Printer_Info_Request）。
   * 响应为 TLV 流，此处按可打印字符串启发式提取产品名/固件/序列号。
   * 说明：字段边界需真机校准，失败时返回空串而不是报错。
   */
  async getPrinterInfo(): Promise<PrinterInfo> {
    const info: PrinterInfo = { ok: false, productName: '', firmware: '', serial: '' };
    const resp = await this.transact(REQ_PRINTER_INFO, 7, 2000);
    if (resp.length < 7) {
      return info;
    }
    info.ok = this.isSuccess(resp);
    if (!info.ok) {
      return info;
    }
    const strings: string[] = this.extractAsciiStrings(resp);
    for (const s of strings) {
      if (info.serial.length === 0 && this.isSerialLike(s)) {
        info.serial = s;
      } else if (info.firmware.length === 0 && this.isVersionLike(s)) {
        info.firmware = s;
      } else if (info.productName.length === 0 && s.length >= 3 && !this.isSerialLike(s) && !this.isVersionLike(s)) {
        info.productName = s;
      }
    }
    // 源码 MainActivity 连接后由 getPrinterInfo2() 把序列号存入静态字段 serialNumber，
    // ColorBandRemindActivity:46 直接显示该缓存值、不再发协议。这里等价缓存到 AppStorage。
    if (info.ok && info.serial.length > 0) {
      AppStorage.setOrCreate('printerSerial', info.serial);
    }
    if (info.ok && info.firmware.length > 0) {
      AppStorage.setOrCreate('firmwareVersion', info.firmware);
    }
    DebugLog.log(TAG, `PRINTER_INFO ok=${info.ok} product="${info.productName}" fw="${info.firmware}" serial="${info.serial}"`);
    return info;
  }

  /**
   * 按安卓 GetPSC Step10/11/12 的偏移，从状态应答里读 ASCII 错误描述串。
   *
   * 源码链路（HitiPPR_GetPSC.java:238-297）：
   *   17 字节 payload → payload[16]!=0xFF 表示"还有错误描述包"；
   *   → PrepareReadBuff(3) 读长度包，长度 = 该包第 2 字节 payload[2]；
   *   → PrepareReadBuff(len+1) 读描述串，ByteToString(buf,0,len) 取前 len 字节。
   * 鸿蒙 transact 把 7 字节头 + 17 字节 payload + 后续分片收进同一整帧，
   * 源码 payload 下标需 +7 换算为整帧下标（同 getPrinterStatus 的偏移修复）：
   *   descFlag = payload[16] = 整帧[23]
   *   长度包起点 = 整帧[24]，长度 = 整帧[26]
   *   描述串起点 = 整帧[27]
   * 读不到合法 4 位错误码返回空串，由调用方降级到全 buffer 兜底扫描。
   */
  private parseErrorDescription(resp: number[]): string {
    // 前置：整帧至少 24 字节，且整帧[23]!=0xFF（payload[16]，安卓判"有错误描述包"）
    if (resp.length < 24 || resp[23] === 0xFF) {
      return '';
    }
    // 长度包：从整帧[24] 起 3 字节，长度 = 该包第 2 字节（整帧[26]）
    if (resp.length < 27) {
      return '';
    }
    const len: number = resp[26] & 0xFF;
    // 错误码为 4 位数字（如 "0401"）；异常长度直接降级，避免误读 TLV 数据
    if (len < 4 || len > 16) {
      return '';
    }
    if (resp.length < 27 + len) {
      return '';
    }
    let desc: string = '';
    for (let i = 0; i < len; i++) {
      const b: number = resp[27 + i] & 0xFF;
      if (b >= 0x30 && b <= 0x39) {
        desc += String.fromCharCode(b);
      } else {
        break;
      }
    }
    DebugLog.log(TAG, `STATUS ERROR_DESC offset=27 len=${len} desc=${desc}`);
    return desc.length === 4 ? desc : '';
  }

  /**
   * 从应答字节里找安卓错误描述串里的 4 位数字错误码（如 "0401"）。
   * 对齐安卓 GetErrorMSG()：打印机下发的错误描述形如 "0401:xxx"，取冒号前的错误码。
   * 未找到返回空串。此读取不额外发请求，仅扫描已收到的字节，零时序风险。
   */
  private findErrorCode(data: number[]): string {
    let cur: string = '';
    for (let i = 0; i < data.length; i++) {
      const b: number = data[i] & 0xFF;
      if (b >= 0x30 && b <= 0x39) {
        cur += String.fromCharCode(b);
        if (cur.length === 4) {
          return cur;
        }
      } else {
        cur = '';
      }
    }
    return '';
  }

  /** 提取长度 >= 3 的连续可打印 ASCII 字符串 */
  private extractAsciiStrings(data: number[]): string[] {
    const result: string[] = [];
    let cur: string = '';
    for (let i = 4; i < data.length; i++) {
      const b = data[i] & 0xFF;
      if (b >= 0x20 && b <= 0x7E) {
        cur += String.fromCharCode(b);
      } else {
        if (cur.length >= 3) {
          result.push(cur);
        }
        cur = '';
      }
    }
    if (cur.length >= 3) {
      result.push(cur);
    }
    return result;
  }

  private isSerialLike(s: string): boolean {
    return s.length >= 10 && /^[0-9]+$/.test(s);
  }

  private isVersionLike(s: string): boolean {
    return /^[Vv]?[0-9]+\.[0-9]+/.test(s);
  }

  // ---------------- 维护功能 ----------------

  /** 读取距上次清洁已打印张数 */
  async getUncleanNumber(): Promise<number> {
    const resp = await this.transact(REQ_UNCLEAN_NUMBER, 7, 1500);
    const n = resp.length < 7 ? -1 : this.byteToInt(resp, 3, 4);
    DebugLog.log(TAG, `UNCLEAN_NUMBER ok=${resp.length >= 7} n=${n}`);
    return n;
  }

  /** 执行清洁模式 */
  async runCleanMode(): Promise<boolean> {
    const resp = await this.transact(REQ_CLEAN_MODE, 7, 3000);
    const ok = this.isSuccess(resp);
    DebugLog.log(TAG, `CLEAN_MODE result ok=${ok}`);
    return ok;
  }

  /** 卡纸恢复 */
  async recoverPaperJam(): Promise<boolean> {
    const resp = await this.transact(REQ_PAPER_JAM, 7, 3000);
    const ok = this.isSuccess(resp);
    DebugLog.log(TAG, `PAPER_JAM result ok=${ok}`);
    return ok;
  }

  /** 错误恢复 */
  async errorRecovery(): Promise<boolean> {
    const resp = await this.transact(REQ_ERROR_RECOVERY, 7, 3000);
    const ok = this.isSuccess(resp);
    DebugLog.log(TAG, `ERROR_RECOVERY result ok=${ok}`);
    return ok;
  }

  /** 设置自动关机（秒；0xFFFF 表示关闭自动关机） */
  async setAutoPowerOff(seconds: number): Promise<boolean> {
    let sec = seconds;
    if (sec < 0) {
      sec = 0xFFFF;
    }
    if (sec > 0xFFFF) {
      sec = 0xFFFF;
    }
    const req: number[] = [0x00, 0x09, 0x80, 0x00, 0x00, 0x00, 0xFF, 0xA5, 0x00, 0x06, 0x50, 0xE0, 0x31, 0x00,
      (sec >>> 8) & 0xFF, sec & 0xFF];
    const resp = await this.transact(req, 7, 3000);
    const ok = this.isSuccess(resp);
    DebugLog.log(TAG, `AUTO_POWER_OFF sec=${sec} result ok=${ok}`);
    return ok;
  }

  /**
   * 读取打印机当前自动关机秒数（对应安卓 GetAllSetting case16/18 的
   * Get_Printer_Capabilities_Request → m_AttrAutoPowerOffSeconds）。
   *
   * 源码 HitiPPR_GetAllSetting.java:396-407：
   *   bArr2 = {0,0,0,0}; bArr2[2]=payload[3]; bArr2[3]=payload[4];
   *   value = ByteToInt(bArr2,0,4)；仅接受 0/30/60/120/180/1200/3600，否则记 0。
   * ByteToInt 为大端（ByteConvertUtility.java:17-23），故 value = payload[3]<<8 | payload[4]。
   *
   * 偏移换算：安卓 m_lpReadData 是「能力集 6 字节分片」的起点，鸿蒙 transact 返回
   * 「7 字节头 + payload」整帧，需 +7 → payload[3]=整帧[10], payload[4]=整帧[11]。
   * ✅ 已真机验证：一代 P462 日志 AUTO_POWER_OFF_READ 返回 04 b0（大端 0x04B0=1200），
   *    解析得 seconds=1200、accepted=1200，与打印机实际设置一致，偏移 +7 成立。
   *
   * @returns 合法秒数（含 0）；无应答 / 否定帧 / 非法值返回 -1，调用方应保留本地值。
   */
  async getAutoPowerOffSeconds(): Promise<number> {
    const resp = await this.transact(REQ_CAPABILITIES, 7, 2000);
    if (!this.isSuccess(resp) || resp.length < 12) {
      DebugLog.log(TAG, `AUTO_POWER_OFF_READ fail ok=${this.isSuccess(resp)} len=${resp.length}`);
      return -1;
    }
    // 大端：整帧[10]=高字节, 整帧[11]=低字节
    const seconds: number = ((resp[10] & 0xFF) << 8) | (resp[11] & 0xFF);
    const allowed: number[] = [0, 30, 60, 120, 180, 1200, 3600];
    const value: number = allowed.indexOf(seconds) >= 0 ? seconds : -1;
    DebugLog.log(TAG, `AUTO_POWER_OFF_READ raw=${this.toHex(resp)} hi=${resp[10]} lo=${resp[11]} seconds=${seconds} accepted=${value}`);
    return value;
  }

  /** 进入固件升级模式（仅切换状态，实际传输需固件包） */
  async enterFirmwareMode(): Promise<boolean> {
    const resp = await this.transact(REQ_FIRMWARE_MODE, 7, 3000);
    const ok = this.isSuccess(resp);
    DebugLog.log(TAG, `FIRMWARE_MODE result ok=${ok}`);
    return ok;
  }

  /**
   * 读取打印机自身热点（AP）的 SSID —— 对应 Get_NetWork_Info_Request
   * (HitiPPR_PrinterCommand.java:925-926: byte[]{0,9,0x80,0,7,1,0xFF,0})。
   * 注意：该响应是「打印机热点配置」（HitiPPR_GetWifiSetting.java:88-115 解析 SSID/安全密钥），
   * 无论打印机处于 AP 还是 Infra 模式都会返回这段 SSID，
   * 因此**不能**用「SSID 是否非空」反推路由模式开关状态。
   * 源码判定当前连接模式用 Get_NetWork_Current_Config_Request + GetAttrWifiMode()
   * (HitiPPR_GetWifiConfig.java:98 读 m_lpReadData[3])，是另一条命令。
   */
  async getNetworkInfo(): Promise<string> {
    const resp = await this.transact(REQ_NETWORK_INFO, 7, 2000);
    if (resp.length < 7 || !this.isSuccess(resp)) {
      DebugLog.log(TAG, `NETWORK_INFO fail len=${resp.length}`);
      return '';
    }
    const strings = this.extractAsciiStrings(resp);
    const ssid = strings.length > 0 ? strings[0] : '';
    DebugLog.log(TAG, `NETWORK_INFO ssid="${ssid}"`);
    return ssid;
  }

  /**
   * 读回打印机「存储的网络凭据」（SSID + 密码），对齐安卓 GetAllSetting / GetWifiSetting
   * 的 FF 00 五步状态机（HitiPPR_GetWifiSetting.java:86-120、GetAllSetting.java:123-156）。
   * 源码用途：MainActivity.getSettingInfo(ssid,pwd,...) 存 mSSID/mPWD，供关闭路由模式
   * 时写回打印机（closeInfraMode）与首次配网——即「新设备连接读回打印机设置」的权威来源。
   *
   * 源码是分片读：每步 PrepareReadBuff(n,0) 后 ReadResponse 读 n 字节到 m_lpReadData[0..n-1]，
   * 各片在 TCP 字节流里连续拼接；鸿蒙 transact 收整帧，故按下列布局解析（+7 头偏移与
   * getPrinterStatus/getAutoPowerOffSeconds 已验证的先例一致）：
   *   [0..6]                    7 字节应答头（[2]=0x40,[3]=0x00）
   *   [7..9]                    片1(3B)：ssidLen = [9]
   *   [10 .. 10+ssidLen-1]      片2：SSID；[10+ssidLen]==0xFF 表示无密码
   *   有密码时：
   *     片3(4B) 起点 11+ssidLen：securityAlgorithm = [14+ssidLen]（片内[3]）
   *     片4(4B) 起点 15+ssidLen：keyLen = [18+ssidLen]（片内[3]）
   *     片5 起点 19+ssidLen：password = [19+ssidLen .. +keyLen)
   *
   * ⚠️ 各片前几字节的 TLV 布局静态源码无法 100% 锁定，需真机 raw 核对：日志 STORED_CRED
   *    打印整帧 + 各字段，若 ssid/密码不符，按 raw 调整下方偏移常量即可。
   */
  async getStoredNetworkCredential(): Promise<StoredNetworkCredential> {
    const fail: StoredNetworkCredential = { ok: false, ssid: '', securityAlgorithm: -1, password: '' };
    const resp = await this.transact(REQ_NETWORK_INFO, 10, 2500);
    if (!this.isSuccess(resp) || resp.length < 10) {
      DebugLog.log(TAG, `STORED_CRED fail ok=${this.isSuccess(resp)} len=${resp.length} raw=${this.toHex(resp)}`);
      return fail;
    }
    const ssidLen: number = resp[9] & 0xFF;
    if (ssidLen < 1 || ssidLen > 32 || resp.length < 11 + ssidLen) {
      DebugLog.log(TAG, `STORED_CRED bad ssidLen=${ssidLen} len=${resp.length} raw=${this.toHex(resp)}`);
      return fail;
    }
    // 片2：SSID（遇 0xFF/0x00 提前结束）
    let ssid: string = '';
    for (let i = 0; i < ssidLen; i++) {
      const c: number = resp[10 + i] & 0xFF;
      if (c === 0xFF || c === 0) {
        break;
      }
      ssid += String.fromCharCode(c);
    }
    // 片2 末字节 0xFF → 无密码，直接完成（源码 Step_Complete）
    const flag: number = resp[10 + ssidLen] & 0xFF;
    if (flag === 0xFF) {
      DebugLog.log(TAG, `STORED_CRED raw=${this.toHex(resp)} ssid="${ssid}" noPassword flag=ff`);
      return { ok: ssid.length > 0, ssid: ssid, securityAlgorithm: -1, password: '' };
    }
    // 有密码：片3 算法 / 片4 密码长度 / 片5 密码
    const algOff: number = 14 + ssidLen;
    const keyLenOff: number = 18 + ssidLen;
    const pwdOff: number = 19 + ssidLen;
    let algorithm: number = -1;
    let password: string = '';
    if (resp.length > keyLenOff) {
      algorithm = resp[algOff] & 0xFF;
      const keyLen: number = resp[keyLenOff] & 0xFF;
      if (keyLen >= 1 && keyLen <= 64 && resp.length >= pwdOff + keyLen) {
        for (let i = 0; i < keyLen; i++) {
          const c: number = resp[pwdOff + i] & 0xFF;
          if (c === 0xFF || c === 0) {
            break;
          }
          password += String.fromCharCode(c);
        }
      }
      // 密码不明文入日志，只打印长度（raw 十六进制已用于偏移核对）
      DebugLog.log(TAG, `STORED_CRED raw=${this.toHex(resp)} ssid="${ssid}" alg=${algorithm} keyLen=${keyLen} pwdLen=${password.length}`);
    } else {
      DebugLog.log(TAG, `STORED_CRED raw=${this.toHex(resp)} ssid="${ssid}" short-for-key len=${resp.length}`);
    }
    return { ok: ssid.length > 0, ssid: ssid, securityAlgorithm: algorithm, password: password };
  }

  /**
   * 从打印机读回「当前网络配置」：连接模式 + 当前连接 SSID。
   * 对齐源码 HitiPPR_GetWifiConfig.GetNetworkInfo（case4-6）：
   *   请求 Get_NetWork_Current_Config_Request（00 09 80 00 07 01 FF 02）；
   *   case6 m_iCnnectionMode = payload[3]（1=Infra路由 / 0=AP直连，同 SetWifiModeSetting 常量）；
   *   case6 ssidLen = payload[7]，SSID = 其后 ssidLen 字节。
   * 鸿蒙 transact 收整帧，源码 payload 下标 +7 → 整帧[10]=模式、整帧[14]=SSID长度、整帧[15..]=SSID。
   * 这是修复「家用网关恰为 192.168.5.1 时网段误判」的关键：直接问打印机，不依赖手机 IP。
   * ⚠️ 偏移基于已实测的 +7 先例与源码字节布局推断，需本次真机日志（raw）核对：
   *    当前机器为路由模式，mode 应为 1；若不符据 raw 调 offset 即可。
   */
  async getCurrentNetworkMode(): Promise<CurrentNetworkMode> {
    const result: CurrentNetworkMode = { mode: -1, ssid: '' };
    const resp = await this.transact(REQ_NETWORK_CURRENT_CONFIG, 7, 2000);
    if (resp.length < 11 || !this.isSuccess(resp)) {
      DebugLog.log(TAG, `NET_MODE_READ fail ok=${this.isSuccess(resp)} len=${resp.length} raw=${this.toHex(resp)}`);
      return result;
    }
    const mode: number = resp[10] & 0xFF;
    // 只接受 0/1，其余视为解析失败，避免错误偏移导致误判开关。
    result.mode = (mode === 0 || mode === 1) ? mode : -1;
    // SSID 长度在整帧[14]，内容从[15]起；长度做边界钳制防止越界。
    if (resp.length > 14) {
      const ssidLen: number = resp[14] & 0xFF;
      if (ssidLen > 0 && resp.length >= 15 + ssidLen) {
        let s: string = '';
        for (let i = 0; i < ssidLen; i++) {
          const c: number = resp[15 + i] & 0xFF;
          if (c === 0xFF || c === 0) {
            break;
          }
          s += String.fromCharCode(c);
        }
        result.ssid = s;
      }
    }
    DebugLog.log(TAG, `NET_MODE_READ raw=${this.toHex(resp)} mode=${result.mode} ssid="${result.ssid}"`);
    return result;
  }

  /**
   * 组装带 SSID/密码的网络设置报文（第 11 字节 mode 决定命令语义）。
   * 依据 HitiPPR_PrinterCommandNew.java:199-255 与 HitiPPR_PrinterCommand.java:1070-1120：
   *   mode=1 → Configure_Infra_NetWork_Setting_Request(1, ssid, pwd)：切 Infra，连家里路由器
   *   mode=0 → Configure_NetWork_Setting_Request(ssid, pwd)：修改打印机自身热点 SSID/密码
   * 报文: 00 09 80 00 07 02 01 08 01 01 <mode> 07 08 02 <len> <SSID> [01 08 03 01 00 08 08 04 <len> <PWD>] FF
   */
  private async writeNetworkSetting(mode: number, ssid: string, password: string): Promise<boolean> {
    const req: number[] = [0x00, 0x09, 0x80, 0x00, 0x07, 0x02, 0x01, 0x08, 0x01, 0x01, mode & 0xFF,
      0x07, 0x08, 0x02, ssid.length & 0xFF];
    for (let i = 0; i < ssid.length; i++) {
      req.push(ssid.charCodeAt(i) & 0xFF);
    }
    if (password.length > 0) {
      req.push(0x01, 0x08, 0x03, 0x01, 0x00, 0x08, 0x08, 0x04, password.length & 0xFF);
      for (let i = 0; i < password.length; i++) {
        req.push(password.charCodeAt(i) & 0xFF);
      }
    }
    req.push(0xFF);
    // 切网命令（Infra/AP）：启用断链快照——打印机切网时会先回成功帧再主动 close socket，
    // 普通事务会被 close 回调清空 buffer 而误判失败；快照保留切面应答供成功判定。
    const resp = await this.transact(req, 7, 10000, false, true);
    const ok = this.isSuccess(resp);
    DebugLog.log(TAG, `NETWORK_SETTING mode=${mode} ssid="${ssid}" pwdLen=${password.length} result ok=${ok}`);
    // 切到 Infra（mode=1）成功后，打印机将离开自身热点，手机 IP 需十几秒才切到家里 WiFi。
    // 这段空档内守护层若对旧网关 192.168.5.1 重连会 AUTH 失败 + 6.5s 硬超时残留，
    // 甚至误判掉线。开启抑制窗口，等 Index 收到 wifiConnectionChange 连上新网后清除。
    if (ok && mode === 1) {
      this.suppressLegacyGateway();
    }
    return ok;
  }

  /** 开启路由模式：Configure_Infra_NetWork_Setting_Request(1, ssid, pwd)（mode 必须为 1） */
  async configureNetwork(ssid: string, password: string): Promise<boolean> {
    return this.writeNetworkSetting(1, ssid, password);
  }

  /**
   * 修改打印机自身热点的 SSID/密码：Configure_NetWork_Setting_Request(ssid, pwd)（mode=0）。
   * 对应 WifiSettingsActivity.onClick → PHPrinterManager.modifyPrinterSecurityInfo
   * → PrintCommand.setSecurityInfo(job) → HitiPPR_SetWifiSetting（:319-324）。
   * 注意与 configureApMode() 不同：本命令**带** SSID/密码，configureApMode 不带。
   */
  async modifyPrinterSecurityInfo(ssid: string, password: string): Promise<boolean> {
    return this.writeNetworkSetting(0, ssid, password);
  }

  /**
   * 关闭路由模式、切回 AP：Configure_AP_NetWork_Setting_Request(0)
   * (HitiPPR_PrinterCommandNew.java:257-259: byte[]{0,9,0x80,0,7,2,1,8,1,1,0,0xFF})。
   * 对应 RouteSettingsActivity.onClick 里 !routeSetting.isChecked() → closeInfraMode → setWifiMode(job,0)。
   * 该命令**不带** SSID/密码，作用是把打印机切回自身热点，并非「关闭热点」。
   */
  async configureApMode(): Promise<boolean> {
    const req: number[] = [0x00, 0x09, 0x80, 0x00, 0x07, 0x02, 0x01, 0x08, 0x01, 0x01, 0x00, 0xFF];
    const resp = await this.transact(req, 7, 5000);
    const ok = this.isSuccess(resp);
    DebugLog.log(TAG, `CONFIGURE_AP (disable router) result ok=${ok}`);
    return ok;
  }

  /** 关闭路由器模式（源码 RouteSettingsActivity 关：setWifiMode(job, 0) → Configure_AP(0)） */
  async disableRouterMode(): Promise<boolean> {
    return this.configureApMode();
  }

  /** 开启路由器模式并下发家里路由器 SSID/密码（源码 Configure_Infra_NetWork_Setting_Request(1, ssid, pwd)） */
  async enableRouterMode(ssid: string, password: string): Promise<boolean> {
    return this.configureNetwork(ssid, password);
  }

  // ---------------- 打印完成检测 ----------------

  /**
   * 按机型换算"每张照片占几帧"，对齐安卓 GetPrinterPageNumber()
   * (HitiPPR_PrinterCommand.java:1181-1202)：
   *   - P310W(050a) / P461(0509) / P462(5013)：每张 4 帧（帧数/4 = 页数）
   *   - P231(0504) / P232(0507) / P520L(0502) / P750L(0501)：每张 1 帧（帧数即页数）
   *   - 未知机型：本应用绑定小俏印 P462（PHPrinterManager.java:80、PrintActivity.java:686），
   *     回退 4 帧。
   * 兼容机型名字符串（含 "P462"）与数字码（"5013"/"050a"）两种返回格式。
   */
  private framesPerPhotoFor(productId: string): number {
    const id: string = (productId || '').toUpperCase();
    // 每张 1 帧的机型
    if (id.includes('P231') || id.includes('P232') || id.includes('P520L') || id.includes('P750L') ||
        id.includes('0504') || id.includes('0507') || id.includes('0502') || id.includes('0501')) {
      return 1;
    }
    // 每张 4 帧的机型（P462 小俏印为本机默认）
    if (id.includes('P310W') || id.includes('P461') || id.includes('P462') ||
        id.includes('050A') || id.includes('0509') || id.includes('5013')) {
      return 4;
    }
    return FRAMES_PER_PHOTO; // 未知机型回退 4
  }

  /**
   * 从打印中读到的 STATUS 判断是否含致命错误，返回源码错误文案或空串。
   * 对齐源码 HitiPPR_CheckPrintComplete case10：读到 errorDescription（4 位错误码）
   * → SetErrorMSG → Step_CheckPrintCompleteErrorDueToPrinter 立即中止。
   * 纯函数（无 this/无 IO）便于 protocol_test.js 提取执行、用真机错误帧做值断言。
   */
  private printProgressError(st: PrinterStatus): string {
    if (!st.ok) {
      return st.errorText.length > 0 ? st.errorText : PrinterText.CONNECT;
    }
    if (st.errorDesc.length === 4) {
      return st.errorText;
    }
    return '';
  }

  /**
   * 轮询打印帧数直到达到目标张数。
   * 帧数机制：已打印 = (当前帧 - 起始帧) / 每张帧数，每张帧数由机型决定（见 framesPerPhotoFor）。
   * 打印中定期查状态（对齐源码 CheckPrintComplete 每轮帧查询都跟 STATUS），
   * 及时判出色带耗尽/卡纸/缺纸，避免手动刷新才知道。
   *
   * @param total 期望打印张数
   * @param onProgress 进度回调
   * @param framesPerPhoto 每张照片帧数（按机型换算；默认 FRAMES_PER_PHOTO）
   */
  async waitForPrintComplete(total: number, onProgress: (p: PrintProgress) => void,
                             framesPerPhoto: number = FRAMES_PER_PHOTO): Promise<PrintProgress> {
    const maxWaitMs = 1000 * 60 * 10;
    const start = Date.now();
    let initFrame = -1;
    let lastFrame = -1;
    let stall = 0;
    let printed = 0;
    let loopCount = 0;
    DebugLog.log(TAG, `WAIT_PRINT start total=${total} framesPerPhoto=${framesPerPhoto}`);
    let frameNoRespLogged: boolean = false;

    while (Date.now() - start < maxWaitMs) {
      loopCount++;
      const frame = await this.getPrintFrame();
      if (frame >= 0) {
        frameNoRespLogged = false;
        if (initFrame < 0) {
          initFrame = frame;
          lastFrame = frame;
          DebugLog.log(TAG, `FRAME init=${frame} framesPerPhoto=${framesPerPhoto}`);
        }
        if (frame === lastFrame) {
          stall++;
        } else {
          stall = 0;
          lastFrame = frame;
        }
        const delta = frame - initFrame;
        printed = delta > 0 ? Math.floor(delta / framesPerPhoto) : 0;
        if (printed > total) {
          printed = total;
        }
        // 只在帧变化 / 每 8 轮（约 12s）打一次，既能看进度又不刷屏
        if (stall === 0 || stall % 8 === 0) {
          DebugLog.log(TAG, `FRAME frame=${frame} delta=${delta} printed=${printed}/${total} fpp=${framesPerPhoto} stall=${stall}`);
        }
        const p: PrintProgress = { printed: printed, total: total, done: printed >= total, error: '' };
        onProgress(p);
        if (p.done) {
          DebugLog.log(TAG, `WAIT_PRINT done printed=${printed}/${total} cost=${Date.now() - start}ms`);
          return p;
        }
        // 打印中定期查状态判错。源码 HitiPPR_CheckPrintComplete 每轮帧查询后都跟一次
        // GetPrinterStatus（case7→case192），读到 errorDescription（0300 色带耗尽等）立即中止。
        // 鸿蒙旧实现要 stall>=12（约18秒）才查一次，真机上打印机已色带耗尽却要等用户
        // 手动刷新才知道。改为：① 每 3 轮查一次（约4.5秒，覆盖"帧仍在推进就色带耗尽"）；
        // ② 帧停滞达 2 轮（约3秒）立即查（覆盖"色带耗尽导致帧不动"）。
        // 比源码每轮都查略省，实时性从 18s 提到 3~4.5s，且都走 withLock 不争用 socket。
        if (loopCount % 3 === 0 || stall === 2) {
          const st = await this.getPrinterStatus();
          DebugLog.log(TAG, `WAIT_PRINT loop=${loopCount} stall=${stall} status ok=${st.ok} code=${st.statusCode} desc=${st.errorDesc}`);
          const err: string = this.printProgressError(st);
          if (err.length > 0) {
            DebugLog.log(TAG, `WAIT_PRINT abort: printer error desc=${st.errorDesc} text=${err}`);
            return { printed: printed, total: total, done: false, error: err };
          }
        }
      } else if (!frameNoRespLogged) {
        // getPrintFrame 返回 -1：记录一次，避免完全静默
        DebugLog.log(TAG, `FRAME no response (frame=-1)`);
        frameNoRespLogged = true;
      }
      await sleep(1500);
    }
    DebugLog.log(TAG, `WAIT_PRINT timeout printed=${printed}/${total} cost=${Date.now() - start}ms`);
    // 超时：安卓 GetErrorMSGTimeOut() = ERROR_PRINTER_TIMEOUT
    return { printed: printed, total: total, done: printed >= total, error: PrinterText.TIMEOUT };
  }

  /**
   * 批量打印：逐张发送并等待完成，进度按张数累加。
   * images 里每项是一张已编码好的 JPEG。
   */
  async printBatch(printer: FoundPrinter, images: Uint8Array[], baseOpt: PrintJobOptions,
                   onProgress: (p: PrintProgress) => void): Promise<PrintProgress> {
    const total = images.length;
    if (!(await this.openSession(printer))) {
      return { printed: 0, total: total, done: false, error: PrinterText.CONNECT };
    }
    // 对齐安卓：机型在初始化阶段读一次并缓存，按机型换算每张帧数（GetPrinterPageNumber）。
    const productId: string = await this.getProductId();
    const framesPerPhoto: number = this.framesPerPhotoFor(productId);
    DebugLog.log(TAG, `PRINT productId=${productId} framesPerPhoto=${framesPerPhoto}`);
    let doneCount = 0;
    for (let i = 0; i < images.length; i++) {
      const opt = new PrintJobOptions();
      opt.copies = baseOpt.copies;
      opt.bFrmt = baseOpt.bFrmt;
      opt.bQlty = baseOpt.bQlty;
      opt.bType = baseOpt.bType;
      opt.bMSize = baseOpt.bMSize;
      opt.bPrintLayout = baseOpt.bPrintLayout;
      opt.bTxtr = baseOpt.bTxtr;
      opt.boDuplex = baseOpt.boDuplex;
      opt.boMaskColor = baseOpt.boMaskColor;
      opt.bSharpen = baseOpt.bSharpen;

      const ok = await this.sendPrintJob(printer, images[i], opt);
      if (!ok) {
        // 失败原因透传 sendPrintJob 记录的源码文案（lastPrintError），不臆造"第 N 张失败"
        return { printed: doneCount, total: total * baseOpt.copies, done: false,
          error: this.lastPrintError.length > 0 ? this.lastPrintError : PrinterText.CONNECT };
      }
      const result = await this.waitForPrintComplete(baseOpt.copies, (p: PrintProgress) => {
        const overall: PrintProgress = {
          printed: doneCount + p.printed,
          total: total * baseOpt.copies,
          done: false,
          error: ''
        };
        onProgress(overall);
      }, framesPerPhoto);
      if (result.error.length > 0 && !result.done) {
        return { printed: doneCount + result.printed, total: total * baseOpt.copies, done: false, error: result.error };
      }
      doneCount += baseOpt.copies;
      const step: PrintProgress = { printed: doneCount, total: total * baseOpt.copies, done: false, error: '' };
      onProgress(step);
    }
    return { printed: total * baseOpt.copies, total: total * baseOpt.copies, done: true, error: '' };
  }

  // ---------------- 机型 / 能力 ----------------

  /**
   * 机型码字节映射，逐字对齐源码 GetWirelessType(bArr, i)
   * (HitiPPR_PrinterCommand.java:1152-1179) 与 WirelessType 常量：
   *   05 04=P231, 05 07=P232, 05 02=P520L, 05 0A=P310W,
   *   05 01=P750L, 05 09=P461, 00 0F=P530D, 50 13=P462。
   * 返回源码机型码字符串（如 "5013"），未匹配返回空串。
   * 纯函数（无 this/无 IO）便于 protocol_test.js 从源码提取执行。
   */
  private getWirelessType(hi: number, lo: number): string {
    const b: number = hi & 0xFF;
    const b2: number = lo & 0xFF;
    if (b === 0x05 && b2 === 0x04) { return '0504'; }
    if (b === 0x05 && b2 === 0x07) { return '0507'; }
    if (b === 0x05 && b2 === 0x02) { return '0502'; }
    if (b === 0x05 && b2 === 0x0A) { return '050a'; }
    if (b === 0x05 && b2 === 0x01) { return '0501'; }
    if (b === 0x05 && b2 === 0x09) { return '0509'; }
    if (b === 0x00 && b2 === 0x0F) { return '000F'; }
    if (b === 0x50 && b2 === 0x13) { return '5013'; }
    return '';
  }

  /**
   * 从 Get_Product_ID 应答整帧解析机型码，纯函数便于单测。
   *
   * 【偏移基准 —— 0.0.73 修复】源码 HitiPPR_GetPrinterInfo.java:109-110 在
   * Step_GetProductIDResponseSuccess 里调 GetWirelessType(m_lpReadData, 3)，
   * 即机型码在「6 字节 payload」的 [3]、[4] 两字节。鸿蒙 transact 返回
   * 「7 字节应答头 + payload」整帧，payload 起点 = 整帧[7]，故机型码在整帧[10]、[11]。
   * 真机 raw=00 09 40 00 01 01 02 01 01 02 50 13 ff → 整帧[10]=0x50 [11]=0x13 = P462。
   * 旧实现 byteToInt(resp,6,2) 读的是应答头 [6]=0x02 [7]=0x01=513（错误机型码）；
   * 因 P462 每张 4 帧与默认回退相同才未暴露，换 1 帧机型（P520L/P750L）会算错打印进度。
   *
   * @returns 源码机型码字符串（如 "5013"）；未识别返回空串，由调用方降级兼容解析。
   */
  private parseProductId(resp: number[]): string {
    if (resp.length < 12 || !this.isSuccess(resp)) {
      return '';
    }
    return this.getWirelessType(resp[10], resp[11]);
  }

  /** 读取机型 ID（对应 Get_Product_ID_Request，响应含机型字符串或编号） */
  async getProductId(): Promise<string> {
    const resp = await this.transact(REQ_PRODUCT_ID, 7, 2000);
    if (resp.length < 7 || !this.isSuccess(resp)) {
      DebugLog.log(TAG, `PRODUCT_ID fail len=${resp.length} raw=${this.toHex(resp)}`);
      return '';
    }
    // 主路径：严格对齐源码 GetWirelessType(payload,3)（+7 头偏移 → 整帧[10]/[11]）
    const productId: string = this.parseProductId(resp);
    if (productId.length > 0) {
      DebugLog.log(TAG, `PRODUCT_ID type=${productId} raw=${this.toHex(resp)}`);
      return productId;
    }
    // 降级兼容：部分固件可能返回 ASCII 机型名或纯数值码（保留历史行为）
    const strings = this.extractAsciiStrings(resp);
    if (strings.length > 0) {
      DebugLog.log(TAG, `PRODUCT_ID ascii=${strings[0]} raw=${this.toHex(resp)}`);
      return strings[0];
    }
    if (resp.length >= 10) {
      const v: number = this.byteToInt(resp, 6, 2);
      if (v > 0) {
        DebugLog.log(TAG, `PRODUCT_ID code=${v} raw=${this.toHex(resp)}`);
        return `${v}`;
      }
    }
    DebugLog.log(TAG, `PRODUCT_ID empty raw=${this.toHex(resp)}`);
    return '';
  }

  /** 读取能力集原始字节（用于判断是否支持内置相册/双面等） */
  async getCapabilities(): Promise<number[]> {
    const resp = await this.transact(REQ_CAPABILITIES, 7, 2000);
    DebugLog.log(TAG, `CAPABILITIES len=${resp.length} raw=${this.toHex(resp)}`);
    return resp;
  }

  /**
   * 查询作业状态（对应 Get_Job_Status：00 09 80 00 03 01 03 02 01 04 <jobId> FF）。
   * 返回原始响应，供诊断使用；状态字节布局在不同固件上有差异，不做强制解释。
   */
  async getJobStatus(jobId: number): Promise<number[]> {
    const req: number[] = [0x00, 0x09, 0x80, 0x00, 0x03, 0x01, 0x03, 0x02, 0x01, 0x04,
      (jobId >>> 24) & 0xFF, (jobId >>> 16) & 0xFF, (jobId >>> 8) & 0xFF, jobId & 0xFF, 0xFF];
    const resp = await this.transact(req, 7, 2000);
    DebugLog.log(TAG, `GET_JOB_STATUS jobId=${jobId} len=${resp.length} raw=${this.toHex(resp)}`);
    return resp;
  }

  // ---------------- 内置存储（Albums）----------------
  //
  // 严格对齐反编译源码 com.hiti.printerprotocol.request 下 6 个状态机：
  //   HitiPPR_GetStorageId / GetAlbumMeta / GetAlbumData / GetThumbMeta /
  //   GetThumbData / GetImageData，及通用请求族 HitiPPR_PrinterCommandNew.java:17-51。
  // 全部使用源码真实字节（组 0x08），整数大端（ByteConvertUtility.ByteToInt/IntToByte:17-31）。
  // 源码每次 PrepareReadBuff(len,0,...) 从 m_lpReadData[0] 重读：首段是 7 字节应答头，
  // 后续段是紧随其后无新头的 payload；鸿蒙 transact 一次收整帧，故
  // 源码 m_lpReadData[k] ↔ 鸿蒙 resp[7+k]（+7 偏移，与已真机验证的自动关机偏移一致）。
  //
  // 对象句柄链（源码语义）：storageId(4B) → albumId(4B) → photoId(4B) → 缩略图/原图。
  // 兼容鸿蒙对外接口：AlbumImage.index 承载 photoId 句柄，storageId/albumId 以 4 字节
  // 数组形式在 getAlbumMeta→getAlbumData→getThumb*/getImageData 调用链间用实例字段传递。
  // 功能仅带屏/带卡机型支持；一代 P462 无内置存储，返回空结果由 UI 提示不支持。

  /** 大端 int → 4 字节（对齐 ByteConvertUtility.IntToByte:25-31） */
  private intToBytes4(v: number): number[] {
    return [(v >>> 24) & 0xFF, (v >>> 16) & 0xFF, (v >>> 8) & 0xFF, v & 0xFF];
  }

  /** 通用存储/对象请求构造：00 09 80 00 08 <sub> <tlv...> FF */
  private buildAlbumRequest(sub: number, tlv: number[]): number[] {
    const req: number[] = [0x00, 0x09, 0x80, 0x00, ALBUM_GRP, sub];
    for (const b of tlv) {
      req.push(b & 0xFF);
    }
    req.push(0xFF);
    return req;
  }

  /** Get_Storage_Id_Request (PrinterCommandNew.java:25-27)：00 09 80 00 08 01 FF */
  private albumGetStorageIdReq(): number[] {
    return this.buildAlbumRequest(0x01, []);
  }

  /**
   * Get_Object_Handle_Request (:29-31)：
   *   00 09 80 00 08 04 | 3 9 1 4 <sid4> | 2 9 4 2 <type2> | 3 9 2 4 <id4> | FF
   */
  private albumObjectHandleReq(sid: number[], id: number[], type: number[]): number[] {
    return this.buildAlbumRequest(0x04,
      [...ALBUM_OBJ_TAG_SID, ...sid, 0x02, 0x09, 0x04, 0x02, ...type, ...ALBUM_OBJ_TAG_ID, ...id]);
  }

  /** Get_Object_Number_Request (:37-39)：sub=03，带类型标签 */
  private albumObjectNumberReq(sid: number[], id: number[], type: number[]): number[] {
    return this.buildAlbumRequest(0x03,
      [...ALBUM_OBJ_TAG_SID, ...sid, 0x02, 0x09, 0x04, 0x02, ...type, ...ALBUM_OBJ_TAG_ID, ...id]);
  }

  /** Get_Object_Info/Thumbnail/Object_Request (:41-51)：sub=05/07/06，sid + 对象ID */
  private albumObjectByIdReq(sub: number, sid: number[], objId: number[]): number[] {
    return this.buildAlbumRequest(sub, [...ALBUM_OBJ_TAG_SID, ...sid, ...ALBUM_OBJ_TAG_ID, ...objId]);
  }

  /** Get_Storage_Info_Request (:17-19)：00 09 80 00 08 02 3 9 1 4 <sid4> FF */
  private albumStorageInfoReq(sid: number[]): number[] {
    return this.buildAlbumRequest(0x02, [...ALBUM_OBJ_TAG_SID, ...sid]);
  }

  // 调用链间传递的 4 字节句柄（源码用 byte[] 存）
  private albumSid: number[] = [];
  private albumId: number[] = [];
  private albumPhotoCount: number = 0;

  /** GetStorageID（HitiPPR_GetStorageId.java:36-42/58-170）：
   *  发 Get_Storage_Id → 应答 payload = [count:4][id0:4][id1:4]...
   *  GetStorageID() 取第 0 个；无存储返回 -1。 */
  async getStorageId(): Promise<number> {
    const resp = await this.transact(this.albumGetStorageIdReq(), 11, 2000);
    if (resp.length < 11 || !this.isSuccess(resp)) {
      DebugLog.log(TAG, `GET_STORAGE_ID fail len=${resp.length}`);
      this.albumSid = [];
      return -1;
    }
    const count: number = this.byteToInt(resp, 7, 4);
    if (count <= 0 || resp.length < 15) {
      DebugLog.log(TAG, `GET_STORAGE_ID count=${count} (no storage)`);
      this.albumSid = [];
      return -1;
    }
    const sid: number = this.byteToInt(resp, 11, 4); // 第 0 个 storageId（源码取 list[0]）
    this.albumSid = this.intToBytes4(sid);
    DebugLog.log(TAG, `GET_STORAGE_ID count=${count} sid=${sid}`);
    return sid;
  }

  /** GetAlbumMeta（HitiPPR_GetAlbumMeta.java:76-306）+ GetAlbumData 的照片计数部分：
   *  ① Get_Object_Handle(sid, ALL_ID, {48,2}) 取 albumId 列表（m_AlbumIdNum=ByteToInt(payload,0,4)，
   *     albumId 列表紧随其后每个 4 字节）；取第 0 个 albumId 存实例字段。
   *  ② Get_Object_Number(sid, albumId, {56,1}) 取该相册照片数 m_iNumOfPhotoId=ByteToInt(payload,3,4)。
   *  count 返回照片数（保持鸿蒙原接口语义：PrintAlbumPage 用它作为拉取上限）。 */
  async getAlbumMeta(storageId: number): Promise<AlbumMeta> {
    const meta: AlbumMeta = { ok: false, storageId: storageId, count: 0, raw: [] };
    if (this.albumSid.length !== 4) {
      this.albumSid = this.intToBytes4(storageId);
    }
    const req = this.albumObjectHandleReq(this.albumSid, ALBUM_ALL_ID, ALBUM_OBJ_ALBUM);
    const resp = await this.transact(req, 11, 3000);
    meta.raw = resp;
    if (resp.length < 11 || !this.isSuccess(resp)) {
      DebugLog.log(TAG, `GET_ALBUM_META handle fail len=${resp.length}`);
      return meta;
    }
    const albumNum: number = this.byteToInt(resp, 7, 4); // m_AlbumIdNum
    if (albumNum <= 0 || resp.length < 15) {
      DebugLog.log(TAG, `GET_ALBUM_META albumNum=${albumNum} (no album)`);
      return meta;
    }
    const firstAlbum: number = this.byteToInt(resp, 11, 4);
    this.albumId = this.intToBytes4(firstAlbum);

    // ② 照片数：Get_Object_Number(sid, albumId, {56,1}) → ByteToInt(payload,3,4)
    const numResp = await this.transact(
      this.albumObjectNumberReq(this.albumSid, this.albumId, ALBUM_OBJ_PHOTO), 12, 3000);
    if (numResp.length < 12 || !this.isSuccess(numResp)) {
      DebugLog.log(TAG, `GET_ALBUM_META number fail len=${numResp.length}`);
      return meta;
    }
    const photoCount: number = this.byteToInt(numResp, 7 + 3, 4);
    this.albumPhotoCount = photoCount > 0 ? photoCount : 0;
    meta.ok = true;
    meta.count = this.albumPhotoCount;
    DebugLog.log(TAG, `GET_ALBUM_META sid=${storageId} albumNum=${albumNum} firstAlbum=${firstAlbum} photoCount=${photoCount}`);
    return meta;
  }

  /** GetAlbumData（HitiPPR_GetAlbumData.java:220-296 + GetThumbMeta.java:112-178）：
   *  源码用 Get_Object_Handle(sid, albumId, {56,1}) 取该相册下的 photoId 列表
   *  （HitiPPR_GetThumbMeta:114，count=ByteToInt(payload,0,4)，其后每个 4 字节一个 photoId），
   *  这是列表中每个 photoId 句柄的真实来源。GetAlbumData 的 Get_Object_Handle_Range 仅取单个
   *  photoId 供缩略图展示，不用于整表；故此处采用前者一次取全部。
   *  返回 AlbumImage[]，index 承载 photoId 句柄以便后续按句柄取图。 */
  async getAlbumData(storageId: number, page: number, count: number): Promise<AlbumImage[]> {
    const list: AlbumImage[] = [];
    if (this.albumSid.length !== 4) {
      this.albumSid = this.intToBytes4(storageId);
    }
    if (this.albumId.length !== 4) {
      return list;
    }
    // Get_Object_Handle(sid, albumId, {56,1}) → photoId 列表
    const resp = await this.transact(
      this.albumObjectHandleReq(this.albumSid, this.albumId, ALBUM_OBJ_PHOTO), 11, 4000);
    if (resp.length < 11 || !this.isSuccess(resp)) {
      DebugLog.log(TAG, `GET_ALBUM_DATA handle fail len=${resp.length}`);
      return list;
    }
    const total: number = this.byteToInt(resp, 7, 4); // count=ByteToInt(payload,0,4)
    if (total <= 0) {
      DebugLog.log(TAG, `GET_ALBUM_DATA total=${total}`);
      return list;
    }
    // photoId 列表紧随 count 之后，每个 4 字节（源码 m_PhotoIdList 解析）
    const want: number = Math.min(Math.max(count, 0), total, 512);
    const start: number = Math.max(page, 0);
    for (let i = start; i < Math.min(want, total); i++) {
      const off: number = 11 + i * 4;
      if (off + 4 > resp.length) {
        break;
      }
      const photoId: number = this.byteToInt(resp, off, 4);
      list.push({ index: photoId, name: `IMG_${i}`, size: 0 });
    }
    DebugLog.log(TAG, `GET_ALBUM_DATA total=${total} got=${list.length}`);
    return list;
  }

  /** GetThumbMeta（HitiPPR_GetThumbData.java case4-6）：
   *  Get_Object_Info(sid, photoId) → size = ByteConvertUtility.getSize(payload)=ByteToInt(payload,4,4)。
   *  返回 0 表示未知大小，调用方用默认 size 兜底。 */
  async getThumbMeta(storageId: number, index: number): Promise<number> {
    if (this.albumSid.length !== 4) {
      this.albumSid = this.intToBytes4(storageId);
    }
    const photoId: number[] = this.intToBytes4(index);
    const resp = await this.transact(
      this.albumObjectByIdReq(0x05, this.albumSid, photoId), 12, 3000);
    if (resp.length < 12 || !this.isSuccess(resp)) {
      DebugLog.log(TAG, `GET_THUMB_META fail len=${resp.length}`);
      return 0;
    }
    // getSize(bArr) = ByteToInt(copyOfRange(bArr,4,8),0,4) → payload[4..8] → resp[11..15]
    const size: number = this.byteToInt(resp, 7 + 4, 4);
    DebugLog.log(TAG, `GET_THUMB_META index=${index} size=${size}`);
    return size;
  }

  /** GetThumbData（HitiPPR_GetThumbData.java:271+）：Get_Thumbnail_Request(sid, photoId) */
  async getThumbData(storageId: number, index: number, size: number): Promise<Uint8Array | undefined> {
    if (this.albumSid.length !== 4) {
      this.albumSid = this.intToBytes4(storageId);
    }
    const photoId: number[] = this.intToBytes4(index);
    const resp = await this.transact(
      this.albumObjectByIdReq(0x07, this.albumSid, photoId), Math.min(size + 32, 60000), 8000);
    const jpeg = this.extractJpeg(resp);
    DebugLog.log(TAG, `GET_THUMB_DATA index=${index} size=${size} got=${jpeg?.length ?? 0}`);
    return jpeg;
  }

  /** GetImageData（HitiPPR_GetImageData.java:127-279）：
   *  Get_Storage_Info(sid) 探活后 Get_Object(sid, photoId)，响应提取 JPEG（SOI…EOI）。 */
  async getImageData(storageId: number, index: number, size: number): Promise<Uint8Array | undefined> {
    if (this.albumSid.length !== 4) {
      this.albumSid = this.intToBytes4(storageId);
    }
    // 源码 case4 先 Get_Storage_Info(sid) 确认存储可读
    const infoResp = await this.transact(this.albumStorageInfoReq(this.albumSid), 7, 3000);
    if (!this.isSuccess(infoResp)) {
      DebugLog.log(TAG, `GET_IMAGE_DATA storage info fail len=${infoResp.length}`);
      return undefined;
    }
    const photoId: number[] = this.intToBytes4(index);
    const resp = await this.transact(
      this.albumObjectByIdReq(0x06, this.albumSid, photoId), Math.min(size + 64, 800000), 25000);
    const jpeg = this.extractJpeg(resp);
    DebugLog.log(TAG, `GET_IMAGE_DATA index=${index} size=${size} got=${jpeg?.length ?? 0}`);
    return jpeg;
  }

  /** 从响应字节中截取 JPEG（SOI … EOI），兼容带报文头的分包数据 */
  private extractJpeg(resp: number[]): Uint8Array | undefined {
    let start: number = -1;
    for (let i = 0; i + 1 < resp.length; i++) {
      if (resp[i] === 0xFF && resp[i + 1] === 0xD8) {
        start = i;
        break;
      }
    }
    if (start < 0) {
      return undefined;
    }
    let end: number = -1;
    for (let i = resp.length - 2; i > start; i--) {
      if (resp[i] === 0xFF && resp[i + 1] === 0xD9) {
        end = i + 2;
        break;
      }
    }
    if (end <= start) {
      return undefined;
    }
    const out = new Uint8Array(end - start);
    for (let i = start; i < end; i++) {
      out[i - start] = resp[i];
    }
    return out;
  }

  // ---------------- 收尾 ----------------

  /**
   * SDK 增强：连接建立后设置 TCP 选项（审查报告 4.2，依据本地 d.ts:2192/1822）。
   * TCPExtraOptions 各字段均为可选，启用 keepAlive + TCPNoDelay。
   * 此为尽力而为（best-effort）优化：某些机型/系统版本可能拒绝个别选项，
   * 失败只记日志，绝不影响已建立的连接与协议流程。
   */
  private async trySetExtraOptions(): Promise<void> {
    const client: socket.TCPSocket | undefined = this.tcpClient;
    if (client === undefined) {
      return;
    }
    try {
      const extraOpts: socket.TCPExtraOptions = {
        keepAlive: true,
        TCPNoDelay: true
      };
      await client.setExtraOptions(extraOpts);
      DebugLog.log(TAG, `setExtraOptions OK keepAlive=true TCPNoDelay=true`);
    } catch (err) {
      DebugLog.log(TAG, `setExtraOptions skip (best-effort) ${JSON.stringify(err)}`);
    }
  }

  close(): void {
    // 自增代数：使当前 socket 的 close/error 回调全部作废，
    // 避免主动关闭（重连、退出、页面切换）被误判为被动掉线。
    this.socketGeneration++;
    try {
      this.tcpClient?.close();
    } catch (_e) {
      // ignore
    }
    this.tcpClient = undefined;
    this.sessionKey = '';
    this.responseBuffer = [];
  }

  /** 停止 mDNS 发现（连接页销毁时调用）。
   *  方案1：这里【不再 close 会话】——TCP 会话是全局单例共享的，
   *  不能随某个页面销毁而断开，否则守护查询会因无会话而误判掉线。
   *  会话只在 App 真正退出（Index.aboutToDisappear）或守护判定掉线时关闭。 */
  stop(): void {
    this.resetDiscovery();
  }

  /**
   * 重置发现结果：停止旧 mDNS 服务并清空去重缓存。
   * 每次发起新一轮搜索前必须调用——曾发现：页面 startScan 只清空 UI 的 printers，
   * 单例 found 仍保留上轮 key，导致第二次搜索时 addPrinter 被去重跳过回调，
   * 已发现设备"再次搜索就消失"。这里让每轮搜索都从干净的缓存重新开始。
   * 注意：不触碰 TCP 会话（方案1 全局共享会话不受页面搜索影响）。
   */
  resetDiscovery(): void {
    for (const svc of this.mdnsServices) {
      try {
        svc.stopSearchingMDNS();
      } catch (_e) {
        // ignore
      }
    }
    this.mdnsServices = [];
    this.found.clear();
    this.mdnsOnFound = undefined;
  }
}

import { mdns, socket } from '@kit.NetworkKit';
import { common } from '@kit.AbilityKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { DebugLog } from './DebugLog';

const TAG: string = 'PrinterDiscovery';
const DOMAIN: number = 0x0000;

// ============ 从富士打印 App v5.36.K01-CN 参考安卓版实现得到的协议常量 ============
const PRINGO_PRINTER_IP: string = '192.168.5.1';   // 直连热点网关
const PRINGO_PRINTER_PORT: number = 54321;          // PPR 协议端口
const SOCKET_TIMEOUT_MS: number = 5000;
const AUTH_KEY: string = 'hiti';                    // 认证秘钥

// 每张照片占用的打印帧数 = HaveSilver(1) + 4。小俏印带银色膜，取 5 帧。
const FRAMES_PER_PHOTO: number = 5;

// mDNS/NSD 服务类型（HiTi 机型 = 小俏印一代）
const SERVICE_TYPES: string[] = [
  '_htipp._tcp.',   // IPP 服务
  '_htconf._tcp.'   // 配置服务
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

/** 内置存储（Albums）相关请求：组 0x04 为数据组，子命令与标签见各方法注释 */
const ALBUM_GROUP: number = 0x04;
const ALBUM_SUB_META: number = 0x01;
const ALBUM_SUB_DATA: number = 0x02;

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
  bQlty: number = 2;
  // 对齐安卓 HitiPPR_SendPhotoPrinbiz / HitiPPR_QuickPrint：
  // 两条打印流程构造 JobInfo 时都把 bType 设为 1（QuickPrint 里 bType=bFrmt=1）。
  // 旧值 2 无源码依据，真机开始作业时返回“参数未被打印机接受”，故改为 1。
  bType: number = 1;
  bMSize: number = 4;       // 4=6寸
  bPrintLayout: number = 0;
  bTxtr: number = 0;
  boDuplex: number = 0;
  boMaskColor: number = 0;
  bSharpen: number = 4;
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
}

/** 打印机信息（来自 Get_Printer_Info 响应） */
export interface PrinterInfo {
  ok: boolean;
  productName: string;
  firmware: string;
  serial: string;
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
  private tcpClient: socket.TCPSocket | undefined = undefined;
  private responseBuffer: number[] = [];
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
   * 事务串行锁。状态轮询（每 4s）与打印流程共用同一实例和 responseBuffer，
   * 若两条异步链交错，会出现"清空—发送—读响应"互相串台。此锁保证任一时刻
   * 只有一个收发事务在跑，responseBuffer 不会被并发清空/读取。
   */
  private txLock: Promise<void> = Promise.resolve();
  /** 最近一次打印失败的具体阶段（供 UI 精确提示，避免笼统的"发送失败"） */
  lastPrintError: string = '';

  // ---------------- 设备发现 ----------------

  /**
   * mDNS 发现（API 10+ 新接口：createDiscoveryService + resolveLocalService）。
   */
  startMdnsDiscovery(context: common.UIAbilityContext, onFound: (printer: FoundPrinter) => void): void {
    for (const type of SERVICE_TYPES) {
      try {
        const svc: mdns.DiscoveryService = mdns.createDiscoveryService(context, type);
        svc.on('serviceFound', (info: mdns.LocalServiceInfo) => {
          mdns.resolveLocalService(context, info).then((resolved: mdns.LocalServiceInfo) => {
            const host: socket.NetAddress | undefined = resolved.host;
            const address: string = host?.address ?? '';
            if (address.length === 0) {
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
            this.addPrinter(printer, onFound);
          }).catch((err: BusinessError) => {
            hilog.error(DOMAIN, TAG, 'resolve failed: %{public}s', JSON.stringify(err));
          });
        });
        svc.on('serviceLost', (info: mdns.LocalServiceInfo) => {
          hilog.info(DOMAIN, TAG, 'service lost: %{public}s', info.serviceName);
        });
        svc.startSearchingMDNS();
        this.mdnsServices.push(svc);
      } catch (err) {
        hilog.error(DOMAIN, TAG, 'mdns start failed: %{public}s', JSON.stringify(err));
      }
    }
  }

  /** 直连热点模式：网关固定 192.168.5.1:54321。
   *  必须先真实 TCP 探测可达才加入列表——之前无条件加入会显示一个根本不存在的
   *  "幽灵打印机"，点了连不上却把全局 isConnected 置成 true。现改为探测后上报。 */
  async probeDirectPrinter(onFound: (printer: FoundPrinter) => void): Promise<boolean> {
    const reachable: boolean = await this.probe(PRINGO_PRINTER_IP, PRINGO_PRINTER_PORT);
    if (!reachable) {
      hilog.info(DOMAIN, TAG, 'probeDirectPrinter: 192.168.5.1 not reachable, skip');
      return false;
    }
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
    const key: string = `${host}:${port}`;
    if (this.tcpClient === undefined || this.sessionKey !== key) {
      DebugLog.log(TAG, `guard queryStatus no shared session for ${key} (session=${this.sessionKey})`);
      return false;
    }
    const st: PrinterStatus = await this.getPrinterStatus();
    DebugLog.log(TAG, `guard queryStatus ok=${st.ok} code=${st.statusCode} text=${st.errorText} (shared)`);
    return st.ok;
  }

  /** 方案2：注册 socket 被动断链回调（close/error）。守护据此立即复查，而非只靠 3 秒轮询。 */
  setLinkLostCallback(cb: (() => void) | undefined): void {
    this.linkLostCallback = cb;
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

  private async connect(host: string, port: number): Promise<boolean> {
    try {
      this.tcpClient = socket.constructTCPSocketInstance();
      const gen: number = ++this.socketGeneration;
      this.responseBuffer = [];
      this.tcpClient.on('message', (msg: socket.SocketMessageInfo) => {
        const bytes = new Uint8Array(msg.message);
        for (let i = 0; i < bytes.length; i++) {
          this.responseBuffer.push(bytes[i]);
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
      await this.tcpClient.connect(opts);
      DebugLog.log(TAG, `connect OK ${host}:${port}`);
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

  private async send(data: number[]): Promise<void> {
    if (!this.tcpClient) {
      return;
    }
    const buf = new ArrayBuffer(data.length);
    const view = new Uint8Array(buf);
    for (let i = 0; i < data.length; i++) {
      view[i] = data[i] & 0xFF;
    }
    const opts: socket.TCPSendOptions = { data: buf };
    await this.tcpClient.send(opts);
  }

  /**
   * 打开会话：建连 + 认证。已连接同一台设备则复用。
   * 会话保持不关闭，供打印后继续轮询状态。
   */
  async openSession(printer: FoundPrinter): Promise<boolean> {
    const key = `${printer.address}:${printer.port}`;
    if (this.tcpClient !== undefined && this.sessionKey === key) {
      DebugLog.log(TAG, `openSession reuse ${key}`);
      return true;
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
    DebugLog.log(TAG, `openSession OK ${key}`);
    return true;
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
  private async transact(req: number[], minBytes: number, waitMs: number): Promise<number[]> {
    return await this.withLock(async (): Promise<number[]> => {
      this.responseBuffer = [];
      await this.send(req);
      const deadline = Date.now() + waitMs;
      while (this.responseBuffer.length < minBytes && Date.now() < deadline) {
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
      const result: number[] = this.responseBuffer.slice();
      this.responseBuffer = [];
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
      await this.send(req);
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

  /** 创建作业: 00 09 80 00 02 01 FF */
  private async createJob(): Promise<boolean> {
    const resp = await this.transact([0x00, 0x09, 0x80, 0x00, 0x02, 0x01, 0xFF], 4, 3000);
    return this.isSuccess(resp);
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
    // 关键诊断：startJob 失败时记录打印机返回的原始字节（错误码在 resp[2]/resp[3]），
    // 便于定位“参数未被打印机接受”究竟是哪个参数不被接受。
    DebugLog.log(TAG, `START_JOB resp ok=${ok} len=${resp.length} raw=${resp.map((b: number) => (b & 0xFF).toString(16).padStart(2, '0')).join(' ')}`);
    return ok;
  }

  /** 发送数据头（28 字节）+ MaskHeader + 图像数据 */
  private async sendData(imageData: Uint8Array): Promise<boolean> {
    return await this.withLock(async (): Promise<boolean> => {
      const len = imageData.length;
      const req: number[] = [
        0x00, 0x09, 0x80, 0x00, 0x04, 0x03, 0x03, 0x02, 0x01, 0x04,
        (this.jobId >>> 24) & 0xFF, (this.jobId >>> 16) & 0xFF,
        (this.jobId >>> 8) & 0xFF, this.jobId & 0xFF,
        0x01, 0x04, 0x01, 0x01, 0x00, 0x03, 0x04, 0x02, 0x04,
        (len >>> 24) & 0xFF, (len >>> 16) & 0xFF, (len >>> 8) & 0xFF, len & 0xFF, 0xFF
      ];
      this.responseBuffer = [];
      await this.send(req);
      const segLen = len + 9;
      const mask: number[] = [0x01, 0x00, 0x00, 0x00, 0x01,
        (segLen >>> 24) & 0xFF, (segLen >>> 16) & 0xFF, (segLen >>> 8) & 0xFF, segLen & 0xFF];
      await this.send(mask);
      await this.send(Array.from(imageData));
      const start = Date.now();
      while (this.responseBuffer.length < 4 && Date.now() - start < 8000) {
        await sleep(50);
      }
      const resp: number[] = this.responseBuffer.slice();
      this.responseBuffer = [];
      return this.isSuccess(resp);
    });
  }

  /**
   * 发送单张打印任务（完整 PPR 流程），会话保持不关闭。
   * 注意：只负责把数据交给打印机，是否打完需用 waitForPrintComplete 判断。
   */
  async sendPrintJob(printer: FoundPrinter, imageData: Uint8Array, opt: PrintJobOptions): Promise<boolean> {
    hilog.info(DOMAIN, TAG, `sendPrintJob -> ${printer.address}:${printer.port}, ${imageData.length}B`);
    DebugLog.log(TAG, `PRINT job start ${printer.address}:${printer.port} bytes=${imageData.length} copies=${opt.copies}`);
    this.lastPrintError = '';
    if (!(await this.openSession(printer))) {
      this.lastPrintError = '无法连接打印机';
      DebugLog.log(TAG, `PRINT abort: openSession failed`);
      return false;
    }
    if (!(await this.createJob())) {
      this.lastPrintError = '创建打印作业失败';
      hilog.error(DOMAIN, TAG, 'createJob failed');
      DebugLog.log(TAG, `PRINT abort: createJob failed`);
      return false;
    }
    if (!(await this.startJob(imageData.length, opt))) {
      this.lastPrintError = '启动打印作业失败（参数未被打印机接受）';
      hilog.error(DOMAIN, TAG, 'startJob failed');
      DebugLog.log(TAG, `PRINT abort: startJob failed`);
      return false;
    }
    if (!(await this.sendData(imageData))) {
      this.lastPrintError = '图像数据发送失败（连接中断或未收到确认）';
      hilog.error(DOMAIN, TAG, 'sendData failed');
      DebugLog.log(TAG, `PRINT abort: sendData failed`);
      return false;
    }
    DebugLog.log(TAG, `PRINT job sent OK jobId=${this.jobId}`);
    this.jobId++;
    return true;
  }

  // ---------------- 状态查询 ----------------

  /** 查询累计打印帧数（对应 Get_Print_Frame_Request） */
  async getPrintFrame(): Promise<number> {
    const resp = await this.transact(REQ_PRINT_FRAME, 7, 1500);
    if (resp.length < 7) {
      return -1;
    }
    return this.byteToInt(resp, 3, 4);
  }

  /**
   * 查询打印机状态（对应 Get_Printer_Status_Request）。
   * 17 字节响应: [3..5]=状态标志, [10]=状态码(1=空闲), [15]=错误类型, [16]=0xFF 结束。
   */
  async getPrinterStatus(): Promise<PrinterStatus> {
    const st: PrinterStatus = { ok: false, busy: false, statusCode: -1, errorType: -1, errorText: '', battery: -1, rawHex: '' };
    const resp = await this.transact(REQ_PRINTER_STATUS, 7, 1500);
    // 原始响应字节转成十六进制串，供诊断：确认状态码/errorType 的实际字节位置
    st.rawHex = resp.map((b: number) => (b & 0xFF).toString(16).padStart(2, '0')).join(' ');
    if (resp.length < 7) {
      st.errorText = '打印机无响应';
      return st;
    }
    st.ok = this.isSuccess(resp);
    // 关键诊断：把状态响应的全部原始字节 + 成功判定结果落盘。
    // resp[10] 作为状态码是从安卓源码推断的字节位置，反编译里未保留取值调用点；
    // 若真机长期显示"初始化中"，此日志可直接证明原始字节里状态码究竟在哪一位。
    DebugLog.log(TAG, `STATUS resp len=${resp.length} ok=${st.ok} raw=${st.rawHex}`);
    if (!st.ok) {
      st.errorText = '状态查询失败';
      DebugLog.log(TAG, `STATUS not success (期望 resp[2]=40 resp[3]=00)`);
      return st;
    }
    if (resp.length >= 11) {
      st.busy = (resp[3] & 0x80) !== 0;
      st.statusCode = resp[10];
    }
    if (resp.length >= 16) {
      st.errorType = resp[15];
    }
    st.errorText = this.describeStatus(st);
    DebugLog.log(TAG, `STATUS parsed code=${st.statusCode} busy=${st.busy} errorType=${st.errorType} text=${st.errorText}`);
    return st;
  }

  /**
   * 状态描述。
   * 参考安卓版源码 DECOMPILED_SOURCE.txt 的 GetPrinterStatus(byte) 确认状态码只取 0/1/2/3：
   *   0=初始化中, 1=空闲, 2=打印中, 3=已暂停。
   * 早期版本把响应 resp[15] 误当作错误类型(errorType)，正常连接时会误报异常，
   * 但该字节并非错误码（状态枚举里不存在该值），会造成误报。现仅用已确认的状态码判定。
   */
  private describeStatus(st: PrinterStatus): string {
    const code: number = st.statusCode;
    if (code === 0) {
      return '初始化中';
    }
    if (code === 1) {
      return '就绪';
    }
    if (code === 2 || st.busy) {
      return '打印中';
    }
    if (code === 3) {
      return '已暂停';
    }
    // 非 0-3 的未知值：如实标为未知，不再误报为"异常代码"
    return '状态未知';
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
    return info;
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
    if (resp.length < 7) {
      return -1;
    }
    return this.byteToInt(resp, 3, 4);
  }

  /** 执行清洁模式 */
  async runCleanMode(): Promise<boolean> {
    const resp = await this.transact(REQ_CLEAN_MODE, 7, 3000);
    return this.isSuccess(resp);
  }

  /** 卡纸恢复 */
  async recoverPaperJam(): Promise<boolean> {
    const resp = await this.transact(REQ_PAPER_JAM, 7, 3000);
    return this.isSuccess(resp);
  }

  /** 错误恢复 */
  async errorRecovery(): Promise<boolean> {
    const resp = await this.transact(REQ_ERROR_RECOVERY, 7, 3000);
    return this.isSuccess(resp);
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
    return this.isSuccess(resp);
  }

  /** 进入固件升级模式（仅切换状态，实际传输需固件包） */
  async enterFirmwareMode(): Promise<boolean> {
    const resp = await this.transact(REQ_FIRMWARE_MODE, 7, 3000);
    return this.isSuccess(resp);
  }

  /** 读取当前 Wi-Fi 配置（SSID / 密码，响应为 TLV 字符串） */
  async getNetworkInfo(): Promise<string> {
    const resp = await this.transact(REQ_NETWORK_INFO, 7, 2000);
    if (resp.length < 7 || !this.isSuccess(resp)) {
      return '';
    }
    const strings = this.extractAsciiStrings(resp);
    return strings.length > 0 ? strings[0] : '';
  }

  /**
   * 配置路由器 Wi-Fi（对应 Configure_NetWork_Setting_Request）。
   * 报文: 00 09 80 00 07 02 01 08 01 01 00 07 08 02 <len> <SSID> [01 08 03 01 00 08 08 04 <len> <PWD>] FF
   */
  async configureNetwork(ssid: string, password: string): Promise<boolean> {
    const req: number[] = [0x00, 0x09, 0x80, 0x00, 0x07, 0x02, 0x01, 0x08, 0x01, 0x01, 0x00, 0x07, 0x08, 0x02,
      ssid.length & 0xFF];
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
    const resp = await this.transact(req, 7, 10000);
    return this.isSuccess(resp);
  }

  // ---------------- 打印完成检测 ----------------

  /**
   * 轮询打印帧数直到达到目标张数。
   * 帧数机制：每张照片占 FRAMES_PER_PHOTO 帧，已打印 = (当前帧 - 起始帧) / 每张帧数。
   * 连续多次无进展时查一次状态，判断是否缺纸/卡纸/故障。
   *
   * @param total 期望打印张数
   * @param onProgress 进度回调
   */
  async waitForPrintComplete(total: number, onProgress: (p: PrintProgress) => void): Promise<PrintProgress> {
    const maxWaitMs = 1000 * 60 * 10;
    const start = Date.now();
    let initFrame = -1;
    let lastFrame = -1;
    let stall = 0;
    let printed = 0;

    while (Date.now() - start < maxWaitMs) {
      const frame = await this.getPrintFrame();
      if (frame >= 0) {
        if (initFrame < 0) {
          initFrame = frame;
          lastFrame = frame;
        }
        if (frame === lastFrame) {
          stall++;
        } else {
          stall = 0;
          lastFrame = frame;
        }
        const delta = frame - initFrame;
        printed = delta > 0 ? Math.floor(delta / FRAMES_PER_PHOTO) : 0;
        if (printed > total) {
          printed = total;
        }
        const p: PrintProgress = { printed: printed, total: total, done: printed >= total, error: '' };
        onProgress(p);
        if (p.done) {
          return p;
        }
        // 长时间无新帧：查状态，失去响应则中止（不再用臆造的 errorType 误判中止）
        if (stall >= 12) {
          const st = await this.getPrinterStatus();
          if (!st.ok) {
            return { printed: printed, total: total, done: false, error: '打印机失去响应' };
          }
          stall = 0;
        }
      }
      await sleep(1500);
    }
    return { printed: printed, total: total, done: printed >= total, error: '等待打印完成超时' };
  }

  /**
   * 批量打印：逐张发送并等待完成，进度按张数累加。
   * images 里每项是一张已编码好的 JPEG。
   */
  async printBatch(printer: FoundPrinter, images: Uint8Array[], baseOpt: PrintJobOptions,
                   onProgress: (p: PrintProgress) => void): Promise<PrintProgress> {
    const total = images.length;
    if (!(await this.openSession(printer))) {
      return { printed: 0, total: total, done: false, error: '无法连接打印机' };
    }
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
        return { printed: doneCount, total: total * baseOpt.copies, done: false, error: `第 ${i + 1} 张发送失败` };
      }
      const result = await this.waitForPrintComplete(baseOpt.copies, (p: PrintProgress) => {
        const overall: PrintProgress = {
          printed: doneCount + p.printed,
          total: total * baseOpt.copies,
          done: false,
          error: ''
        };
        onProgress(overall);
      });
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

  /** 读取机型 ID（对应 Get_Product_ID_Request，响应含机型字符串或编号） */
  async getProductId(): Promise<string> {
    const resp = await this.transact(REQ_PRODUCT_ID, 7, 2000);
    if (resp.length < 7 || !this.isSuccess(resp)) {
      return '';
    }
    const strings = this.extractAsciiStrings(resp);
    if (strings.length > 0) {
      return strings[0];
    }
    // 纯数值机型码：取响应前 4 字节后的第一个非零值
    if (resp.length >= 10) {
      const v: number = this.byteToInt(resp, 6, 2);
      if (v > 0) {
        return `${v}`;
      }
    }
    return '';
  }

  /** 读取能力集原始字节（用于判断是否支持内置相册/双面等） */
  async getCapabilities(): Promise<number[]> {
    return await this.transact(REQ_CAPABILITIES, 7, 2000);
  }

  /**
   * 查询作业状态（对应 Get_Job_Status：00 09 80 00 03 01 03 02 01 04 <jobId> FF）。
   * 返回原始响应，供诊断使用；状态字节布局在不同固件上有差异，不做强制解释。
   */
  async getJobStatus(jobId: number): Promise<number[]> {
    const req: number[] = [0x00, 0x09, 0x80, 0x00, 0x03, 0x01, 0x03, 0x02, 0x01, 0x04,
      (jobId >>> 24) & 0xFF, (jobId >>> 16) & 0xFF, (jobId >>> 8) & 0xFF, jobId & 0xFF, 0xFF];
    return await this.transact(req, 7, 2000);
  }

  // ---------------- 内置存储（Albums）----------------
  //
  // 原 App 通过 HitiPPR_GetStorageId / GetAlbumMeta / GetAlbumData / GetThumbMeta /
  // GetThumbData / GetImageData 六个请求类浏览打印机内置存储（仅带屏/带卡机型支持）。
  // 这六个类的字节布局未能从参考安卓版源码产物中完整还原（只拿到类名与调用链），
  // 下面按 PPR 的 "00 09 80 00 | 组 04 | 子命令 | FF | TLV" 规范补全，
  // 报文未经真机校验；不支持时所有方法都会安全返回空结果，UI 侧会提示机型不支持。

  /** 组装内置存储请求：00 09 80 00 04 <sub> FF <TLV...> */
  private buildAlbumRequest(sub: number, tags: number[]): number[] {
    const req: number[] = [0x00, 0x09, 0x80, 0x00, ALBUM_GROUP, sub, 0xFF];
    for (const b of tags) {
      req.push(b & 0xFF);
    }
    return req;
  }

  /** Get_StorageId：读取内置存储 ID（标签 01 01 01，与 Get_Product_ID 同构） */
  async getStorageId(): Promise<number> {
    const resp = await this.transact(this.buildAlbumRequest(ALBUM_SUB_META, [0x01, 0x01, 0x01]), 7, 1500);
    if (resp.length < 9 || !this.isSuccess(resp)) {
      return -1;
    }
    return this.byteToInt(resp, 7, 2);
  }

  /** Get_AlbumMeta：读取相册元信息（照片总数）。tags: 01 01 <storageId> 02 01 01 */
  async getAlbumMeta(storageId: number): Promise<AlbumMeta> {
    const meta: AlbumMeta = { ok: false, storageId: storageId, count: 0, raw: [] };
    const req = this.buildAlbumRequest(ALBUM_SUB_META, [0x01, 0x01, storageId & 0xFF, 0x02, 0x01, 0x01]);
    const resp = await this.transact(req, 7, 2000);
    meta.raw = resp;
    if (resp.length < 8 || !this.isSuccess(resp)) {
      return meta;
    }
    meta.ok = true;
    // 计数一般位于标签 02 之后的双字节大端值
    for (let i = 6; i + 3 < resp.length; i++) {
      if (resp[i] === 0x02 && resp[i + 1] === 0x02) {
        meta.count = this.byteToInt(resp, i + 2, 2);
        break;
      }
    }
    if (meta.count === 0 && resp.length >= 12) {
      meta.count = this.byteToInt(resp, 8, 2);
    }
    if (meta.count < 0 || meta.count > 99999) {
      meta.count = 0;
    }
    return meta;
  }

  /** Get_AlbumData：按页读取照片条目（索引/名称/大小）。tags: 01 01 <sid> 02 01 <page> 03 01 <count> */
  async getAlbumData(storageId: number, page: number, count: number): Promise<AlbumImage[]> {
    const req = this.buildAlbumRequest(ALBUM_SUB_DATA,
      [0x01, 0x01, storageId & 0xFF, 0x02, 0x01, page & 0xFF, 0x03, 0x01, count & 0xFF]);
    const resp = await this.transact(req, 7, 3000);
    const list: AlbumImage[] = [];
    if (resp.length < 12 || !this.isSuccess(resp)) {
      return list;
    }
    // TLV 顺序解析：tag 03 = 索引, tag 04 = 大小, tag 05 = 名称(ASCII)
    let i: number = 6;
    let index: number = -1;
    let size: number = 0;
    let name: string = '';
    while (i + 1 < resp.length) {
      const tag: number = resp[i];
      const len: number = resp[i + 1];
      if (len === 0 || i + 2 + len > resp.length) {
        i++;
        continue;
      }
      if (tag === 0x03 && len === 1) {
        index = resp[i + 2];
      } else if (tag === 0x04 && len <= 4) {
        size = this.byteToInt(resp, i + 2, len);
      } else if (tag === 0x05) {
        let s: string = '';
        for (let k = 0; k < len; k++) {
          const b = resp[i + 2 + k];
          if (b >= 0x20 && b <= 0x7E) {
            s += String.fromCharCode(b);
          }
        }
        name = s;
      }
      if (index >= 0 && (size > 0 || name.length > 0)) {
        list.push({ index: index, name: name.length > 0 ? name : `IMG_${index}`, size: size });
        index = -1;
        size = 0;
        name = '';
      }
      i += 2 + len;
    }
    return list;
  }

  /** Get_ThumbMeta：读取缩略图大小（字节） */
  async getThumbMeta(storageId: number, index: number): Promise<number> {
    const req = this.buildAlbumRequest(ALBUM_SUB_META, [0x01, 0x01, storageId & 0xFF, 0x03, 0x01, index & 0xFF]);
    const resp = await this.transact(req, 9, 2000);
    if (resp.length < 10 || !this.isSuccess(resp)) {
      return 0;
    }
    for (let i = 6; i + 4 < resp.length; i++) {
      if (resp[i] === 0x04 && resp[i + 1] === 0x04) {
        return this.byteToInt(resp, i + 2, 4);
      }
    }
    return this.byteToInt(resp, 8, 4);
  }

  /** Get_ThumbData：读取缩略图 JPEG 数据 */
  async getThumbData(storageId: number, index: number, size: number): Promise<Uint8Array | undefined> {
    const req = this.buildAlbumRequest(ALBUM_SUB_DATA,
      [0x01, 0x01, storageId & 0xFF, 0x02, 0x01, 0x01, 0x03, 0x01, index & 0xFF,
        0x04, 0x04, (size >>> 24) & 0xFF, (size >>> 16) & 0xFF, (size >>> 8) & 0xFF, size & 0xFF]);
    const resp = await this.transact(req, Math.min(size + 16, 60000), 6000);
    return this.extractJpeg(resp);
  }

  /** Get_ImageData：读取原图 JPEG 数据 */
  async getImageData(storageId: number, index: number, size: number): Promise<Uint8Array | undefined> {
    const req = this.buildAlbumRequest(ALBUM_SUB_DATA,
      [0x01, 0x01, storageId & 0xFF, 0x02, 0x01, 0x02, 0x03, 0x01, index & 0xFF,
        0x04, 0x04, (size >>> 24) & 0xFF, (size >>> 16) & 0xFF, (size >>> 8) & 0xFF, size & 0xFF]);
    const resp = await this.transact(req, Math.min(size + 16, 800000), 20000);
    return this.extractJpeg(resp);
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
    for (const svc of this.mdnsServices) {
      try {
        svc.stopSearchingMDNS();
      } catch (_e) {
        // ignore
      }
    }
    this.mdnsServices = [];
    this.found.clear();
  }
}

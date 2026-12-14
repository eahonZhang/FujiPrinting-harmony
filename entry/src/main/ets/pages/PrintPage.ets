import { promptAction } from '@kit.ArkUI';
import { FujiLogo } from '../components/BrandLogo';
import { ThemeHelper } from '../utils/ThemeHelper';
import { EditOptions, ImageEditor } from '../utils/ImageEditor';
import { ImageUtil, TargetSize } from '../utils/ImageUtil';
import { FoundPrinter, PrintJobOptions, PrintProgress, PrinterDiscovery, PrinterInfo, PrinterStatus } from '../utils/PrinterDiscovery';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { NavBar } from '../components/NavBar';
import { LiveViewHelper } from '../utils/LiveViewHelper';
import { NotificationHelper } from '../utils/NotificationHelper';
import { DebugLog } from '../utils/DebugLog';
import { PrinterText, isPaperJamError } from '../utils/PrinterErrors';
import { I2Switch } from '../utils/I2Switch';
import { AmbientLight } from '../components/AmbientLight';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { LightStyle } from '../utils/LightStyle';

const TAG: string = 'PrintPage';
const DOMAIN: number = 0x0000;

const MAX_PHOTOS: number = 9;

interface PrintPhoto {
  uri: string;
  origUri: string;
  edited: boolean;
  /** 编辑时已烧录日期水印，打印时不再重复叠加 */
  stamped: boolean;
}

/** OptionChip 按引用传参对象（ArkTS 严格模式要求对象字面量对应显式声明的接口） */
interface OptionChipParams {
  label: string;
  active: boolean;
  onTap: () => void;
}

/** activity_print.xml:53-67 统计行按引用传参（label 固定宽 100dp，value 自适应） */
interface StatRowParams {
  label: string;
  value: string;
}

/**
 * 打印页：相册网格选图 → 逐张编辑 → JPEG 转码 → PPR 批量打印 → 进度轮询。
 */
@Component
export struct PrintPage {
  // 主题：唯一深浅色驱动源，直接对齐 legado3-harmony，避免 getter 派生不刷新
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('paperSize') paperSize: string = '6英寸';
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  @StorageLink('pickedUris') pickedUris: string[] = [];
  @StorageLink('editedUri') editedUri: string = '';
  @StorageLink('editIndex') editIndex: number = -1;
  @StorageLink('dateStampMode') dateStampMode: string = 'off';
  @StorageLink('printQuality') printQuality: string = 'standard';
  @StorageLink('printSharpen') printSharpen: number = 2;
  /** 纹理：光面 smooth→isTexture=false→bTxtr=0；绒面 suede→isTexture=true→bTxtr=1。
   *  源码 Print2Activity:1093-1097 + SendPhotoPrinbiz.SetTextTurePrint(585-589)。 */
  @StorageLink('printTexture') printTexture: string = 'smooth';
  /** 富士自动修正：统一读 I2SharedPreference 的 classType 开关（I2Switch.fixGet），
   *  由设置页 i2_switch 的 masterSwitch 经 I2Switch.setMaster 同步，不再维护独立数据源。 */
  /** 照片队列放在 AppStorage：切到相册/编辑页后返回时组件重建，@State 会丢失 */
  @StorageLink('printPhotos') photos: PrintPhoto[] = [];

  /** activity_print2.xml: photo_coloring RadioGroup 的 scenery(默认 checked=true) / figure */
  @State photoColoring: string = 'scenery';
  /** activity_print.xml:76 is_save_picture_button（是否保存所编辑图片至手机相册？），
   *  按 PrintActivity:1171-1236 的 classType 分流读写 issavepicture */
  @State saveEditedPhoto: boolean = false;
  /** 份数由 PhotoPreviewActivity 的 preView_Copies 传入（integerlist），打印页沿用同一数据源 */
  @StorageLink('printCopies') copies: number = 1;
  @StorageLink('printMode') printMode: string = '一般打印';
  @State phase: string = 'idle';        // idle | converting | printing | done | error
  @State statusText: string = PrinterText.SELECT_PHOTO;
  /** activity_print.xml:63 print_state，初值 notprint（PrintActivity:161），阶段文案全部取自源码 */
  @State printState: string = PrinterText.NOTPRINT;
  @State progressPrinted: number = 0;
  @State progressTotal: number = 0;
  @State printerStatusText: string = PrinterText.GETTING_DATA_FROM_PRINTER;
  @State printerInfoText: string = '';
  @State readingStatus: boolean = false;
  /** 最近一次读到的打印机状态码：0=初始化中 1=就绪 2=打印中 3=暂停（-1=未读到） */
  @State printerStatusCode: number = -1;
  /** 调试用：状态响应原始字节（仅调试开关打开时展示，供真机定位状态解析问题） */
  @State diagRawHex: string = '';

  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();
  private statusTimer: number = -1;
  /** 打印启动重入保护：忙等待/编码期间禁止重复触发 doPrint（对齐安卓 busy 检查单流程） */
  private printStarting: boolean = false;

  aboutToAppear(): void {
    this.consumePicked();
    this.consumeEdited();
    // 源码 PrintActivity:1218-1236 getIsSavePictureButton() 按 mClass 读 issavepicture 的 0/1
    this.saveEditedPhoto = I2Switch.saveGet(I2Switch.classTypeOf(this.printMode));
    // 打印机刚连上会从"初始化中"过渡到"就绪"，原实现只在手动点刷新时读一次，
    // 导致状态长期停在"初始化中"。进入页面立即读一次，并仅在空闲态定时轮询，
    // 打印中/转换中不轮询，避免与 printBatch 争用同一 socket 的响应缓冲。
    // refreshStatus 内部已完整 catch，这里用 void 明确丢弃 Promise，不再产生未捕获 rejection。
    void this.refreshStatus();
    this.statusTimer = setInterval(() => {
      if (this.phase === 'idle' || this.phase === 'done' || this.phase === 'error') {
        void this.refreshStatus(true);
      }
    }, 4000);
  }

  aboutToDisappear(): void {
    if (this.statusTimer >= 0) {
      clearInterval(this.statusTimer);
      this.statusTimer = -1;
    }
    // 方案1：共享单例会话不随页面销毁断开，交给守护层统一管理
  }

  /** 接收相册页返回的选择结果（页面重建后通过 AppStorage 取回） */
  private consumePicked(): void {
    if (this.pickedUris.length === 0) {
      return;
    }
    const next: PrintPhoto[] = this.photos.slice();
    for (const u of this.pickedUris) {
      if (next.length >= MAX_PHOTOS) {
        break;
      }
      if (next.some((p: PrintPhoto) => p.origUri === u)) {
        continue;
      }
      next.push({ uri: u, origUri: u, edited: false, stamped: false });
    }
    this.photos = next;
    this.pickedUris = [];
    this.phase = 'idle';
    this.statusText = `${this.photos.length}${PrinterText.PHOTOS_UNIT}`;
  }

  /** 接收编辑页返回的新图 */
  private consumeEdited(): void {
    if (this.editedUri.length === 0) {
      return;
    }
    const idx: number = this.editIndex;
    if (idx >= 0 && idx < this.photos.length) {
      const next: PrintPhoto[] = this.photos.slice();
      const old = next[idx];
      next[idx] = {
        uri: this.editedUri,
        origUri: old.origUri,
        edited: true,
        stamped: this.dateStampMode !== 'off'
      };
      this.photos = next;
      ImmersiveHelper.showToast(PrinterText.EDIT_SAVE_OK);
    }
    this.editedUri = '';
    this.editIndex = -1;
  }

  /** activity_print2.xml 是 2Pro/2 的打印页（MainActivity 按机型分流），色彩区仅此机型显示 */
  private is2Pro(): boolean {
    return this.selectedModel.includes('2Pro') || this.selectedModel.includes('小俏印 2');
  }

  /**
   * 源码 activity_print2.xml:cancel(ImageView @mipmap/cancel_red) → Print2Activity:1619
   * stopPrinterCommand → cancelJobList(:764) → PSPrinterManager.cancelJob(:447) →
   * AvocadoManager.cancelJob（com.hannto.avocado，报告 §4 已列为依赖库缺失的有据边界）。
   * 鸿蒙侧未复刻该 HTTP/JSON 协议，只保留 UI 与状态标注，不臆造 cancelJob 报文。
   */
  private cancelPrint(): void {
    DebugLog.log(TAG, 'CANCEL_TAP: 源码走 AvocadoManager.cancelJob，鸿蒙侧协议边界未复刻');
    this.printState = PrinterText.CANCEL;
    this.statusText = PrinterText.CANCEL;
  }

  /** 源码 is_save_picture_layout(:74) 的作用是"编辑过的图片"是否回存相册；
   *  布局默认 gone 且 PrintActivity 无 setVisibility(0)，鸿蒙按 P1-6 补齐需求在存在编辑图时显示 */
  private hasEditedPhoto(): boolean {
    return this.photos.some((p: PrintPhoto) => p.edited);
  }

  /** 源码 isSave()：把开关状态按 mClass 写入 issavepicture（0/1） */
  private toggleSaveEdited(on: boolean): void {
    this.saveEditedPhoto = on;
    I2Switch.saveSet(I2Switch.classTypeOf(this.printMode), on);
  }

  private currentPrinter(): FoundPrinter {
    return {
      name: this.selectedModel,
      address: this.printerAddress,
      port: this.printerPort,
      model: this.selectedModel,
      source: 'manual'
    };
  }

  private openPicker(): void {
    if (this.phase === 'printing' || this.phase === 'converting') {
      return;
    }
    const remain: number = MAX_PHOTOS - this.photos.length;
    if (remain <= 0) {
      ImmersiveHelper.showToast(PrinterText.TOAST9_MAX_PHOTOS);
      return;
    }
    AppStorage.setOrCreate('pickerMax', remain);
    AppStorage.setOrCreate('pickerReturnPage', 'print');
    AppStorage.setOrCreate('pickerBackPage', 'print');   // 从打印设置页进选图，返回打印页
    AppStorage.setOrCreate('pickerTitle', PrinterText.SELECT_PHOTO);
    this.currentPage = 'album';
  }

  private openEditor(index: number): void {
    if (this.phase === 'printing' || this.phase === 'converting') {
      return;
    }
    const p = this.photos[index];
    AppStorage.setOrCreate('editSourceUri', p.origUri);
    AppStorage.setOrCreate('editReturnPage', 'print');
    AppStorage.setOrCreate('editIndex', index);
    this.currentPage = 'edit';
  }

  private removePhoto(index: number): void {
    if (this.phase === 'printing' || this.phase === 'converting') {
      return;
    }
    const next: PrintPhoto[] = this.photos.slice();
    next.splice(index, 1);
    this.photos = next;
    this.statusText = this.photos.length > 0 ? `${this.photos.length}${PrinterText.PHOTOS_UNIT}` : PrinterText.SELECT_PHOTO;
  }

  /** 读取打印机状态与信息（silent=轮询刷新，不覆盖已有文本避免闪烁） */
  async refreshStatus(silent: boolean = false): Promise<void> {
    if (this.readingStatus) {
      return;
    }
    this.readingStatus = true;
    if (!silent) {
      this.printerStatusText = PrinterText.CONNECTING_NOW;
      this.printerInfoText = '';
    }
    try {
      const printer = this.currentPrinter();
      if (!(await this.discovery.openSession(printer))) {
        // 源码 ERROR_PRINTER_CONNECT
        this.printerStatusText = PrinterText.CONNECT;
        return;
      }
      const st: PrinterStatus = await this.discovery.getPrinterStatus();
      this.printerStatusCode = st.ok ? st.statusCode : -1;
      // 状态文案严格取自安卓 strings.xml（经 PrinterErrors.ets），不臆造。
      // code=1(空闲/就绪) → PRINT_WAITING "打印机待机中"；0=初始化；2=打印中；3=异常。
      // 兜底空文案时用 STANDBY 而非 INITIALIZING：整帧[17] 已按源码偏移取真值，
      // 空闲(1)不该再被误标为"初始化中"。无应答 → ERROR_PRINTER_CONNECT。
      // 注意：是否拦截打印由 doPrint 的"仅在从未读到有效应答(-1)时才提示"策略决定，
      // 与此处展示文案无关——展示遵循源码，打印门控遵循真机适配。
      this.printerStatusText = st.ok
        ? (st.errorText.length > 0 ? st.errorText : PrinterText.STANDBY)
        : PrinterText.CONNECT;
      if (DebugLog.diagVisible()) {
        this.diagRawHex = st.rawHex;
      }
      DebugLog.log(TAG, `refreshStatus silent=${silent} code=${this.printerStatusCode} text=${this.printerStatusText}`);
      const info: PrinterInfo = await this.discovery.getPrinterInfo();
      if (info.ok) {
        const parts: string[] = [];
        if (info.productName.length > 0) {
          parts.push(info.productName);
        }
        if (info.firmware.length > 0) {
          parts.push(`固件 ${info.firmware}`);
        }
        if (info.serial.length > 0) {
          parts.push(`SN ${info.serial}`);
        }
        this.printerInfoText = parts.join(' · ');
      }
    } catch (err) {
      // 首进打印页时 socket 可能仍在扫描/建链竞争（真机日志见 "Operation in progress"），
      // openSession/查询任一步抛错若变成未捕获 rejection 会导致应用闪退。
      // 统一在此兜底并记录，UI 显示为"连接打印机"，下一轮定时轮询会自动恢复。
      this.printerStatusCode = -1;
      if (!silent) {
        this.printerStatusText = PrinterText.CONNECT;
      }
      hilog.error(DOMAIN, TAG, `refreshStatus error: ${JSON.stringify(err)}`);
      DebugLog.log(TAG, `refreshStatus caught error: ${JSON.stringify(err)}`);
    } finally {
      this.readingStatus = false;
    }
  }

  /** 单张转码：统一走编辑引擎，保证裁剪比例、锐化、水印与预览一致 */
  private async encodeOne(item: PrintPhoto, size: TargetSize, quality: number): Promise<Uint8Array | undefined> {
    const src = await ImageEditor.load(item.uri, 1800);
    if (!src) {
      return undefined;
    }
    const opt = new EditOptions();
    opt.cropRatio = '2:3';
    opt.sharpen = this.printSharpen;
    // 源码 PhotoPreviewActivity 按 classType 读 I2SharedPreference 的自动修正开关（imageMeiji 近似）
    opt.autoEnhance = I2Switch.fixGet(I2Switch.classTypeOf(this.printMode));
    if (this.dateStampMode !== 'off' && !item.stamped) {
      opt.dateStamp = this.dateStampMode;
      opt.stampColor = AppStorage.get<string>('stampColor') ?? 'white';
      // AddDateActivity 的 ShareDataLocal 三项：日期格式 / 显示位置 / 日期颜色
      opt.dateFormat = AppStorage.get<string>('dateFormat') ?? 'dd/mm/yy';
      opt.datePosition = AppStorage.get<string>('datePosition') ?? 'bottom_left';
      opt.dateColor = AppStorage.get<string>('dateColor') ?? 'White';
    }
    return await ImageEditor.exportJpeg(src, opt, size.width, size.height, quality);
  }

  /**
   * 连接可用性确认（对齐安卓 MainActivity$34.onResponse）。
   * 反编译证实：安卓判定打印机是否在线只看“是否收到有效应答(success)”，
   * 完全不读状态码——状态只作展示，不参与"能否打印"的判定。
   * 因此这里不再以状态码拦截，仅在完全读不到打印机（从未成功建立会话）时才提示。
   */
  private async confirmNotReady(): Promise<boolean> {
    try {
      const res: promptAction.ShowDialogSuccessResponse = await promptAction.showDialog({
        title: PrinterText.PLEASE_CONNECT_NETWORK,
        message: PrinterText.CONNECT,
        buttons: [
          { text: PrinterText.CANCEL, color: '#666666' },
          { text: PrinterText.DETERMINE, color: '#E60012' }
        ]
      });
      return res.index === 1;
    } catch (_e) {
      return true;
    }
  }

  /**
   * 卡纸处理弹窗：严格对齐安卓 PrintActivity.jamPaperProcess(:988-1013)。
   * 打印出错且 IsPaperJamErrorType(message) 为真时弹出，正文 PAPER_JAM_MESSAGE，
   * 唯一按钮「自动排出」→ phPrinterManager.jamPaperPrecess()（= Paper_Jam_Run，鸿蒙 recoverPaperJam）。
   * 排纸完成回调 PaperJamDone(:818-824) 显示 jamPaper_done 后再 recovery()（= errorRecovery）。
   */
  private async handlePaperJam(): Promise<void> {
    try {
      const res: promptAction.ShowDialogSuccessResponse = await promptAction.showDialog({
        title: PrinterText.PAPER_JAM_TITLE,
        message: PrinterText.PAPER_JAM_MESSAGE,
        buttons: [{ text: PrinterText.JAM_PAPER_AUTO, color: '#E60012' }]
      });
      if (res.index !== 0) {
        return;
      }
    } catch (_e) {
      return;
    }
    // 对齐 :1003-1007：startAnimation + printState=jamPaper_doing + 禁用打印 + jamPaperPrecess
    this.statusText = PrinterText.JAMPAPER_DOING;
    this.printState = PrinterText.JAMPAPER_DOING;
    try {
      if (!(await this.discovery.openSession(this.currentPrinter()))) {
        this.statusText = PrinterText.CONNECT;
        return;
      }
      const ok: boolean = await this.discovery.recoverPaperJam();
      if (ok) {
        // PaperJamDone(:818-824) → jamPaper_done + recovery()
        this.statusText = PrinterText.JAMPAPER_DONE;
        await this.discovery.errorRecovery();
      } else {
        this.statusText = PrinterText.CONNECT;
      }
    } catch (_e) {
      this.statusText = PrinterText.CONNECT;
    }
  }

  /**
   * 打印前等待打印机空闲（对齐安卓 MobileUtility.When_Printer_Is_Busy:542-568 与
   * HitiPPR_GetPSC:247-265：printerStatus!=1 或 busy 标志置位即视为忙，
   * 忙时延后重查 RE_CHECK_IF_BUSY，不直接下发）。
   *
   * v0.0.43 抖动退避：安卓客户端源码有"读到 busy→等待重查"逻辑（固件侧 JOB_/ABD_ 字符串
   * 经深度反编译证实是通用状态码名表，非 PPR 队列专有证据，详见 docs/固件深度反编译报告.md）。
   * 若两台手机同时读到空闲后提交，固定 2s 重查会让它们步调一致地再次撞 busy。
   * 改用指数退避 + 随机抖动打散重试时刻：2s → 3s → 4.5s → 6.75s → 封顶 8s，
   * 每次再叠加 0~500ms 抖动。最多 10 次，超时即放弃并提示，不会永久卡住。
   * 返回 true=可继续打印；false=超时仍忙，已给出 PrinterText.BUSY 提示。
   */
  private async waitWhileBusy(): Promise<boolean> {
    const MAX_RECHECK: number = 10;
    const BASE_INTERVAL_MS: number = 2000;
    const MAX_INTERVAL_MS: number = 8000;
    for (let i = 0; i < MAX_RECHECK; i++) {
      const st: PrinterStatus = await this.discovery.getPrinterStatus();
      // 对齐安卓 GetPSC:249-265：status=1(待机)且 busy 位未置才是空闲。
      // 读不到有效应答(st.ok=false)时不拦截——安卓"在线只看应答"，避免误判挡住可用打印机。
      const busy: boolean = st.ok && (st.busy || st.statusCode === 2);
      if (!busy) {
        DebugLog.log(TAG, `BUSY wait cleared at recheck=${i} code=${st.statusCode} busy=${st.busy}`);
        return true;
      }
      // 指数退避封顶 8s + 0~500ms 抖动，避免多客户端同步重试再次撞车
      const backoff: number = Math.min(BASE_INTERVAL_MS * Math.pow(1.5, i), MAX_INTERVAL_MS);
      const jitter: number = Math.floor(Math.random() * 501);
      const delay: number = Math.round(backoff) + jitter;
      DebugLog.log(TAG, `BUSY wait ${i + 1}/${MAX_RECHECK} code=${st.statusCode} busy=${st.busy} delay=${delay}ms`);
      this.statusText = PrinterText.PRINT_BUSY;
      await new Promise<void>((resolve: () => void): void => {
        setTimeout(resolve, delay);
      });
    }
    this.statusText = PrinterText.BUSY;
    ImmersiveHelper.showToast(PrinterText.BUSY);
    DebugLog.log(TAG, 'BUSY wait timeout -> abort print');
    return false;
  }

  async doPrint(): Promise<void> {
    if (this.photos.length === 0) {
      // 源码 PrintActivity:449 toast8（未选图）走 ToastUtil 自动消失
      ImmersiveHelper.showToast(PrinterText.NO_SEL_PHOTO);
      return;
    }
    if (this.printStarting || this.phase === 'printing' || this.phase === 'converting') {
      return;
    }
    // 对齐安卓 MainActivity$34.onResponse：判定在线只看"是否收到有效应答"，不看状态码。
    // 0.0.11 已修正状态码偏移（整帧[17]=payload[10]，真机空闲=1）。此处仍只在从未读到
    // 有效应答(-1)时才提示：状态仅作展示，不拦截打印，确保任何状态下可用打印机都能打印。
    if (this.printerStatusCode < 0) {
      const go: boolean = await this.confirmNotReady();
      if (!go) {
        return;
      }
    }
    // 打印前等待打印机空闲，避免与本机其它流程/其它设备的任务争用唯一打印会话。
    // 用 printStarting 保护忙等待期间不被重复点击触发多个等待循环。
    this.printStarting = true;
    let idle: boolean = false;
    try {
      idle = await this.waitWhileBusy();
    } finally {
      this.printStarting = false;
    }
    if (!idle) {
      return;
    }
    const printer = this.currentPrinter();
    DebugLog.log(TAG, `PRINT_TAP photos=${this.photos.length} copies=${this.copies} paper=${this.paperSize} quality=${this.printQuality} statusCode=${this.printerStatusCode} printer=${printer.address}:${printer.port}`);
    this.phase = 'converting';
    this.progressPrinted = 0;
    this.progressTotal = this.photos.length * this.copies;
    // 通知/实况窗节流：仅在整数百分比变化时推送，避免每次进度回调都触发系统查询
    let lastNotifiedPct: number = -1;

    const size: TargetSize = ImageUtil.targetSizeForPaper(this.paperSize);
    const quality: number = this.printQuality === 'high' ? 96 : 88;
    const images: Uint8Array[] = [];
    for (let i = 0; i < this.photos.length; i++) {
      this.statusText = PrinterText.PLEASE_WAIT;
      const jpeg = await this.encodeOne(this.photos[i], size, quality);
      if (!jpeg) {
        this.phase = 'error';
        this.statusText = PrinterText.IMAGE_PROCESSING_FAILURE;
        return;
      }
      images.push(jpeg);
    }

    const opt = new PrintJobOptions();
    opt.copies = this.copies;
    // ★0.0.13：参数值严格走源码映射（此前自造的 4/0/2 是 GetMediaSize/GetPrintLayout/
    // GetSarpenValue 永不输出的非法值，打印机在 startJob 阶段以 0x42 拒绝）。
    // 6英寸 = 纸张类型 2（PRINTER_FRAME_TYPE_4x6），对齐安卓 PrintSend.SetPrinterInfo(2,...)。
    const paperType: number = this.paperSize === '6英寸' ? 2 : 3;
    opt.bMSize = PrintJobOptions.mediaSize(paperType);        // 6寸→1
    opt.bPrintLayout = PrintJobOptions.printLayout(paperType); // 6寸→1
    opt.bQlty = this.printQuality === 'high' ? 2 : 1;          // 源码 isFine true→2 / false→1
    opt.bSharpen = PrintJobOptions.sharpenCode(this.printSharpen); // UI 弱/中/强→0x88/0x90/0x98
    // 纹理：绒面 suede→isTexture=true→bTxtr=1；光面 smooth→0（Print2Activity:1093-1097）
    opt.bTxtr = this.printTexture === 'suede' ? 1 : 0;

    this.phase = 'printing';
    // 源码 PrintActivity:748/:856 printState=printing；:870 发送中为 sending
    this.printState = PrinterText.PRINT_STATE_PRINTING;
    this.statusText = PrinterText.DATA_DELIVERY;
    // 打印阶段反馈：SEND_DATA 发完数据到 ACK 之间路由模式可能静默 20+ 秒，
    // 期间无帧进度，用阶段回调更新文案，让用户知道"已发出、在等打印机回执"而非卡死。
    // 文案以源码 DATA_DELIVERY（正在发送···）为语义基础，括号为解释性说明。
    this.discovery.setPrintPhaseCallback((phase: string): void => {
      if (phase === 'sent_wait_ack') {
        this.statusText = `${PrinterText.DATA_DELIVERY}（等待打印机响应）`;
      } else if (phase === 'ack_received') {
        this.statusText = PrinterText.PRINT_BUSY;
      }
    });
    // 实况窗：打印开始（失败静默降级，不影响打印主流程）
    LiveViewHelper.start(this.progressTotal);
    // 消息通知：任务已提交（开关关闭时静默跳过）
    NotificationHelper.notifyStart(this.progressTotal);
    const result: PrintProgress = await this.discovery.printBatch(this.currentPrinter(), images, opt, (p: PrintProgress) => {
      this.progressPrinted = p.printed;
      this.progressTotal = p.total;
      this.statusText = `${PrinterText.PRINT_BUSY} ${p.printed}/${p.total}`;
      // 实况窗 / 消息通知：仅在整数百分比变化时推送，减少高频系统查询与刷新
      const pct: number = p.total > 0 ? Math.min(100, Math.max(0, Math.round(p.printed * 100 / p.total))) : 0;
      if (pct !== lastNotifiedPct) {
        lastNotifiedPct = pct;
        LiveViewHelper.update(p.printed, p.total);
        NotificationHelper.notifyProgress(p.printed, p.total);
      }
    });

    if (result.done) {
      this.phase = 'done';
      // 源码 :706/:885 printState=print_completed，随后 :804/:927 回落 ready
      this.printState = PrinterText.PRINT_COMPLETED_STATE;
      this.statusText = `${PrinterText.PRINT_DONE} ${result.total}${PrinterText.PHOTOS_UNIT}`;
    } else {
      this.phase = 'error';
      // 错误文案直接取自源码错误码映射（PrinterErrors.ets / strings.xml），不臆造、不重复拼接
      const errText: string = result.error.length > 0 ? result.error : this.discovery.lastPrintError;
      this.statusText = errText;
      // 源码 :756/:766/:786/:936/:951/:967 把 message（错误码描述串）直接写入 printState
      this.printState = errText;
      // 对齐 PrintActivity.ErrorOccur/ErrorOccurDuetoPrinter(:762-799)：无论何种错误都先静默
      // recovery()（= errorRecovery / Error_Recovery_Request），再做类型判断。
      void this.discovery.errorRecovery();
      // :770/:788 IsPaperJamErrorType(message) 为真 → jamPaperProcess() 弹「卡纸→自动排出」对话框。
      if (isPaperJamError(errText)) {
        void this.handlePaperJam();
      }
    }
    // 实况窗：打印结束（完成/中断）
    LiveViewHelper.finish(result.done, result.printed, result.total);
    // 消息通知：完成/失败状态反馈
    const notifDetail: string = result.done ? '' : (result.error.length > 0 ? result.error : this.discovery.lastPrintError);
    NotificationHelper.notifyFinish(result.done, result.printed, result.total, notifDetail);
    // 打印结束：清除阶段回调，避免后续非打印事务误触发文案更新
    this.discovery.setPrintPhaseCallback(undefined);
    hilog.info(DOMAIN, TAG, `print done=${result.done} printed=${result.printed}/${result.total} err=${result.error}`);
  }

  @Builder
  photoThumb(item: PrintPhoto, index: number) {
    Stack({ alignContent: Alignment.TopEnd }) {
      Image(item.uri)
        .width(84)
        .height(112)
        .objectFit(ImageFit.Cover)
        .borderRadius(6)
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => { this.openEditor(index); })
      if (item.edited) {
        Text('已编辑')
          .fontSize(9)
          .fontColor(Color.White)
          .backgroundColor('#CC000000')
          .padding({ left: 4, right: 4, top: 1, bottom: 1 })
          .borderRadius(3)
          .position({ x: 4, y: 4 })
      }
      if (this.phase !== 'printing' && this.phase !== 'converting') {
        Text('×')
          .fontSize(13)
          .fontColor(Color.White)
          .width(18)
          .height(18)
          .textAlign(TextAlign.Center)
          .backgroundColor('#99000000')
          .borderRadius(9)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.removePhoto(index); })
      }
    }
    .width(84)
    .height(112)
    .margin({ right: 8, bottom: 8 })
  }

  // 按引用传参（对象字面量 $$）：ArkUI 对 @Builder 的按值参数不建立响应式依赖，
  // 导致点击改了 printQuality/printSharpen 后 active 不刷新（标准/高清、锐化点不动的根因）。
  // 改为对象字面量后，active 与 this.dark 都参与 UI 重算，选中态即时刷新。
  @Builder
  StatRow($$: StatRowParams) {
    Row() {
      Text($$.label)
        .fontSize(12)
        .fontColor(ThemeHelper.textSecondary(this.dark))
        .width(100)
      Text($$.value)
        .fontSize(12)
        .fontColor(ThemeHelper.textPrimary(this.dark))
        .layoutWeight(1)
        .maxLines(2)
        .textOverflow({ overflow: TextOverflow.Ellipsis })
    }
    .width('100%')
  }

  @Builder
  OptionChip($$: OptionChipParams) {
    Text($$.label)
      .fontSize(12)
      .fontColor($$.active ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
      .padding({ left: 10, right: 10, top: 5, bottom: 5 })
      .backgroundColor($$.active ? ThemeHelper.accentSoftBg(this.dark) : ThemeHelper.subtleBg(this.dark))
      .border({
        width: 1,
        color: $$.active ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark)
      })
      .borderRadius(12)
      // 所在容器为 FlexWrap.Wrap（无 space 参数），由子项自带间距，避免换行后 chip 贴在一起
      .margin({ right: 6, bottom: 6 })
      .clickEffect(LightStyle.clickEffect())
      .onClick(() => { $$.onTap(); })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      FujiLogo({ logoSize: 24 }).margin({ top: 12, bottom: 8 })

      // 主体内容放入 Scroll：有「保存编辑图片」开关等增高项时，内容可滚动，
      // 避免底部「开始打印」按钮被挤出屏幕（真机 图1）。按钮留在 Scroll 外固定底部。
      Scroll() {
      Column({ space: 0 }) {
      NavBar({ title: '打印照片', dark: this.dark, fontSize: 19, onBack: () => {
        this.currentPage = 'home';
      } })
      .width('88%')
      .margin({ bottom: 10 })

      // 打印机状态卡片
      Column({ space: 4 }) {
        Row() {
          Text(this.printerStatusText)
            .fontSize(12)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .layoutWeight(1)
          Text(this.readingStatus ? '读取中…' : '刷新')
            .fontSize(12)
            .fontColor(ThemeHelper.accent(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.refreshStatus(); })
        }
        .width('100%')
        if (this.printerInfoText.length > 0) {
          Text(this.printerInfoText)
            .fontSize(11)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
        }
        // 调试模式：直接显示状态响应原始字节，便于真机截图定位"初始化中"问题（默认不显示）
        if (DebugLog.diagVisible()) {
          Text(`[调试] 状态码=${this.printerStatusCode} ${this.diagRawHex}`)
            .fontSize(9)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
        }
      }
      .width('88%')
      .padding(10)
      .backgroundColor(ThemeHelper.subtleBg(this.dark))
      .borderRadius(10)
      .margin({ bottom: 10 })

      // ===== 源码 activity_print.xml:53-67 打印统计区 =====
      // :53 print_sheets_2 / :54 total_files；:57 total / :58 total_sheets / :59 photos；
      // :62 print_status / :63 print_state；:66 send / :67 send_sheets。
      // PrintActivity:161 printState 初值 notprint；:186-188 totalFiles=mImageListCount、
      // totalSheets=totalcopies(ΣcopiesList)、sendSheets="0/"+totalSheets；
      // :444-445/:742 进度中 sendSheets=printedNum+"/"+totalSheets；:748 打印中 printState=printing；
      // :706/:885 完成 print_completed；:756/:766/:786 直接把错误 message 写入 printState。
      // :74-76 is_save_picture_layout 默认 visibility=gone，且 PrintActivity 全文无 setVisibility(0)、
      // isSave()/getIsSavePictureButton() 无调用点（反编译失真边界）。鸿蒙按 P1-6 回填需求，
      // 仅在存在编辑图时显示该开关；文案与偏好分流严格按源码（:1171-1236 按 classType 存
      // issavepicture 0/1），不臆造新的文案、错误码或协议参数。
      Column({ space: 4 }) {
        this.StatRow({ label: PrinterText.PRINT_SHEETS_2, value: `${this.photos.length}` })
        this.StatRow({ label: PrinterText.TOTAL_LABEL,
          value: `${this.photos.length * this.copies} ${PrinterText.PHOTOS_UNIT}` })
        this.StatRow({ label: PrinterText.PRINT_STATUS, value: this.printState })
        this.StatRow({ label: PrinterText.SEND_LABEL,
          value: `${this.progressPrinted}/${this.photos.length * this.copies}` })
        // activity_print.xml:74-76 is_save_picture_layout / is_save_picture_button
        if (this.hasEditedPhoto()) {
          Row() {
            Text(PrinterText.IS_SAVE_PHOTOS)
              .fontSize(12)
              .fontColor(ThemeHelper.textSecondary(this.dark))
              .layoutWeight(1)
              .maxLines(2)
            Toggle({ type: ToggleType.Switch, isOn: this.saveEditedPhoto })
              .selectedColor(ThemeHelper.accent(this.dark))
              .onChange((on: boolean) => { this.toggleSaveEdited(on); })
          }
          .width('100%')
          .padding({ top: 4 })
        }
      }
      .width('88%')
      .padding(10)
      .backgroundColor(ThemeHelper.subtleBg(this.dark))
      .borderRadius(10)
      .margin({ bottom: 10 })

      // 照片区
      if (this.photos.length === 0) {
        Column({ space: 8 }) {
          Text('🖼').fontSize(40).opacity(0.3)
          Text('点击选择照片').fontSize(13).fontColor(ThemeHelper.textHint(this.dark))
        }
        .width('88%')
        .height(168)
        .justifyContent(FlexAlign.Center)
        .backgroundColor(ThemeHelper.subtleBg(this.dark))
        .borderRadius(10)
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => { this.openPicker(); })
      } else {
        Scroll() {
          Flex({ wrap: FlexWrap.Wrap }) {
            ForEach(this.photos, (item: PrintPhoto, index: number) => {
              this.photoThumb(item, index)
            }, (item: PrintPhoto) => `${item.uri}_${item.edited}`)
          }
          .width('100%')
        }
        .width('88%')
        .height(248)
        .scrollBar(BarState.Off)
      }

      // 三个按钮等宽平铺，避免「选择照片（n/20）」被 layoutWeight 压成省略号
      Row({ space: 8 }) {
        Button(`选择照片（${this.photos.length}/${MAX_PHOTOS}）`)
          .fontSize(13)
          .fontColor(ThemeHelper.accent(this.dark))
          .backgroundColor(ThemeHelper.cardBg(this.dark))
          .border({ width: 1, color: ThemeHelper.accent(this.dark) })
          .height(36)
          .borderRadius(18)
          .layoutWeight(1)
          .enabled(this.phase !== 'printing' && this.phase !== 'converting')
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.openPicker(); })
        // 独立打印预览页入口（对齐源码 PrintPreViewActivity：编辑后进入多图浏览再打印）
        Button('预览')
          .fontSize(13)
          .fontColor(ThemeHelper.accent(this.dark))
          .backgroundColor(ThemeHelper.cardBg(this.dark))
          .border({ width: 1, color: ThemeHelper.accent(this.dark) })
          .height(36)
          .borderRadius(18)
          .layoutWeight(1)
          .enabled(this.photos.length > 0 && this.phase !== 'printing' && this.phase !== 'converting')
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => {
            // 主链打印预览：返回仍回打印确认页（源码 PrintPreViewActivity finish 回来源页）
            AppStorage.setOrCreate('previewBackPage', 'print');
            this.currentPage = 'preview';
          })
        Button('清空')
          .fontSize(13)
          .fontColor(ThemeHelper.textSecondary(this.dark))
          .backgroundColor(ThemeHelper.chipBg(this.dark))
          .height(36)
          .borderRadius(18)
          .layoutWeight(1)
          .enabled(this.photos.length > 0 && this.phase !== 'printing' && this.phase !== 'converting')
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => {
            this.photos = [];
            this.phase = 'idle';
            this.statusText = PrinterText.SELECT_PHOTO;
          })
      }
      .width('88%')
      .margin({ top: 8 })

      // 份数 + 质量 + 锐化：改为自动换行 Flex，元素宽度不足时换到下一行，不再互相挤压
      Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.Start }) {
        Text('份数').fontSize(13).fontColor(ThemeHelper.textSecondary(this.dark)).margin({ right: 10, bottom: 6 })
        Row({ space: 12 }) {
          Text('−').fontSize(20).fontColor(ThemeHelper.textSecondary(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { if (this.copies > 1 && this.phase !== 'printing') this.copies--; })
          Text(`${this.copies}`).fontSize(16).fontColor(ThemeHelper.textPrimary(this.dark))
          Text('+').fontSize(20).fontColor(ThemeHelper.textSecondary(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { if (this.copies < 20 && this.phase !== 'printing') this.copies++; })
        }
        .margin({ right: 18, bottom: 6 })
        // 画质文案对齐源码 activity_print2.xml:40-42 normal_quality=标准 / fine_quality=HOD。
        // 源码 fine→isHOD=true→job.isFine→setPrintSetting（Print2ProActivity:988/PrintActivity:531）。
        this.OptionChip({ label: PrinterText.QUALITY_NORMAL, active: this.printQuality === 'standard', onTap: () => { this.printQuality = 'standard'; } })
        this.OptionChip({ label: PrinterText.QUALITY_FINE_HOD, active: this.printQuality === 'high', onTap: () => { this.printQuality = 'high'; } })
      }
      .width('88%')
      .padding({ top: 10, bottom: 4 })

      Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.Start }) {
        Text('锐化').fontSize(13).fontColor(ThemeHelper.textSecondary(this.dark)).margin({ right: 8, bottom: 6 })
        this.OptionChip({ label: '弱', active: this.printSharpen === 1, onTap: () => { this.printSharpen = 1; } })
        this.OptionChip({ label: '中', active: this.printSharpen === 2, onTap: () => { this.printSharpen = 2; } })
        this.OptionChip({ label: '强', active: this.printSharpen === 3, onTap: () => { this.printSharpen = 3; } })
        Text(this.dateStampMode === 'off' ? '无日期' : (this.dateStampMode === 'date' ? '日期水印' : '日期时间'))
          .fontSize(12)
          .fontColor(this.dateStampMode === 'off' ? ThemeHelper.textHint(this.dark) : ThemeHelper.accent(this.dark))
          .margin({ left: 12, bottom: 6 })
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => {
            if (this.dateStampMode === 'off') {
              this.dateStampMode = 'date';
            } else if (this.dateStampMode === 'date') {
              this.dateStampMode = 'datetime';
            } else {
              this.dateStampMode = 'off';
            }
          })
      }
      .width('88%')
      .padding({ top: 4, bottom: 8 })

      // 表面效果：光面/绒面（源码 activity_print2.xml:32-33 smooth/suede）
      Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.Start }) {
        Text('效果').fontSize(13).fontColor(ThemeHelper.textSecondary(this.dark)).margin({ right: 8, bottom: 6 })
        this.OptionChip({ label: PrinterText.TEXTURE_SMOOTH, active: this.printTexture === 'smooth', onTap: () => { this.printTexture = 'smooth'; } })
        this.OptionChip({ label: PrinterText.TEXTURE_SUEDE, active: this.printTexture === 'suede', onTap: () => { this.printTexture = 'suede'; } })
      }
      .width('88%')
      .padding({ top: 4, bottom: 8 })

      // 源码 activity_print2.xml: layout_photo_coloring / photo_coloring RadioGroup
      // （scenery android:checked="true" / figure）。源码边界：Print2Activity:820 与
      // Print2ProActivity:822 只给 photoSurface 绑定 setOnCheckedChangeListener，
      // onCheckedChanged 仅处理 fine/normal/smooth/suede，photo_coloring 无监听器、无参数下发包。
      // 故这里只复刻 UI 选中态，不臆造协议字段。
      if (this.is2Pro()) {
        Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.Start }) {
          this.OptionChip({ label: PrinterText.PRINT_SCENERY, active: this.photoColoring === 'scenery',
            onTap: () => { this.photoColoring = 'scenery'; } })
          this.OptionChip({ label: PrinterText.PRINT_FIGURE, active: this.photoColoring === 'figure',
            onTap: () => { this.photoColoring = 'figure'; } })
        }
        .width('88%')
        .padding({ top: 4, bottom: 8 })
      }

      // 进度与状态
      Column({ space: 6 }) {
        if (this.phase === 'printing' || this.phase === 'converting') {
          if (this.progressTotal > 0) {
            Progress({ value: this.progressPrinted, total: this.progressTotal, type: ProgressType.Linear })
              .width('100%')
              .height(6)
              .color(ThemeHelper.accent(this.dark))
          } else {
            LoadingProgress().width(26).height(26).color(ThemeHelper.accent(this.dark))
          }
        }
        Text(this.statusText)
          .fontSize(12)
          .fontColor(this.phase === 'done' ? ThemeHelper.success(this.dark)
            : (this.phase === 'error' ? ThemeHelper.danger(this.dark) : ThemeHelper.textHint(this.dark)))
          .textAlign(TextAlign.Center)
          .lineHeight(18)
        // activity_print2.xml:cancel（取消），仅 2Pro 打印中显示；协议边界见 cancelPrint() 注释
        if (this.phase === 'printing' && this.is2Pro()) {
          Button(PrinterText.CANCEL)
            .fontSize(12)
            .fontColor(ThemeHelper.danger(this.dark))
            .backgroundColor(ThemeHelper.cardBg(this.dark))
            .height(30)
            .borderRadius(15)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.cancelPrint(); })
        }
      }
        .width('88%')
        .justifyContent(FlexAlign.Center)
      }
      }
      .layoutWeight(1)
      .scrollBar(BarState.Off)
      .edgeEffect(EdgeEffect.Spring)

      Button(this.phase === 'printing' ? '打印中…' : (this.phase === 'converting' ? '转换中…' : '开始打印'))
        .fontSize(16)
        .fontColor(Color.White)
        .backgroundColor(ThemeHelper.accent(this.dark))
        .width('88%')
        .height(44)
        .borderRadius(22)
        .enabled(this.phase !== 'printing' && this.phase !== 'converting' && this.photos.length > 0)
        .margin({ bottom: 20 })
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => { this.doPrint(); })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`print_v${this.themeTick}`)
  }
}

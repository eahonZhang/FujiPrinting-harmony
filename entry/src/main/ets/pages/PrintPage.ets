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
import { PrinterText } from '../utils/PrinterErrors';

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

/**
 * 打印页：相册网格选图 → 逐张编辑 → JPEG 转码 → PPR 批量打印 → 进度轮询。
 */
@Component
export struct PrintPage {
  // 主题：唯一深浅色驱动源，直接对齐 legado3-harmony，避免 getter 派生不刷新
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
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
  /** 富士自动修正全局开关（打印设置页）：打印转码时注入编辑引擎，不再只写不读 */
  @StorageLink('fujiAutoFix') fujiAutoFix: boolean = false;
  /** 照片队列放在 AppStorage：切到相册/编辑页后返回时组件重建，@State 会丢失 */
  @StorageLink('printPhotos') photos: PrintPhoto[] = [];

  @State copies: number = 1;
  @State phase: string = 'idle';        // idle | converting | printing | done | error
  @State statusText: string = PrinterText.SELECT_PHOTO;
  @State progressPrinted: number = 0;
  @State progressTotal: number = 0;
  @State printerStatusText: string = '正在读取打印机状态…';
  @State printerInfoText: string = '';
  @State readingStatus: boolean = false;
  /** 最近一次读到的打印机状态码：0=初始化中 1=就绪 2=打印中 3=暂停（-1=未读到） */
  @State printerStatusCode: number = -1;
  /** 调试用：状态响应原始字节（仅调试开关打开时展示，供真机定位状态解析问题） */
  @State diagRawHex: string = '';

  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();
  private statusTimer: number = -1;

  aboutToAppear(): void {
    this.consumePicked();
    this.consumeEdited();
    // 打印机刚连上会从"初始化中"过渡到"就绪"，原实现只在手动点刷新时读一次，
    // 导致状态长期停在"初始化中"。进入页面立即读一次，并仅在空闲态定时轮询，
    // 打印中/转换中不轮询，避免与 printBatch 争用同一 socket 的响应缓冲。
    this.refreshStatus();
    this.statusTimer = setInterval(() => {
      if (this.phase === 'idle' || this.phase === 'done' || this.phase === 'error') {
        this.refreshStatus(true);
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
    this.statusText = `已选择 ${this.photos.length} 张照片`;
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
      this.statusText = `第 ${idx + 1} 张已应用编辑`;
    }
    this.editedUri = '';
    this.editIndex = -1;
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
      this.statusText = `最多选择 ${MAX_PHOTOS} 张`;
      return;
    }
    AppStorage.setOrCreate('pickerMax', remain);
    AppStorage.setOrCreate('pickerReturnPage', 'print');
    AppStorage.setOrCreate('pickerTitle', '选择要打印的照片');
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
    this.statusText = this.photos.length > 0 ? `已选择 ${this.photos.length} 张照片` : PrinterText.SELECT_PHOTO;
  }

  /** 读取打印机状态与信息（silent=轮询刷新，不覆盖已有文本避免闪烁） */
  async refreshStatus(silent: boolean = false): Promise<void> {
    if (this.readingStatus) {
      return;
    }
    this.readingStatus = true;
    if (!silent) {
      this.printerStatusText = '正在连接打印机…';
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
    // 全局"富士自动修正"开关在此真正生效：注入编辑引擎的 autoEnhance 处理链
    opt.autoEnhance = this.fujiAutoFix;
    if (this.dateStampMode !== 'off' && !item.stamped) {
      opt.dateStamp = this.dateStampMode;
      opt.stampColor = AppStorage.get<string>('stampColor') ?? 'white';
    }
    return await ImageEditor.exportJpeg(src, opt, size.width, size.height, quality);
  }

  /**
   * 连接可用性确认（对齐安卓 MainActivity$34.onResponse）。
   * 反编译证实：安卓判定打印机是否在线只看“是否收到有效应答(success)”，
   * 完全不读状态码——状态只作展示，不参与"能否打印"的判定。
   * 因此这里不再以状态码拦截，仅在完全读不到打印机（从未成功建立会话）时才提示。
   */
  private async confirmNotReady(stateDesc: string): Promise<boolean> {
    try {
      const res: promptAction.ShowDialogSuccessResponse = await promptAction.showDialog({
        title: '打印机状态：' + stateDesc,
        message: '当前无法确认打印机是否在线，直接打印可能失败。请检查打印机热点或 Wi-Fi 连接。仍要继续打印吗？',
        buttons: [
          { text: '暂不打印', color: '#666666' },
          { text: '继续打印', color: '#E60012' }
        ]
      });
      return res.index === 1;
    } catch (_e) {
      return true;
    }
  }

  async doPrint(): Promise<void> {
    if (this.photos.length === 0) {
      this.statusText = '请先选择照片';
      return;
    }
    if (this.phase === 'printing' || this.phase === 'converting') {
      return;
    }
    // 对齐安卓 MainActivity$34.onResponse：判定在线只看"是否收到有效应答"，不看状态码。
    // 0.0.11 已修正状态码偏移（整帧[17]=payload[10]，真机空闲=1）。此处仍只在从未读到
    // 有效应答(-1)时才提示：状态仅作展示，不拦截打印，确保任何状态下可用打印机都能打印。
    if (this.printerStatusCode < 0) {
      const go: boolean = await this.confirmNotReady('未能确认在线');
      if (!go) {
        return;
      }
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
      this.statusText = `正在转换照片 ${i + 1}/${this.photos.length}`;
      const jpeg = await this.encodeOne(this.photos[i], size, quality);
      if (!jpeg) {
        this.phase = 'error';
        this.statusText = `第 ${i + 1} 张照片转换失败`;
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
    this.statusText = `正在发送到打印机（共 ${this.progressTotal} 张）…`;
    // 实况窗：打印开始（失败静默降级，不影响打印主流程）
    LiveViewHelper.start(this.progressTotal);
    // 消息通知：任务已提交（开关关闭时静默跳过）
    NotificationHelper.notifyStart(this.progressTotal);
    const result: PrintProgress = await this.discovery.printBatch(this.currentPrinter(), images, opt, (p: PrintProgress) => {
      this.progressPrinted = p.printed;
      this.progressTotal = p.total;
      this.statusText = `正在打印 ${p.printed}/${p.total}`;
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
      this.statusText = `打印完成，共 ${result.total} 张`;
    } else {
      this.phase = 'error';
      // 错误文案直接取自源码错误码映射（PrinterErrors.ets / strings.xml），不臆造、不重复拼接
      this.statusText = result.error.length > 0 ? result.error : this.discovery.lastPrintError;
    }
    // 实况窗：打印结束（完成/中断）
    LiveViewHelper.finish(result.done, result.printed, result.total);
    // 消息通知：完成/失败状态反馈
    const notifDetail: string = result.done ? '' : (result.error.length > 0 ? result.error : this.discovery.lastPrintError);
    NotificationHelper.notifyFinish(result.done, result.printed, result.total, notifDetail);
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
      .onClick(() => { $$.onTap(); })
  }

  build() {
    Column({ space: 0 }) {
      FujiLogo({ logoSize: 24 }).margin({ top: 12, bottom: 8 })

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
            .onClick(() => { if (this.copies > 1 && this.phase !== 'printing') this.copies--; })
          Text(`${this.copies}`).fontSize(16).fontColor(ThemeHelper.textPrimary(this.dark))
          Text('+').fontSize(20).fontColor(ThemeHelper.textSecondary(this.dark))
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
      }
      .width('88%')
      .layoutWeight(1)
      .justifyContent(FlexAlign.Center)

      Button(this.phase === 'printing' ? '打印中…' : (this.phase === 'converting' ? '转换中…' : '开始打印'))
        .fontSize(16)
        .fontColor(Color.White)
        .backgroundColor(ThemeHelper.accent(this.dark))
        .width('88%')
        .height(44)
        .borderRadius(22)
        .enabled(this.phase !== 'printing' && this.phase !== 'converting' && this.photos.length > 0)
        .margin({ bottom: 20 })
        .onClick(() => { this.doPrint(); })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`print_v${this.themeTick}`)
  }
}

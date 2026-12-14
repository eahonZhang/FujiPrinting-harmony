import { ThemeHelper } from '../utils/ThemeHelper';
import { FujiLogo } from '../components/BrandLogo';
import { EditOptions, ImageEditor } from '../utils/ImageEditor';
import { ImageUtil, TargetSize } from '../utils/ImageUtil';
import { FoundPrinter, PrintJobOptions, PrintProgress, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { NavBar } from '../components/NavBar';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';

const TAG: string = 'ComposePage';
const DOMAIN: number = 0x0000;

/** 排版方案：cols/rows 决定网格；photos=需选几张原图；repeats>0 表示同一张重复 N 格（证件照）
 *  ratio=单张证件的宽/高比（源码 LayoutPreviewActivity.initBiLi 的尺寸码→bi 倒数），仅证件照用。 */
interface LayoutOption {
  id: string;
  name: string;
  cols: number;
  rows: number;
  photos: number;
  repeats: number;
  fit: 'cover' | 'contain';
  gap: number;
  /** 该模板固定叠加日期（如「日期模板」） */
  stamp: boolean;
  /** 单张证件宽/高比（=1/bi）。0 表示不约束（拼图/模板用 contain 自适应） */
  ratio?: number;
  /** 源码尺寸码（如 2535=25mm×35mm），仅用于标注依据 */
  printType?: number;
}

interface ComposePhoto {
  uri: string;
  origUri: string;
  edited: boolean;
  /** 编辑时已烧录日期水印，合成时不再按全局 dateStampMode 重复叠加 */
  stamped: boolean;
}

/** 历史简化网格（v0.0.28 起已停用）：源码拼图版式由 PuzzleSelectActivity 的
 *  icon_num_* 模板 + SquarePuzzleView/PuzzleLayout(themeId) 决定，不存在这 5 个固定版式。
 *  主链与旧路径均已重定向到 PuzzleSelectPage，此常量仅为保证重定向当帧 build 不空指针而保留。 */
const PUZZLE_LAYOUTS: LayoutOption[] = [
  { id: 'p2', name: '上下 2 格', cols: 1, rows: 2, photos: 2, repeats: 0, fit: 'cover', gap: 8, stamp: false },
  { id: 'p3', name: '竖排 3 格', cols: 1, rows: 3, photos: 3, repeats: 0, fit: 'cover', gap: 8, stamp: false },
  { id: 'p4', name: '四宫格', cols: 2, rows: 2, photos: 4, repeats: 0, fit: 'cover', gap: 8, stamp: false },
  { id: 'p6', name: '六宫格', cols: 2, rows: 3, photos: 6, repeats: 0, fit: 'cover', gap: 6, stamp: false },
  { id: 'p9', name: '九宫格', cols: 3, rows: 3, photos: 9, repeats: 0, fit: 'cover', gap: 5, stamp: false }
];

/**
 * 证件照版式 —— 严格对齐安卓 DocumentLayoutActivity + LayoutPreviewActivity.initBiLi。
 * 权威依据：
 * - 类型/尺寸名：values-zh-rCN/strings.xml template1-template8；
 * - 张数 mDoucmentType：DocumentLayoutActivity:207-261（GPS_MEASUREMENT_2D/3D 即字符串"2"/"3"）；
 * - 宽高比 bi：LayoutPreviewActivity.initBiLi(461-491) 尺寸码→bi，ratio=1/bi 为宽/高比。
 *
 * 说明：源码排版由 1451 行的自定义 PuzzleView 绘制引擎实现（com/xiaopo/flying/puzzle），
 * 鸿蒙无对应控件，此处按可靠数据层（类型/尺寸/张数/宽高比）对齐，渲染用 contain 网格近似，
 * 保证照片不失真；不逐像素复刻 PuzzleView（其校验逻辑反编译有控制流失真，见审计文档）。
 */
const ID_LAYOUTS: LayoutOption[] = [
  // 签证(template1)：51×51 / 张数2 / bi=1.0 → ratio 1.0（5151）
  { id: 'id_visa', name: '签证 (51mm×51mm)', cols: 2, rows: 1, photos: 1, repeats: 2, fit: 'contain', gap: 12, stamp: false, ratio: 1.0, printType: 5151 },
  // 一寸(template2)：25×35 / 张数12 / bi=1.4 → ratio 0.714（2535）
  { id: 'id_1cun', name: '一寸 (25mm×35mm)', cols: 3, rows: 4, photos: 1, repeats: 12, fit: 'contain', gap: 8, stamp: false, ratio: 0.7143, printType: 2535 },
  // 二寸(template3)：35×45 / 张数6 / bi=1.2857143 → ratio 0.7778（3545）
  { id: 'id_2cun', name: '二寸 (35mm×45mm)', cols: 2, rows: 3, photos: 1, repeats: 6, fit: 'contain', gap: 10, stamp: false, ratio: 0.7778, printType: 3545 },
  // 二代身份证(template4)：33×48 / 张数6 / bi=1.4545455 → ratio 0.6875（3348）
  { id: 'id_idcard', name: '二代身份证 (33mm×48mm)', cols: 2, rows: 3, photos: 1, repeats: 6, fit: 'contain', gap: 10, stamp: false, ratio: 0.6875, printType: 3348 },
  // 中国护照(template5)：33×48 / 张数6 / 同上（3348）
  { id: 'id_passport', name: '中国护照 (33mm×48mm)', cols: 2, rows: 3, photos: 1, repeats: 6, fit: 'contain', gap: 10, stamp: false, ratio: 0.6875, printType: 3348 },
  // 驾驶证(template6)：25×35 / 张数12 / ratio 0.7143（2535）
  { id: 'id_driver', name: '驾驶证 (25mm×35mm)', cols: 3, rows: 4, photos: 1, repeats: 12, fit: 'contain', gap: 8, stamp: false, ratio: 0.7143, printType: 2535 },
  // 结婚证(template7)：53×35 / 张数3 / bi=0.6603774 → ratio 1.5143（5335）
  { id: 'id_marriage', name: '结婚证 (53mm×35mm)', cols: 3, rows: 1, photos: 1, repeats: 3, fit: 'contain', gap: 10, stamp: false, ratio: 1.5143, printType: 5335 },
  // ICAO(template8)：35×45 / 张数6 / ratio 0.7778（3545）
  { id: 'id_icao', name: 'ICAO (35mm×45mm)', cols: 2, rows: 3, photos: 1, repeats: 6, fit: 'contain', gap: 10, stamp: false, ratio: 0.7778, printType: 3545 }
];

// v0.0.30 停用：源码模板列表来自 StencilPrintingActivity:284-288 的 assets/template 目录，
// 下列 4 个固定版式为历史自造网格（源码不存在）。模板链改走 templatePreview→stencilSelect→preview；
// 常量仅保留以保证本帧 build 不空指针（同 v0.0.28 处置 PUZZLE_LAYOUTS 的方式）。
const TEMPLATE_LAYOUTS: LayoutOption[] = [
  { id: 't2', name: '双联', cols: 1, rows: 2, photos: 2, repeats: 0, fit: 'contain', gap: 18, stamp: false },
  { id: 't3', name: '三联', cols: 1, rows: 3, photos: 3, repeats: 0, fit: 'contain', gap: 14, stamp: false },
  { id: 't4', name: '四联', cols: 2, rows: 2, photos: 4, repeats: 0, fit: 'contain', gap: 14, stamp: false },
  { id: 'td', name: '日期模板', cols: 1, rows: 1, photos: 1, repeats: 0, fit: 'contain', gap: 96, stamp: true }
];

/**
 * 排版打印页：拼图 / 证件照 / 模板。
 * 三种模式共用网格合成（ImageUtil.composeGridToJpeg），差异只在网格参数与留白。
 */
@Component
export struct ComposePage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('composeMode') composeMode: string = 'puzzle';   // puzzle | idphoto | template
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('paperSize') paperSize: string = '6英寸';
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  @StorageLink('pickedUris') pickedUris: string[] = [];
  @StorageLink('editedUri') editedUri: string = '';
  @StorageLink('editIndex') editIndex: number = -1;
  @StorageLink('dateStampMode') dateStampMode: string = 'off';
  @StorageLink('printQuality') printQuality: string = 'standard';

  @StorageLink('composeLayoutId') layoutId: string = '';
  @StorageLink('composePhotos') photos: ComposePhoto[] = [];
  @State phase: string = 'idle';       // idle | composing | printing | done | error
  @State statusText: string = PrinterText.SELECT_PHOTO;
  @State progressPrinted: number = 0;
  @State progressTotal: number = 0;
  @State copies: number = 1;

  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  aboutToAppear(): void {
    // v0.0.28：拼图链改为源码三页（PuzzleSelectActivity → PuzzlueActivity → PuzzlePreViewActivity）。
    // 本页 PUZZLE_LAYOUTS 是历史简化的自造网格，不再作为拼图入口；任何旧路径进入都汇入源码链，
    // 避免用户看到与源码不符的页面（PUZZLE_LAYOUTS 仅保留以保证本帧 build 不空指针）。
    if (this.composeMode === 'puzzle') {
      this.currentPage = 'puzzleSelect';
      return;
    }
    // v0.0.30：模板链改为源码四页（PhotoPreviewActivity → StencilPrintingActivity →
    // StencilPreViewActivity → PrintActivity），本页 template 分支的自造网格不再作为入口。
    if (this.composeMode === 'template') {
      AppStorage.setOrCreate('pickerMax', 9);
      AppStorage.setOrCreate('pickerReturnPage', 'templatePreview');
      AppStorage.setOrCreate('pickerBackPage', 'compose');   // 从合成页进选图，返回合成页
      AppStorage.setOrCreate('pickerTitle', PrinterText.SELECT_PHOTOS);
      this.currentPage = 'album';
      return;
    }
    this.consumePicked();
    this.consumeEdited();
  }

  aboutToDisappear(): void {
    // 方案1：共享单例会话不随页面销毁断开
  }

  private title(): string {
    if (this.composeMode === 'idphoto') {
      return '证件照打印';
    }
    if (this.composeMode === 'template') {
      return '模板打印';
    }
    return '拼图打印';
  }

  private layouts(): LayoutOption[] {
    if (this.composeMode === 'idphoto') {
      return ID_LAYOUTS;
    }
    if (this.composeMode === 'template') {
      return TEMPLATE_LAYOUTS;
    }
    return PUZZLE_LAYOUTS;
  }

  private currentLayout(): LayoutOption {
    const list = this.layouts();
    for (const l of list) {
      if (l.id === this.layoutId) {
        return l;
      }
    }
    return list[0];
  }

  private consumePicked(): void {
    if (this.pickedUris.length === 0) {
      return;
    }
    const need: number = this.currentLayout().photos;
    const next: ComposePhoto[] = [];
    for (let i = 0; i < this.pickedUris.length && i < need; i++) {
      const u = this.pickedUris[i];
      next.push({ uri: u, origUri: u, edited: false, stamped: false });
    }
    this.photos = next;
    this.pickedUris = [];
    this.phase = 'idle';
    this.statusText = `${next.length}/${need}${PrinterText.PHOTOS_UNIT}`;
  }

  private consumeEdited(): void {
    if (this.editedUri.length === 0) {
      return;
    }
    const idx: number = this.editIndex;
    if (idx >= 0 && idx < this.photos.length) {
      const next: ComposePhoto[] = this.photos.slice();
      // 编辑页若已按 dateStampMode 烧录日期，标记 stamped，合成时不再重复叠加
      next[idx] = {
        uri: this.editedUri,
        origUri: this.photos[idx].origUri,
        edited: true,
        stamped: this.dateStampMode !== 'off'
      };
      this.photos = next;
    }
    this.editedUri = '';
    this.editIndex = -1;
  }

  private openPicker(need: number): void {
    AppStorage.setOrCreate('pickerMax', need);
    AppStorage.setOrCreate('pickerReturnPage', 'compose');
    AppStorage.setOrCreate('pickerBackPage', 'compose');   // 从合成页进选图，返回合成页
    AppStorage.setOrCreate('pickerTitle', `${need}${PrinterText.PHOTOS_UNIT}`);
    this.currentPage = 'album';
  }

  private openEditor(index: number): void {
    if (this.phase === 'printing' || this.phase === 'composing') {
      return;
    }
    AppStorage.setOrCreate('editSourceUri', this.photos[index].origUri);
    AppStorage.setOrCreate('editReturnPage', 'compose');
    AppStorage.setOrCreate('editIndex', index);
    this.currentPage = 'edit';
  }

  private removePhoto(index: number): void {
    if (this.phase === 'printing' || this.phase === 'composing') {
      return;
    }
    const next: ComposePhoto[] = this.photos.slice();
    next.splice(index, 1);
    this.photos = next;
    this.statusText = next.length > 0 ? `${next.length}${PrinterText.PHOTOS_UNIT}` : PrinterText.SELECT_PHOTO;
  }

  private buildUris(lu: LayoutOption): string[] {
    const uris: string[] = [];
    const cells: number = lu.cols * lu.rows;
    if (this.photos.length === 0) {
      return uris;
    }
    if (lu.repeats > 0) {
      for (let i = 0; i < lu.repeats; i++) {
        uris.push(this.photos[0].uri);
      }
    } else {
      for (let i = 0; i < cells; i++) {
        uris.push(this.photos[i % this.photos.length].uri);
      }
    }
    return uris;
  }

  async doComposeAndPrint(): Promise<void> {
    const lu = this.currentLayout();
    if (this.photos.length === 0) {
      // 源码 PrintActivity:449 toast8（未选图）走 ToastUtil 自动消失
      ImmersiveHelper.showToast(PrinterText.NO_SEL_PHOTO);
      return;
    }
    if (this.phase === 'printing' || this.phase === 'composing') {
      return;
    }
    this.phase = 'composing';
    this.statusText = PrinterText.PLEASE_WAIT;
    this.progressPrinted = 0;
    this.progressTotal = this.copies;

    const uris = this.buildUris(lu);
    const target: TargetSize = ImageUtil.targetSizeForPaper(this.paperSize);
    // 防双水印：任一照片在编辑页已烧录日期，则合成时不再叠加日期
    // （composeGridToJpeg 是对整张合成图统一叠加一次，重复会造成同图双日期）
    const anyStamped: boolean = this.photos.some((p: ComposePhoto) => p.stamped);
    let stamp: string = 'off';
    if (!anyStamped && (lu.stamp || this.dateStampMode !== 'off')) {
      stamp = lu.stamp ? (this.dateStampMode === 'off' ? 'date' : this.dateStampMode) : this.dateStampMode;
    }
    const stampColor: string = AppStorage.get<string>('stampColor') ?? 'white';
    const jpeg = await ImageUtil.composeGridToJpeg(uris, lu.cols, lu.rows, target, 92, lu.fit, lu.gap, stamp, stampColor);
    if (!jpeg) {
      this.phase = 'error';
      // 源码 PrintActivity:111 image_processing_failure 走 ToastUtil；鸿蒙 error 态 build 仍需
      // 红色常驻错误文案（与 PrintPage 一致），否则 statusText 停在 PLEASE_WAIT 被染红误导用户。
      this.statusText = PrinterText.IMAGE_PROCESSING_FAILURE;
      ImmersiveHelper.showToast(PrinterText.IMAGE_PROCESSING_FAILURE);
      return;
    }

    this.phase = 'printing';
    this.statusText = PrinterText.DATA_DELIVERY;

    const opt = new PrintJobOptions();
    opt.copies = this.copies;
    // 0.0.13：参数值严格走源码映射（对齐 PrintPage）
    const paperType: number = this.paperSize === '6英寸' ? 2 : 3;
    opt.bMSize = PrintJobOptions.mediaSize(paperType);
    opt.bPrintLayout = PrintJobOptions.printLayout(paperType);
    opt.bQlty = this.printQuality === 'high' ? 2 : 1;
    // bSharpen 用 PrintJobOptions 默认 0xA0（源码 sharpenValue=4 → GetSarpenValue(4)）

    const printer: FoundPrinter = {
      name: this.selectedModel,
      address: this.printerAddress,
      port: this.printerPort,
      model: this.selectedModel,
      source: 'manual'
    };

    const result: PrintProgress = await this.discovery.printBatch(printer, [jpeg], opt, (p: PrintProgress) => {
      this.progressPrinted = p.printed;
      this.progressTotal = p.total;
      this.statusText = `${PrinterText.PRINT_BUSY} ${p.printed}/${p.total}`;
    });

    if (result.done) {
      this.phase = 'done';
      this.statusText = `${PrinterText.PRINT_COMPLETED}，${PrinterText.REMOVE_PHOTO}`;
    } else {
      this.phase = 'error';
      this.statusText = result.error.length > 0 ? result.error : PrinterText.CONNECT;
    }
    hilog.info(DOMAIN, TAG, `compose print done=${result.done} err=${result.error}`);
  }

  /** 单张预览（编辑后可见效果） */
  @Builder
  photoCell(item: ComposePhoto, index: number) {
    Stack({ alignContent: Alignment.TopEnd }) {
      Image(item.uri)
        .width(72)
        .height(72)
        .objectFit(ImageFit.Cover)
        .borderRadius(6)
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => { this.openEditor(index); })
      if (item.edited) {
        Text('已编辑')
          .fontSize(8)
          .fontColor(Color.White)
          .backgroundColor('#CC000000')
          .padding({ left: 3, right: 3, top: 1, bottom: 1 })
          .borderRadius(3)
          .position({ x: 3, y: 3 })
      }
      if (this.phase !== 'printing' && this.phase !== 'composing') {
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
    .width(72)
    .height(72)
    .margin({ right: 8, bottom: 8 })
  }

  @Builder
  layoutThumb(lu: LayoutOption) {
    Column({ space: 4 }) {
      Column({ space: 2 }) {
        ForEach(Array.from({ length: lu.rows }, (_v: number, r: number) => r), (r: number) => {
          Row({ space: 2 }) {
            ForEach(Array.from({ length: lu.cols }, (_x: number, c: number) => c), (c: number) => {
              Row()
                .width(9)
                .height(9)
                .backgroundColor(this.currentLayout().id === lu.id ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark))
            }, (c: number) => `c${r}-${c}`)
          }
        }, (r: number) => `r${r}`)
      }
      .padding(4)

      // 版式名含尺寸（如「二代身份证 (33mm×48mm)」），需约束在卡片内换行：
      // 卡片加宽到 100 + Text 占满卡片宽 + 最多两行，避免第二行溢出边框、与相邻卡片文字叠在一起。
      Text(lu.name)
        .fontSize(9)
        .fontColor(this.currentLayout().id === lu.id ? ThemeHelper.accent(this.dark) : ThemeHelper.textHint(this.dark))
        .width('100%')
        .maxLines(2)
        .textAlign(TextAlign.Center)
        .lineHeight(12)
    }
    .width(100)
    .padding({ top: 8, bottom: 8 })
    .border({
      width: 1,
      color: this.currentLayout().id === lu.id ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark)
    })
    .borderRadius(8)
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => {
      if (this.phase === 'printing' || this.phase === 'composing') {
        return;
      }
      this.layoutId = lu.id;
      this.photos = [];
      this.phase = 'idle';
      this.statusText = PrinterText.SELECT_PHOTO;
    })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      FujiLogo({ logoSize: 22 }).margin({ top: 10, bottom: 8 })

      NavBar({ title: this.title(), dark: this.dark, fontSize: 18, onBack: () => {
        this.currentPage = 'home';
      } })
      .width('88%')
      .margin({ bottom: 8 })

      // 排版选择
      Scroll() {
        Row({ space: 8 }) {
          ForEach(this.layouts(), (lu: LayoutOption) => {
            this.layoutThumb(lu)
          }, (lu: LayoutOption) => lu.id)
        }
        .padding({ left: 2, right: 2 })
      }
      .width('88%')
      .scrollable(ScrollDirection.Horizontal)
      .scrollBar(BarState.Off)
      .margin({ bottom: 10 })

      // 照片区
      if (this.photos.length === 0) {
        Column({ space: 8 }) {
          Text('🖼').fontSize(36).opacity(0.3)
          Text(`需要 ${this.currentLayout().photos} 张照片`).fontSize(12).fontColor(ThemeHelper.textHint(this.dark))
        }
        .width('88%')
        .height(140)
        .justifyContent(FlexAlign.Center)
        .backgroundColor(ThemeHelper.subtleBg(this.dark))
        .borderRadius(10)
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => {
          if (this.phase !== 'printing' && this.phase !== 'composing') {
            this.openPicker(this.currentLayout().photos);
          }
        })
      } else {
        Scroll() {
          Flex({ wrap: FlexWrap.Wrap }) {
            ForEach(this.photos, (item: ComposePhoto, index: number) => {
              this.photoCell(item, index)
            }, (item: ComposePhoto) => `${item.uri}_${item.edited}`)
          }
          .width('100%')
        }
        .width('88%')
        .height(140)
        .scrollBar(BarState.Off)
      }

      // 三个按钮等宽平铺（layoutWeight 均分），不再与份数挤同一行，
      // 避免主按钮被压成「选...」、「更换背景」压成「更换...」、「预览」压成「...」。
      Row({ space: 8 }) {
        Button(this.photos.length === 0 ? '选择照片' : '重新选择')
          .fontSize(13)
          .fontColor(ThemeHelper.accent(this.dark))
          .backgroundColor(ThemeHelper.cardBg(this.dark))
          .border({ width: 1, color: ThemeHelper.accent(this.dark) })
          .height(36)
          .borderRadius(18)
          .layoutWeight(1)
          .enabled(this.phase !== 'printing' && this.phase !== 'composing')
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.openPicker(this.currentLayout().photos); })
        // 证件照换背景入口（源码 IdPhotoReplaceBackActivity / replace_background）
        if (this.composeMode === 'idphoto') {
          Button(PrinterText.REPLACE_BACKGROUND)
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
            .backgroundColor(ThemeHelper.cardBg(this.dark))
            .border({ width: 1, color: ThemeHelper.accent(this.dark) })
            .height(36)
            .borderRadius(18)
            .layoutWeight(1)
            .enabled(this.photos.length > 0 && this.phase !== 'printing' && this.phase !== 'composing')
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => {
              AppStorage.setOrCreate('composeReturnPage', 'compose');
              this.currentPage = 'idBackground';
            })
          // 证件照排版预览入口（源码 LayoutPreviewActivity / layout_preview）
          Button('预览')
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
            .backgroundColor(ThemeHelper.cardBg(this.dark))
            .border({ width: 1, color: ThemeHelper.accent(this.dark) })
            .height(36)
            .borderRadius(18)
            .layoutWeight(1)
            .enabled(this.photos.length > 0 && this.phase !== 'printing' && this.phase !== 'composing')
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => {
              AppStorage.setOrCreate('composeReturnPage', 'compose');
              AppStorage.setOrCreate('idLayoutName', this.currentLayout().name);
              this.currentPage = 'idLayoutPreview';
            })
        }
      }
      .width('88%')
      .margin({ top: 8 })

      // 份数单独一行；信息拆两行，排版名（含尺寸）独占一行，不再与相纸/日期挤成重叠的一堆。
      Row({ space: 10 }) {
        Text('份数').fontSize(12).fontColor(ThemeHelper.textSecondary(this.dark))
        Text('−').fontSize(18).fontColor(ThemeHelper.textSecondary(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { if (this.copies > 1 && this.phase !== 'printing') this.copies--; })
        Text(`${this.copies}`).fontSize(15).fontColor(ThemeHelper.textPrimary(this.dark))
        Text('+').fontSize(18).fontColor(ThemeHelper.textSecondary(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { if (this.copies < 20 && this.phase !== 'printing') this.copies++; })
        Blank()
        Text(this.dateStampMode === 'off' ? '无日期' : '日期水印')
          .fontSize(12)
          .fontColor(this.dateStampMode === 'off' ? ThemeHelper.textHint(this.dark) : ThemeHelper.accent(this.dark))
      }
      .width('88%')
      .margin({ top: 10 })

      Row({ space: 12 }) {
        Text(`相纸：${this.paperSize}`).fontSize(12).fontColor(ThemeHelper.textHint(this.dark))
        Text(`排版：${this.currentLayout().name}`)
          .fontSize(12)
          .fontColor(ThemeHelper.textHint(this.dark))
          .layoutWeight(1)
          .maxLines(2)
          .textAlign(TextAlign.End)
      }
      .width('88%')
      .margin({ top: 6, bottom: 8 })

      // 状态与进度
      Column({ space: 6 }) {
        if (this.phase === 'printing' || this.phase === 'composing') {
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
          .fontColor(this.phase === 'done' ? ThemeHelper.success(this.dark) : (this.phase === 'error' ? ThemeHelper.danger(this.dark) : ThemeHelper.textHint(this.dark)))
          .textAlign(TextAlign.Center)
          .lineHeight(18)
      }
      .width('88%')
      .layoutWeight(1)
      .justifyContent(FlexAlign.Center)

      Button(this.phase === 'composing' ? '合成中…' : (this.phase === 'printing' ? '打印中…' : '合成并打印'))
        .fontSize(16)
        .fontColor(Color.White)
        .backgroundColor(ThemeHelper.accent(this.dark))
        .width('88%')
        .height(44)
        .borderRadius(22)
        .enabled(this.phase !== 'printing' && this.phase !== 'composing' && this.photos.length > 0)
        .margin({ bottom: 20 })
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => { this.doComposeAndPrint(); })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

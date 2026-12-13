import { NavBar } from '../components/NavBar';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { I2Switch } from '../utils/I2Switch';
import { EditOptions, ImageEditor, RgbaImage } from '../utils/ImageEditor';
import { common } from '@kit.AbilityKit';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 照片预览页 —— 严格对齐安卓 PhotoPreviewActivity（546 行）。
 *
 * 源码依据（逐条核对）：
 * - :117 topTitle = R.string.photo_preview；:118-119 topNext = next_step 并绑定 onClick；
 * - :121-135 加载 photopath 单图到 previewImage，构造 mList（一个 LocalFile）；
 * - :85-95 QuickPrint/NormalPrint 才显示 printCopiesLayout（份数）与 preViewScoreText；
 *   :97-108 其余模式 photoEdit 可见、份数区与分数 GONE；
 * - activity_photo_preview.xml:6 preview_switch = @string/correction(富士自动修正)，
 *   :7 meiji_explain_image → meijiExplainDialog(meiji_complain / understand_the_message)，
 *   :8 photo_edit = @string/Edit；
 * - :145-163 previewSwitch 按 mClass 读 I2SharedPreference 的 5 套开关；
 *   :295-309 点击写回对应 setXxxSwitch 并 checkMasterSwitch；
 * - :238-260 photo_edit 按 classType 分流到 IDPhotoEditActivity / TemplateAlbumEditActivity /
 *   AlbumEditActivity / LocalAlbumEditActivity；空列表 toast8；
 * - :268-289 preView_add/jian 份数上限 20（toast16）、下限 1（toast17）；
 * - :311-334 top_next：开关选中 → imageMeiji()，再 compressImage()，异常 image_processing_failure；
 * - :412-418 gotoPrintActivity：QuickPrint/NormalPrint → PrintPreViewActivity，
 *   TemplatePrint → StencilPrintingActivity，PuzzlePrint → PuzzlueActivity，IdcardPrint → DocumentLayoutActivity。
 *
 * 鸿蒙用 I2Switch（I2SharedPreference 语义）承载 5 套开关；imageMeiji/compressImage 算法不可考，
 * 用 ImageEditor.autoEnhance + exportToCache 渲染近似（v0.0.28 起统一的边界标注）。
 */
/** 与 PrintPage.PrintPhoto / PrintPreviewPage.PreviewPhotoItem 同构 */
interface PreviewPhotoItem {
  uri: string;
  origUri: string;
  edited: boolean;
  stamped: boolean;
}

@Component
export struct PhotoPreviewPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'photoPreview';
  @StorageLink('pickedUris') pickedUris: string[] = [];
  @StorageLink('editedUri') editedUri: string = '';
  @StorageLink('printMode') printMode: string = '一般打印';
  /** PrintPreViewActivity 的 list 语义：编辑后待打印图队列 */
  @StorageLink('printPhotos') photos: PreviewPhotoItem[] = [];
  @State correctionOn: boolean = false;
  @State copies: number = 1;
  @State explain: boolean = false;
  @State statusText: string = '';
  @State busy: boolean = false;
  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  private classType(): string {
    return I2Switch.classTypeOf(this.printMode);
  }

  aboutToAppear(): void {
    this.correctionOn = I2Switch.fixGet(this.classType());
  }

  private uri(): string {
    if (this.editedUri.length > 0) return this.editedUri;
    return this.pickedUris.length > 0 ? this.pickedUris[0] : '';
  }

  /** 源码 :85-95 仅 QuickPrint/NormalPrint 显示份数区 */
  private copiesVisible(): boolean {
    const t = this.classType();
    return t === '1' || t === '2';
  }

  /** 源码 :295-309 preview_switch */
  private toggleCorrection(): void {
    I2Switch.fixSet(this.classType(), !this.correctionOn);
    this.correctionOn = I2Switch.fixGet(this.classType());
  }

  /** 源码 :268-289 preView_add / preView_jian */
  private changeCopies(delta: number): void {
    if (delta > 0) {
      if (this.copies >= 20) {
        ImmersiveHelper.showToast(PrinterText.TOAST16_MAX_COPIES);
        return;
      }
      this.copies = this.copies + 1;
    } else {
      if (this.copies <= 1) {
        ImmersiveHelper.showToast(PrinterText.TOAST17_MIN_COPIES);
        return;
      }
      this.copies = this.copies - 1;
    }
    this.statusText = '';
  }

  /** 源码 :238-260 photo_edit 按 classType 分流 */
  private goEdit(): void {
    if (this.pickedUris.length === 0) {
      this.statusText = PrinterText.TOAST_SELECT_PHOTO;
      return;
    }
    AppStorage.setOrCreate('editReturnPage', 'photoPreview');
    AppStorage.setOrCreate('editSourceUri', this.uri());
    const t = this.classType();
    AppStorage.setOrCreate('editSource', t === '4' ? 'template' : (t === '3' ? 'idphoto'
      : (t === '5' ? 'puzzle' : 'normal')));
    this.currentPage = t === '4' ? 'templateEdit' : 'edit';
  }

  /** 源码 :311-334 top_next → imageMeiji/compressImage → gotoPrintActivity */
  private async next(): Promise<void> {
    if (this.busy) return;
    const uri = this.uri();
    if (uri.length === 0) {
      this.statusText = PrinterText.TOAST_SELECT_PHOTO;
      return;
    }
    this.busy = true;
    try {
      if (this.correctionOn) {
        const src: RgbaImage | undefined = await ImageEditor.load(uri);
        if (src !== undefined) {
          const opt = new EditOptions();
          opt.autoEnhance = true;
          const out = await ImageEditor.exportToCache(src, opt, this.context.cacheDir, 1200, 1800);
          if (out.length > 0) AppStorage.setOrCreate('editedUri', out);
        }
      }
      // 源码 gotoPrintActivity 传 list / integerlist；此处把编辑后照片与份数写入共享队列
      const finalUri: string = this.editedUri.length > 0 ? this.editedUri : uri;
      const list: PreviewPhotoItem[] = [{ uri: finalUri, origUri: uri, edited: this.correctionOn, stamped: false }];
      AppStorage.setOrCreate('printPhotos', list);
      AppStorage.setOrCreate('printCopies', this.copies);
      // gotoPrintActivity(:412-418)：QuickPrint/NormalPrint → PrintPreViewActivity
      const t = this.classType();
      if (t === '4') {
        this.currentPage = 'stencilSelect';
      } else if (t === '5') {
        this.currentPage = 'puzzleEdit';
      } else if (t === '3') {
        this.currentPage = 'compose';
      } else {
        // 主链 PrintPreViewActivity 语义的预览页，top_next 再进打印确认页
        AppStorage.setOrCreate('previewBackPage', 'photoPreview');
        this.currentPage = 'preview';
      }
    } catch (e) {
      this.statusText = PrinterText.IMAGE_PROCESSING_FAILURE;
    } finally {
      this.busy = false;
    }
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.PHOTO_PREVIEW,
        dark: this.dark,
        fontSize: 18,
        rightText: PrinterText.NEXT_STEP,
        onBack: () => { this.currentPage = 'album'; },
        onRight: () => { void this.next(); }
      })

      // 源码 photo_preView_edit_layout：preview_switch(correction) + 说明 + photo_edit(Edit)
      Row({ space: 8 }) {
        Button(PrinterText.CORRECTION)
          .fontSize(13)
          .fontColor(this.correctionOn ? '#FFFFFF' : ThemeHelper.textSecondary(this.dark))
          .backgroundColor(this.correctionOn ? ThemeHelper.accent(this.dark) : ThemeHelper.cardBg(this.dark))
          .height(32)
          .borderRadius(16)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.toggleCorrection(); })
        Button(PrinterText.OPERATING_INSTRUCTIONS)
          .fontSize(11)
          .fontColor(ThemeHelper.textHint(this.dark))
          .backgroundColor(Color.Transparent)
          .height(32)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.explain = !this.explain; })
        Blank()
        Button(PrinterText.EDIT)
          .fontSize(13).fontColor('#FFFFFF')
          .backgroundColor(ThemeHelper.accent(this.dark))
          .height(32).borderRadius(6)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.goEdit(); })
      }
      .width('100%')
      .padding({ left: 12, right: 12, top: 8, bottom: 8 })

      if (this.explain) {
        Column({ space: 8 }) {
          Text(PrinterText.MEIJI_COMPLAIN)
            .fontSize(13).fontColor(ThemeHelper.textPrimary(this.dark)).width('100%')
          Button(PrinterText.UNDERSTAND).fontSize(13).height(30)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.explain = false; })
        }
        .width('100%').padding(12)
        .backgroundColor(ThemeHelper.cardBg(this.dark)).borderRadius(8)
      }

      Column() {
        if (this.uri().length > 0) {
          Image(this.uri()).objectFit(ImageFit.Contain).width('100%').height('100%')
        } else {
          Text(PrinterText.TOAST_SELECT_PHOTO).fontSize(14).fontColor(ThemeHelper.textHint(this.dark))
        }
      }.layoutWeight(1).width('100%').padding(8)

      // 源码 printCopiesLayout：仅 QuickPrint/NormalPrint 显示（preView_jian / preView_Copies / preView_add）
      if (this.copiesVisible()) {
        Row({ space: 16 }) {
          Button('−').fontSize(20).width(44).height(36)
            .backgroundColor(ThemeHelper.cardBg(this.dark))
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.changeCopies(-1); })
          Text(`${this.copies}`).fontSize(22).fontColor(ThemeHelper.textPrimary(this.dark))
          Button('+').fontSize(20).width(44).height(36)
            .backgroundColor(ThemeHelper.cardBg(this.dark))
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.changeCopies(1); })
        }.width('100%').justifyContent(FlexAlign.Center).padding({ bottom: 16 })
      }

      if (this.statusText.length > 0) {
        Text(this.statusText).fontSize(13).fontColor(ThemeHelper.accent(this.dark))
          .padding({ left: 12, right: 12, bottom: 12 }).maxLines(2)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`pp_v${this.themeTick}`)
  }
}

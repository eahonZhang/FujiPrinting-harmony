import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { EditOptions, ImageEditor, RgbaImage } from '../utils/ImageEditor';
import { common } from '@kit.AbilityKit';
import { I2Switch } from '../utils/I2Switch';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 模板打印链的照片预览页 —— 严格对齐安卓 PhotoPreviewActivity（TemplatePrint 分支，546 行）。
 *
 * 源码依据（逐条核对）：
 * - :117 topTitle = R.string.photo_preview（相机拍照预览）；:118 topNext 可见且 setText(next_step)；
 * - :100-108 classType=TemplatePrint 时 photoEdit 可见、printCopiesLayout / preViewScoreText GONE；
 * - activity_photo_preview.xml:6 preview_switch 是 CustomTextView，text=@string/correction（富士自动修正），
 *   app:isSelected 表示选中态；:7 meiji_explain_image → meijiExplainDialog（:357-385），
 *   说明文案 meiji_complain，按钮 understand_the_message（知道了）；
 * - :8 photo_edit 按钮 text=@string/Edit；:238-247 TemplatePrint 分支跳 TemplateAlbumEditActivity；
 * - :145-163 previewSwitch 读 I2SharedPreference.getTemplateModeSwitch；:295-309 点击按 classType
 *   写回 setTemplateModeSwitch 并 checkMasterSwitch；
 * - :311-334 top_next：先 imageMeiji()（开关选中时）→ compressImage() → gotoPrintActivity()；
 *   异常提示 image_processing_failure；空列表提示 toast8；
 * - :412-418 gotoPrintActivity 的 TemplatePrint 分支 → StencilPrintingActivity，putExtra("classType", mClass) + list。
 *
 * 渲染边界：源码 imageMeiji()/compressImage() 的算法在反编译产物中不可考，本页用 ImageEditor 的
 * autoEnhance + exportToCache 做「富士自动修正」近似（v0.0.28 起统一标注的渲染近似边界）。
 */
@Component
export struct TemplatePreviewPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'templatePreview';
  @StorageLink('pickedUris') pickedUris: string[] = [];
  @StorageLink('editedUri') editedUri: string = '';
  /** 源码 PhotoPreviewActivity:159-160 getTemplateModeSwitch（classType=TemplatePrint='4'） */
  @StorageLink('templateModeSwitch') templateAutoFix: boolean = false;
  @State statusText: string = '';
  @State explain: boolean = false;
  @State busy: boolean = false;
  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  private currentUri(): string {
    if (this.editedUri.length > 0) return this.editedUri;
    return this.pickedUris.length > 0 ? this.pickedUris[0] : '';
  }

  /** 源码 :145-163 / :295-309 preview_switch：按 classType 读写模板模式开关 */
  private toggleCorrection(): void {
    I2Switch.fixSet(I2Switch.classTypeOf('模板打印'), !this.templateAutoFix);
  }

  /** 源码 :238-247 photo_edit → TemplateAlbumEditActivity(list) */
  private goEdit(): void {
    AppStorage.setOrCreate('editReturnPage', 'templatePreview');
    this.currentPage = 'templateEdit';
  }

  /** 源码 :311-334 top_next → imageMeiji/compressImage → gotoPrintActivity(:412-418) */
  private async next(): Promise<void> {
    if (this.busy) return;
    const uri = this.currentUri();
    if (uri.length === 0) {
      this.statusText = PrinterText.TOAST_SELECT_PHOTO;
      return;
    }
    this.busy = true;
    try {
      if (this.templateAutoFix) {
        // 源码 previewSwitch.isSelected() → imageMeiji()；算法不可考，autoEnhance 为渲染近似
        const src: RgbaImage | undefined = await ImageEditor.load(uri);
        if (src !== undefined) {
          const opt = new EditOptions();
          opt.autoEnhance = true;
          const out = await ImageEditor.exportToCache(src, opt, this.context.cacheDir, 1200, 1800);
          if (out.length > 0) {
            AppStorage.setOrCreate('editedUri', out);
          }
        }
      }
      // 源码 gotoPrintActivity TemplatePrint → StencilPrintingActivity
      this.currentPage = 'stencilSelect';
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
        // 源码 PhotoPreviewActivity.mBackClick=finish() → 回选图页（album）；与系统返回键一致
        onBack: () => { this.currentPage = 'album'; },
        onRight: () => { void this.next(); }
      })

      // 源码 photo_preView_edit_layout：preview_switch(correction) + meiji_explain_image + photo_edit(Edit)
      Row({ space: 8 }) {
        Button(PrinterText.CORRECTION)
          .fontSize(13)
          .fontColor(this.templateAutoFix ? '#FFFFFF' : ThemeHelper.textSecondary(this.dark))
          .backgroundColor(this.templateAutoFix ? ThemeHelper.accent(this.dark) : ThemeHelper.cardBg(this.dark))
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
          .fontSize(13)
          .fontColor('#FFFFFF')
          .backgroundColor(ThemeHelper.accent(this.dark))
          .height(32)
          .borderRadius(6)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.goEdit(); })
      }
      .width('100%')
      .padding({ left: 12, right: 12, top: 8, bottom: 8 })

      // 源码 meijiExplainDialog：说明文案 + understand_the_message（知道了）
      if (this.explain) {
        Column({ space: 8 }) {
          Text(PrinterText.MEIJI_COMPLAIN)
            .fontSize(13)
            .fontColor(ThemeHelper.textPrimary(this.dark))
            .width('100%')
          Button(PrinterText.UNDERSTAND)
            .fontSize(13)
            .height(30)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.explain = false; })
        }
        .width('100%')
        .padding(12)
        .backgroundColor(ThemeHelper.cardBg(this.dark))
        .borderRadius(8)
      }

      // 源码 previewImage（Glide centerInside）
      Column() {
        if (this.currentUri().length > 0) {
          Image(this.currentUri())
            .objectFit(ImageFit.Contain)
            .width('100%')
            .height('100%')
        } else {
          Text(PrinterText.TOAST_SELECT_PHOTO)
            .fontSize(14)
            .fontColor(ThemeHelper.textHint(this.dark))
        }
      }
      .layoutWeight(1)
      .width('100%')
      .padding(8)

      if (this.statusText.length > 0) {
        Text(this.statusText)
          .fontSize(13)
          .fontColor(ThemeHelper.accent(this.dark))
          .padding({ left: 12, right: 12, bottom: 12 })
          .maxLines(2)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`tpv_v${this.themeTick}`)
  }
}

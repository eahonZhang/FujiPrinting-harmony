import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { common } from '@kit.AbilityKit';
import { EditOptions, FilterPreset, FILTER_PRESETS, ImageEditor, RgbaImage } from '../utils/ImageEditor';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';

/**
 * 模板打印链的图片编辑页 —— 严格对齐安卓 TemplateAlbumEditActivity（1036 行）。
 *
 * 源码依据（逐条核对）：
 * - :204 editLayout.topNext 可见；:205 topTitle=R.string.photo_edit（图片编辑）；:206 topNext.setText(complete)；
 * - :188-198 mFragments 依次 = TypographyTempFragment、FilterTempFragment、AddTextFragment；:235 setCurrentItem(0)；
 * - local_template_edits_layout.xml 底部 button_bottom 三个 TextView：
 *   edit_text_pan=@string/Coloring(调色) → :387-395 setCurrentItem(0)；
 *   edit_text_bian=@string/filter(滤镜) → :366-374 setCurrentItem(1)；
 *   edit_text_moudle=@string/add_text(添加文字) → :376-384 setCurrentItem(2)；
 * - 侧边：edit_cancel_text=@string/reset(重置)、edit_save_text=@string/save(保存)、
 *   edit_image_left / edit_image_right 左右切图；edit_image_revoleTest(rotate) 默认 gone；
 * - onClick 分支 :275 photo_edit_please、:292/:325/:368/:378/:389/:399 photo_save_please、
 *   :346 photo_edit_please（保存时未编辑）、:250/:262 initDialog(photo_unsave_tip)；
 * - 保存结果文案 edit_save / edit_save_failure2（:540/:546，StencilPrintingActivity 同套）。
 * - TypographyTempFragment:51-55 三个 SeekBar（edit_sun_seekBar / edit_brightness_seekBar /
 *   edit_contrast_seekBar），activity_typography_fragment_layout.xml 文案
 *   coloring_brightness=饱和度、coloring_contrast=对比度、coloring_sun=亮度；
 * - AddTextFragment:91-98 addtext_ed 输入框 + layout_align / text_color_recycle / text_font_recycle。
 *
 * 渲染边界：滤镜预设、颜色/字体列表的具体数据在反编译产物中不可考，沿用项目既有
 * FILTER_PRESETS 与中性色块做「渲染近似」；三个 SeekBar 与 imageMeiji 之外的编辑走 ImageEditor。
 */
@Component
export struct TemplateEditPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'templateEdit';
  @StorageLink('pickedUris') pickedUris: string[] = [];
  @StorageLink('editedUri') editedUri: string = '';
  @State tab: number = 0;             // 源码 edit_list_vp.setCurrentItem(0)
  @State pos: number = 0;             // location_position
  @State edited: boolean = false;     // 源码 isBeenSaved / isEditedText 的编辑态
  @State statusText: string = '';
  @State textInput: string = '';
  @State colorIdx: number = 0;
  @State fontIdx: number = 0;
  @State opt: EditOptions = new EditOptions();
  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  private uri(): string {
    if (this.editedUri.length > 0) return this.editedUri;
    return this.pickedUris.length > 0 ? this.pickedUris[this.pos] : '';
  }

  /** AddTextFragment 的 text_color_recycle 渲染近似色块（源码仅给色块 ImageButton，无具体色值） */
  private overlayColor(): string {
    const colors: string[] = ['#FFFFFF', '#000000', '#E4002B', '#005BAC'];
    return colors[this.colorIdx];
  }

  /** AddTextFragment 的 text_font_recycle 字号近似（toast745=字体） */
  private overlaySize(): number {
    return 18 + this.fontIdx * 4;
  }

  /** 源码 :275-288 edit_cancel_text：未编辑提示 photo_edit_please，否则清除编辑态 */
  private reset(): void {
    if (!this.edited) {
      this.statusText = PrinterText.PHOTO_EDIT_PLEASE;
      return;
    }
    this.opt = new EditOptions();
    this.textInput = '';
    this.edited = false;
    this.statusText = '';
  }

  /** 源码 :290-330 edit_image_left / right：已保存未提交时提示 photo_save_please */
  private move(delta: number): void {
    if (this.pickedUris.length === 0) return;
    if (this.edited) {
      this.statusText = PrinterText.PHOTO_SAVE_PLEASE;
      return;
    }
    const n = this.pickedUris.length;
    this.pos = (this.pos + delta + n) % n;
    this.editedUri = '';
    this.statusText = '';
  }

  /** 源码 :344-364 edit_save_text：未编辑提示，编辑过则保存并禁用 top_next 直至完成 */
  private async save(): Promise<void> {
    if (!this.edited) {
      this.statusText = PrinterText.PHOTO_EDIT_PLEASE;
      return;
    }
    const src: RgbaImage | undefined = await ImageEditor.load(this.uri());
    if (src === undefined) {
      this.statusText = PrinterText.EDIT_SAVE_FAILURE;
      return;
    }
    const out = await ImageEditor.exportToCache(src, this.opt, this.context.cacheDir, 1200, 1800);
    if (out.length === 0) {
      this.statusText = PrinterText.EDIT_SAVE_FAILURE;
      return;
    }
    AppStorage.setOrCreate('editedUri', out);
    // 对齐源码 LocalAlbumEditActivity :431/:445/:540 的 ToastUtil.showToast(edit_save)：
    // 保存成功是一次性反馈，用光感 Toast（自动消失 + 随光感强度），不再常驻 statusText。
    ImmersiveHelper.showToast(PrinterText.EDIT_SAVE_OK);
    this.statusText = '';
    this.edited = false;
  }

  /** 源码 :397-399 top_next(complete)：未保存提示 photo_save_please */
  private complete(): void {
    if (this.edited) {
      this.statusText = PrinterText.PHOTO_SAVE_PLEASE;
      return;
    }
    this.currentPage = 'templatePreview';
  }

  @Builder
  AdjustRow(label: string, value: number, on: (v: number) => void) {
    Row({ space: 10 }) {
      Text(label).fontSize(13).fontColor(ThemeHelper.textSecondary(this.dark)).width(48)
      Slider({ value: value, min: -100, max: 100, step: 1, style: SliderStyle.OutSet })
        .layoutWeight(1)
        .selectedColor(ThemeHelper.accent(this.dark))
        .onChange((v: number) => { on(Math.round(v)); })
      Text(`${value}`).fontSize(12).fontColor(ThemeHelper.textHint(this.dark)).width(34).textAlign(TextAlign.End)
    }
    .width('100%')
    .padding({ top: 4, bottom: 4 })
  }

  @Builder
  Panel() {
    if (this.tab === 0) {
      // TypographyTempFragment：三个 SeekBar（源码标签顺序 亮度/对比度/饱和度）
      Column() {
        this.AdjustRow('亮度', this.opt.brightness, (v: number) => {
          this.opt.brightness = v; this.opt = this.opt.clone(); this.edited = true;
        })
        this.AdjustRow('对比度', this.opt.contrast, (v: number) => {
          this.opt.contrast = v; this.opt = this.opt.clone(); this.edited = true;
        })
        this.AdjustRow('饱和度', this.opt.saturation, (v: number) => {
          this.opt.saturation = v; this.opt = this.opt.clone(); this.edited = true;
        })
      }.width('100%')
    } else if (this.tab === 1) {
      // FilterTempFragment：滤镜列表（FILTER_PRESETS 为项目既有渲染近似数据）
      Scroll() {
        Flex({ wrap: FlexWrap.Wrap }) {
          ForEach(FILTER_PRESETS, (f: FilterPreset) => {
            Text(f.name)
              .fontSize(13)
              .fontColor(this.opt.filter === f.id ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
              .padding({ left: 10, right: 10, top: 6, bottom: 6 })
              .margin({ right: 6, bottom: 6 })
              .backgroundColor(ThemeHelper.cardBg(this.dark))
              .borderRadius(14)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => {
                this.opt.filter = f.id; this.opt = this.opt.clone(); this.edited = true;
              })
          }, (f: FilterPreset) => f.id)
        }.width('100%')
      }.scrollable(ScrollDirection.Horizontal).height(70).width('100%')
    } else {
      // AddTextFragment：addtext_ed(文字内容:) + text_font_recycle(文字字体:) + text_color_recycle(文字颜色:)
      // + layout_align(imageview_align_horizontal / imageview_align_vertical)。
      // 文案逐字取自 activity_template_edit_addtext.xml 的 toast743/744/746 与 toast745(字体)。
      // StickerView/TextObject 是「文字/图片贴图对象画布」（OperateUtils.java:92/118/150-164 用
      // TextObject/ImageObject + sticker_rotate/delete/createnew 三个操作图标），不是素材列表；
      // 鸿蒙侧无对应控件，用 ArkUI 叠加层做渲染近似，不造素材名称与贴图文案。
      Column({ space: 6 }) {
        Row({ space: 8 }) {
          Text(PrinterText.TEXT_CONTENT).fontSize(12).fontColor(ThemeHelper.textSecondary(this.dark))
          TextInput({ placeholder: PrinterText.ADD_TEXT, text: this.textInput })
            .fontSize(13).height(32).layoutWeight(1)
            .onChange((v: string) => { this.textInput = v; this.edited = true; })
        }.width('100%')
        Row({ space: 8 }) {
          Text(PrinterText.TEXT_FONT).fontSize(12).fontColor(ThemeHelper.textSecondary(this.dark))
          Text(`${PrinterText.TEXT_FONT_LABEL} ${this.fontIdx + 1}`)
            .fontSize(12)
            .fontColor(ThemeHelper.accent(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.fontIdx = (this.fontIdx + 1) % 3; this.edited = true; })
          Blank()
          Text(PrinterText.TEXT_COLOR).fontSize(12).fontColor(ThemeHelper.textSecondary(this.dark))
          ForEach(['#FFFFFF', '#000000', '#E4002B', '#005BAC'], (c: string, i: number) => {
            Column()
              .width(22).height(22).borderRadius(11)
              .backgroundColor(c)
              .border({ width: this.colorIdx === i ? 2 : 0, color: ThemeHelper.accent(this.dark) })
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.colorIdx = i; this.edited = true; })
          }, (c: string) => c)
        }.width('100%')
      }.width('100%')
    }
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.PHOTO_EDIT,
        dark: this.dark,
        fontSize: 18,
        rightText: PrinterText.COMPLETE,
        onBack: () => { this.currentPage = 'templatePreview'; },
        onRight: () => { this.complete(); }
      })

      // 中间图片 + 左右切图 / reset / save（源码 local_template_edits_layout.xml 的 50dp 侧栏）
      Row() {
        Column() {
          // 50dp 窄栏内 Button 默认 padding 会把两字中文挤成"..."，改用 Text 自绘保证文字完整
          Text(PrinterText.RESET)
            .fontSize(11).width(46).height(32).textAlign(TextAlign.Center)
            .backgroundColor(ThemeHelper.cardBg(this.dark))
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .borderRadius(6)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.reset(); })
        }.width(50).height('100%').justifyContent(FlexAlign.End).padding({ bottom: 10 })

        // StickerView/TextObject 的文字对象用 ArkUI 叠加层做渲染近似（不烧录进像素）
        Stack({ alignContent: Alignment.BottomStart }) {
          if (this.uri().length > 0) {
            Image(this.uri()).objectFit(ImageFit.Contain).width('100%').height('100%')
          } else {
            Text(PrinterText.TOAST_SELECT_PHOTO).fontSize(13).fontColor(ThemeHelper.textHint(this.dark))
          }
          if (this.textInput.length > 0) {
            Text(this.textInput)
              .fontSize(this.overlaySize())
              .fontColor(this.overlayColor())
              .maxLines(2)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
              .padding(10)
          }
        }.layoutWeight(1).height('100%')

        Column({ space: 8 }) {
          Button('‹').fontSize(20).height(32).backgroundColor(Color.Transparent)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.move(-1); })
          Button('›').fontSize(20).height(32).backgroundColor(Color.Transparent)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.move(1); })
          Blank()
          Text(PrinterText.SAVE)
            .fontSize(11).width(46).height(32).textAlign(TextAlign.Center)
            .backgroundColor(ThemeHelper.cardBg(this.dark))
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .borderRadius(6)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { void this.save(); })
        }.width(50).height('100%').justifyContent(FlexAlign.End).padding({ bottom: 10 })
      }
      .layoutWeight(1)
      .width('100%')
      .padding({ top: 8, bottom: 8 })

      // 源码 edit_list_vp（三个 Fragment）
      Column() { this.Panel() }
        .width('100%')
        .height(96)
        .padding({ left: 12, right: 12 })

      // 源码 button_bottom 三个等宽 TextView
      Row() {
        Text(PrinterText.COLORING)
          .fontSize(14)
          .fontColor(this.tab === 0 ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
          .layoutWeight(1).textAlign(TextAlign.Center)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.tab = 0; })
        Text(PrinterText.FILTER)
          .fontSize(14)
          .fontColor(this.tab === 1 ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
          .layoutWeight(1).textAlign(TextAlign.Center)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.tab = 1; })
        Text(PrinterText.ADD_TEXT)
          .fontSize(14)
          .fontColor(this.tab === 2 ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
          .layoutWeight(1).textAlign(TextAlign.Center)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.tab = 2; })
      }.width('100%').height(48).backgroundColor(ThemeHelper.cardBg(this.dark))

      if (this.statusText.length > 0) {
        Text(this.statusText).fontSize(13).fontColor(ThemeHelper.accent(this.dark))
          .padding({ left: 12, right: 12, bottom: 10 }).maxLines(2)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`te_v${this.themeTick}`)
  }
}

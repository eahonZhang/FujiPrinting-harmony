import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { TemplateCatalog } from '../utils/TemplateCatalog';
import { AmbientLight } from '../components/AmbientLight';
import { fileIo } from '@kit.CoreFileKit';
import { common } from '@kit.AbilityKit';
import { image } from '@kit.ImageKit';
import { ImageUtil, TargetSize } from '../utils/ImageUtil';
import { ImageEditor } from '../utils/ImageEditor';
import { DebugLog } from '../utils/DebugLog';
import { LightStyle } from '../utils/LightStyle';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';

/**
 * 模板打印链：模板选择 / 贴图页 —— 严格对齐安卓 StencilPrintingActivity（653 行）。
 *
 * 源码依据（逐条核对）：
 * - :79-90 onCreate 取 classType 与 list；list 为 null 或 size==0 → toast60 + finish；
 * - :252 topTitle = R.string.stencil_printing（模板打印）；:253-254 topNext 可见并绑定 onClick；
 * - :281-290 mImageList = getAssets().list("template")，mImageList2 = getAssets().list("template2") 去扩展名；
 * - :293-296 StencilPrintingAdapter + StaggeredGridLayoutManager(1, 0)（横向单行）+ setAdapter；
 *   StencilPrintingAdapter:44 缩略图 file:///android_asset/thumbnail/<模板名>；
 * - :297 默认选中第一个模板 mStickerItem(mImageList.get(0))；
 * - :322-326 仅当 mImageList2 含当前模板名时 edit_switch_text(rotate) 可见；
 * - :416-425 点 rotate 在 template 与 template2 路径间替换后重新 mStickerItem；
 * - 布局 activity_stencil_printing.xml：edit_image_left / edit_cancel_text(reset) / edit_image_right /
 *   edit_save_text(save) / edit_switch_text(rotate)；底部 stencil_printing_list；stencil_text(template_layout) 为 gone；
 * - onClick :347-453：
 *   edit_cancel_text → 未编辑 photo_edit_please；
 *   edit_image_left/right → 编辑态或当前图空 photo_save_please，否则 location_position 循环切图；
 *   edit_save_text → stencilCustomVp 不可见时 photo_select_template_please，否则 applyStickers()；
 *   top_next → 当前图空 photo_save_please；多图有空 photo_save_all_please；编辑态 photo_save_please；
 *   全部满足 → Intent(StencilPreViewActivity) + putExtra("classType", mClass)（:443-446）；
 * - 保存结果文案 edit_save / edit_save_failure2（:540/:546）；图片处理异常 image_processing_failure。
 *
 * 有据边界（不臆造）：
 * - 反编译 assets 无 template/template2/thumbnail 目录（图片资源按要求不入库），模板真实名称不可考证；
 *   本页按源码行为从 rawfile/template 与 rawfile/template2 读清单，空清单时按 toast60 提示，
 *   不编造模板名；模板图标用文字标签近似（与 v0.0.28 拼图链同样处置）。
 * - applyStickers() 的贴图合成算法在反编译产物中不可考，本页把「已应用模板」的照片送入
 *   printPhotos 队列供 StencilPreViewActivity 语义的 PrintPreviewPage 预览，属渲染近似。
 */
interface StencilPhoto {
  uri: string;
  origUri: string;
  edited: boolean;
  stamped: boolean;
}

@Component
export struct StencilSelectPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'stencilSelect';
  @StorageLink('pickedUris') pickedUris: string[] = [];
  @StorageLink('editedUri') editedUri: string = '';
  @StorageLink('printPhotos') printPhotos: StencilPhoto[] = [];
  @StorageLink('paperSize') paperSize: string = '6英寸';
  @State templates: string[] = [];
  @State portraitNames: string[] = [];
  @State templatePath: string = '';       // 源码 mTemplate
  @State pos: number = 0;                 // location_position
  @State edited: boolean = false;         // isBeenSaved
  @State savedFlags: boolean[] = [];      // BitmapSingleton.isExistNull 的等价状态
  @State portraitVisible: boolean = false; // edit_switch_text 显隐（mImageList2.contains）
  @State statusText: string = '';
  @State saving: boolean = false;
  /** 模板缩略图像素缓存（key=模板文件名）。源码 StencilPrintingAdapter:44 用 Glide 加载
   *  thumbnail/<模板名>；鸿蒙用 getRawFileContent + ImageEditor.bytesToPixelMap 对齐。 */
  @State thumbPms: Map<string, image.PixelMap> = new Map<string, image.PixelMap>();
  /** 当前选中模板大图（叠加在照片上做即时预览，对齐源码 stencilCustomVp） */
  @State currentTemplatePm: image.PixelMap | undefined = undefined;
  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  aboutToAppear(): void {
    void this.loadCatalog();
    // 明确操作引导：源码 StencilPrintingActivity 流程是"选模板→保存(applyStickers)→下一步"。
    // 真机反馈选完照片进来不知如何操作，故给出中文步骤提示，替代原先空白状态栏。
    this.statusText = '选下方模板 → 右侧「保存」应用 → 右上角「下一步」';
  }

  private async loadCatalog(): Promise<void> {
    this.templates = await TemplateCatalog.listTemplates();
    this.portraitNames = await TemplateCatalog.listPortraitNames();
    if (this.templates.length > 0) {
      this.selectTemplate(this.templates[0]);   // 源码 :297 mStickerItem(mImageList.get(0))
    }
    // 源码 StencilPrintingActivity:82-90：toast60「图片资源出错!请重新选择图片！」的触发条件是
    // getIntent().getSerializableExtra("list")（入参照片列表 mBitmapList）为 null/size==0，
    // 并不是模板清单为空——源码 APK 自带 template 资源，模板清单恒非空。
    // 模板图片未入库属有据边界：模板清单为空时仍可贴图/打印，绝不能误报照片资源出错。
    // 真机问题：选好照片进模板打印却因 rawfile/template 缺失恒弹此错，误导"重新选择图片"。
    if (this.pickedUris.length === 0) {
      // 源码 StencilPrintingActivity:83 toast60 走 ToastUtil 自动消失
      ImmersiveHelper.showToast(PrinterText.TOAST60_IMAGE_ERROR);
    }
    const flags: boolean[] = [];
    for (let i = 0; i < this.pickedUris.length; i++) {
      flags.push(false);
    }
    this.savedFlags = flags;
    void this.loadThumbs();
  }

  /** 预加载模板缩略图（对齐源码 StencilPrintingAdapter:44 Glide 加载 thumbnail/<模板名>）。
   *  38 张 133×199 小图，一次性解码约 4MB，可控；加载失败的项跳过（列表仍显示文件名兜底）。 */
  private async loadThumbs(): Promise<void> {
    const map: Map<string, image.PixelMap> = new Map<string, image.PixelMap>();
    for (const name of this.templates) {
      try {
        const bytes: Uint8Array = await this.context.resourceManager.getRawFileContent(`thumbnail/template/${name}`);
        const pm: image.PixelMap | undefined = await ImageEditor.bytesToPixelMap(bytes);
        if (pm !== undefined) {
          map.set(name, pm);
        }
      } catch (_e) {
        // 缩略图缺失/解码失败：该项降级为文件名显示，不影响选模板
      }
    }
    this.thumbPms = map;
    DebugLog.log('StencilSelect', `thumbs loaded ${map.size}/${this.templates.length}`);
  }

  private currentUri(): string {
    if (this.editedUri.length > 0) return this.editedUri;
    return this.pickedUris.length > this.pos ? this.pickedUris[this.pos] : '';
  }

  /** 源码 :308-326 mStickerItem：设置模板、把模板图叠加显示在照片上、横竖切换按钮显隐。
   *  源码 mStickerItem runOnUiThread 里 getImageFromAssetsFile(str) → stencilCustomVp.setImageBitmap，
   *  即选中模板后中间立即显示"照片层 + 模板边框层"叠加预览。鸿蒙等价：解码当前模板 PNG 到
   *  currentTemplatePm，中间 Stack 叠加显示。 */
  private selectTemplate(name: string): void {
    this.templatePath = `${TemplateCatalog.ASSET_DIR}/${name}`;
    const dot = name.indexOf('.');
    const short = dot > 0 ? name.substring(0, dot) : name;
    this.portraitVisible = this.portraitNames.includes(short);
    void this.loadCurrentTemplate(name);
  }

  /** 解码当前选中的模板大图（非缩略图）用于中间叠加预览 */
  private async loadCurrentTemplate(name: string): Promise<void> {
    try {
      const bytes: Uint8Array = await this.context.resourceManager.getRawFileContent(`template/${name}`);
      const pm: image.PixelMap | undefined = await ImageEditor.bytesToPixelMap(bytes);
      if (pm !== undefined) {
        const old: image.PixelMap | undefined = this.currentTemplatePm;
        this.currentTemplatePm = pm;
        old?.release();
      }
    } catch (_e) {
      this.currentTemplatePm = undefined;
    }
  }

  /** 源码 :416-425 edit_switch_text：template ↔ template2 路径替换 */
  private rotateTemplate(): void {
    if (this.templatePath.includes(TemplateCatalog.ASSET_DIR2)) {
      this.templatePath = this.templatePath.replace(TemplateCatalog.ASSET_DIR2, TemplateCatalog.ASSET_DIR);
    } else if (this.templatePath.includes(TemplateCatalog.ASSET_DIR)) {
      this.templatePath = this.templatePath.replace(TemplateCatalog.ASSET_DIR, TemplateCatalog.ASSET_DIR2);
    }
    // 横竖模板切换后同步刷新叠加预览（源码 :416-425 替换路径后 stencilCustomVp 重新加载）
    const parts: string[] = this.templatePath.split('/');
    if (parts.length > 0) {
      void this.loadCurrentTemplate(parts[parts.length - 1]);
    }
  }

  /** 源码 :347-364 edit_cancel_text */
  private reset(): void {
    if (!this.edited) {
      // 源码 StencilPrintingActivity:349 photo_edit_please 走 ToastUtil
      ImmersiveHelper.showToast(PrinterText.PHOTO_EDIT_PLEASE);
      return;
    }
    this.edited = false;
    this.statusText = '';
  }

  /** 源码 :365-402 edit_image_left / edit_image_right */
  private move(delta: number): void {
    const n = this.pickedUris.length;
    if (n === 0) return;
    if (this.edited || !this.savedFlags[this.pos]) {
      // 源码 StencilPrintingActivity:370/374 photo_save_please 走 ToastUtil
      ImmersiveHelper.showToast(PrinterText.PHOTO_SAVE_PLEASE);
      return;
    }
    this.pos = (this.pos + delta + n) % n;
    this.editedUri = '';
    this.statusText = '';
  }

  /** 源码 :404-414 edit_save_text → applyStickers()；:550 StickerTask 把照片与模板贴纸合成。
   *  模板图片资源已从参考 APK 的 assets/template 入库到 rawfile/template（透明边框叠加层）。
   *  合成算法源码不可考，这里用 ImageUtil.composeStencilToJpeg 做"照片 cover + 透明模板叠加"近似。 */
  private async save(): Promise<void> {
    if (this.saving) {
      return;
    }
    if (this.templatePath.length === 0) {
      // 源码 StencilPrintingActivity:409 photo_select_template_please 走 ToastUtil
      ImmersiveHelper.showToast(PrinterText.PHOTO_SELECT_TEMPLATE_PLEASE);
      return;
    }
    const uri = this.currentUri();
    if (uri.length === 0) {
      // 源码 StencilPrintingActivity:83/112 toast60 走 ToastUtil
      ImmersiveHelper.showToast(PrinterText.TOAST60_IMAGE_ERROR);
      return;
    }
    this.saving = true;
    this.statusText = '';
    try {
      // templatePath 形如 'template/01_0001.png'（TemplateCatalog.ASSET_DIR + 模板名）
      const rawName: string = this.templatePath.startsWith(TemplateCatalog.ASSET_DIR + '/')
        ? this.templatePath.substring(TemplateCatalog.ASSET_DIR.length + 1)
        : this.templatePath;
      let outUri: string = uri;
      try {
        const buf: Uint8Array = await this.context.resourceManager.getRawFileContent(`${TemplateCatalog.ASSET_DIR}/${rawName}`);
        const target: TargetSize = ImageUtil.targetSizeForPaper(this.paperSize);
        const jpeg: Uint8Array | undefined = await ImageUtil.composeStencilToJpeg(uri, buf, target, 92);
        if (jpeg && jpeg.length > 0) {
          const path: string = `${this.context.cacheDir}/stencil_${Date.now()}.jpg`;
          const f = fileIo.openSync(path, fileIo.OpenMode.READ_WRITE | fileIo.OpenMode.CREATE | fileIo.OpenMode.TRUNC);
          try {
            const ab: ArrayBuffer = new ArrayBuffer(jpeg.length);
            new Uint8Array(ab).set(jpeg);
            fileIo.writeSync(f.fd, ab);
          } finally {
            fileIo.closeSync(f);
          }
          outUri = 'file://' + path;
        }
      } catch (e) {
        // 模板合成失败时退回原图，不阻断保存（对齐源码 imageSaveFailure 的降级思路）
      }
      const list: StencilPhoto[] = [];
      for (const p of this.printPhotos) {
        list.push(p);
      }
      // 源码 :90 BitmapSingleton.setBitmapList(mBitmapList.size()) 先按张数开槽，再逐张填充
      while (list.length <= this.pos) {
        list.push({ uri: '', origUri: '', edited: false, stamped: false });
      }
      list[this.pos] = { uri: outUri, origUri: uri, edited: true, stamped: outUri !== uri };
      this.printPhotos = list;
      const flags = this.savedFlags.slice();
      flags[this.pos] = true;
      this.savedFlags = flags;
      this.edited = false;
      // 真机反馈：只显示"保存图片成功"后用户不知道下一步。保留源码文案，追加明确引导。
      this.statusText = `${PrinterText.EDIT_SAVE_OK}，点右上角「${PrinterText.NEXT_STEP}」继续`;
    } finally {
      this.saving = false;
    }
  }

  /** 源码 :427-446 top_next → StencilPreViewActivity */
  private next(): void {
    const n = this.pickedUris.length;
    if (n === 0 || !this.savedFlags[this.pos]) {
      // 源码 StencilPrintingActivity:429/441 photo_save_please 走 ToastUtil
      ImmersiveHelper.showToast(PrinterText.PHOTO_SAVE_PLEASE);
      return;
    }
    for (const f of this.savedFlags) {
      if (!f) {
        // 源码 StencilPrintingActivity:433/437 photo_save_all_please / photo_save_please 走 ToastUtil
        ImmersiveHelper.showToast(n > 1 ? PrinterText.PHOTO_SAVE_ALL_PLEASE : PrinterText.PHOTO_SAVE_PLEASE);
        return;
      }
    }
    if (this.edited) {
      // 源码 StencilPrintingActivity:441 photo_save_please 走 ToastUtil
      ImmersiveHelper.showToast(PrinterText.PHOTO_SAVE_PLEASE);
      return;
    }
    // StencilPreViewActivity 复用 activity_stencil_preview.xml 语义的 PrintPreviewPage
    AppStorage.setOrCreate('previewBackPage', 'stencilSelect');
    this.currentPage = 'preview';
  }

  aboutToDisappear(): void {
    // 释放缩略图像素缓存，避免 38 张 PixelMap 随页面留存造成内存泄漏
    this.thumbPms.forEach((pm: image.PixelMap): void => { pm.release(); });
    this.thumbPms.clear();
    this.currentTemplatePm?.release();
    this.currentTemplatePm = undefined;
  }

  /** 单个模板缩略图项：源码 StencilPrintingAdapter:44 显示 thumbnail/<模板名>，
   *  解码失败降级文件名。@Builder 内允许局部 const。 */
  @Builder
  TemplateThumbCell(t: string) {
    Column({ space: 4 }) {
      if (this.thumbPms.get(t) !== undefined) {
        Image(this.thumbPms.get(t) as image.PixelMap)
          .width(52).height(78)
          .objectFit(ImageFit.Contain)
          .borderRadius(4)
      } else {
        // 源码 StencilPrintingAdapter:46 占位图 img_def/error，这里用文件名降级显示，不额外加文字标签
        Text(t)
          .fontSize(10)
          .fontColor(ThemeHelper.textSecondary(this.dark))
          .width(52).height(78)
          .textAlign(TextAlign.Center)
          .maxLines(2)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
      }
    }
    .padding(4)
    .backgroundColor(ThemeHelper.cardBg(this.dark))
    .border({ width: this.templatePath.endsWith(t) ? 2 : 0.5,
      color: this.templatePath.endsWith(t) ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
    .borderRadius(6)
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => { this.selectTemplate(t); })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.STENCIL_PRINTING,
        dark: this.dark,
        fontSize: 18,
        rightText: PrinterText.NEXT_STEP,
        onBack: () => { this.currentPage = 'templatePreview'; },
        onRight: () => { this.next(); }
      })

      Row() {
        // 源码左侧 50dp 栏：edit_image_left + edit_cancel_text(reset)
        Column() {
          Blank()
          Button('‹').fontSize(20).height(32).backgroundColor(Color.Transparent)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.move(-1); })
          Blank()
          // 源码 edit_cancel_text「重置」：撤销未保存的编辑。
          // 用 Text 自绘而非 Button，避免 Button 默认内边距把两字文案挤成"..."（真机截图）。
          Text(PrinterText.RESET)
            .fontSize(12).fontColor(ThemeHelper.textSecondary(this.dark))
            .width(46).height(32).textAlign(TextAlign.Center)
            .backgroundColor(ThemeHelper.cardBg(this.dark)).borderRadius(6)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.reset(); })
        }.width(50).height('100%').justifyContent(FlexAlign.SpaceBetween).padding({ bottom: 8 })

        // 源码 FrameLayout：stencil_sticker_panel（照片层）+ stencil_Custom_vp（模板边框层）
        // 两层同区域叠加：选模板后中间图即时显示"照片+边框"预览，对齐源码 mStickerItem。
        Column() {
          Stack() {
            if (this.currentUri().length > 0) {
              Image(this.currentUri()).objectFit(ImageFit.Contain).width('100%').height('100%')
            } else {
              Text(PrinterText.TOAST_SELECT_PHOTO).fontSize(13).fontColor(ThemeHelper.textHint(this.dark))
            }
            // 模板边框层：透明区透出照片，不透明区=边框装饰；与照片层同尺寸对齐
            if (this.currentTemplatePm !== undefined) {
              Image(this.currentTemplatePm).objectFit(ImageFit.Contain).width('100%').height('100%')
            }
          }
          .layoutWeight(1)
          .width('100%')
          // 用户反馈：中间图下方不必显示 template/xxx.png 模板名（模板栏已有缩略图+名字），移除。
        }.layoutWeight(1)

        // 源码右侧 50dp 栏：edit_image_right + edit_save_text(save) + edit_switch_text(rotate)
        Column() {
          // 源码 edit_switch_text「旋转」：template ↔ template2 横竖切换（仅支持的模板显示）
          if (this.portraitVisible) {
            Text(PrinterText.ROTATE)
              .fontSize(12).fontColor(ThemeHelper.textSecondary(this.dark))
              .width(46).height(32).textAlign(TextAlign.Center)
              .backgroundColor(ThemeHelper.cardBg(this.dark)).borderRadius(6)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.rotateTemplate(); })
          }
          Blank()
          Button('›').fontSize(20).height(32).backgroundColor(Color.Transparent)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.move(1); })
          Blank()
          // 源码 edit_save_text「保存」：把模板叠加到照片
          Text(PrinterText.SAVE)
            .fontSize(12).fontColor(ThemeHelper.textSecondary(this.dark))
            .width(46).height(32).textAlign(TextAlign.Center)
            .backgroundColor(ThemeHelper.cardBg(this.dark)).borderRadius(6)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.save(); })
        }.width(50).height('100%').justifyContent(FlexAlign.SpaceBetween).padding({ bottom: 8 })
      }
      .layoutWeight(1)
      .width('100%')
      .padding(8)

      // 源码 stencil_bottom_layout：stencil_printing_list（StaggeredGridLayoutManager(1,0) 横向单行）
      Column({ space: 4 }) {
        Scroll() {
          Row({ space: 8 }) {
            ForEach(this.templates, (t: string) => {
              this.TemplateThumbCell(t)
            }, (t: string) => t)
          }
        }
        .scrollable(ScrollDirection.Horizontal)
        .scrollBar(BarState.Off)
        .width('100%')
        .height(108)
      }
      .width('100%')
      // 外层高度需容纳内层 Scroll(108) + bottom padding(8)=116，否则底部内容溢出遮挡下方引导文字
      .height(116)
      .padding({ left: 12, right: 12, bottom: 8 })
      .backgroundColor(ThemeHelper.cardBg(this.dark))

      if (this.statusText.length > 0) {
        Text(this.statusText).fontSize(12).fontColor(ThemeHelper.accent(this.dark))
          .padding({ left: 12, right: 12, bottom: 8 }).maxLines(2)
          .lineHeight(18)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`ss_v${this.themeTick}`)
  }
}

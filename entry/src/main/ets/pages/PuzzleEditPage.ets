import { common } from '@kit.AbilityKit';
import { fileIo } from '@kit.CoreFileKit';
import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { ImageUtil, TargetSize } from '../utils/ImageUtil';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 拼图编辑页 —— 严格对齐安卓 PuzzlueActivity(672 行) / PuzzlueHalfActivity(665 行)。
 * 两页源码除半张纸的 PuzzleView 差异外结构完全相同，本页用 paperSize 统一分流（不臆造第二页）。
 *
 * 源码依据：
 * - PuzzlueActivity:99 / PuzzlueHalfActivity:101 setContentView(R.layout.activity_preview)；
 * - :143 / :148 topTitle = R.string.printer_template（拼图）；:144-145 / :149-150 topNext 可见并监听；
 * - activity_preview.xml:4-8 document_edit_layout 四个 TextView：
 *   enlarge/narrow/replace/rotate = 放大/缩小/替换/旋转（:146-149 / :151-154 绑定 onClick）；
 * - :104-130 mPuzzleNumber > 已选照片数时补齐：普通模板用第 1 张重复，
 *   人生四格(isLifeFourFold)用 i % size 循环补齐；
 * - :324-360 top_next：createBitmap(mPrePuzzleView) 生成【1 张】合成图 → PuzzlePreViewActivity，
 *   list 只含 1 个 LocalFile，integerlist=[1]；异常走 imageSaveFailureDialog(:616-624)；
 * - :369-407 四按钮：未选中(mPosition==-1) → toast14/toast15/toast8；
 *   放大 zoombyButton(1.25f)、缩小 0.8f，失败 → toast59；替换 → LocalAlbumActivity(isreplace=true)；
 *   旋转 rotate(90.0f)。
 * - 分流链：MainActivity:1120 → PuzzleSelectActivity → LocalAlbumActivity → PhotoPreviewActivity:425
 *   → PuzzlueActivity → PuzzlePreViewActivity → Print*Activity。
 *
 * 渲染边界（如实标注，未臆造）：
 * - 源码网格由 SquarePuzzleView + PuzzleLayout(themeId) 自定义绘制（1451 行引擎），鸿蒙无对应控件；
 *   本页用 ArkUI Grid 均匀网格近似，themeId 只作为数据保留，不逐像素复刻版式（见审计文档）。
 * - 缩放/旋转作用于整张预览视图（源码作用于选中单格 PuzzlePiece），属视图变换近似。
 * - 源码替换(isreplace)只替换选中单格；本页按选中格替换 pickedUris[0]，语义对齐但走鸿蒙选图页。
 */

@Component
export struct PuzzleEditPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'puzzleEdit';
  @StorageLink('pickedUris') pickedUris: string[] = [];
  @StorageLink('paperSize') paperSize: string = '6英寸';
  @StorageLink('puzzleNum') puzzleNum: number = 2;
  @StorageLink('puzzleThemeId') puzzleThemeId: number = 0;
  @StorageLink('puzzleTemplateName') puzzleTemplateName: string = '';

  @State photos: string[] = [];
  // 源码 mPosition，-1 表示未选中。必须用 StorageLink 跨页存活：
  // 点"替换"跳选图页再返回时本组件可能重建，若用 @State 会归 -1，导致 consumePicked
  // 的替换分支(selectedIndex>=0)不成立而走"重复第1张填满"分支——真机表现为替换一张后
  // 三格全变成新照片。提升到 AppStorage 后选中格正确保留，只替换该格（对齐 isreplace 语义）。
  @StorageLink('puzzleSelectedIndex') selectedIndex: number = -1;
  // 注意：不能命名为 scale/rotate/position —— 与 ArkUI CustomComponent 内置属性冲突（10505001）
  @State zoomScale: number = 1.0;
  @State rotateAngle: number = 0;
  @State busy: boolean = false;

  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  aboutToAppear(): void {
    this.consumePicked();
  }

  /** 源码 :104-130：不足 puzzlenum 时补齐；替换模式只换选中格（isreplace 语义） */
  private consumePicked(): void {
    if (this.pickedUris.length === 0) {
      return;
    }
    const picked: string[] = this.pickedUris.slice();
    const replacing: boolean = AppStorage.get<boolean>('puzzleReplaceMode') ?? false;
    if (replacing && this.selectedIndex >= 0 && this.photos.length > 0) {
      const next: string[] = this.photos.slice();
      next[this.selectedIndex] = picked[0];
      this.photos = next;
      this.selectedIndex = -1;   // 替换完成，清除选中态（下次进入走正常补齐流程）
    } else {
      const n: number = this.puzzleNum > 0 ? this.puzzleNum : picked.length;
      const list: string[] = [];
      if (n <= picked.length) {
        for (let i = 0; i < n; i++) {
          list.push(picked[i]);
        }
      } else if (this.puzzleTemplateName === PrinterText.LIFE_FOURFOLD) {
        // :120-129 人生四格：i % size 循环补齐
        const size: number = picked.length;
        for (let i = 0; i < n; i++) {
          list.push(picked[i % size]);
        }
      } else {
        // :108-119 普通模板：不足部分重复第 1 张
        for (let i = 0; i < n; i++) {
          list.push(i < picked.length ? picked[i] : picked[0]);
        }
      }
      this.photos = list;
      this.selectedIndex = -1;
    }
    AppStorage.setOrCreate('puzzleReplaceMode', false);
    this.pickedUris = [];
  }

  /** 均匀网格近似（源码由 themeId 决定 PuzzleLayout 版式） */
  private cols(): number {
    const n: number = this.photos.length > 0 ? this.photos.length : this.puzzleNum;
    return n <= 1 ? 1 : (n <= 4 ? 2 : 3);
  }

  private rows(): number {
    return Math.max(1, Math.ceil(this.photos.length / this.cols()));
  }

  private templateOf(fr: string, count: number): string {
    let s: string = '';
    for (let i = 0; i < count; i++) {
      s += (i === 0 ? '' : ' ') + fr;
    }
    return s;
  }

  /** 源码 :324-360 生成 1 张合成图并落盘；鸿蒙用 composeGridToJpeg + fileIo 近似 createBitmap */
  private async composeToFile(): Promise<string> {
    if (this.photos.length === 0) {
      return '';
    }
    const c: number = this.cols();
    const r: number = this.rows();
    const target: TargetSize = ImageUtil.targetSizeForPaper(this.paperSize);
    const jpeg: Uint8Array | undefined =
      await ImageUtil.composeGridToJpeg(this.photos, c, r, target, 92, 'cover', 8, 'off', 'white');
    if (!jpeg || jpeg.length === 0) {
      return '';
    }
    const path: string = `${this.context.cacheDir}/puzzle_${Date.now()}.jpg`;
    const file = fileIo.openSync(path, fileIo.OpenMode.READ_WRITE | fileIo.OpenMode.CREATE | fileIo.OpenMode.TRUNC);
    try {
      const buf: ArrayBuffer = new ArrayBuffer(jpeg.length);
      const view: Uint8Array = new Uint8Array(buf);
      view.set(jpeg);
      fileIo.writeSync(file.fd, buf);
    } finally {
      fileIo.closeSync(file);
    }
    return 'file://' + path;
  }

  /** 源码 top_next → PuzzlePreViewActivity(list 仅 1 张合成图)；鸿蒙复用 PrintPreviewPage（同一布局/标题） */
  private async goNext(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    const uri: string = await this.composeToFile();
    this.busy = false;
    if (uri.length === 0) {
      // :364 imageSaveFailureDialog → idcard_imagesave_failure
      ImmersiveHelper.showToast(PrinterText.IMAGE_SAVE_FAILURE);
      return;
    }
    AppStorage.setOrCreate('printPhotos', [
      { uri: uri, origUri: uri, edited: false, stamped: false }
    ]);
    AppStorage.setOrCreate('previewBackPage', 'puzzleEdit');
    this.currentPage = 'preview';
  }

  /** 源码 :385-389 替换 → LocalAlbumActivity(classType=PuzzlePrint, puzzlenum=1, isreplace=true) */
  private replaceSelected(): void {
    if (this.selectedIndex < 0) {
      ImmersiveHelper.showToast(PrinterText.TOAST_SELECT_PHOTO);
      return;
    }
    AppStorage.setOrCreate('puzzleReplaceMode', true);
    AppStorage.setOrCreate('pickerMax', 1);
    AppStorage.setOrCreate('pickerReturnPage', 'puzzleEdit');
    AppStorage.setOrCreate('pickerBackPage', 'puzzleEdit');   // 从拼图编辑页进选图，返回拼图编辑页
    AppStorage.setOrCreate('pickerTitle', PrinterText.TOAST_SELECT_PHOTO);
    this.currentPage = 'album';
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      // 源码 previewTop：标题 printer_template（拼图）+ top_next（下一步）
      NavBar({
        title: PrinterText.PUZZLE_TITLE,
        dark: this.dark,
        fontSize: 19,
        rightText: PrinterText.NEXT_STEP,
        onBack: () => { this.currentPage = 'puzzleSelect'; },
        onRight: () => { void this.goNext(); }
      })

      // 源码 document_edit_layout 四按钮（activity_preview.xml:4-8）
      Row({ space: 6 }) {
        Text(PrinterText.PREVIEW_ENLARGE)
          .layoutWeight(1).textAlign(TextAlign.Center).fontSize(14).fontColor(Color.White)
          .padding({ top: 12, bottom: 12 }).backgroundColor(ThemeHelper.divider(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => {
            if (this.selectedIndex < 0) {
              ImmersiveHelper.showToast(PrinterText.TOAST_SELECT_ZOOM_IN);
              return;
            }
            if (this.zoomScale >= 2.0) {
              ImmersiveHelper.showToast(PrinterText.TOAST_CANNOT_ZOOM);
              return;
            }
            this.zoomScale = Math.min(2.0, this.zoomScale * 1.25);
          })
        Text(PrinterText.PREVIEW_NARROW)
          .layoutWeight(1).textAlign(TextAlign.Center).fontSize(14).fontColor(Color.White)
          .padding({ top: 12, bottom: 12 }).backgroundColor(ThemeHelper.divider(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => {
            if (this.selectedIndex < 0) {
              ImmersiveHelper.showToast(PrinterText.TOAST_SELECT_ZOOM_OUT);
              return;
            }
            if (this.zoomScale <= 0.5) {
              ImmersiveHelper.showToast(PrinterText.TOAST_CANNOT_ZOOM);
              return;
            }
            this.zoomScale = Math.max(0.5, this.zoomScale * 0.8);
          })
        Text(PrinterText.PREVIEW_REPLACE)
          .layoutWeight(1).textAlign(TextAlign.Center).fontSize(14).fontColor(Color.White)
          .padding({ top: 12, bottom: 12 }).backgroundColor(ThemeHelper.divider(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.replaceSelected(); })
        Text(PrinterText.PREVIEW_ROTATE)
          .layoutWeight(1).textAlign(TextAlign.Center).fontSize(14).fontColor(Color.White)
          .padding({ top: 12, bottom: 12 }).backgroundColor(ThemeHelper.divider(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => {
            if (this.selectedIndex < 0) {
              ImmersiveHelper.showToast(PrinterText.TOAST_SELECT_PHOTO);
              return;
            }
            this.rotateAngle = (this.rotateAngle + 90) % 360;
          })
      }
      .width('100%')

      // 拼图画布：源码 SquarePuzzleView（正方形），此处 Grid 均匀网格近似
      Stack() {
        Grid() {
          ForEach(this.photos, (uri: string, idx: number) => {
            GridItem() {
              Image(uri)
                .objectFit(ImageFit.Cover)
                .width('100%')
                .height('100%')
                .border({
                  width: this.selectedIndex === idx ? 2 : 0.5,
                  color: this.selectedIndex === idx ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark)
                })
                .clickEffect(LightStyle.clickEffect())
                .onClick(() => { this.selectedIndex = idx; })
            }
          }, (uri: string, idx: number) => `${idx}_${uri}`)
        }
        .columnsTemplate(this.templateOf('1fr', this.cols()))
        .rowsTemplate(this.templateOf('1fr', this.rows()))
        .width('100%')
        .height('100%')
        .backgroundColor(Color.White)
      }
      .width('88%')
      .aspectRatio(1)
      .margin({ top: 16, bottom: 16 })
      .scale({ x: this.zoomScale, y: this.zoomScale })
      .rotate({ angle: this.rotateAngle })

      if (this.puzzleTemplateName.length > 0) {
        Text(`${this.puzzleTemplateName} · ${this.puzzleNum} 张 · themeId ${this.puzzleThemeId}`)
          .fontSize(12)
          .fontColor(ThemeHelper.textHint(this.dark))
          .margin({ bottom: 8 })
      }

      Text(this.busy ? PrinterText.PLEASE_WAIT : PrinterText.OPERATING_INSTRUCTIONS)
        .fontSize(12)
        .fontColor(ThemeHelper.textHint(this.dark))
        .margin({ bottom: 16 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`pedit_v${this.themeTick}`)
  }
}

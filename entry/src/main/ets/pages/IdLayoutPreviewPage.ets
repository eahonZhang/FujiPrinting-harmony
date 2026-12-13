import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 证件照排版预览页 —— 对齐安卓 LayoutPreviewActivity。
 *
 * 源码依据：
 * - LayoutPreviewActivity.java:226 标题 layout_preview="证件照预览"；
 * - :233 topNext 可见；:519 topNext→生成合成图→IDPhotoPreViewActivity（打印预览）；
 * - :142-145 四个按钮 document_pre_fang/suo/replace/xuan
 *   = activity_layout_preview.xml:6-9 enlarge/narrow/replace/rotate = 放大/缩小/替换/旋转。
 *
 * 边界：排版网格的真实绘制由 PuzzleView（1451 行自定义 View）完成，鸿蒙无对应控件；
 * 本页以 ArkUI Grid 近似展示证件照排版（照片不失真），放大/缩小/旋转用视图变换近似。
 * 不逐像素复刻 PuzzleView（详见审计文档）。
 */

/** 与 ComposePage.ComposePhoto 同结构（@StorageLink('composePhotos') 共享，字段需一致） */
interface IdPhotoCell {
  uri: string;
  origUri: string;
  edited: boolean;
  stamped: boolean;
}

@Component
export struct IdLayoutPreviewPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'idLayoutPreview';
  @StorageLink('composeReturnPage') composeReturn: string = 'compose';
  @StorageLink('composePhotos') composePhotos: IdPhotoCell[] = [];
  @StorageLink('idLayoutName') layoutName: string = '';
  // 证件照换背景：由 IdPhotoBackgroundPage 选择的底色（hex）跨页传回，作为排版预览底色。
  // 源码抠图算法丢失，此处为 ArkUI 纯色近似（非真实抠图，见换背景页能力边界说明）。
  @StorageLink('idPhotoBgColor') bgColor: string = '#FFFFFF';

  // 注意：不能命名为 scale/position/rotate 等——它们与 ArkUI CustomComponent 内置属性冲突（10505001）
  @State zoomScale: number = 1.0;
  @State rotation: number = 0;

  private cells(): number {
    return this.composePhotos.length > 0 ? this.composePhotos.length : 4;
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.LAYOUT_PREVIEW,
        dark: this.dark,
        fontSize: 19,
        rightText: PrinterText.NEXT_STEP,
        onBack: () => { this.currentPage = this.composeReturn; },
        onRight: () => {
          // 源码 LayoutPreviewActivity:519 topNext → IDPhotoPreViewActivity（打印预览）
          AppStorage.setOrCreate('previewBackPage', 'idLayoutPreview');
          this.currentPage = 'preview';
        }
      })

      // 排版网格预览（源码 previewView / PuzzleView，此处 ArkUI 近似）
      Stack() {
        Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.Center, alignContent: FlexAlign.Center }) {
          ForEach(this.composePhotos, (item: IdPhotoCell) => {
            Image(item.uri)
              .objectFit(ImageFit.Contain)
              .width('42%')
              .height('42%')
              .margin(3)
          }, (item: IdPhotoCell) => item.uri)
        }
        .width('88%')
        .height('88%')
        .backgroundColor(this.bgColor.length > 0 ? this.bgColor : Color.White)
      }
      .layoutWeight(1)
      .width('100%')
      .scale({ x: this.zoomScale, y: this.zoomScale })
      .rotate({ angle: this.rotation })

      if (this.layoutName.length > 0) {
        Text(this.layoutName)
          .fontSize(12)
          .fontColor(ThemeHelper.textHint(this.dark))
          .margin({ bottom: 8 })
      }

      // 四按钮：放大 / 缩小 / 替换 / 旋转（源码 document_pre_fang/suo/replace/xuan）
      Row({ space: 6 }) {
        Text(PrinterText.PREVIEW_ENLARGE)
          .layoutWeight(1).textAlign(TextAlign.Center).fontSize(14).fontColor(Color.White)
          .padding({ top: 12, bottom: 12 }).backgroundColor(ThemeHelper.divider(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { if (this.zoomScale < 2.0) this.zoomScale += 0.1; })
        Text(PrinterText.PREVIEW_NARROW)
          .layoutWeight(1).textAlign(TextAlign.Center).fontSize(14).fontColor(Color.White)
          .padding({ top: 12, bottom: 12 }).backgroundColor(ThemeHelper.divider(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { if (this.zoomScale > 0.6) this.zoomScale -= 0.1; })
        Text(PrinterText.PREVIEW_REPLACE)
          .layoutWeight(1).textAlign(TextAlign.Center).fontSize(14).fontColor(Color.White)
          .padding({ top: 12, bottom: 12 }).backgroundColor(ThemeHelper.divider(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => {
            AppStorage.setOrCreate('composeReturnPage', 'idLayoutPreview');
            this.currentPage = 'idBackground';
          })
        Text(PrinterText.PREVIEW_ROTATE)
          .layoutWeight(1).textAlign(TextAlign.Center).fontSize(14).fontColor(Color.White)
          .padding({ top: 12, bottom: 12 }).backgroundColor(ThemeHelper.divider(this.dark))
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.rotation = (this.rotation + 90) % 360; })
      }
      .width('100%')
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`idlp_v${this.themeTick}`)
  }
}

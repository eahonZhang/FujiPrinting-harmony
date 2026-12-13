import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 证件照换背景页 —— 对齐安卓 IdPhotoReplaceBackActivity。
 *
 * 源码依据（无失真部分）：
 * - IdPhotoReplaceBackActivity.java:24 标题 replace_background="更换背景"；
 * - :34-37 四个按钮 original_photo_but / white_photo_but / blue_photo_but / red_photo_but；
 * - activity_id_photo_replace_back.xml:7-10 文案 原图/White/blue/red_text → 原图/白色/蓝色/红色；
 * - :25 topNext 可见（下一步）。
 *
 * 边界说明：源码 IdPhotoReplaceBackActivity.onClick(:42-44) 方法体为空（反编译丢失实现），
 * 具体"换背景"像素算法无源码依据。本页实现为选择目标背景色并预览（用 ArkUI 纯色近似），
 * 不臆造算法；真正的抠图换背景需原 APK 的 native 库，鸿蒙侧无对应实现。
 */

interface BgOption {
  label: string;
  color: string;
}

@Component
export struct IdPhotoBackgroundPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'compose';
  @StorageLink('composeReturnPage') composeReturn: string = 'compose';

  // 选中背景色（hex），用 StorageLink 跨页传递：下一步返回 IdLayoutPreviewPage 后，
  // 预览页读取此值作为排版底色。源码 IdPhotoReplaceBackActivity.onClick(:42-44) 实现丢失，
  // 这里按鸿蒙 ArkUI 纯色近似（非真实抠图，能力边界见页头注释）。
  @StorageLink('idPhotoBgColor') selectedBgColor: string = '#FFFFFF';

  private bgOptions(): BgOption[] {
    return [
      { label: PrinterText.BG_ORIGINAL, color: '#FFFFFF' },
      { label: PrinterText.BG_WHITE, color: '#FFFFFF' },
      { label: PrinterText.BG_BLUE, color: '#438EDB' },
      { label: PrinterText.BG_RED, color: '#D0021B' }
    ];
  }

  private bgColor(): string {
    return this.selectedBgColor.length > 0 ? this.selectedBgColor : '#FFFFFF';
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.REPLACE_BACKGROUND,
        dark: this.dark,
        fontSize: 19,
        rightText: PrinterText.NEXT_STEP,
        onBack: () => { this.currentPage = this.composeReturn; },
        onRight: () => { this.currentPage = this.composeReturn; }
      })

      // 预览区：以选中背景色做纯色近似（源码为真实抠图换背景，实现已丢失）
      Stack() {
        Column()
          .width(220)
          .height(300)
          .backgroundColor('#E8E8E8')
        Text('证件照背景预览')
          .fontSize(13)
          .fontColor(ThemeHelper.textHint(this.dark))
      }
      .layoutWeight(1)
      .width('100%')
      .backgroundColor(this.bgColor())

      // 四个背景选项（原图/白/蓝/红）
      Row({ space: 8 }) {
        ForEach(this.bgOptions(), (opt: BgOption) => {
          Column({ space: 6 }) {
            Circle({ width: 36, height: 36 })
              .fill(opt.color)
              .stroke(this.selectedBgColor === opt.color ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark))
              .strokeWidth(this.selectedBgColor === opt.color ? 3 : 1)
            Text(opt.label)
              .fontSize(12)
              .fontColor(this.selectedBgColor === opt.color ? ThemeHelper.accent(this.dark) : ThemeHelper.textHint(this.dark))
          }
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.selectedBgColor = opt.color; })
        }, (opt: BgOption) => opt.label)
      }
      .width('92%')
      .padding({ top: 16, bottom: 32 })
      .justifyContent(FlexAlign.SpaceAround)
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`bg_v${this.themeTick}`)
  }
}

import { FujiLogo } from '../components/BrandLogo';
import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';
import { PressGlow } from '../components/PressGlow';

/**
 * 打印预览页 —— 对齐安卓 PrintPreViewActivity（148 行）。
 *
 * 源码依据：
 * - PrintPreViewActivity.java:35 setContentView(activity_stencil_preview)；
 * - :47 topTitle = R.string.print_preview（打印预览）；
 * - :56-70 多图显示左右翻页按钮，单张时隐藏（size==1 → edit_image_left/right GONE）；
 * - :81-100 左右按钮循环切换 location_position 并 loadImage；
 * - :104-124 top_next 按机型跳打印页：currentPrinter==1→PrintActivity，==2→Print2Activity，
 *   否则→Print2ProActivity；传递 list/integerlist/datelist/joblist/classType。
 *
 * 鸿蒙侧照片队列在 AppStorage('printPhotos')，每项 uri 为编辑后待打印图；本页只做浏览，
 * 不改数据；"下一步"回打印页执行下发。
 */

interface PreviewPhotoItem {
  uri: string;
  origUri: string;
  edited: boolean;
  stamped: boolean;
}

@Component
export struct PrintPreviewPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'preview';
  @StorageLink('printPhotos') photos: PreviewPhotoItem[] = [];
  /** 返回目标：主打印链默认 'print'（打印确认页）；拼图链由 PuzzleEditPage 写入 'puzzleEdit'。
   *  源码 top_left = finish() 返回上一页；top_next 才是跳 Print*Activity，两者语义不同。 */
  @StorageLink('previewBackPage') previewBack: string = 'print';

  @State curIndex: number = 0;

  aboutToAppear(): void {
    if (this.photos.length === 0) {
      // 源码 PrintPreViewActivity:59-60 空列表直接 finish（返回上一页，而非打印页）
      this.currentPage = this.previewBack.length > 0 ? this.previewBack : 'print';
      return;
    }
    if (this.curIndex >= this.photos.length) {
      this.curIndex = 0;
    }
  }

  private goPrev(): void {
    const n: number = this.photos.length;
    if (n <= 1) {
      return;
    }
    this.curIndex = this.curIndex === 0 ? n - 1 : this.curIndex - 1;
  }

  private goNext(): void {
    const n: number = this.photos.length;
    if (n <= 1) {
      return;
    }
    this.curIndex = this.curIndex === n - 1 ? 0 : this.curIndex + 1;
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      // 源码 stencilPreviewTop：标题 print_preview + 右侧 top_next
      NavBar({
        title: PrinterText.PRINT_PREVIEW,
        dark: this.dark,
        fontSize: 19,
        rightText: PrinterText.NEXT_STEP,
        onBack: () => { this.currentPage = this.previewBack.length > 0 ? this.previewBack : 'print'; },
        onRight: () => { this.currentPage = 'print'; }
      })

      // 图片浏览区（源码 stencil_preview_image centerInside）
      Stack({ alignContent: Alignment.Center }) {
        if (this.photos.length > 0) {
          Image(this.photos[this.curIndex].uri)
            .objectFit(ImageFit.Contain)
            .width('100%')
            .height('100%')
        }

        // 左右翻页：单张隐藏（源码 :61-70）
        if (this.photos.length > 1) {
          Row() {
            PressGlow({ glowWidth: 56, glowHeight: 80, glowColor: PressGlow.accentGlow(this.dark) }) {
              Text('‹')
                .fontSize(40)
                .fontColor(ThemeHelper.textPrimary(this.dark))
                .width(56)
                .height(80)
                .textAlign(TextAlign.Center)
                .clickEffect(LightStyle.clickEffect())
                .onClick(() => this.goPrev())
            }

            Blank()

            PressGlow({ glowWidth: 56, glowHeight: 80, glowColor: PressGlow.accentGlow(this.dark) }) {
              Text('›')
                .fontSize(40)
                .fontColor(ThemeHelper.textPrimary(this.dark))
                .width(56)
                .height(80)
                .textAlign(TextAlign.Center)
                .clickEffect(LightStyle.clickEffect())
                .onClick(() => this.goNext())
            }
          }
          .width('92%')
          .justifyContent(FlexAlign.SpaceBetween)
        }
      }
      .layoutWeight(1)
      .width('100%')

      // 页码指示（源码 bitmapCount / location_position）
      Text(`${this.curIndex + 1} / ${this.photos.length}`)
        .fontSize(13)
        .fontColor(ThemeHelper.textHint(this.dark))
        .margin({ bottom: 24 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`preview_v${this.themeTick}`)
  }
}

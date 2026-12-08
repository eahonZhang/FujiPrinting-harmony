import { ThemeHelper } from '../utils/ThemeHelper';

/**
 * 统一标题栏（所有一级/二级/子孙页面共用）：
 * - 菜单标题【严格居中】：用 Stack 把标题绝对置于正中，左右按钮浮于两端，
 *   不受左右按钮宽度差异影响（比 Row + 等宽占位更可靠）。
 * - 左上角返回箭头（‹），带系统按压光感 stateEffect。
 * - 右侧可选操作文字（如相册/编辑页的"完成"），点击走 onRight。
 * - 可选毛玻璃背景（部分页面沿用）。
 */
@Component
export struct NavBar {
  @Prop title: string = '';
  @Prop dark: boolean = false;
  @Prop fontSize: number = 18;
  @Prop rightText: string = '';
  @Prop rightHighlight: boolean = true;
  @Prop barBg: string = '';
  @Prop blurLevel: number = 0;
  onBack: () => void = () => {};
  onRight: () => void = () => {};

  build() {
    Stack() {
      // 标题层：Stack 默认居中 + width 70% + textAlign Center，严格居中且不挡左右按钮点击
      Text(this.title)
        .fontSize(this.fontSize)
        .fontWeight(FontWeight.Medium)
        .fontColor(ThemeHelper.textPrimary(this.dark))
        .maxLines(1)
        .textOverflow({ overflow: TextOverflow.Ellipsis })
        .textAlign(TextAlign.Center)
        .width('70%')
        .hitTestBehavior(HitTestMode.None)

      // 左右按钮层：返回箭头 + 右侧操作，两端对齐
      Row() {
        Button({ type: ButtonType.Circle, stateEffect: true }) {
          Text('‹')
            .fontSize(30)
            .fontWeight(FontWeight.Lighter)
            .fontColor(ThemeHelper.textPrimary(this.dark))
        }
        .width(40)
        .height(40)
        .padding(0)
        .backgroundColor(Color.Transparent)
        .accessibilityText('返回')
        .onClick(() => this.onBack())

        Blank()

        if (this.rightText.length > 0) {
          Text(this.rightText)
            .fontSize(15)
            .fontWeight(FontWeight.Medium)
            .fontColor(this.rightHighlight ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark))
            .onClick(() => this.onRight())
        }
      }
      .width('100%')
    }
    .width('100%')
    .height(48)
    .padding({ left: 8, right: 8 })
    .backgroundColor(this.barBg.length > 0 ? this.barBg : Color.Transparent)
    .backdropBlur(this.blurLevel)
  }
}

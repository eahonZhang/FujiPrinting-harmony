import { LightStyle } from '../utils/LightStyle';

/**
 * 页面级柔光背景层（所有设置/信息类页面共用）。
 *
 * 关键设计：它是【叠加层】而不是替换层 —— 页面根 Column 仍保留
 * .backgroundColor(ThemeHelper.pageBg(this.dark))（主题跟随与 A17 断言依赖），
 * 本组件作为根 Column 的第一个子元素绝对定位铺满，先绘制因而处于内容下层，
 * 用 hitTestBehavior(None) 保证完全不吞点击，不改变任何交互与连接门槛。
 *
 * 光感构成（对应 ArkUI 通用属性，无新 API 依赖）：
 * 1) linearGradient 斜向顶部高光带；
 * 2) radialGradient 右上品牌红主光斑；
 * 3) radialGradient 左下冷色副光斑；
 * 三层的颜色透明度均由 LightStyle 按 immersiveLightLevel 四档派生，
 * weak 档整体不渲染，页面即为原纯色。
 */
@Component
export struct AmbientLight {
  @Prop dark: boolean = false;
  @Prop level: string = 'adaptive';

  build() {
    Stack() {
      if (LightStyle.enabled(this.level)) {
        Column()
          .width('100%')
          .height('100%')
          .linearGradient({
            angle: 165,
            colors: [
              [LightStyle.bandTop(this.dark, this.level), 0.0],
              ['#00000000', 0.55],
              ['#00000000', 1.0]
            ],
            repeating: false
          })

        Column()
          .width('100%')
          .height('100%')
          .radialGradient({
            center: ['82%', '10%'],
            radius: '62%',
            colors: [
              [LightStyle.glowPrimary(this.dark, this.level), 0.0],
              ['#00000000', 1.0]
            ],
            repeating: false
          })

        Column()
          .width('100%')
          .height('100%')
          .radialGradient({
            center: ['8%', '88%'],
            radius: '58%',
            colors: [
              [LightStyle.glowSecondary(this.dark, this.level), 0.0],
              ['#00000000', 1.0]
            ],
            repeating: false
          })
      }
    }
    .width('100%')
    .height('100%')
    .opacity(LightStyle.glowOpacity(this.level))
    .position({ x: 0, y: 0 })
    .hitTestBehavior(HitTestMode.None)
  }
}

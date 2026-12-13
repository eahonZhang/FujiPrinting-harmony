import { LightStyle } from '../utils/LightStyle';
import { ThemeHelper } from '../utils/ThemeHelper';

/**
 * 通用「触摸跟随光晕」覆盖层（深度参考 qingye-reader 的 AdaptiveIconButton /
 * ImmersiveMaterialSurface 手绘光晕部分）。
 *
 * 设计要点（严格对齐参考项目的防 bug 处理，但不依赖 HdsTabs，降低低版本风险）：
 * - 用 @BuilderParam 包裹任意内容，不改动子内容原有的 clickEffect / onClick / stateEffect；
 * - 光晕是一个 radialGradient 的 Row，position 跟随 onTouch 触点（event.touches[0].x/y），
 *   坐标按 content 宽高 clamp，避免光斑跑出控件；
 * - .hitTestBehavior(None) + .accessibilityLevel('no')：光斑绝不吞点击、不进无障碍树；
 * - 强度用 LightStyle.touchGlowOpacity(level, dark)：weak=0（完全关闭）、high=1、
 *   balanced/adaptive=0.625、深色表面 ×0.4（避免夜间刺眼），与系统 lightEffect 同档语义；
 * - 160ms Friction 淡入淡出，跟随系统档位实时响应（@StorageProp 触发 rebuild）。
 *
 * 只用于「固定尺寸的图标按钮 / 翻页箭头」这类明确控件——这与参考项目一致
 * （HdsTabs 底板要求明确宽度，也不是无差别铺全站），全站按钮的按压反馈仍由 clickEffect 覆盖。
 */
@Component
export struct PressGlow {
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @StorageProp('appDarkMode') dark: boolean = false;
  @Prop glowWidth: number = 40;
  @Prop glowHeight: number = 40;
  @Prop glowColor: ResourceColor = '#40FF5A67';
  @State private touchX: number = 0;
  @State private touchY: number = 0;
  @State private touching: boolean = false;
  @BuilderParam content: () => void = this.emptyContent;

  @Builder
  emptyContent() {
  }

  build() {
    Stack({ alignContent: Alignment.TopStart }) {
      this.content()
      // 跟随触点的径向光晕；尺寸取控件较大边，保证光斑覆盖到位
      Row()
        .width(this.glowWidth * 2)
        .height(this.glowHeight * 2)
        .position({
          x: this.touchX - this.glowWidth,
          y: this.touchY - this.glowHeight
        })
        .radialGradient({
          center: [this.glowWidth, this.glowHeight],
          radius: Math.max(this.glowWidth, this.glowHeight),
          colors: [[this.glowColor, 0], [Color.Transparent, 1]]
        })
        .opacity(this.touching ? LightStyle.touchGlowOpacity(this.lightLevel, this.dark) : 0)
        .animation({ duration: 160, curve: Curve.Friction })
        .hitTestBehavior(HitTestMode.None)
        .accessibilityLevel('no')
    }
    .width(this.glowWidth)
    .height(this.glowHeight)
    .clip(true)
    .onTouch((event: TouchEvent) => {
      if (event.type === TouchType.Up || event.type === TouchType.Cancel) {
        this.touching = false;
      } else if (event.touches.length > 0) {
        this.touchX = Math.max(0, Math.min(this.glowWidth, event.touches[0].x));
        this.touchY = Math.max(0, Math.min(this.glowHeight, event.touches[0].y));
        this.touching = true;
      }
    })
  }

  /** 强调色光晕（调用方按需传入，跟随主题明暗） */
  static accentGlow(dark: boolean): string {
    return dark ? '#40FF5A67' : '#2EE60012';
  }
}

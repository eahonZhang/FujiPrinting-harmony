/**
 * 光感设计令牌（唯一光感参数源）。
 *
 * 设计前提（严格遵守用户约束）：
 * - 只提供「颜色 / 半径 / 强度」等视觉参数，不产生任何面向用户的文案，
 *   不改动 PrinterText、不改动连接门槛、不改动任何 AppStorage 业务数据源。
 * - 与既有 ThemeHelper 互补：ThemeHelper 原有的 pageBg/cardBg/textPrimary 等
 *   全部保留（A17 断言依赖 pageBg），本类只负责「叠加」在其上的光感层。
 * - 「光感强度」偏好 immersiveLightLevel（adaptive/balanced/high/weak）由
 *   ImmersiveHelper 定义并在 GeneralSettingsPage 里选择；此处让它真正驱动
 *   全站页面的柔光、玻璃、辉光强弱，杜绝「设置了强度却只有底栏变化」的空实现。
 *   weak 档 enabled=false，页面退化为纯色无光感；high 档各参数取满值。
 *
 * 依据：ArkUI 通用属性 linearGradient / radialGradient / backdropBlur / shadow
 * 均为声明式组件属性；项目 NavBar 已使用 backdropBlur 与 hitTestBehavior，
 * 故不引入任何未验证的新 API，低版本设备亦可安全降级。
 */
import { uiMaterial } from '@kit.ArkUI';
import { deviceInfo } from '@kit.BasicServicesKit';

export class LightStyle {
  static readonly LEVEL_ADAPTIVE: string = 'adaptive';
  static readonly LEVEL_BALANCED: string = 'balanced';
  static readonly LEVEL_HIGH: string = 'high';
  static readonly LEVEL_WEAK: string = 'weak';

  /** 设备全局材质档位缓存（getGlobalMaterialLevel API26+；null=未探测） */
  private static deviceLevelWeak: boolean | null = null;

  /**
   * 真·跟随系统：读取设备全局材质档位（uiMaterial.getGlobalMaterialLevel，API26+）。
   * SMOOTH=低算力设备，半透明材质会露出背景/看不清文字，此时 adaptive 应降为 balanced 渲染
   * （对齐 qingye-reader ImmersiveMaterialRuntime.deviceMaterialWeak）。
   * 低版本/读取失败一律按非弱档处理，绝不因探测失败改变用户可见行为。
   */
  static deviceMaterialWeak(): boolean {
    if (deviceInfo.sdkApiVersion < 26) {
      return false;
    }
    if (LightStyle.deviceLevelWeak !== null) {
      return LightStyle.deviceLevelWeak;
    }
    try {
      LightStyle.deviceLevelWeak = uiMaterial.getGlobalMaterialLevel() === uiMaterial.MaterialLevel.SMOOTH;
    } catch (_e) {
      LightStyle.deviceLevelWeak = false;
    }
    return LightStyle.deviceLevelWeak;
  }

  /**
   * 实际渲染档位：跟随系统(adaptive)且设备材质为弱档时，按 balanced 渲染；
   * 用户手选的 balanced/high/weak 保持原样，设置页仍显示用户选的"跟随系统"。
   */
  static effectiveLevel(level: string = LightStyle.levelNow()): string {
    return level === LightStyle.LEVEL_ADAPTIVE && LightStyle.deviceMaterialWeak()
      ? LightStyle.LEVEL_BALANCED : level;
  }

  /** 读取当前光感强度（供组件 build 内静态取值；响应式刷新由页面 .key 带 level 重建保证） */
  static levelNow(): string {
    return (AppStorage.get<string>('immersiveLightLevel') || LightStyle.LEVEL_ADAPTIVE).trim().toLowerCase();
  }

  /** weak 档关闭全部光感，页面退化为纯色 */
  static enabled(level: string): boolean {
    return level !== LightStyle.LEVEL_WEAK;
  }

  /** 四档强度系数，所有光感参数由它线性派生，保证「强度」设置真实可见 */
  static intensity(level: string): number {
    if (level === LightStyle.LEVEL_HIGH) {
      return 1.0;
    }
    if (level === LightStyle.LEVEL_BALANCED) {
      return 0.68;
    }
    if (level === LightStyle.LEVEL_WEAK) {
      return 0.0;
    }
    return 0.46; // adaptive：跟随系统，取中性档
  }

  private static hexByte(v: number): string {
    const n: number = Math.max(0, Math.min(255, Math.round(v)));
    const s: string = n.toString(16).toUpperCase();
    return s.length < 2 ? '0' + s : s;
  }

  /** 由 6 位 RGB + 透明度拼 8 位 ARGB（ArkUI ResourceColor 字符串形态） */
  static tint(rgb: string, alpha: number): string {
    return '#' + LightStyle.hexByte(alpha * 255) + rgb.replace('#', '').toUpperCase();
  }

  /** 顶部斜向高光带起始色（叠在 pageBg 之上，末端透明） */
  static bandTop(dark: boolean, level: string): string {
    const i: number = LightStyle.intensity(level);
    return dark ? LightStyle.tint('FFFFFF', 0.05 * i) : LightStyle.tint('FFC7BE', 0.20 * i);
  }

  /** 右上主光斑：品牌红（富士红），深色用提亮版 */
  static glowPrimary(dark: boolean, level: string): string {
    const i: number = LightStyle.intensity(level);
    return dark ? LightStyle.tint('FF5A67', 0.22 * i) : LightStyle.tint('E60012', 0.15 * i);
  }

  /** 左下副光斑：冷色，与主光斑形成冷暖光对比 */
  static glowSecondary(dark: boolean, level: string): string {
    const i: number = LightStyle.intensity(level);
    return dark ? LightStyle.tint('6E9BFF', 0.16 * i) : LightStyle.tint('7AA7FF', 0.10 * i);
  }

  /** 玻璃卡片半透明底色：叠在柔光背景上，配合 backdropBlur 产生通透感 */
  static glassBg(dark: boolean, level: string): string {
    const i: number = LightStyle.intensity(level);
    return dark ? LightStyle.tint('FFFFFF', 0.055 + 0.045 * i)
      : LightStyle.tint('FFFFFF', 0.55 + 0.25 * i);
  }

  /** 玻璃卡片 1px 上高光描边：模拟光线打在玻璃边缘 */
  static glassEdge(dark: boolean, level: string): string {
    const i: number = LightStyle.intensity(level);
    return dark ? LightStyle.tint('FFFFFF', 0.10 + 0.12 * i)
      : LightStyle.tint('FFFFFF', 0.88);
  }

  /** 卡片柔阴影：浅色带极淡品牌红辉光，深色用中性黑 */
  static shadowColor(dark: boolean, level: string): string {
    const i: number = LightStyle.intensity(level);
    return dark ? LightStyle.tint('000000', 0.42 + 0.10 * i)
      : LightStyle.tint('E60012', 0.06 + 0.10 * i);
  }

  /** 选中态辉光（chip / 色卡 / 位置卡） */
  static selectedGlow(dark: boolean, level: string): string {
    const i: number = LightStyle.intensity(level);
    return dark ? LightStyle.tint('FF5A67', 0.30 + 0.35 * i)
      : LightStyle.tint('E60012', 0.20 + 0.30 * i);
  }

  /** 选中态底色 */
  static selectedBg(dark: boolean, level: string): string {
    const i: number = LightStyle.intensity(level);
    return dark ? LightStyle.tint('FF5A67', 0.14 + 0.10 * i)
      : LightStyle.tint('E60012', 0.08 + 0.08 * i);
  }

  /**
   * 统一的点击按压光感参数（对齐鸿蒙 ArkUI 通用 .clickEffect，API10+ 无权限）。
   * 按四档强度映射 ClickEffectLevel：high→HEAVY、balanced→MIDDLE、adaptive→LIGHT、weak→null(关闭)。
   * 所有可点击组件共用此工厂，保证"每次交互都有反馈"且随强度设置真实变化。
   * @returns 点击效果对象；weak 档返回 null（ArkUI 用 null 关闭点击反馈）。
   */
  static clickEffect(level: string = LightStyle.levelNow()): ClickEffect | null {
    level = LightStyle.effectiveLevel(level);
    if (level === LightStyle.LEVEL_WEAK) {
      return null;
    }
    if (level === LightStyle.LEVEL_HIGH) {
      return { level: ClickEffectLevel.HEAVY, scale: 0.95 };
    }
    if (level === LightStyle.LEVEL_BALANCED) {
      return { level: ClickEffectLevel.MIDDLE, scale: 0.95 };
    }
    return { level: ClickEffectLevel.LIGHT, scale: 0.90 };
  }

  /**
   * 系统弹框（TextPickerDialog 等）背景模糊等级，按四档强度映射 BlurStyle。
   * SDK 依据：TextPickerDialogOptions.backgroundBlurStyle（since 12），
   * BlurStyle.NONE/Thin/Regular/Thick 为 ArkUI 全局枚举。weak 档关闭模糊退化为纯色。
   */
  static dialogBlur(level: string = LightStyle.levelNow()): BlurStyle {
    level = LightStyle.effectiveLevel(level);
    if (level === LightStyle.LEVEL_WEAK) {
      return BlurStyle.NONE;
    }
    if (level === LightStyle.LEVEL_HIGH) {
      return BlurStyle.Thick;
    }
    if (level === LightStyle.LEVEL_BALANCED) {
      return BlurStyle.Regular;
    }
    return BlurStyle.Thin;
  }

  /**
   * 弹框可读性底色保护（对齐 qingye-reader systemSurfaceBackgroundColor 的防 bug 要点）：
   * SDK 约束 backgroundBlurStyle 非 NONE 时不应同时设 backgroundColor（否则颜色异常），
   * 故仅 weak 档（blur=NONE）返回实色主题卡色保护文字可读性，其它档返回空串（仅用模糊材质）。
   */
  static dialogSurfaceColor(level: string = LightStyle.levelNow(), dark: boolean = false): string {
    level = LightStyle.effectiveLevel(level);
    if (level === LightStyle.LEVEL_WEAK) {
      return dark ? '#1E1E1E' : '#FFFFFF'; // 对齐 ThemeHelper.cardBg 实色
    }
    return '';
  }

  /**
   * 手绘触摸跟随光晕强度（对齐 qingye-reader touchGlowOpacity）：
   * weak=0（关闭）、high=1、balanced/adaptive=0.625；深色表面光效刺眼，统一 ×0.4 降强度。
   * 供 radialGradient 光斑跟随触点时使用，与系统 lightEffect 走同一档位语义。
   */
  static touchGlowOpacity(level: string = LightStyle.levelNow(), dark: boolean = false): number {
    level = LightStyle.effectiveLevel(level);
    if (level === LightStyle.LEVEL_WEAK) {
      return 0;
    }
    const base: number = level === LightStyle.LEVEL_HIGH ? 1 : 0.625;
    return dark ? base * 0.4 : base;
  }

  /** 卡片阴影半径 / 毛玻璃半径 / 光层整体透明度 */
  static shadowRadius(level: string): number {
    return Math.round(6 + 14 * LightStyle.intensity(level));
  }

  static blurRadius(level: string): number {
    return Math.round(20 * LightStyle.intensity(level));
  }

  static glowOpacity(level: string): number {
    return 0.35 + 0.65 * LightStyle.intensity(level);
  }
}

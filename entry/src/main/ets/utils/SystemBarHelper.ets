import { window } from '@kit.ArkUI';
import { common } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { ThemeHelper } from './ThemeHelper';

const TAG: string = 'SystemBarHelper';
const DOMAIN: number = 0x0000;
/** 兜底状态栏高度（vp）：真机读取失败时的安全值 */
const DEFAULT_STATUS_BAR_VP: number = 32;

/**
 * 系统状态栏/导航栏沉浸式同步。
 *
 * 【v0.0.35 真沉浸修复 —— 根因与结论】
 * - 真机像素采样证明：旧实现里状态栏/导航栏本来就是 pageBg(#121212)，与内容区底色一致，
 *   所以单纯改 statusBarColor 色值（v0.0.34）不会产生任何视觉变化。
 * - 真正的割裂：AmbientLight 光晕（品牌红/冷蓝）只铺在"内容区"，而状态栏、底部导航区由
 *   系统栏绘制成纯色，导致"中间有光感、上下死黑"——用户所说"沉浸有问题、有色差"。
 * - 正解（华为官方沉浸式路线）：【全屏布局 + 系统栏透明 + 页面背景/光晕延伸到安全区 +
 *   内容下移避开状态栏】。这样状态栏/导航栏区域透出的就是页面自身的背景与光晕，
 *   整屏上下一体、无色差。
 * - 本类职责：setWindowLayoutFullScreen(true) + 系统栏透明(#00000000) + 图标色显式
 *   contentColor；并把状态栏高度写入 AppStorage('statusBarHeight')，供 Index 根布局
 *   给顶部内容加 padding，避免标题/logo 顶进状态栏。
 */
export class SystemBarHelper {
  /** 6 位 #RRGGBB → 8 位不透明 #FFRRGGBB */
  static toArgb(color: string): string {
    let hex: string = color.trim().replace('#', '');
    if (hex.length === 6) {
      hex = 'FF' + hex;
    }
    return '#' + hex.toUpperCase();
  }

  /** 用已有 Window 同步系统栏（窗口就绪后由 EntryAbility 持有主窗口调用） */
  static syncWithWindow(mainWindow: window.Window, dark: boolean): void {
    try {
      const iconColor: string = SystemBarHelper.toArgb(ThemeHelper.textPrimary(dark));
      // 1) 全屏布局：页面内容可以延伸到状态栏/导航栏之后
      mainWindow.setWindowLayoutFullScreen(true);
      mainWindow.setWindowSystemBarEnable(['navigation', 'status']);
      // 2) 系统栏透明：透出页面自身背景与光晕，实现沉浸无割裂
      mainWindow.setWindowBackgroundColor('#00000000');
      mainWindow.setWindowSystemBarProperties({
        statusBarColor: '#00000000',
        isStatusBarLightIcon: dark,
        statusBarContentColor: iconColor,
        navigationBarColor: '#00000000',
        isNavigationBarLightIcon: dark,
        navigationBarContentColor: iconColor
      });
      // 3) 记录状态栏高度，供内容层加 padding 避开状态栏
      SystemBarHelper.syncStatusBarInset(mainWindow);
      hilog.info(DOMAIN, TAG, 'immersive bars synced: dark=%{public}s icon=%{public}s',
        dark ? 'true' : 'false', iconColor);
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'sync system bars failed: %{public}s', JSON.stringify(e));
    }
  }

  /** 读取状态栏高度（vp）写入 AppStorage，供 Index 内容层避让 */
  private static syncStatusBarInset(mainWindow: window.Window): void {
    let topVp: number = DEFAULT_STATUS_BAR_VP;
    try {
      const topPx: number = mainWindow.getWindowAvoidArea(window.AvoidAreaType.TYPE_SYSTEM).topRect.height;
      if (topPx > 0) {
        topVp = px2vp(topPx);
      }
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'read status bar inset failed, use default: %{public}s', JSON.stringify(e));
    }
    AppStorage.setOrCreate('statusBarHeight', topVp);
  }

  /** 通过当前上下文取主窗口再同步（供页面/主题切换时调用） */
  static sync(context: common.UIAbilityContext, dark: boolean): void {
    window.getLastWindow(context).then((mainWindow: window.Window) => {
      SystemBarHelper.syncWithWindow(mainWindow, dark);
    }).catch((e: Error) => {
      hilog.warn(DOMAIN, TAG, 'getLastWindow failed: %{public}s', JSON.stringify(e));
    });
  }
}

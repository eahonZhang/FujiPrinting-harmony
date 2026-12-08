import { window } from '@kit.ArkUI';
import { common } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { ThemeHelper } from './ThemeHelper';

const TAG: string = 'SystemBarHelper';
const DOMAIN: number = 0x0000;

/**
 * 系统状态栏/导航栏颜色同步。
 *
 * 关键结论（真机截图 + 华为官方"沉浸式"路线一纠正）：
 * - 用户要的是"状态栏沉浸但内容不占用状态栏"。正确做法是【不开 fullScreen】：
 *   状态栏保持自己独立的布局空间，内容从状态栏下方正常排布（箭头/标题不会被顶进状态栏）。
 * - 状态栏/导航栏背景用【不透明的页面背景色 pageBg】，而不是透明(#00000000)。
 *   透明会透出窗口默认灰底，与页面内容黑色割裂；不透明纯色与内容同色才是沉浸。
 * - 上一版的 setWindowLayoutFullScreen(true) + 各页 expandSafeArea(TOP) 是错误方向：
 *   fullScreen 让窗口布局从 y=0 开始、状态栏不再占布局空间，导致内容顶进状态栏区域。
 * - 图标色必须显式设 statusBarContentColor=textPrimary(dark)（对齐 legado3-harmony SystemBars）：
 *   只设 isStatusBarLightIcon=false 时，华为 NEXT 会把图标渲染成半透明灰（像蒙了一层蒙版）；
 *   statusBarContentColor 一旦设置即优先生效，给出明确的深黑(#1A1A1A)/浅白(#EDEDED)图标。
 *   官方明确 contentColor 优先于 lightIcon，二者共存不冲突（lightIcon 仅作兼容兜底）。
 */
export class SystemBarHelper {
  /** 用已有 Window 同步系统栏颜色（推荐：窗口就绪后由 EntryAbility 持有主窗口调用） */
  static syncWithWindow(mainWindow: window.Window, dark: boolean): void {
    try {
      const bg: string = ThemeHelper.pageBg(dark);
      const iconColor: string = ThemeHelper.textPrimary(dark);
      mainWindow.setWindowBackgroundColor(bg);
      // 关闭全屏：状态栏占独立布局空间，页面内容从状态栏下方排布，不占用状态栏
      mainWindow.setWindowLayoutFullScreen(false);
      mainWindow.setWindowSystemBarEnable(['navigation', 'status']);
      // 不透明页面背景色 = 沉浸无割裂；contentColor 显式指定图标色（优先于 lightIcon），消除灰蒙蒙
      mainWindow.setWindowSystemBarProperties({
        statusBarColor: bg,
        isStatusBarLightIcon: dark,
        statusBarContentColor: iconColor,
        navigationBarColor: bg,
        isNavigationBarLightIcon: dark,
        navigationBarContentColor: iconColor
      });
      hilog.info(DOMAIN, TAG, 'sync system bars: dark=%{public}s bg=%{public}s', dark ? 'true' : 'false', bg);
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'sync system bars failed: %{public}s', JSON.stringify(e));
    }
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

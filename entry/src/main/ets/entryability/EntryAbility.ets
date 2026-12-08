import { AbilityConstant, UIAbility, Want, Configuration } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { window } from '@kit.ArkUI';
import { BusinessError } from '@kit.BasicServicesKit';
import { ThemeStore } from '../utils/ThemeStore';
import { SystemBarHelper } from '../utils/SystemBarHelper';
import { NotificationHelper } from '../utils/NotificationHelper';
import { DebugLog } from '../utils/DebugLog';

const TAG: string = 'FujiPrintDemo';
const DOMAIN: number = 0x0000;

/**
 * 应用入口：主题机制完全对齐 legado3-harmony。
 * - onCreate: 注册 appThemeMode 持久化 + 从 preferences 异步 load → applyToStorage → applyThemeColorMode
 * - onConfigurationUpdate / onWindowStageCreate / onForeground: 按当前模式重新判定系统深浅色
 */
export default class EntryAbility extends UIAbility {
  private mainWindow: window.Window | null = null;
  /** 主题恢复 Promise：loadContent 必须等它完成，保证第一帧就用正确主题（对齐参考 themeBootstrapPromise） */
  private themeBootstrapPromise: Promise<void> = Promise.resolve();

  onCreate(want: Want, launchParam: AbilityConstant.LaunchParam): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onCreate');
    // 调试日志开关持久化 + 注入上下文（日志落盘到应用沙箱，用户可在通用设置导出）
    PersistentStorage.persistProp('debugEnabled', false);
    DebugLog.init(this.context);
    // 注入上下文（供 resourceManager 读取系统真实色）+ 系统栏同步回调（状态栏/导航栏跟随主题）
    ThemeStore.setAppContext(this.context);
    ThemeStore.setSystemBarObserver((dark: boolean) => {
      if (this.mainWindow) {
        SystemBarHelper.syncWithWindow(this.mainWindow!, dark);
      }
    });
    // 对齐参考项目：只持久化 appThemeMode（appDarkMode 是派生值，不落盘）
    PersistentStorage.persistProp(ThemeStore.KEY_THEME_MODE, 'system');
    // 通知授权弹窗标记持久化：系统规定用户拒绝后无法再次弹框，只能弹一次，
    // 落盘避免冷启动后重复申请骚扰用户。
    PersistentStorage.persistProp('notifPermissionAsked', false);
    // 通知开关用户选择持久化：关闭后重启保持关闭，不被 Index 的默认值覆盖
    PersistentStorage.persistProp('notificationEnabled', true);
    // 自动关机偏好持久化（秒；0xFFFF=关闭）：打印设置页与维护页共用同一数据源，
    // 跨重启保留，修改时真正下发打印机（修复"只存字符串不下发"的假设置）。
    PersistentStorage.persistProp('autoOffSec', 600);
    // 从 preferences 异步恢复主题模式，恢复后统一判定深浅色。
    // 用 themeBootstrapPromise 持有它，onWindowStageCreate 需等它 settle 后再 loadContent，
    // 避免首帧用默认 system/light 渲染出白底（对齐参考 themeBootstrapPromise.finally → loadContent）。
    this.themeBootstrapPromise = ThemeStore.load(this.context).then((mode: string) => {
      ThemeStore.applyToStorage(mode);
      this.applyThemeColorMode(mode, this.context.config);
    }).catch((e: Error) => {
      hilog.warn(DOMAIN, TAG, 'restore theme failed: %{public}s', JSON.stringify(e));
      this.applyThemeColorMode('system', this.context.config);
    });
  }

  /** 按给定模式 + 配置统一判定（对齐 EntryAbility.applyThemeColorMode） */
  private applyThemeColorMode(mode: string, config: Configuration): void {
    ThemeStore.applyThemeColorMode(this.context, mode, config);
  }

  onConfigurationUpdate(newConfig: Configuration): void {
    // 系统配置变化：对齐参考 syncSystemColorMode(newConfig) —— 用【当前模式 + 最新 config】
    // 重走唯一入口 applyThemeColorMode。显式模式不被系统色覆盖；跟随系统实时刷新 appDarkMode。
    hilog.info(DOMAIN, TAG, 'onConfigurationUpdate colorMode=%{public}d', newConfig.colorMode);
    ThemeStore.applyFromSystemConfig(this.context, newConfig);
  }

  onDestroy(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onDestroy');
  }

  onWindowStageCreate(windowStage: window.WindowStage): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onWindowStageCreate');
    // 对齐参考 themeBootstrapPromise.finally → loadContent：
    // 主题（含 appDarkMode）恢复完成后才加载首帧，杜绝"先白后黑"/冷启动跟随系统白底。
    this.themeBootstrapPromise.finally(() => {
      this.loadStartupContent(windowStage);
    });
  }

  /** 主题恢复完成后加载首帧并同步系统栏 */
  private loadStartupContent(windowStage: window.WindowStage): void {
    windowStage.loadContent('pages/Index', (err: BusinessError) => {
      if (err.code) {
        hilog.error(DOMAIN, TAG, 'loadContent failed: %{public}s', JSON.stringify(err));
        return;
      }
      hilog.info(DOMAIN, TAG, 'loadContent succeeded');
      // 通知授权弹窗必须在 UI 加载后调用（SDK 硬性要求）：首次进入程序主动申请一次，
      // 修复「开关默认开却从不弹框、publish 因未授权静默跳过」的假开问题。
      NotificationHelper.requestOnStartup(this.context);
      // SDK 要求 setColorMode 必须在窗口创建且页面加载后调用：此处补上之前缓存的颜色模式
      ThemeStore.markWindowReady();
      // 窗口就绪后按当前模式+真实系统配置再判定一次，确保 appDarkMode 与状态栏一致
      this.applyThemeColorMode(ThemeStore.currentMode(), this.context.config);
      // 持有主窗口并按当前主题同步系统栏（对齐参考项目 syncStartupWindow），消除"黑状态栏+白页面"割裂
      windowStage.getMainWindow().then((mainWindow: window.Window) => {
        this.mainWindow = mainWindow;
        const dark: boolean = AppStorage.get<boolean>('appDarkMode') ?? false;
        SystemBarHelper.syncWithWindow(mainWindow, dark);
        hilog.info(DOMAIN, TAG, 'mainWindow ready, sync system bars dark=%{public}s', dark ? 'true' : 'false');
      }).catch((e: Error) => {
        hilog.warn(DOMAIN, TAG, 'getMainWindow failed: %{public}s', JSON.stringify(e));
      });
    });
  }

  onWindowStageDestroy(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onWindowStageDestroy');
  }

  onForeground(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onForeground');
    // 对齐 legado3-harmony 的 onForeground → syncSystemColorMode(this.context.config)：
    // 回前台时用当前 config 重新判定。显式模式（dark/light）由 mode 决定，不受 config 影响；
    // 仅「跟随系统」模式按 config.colorMode 写 appDarkMode。避免跟随系统切回前台后停留在旧色。
    this.applyThemeColorMode(ThemeStore.currentMode(), this.context.config);
  }

  onBackground(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onBackground');
  }
}

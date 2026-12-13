import { AbilityConstant, UIAbility, Want, Configuration } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { window } from '@kit.ArkUI';
import { BusinessError } from '@kit.BasicServicesKit';
import { ThemeStore } from '../utils/ThemeStore';
import { SettingsStore } from '../utils/SettingsStore';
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
    DebugLog.init(this.context);
    // 注入上下文（供 resourceManager 读取系统真实色）+ 系统栏同步回调（状态栏/导航栏跟随主题）
    ThemeStore.setAppContext(this.context);
    ThemeStore.setSystemBarObserver((dark: boolean) => {
      if (this.mainWindow) {
        SystemBarHelper.syncWithWindow(this.mainWindow!, dark);
      }
    });
    // 【用户偏好持久化 —— 可靠方案】全部改用 SettingsStore（preferences put + flush 显式落盘），
    // 不再用 PersistentStorage.persistProp：真机验证 persistProp 的偏好在结束进程后全部丢失，
    // 而同样数据用 preferences 的主题模式从不丢。SDK 文档也说明 persistProp 遇到 AppStorage
    // 已存在的 key 会退化为「非持久化」。详见 utils/SettingsStore.ets 注释。
    // 恢复主题模式与全部用户偏好，二者都完成后才 loadContent，保证首帧用已保存的值渲染。
    this.themeBootstrapPromise = Promise.all([
      ThemeStore.load(this.context).then((mode: string) => {
        ThemeStore.applyToStorage(mode);
        this.applyThemeColorMode(mode, this.context.config);
      }).catch((e: Error) => {
        hilog.warn(DOMAIN, TAG, 'restore theme failed: %{public}s', JSON.stringify(e));
        this.applyThemeColorMode('system', this.context.config);
      }),
      SettingsStore.load(this.context)
    ]).then(() => {
      hilog.info(DOMAIN, TAG, 'theme + settings bootstrap done');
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
    // 兜底：退出前把所有偏好落盘（即使某个写入点漏了 persist 也能保住）
    void SettingsStore.persist();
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
    // 连接守护补查：App 在后台时 setInterval 会被系统冻结（真机日志出现 93s/7.5min 空档），
    // 切回前台立刻通知 Index 补一次 STATUS 查询，消除"切回来还显示旧连接状态"的空档。
    // 用 AppStorage 时间戳做信号：Index 以 @StorageLink + @Watch 监听（页面组件无法被 Ability 直接持有）。
    AppStorage.setOrCreate('foregroundTick', Date.now());
  }

  onBackground(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onBackground');
    // 兜底：切后台/被杀前把所有偏好落盘（用户「结束程序」时保证设置不丢）
    void SettingsStore.persist();
  }
}

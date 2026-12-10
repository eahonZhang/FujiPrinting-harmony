import { common, Configuration, ConfigurationConstant } from '@kit.AbilityKit';
import preferences from '@ohos.data.preferences';
import { hilog } from '@kit.PerformanceAnalysisKit';

const TAG: string = 'ThemeStore';
const DOMAIN: number = 0x0000;

/** 主题模式 AppStorage key（唯一持久化 key，对齐 legado3-harmony AppThemeModeStore.KEY_THEME_MODE） */
export const KEY_THEME_MODE: string = 'appThemeMode';
/**
 * 系统真实深浅色的诊断镜像。注意：它【不是】UI 驱动源，也绝不能被 currentDark() 依赖。
 * 历史 bug：此前用 AppStorage.set 写这个 key，但没有任何页面 @StorageLink('systemDark')，
 * 华为官方文档明确 AppStorage.set 对不存在的 key 静默失败 → 跟随系统模式恒取 false（白底）。
 * 现在统一用 setOrCreate 创建，仅用于诊断展示，UI 判定只走 applyThemeColorMode(mode, config)。
 */
export const KEY_SYSTEM_DARK: string = 'systemDark';
/** 最终生效深浅色：唯一 UI 驱动源，所有页面 @StorageLink('appDarkMode') 直接读取 */
export const KEY_APP_DARK: string = 'appDarkMode';

/**
 * 主题模式存储：机制完全对齐 legado3-harmony 的 AppThemeModeStore + EntryAbility.applyThemeColorMode。
 * - appThemeMode：唯一持久化 key（preferences put+flush），决定选中态与跨进程保留。
 * - appDarkMode：唯一 UI 深浅色驱动源（boolean）。所有页面直接 @StorageLink('appDarkMode') 读取。
 *
 * 【重要设计约束 —— 修复"跟随系统无效/重启后选中深色但生效浅色"】
 * 与参考项目一致，深浅色只有一个计算入口 applyThemeColorMode(mode, config)：
 *   dark  → appDarkMode=true；light → appDarkMode=false；system → (config 判定的系统色)
 * 不存在 systemDark→currentDark() 的派生链；currentDark() 只回读唯一 UI 源 appDarkMode。
 * 所有写入一律 AppStorage.setOrCreate（set 对未创建的 key 静默失败，是本次故障的根因）。
 */
export class ThemeStore {
  static readonly KEY_THEME_MODE: string = 'appThemeMode';
  private static readonly STORE_NAME: string = 'app_theme_mode';
  private static cachedMode: string = '';
  private static appliedColorMode: number = -1;
  private static windowReady: boolean = false;
  private static hasPendingColorMode: boolean = false;
  private static pendingColorMode: number = -1;
  private static pendingContext: common.Context | null = null;
  /** 应用上下文（EntryAbility 注入，供 resourceManager 在系统 config 未定时兜底读真实色） */
  private static appContext: common.Context | null = null;
  /** 系统栏同步回调（由 EntryAbility 注入，避免 ThemeStore 依赖窗口） */
  private static systemBarObserver: ((dark: boolean) => void) | null = null;

  /** 注入系统栏同步回调（EntryAbility 注册，主题/系统色变化时同步状态栏与导航栏） */
  static setSystemBarObserver(observer: (dark: boolean) => void): void {
    ThemeStore.systemBarObserver = observer;
  }

  /** 注入应用上下文（供 resourceManager 读取系统真实深浅色） */
  static setAppContext(context: common.Context): void {
    ThemeStore.appContext = context;
  }

  static normalizeMode(mode: string): string {
    return mode === 'light' || mode === 'dark' || mode === 'system' ? mode : 'system';
  }

  /** 从 preferences 读取持久化主题模式（对齐 AppThemeModeStore.load） */
  static async load(context: common.Context): Promise<string> {
    if (ThemeStore.cachedMode) {
      return ThemeStore.cachedMode;
    }
    try {
      const store = await preferences.getPreferences(context, ThemeStore.STORE_NAME);
      const fallback: string = AppStorage.get<string>(ThemeStore.KEY_THEME_MODE) || 'system';
      const value = await store.get(ThemeStore.KEY_THEME_MODE, fallback);
      const mode: string = typeof value === 'string' ? ThemeStore.normalizeMode(value) : 'system';
      ThemeStore.cachedMode = mode;
      hilog.info(DOMAIN, TAG, 'load: mode=%{public}s', mode);
      return mode;
    } catch (e) {
      const mode: string = ThemeStore.normalizeMode(AppStorage.get<string>(ThemeStore.KEY_THEME_MODE) || 'system');
      ThemeStore.cachedMode = mode;
      hilog.warn(DOMAIN, TAG, 'load failed, fallback AppStorage: %{public}s', JSON.stringify(e));
      return mode;
    }
  }

  /** 保存主题模式到 preferences（对齐 AppThemeModeStore.save） */
  static async save(context: common.Context, mode: string): Promise<void> {
    const normalized: string = ThemeStore.normalizeMode(mode);
    ThemeStore.cachedMode = normalized;
    ThemeStore.applyToStorage(normalized);
    try {
      const store = await preferences.getPreferences(context, ThemeStore.STORE_NAME);
      await store.put(ThemeStore.KEY_THEME_MODE, normalized);
      await store.flush();
      hilog.info(DOMAIN, TAG, 'save: mode=%{public}s flushed', normalized);
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'save failed: %{public}s', JSON.stringify(e));
    }
  }

  /** 写 AppStorage（对齐 AppThemeModeStore.applyToStorage，用 setOrCreate） */
  static applyToStorage(mode: string): void {
    const normalized: string = ThemeStore.normalizeMode(mode);
    ThemeStore.cachedMode = normalized;
    AppStorage.setOrCreate(ThemeStore.KEY_THEME_MODE, normalized);
  }

  /** 当前模式（优先进程缓存，其次 AppStorage） */
  static currentMode(): string {
    return ThemeStore.normalizeMode(ThemeStore.cachedMode || AppStorage.get<string>(ThemeStore.KEY_THEME_MODE) || 'system');
  }

  /**
   * 系统是否深色 —— 仅在「跟随系统」模式下调用，是 mode='system' 时深色的唯一判定来源。
   * 与参考项目一致优先用 config.colorMode；仅当 config 未定(NOT_SET)时用 resourceManager 兜底。
   * resourceManager.ColorMode 与 ConfigurationConstant.ColorMode 的 DARK 同为 0（华为官方文档）。
   */
  static systemIsDark(config?: Configuration): boolean {
    if (config) {
      if (config.colorMode === ConfigurationConstant.ColorMode.COLOR_MODE_DARK) return true;
      if (config.colorMode === ConfigurationConstant.ColorMode.COLOR_MODE_LIGHT) return false;
    }
    const ctx: common.Context | null = ThemeStore.appContext;
    if (ctx) {
      try {
        return ctx.resourceManager.getConfigurationSync().colorMode === 0;
      } catch (e) {
        hilog.warn(DOMAIN, TAG, 'read resourceManager colorMode failed: %{public}s', JSON.stringify(e));
      }
    }
    return false;
  }

  /**
   * 当前生效是否深色：直接回读唯一 UI 源 appDarkMode。
   * 【绝不】从 mode/systemDark 派生 —— 派生链正是"选中深色但生效浅色"的历史根因。
   */
  static currentDark(): boolean {
    return AppStorage.get<boolean>(KEY_APP_DARK) ?? false;
  }

  /** 窗口就绪标记（loadContent 成功后调用；setColorMode 需在窗口创建后生效） */
  static markWindowReady(): void {
    ThemeStore.windowReady = true;
    if (ThemeStore.hasPendingColorMode && ThemeStore.pendingContext) {
      const cm: number = ThemeStore.pendingColorMode;
      const ctx: common.Context = ThemeStore.pendingContext;
      ThemeStore.hasPendingColorMode = false;
      ThemeStore.pendingContext = null;
      ThemeStore.setColorModeNow(ctx, cm);
    }
  }

  /**
   * 唯一深浅色计算入口，完全对齐 legado3-harmony.EntryAbility.applyThemeColorMode：
   * dark → true；light → false；system → systemIsDark(config)。
   * 结果用 setOrCreate 写入唯一 UI 源 appDarkMode，@StorageLink 立即驱动全部页面重绘。
   * 返回 dark 供调用方即时同步本地 @StorageLink / 系统栏。
   */
  static applyThemeColorMode(context: common.Context, mode: string, config?: Configuration): boolean {
    const m: string = ThemeStore.normalizeMode(mode);
    ThemeStore.applyToStorage(m);

    let colorMode: number;
    let dark: boolean;
    if (m === 'dark') {
      colorMode = ConfigurationConstant.ColorMode.COLOR_MODE_DARK;
      dark = true;
      ThemeStore.setColorMode(context, colorMode);
    } else if (m === 'light') {
      colorMode = ConfigurationConstant.ColorMode.COLOR_MODE_LIGHT;
      dark = false;
      ThemeStore.setColorMode(context, colorMode);
    } else {
      // ===== 跟随系统：切回时的深浅色判定顺序修复（真机 bug 根因）=====
      // 旧代码先 `dark = systemIsDark(config)` 再 setColorMode(NOT_SET)，判定用的是
      // 上一次 setColorMode(LIGHT/DARK) 污染后的 ctx.config.colorMode。系统深色场景下：
      //   切浅色 → setColorMode(LIGHT=1) 把 ctx.config.colorMode 改成 1；
      //   切回跟随系统 → 仍读这个 1 → 误判浅色，且 setColorMode(NOT_SET) 的系统回调
      //   不及时，错误值保持到 onForeground（切应用重进）才纠正。
      // 修复：先把应用恢复为跟随系统（NOT_SET），再用恢复后的真实配置判定。
      colorMode = ConfigurationConstant.ColorMode.COLOR_MODE_NOT_SET;
      ThemeStore.setColorMode(context, colorMode);
      dark = ThemeStore.readSystemDarkAfterReset(context, config);
      // 双保险：部分机型 setColorMode 异步刷新 config，延迟用最新配置复核一次
      ThemeStore.deferredSystemDarkRecheck(context);
    }
    // 关键修复：一律 setOrCreate（set 对未创建的 key 静默失败）
    AppStorage.setOrCreate(KEY_APP_DARK, dark);
    // 诊断镜像同样必须 setOrCreate 创建，便于截图核对 systemIsDark 判定
    AppStorage.setOrCreate(KEY_SYSTEM_DARK, ThemeStore.systemIsDark(config));
    ThemeStore.notifySystemBar(dark);
    hilog.info(DOMAIN, TAG, 'apply: mode=%{public}s dark=%{public}s colorMode=%{public}d',
      m, dark ? 'true' : 'false', colorMode);
    return dark;
  }

  /**
   * 跟随系统模式专用：在 setColorMode(NOT_SET) 之后读取系统真实深色。
   * 重新读取应用当前 configuration（此时已恢复跟随系统），若其 colorMode 为 NOT_SET/未定，
   * systemIsDark 会走 resourceManager 兜底读系统资源配置 —— 二者都不再是被显式
   * LIGHT/DARK 覆盖前的污染值，可从根上避免「切回跟随系统仍停留旧色」。
   */
  private static readSystemDarkAfterReset(context: common.Context, config?: Configuration): boolean {
    let probe: Configuration | undefined = config;
    try {
      probe = (context as common.UIAbilityContext).config ?? config;
    } catch (e) {
      probe = config;
    }
    return ThemeStore.systemIsDark(probe);
  }

  /** 延迟复核跟随系统深色：覆盖 setColorMode(NOT_SET) 异步刷新 config 的机型 */
  private static deferredSystemDarkRecheck(context: common.Context): void {
    setTimeout(() => {
      if (ThemeStore.currentMode() !== 'system') {
        return;
      }
      let probe: Configuration | undefined;
      try {
        probe = (context as common.UIAbilityContext).config;
      } catch (e) {
        probe = undefined;
      }
      const latest: boolean = ThemeStore.systemIsDark(probe);
      const current: boolean = ThemeStore.currentDark();
      if (latest !== current) {
        AppStorage.setOrCreate(KEY_APP_DARK, latest);
        ThemeStore.notifySystemBar(latest);
        hilog.info(DOMAIN, TAG, 'deferred system dark recheck: %{public}s -> %{public}s',
          current ? 'dark' : 'light', latest ? 'dark' : 'light');
      }
    }, 200);
  }

  /**
   * onConfigurationUpdate / onForeground 调用：对齐参考项目 syncSystemColorMode，
   * 用【当前模式 + 最新 config】重新走唯一入口，显式模式不被系统色覆盖，跟随系统实时刷新。
   */
  static applyFromSystemConfig(context: common.Context, newConfig: Configuration): void {
    ThemeStore.applyThemeColorMode(context, ThemeStore.currentMode(), newConfig);
  }

  /** 兼容旧签名：按最新 config 刷新系统色（内部走唯一入口，避免派生链） */
  static updateSystemDark(config: Configuration): void {
    const ctx: common.Context | null = ThemeStore.appContext;
    if (!ctx) return;
    ThemeStore.applyThemeColorMode(ctx, ThemeStore.currentMode(), config);
  }

  /** 通知系统栏同步（状态栏/导航栏颜色跟随主题） */
  private static notifySystemBar(dark: boolean): void {
    if (ThemeStore.systemBarObserver) {
      ThemeStore.systemBarObserver(dark);
    }
  }

  /** 供 ThemePage 直接切换后同步系统栏 */
  static syncSystemBars(dark: boolean): void {
    ThemeStore.notifySystemBar(dark);
  }

  /** setColorMode：窗口未就绪时先缓存，就绪后补调用；就绪后按 colorMode 去重 */
  private static setColorMode(context: common.Context, colorMode: number): void {
    if (!ThemeStore.windowReady) {
      ThemeStore.hasPendingColorMode = true;
      ThemeStore.pendingColorMode = colorMode;
      ThemeStore.pendingContext = context;
      hilog.info(DOMAIN, TAG, 'setColorMode deferred (window not ready): %{public}d', colorMode);
      return;
    }
    ThemeStore.setColorModeNow(context, colorMode);
  }

  private static setColorModeNow(context: common.Context, colorMode: number): void {
    if (ThemeStore.appliedColorMode === colorMode) {
      return;
    }
    ThemeStore.appliedColorMode = colorMode;
    hilog.info(DOMAIN, TAG, 'setColorMode now=%{public}d', colorMode);
    try {
      (context as common.UIAbilityContext).getApplicationContext().setColorMode(colorMode);
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'setColorMode failed: %{public}s', JSON.stringify(e));
    }
  }
}

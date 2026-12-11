import { common } from '@kit.AbilityKit';
import preferences from '@ohos.data.preferences';
import { hilog } from '@kit.PerformanceAnalysisKit';

const TAG: string = 'SettingsStore';
const DOMAIN: number = 0x0000;
const STORE_NAME: string = 'app_settings';

/**
 * 用户偏好持久化（可靠方案，与 ThemeStore 完全同款：preferences put + flush 显式落盘）。
 *
 * 为什么不再用 PersistentStorage.persistProp：
 * - 真机验证：所有 persistProp 的偏好在结束进程后全部丢失，而用 preferences 的主题模式从不丢。
 * - SDK 文档（common_ts_ets_api.d.ts:878-880）明确：persistProp 遇到 AppStorage 已存在的 key 时，
 *   用内存值覆盖磁盘值，且该属性变为「非持久化」。多页面 @StorageLink 默认值会在 UI 加载时
 *   抢先创建这些 key，导致持久化链路失效。
 * - preferences 的 flush() 是同步落盘，不受上述时序影响，是最可靠的方式。
 *
 * 用法：
 * 1. EntryAbility.onCreate：await load(context) —— 在 loadContent 之前恢复所有偏好到 AppStorage。
 * 2. 任一偏好在 AppStorage 中变化后：persist() —— 把当前值批量写回 preferences 并 flush。
 *    Index 常驻组件用 @StorageLink + @Watch('onPrefChanged') 统一监听所有偏好键，自动触发 persist()。
 */
interface PrefSpec {
  key: string;
  def: string | number | boolean;
}

/** 所有需要跨重启保留的用户偏好及其默认值 */
const PREF_SPECS: PrefSpec[] = [
  { key: 'debugEnabled', def: false },
  { key: 'notificationEnabled', def: true },
  { key: 'notifPermissionAsked', def: false },
  { key: 'autoOffSec', def: 600 },
  { key: 'dateStampMode', def: 'off' },
  { key: 'fujiAutoFix', def: false },
  { key: 'selectedModel', def: '小俏印（一代）' },
  { key: 'modelSelected', def: false },
  { key: 'immersiveLightLevel', def: 'adaptive' },
  // Wi-Fi 配网：路由器模式开关 + 历史 SSID/密码（源码 RouteSettingsActivity 的 route_info SharedPreferences）
  { key: 'routeEnabled', def: false },
  { key: 'routerSsid', def: '' },
  { key: 'routerPwd', def: '' },
  // I2SharedPreference.java:8-17 的 5 套富士自动修正开关 + 总开关（PhotoPreviewActivity:145-163 分流）
  { key: 'fastModeSwitch', def: false },
  { key: 'commonModeSwitch', def: false },
  { key: 'idModeSwitch', def: false },
  { key: 'templateModeSwitch', def: false },
  { key: 'puzzleSwitchKey', def: false },
  { key: 'masterSwitch', def: false },
  // PrintActivity:1171-1236 issavepicture 按 classType 存 0/1
  { key: 'saveQuickPrint', def: 0 },
  { key: 'saveNormalPrint', def: 0 },
  { key: 'saveIdcardPrint', def: 0 },
  { key: 'saveTemplatePrint', def: 0 },
  { key: 'savePuzzlePrint', def: 0 },
  // 日期设置三项：AddDateActivity 的 ShareDataLocal setDateFormat/setDateTextPosition/setDateTextColor
  { key: 'dateFormat', def: 'dd/mm/yy' },
  { key: 'datePosition', def: 'bottom_left' },
  { key: 'dateColor', def: 'White' },
  // 剩余色带提醒：ColorBandRemindActivity 的 getColorBandRemine / getPrintedPhotosNumber
  { key: 'colorBandRemind', def: false },
  { key: 'printedPhotosNumber', def: 0 },
  // 首开隐私对话框：StartActivity 的 ShareDataLocal.setUserAgreed
  { key: 'userAgreed', def: false },
  // 添加打印机：AddPrinterActivity 的 mCurrentWifi / getSavedPrinter
  { key: 'currentWifiSsid', def: '' },
  // i2 总开关（activity_printer_settings.xml:61 默认 checked=true；I2SharedPreference.checkMasterSwitch）
  { key: 'i2MasterSwitch', def: true }
];

export class SettingsStore {
  private static store: preferences.Preferences | null = null;

  /** 启动时从 preferences 恢复所有偏好到 AppStorage（必须在 loadContent 之前 await 完成） */
  static async load(context: common.Context): Promise<void> {
    try {
      const store = await preferences.getPreferences(context, STORE_NAME);
      SettingsStore.store = store;
      for (const spec of PREF_SPECS) {
        const value: string | number | boolean = await store.get(spec.key, spec.def) as string | number | boolean;
        AppStorage.setOrCreate(spec.key, value);
      }
      hilog.info(DOMAIN, TAG, 'load: restored %{public}d prefs', PREF_SPECS.length);
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'load failed: %{public}s', JSON.stringify(e));
      // 读取失败也要保证键存在，避免 UI @StorageLink 用组件默认值覆盖
      for (const spec of PREF_SPECS) {
        if (AppStorage.get(spec.key) === undefined) {
          AppStorage.setOrCreate(spec.key, spec.def);
        }
      }
    }
  }

  /** 把当前 AppStorage 中所有偏好批量写回 preferences 并 flush 落盘 */
  static async persist(): Promise<void> {
    const store = SettingsStore.store;
    if (!store) {
      return;
    }
    try {
      for (const spec of PREF_SPECS) {
        const value: string | number | boolean | undefined = AppStorage.get(spec.key);
        if (value !== undefined) {
          await store.put(spec.key, value);
        }
      }
      await store.flush();
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'persist failed: %{public}s', JSON.stringify(e));
    }
  }
}

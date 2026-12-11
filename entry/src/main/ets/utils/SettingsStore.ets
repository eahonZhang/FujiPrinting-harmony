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
  { key: 'routerPwd', def: '' }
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

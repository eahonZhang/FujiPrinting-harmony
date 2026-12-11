import { bundleManager } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';

const TAG: string = 'AppVersion';
const DOMAIN: number = 0x0000;

/**
 * 应用版本号唯一真源 —— 运行时从 app.json5 的 versionName 读取，
 * 与系统"签名安装/应用市场"显示的版本始终一致，杜绝界面硬编码导致的版本不同步。
 *
 * 背景：v0.0.13 之前版本在 AboutPage / ProfilePage / GeneralSettingsPage 分别硬编码版本号，
 * 升版时只改了 app.json5（0.0.14）却漏改界面，导致签名安装显示 0.0.14、App 内仍显示 0.0.13。
 * 改为运行时读取后，今后升版只需改 app.json5 一处。
 *
 * API 依据：bundleManager.getBundleInfoForSelfSync(GET_BUNDLE_INFO_DEFAULT).versionName
 * 对应 BundleInfo.versionName（SDK @ohos.bundle.bundleManager.d.ts:75）。
 */
export class AppVersion {
  /** 读取失败时的兜底值（仅极端情况：API 抛异常）。正常安装路径必走 app.json5 真值。 */
  private static readonly FALLBACK: string = '0.0.37';

  static get(): string {
    try {
      const info: bundleManager.BundleInfo =
        bundleManager.getBundleInfoForSelfSync(bundleManager.BundleFlag.GET_BUNDLE_INFO_DEFAULT);
      return info.versionName.length > 0 ? info.versionName : AppVersion.FALLBACK;
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'read versionName failed, use fallback: %{public}s', JSON.stringify(e));
      return AppVersion.FALLBACK;
    }
  }
}

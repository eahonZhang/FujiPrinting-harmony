import { abilityAccessCtrl, Permissions, common } from '@kit.AbilityKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';

const TAG: string = 'PermissionHelper';
const DOMAIN: number = 0x0000;

/**
 * 与安卓版「发现附近设备」权限弹窗对应的能力封装。
 * 本应用设备发现走 mDNS + TCP 直连，不使用蓝牙；鸿蒙侧仅需「大致位置」这一种
 * user_grant 权限即可触发系统授权弹窗（蓝牙相关权限已从 manifest 移除）。
 */
export class PermissionHelper {
  /**
   * 需要动态申请的权限（user_grant）。仅保留实际声明且必须动态申请的大致位置。
   * 蓝牙发现（DISCOVER_BLUETOOTH）、Wi-Fi 信息类权限均为 system_grant 且未被使用，
   * 已从 manifest 移除，不再在此申请。
   */
  static readonly NEARBY_PERMISSIONS: Array<Permissions> = [
    'ohos.permission.APPROXIMATELY_LOCATION' as Permissions
  ];

  static checkPermission(context: common.UIAbilityContext, permission: Permissions): boolean {
    const atManager = abilityAccessCtrl.createAtManager();
    try {
      const grantStatus = atManager.checkAccessTokenSync(
        context.applicationInfo.accessTokenId,
        permission
      );
      return grantStatus === abilityAccessCtrl.GrantStatus.PERMISSION_GRANTED;
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, 'checkPermission failed: %{public}s', JSON.stringify(e));
      return false;
    }
  }

  /**
   * 发起动态授权，返回是否全部授予。
   * 调用此方法时系统会弹出「允许使用位置信息/发现附近设备」弹窗，
   * 与安卓版选择打印机后的弹窗体验一致。
   */
  static async requestNearbyPermissions(context: common.UIAbilityContext): Promise<boolean> {
    const atManager = abilityAccessCtrl.createAtManager();
    try {
      const result = await atManager.requestPermissionsFromUser(
        context,
        PermissionHelper.NEARBY_PERMISSIONS
      );
      return result.authResults.every(
        (status: number) => status === abilityAccessCtrl.GrantStatus.PERMISSION_GRANTED
      );
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, 'requestNearbyPermissions failed: %{public}s', JSON.stringify(e));
      return false;
    }
  }
}

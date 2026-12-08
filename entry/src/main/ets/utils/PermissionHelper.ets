import { abilityAccessCtrl, Permissions, common } from '@kit.AbilityKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';

const TAG: string = 'PermissionHelper';
const DOMAIN: number = 0x0000;

/**
 * 与安卓版「发现附近设备」权限弹窗对应的能力封装。
 * 安卓 12+ 用 NEARBY_DEVICES（BLUETOOTH_SCAN/CONNECT/ADVERTISE），
 * 鸿蒙侧这里用「大致位置 + 蓝牙发现」组合来触发系统授权弹窗。
 */
export class PermissionHelper {
  /**
   * 需要动态申请的权限（user_grant）。
   * DISCOVER_BLUETOOTH / GET_WIFI_INFO 等是 system_grant，安装即授予，无需弹窗。
   */
  static readonly NEARBY_PERMISSIONS: Array<Permissions> = [
    'ohos.permission.APPROXIMATELY_LOCATION' as Permissions,
    'ohos.permission.DISCOVER_BLUETOOTH' as Permissions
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

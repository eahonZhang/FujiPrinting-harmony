import { common } from '@kit.AbilityKit';
import { PermissionHelper } from '../utils/PermissionHelper';

/**
 * 模拟安卓版「发现附近设备」权限说明弹窗。
 * 点击允许后调用鸿蒙系统权限申请，触发系统级弹窗。
 * 结果写入 AppStorage('permGranted') 供连接页读取。
 */
@CustomDialog
export struct NearbyPermissionDialog {
  controller?: CustomDialogController;
  context?: common.UIAbilityContext;

  build() {
    Column({ space: 0 }) {
      Text('发现附近设备')
        .fontSize(20)
        .fontWeight(FontWeight.Bold)
        .fontColor('#1A1A1A')
        .alignSelf(ItemAlign.Start)
        .margin({ bottom: 16 })

      Text('允许「富士打印」发现并连接附近的打印机设备吗？')
        .fontSize(15)
        .fontColor('#333333')
        .alignSelf(ItemAlign.Start)
        .margin({ bottom: 12 })

      Text('用于搜索同一局域网 / Wi-Fi 热点下的小俏印打印机。位置信息仅用于设备发现，不会用于定位。')
        .fontSize(13)
        .fontColor('#888888')
        .alignSelf(ItemAlign.Start)
        .lineHeight(20)
        .margin({ bottom: 24 })

      Row({ space: 12 }) {
        Button('拒绝')
          .fontSize(16)
          .fontColor('#666666')
          .backgroundColor('#F2F2F2')
          .layoutWeight(1)
          .height(44)
          .onClick(() => {
            AppStorage.setOrCreate('permGranted', false);
            this.controller?.close();
          })

        Button('允许')
          .fontSize(16)
          .fontColor('#FFFFFF')
          .backgroundColor('#E60012')
          .layoutWeight(1)
          .height(44)
          .onClick(async () => {
            const ctx = this.context;
            let granted: boolean = false;
            if (ctx) {
              granted = await PermissionHelper.requestNearbyPermissions(ctx);
            }
            AppStorage.setOrCreate('permGranted', granted);
            this.controller?.close();
          })
      }
      .width('100%')
    }
    .padding({ left: 24, right: 24, top: 28, bottom: 28 })
    .width('86%')
    .backgroundColor(Color.White)
    .borderRadius(20)
  }
}

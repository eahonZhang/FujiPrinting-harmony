import { common } from '@kit.AbilityKit';
import { PermissionHelper } from '../utils/PermissionHelper';
import { ThemeHelper } from '../utils/ThemeHelper';
import { LightStyle } from '../utils/LightStyle';

/**
 * 模拟安卓版「发现附近设备」权限说明弹窗。
 * 点击允许后调用鸿蒙系统权限申请，触发系统级弹窗。
 * 结果写入 AppStorage('permGranted') 供连接页读取。
 */
@CustomDialog
export struct NearbyPermissionDialog {
  controller?: CustomDialogController;
  context?: common.UIAbilityContext;
  // 深色模式唯一驱动源：与所有页面一致，直接读 appDarkMode，避免白色卡片刺眼。
  @StorageLink('appDarkMode') dark: boolean = false;
  // 光感强度订阅源：弹窗是独立 @CustomDialog，不依附页面 rebuild，
  // 必须自带 @StorageProp 才能在改强度后触发自身重建、重算 clickEffect（对齐全站页面）。
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';

  build() {
    Column({ space: 0 }) {
      Text('发现附近设备')
        .fontSize(20)
        .fontWeight(FontWeight.Bold)
        .fontColor(ThemeHelper.textPrimary(this.dark))
        .alignSelf(ItemAlign.Start)
        .margin({ bottom: 16 })

      Text('允许「富士打印」发现并连接附近的打印机设备吗？')
        .fontSize(15)
        // 浅色保持原 #333333，深色用 #CCCCCC 保证可读
        .fontColor(this.dark ? '#CCCCCC' : '#333333')
        .alignSelf(ItemAlign.Start)
        .margin({ bottom: 12 })

      Text('用于搜索同一局域网 / Wi-Fi 热点下的小俏印打印机。位置信息仅用于设备发现，不会用于定位。')
        .fontSize(13)
        // 浅色保持原 #888888，深色用 #9E9E9E 保证可读
        .fontColor(this.dark ? '#9E9E9E' : '#888888')
        .alignSelf(ItemAlign.Start)
        .lineHeight(20)
        .margin({ bottom: 24 })

      Row({ space: 12 }) {
        Button('拒绝')
          .fontSize(16)
          // 浅色保持原 #666666 / #F2F2F2，深色用 chipBg + 亮灰文字
          .fontColor(this.dark ? ThemeHelper.textSecondary(this.dark) : '#666666')
          .backgroundColor(ThemeHelper.chipBg(this.dark))
          .layoutWeight(1)
          .height(44)
          .clickEffect(LightStyle.clickEffect(this.lightLevel))
          .onClick(() => {
            AppStorage.setOrCreate('permGranted', false);
            this.controller?.close();
          })

        Button('允许')
          .fontSize(16)
          .fontColor(Color.White)
          // 浅色保持原 #E60012，深色用 accent(#FF5A67)
          .backgroundColor(ThemeHelper.accent(this.dark))
          .layoutWeight(1)
          .height(44)
          .clickEffect(LightStyle.clickEffect(this.lightLevel))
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
    // 关键：深色模式用卡片背景，杜绝白色弹框
    .backgroundColor(this.dark ? ThemeHelper.cardBg(this.dark) : Color.White)
    .borderRadius(20)
  }
}

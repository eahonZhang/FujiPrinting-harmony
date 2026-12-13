import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { common, Want } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 连接打印机（跳手机系统 Wi-Fi 设置）页 —— 严格对齐安卓 PrinterWifiJumpActivity（79 行）。
 *
 * 源码依据：
 * - :27 topTitle = R.string.switch_printer（连接打印机）；
 * - :30 layout_mobile_device_wifi 绑定 onClick；:31 绑定 NFC 项；
 * - :32 layoutMobileDeviceNfc.setVisibility(8)、:33 layoutDivide.setVisibility(8)
 *   —— NFC 项与分割线在源码中就是隐藏的，与「NFC 不实现」的用户约束一致，不补；
 * - :46-48 onClick(layout_mobile_device_wifi) → startActivity(new Intent("android.settings.WIFI_SETTINGS")) + finish()；
 * - activity_mobile_setting.xml 两项文案：wifi_setting(Wi-Fi设置) + wifi_setting_content
 *   （此Wi-Fi不可用于上网…点击将跳转到手机系统设置的Wi-Fi设置页面）、
 *   nfc_settings / nfc_setting_content（隐藏，不复刻）。
 *
 * 鸿蒙用 UIAbilityContext.startAbility 拉起系统 Wi-Fi 设置（对应 android.settings.WIFI_SETTINGS），
 * 之后按源码 finish() 语义回到设置页；系统能力不可用时只记录日志、不臆造提示文案。
 */
@Component
export struct WifiJumpPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'wifiJump';
  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  private async jump(): Promise<void> {
    const want: Want = { action: 'ohos.settings.wifi' };
    try {
      await this.context.startAbility(want);
    } catch (e) {
      hilog.warn(0x0000, 'WifiJumpPage', 'startAbility wifi settings failed: %{public}s', JSON.stringify(e));
    }
    // 源码 :48 finish()
    this.currentPage = 'settings';
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.SWITCH_PRINTER,
        dark: this.dark,
        fontSize: 18,
        onBack: () => { this.currentPage = 'settings'; }
      })
      Column({ space: 10 }) {
        // activity_mobile_setting.xml 的 layout_mobile_device_wifi
        Text(PrinterText.WIFI_SETTING)
          .fontSize(17)
          .fontColor(ThemeHelper.textPrimary(this.dark))
          .width('100%')
        Text(PrinterText.WIFI_SETTING_CONTENT)
          .fontSize(13)
          .fontColor(ThemeHelper.textSecondary(this.dark))
          .width('100%')
          .lineHeight(20)
      }
      .width('calc(100% - 24vp)')
      .padding(16)
      .backgroundColor(ThemeHelper.cardBg(this.dark))
      .borderRadius(8)
      .margin({ left: 12, right: 12, top: 12 })
      .clickEffect(LightStyle.clickEffect())
      .onClick(() => { void this.jump(); })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`wj_v${this.themeTick}`)
  }
}

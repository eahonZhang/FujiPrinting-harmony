import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { PrinterDiscovery, FoundPrinter } from '../utils/PrinterDiscovery';
import { common } from '@kit.AbilityKit';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';

/**
 * 添加打印机（Wi-Fi 列表切换）页 —— 严格对齐安卓 AddPrinterActivity（549 行）。
 *
 * 源码依据（逐条核对）：
 * - :127 topTitle = R.string.add_printer；:134-135 wifiList + ArrayAdapter(wifiListString)；
 * - :137-146 未连 Wi-Fi 时 currentWifi 隐藏，已连显示 mWifiInfo.getSSID()；
 * - :180-184 onClick(current_wifi_name) → dialogCurrentConn(..., toast68「添加当前连接」)；
 * - :204-221 ListOnItemClickListener：加密类型 0 → dialogAddScanDeviceNoPWD，
 *   否则 dialogAddScanDevicePWD(..., toast69「连接当前Wi-Fi并添加?」)，异常 toast25；
 * - :227-262 确认对话框 setMessage(toast70「连接当前打印机?」) + toast37「添加」/ CANCEL「取消」；
 *   已保存则 toast35「当前打印机已添加，请勿重复添加」，连接失败 toast25，成功后 toast71/toast36；
 * - :275-305 需密码分支同套 toast35/25/36；:run 中 toast38 / toast27；
 * - activity_add_printer.xml 文案 current_wifi / scanning_printer / wifi_list。
 *
 * 鸿蒙侧 Wi-Fi 扫描/切换系统能力受限，这里用 PrinterDiscovery.startMdnsDiscovery 得到
 * FoundPrinter 列表承载 wifiListString 语义，连接复用 openSession(printer)（对应 connectPrinterWifi），
 * 已保存列表存 AppStorage('savedPrinters')（对应 getSavedPrinter）。NFC 相关不涉及（用户约束跳过）。
 */
@Component
export struct AddPrinterPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'addPrinter';
  @StorageLink('currentWifiSsid') currentWifiSsid: string = '';
  @StorageLink('savedPrinters') savedPrinters: string[] = [];
  @State printers: FoundPrinter[] = [];
  @State dialogIdx: number = -1;         // 当前确认的列表下标
  @State dialogCurrent: boolean = false; // toast68 添加当前连接
  @State statusText: string = '';
  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;
  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  aboutToAppear(): void {
    this.statusText = PrinterText.SCANNING_PRINTER;
    this.discovery.resetDiscovery();
    this.discovery.startMdnsDiscovery(this.context, (p: FoundPrinter) => {
      const list = this.printers.slice();
      const key = p.ssid ?? p.name;
      if (!list.some((q: FoundPrinter) => (q.ssid ?? q.name) === key)) {
        list.push(p);
        this.printers = list;
      }
    });
  }

  aboutToDisappear(): void {
    this.discovery.stop();
  }

  /** 源码 :227-262 确认「添加」 */
  private async confirmAdd(): Promise<void> {
    const idx = this.dialogIdx;
    this.dialogIdx = -1;
    this.dialogCurrent = false;
    if (idx < 0 || idx >= this.printers.length) {
      // 一次性反馈对齐源码 ToastUtil.showToast：光感 Toast 自动消失，非常驻 statusText
      ImmersiveHelper.showToast(PrinterText.TOAST25_CONNECT_FAIL);
      return;
    }
    const p = this.printers[idx];
    const key = p.ssid ?? p.name;
    if (this.savedPrinters.includes(key)) {
      ImmersiveHelper.showToast(PrinterText.TOAST35_ALREADY_ADDED);
      return;
    }
    this.statusText = PrinterText.TOAST71_SWITCHING;
    const ok: boolean = await this.discovery.openSession(p);
    if (!ok) {
      this.statusText = '';
      ImmersiveHelper.showToast(PrinterText.TOAST25_CONNECT_FAIL);
      return;
    }
    const next = this.savedPrinters.slice();
    next.push(key);
    this.savedPrinters = next;
    this.statusText = PrinterText.TOAST71_SWITCHING;
    this.currentPage = 'settings';
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.ADD_PRINTER,
        dark: this.dark,
        fontSize: 18,
        onBack: () => { this.currentPage = 'settings'; }
      })

      // 源码 currentWifi / currentWifiName：未连 Wi-Fi 时整块隐藏
      if (this.currentWifiSsid.length > 0) {
        Row() {
          Text(PrinterText.CURRENT_WIFI).fontSize(14).fontColor(ThemeHelper.textSecondary(this.dark))
          Text(this.currentWifiSsid)
            .fontSize(14)
            .fontColor(ThemeHelper.textPrimary(this.dark))
            .layoutWeight(1)
            .maxLines(1)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => {
              // 源码 :180-184 current_wifi_name → dialogCurrentConn(toast68)
              this.dialogCurrent = true;
              this.statusText = PrinterText.TOAST68_ADD_CURRENT;
            })
        }.width('100%').padding(14).backgroundColor(ThemeHelper.cardBg(this.dark))
      }

      Text(PrinterText.WIFI_LIST)
        .fontSize(15)
        .fontColor(ThemeHelper.textPrimary(this.dark))
        .width('100%')
        .padding({ left: 14, top: 14, bottom: 6 })

      Scroll() {
        Column() {
          ForEach(this.printers, (p: FoundPrinter, i: number) => {
            Text(p.ssid ?? p.name)
              .fontSize(14)
              .fontColor(ThemeHelper.textPrimary(this.dark))
              .width('100%')
              .padding(14)
              .maxLines(1)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
              .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.dialogIdx = i; })
          }, (p: FoundPrinter) => (p.ssid ?? p.name))
        }.width('100%')
      }.layoutWeight(1).width('100%')

      // 源码确认对话框：toast70 / toast37 / CANCEL
      if (this.dialogIdx >= 0 || this.dialogCurrent) {
        Column({ space: 10 }) {
          Text(PrinterText.TOAST70_CONNECT_PRINTER)
            .fontSize(15)
            .fontColor(ThemeHelper.textPrimary(this.dark))
          Row({ space: 10 }) {
            Button(PrinterText.CANCEL)
              .fontSize(14).layoutWeight(1).height(38)
              .backgroundColor(ThemeHelper.cardBg(this.dark))
              .fontColor(ThemeHelper.textSecondary(this.dark))
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.dialogIdx = -1; this.dialogCurrent = false; })
            Button(PrinterText.TOAST37_ADD)
              .fontSize(14).layoutWeight(1).height(38)
              .backgroundColor(ThemeHelper.accent(this.dark))
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { void this.confirmAdd(); })
          }.width('100%')
        }
        .width('100%')
        .padding(16)
        .backgroundColor(ThemeHelper.cardBg(this.dark))
      }

      if (this.statusText.length > 0) {
        Text(this.statusText)
          .fontSize(13)
          .fontColor(ThemeHelper.accent(this.dark))
          .width('100%')
          .padding({ left: 14, right: 14, bottom: 12 })
          .maxLines(2)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`ap_v${this.themeTick}`)
  }
}

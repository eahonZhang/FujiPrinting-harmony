import { ThemeHelper } from '../utils/ThemeHelper';
import { FujiLogo } from '../components/BrandLogo';
import { FoundPrinter, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { NavBar } from '../components/NavBar';

const TAG: string = 'WifiPage';
const DOMAIN: number = 0x0000;

/**
 * Wi-Fi 配网页（对应原 App 的 WifiSettings / RouteSettings）。
 * 流程：手机连打印机热点 -> 把家里路由器 SSID/密码写入打印机 -> 打印机重启后连路由器。
 */
@Component
export struct WifiPage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;

  @State ssid: string = '';
  @State password: string = '';
  @State currentSsid: string = '';
  @State busy: boolean = false;
  @State statusText: string = '请先让手机连接打印机热点，再填写家里 Wi-Fi 信息';

  private discovery: PrinterDiscovery = new PrinterDiscovery();

  private printer(): FoundPrinter {
    return {
      name: this.selectedModel,
      address: this.printerAddress,
      port: this.printerPort,
      model: this.selectedModel,
      source: 'manual',
      connType: 'AP'
    };
  }

  async readCurrent(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = '正在读取打印机当前网络配置…';
    try {
      if (!(await this.discovery.openSession(this.printer()))) {
        this.statusText = '无法连接打印机，请确认已连接打印机热点';
        return;
      }
      const ssid = await this.discovery.getNetworkInfo();
      this.currentSsid = ssid;
      this.statusText = ssid.length > 0 ? `打印机当前 SSID：${ssid}` : '已连接打印机，未读到 SSID';
    } finally {
      this.busy = false;
    }
  }

  async configure(): Promise<void> {
    if (this.busy) {
      return;
    }
    if (this.ssid.length === 0) {
      this.statusText = '请填写路由器 Wi-Fi 名称';
      return;
    }
    this.busy = true;
    this.statusText = '正在下发配网信息，请勿断开…';
    try {
      if (!(await this.discovery.openSession(this.printer()))) {
        this.statusText = '无法连接打印机，请确认已连接打印机热点';
        return;
      }
      const ok = await this.discovery.configureNetwork(this.ssid, this.password);
      if (ok) {
        this.statusText = `配网信息已下发。打印机会尝试连接「${this.ssid}」，\n请把手机切回该 Wi-Fi 后重新搜索打印机。`;
      } else {
        this.statusText = '配网失败：打印机未确认，请重试或检查密码';
      }
    } finally {
      this.busy = false;
    }
  }

  build() {
    Column({ space: 0 }) {
      FujiLogo({ logoSize: 26 }).margin({ top: 16, bottom: 14 })

      NavBar({ title: 'Wi-Fi 配网', dark: this.dark, fontSize: 19, onBack: () => {
        this.discovery.close();
        this.currentPage = 'settings';
      } })
      .width('88%')
      .margin({ bottom: 14 })

      // 当前配置
      Column({ space: 6 }) {
        Row() {
          Text(this.currentSsid.length > 0 ? `打印机 SSID：${this.currentSsid}` : '未知打印机网络')
            .fontSize(13)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .layoutWeight(1)
          Text(this.busy ? '请稍候…' : '读取')
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
            .onClick(() => { this.readCurrent(); })
        }
        .width('100%')
      }
      .width('88%')
      .padding(12)
      .backgroundColor(ThemeHelper.subtleBg(this.dark))
      .borderRadius(10)
      .margin({ bottom: 18 })

      // 输入区
      Column({ space: 12 }) {
        Column({ space: 6 }) {
          Text('路由器 Wi-Fi 名称（SSID）')
            .fontSize(12)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
          TextInput({ placeholder: '例如 HOME-2.4G', text: this.ssid })
            .fontSize(15)
            .height(44)
            .backgroundColor(ThemeHelper.subtleBg(this.dark))
            .borderRadius(8)
            .onChange((v: string) => { this.ssid = v; })
        }
        .width('100%')

        Column({ space: 6 }) {
          Text('Wi-Fi 密码')
            .fontSize(12)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
          TextInput({ placeholder: '请输入密码', text: this.password })
            .type(InputType.Password)
            .fontSize(15)
            .height(44)
            .backgroundColor(ThemeHelper.subtleBg(this.dark))
            .borderRadius(8)
            .onChange((v: string) => { this.password = v; })
        }
        .width('100%')
      }
      .width('88%')

      Text('说明：打印机只支持 2.4G Wi-Fi；配网过程中手机会短暂与打印机保持直连。')
        .fontSize(11)
        .fontColor(ThemeHelper.textHint(this.dark))
        .lineHeight(17)
        .width('88%')
        .margin({ top: 10, bottom: 10 })

      // 状态
      Column() {
        Text(this.statusText)
          .fontSize(13)
          .fontColor(ThemeHelper.textHint(this.dark))
          .textAlign(TextAlign.Center)
          .lineHeight(20)
      }
      .width('88%')
      .layoutWeight(1)
      .justifyContent(FlexAlign.Center)

      Button(this.busy ? '处理中…' : '下发配网信息')
        .fontSize(16)
        .fontColor(Color.White)
        .backgroundColor(ThemeHelper.accent(this.dark))
        .width('88%')
        .height(46)
        .borderRadius(23)
        .enabled(!this.busy)
        .margin({ bottom: 26 })
        .onClick(() => { this.configure(); })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

import { ThemeHelper } from '../utils/ThemeHelper';
import { FujiLogo } from '../components/BrandLogo';
import { FoundPrinter, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { PrinterText } from '../utils/PrinterErrors';
import { NavBar } from '../components/NavBar';

/**
 * Wi-Fi 设置页：对应原 App 两个独立页面，用 mode 区分，避免两个入口进同一张页面分不清。
 * - mode='ap'     → WifiSettingsActivity（打印机 Wi-Fi 设置，源码 Configure_AP_NetWork_Setting_Request(0)，
 *                   把打印机切回自身热点/关闭路由模式），标题取 wifi_settings。
 * - mode='router' → RouteSettingsActivity（路由器设置，源码 Configure_Infra_NetWork_Setting_Request(1,...)
 *                   开路由模式下发家里路由器，Configure_AP(0) 关路由模式），标题取 router_settings。
 * 进入页面即自动读取打印机当前网络，无需手动点「读取」。
 */
@Component
export struct WifiPage {
  /** 页面模式：ap=打印机热点设置，router=路由器模式设置 */
  @Prop mode: string = 'ap';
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
  @State routeEnabled: boolean = false;
  @State statusText: string = '';

  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  private isRouter(): boolean {
    return this.mode === 'router';
  }

  private title(): string {
    return this.isRouter() ? PrinterText.ROUTER_SETTINGS : PrinterText.WIFI_SETTINGS;
  }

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

  aboutToAppear(): void {
    this.statusText = this.isRouter()
      ? '请先让手机连接打印机热点，再开启路由器模式并填写家里 Wi-Fi 信息'
      : '请先让手机连接打印机热点，再设置打印机 Wi-Fi 热点';
    // 进入即自动读取当前网络配置，不再显示「未知打印机网络」等用户手动点读取
    this.readCurrent();
  }

  async readCurrent(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = '正在读取打印机当前网络配置…';
    try {
      if (!(await this.discovery.openSession(this.printer()))) {
        this.statusText = PrinterText.TOAST_PRINTER_NOT_CONNECTED;
        this.currentSsid = '';
        return;
      }
      const ssid = await this.discovery.getNetworkInfo();
      this.currentSsid = ssid;
      if (this.isRouter()) {
        // 路由器模式：已读到家里路由器 SSID 说明路由模式已开
        this.routeEnabled = ssid.length > 0;
        this.statusText = ssid.length > 0 ? `打印机当前已连接路由器：${ssid}` : '打印机当前处于热点模式（未开启路由器模式）';
      } else {
        this.statusText = ssid.length > 0 ? `打印机当前网络 SSID：${ssid}` : '已连接打印机，热点使用默认配置';
      }
    } finally {
      this.busy = false;
    }
  }

  /**
   * 下发配置：
   * - ap    模式：Configure_AP(0)，把打印机切回自身热点（源码 WifiSettingsActivity 确认）。
   * - router模式：开=Configure_Infra(1, ssid, pwd)；关=Configure_AP(0)（源码 RouteSettingsActivity）。
   */
  async configure(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    try {
      if (!(await this.discovery.openSession(this.printer()))) {
        this.statusText = PrinterText.TOAST_PRINTER_NOT_CONNECTED;
        return;
      }
      if (!this.isRouter()) {
        // 打印机 Wi-Fi 热点设置：切回 AP 模式
        this.statusText = '正在恢复打印机热点设置…';
        const ok = await this.discovery.configureApMode();
        this.statusText = ok ? '打印机热点设置已下发，打印机会重启并恢复自身热点。' : PrinterText.CONNECT;
        return;
      }
      // 路由器模式：开/关
      if (!this.routeEnabled) {
        if (this.ssid.length === 0) {
          this.statusText = '请填写路由器 Wi-Fi 名称';
          return;
        }
        this.statusText = '正在下发路由器模式配置，请勿断开…';
        const ok = await this.discovery.enableRouterMode(this.ssid, this.password);
        this.statusText = ok ? PrinterText.ROUTER_SETTING_COMPLETED : PrinterText.TOAST_ROUTE_SWITCH_FAIL;
        if (ok) {
          this.currentSsid = this.ssid;
        }
      } else {
        this.statusText = '正在关闭路由器模式…';
        const ok = await this.discovery.disableRouterMode();
        this.statusText = ok ? '路由器模式已关闭，打印机会恢复自身热点。' : PrinterText.TOAST_ROUTE_OFF_FAIL;
        if (ok) {
          this.routeEnabled = false;
          this.currentSsid = '';
        }
      }
    } finally {
      this.busy = false;
    }
  }

  build() {
    Column({ space: 0 }) {
      FujiLogo({ logoSize: 26 }).margin({ top: 16, bottom: 14 })

      NavBar({ title: this.title(), dark: this.dark, fontSize: 19, onBack: () => {
        // 共享单例会话不随页面返回断开
        this.currentPage = 'settings';
      } })
      .width('88%')
      .margin({ bottom: 14 })

      // 当前配置（进入即自动读取）
      Column({ space: 6 }) {
        Row() {
          Text(this.currentSsid.length > 0 ? `打印机当前网络：${this.currentSsid}` : '正在读取打印机网络…')
            .fontSize(13)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .layoutWeight(1)
          Text(this.busy ? '请稍候…' : '重新读取')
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

      // 路由器模式：开/关切换；热点设置：说明文字
      if (this.isRouter()) {
        Row() {
          Text('路由器模式')
            .fontSize(16)
            .fontWeight(FontWeight.Medium)
            .fontColor(ThemeHelper.textPrimary(this.dark))
            .layoutWeight(1)
          Toggle({ type: ToggleType.Switch, isOn: this.routeEnabled })
            .selectedColor(ThemeHelper.accent(this.dark))
            .onChange((isOn: boolean) => { this.routeEnabled = isOn; })
        }
        .width('88%')
        .padding({ top: 6, bottom: 6 })
      }

      // 输入区（开启路由器模式时填写家里路由器信息；热点设置隐藏）
      if (!this.isRouter() || this.routeEnabled) {
        Column({ space: 12 }) {
          Column({ space: 6 }) {
            Text(this.isRouter() ? '路由器 Wi-Fi 名称（SSID）' : '打印机热点名称（SSID，可选）')
              .fontSize(12)
              .fontColor(ThemeHelper.textHint(this.dark))
              .width('100%')
            TextInput({ placeholder: this.isRouter() ? '例如 HOME-2.4G' : '留空则使用默认热点名', text: this.ssid })
              .fontSize(15)
              .height(44)
              .backgroundColor(ThemeHelper.subtleBg(this.dark))
              .borderRadius(8)
              .onChange((v: string) => { this.ssid = v; })
          }
          .width('100%')

          Column({ space: 6 }) {
            Text(this.isRouter() ? 'Wi-Fi 密码' : '热点密码（可选）')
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
      }

      Text(this.isRouter()
        ? '说明：打印机只支持 2.4G Wi-Fi；开启路由模式后打印机会连接家里路由器，请把手机切回该 Wi-Fi 后重新搜索打印机。'
        : '说明：此热点不可用于上网，打印过程中请保持手机连接。点击下发会把打印机恢复为自身热点模式。')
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

      Button(this.busy ? '处理中…' : (this.isRouter() ? (this.routeEnabled ? '开启路由模式' : '关闭路由模式') : '下发热点设置'))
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
    .key(`wifi_${this.mode}_v${this.themeTick}`)
  }
}

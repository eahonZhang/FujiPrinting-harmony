import { ThemeHelper } from '../utils/ThemeHelper';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { FujiLogo } from '../components/BrandLogo';
import { FoundPrinter, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { PrinterText } from '../utils/PrinterErrors';
import { DebugLog } from '../utils/DebugLog';
import { SettingsStore } from '../utils/SettingsStore';
import { NavBar } from '../components/NavBar';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * Wi-Fi 设置页（严格对齐安卓源码两条独立链路，用 mode 区分）：
 *
 * mode='router' → RouteSettingsActivity（一代，printerType==1，MainActivity:1152-1160）
 *   - 开关 open_router_mode「开启路由器（Infra Mode）模式」控制输入区显隐（:60-68）
 *   - save 按钮固定文案 config_network「配网」（activity_route_settings.xml:27）
 *   - onClick(:96-113)：开关关 → closeInfraMode → setWifiMode(job,0) → Configure_AP(0)；
 *                       开关开 → openInfraMode(ssid,pwd) → setWifiMode(job,1) → Configure_Infra(1,...)
 *   - 未连接 toast47；关失败 toast45；开失败 toast46；
 *     开成功弹 settingFinishedDialog 显示 router_setting_completed + understand_the_message；
 *     关成功 toast58「设置完成!」
 *
 * mode='ap' → WifiSettingsActivity（一代，MainActivity:1210-1220）
 *   - SSID 预填 ssidCache（:73）；密码仅接受 0/5/13 位（:157-160）
 *   - 按钮 wifi_setting「Wi-Fi设置」→ modifyPrinterSecurityInfo → setSecurityInfo(job)
 *     → HitiPPR_SetWifiSetting → Configure_NetWork_Setting_Request(mode=0, 带 SSID/密码)
 *   - 未连接 toast6；命令失败 toast50；进行中 toast51；
 *     成功 setSecurityInfoDone → toast53「SSID 修改为：」+ 新 SSID + toast54「请继续修改NFC设置」
 *
 * 关键勘误（v0.0.29）：此前用 getNetworkInfo() 读到的 SSID 非空去推断 routeEnabled，
 * 但该响应是「打印机自身热点配置」(Get_NetWork_Info_Request)，AP/Infra 模式都会返回，
 * 导致开关一进页面被置为「开」、填完家里 Wi-Fi 点「配网」实际走关分支下发
 * Configure_AP(0)（真机日志 07:47:18 的 00 09 80 00 07 02 01 08 01 01 00 FF），
 * 家里 Wi-Fi 从未下发，成功后又把开关置 false —— 开关「直接关闭」、热点不消失。
 *
 * 边界：源码 printerType==21（小俏印 2Pro）走 RouteSettings2Activity / WifiSettings2Activity，
 * 用 AvocadoManager 蓝牙 BLE 配网与 setApPwd（WLAN HTTP），鸿蒙侧无该库，未复刻；
 * 本页按真机日志实证的 hiti TCP 协议栈（192.168.5.1:54321 + 00 09 80 报文）对齐一代链路。
 * 二代 NFC 写标签区（WifiSettingsActivity:171-196）同样未复刻。
 */
@Component
export struct WifiPage {
  /** 页面模式：ap=打印机 Wi-Fi 设置，router=路由器设置 */
  @Prop mode: string = 'ap';
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;

  @State ssid: string = '';
  @State password: string = '';
  @State busy: boolean = false;
  /** 开关状态：源码 SwitchButton 默认未选中；此处持久化避免重进丢失（用户明确要求设置不丢） */
  @StorageLink('routeEnabled') routeEnabled: boolean = false;
  @State statusText: string = '';

  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  private isRouter(): boolean {
    return this.mode === 'router';
  }

  private title(): string {
    return this.isRouter() ? PrinterText.ROUTER_SETTINGS : PrinterText.WIFI_SETTINGS;
  }

  private buttonText(): string {
    return this.isRouter() ? PrinterText.CONFIG_NETWORK : PrinterText.WIFI_SETTING;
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
    // 两个模式的 SSID 来源严格对齐源码、互不串味：
    // - router 模式（RouteSettingsActivity.getHistoryRouterInfo:74-78）：从本地 route_info
    //   回填用户上次填的家用路由器 SSID/密码。
    // - ap 模式（WifiSettingsActivity.java:61/98）：ssidCache 来自 MainActivity.mSSID，
    //   即 FF00 Get_NetWork_Info 读回的「打印机自身热点名」，密码不预填（源码密码框为空）。
    //   绝不能读 routerSsid（那是家用 WiFi 历史），否则打印机 WiFi 设置页会错误显示家用 WiFi 名。
    if (this.isRouter()) {
      this.ssid = (AppStorage.get('routerSsid') as string) ?? '';
      this.password = (AppStorage.get('routerPwd') as string) ?? '';
    } else {
      this.ssid = (AppStorage.get('printerStoredSsid') as string) ?? '';
      this.password = '';
    }
    this.statusText = '';
    DebugLog.log('WifiPage', `aboutToAppear mode=${this.mode} ssid="${this.ssid}" pwdLen=${this.password.length} routeEnabled=${this.routeEnabled}`);
    // ap 模式：若连接时未读到热点名，兜底用 getNetworkInfo() 现读（readCurrent 内已有非空守卫）。
    // router 模式源码不发读取命令，也绝不用于推断 routeEnabled。
    this.readCurrent();
  }

  /**
   * Get_NetWork_Info_Request（HitiPPR_PrinterCommand.java:925-926）读取打印机自身热点 SSID，
   * 对应 MainActivity.mSSID（:606 printerMessage.message / :816 getWifiName()）经 intent extra
   * ssidKey 传入 WifiSettingsActivity，用于 wifiSettingPrinterSsid.setText(ssidCache)（:73）。
   * router 模式（RouteSettingsActivity）源码 onCreate 只读 route_info 与 intent SSID/PWD，
   * 不调用本命令，故直接跳过。
   */
  async readCurrent(): Promise<void> {
    if (this.busy || this.isRouter()) {
      return;
    }
    this.busy = true;
    try {
      if (!(await this.discovery.openSession(this.printer()))) {
        return;
      }
      const ssid = await this.discovery.getNetworkInfo();
      DebugLog.log('WifiPage', `readCurrent printerHotspotSsid="${ssid}"`);
      if (this.ssid.length === 0 && ssid.length > 0) {
        this.ssid = ssid;
      }
    } finally {
      this.busy = false;
    }
  }

  /** 保存历史路由器信息（源码 RouteSettingsActivity.saveRouterInfo:79-84） */
  private saveRouterInfo(): void {
    DebugLog.log('WifiPage', `saveRouterInfo ssid="${this.ssid}" pwdLen=${this.password.length}`);
    AppStorage.setOrCreate('routerSsid', this.ssid);
    AppStorage.setOrCreate('routerPwd', this.password);
    void SettingsStore.persist();
  }

  /**
   * 点「配网」/「Wi-Fi设置」按钮统一下发（源码两个 Activity 的 save / confirm 按钮）。
   * Toggle 只控制输入区显隐，不在此处下发；源码亦如此（onCheckedChanged:60-68）。
   */
  async configure(): Promise<void> {
    DebugLog.log('WifiPage', `CONFIGURE TAP mode=${this.mode} routeEnabled=${this.routeEnabled} ssid="${this.ssid}" pwdLen=${this.password.length}`);
    if (this.busy) {
      DebugLog.log('WifiPage', 'CONFIGURE skip (busy)');
      return;
    }
    this.busy = true;
    try {
      if (!(await this.discovery.openSession(this.printer()))) {
        // 源码：RouteSettingsActivity 用 toast47，WifiSettingsActivity 用 toast6
        this.statusText = this.isRouter()
          ? PrinterText.TOAST_PRINTER_NOT_CONNECTED : PrinterText.TOAST6_CONNECT_FIRST;
        return;
      }

      if (!this.isRouter()) {
        // ===== 打印机 Wi-Fi 设置（WifiSettingsActivity）=====
        // 密码仅接受 0/5/13 位（:157-160），否则 this_password_accepts_only_5_or_13_characters
        const len: number = this.password.length;
        if (len !== 0 && len !== 5 && len !== 13) {
          this.statusText = PrinterText.PWD_ONLY_5_OR_13;
          return;
        }
        this.statusText = PrinterText.TOAST51_MODIFYING;
        const ok = await this.discovery.modifyPrinterSecurityInfo(this.ssid, this.password);
        // 成功 setSecurityInfoDone(:386-403)：toast53 + 新 SSID + toast54
        this.statusText = ok
          ? `${PrinterText.TOAST53_SSID_PREFIX}${this.ssid}${PrinterText.TOAST54_NFC_NEXT}`
          : PrinterText.TOAST50_SECURITY_FAIL;
        DebugLog.log('WifiPage', `modifyPrinterSecurityInfo result ok=${ok} ssid="${this.ssid}"`);
        return;
      }

      // ===== 路由器设置（RouteSettingsActivity.onClick:96-113）=====
      if (!this.routeEnabled) {
        // 开关关 → closeInfraMode → setWifiMode(job,0) → Configure_AP(0)
        const ok = await this.discovery.disableRouterMode();
        // 失败 toast45「关闭路由模式失败」(保留常驻待用户处理)；成功 toast58「设置完成!」走光感 Toast 自动消失
        if (ok) {
          this.statusText = '';
          ImmersiveHelper.showToast(PrinterText.TOAST58_DONE);
        } else {
          this.statusText = PrinterText.TOAST_ROUTE_OFF_FAIL;
        }
        DebugLog.log('WifiPage', `disableRouterMode result ok=${ok}`);
        return;
      }
      // 开关开 → openInfraMode(ssid,pwd) → setWifiMode(job,1) → Configure_Infra(1,...)
      if (this.ssid.length === 0) {
        this.statusText = PrinterText.PLEASE_ENTER;
        return;
      }
      // 对齐安卓 RouteSettingsActivity.onClick:105-113：openInfraMode 返回 true（命令成功启动）
      // 即 saveRouterInfo，不等异步应答。保存时机前移，避免切网成功后因断链误判失败而漏存，
      // 导致下次进入本页 SSID/密码不回填。
      this.saveRouterInfo();
      const ok = await this.discovery.enableRouterMode(this.ssid, this.password);
      // 失败 toast46「切换路由模式失败」；成功 settingFinishedDialog → router_setting_completed
      this.statusText = ok ? PrinterText.ROUTER_SETTING_COMPLETED : PrinterText.TOAST_ROUTE_SWITCH_FAIL;
      DebugLog.log('WifiPage', `enableRouterMode result ok=${ok} ssid="${this.ssid}" pwdLen=${this.password.length}`);
    } finally {
      this.busy = false;
    }
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      FujiLogo({ logoSize: 26 }).margin({ top: 16, bottom: 14 })

      NavBar({ title: this.title(), dark: this.dark, fontSize: 19, onBack: () => {
        // 共享单例会话不随页面返回断开
        this.currentPage = 'settings';
      } })
      .width('88%')
      .margin({ bottom: 14 })

      // 源码两个布局均无「当前网络名 / 重新读取」区块，故不臆造该 UI；
      // Get_NetWork_Info_Request 仅用于 ap 模式预填 ssidCache（见 readCurrent）。

      // 路由器模式开关（源码 open_router_mode，仅控制输入区显隐）
      if (this.isRouter()) {
        Row() {
          Text(PrinterText.OPEN_ROUTER_MODE)
            .fontSize(14)
            .fontWeight(FontWeight.Medium)
            .fontColor(ThemeHelper.textPrimary(this.dark))
            .layoutWeight(1)
            .maxLines(2)
          Toggle({ type: ToggleType.Switch, isOn: this.routeEnabled })
            .selectedColor(ThemeHelper.accent(this.dark))
            .onChange((isOn: boolean) => {
              this.routeEnabled = isOn;
              DebugLog.log('WifiPage', `routeEnabled toggle -> ${isOn}`);
            })
        }
        .width('88%')
        .padding({ top: 6, bottom: 6 })
      }

      // 输入区：router 模式仅开关打开时显示（源码 inputBoxLayout setVisibility 0/8）；
      // ap 模式常显（源码 wifi_settings_edit_wifi 常显）
      if (!this.isRouter() || this.routeEnabled) {
        Column({ space: 12 }) {
          Column({ space: 6 }) {
            Text(this.isRouter() ? 'Wi-Fi SSID' : PrinterText.PRINTER_WIFI_SSID)
              .fontSize(12)
              .fontColor(ThemeHelper.textHint(this.dark))
              .width('100%')
            TextInput({ placeholder: PrinterText.PLEASE_ENTER, text: this.ssid })
              .fontSize(15)
              .height(44)
              .backgroundColor(ThemeHelper.subtleBg(this.dark))
              .borderRadius(8)
              .onChange((v: string) => { this.ssid = v; })
          }
          .width('100%')

          Column({ space: 6 }) {
            Text(this.isRouter() ? PrinterText.PASSWORD_WIFI : PrinterText.PASSWORD)
              .fontSize(12)
              .fontColor(ThemeHelper.textHint(this.dark))
              .width('100%')
            TextInput({ placeholder: PrinterText.PLEASE_INPUT_PASSWORD, text: this.password })
              .type(InputType.Password)
              .fontSize(15)
              .height(44)
              .backgroundColor(ThemeHelper.subtleBg(this.dark))
              .borderRadius(8)
              .onChange((v: string) => { this.password = v; })
            if (!this.isRouter()) {
              // 源码 wifi_setting_printer_pwd_tip：this_password_accepts_only_5_or_13_characters
              Text(PrinterText.PWD_ONLY_5_OR_13)
                .fontSize(11)
                .fontColor(ThemeHelper.textHint(this.dark))
                .width('100%')
            }
          }
          .width('100%')
        }
        .width('88%')
      }

      // 状态（成功/失败/进行中，全部取自源码 strings.xml）
      Column() {
        Text(this.statusText)
          .fontSize(13)
          .fontColor(ThemeHelper.textHint(this.dark))
          .textAlign(TextAlign.Center)
          .lineHeight(20)
          .width('100%')
      }
      .width('88%')
      .layoutWeight(1)
      .justifyContent(FlexAlign.Center)

      Button(this.buttonText())
        .fontSize(16)
        .fontColor(Color.White)
        .backgroundColor(ThemeHelper.accent(this.dark))
        .width('88%')
        .height(46)
        .borderRadius(23)
        .enabled(!this.busy)
        .margin({ bottom: 26 })
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => { this.configure(); })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`wifi_${this.mode}_v${this.themeTick}`)
  }
}

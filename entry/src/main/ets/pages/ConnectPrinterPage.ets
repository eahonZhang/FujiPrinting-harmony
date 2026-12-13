import { ThemeHelper } from '../utils/ThemeHelper';
import { common, Permissions } from '@kit.AbilityKit';
import { FujiLogo } from '../components/BrandLogo';
import { NearbyPermissionDialog } from '../dialogs/NearbyPermissionDialog';
import { CurrentNetworkMode, FoundPrinter, PrinterDiscovery, StoredNetworkCredential } from '../utils/PrinterDiscovery';
import { PermissionHelper } from '../utils/PermissionHelper';
import { DebugLog } from '../utils/DebugLog';
import { PrinterText } from '../utils/PrinterErrors';
import { NavBar } from '../components/NavBar';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 连接打印机页：演示完整的权限申请 -> 发现附近设备 -> 选择连接流程。
 */
@Component
export struct ConnectPrinterPage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('isConnected') isConnected: boolean = false;
  @StorageLink('currentPage') currentPage: string = 'model';
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  @StorageLink('permGranted') @Watch('onPermResult') permGranted: boolean = false;
  @StorageLink('pendingMode') pendingMode: string = '';
  @StorageLink('composeMode') composeMode: string = 'puzzle';

  @State printers: Array<FoundPrinter> = [];
  @State scanning: boolean = false;
  @State connectingAddress: string = '';
  @State hint: string = PrinterText.PLEASE_CONNECT_NETWORK;

  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;
  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  private permissionDialog: CustomDialogController = new CustomDialogController({
    builder: NearbyPermissionDialog({ context: this.context }),
    // 透明 dialog 容器背景：系统默认白色圆角面板会与自定义白卡片叠加产生边缘色差（双层背景）
    backgroundColor: Color.Transparent,
    backgroundBlurStyle: BlurStyle.NONE,
    cornerRadius: 0
  });

  aboutToAppear(): void {
    // v0.0.41：进入连接页即主动扫描，不再要求用户手动点"搜索附近设备"。
    // startFlow 内已判断权限：已授权直接开扫，未授权才弹权限说明（对齐安卓）。
    this.startFlow();
  }

  aboutToDisappear(): void {
    this.discovery.stop();
  }

  /** 连接成功后：若之前是从某个打印模式进来的，直接回到该模式 */
  private afterConnected(): void {
    const mode = this.pendingMode;
    this.pendingMode = '';
    if (mode === '一般打印') {
      // 与 Index.gotoMode 一致：源码 general_printing → LocalAlbumActivity → PhotoPreviewActivity
      AppStorage.setOrCreate('pickerMax', 9);
      AppStorage.setOrCreate('pickerReturnPage', 'photoPreview');
      AppStorage.setOrCreate('pickerBackPage', 'home');   // 一般打印从主页进，选图页返回主页
      AppStorage.setOrCreate('pickerTitle', PrinterText.SELECT_PHOTOS);
      this.currentPage = 'album';
    } else if (mode === '拼图打印') {
      // 与 Index.gotoMode 一致：源码走 PuzzleSelectActivity（拼图模式选择）
      this.composeMode = 'puzzle';
      this.currentPage = 'puzzleSelect';
    } else if (mode === '证件照打印') {
      this.composeMode = 'idphoto';
      this.currentPage = 'compose';
    } else if (mode === '模板打印') {
      // 与 Index.gotoMode 一致：源码 MainActivity:1168 → LocalAlbumActivity(classType=TemplatePrint)
      // → PhotoPreviewActivity → StencilPrintingActivity；不再进入自造的模板网格页
      this.composeMode = 'template';
      AppStorage.setOrCreate('pickerMax', 9);
      AppStorage.setOrCreate('pickerReturnPage', 'templatePreview');
      AppStorage.setOrCreate('pickerBackPage', 'home');   // 模板打印从主页进，选图页返回主页
      AppStorage.setOrCreate('pickerTitle', PrinterText.SELECT_PHOTOS);
      this.currentPage = 'album';
    } else {
      this.currentPage = 'home';
    }
    // 源码 MainActivity 连接成功后 getPrinterInfo2() 读取设备信息并缓存 serialNumber；
    // 这里等价地缓存到 AppStorage（printerSerial / firmwareVersion），供设置页与打印页直接显示，
    // 各页面不再各自重复发 Get_Printer_Info_Request。
    void this.discovery.getPrinterInfo();
    // 对齐安卓连接后 getPrinterSetting()→getSettingInfo() 的「读回打印机设置」链路：
    // 从打印机读取当前自动关机秒数，写回 autoOffSec（Index 的 @Watch 会自动持久化）。
    // 这样新设备首次连接后，设置页显示的是打印机真实设置，而非本地默认值。
    // 读取失败（-1）时保留本地值，不影响主链路；不阻塞页面跳转。
    void this.discovery.getAutoPowerOffSeconds().then((sec: number) => {
      if (sec >= 0) {
        AppStorage.setOrCreate('autoOffSec', sec);
      }
    });
    // 连接成功后从打印机读回「当前网络配置」，回显路由器模式开关（对齐安卓 getPrinterSetting 链路）。
    // 首选协议读回 Get_NetWork_Current_Config：mode=1(Infra路由)→开关开、mode=0(AP直连)→开关关。
    // 这是权威来源，直接问打印机，不受「家用网关恰为 192.168.5.1」的网段误判影响。
    // 协议读回失败时才回退到网段旁证（手机在 192.168.5.x 热点网段=直连→关，否则=路由→开）；
    // 两段都失败则不动开关、保留本地值。均不阻塞页面跳转、不影响配网主链路。
    void this.discovery.getCurrentNetworkMode().then((res: CurrentNetworkMode) => {
      const onHotspot: boolean = this.discovery.isOnPrinterHotspot();
      const routeOn: boolean = res.mode >= 0 ? (res.mode === 1) : !onHotspot;
      // FF02 读回的 ssid 是打印机「当前连接的家用 WiFi」，回填到路由器设置页输入框（routerSsid）。
      // 安全前提（bdc14e6 已落实）：打印机 WiFi 设置页(ap)已改读独立的 printerStoredSsid，
      //   不再读 routerSsid，故回填这里不会再让 ap 页串味显示家用 WiFi 名。
      // 守卫：仅在 Infra 模式(mode===1)、ssid 非空、且本地 routerSsid 尚未保存时才回填。
      //   - Infra 限定：AP 模式下该 ssid 是打印机自身热点名，不能写进家用 WiFi 历史；
      //   - 本地空值守卫：不覆盖用户配网时 saveRouterInfo 保存的 SSID/密码配对，
      //     固件不返回家用 WiFi 密码，无条件覆盖会造成「新 SSID + 旧密码」错配。
      const savedRouterSsid: string = (AppStorage.get('routerSsid') as string) ?? '';
      if (res.mode === 1 && res.ssid.length > 0 && savedRouterSsid.length === 0) {
        AppStorage.setOrCreate('routerSsid', res.ssid);
        DebugLog.log('ConnectPrinter', `回填 routerSsid="${res.ssid}" (本地为空,Infra)`);
      }
      AppStorage.setOrCreate('routeEnabled', routeOn);
      DebugLog.log('ConnectPrinter', `afterConnected 回填 routeEnabled=${routeOn} mode=${res.mode} ssid="${res.ssid}" onHotspot=${onHotspot}`);
      // 对齐安卓 getSettingInfo：再从打印机读回其存储的网络凭据（FF 00 五步状态机）。
      // 事务锁保证与上面的 FF 02 串行、不与状态轮询/打印交错。
      // 源码中该凭据(mSSID/mPWD)用于「关闭路由写回打印机」与首次配网；家用 WiFi 输入框
      // 本就从本地 route_info 读，故这里**不覆盖** routerSsid/routerPwd，仅写入独立内存键
      // 供诊断/新设备参考。密码不明文落盘（不加入 SettingsStore 持久化偏好）。
      // ⚠️ 五步状态机偏移首次真机验证：日志 STORED_CRED raw=... 供核对。
      void this.discovery.getStoredNetworkCredential().then((cred: StoredNetworkCredential) => {
        if (cred.ok) {
          AppStorage.setOrCreate('printerStoredSsid', cred.ssid);
          AppStorage.setOrCreate('printerStoredPwd', cred.password);
          DebugLog.log('ConnectPrinter', `读回打印机存储凭据 ssid="${cred.ssid}" pwdLen=${cred.password.length} alg=${cred.securityAlgorithm} routeOn=${routeOn}`);
        }
      });
    });
  }

  onPermResult(): void {
    if (this.permGranted) {
      this.startScan();
    } else {
      this.hint = PrinterText.BLE_SCAN_NO_DEVICE;
    }
  }

  startFlow(): void {
    // 已授权则直接扫描，否则先弹权限说明（对应安卓版弹窗）
    const alreadyGranted: boolean =
      PermissionHelper.checkPermission(this.context, 'ohos.permission.APPROXIMATELY_LOCATION' as Permissions);
    if (alreadyGranted) {
      this.startScan();
    } else {
      AppStorage.setOrCreate('permGranted', false);
      this.permissionDialog.open();
    }
  }

  startScan(): void {
    DebugLog.log('ConnectPrinter', 'startScan BEGIN (mDNS + smart direct probe)');
    // v0.0.41：不再 resetDiscovery()。mDNS 服务在页面存活期间持续搜索，startMdnsDiscovery
    // 内部对已运行的服务只重放缓存并换绑回调。若这里 reset，会把家用 WiFi 下慢达 6~9s 的
    // 解析结果从零计时——真机日志证实这是"刷新几次才出来"的直接原因。
    this.scanning = true;
    this.hint = PrinterText.SCANNING_PRINTER;
    // 不清空 printers：重进页面/手动刷新时保留已发现设备，避免"再搜索就消失"。

    // 方式一：mDNS 发现（持续监听 + 缓存重放）
    this.discovery.startMdnsDiscovery(this.context, (printer: FoundPrinter) => {
      this.appendPrinter(printer);
    });

    // v0.0.42 智能直连探测时机：
    // 连着打印机热点（本机 192.168.5.x）时 mDNS 组播常被隔离（安卓需 MulticastLock 才收得到），
    //   故开头立即做协议级探测，秒出直连设备，不等扫描窗口；
    // 家用 WiFi 下网关不是打印机，盲探只会徒劳报 Operation in progress，
    //   故家用网下完全不盲探，只靠 mDNS（源码 DiscoverPrinter 亦只做 mDNS）。
    // 该判断带保守降级，两侧都不出错：
    //   读不到 IP → false → 走家用路径（只 mDNS），最坏等满扫描窗口但不漏设备；
    //   家用路由器若恰用 192.168.5.x（误判为热点）→ 开头多一次协议握手探测，
    //   但非打印机通不过认证+状态查询，不会误加幽灵设备。
    const onHotspot: boolean = this.discovery.isOnPrinterHotspot();
    DebugLog.log('ConnectPrinter', `startScan onHotspot=${onHotspot}`);
    if (onHotspot) {
      this.probeDirectNow();
    }

    // 扫描窗口 3500ms → 6000ms → 8000ms：对齐安卓 DeviceScan.TIME_OUT=5000 并留余量。
    // 真机日志：路由模式 mDNS 首次解析实测 5.7s（直连热点仅 0.27s），6000ms 窗口只余 0.3s，
    // 稍慢就 >6s 触发"未发现打印机"误报；且注释早已记"家用 WiFi 常需 6~9s"。
    // 放宽到 8000ms 覆盖该延迟，代价是真正无设备时多等 2s 才提示。
    setTimeout(() => {
      this.scanning = false;
      if (this.printers.length === 0 && this.discovery.isOnPrinterHotspot()) {
        // 窗口末兜底：仅在【打印机热点模式】下再探一次网关（覆盖打印机开机慢、开头探测时未就绪）。
        // 家用 WiFi 下不再盲探 192.168.5.1：
        //  - 源码 DiscoverPrinter 只做 mDNS，本就没有"家用网盲探网关"这步（见 PROJECT_CONVENTIONS）；
        //  - 该地址在家用网下是别家网关/不可达，协议认证必失败，真机会报 2301115
        //    "Operation in progress" 并空等 1.5s，属误导性日志与无谓开销；
        //  - mDNS 全失效的情况由下次扫描/重进页面覆盖，盲探并不能真正兜底。
        // 探测用局部独立 socket（probePrinterByProtocol 明确不碰共享会话），并发安全；
        // appendPrinter 按 address 去重，两次都成功也不会产生重复设备。
        this.probeDirectNow();
      }
      this.hint = this.printers.length > 0 ? PrinterText.TOAST38_SCANNING : PrinterText.NO_PRINTER_FOUND;
      DebugLog.log('ConnectPrinter', `startScan END found=${this.printers.length} onHotspot=${onHotspot} hint=${this.hint}`);
    }, 8000);
  }

  /** 发起一次直连协议探测并把结果并入列表；探测完成（可能晚于 6s 窗口）再刷新提示。 */
  private probeDirectNow(): void {
    this.discovery.probeDirectPrinter((printer: FoundPrinter) => {
      this.appendPrinter(printer);
    }).then((ok: boolean) => {
      if (ok) {
        this.hint = PrinterText.TOAST38_SCANNING;
      }
      DebugLog.log('ConnectPrinter', `direct probe done ok=${ok} found=${this.printers.length}`);
    });
  }

  appendPrinter(printer: FoundPrinter): void {
    if (!this.printers.some((p: FoundPrinter) => p.address === printer.address)) {
      this.printers.push(printer);
      this.hint = PrinterText.TOAST38_SCANNING;
      DebugLog.log('ConnectPrinter', `FOUND ${printer.name} ${printer.address}:${printer.port} source=${printer.source}`);
    }
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      FujiLogo({ logoSize: 28 }).margin({ top: 18, bottom: 20 })

      NavBar({
        title: '连接打印机',
        dark: this.dark,
        fontSize: 19,
        rightText: PrinterText.CANCEL,
        onBack: () => { this.currentPage = 'home'; },
        onRight: () => { this.currentPage = 'home'; }
      })
      .width('100%')
      .margin({ bottom: 18 })

      Text(this.hint)
        .fontSize(14)
        .fontColor(ThemeHelper.textHint(this.dark))
        .margin({ bottom: 16 })

      if (this.printers.length > 0) {
        List({ space: 10 }) {
          ForEach(this.printers, (printer: FoundPrinter) => {
            ListItem() {
              Row({ space: 12 }) {
                Stack() {
                  Circle({ width: 40, height: 40 }).fill('#F4F4F4')
                  Text('🖨').fontSize(20)
                }
                Column({ space: 4 }) {
                  Text(printer.name)
                    .fontSize(15)
                    .fontColor(ThemeHelper.textPrimary(this.dark))
                  Text(`${printer.address}  ·  ${printer.source}`)
                    .fontSize(12)
                    .fontColor(ThemeHelper.textHint(this.dark))
                }
                .alignItems(HorizontalAlign.Start)
                .layoutWeight(1)
                Text(this.connectingAddress === printer.address ? '连接中…' : '连接')
                  .fontSize(14)
                  .fontColor(Color.White)
                  .backgroundColor(this.connectingAddress === printer.address ? ThemeHelper.divider(this.dark) : ThemeHelper.accent(this.dark))
                  .padding({ left: 14, right: 14, top: 6, bottom: 6 })
                  .borderRadius(14)
                  .clickEffect(LightStyle.clickEffect())
                  .onClick(async () => {
                    if (this.connectingAddress.length > 0) {
                      return;
                    }
                    this.connectingAddress = printer.address;
                    DebugLog.log('ConnectPrinter', `connect CLICK ${printer.name} ${printer.address}:${printer.port} source=${printer.source}`);
                    // 必须先真实建连+认证成功，才认定为已连接。原实现直接置 true 导致
                    // "连不上却显示已连接"的假状态。
                    const ok: boolean = await this.discovery.openSession(printer);
                    this.connectingAddress = '';
                    if (ok) {
                      this.isConnected = true;
                      this.printerAddress = printer.address;
                      this.printerPort = printer.port;
                      DebugLog.log('ConnectPrinter', `connected ${printer.name} ${printer.address}:${printer.port} -> isConnected=true`);
                      this.afterConnected();
                    } else {
                      this.isConnected = false;
                      // 源码 ERROR_PRINTER_CONNECT（不臆造设备名相关的引导语）
                      this.hint = PrinterText.CONNECT;
                      DebugLog.log('ConnectPrinter', `connect FAILED ${printer.name} ${printer.address}:${printer.port} -> isConnected=false`);
                    }
                  })
              }
              .width('100%')
              .padding(14)
              .backgroundColor(ThemeHelper.cardBg(this.dark))
              .borderRadius(10)
              .border({ width: 1, color: ThemeHelper.divider(this.dark) })
            }
          }, (printer: FoundPrinter) => printer.address)
        }
        .width('88%')
        .layoutWeight(1)
      } else {
        Column() {
          if (this.scanning) {
            LoadingProgress()
              .width(40)
              .height(40)
              .color(ThemeHelper.accent(this.dark))
            Text(PrinterText.SCANNING_PRINTER)
              .fontSize(13)
              .fontColor(ThemeHelper.textHint(this.dark))
              .margin({ top: 12 })
          } else {
            Text('🖨')
              .fontSize(48)
              .opacity(0.35)
          }
        }
        .width('100%')
        .layoutWeight(1)
        .justifyContent(FlexAlign.Center)
      }

      Button('搜索附近设备')
        .fontSize(16)
        .fontColor(Color.White)
        .backgroundColor(ThemeHelper.accent(this.dark))
        .width('72%')
        .height(44)
        .borderRadius(22)
        .margin({ top: 10, bottom: 30 })
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => {
          this.startFlow();
        })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

import { HdsTabs, hdsMaterial } from '@kit.UIDesignKit';
import { deviceInfo } from '@kit.BasicServicesKit';
import { ModelSelectPage } from './ModelSelectPage';
import { HomePage } from './HomePage';
import { ConnectPrinterPage } from './ConnectPrinterPage';
import { PrintPage } from './PrintPage';
import { PrintPreviewPage } from './PrintPreviewPage';
import { IdPhotoBackgroundPage } from './IdPhotoBackgroundPage';
import { IdLayoutPreviewPage } from './IdLayoutPreviewPage';
import { PuzzleSelectPage } from './PuzzleSelectPage';
import { PuzzleEditPage } from './PuzzleEditPage';
import { TemplatePreviewPage } from './TemplatePreviewPage';
import { TemplateEditPage } from './TemplateEditPage';
import { StencilSelectPage } from './StencilSelectPage';
import { AddDatePage } from './AddDatePage';
import { CleanModePage } from './CleanModePage';
import { ColorBandRemindPage } from './ColorBandRemindPage';
import { WifiJumpPage } from './WifiJumpPage';
import { AddPrinterPage } from './AddPrinterPage';
import { PhotoPreviewPage } from './PhotoPreviewPage';
import { ComposePage } from './ComposePage';
import { WifiPage } from './WifiPage';
import { MaintenancePage } from './MaintenancePage';
import { AlbumPickerPage } from './AlbumPickerPage';
import { PhotoEditPage } from './PhotoEditPage';
import { PrintAlbumPage } from './PrintAlbumPage';
import { WebDocPage } from './WebDocPage';
import { ProfilePage } from './ProfilePage';
import { SettingsPage } from './SettingsPage';
import { GeneralSettingsPage } from './GeneralSettingsPage';
import { ThemePage } from './ThemePage';
import { AboutPage } from './AboutPage';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { common } from '@kit.AbilityKit';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { FoundPrinter, GuardQueryResult, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { DebugLog } from '../utils/DebugLog';
import { SettingsStore } from '../utils/SettingsStore';
import { wifiManager } from '@kit.ConnectivityKit';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/** 应用主入口：底部光感悬浮 Tab（首页 / 我的）+ 全局状态初始化。
 *  子页面统一走全屏层，避免悬浮 Tab 遮挡页面底部按钮（如机型选择「确定」）。 */
@Entry
@Component
struct Index {
  @StorageLink('currentPage') @Watch('onPageChanged') currentPage: string = 'model';
  // 转场镜像：currentPage 变化时用 animateTo 驱动 pageStage，触发子页 .transition() 动画
  @State pageStage: string = 'model';
  @StorageLink('selectedModel') @Watch('onPrefChanged') selectedModel: string = '小俏印（一代）';
  @StorageLink('isConnected') @Watch('onConnectedChanged') isConnected: boolean = false;
  /** 应用回前台信号（EntryAbility.onForeground 写时间戳）。后台定时器被系统冻结时，
   *  靠它触发一次立即补查，消除切回前台连接状态停留在旧值的空档。 */
  @StorageLink('foregroundTick') @Watch('onForegroundTick') foregroundTick: number = 0;
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  // 富士自动修正总开关统一为 masterSwitch（I2Switch.setMaster），不再维护 fujiAutoFix 第二数据源。
  // ↓ 用户偏好统一监听：任一页面改动下列 AppStorage 键，都会触发 onPrefChanged → SettingsStore.persist()
  //   （AppStorage 全局共享，@StorageLink 双向同步，故不必在每个写入点单独落盘，避免遗漏）
  @StorageLink('debugEnabled') @Watch('onPrefChanged') prefDebug: boolean = false;
  @StorageLink('notificationEnabled') @Watch('onPrefChanged') prefNotify: boolean = true;
  @StorageLink('notifPermissionAsked') @Watch('onPrefChanged') prefNotifAsked: boolean = false;
  @StorageLink('autoOffSec') @Watch('onPrefChanged') prefAutoOffSec: number = 600;
  @StorageLink('dateStampMode') @Watch('onPrefChanged') prefDateStampMode: string = 'off';
  @StorageLink('modelSelected') @Watch('onPrefChanged') prefModelSelected: boolean = false;
  // Wi-Fi 配网：开关与历史路由器信息纳入统一落盘（避免冷启动丢失）
  @StorageLink('routeEnabled') @Watch('onPrefChanged') prefRouteEnabled: boolean = false;
  @StorageLink('routerSsid') @Watch('onPrefChanged') prefRouterSsid: string = '';
  @StorageLink('routerPwd') @Watch('onPrefChanged') prefRouterPwd: string = '';
  // 源码 I2SharedPreference 的 5 套模式开关 + masterSwitch，统一监听落盘
  @StorageLink('fastModeSwitch') @Watch('onPrefChanged') prefFastModeSwitch: boolean = false;
  @StorageLink('commonModeSwitch') @Watch('onPrefChanged') prefCommonModeSwitch: boolean = false;
  @StorageLink('idModeSwitch') @Watch('onPrefChanged') prefIdModeSwitch: boolean = false;
  @StorageLink('templateModeSwitch') @Watch('onPrefChanged') prefTemplateModeSwitch: boolean = false;
  @StorageLink('puzzleSwitchKey') @Watch('onPrefChanged') prefPuzzleSwitch: boolean = false;
  @StorageLink('masterSwitch') @Watch('onPrefChanged') prefMasterSwitch: boolean = false;
  // 日期设置 / 色带提醒 / 首开协议 / 添加打印机 / i2 总开关，统一落盘
  @StorageLink('dateFormat') @Watch('onPrefChanged') prefDateFormat: string = 'dd/mm/yy';
  @StorageLink('datePosition') @Watch('onPrefChanged') prefDatePosition: string = 'bottom_left';
  @StorageLink('dateColor') @Watch('onPrefChanged') prefDateColor: string = 'White';
  @StorageLink('colorBandRemind') @Watch('onPrefChanged') prefColorBandRemind: boolean = false;
  @StorageLink('printedPhotosNumber') @Watch('onPrefChanged') prefPrintedPhotosNumber: number = 0;
  @StorageLink('userAgreed') @Watch('onPrefChanged') userAgreed: boolean = false;
  @StorageLink('currentWifiSsid') @Watch('onPrefChanged') prefCurrentWifiSsid: string = '';
  @State showFirstOpen: boolean = false;   // StartActivity app_first_open_dialog
  private uiContext: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;
  @StorageLink('printMode') printMode: string = '一般打印';
  @StorageLink('composeMode') composeMode: string = 'puzzle';
  @StorageLink('composeReturnPage') composeReturn: string = 'compose';
  @StorageLink('pendingMode') pendingMode: string = '';
  @StorageLink('modelReturn') modelReturn: string = '';
  @StorageLink('webReturn') webReturn: string = 'home';
  @StorageLink('albumReturn') albumReturn: string = 'settings';
  @StorageLink('pickerReturnPage') pickerReturnPage: string = 'print';
  // 选图页「返回」目标，与 pickerReturnPage「选完图前进」目标分离：
  // 源码 LocalAlbumActivity.mBackClick=finish() 回来源（主页链即 home）；
  // 打印页/合成页/拼图页换图时由各入口改写为来源页，避免两语义共用造成 album↔照片预览循环。
  @StorageLink('pickerBackPage') pickerBackPage: string = 'home';
  @StorageLink('editReturnPage') editReturnPage: string = 'print';
  @StorageLink('previewBackPage') previewBack: string = 'print';
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageProp('immersiveLightLevel') @Watch('onLightChanged') lightLevel: string = 'adaptive';
  /** 状态栏高度（vp）：SystemBarHelper 在窗口就绪后写入，供内容层避让，避免标题顶进状态栏 */
  @StorageProp('statusBarHeight') statusBarHeight: number = 32;

  /** 用户偏好统一落盘：任一偏好键变化即刻 flush 到 preferences（可靠持久化） */
  private onPrefChanged(): void {
    void SettingsStore.persist();
  }

  @State activeTab: number = 0;
  @State tabPulse: number = 0;

  /** 连接状态守护：对齐安卓版 MainActivity + PrintWifiManager 的双层守护。
   *  ① 状态轮询层：每 3 秒在【共享会话】上查一次状态，失败累计到阈值判定掉线（对齐安卓 connectTimeOutNumber>=10）。
   *  ② 网络变化层：监听 wifiStateChange + socket close/error，事件驱动立即复查（对齐安卓 WiFi 广播 + 粘性事件）。
   *  方案1：connGuard 与所有业务页共用同一个 PrinterDiscovery 单例——守护查询复用业务已认证连接，
   *  不再每 3 秒单独建连/认证/断开抢打印机唯一会话；方案2：socket 被动断链时立即复查。
   *  所有层只改 isConnected，首页/我的页通过 @StorageLink 自动刷新。 */
  private connGuard: PrinterDiscovery = PrinterDiscovery.getInstance();
  /** 连接成功时记录的"打印机所在 WiFi"SSID，作为掉线判定基准。
   *  对齐安卓 MainActivity.printssid / mSSID（打印机热点 SSID）。直连模式下手机连上打印机
   *  热点后 openSession 才成功，故此刻当前 SSID 即打印机热点 SSID。 */
  private printerSsid: string = '';
  private connTimer: number = -1;
  private connFailCount: number = 0;
  private connReconnecting: boolean = false;
  private netRestoreTimer: number = -1;
  /** 防止 1.5s 轮询与 STATUS 1.5s 读超时重叠，导致同一共享会话上并发 transact 串字节。 */
  private connChecking: boolean = false;
  /** 状态查询周期：原对齐安卓 3000ms，但路由模式打印机关机时手机 WiFi 不变、
   *  socket 半开无 error，只能靠 STATUS 无应答发现；3s 周期 + 两阶段共需约 12s 才判掉线。
   *  v0.0.65 缩短为 1500ms：正常待机响应仅 ~210ms，7 字节请求负载可忽略；
   *  配合「连续 2 次 RX len=0 直接判离线」把真机感知压到 5~6 秒。 */
  private static readonly CONN_POLL_MS: number = 1500;
  /** 失败次数阈值：保留两次确认，避免单次网络抖动误判。
   *  v0.0.65 起区分两类失败：连续 2 次「完全无应答（RX len=0）」直接判离线
   *  （路由模式关机场景，跳过两阶段 openSession 的 6.5s 硬超时）；
   *  「有应答但非成功」仍走原两阶段（先重建会话一次再确认），语义与安卓一致。 */
  private static readonly CONN_FAIL_LIMIT: number = 2;
  /** 网络变化后的复查延迟：对齐安卓 WiFi 广播后的 2000ms 定时器 */
  private static readonly NET_RECHECK_DELAY_MS: number = 2000;

  aboutToAppear(): void {
    // 首屏判断对齐安卓 SplashActivity.java:44-49：只有首次（从未选过机型）才进「请选择打印机」页，
    // 已选过机型则直接进主页。modelSelected 由 EntryAbility 持久化，跨重启保留。
    const firstLaunch: boolean = !(AppStorage.get<boolean>('modelSelected') ?? false);
    const startPage: string = firstLaunch ? 'model' : 'home';
    AppStorage.setOrCreate('currentPage', startPage);
    this.currentPage = startPage;
    this.pageStage = startPage;
    // StartActivity:141-207 首开隐私对话框：未同意(ShareDataLocal.getUserAgreed)时显示，
    // 同意写 setUserAgreed(true)；不同意 finish()。userAgreed 由 SettingsStore 恢复。
    this.showFirstOpen = !this.userAgreed;
    // selectedModel / dateStampMode / masterSwitch / immersiveLightLevel / notificationEnabled
    // 已由 EntryAbility 用 PersistentStorage.persistProp 恢复，这里绝不能再 setOrCreate 写默认值——
    // SDK 明确 setOrCreate 对已存在 key 也会写入新值，会把恢复的偏好覆盖成默认（冷启动丢设置的根因）。
    AppStorage.setOrCreate('isConnected', false);
    AppStorage.setOrCreate('paperSize', '6英寸');
    AppStorage.setOrCreate('permGranted', false);
    AppStorage.setOrCreate('printerAddress', '192.168.5.1');
    AppStorage.setOrCreate('printerPort', 54321);
    AppStorage.setOrCreate('printMode', '一般打印');
    AppStorage.setOrCreate('composeMode', 'puzzle');
    AppStorage.setOrCreate('pendingMode', '');
    AppStorage.setOrCreate('modelReturn', '');
    AppStorage.setOrCreate('composeReturnPage', 'compose');
    AppStorage.setOrCreate('webReturn', 'home');
    AppStorage.setOrCreate('albumReturn', 'settings');
    AppStorage.setOrCreate('pickerBackPage', 'home');

    AppStorage.setOrCreate('pickedUris', [] as string[]);
    AppStorage.setOrCreate('editedUri', '');
    AppStorage.setOrCreate('editIndex', -1);
    AppStorage.setOrCreate('editSourceUri', '');
    AppStorage.setOrCreate('editReturnPage', 'print');
    AppStorage.setOrCreate('pickerMax', 9);
    AppStorage.setOrCreate('pickerReturnPage', 'print');
    AppStorage.setOrCreate('pickerTitle', PrinterText.SELECT_PHOTOS);
    AppStorage.setOrCreate('webDocKey', 'help');
    AppStorage.setOrCreate('stampColor', 'white');
    AppStorage.setOrCreate('printQuality', 'standard');
    AppStorage.setOrCreate('printSharpen', 2);
    AppStorage.setOrCreate('printTexture', 'smooth'); // 光面/绒面，源码 smooth 默认 checked=true（activity_print2.xml:32）
    // 拼图链状态（PuzzleSelectActivity → PuzzlueActivity → PuzzlePreViewActivity）
    AppStorage.setOrCreate('puzzleNum', 2);
    AppStorage.setOrCreate('puzzleThemeId', 0);
    AppStorage.setOrCreate('puzzleTemplateName', '');
    AppStorage.setOrCreate('puzzleReplaceMode', false);
    AppStorage.setOrCreate('puzzleSelectedIndex', -1);   // 拼图替换的选中格，跨选图页返回保留
    AppStorage.setOrCreate('idPhotoBgColor', '#FFFFFF'); // 证件照换背景底色，跨页传回排版预览
    // 打印预览页返回来源；主链默认 'print'，拼图/证件照链进入前改写
    AppStorage.setOrCreate('previewBackPage', 'print');
    // themeMode / appDarkMode / dateStampMode / immersiveLightLevel 均由 EntryAbility
    // 用 PersistentStorage 恢复，此处不再 setOrCreate 写默认值，否则覆盖用户已保存的选择。
    // 连接守护【状态轮询层】：每 3 秒真实查询一次打印机状态（对齐安卓 MainActivity 3000ms 定时器）
    this.connTimer = setInterval(() => {
      this.checkConnection();
    }, Index.CONN_POLL_MS);
    // 连接守护【网络变化层】：
    // 安卓断线最快路径是 PrintWifiManager 的 android.net.wifi.STATE_CHANGE 广播（连接状态变化），
    // 对应鸿蒙 wifiConnectionChange(0=断开/1=连接)，不是 wifiStateChange(WiFi 开关 0/1/2/3)。
    // 之前只监听 wifiStateChange：拔掉打印机热点时不会触发 → 只能靠 3s 状态轮询 + 两阶段重连兜底，
    // 用户要等 5~6 秒才显示断开。补上 wifiConnectionChange 后与 STATE_CHANGE 对齐，断网即时复查。
    try {
      wifiManager.on('wifiConnectionChange', this.onWifiConnectionChange);
    } catch (err) {
    }
    try {
      wifiManager.on('wifiStateChange', this.onWifiStateChange);
    } catch (err) {
    }
    // 方案2：注册 socket 被动断链回调。对端关闭/收发异常时立即复查，
    // 不必死等 3 秒轮询（对齐安卓 onDisconnect 即时刷新）。
    this.connGuard.setLinkLostCallback(this.onPassiveLinkLost);
  }

  aboutToDisappear(): void {
    if (this.connTimer >= 0) {
      clearInterval(this.connTimer);
      this.connTimer = -1;
    }
    if (this.netRestoreTimer >= 0) {
      clearTimeout(this.netRestoreTimer);
      this.netRestoreTimer = -1;
    }
    try {
      wifiManager.off('wifiConnectionChange', this.onWifiConnectionChange);
    } catch (_e) { /* ignore */ }
    try {
      wifiManager.off('wifiStateChange', this.onWifiStateChange);
    } catch (_e) { /* ignore */ }
    // 方案2：先注销被动断链回调，避免 App 退出关闭会话时触发复查
    this.connGuard.setLinkLostCallback(undefined);
    // Index 是根组件，此处即 App 真正退出——才关闭全局共享会话
    this.connGuard.close();
  }

  /** 读取当前连接的 WiFi SSID，对齐安卓 MainActivity.getWifiName()：
   *  ((WifiManager)getSystemService("wifi")).getConnectionInfo().getSSID().replaceAll("\"", "")。
   *  鸿蒙用 wifiManager.getLinkedInfoSync()（API18+，本工程 SDK26 支持）。读不到返回空串。 */
  private readCurrentSsid(): string {
    try {
      const info: wifiManager.WifiLinkedInfo = wifiManager.getLinkedInfoSync();
      const raw: string = (info === undefined || info.ssid === undefined) ? '' : info.ssid;
      return raw.split('"').join('').trim();
    } catch (e) {
      return '';
    }
  }

  /** 是否仍连着"打印机所在的那个 WiFi"：对齐安卓 MainActivity 用
   *  getConnectWifi().getSSID().equals("\"" + printssid + "\"") 判掉线，而非"连着任意WiFi"。
   *  - 基准已记录且当前 SSID 可读：以两者是否相等为准（断开打印机热点后手机自动连别的网 → 立即掉线）。
   *  - 基准/当前 SSID 读不到：降级旧判断，避免因权限/系统波动误判，交由 3s 状态轮询兜底。 */
  private isOnPrinterWifi(): boolean {
    const current: string = this.readCurrentSsid();
    if (this.printerSsid.length === 0 || current.length === 0) {
      return wifiManager.isConnected();
    }
    return current === this.printerSsid;
  }

  /** 连接状态变化：重新连上打印机后记录热点 SSID 基准并恢复守护定时器
   *  （对齐安卓 MainActivity.printssid/mSSID 记录 + 重连后重启状态轮询） */
  private onConnectedChanged(): void {
    if (!this.isConnected) {
      return;
    }
    // 连接成功瞬间手机必然连着打印机热点：记录其 SSID 作为掉线判定基准
    const ssid: string = this.readCurrentSsid();
    if (ssid.length > 0) {
      this.printerSsid = ssid;
    } else {
    }
    if (this.connTimer < 0) {
      this.connFailCount = 0;
      this.connReconnecting = false;
      this.connTimer = setInterval(() => {
        this.checkConnection();
      }, Index.CONN_POLL_MS);
    }
  }

  /** 应用回前台（EntryAbility.onForeground 写 foregroundTick）→ 立即补一次状态查询。
   *  后台期间 setInterval 会被系统冻结（真机日志出现 93s/7.5min 空档），
   *  仅靠定时器会在切回前台后仍显示旧连接状态；这里主动补查一次 STATUS 协议事务，
   *  比 onNetworkChanged（只看 SSID）更彻底——能发现"WiFi 还在但打印机已断电"的半开连接。
   *  冷启动时 Watch 不触发（Index 创建晚于首次写值），由 aboutToAppear 的定时器兜底。 */
  private onForegroundTick(): void {
    if (this.foregroundTick <= 0 || !this.isConnected) {
      return;
    }
    DebugLog.log('Index', `foreground tick=${this.foregroundTick} -> immediate connection check`);
    void this.checkConnection();
  }

  /** WiFi 连接状态变化回调（对齐安卓 PrintWifiManager 的 STATE_CHANGE 广播，断线最快路径）。
   *  wifiConnectionChange: 0=断开 1=连接。断开打印机热点时立即触发，
   *  经 2 秒去抖（对齐源码 TIMER_DISCONNECT_DELAY=2000）后复查 SSID 判掉线。 */
  private onWifiConnectionChange = (connected: number): void => {
    // 手机已连上新 WiFi（直连热点 → 家里路由器）→ 切网空档结束，立即解除旧网关抑制，
    // 让用户重新 mDNS 搜索到的新地址能正常建连，不必等抑制窗口自然超时。
    if (connected === 1) {
      this.connGuard.clearLegacyGatewaySuppression();
    }
    if (this.netRestoreTimer >= 0) {
      clearTimeout(this.netRestoreTimer);
    }
    this.netRestoreTimer = setTimeout(() => {
      this.netRestoreTimer = -1;
      this.onNetworkChanged();
    }, Index.NET_RECHECK_DELAY_MS);
  }

  /** WiFi 开关状态变化回调（0=未激活 1=已激活 2=激活中 3=激活关闭中）。
   *  仅作为补充：开关 WiFi 时也会触发连接变化，这里同样复查，去重由 netRestoreTimer 完成。 */
  private onWifiStateChange = (state: number): void => {
    if (this.netRestoreTimer >= 0) {
      clearTimeout(this.netRestoreTimer);
    }
    this.netRestoreTimer = setTimeout(() => {
      this.netRestoreTimer = -1;
      this.onNetworkChanged();
    }, Index.NET_RECHECK_DELAY_MS);
  }

  /** 网络变化后复查：对齐安卓"连上/断开各发一次粘性事件刷新各页面"。
   *  断网：直接把连接状态置回 false；联网：不自动重连，仅清失败计数，
   *  由下一次 3 秒状态轮询判定真实状态（避免像安卓那样在中间态反复触发重连）。 */
  private onNetworkChanged(): void {
    if (!this.isConnected) {
      return;
    }
    // 对齐安卓：判"是否还连着打印机热点SSID"，而非"连着任意WiFi"。
    const onPrinterWifi: boolean = this.isOnPrinterWifi();
    if (!onPrinterWifi) {
      this.markOffline('left printer WiFi (SSID changed)');
    } else {
      // WiFi 已连上，清失败计数，交给状态轮询确认打印机协议层是否在线
      this.connFailCount = 0;
    }
  }

  /** 当前目标打印机（守护重连时用于 openSession 重建共享会话） */
  private currentPrinter(): FoundPrinter {
    return {
      name: 'connGuard', address: this.printerAddress, port: this.printerPort,
      model: '', source: 'manual'
    };
  }

  /** 状态轮询：每 1.5 秒在【共享会话】上查询一次打印机状态，逻辑对齐安卓 MainActivity$34.onResponse：
   *  - 查询成功 → 失败计数归零（安卓 connectTimeOutNumber=0）
   *  - 完全无应答（RX len=0）连续 2 次 → 立即判掉线。路由模式关机时手机 WiFi 不变、
   *    isOnPrinterWifi() 仍为 true、socket 半开无 error 回调，这是唯一可靠信号；跳过两阶段
   *    可省掉其 6.5s 硬超时和两条「no shared session」自伤式失败。
   *  - 有应答但失败 → 计数+1；达阈值且未在重连中 → 重建会话一次（安卓 discoverWlanDevice）
   *  - 重连后仍持续失败再次达阈值 → 判定真正掉线（安卓 onDisconnect）+ 停止轮询
   *  方案1：queryStatusOnceDetailed 只复用现有会话、不再建连；重连阶段改为显式 openSession。 */
  private async checkConnection(): Promise<void> {
    if (this.connChecking) {
      return;
    }
    this.connChecking = true;
    try {
    if (!this.isConnected) {
      this.connFailCount = 0;
      this.connReconnecting = false;
      return;
    }
    // 切网窗口内仍指向旧网关（直连热点）：打印机已切到路由模式，旧地址不会再有设备，
    // 直接判离线让用户重新 mDNS 搜索新地址，避免对 192.168.5.1 反复重连 + 6.5s 硬超时残留。
    if (this.printerAddress === '192.168.5.1' && this.connGuard.isLegacyGatewaySuppressed()) {
      this.markOffline('router switch: legacy gateway suppressed');
      return;
    }
    // 正在打印/转换时跳过：打印期间协议会话忙，守护查询会与打印事务争用同一打印机
    const page: string = AppStorage.get<string>('currentPage') ?? '';
    if (page === 'print' || page === 'compose' || page === 'printerAlbum') {
      return;
    }
    // 对齐安卓：已离开打印机热点SSID → 立即掉线，不等两阶段轮询累计 60 秒。
    // 覆盖 socket 静默断开（无 error 回调）时仅靠轮询发现的情况。
    if (!this.isOnPrinterWifi()) {
      this.markOffline('left printer WiFi on status poll');
      return;
    }
    const query: GuardQueryResult = await this.connGuard.queryStatusOnceDetailed(this.printerAddress, this.printerPort);
    if (query.ok) {
      if (this.connFailCount > 0 || this.connReconnecting) {
      }
      this.connFailCount = 0;
      this.connReconnecting = false;
      return;
    }
    this.connFailCount++;
    // 快速掉线路径：两次 1.5s 完全无应答 = 打印机断电/离线（路由模式手机 WiFi 不变时唯一可靠信号）。
    // 不再走两阶段 openSession —— 日志显示它要 6.5s 硬超时，反而比 3s 轮询兜底更慢。
    if (query.noResponse && this.connFailCount >= Index.CONN_FAIL_LIMIT) {
      this.markOffline('printer no response 2x (powered off / unreachable)');
      return;
    }
    if (this.connFailCount < Index.CONN_FAIL_LIMIT) {
      return;
    }
    // 计数达阈值：对齐安卓的两阶段处理
    this.connFailCount = 0;
    if (!this.connReconnecting) {
      // 第一阶段：主动重建共享会话一次（安卓 discoverWlanDevice）。
      // 先 close 作废旧会话，再 openSession 建连+认证，成功后守护下一轮即可在共享会话上查询。
      this.connReconnecting = true;
      this.connGuard.close();
      const reconnected: boolean = await this.connGuard.openSession(this.currentPrinter());
    } else {
      // 第二阶段：重连后仍失败 → 判定真正掉线，刷新 UI 并停止轮询（安卓 onDisconnect + stopTimer）
      this.markOffline('printer offline after reconnect');
    }
    } finally {
      this.connChecking = false;
    }
  }

  /** 方案2：socket 被动断链（close/error）回调。会话已被 discovery 层清空，
   *  这里延迟 2 秒复查（对齐安卓 WiFi 广播后的 2000ms 定时器）：
   *  - 尝试用 openSession 重建共享会话；成功→连接仍在，恢复计数；失败→计一次失败，
   *    连续失败交由 checkConnection 的两阶段逻辑最终判定掉线。 */
  private onPassiveLinkLost = (): void => {
    if (!this.isConnected) {
      return;
    }
    if (this.netRestoreTimer >= 0) {
      clearTimeout(this.netRestoreTimer);
    }
    this.netRestoreTimer = setTimeout(() => {
      this.netRestoreTimer = -1;
      if (!this.isConnected) {
        return;
      }
      // 已离开打印机热点（SSID 变了）：无需再建连探测，直接判定掉线（用户断开打印机热点场景）
      if (!this.isOnPrinterWifi()) {
        this.markOffline(`left printer WiFi on passive link lost (ssid="${this.readCurrentSsid()}" base="${this.printerSsid}")`);
        return;
      }
      // WiFi 仍在但 socket 断了：尝试重建共享会话，结果计入失败计数
      this.connGuard.openSession(this.currentPrinter()).then((ok: boolean) => {
        if (ok) {
          this.connFailCount = 0;
          this.connReconnecting = false;
        } else {
          this.connFailCount++;
          if (this.connFailCount >= Index.CONN_FAIL_LIMIT) {
            this.markOffline('reconnect failed after passive link lost');
          }
        }
      });
    }, Index.NET_RECHECK_DELAY_MS);
  }

  /** 统一掉线收尾：刷新 UI、停止轮询、关闭会话（安卓 onDisconnect + stopTimer） */
  private markOffline(reason: string): void {
    this.isConnected = false;
    this.connFailCount = 0;
    this.connReconnecting = false;
    this.connGuard.close();
    if (this.connTimer >= 0) {
      clearInterval(this.connTimer);
      this.connTimer = -1;
    }
  }

  /** 返回 tab 根页面时同步高亮对应 Tab */
  private onPageChanged(): void {
    // 页面转场：animateTo 包裹镜像状态，触发 FullScreenPage 中子页的 .transition() 动画
    animateTo({ duration: 280, curve: Curve.EaseOut }, () => {
      this.pageStage = this.currentPage;
    });
    if (this.currentPage === 'home') {
      this.activeTab = 0;
    } else if (this.currentPage === 'profile') {
      this.activeTab = 1;
    }
  }

  private onThemeChanged(): void {
    this.tabPulse += 1;
  }

  private onLightChanged(): void {
    this.tabPulse += 1;
    // 光感强度也是跨重启偏好，用 @StorageProp 监听，这里补一次落盘
    void SettingsStore.persist();
  }

  /** 只有首页/我的两个根页显示悬浮 Tab；其余页面全部全屏 */
  private isSubPage(): boolean {
    return this.pageStage !== 'home' && this.pageStage !== 'profile';
  }

  /** 系统返回键/侧滑返回手势：子页逐层回退，根页才交给系统退出。
   *  返回 true 表示本次返回已被消费（不退出应用）。 */
  onBackPress(): boolean {
    if (!this.isSubPage()) {
      // 首页/我的：交给系统按默认行为处理（退出应用）
      return false;
    }

    const from: string = this.currentPage;
    let target: string = 'home';

    if (from === 'settings' || from === 'generalSettings') {
      target = 'profile';
    } else if (from === 'theme' || from === 'about') {
      target = 'profile';
    } else if (from === 'model') {
      target = this.modelReturn.length > 0 ? this.modelReturn : 'home';
    } else if (from === 'web') {
      target = this.webReturn.length > 0 ? this.webReturn : 'home';
    } else if (from === 'album') {
      // 源码 LocalAlbumActivity.mBackClick=finish() → 回进入选图页的来源页（主页链为 home）。
      // 必须与「选完图前进目标」pickerReturnPage 分开，否则一般打印会 album↔照片预览循环。
      target = this.pickerBackPage.length > 0 ? this.pickerBackPage : 'home';
    } else if (from === 'edit') {
      target = this.editReturnPage.length > 0 ? this.editReturnPage : 'print';
    } else if (from === 'connect') {
      target = 'home';
    } else if (from === 'wifi' || from === 'wifiRouter' || from === 'maintenance') {
      target = 'settings';
    } else if (from === 'printerAlbum') {
      // 内置相册可从打印设置或维护页进入，返回来源页而非写死 settings
      target = this.albumReturn.length > 0 ? this.albumReturn : 'settings';
    } else if (from === 'preview') {
      // 打印预览页（PrintPreViewActivity / PuzzlePreViewActivity）：top_left=finish() 回来源页
      target = this.previewBack.length > 0 ? this.previewBack : 'print';
    } else if (from === 'puzzleSelect') {
      // 拼图模式选择页（PuzzleSelectActivity topLeft=mBackClick→finish）
      target = 'home';
    } else if (from === 'puzzleEdit') {
      // 拼图编辑页（PuzzlueActivity）返回模式选择页
      target = 'puzzleSelect';
    } else if (from === 'idBackground') {
      // 证件照换背景页：返回来源（排版页或预览页）
      target = this.composeReturn.length > 0 ? this.composeReturn : 'compose';
    } else if (from === 'idLayoutPreview') {
      // 证件照排版预览页：返回排版页
      target = this.composeReturn.length > 0 ? this.composeReturn : 'compose';
    } else if (from === 'templatePreview') {
      // PhotoPreviewActivity.mBackClick → finish()，返回选图前的模式入口
      target = 'album';
    } else if (from === 'templateEdit') {
      // TemplateAlbumEditActivity.mBackClick → finish()，返回照片预览页
      target = 'templatePreview';
    } else if (from === 'stencilSelect') {
      // StencilPrintingActivity.mBackClick → finish()，返回 PhotoPreviewActivity
      target = 'templatePreview';
    } else if (from === 'addDate' || from === 'colorBand' || from === 'wifiJump' || from === 'addPrinter') {
      // 源码各 Activity.mBackClick → finish()，返回侧栏设置页
      target = 'settings';
    } else if (from === 'cleanMode') {
      // 源码 CleanModeActivity.mBackClick（:152-159）：仅 isCleanFinished 时 startActivity(MainActivity)
      // → 回主页；未完成无响应。鸿蒙统一为返回主页，与完成后的 next() 行为一致。
      target = 'home';
    } else if (from === 'photoPreview') {
      // PhotoPreviewActivity.mBackClick → finish()，返回选图页
      target = 'album';
    } else if (from === 'print' || from === 'compose') {
      target = 'home';
    }

    // 防止目标与来源相同造成无法退出（例如 modelReturn 恰好指回 model）
    if (target === from) {
      target = 'home';
    }

    this.currentPage = target;
    this.onPageChanged(); // 同步底部 Tab 高亮
    return true;
  }

  /** 按打印模式进入对应页面 */
  private gotoMode(mode: string): void {
    this.printMode = mode;
    if (mode === '一般打印') {
      // 源码 MainActivity:1050 general_printing → LocalAlbumActivity(classType=NormalPrint)
      // → PhotoPreviewActivity → PrintPreViewActivity → PrintActivity
      AppStorage.setOrCreate('pickerMax', 9);
      AppStorage.setOrCreate('pickerReturnPage', 'photoPreview');
      AppStorage.setOrCreate('pickerBackPage', 'home');   // 一般打印从主页进，选图页返回主页
      AppStorage.setOrCreate('pickerTitle', PrinterText.SELECT_PHOTOS);
      this.currentPage = 'album';
    } else if (mode === '拼图打印') {
      // 源码 MainActivity:1120 → PuzzleSelectActivity（选模板）→ LocalAlbumActivity → PuzzlueActivity
      this.composeMode = 'puzzle';
      this.currentPage = 'puzzleSelect';
    } else if (mode === '证件照打印') {
      this.composeMode = 'idphoto';
      this.currentPage = 'compose';
    } else {
      // 源码 MainActivity:1168 stencil_printing → LocalAlbumActivity(classType=TemplatePrint)
      // → PhotoPreviewActivity:412-418 → StencilPrintingActivity。不再进入自造的 ComposePage 模板网格。
      this.composeMode = 'template';
      AppStorage.setOrCreate('pickerMax', 9);           // FunctionConstant.PhotoAllowSelectNumber = 9
      AppStorage.setOrCreate('pickerReturnPage', 'templatePreview');
      AppStorage.setOrCreate('pickerBackPage', 'home');   // 模板打印从主页进，选图页返回主页
      AppStorage.setOrCreate('pickerTitle', PrinterText.SELECT_PHOTOS);
      this.currentPage = 'album';
    }
  }

  /** 全屏子页面统一路由（覆盖 Tab，避免遮挡底部按钮） */
  @Builder
  FullScreenPage() {
    Stack() {
      if (this.pageStage === 'settings') {
        SettingsPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'generalSettings') {
        GeneralSettingsPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'model') {
        ModelSelectPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'connect') {
        ConnectPrinterPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'print') {
        PrintPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'preview') {
        PrintPreviewPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'idBackground') {
        IdPhotoBackgroundPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'idLayoutPreview') {
        IdLayoutPreviewPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'puzzleSelect') {
        PuzzleSelectPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'puzzleEdit') {
        PuzzleEditPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'templatePreview') {
        // PhotoPreviewActivity(TemplatePrint) → StencilPrintingActivity 的模板打印链
        TemplatePreviewPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'templateEdit') {
        // TemplateAlbumEditActivity（PhotoPreviewActivity.photo_edit 入口）
        TemplateEditPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'stencilSelect') {
        // StencilPrintingActivity → StencilPreViewActivity
        StencilSelectPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'addDate') {
        // AddDateActivity（MainActivity:1016 add_date_setting_layout）
        AddDatePage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'cleanMode') {
        // CleanModeActivity（MainActivity:1030 clean_mode_layout）
        CleanModePage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'colorBand') {
        // ColorBandRemindActivity（MainActivity:1143 ribbon_reminding_layout）
        ColorBandRemindPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'wifiJump') {
        // PrinterWifiJumpActivity（MainActivity:1186 switch_printer_layout）
        WifiJumpPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'addPrinter') {
        // AddPrinterActivity（Wi-Fi 列表添加/切换打印机）
        AddPrinterPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'photoPreview') {
        // PhotoPreviewActivity（MainActivity:1050 general_printing → LocalAlbumActivity → 本页）
        PhotoPreviewPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'compose') {
        ComposePage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'album') {
        AlbumPickerPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'edit') {
        PhotoEditPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'printerAlbum') {
        PrintAlbumPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'web') {
        WebDocPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'wifi') {
        WifiPage({ mode: 'ap' }).transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'wifiRouter') {
        WifiPage({ mode: 'router' }).transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'maintenance') {
        MaintenancePage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'theme') {
        ThemePage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      } else if (this.pageStage === 'about') {
        AboutPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
      }
    }
    .width('100%')
    .height('100%')
  }

  /** HDS 悬浮材质能力：API 23 起，低版本回退到普通底栏 */
  private supportsFloating(): boolean {
    return ImmersiveHelper.supportsHdsTabs() && ImmersiveHelper.supportsHdsMaterial();
  }

  private tabActiveColor(): string {
    return ThemeHelper.accent(this.dark);
  }

  /** HDS 内置 TabBar 样式（参考 legado3-harmony）：系统管理选中态与焦点，
   *  不再用自定义 @Builder tabBar，从根本上消除点击后出现的矩形焦点框。 */
  private bottomTabBar(icon: Resource, title: string): BottomTabBarStyle {
    return BottomTabBarStyle.of(icon, title)
      .labelStyle({
        font: { size: 11 },
        selectedColor: this.tabActiveColor(),
        unselectedColor: ThemeHelper.textHint(this.dark)
      })
      .iconStyle({
        selectedColor: this.tabActiveColor(),
        unselectedColor: ThemeHelper.textHint(this.dark)
      })
      .padding({ left: 4, right: 4, top: 0, bottom: 0 })
      .layoutMode(LayoutMode.VERTICAL)
      .verticalAlign(VerticalAlign.Center)
  }

  /** 首页根页 */
  @Builder
  HomeRoot() {
    HomePage({
      onPrintMode: (mode: string) => {
        this.printMode = mode;
        if (this.isConnected) {
          this.gotoMode(mode);
        } else {
          this.pendingMode = mode;
          this.modelReturn = '';
          this.currentPage = 'connect';
        }
      },
      onConnectClick: () => {
        // 仅连接打印机/切换 Wi-Fi：pendingMode 置空，连成后 afterConnected() 回主页，
        // 不强制进入任何选照片/打印流程。
        this.pendingMode = '';
        this.modelReturn = '';
        this.currentPage = 'connect';
      }
    })
  }

  build() {
    Stack() {
      // 真沉浸背景层：pageBg + AmbientLight 光晕延伸到顶部状态栏/底部导航区，
      // 让上下与中间同底色、同光感，消除"中间有色、上下死黑"的割裂。
      Stack() {
        Column()
          .width('100%')
          .height('100%')
          .backgroundColor(ThemeHelper.pageBg(this.dark))
        AmbientLight({ dark: this.dark, level: this.lightLevel })
      }
      .width('100%')
      .height('100%')
      .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.TOP, SafeAreaEdge.BOTTOM])

      // 内容层：顶部下移状态栏高度，避免标题/logo 顶进状态栏；底部交给各页自行处理
      Stack() {
      if (this.isSubPage()) {
        // 全屏子页面：自己接管底部空间，不再被悬浮 Tab 覆盖
        Stack() {
          this.FullScreenPage()
        }
        .width('100%')
        .height('100%')
        .zIndex(20)
      } else if (this.supportsFloating()) {
        // 光感悬浮底栏（参考 legado3-harmony：HdsTabs + barFloatingStyle 系统材质）
        HdsTabs({ barPosition: BarPosition.End, index: this.activeTab }) {
          TabContent() {
            this.HomeRoot()
          }
          .width('100%')
          .height('100%')
          .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
          .tabBar(this.bottomTabBar($r('app.media.tab_home'), '首页'))

          TabContent() {
            ProfilePage()
          }
          .width('100%')
          .height('100%')
          .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
          .tabBar(this.bottomTabBar($r('app.media.tab_mine'), '我的'))
        }
        // key 随主题/光感强度变化重建，确保材质随主题刷新
        .key(`home_immersive_tabs_${this.dark ? 'dark' : 'light'}_${this.lightLevel}_${this.tabPulse}`)
        .barMode(BarMode.Fixed)
        .barHeight(58)
        .barOverlap(true)
        .barBackgroundColor(Color.Transparent)
        .borderRadius(30)
        .clip(true)
        .barFloatingStyle({
          systemMaterialEffect: {
            materialType: ImmersiveHelper.materialType(),
            materialLevel: ImmersiveHelper.materialLevel()
          },
          barBottomMargin: 8,
          gradientMask: { maskColor: '#00000000', maskHeight: 96 },
          adaptToHandedness: true,
          thermoCtrl: true,
          barOpacity: 1
        })
        .scrollable(false)
        .onChange((index: number) => {
          animateTo({ duration: 300, curve: Curve.Friction }, () => {
            this.activeTab = index;
          });
        })
        .width('100%')
        .height('100%')
        .backgroundColor(ThemeHelper.pageBg(this.dark))
      } else {
        // 低版本兼容底栏
        Tabs({ barPosition: BarPosition.End, index: this.activeTab }) {
          TabContent() {
            this.HomeRoot()
          }
          .width('100%').height('100%')
          .tabBar(this.bottomTabBar($r('app.media.tab_home'), '首页'))
          TabContent() {
            ProfilePage()
          }
          .width('100%').height('100%')
          .tabBar(this.bottomTabBar($r('app.media.tab_mine'), '我的'))
        }
        .barMode(BarMode.Fixed)
        .barHeight(58)
        .backgroundColor(ThemeHelper.cardBg(this.dark))
        .scrollable(false)
        .onChange((index: number) => {
          this.activeTab = index;
        })
        .width('100%').height('100%')
      }
      } // 内容层 Stack 结束
      .width('100%')
      .height(`calc(100% - ${this.statusBarHeight}vp)`)
      .margin({ top: this.statusBarHeight })

      // 首开隐私对话框（StartActivity:141-207 / app_first_open_dialog.xml）
      // 源码用 SpannableStringBuilder 把《隐私政策》等书名号文本设为可点击 span；
      // 鸿蒙用独立文本入口承载等价跳转（渲染近似，不臆造文案）。
      if (this.showFirstOpen) {
        Column() {
          Column({ space: 12 }) {
            Scroll() {
              Text(PrinterText.PROTECT_DIALOG_CONTENT)
                .fontSize(13)
                .fontColor(ThemeHelper.textPrimary(this.dark))
                .width('100%')
                .lineHeight(20)
            }
            .height(220)
            .width('100%')
            Text(PrinterText.PRIVACY)
              .fontSize(13)
              .fontColor(ThemeHelper.accent(this.dark))
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => {
                AppStorage.setOrCreate('webDocKey', 'privacy');
                AppStorage.setOrCreate('webReturn', 'home');
                this.currentPage = 'web';
              })
            Row() {
              Button(PrinterText.DISAGREE)
                .fontSize(15)
                .layoutWeight(1)
                .height(44)
                .backgroundColor(ThemeHelper.cardBg(this.dark))
                .fontColor(ThemeHelper.textSecondary(this.dark))
                .clickEffect(LightStyle.clickEffect())
                .onClick(() => {
                  this.showFirstOpen = false;
                  this.uiContext.terminateSelf();
                })
              Button(PrinterText.AGREE)
                .fontSize(15)
                .layoutWeight(1)
                .height(44)
                .backgroundColor(ThemeHelper.accent(this.dark))
                .clickEffect(LightStyle.clickEffect())
                .onClick(() => {
                  this.userAgreed = true;   // 源码 setUserAgreed(true)
                  this.showFirstOpen = false;
                })
            }.width('100%')
          }
          .width('86%')
          .padding(16)
          .backgroundColor(ThemeHelper.cardBg(this.dark))
          .borderRadius(12)
        }
        .width('100%')
        .height('100%')
        .backgroundColor('#80000000')
        .justifyContent(FlexAlign.Center)
        .zIndex(50)
      }
    }
    .width('100%')
    .height('100%')
    .key(`theme_root_${this.themeTick}`) // 主题重建开关
  }
}

import { HdsTabs, hdsMaterial } from '@kit.UIDesignKit';
import { deviceInfo } from '@kit.BasicServicesKit';
import { ModelSelectPage } from './ModelSelectPage';
import { HomePage } from './HomePage';
import { ConnectPrinterPage } from './ConnectPrinterPage';
import { PrintPage } from './PrintPage';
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
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { PrinterDiscovery } from '../utils/PrinterDiscovery';
import { DebugLog } from '../utils/DebugLog';

/** 应用主入口：底部光感悬浮 Tab（首页 / 我的）+ 全局状态初始化。
 *  子页面统一走全屏层，避免悬浮 Tab 遮挡页面底部按钮（如机型选择「确定」）。 */
@Entry
@Component
struct Index {
  @StorageLink('currentPage') @Watch('onPageChanged') currentPage: string = 'model';
  // 转场镜像：currentPage 变化时用 animateTo 驱动 pageStage，触发子页 .transition() 动画
  @State pageStage: string = 'model';
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('isConnected') isConnected: boolean = false;
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  @StorageLink('fujiAutoFix') fujiAutoFix: boolean = false;
  @StorageLink('printMode') printMode: string = '一般打印';
  @StorageLink('composeMode') composeMode: string = 'puzzle';
  @StorageLink('pendingMode') pendingMode: string = '';
  @StorageLink('modelReturn') modelReturn: string = '';
  @StorageLink('webReturn') webReturn: string = 'home';
  @StorageLink('albumReturn') albumReturn: string = 'settings';
  @StorageLink('pickerReturnPage') pickerReturnPage: string = 'print';
  @StorageLink('editReturnPage') editReturnPage: string = 'print';
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageProp('immersiveLightLevel') @Watch('onLightChanged') lightLevel: string = 'adaptive';

  @State activeTab: number = 0;
  @State tabPulse: number = 0;

  /** 连接状态守护：独立 socket 定期探测当前打印机可达性，断开 WiFi/网络后把 isConnected 置回 false */
  private connGuard: PrinterDiscovery = new PrinterDiscovery();
  private connTimer: number = -1;
  private connFailCount: number = 0;
  /** 连续失败次数阈值：避免打印瞬间的网络抖动误判为掉线（8s 一轮 × 2 = 16s） */
  private static readonly CONN_FAIL_LIMIT: number = 2;

  aboutToAppear(): void {
    this.pageStage = this.currentPage;
    AppStorage.setOrCreate('currentPage', 'model');
    AppStorage.setOrCreate('selectedModel', '小俏印（一代）');
    AppStorage.setOrCreate('isConnected', false);
    AppStorage.setOrCreate('paperSize', '6英寸');
    AppStorage.setOrCreate('fujiAutoFix', false);
    AppStorage.setOrCreate('notificationEnabled', true);
    AppStorage.setOrCreate('permGranted', false);
    AppStorage.setOrCreate('printerAddress', '192.168.5.1');
    AppStorage.setOrCreate('printerPort', 54321);
    AppStorage.setOrCreate('printMode', '一般打印');
    AppStorage.setOrCreate('composeMode', 'puzzle');
    AppStorage.setOrCreate('pendingMode', '');
    AppStorage.setOrCreate('modelReturn', '');
    AppStorage.setOrCreate('webReturn', 'home');
    AppStorage.setOrCreate('albumReturn', 'settings');

    AppStorage.setOrCreate('pickedUris', [] as string[]);
    AppStorage.setOrCreate('editedUri', '');
    AppStorage.setOrCreate('editIndex', -1);
    AppStorage.setOrCreate('editSourceUri', '');
    AppStorage.setOrCreate('editReturnPage', 'print');
    AppStorage.setOrCreate('pickerMax', 9);
    AppStorage.setOrCreate('pickerReturnPage', 'print');
    AppStorage.setOrCreate('pickerTitle', '选择照片');
    AppStorage.setOrCreate('webDocKey', 'help');
    AppStorage.setOrCreate('dateStampMode', 'off');
    AppStorage.setOrCreate('stampColor', 'white');
    AppStorage.setOrCreate('printQuality', 'standard');
    AppStorage.setOrCreate('printSharpen', 2);
    // themeMode / appDarkMode 由 EntryAbility 用 PersistentStorage 恢复并统一判定，
    // 此处不再覆盖，否则会丢失用户选择并造成黑底白页。
    AppStorage.setOrCreate('immersiveLightLevel', 'adaptive');
    // 连接状态守护：每 8 秒探测一次，反映真实连接状态（修复断开 WiFi 仍显示已连接）
    this.connTimer = setInterval(() => {
      this.checkConnection();
    }, 8000);
  }

  aboutToDisappear(): void {
    if (this.connTimer >= 0) {
      clearInterval(this.connTimer);
      this.connTimer = -1;
    }
    this.connGuard.close();
  }

  /** 探测当前打印机是否仍可达；连续失败达阈值才判定掉线，避免瞬时抖动误判 */
  private async checkConnection(): Promise<void> {
    if (!this.isConnected) {
      this.connFailCount = 0;
      return;
    }
    // 正在打印/转换时跳过探测：打印期间 socket 会话忙，独立探测可能因端口占用误判
    const page: string = AppStorage.get<string>('currentPage') ?? '';
    if (page === 'print' || page === 'compose' || page === 'printerAlbum') {
      return;
    }
    const ok: boolean = await this.connGuard.probeReachable(this.printerAddress, this.printerPort);
    if (ok) {
      if (this.connFailCount > 0) {
        DebugLog.log('Index', `connGuard recovered after ${this.connFailCount} fails`);
      }
      this.connFailCount = 0;
      return;
    }
    this.connFailCount++;
    DebugLog.log('Index', `connGuard fail ${this.connFailCount}/${Index.CONN_FAIL_LIMIT} ${this.printerAddress}:${this.printerPort}`);
    if (this.connFailCount >= Index.CONN_FAIL_LIMIT) {
      this.isConnected = false;
      this.connFailCount = 0;
      DebugLog.log('Index', `connGuard -> isConnected=false (printer unreachable)`);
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
      target = this.pickerReturnPage.length > 0 ? this.pickerReturnPage : 'print';
    } else if (from === 'edit') {
      target = this.editReturnPage.length > 0 ? this.editReturnPage : 'print';
    } else if (from === 'connect') {
      target = 'home';
    } else if (from === 'wifi' || from === 'maintenance') {
      target = 'settings';
    } else if (from === 'printerAlbum') {
      // 内置相册可从打印设置或维护页进入，返回来源页而非写死 settings
      target = this.albumReturn.length > 0 ? this.albumReturn : 'settings';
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
      this.currentPage = 'print';
    } else if (mode === '拼图打印') {
      this.composeMode = 'puzzle';
      this.currentPage = 'compose';
    } else if (mode === '证件照打印') {
      this.composeMode = 'idphoto';
      this.currentPage = 'compose';
    } else {
      this.composeMode = 'template';
      this.currentPage = 'compose';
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
        WifiPage().transition(TransitionEffect.OPACITY.combine(TransitionEffect.translate({ x: 16 })))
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
      }
    })
  }

  build() {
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
    }
    .width('100%')
    .height('100%')
    .key(`theme_root_${this.themeTick}`) // 主题重建开关
  }
}

import { ThemeHelper } from '../utils/ThemeHelper';
import { common, Permissions } from '@kit.AbilityKit';
import { FujiLogo } from '../components/BrandLogo';
import { NearbyPermissionDialog } from '../dialogs/NearbyPermissionDialog';
import { FoundPrinter, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { PermissionHelper } from '../utils/PermissionHelper';
import { DebugLog } from '../utils/DebugLog';
import { NavBar } from '../components/NavBar';

/**
 * 连接打印机页：演示完整的权限申请 -> 发现附近设备 -> 选择连接流程。
 */
@Component
export struct ConnectPrinterPage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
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
  @State hint: string = '点击下方按钮搜索附近的打印机';

  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;
  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  private permissionDialog: CustomDialogController = new CustomDialogController({
    builder: NearbyPermissionDialog({ context: this.context }),
    // 透明 dialog 容器背景：系统默认白色圆角面板会与自定义白卡片叠加产生边缘色差（双层背景）
    backgroundColor: Color.Transparent,
    backgroundBlurStyle: BlurStyle.NONE,
    cornerRadius: 0
  });

  aboutToDisappear(): void {
    this.discovery.stop();
  }

  /** 连接成功后：若之前是从某个打印模式进来的，直接回到该模式 */
  private afterConnected(): void {
    const mode = this.pendingMode;
    this.pendingMode = '';
    if (mode === '一般打印') {
      this.currentPage = 'print';
    } else if (mode === '拼图打印') {
      this.composeMode = 'puzzle';
      this.currentPage = 'compose';
    } else if (mode === '证件照打印') {
      this.composeMode = 'idphoto';
      this.currentPage = 'compose';
    } else if (mode === '模板打印') {
      this.composeMode = 'template';
      this.currentPage = 'compose';
    } else {
      this.currentPage = 'home';
    }
  }

  onPermResult(): void {
    if (this.permGranted) {
      this.startScan();
    } else {
      this.hint = '未获得权限，无法发现附近设备';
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
    this.scanning = true;
    this.printers = [];
    this.hint = '正在搜索附近的打印机…';

    // 方式一：mDNS 发现
    this.discovery.startMdnsDiscovery(this.context, (printer: FoundPrinter) => {
      this.appendPrinter(printer);
    });

    // 方式二：直连热点时，真实探测 192.168.5.1:54321 可达才加入，杜绝幽灵设备
    this.discovery.probeDirectPrinter((printer: FoundPrinter) => {
      this.appendPrinter(printer);
    });

    // 给 mDNS 一点发现时间，然后结束扫描态
    setTimeout(() => {
      this.scanning = false;
      if (this.printers.length === 0) {
        this.hint = '未发现设备，请确认打印机已开机并处于直连/配网模式';
      } else {
        this.hint = `已发现 ${this.printers.length} 台设备`;
      }
    }, 3500);
  }

  appendPrinter(printer: FoundPrinter): void {
    if (!this.printers.some((p: FoundPrinter) => p.address === printer.address)) {
      this.printers.push(printer);
      this.hint = `已发现 ${this.printers.length} 台设备`;
    }
  }

  build() {
    Column({ space: 0 }) {
      FujiLogo({ logoSize: 28 }).margin({ top: 18, bottom: 20 })

      NavBar({
        title: '连接打印机',
        dark: this.dark,
        fontSize: 19,
        rightText: '取消',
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
                  .onClick(async () => {
                    if (this.connectingAddress.length > 0) {
                      return;
                    }
                    this.connectingAddress = printer.address;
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
                      this.hint = `无法连接 ${printer.name}，请确认打印机已开机且在同一网络`;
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
            Text('正在搜索…')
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

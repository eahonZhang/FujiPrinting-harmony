import { ThemeHelper } from '../utils/ThemeHelper';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { FujiLogo } from '../components/BrandLogo';
import { FoundPrinter, PrinterDiscovery, PrinterInfo, PrinterStatus } from '../utils/PrinterDiscovery';
import { PrinterText } from '../utils/PrinterErrors';
import { NavBar } from '../components/NavBar';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 维护页（对应原 App 的 CleanMode / PaperJam / AutoPoweroff / ColorBandRemind）。
 * 提供：状态读取、清洁、卡纸恢复、错误恢复、自动关机设置。
 */
@Component
export struct MaintenancePage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  @StorageLink('firmwareVersion') firmwareVersion: string = '';

  @State statusText: string = PrinterText.PRINTER_CONNECTION_STATE_OFF;
  @State statusDetail: string = '';
  @State uncleanCount: number = -1;
  @State busy: boolean = false;
  // 与打印设置页共用同一持久化数据源（秒；0xFFFF=关闭），避免两处各存一套互不同步
  @StorageLink('autoOffSec') autoOffSec: number = 600;
  @State productId: string = '';

  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  aboutToAppear(): void {
    // 进入维护页主动读一次打印机状态：otherwise statusText 停在初始值「未连接打印机」，
    // 即使打印机已连接也会显示假象（右侧「正在从打印机提取数据」实为刷新按钮，非状态提示）。
    // 与 WifiPage/PrintPage 等页面一致，进页面即刷新，读回失败时保留本地值不阻塞。
    void this.readStatus();
  }

  private printer(): FoundPrinter {
    return {
      name: this.selectedModel,
      address: this.printerAddress,
      port: this.printerPort,
      model: this.selectedModel,
      source: 'manual'
    };
  }

  async ensureSession(): Promise<boolean> {
    if (!(await this.discovery.openSession(this.printer()))) {
      this.statusText = PrinterText.CONNECT;
      return false;
    }
    return true;
  }

  async readStatus(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = PrinterText.GETTING_DATA_FROM_PRINTER;
    try {
      if (!(await this.ensureSession())) {
        return;
      }
      const st: PrinterStatus = await this.discovery.getPrinterStatus();
      this.statusText = st.ok ? st.errorText : (st.errorText.length > 0 ? st.errorText : PrinterText.CONNECT);
      const info: PrinterInfo = await this.discovery.getPrinterInfo();
      if (info.ok) {
        const parts: string[] = [];
        if (info.productName.length > 0) {
          parts.push(info.productName);
        }
        if (info.firmware.length > 0) {
          parts.push(`固件 ${info.firmware}`);
        }
        if (info.serial.length > 0) {
          parts.push(`SN ${info.serial}`);
        }
        this.statusDetail = parts.join(' · ');
        this.firmwareVersion = info.firmware;
      }
      this.productId = await this.discovery.getProductId();
      const n = await this.discovery.getUncleanNumber();
      this.uncleanCount = n;
    } finally {
      this.busy = false;
    }
  }

  async runClean(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = PrinterText.CLEANING;
    try {
      if (!(await this.ensureSession())) {
        return;
      }
      const ok = await this.discovery.runCleanMode();
      if (ok) {
        this.statusText = '';
        ImmersiveHelper.showToast(PrinterText.TOAST44_CLEAN_DONE);
      } else {
        this.statusText = PrinterText.CONNECT;
      }
    } finally {
      this.busy = false;
    }
  }

  async fixPaperJam(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = PrinterText.JAMPAPER_DOING;
    try {
      if (!(await this.ensureSession())) {
        return;
      }
      const ok = await this.discovery.recoverPaperJam();
      if (ok) {
        this.statusText = '';
        ImmersiveHelper.showToast(PrinterText.JAMPAPER_DONE);
      } else {
        this.statusText = PrinterText.CONNECT;
      }
    } finally {
      this.busy = false;
    }
  }

  async recoverError(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = PrinterText.PLEASE_WAIT;
    try {
      if (!(await this.ensureSession())) {
        return;
      }
      const ok = await this.discovery.errorRecovery();
      if (ok) {
        this.statusText = '';
        ImmersiveHelper.showToast(PrinterText.ERROR_PRINTER_CHECKED);
      } else {
        this.statusText = PrinterText.CONNECT;
      }
    } finally {
      this.busy = false;
    }
  }

  async setAutoOff(seconds: number): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = PrinterText.PLEASE_WAIT;
    try {
      if (!(await this.ensureSession())) {
        return;
      }
      const ok = await this.discovery.setAutoPowerOff(seconds);
      if (ok) {
        this.autoOffSec = seconds;
        this.statusText = '';
        ImmersiveHelper.showToast(PrinterText.TOAST43_SETTING_DONE);
      } else {
        this.statusText = PrinterText.SET_SLEEPTIME_FAILURE;
      }
    } finally {
      this.busy = false;
    }
  }

  /** 自动关机当前档位展示：只用源码的 20分钟/60分钟/关闭 三态，不拼接自造「N 分钟」 */
  private autoOffText(): string {
    if (this.autoOffSec === 1200) return `${PrinterText.AUTO_POWER_OFF}${PrinterText.TWENTY_MINUTES}`;
    if (this.autoOffSec === 3600) return `${PrinterText.AUTO_POWER_OFF}${PrinterText.SIXTY_MINUTES}`;
    return `${PrinterText.AUTO_POWER_OFF}${PrinterText.AUTO_OFF_OFF}`;
  }

  @Builder
  actionRow(title: string, desc: string, actionText: string, action: () => void) {
    Row() {
      Column({ space: 3 }) {
        Text(title).fontSize(15).fontColor(ThemeHelper.textPrimary(this.dark))
        Text(desc).fontSize(11).fontColor(ThemeHelper.textHint(this.dark))
      }
      .alignItems(HorizontalAlign.Start)
      .layoutWeight(1)
      Text(actionText)
        .fontSize(13)
        .fontColor(this.busy ? ThemeHelper.divider(this.dark) : ThemeHelper.accent(this.dark))
        .padding({ left: 12, right: 12, top: 6, bottom: 6 })
        .border({ width: 1, color: this.busy ? ThemeHelper.divider(this.dark) : ThemeHelper.accent(this.dark) })
        .borderRadius(14)
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => {
          if (!this.busy) {
            action();
          }
        })
    }
    .width('88%')
    .padding({ top: 14, bottom: 14 })
    .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      FujiLogo({ logoSize: 26 }).margin({ top: 16, bottom: 14 })

      NavBar({ title: PrinterText.MAINTAIN, dark: this.dark, fontSize: 19, onBack: () => {
        // 方案1：共享单例会话不随页面返回断开
        this.currentPage = 'settings';
      } })
      .width('88%')
      .margin({ bottom: 10 })

      // 状态卡
      Column({ space: 4 }) {
        Row() {
          Text(this.statusText)
            .fontSize(13)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .layoutWeight(1)
          Text(this.busy ? PrinterText.BUSY : PrinterText.GETTING_DATA_FROM_PRINTER)
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.readStatus(); })
        }
        .width('100%')
        if (this.statusDetail.length > 0) {
          Text(this.statusDetail)
            .fontSize(11)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
        }
        // 源码 CleanModeActivity 的 onGetUnCleanNumber：超过 120 张才提示清洁（CLEAN_MODE_HINT）
        if (this.uncleanCount > 120) {
          Text(PrinterText.CLEAN_MODE_HINT)
            .fontSize(11)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
        }
        Text(this.autoOffText())
          .fontSize(11)
          .fontColor(ThemeHelper.textHint(this.dark))
          .width('100%')
      }
      .width('88%')
      .padding(12)
      .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
      .backdropBlur(LightStyle.blurRadius(this.lightLevel))
      .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
      .borderRadius(14)
      .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 6 })
      .margin({ bottom: 12 })

      // 源码 MainActivity:1030 clean_mode_layout → CleanModeActivity（4 步引导后才下发清洁）。
      // 描述与动作文案全部取自 strings.xml，不再使用自造说明。
      this.actionRow(PrinterText.CLEAN_MODE, PrinterText.CLEAN_MODE_HINT, PrinterText.DETERMINE,
        () => { this.currentPage = 'cleanMode'; })
      this.actionRow(PrinterText.PAPER_JAM_TITLE, PrinterText.PAPER_JAM_WAITING, PrinterText.DETERMINE,
        () => { this.fixPaperJam(); })
      this.actionRow(PrinterText.RESET, PrinterText.ERROR_PRINTER_CHECKED, PrinterText.DETERMINE,
        () => { this.recoverError(); })
      // 移除臆造入口「内置相册浏览」：源码设置/维护菜单无此项，且描述为自造文案。

      Column({ space: 0 }) {
        Row() {
          Text(PrinterText.AUTO_POWER_OFF)
            .fontSize(15)
            .fontColor(ThemeHelper.textPrimary(this.dark))
          Blank()
        }
        .width('100%')
        .padding({ top: 14, bottom: 6 })

        Row({ space: 8 }) {
          Text(PrinterText.TWENTY_MINUTES)
            .fontSize(13)
            .fontColor(this.autoOffSec === 1200 ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
            .padding({ left: 14, right: 14, top: 6, bottom: 6 })
            .border({ width: 1, color: this.autoOffSec === 1200 ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
            .borderRadius(14)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { if (!this.busy) this.setAutoOff(1200); })
          Text(PrinterText.SIXTY_MINUTES)
            .fontSize(13)
            .fontColor(this.autoOffSec === 3600 ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
            .padding({ left: 14, right: 14, top: 6, bottom: 6 })
            .border({ width: 1, color: this.autoOffSec === 3600 ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
            .borderRadius(14)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { if (!this.busy) this.setAutoOff(3600); })
          Text(PrinterText.AUTO_OFF_OFF)
            .fontSize(13)
            .fontColor(this.autoOffSec === 0xFFFF ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
            .padding({ left: 14, right: 14, top: 6, bottom: 6 })
            .border({ width: 1, color: this.autoOffSec === 0xFFFF ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
            .borderRadius(14)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { if (!this.busy) this.setAutoOff(0xFFFF); })
        }
        .width('100%')
        .padding({ bottom: 14 })
      }
      .width('88%')

      Blank()
      // 删除「固件升级需完整固件包，风险较高，暂未开放」：自造文案 + 标注未实现的假入口，
      // 按「杜绝空实现」一并移除；固件能力属已知边界，见审计文档。
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

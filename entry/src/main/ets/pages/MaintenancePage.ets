import { ThemeHelper } from '../utils/ThemeHelper';
import { FujiLogo } from '../components/BrandLogo';
import { FoundPrinter, PrinterDiscovery, PrinterInfo, PrinterStatus } from '../utils/PrinterDiscovery';
import { PrinterText } from '../utils/PrinterErrors';
import { NavBar } from '../components/NavBar';

/**
 * 维护页（对应原 App 的 CleanMode / PaperJam / AutoPoweroff / ColorBandRemind）。
 * 提供：状态读取、清洁、卡纸恢复、错误恢复、自动关机设置。
 */
@Component
export struct MaintenancePage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  @StorageLink('firmwareVersion') firmwareVersion: string = '';

  @State statusText: string = '点击下方按钮连接打印机';
  @State statusDetail: string = '';
  @State uncleanCount: number = -1;
  @State busy: boolean = false;
  // 与打印设置页共用同一持久化数据源（秒；0xFFFF=关闭），避免两处各存一套互不同步
  @StorageLink('autoOffSec') autoOffSec: number = 600;
  @State productId: string = '';
  @State capabilityText: string = '';

  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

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
    this.statusText = '正在读取打印机状态…';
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
      const caps = await this.discovery.getCapabilities();
      if (caps.length > 0) {
        this.capabilityText = `能力集 ${caps.length} 字节 · 机型 ${this.productId.length > 0 ? this.productId : '未知'}`;
      }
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
      this.statusText = ok ? '清洁指令已执行，等待打印机完成' : PrinterText.CONNECT;
    } finally {
      this.busy = false;
    }
  }

  async fixPaperJam(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = '正在执行卡纸恢复…';
    try {
      if (!(await this.ensureSession())) {
        return;
      }
      const ok = await this.discovery.recoverPaperJam();
      this.statusText = ok ? '卡纸恢复指令已执行' : PrinterText.CONNECT;
    } finally {
      this.busy = false;
    }
  }

  async recoverError(): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = '正在复位打印机…';
    try {
      if (!(await this.ensureSession())) {
        return;
      }
      const ok = await this.discovery.errorRecovery();
      this.statusText = ok ? '打印机已复位' : PrinterText.CONNECT;
    } finally {
      this.busy = false;
    }
  }

  async setAutoOff(seconds: number): Promise<void> {
    if (this.busy) {
      return;
    }
    this.busy = true;
    this.statusText = seconds === 0xFFFF ? '正在关闭自动关机…' : `正在设置 ${Math.round(seconds / 60)} 分钟自动关机…`;
    try {
      if (!(await this.ensureSession())) {
        return;
      }
      const ok = await this.discovery.setAutoPowerOff(seconds);
      if (ok) {
        this.autoOffSec = seconds;
        this.statusText = seconds === 0xFFFF ? '已关闭自动关机' : `已设置 ${Math.round(seconds / 60)} 分钟自动关机`;
      } else {
        this.statusText = PrinterText.CONNECT;
      }
    } finally {
      this.busy = false;
    }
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
      FujiLogo({ logoSize: 26 }).margin({ top: 16, bottom: 14 })

      NavBar({ title: '打印机维护', dark: this.dark, fontSize: 19, onBack: () => {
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
          Text(this.busy ? '处理中…' : '刷新')
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
            .onClick(() => { this.readStatus(); })
        }
        .width('100%')
        if (this.statusDetail.length > 0) {
          Text(this.statusDetail)
            .fontSize(11)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
        }
        if (this.uncleanCount >= 0) {
          Text(`距上次清洁已打印 ${this.uncleanCount} 张`)
            .fontSize(11)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
        }
        if (this.capabilityText.length > 0) {
          Text(this.capabilityText)
            .fontSize(11)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
        }
        if (this.autoOffSec >= 0) {
          Text(this.autoOffSec === 0xFFFF ? '自动关机：已关闭'
            : `自动关机：${this.autoOffSec === 1200 ? PrinterText.TWENTY_MINUTES
              : (this.autoOffSec === 3600 ? PrinterText.SIXTY_MINUTES : `${Math.round(this.autoOffSec / 60)} 分钟`)}`)
            .fontSize(11)
            .fontColor(ThemeHelper.textHint(this.dark))
            .width('100%')
        }
      }
      .width('88%')
      .padding(12)
      .backgroundColor(ThemeHelper.subtleBg(this.dark))
      .borderRadius(10)
      .margin({ bottom: 8 })

      // 源码 MainActivity:1030 clean_mode_layout → CleanModeActivity（4 步引导后才下发清洁）
      this.actionRow(PrinterText.CLEAN_MODE, '出现白线/断线时使用', '进入', () => { this.currentPage = 'cleanMode'; })
      this.actionRow('卡纸恢复', '卡纸后让打印机退出纸张', '执行', () => { this.fixPaperJam(); })
      this.actionRow('打印机复位', '清除错误状态', '执行', () => { this.recoverError(); })
      this.actionRow('内置相册浏览', '浏览打印机存储中的照片（带屏/带卡机型）', '进入', () => {
        AppStorage.setOrCreate('albumReturn', 'maintenance');
        this.currentPage = 'printerAlbum';
      })

      Column({ space: 0 }) {
        Row() {
          Text('自动关机')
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
            .onClick(() => { if (!this.busy) this.setAutoOff(1200); })
          Text(PrinterText.SIXTY_MINUTES)
            .fontSize(13)
            .fontColor(this.autoOffSec === 3600 ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
            .padding({ left: 14, right: 14, top: 6, bottom: 6 })
            .border({ width: 1, color: this.autoOffSec === 3600 ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
            .borderRadius(14)
            .onClick(() => { if (!this.busy) this.setAutoOff(3600); })
          Text('关闭')
            .fontSize(13)
            .fontColor(this.autoOffSec === 0xFFFF ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
            .padding({ left: 14, right: 14, top: 6, bottom: 6 })
            .border({ width: 1, color: this.autoOffSec === 0xFFFF ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
            .borderRadius(14)
            .onClick(() => { if (!this.busy) this.setAutoOff(0xFFFF); })
        }
        .width('100%')
        .padding({ bottom: 14 })
      }
      .width('88%')

      Blank()

      Text('固件升级需完整固件包，风险较高，暂未开放')
        .fontSize(11)
        .fontColor(ThemeHelper.textHint(this.dark))
        .margin({ bottom: 26 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

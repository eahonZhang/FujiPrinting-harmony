import { ThemeHelper } from '../utils/ThemeHelper';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { PickerHelper } from '../utils/PickerHelper';
import { NavBar } from '../components/NavBar';
import { FoundPrinter, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { PrinterText } from '../utils/PrinterErrors';

const TAG: string = 'SettingsPage';

/**
 * 打印设置（仅打印业务相关）：机型、连接、Wi-Fi 配网、自动关机、固件、内置相册、日期、富士自动修正。
 * 与业务无关的通用项（消息通知、光感、清理缓存、帮助、开源许可）已迁至 GeneralSettingsPage。
 */
@Component
export struct SettingsPage {
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('isConnected') isConnected: boolean = false;
  @StorageLink('fujiAutoFix') fujiAutoFix: boolean = false;
  @StorageLink('currentPage') currentPage: string = 'profile';
  @StorageLink('dateStampMode') dateStampMode: string = 'off';
  @StorageLink('firmwareVersion') firmwareVersion: string = '';
  /** 机型页返回来源：由 Index.onBackPress / ModelSelectPage 使用；本页机型选择为底部下拉，不跳转机型页 */
  @StorageLink('modelReturn') modelReturn: string = 'settings';
  /** 自动关机偏好：与维护页共用同一持久化数据源（秒；0xFFFF=关闭），选中后真正下发打印机 */
  @StorageLink('autoOffSec') autoOffSec: number = 600;
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }

  aboutToDisappear(): void {
    // 方案1：共享单例会话不随页面销毁断开
  }

  private pickModel(): void {
    const models: string[] = ['小俏印（一代）', '小俏印 2Pro', '小俏印 2'];
    PickerHelper.showSingle('打印机机型选择', models, models.indexOf(this.selectedModel), this.dark,
      (idx: number) => {
        if (idx >= 0 && idx < models.length) {
          this.selectedModel = models[idx];
        }
      });
  }

  private pickerPrinter(): FoundPrinter {
    return {
      name: this.selectedModel,
      address: this.printerAddress,
      port: this.printerPort,
      model: this.selectedModel,
      source: 'manual'
    };
  }

  /** 秒数转文案（0xFFFF=关闭，其余按分钟显示），与维护页同一数据源 */
  private autoOffLabel(): string {
    return this.autoOffSec === 0xFFFF ? '从不' : `${Math.round(this.autoOffSec / 60)} 分钟`;
  }

  private pickAutoOff(): void {
    const labels: string[] = ['10 分钟', '30 分钟', '60 分钟', '从不'];
    const values: number[] = [600, 1800, 3600, 0xFFFF];
    const cur: number = values.indexOf(this.autoOffSec);
    PickerHelper.showSingle('自动关机设置', labels, cur >= 0 ? cur : 0, this.dark, (idx: number) => {
      if (idx >= 0 && idx < values.length) {
        this.applyAutoOff(values[idx], labels[idx]);
      }
    });
  }

  /** 真正下发并持久化自动关机设置（async 逻辑与同步回调解耦） */
  private async applyAutoOff(seconds: number, label: string): Promise<void> {
    // 未连接打印机时只持久化偏好，提示用户连接后生效（不再假装下发成功）
    if (!this.isConnected) {
      this.autoOffSec = seconds;
      ImmersiveHelper.showToast('已保存，连接打印机后生效：' + label);
      return;
    }
    // 已连接则真正下发到打印机，成功后才更新共享数据源并持久化
    try {
      const connected: boolean = await this.discovery.openSession(this.pickerPrinter());
      const ok: boolean = connected && await this.discovery.setAutoPowerOff(seconds);
      if (ok) {
        this.autoOffSec = seconds;
        ImmersiveHelper.showToast('自动关机已设置：' + label);
      } else {
        ImmersiveHelper.showToast(PrinterText.CONNECT);
      }
    } catch (_e) {
      ImmersiveHelper.showToast(PrinterText.CONNECT);
    }
  }

  private pickDateStamp(): void {
    const opts: string[] = ['关闭', '日期', '日期 + 时间'];
    const cur: number = this.dateStampMode === 'off' ? 0 : (this.dateStampMode === 'date' ? 1 : 2);
    PickerHelper.showSingle('照片增加日期设置', opts, cur, this.dark, (idx: number) => {
      const next: string = idx === 0 ? 'off' : (idx === 1 ? 'date' : 'datetime');
      // PickerHelper 已在弹窗完全消失后(onDidDisappear)回调，此刻 UI 已稳定，
      // 直接写 @StorageLink 即可一次刷新到位，无需上层 setTimeout。
      AppStorage.setOrCreate('dateStampMode', next);
      this.dateStampMode = next;
    });
  }

  @Builder
  RowItem(label: string, sub: string, hasArrow: boolean, value: string = '') {
    Row() {
      Column({ space: 3 }) {
        Text(label)
          .fontSize(16)
          .fontWeight(FontWeight.Medium)
          .fontColor(ThemeHelper.textPrimary(this.dark))
        if (sub.length > 0) {
          Text(sub)
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
        }
      }
      .alignItems(HorizontalAlign.Start)
      .layoutWeight(1)

      if (value.length > 0) {
        Text(value)
          .fontSize(14)
          .fontColor(ThemeHelper.textHint(this.dark))
          .margin({ right: 8 })
      }
      if (hasArrow) {
        Text('›')
          .fontSize(26)
          .fontColor(ThemeHelper.textHint(this.dark))
      }
    }
    .width('100%')
    .padding({ top: 14, bottom: 14 })
    .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
  }

  build() {
    Column({ space: 0 }) {
      NavBar({ title: '打印设置', dark: this.dark, fontSize: 18, onBack: () => {
        this.currentPage = 'profile';
      } })
      .width('100%')
      .height(52)

      Scroll() {
        Column({ space: 0 }) {
          Column({ space: 0 }) {
            // 动态值行内联：@Builder 的 value/sub 参数按值传递，传入表达式时状态变化不会刷新内部 Text
            // （"设置当下没变、退出重进才变"的根因）。这里让 Text 直接读 @StorageLink，天然响应式。
            Row() {
              Column({ space: 3 }) {
                Text('打印机软件版本')
                  .fontSize(16)
                  .fontWeight(FontWeight.Medium)
                  .fontColor(ThemeHelper.textPrimary(this.dark))
                Text(this.isConnected ? (this.firmwareVersion.length > 0 ? this.firmwareVersion : '已连接') : '未连接打印机')
                  .fontSize(13)
                  .fontColor(ThemeHelper.accent(this.dark))
              }
              .alignItems(HorizontalAlign.Start)
              .layoutWeight(1)
            }
            .width('100%')
            .padding({ top: 14, bottom: 14 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
            Row() {
              Column({ space: 3 }) {
                Text('打印机机型选择')
                  .fontSize(16)
                  .fontWeight(FontWeight.Medium)
                  .fontColor(ThemeHelper.textPrimary(this.dark))
              }
              .alignItems(HorizontalAlign.Start)
              .layoutWeight(1)
              Text(this.selectedModel)
                .fontSize(14)
                .fontColor(ThemeHelper.textHint(this.dark))
                .margin({ right: 8 })
              Text('›').fontSize(26).fontColor(ThemeHelper.textHint(this.dark))
            }
            .width('100%')
            .padding({ top: 14, bottom: 14 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
            .onClick(() => { this.pickModel(); })
            Row() {
              this.RowItem('连接打印机', '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'connect'; })
            Row() {
              // 入口文案逐字取自源码 strings.xml：wifi_settings / router_settings
              this.RowItem(PrinterText.WIFI_SETTINGS, '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'wifi'; })
            Row() {
              this.RowItem(PrinterText.ROUTER_SETTINGS, '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'wifiRouter'; })
            Row() {
              Column({ space: 3 }) {
                Text('自动关机设置')
                  .fontSize(16)
                  .fontWeight(FontWeight.Medium)
                  .fontColor(ThemeHelper.textPrimary(this.dark))
              }
              .alignItems(HorizontalAlign.Start)
              .layoutWeight(1)
              Text(this.autoOffLabel())
                .fontSize(14)
                .fontColor(ThemeHelper.textHint(this.dark))
                .margin({ right: 8 })
              Text('›').fontSize(26).fontColor(ThemeHelper.textHint(this.dark))
            }
            .width('100%')
            .padding({ top: 14, bottom: 14 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
            .onClick(() => { this.pickAutoOff(); })
            Row() {
              this.RowItem('打印机固件更新', '需官方固件包，暂未开放', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'maintenance'; })
            Row() {
              this.RowItem('打印机内置相册', '浏览打印机存储中的照片', true)
            }
            .width('100%')
            .onClick(() => {
              AppStorage.setOrCreate('albumReturn', 'settings');
              this.currentPage = 'printerAlbum';
            })

            // 照片日期设置（底部滚轮选择器）：动态值内联，Text 直接读 @StorageLink 保证即时刷新
            Row() {
              Column({ space: 3 }) {
                Text('照片增加日期设置')
                  .fontSize(16)
                  .fontWeight(FontWeight.Medium)
                  .fontColor(ThemeHelper.textPrimary(this.dark))
              }
              .alignItems(HorizontalAlign.Start)
              .layoutWeight(1)
              Text(this.dateStampMode === 'off' ? '关闭' : (this.dateStampMode === 'date' ? '日期' : '日期+时间'))
                .fontSize(14)
                .fontColor(ThemeHelper.textHint(this.dark))
                .margin({ right: 8 })
              Text('›').fontSize(26).fontColor(ThemeHelper.textHint(this.dark))
            }
            .width('100%')
            .padding({ top: 14, bottom: 14 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
            .onClick(() => { this.pickDateStamp(); })

            // 开关项：富士自动修正（打印画质业务）
            Row() {
              Text('富士自动修正功能')
                .fontSize(16)
                .fontWeight(FontWeight.Medium)
                .fontColor(ThemeHelper.textPrimary(this.dark))
                .layoutWeight(1)
              Toggle({ type: ToggleType.Switch, isOn: this.fujiAutoFix })
                .selectedColor(ThemeHelper.accent(this.dark))
                .onChange((isOn: boolean) => { this.fujiAutoFix = isOn; })
            }
            .width('100%')
            .padding({ top: 10, bottom: 10 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
          }
          .width('100%')
          .padding({ left: 20, right: 20 })
        }
        .width('100%')
      }
      .scrollable(ScrollDirection.Vertical)
      .edgeEffect(EdgeEffect.Spring, { alwaysEnabled: true })
      .layoutWeight(1)
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`theme_v${this.themeTick}`)
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

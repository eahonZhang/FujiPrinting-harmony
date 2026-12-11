import { ThemeHelper } from '../utils/ThemeHelper';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { PickerHelper } from '../utils/PickerHelper';
import { NavBar } from '../components/NavBar';
import { FoundPrinter, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { PrinterText } from '../utils/PrinterErrors';
import { fileIo } from '@kit.CoreFileKit';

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
  @State showClearDialog: boolean = false;   // MainActivity.cleanCacheDialog
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }

  /** 源码 MainActivity:1366-1392 cleanCacheDialog：toast7 询问，toast4(是) 清 DataCleanManager.clearAllCache */
  private clearCache(): void {
    this.showClearDialog = false;
    try {
      const dir: string = getContext(this).cacheDir;
      const f = fileIo.listFileSync(dir);
      for (const name of f) {
        try {
          fileIo.unlinkSync(`${dir}/${name}`);
        } catch (_e) {
          // 源码 DataCleanManager 只清可清的缓存文件，不可清的跳过
        }
      }
    } catch (_e) {
      // 清缓存失败不抛提示（源码无对应文案）
    }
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
    if (this.autoOffSec === 0xFFFF) return '从不';
    if (this.autoOffSec === 1200) return PrinterText.TWENTY_MINUTES;
    if (this.autoOffSec === 3600) return PrinterText.SIXTY_MINUTES;
    return `${Math.round(this.autoOffSec / 60)} 分钟`;
  }

  private pickAutoOff(): void {
    // 源码 AutoPoweroffSetting / AutoPoweroffSetting2 只有 twenty_minutes(20分钟) 与
    // sixty_minutes(60分钟) 两个互斥开关 + confirm；activity_auto_poweroff_setting.xml 另有 toast76(关闭)。
    const labels: string[] = [PrinterText.TWENTY_MINUTES, PrinterText.SIXTY_MINUTES, '从不'];
    const values: number[] = [1200, 3600, 0xFFFF];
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
          .fontSize(15)
          .fontWeight(FontWeight.Medium)
          .fontColor(ThemeHelper.textPrimary(this.dark))
          // 源码菜单项含「路由器模式(Infra Mode)设置」等长文案：用限行+省略在布局层解决挤压，
          // 不改文案、不截短资源值（wifi_mode_settings / router_mode_settings 逐字保留）
          .width('100%')
          .maxLines(2)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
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
              // 源码 MainActivity:1186 switch_printer_layout → PrinterWifiJumpActivity（跳系统 Wi-Fi 设置）
              this.RowItem(PrinterText.SWITCH_PRINTER, '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'wifiJump'; })
            Row() {
              // AddPrinterActivity（AndroidManifest.xml:98 声明的 Wi-Fi 列表添加/切换打印机页）
              this.RowItem(PrinterText.ADD_PRINTER, '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'addPrinter'; })
            Row() {
              // 菜单项文案逐字取自源码 strings.xml:657 wifi_mode_settings
              this.RowItem(PrinterText.WIFI_MODE_SETTINGS, '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'wifi'; })
            Row() {
              // 菜单项文案逐字取自源码 strings.xml:447 router_mode_settings
              this.RowItem(PrinterText.ROUTER_MODE_SETTINGS, '', true)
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

            // 源码 MainActivity:1016 add_date_setting_layout → AddDateActivity；
            // 日期格式/位置/颜色在该页设置，打印确认页的 add_date_button 才负责水印开关。
            Row() {
              this.RowItem(PrinterText.ADD_DATE_SETTING, '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'addDate'; })
            // 源码 :1143 ribbon_reminding_layout → ColorBandRemindActivity
            Row() {
              this.RowItem(PrinterText.RIBBON_REMINDING, '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'colorBand'; })
            // 源码 :1030 clean_mode_layout → CleanModeActivity（未连接时 toast6）
            Row() {
              this.RowItem(PrinterText.CLEAN_MODE, '', true)
            }
            .width('100%')
            .onClick(() => {
              if (!this.isConnected) {
                ImmersiveHelper.showToast(PrinterText.TOAST6_CONNECT_FIRST);
                return;
              }
              this.currentPage = 'cleanMode';
            })
            // 源码 :1300 update_layout_roll → 固件降级（鸿蒙维护页标注"需官方固件包，暂未开放"）
            Row() {
              this.RowItem(PrinterText.UPDATE_FIRMWARE_ROLL, '需官方固件包，暂未开放', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'maintenance'; })
            // 源码 :1077 help_layout → WebviewActivity(info_cn.html)，标题 help
            Row() {
              this.RowItem(PrinterText.HELP, '', true)
            }
            .width('100%')
            .onClick(() => {
              AppStorage.setOrCreate('webDocKey', 'help');
              AppStorage.setOrCreate('webReturn', 'settings');
              this.currentPage = 'web';
            })
            // 源码 :1038 clear_cache → cleanCacheDialog()（toast7 / toast4 / toast5）
            Row() {
              this.RowItem(PrinterText.CLEAR_CACHE, '', true)
            }
            .width('100%')
            .onClick(() => { this.showClearDialog = true; })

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

      // 清理缓存确认对话框（MainActivity:1366-1392 / toast7 / toast4 / toast5）
      if (this.showClearDialog) {
        Column() {
          Column({ space: 10 }) {
            Text(PrinterText.TOAST7_CLEAR_CACHE)
              .fontSize(15)
              .fontColor(ThemeHelper.textPrimary(this.dark))
            Row({ space: 10 }) {
              Button(PrinterText.TOAST5_NO)
                .fontSize(14).layoutWeight(1).height(40)
                .backgroundColor(ThemeHelper.cardBg(this.dark))
                .fontColor(ThemeHelper.textSecondary(this.dark))
                .onClick(() => { this.showClearDialog = false; })
              Button(PrinterText.TOAST4_YES)
                .fontSize(14).layoutWeight(1).height(40)
                .backgroundColor(ThemeHelper.accent(this.dark))
                .onClick(() => { this.clearCache(); })
            }.width('100%')
          }
          .width('80%')
          .padding(16)
          .backgroundColor(ThemeHelper.cardBg(this.dark))
          .borderRadius(10)
        }
        .width('100%')
        .height('100%')
        .backgroundColor('#80000000')
        .justifyContent(FlexAlign.Center)
        .position({ x: 0, y: 0 })
        .zIndex(30)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`theme_v${this.themeTick}`)
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

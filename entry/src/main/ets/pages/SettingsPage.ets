import { ThemeHelper } from '../utils/ThemeHelper';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { PickerHelper } from '../utils/PickerHelper';
import { NavBar } from '../components/NavBar';
import { FoundPrinter, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { PrinterText } from '../utils/PrinterErrors';
import { I2Switch } from '../utils/I2Switch';
import { fileIo } from '@kit.CoreFileKit';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

const TAG: string = 'SettingsPage';

/**
 * 打印设置（仅打印业务相关）：严格对齐 activity_printer_settings.xml 的 16 个可见菜单项。
 * 与业务无关的通用项（消息通知、光感、清理缓存、帮助、开源许可）已迁至 GeneralSettingsPage。
 *
 * 源码入口级连接门槛（MainActivity.onClick）：未连接一律 Toast(toast6)「请先连接打印机」+ return，
 * 根本不进设置页 —— 覆盖 auto_power_off_layout:1019 / clean_mode_layout:1030 /
 * wifi_setting_layout:1207 / router_setting_layout(仅一代):1151 / ribbon_reminding_layout:1143。
 * 源码不存在「先持久化、连接后再补发」机制；add_date_setting_layout:1016 等纯本地项无门槛。
 *
 * 移除的臆造入口（源码设置菜单无对应 id）：「添加打印机」「打印机内置相册」；
 * 按 visibility="gone" 隐藏：「剩余色带提醒设置」「打印机固件降级」；
 * 按「杜绝空实现」移除：「打印机固件更新」（源码 startUpdateDialog 依赖官方固件包，鸿蒙无法完成）。
 */
@Component
export struct SettingsPage {
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('isConnected') isConnected: boolean = false;
  /** 源码 i2_layout 的 i2_switch = I2SharedPreference.masterSwitch（总开关），
   *  不再另设 fujiAutoFix 数据源；setMaster 同步 5 套 classType 开关。 */
  @StorageLink('masterSwitch') masterSwitch: boolean = false;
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
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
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
    PickerHelper.showSingle(PrinterText.PRINTER_CHOOSE, models, models.indexOf(this.selectedModel), this.dark,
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

  /** 源码 MainActivity.onClick 的入口级硬拦截：未连接弹 toast6 并 return，不进页面、不落盘待生效值。 */
  private requireConnected(): boolean {
    if (!this.isConnected) {
      ImmersiveHelper.showToast(PrinterText.TOAST6_CONNECT_FIRST);
      return false;
    }
    return true;
  }

  /** 卡纸恢复：源码 CleanModeActivity 的 recovery() 链；维护页功能上移到设置页 */
  private async fixPaperJam(): Promise<void> {
    if (!this.requireConnected()) { return; }
    ImmersiveHelper.showToast(PrinterText.JAMPAPER_DOING);
    try {
      if (!(await this.discovery.openSession(this.pickerPrinter()))) {
        ImmersiveHelper.showToast(PrinterText.CONNECT);
        return;
      }
      const ok = await this.discovery.recoverPaperJam();
      ImmersiveHelper.showToast(ok ? PrinterText.JAMPAPER_DONE : PrinterText.CONNECT);
    } catch (_e) {
      ImmersiveHelper.showToast(PrinterText.CONNECT);
    }
  }

  /** 错误重置：源码 CleanModeActivity/PintActivity 的 errorRecovery() 链 */
  private async recoverError(): Promise<void> {
    if (!this.requireConnected()) { return; }
    ImmersiveHelper.showToast(PrinterText.PLEASE_WAIT);
    try {
      if (!(await this.discovery.openSession(this.pickerPrinter()))) {
        ImmersiveHelper.showToast(PrinterText.CONNECT);
        return;
      }
      const ok = await this.discovery.errorRecovery();
      ImmersiveHelper.showToast(ok ? PrinterText.ERROR_PRINTER_CHECKED : PrinterText.CONNECT);
    } catch (_e) {
      ImmersiveHelper.showToast(PrinterText.CONNECT);
    }
  }

  /** 源码 router_setting_layout:1151-1163 仅一代机(printerType==1)要求 isConnecting，2Pro 走 BLE 配网不拦。 */
  private isGen1(): boolean {
    return this.selectedModel.includes('一代');
  }

  /** 秒数转文案（0xFFFF=关闭，其余按分钟显示），与维护页同一数据源 */
  private autoOffLabel(): string {
    // 源码只有 20分钟/60分钟/关闭 三态；autoOffSec 仅由已成功下发的值写入，不展示自造档位。
    if (this.autoOffSec === 0xFFFF) return PrinterText.AUTO_OFF_OFF;
    if (this.autoOffSec === 1200) return PrinterText.TWENTY_MINUTES;
    if (this.autoOffSec === 3600) return PrinterText.SIXTY_MINUTES;
    return PrinterText.AUTO_OFF_OFF;
  }

  private pickAutoOff(): void {
    // 源码 MainActivity:1019-1028 未连接直接 toast6 并 return，不弹设置弹窗、不产生待下发值。
    if (!this.requireConnected()) {
      return;
    }
    // 源码 AutoPoweroffSetting / AutoPoweroffSetting2 只有 twenty_minutes(20分钟) 与
    // sixty_minutes(60分钟) 两个互斥开关 + confirm；activity_auto_poweroff_setting.xml 另有「关闭」。
    const labels: string[] = [PrinterText.TWENTY_MINUTES, PrinterText.SIXTY_MINUTES, PrinterText.AUTO_OFF_OFF];
    const values: number[] = [1200, 3600, 0xFFFF];
    const cur: number = values.indexOf(this.autoOffSec);
    PickerHelper.showSingle(PrinterText.AUTO_POWER_OFF, labels, cur >= 0 ? cur : 0, this.dark, (idx: number) => {
      if (idx >= 0 && idx < values.length) {
        void this.applyAutoOff(values[idx]);
      }
    });
  }

  /** 源码 AutoPoweroffSetting:175 确认时 setAutoPowerOffTime(...) 即时下发；
   *  成功 toast43「设置完成」、未连接 toast42、失败 PRINTER_II_SETSLEEPTIME_FAILURE。 */
  private async applyAutoOff(seconds: number): Promise<void> {
    try {
      const connected: boolean = await this.discovery.openSession(this.pickerPrinter());
      if (!connected) {
        ImmersiveHelper.showToast(PrinterText.TOAST42_CONNECT_THEN_SET);
        return;
      }
      const ok: boolean = await this.discovery.setAutoPowerOff(seconds);
      if (ok) {
        this.autoOffSec = seconds;
        ImmersiveHelper.showToast(PrinterText.TOAST43_SETTING_DONE);
      } else {
        ImmersiveHelper.showToast(PrinterText.SET_SLEEPTIME_FAILURE);
      }
    } catch (_e) {
      ImmersiveHelper.showToast(PrinterText.SET_SLEEPTIME_FAILURE);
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
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({ title: PrinterText.PRINTER_SETTINGS, dark: this.dark, fontSize: 18, onBack: () => {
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
                Text(PrinterText.PRINTER_VERSION)
                  .fontSize(16)
                  .fontWeight(FontWeight.Medium)
                  .fontColor(ThemeHelper.textPrimary(this.dark))
                Text(this.isConnected
                  ? (this.firmwareVersion.length > 0 ? this.firmwareVersion : PrinterText.PRINTER_CONNECTION_STATE_ON)
                  : PrinterText.PRINTER_CONNECTION_STATE_OFF)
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
                Text(PrinterText.PRINTER_CHOOSE)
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
            // 移除臆造入口「添加打印机」：activity_printer_settings.xml 无对应菜单 id，
            // 源码 AddPrinterActivity 亦无任何 startActivity 调用点（不可达 Activity）。
            Row() {
              // 菜单项文案逐字取自源码 strings.xml:657 wifi_mode_settings
              this.RowItem(PrinterText.WIFI_MODE_SETTINGS, '', true)
            }
            .width('100%')
            .onClick(() => {
              // 源码 MainActivity:1207-1211 wifi_setting_layout 未连接 toast6 硬拦截
              if (!this.requireConnected()) { return; }
              this.currentPage = 'wifi';
            })
            Row() {
              // 菜单项文案逐字取自源码 strings.xml:447 router_mode_settings
              this.RowItem(PrinterText.ROUTER_MODE_SETTINGS, '', true)
            }
            .width('100%')
            .onClick(() => {
              // 源码 :1151-1163 仅一代机(printerType==1)要求 isConnecting；2Pro 走 BLE 配网不拦
              if (this.isGen1() && !this.requireConnected()) { return; }
              this.currentPage = 'wifiRouter';
            })
            Row() {
              Column({ space: 3 }) {
                Text(PrinterText.AUTO_POWER_OFF)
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
            // 移除两个入口（杜绝空实现 / 臆造入口）：
            // - 「打印机固件更新」：源码 update_layout:1270 走 startUpdateDialog，依赖官方签名固件包，
            //   鸿蒙无法完成；保留可点入口即为空实现，故不显示（亦不再用自造的「暂未开放」文案）。
            // - 「打印机内置相册」：activity_printer_settings.xml 无对应菜单 id，属臆造入口。
            // - 「打印机固件降级」update_layout_roll 源码 visibility=gone，同样不显示。

            // 源码 MainActivity:1016 add_date_setting_layout → AddDateActivity（无连接门槛，纯本地）；
            // 日期格式/位置/颜色在该页设置，打印确认页的 add_date_button 才负责水印开关。
            Row() {
              this.RowItem(PrinterText.ADD_DATE_SETTING, '', true)
            }
            .width('100%')
            .onClick(() => { this.currentPage = 'addDate'; })
            // 卡纸恢复 / 错误重置：源码属 CleanMode 与打印错误流程，无独立维护页入口。
            // 按源码精神把这两项直接做成设置页动作项（不再经不可达的 MaintenancePage）。
            Row() {
              this.RowItem(PrinterText.PAPER_JAM_TITLE, '', true)
            }
            .width('100%')
            .onClick(() => { void this.fixPaperJam(); })
            Row() {
              this.RowItem(PrinterText.RESET, '', true)
            }
            .width('100%')
            .onClick(() => { void this.recoverError(); })
            // 隐藏「剩余色带提醒设置」：activity_printer_settings.xml:37 ribbon_reminding_layout
            // android:visibility="gone"，且 MainActivity 全文无 setVisibility(0) → 源码恒隐藏。
            // ColorBandRemindActivity 作为不可达但完整实现的本地页保留，不再提供菜单入口。
            // 源码 :1030 clean_mode_layout → CleanModeActivity（未连接时 toast6）
            Row() {
              this.RowItem(PrinterText.CLEAN_MODE, '', true)
            }
            .width('100%')
            .onClick(() => {
              if (!this.requireConnected()) { return; }
              this.currentPage = 'cleanMode';
            })
            // 隐藏「打印机固件降级」：update_layout_roll 源码 visibility="gone"（:46），
            // 仅在二代机+需降级时由 :805-809 置可见；鸿蒙无固件包，永不满足显示条件。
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

            // 源码 i2_layout / i2_switch = I2SharedPreference.masterSwitch 总开关。
            // 统一到 I2Switch.setMaster：同步 5 套 classType 开关并落盘，不再维护 fujiAutoFix 第二数据源。
            Row() {
              Text(PrinterText.I2_SETTING_TITLE)
                .fontSize(16)
                .fontWeight(FontWeight.Medium)
                .fontColor(ThemeHelper.textPrimary(this.dark))
                .layoutWeight(1)
              Toggle({ type: ToggleType.Switch, isOn: this.masterSwitch })
                .selectedColor(ThemeHelper.accent(this.dark))
                .onChange((isOn: boolean) => { I2Switch.setMaster(isOn); })
            }
            .width('100%')
            .padding({ top: 10, bottom: 10 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
          }
          .width('calc(100% - 32vp)')
          .padding({ left: 14, right: 14, top: 6, bottom: 6 })
          .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
          .backdropBlur(LightStyle.blurRadius(this.lightLevel))
          .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
          .borderRadius(20)
          .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 8 })
          .margin({ left: 16, right: 16, top: 12, bottom: 24 })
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

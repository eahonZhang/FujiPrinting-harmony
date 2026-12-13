import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 剩余色带提醒设置页 —— 严格对齐安卓 ColorBandRemindActivity（102 行）。
 *
 * 源码依据（逐条核对）：
 * - :31 topTitle = R.string.ribbon_reminding_title（剩余色带提醒设置）；
 * - :37-40 colorBandNumber = FunctionConstant.currentPrinter==1 ? 60 : 40
 *   （FunctionConstant.ColorBandNumber=60 / ColorBandNumber2=40）；鸿蒙以 selectedModel 一代/其他分流；
 * - :41-45 isSavePictureNumButton 读 local.getColorBandRemine()；
 * - :46 printerNumber.setText(MainActivity.serialNumber)；
 * - :48-58 printedPhotosNumber = local.getPrintedPhotosNumber()；
 *   alreadyPrinted = N + sheet(张)；leftoverPrinted = (colorBandNumber - N) + sheet；
 *   剩余 <= 10 时 leftoverPrintedRemind 可见；
 * - :60-64 isGone 区随开关显隐；
 * - :65-76 开关变化写 local.setColorBandRemine；
 * - :77-89 returnToZero：setPrintedPhotosNumber(0)、alreadyPrinted="0张"、
 *   leftoverPrinted=colorBandNumber+sheet、Toast(resetting_success)；
 * - activity_save_number_pictures.xml 文案：already_printedt / leftover_printeds / printer_numbert /
 *   is_save_photos_num / is_save_photos_desc2 / leftover_printed_remind / return_to_zerot / return_to_zero。
 *
 * 鸿蒙：printedPhotosNumber 与 colorBandRemind 走 SettingsStore 持久化；
 * 序列号严格对齐源码 :46 —— 直接显示连接时缓存的 MainActivity.serialNumber
 * （鸿蒙由 ConnectPrinterPage.afterConnected → getPrinterInfo() 写入 AppStorage('printerSerial')），
 * 本页不再发起任何协议请求。
 *
 * 注意：activity_printer_settings.xml:37 ribbon_reminding_layout 为 visibility="gone" 且
 * MainActivity 无 setVisibility(0)，故源码中该页无可见入口；SettingsPage 已移除菜单项，
 * 本页作为「不可达但完整实现」的本地页保留，不臆造入口。
 */
@Component
export struct ColorBandRemindPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'colorBand';
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('printedPhotosNumber') printedPhotosNumber: number = 0;
  @StorageLink('colorBandRemind') colorBandRemind: boolean = false;
  /** 源码 :46 显示 MainActivity.serialNumber（连接时缓存），本页不发协议 */
  @StorageLink('printerSerial') serial: string = '';
  @State toast: string = '';

  /** 源码 :37-40 */
  private bandNumber(): number {
    return this.selectedModel.includes('一代') ? 60 : 40;
  }

  /** 源码 :77-89 returnToZero */
  private returnToZero(): void {
    this.printedPhotosNumber = 0;
    this.toast = PrinterText.RESETTING_SUCCESS;
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.RIBBON_REMINDING_TITLE,
        dark: this.dark,
        fontSize: 17,
        onBack: () => { this.currentPage = 'settings'; }
      })
      Scroll() {
        Column({ space: 12 }) {
          // is_save_photos_num + 开关
          Row() {
            Text(PrinterText.IS_SAVE_PHOTOS_NUM)
              .fontSize(15)
              .fontColor(ThemeHelper.textPrimary(this.dark))
              .layoutWeight(1)
              .maxLines(2)
            Toggle({ type: ToggleType.Switch, isOn: this.colorBandRemind })
              .selectedColor(ThemeHelper.accent(this.dark))
              .onChange((on: boolean) => { this.colorBandRemind = on; })
          }.width('100%')

          if (this.colorBandRemind) {
            // 源码 isGone 区：开关打开才显示统计
            Column({ space: 10 }) {
              Text(`${PrinterText.PRINTER_NUMBER}${this.serial}`)
                .fontSize(14)
                .fontColor(ThemeHelper.textPrimary(this.dark))
                .width('100%')
                .maxLines(1)
                .textOverflow({ overflow: TextOverflow.Ellipsis })
              Row() {
                Text(PrinterText.ALREADY_PRINTED).fontSize(14).fontColor(ThemeHelper.textSecondary(this.dark))
                Text(`${this.printedPhotosNumber}${PrinterText.SHEET}`)
                  .fontSize(14).fontColor(ThemeHelper.textPrimary(this.dark))
              }.width('100%')
              Row() {
                Text(PrinterText.LEFTOVER_PRINTED).fontSize(14).fontColor(ThemeHelper.textSecondary(this.dark))
                Text(`${this.bandNumber() - this.printedPhotosNumber}${PrinterText.SHEET}`)
                  .fontSize(14).fontColor(ThemeHelper.textPrimary(this.dark))
                if (this.bandNumber() - this.printedPhotosNumber <= 10) {
                  Text(PrinterText.LEFTOVER_PRINTED_REMIND)
                    .fontSize(12).fontColor(ThemeHelper.accent(this.dark)).margin({ left: 8 })
                }
              }.width('100%')
              Text(PrinterText.IS_SAVE_PHOTOS_DESC2)
                .fontSize(12)
                .fontColor(ThemeHelper.textHint(this.dark))
                .width('100%')
              Text(PrinterText.RETURN_TO_ZERO_TIP)
                .fontSize(12)
                .fontColor(ThemeHelper.textHint(this.dark))
                .width('100%')
              Button(PrinterText.RETURN_TO_ZERO)
                .fontSize(14)
                .height(36)
                .backgroundColor(ThemeHelper.accent(this.dark))
                .clickEffect(LightStyle.clickEffect())
                .onClick(() => { this.returnToZero(); })
            }
            .width('100%')
            .padding(12)
            .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
            .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
            .borderRadius(14)
            .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 4 })
          }

          if (this.toast.length > 0) {
            Text(this.toast).fontSize(13).fontColor(ThemeHelper.accent(this.dark)).width('100%')
          }
        }
        .width('calc(100% - 32vp)')
        .padding(16)
        .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
        .backdropBlur(LightStyle.blurRadius(this.lightLevel))
        .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
        .borderRadius(20)
        .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 8 })
        .margin({ left: 16, right: 16, top: 12 })
      }
      .layoutWeight(1)
      .width('100%')
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`cb_v${this.themeTick}`)
  }
}

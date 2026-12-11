import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { PrinterDiscovery, PrinterInfo } from '../utils/PrinterDiscovery';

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
 * 序列号复用 Get_Printer_Info_Request（:885 getPrinterInfo）读取，字段边界属已标注边界。
 */
@Component
export struct ColorBandRemindPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'colorBand';
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('printedPhotosNumber') printedPhotosNumber: number = 0;
  @StorageLink('colorBandRemind') colorBandRemind: boolean = false;
  @State serial: string = '';
  @State toast: string = '';
  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  /** 源码 :37-40 */
  private bandNumber(): number {
    return this.selectedModel.includes('一代') ? 60 : 40;
  }

  aboutToAppear(): void {
    void this.readSerial();
  }

  private async readSerial(): Promise<void> {
    const info: PrinterInfo = await this.discovery.getPrinterInfo();
    if (info.ok) {
      this.serial = info.serial;
    }
  }

  /** 源码 :77-89 returnToZero */
  private returnToZero(): void {
    this.printedPhotosNumber = 0;
    this.toast = PrinterText.RESETTING_SUCCESS;
  }

  build() {
    Column({ space: 0 }) {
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
                .onClick(() => { this.returnToZero(); })
            }
            .width('100%')
            .padding(12)
            .backgroundColor(ThemeHelper.cardBg(this.dark))
            .borderRadius(8)
          }

          if (this.toast.length > 0) {
            Text(this.toast).fontSize(13).fontColor(ThemeHelper.accent(this.dark)).width('100%')
          }
        }
        .width('100%')
        .padding(16)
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

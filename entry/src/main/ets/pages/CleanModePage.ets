import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { PrinterDiscovery } from '../utils/PrinterDiscovery';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 清洁模式 4 步引导页 —— 严格对齐安卓 CleanModeActivity（264 行）。
 *
 * 源码依据（逐条核对）：
 * - :46 topTitle = R.string.clean_mode；:54 next → CleanStep()；:60 previous → PreviousStep()；
 * - CleanStep(:77-118)：step1→2→3→4 依次切 cleanStep1..4 可见性，previous 从 step2 起可见；
 *   step4 点 next 进入 step5：next.setEnabled(false)、cleanText=clean_processing、
 *   step4Process 可见、mPHPrinterManager.restart() + cleanPrinter(false, cleanCallBack)；
 * - PreviousStep(:121-150)：step2→1、step3→2、step4/5→3，并把 next 文案恢复 next_step、cleanText 清空；
 * - CleanCallBack.onErrorResponse(:206-226)：NEED_COVER_OPEN_FOR_CLEAN_MODE →
 *   CLEAN_ERROR_COVER_NOT_OPEN + "\n" + click_ok_retry；next 文案 determine 且重新可用；recovery()；
 * - CleanCallBack.onCleanDone(:239-247)：cleanText=complete、Toast(toast44)、mBackClick → 回主页；
 * - activity_clean_mode.xml：previous(previous_step) / next(next_step) 两个等权按钮、
 *   clean_bar 进度、clean_end_text(clean_end)、step1~4 及 step1_content~step4_content。
 *
 * 鸿蒙下发复用 PrinterDiscovery.runCleanMode()（源码 cleanPrinter 的等价命令），
 * 失败时按源码走 recoverError()（recovery）。
 */
@Component
export struct CleanModePage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'cleanMode';
  @State step: number = 1;                 // 源码 step（1..5）
  @State statusText: string = '';
  @State finished: boolean = false;        // isCleanFinished
  @State errorMode: boolean = false;       // onErrorResponse 分支
  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();

  private readonly titles: string[] = [PrinterText.STEP1, PrinterText.STEP2, PrinterText.STEP3, PrinterText.STEP4];
  private readonly contents: string[] = [PrinterText.STEP1_CONTENT, PrinterText.STEP2_CONTENT,
    PrinterText.STEP3_CONTENT, PrinterText.STEP4_CONTENT];

  /** 源码 CleanStep() */
  private async next(): Promise<void> {
    if (this.step < 4) {
      this.step = this.step + 1;
      this.statusText = '';
      return;
    }
    if (this.errorMode) {
      // 源码 onErrorResponse 后 next 文案为 determine，点击恢复并回退到 step3
      this.errorMode = false;
      this.step = 3;
      this.statusText = '';
      return;
    }
    // step4 → step5：下发清洁命令
    this.step = 5;
    this.statusText = PrinterText.CLEAN_PROCESSING;
    try {
      const ok = await this.discovery.runCleanMode();
      if (ok) {
        // onCleanDone：complete + toast44，然后 mBackClick 回主页
        // 跳页后 statusText 随页面销毁看不到，改用光感 Toast 让"清洁完成"可见且自动消失
        this.finished = true;
        ImmersiveHelper.showToast(PrinterText.TOAST44_CLEAN_DONE);
        this.currentPage = 'home';
      } else {
        // onErrorResponse：cover not open 文案 + click_ok_retry + determine
        this.finished = true;
        this.errorMode = true;
        this.statusText = `${PrinterText.CLEAN_ERROR_COVER_NOT_OPEN}\n${PrinterText.CLICK_OK_RETRY}`;
        await this.discovery.errorRecovery();
      }
    } catch (e) {
      this.finished = true;
      this.errorMode = true;
      this.statusText = `${PrinterText.CLEAN_ERROR_COVER_NOT_OPEN}\n${PrinterText.CLICK_OK_RETRY}`;
    }
  }

  /** 源码 PreviousStep() */
  private previous(): void {
    if (this.step === 2) this.step = 1;
    else if (this.step === 3) this.step = 2;
    else if (this.step === 4 || this.step === 5) this.step = 3;
    this.errorMode = false;
    this.statusText = '';
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: PrinterText.CLEAN_MODE,
        dark: this.dark,
        fontSize: 18,
        onBack: () => {
          // 源码 CleanModeActivity.mBackClick（:152-159）→ startActivity(MainActivity) 回主页；
          // 与系统返回键 handleBack 的 cleanMode 分支一致。
          this.currentPage = 'home';
        }
      })

      Column() {
        if (this.step <= 4) {
          Text(this.titles[this.step - 1])
            .fontSize(20)
            .fontColor(ThemeHelper.textPrimary(this.dark))
            .width('100%')
          Text(this.contents[this.step - 1])
            .fontSize(16)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .width('100%')
            .margin({ top: 12 })
            .lineHeight(24)
        } else {
          Text(PrinterText.CLEAN_END)
            .fontSize(16)
            .fontColor(ThemeHelper.textPrimary(this.dark))
            .width('100%')
        }
        if (this.statusText.length > 0) {
          Text(this.statusText)
            .fontSize(15)
            .fontColor(this.errorMode ? '#D32F2F' : ThemeHelper.accent(this.dark))
            .width('100%')
            .margin({ top: 20 })
        }
      }
      .layoutWeight(1)
      .width('100%')
      .padding(20)
      .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
      .backdropBlur(LightStyle.blurRadius(this.lightLevel))
      .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
      .borderRadius(18)
      .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 6 })

      // 源码 previous / next 两个等权按钮（activity_clean_mode.xml:6-7）
      Row({ space: 8 }) {
        if (this.step >= 2) {
          Button(PrinterText.PREVIOUS_STEP)
            .fontSize(16)
            .layoutWeight(1)
            .height(45)
            .backgroundColor(ThemeHelper.accent(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.previous(); })
        }
        Button(this.errorMode ? PrinterText.DETERMINE : PrinterText.NEXT_STEP)
          .fontSize(16)
          .layoutWeight(1)
          .height(45)
          .backgroundColor(ThemeHelper.accent(this.dark))
          .enabled(this.step !== 5 || this.errorMode)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { void this.next(); })
      }
      .width('100%')
      .padding({ left: 12, right: 12, bottom: 20 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`cm_v${this.themeTick}`)
  }
}

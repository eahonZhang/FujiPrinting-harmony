import { FujiLogo, PrinciaoLogo } from '../components/BrandLogo';
import { ModeIcon } from '../components/PrintModeIcon';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 功能主页：还原安卓 MainActivity/FragmentMainNew3（纸张尺寸 + 四种打印模式 + 连接状态）。
 * 左上角菜单已迁到「我的 → 通用设置」。
 *
 * 纸张尺寸只读依据：源码 fragment_main_new3.xml:7-11 的 txt_paper_size_3/6 是纯 TextView
 * （无 click），MainActivity.resetViewByPaperSize(911-940) 仅按 getDeviceInfo().getPaper_size()
 * 返回的 4x6/3x3 设置高亮，用户不可点选；一代/二代机隐藏，仅 2pro 显示。
 * 鸿蒙协议层当前恒为 4x6（PrinterDiscovery.bMSize=1），故此处只读展示、不提供点击切换。
 *
 * 打印入口依据：当前主页布局 activity_main.xml:5 include fragment_main_new3，
 * 其中仅 general/puzzle/document/stencil 四个入口（rapid_printing 不在 new3 中，
 * 仅旧版 fragment_main/new/new2 有，MainActivity 的对应 onClick 为残留死代码），
 * 故鸿蒙保持四个入口与源码当前版本一致，不臆造快速打印入口。
 */
@Component
export struct HomePage {
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('isConnected') isConnected: boolean = false;
  @StorageLink('paperSize') paperSize: string = '6英寸';
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  // ThemeStore 切换主题 / 系统配置变化时写此 key，@StorageLink 触发本页立即重绘。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  /** 源码 MainActivity:1195 top_help 用 flag 切换 mainFragmentLayout / mainHelpLayout 显隐 */
  @State showHelp: boolean = false;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  onPrintMode: (mode: string) => void = () => {};
  /** 仅连接打印机（不进入打印流程）：源码 AddPrinterActivity 独立入口。
   *  用户只想连上打印机/切换 Wi-Fi 时，可直接进连接页，连成后回主页。 */
  onConnectClick: () => void = () => {};

  /** 源码 fragment_main_new3.xml main_help_layout 的 5 项说明（逐字文案，图标不入库用文字近似） */
  private readonly helpTitles: string[] = [PrinterText.HELP_GENERAL_TITLE, PrinterText.HELP_PUZZLE_TITLE,
    '', PrinterText.HELP_STENCIL_TITLE, PrinterText.HELP_DOCUMENT_TITLE];
  private readonly helpTexts: string[] = [PrinterText.HELP_GENERAL_TEXT, PrinterText.HELP_PUZZLE_TEXT,
    PrinterText.HELP_RAPID_TEXT, PrinterText.HELP_STENCIL_TEXT, PrinterText.HELP_DOCUMENT_TEXT];

  /** 纸张尺寸区仅 2pro 显示（源码 initPrinterSDK/onResume：type1、type2 setVisibility(4)）。
   *  鸿蒙机型字符串 '小俏印 2Pro' 对应源码 currentPrinter==21。 */
  private paperSizeVisible(): boolean {
    return this.selectedModel === '小俏印 2Pro';
  }

  @Builder
  ModeTile(iconKind: string, label: string) {
    Column({ space: 10 }) {
      ModeIcon({ kind: iconKind, color: this.dark ? '#A8A8A8' : '#8A8A8A', boxSize: 52 })
      Text(label)
        .fontSize(15)
        .fontColor(ThemeHelper.textPrimary(this.dark))
    }
    .width('46%')
    .padding({ top: 18, bottom: 18 })
    .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
    .backdropBlur(LightStyle.blurRadius(this.lightLevel))
    .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
    .borderRadius(18)
    .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 6 })
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => {
      this.onPrintMode(label);
    })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      // 顶部 logo + 源码 top_help 帮助浮层开关（MainActivity:1195）
      Stack() {
        FujiLogo({ logoSize: 30 }).margin({ top: 18 })
        Text('?')
          .fontSize(20)
          .fontColor(ThemeHelper.accent(this.dark))
          .width(36).height(36)
          .textAlign(TextAlign.Center)
          .position({ x: '86%', y: 20 })
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.showHelp = !this.showHelp; })
      }
      .height(70)
      .width('100%')

      // 纸张尺寸（只读状态展示，对齐源码：值由打印机 getDeviceInfo().getPaper_size() 上报，
      // 用户不可点选；此处仅按当前值高亮，无 onClick）
      if (this.paperSizeVisible()) {
        Row() {
          Text('纸张尺寸')
            .fontSize(17)
            .fontColor(ThemeHelper.textPrimary(this.dark))

          Row({ space: 12 }) {
            Text('3英寸')
              .fontSize(14)
              .fontColor(this.paperSize === '3英寸' ? ThemeHelper.accent(this.dark) : ThemeHelper.textHint(this.dark))
              .padding({ left: 18, right: 18, top: 7, bottom: 7 })
              .border({ width: 1, color: this.paperSize === '3英寸' ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
              .borderRadius(20)

            Text('6英寸')
              .fontSize(14)
              .fontColor(this.paperSize === '6英寸' ? ThemeHelper.accent(this.dark) : ThemeHelper.textHint(this.dark))
              .padding({ left: 18, right: 18, top: 7, bottom: 7 })
              .border({ width: 1, color: this.paperSize === '6英寸' ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
              .borderRadius(20)
          }
          .margin({ left: 12 })
        }
        .width('88%')
        .justifyContent(FlexAlign.SpaceBetween)
        .padding({ top: 18, bottom: 18 })
        .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
      }

      // 四种打印模式
      Column({ space: 8 }) {
        Row() {
          this.ModeTile('normal', '一般打印')
          this.ModeTile('collage', '拼图打印')
        }
        .width('88%')
        .justifyContent(FlexAlign.SpaceBetween)

        Row() {
          this.ModeTile('id', '证件照打印')
          this.ModeTile('template', '模板打印')
        }
        .width('88%')
        .justifyContent(FlexAlign.SpaceBetween)
      }
      .margin({ top: 6 })
      .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
      .padding({ bottom: 12 })

      // 连接状态
      Column({ space: 8 }) {
        Stack() {
          Circle({ width: 46, height: 46 })
            .fill(ThemeHelper.subtleBg(this.dark))
          Text('🖨')
            .fontSize(24)
        }
        .margin({ top: 46 })

        Text(this.isConnected
          ? PrinterText.PRINTER_CONNECTION_STATE_ON
          : `未连接${this.selectedModel}打印机`)
          .fontSize(15)
          .fontColor(ThemeHelper.textSecondary(this.dark))

        if (!this.isConnected) {
          Text(PrinterText.PRINTER_CONNECTION_OFF_TIP)
            .fontSize(12)
            .fontColor(ThemeHelper.textHint(this.dark))
            .textAlign(TextAlign.Center)
            .lineHeight(18)

          // 仅连接/切换打印机：不进入任何打印模式，连成后回主页（pendingMode 置空由 Index 处理）
          Text(PrinterText.SWITCH_PRINTER)
            .fontSize(14)
            .fontColor(Color.White)
            .backgroundColor(ThemeHelper.accent(this.dark))
            .padding({ left: 22, right: 22, top: 8, bottom: 8 })
            .borderRadius(18)
            .margin({ top: 12 })
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.onConnectClick(); })
        } else {
          // 已连接也允许切换/重新连接打印机
          Text(PrinterText.SWITCH_PRINTER)
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
            .padding({ left: 18, right: 18, top: 6, bottom: 6 })
            .borderRadius(16)
            .border({ width: 1, color: ThemeHelper.accent(this.dark) })
            .margin({ top: 10 })
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.onConnectClick(); })
        }
      }
      .layoutWeight(1)

      PrinciaoLogo({ logoSize: 24 })
        .margin({ bottom: 90 })

      // 源码 main_help_layout：点击自身关闭浮层（MainActivity:1103 main_help_layout 分支）
      if (this.showHelp) {
        Column() {
          Scroll() {
            Column({ space: 14 }) {
              ForEach(this.helpTitles, (title: string, i: number) => {
                Column({ space: 4 }) {
                  if (title.length > 0) {
                    Text(title)
                      .fontSize(16)
                      .fontColor(ThemeHelper.textPrimary(this.dark))
                      .width('100%')
                      .maxLines(1)
                  }
                  Text(this.helpTexts[i])
                    .fontSize(13)
                    .fontColor(ThemeHelper.textSecondary(this.dark))
                    .width('100%')
                    .lineHeight(20)
                }
                .width('100%')
                .padding(12)
                .backgroundColor(ThemeHelper.cardBg(this.dark))
                .borderRadius(8)
              }, (title: string, i: number) => `help_${i}_${title}`)
            }
            .width('100%')
            .padding({ left: 16, right: 16, top: 60, bottom: 100 })
          }
          .layoutWeight(1)
          .width('100%')
        }
        .width('100%')
        .height('100%')
        .backgroundColor(ThemeHelper.pageBg(this.dark))
        .position({ x: 0, y: 0 })
        .zIndex(40)
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => { this.showHelp = false; })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`theme_v${this.themeTick}`) // themeTick 变化强制重建整棵子树（对齐 legado3-harmony 的 renderBranch）
  }
}

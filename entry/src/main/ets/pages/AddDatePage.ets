import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { PickerHelper } from '../utils/PickerHelper';

/**
 * 照片增加日期设置页 —— 严格对齐安卓 AddDateActivity（156 行）。
 *
 * 源码依据（逐条核对）：
 * - :39 topTitle = R.string.add_date_setting；:43-45 三个点击项 dateTypeText / displayPosition / dateColor；
 * - :47-66 三组候选值：
 *   List1(格式) = dd/mm/yy, dd/mm/yyyy, dd.mm.yyyy, yyyy-mm-dd, dd-mm-yy, mm-dd-yy；
 *   List2(位置) = R.string.bottom_left, R.string.bottom_right；
 *   List3(颜色) = R.string.White, Black, Orange, Yellow；
 * - :67-68 默认 dateColor=White、displayPosition=左下角；:74-82 initData 从 ShareDataLocal 读
 *   getDateFormat / getDateTextPosition / getDateTextColor 回填；
 * - :91-133 onClick 用 SpinerPopWindow 弹出对应组，window 标记 type/position/color；
 * - :136-148 onItemClick 按 window 分别 setDateFormat / setDateTextPosition / setDateTextColor；
 * - activity_add_date.xml 说明文案 add_date_content、add_date_warn，三个标签 date_type / display_position / date_color。
 *
 * 鸿蒙用 PickerHelper 单选弹窗承载 SpinerPopWindow 语义；三项写入 AppStorage 并由
 * SettingsStore 落盘（对齐源码 ShareDataLocal 持久化），打印水印渲染读取这三项。
 */
@Component
export struct AddDatePage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'addDate';
  @StorageLink('dateFormat') dateFormat: string = 'dd/mm/yy';
  @StorageLink('datePosition') datePosition: string = 'bottom_left';
  @StorageLink('dateColor') dateColor: string = 'White';

  /** 源码 List1（:56-61） */
  private readonly formats: string[] = ['dd/mm/yy', 'dd/mm/yyyy', 'dd.mm.yyyy', 'yyyy-mm-dd', 'dd-mm-yy', 'mm-dd-yy'];
  /** 源码 List2（:50-51） */
  private readonly positions: string[] = [PrinterText.BOTTOM_LEFT, PrinterText.BOTTOM_RIGHT];
  private readonly positionIds: string[] = ['bottom_left', 'bottom_right'];
  /** 源码 List3（:52-55） */
  private readonly colors: string[] = [PrinterText.COLOR_WHITE, PrinterText.COLOR_BLACK,
    PrinterText.COLOR_ORANGE, PrinterText.COLOR_YELLOW];
  private readonly colorIds: string[] = ['White', 'Black', 'Orange', 'Yellow'];

  private positionLabel(): string {
    const i = this.positionIds.indexOf(this.datePosition);
    return i >= 0 ? this.positions[i] : this.positions[0];
  }

  private colorLabel(): string {
    const i = this.colorIds.indexOf(this.dateColor);
    return i >= 0 ? this.colors[i] : this.colors[0];
  }

  private pick(which: string): void {
    if (which === 'type') {
      const cur = this.formats.indexOf(this.dateFormat);
      PickerHelper.showSingle(PrinterText.DATE_TYPE, this.formats, cur >= 0 ? cur : 0, this.dark, (idx: number) => {
        if (idx >= 0 && idx < this.formats.length) this.dateFormat = this.formats[idx];
      });
    } else if (which === 'position') {
      const cur = this.positionIds.indexOf(this.datePosition);
      PickerHelper.showSingle(PrinterText.DISPLAY_POSITION, this.positions, cur >= 0 ? cur : 0, this.dark, (idx: number) => {
        if (idx >= 0 && idx < this.positionIds.length) this.datePosition = this.positionIds[idx];
      });
    } else {
      const cur = this.colorIds.indexOf(this.dateColor);
      PickerHelper.showSingle(PrinterText.DATE_COLOR, this.colors, cur >= 0 ? cur : 0, this.dark, (idx: number) => {
        if (idx >= 0 && idx < this.colorIds.length) this.dateColor = this.colorIds[idx];
      });
    }
  }

  @Builder
  DateRow(label: string, value: string, which: string) {
    Row() {
      Text(label)
        .fontSize(17)
        .fontColor(ThemeHelper.textPrimary(this.dark))
        .width(80)
      Text(value)
        .fontSize(14)
        .fontColor(ThemeHelper.textSecondary(this.dark))
        .layoutWeight(1)
        .maxLines(1)
        .textOverflow({ overflow: TextOverflow.Ellipsis })
        .padding({ left: 10, right: 10, top: 8, bottom: 8 })
        .backgroundColor(ThemeHelper.cardBg(this.dark))
        .borderRadius(6)
        .onClick(() => { this.pick(which); })
    }
    .width('100%')
    .padding({ left: 16, right: 16, top: 10, bottom: 10 })
  }

  build() {
    Column({ space: 0 }) {
      NavBar({
        title: PrinterText.ADD_DATE_SETTING,
        dark: this.dark,
        fontSize: 17,
        onBack: () => { this.currentPage = 'settings'; }
      })
      Scroll() {
        Column() {
          // 源码 add_date_content / add_date_warn
          Text(PrinterText.ADD_DATE_CONTENT)
            .fontSize(13)
            .fontColor(ThemeHelper.textPrimary(this.dark))
            .width('100%')
            .lineHeight(20)
          Text(PrinterText.ADD_DATE_WARN)
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
            .width('100%')
            .margin({ top: 10 })
          this.DateRow(PrinterText.DATE_TYPE, this.dateFormat, 'type')
          this.DateRow(PrinterText.DISPLAY_POSITION, this.positionLabel(), 'position')
          this.DateRow(PrinterText.DATE_COLOR, this.colorLabel(), 'color')
        }
        .width('100%')
        .padding({ left: 12, right: 12, top: 16, bottom: 24 })
      }
      .layoutWeight(1)
      .width('100%')
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`ad_v${this.themeTick}`)
  }
}

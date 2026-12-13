import { NavBar } from '../components/NavBar';
import { AmbientLight } from '../components/AmbientLight';
import { ThemeHelper } from '../utils/ThemeHelper';
import { LightStyle } from '../utils/LightStyle';
import { PrinterText } from '../utils/PrinterErrors';
import { PickerHelper } from '../utils/PickerHelper';

/**
 * 照片增加日期设置页 —— 语义严格对齐安卓 AddDateActivity（156 行），
 * 布局/交互按鸿蒙端更优方案重做（见 docs/LIGHT_UI_REDESIGN_20261211.md）。
 *
 * 源码依据（逐条核对，均未改动）：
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
 * - :1016 add_date_setting_layout 为纯本地项，无 isConnecting 连接门槛 —— 本页不设门槛。
 *
 * 【本次仅改布局/交互/光感，语义与数据源零改动】
 * - 三个 @StorageLink('dateFormat'/'datePosition'/'dateColor') 原样保留，仍由
 *   SettingsStore 落盘、PrintPage/ImageEditor 读取渲染水印，与源码 ShareDataLocal 闭环一致。
 * - 源码 SpinerPopWindow 单选语义仍由 PickerHelper.showSingle 承载：每个分组标题右侧
 *   的 › 点按即弹出对应候选组（type/position/color），写入同一数据源。
 * - 鸿蒙更优交互：分组内改为可视化直选（格式 chip / 位置角标卡 / 颜色色卡），
 *   并新增「实时预览卡」按当前三项即时渲染日期水印效果（所见即所得）。
 * - 面向用户的文案逐字取自 strings.xml（PrinterText），预览卡只有日期数值与色块、
 *   不含任何新增中文提示/按钮/状态文案；连接门槛、持久化时机均未改动。
 */
@Component
export struct AddDatePage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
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
  /** 色卡渲染色（仅视觉，非文案资源；与 ImageEditor 水印取色一致） */
  private readonly swatchHex: string[] = ['#FFFFFF', '#1A1A1A', '#FF7A00', '#FFD400'];

  /** 源码 SpinerPopWindow 语义：按 window 标记弹出对应候选组，写入同一数据源（保留活代码） */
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

  /** 预览用日期数值：按当前格式把「今天」渲染成水印串（数据，不是文案资源）。
   *  与源码 List1 六种格式逐一对应，让设置所见即所得。 */
  private pad2(n: number): string {
    return n < 10 ? '0' + n : '' + n;
  }

  private previewDate(): string {
    const d = new Date();
    const dd: string = this.pad2(d.getDate());
    const mm: string = this.pad2(d.getMonth() + 1);
    const yy: string = this.pad2(d.getFullYear() % 100);
    const yyyy: string = '' + d.getFullYear();
    const f: string = this.dateFormat;
    if (f === 'dd/mm/yyyy') return `${dd}/${mm}/${yyyy}`;
    if (f === 'dd.mm.yyyy') return `${dd}.${mm}.${yyyy}`;
    if (f === 'yyyy-mm-dd') return `${yyyy}-${mm}-${dd}`;
    if (f === 'dd-mm-yy') return `${dd}-${mm}-${yy}`;
    if (f === 'mm-dd-yy') return `${mm}-${dd}-${yy}`;
    return `${dd}/${mm}/${yy}`;
  }

  /** 预览水印色：White/Black/Orange/Yellow，与色卡一一对应 */
  private previewColor(): string {
    const i: number = this.colorIds.indexOf(this.dateColor);
    return i >= 0 ? this.swatchHex[i] : this.swatchHex[0];
  }

  /** 分组标题：左侧逐字源码标签，右侧 › 打开源码 SpinerPopWindow 单选语义 */
  @Builder
  SectionHeader(label: string, which: string) {
    Row() {
      Text(label)
        .fontSize(15)
        .fontWeight(FontWeight.Medium)
        .fontColor(ThemeHelper.textPrimary(this.dark))
      Blank()
      Text('›')
        .fontSize(22)
        .fontColor(ThemeHelper.textHint(this.dark))
        .padding({ left: 12, top: 2, bottom: 2 })
    }
    .width('100%')
    .padding({ left: 16, right: 14, top: 14, bottom: 10 })
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => { this.pick(which); })
  }

  /** 格式 chip：直选写入 dateFormat，选中态带品牌红辉光 */
  @Builder
  FormatChip(text: string, value: string) {
    Text(text)
      .fontSize(13)
      .fontWeight(this.dateFormat === value ? FontWeight.Medium : FontWeight.Normal)
      .fontColor(this.dateFormat === value ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
      .padding({ left: 14, right: 14, top: 8, bottom: 8 })
      .margin({ right: 8, bottom: 8 })
      .backgroundColor(this.dateFormat === value
        ? LightStyle.selectedBg(this.dark, this.lightLevel)
        : LightStyle.glassBg(this.dark, this.lightLevel))
      .border({
        width: 1,
        color: this.dateFormat === value ? ThemeHelper.accent(this.dark) : LightStyle.glassEdge(this.dark, this.lightLevel)
      })
      .borderRadius(20)
      .shadow(this.dateFormat === value
        ? { radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.selectedGlow(this.dark, this.lightLevel), offsetX: 0, offsetY: 3 }
        : { radius: 2, color: '#0A000000', offsetX: 0, offsetY: 1 })
      .clickEffect(LightStyle.clickEffect())
      .onClick(() => { this.dateFormat = value; })
  }

  /** 位置卡：小相片 + 角标日期点，直观表达左下/右下，直选写入 datePosition */
  @Builder
  PositionCard(label: string, id: string, alignContent: Alignment) {
    Column({ space: 8 }) {
      Stack({ alignContent: alignContent }) {
        // 相片占位：暖冷渐变模拟照片（无文案）
        Column()
          .width('100%')
          .height('100%')
          .linearGradient({
            angle: 135,
            colors: [['#F7D9C9', 0.0], ['#E7A9BA', 0.45], ['#8FB9DC', 1.0]],
            repeating: false
          })
        // 角标：当前预览日期的缩略示意
        Text(this.previewDate())
          .fontSize(9)
          .fontColor(this.previewColor())
          .shadow({ radius: 2, color: '#99000000', offsetX: 0, offsetY: 1 })
          .margin({ left: 8, right: 8, bottom: 6 })
      }
      .width('100%')
      .height(64)
      .borderRadius(10)
      .clip(true)
      Text(label)
        .fontSize(13)
        .fontColor(this.datePosition === id ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
    }
    .layoutWeight(1)
    .padding(8)
    .backgroundColor(this.datePosition === id
      ? LightStyle.selectedBg(this.dark, this.lightLevel)
      : LightStyle.glassBg(this.dark, this.lightLevel))
    .border({
      width: 1.5,
      color: this.datePosition === id ? ThemeHelper.accent(this.dark) : LightStyle.glassEdge(this.dark, this.lightLevel)
    })
    .borderRadius(14)
    .shadow(this.datePosition === id
      ? { radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.selectedGlow(this.dark, this.lightLevel), offsetX: 0, offsetY: 4 }
      : { radius: 2, color: '#0A000000', offsetX: 0, offsetY: 1 })
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => { this.datePosition = id; })
  }

  /** 颜色色卡：圆点 + 源码颜色标签，直选写入 dateColor */
  @Builder
  ColorSwatch(label: string, id: string, hex: string) {
    Column({ space: 8 }) {
      Stack() {
        Circle({ width: 38, height: 38 })
          .fill(hex)
          .stroke(ThemeHelper.divider(this.dark))
          .strokeWidth(1)
        // 选中光环
        if (this.dateColor === id) {
          Circle({ width: 48, height: 48 })
            .fill(Color.Transparent)
            .stroke(ThemeHelper.accent(this.dark))
            .strokeWidth(2)
        }
      }
      .width(50)
      .height(50)
      .shadow(this.dateColor === id
        ? { radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.selectedGlow(this.dark, this.lightLevel), offsetX: 0, offsetY: 3 }
        : { radius: 2, color: '#0A000000', offsetX: 0, offsetY: 1 })
      Text(label)
        .fontSize(12)
        .fontColor(this.dateColor === id ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
    }
    .layoutWeight(1)
    .padding({ top: 8, bottom: 8 })
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => { this.dateColor = id; })
  }

  build() {
    Column({ space: 0 }) {
      // 页面级柔光背景（叠加层，不改 pageBg、不吞点击）
      AmbientLight({ dark: this.dark, level: this.lightLevel })

      NavBar({
        title: PrinterText.ADD_DATE_SETTING,
        dark: this.dark,
        fontSize: 17,
        onBack: () => { this.currentPage = 'settings'; }
      })

      Scroll() {
        Column({ space: 14 }) {
          // ① 实时预览卡：按当前 格式/位置/颜色 即时渲染日期水印效果（新增交互，零新增文案）
          //    Stack 的 alignContent 随 datePosition 切换，日期水印自然落在左下/右下角。
          Stack({ alignContent: this.datePosition === 'bottom_right' ? Alignment.BottomEnd : Alignment.BottomStart }) {
            Column()
              .width('100%')
              .height('100%')
              .linearGradient({
                angle: 145,
                colors: [['#F7D9C9', 0.0], ['#E7A9BA', 0.42], ['#8FB9DC', 1.0]],
                repeating: false
              })
            // 右上主光斑（光感）
            Column()
              .width('100%')
              .height('100%')
              .radialGradient({
                center: ['78%', '18%'],
                radius: '60%',
                colors: [[LightStyle.glowPrimary(this.dark, this.lightLevel), 0.0], ['#00000000', 1.0]],
                repeating: false
              })
            // 日期水印（数值，非文案资源）
            Text(this.previewDate())
              .fontSize(18)
              .fontWeight(FontWeight.Medium)
              .fontColor(this.previewColor())
              .shadow({ radius: 3, color: '#B3000000', offsetX: 0, offsetY: 1 })
              .margin({ left: 16, right: 16, bottom: 14 })
              .hitTestBehavior(HitTestMode.None)
          }
          .width('100%')
          .height(168)
          .borderRadius(18)
          .clip(true)
          .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
          .backdropBlur(LightStyle.blurRadius(this.lightLevel))
          .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
          .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 8 })

          // ② 说明卡：源码 add_date_content / add_date_warn 逐字
          Column({ space: 8 }) {
            Text(PrinterText.ADD_DATE_CONTENT)
              .fontSize(13)
              .fontColor(ThemeHelper.textPrimary(this.dark))
              .width('100%')
              .lineHeight(21)
            Text(PrinterText.ADD_DATE_WARN)
              .fontSize(13)
              .fontColor(ThemeHelper.accent(this.dark))
              .width('100%')
          }
          .width('100%')
          .padding(16)
          .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
          .backdropBlur(LightStyle.blurRadius(this.lightLevel))
          .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
          .borderRadius(18)
          .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 6 })

          // ③ 日期格式分组
          Column({ space: 0 }) {
            this.SectionHeader(PrinterText.DATE_TYPE, 'type')
            Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.Start }) {
              ForEach(this.formats, (f: string) => {
                this.FormatChip(f, f)
              }, (f: string) => `fmt_${f}`)
            }
            .width('100%')
            .padding({ left: 16, right: 8, bottom: 10 })
          }
          .width('100%')
          .padding({ bottom: 6 })
          .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
          .backdropBlur(LightStyle.blurRadius(this.lightLevel))
          .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
          .borderRadius(18)
          .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 6 })

          // ④ 显示位置分组
          Column({ space: 0 }) {
            this.SectionHeader(PrinterText.DISPLAY_POSITION, 'position')
            Row({ space: 10 }) {
              this.PositionCard(PrinterText.BOTTOM_LEFT, 'bottom_left', Alignment.BottomStart)
              this.PositionCard(PrinterText.BOTTOM_RIGHT, 'bottom_right', Alignment.BottomEnd)
            }
            .width('100%')
            .padding({ left: 14, right: 14, bottom: 12 })
          }
          .width('100%')
          .padding({ bottom: 4 })
          .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
          .backdropBlur(LightStyle.blurRadius(this.lightLevel))
          .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
          .borderRadius(18)
          .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 6 })

          // ⑤ 日期颜色分组
          Column({ space: 0 }) {
            this.SectionHeader(PrinterText.DATE_COLOR, 'color')
            Row({ space: 4 }) {
              ForEach(this.colors, (c: string, i: number) => {
                this.ColorSwatch(c, this.colorIds[i], this.swatchHex[i])
              }, (c: string) => `clr_${c}`)
            }
            .width('100%')
            .padding({ left: 10, right: 10, bottom: 10 })
          }
          .width('100%')
          .padding({ bottom: 4 })
          .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
          .backdropBlur(LightStyle.blurRadius(this.lightLevel))
          .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
          .borderRadius(18)
          .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 6 })
        }
        .width('100%')
        .padding({ left: 16, right: 16, top: 12, bottom: 28 })
      }
      .layoutWeight(1)
      .width('100%')
      .edgeEffect(EdgeEffect.Spring, { alwaysEnabled: true })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`ad_v${this.themeTick}_${this.lightLevel}`)
  }
}

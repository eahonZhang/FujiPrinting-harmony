import { NavBar } from '../components/NavBar';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 拼图模式选择页 —— 严格对齐安卓 PuzzleSelectActivity（298 行）。
 *
 * 源码依据（全部逐条核对，无臆造）：
 * - :33 setContentView(R.layout.puzzle_photoselect_layout)；:46 topTitle = R.string.puzzle_printing（拼图打印）；
 * - :39 topNext.setVisibility(8) —— 本页【没有】「下一步」按钮，只靠点模板进入选图；
 * - :47-49 isHalfSize = PSPrinterManager.getInstance().isPaperSizeHalf()（按纸仓半张/全张分流）；
 * - :55-122 initPuzzleData：全张 8 个分组（二拼~九拼）；半张仅「二拼」1 组；
 * - PuzzleAdapter:37-45 getCount 全张 = Mapkey.size()+1；:71-80 首组(i==0)标题 GONE，
 *   内容取 PuzzleSelectActivity.getInchesPuzzle(:135-142) = 3寸/4寸/5寸/人生四格；
 *   :79 showType=0 时显示模板名（英寸组），:59 showType=1 时名称 GONE（拼数组只显示图标）；
 * - puzzleselect_title_items_layout.xml:5 MyGridview numColumns=3；
 * - PuzzleNestingAdapter:62-66 点击图标 → context.gotoNextActivity(name)；
 * - PuzzleSelectActivity:148-296 gotoNextActivity：按模板名 startActivity(LocalAlbumActivity)，
 *   putExtra("classType", PuzzlePrint) + putExtra("puzzlenum", N) + putExtra("themeId", X)。
 *
 * 渲染边界（如实标注，未臆造）：
 * - 源码每个模板是一张 drawable 图标（icon_num_* / icon2_num_2_*_200），图片资源按要求不入库，
 *   本页用【文字标签】展示模板名与张数近似；名称、张数、themeId 均为源码真实数据。
 * - 源码 isPaperSizeHalf() 读打印机纸仓；鸿蒙 paperSize 为 v0.0.23 起的只读展示值，
 *   '3英寸' 对应半张（3x3）、'6英寸' 对应全张（4x6），以此分流（见审计文档）。
 */

interface PuzzleTemplateItem {
  name: string;    // 源码 getName(组名, 序号) 的拼接结果
  num: number;     // gotoNextActivity 的 puzzlenum
  themeId: number; // gotoNextActivity 的 themeId
}

interface PuzzleGroup {
  title: string;   // '' = 首组无标题（PuzzleAdapter:77 tpyename.setVisibility(8)）
  items: PuzzleTemplateItem[];
}

/**
 * 全张 9 组。映射逐条来自 PuzzleSelectActivity.gotoNextActivity(:151-295)。
 * 名称里的 2/3 对应 jadx 把 ExifInterface.GPS_MEASUREMENT_2D/3D 还原成字符串 "2"/"3"
 * （该失真模式已在 v0.0.25 审计确认），"4" 及以上为源码字面量。
 */
const PUZZLE_FULL_GROUPS: PuzzleGroup[] = [
  { title: '', items: [
    { name: PrinterText.INCH_THREE, num: 1, themeId: 8 },      // :279-282
    { name: PrinterText.INCH_FOUR, num: 1, themeId: 10 },       // :283-286
    { name: PrinterText.INCH_FIVE, num: 1, themeId: 9 },        // :287-290
    { name: PrinterText.LIFE_FOURFOLD, num: 8, themeId: 15 }    // :291-295
  ]},
  { title: PrinterText.PUZZLE_TWO, items: [
    { name: '二拼1', num: 2, themeId: 0 },                      // :151-154
    { name: '二拼2', num: 2, themeId: 1 }                       // :155-158
  ]},
  { title: PrinterText.PUZZLE_THREE, items: [
    { name: '三拼1', num: 3, themeId: 3 },                      // :159-162
    { name: '三拼2', num: 3, themeId: 5 },                      // :163-166
    { name: '三拼3', num: 3, themeId: 0 },                      // :167-170
    { name: '三拼4', num: 3, themeId: 1 }                       // :171-174
  ]},
  { title: PrinterText.PUZZLE_FOUR, items: [
    { name: '四拼1', num: 4, themeId: 2 },                      // :175-178
    { name: '四拼2', num: 4, themeId: 8 },                      // :179-182
    { name: '四拼3', num: 4, themeId: 9 }                       // :183-186
  ]},
  { title: PrinterText.PUZZLE_FIVE, items: [
    { name: '五拼1', num: 5, themeId: 17 },                     // :187-190
    { name: '五拼2', num: 5, themeId: 18 },                     // :191-194
    { name: '五拼3', num: 5, themeId: 19 },                     // :195-198
    { name: '五拼4', num: 5, themeId: 20 }                      // :199-202
  ]},
  { title: PrinterText.PUZZLE_SIX, items: [
    { name: '六拼1', num: 6, themeId: 0 },                      // :203-206
    { name: '六拼2', num: 6, themeId: 13 },                     // :207-210
    { name: '六拼3', num: 6, themeId: 1 },                      // :211-214
    { name: '六拼4', num: 6, themeId: 14 }                      // :215-218
  ]},
  { title: PrinterText.PUZZLE_SEVEN, items: [
    { name: '七拼1', num: 7, themeId: 9 },                      // :219-222
    { name: '七拼2', num: 7, themeId: 10 },                     // :223-226
    { name: '七拼3', num: 7, themeId: 11 },                     // :227-230
    { name: '七拼4', num: 7, themeId: 12 },                     // :231-234
    { name: '七拼5', num: 7, themeId: 0 },                      // :235-238
    { name: '七拼6', num: 7, themeId: 4 }                       // :239-242
  ]},
  { title: PrinterText.PUZZLE_EIGHT, items: [
    { name: '八拼1', num: 8, themeId: 11 },                     // :243-246
    { name: '八拼2', num: 8, themeId: 6 },                      // :247-250
    { name: '八拼3', num: 8, themeId: 7 },                      // :251-254
    { name: '八拼4', num: 8, themeId: 1 },                      // :255-258
    { name: '八拼5', num: 8, themeId: 12 }                      // :259-262
  ]},
  { title: PrinterText.PUZZLE_NINE, items: [
    { name: '九拼1', num: 9, themeId: 0 },                      // :263-266
    { name: '九拼2', num: 9, themeId: 8 },                      // :267-270
    { name: '九拼3', num: 9, themeId: 9 },                      // :271-274
    { name: '九拼4', num: 9, themeId: 10 }                      // :275-278
  ]}
];

/** 半张纸：:58-65 仅「二拼」1 组 2 个模板（图标 icon2_num_2_1_200 / icon2_num_2_2_200），映射同上 */
const PUZZLE_HALF_GROUPS: PuzzleGroup[] = [
  { title: PrinterText.PUZZLE_TWO, items: [
    { name: '二拼1', num: 2, themeId: 0 },
    { name: '二拼2', num: 2, themeId: 1 }
  ]}
];

@Component
export struct PuzzleSelectPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'puzzleSelect';
  @StorageLink('paperSize') paperSize: string = '6英寸';

  /** 源码 :47-49 isPaperSizeHalf()；鸿蒙以只读纸尺寸 '3英寸' 对应半张 */
  private isHalfSize(): boolean {
    return this.paperSize === '3英寸';
  }

  private groups(): PuzzleGroup[] {
    return this.isHalfSize() ? PUZZLE_HALF_GROUPS : PUZZLE_FULL_GROUPS;
  }

  /** 源码 :148-150 gotoNextActivity → LocalAlbumActivity(classType=PuzzlePrint, puzzlenum, themeId) */
  private selectTemplate(item: PuzzleTemplateItem): void {
    AppStorage.setOrCreate('puzzleNum', item.num);
    AppStorage.setOrCreate('puzzleThemeId', item.themeId);
    AppStorage.setOrCreate('puzzleTemplateName', item.name);
    AppStorage.setOrCreate('pickerMax', item.num);
    AppStorage.setOrCreate('pickerReturnPage', 'puzzleEdit');
    AppStorage.setOrCreate('pickerBackPage', 'puzzleSelect');   // 从拼图模板页进选图，返回拼图模板页
    AppStorage.setOrCreate('pickerTitle', `${item.num}${PrinterText.PHOTOS_UNIT}`);
    this.currentPage = 'album';
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      // 源码 puzzleTopView：标题 puzzle_printing；topNext GONE（:39）故不传 rightText
      NavBar({
        title: PrinterText.PUZZLE_PRINTING,
        dark: this.dark,
        fontSize: 19,
        onBack: () => { this.currentPage = 'home'; }
      })

      Scroll() {
        Column() {
          ForEach(this.groups(), (group: PuzzleGroup, gi: number) => {
            Column({ space: 4 }) {
              // 首组 title='' → 源码 PuzzleAdapter:77 隐藏标题
              if (group.title.length > 0) {
                Text(group.title)
                  .fontSize(18)
                  .fontColor(ThemeHelper.textPrimary(this.dark))
                  .margin({ left: 12, top: 12, bottom: 4 })
              }
              // 源码 MyGridview numColumns=3（puzzleselect_title_items_layout.xml:5）
              Flex({ wrap: FlexWrap.Wrap }) {
                ForEach(group.items, (item: PuzzleTemplateItem, ti: number) => {
                  Column({ space: 4 }) {
                    // 源码为图标 ImageView；无图片资源，用名称文字近似（:56-57 显示名称）
                    Text(item.name)
                      .fontSize(15)
                      .fontColor(ThemeHelper.textPrimary(this.dark))
                      .textAlign(TextAlign.Center)
                    Text(`${item.num} 张`)
                      .fontSize(11)
                      .fontColor(ThemeHelper.textHint(this.dark))
                  }
                  .width('31%')
                  .padding({ top: 16, bottom: 16 })
                  .margin({ left: '1%', right: '1%', bottom: 8 })
                  .backgroundColor(ThemeHelper.cardBg(this.dark))
                  .borderRadius(8)
                  .clickEffect(LightStyle.clickEffect())
                  .onClick(() => { this.selectTemplate(item); })
                }, (item: PuzzleTemplateItem, ti: number) => `t${gi}_${ti}_${item.name}`)
              }
              .width('100%')
            }
            .width('100%')
          }, (group: PuzzleGroup, gi: number) => `g${gi}_${group.title}`)
        }
        .width('100%')
        .padding({ left: 12, right: 12, bottom: 24 })
      }
      .layoutWeight(1)
      .width('100%')
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`psel_v${this.themeTick}`)
  }
}

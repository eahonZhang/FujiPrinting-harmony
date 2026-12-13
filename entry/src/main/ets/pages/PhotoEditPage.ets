import { ThemeHelper } from '../utils/ThemeHelper';
import { common } from '@kit.AbilityKit';
import { image } from '@kit.ImageKit';
import { CROP_PRESETS, CropPreset, EditOptions, FilterPreset, FILTER_PRESETS, ImageEditor, RgbaImage } from '../utils/ImageEditor';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { NavBar } from '../components/NavBar';
import { PrinterText } from '../utils/PrinterErrors';
import { LightStyle } from '../utils/LightStyle';

const TAG: string = 'PhotoEditPage';
const DOMAIN: number = 0x0000;

/**
 * 照片编辑页：裁剪 / 旋转 / 镜像 / 滤镜 / 亮度对比度饱和度色温 / 锐化 / 自动修正 / 日期水印。
 * 所有处理都由 ImageEditor 在 ArkTS 侧完成（不依赖原 APK 的 ARM native 库）。
 */
@Component
export struct PhotoEditPage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  // 光感强度订阅源：编辑画布按设计不叠 AmbientLight（中性色保证色彩判断），
  // 但本页 4 处 clickEffect 需随强度重算，故订阅 AppStorage 触发自身 rebuild。
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'print';
  @StorageLink('editSourceUri') sourceUri: string = '';
  @StorageLink('editReturnPage') returnPage: string = 'print';
  /** PhotoPreviewActivity:238-260 按 classType 分流的 4 套编辑 Activity（normal/idphoto/puzzle/template） */
  @StorageLink('editSource') editSource: string = 'normal';
  @StorageLink('paperSize') paperSize: string = '6英寸';
  @StorageLink('dateStampMode') dateStampMode: string = 'off';

  @State opt: EditOptions = new EditOptions();
  @State preview: image.PixelMap | undefined = undefined;
  @State tab: string = 'crop';        // crop | filter | adjust | stamp
  @State loading: boolean = true;
  @State saving: boolean = false;
  @State errorText: string = '';

  private source: RgbaImage | undefined = undefined;
  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;
  private previewSeq: number = 0;
  private timer: number = -1;

  aboutToAppear(): void {
    this.opt.dateStamp = this.dateStampMode;
    hilog.info(DOMAIN, TAG, `editSource=%{public}s fragments=%{public}s`, this.editSource, this.fragmentSet());
    this.loadSource();
  }

  aboutToDisappear(): void {
    if (this.timer >= 0) {
      clearTimeout(this.timer);
      this.timer = -1;
    }
    // 作废在途的 refreshPreview：否则其回调在销毁后仍写入新 PixelMap，无人释放
    this.previewSeq += 1;
    this.releasePreview();
  }

  private async loadSource(): Promise<void> {
    this.loading = true;
    this.errorText = '';
    const src = await ImageEditor.load(this.sourceUri, 1800);
    if (!src) {
      this.loading = false;
      this.errorText = PrinterText.DECODE_FAILURE;
      return;
    }
    this.source = src;
    this.loading = false;
    this.schedulePreview(0);
  }

  private releasePreview(): void {
    const p = this.preview;
    this.preview = undefined;
    if (p) {
      try {
        p.release();
      } catch (_e) {
        // ignore
      }
    }
  }

  /** 防抖刷新预览；令牌避免旧任务覆盖新结果 */
  private schedulePreview(delay: number = 160): void {
    if (this.timer >= 0) {
      clearTimeout(this.timer);
      this.timer = -1;
    }
    this.timer = setTimeout(() => {
      this.timer = -1;
      this.refreshPreview();
    }, delay);
  }

  private async refreshPreview(): Promise<void> {
    const src = this.source;
    if (!src) {
      return;
    }
    if (this.saving) {
      return;
    }
    this.previewSeq++;
    const seq: number = this.previewSeq;
    const pm = await ImageEditor.renderPreview(src, this.opt, 720);
    if (seq !== this.previewSeq) {
      pm?.release();
      return;
    }
    if (!pm) {
      return;
    }
    const old = this.preview;
    this.preview = pm;
    if (old) {
      try {
        old.release();
      } catch (_e) {
        // ignore
      }
    }
  }

  /** 修改参数后：克隆一份触发刷新 + 重绘预览 */
  private apply(mutate: (o: EditOptions) => void): void {
    const next = this.opt.clone();
    mutate(next);
    this.opt = next;
    this.schedulePreview();
  }

  private resetAll(): void {
    const next = new EditOptions();
    next.dateStamp = this.dateStampMode;
    this.opt = next;
    this.schedulePreview(0);
  }

  private async confirm(): Promise<void> {
    const src = this.source;
    if (!src || this.saving) {
      return;
    }
    this.saving = true;
    this.errorText = '';
    const ratio: number = this.opt.cropRatio === 'original' ? src.width / src.height : this.ratioOf(this.opt.cropRatio);
    let tw: number = 1800;
    let th: number = 1800;
    if (ratio >= 1) {
      tw = 1800;
      th = Math.max(1, Math.round(1800 / ratio));
    } else {
      th = 1800;
      tw = Math.max(1, Math.round(1800 * ratio));
    }
    const uri = await ImageEditor.exportToCache(src, this.opt, this.context.cacheDir, tw, th);
    this.saving = false;
    if (uri.length === 0) {
      this.errorText = PrinterText.EDIT_SAVE_FAILURE;
      return;
    }
    AppStorage.setOrCreate('dateStampMode', this.opt.dateStamp);
    AppStorage.setOrCreate('editedUri', uri);
    // 编辑完成先回打印页消费 editedUri（把新图写回 printPhotos），
    // 再由打印页的"预览"入口进入独立预览页（对齐源码 编辑→PrintPreView→Print 三步链）。
    // 直接跳 preview 会导致 editedUri 未被 PrintPage.consumeEdited 消费而丢失编辑结果。
    this.currentPage = this.returnPage;
    hilog.info(DOMAIN, TAG, `edit saved -> ${uri}`);
  }

  /** 源码 4 套 Fragment 组合（域 H 的 17 个编辑承载类）：仅供分流标注与日志，不臆造页面 */
  private fragmentSet(): string {
    switch (this.editSource) {
      case 'idphoto': return 'IDPhotoEditActivity: CropIdPhotoFragment/FilterIdPhotoFragment/TypographyIdPhotoFragment';
      case 'puzzle': return 'AlbumEditActivity: Crop2Fragment/Filter2Fragment/Typography2Fragment';
      case 'template': return 'TemplateAlbumEditActivity: TypographyTempFragment/FilterTempFragment/AddTextFragment';
      default: return 'LocalAlbumEditActivity: CropFragment/FilterFragment/TypographyFragment';
    }
  }

  /**
   * 源码三套布局（local_album_edit_layout / activity_id_photo_edit_layout / activity_album_edit）
   * 的 edit_text_lv=shear(剪切)、edit_text_bian=filter(滤镜)、edit_text_pan=Coloring(调色)；
   * local_template_edits_layout 的 edit_text_pan=Coloring、edit_text_bian=filter、
   * edit_text_moudle=add_text(添加文字，visibility=visible)。
   * 前 3 个功能 tab 严格按源码文案；第 4 个"水印"是鸿蒙侧既有日期水印功能，不冒充源码 tab。
   */
  private tabLabel(id: string): string {
    if (id === 'crop') return this.editSource === 'template' ? PrinterText.COLORING : PrinterText.SHEAR;
    if (id === 'filter') return PrinterText.FILTER;
    if (id === 'adjust') return PrinterText.COLORING;
    return '水印';
  }

  /** 源码侧栏 edit_cancel_text(reset) / edit_image_revoleTest(rotate，默认 gone) / edit_save_text(save) */
  private sideLabels(): string[] {
    const base: string[] = [PrinterText.RESET, PrinterText.ROTATE, PrinterText.SAVE];
    if (this.editSource === 'idphoto') {
      // activity_id_photo_edit_layout.xml 的 edit_text_replace_back(replace_background，默认 gone)
      return [PrinterText.REPLACE_BACKGROUND].concat(base);
    }
    return base;
  }

  private onSideAction(label: string): void {
    if (label === PrinterText.RESET) {
      this.resetAll();
    } else if (label === PrinterText.ROTATE) {
      this.apply((o: EditOptions) => { o.rotate = (o.rotate + 90) % 360; });
    } else if (label === PrinterText.SAVE) {
      void this.confirm();
    } else if (label === PrinterText.REPLACE_BACKGROUND) {
      // 源码 IDPhotoEditActivity 的 edit_text_replace_back → IdPhotoReplaceBackActivity
      this.currentPage = 'idBackground';
    }
  }

  private cropLabel(): string {
    for (const p of CROP_PRESETS) {
      if (p.id === this.opt.cropRatio) {
        return p.name;
      }
    }
    return '原图';
  }

  private ratioOf(id: string): number {
    if (id === '1:1') {
      return 1;
    }
    if (id === '4:3') {
      return 4 / 3;
    }
    if (id === '3:4') {
      return 3 / 4;
    }
    if (id === '2:3') {
      return 2 / 3;
    }
    if (id === '3:2') {
      return 3 / 2;
    }
    if (id === '16:9') {
      return 16 / 9;
    }
    return 1;
  }

  @Builder
  TabChip(id: string, label: string) {
    Text(label)
      .fontSize(14)
      .fontColor(this.tab === id ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
      .fontWeight(this.tab === id ? FontWeight.Medium : FontWeight.Normal)
      .padding({ left: 14, right: 14, top: 7, bottom: 7 })
      .backgroundColor(this.tab === id ? ThemeHelper.accentSoftBg(this.dark) : ThemeHelper.cardBg(this.dark))
      .borderRadius(15)
      .clickEffect(LightStyle.clickEffect())
      .onClick(() => {
        this.tab = id;
      })
  }

  @Builder
  ToolChip(label: string, active: boolean, onTap: () => void) {
    Text(label)
      .fontSize(13)
      .fontColor(active ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
      .padding({ left: 12, right: 12, top: 6, bottom: 6 })
      .backgroundColor(active ? ThemeHelper.accentSoftBg(this.dark) : ThemeHelper.cardBg(this.dark))
      .border({ width: 1, color: active ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
      .borderRadius(14)
      .clickEffect(LightStyle.clickEffect())
      .onClick(() => {
        onTap();
      })
  }

  @Builder
  AdjustRow(label: string, value: number, min: number, max: number, step: number, onChange: (v: number) => void) {
    Row({ space: 10 }) {
      Text(label).fontSize(13).fontColor(ThemeHelper.textSecondary(this.dark)).width(48)
      Slider({ value: value, min: min, max: max, step: step, style: SliderStyle.OutSet })
        .layoutWeight(1)
        .selectedColor(ThemeHelper.accent(this.dark))
        .blockColor(ThemeHelper.accent(this.dark))
        .trackColor(ThemeHelper.divider(this.dark))
        .onChange((v: number) => {
          onChange(Math.round(v));
        })
      Text(`${value}`).fontSize(12).fontColor(ThemeHelper.textHint(this.dark)).width(34).textAlign(TextAlign.End)
    }
    .width('100%')
    .padding({ top: 6, bottom: 6 })
  }

  @Builder
  CropPanel() {
    Column({ space: 10 }) {
      Row({ space: 8 }) {
        Scroll() {
          Row({ space: 8 }) {
            ForEach(CROP_PRESETS, (p: CropPreset) => {
              this.ToolChip(p.name, this.opt.cropRatio === p.id, () => {
                this.apply((o: EditOptions) => {
                  o.cropRatio = p.id;
                });
              })
            }, (p: CropPreset) => p.id)
          }
        }
        .scrollable(ScrollDirection.Horizontal)
        .scrollBar(BarState.Off)
        .layoutWeight(1)
      }
      .width('100%')

      Row({ space: 10 }) {
        this.ToolChip('左转 90°', false, () => {
          this.apply((o: EditOptions) => {
            o.rotate = (o.rotate + 270) % 360;
          });
        })
        this.ToolChip('右转 90°', false, () => {
          this.apply((o: EditOptions) => {
            o.rotate = (o.rotate + 90) % 360;
          });
        })
        this.ToolChip('水平镜像', this.opt.flipH, () => {
          this.apply((o: EditOptions) => {
            o.flipH = !o.flipH;
          });
        })
        this.ToolChip('垂直镜像', this.opt.flipV, () => {
          this.apply((o: EditOptions) => {
            o.flipV = !o.flipV;
          });
        })
      }
      .width('100%')
    }
    .width('100%')
  }

  @Builder
  FilterPanel() {
    Scroll() {
      Row({ space: 10 }) {
        ForEach(FILTER_PRESETS, (f: FilterPreset) => {
          Column({ space: 6 }) {
            Stack() {
              if (this.preview) {
                Image(this.preview)
                  .width(56)
                  .height(56)
                  .objectFit(ImageFit.Cover)
                  .borderRadius(8)
                  .opacity(this.opt.filter === f.id ? 1 : 0.75)
              } else {
                Row().width(56).height(56).backgroundColor(ThemeHelper.divider(this.dark)).borderRadius(8)
              }
              if (this.opt.filter === f.id) {
                Row()
                  .width(56)
                  .height(56)
                  .border({ width: 2, color: ThemeHelper.accent(this.dark) })
                  .borderRadius(8)
              }
            }
            Text(f.name)
              .fontSize(11)
              .fontColor(this.opt.filter === f.id ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
          }
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => {
            this.apply((o: EditOptions) => {
              o.filter = f.id;
            });
          })
        }, (f: FilterPreset) => f.id)
      }
      .padding({ left: 2, right: 2 })
    }
    .scrollable(ScrollDirection.Horizontal)
    .scrollBar(BarState.Off)
    .width('100%')
  }

  @Builder
  AdjustPanel() {
    Column({ space: 2 }) {
      Row() {
        Text('富士自动修正').fontSize(14).fontColor(ThemeHelper.textPrimary(this.dark))
        Blank()
        Toggle({ type: ToggleType.Switch, isOn: this.opt.autoEnhance })
          .selectedColor(ThemeHelper.accent(this.dark))
          .onChange((on: boolean) => {
            this.apply((o: EditOptions) => {
              o.autoEnhance = on;
            });
          })
      }
      .width('100%')
      .padding({ bottom: 4 })

      this.AdjustRow('亮度', this.opt.brightness, -100, 100, 1, (v: number) => {
        this.apply((o: EditOptions) => {
          o.brightness = v;
        });
      })
      this.AdjustRow('对比度', this.opt.contrast, -100, 100, 1, (v: number) => {
        this.apply((o: EditOptions) => {
          o.contrast = v;
        });
      })
      this.AdjustRow('饱和度', this.opt.saturation, -100, 100, 1, (v: number) => {
        this.apply((o: EditOptions) => {
          o.saturation = v;
        });
      })
      this.AdjustRow('色温', this.opt.temperature, -100, 100, 1, (v: number) => {
        this.apply((o: EditOptions) => {
          o.temperature = v;
        });
      })
      this.AdjustRow('锐化', this.opt.sharpen, 0, 3, 1, (v: number) => {
        this.apply((o: EditOptions) => {
          o.sharpen = v;
        });
      })
    }
    .width('100%')
  }

  @Builder
  StampPanel() {
    Column({ space: 10 }) {
      Row({ space: 8 }) {
        this.ToolChip('关闭', this.opt.dateStamp === 'off', () => {
          this.apply((o: EditOptions) => {
            o.dateStamp = 'off';
          });
        })
        this.ToolChip('日期', this.opt.dateStamp === 'date', () => {
          this.apply((o: EditOptions) => {
            o.dateStamp = 'date';
          });
        })
        this.ToolChip('日期 + 时间', this.opt.dateStamp === 'datetime', () => {
          this.apply((o: EditOptions) => {
            o.dateStamp = 'datetime';
          });
        })
      }
      .width('100%')

      Row({ space: 8 }) {
        this.ToolChip('白色', this.opt.stampColor === 'white', () => {
          this.apply((o: EditOptions) => {
            o.stampColor = 'white';
          });
        })
        this.ToolChip('橙色（胶片）', this.opt.stampColor === 'orange', () => {
          this.apply((o: EditOptions) => {
            o.stampColor = 'orange';
          });
        })
        Blank()
        Text(ImageEditor.dateText(this.opt.dateStamp === 'off' ? 'date' : this.opt.dateStamp))
          .fontSize(12)
          .fontColor(ThemeHelper.textHint(this.dark))
      }
      .width('100%')
    }
    .width('100%')
  }

  build() {
    Column({ space: 0 }) {
      // 顶栏（统一 NavBar：标题居中 + 左上返回箭头 + 右侧完成）
      NavBar({
        title: '编辑照片',
        dark: this.dark,
        fontSize: 17,
        rightText: this.saving ? PrinterText.PLEASE_WAIT : PrinterText.COMPLETE,
        rightHighlight: !this.saving,
        onBack: () => { this.currentPage = this.returnPage; },
        onRight: () => { this.confirm(); }
      })
      .width('100%')
      .height(52)
      .backgroundColor(ThemeHelper.cardBg(this.dark))

      // 预览
      Stack() {
        if (this.loading) {
          LoadingProgress().width(32).height(32).color(ThemeHelper.cardBg(this.dark))
        } else if (this.preview) {
          Image(this.preview)
            .width('100%')
            .height('100%')
            .objectFit(ImageFit.Contain)
        }
        if (this.errorText.length > 0) {
          Text(this.errorText).fontSize(13).fontColor(Color.White).padding(10)
        }
        // 裁剪比例提示
        Text(`${this.cropLabel()} · ${this.opt.rotate}°`)
          .fontSize(11)
          .fontColor(ThemeHelper.divider(this.dark))
          .backgroundColor('#66000000')
          .borderRadius(10)
          .padding({ left: 8, right: 8, top: 3, bottom: 3 })
          .position({ x: 12, y: 12 })
      }
      .width('100%')
      .layoutWeight(1)
      .backgroundColor('#111111')

      // 工具区
      Column({ space: 8 }) {
        Row({ space: 8 }) {
          this.TabChip('crop', this.tabLabel('crop'))
          this.TabChip('filter', this.tabLabel('filter'))
          this.TabChip('adjust', this.tabLabel('adjust'))
          this.TabChip('stamp', this.tabLabel('stamp'))
          Blank()
        }
        .width('100%')

        // 源码四套编辑布局的侧栏动作（reset / rotate / save，证件照另有 replace_background）
        Flex({ wrap: FlexWrap.Wrap }) {
          ForEach(this.sideLabels(), (label: string) => {
            Text(label)
              .fontSize(12)
              .fontColor(ThemeHelper.textHint(this.dark))
              .padding({ left: 10, right: 10, top: 4, bottom: 4 })
              .margin({ right: 6, bottom: 4 })
              .backgroundColor(ThemeHelper.cardBg(this.dark))
              .borderRadius(10)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.onSideAction(label); })
          }, (label: string) => label)
        }
        .width('100%')

        if (this.tab === 'crop') {
          this.CropPanel()
        } else if (this.tab === 'filter') {
          this.FilterPanel()
        } else if (this.tab === 'adjust') {
          this.AdjustPanel()
        } else {
          this.StampPanel()
        }
      }
      .width('100%')
      // 新增源码侧栏动作行后需留出高度，避免新增 chips 与工具面板互相挤压
      .height(226)
      .padding({ left: 16, right: 16, top: 10 })
      .backgroundColor(ThemeHelper.cardBg(this.dark))
      .border({ width: { top: 0.5 }, color: ThemeHelper.divider(this.dark) })
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#111111')
  }
}

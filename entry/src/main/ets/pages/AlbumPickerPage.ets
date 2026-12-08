import { ThemeHelper } from '../utils/ThemeHelper';
import { abilityAccessCtrl, common, Permissions } from '@kit.AbilityKit';
import { photoAccessHelper } from '@kit.MediaLibraryKit';
import { dataSharePredicates } from '@kit.ArkData';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { ImageUtil } from '../utils/ImageUtil';
import { NavBar } from '../components/NavBar';

const TAG: string = 'AlbumPickerPage';
const DOMAIN: number = 0x0000;
const PAGE_SIZE: number = 400;

interface PhotoCell {
  uri: string;
  ts: number;
}

interface PhotoGroup {
  key: string;
  label: string;
  items: PhotoCell[];
}

/**
 * 自建相册页：读取系统媒体库，按拍摄日期分组显示网格，支持多选与顺序编号。
 * 与安卓版「选择照片」页一致（日期分组 + 网格 + 右上角完成）。
 */
@Component
export struct AlbumPickerPage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'print';
  @StorageLink('pickerMax') pickerMax: number = 9;
  @StorageLink('pickerReturnPage') pickerReturnPage: string = 'print';
  @StorageLink('pickerTitle') pickerTitle: string = '选择照片';

  @State groups: PhotoGroup[] = [];
  @State selected: string[] = [];
  @State loading: boolean = true;
  @State denied: boolean = false;
  @State hint: string = '';

  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  aboutToAppear(): void {
    this.load();
  }

  private async ensurePermission(): Promise<boolean> {
    try {
      const at = abilityAccessCtrl.createAtManager();
      const status = at.checkAccessTokenSync(
        this.context.applicationInfo.accessTokenId,
        'ohos.permission.READ_IMAGEVIDEO' as Permissions
      );
      if (status === abilityAccessCtrl.GrantStatus.PERMISSION_GRANTED) {
        return true;
      }
      const res = await at.requestPermissionsFromUser(this.context, ['ohos.permission.READ_IMAGEVIDEO' as Permissions]);
      return res.authResults.length > 0 && res.authResults[0] === abilityAccessCtrl.GrantStatus.PERMISSION_GRANTED;
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `ensurePermission failed: ${JSON.stringify(e)}`);
      return false;
    }
  }

  private async load(): Promise<void> {
    this.loading = true;
    this.hint = '';
    const ok = await this.ensurePermission();
    if (!ok) {
      this.denied = true;
      this.loading = false;
      return;
    }
    try {
      const helper = photoAccessHelper.getPhotoAccessHelper(this.context);
      const pred = new dataSharePredicates.DataSharePredicates();
      pred.orderByDesc('date_added');
      const opts: photoAccessHelper.FetchOptions = {
        fetchColumns: ['uri', 'date_added', 'display_name'],
        predicates: pred
      };
      const result = await helper.getAssets(opts);
      const count: number = result.getCount();
      const assets = await result.getAllObjects();
      result.close();

      const cells: PhotoCell[] = [];
      const max: number = Math.min(count, PAGE_SIZE);
      for (let i = 0; i < assets.length && i < max; i++) {
        const asset = assets[i];
        const raw = asset.get('date_added');
        let ts: number = 0;
        if (typeof raw === 'number') {
          ts = raw as number;
        } else if (typeof raw === 'string') {
          ts = parseInt(raw as string);
        }
        if (!Number.isFinite(ts)) {
          ts = 0;
        }
        cells.push({ uri: asset.uri, ts: ts });
      }
      this.groups = this.groupByDate(cells);
      this.hint = count > PAGE_SIZE ? `共 ${count} 张，仅显示最近 ${PAGE_SIZE} 张` : `共 ${count} 张照片`;
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `load failed: ${JSON.stringify(e)}`);
      this.hint = '读取相册失败，可改用系统选择器';
    } finally {
      this.loading = false;
    }
  }

  private groupByDate(cells: PhotoCell[]): PhotoGroup[] {
    const groups: PhotoGroup[] = [];
    let currentKey: string = '';
    for (const c of cells) {
      const d = new Date(c.ts * 1000);
      const key: string = `${d.getFullYear()}-${this.pad(d.getMonth() + 1)}-${this.pad(d.getDate())}`;
      if (currentKey !== key) {
        currentKey = key;
        groups.push({ key: key, label: this.labelOf(d), items: [] });
      }
      groups[groups.length - 1].items.push(c);
    }
    return groups;
  }

  private labelOf(d: Date): string {
    const today = new Date();
    const isToday: boolean = d.getFullYear() === today.getFullYear() && d.getMonth() === today.getMonth() &&
      d.getDate() === today.getDate();
    if (isToday) {
      return '今天';
    }
    return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`;
  }

  private pad(v: number): string {
    return v < 10 ? `0${v}` : `${v}`;
  }

  private toggle(uri: string): void {
    const idx: number = this.selected.indexOf(uri);
    if (idx >= 0) {
      const next = this.selected.slice();
      next.splice(idx, 1);
      this.selected = next;
      return;
    }
    if (this.selected.length >= this.pickerMax) {
      this.hint = `最多选择 ${this.pickerMax} 张`;
      return;
    }
    const next = this.selected.slice();
    next.push(uri);
    this.selected = next;
    this.hint = `已选择 ${next.length}/${this.pickerMax} 张`;
  }

  private done(): void {
    if (this.selected.length === 0) {
      this.hint = '请至少选择一张照片';
      return;
    }
    AppStorage.setOrCreate('pickedUris', this.selected.slice());
    this.currentPage = this.pickerReturnPage;
  }

  private useSystemPicker(): void {
    ImageUtil.pickPhotos(this.pickerMax).then((uris: string[]) => {
      if (uris.length > 0) {
        AppStorage.setOrCreate('pickedUris', uris);
        this.currentPage = this.pickerReturnPage;
      }
    });
  }

  private indexOfSelected(uri: string): number {
    return this.selected.indexOf(uri);
  }

  @Builder
  Cell(cell: PhotoCell) {
    Stack({ alignContent: Alignment.TopEnd }) {
      Image(cell.uri)
        .width('100%')
        .height('100%')
        .objectFit(ImageFit.Cover)
        .borderRadius(4)
      if (this.indexOfSelected(cell.uri) >= 0) {
        Row()
          .width('100%')
          .height('100%')
          .backgroundColor(ThemeHelper.accentOverlay(this.dark))
          .border({ width: 2, color: ThemeHelper.accent(this.dark) })
          .borderRadius(4)
        Text(`${this.indexOfSelected(cell.uri) + 1}`)
          .fontSize(11)
          .fontColor(Color.White)
          .width(20)
          .height(20)
          .textAlign(TextAlign.Center)
          .backgroundColor(ThemeHelper.accent(this.dark))
          .borderRadius(10)
          .margin({ top: 4, right: 4 })
      }
    }
    .width('23%')
    .aspectRatio(1)
    .margin({ right: '2%', bottom: 8 })
    .onClick(() => {
      this.toggle(cell.uri);
    })
  }

  build() {
    Column({ space: 0 }) {
      NavBar({
        title: this.pickerTitle,
        dark: this.dark,
        fontSize: 17,
        rightText: `完成(${this.selected.length}/${this.pickerMax})`,
        rightHighlight: this.selected.length > 0,
        onBack: () => { this.currentPage = this.pickerReturnPage; },
        onRight: () => { this.done(); }
      })
      .width('100%')
      .height(52)
      .backgroundColor(ThemeHelper.cardBg(this.dark))

      if (this.hint.length > 0) {
        Text(this.hint)
          .fontSize(12)
          .fontColor(this.denied ? ThemeHelper.danger(this.dark) : ThemeHelper.textHint(this.dark))
          .width('100%')
          .padding({ left: 16, right: 16, bottom: 6 })
      }

      if (this.loading) {
        Column() {
          LoadingProgress().width(32).height(32).color(ThemeHelper.accent(this.dark))
          Text('正在读取相册…').fontSize(12).fontColor(ThemeHelper.textHint(this.dark)).margin({ top: 10 })
        }
        .width('100%')
        .layoutWeight(1)
        .justifyContent(FlexAlign.Center)
      } else if (this.denied) {
        Column({ space: 12 }) {
          Text('需要「照片和视频」权限才能显示相册网格').fontSize(14).fontColor(ThemeHelper.textSecondary(this.dark))
          Button('重新授权')
            .fontSize(14)
            .backgroundColor(ThemeHelper.accent(this.dark))
            .borderRadius(18)
            .height(36)
            .onClick(() => { this.load(); })
          Text('或使用系统选择器（无需授权也可选单张）')
            .fontSize(12)
            .fontColor(ThemeHelper.linkColor(this.dark))
            .onClick(() => { this.useSystemPicker(); })
        }
        .width('100%')
        .layoutWeight(1)
        .justifyContent(FlexAlign.Center)
      } else {
        List({ space: 0 }) {
          ForEach(this.groups, (g: PhotoGroup) => {
            ListItem() {
              Column({ space: 0 }) {
                Row() {
                  Text(g.label)
                    .fontSize(13)
                    .fontWeight(FontWeight.Medium)
                    .fontColor(ThemeHelper.textPrimary(this.dark))
                  Blank()
                  Text(`${g.items.length}`)
                    .fontSize(11)
                    .fontColor(ThemeHelper.textHint(this.dark))
                }
                .width('100%')
                .padding({ top: 10, bottom: 8 })

                Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.Start }) {
                  ForEach(g.items, (cell: PhotoCell) => {
                    this.Cell(cell)
                  }, (cell: PhotoCell) => cell.uri)
                }
                .width('100%')
              }
              .width('100%')
            }
          }, (g: PhotoGroup) => g.key)

          ListItem() {
            Row() {
              Text('使用系统选择器').fontSize(13).fontColor(ThemeHelper.linkColor(this.dark))
            }
            .width('100%')
            .justifyContent(FlexAlign.Center)
            .padding({ top: 16, bottom: 40 })
            .onClick(() => { this.useSystemPicker(); })
          }
        }
        .width('100%')
        .layoutWeight(1)
        .padding({ left: 14, right: 14 })
        .scrollBar(BarState.Off)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

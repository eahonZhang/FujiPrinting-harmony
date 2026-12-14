import { ThemeHelper } from '../utils/ThemeHelper';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { abilityAccessCtrl, common, Permissions } from '@kit.AbilityKit';
import { photoAccessHelper } from '@kit.MediaLibraryKit';
import { dataSharePredicates } from '@kit.ArkData';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { ImageUtil } from '../utils/ImageUtil';
import { NavBar } from '../components/NavBar';
import { PrinterText } from '../utils/PrinterErrors';
import { camera, cameraPicker } from '@kit.CameraKit';
import { AmbientLight } from '../components/AmbientLight';
import { DebugLog } from '../utils/DebugLog';
import { LightStyle } from '../utils/LightStyle';

const TAG: string = 'AlbumPickerPage';
const DOMAIN: number = 0x0000;

/**
 * 一张照片的轻量数据（等价于源码 LocalFile）。
 * 只存 uri/时间/目录，绝不在这里解码像素 —— 对齐源码 LocalImageHelper
 * 只查 MediaStore 元数据（_data/datetaken）不解码图片的机制。
 */
@Observed
class PhotoCell {
  uri: string;
  ts: number;
  /** photoAccessHelper 的 relative_path，用于「文件列表」按目录分组 */
  dir: string;
  /** 选中序号（1 起，-1 未选）；@Observed 驱动选中态增量刷新 */
  selectedIndex: number = -1;

  constructor(uri: string, ts: number, dir: string) {
    this.uri = uri;
    this.ts = ts;
    this.dir = dir;
  }
}

/** 扁平网格项：分组头 / 照片 / 尾部「使用系统选择器」 */
interface GridItemData {
  type: 'header' | 'photo' | 'footer';
  key: string;
  label?: string;
  count?: number;
  cell?: PhotoCell;
}

interface PhotoGroup {
  key: string;
  label: string;
  items: PhotoCell[];
}

/**
 * LazyForEach 数据源。源码用 RecyclerView/GridView 只创建可见项 + 复用 ViewHolder；
 * 鸿蒙用 LazyForEach 等价实现：只渲染可见格子，Image(uri) 由 ArkUI 内部异步解码 + LRU 缓存
 * （等价于 Glide），彻底避免"进页面全量解码 4000+ 原图"导致的首屏卡顿/闪退。
 */
class AlbumDataSource implements IDataSource {
  private items: GridItemData[] = [];
  private listeners: DataChangeListener[] = [];

  setData(items: GridItemData[]): void {
    this.items = items;
    this.listeners.forEach((l: DataChangeListener) => { l.onDataReloaded(); });
  }

  totalCount(): number {
    return this.items.length;
  }

  getData(index: number): GridItemData {
    return this.items[index];
  }

  registerDataChangeListener(listener: DataChangeListener): void {
    this.listeners.push(listener);
  }

  unregisterDataChangeListener(listener: DataChangeListener): void {
    const i: number = this.listeners.indexOf(listener);
    if (i >= 0) {
      this.listeners.splice(i, 1);
    }
  }
}

/**
 * 单个照片格子（对齐源码 PhotoAdapter.getView + ViewHolder 复用）。
 * 直接用 Image(uri) 加载原图 uri：ArkUI 自带异步解码与缓存，滑出可见区即回收，
 * 不手动管理 PixelMap，避免内存泄漏。
 * 选中序号用 @Prop 单向传入：选中时父级 dataSource.setData() 触发 onDataReloaded，
 * LazyForEach 复用同 key 组件并更新 @Prop，实现选中态刷新（不依赖 @ObjectLink）。
 */
@Component
struct PhotoGridCell {
  @Prop @Watch('onUriChanged') uri: string = '';
  @Prop selectedIndex: number = -1;
  @StorageProp('appDarkMode') dark: boolean = false;
  @State failed: boolean = false;
  onToggle: (uri: string) => void = () => {};

  // LazyForEach 复用同一组件渲染新 uri 时，重置上一次的解码失败标记
  onUriChanged(): void {
    this.failed = false;
  }

  build() {
    Stack({ alignContent: Alignment.TopEnd }) {
      // 占位底色（图片未解码完成时显示，等价于源码 placeholder=img_def）
      Column()
        .width('100%')
        .height('100%')
        .borderRadius(4)
        .backgroundColor(ThemeHelper.subtleBg(this.dark))
      if (!this.failed) {
        Image(this.uri)
          .width('100%')
          .height('100%')
          .objectFit(ImageFit.Cover)
          .borderRadius(4)
          .onError((): void => {
            // 对齐源码 Glide.error(img_error)：解码失败显示占位图标而非黑块
            this.failed = true;
          })
      } else {
        // 解码失败占位（等价于源码 img_error）：灰色底 + 图片符号
        Column() {
          Text('图片不可用').fontSize(10).fontColor(ThemeHelper.textHint(this.dark))
        }
        .width('100%')
        .height('100%')
        .borderRadius(4)
        .backgroundColor(ThemeHelper.divider(this.dark))
        .justifyContent(FlexAlign.Center)
      }
      if (this.selectedIndex >= 0) {
        Row()
          .width('100%')
          .height('100%')
          .backgroundColor(ThemeHelper.accentOverlay(this.dark))
          .border({ width: 2, color: ThemeHelper.accent(this.dark) })
          .borderRadius(4)
        Text(`${this.selectedIndex}`)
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
    .width('100%')
    .aspectRatio(1)
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => {
      this.onToggle(this.uri);
    })
  }
}

/**
 * 自建相册页：读取系统媒体库，按目录/日期分组显示网格，支持多选与顺序编号。
 * 与安卓版「选择照片」页一致（分组 + 网格 + 右上角完成）。
 */
@Component
export struct AlbumPickerPage {
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'print';
  @StorageLink('pickerMax') pickerMax: number = 9;
  @StorageLink('pickerReturnPage') pickerReturnPage: string = 'print';
  @StorageLink('pickerBackPage') pickerBackPage: string = 'home';
  @StorageLink('pickerTitle') pickerTitle: string = PrinterText.SELECT_PHOTOS;
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('isConnected') isConnected: boolean = false;

  /** 源码 top_file_list / top_time_list 双 Tab；初始落在「文件列表」 */
  @State listMode: string = 'file';   // file | time
  @State cells: PhotoCell[] = [];
  @State selected: string[] = [];
  @State loading: boolean = true;
  @State denied: boolean = false;
  @State hint: string = '';

  private dataSource: AlbumDataSource = new AlbumDataSource();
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
      return res.authResults.length > 0 &&
        res.authResults[0] === abilityAccessCtrl.GrantStatus.PERMISSION_GRANTED;
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `ensurePermission failed: ${JSON.stringify(e)}`);
      return false;
    }
  }

  private groupByFile(cells: PhotoCell[]): PhotoGroup[] {
    const order: string[] = [];
    const map: Map<string, PhotoCell[]> = new Map<string, PhotoCell[]>();
    for (const c of cells) {
      const key: string = c.dir.length > 0 ? c.dir : '/';
      let bucket: PhotoCell[] | undefined = map.get(key);
      if (bucket === undefined) {
        bucket = [];
        map.set(key, bucket);
        order.push(key);
      }
      bucket.push(c);
    }
    const groups: PhotoGroup[] = [];
    for (const key of order) {
      const parts: string[] = key.split('/').filter((s: string) => s.length > 0);
      const label: string = parts.length > 0 ? parts[parts.length - 1] : PrinterText.MOBILE_ALBUM;
      groups.push({ key: key, label: label, items: map.get(key) ?? [] });
    }
    return groups;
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

  /** 源码 top_time_list(:237) 点击进 FileListActivity；鸿蒙在同一页内切换分组口径 */
  private switchTab(mode: string): void {
    this.listMode = mode;
    this.buildGridItems();
  }

  /** 源码 activity_local_album.xml:135-139：isreplace 或 currentPrinter != 1 时 memory_card_layout 隐藏 */
  private memoryCardVisible(): boolean {
    return this.selectedModel.includes('一代');
  }

  /** 源码 LocalAlbumActivity:212-233 camera → takePho() */
  private async takePhoto(): Promise<void> {
    try {
      const profile = new cameraPicker.PickerProfile();
      profile.cameraPosition = camera.CameraPosition.CAMERA_POSITION_BACK;
      const res: cameraPicker.PickerResult = await cameraPicker.pick(
        this.context, [cameraPicker.PickerMediaType.PHOTO], profile);
      if (res.resultCode === 0 && res.resultUri.length > 0) {
        AppStorage.setOrCreate('pickedUris', [res.resultUri]);
        this.currentPage = this.pickerReturnPage;
      }
    } catch (err) {
      // 源码 LocalAlbumActivity:225 permission_camera_tip 用 AppPermissionToast——占屏半高的
      // 权限说明 Dialog，配套 onRequestPermissionsResult:270 hideToast() 关闭，不是短 Toast。
      // 40 字长文案用短 Toast 会显示不全，故保留常驻 hint（对齐源码"权限说明需持续可见"语义）。
      this.hint = PrinterText.PERMISSION_CAMERA_TIP;
      hilog.error(DOMAIN, TAG, `takePhoto failed: ${JSON.stringify(err)}`);
    }
  }

  /** 源码 LocalAlbumActivity:256-263 memory_card */
  private openMemoryCard(): void {
    if (!this.isConnected) {
      // 源码 LocalAlbumActivity:258 printer_connection_state_off 走 Toast.makeText(0) 自动消失
      ImmersiveHelper.showToast(PrinterText.PRINTER_CONNECTION_STATE_OFF);
      return;
    }
    this.currentPage = 'printerAlbum';
  }

  private toggle(uri: string): void {
    const idx: number = this.selected.indexOf(uri);
    if (idx >= 0) {
      const next = this.selected.slice();
      next.splice(idx, 1);
      this.selected = next;
      this.refreshSelectedIndex();
      return;
    }
    if (this.selected.length >= this.pickerMax) {
      ImmersiveHelper.showToast(PrinterText.TOAST9_MAX_PHOTOS);
      return;
    }
    const next = this.selected.slice();
    next.push(uri);
    this.selected = next;
    this.refreshSelectedIndex();
  }

  /** 重算选中序号并触发 LazyForEach 刷新：同 key 组件被复用、仅 @Prop 更新，不重新解码图片 */
  private refreshSelectedIndex(): void {
    for (const c of this.cells) {
      const i: number = this.selected.indexOf(c.uri);
      c.selectedIndex = i >= 0 ? i + 1 : -1;
    }
    this.hint = `${this.selected.length}/${this.pickerMax}${PrinterText.PHOTOS_UNIT}`;
    // 重建扁平数据源 → onDataReloaded → 可见格子的 selectedIndex @Prop 更新
    this.buildGridItems();
  }

  private done(): void {
    if (this.selected.length === 0) {
      // 源码 LocalAlbumDetailActivity:155 toast8（未选图）走 ToastUtil 自动消失
      ImmersiveHelper.showToast(PrinterText.NO_SEL_PHOTO);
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

  /** 把分组结果扁平化为 GridItemData[]，供 LazyForEach 使用 */
  private buildGridItems(): void {
    // 切换 Tab 复用同一批 cell 对象，选中序号随之保留，无需重建
    const items: GridItemData[] = [];
    const groups: PhotoGroup[] = this.listMode === 'time' ? this.groupByDate(this.cells) : this.groupByFile(this.cells);
    for (const g of groups) {
      items.push({ type: 'header', key: `h_${g.key}`, label: g.label, count: g.items.length });
      for (const cell of g.items) {
        items.push({ type: 'photo', key: `p_${cell.uri}`, cell: cell });
      }
    }
    items.push({ type: 'footer', key: 'footer' });
    this.dataSource.setData(items);
  }

  private async load(): Promise<void> {
    this.loading = true;
    this.hint = PrinterText.ALBUM_INITIALIZATION;
    const ok = await this.ensurePermission();
    if (!ok) {
      this.denied = true;
      this.loading = false;
      return;
    }
    try {
      const helper = photoAccessHelper.getPhotoAccessHelper(this.context);
      const pred = new dataSharePredicates.DataSharePredicates();
      // 取全部媒体后在代码层排除视频、放开全部静态图片格式。
      // 依据：ArkUI Image 组件原生支持 PNG/JPG/JPEG/BMP/SVG/WEBP/GIF/HEIF/TIFF
      // （SDK image.d.ts:371，HEIF 无版本门槛），ImageSource 另支持 heic 解码(12+)，
      // 本项目 compatibleSdkVersion=26.0.0 全覆盖。
      // 源码 LocalImageHelper 过滤 jpg/jpeg/png 是安卓 BitmapFactory/Glide 的历史边界，
      // 鸿蒙端无此限制；若照搬会把相机 HEIF 照片全部漏掉。真正解码失败的记录由
      // PhotoGridCell.onError 显示占位（对齐源码 error 图语义），不会黑块。
      // predicates 只用 orderByDesc，与 0.0.60（真机确认能加载）完全一致，消除参数风险。
      // 0.0.61 起额外加了 file_extension fetchColumn + media_type equalTo，
      // 真机 getAssets 抛 13900020 Invalid argument → 整个相册读不到，报「获取相册信息失败」。
      // 过滤改为代码层：循环内用合法列 media_type 排除视频；扩展名从 display_name 解析。
      pred.orderByDesc('date_added');
      const opts: photoAccessHelper.FetchOptions = {
        fetchColumns: ['uri', 'date_added', 'display_name', 'relative_path', 'media_type'],
        predicates: pred
      };
      const result = await helper.getAssets(opts);
      const count: number = result.getCount();
      const assets = await result.getAllObjects();
      result.close();
      DebugLog.log(TAG, `load assets count=${count} fetched=${assets.length} (all static images incl. HEIF)`);

      // 只组装元数据（uri/时间/目录），不解码任何图片 —— 对齐源码 contentResolverQuery 只查元数据。
      // 4000+ 张也仅是轻量对象；真正的解码交给可见区内 Image(uri) 按需进行。
      const cells: PhotoCell[] = [];
      const extStat: Map<string, number> = new Map<string, number>();
      for (let i = 0; i < assets.length; i++) {
        const asset = assets[i];
        // 代码层排除视频（等价于源码只取图片）：media_type 是合法列，1=IMAGE 2=VIDEO。
        try {
          const mt = asset.get('media_type');
          if (typeof mt === 'number' && mt !== photoAccessHelper.PhotoType.IMAGE) {
            continue;
          }
        } catch (_e) {
          // 取不到 media_type 时保留（默认视为图片）
        }
        // 仅记录格式分布用于诊断（HEIF/HEIC 占比等），不再按扩展名剔除。
        // 扩展名从合法列 display_name 解析（file_extension 非 PhotoKeys 列，会触发 13900020）。
        // HEIF 等格式 ArkUI Image 原生可解码；个别损坏/不支持项由 Image.onError 兜底。
        try {
          const dn = asset.get('display_name');
          if (typeof dn === 'string') {
            const name: string = dn as string;
            const dot: number = name.lastIndexOf('.');
            if (dot >= 0 && dot < name.length - 1) {
              const ext: string = name.substring(dot + 1).toLowerCase();
              extStat.set(ext, (extStat.get(ext) ?? 0) + 1);
            }
          }
        } catch (_e) {
          // 忽略取扩展名失败
        }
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
        let dir: string = '';
        try {
          const rp = asset.get('relative_path');
          if (typeof rp === 'string') dir = rp as string;
        } catch (_e) {
          dir = '';
        }
        cells.push(new PhotoCell(asset.uri, ts, dir));
      }
      this.cells = cells;
      this.buildGridItems();
      this.hint = `${count}${PrinterText.PHOTOS_UNIT}`;
      let extSummary: string = '';
      extStat.forEach((v: number, k: string): void => { extSummary += `${k}:${v} `; });
      DebugLog.log(TAG, `load done cells=${cells.length} formats[${extSummary}] 图片按可见区解码(含HEIF)`);
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `load failed: ${JSON.stringify(e)}`);
      DebugLog.log(TAG, `load failed: ${JSON.stringify(e)}`);
      this.hint = PrinterText.GET_ALBUM_FAILED;
    } finally {
      this.loading = false;
    }
  }

  @Builder
  GridHeader(item: GridItemData) {
    Row() {
      Text(item.label ?? '')
        .fontSize(13)
        .fontWeight(FontWeight.Medium)
        .fontColor(ThemeHelper.textPrimary(this.dark))
      Blank()
      Text(`${item.count ?? 0}`)
        .fontSize(11)
        .fontColor(ThemeHelper.textHint(this.dark))
    }
    .width('100%')
    .padding({ top: 10, bottom: 8 })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({
        title: this.pickerTitle,
        dark: this.dark,
        fontSize: 17,
        rightText: `${PrinterText.COMPLETE}(${this.selected.length}/${this.pickerMax})`,
        rightHighlight: this.selected.length > 0,
        onBack: () => { this.currentPage = this.pickerBackPage; },
        onRight: () => { this.done(); }
      })
      .width('100%')
      .height(52)
      .backgroundColor(ThemeHelper.cardBg(this.dark))

      Row() {
        Text(PrinterText.FILE_LIST)
          .fontSize(14)
          .fontColor(this.listMode === 'file' ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
          .fontWeight(this.listMode === 'file' ? FontWeight.Medium : FontWeight.Normal)
          .layoutWeight(1)
          .textAlign(TextAlign.Center)
          .maxLines(1)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.switchTab('file'); })
        Text(PrinterText.TIME_LIST)
          .fontSize(14)
          .fontColor(this.listMode === 'time' ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
          .fontWeight(this.listMode === 'time' ? FontWeight.Medium : FontWeight.Normal)
          .layoutWeight(1)
          .textAlign(TextAlign.Center)
          .maxLines(1)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.switchTab('time'); })
      }
      .width('100%')
      .height(40)
      .backgroundColor(ThemeHelper.cardBg(this.dark))

      Row({ space: 8 }) {
        Button(PrinterText.CAMERA_CAMERA)
          .fontSize(13)
          .fontColor(ThemeHelper.textSecondary(this.dark))
          .backgroundColor(ThemeHelper.subtleBg(this.dark))
          .height(34)
          .layoutWeight(1)
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { void this.takePhoto(); })
        if (this.memoryCardVisible()) {
          Button(PrinterText.PRINTER_MEMORY_CARD)
            .fontSize(13)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .backgroundColor(ThemeHelper.subtleBg(this.dark))
            .height(34)
            .layoutWeight(1)
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.openMemoryCard(); })
        }
      }
      .width('100%')
      .padding({ left: 12, right: 12, top: 6, bottom: 6 })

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
          Text(PrinterText.THUMB_LOADING).fontSize(12).fontColor(ThemeHelper.textHint(this.dark)).margin({ top: 10 })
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
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.load(); })
          Text('或使用系统选择器（无需授权也可选单张）')
            .fontSize(12)
            .fontColor(ThemeHelper.linkColor(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.useSystemPicker(); })
        }
        .width('100%')
        .layoutWeight(1)
        .justifyContent(FlexAlign.Center)
      } else {
        Grid() {
          LazyForEach(this.dataSource, (item: GridItemData) => {
            if (item.type === 'header') {
              GridItem() {
                this.GridHeader(item)
              }
              .columnStart(0)
              .columnEnd(3)
            } else if (item.type === 'footer') {
              GridItem() {
                Row() {
                  Text('使用系统选择器').fontSize(13).fontColor(ThemeHelper.linkColor(this.dark))
                }
                .width('100%')
                .justifyContent(FlexAlign.Center)
                .padding({ top: 16, bottom: 40 })
                .clickEffect(LightStyle.clickEffect())
                .onClick(() => { this.useSystemPicker(); })
              }
              .columnStart(0)
              .columnEnd(3)
            } else if (item.cell !== undefined) {
              // 照片格子走 Grid 自动布局（不设置 columnStart/End）
              GridItem() {
                PhotoGridCell({
                  uri: item.cell.uri,
                  selectedIndex: item.cell.selectedIndex,
                  onToggle: (uri: string): void => { this.toggle(uri); }
                })
              }
            }
          }, (item: GridItemData) => item.key)
        }
        .columnsTemplate('1fr 1fr 1fr 1fr')
        .columnsGap(8)
        .rowsGap(8)
        .cachedCount(2)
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

import { ThemeHelper } from '../utils/ThemeHelper';
import { abilityAccessCtrl, common, Permissions } from '@kit.AbilityKit';
import { photoAccessHelper } from '@kit.MediaLibraryKit';
import { dataSharePredicates } from '@kit.ArkData';
import { image } from '@kit.ImageKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { ImageUtil } from '../utils/ImageUtil';
import { NavBar } from '../components/NavBar';
import { PrinterText } from '../utils/PrinterErrors';
import { camera, cameraPicker } from '@kit.CameraKit';
import { AmbientLight } from '../components/AmbientLight';
import { DebugLog } from '../utils/DebugLog';

const TAG: string = 'AlbumPickerPage';
const DOMAIN: number = 0x0000;
const PAGE_SIZE: number = 400;
/** 网格缩略图尺寸：对齐源码 LocalAlbumActivity + Glide 的缩略图加载，避免解码原图 OOM */
const THUMB_SIZE: image.Size = { width: 240, height: 240 };

interface PhotoCell {
  uri: string;
  ts: number;
  /** photoAccessHelper 的 relative_path，用于 activity_local_album.xml 的「文件列表」分组 */
  dir: string;
  /** 系统媒体库缩略图（Glide 等价）；生成失败时回退 uri 原图 */
  thumb?: image.PixelMap;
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

  /** 源码 activity_local_album.xml / activity_file_list.xml 的 top_file_list / top_time_list 双 Tab。
   *  LocalAlbumActivity:124-125 初始把 topTimeList 设为不可点，加载完成后 :195-196 才置可点，
   *  即初始落在「文件列表」。点击 top_time_list(:237) 进 FileListActivity（按日期分组）。 */
  @State listMode: string = 'file';   // file | time
  @State cells: PhotoCell[] = [];
  @State groups: PhotoGroup[] = [];
  @State selected: string[] = [];
  @State loading: boolean = true;
  @State denied: boolean = false;
  @State hint: string = '';

  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  aboutToAppear(): void {
    this.load();
  }

  aboutToDisappear(): void {
    // 缩略图 PixelMap 持有大块图形内存，离页必须释放，避免反复进出累积导致 OOM
    this.releaseThumbs();
  }

  /** 释放当前所有缩略图 PixelMap（切换分组/重载/离页调用） */
  private releaseThumbs(): void {
    for (const c of this.cells) {
      if (c.thumb) {
        c.thumb.release();
        c.thumb = undefined;
      }
    }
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
    // 源码 activity_local_album.xml 的 Album_initialization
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
      pred.orderByDesc('date_added');
      const opts: photoAccessHelper.FetchOptions = {
        // relative_path 用于「文件列表」按相册目录分组（源码 local_album_list 的 FolderAdapter）
        fetchColumns: ['uri', 'date_added', 'display_name', 'relative_path'],
        predicates: pred
      };
      const result = await helper.getAssets(opts);
      const count: number = result.getCount();
      const assets = await result.getAllObjects();
      result.close();
      DebugLog.log(TAG, `load assets count=${count} fetched=${assets.length}`);

      const cells: PhotoCell[] = [];
      const max: number = Math.min(count, PAGE_SIZE, assets.length);
      // 关键修复：源码 LocalAlbumActivity:371 用 Glide 缩略图（Glide.with().load(thumbnail)），
      // RecyclerView 只解码可见项。此前鸿蒙端对每个 Cell 用 Image(uri) 直接解码原图，
      // 首进无系统缓存时一次性高分辨率解码导致内存峰值闪退（第二遍有缓存才正常）。
      // 这里按源码等价为每张生成固定小尺寸缩略图，失败则回退 uri；同时逐张容错，
      // 单张缩略图失败不影响整页加载。
      let thumbOk: number = 0;
      let thumbFail: number = 0;
      for (let i = 0; i < max; i++) {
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
        let dir: string = '';
        try {
          const rp = asset.get('relative_path');
          if (typeof rp === 'string') dir = rp as string;
        } catch (_e) {
          dir = '';
        }
        let thumb: image.PixelMap | undefined = undefined;
        try {
          thumb = await asset.getThumbnail(THUMB_SIZE);
          thumbOk++;
        } catch (_e) {
          // 单个缩略图失败不影响整页；Cell 回退 uri 原图
          thumbFail++;
        }
        cells.push({ uri: asset.uri, ts: ts, dir: dir, thumb: thumb });
      }
      DebugLog.log(TAG, `load thumbnails ok=${thumbOk} fail=${thumbFail} cells=${cells.length}`);
      // 切页/重载前释放上一批 PixelMap，避免重复加载累积内存
      this.releaseThumbs();
      this.cells = cells;
      this.groups = this.listMode === 'time' ? this.groupByDate(cells) : this.groupByFile(cells);
      this.hint = `${count}${PrinterText.PHOTOS_UNIT}`;
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `load failed: ${JSON.stringify(e)}`);
      DebugLog.log(TAG, `load failed: ${JSON.stringify(e)}`);
      this.hint = PrinterText.GET_ALBUM_FAILED;
    } finally {
      this.loading = false;
    }
  }

  /** 源码 LocalAlbumActivity 的 FolderAdapter：local_album_list 是相册目录列表 */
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

  /** 源码 top_time_list(:237) 点击进 FileListActivity；鸿蒙在同一页内切换分组口径 */
  private switchTab(mode: string): void {
    this.listMode = mode;
    this.groups = mode === 'time' ? this.groupByDate(this.cells) : this.groupByFile(this.cells);
  }

  /** 源码 activity_local_album.xml:135-139：isreplace 或 currentPrinter != 1 时 memory_card_layout 隐藏 */
  private memoryCardVisible(): boolean {
    return this.selectedModel.includes('一代');
  }

  /** 源码 LocalAlbumActivity:212-233 camera → takePho()；权限拒绝提示 permission_camera_tip */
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
      this.hint = PrinterText.PERMISSION_CAMERA_TIP;
      hilog.error(DOMAIN, TAG, `takePhoto failed: ${JSON.stringify(err)}`);
    }
  }

  /** 源码 LocalAlbumActivity:256-263 memory_card：未连接提示 printer_connection_state_off，否则 SDAlbumActivity */
  private openMemoryCard(): void {
    if (!this.isConnected) {
      this.hint = PrinterText.PRINTER_CONNECTION_STATE_OFF;
      return;
    }
    this.currentPage = 'printerAlbum';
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
      this.hint = PrinterText.TOAST9_MAX_PHOTOS;
      return;
    }
    const next = this.selected.slice();
    next.push(uri);
    this.selected = next;
    this.hint = `${next.length}/${this.pickerMax}${PrinterText.PHOTOS_UNIT}`;
  }

  private done(): void {
    if (this.selected.length === 0) {
      this.hint = PrinterText.NO_SEL_PHOTO;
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
      // 优先用系统缩略图（Glide 等价）；生成失败时回退 uri，避免首进解码原图 OOM
      Image(cell.thumb ?? cell.uri)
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

      // 源码 activity_local_album.xml / activity_file_list.xml 的 top_list_layout：
      // top_file_list(file_list) / top_time_list(time_list) 双 Tab；LocalAlbumActivity:124-125
      // 初始 topTimeList 不可点，加载完成后 :195-196 置可点。
      Row() {
        Text(PrinterText.FILE_LIST)
          .fontSize(14)
          .fontColor(this.listMode === 'file' ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
          .fontWeight(this.listMode === 'file' ? FontWeight.Medium : FontWeight.Normal)
          .layoutWeight(1)
          .textAlign(TextAlign.Center)
          .maxLines(1)
          .onClick(() => { this.switchTab('file'); })
        Text(PrinterText.TIME_LIST)
          .fontSize(14)
          .fontColor(this.listMode === 'time' ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
          .fontWeight(this.listMode === 'time' ? FontWeight.Medium : FontWeight.Normal)
          .layoutWeight(1)
          .textAlign(TextAlign.Center)
          .maxLines(1)
          .onClick(() => { this.switchTab('time'); })
      }
      .width('100%')
      .height(40)
      .backgroundColor(ThemeHelper.cardBg(this.dark))

      // 源码 camera / camera_sd（相机拍照）与 memory_card / memory_card_layout（打印机记忆卡）
      Row({ space: 8 }) {
        Button(PrinterText.CAMERA_CAMERA)
          .fontSize(13)
          .fontColor(ThemeHelper.textSecondary(this.dark))
          .backgroundColor(ThemeHelper.subtleBg(this.dark))
          .height(34)
          .layoutWeight(1)
          .onClick(() => { void this.takePhoto(); })
        if (this.memoryCardVisible()) {
          Button(PrinterText.PRINTER_MEMORY_CARD)
            .fontSize(13)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .backgroundColor(ThemeHelper.subtleBg(this.dark))
            .height(34)
            .layoutWeight(1)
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

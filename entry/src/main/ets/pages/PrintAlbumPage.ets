import { ThemeHelper } from '../utils/ThemeHelper';
import { image } from '@kit.ImageKit';
import { FujiLogo } from '../components/BrandLogo';
import { AlbumImage, FoundPrinter, PrintJobOptions, PrintProgress, PrinterDiscovery } from '../utils/PrinterDiscovery';
import { PrinterText } from '../utils/PrinterErrors';
import { ImageEditor } from '../utils/ImageEditor';
import { ImageUtil, TargetSize } from '../utils/ImageUtil';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { NavBar } from '../components/NavBar';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

const TAG: string = 'PrintAlbumPage';
const DOMAIN: number = 0x0000;
const MAX_ITEMS: number = 24;

interface AlbumThumb {
  item: AlbumImage;
  pm: image.PixelMap | undefined;
}

/**
 * 打印机内置存储（Albums）浏览页。
 *
 * 对应原 App 的 HitiPPR_GetStorageId / GetAlbumMeta / GetAlbumData /
 * GetThumbMeta / GetThumbData / GetImageData 六个请求。
 * 注：一代「小俏印」无屏幕、无内置存储，该功能主要面向带屏/带卡机型；
 * 协议字节已严格对齐反编译源码（HitiPPR_PrinterCommandNew 组 0x08 + 6 个 GetXxx 状态机），
 * 但一代真机无内置存储无法实测，打印机不支持时会给出明确提示。
 */
@Component
export struct PrintAlbumPage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'home';
  /** 来源页：打印设置或维护页，返回时回到进入处 */
  @StorageLink('albumReturn') albumReturn: string = 'settings';
  @StorageLink('selectedModel') selectedModel: string = '小俏印 2Pro';
  @StorageLink('printerAddress') printerAddress: string = '192.168.5.1';
  @StorageLink('printerPort') printerPort: number = 54321;
  @StorageLink('paperSize') paperSize: string = '6英寸';
  @StorageLink('isConnected') isConnected: boolean = false;

  @State phase: string = 'idle';     // idle | loading | ready | empty | unsupported | error
  @State hint: string = PrinterText.CONNECTING_NOW;
  @State productId: string = '';
  @State thumbs: AlbumThumb[] = [];
  @State previewPm: image.PixelMap | undefined = undefined;
  @State previewName: string = '';
  @State printing: boolean = false;
  @State printText: string = '';

  private discovery: PrinterDiscovery = PrinterDiscovery.getInstance();
  private storageId: number = -1;
  /** 生成令牌：销毁时自增，作废旧请求回调，防止在途 PixelMap 写入已销毁组件造成泄漏 */
  private loadSeq: number = 0;
  private fullSeq: number = 0;

  aboutToAppear(): void {
    this.load();
  }

  aboutToDisappear(): void {
    // 作废所有在途异步回调，回调返回时会自检令牌并释放自己创建的 PixelMap
    this.loadSeq += 1;
    this.fullSeq += 1;
    this.releasePreview();
    for (const t of this.thumbs) {
      t.pm?.release();
    }
    // 方案1：共享单例会话不随页面销毁断开
  }

  private printer(): FoundPrinter {
    return {
      name: this.selectedModel,
      address: this.printerAddress,
      port: this.printerPort,
      model: this.selectedModel,
      source: 'manual'
    };
  }

  private releasePreview(): void {
    const p = this.previewPm;
    this.previewPm = undefined;
    if (p) {
      try {
        p.release();
      } catch (_e) {
        // ignore
      }
    }
  }

  async load(): Promise<void> {
    this.phase = 'loading';
    this.hint = PrinterText.CONNECTING_NOW;
    try {
      if (!(await this.discovery.openSession(this.printer()))) {
        this.phase = 'error';
        this.hint = PrinterText.CONNECT;
        return;
      }
      this.isConnected = true;
      this.productId = await this.discovery.getProductId();
      this.hint = PrinterText.GETTING_DATA_FROM_PRINTER;
      this.storageId = await this.discovery.getStorageId();
      if (this.storageId < 0) {
        this.phase = 'unsupported';
        this.hint = PrinterText.ERROR_FIND_NO_STORAGEID;
        return;
      }
      const meta = await this.discovery.getAlbumMeta(this.storageId);
      if (!meta.ok) {
        this.phase = 'unsupported';
        this.hint = PrinterText.GET_ALBUM_FAILED;
        return;
      }
      const count: number = Math.min(meta.count, MAX_ITEMS);
      const items = await this.discovery.getAlbumData(this.storageId, 0, count > 0 ? count : MAX_ITEMS);
      if (items.length === 0) {
        this.phase = 'empty';
        this.hint = PrinterText.GET_ALBUM_FAILED;
        return;
      }
      const list: AlbumThumb[] = [];
      for (const it of items) {
        list.push({ item: it, pm: undefined });
      }
      this.thumbs = list;
      this.phase = 'ready';
      this.hint = `${items.length}${PrinterText.PHOTOS_UNIT}`;
      this.loadThumbs(items.length);
    } catch (err) {
      const e = err as BusinessErrorLike;
      hilog.error(DOMAIN, TAG, `load failed: ${JSON.stringify(e)}`);
      this.phase = 'error';
      this.hint = PrinterText.GET_ALBUM_FAILED;
    }
  }

  /** 逐张拉取缩略图，避免一次占用过多内存 */
  private async loadThumbs(count: number): Promise<void> {
    const seq: number = this.loadSeq;
    let fails: number = 0;
    for (let i = 0; i < count; i++) {
      if (seq !== this.loadSeq) {
        return;
      }
      const entry = this.thumbs[i];
      if (!entry) {
        continue;
      }
      const size = await this.discovery.getThumbMeta(this.storageId, entry.item.index);
      const bytes = await this.discovery.getThumbData(this.storageId, entry.item.index, size > 0 ? size : 8000);
      if (!bytes) {
        fails++;
        // 连续失败说明该固件不支持缩略图命令，避免长时间空转
        if (fails >= 3) {
          this.hint = PrinterText.GET_THUMBNAIL_FAIL;
          return;
        }
        continue;
      }
      fails = 0;
      const pm = await ImageEditor.bytesToPixelMap(bytes);
      if (seq !== this.loadSeq) {
        // 组件已销毁：释放自己刚创建的 PixelMap，绝不写入状态
        pm?.release();
        return;
      }
      if (!pm) {
        continue;
      }
      const next = this.thumbs.slice();
      next[i] = { item: entry.item, pm: pm };
      this.thumbs = next;
    }
  }

  /** 打开原图预览 */
  async openFull(item: AlbumImage): Promise<void> {
    const seq: number = this.fullSeq;
    this.hint = PrinterText.THUMB_LOADING;
    const size = item.size > 0 ? item.size : await this.discovery.getThumbMeta(this.storageId, item.index);
    const bytes = await this.discovery.getImageData(this.storageId, item.index, size);
    if (seq !== this.fullSeq) {
      return;
    }
    if (!bytes) {
      this.hint = PrinterText.DECODE_FAILURE;
      return;
    }
    const pm = await ImageEditor.bytesToPixelMap(bytes);
    if (seq !== this.fullSeq) {
      pm?.release();
      return;
    }
    if (!pm) {
      this.hint = PrinterText.CREATE_BITMAP_FILE_FORMAT;
      return;
    }
    this.releasePreview();
    this.previewPm = pm;
    this.previewName = item.name;
    this.hint = PrinterText.COMPLETE;
  }

  /** 把内置存储中的照片直接送去打印 */
  async printFull(): Promise<void> {
    const item = this.previewItem;
    if (!item || this.printing) {
      return;
    }
    this.printing = true;
    this.printText = PrinterText.THUMB_LOADING;
    try {
      const size = item.size > 0 ? item.size : await this.discovery.getThumbMeta(this.storageId, item.index);
      const bytes = await this.discovery.getImageData(this.storageId, item.index, size);
      if (!bytes) {
        this.printText = PrinterText.DECODE_FAILURE;
        return;
      }
      const target: TargetSize = ImageUtil.targetSizeForPaper(this.paperSize);
      // 按相纸尺寸 cover 裁剪并缩放后再发送，避免原图远超相纸尺寸导致协议不匹配；
      // 完成提示的宽高与实际发送的字节一致，不再造假。
      const jpeg = await ImageEditor.bytesToSizedJpeg(bytes, target.width, target.height, 92);
      if (!jpeg) {
        this.printText = PrinterText.IMAGE_PROCESSING_FAILURE;
        return;
      }
      this.printText = PrinterText.DATA_DELIVERY;
      const opt = new PrintJobOptions();
      opt.copies = 1;
      // 0.0.13：介质码走源码映射（6英寸=纸张类型2→bMSize=1），不再自造 4=6寸
      const paperType: number = this.paperSize === '6英寸' ? 2 : 3;
      opt.bMSize = PrintJobOptions.mediaSize(paperType);
      opt.bPrintLayout = PrintJobOptions.printLayout(paperType);
      const result: PrintProgress = await this.discovery.printBatch(this.printer(), [jpeg], opt, (p: PrintProgress) => {
        this.printText = `${PrinterText.PRINT_BUSY} ${p.printed}/${p.total}`;
      });
      this.printText = result.done ? PrinterText.PRINT_DONE : (result.error.length > 0 ? result.error : PrinterText.CONNECT);
    } finally {
      this.printing = false;
    }
  }

  private previewItem: AlbumImage | undefined = undefined;

  @Builder
  ThumbCell(entry: AlbumThumb, i: number) {
    Column({ space: 4 }) {
      Stack() {
        if (entry.pm) {
          Image(entry.pm)
            .width('100%')
            .height('100%')
            .objectFit(ImageFit.Cover)
            .borderRadius(6)
        } else {
          Column() {
            LoadingProgress().width(20).height(20).color(ThemeHelper.divider(this.dark))
          }
          .width('100%')
          .height('100%')
          .justifyContent(FlexAlign.Center)
          .backgroundColor(ThemeHelper.chipBg(this.dark))
          .borderRadius(6)
        }
      }
      .width('100%')
      .aspectRatio(1)
      .clickEffect(LightStyle.clickEffect())
      .onClick(() => {
        this.previewItem = entry.item;
        this.openFull(entry.item);
      })

      Text(entry.item.name)
        .fontSize(10)
        .fontColor(ThemeHelper.textHint(this.dark))
        .maxLines(1)
        .textOverflow({ overflow: TextOverflow.Ellipsis })
        .width('100%')
    }
    .width('30%')
    .margin({ right: '3%', bottom: 10 })
  }

  build() {
    Stack() {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      Column({ space: 0 }) {
        FujiLogo({ logoSize: 22 }).margin({ top: 12, bottom: 8 })

        NavBar({ title: '打印机内置相册', dark: this.dark, fontSize: 18, onBack: () => {
          this.releasePreview();
          // 方案1：共享单例会话不随页面返回断开
          this.currentPage = this.albumReturn.length > 0 ? this.albumReturn : 'settings';
        } })
        .width('88%')
        .margin({ bottom: 8 })

        // 实验性提示
        Text('该功能读取打印机内置存储（带屏/带卡机型），协议已对齐安卓源码，但一代小俏印无内置存储、无法实测，可能不可用。')
          .fontSize(10)
          .fontColor(ThemeHelper.warnText(this.dark))
          .backgroundColor(ThemeHelper.warnBg(this.dark))
          .borderRadius(6)
          .padding(8)
          .width('88%')
          .margin({ bottom: 8 })

        Row({ space: 8 }) {
          Text(this.hint)
            .fontSize(12)
            .fontColor(ThemeHelper.textSecondary(this.dark))
            .layoutWeight(1)
          if (this.productId.length > 0) {
            Text(`机型 ${this.productId}`).fontSize(11).fontColor(ThemeHelper.textHint(this.dark))
          }
          Text('重试')
            .fontSize(12)
            .fontColor(ThemeHelper.accent(this.dark))
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.load(); })
        }
        .width('88%')
        .margin({ bottom: 10 })

        if (this.phase === 'loading') {
          Column() {
            LoadingProgress().width(30).height(30).color(ThemeHelper.accent(this.dark))
          }
          .width('100%')
          .layoutWeight(1)
          .justifyContent(FlexAlign.Center)
        } else if (this.phase === 'ready') {
          Scroll() {
            Flex({ wrap: FlexWrap.Wrap, justifyContent: FlexAlign.Start }) {
              ForEach(this.thumbs, (entry: AlbumThumb, i: number) => {
                this.ThumbCell(entry, i)
              }, (entry: AlbumThumb) => `${entry.item.index}_${entry.pm ? 'p' : 'n'}`)
            }
            .width('100%')
          }
          .width('88%')
          .layoutWeight(1)
          .scrollBar(BarState.Off)
        } else {
          Column({ space: 10 }) {
            Text(this.phase === 'unsupported' ? '🚫' : '📁').fontSize(38).opacity(0.4)
            Text(this.hint).fontSize(13).fontColor(ThemeHelper.textHint(this.dark)).textAlign(TextAlign.Center)
          }
          .width('88%')
          .layoutWeight(1)
          .justifyContent(FlexAlign.Center)
        }
      }
      .width('100%')
      .height('100%')
      .backgroundColor(ThemeHelper.pageBg(this.dark))
      .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])

      // 原图预览层
      if (this.previewPm) {
        Column({ space: 12 }) {
          Row() {
            Text(this.previewName).fontSize(14).fontColor(Color.White).layoutWeight(1)
            Text('关闭')
              .fontSize(14)
              .fontColor(Color.White)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.releasePreview(); })
          }
          .width('100%')
          .padding({ left: 16, right: 16 })

          Image(this.previewPm)
            .width('100%')
            .layoutWeight(1)
            .objectFit(ImageFit.Contain)

          Text(this.printText)
            .fontSize(12)
            .fontColor(ThemeHelper.divider(this.dark))

          Row({ space: 12 }) {
            Button(this.printing ? '打印中…' : '打印这张')
              .fontSize(15)
              .fontColor(Color.White)
              .backgroundColor(ThemeHelper.accent(this.dark))
              .height(42)
              .borderRadius(21)
              .layoutWeight(1)
              .enabled(!this.printing)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.printFull(); })
          }
          .width('88%')
          .margin({ bottom: 28 })
        }
        .width('100%')
        .height('100%')
        .backgroundColor('#F2000000')
      }
    }
    .width('100%')
    .height('100%')
  }
}

interface BusinessErrorLike {
  code?: number;
  message?: string;
}

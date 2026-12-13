import { image } from '@kit.ImageKit';
import { photoAccessHelper } from '@kit.MediaLibraryKit';
import { fileIo } from '@kit.CoreFileKit';
import { drawing, common2D } from '@kit.ArkGraphics2D';
import { ImageEditor } from './ImageEditor';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';

const TAG: string = 'ImageUtil';
const DOMAIN: number = 0x0000;

/** 照片转码目标尺寸（对应小俏印 6 寸 2:3 相纸，约 1200x1800） */
export interface TargetSize {
  width: number;
  height: number;
}

/** 单张图片解码结果（含原始尺寸，用于 contain 排版计算） */
interface DecodedImage {
  pixelMap: image.PixelMap;
  width: number;
  height: number;
}

/** openSource 的结果：ImageSource 与其背后需要调用方关闭的 fd */
interface OpenedSource {
  source: image.ImageSource;
  fd: number;
}

export class ImageUtil {
  /**
   * 拉起系统相册选择照片，返回临时 uri 列表。
   * 需要 ohos.permission.READ_IMAGEVIDEO 权限（user_grant）。
   */
  static async pickPhotos(maxCount: number = 1): Promise<string[]> {
    try {
      const options = new photoAccessHelper.PhotoSelectOptions();
      options.MIMEType = photoAccessHelper.PhotoViewMIMETypes.IMAGE_TYPE;
      options.maxSelectNumber = maxCount;
      options.isPhotoTakingSupported = true;
      const picker = new photoAccessHelper.PhotoViewPicker();
      const result = await picker.select(options);
      return result.photoUris;
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, 'pickPhotos failed: %{public}s', JSON.stringify(e));
      return [];
    }
  }

  /** 单张选择（兼容旧调用） */
  static async pickPhoto(): Promise<string | undefined> {
    const list = await ImageUtil.pickPhotos(1);
    return list.length > 0 ? list[0] : undefined;
  }

  /**
   * 打开相册 uri 对应的图片源；打开失败时返回 undefined。
   * 注意：image.createImageSource 不接管 fd 所有权，必须在用完后 closeSync，
   * 否则批量打印/拼图会随照片数累积泄漏文件描述符。这里把 fd 一并返回，
   * 由 decodeCover / decodeContain 在 finally 中统一关闭。
   */
  private static openSource(uri: string): OpenedSource | undefined {
    let fd: number = -1;
    try {
      const file = fileIo.openSync(uri, fileIo.OpenMode.READ_ONLY);
      fd = file.fd;
      return { source: image.createImageSource(fd), fd: fd };
    } catch (err) {
      // 创建 ImageSource 失败时 fd 已打开，需立即关闭，避免异常路径泄漏
      if (fd >= 0) {
        try {
          fileIo.closeSync(fd);
        } catch (_e) {
          /* ignore */
        }
      }
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, 'openSource failed: %{public}s', JSON.stringify(e));
      return undefined;
    }
  }

  /** 释放 ImageSource 并关闭其 fd，供解码方法在 finally 中调用 */
  private static closeSource(opened: OpenedSource): void {
    try {
      opened.source.release();
    } catch (_e) {
      /* ignore */
    }
    try {
      fileIo.closeSync(opened.fd);
    } catch (_e) {
      /* ignore */
    }
  }

  /**
   * 把相册 uri 转成指定尺寸的 JPEG 字节数组（PPR 协议 SEND_JPEG=1 要求）。
   * 采用 2:3 居中裁剪，避免拉伸变形。
   */
  static async toJpegBytes(uri: string, size: TargetSize, quality: number = 90): Promise<Uint8Array | undefined> {
    const decoded = await ImageUtil.decodeCover(uri, size);
    if (!decoded) {
      return undefined;
    }
    try {
      return await ImageUtil.packJpeg(decoded.pixelMap, quality);
    } finally {
      decoded.pixelMap.release();
    }
  }

  /** 解码并按目标宽高比居中裁剪（cover 语义） */
  private static async decodeCover(uri: string, size: TargetSize): Promise<DecodedImage | undefined> {
    const opened = ImageUtil.openSource(uri);
    if (!opened) {
      return undefined;
    }
    const source = opened.source;
    try {
      const imgInfo: image.ImageInfo = await source.getImageInfo();
      const srcW: number = imgInfo.size.width;
      const srcH: number = imgInfo.size.height;
      const ratio: number = size.width / size.height;
      let cropW: number = srcW;
      let cropH: number = srcH;
      if (srcW / srcH > ratio) {
        cropW = Math.round(srcH * ratio);
      } else {
        cropH = Math.round(srcW / ratio);
      }
      const region: image.Region = {
        size: { width: cropW, height: cropH },
        x: Math.floor((srcW - cropW) / 2),
        y: Math.floor((srcH - cropH) / 2)
      };
      const opts: image.DecodingOptions = {
        desiredRegion: region,
        desiredSize: { width: size.width, height: size.height },
        desiredPixelFormat: image.PixelMapFormat.RGBA_8888
      };
      const pixelMap = await source.createPixelMap(opts);
      return { pixelMap: pixelMap, width: size.width, height: size.height };
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, 'decodeCover failed: %{public}s', JSON.stringify(e));
      return undefined;
    } finally {
      ImageUtil.closeSource(opened);
    }
  }

  /** 解码整图，限制最长边（避免内存过大），保持原比例 */
  private static async decodeContain(uri: string, maxSide: number): Promise<DecodedImage | undefined> {
    const opened = ImageUtil.openSource(uri);
    if (!opened) {
      return undefined;
    }
    const source = opened.source;
    try {
      const imgInfo: image.ImageInfo = await source.getImageInfo();
      const srcW: number = imgInfo.size.width;
      const srcH: number = imgInfo.size.height;
      const longest: number = Math.max(srcW, srcH);
      let w = srcW;
      let h = srcH;
      if (longest > maxSide) {
        const k = maxSide / longest;
        w = Math.round(srcW * k);
        h = Math.round(srcH * k);
      }
      const opts: image.DecodingOptions = {
        desiredSize: { width: w, height: h },
        desiredPixelFormat: image.PixelMapFormat.RGBA_8888
      };
      const pixelMap = await source.createPixelMap(opts);
      return { pixelMap: pixelMap, width: w, height: h };
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, 'decodeContain failed: %{public}s', JSON.stringify(e));
      return undefined;
    } finally {
      ImageUtil.closeSource(opened);
    }
  }

  /** PixelMap -> JPEG 字节 */
  private static async packJpeg(pixelMap: image.PixelMap, quality: number): Promise<Uint8Array> {
    const packer = image.createImagePacker();
    try {
      const packOpts: image.PackingOption = { format: 'image/jpeg', quality: quality };
      const buffer: ArrayBuffer = await packer.packing(pixelMap, packOpts);
      return new Uint8Array(buffer);
    } finally {
      packer.release();
    }
  }

  /** 创建白底可编辑 PixelMap 作为绘制画布 */
  private static async createWhiteCanvas(size: TargetSize): Promise<image.PixelMap | undefined> {
    try {
      const buf = new ArrayBuffer(size.width * size.height * 4);
      const opts: image.InitializationOptions = {
        size: { width: size.width, height: size.height },
        pixelFormat: image.PixelMapFormat.RGBA_8888,
        alphaType: image.AlphaType.OPAQUE,
        editable: true
      };
      return await image.createPixelMap(buf, opts);
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, 'createWhiteCanvas failed: %{public}s', JSON.stringify(e));
      return undefined;
    }
  }

  /**
   * 网格排版合成（拼图 / 证件照 / 模板共用）。
   *
   * @param uris 图片 uri 列表，按从左到右、从上到下填充
   * @param cols 列数
   * @param rows 行数
   * @param target 相纸像素尺寸
   * @param quality JPEG 质量
   * @param mode cover=裁剪填满格子（拼图/模板），contain=完整显示居中留白（证件照）
   * @param gap 格子间隙像素
   */
  static async composeGridToJpeg(uris: string[], cols: number, rows: number, target: TargetSize,
                                 quality: number = 90, mode: 'cover' | 'contain' = 'cover',
                                 gap: number = 12, stampMode: string = 'off',
                                 stampColor: string = 'white'): Promise<Uint8Array | undefined> {
    const canvasPm = await ImageUtil.createWhiteCanvas(target);
    if (!canvasPm) {
      return undefined;
    }
    const cellW = Math.floor((target.width - gap * (cols + 1)) / cols);
    const cellH = Math.floor((target.height - gap * (rows + 1)) / rows);
    if (cellW <= 0 || cellH <= 0) {
      canvasPm.release();
      return undefined;
    }

    const canvas = new drawing.Canvas(canvasPm);
    const white: common2D.Color = { alpha: 255, red: 255, green: 255, blue: 255 };
    canvas.drawColor(white);

    const maxCells = cols * rows;
    const count = Math.min(uris.length, maxCells);
    for (let i = 0; i < count; i++) {
      const col = i % cols;
      const row = Math.floor(i / cols);
      const left = gap + col * (cellW + gap);
      const top = gap + row * (cellH + gap);
      const dst: common2D.Rect = { left: left, top: top, right: left + cellW, bottom: top + cellH };

      let decoded: DecodedImage | undefined = undefined;
      if (mode === 'cover') {
        decoded = await ImageUtil.decodeCover(uris[i], { width: cellW, height: cellH });
        if (decoded) {
          canvas.drawImageRect(decoded.pixelMap, dst);
        }
      } else {
        // contain：整图缩放后居中，不裁剪
        decoded = await ImageUtil.decodeContain(uris[i], Math.max(cellW, cellH) * 2);
        if (decoded) {
          const k = Math.min(cellW / decoded.width, cellH / decoded.height);
          const dw = Math.round(decoded.width * k);
          const dh = Math.round(decoded.height * k);
          const dx = left + Math.floor((cellW - dw) / 2);
          const dy = top + Math.floor((cellH - dh) / 2);
          const fitRect: common2D.Rect = { left: dx, top: dy, right: dx + dw, bottom: dy + dh };
          canvas.drawImageRect(decoded.pixelMap, fitRect);
        }
      }
      decoded?.pixelMap.release();
    }

    try {
      if (stampMode !== 'off') {
        ImageEditor.drawStampOn(canvasPm, stampMode, stampColor);
      }
      return await ImageUtil.packJpeg(canvasPm, quality);
    } finally {
      canvasPm.release();
    }
  }

  /**
   * 模板打印合成：照片按 cover 铺满画布，再把透明模板 PNG（边框叠加层，中心 alpha=0、
   * 边框 alpha=255）叠加到整幅，输出 JPEG。对齐源码 StencilPrintingActivity:550 applyStickers
   * → StickerTask 的"照片+贴纸"语义；源码 StickerTask 合成算法不可考，这里用 ArkUI canvas 叠加近似。
   * @param photoUri 照片 uri
   * @param templateRawPath rawfile 内模板路径，如 'template/01_0001.png'
   * @param rawBytes 模板 PNG 字节（由调用方 resourceManager.getRawFileContent 读取，返回 Uint8Array）
   */
  static async composeStencilToJpeg(photoUri: string, rawBytes: Uint8Array, target: TargetSize,
                                    quality: number = 92): Promise<Uint8Array | undefined> {
    let photo: DecodedImage | undefined = undefined;
    let stencilPm: image.PixelMap | undefined = undefined;
    let canvasPm: image.PixelMap | undefined = undefined;
    try {
      canvasPm = await ImageUtil.createWhiteCanvas(target);
      if (!canvasPm) {
        return undefined;
      }
      const canvas = new drawing.Canvas(canvasPm);
      // 1) 照片 cover 铺满
      photo = await ImageUtil.decodeCover(photoUri, target);
      if (!photo) {
        return undefined;
      }
      const fullRect: common2D.Rect = { left: 0, top: 0, right: target.width, bottom: target.height };
      canvas.drawImageRect(photo.pixelMap, fullRect);
      // 2) 透明模板叠加到整幅（透明区透出照片，不透明区=边框/装饰）
      // Uint8Array 可能带 byteOffset，需切出精确 buffer 再交给 createImageSource
      const buf: ArrayBuffer = rawBytes.buffer.slice(rawBytes.byteOffset, rawBytes.byteOffset + rawBytes.byteLength) as ArrayBuffer;
      const src = image.createImageSource(buf);
      stencilPm = await src.createPixelMap({ desiredPixelFormat: image.PixelMapFormat.RGBA_8888 });
      src.release();
      canvas.drawImageRect(stencilPm, fullRect);
      return await ImageUtil.packJpeg(canvasPm, quality);
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `composeStencilToJpeg failed: ${JSON.stringify(e)}`);
      return undefined;
    } finally {
      photo?.pixelMap.release();
      stencilPm?.release();
      canvasPm?.release();
    }
  }

  /** 根据纸张尺寸返回目标像素（6寸/3寸，均 2:3） */
  static targetSizeForPaper(paperSize: string): TargetSize {
    if (paperSize === '3英寸') {
      return { width: 720, height: 1080 };
    }
    return { width: 1200, height: 1800 };
  }

  /** 根据 bMSize 介质码返回目标像素。
   *  0.0.13：6寸介质码已按源码 GetMediaSize(2)=1 修正（旧值 4 无源码依据）。 */
  static targetSizeForMSize(bMSize: number): TargetSize {
    if (bMSize === 1) {
      return { width: 1200, height: 1800 };
    }
    return { width: 720, height: 1080 };
  }
}

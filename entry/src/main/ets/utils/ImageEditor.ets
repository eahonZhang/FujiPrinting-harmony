import { image } from '@kit.ImageKit';
import { fileIo } from '@kit.CoreFileKit';
import { drawing, common2D } from '@kit.ArkGraphics2D';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';

const TAG: string = 'ImageEditor';
const DOMAIN: number = 0x0000;

/** 编辑参数（对应原 App 的 Editor / Filter / ColorProfile 面板） */
export class EditOptions {
  /** 旋转角度：0 / 90 / 180 / 270 */
  rotate: number = 0;
  flipH: boolean = false;
  flipV: boolean = false;
  /** 裁剪比例：original | 1:1 | 4:3 | 3:4 | 2:3 | 3:2 | 16:9 */
  cropRatio: string = 'original';
  /** 滤镜预设 */
  filter: string = 'none';
  brightness: number = 0;    // -100..100
  contrast: number = 0;      // -100..100
  saturation: number = 0;    // -100..100
  temperature: number = 0;   // -100(冷)..100(暖)
  sharpen: number = 0;       // 0..3
  autoEnhance: boolean = false;
  /** 日期水印：off | date | datetime */
  dateStamp: string = 'off';
  /** 水印颜色：white | orange（橙色仿胶片日期） */
  stampColor: string = 'white';
  /** AddDateActivity:56-61 List1 的日期格式（默认 dd/mm/yy） */
  dateFormat: string = 'dd/mm/yy';
  /** AddDateActivity:50-51 List2 的显示位置：bottom_left | bottom_right */
  datePosition: string = 'bottom_left';
  /** AddDateActivity:52-55 List3 的日期颜色：White | Black | Orange | Yellow */
  dateColor: string = 'White';

  clone(): EditOptions {
    const o = new EditOptions();
    o.rotate = this.rotate;
    o.flipH = this.flipH;
    o.flipV = this.flipV;
    o.cropRatio = this.cropRatio;
    o.filter = this.filter;
    o.brightness = this.brightness;
    o.contrast = this.contrast;
    o.saturation = this.saturation;
    o.temperature = this.temperature;
    o.sharpen = this.sharpen;
    o.autoEnhance = this.autoEnhance;
    o.dateStamp = this.dateStamp;
    o.stampColor = this.stampColor;
    o.dateFormat = this.dateFormat;
    o.datePosition = this.datePosition;
    o.dateColor = this.dateColor;
    return o;
  }

  isDefault(): boolean {
    return this.rotate === 0 && !this.flipH && !this.flipV && this.cropRatio === 'original' &&
      this.filter === 'none' && this.brightness === 0 && this.contrast === 0 && this.saturation === 0 &&
      this.temperature === 0 && this.sharpen === 0 && !this.autoEnhance && this.dateStamp === 'off';
  }
}

/** 解码后的 RGBA 原始像素 */
export interface RgbaImage {
  width: number;
  height: number;
  data: Uint8Array;
}

/** 矩形（浮点，像素坐标系） */
interface RectF {
  x: number;
  y: number;
  w: number;
  h: number;
}

/** 3x3 颜色矩阵 + 通道偏移 */
interface ColorMatrix {
  m: number[];
  add: number[];
}

/** 滤镜预设元数据（供 UI 展示） */
export interface FilterPreset {
  id: string;
  name: string;
}

export const FILTER_PRESETS: FilterPreset[] = [
  { id: 'none', name: '原图' },
  { id: 'vivid', name: '鲜艳' },
  { id: 'soft', name: '柔和' },
  { id: 'fresh', name: '清新' },
  { id: 'warm', name: '暖调' },
  { id: 'cool', name: '冷调' },
  { id: 'mono', name: '黑白' },
  { id: 'sepia', name: '复古' },
  { id: 'film', name: '胶片' }
];

export interface CropPreset {
  id: string;
  name: string;
}

export const CROP_PRESETS: CropPreset[] = [
  { id: 'original', name: '原图' },
  { id: '1:1', name: '1:1' },
  { id: '4:3', name: '4:3' },
  { id: '3:2', name: '3:2' },
  { id: '2:3', name: '2:3' },
  { id: '16:9', name: '16:9' }
];

const FILTER_MATRIX: Map<string, number[]> = new Map<string, number[]>();
FILTER_MATRIX.set('none', [1, 0, 0, 0, 1, 0, 0, 0, 1]);
FILTER_MATRIX.set('vivid', [1.22, -0.09, -0.05, -0.06, 1.18, -0.04, -0.03, -0.08, 1.19]);
FILTER_MATRIX.set('soft', [0.96, 0.04, 0.02, 0.03, 0.95, 0.03, 0.02, 0.04, 0.95]);
FILTER_MATRIX.set('fresh', [1.02, 0.04, 0.0, 0.0, 1.04, 0.02, 0.0, 0.05, 1.0]);
FILTER_MATRIX.set('warm', [1.07, 0.02, 0.0, 0.01, 1.01, 0.0, 0.0, 0.01, 0.93]);
FILTER_MATRIX.set('cool', [0.94, 0.01, 0.0, 0.0, 1.0, 0.03, 0.02, 0.02, 1.08]);
FILTER_MATRIX.set('mono', [0.299, 0.587, 0.114, 0.299, 0.587, 0.114, 0.299, 0.587, 0.114]);
FILTER_MATRIX.set('sepia', [0.393, 0.769, 0.189, 0.349, 0.686, 0.168, 0.272, 0.534, 0.131]);
FILTER_MATRIX.set('film', [1.06, -0.02, 0.0, -0.02, 1.03, 0.01, 0.0, 0.03, 0.96]);

/**
 * 纯 ArkTS 图像编辑引擎。
 *
 * 原 App 的滤镜 / 「富士自动修正」/ 色彩 profile 由 libffaipii.so、libfdia*.so 提供，
 * ARM 二进制无法移植到鸿蒙。这里用等价的像素算法实现：
 * - 自动修正 = 灰度世界白平衡 + 亮度直方图 1%/99% 拉伸 + 轻度锐化
 * - 滤镜 = 3x3 颜色矩阵（鲜艳/柔和/清新/暖调/冷调/黑白/复古/胶片）
 * - 调整 = 亮度/对比度/饱和度/色温 LUT + 颜色矩阵
 */
export class ImageEditor {
  /** 解码图片用于编辑（限制最长边，控制内存） */
  static async load(uri: string, maxSide: number = 1600): Promise<RgbaImage | undefined> {
    let fd: number = -1;
    try {
      // 缓存文件用 file:///data/... 形式，openSync 需要纯路径；媒体库 file://media/... 保持原样
      let path: string = uri;
      if (path.startsWith('file:///')) {
        path = path.substring(7);
      }
      const file = fileIo.openSync(path, fileIo.OpenMode.READ_ONLY);
      fd = file.fd;
      const source = image.createImageSource(fd);
      const info: image.ImageInfo = await source.getImageInfo();
      const srcW: number = info.size.width;
      const srcH: number = info.size.height;
      if (srcW <= 0 || srcH <= 0) {
        source.release();
        return undefined;
      }
      const k: number = Math.min(1, maxSide / Math.max(srcW, srcH));
      const w: number = Math.max(1, Math.round(srcW * k));
      const h: number = Math.max(1, Math.round(srcH * k));
      const opts: image.DecodingOptions = {
        desiredSize: { width: w, height: h },
        desiredPixelFormat: image.PixelMapFormat.RGBA_8888
      };
      const pm = await source.createPixelMap(opts);
      source.release();
      const buf = new ArrayBuffer(w * h * 4);
      await pm.readPixelsToBuffer(buf);
      pm.release();
      return { width: w, height: h, data: new Uint8Array(buf) };
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `load failed: ${JSON.stringify(e)}`);
      return undefined;
    } finally {
      if (fd >= 0) {
        try {
          fileIo.closeSync(fd);
        } catch (_e) {
          // ignore
        }
      }
    }
  }

  /** 生成预览 PixelMap（最长边 previewSide） */
  static async renderPreview(src: RgbaImage, opt: EditOptions, previewSide: number = 900): Promise<image.PixelMap | undefined> {
    try {
      const out = ImageEditor.render(src, opt, previewSide);
      const pm = await ImageEditor.toPixelMap(out);
      if (!pm) {
        return undefined;
      }
      ImageEditor.drawDateStamp(pm, opt, out.width, out.height);
      return pm;
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `renderPreview failed: ${JSON.stringify(e)}`);
      return undefined;
    }
  }

  /** 导出 JPEG：按相纸像素尺寸渲染 */
  static async exportJpeg(src: RgbaImage, opt: EditOptions, targetW: number, targetH: number,
                          quality: number = 92): Promise<Uint8Array | undefined> {
    try {
      const out = ImageEditor.render(src, opt, Math.max(targetW, targetH), targetW, targetH);
      const pm = await ImageEditor.toPixelMap(out);
      if (!pm) {
        return undefined;
      }
      ImageEditor.drawDateStamp(pm, opt, out.width, out.height);
      const packer = image.createImagePacker();
      try {
        const packOpts: image.PackingOption = { format: 'image/jpeg', quality: quality };
        const buffer: ArrayBuffer = await packer.packing(pm, packOpts);
        return new Uint8Array(buffer);
      } finally {
        packer.release();
        pm.release();
      }
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `exportJpeg failed: ${JSON.stringify(e)}`);
      return undefined;
    }
  }

  /** 导出到应用缓存目录，返回文件 uri */
  static async exportToCache(src: RgbaImage, opt: EditOptions, dir: string,
                              targetW: number, targetH: number): Promise<string> {
    const bytes = await ImageEditor.exportJpeg(src, opt, targetW, targetH, 94);
    if (!bytes) {
      return '';
    }
    const path: string = `${dir}/edit_${Date.now()}_${Math.floor(Math.random() * 1000)}.jpg`;
    const file = fileIo.openSync(path, fileIo.OpenMode.READ_WRITE | fileIo.OpenMode.CREATE | fileIo.OpenMode.TRUNC);
    try {
      const buf = new ArrayBuffer(bytes.length);
      const view = new Uint8Array(buf);
      view.set(bytes);
      fileIo.writeSync(file.fd, buf);
    } finally {
      fileIo.closeSync(file);
    }
    return 'file://' + path;
  }

  // ---------------- 渲染主流程 ----------------

  /**
   * 渲染：旋转/镜像 -> 比例裁剪 -> 重采样 -> 自动增强 -> 调色/滤镜 -> 锐化
   * 传入 outW/outH 时直接输出该尺寸，否则按 maxSide 等比缩放（预览）。
   */
  private static render(src: RgbaImage, opt: EditOptions, maxSide: number,
                        outW: number = 0, outH: number = 0): RgbaImage {
    let img: RgbaImage = ImageEditor.rotateFlip(src, opt.rotate, opt.flipH, opt.flipV);
    const ratio: number = ImageEditor.ratioValue(opt.cropRatio, img.width, img.height);
    const crop: RectF = ImageEditor.centerCrop(img.width, img.height, ratio);

    let tw: number = outW;
    let th: number = outH;
    if (tw > 0 && th > 0) {
      // 保持裁剪比例：在给定画幅内等比适配，避免非 2:3 裁剪被拉伸
      if (tw / th > ratio) {
        tw = Math.max(1, Math.round(th * ratio));
      } else {
        th = Math.max(1, Math.round(tw / ratio));
      }
    }
    if (tw <= 0 || th <= 0) {
      if (crop.w >= crop.h) {
        tw = Math.min(maxSide, Math.round(crop.w));
        th = Math.max(1, Math.round(tw / ratio));
      } else {
        th = Math.min(maxSide, Math.round(crop.h));
        tw = Math.max(1, Math.round(th * ratio));
      }
    }
    let out: RgbaImage = ImageEditor.resample(img, crop, tw, th);

    if (opt.autoEnhance) {
      out = ImageEditor.autoEnhance(out);
    }
    ImageEditor.applyColor(out, opt);
    if (opt.sharpen > 0) {
      out = ImageEditor.sharpen(out, opt.sharpen);
    }
    return out;
  }

  /** 按比例取居中裁剪矩形（ratio = 宽/高） */
  private static centerCrop(w: number, h: number, ratio: number): RectF {
    let cw: number = w;
    let ch: number = h;
    if (w / h > ratio) {
      cw = h * ratio;
    } else {
      ch = w / ratio;
    }
    return { x: (w - cw) / 2, y: (h - ch) / 2, w: cw, h: ch };
  }

  private static ratioValue(id: string, w: number, h: number): number {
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
    return w / h;
  }

  private static zeros(n: number): number[] {
    const arr: number[] = [];
    for (let i = 0; i < n; i++) {
      arr.push(0);
    }
    return arr;
  }

  /** 旋转 + 镜像（两趟，保证语义与所见一致） */
  private static rotateFlip(src: RgbaImage, rotate: number, flipH: boolean, flipV: boolean): RgbaImage {
    let cur: RgbaImage = src;
    const deg: number = ((rotate % 360) + 360) % 360;
    if (deg !== 0) {
      const swap: boolean = deg === 90 || deg === 270;
      const dw: number = swap ? cur.height : cur.width;
      const dh: number = swap ? cur.width : cur.height;
      const dst = new Uint8Array(dw * dh * 4);
      const sd = cur.data;
      for (let y = 0; y < dh; y++) {
        for (let x = 0; x < dw; x++) {
          let sx: number = 0;
          let sy: number = 0;
          if (deg === 90) {
            sx = y;
            sy = cur.height - 1 - x;
          } else if (deg === 180) {
            sx = cur.width - 1 - x;
            sy = cur.height - 1 - y;
          } else {
            sx = cur.width - 1 - y;
            sy = x;
          }
          const si: number = (sy * cur.width + sx) * 4;
          const di: number = (y * dw + x) * 4;
          dst[di] = sd[si];
          dst[di + 1] = sd[si + 1];
          dst[di + 2] = sd[si + 2];
          dst[di + 3] = sd[si + 3];
        }
      }
      cur = { width: dw, height: dh, data: dst };
    }

    if (!flipH && !flipV) {
      return cur;
    }
    const fw: number = cur.width;
    const fh: number = cur.height;
    const fd = new Uint8Array(fw * fh * 4);
    const sd2 = cur.data;
    for (let y = 0; y < fh; y++) {
      const sy2: number = flipV ? (fh - 1 - y) : y;
      for (let x = 0; x < fw; x++) {
        const sx2: number = flipH ? (fw - 1 - x) : x;
        const si: number = (sy2 * fw + sx2) * 4;
        const di: number = (y * fw + x) * 4;
        fd[di] = sd2[si];
        fd[di + 1] = sd2[si + 1];
        fd[di + 2] = sd2[si + 2];
        fd[di + 3] = sd2[si + 3];
      }
    }
    return { width: fw, height: fh, data: fd };
  }

  /** 双线性重采样（从 src 的 rect 区域映射到 tw x th） */
  private static resample(src: RgbaImage, rect: RectF, tw: number, th: number): RgbaImage {
    const dst = new Uint8Array(tw * th * 4);
    const sd = src.data;
    const sw: number = src.width;
    const sh: number = src.height;
    const scaleX: number = rect.w / tw;
    const scaleY: number = rect.h / th;

    for (let y = 0; y < th; y++) {
      let fy: number = rect.y + (y + 0.5) * scaleY - 0.5;
      if (fy < 0) {
        fy = 0;
      }
      if (fy > sh - 1) {
        fy = sh - 1;
      }
      const y0: number = Math.floor(fy);
      const y1: number = Math.min(sh - 1, y0 + 1);
      const wy: number = fy - y0;
      const row0: number = y0 * sw;
      const row1: number = y1 * sw;
      for (let x = 0; x < tw; x++) {
        let fx: number = rect.x + (x + 0.5) * scaleX - 0.5;
        if (fx < 0) {
          fx = 0;
        }
        if (fx > sw - 1) {
          fx = sw - 1;
        }
        const x0: number = Math.floor(fx);
        const x1: number = Math.min(sw - 1, x0 + 1);
        const wx: number = fx - x0;

        const i00: number = (row0 + x0) * 4;
        const i01: number = (row0 + x1) * 4;
        const i10: number = (row1 + x0) * 4;
        const i11: number = (row1 + x1) * 4;
        const di: number = (y * tw + x) * 4;

        const w00: number = (1 - wx) * (1 - wy);
        const w01: number = wx * (1 - wy);
        const w10: number = (1 - wx) * wy;
        const w11: number = wx * wy;

        dst[di] = sd[i00] * w00 + sd[i01] * w01 + sd[i10] * w10 + sd[i11] * w11;
        dst[di + 1] = sd[i00 + 1] * w00 + sd[i01 + 1] * w01 + sd[i10 + 1] * w10 + sd[i11 + 1] * w11;
        dst[di + 2] = sd[i00 + 2] * w00 + sd[i01 + 2] * w01 + sd[i10 + 2] * w10 + sd[i11 + 2] * w11;
        dst[di + 3] = 255;
      }
    }
    return { width: tw, height: th, data: dst };
  }

  /**
   * 富士自动修正的等价实现：
   * 1) 灰度世界白平衡（限制增益范围，避免偏色过度）
   * 2) 亮度直方图 1%/99% 分位拉伸
   * 3) 轻微提亮中间调
   */
  private static autoEnhance(img: RgbaImage): RgbaImage {
    const d = img.data;
    const total: number = img.width * img.height;
    const step: number = Math.max(1, Math.floor(total / 200000)) * 4;
    let sr: number = 0;
    let sg: number = 0;
    let sb: number = 0;
    let count: number = 0;
    const hist: number[] = ImageEditor.zeros(256);
    for (let i = 0; i < total * 4; i += step) {
      const r = d[i];
      const g = d[i + 1];
      const b = d[i + 2];
      sr += r;
      sg += g;
      sb += b;
      hist[Math.min(255, Math.round(0.299 * r + 0.587 * g + 0.114 * b))]++;
      count++;
    }
    if (count === 0) {
      return img;
    }
    const avgR: number = sr / count;
    const avgG: number = sg / count;
    const avgB: number = sb / count;
    const gray: number = (avgR + avgG + avgB) / 3;
    let gainR: number = gray / Math.max(1, avgR);
    let gainG: number = gray / Math.max(1, avgG);
    let gainB: number = gray / Math.max(1, avgB);
    gainR = Math.min(1.18, Math.max(0.85, gainR));
    gainG = Math.min(1.18, Math.max(0.85, gainG));
    gainB = Math.min(1.18, Math.max(0.85, gainB));

    // 1% / 99% 分位
    let acc: number = 0;
    let lo: number = 0;
    let hi: number = 255;
    const lowTarget: number = count * 0.01;
    const highTarget: number = count * 0.99;
    for (let v = 0; v < 256; v++) {
      acc += hist[v];
      if (acc >= lowTarget) {
        lo = v;
        break;
      }
    }
    acc = 0;
    for (let v = 0; v < 256; v++) {
      acc += hist[v];
      if (acc >= highTarget) {
        hi = v;
        break;
      }
    }
    if (hi - lo < 40) {
      lo = 0;
      hi = 255;
    }

    const lut: number[] = ImageEditor.zeros(256);
    for (let v = 0; v < 256; v++) {
      let x: number = (v - lo) * 255 / (hi - lo);
      if (x < 0) {
        x = 0;
      }
      if (x > 255) {
        x = 255;
      }
      // 中间调轻微提亮（gamma 0.96）
      lut[v] = Math.min(255, Math.max(0, Math.round(255 * Math.pow(x / 255, 0.96))));
    }

    for (let i = 0; i < d.length; i += 4) {
      d[i] = Math.min(255, Math.round(lut[d[i]] * gainR));
      d[i + 1] = Math.min(255, Math.round(lut[d[i + 1]] * gainG));
      d[i + 2] = Math.min(255, Math.round(lut[d[i + 2]] * gainB));
    }
    return img;
  }

  /** 亮度/对比度/饱和度/色温 + 滤镜矩阵，一次遍历完成 */
  private static applyColor(img: RgbaImage, opt: EditOptions): void {
    const d = img.data;
    const bright: number = opt.brightness * 1.27;              // -127..127
    const contrast: number = (100 + opt.contrast) / 100;        // 0..2
    const sat: number = (100 + opt.saturation) / 100;           // 0..2
    const temp: number = opt.temperature / 100;                 // -1..1

    const lut: number[] = ImageEditor.zeros(256);
    for (let v = 0; v < 256; v++) {
      let x: number = (v - 128) * contrast + 128 + bright;
      if (x < 0) {
        x = 0;
      }
      if (x > 255) {
        x = 255;
      }
      lut[v] = Math.round(x);
    }

    let fm: number[] = FILTER_MATRIX.get(opt.filter) ?? FILTER_MATRIX.get('none') ?? [1, 0, 0, 0, 1, 0, 0, 0, 1];
    // 叠加饱和度矩阵
    const sr: number = 0.213 * (1 - sat);
    const sg: number = 0.715 * (1 - sat);
    const sb: number = 0.072 * (1 - sat);
    const satM: number[] = [
      sr + sat, sg, sb,
      sr, sg + sat, sb,
      sr, sg, sb + sat
    ];
    fm = ImageEditor.mul3(satM, fm);

    const addR: number = temp > 0 ? temp * 26 : temp * 14;
    const addB: number = temp > 0 ? -temp * 20 : -temp * 24;

    const m00: number = fm[0];
    const m01: number = fm[1];
    const m02: number = fm[2];
    const m10: number = fm[3];
    const m11: number = fm[4];
    const m12: number = fm[5];
    const m20: number = fm[6];
    const m21: number = fm[7];
    const m22: number = fm[8];

    for (let i = 0; i < d.length; i += 4) {
      const r: number = lut[d[i]];
      const g: number = lut[d[i + 1]];
      const b: number = lut[d[i + 2]];
      let nr: number = m00 * r + m01 * g + m02 * b + addR;
      let ng: number = m10 * r + m11 * g + m12 * b;
      let nb: number = m20 * r + m21 * g + m22 * b + addB;
      d[i] = nr < 0 ? 0 : (nr > 255 ? 255 : nr);
      d[i + 1] = ng < 0 ? 0 : (ng > 255 ? 255 : ng);
      d[i + 2] = nb < 0 ? 0 : (nb > 255 ? 255 : nb);
    }
  }

  private static mul3(a: number[], b: number[]): number[] {
    const out: number[] = ImageEditor.zeros(9);
    for (let r = 0; r < 3; r++) {
      for (let c = 0; c < 3; c++) {
        out[r * 3 + c] = a[r * 3] * b[c] + a[r * 3 + 1] * b[3 + c] + a[r * 3 + 2] * b[6 + c];
      }
    }
    return out;
  }

  /** 非锐化掩模（3x3），strength 1..3 */
  private static sharpen(img: RgbaImage, strength: number): RgbaImage {
    const w: number = img.width;
    const h: number = img.height;
    const src = img.data;
    const dst = new Uint8Array(src.length);
    const k: number = strength >= 3 ? 0.85 : (strength === 2 ? 0.55 : 0.32);
    const center: number = 1 + 4 * k;

    for (let y = 0; y < h; y++) {
      const up: number = (y > 0 ? y - 1 : y) * w;
      const mid: number = y * w;
      const down: number = (y < h - 1 ? y + 1 : y) * w;
      for (let x = 0; x < w; x++) {
        const left: number = x > 0 ? x - 1 : x;
        const right: number = x < w - 1 ? x + 1 : x;
        const i: number = (mid + x) * 4;
        const iu: number = (up + x) * 4;
        const id: number = (down + x) * 4;
        const il: number = (mid + left) * 4;
        const ir: number = (mid + right) * 4;
        for (let c = 0; c < 3; c++) {
          const v: number = center * src[i + c] - k * (src[iu + c] + src[id + c] + src[il + c] + src[ir + c]);
          dst[i + c] = v < 0 ? 0 : (v > 255 ? 255 : v);
        }
        dst[i + 3] = 255;
      }
    }
    return { width: w, height: h, data: dst };
  }

  // ---------------- PixelMap / 水印 ----------------

  private static async toPixelMap(img: RgbaImage): Promise<image.PixelMap | undefined> {
    try {
      const buf = new ArrayBuffer(img.data.length);
      new Uint8Array(buf).set(img.data);
      const opts: image.InitializationOptions = {
        size: { width: img.width, height: img.height },
        pixelFormat: image.PixelMapFormat.RGBA_8888,
        alphaType: image.AlphaType.OPAQUE,
        editable: true
      };
      return await image.createPixelMapFromPixels(buf, opts);
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `toPixelMap failed: ${JSON.stringify(e)}`);
      return undefined;
    }
  }

  /** 生成默认日期文本 */
  /**
   * 生成日期文本。format 取自 AddDateActivity:56-61 的 6 种格式（ShareDataLocal.getDateFormat），
   * 默认 dd/mm/yy；datetime 模式在末尾追加时分（源码打印页 add_date_button 的时间水印）。
   */
  static dateText(mode: string, format: string = 'dd/mm/yy'): string {
    const now = new Date();
    const y: string = `${now.getFullYear()}`;
    const yy: string = y.substring(2);
    const m: string = ImageEditor.pad2(now.getMonth() + 1);
    const d: string = ImageEditor.pad2(now.getDate());
    let text: string = `${d}/${m}/${yy}`;
    switch (format) {
      case 'dd/mm/yyyy': text = `${d}/${m}/${y}`; break;
      case 'dd.mm.yyyy': text = `${d}.${m}.${y}`; break;
      case 'yyyy-mm-dd': text = `${y}-${m}-${d}`; break;
      case 'dd-mm-yy': text = `${d}-${m}-${yy}`; break;
      case 'mm-dd-yy': text = `${m}-${d}-${yy}`; break;
      default: break;
    }
    if (mode === 'datetime') {
      return `${text} ${ImageEditor.pad2(now.getHours())}:${ImageEditor.pad2(now.getMinutes())}`;
    }
    return text;
  }

  private static pad2(v: number): string {
    return v < 10 ? `0${v}` : `${v}`;
  }

  /** 在右下角绘制日期水印（仿胶片日期），带轻微阴影保证可读性 */
  private static drawDateStamp(pm: image.PixelMap, opt: EditOptions, w: number, h: number): void {
    if (opt.dateStamp === 'off') {
      return;
    }
    try {
      const text: string = ImageEditor.dateText(opt.dateStamp, opt.dateFormat);
      const font = new drawing.Font();
      const size: number = Math.max(20, Math.round(Math.min(w, h) * 0.038));
      font.setSize(size);
      const blob = drawing.TextBlob.makeFromString(text, font, drawing.TextEncoding.TEXT_ENCODING_UTF8);
      const tw: number = font.measureText(text, drawing.TextEncoding.TEXT_ENCODING_UTF8);
      const pad: number = Math.round(size * 0.9);
      // AddDateActivity:50-51 显示位置左下角/右下角
      const x: number = opt.datePosition === 'bottom_left' ? pad : Math.max(pad, w - tw - pad);
      const y: number = h - pad;

      const canvas = new drawing.Canvas(pm);
      const shadow = new drawing.Pen();
      shadow.setAntiAlias(true);
      const shadowColor: common2D.Color = { alpha: 110, red: 0, green: 0, blue: 0 };
      shadow.setColor(shadowColor);
      canvas.attachPen(shadow);
      canvas.drawTextBlob(blob, x + Math.max(1, size * 0.05), y + Math.max(1, size * 0.05));
      canvas.detachPen();

      const pen = new drawing.Pen();
      pen.setAntiAlias(true);
      // AddDateActivity:52-55 日期颜色 White/Black/Orange/Yellow；stampColor 为旧版兼容字段
      let textColor: common2D.Color = { alpha: 240, red: 255, green: 255, blue: 255 };
      if (opt.dateColor === 'Black') {
        textColor = { alpha: 240, red: 26, green: 26, blue: 26 };
      } else if (opt.dateColor === 'Orange' || opt.stampColor === 'orange') {
        textColor = { alpha: 245, red: 255, green: 132, blue: 0 };
      } else if (opt.dateColor === 'Yellow') {
        textColor = { alpha: 245, red: 255, green: 220, blue: 0 };
      }
      pen.setColor(textColor);
      canvas.attachPen(pen);
      canvas.drawTextBlob(blob, x, y);
      canvas.detachPen();
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `drawDateStamp failed: ${JSON.stringify(e)}`);
    }
  }

  /** 在已有 PixelMap 上叠加日期水印（供拼图/模板复用） */
  static drawStampOn(pm: image.PixelMap, mode: string, color: string): void {
    if (mode === 'off') {
      return;
    }
    const opt = new EditOptions();
    opt.dateStamp = mode;
    opt.stampColor = color;
    try {
      const info = pm.getImageInfoSync();
      ImageEditor.drawDateStamp(pm, opt, info.size.width, info.size.height);
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `drawStampOn failed: ${JSON.stringify(e)}`);
    }
  }

  /** 把 PixelMap 编码为 JPEG 字节（供相册缩略图等复用） */
  static async packJpeg(pm: image.PixelMap, quality: number = 88): Promise<Uint8Array | undefined> {
    const packer = image.createImagePacker();
    try {
      const opts: image.PackingOption = { format: 'image/jpeg', quality: quality };
      const buf: ArrayBuffer = await packer.packing(pm, opts);
      return new Uint8Array(buf);
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `packJpeg failed: ${JSON.stringify(e)}`);
      return undefined;
    } finally {
      packer.release();
    }
  }

  /**
   * 字节 -> 指定尺寸 JPEG（cover 语义：按目标宽高比居中裁剪后缩放）。
   * 供打印机内置相册原图按相纸尺寸转码，避免发送远大于相纸的原图。
   */
  static async bytesToSizedJpeg(bytes: Uint8Array, targetW: number, targetH: number,
                                quality: number = 92): Promise<Uint8Array | undefined> {
    let source: image.ImageSource | undefined = undefined;
    try {
      const buf = new ArrayBuffer(bytes.length);
      new Uint8Array(buf).set(bytes);
      source = image.createImageSource(buf);
      const info: image.ImageInfo = await source.getImageInfo();
      const srcW: number = info.size.width;
      const srcH: number = info.size.height;
      const ratio: number = targetW / targetH;
      let cropW: number = srcW;
      let cropH: number = srcH;
      if (srcW / srcH > ratio) {
        cropW = Math.max(1, Math.round(srcH * ratio));
      } else {
        cropH = Math.max(1, Math.round(srcW / ratio));
      }
      const region: image.Region = {
        size: { width: cropW, height: cropH },
        x: Math.floor((srcW - cropW) / 2),
        y: Math.floor((srcH - cropH) / 2)
      };
      const opts: image.DecodingOptions = {
        desiredRegion: region,
        desiredSize: { width: targetW, height: targetH },
        desiredPixelFormat: image.PixelMapFormat.RGBA_8888
      };
      const pm = await source.createPixelMap(opts);
      try {
        return await ImageEditor.packJpeg(pm, quality);
      } finally {
        pm.release();
      }
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `bytesToSizedJpeg failed: ${JSON.stringify(e)}`);
      return undefined;
    } finally {
      source?.release();
    }
  }

  /** 字节 -> PixelMap（打印机缩略图返回的 JPEG） */
  static async bytesToPixelMap(bytes: Uint8Array): Promise<image.PixelMap | undefined> {
    try {
      const buf = new ArrayBuffer(bytes.length);
      new Uint8Array(buf).set(bytes);
      const source = image.createImageSource(buf);
      const pm = await source.createPixelMap({
        desiredPixelFormat: image.PixelMapFormat.RGBA_8888
      });
      source.release();
      return pm;
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `bytesToPixelMap failed: ${JSON.stringify(e)}`);
      return undefined;
    }
  }

  /** 白色描边圆角标签（日期水印预览用，UI 辅助） */
  static stampLabel(mode: string): string {
    if (mode === 'date') {
      return '日期';
    }
    if (mode === 'datetime') {
      return '日期+时间';
    }
    return '关闭';
  }
}

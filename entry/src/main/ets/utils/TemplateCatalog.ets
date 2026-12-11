/**
 * 模板清单 —— 严格对齐安卓 StencilPrintingActivity.initView():281-290。
 *
 * 源码证据：
 * - :284-286 `for (String str : getAssets().list("template")) mImageList.add("template" + File.separator + str)`
 *   模板列表来自 assets/template 目录，交给 StencilPrintingAdapter 展示（:293-296）。
 * - :287-289 `for (String str2 : getAssets().list("template2")) mImageList2.add(str2.substring(0, str2.indexOf(".")))`
 *   template2 是"竖版"目录，只取去掉扩展名的名字，用于判断某模板是否可横竖切换：
 *   :322-326 `mImageList2.contains(substring)` 时 edit_switch_text（rotate）才可见；
 *   :416-425 点 rotate 在 template / template2 路径间替换。
 * - StencilPrintingAdapter:44 `Glide.load("file:///android_asset/thumbnail/" + str)` 缩略图来自 thumbnail/template。
 *
 * 有据边界（不臆造模板名）：
 * 反编译资源 `reference/android/resources/assets/` 中没有 template / template2 / thumbnail 目录
 * （图片资源按要求不入库），因此源码模板的**真实文件名与张数无法考证**。本类不编造任何模板名，
 * 只按源码行为读取鸿蒙侧对应目录 `rawfile/template` 与 `rawfile/template2`；目录不存在时返回空数组，
 * 由页面按源码 toast60（图片资源出错!请重新选择图片！）提示，与 StencilPrintingActivity:80-90
 * 入参为空时的处理语义一致。后续把模板图片放入 rawfile 对应目录即可生效。
 */
export class TemplateCatalog {
  /** 源码 getAssets().list("template") */
  static readonly ASSET_DIR: string = 'template';
  /** 源码 getAssets().list("template2") */
  static readonly ASSET_DIR2: string = 'template2';

  /** 对应 mImageList：assets/template 下的文件名（源码会拼 "template/" 前缀） */
  static async listTemplates(): Promise<string[]> {
    try {
      const mgr = getContext().resourceManager;
      return await mgr.getRawFileList(TemplateCatalog.ASSET_DIR);
    } catch (e) {
      return [];
    }
  }

  /** 对应 mImageList2：assets/template2 下文件名去掉扩展名（:288 substring(0, indexOf("."))） */
  static async listPortraitNames(): Promise<string[]> {
    try {
      const mgr = getContext().resourceManager;
      const list: string[] = await mgr.getRawFileList(TemplateCatalog.ASSET_DIR2);
      const names: string[] = [];
      for (const f of list) {
        const dot: number = f.indexOf('.');
        if (dot > 0) {
          names.push(f.substring(0, dot));
        }
      }
      return names;
    } catch (e) {
      return [];
    }
  }
}

/**
 * 打印机错误文案表 —— 唯一来源是安卓原版 APK 的 res/values-zh-rCN/strings.xml，
 * 由 apktool 从 /tmp/fushi.apk 解码得到（com.asdc.fushi 5.36.K01-CN）。
 *
 * 严禁臆造文案：本文件每个字符串都与 strings.xml 逐字一致，含末尾的英文句点。
 * 对应关系见安卓 HitiPPR_PrinterCommand.GetErrorMSG(String)（PrinterCommand.java:671-775）：
 * 打印机下发的 ASCII 错误码（如 "0401"）按码表映射到对应 ERROR_PRINTER_xxxx 文案。
 */

/** 错误码 → 安卓 strings.xml 文案（逐字一致） */
const ERROR_MSG: Map<string, string> = new Map<string, string>([
  ['0001', '请取走打印好的照片.'],
  ['0100', '0100: 请正确安装色带，并关闭打印机顶盖.'],
  ['0102', '0102: 打印机顶盖开启，请关闭.'],
  ['0201', '0201: 色带缺失，请检查色带并正确安装.'],
  ['0203', '0203: 不支持该色带，请检查.'],
  ['0300', '0300: 色带耗尽，请更换.'],
  ['0301', '0301: 色带异常，请阅读用户使用手册，排除错误.'],
  ['0302', '0302: 色带异常，请阅读用户使用手册，排除错误.'],
  ['0400', '0400: 请将打印纸放在正确的位置.'],
  ['0401', '0401: 打印纸用尽，请更换.'],
  ['0500', '0500: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0501', '0501: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0502', '0502: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0503', '0503: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0504', '0504: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0505', '0505: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0506', '0506: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0507', '0507: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0508', '0508: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0509', '0509: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0510', '0510: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0511', '0511: 卡纸，请阅读用户使用手册，排除错误.'],
  ['0600', '0600: 打印纸类型与色带不匹配'],
  ['1200', '1200: ADC 错误. 如需获得帮助，请联系经销商或代理商.'],
  ['1300', '1300: 升级固件失败，请重新升级，或重启打印机再进行升级.'],
  ['1500', '1500: 请检查打印纸进出口是否被异物阻塞，如果是，请清除异物再进行打印，如需获得帮助，请联系经销商或代理商.']
]);

/** 通用文案（安卓 strings.xml，逐字一致）。用 class 静态常量满足 ArkTS 严格类型要求 */
export class PrinterText {
  /** ERROR_PRINTER_0001 */
  static readonly REMOVE_PHOTO: string = '请取走打印好的照片.';
  /** ERROR_PRINTER_BUSY */
  static readonly BUSY: string = '打印机忙碌';
  /** ERROR_PRINTER_CONNECT —— 命令被拒/网络不可达时的标准文案 */
  static readonly CONNECT: string = '当前网络连接下无法打印，请检查您的WI-FI连接状态，打印时请勿切换到其他可用网络.';
  /** ERROR_PRINTER_TIMEOUT */
  static readonly TIMEOUT: string = '连接超时，请按照下列步骤执行：\n-断开当前Wi-Fi连接.\n-重启打印机.\n-重启手机Wi-Fi并连接打印机Wi-Fi.';
  /** ERROR_PRINTER_UNKNOWN */
  static readonly UNKNOWN: string = '未知错误';
  /** ERROR_PRINTER_INITIALIZING */
  static readonly INITIALIZING: string = '打印机正在初始化';
  /**
   * PRINT_WAITING —— 安卓 GetPrinterStatus(1)=IDLE(空闲/就绪)。
   * 源码 strings.xml 未定义 PRINTER_STATUS_IDLE 的中文，用户选定用 PRINT_WAITING
   * "打印机待机中" 作就绪展示；逐字取自 values-zh-rCN/strings.xml:129。
   */
  static readonly STANDBY: string = '打印机待机中';
  /** ERROR_PRINTER_STATE_UNUSUAL */
  static readonly STATE_UNUSUAL: string = '打印机异常';
  /** ERROR_PRINTER_CHECKED */
  static readonly CHECKED: string = '如问题已解决，请重新发送照片.';
  /** PRINT_BUSY */
  static readonly PRINTING: string = '正在打印···';

  // ===== 以下逐字取自 values-zh-rCN/strings.xml 的交互提示（全量源码审计第二节）=====
  /** toast39 (strings.xml:581) */
  static readonly NO_PRINTER_FOUND: string = '未发现打印机！';
  /** clean_processing (strings.xml:212) */
  static readonly CLEANING: string = '正在清洁，请稍后···';
  /** GET_ALBUM_NAME_NUMBERS_FAILED (strings.xml:97) */
  static readonly GET_ALBUM_FAILED: string = '获取相册信息失败';
  /** printer_type_tip_one (strings.xml:414) */
  static readonly FLIP_PRODUCT: string = '请上下反转产品';
  /** print_completed (strings.xml:356) —— 打印完成态状态栏文案 */
  static readonly PRINT_COMPLETED: string = '打印完成';
  /** toast33 (strings.xml:575) */
  static readonly SELECT_PHOTO: string = '请选择要打印的图片';
}

/**
 * 对齐安卓 HitiPPR_PrinterCommand.GetErrorMSG(String str)：
 * str 形如 "0401:xxx"，取冒号前的错误码，按码表返回文案；未命中返回 UNKNOWN。
 * 也兼容直接传入纯错误码（如 "0401"）。
 */
export function getErrorMSG(desc: string): string {
  if (desc.length === 0) {
    return PrinterText.UNKNOWN;
  }
  let code: string = desc;
  const colon: number = desc.indexOf(':');
  if (colon > 0) {
    code = desc.substring(0, colon);
  }
  const msg: string | undefined = ERROR_MSG.get(code);
  return msg ?? PrinterText.UNKNOWN;
}

/** 判断错误描述串是否是"请取走照片"(0001)，对齐安卓 contains(ERROR_CODE_PRINTER_0001) */
export function isRemovePhotoError(desc: string): boolean {
  return desc.includes('0001');
}

/** 供测试断言：错误码表条目数 */
export function errorCodeCount(): number {
  return ERROR_MSG.size;
}

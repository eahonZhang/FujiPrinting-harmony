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

  // ===== Wi-Fi / 路由器设置页文案（源码 WifiSettingsActivity / RouteSettingsActivity）=====
  /** wifi_settings (strings.xml:660) —— 打印机 Wi-Fi 设置页标题 */
  static readonly WIFI_SETTINGS: string = '打印机Wi-Fi设置';
  /** router_settings (strings.xml:449) —— 路由器设置页标题 */
  static readonly ROUTER_SETTINGS: string = '路由器设置';
  /** router_setting_completed (strings.xml:448) */
  static readonly ROUTER_SETTING_COMPLETED: string = '配网成功，请保持手机 Wi‑Fi 连接到当前设置的路由器下';
  /** toast45 (strings.xml:588) */
  static readonly TOAST_ROUTE_OFF_FAIL: string = '关闭路由模式失败';
  /** toast46 (strings.xml:589) */
  static readonly TOAST_ROUTE_SWITCH_FAIL: string = '切换路由模式失败';
  /** toast47 (strings.xml:590) */
  static readonly TOAST_PRINTER_NOT_CONNECTED: string = '打印机未连接';
  /** config_network (strings.xml:222) —— 路由器设置页 save 按钮文案，固定不随开关变化 */
  static readonly CONFIG_NETWORK: string = '配网';
  /** wifi_setting (strings.xml:658) —— 打印机 Wi-Fi 设置页确认按钮文案 */
  static readonly WIFI_SETTING: string = 'Wi-Fi设置';
  /** open_router_mode (strings.xml:309) —— 开关标签 */
  static readonly OPEN_ROUTER_MODE: string = '开启路由器（Infra Mode）模式';
  /** printer_wifi_ssid (strings.xml:417) */
  static readonly PRINTER_WIFI_SSID: string = '打印机 Wi-Fi SSID';
  /** password (strings.xml:316) */
  static readonly PASSWORD: string = '密码';
  /** password_wifi (strings.xml:318) */
  static readonly PASSWORD_WIFI: string = 'Wi-Fi 密码';
  /** please_enter (strings.xml:344) */
  static readonly PLEASE_ENTER: string = '请输入Wi-Fi SSID';
  /** please_input_a_password (strings.xml:345) */
  static readonly PLEASE_INPUT_PASSWORD: string = '请输入密码';
  /** this_password_accepts_only_5_or_13_characters (strings.xml:539) —— 一代热点密码校验 */
  static readonly PWD_ONLY_5_OR_13: string = '此密码仅接受5或13个字符';
  /** toast6 (strings.xml:604) */
  static readonly TOAST6_CONNECT_FIRST: string = '请先连接打印机';
  /** toast48 (strings.xml:591) */
  static readonly TOAST48_ROUTE_OFF_OK: string = '关闭路由模式成功';
  /** toast49 (strings.xml:592) */
  static readonly TOAST49_ROUTE_ON_OK: string = '开启路由模式成功';
  /** toast50 (strings.xml:594) */
  static readonly TOAST50_SECURITY_FAIL: string = '修改打印机安全数据失败';
  /** toast51 (strings.xml:595) */
  static readonly TOAST51_MODIFYING: string = '正在修改Wi-Fi设置';
  /** toast53 (strings.xml:597) */
  static readonly TOAST53_SSID_PREFIX: string = 'SSID 修改为：';
  /** toast54 (strings.xml:598) */
  static readonly TOAST54_NFC_NEXT: string = '请继续修改NFC设置';
  /** toast58 (strings.xml:602) */
  static readonly TOAST58_DONE: string = '设置完成!';
  /** understand_the_message (strings.xml:636) —— 配网成功对话框按钮 */
  static readonly UNDERSTAND: string = '知道了';

  // ===== 打印确认页画质文案（源码 activity_print2.xml:40-42 + strings.xml）=====
  /** normal_quality (values-zh-rCN/strings.xml) —— 标准画质 */
  static readonly QUALITY_NORMAL: string = '标准';
  /** fine_quality (strings.xml) —— fine 按钮 = HOD（Print2ProActivity:988 isHOD=true） */
  static readonly QUALITY_FINE_HOD: string = 'HOD';
  /** print_preview (strings.xml:376) —— 打印预览页标题（PrintPreViewActivity:47） */
  static readonly PRINT_PREVIEW: string = '打印预览';
  /** smooth (strings.xml) —— 光面效果（activity_print2.xml:32 smooth，isTexture=false） */
  static readonly TEXTURE_SMOOTH: string = '光面效果';
  /** suede (strings.xml) —— 绒面效果（activity_print2.xml:33 suede，isTexture=true） */
  static readonly TEXTURE_SUEDE: string = '绒面效果';

  // ===== 证件照换背景页文案（源码 activity_id_photo_replace_back.xml + strings.xml）=====
  /** replace_background (strings.xml:435) —— 换背景页标题 */
  static readonly REPLACE_BACKGROUND: string = '更换背景';
  /** original_photo / White / blue / red_text —— 四个背景按钮 */
  static readonly BG_ORIGINAL: string = '原图';
  static readonly BG_WHITE: string = '白色';
  static readonly BG_BLUE: string = '蓝色';
  static readonly BG_RED: string = '红色';

  // ===== 证件照排版预览页文案（源码 activity_layout_preview.xml + strings.xml）=====
  /** layout_preview (strings.xml:280) */
  static readonly LAYOUT_PREVIEW: string = '证件照预览';
  /** enlarge / narrow / replace / rotate —— 预览页四按钮 */
  static readonly PREVIEW_ENLARGE: string = '放大';
  static readonly PREVIEW_NARROW: string = '缩小';
  static readonly PREVIEW_REPLACE: string = '替换';
  static readonly PREVIEW_ROTATE: string = '旋转';

  /** 拼图链文案 —— 全部取自 values-zh-rCN/strings.xml，禁止臆造 */
  static readonly PUZZLE_PRINTING: string = '拼图打印';   // puzzle_printing:430
  static readonly PUZZLE_TITLE: string = '拼图';          // printer_template:413
  static readonly NEXT_STEP: string = '下一步';           // next_step:294（activity_top.xml top_next）
  static readonly PUZZLE_TWO: string = '二拼';            // two_pieces:635
  static readonly PUZZLE_THREE: string = '三拼';          // three_pieces:543
  static readonly PUZZLE_FOUR: string = '四拼';           // four_pieces:251
  static readonly PUZZLE_FIVE: string = '五拼';           // five_pieces:249
  static readonly PUZZLE_SIX: string = '六拼';            // six_pieces:473
  static readonly PUZZLE_SEVEN: string = '七拼';          // seven_pieces:469
  static readonly PUZZLE_EIGHT: string = '八拼';          // eight_pieces:241
  static readonly PUZZLE_NINE: string = '九拼';           // nine_pieces:302
  static readonly INCH_THREE: string = '3寸';             // three_inch:542
  static readonly INCH_FOUR: string = '4寸';              // four_inch:250
  static readonly INCH_FIVE: string = '5寸';              // five_inch:248
  static readonly LIFE_FOURFOLD: string = '人生四格';      // person_four_piece:331
  /** PuzzlueActivity:369-407 四按钮的未选中/缩放边界提示（toast14/15/8/59） */
  static readonly TOAST_SELECT_ZOOM_IN: string = '请先选择放大图片';   // toast14:552
  static readonly TOAST_SELECT_ZOOM_OUT: string = '请先选择缩小图片';  // toast15:553
  static readonly TOAST_SELECT_PHOTO: string = '请选择图片';           // toast8:631
  static readonly TOAST_CANNOT_ZOOM: string = '暂无法缩放';            // toast59:603
  /** PuzzlueActivity:616-624 imageSaveFailureDialog → idcard_imagesave_failure:270 */
  static readonly IMAGE_SAVE_FAILURE: string = '图片未保存成功，是否返回首页重新编辑？';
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

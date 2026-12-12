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
  /** wifi_settings (strings.xml:660) —— 打印机 Wi-Fi 设置页标题（WifiPage.title()） */
  static readonly WIFI_SETTINGS: string = '打印机Wi-Fi设置';
  /** router_settings (strings.xml:449) —— 路由器设置页标题（WifiPage.title()） */
  static readonly ROUTER_SETTINGS: string = '路由器设置';
  /** wifi_mode_settings (strings.xml:657) —— activity_printer_settings.xml:26 侧栏菜单项 wifi_setting_text */
  static readonly WIFI_MODE_SETTINGS: string = '打印机Wi-Fi热点设置';
  /** router_mode_settings (strings.xml:447) —— activity_printer_settings.xml:30 侧栏菜单项 router_setting_text */
  static readonly ROUTER_MODE_SETTINGS: string = '路由器模式(Infra Mode)设置';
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

  // ===== 模板打印链文案（StencilPrintingActivity / TemplateAlbumEditActivity / StencilPreViewActivity / PhotoPreviewActivity）=====
  /** stencil_printing (strings.xml) —— 模板打印页标题 */
  static readonly STENCIL_PRINTING: string = '模板打印';
  /** photo_preview —— PhotoPreviewActivity 标题 */
  static readonly PHOTO_PREVIEW: string = '相机拍照预览';
  /** photo_edit —— TemplateAlbumEditActivity 标题 */
  static readonly PHOTO_EDIT: string = '图片编辑';
  /** complete —— 模板编辑页 top_next */
  static readonly COMPLETE: string = '完成';
  /** reset —— edit_cancel_text */
  static readonly RESET: string = '重置';
  /** save —— edit_save_text */
  static readonly SAVE: string = '保存';
  /** rotate —— edit_switch_text（模板横/竖版切换） */
  static readonly ROTATE: string = '旋转';
  /** add_text —— edit_text_moudle */
  static readonly ADD_TEXT: string = '添加文字';
  /** Coloring —— edit_text_pan */
  static readonly COLORING: string = '调色';
  /** filter —— edit_text_bian */
  static readonly FILTER: string = '滤镜';
  /** template_layout —— stencil_text（源码 visibility=gone） */
  static readonly TEMPLATE_LAYOUT: string = '模板';
  /** photo_edit_please */
  static readonly PHOTO_EDIT_PLEASE: string = '请先编辑图片';
  /** photo_save_please */
  static readonly PHOTO_SAVE_PLEASE: string = '请先保存图片';
  /** photo_save_all_please */
  static readonly PHOTO_SAVE_ALL_PLEASE: string = '请继续为其他所选图片添加模板';
  /** photo_select_template_please */
  static readonly PHOTO_SELECT_TEMPLATE_PLEASE: string = '请添加模板';
  /** edit_save */
  static readonly EDIT_SAVE_OK: string = '保存图片成功';
  /** edit_save_failure2 */
  static readonly EDIT_SAVE_FAILURE: string = '保存图片失败';
  /** image_processing_failure */
  static readonly IMAGE_PROCESSING_FAILURE: string = '图片处理失败';
  /** toast60 —— 图片资源/入参为空时提示并 finish */
  static readonly TOAST60_IMAGE_ERROR: string = '图片资源出错!请重新选择图片！';
  /** photo_unsave_tip */
  static readonly PHOTO_UNSAVE_TIP: string = '是否放弃当前图片编辑？';
  /** Edit —— PhotoPreviewActivity 的 photo_edit 按钮 */
  static readonly EDIT: string = '编辑';
  /** correction —— preview_switch（富士自动修正开关） */
  static readonly CORRECTION: string = '富士自动修正';
  /** operating_instructions —— meiji_explain_image 的 contentDescription */
  static readonly OPERATING_INSTRUCTIONS: string = '操作说明';
  /** meiji_complain —— meijiExplainDialog 的说明文案 */
  static readonly MEIJI_COMPLAIN: string = '色彩更鲜亮，已做过图片修正的不建议开启.';
  /** toast16 —— 份数上限 */
  static readonly TOAST16_MAX_COPIES: string = '打印机一次最多只能打印20张！';
  /** toast17 —— 份数下限 */
  static readonly TOAST17_MIN_COPIES: string = '打印份数不能为零！';

  // ===== 设置 / 维护域文案（AddDateActivity / CleanModeActivity / ColorBandRemindActivity / 侧栏菜单）=====
  static readonly ADD_DATE_SETTING: string = '照片增加日期设置';
  static readonly ADD_DATE_CONTENT: string = '自动为您的照片增加日期！照片上显示的日期为照片被拍摄时的日期，如照片档案无日期信息，则该张照片无法显示日期。请注意，日期显示位置为相片的左下角或右下角，请留意您的相片方向。';
  static readonly ADD_DATE_WARN: string = '此功能目前不支持来自SD卡的照片';
  static readonly DATE_TYPE: string = '日期格式';
  static readonly DISPLAY_POSITION: string = '显示位置';
  static readonly DATE_COLOR: string = '日期颜色';
  static readonly BOTTOM_LEFT: string = '左下角';
  static readonly BOTTOM_RIGHT: string = '右下角';
  static readonly COLOR_WHITE: string = '白色';
  static readonly COLOR_BLACK: string = '黑色';
  static readonly COLOR_ORANGE: string = '橙色';
  static readonly COLOR_YELLOW: string = '黄色';
  static readonly CLEAN_MODE: string = '清洁模式';
  static readonly STEP1: string = '步骤1.';
  static readonly STEP1_CONTENT: string = '取出纸匣内的相纸，接着放入分纸器。';
  static readonly STEP2: string = '步骤2.';
  static readonly STEP2_CONTENT: string = '放入清洁纸前，先将其正反面的黄色保护膜撕去。';
  static readonly STEP3: string = '步骤3.';
  static readonly STEP3_CONTENT: string = '请确定清洁纸正面朝上，依照箭头方向将清洁纸放入纸匣内。';
  static readonly STEP4: string = '步骤4.';
  static readonly STEP4_CONTENT: string = '取出打印机内的盒式色带，并将色带门关起。\n按下一步开始执行清洁程序';
  static readonly CLEAN_PROCESSING: string = '正在清洁，请稍后···';
  static readonly CLEAN_END: string = '已清洁完毕，请移除清洁纸与分纸片';
  static readonly PREVIOUS_STEP: string = '上一步';
  static readonly TOAST44_CLEAN_DONE: string = '清洁打印机执行完成';
  static readonly DETERMINE: string = '确定';
  static readonly CLICK_OK_RETRY: string = '点击确定重试';
  static readonly CLEAN_ERROR_COVER_NOT_OPEN: string = '请取出色带盒并移除打印纸';
  static readonly RIBBON_REMINDING: string = '剩余色带提醒设置';
  static readonly RIBBON_REMINDING_TITLE: string = '剩余色带提醒设置';
  static readonly IS_SAVE_PHOTOS_NUM: string = '剩余色带提醒功能是否提示';
  static readonly IS_SAVE_PHOTOS_DESC2: string = '以上数据，仅供参考，多部手机打印，电脑打印等原因会导致误差，可选择性使用该功能。';
  static readonly ALREADY_PRINTED: string = '已打印：';
  static readonly LEFTOVER_PRINTED: string = '还可打印：';
  static readonly LEFTOVER_PRINTED_REMIND: string = '（请及时更换色带）';
  static readonly PRINTER_NUMBER: string = '打印机序列号：';
  static readonly RETURN_TO_ZERO: string = '重置';
  static readonly RETURN_TO_ZERO_TIP: string = '如有误差，请更换新色带后再归零：';
  static readonly SHEET: string = '张';
  static readonly RESETTING_SUCCESS: string = '重置成功';
  static readonly TWENTY_MINUTES: string = '20分钟';
  static readonly SIXTY_MINUTES: string = '60分钟';
  /** please_connect_the_printer —— activity_auto_poweroff_setting.xml 的 disconnectText 页面内提示。
   *  注意与 toast42「请连接打印机，再进行设置」是两个不同资源，不可混用。 */
  static readonly PLEASE_CONNECT_PRINTER: string = '请先连接打印机，再进行设置';
  static readonly TOAST43_SETTING_DONE: string = '设置完成';
  static readonly I2_SETTING_TITLE: string = '富士自动修正功能';
  static readonly CLEAR_CACHE: string = '清理缓存';
  static readonly TOAST7_CLEAR_CACHE: string = '是否清除缓存？';
  static readonly TOAST4_YES: string = '是';
  static readonly TOAST5_NO: string = '否';
  static readonly HELP: string = '使用帮助';
  static readonly UPDATE_FIRMWARE_ROLL: string = '打印机固件降级';
  static readonly SWITCH_PRINTER: string = '连接打印机';
  static readonly WIFI_SETTING_CONTENT: string = '此Wi-Fi不可用于上网，打印过程中请保持连接,点击将跳转到手机系统设置的Wi-Fi设置页面';
  static readonly ADD_PRINTER: string = '添加打印机';
  static readonly TOAST68_ADD_CURRENT: string = '添加当前连接';
  static readonly TOAST69_CONFIRM: string = '连接当前Wi-Fi并添加?';
  static readonly TOAST70_CONNECT_PRINTER: string = '连接当前打印机?';
  static readonly TOAST71_SWITCHING: string = '正在切换Wi-Fi';
  static readonly TOAST37_ADD: string = '添加';
  static readonly CANCEL: string = '取消';
  static readonly TOAST35_ALREADY_ADDED: string = '当前打印机已添加，请勿重复添加';
  static readonly TOAST25_CONNECT_FAIL: string = '连接失败！';
  static readonly TOAST27_TIMEOUT: string = '连接超时!';
  static readonly TOAST38_SCANNING: string = '正在扫描打印机';
  static readonly APPENDIX1: string = '《收集个人信息明示清单》';
  static readonly APPENDIX3: string = '《第三方信息共享清单》';
  static readonly PRIVACY: string = '《隐私政策》';
  static readonly SERVICE: string = '《服务协议》';
  static readonly SERVICE_PRIVACY_ABSTRACT: string = '《隐私政策摘要》';
  static readonly PROTECT_DIALOG_CONTENT: string = '感谢您下载富士打印!\n我们非常重视您的个人信息和隐私保护。为了更好地保障您的个人权益，在使用我们的产品前，请您务必审慎阅读、充分理解《隐私政策》、《收集个人信息明示清单》、《第三方信息共享清单》、《儿童个人信息保护政策》，我们会按照上述政策收集、存储、保护和使用您的个人信息。\n基于您的明示授权，我们会在必要范围内获取您的地理位置（为您提供个性化服务体验）、设备信息（以保障财产安全）、存储等权限或信息，您有权拒绝授权。更多详情敬请参阅上述条款。如您同意，请点击“同意”开始接受我们的服务。';
  static readonly DISAGREE: string = '不同意';
  static readonly AGREE: string = '同意';
  static readonly HELP_GENERAL_TITLE: string = '一般打印';
  static readonly HELP_GENERAL_TEXT: string = '剪切、滤镜、饱和度、拼图多种编辑功能应有尽有';
  static readonly HELP_PUZZLE_TITLE: string = '拼图打印';
  static readonly HELP_PUZZLE_TEXT: string = '34种拼图模板，多种组合，小巧尺寸，DIY剪裁';
  static readonly HELP_RAPID_TEXT: string = '相册→选择相片→富士自动修正→打印，轻松4步即可搞定';
  static readonly HELP_STENCIL_TITLE: string = '证件照打印';
  static readonly HELP_STENCIL_TEXT: string = '提供各国签证、身份证、护照、驾驶证、结婚证等多种尺寸证件照';
  static readonly HELP_DOCUMENT_TITLE: string = '模板打印';
  static readonly HELP_DOCUMENT_TEXT: string = '31种个性模板任意挑选';
  static readonly CURRENT_WIFI: string = '当前已连接：';
  static readonly SCANNING_PRINTER: string = '正在扫描打印机···';
  static readonly WIFI_LIST: string = '当前扫描到的Wi-Fi列表：';

  // ===== 第四批：activity_print.xml 统计区 / is_save_picture / 四套编辑 tab =====
  /** print_sheets_2 —— activity_print.xml:53 统计区「文件数量：」 */
  static readonly PRINT_SHEETS_2: string = '文件数量：';
  /** total —— :57 「合      计：」（源码为 6 个不换行空格 U+00A0，逐字保留） */
  static readonly TOTAL_LABEL: string = '合\u00a0\u00a0\u00a0\u00a0\u00a0\u00a0计：';
  /** photos —— :59 「张照片」 */
  static readonly PHOTOS_UNIT: string = '张照片';
  /** print_status —— :62 「打印状态：」 */
  static readonly PRINT_STATUS: string = '打印状态：';
  /** send —— :66 「已 打 印：」（源码用 U+00A0 分隔，逐字保留） */
  static readonly SEND_LABEL: string = '已\u00a0打\u00a0印：';
  /** is_save_photos —— :75 是否保存所编辑图片至手机相册？ */
  static readonly IS_SAVE_PHOTOS: string = '是否保存所编辑图片至手机相册？';
  /** watermark_photos —— :6 add_date_button */
  static readonly WATERMARK_PHOTOS: string = '照片添加日期水印';
  /** notprint —— PrintActivity:161 printState 初值 */
  static readonly NOTPRINT: string = '未打印';
  /** ready —— 源码 ready，:804/:927 回落到已准备 */
  static readonly READY: string = '已准备';
  /** printing —— 源码 printing（区别于已有 PRINTING='正在打印···' 的错误状态串） */
  static readonly PRINT_STATE_PRINTING: string = '正在打印';
  /** sending —— :870 */
  static readonly SENDING: string = '正在发送';
  /** startcheck —— :692/:836 */
  static readonly STARTCHECK: string = '检测打印机';
  /** endcheck —— :698/:842 */
  static readonly ENDCHECK: string = '检测完成';
  /** print_completed —— :706/:885 */
  static readonly PRINT_COMPLETED_STATE: string = '打印完成';
  /** jamPaper_done —— :820/:980 */
  static readonly JAMPAPER_DONE: string = '排纸完成';
  /** jamPaper_doing —— :1004 */
  static readonly JAMPAPER_DOING: string = '正在排纸';
  /** jamPaper_auto —— PrintActivity.jamPaperProcess 卡纸弹窗唯一按钮，strings.xml:276 */
  static readonly JAM_PAPER_AUTO: string = '自动排出';
  /** PAPER_JAM_MESSAGE —— PrintActivity.jamPaperProcess 卡纸弹窗正文，strings.xml:109 */
  static readonly PAPER_JAM_MESSAGE: string = '卡纸！请按如下步骤操作：\n1.打开打印机顶盖.\n2.取出色带.\n3.关闭打印机顶盖.\n4.点击"自动排纸"按钮.\n排纸完成后请将色带装回.\n如问题未解决，请联系经销商';
  /** shear —— 四套编辑布局的剪切 tab */
  static readonly SHEAR: string = '剪切';
  /** printer_template —— local_album_edit_layout / activity_id_photo_edit_layout 的「拼图」 */
  static readonly PRINTER_TEMPLATE: string = '拼图';
  /** toast743 —— activity_template_edit_addtext.xml contentinfo_tv「文字内容:」 */
  static readonly TEXT_CONTENT: string = '文字内容:';
  /** toast744 —— contentinfo_tv1「文字字体:」 */
  static readonly TEXT_FONT: string = '文字字体:';
  /** toast746 —— contentinfo_tv2「文字颜色:」 */
  static readonly TEXT_COLOR: string = '文字颜色:';
  /** toast745 —— AddTextFragment 的字体候选标签（源码 strings.xml:toast745） */
  static readonly TEXT_FONT_LABEL: string = '字体';

  // ===== 第五批：相册域（activity_local_album.xml / activity_file_list.xml）与 2Pro（activity_print2.xml）=====
  /** mobile_album —— LocalAlbumActivity:127 topTitle */
  static readonly MOBILE_ALBUM: string = '手机相册';
  /** file_list —— top_file_list（文件列表 Tab） */
  static readonly FILE_LIST: string = '文件列表';
  /** time_list —— top_time_list（日期列表 Tab，点击进 FileListActivity） */
  static readonly TIME_LIST: string = '日期列表';
  /** printer_memory_card —— memory_card 按钮文案 */
  static readonly PRINTER_MEMORY_CARD: string = '打印机记忆卡';
  /** camera_camera —— camera 按钮文案 */
  static readonly CAMERA_CAMERA: string = '相机拍照';
  /** Album_initialization —— 相册初始化提示 */
  static readonly ALBUM_INITIALIZATION: string = '相册初始化中···';
  /** printer_connection_state_off —— LocalAlbumActivity:258 记忆卡未连接提示 */
  static readonly PRINTER_CONNECTION_STATE_OFF: string = '未连接打印机';
  /** permission_camera_tip —— LocalAlbumActivity:225 相机权限说明 */
  static readonly PERMISSION_CAMERA_TIP: string = '为了使用手机相机拍照，以便于为您提供打印相机拍照图片的服务，应用需要申请相机权限';
  /** print_scenery —— activity_print2.xml scenery(默认 checked=true) */
  static readonly PRINT_SCENERY: string = '风景色彩';
  /** print_figure —— activity_print2.xml figure */
  static readonly PRINT_FIGURE: string = '人物色彩';
  /** print_copies / print_sheets / print_size —— activity_print2.xml 三个标签 */
  static readonly PRINT_COPIES: string = '打印份数：';
  static readonly PRINT_SHEETS: string = '文件数量：';
  static readonly PRINT_SIZE: string = '打印尺寸：';

  // ===== 连接门槛 / 设置结果（MainActivity.onClick 与 AutoPoweroffSetting 的 toast 分支）=====
  /** toast42 —— AutoPoweroffSetting:154 未连接时禁用开关的页内提示 */
  static readonly TOAST42_CONNECT_THEN_SET: string = '请连接打印机，再进行设置';
  /** toast78 —— MainActivity:1273/1284/1302 固件更新/降级分支未连接 */
  static readonly TOAST78_CONNECT_FIRST: string = '请先连接打印机';
  /** toast79 —— MainActivity:1282/1294 固件版本已是最新 */
  static readonly TOAST79_ALREADY_LATEST: string = '当前打印机固件版本已是最新版本。';
  /** PRINTER_II_SETSLEEPTIME_FAILURE —— 自动关机设置失败 */
  static readonly SET_SLEEPTIME_FAILURE: string = '设置失败。请重试。';

  // ===== 打印 / 数据处理进展状态（逐字取自 strings.xml，替换原先自造的状态串）=====
  /** PRINT_BUSY */
  static readonly PRINT_BUSY: string = '正在打印···';
  /** DATA_DELIVERY */
  static readonly DATA_DELIVERY: string = '正在发送···';
  /** print_done */
  static readonly PRINT_DONE: string = '打印完成';
  /** NO_SEL_PHOTO */
  static readonly NO_SEL_PHOTO: string = '请先选择图片';
  /** DECODE_FAILURE */
  static readonly DECODE_FAILURE: string = '图片加载失败，请重新加载相册';
  /** CREATE_BITMAP_FILE_FORMAT */
  static readonly CREATE_BITMAP_FILE_FORMAT: string = '照片解码失败';
  /** PLEASE_WAIT */
  static readonly PLEASE_WAIT: string = '请稍等···';
  /** CONNECTING */
  static readonly CONNECTING: string = '连接中···';
  /** connecting_now */
  static readonly CONNECTING_NOW: string = '正在连接···';
  /** CONN_SUCCESS */
  static readonly CONN_SUCCESS: string = '连接成功';
  /** GETTING_DATA_FROM_PRINTER */
  static readonly GETTING_DATA_FROM_PRINTER: string = '正在从打印机提取数据';
  /** THUMB_LOADING */
  static readonly THUMB_LOADING: string = '正在加载图片';
  /** GET_THUMBNAIL_FAIL */
  static readonly GET_THUMBNAIL_FAIL: string = '获取缩略图失败';
  /** ERROR_FIND_NO_STORAGEID */
  static readonly ERROR_FIND_NO_STORAGEID: string = '获取相册失败，请检查SD卡是否正确插入';
  /** PLEASE_CONNECT_NETWORK */
  static readonly PLEASE_CONNECT_NETWORK: string = '请检查打印机连接.';
  /** auto_power_off —— 自动关机设置页标题 / 菜单项 */
  static readonly AUTO_POWER_OFF: string = '自动关机设置';
  /** toast76 —— activity_auto_poweroff_setting.xml 的「关闭」 */
  static readonly AUTO_OFF_OFF: string = '关闭';
  /** printer_settings —— 设置侧栏页标题 / 菜单名 */
  static readonly PRINTER_SETTINGS: string = '打印机设置';
  /** printer_version —— 设置页首行「打印机软件版本」 */
  static readonly PRINTER_VERSION: string = '打印机软件版本';
  /** printer_choose —— 设置页「打印机机型选择」 */
  static readonly PRINTER_CHOOSE: string = '打印机机型选择';
  /** printer_connection_state_on —— 设置页连接态 */
  static readonly PRINTER_CONNECTION_STATE_ON: string = '当前打印机已连接';
  /** PAPER_JAM_TITLE */
  static readonly PAPER_JAM_TITLE: string = '卡纸';
  /** PAPER_JAM_DONE */
  static readonly PAPER_JAM_DONE: string = '卡纸修复!继续打印当前照片?';
  /** PAPER_JAM_WAITING */
  static readonly PAPER_JAM_WAITING: string = '卡纸!请不要离开本页';
  /** CLEAN_NOW */
  static readonly CLEAN_NOW: string = '立即清洁';
  /** CLEAN_MODE_HINT —— 源码清洁模式说明 */
  static readonly CLEAN_MODE_HINT: string = '你已经打印超过120张，为保证打印质量，建议打开清洁模式，按照提示执行清洁操作.';
  /** maintain —— 维护区标题 */
  static readonly MAINTAIN: string = '维护：';
  /** ERROR_PRINTER_CHECKED —— 错误恢复后提示 */
  static readonly ERROR_PRINTER_CHECKED: string = '如问题已解决，请重新发送照片.';
  /** printer_show_info —— 机型选择页提示 */
  static readonly PRINTER_SHOW_INFO: string = '请选择您的打印机型号：';
  /** printer_connection_state_off_tip —— 首页未连接提示（源码外层双引号已剥离） */
  static readonly PRINTER_CONNECTION_OFF_TIP: string = '请确认您手机的WI-FI功能已开启\n并与打印机的WI-FI做联机';
  /** toast9 —— 选图数量上限 */
  static readonly TOAST9_MAX_PHOTOS: string = '您所选择的图片数量不能超过9张';
  /** select_photos —— 相册页标题 */
  static readonly SELECT_PHOTOS: string = '选择照片';
  /** print_cancle —— 取消打印提示 */
  static readonly PRINT_CANCLE: string = '取消打印，请选择返回上页或返回首页，已传送至打印机的照片仍然会被打印出。';
  /** bledevice_scan_nodevice —— 未扫描到设备 */
  static readonly BLE_SCAN_NO_DEVICE: string = '未扫描到打印机蓝牙设备，请打开或重置打印机Wi-Fi';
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

/** 判断是否卡纸类错误，严格对齐 HitiPPR_PaperJamRun.IsPaperJamErrorType(:291-296)：
 *  文案含 050 / 051 / 0301 / 0600 即视为卡纸。用于打印出错时是否弹「卡纸→自动排出」对话框。 */
export function isPaperJamError(desc: string): boolean {
  if (desc.length === 0) {
    return false;
  }
  return desc.includes('050') || desc.includes('051') || desc.includes('0301') || desc.includes('0600');
}

/** 供测试断言：错误码表条目数 */
export function errorCodeCount(): number {
  return ERROR_MSG.size;
}

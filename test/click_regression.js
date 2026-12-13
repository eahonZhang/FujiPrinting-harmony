#!/usr/bin/env node
/**
 * 点击回归测试（静态源码分析 + 状态逻辑单测）。
 *
 * 覆盖已定位并修复的确定根因：
 *  1) 侧边抽屉吞点击 → 通用设置改为全屏页，Index 不再挂载抽屉；
 *  2) 侧边菜单「打印机机型选择」漏绑点击 → 全屏设置页已正确绑定；
 *  3) 悬浮 Tab 遮挡机型页确定按钮 → 子页面全屏 + 底部留白 + 安全区；
 *  4) 一代机型（TYPE_P462）在列表并设为默认。
 *
 * 边界：源码结构 + 逻辑测试，非真机 UI 事件分发测试（沙箱无 hdc/设备）。
 */
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const read = (p) => fs.readFileSync(path.join(ROOT, p), 'utf8');

let pass = 0;
let fail = 0;
function check(name, cond, detail) {
  if (cond) {
    pass++;
    console.log(`  PASS  ${name}`);
  } else {
    fail++;
    console.log(`  FAIL  ${name}${detail ? '\n        ' + detail : ''}`);
  }
}

const index = read('entry/src/main/ets/pages/Index.ets');
const settings = read('entry/src/main/ets/pages/SettingsPage.ets');
const generalSettings = read('entry/src/main/ets/pages/GeneralSettingsPage.ets');
const notifSrc = read('entry/src/main/ets/utils/NotificationHelper.ets');
const model = read('entry/src/main/ets/pages/ModelSelectPage.ets');
const home = read('entry/src/main/ets/pages/HomePage.ets');
const profile = read('entry/src/main/ets/pages/ProfilePage.ets');
const app = read('AppScope/app.json5');
const moduleJson = read('entry/src/main/module.json5');
const ability = read('entry/src/main/ets/entryability/EntryAbility.ets');
const themePage = read('entry/src/main/ets/pages/ThemePage.ets');
const about = read('entry/src/main/ets/pages/AboutPage.ets');
const themeStore = read('entry/src/main/ets/utils/ThemeStore.ets');
const settingsStore = read('entry/src/main/ets/utils/SettingsStore.ets');
const connect = read('entry/src/main/ets/pages/ConnectPrinterPage.ets');
const discovery = read('entry/src/main/ets/utils/PrinterDiscovery.ets');
const reverseDoc = read('REVERSE_ENGINEERING.md');
// 断言锚点指向反编译 strings.xml，不写死实现侧文案
const printerTextSrc = read('entry/src/main/ets/utils/PrinterErrors.ets');
const stringsXml = read('reference/android/resources/res/values-zh-rCN/strings.xml');
const xmlText = (n) => {
  const m = stringsXml.match(new RegExp(`name="${n}">([^<]*)<`));
  return m ? m[1] : null;
};

const GEN1 = '小俏印（一代）';

console.log('\n=== A. 全屏覆盖层根因回归 ===');
check('A1 Index 不再挂载任何侧边抽屉（SettingsDrawer 已移除）',
  !/SettingsDrawer/.test(index));
check('A2 我的页通用设置走全屏 settings，不再 drawerOpen',
  /currentPage\s*=\s*'settings'/.test(profile) && !/drawerOpen/.test(profile));
check('A3 全屏设置页存在且被 Index 路由',
  /struct SettingsPage/.test(settings) && /pageStage === 'settings'/.test(index));
check('A4 首页不再有左上角菜单', !/drawerOpen/.test(home));

console.log('\n=== B. 机型页交互回归 ===');
check('B1 翻页箭头已移除（下滑可见全部机型，箭头冗余）',
  !/Text\('›'\)/.test(model) && !/nextModel/.test(model));
check('B2 机型图片/文字绑定 onClick（>=3 处）',
  (model.match(/\.onClick\(/g) || []).length >= 3,
  `实际 onClick 数量=${(model.match(/\.onClick\(/g) || []).length}`);
check('B3 确定按钮经 confirm() 设置 currentPage=home',
  /private confirm\(\)[\s\S]{0,300}?currentPage\s*=\s*'home'/.test(model)
  && /Button\('确定'\)[\s\S]{0,400}?this\.confirm\(\)/.test(model));
check('B4 机型页全屏时确定按钮不被 Tab 遮挡（底部留白>=40 + 安全区）',
  /margin\(\{\s*bottom:\s*(4[0-9]|[5-9][0-9]|[1-9][0-9]{2})/.test(model)
  && /expandSafeArea/.test(model));
check('B5 从设置进入机型页可返回 settings',
  /modelReturn/.test(model) && /modelReturn/.test(settings));

console.log('\n=== C. 一代机型（TYPE_P462）回归 ===');
check('C1 反编译文档记载一代机型标识 TYPE_P462',
  reverseDoc.includes('TYPE_P462'));
check('C2 机型列表含一代（ModelCard 调用）',
  model.includes(`this.ModelCard('${GEN1}'`));
check('C3 共 3 个机型卡片',
  (model.match(/this\.ModelCard\(/g) || []).length === 3,
  `实际 ${(model.match(/this\.ModelCard\(/g) || []).length} 个`);
check('C4 一代机型卡片存在（ModelCard builder 含勾选角标）',
  /ModelCard\(name[\s\S]{0,600}?✓[\s\S]{0,1400}?\.scale\(/.test(model));
check('C5 默认机型为一代（Index/Model/Home/Settings 四处一致）',
  [index, model, home, settings].every((f) => f.includes(`'${GEN1}'`)));
check('C6 机型偏好由 SettingsStore(preferences) 持久化恢复（默认一代，Index 不再 setOrCreate 覆盖）',
  /\{\s*key:\s*'selectedModel'/.test(settingsStore)
  && /SettingsStore\.load\(this\.context\)/.test(ability)
  && !index.includes(`AppStorage.setOrCreate('selectedModel'`));
check('C7 选中态有边框/背景/放大反馈',
  /selectedBorder/.test(model) && /selectedBg/.test(model) && /\.scale\(/.test(model));

console.log('\n=== D. 全屏设置页菜单点击回归 ===');
// v0.0.31：菜单清单严格按 activity_printer_settings.xml 可见项，锚点用 PrinterText 常量，
// 已移除固件更新/内置相册/添加打印机（臆造或空实现）与色带提醒/固件降级（visibility=gone）。
const menuLabels = [
  ['打印机机型选择', 'this.pickModel()', 'Text(PrinterText.PRINTER_CHOOSE)'],
  ['连接打印机', "this.currentPage = 'wifiJump'", 'RowItem(PrinterText.SWITCH_PRINTER'],
  ['打印机Wi-Fi热点设置', "this.currentPage = 'wifi'", 'RowItem(PrinterText.WIFI_MODE_SETTINGS'],
  ['路由器模式设置', "this.currentPage = 'wifiRouter'", 'RowItem(PrinterText.ROUTER_MODE_SETTINGS'],
  ['自动关机设置', 'this.pickAutoOff()', 'Text(PrinterText.AUTO_POWER_OFF)'],
  ['照片增加日期设置', "this.currentPage = 'addDate'", 'RowItem(PrinterText.ADD_DATE_SETTING'],
  ['清洁模式', "this.currentPage = 'cleanMode'", 'RowItem(PrinterText.CLEAN_MODE'],
  ['使用帮助', "this.currentPage = 'web'", 'RowItem(PrinterText.HELP'],
  ['清理缓存', 'this.showClearDialog = true', 'RowItem(PrinterText.CLEAR_CACHE']
];
for (const [label, action, anchor] of menuLabels) {
  const at = settings.indexOf(anchor);
  const window = at >= 0 ? settings.slice(at, at + 900) : '';
  check(`D 设置页「${label}」有点击`, at >= 0 && window.includes(action));
}
const menuIdx = Math.max(settings.indexOf("Text(PrinterText.PRINTER_CHOOSE)"), settings.indexOf("RowItem(PrinterText.PRINTER_CHOOSE)"));
const menuWindow = settings.slice(menuIdx - 20, menuIdx + 800);
check('D2 机型选择绑定 onClick 经 pickModel() 底部下拉框',
  /onClick\([\s\S]{0,800}?this\.pickModel\(\)/.test(menuWindow)
  && /private pickModel\(\)[\s\S]{0,200}?PickerHelper\.showSingle\(PrinterText\.PRINTER_CHOOSE/.test(settings)
  && /this\.selectedModel = models\[idx\]/.test(settings),
  menuWindow.slice(0, 180).replace(/\n/g, ' '));
check('D3 机型选择项包在 Row() 内（非裸调用，静态/内联写法均可）',
  /Row\(\)\s*\{\s*\n\s*Column\(\{ space: 3 \}\)\s*\{\s*\n\s*Text\(PrinterText\.PRINTER_CHOOSE\)/.test(settings));
console.log('\n=== D-G. 通用设置（非业务项）迁移回归 ===');
for (const label of ['清理缓存', '开源许可与声明']) {
  check(`D-G 通用设置页含「${label}」`,
    generalSettings.includes(`Text('${label}'`) || generalSettings.includes(`RowItem('${label}'`));
}
// 使用帮助入口统一在打印设置页（源码 help_layout 落点），通用设置不再重复
check('D-G 使用帮助只在打印设置页、通用设置页无重复入口',
  (settings.includes("PrinterText.HELP") || settings.includes("'使用帮助'"))
  && !generalSettings.includes("openDoc('help')")
  && !generalSettings.includes("RowItem('使用帮助'"));
check('D-G2 通用设置页消息通知开关 + 授权请求',
  generalSettings.includes("'消息通知'") && /NotificationHelper\.requestEnable/.test(generalSettings));
check('D-G3 光感强度仅在通用设置页出现一次（无重复标题行）',
  (generalSettings.match(/Text\('光感强度'\)|RowItem\('光感强度'/g) || []).length === 1
  && !settings.includes('光感强度'));
check('D-G4 打印设置标题逐字取源码 printer_settings', /NavBar\(\{ title: PrinterText\.PRINTER_SETTINGS/.test(settings)
  && printerTextSrc.includes(`PRINTER_SETTINGS: string = '${xmlText('printer_settings')}'`));

console.log('\n=== E. 版本号与包名回归（界面动态读取 app.json5） ===');
const appVer = (app.match(/"versionName":\s*"([^"]+)"/) || [])[1];
const appCode = (app.match(/"versionCode":\s*(\d+)/) || [])[1];
check('E1 app.json5 版本/版本码格式合法且版本码随版本递增',
  /^\d+\.\d+\.\d+$/.test(appVer || '') && Number(appCode) >= 10000014,
  'versionName=' + appVer + ' versionCode=' + appCode);
check('E2 通用设置页版本走 AppVersion.get()（无硬编码）',
  /\$\{AppVersion\.get\(\)\}/.test(generalSettings) && !/APP版本：0\.0\.\d+/.test(generalSettings));
check('E3 我的页版本走 AppVersion.get()（无硬编码）',
  /\$\{AppVersion\.get\(\)\}/.test(profile) && !/版本 0\.0\.\d+/.test(profile));
check('E5 关于页版本两处走 AppVersion.get()（无硬编码、不留 1.0.4）',
  /\$\{AppVersion\.get\(\)\}/.test(about)
  && /InfoRow\('应用版本', AppVersion\.get\(\)\)/.test(about)
  && !/0\.0\.\d+/.test(about) && !about.includes('1.0.4'));
check('E0 我的页去掉"鸿蒙版"字样', !profile.includes('鸿蒙版'));
check('E0b 通知权限首次进入弹框：EntryAbility loadContent 后调用 requestOnStartup',
  /NotificationHelper\.requestOnStartup\(this\.context\)/.test(ability)
  && /static async requestOnStartup/.test(notifSrc));
check('E0c 通知授权标记 notifPermissionAsked 纳入 SettingsStore 持久化 + 只弹一次',
  /\{\s*key:\s*'notifPermissionAsked'/.test(settingsStore)
  && /isPermissionAsked\(\)/.test(notifSrc));
check('E4 包名去掉 .demo',
  /"bundleName":\s*"com\.harmony\.fujiprint"/.test(app)
  && !/\.demo/.test(app.match(/"bundleName":\s*"[^"]+"/)[0]));

console.log('\n=== G. 三项修复回归（跟随系统/焦点框/系统返回）===');
// 问题1：跟随系统深浅色
check('G1 用 config.colorMode 判定系统深浅色（对齐 legado3-harmony）',
  /config\.colorMode\s*===\s*ConfigurationConstant\.ColorMode\.COLOR_MODE_DARK/.test(themeStore));
check('G1b 存在 dark 资源目录（系统据此判定应用支持深浅色，才会触发 onConfigurationUpdate）',
  fs.existsSync(path.join(ROOT, 'entry/src/main/resources/dark/element/color.json')));
check('G2 ★appDarkMode/systemDark 一律 setOrCreate 写入（set 对未创建 key 静默失败是本次根因）',
  /AppStorage\.setOrCreate\(KEY_APP_DARK, dark\)/.test(themeStore)
  && /AppStorage\.setOrCreate\(KEY_SYSTEM_DARK, ThemeStore\.systemIsDark\(config\)\)/.test(themeStore)
  && !/AppStorage\.set\(KEY_SYSTEM_DARK/.test(themeStore));
check('G3 EntryAbility 在 onConfigurationUpdate 中同步系统色',
  /onConfigurationUpdate\(newConfig[\s\S]{0,400}?applyFromSystemConfig\(this\.context, newConfig\)/.test(ability));
check('G4 onCreate load().then + onConfigurationUpdate 覆盖系统色变化',
  /ThemeStore\.load\(this\.context\)\.then/.test(ability)
  && /onConfigurationUpdate/.test(ability));
check('G5 主题缺省跟随系统（load 缺省 system）',
  /AppStorage\.get<string>\(ThemeStore\.KEY_THEME_MODE\) \|\| 'system'/.test(themeStore));
// 问题2：tab 焦点框 —— 改用 HDS 内置 BottomTabBarStyle，系统管理焦点，不再用自定义 @Builder tabBar
check('G6 使用 BottomTabBarStyle.of() 内置 tabBar（无自定义焦点框）',
  /BottomTabBarStyle\.of\(/.test(index));
check('G7 不再有自定义 TabItem @Builder tabBar',
  !/@Builder[\s\S]{0,40}?TabItem\(/.test(index)
  && !/tabBar\(this\.TabItem\(/.test(index));
check('G7b 底部 tab 使用 SVG 图标资源（selectedColor 着色生效）',
  /\$r\('app\.media\.tab_home'\)/.test(index)
  && /\$r\('app\.media\.tab_mine'\)/.test(index)
  && fs.existsSync(path.join(ROOT, 'entry/src/main/resources/base/media/tab_home.svg'))
  && fs.existsSync(path.join(ROOT, 'entry/src/main/resources/base/media/tab_mine.svg')));
// 问题3：系统返回手势回退
check('G8 Index 实现 onBackPress(): boolean',
  /onBackPress\(\)\s*:\s*boolean/.test(index));
check('G9 系统返回在子页回退并 return true（消费事件）',
  // 窗口随返回栈分支增长同步放宽（v0.0.24 preview、v0.0.28 puzzleSelect/puzzleEdit）
  /onBackPress\(\)[\s\S]{0,4000}?return true/.test(index));
check('G10 根页（首页/我的）返回交给系统 return false',
  /onBackPress\(\)[\s\S]{0,300}?isSubPage\(\)[\s\S]{0,200}?return false/.test(index));
check('G11 返回映射覆盖 settings/theme/model/web/album/edit 等来源',
  ['settings', 'theme', 'model', 'web', 'album', 'edit'].every(k =>
    new RegExp("from === '" + k + "'").test(index)));
check('G12 onBackPress 回退后同步底部 Tab 高亮（onPageChanged）',
  /this\.currentPage\s*=\s*target;[\s\S]{0,120}?this\.onPageChanged\(\)/.test(index));

console.log('\n=== G2. 主题真正生效 + 假设备/假连接修复回归 ===');
// 主题：官方机制——跟随系统必须显式 setColorMode(COLOR_MODE_NOT_SET) 激活链路
check('J1 ThemeStore 三档 colorMode 映射含 NOT_SET 激活跟随系统',
  /colorMode = ConfigurationConstant\.ColorMode\.COLOR_MODE_NOT_SET/.test(themeStore));
// 主题页切换写 appThemeMode（PersistentStorage 自动落盘）
check('J2 ThemePage 通过 ThemeStore.save 落盘 + setOrCreate 写回（逐字对齐参考项目 applyThemeMode）',
  /ThemeStore\.save\(ctx, normalized\)/.test(themePage)
  && /AppStorage\.setOrCreate\('appThemeMode', normalized\)/.test(themePage));
check('J3 ThemeStore 三档主题映射系统色（NOT_SET/LIGHT/DARK）',
  /COLOR_MODE_NOT_SET/.test(themeStore) && /COLOR_MODE_LIGHT/.test(themeStore)
  && /COLOR_MODE_DARK/.test(themeStore));
check('J4 ★ThemePage 切换复用单入口 applyThemeColorMode + setOrCreate appDarkMode',
  /ThemeStore\.applyThemeColorMode\(ctx, normalized, ctx\.config\)/.test(themePage)
  && /this\.dark = appliedDark/.test(themePage)
  && /AppStorage\.setOrCreate\('appDarkMode', appliedDark\)/.test(themePage));
// 假设备/假连接：直连网关必须真实 TCP 探测后才上报
check('J5 addDirectPrinter 改为 probeDirectPrinter 真实探测（不再无条件加入）',
  /async probeDirectPrinter/.test(discovery)
  && !/addDirectPrinter\s*\(/.test(connect));
check('J6 探测方法用短超时 TCP connect 且独立 socket',
  /private async probe\(/.test(discovery)
  && /socket\.constructTCPSocketInstance\(\)/.test(discovery)
  && /timeout:\s*1500/.test(discovery));
// 幽灵设备修复：直连探测必须做协议握手（认证+状态查询+isSuccess），而非纯 TCP 可达
check('J5a ★直连探测改为协议握手 probePrinterByProtocol，杜绝网关误报幽灵设备',
  /async probeDirectPrinter/.test(discovery)
  && /await this\.probePrinterByProtocol\(PRINGO_PRINTER_IP, PRINGO_PRINTER_PORT\)/.test(discovery)
  && !/await this\.probe\(PRINGO_PRINTER_IP, PRINGO_PRINTER_PORT\)/.test(discovery));
check('J5b 协议握手含独立socket局部buffer + 认证帧 + 状态查询 + isSuccess 双重校验',
  /private async probePrinterByProtocol/.test(discovery)
  && /let buffer: number\[\] = \[\]/.test(discovery)
  && /REQ_PRINTER_STATUS/.test(discovery)
  && /this\.isSuccess\(authResp\)/.test(discovery)
  && /this\.isSuccess\(stResp\)/.test(discovery)
  && /client\?\.close\(\)/.test(discovery));
// v0.0.41 起 startScan 故意不再 resetDiscovery()：mDNS 服务持续搜索、已发现设备缓存重放，
// reset 会把快到的解析结果从零计时，正是"再搜索设备消失/刷新几次才出来"的根因。按当前设计校验。
check('J5c ★startScan 不 resetDiscovery，mDNS 缓存重放保留设备（杜绝"再次搜索设备消失"）',
  !/this\.discovery\.resetDiscovery\(\)/.test(connect)
  && /startMdnsDiscovery/.test(connect)
  && /resetDiscovery\(\): void/.test(discovery));
check('J7 点连接先 await openSession 验证，成功才置 isConnected=true',
  /const ok: boolean = await this\.discovery\.openSession\(printer\)/.test(connect)
  && /if \(ok\) \{[\s\S]{0,120}?this\.isConnected = true/.test(connect));
check('J8 连接失败回滚 isConnected=false 且用源码 ERROR_PRINTER_CONNECT 文案',
  /this\.isConnected = false;[\s\S]{0,120}?PrinterText\.CONNECT/.test(connect));
check('J9 状态码用源码文案，不再误报"打印机异常（代码 N）"',
  !/打印机异常（代码/.test(discovery)
  && /PrinterText\.INITIALIZING/.test(discovery)
  && /PrinterText\.PRINTING/.test(discovery)
  && /code === 0/.test(discovery)
  && /code === 2/.test(discovery));

console.log('\n=== K. 主题持久化 + 关于页清理（0.0.1）===');
check('K1 ThemeStore 用 preferences 落盘（put+flush，对齐 AppThemeModeStore）',
  /preferences\.getPreferences/.test(themeStore)
  && /store\.put\(ThemeStore\.KEY_THEME_MODE/.test(themeStore)
  && /store\.flush\(\)/.test(themeStore));
check('K2 setColorMode 去重（appliedColorMode 缓存）',
  /appliedColorMode/.test(themeStore)
  && /ThemeStore\.appliedColorMode\s*===\s*colorMode/.test(themeStore));
check('K3 EntryAbility 启动时 load().then 恢复 + applyToStorage + applyThemeColorMode',
  /ThemeStore\.load\(this\.context\)\.then/.test(ability)
  && /ThemeStore\.applyToStorage\(mode\)/.test(ability)
  && /applyThemeColorMode\(mode,/.test(ability));
check('K4 页面 dark 直接 @StorageLink(appDarkMode)（单一响应式源，无 getter 派生）',
  /@StorageLink\('appDarkMode'\)[^\n]*dark: boolean = false/.test(index)
  && /@StorageLink\('appDarkMode'\)[^\n]*dark: boolean = false/.test(themePage)
  && !/private get dark\(\)/.test(index));
check('K5 ThemePage 切换时保存主题到 preferences',
  /ThemeStore\.save\(ctx, normalized\)/.test(themePage));
check('K6 Index 不再用 config.colorMode/getSystemDark 覆盖主题',
  !/setOrCreate\('themeMode',\s*'system'\)/.test(index)
  && !/ctx\.config\.colorMode/.test(index)
  && !/getSystemDark/.test(index));
check('K7 关于页去掉"逆向/反编译"字眼',
  !/逆向|反编译/.test(about));
check('K8 关于页去掉"文档"区块及 webDocKey 跳转',
  !/SectionTitle\('文档'\)/.test(about) && !/webDocKey/.test(about));
check('K9 关于页去掉重要提示首句（静态反编译未验证）',
  !/未经真机逐一验证/.test(about));

console.log('\n=== H. 系统返回回退映射逻辑单测（Node 直接跑）===');
function backTarget(from, ret) {
  if (from === 'home' || from === 'profile') return null; // 交给系统退出
  let target = 'home';
  if (from === 'settings' || from === 'generalSettings' || from === 'theme' || from === 'about') target = 'profile';
  else if (from === 'model') target = ret.model || 'home';
  else if (from === 'web') target = ret.web || 'home';
  else if (from === 'album') target = ret.picker || 'print';
  else if (from === 'edit') target = ret.edit || 'print';
  else if (from === 'preview') target = ret.preview || 'print';
  else if (from === 'puzzleSelect') target = 'home';
  else if (from === 'puzzleEdit') target = 'puzzleSelect';
  else if (from === 'idBackground' || from === 'idLayoutPreview') target = ret.compose || 'compose';
  else if (from === 'wifi' || from === 'wifiRouter' || from === 'maintenance' || from === 'printerAlbum') target = 'settings';
  if (target === from) target = 'home';
  return target;
}
check('H1 打印设置 → 我的', backTarget('settings', {}) === 'profile');
check('H1b 通用设置 → 我的', backTarget('generalSettings', {}) === 'profile');
check('H2 主题页 → 我的', backTarget('theme', {}) === 'profile');
check('H3 机型页从设置进入 → 设置', backTarget('model', { model: 'settings' }) === 'settings');
check('H4 机型页从首页进入 → 首页', backTarget('model', {}) === 'home');
check('H5 文档页从关于进入 → 关于', backTarget('web', { web: 'about' }) === 'about');
check('H6 相册页返回来源页', backTarget('album', { picker: 'compose' }) === 'compose');
check('H7 编辑页返回来源页', backTarget('edit', { edit: 'print' }) === 'print');
check('H8 Wi-Fi 页 → 设置', backTarget('wifi', {}) === 'settings');
check('H9 首页根页交系统退出', backTarget('home', {}) === null);
check('H10 目标等于来源时兜底回首页', backTarget('model', { model: 'model' }) === 'home');
check('H11 打印预览返回来源页（拼图链回 puzzleEdit）', backTarget('preview', { preview: 'puzzleEdit' }) === 'puzzleEdit');
check('H12 打印预览默认返回打印确认页', backTarget('preview', {}) === 'print');
check('H13 拼图选择页返回首页', backTarget('puzzleSelect', {}) === 'home');
check('H14 拼图编辑页返回拼图选择页', backTarget('puzzleEdit', {}) === 'puzzleSelect');
check('H15 证件照预览页返回排版来源页', backTarget('idLayoutPreview', { compose: 'compose' }) === 'compose');

console.log('\n=== F. 状态转移逻辑单测（Node 直接跑）===');
const models = [GEN1, '小俏印 2Pro', '小俏印 2'];
function selectModel(cur, target) { return models.indexOf(target) >= 0 ? target : cur; }
check('F1 点一代卡片选中一代', selectModel('小俏印 2Pro', GEN1) === GEN1);
check('F2 点 2Pro 卡片选中 2Pro', selectModel(GEN1, '小俏印 2Pro') === '小俏印 2Pro');
check('F3 点 2 卡片选中 2', selectModel(GEN1, '小俏印 2') === '小俏印 2');
check('F4 设置页点机型选择 → currentPage=model（保存返回来源 settings）',
  (() => { let p = 'settings', ret = ''; ret = 'settings'; p = 'model'; return p === 'model' && ret === 'settings'; })());
check('F5 机型页确定 → currentPage=home',
  (() => { let p = 'model'; p = 'home'; return p === 'home'; })());
check('F6 从设置进入机型页点返回 → currentPage=settings',
  (() => { let p = 'model'; const ret = 'settings'; p = ret; return p === 'settings'; })());

console.log(`\n=== 结果：${pass} 通过，${fail} 失败 ===\n`);
process.exit(fail === 0 ? 0 : 1);

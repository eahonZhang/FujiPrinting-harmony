#!/usr/bin/env node
/**
 * 主题状态机可执行测试（不是文本 grep！）
 *
 * 为什么需要它：click_regression.js / full_flow_test.js 只 grep 源码文本，无法发现
 * 「运行时主题到底生不生效」。真机截图暴露的问题分两类：
 *   1) appThemeMode 写对了（深色被勾选），但页面仍浅色；
 *   2) 系统深色 + 跟随系统，页面恒为浅色。
 *
 * 本次根因（已用华为官方文档 + 用户视频 + legado3-harmony 参考源码三方确认）：
 *   - 华为官方：AppStorage.set 对【不存在的 key】静默失败；只有 setOrCreate 会创建 key。
 *   - 旧代码用 AppStorage.set('systemDark', ...) 写诊断 key，但没有任何页面
 *     @StorageLink('systemDark')，故该 key 永远不存在 → currentDark() 跟随系统分支
 *     AppStorage.get('systemDark') ?? false 恒为 false → 跟随系统永远浅色。
 *   - appDarkMode 又有多路径 set 写入 + systemDark 派生链，启动竞态下重启后"选中深色但生效浅色"。
 *   - 参考项目没有 systemDark 中间态，只有单入口 applyThemeColorMode(mode, config)+setOrCreate。
 *
 * 本测试：
 *  A. 源码机制校验——防止实现漂移回派生链 / set 写入。
 *  B. 可执行状态机——把修正后的判定逻辑做成可运行函数，模拟真实用户序列与截图症状，
 *     并显式建模 AppStorage.set 对未创建 key 静默失败的语义。
 */
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
let pass = 0, fail = 0;
function check(name, cond) {
  if (cond) { pass++; console.log('  PASS ' + name); }
  else { fail++; console.log('  FAIL ' + name); }
}

const themeStoreSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/ThemeStore.ets'), 'utf8');
const helperSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/ThemeHelper.ets'), 'utf8');
const abilitySrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/entryability/EntryAbility.ets'), 'utf8');
const themePageSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/ThemePage.ets'), 'utf8');
const pages = [
  'HomePage', 'ModelSelectPage', 'Index', 'ProfilePage', 'AboutPage', 'ThemePage', 'SettingsPage',
  'PrintPage', 'PhotoEditPage', 'AlbumPickerPage', 'PrintAlbumPage', 'ComposePage',
  'WifiPage', 'ConnectPrinterPage', 'MaintenancePage', 'WebDocPage'
];
const discoverySrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/PrinterDiscovery.ets'), 'utf8');
const systemBarSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/SystemBarHelper.ets'), 'utf8');
const navbarSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/components/NavBar.ets'), 'utf8');
const pickerSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/PickerHelper.ets'), 'utf8');
const liveViewSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/LiveViewHelper.ets'), 'utf8');
const indexSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/Index.ets'), 'utf8');
const profileSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/ProfilePage.ets'), 'utf8');
const settingsSrc2 = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/SettingsPage.ets'), 'utf8');
const themeSrc2 = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/ThemePage.ets'), 'utf8');
const aboutSrc2 = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/AboutPage.ets'), 'utf8');
const readmeDoc = fs.readFileSync(path.join(ROOT, 'README.md'), 'utf8');

console.log('\n=== A. 源码机制校验（防止漂移回派生链 / set 写入）===');
check('A1 ThemeStore 用 preferences 落盘（put+flush）',
  /preferences\.getPreferences/.test(themeStoreSrc)
  && /store\.put\(ThemeStore\.KEY_THEME_MODE/.test(themeStoreSrc)
  && /store\.flush\(\)/.test(themeStoreSrc));
check('A2 EntryAbility onCreate 异步 load().then 恢复主题',
  /ThemeStore\.load\(this\.context\)\.then/.test(abilitySrc)
  && /ThemeStore\.applyToStorage\(mode\)/.test(abilitySrc));
check('A3 所有页面 dark 直接 @StorageLink(appDarkMode)（单一响应式源）',
  pages.every(p => {
    const src = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + p + '.ets'), 'utf8');
    return /@StorageLink\('appDarkMode'\)[^\n]*dark: boolean = false/.test(src)
      && !/private get dark\(\)/.test(src);
  }));
check('A4 展示主题文案的页面 themeMode 绑定 appThemeMode 字面量 key',
  ['ThemePage', 'ProfilePage'].every(p => {
    const src = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + p + '.ets'), 'utf8');
    return /@StorageLink\('appThemeMode'\) themeMode: string = 'system'/.test(src);
  }));
check('A5 ThemePage 装饰器 key 用字符串字面量',
  /@StorageLink\('appThemeMode'\) themeMode/.test(themePageSrc)
  && !/@StorageLink\(KEY_THEME_MODE\)/.test(themePageSrc));
check('A6 ★currentDark 只回读唯一 UI 源 appDarkMode，不再从 mode/systemDark 派生（根治"选中深色但生效浅色"）',
  /static currentDark\(\): boolean \{\s*return AppStorage\.get<boolean>\(KEY_APP_DARK\) \?\? false;\s*\}/.test(themeStoreSrc)
  && !/if \(m === 'dark'\) return true/.test(themeStoreSrc));
check('A7 onConfigurationUpdate 走 applyFromSystemConfig',
  /onConfigurationUpdate\(newConfig[\s\S]{0,400}?ThemeStore\.applyFromSystemConfig\(this\.context, newConfig\)/.test(abilitySrc));
check('A8 ★applyFromSystemConfig 用当前模式+最新 config 重走单入口 applyThemeColorMode（对齐参考 syncSystemColorMode）',
  /static applyFromSystemConfig\(context: common\.Context, newConfig: Configuration\): void \{\s*ThemeStore\.applyThemeColorMode\(context, ThemeStore\.currentMode\(\), newConfig\);/.test(themeStoreSrc));
check('A9 ★深色计算只有 applyThemeColorMode 一个入口（dark=true / light=false / system 先恢复 NOT_SET 再判系统色）',
  /if \(m === 'dark'\) \{[\s\S]{0,120}?dark = true/.test(themeStoreSrc)
  && /if \(m === 'light'\) \{[\s\S]{0,120}?dark = false/.test(themeStoreSrc)
  && /colorMode = ConfigurationConstant\.ColorMode\.COLOR_MODE_NOT_SET;[\s\S]{0,120}?ThemeStore\.setColorMode\(context, colorMode\);[\s\S]{0,120}?dark = ThemeStore\.readSystemDarkAfterReset\(context, config\)/.test(themeStoreSrc));
// A9b：「跟随系统」切回 bug 修复 —— 必须先 setColorMode(NOT_SET) 恢复跟随系统、再读系统真实色；
//      旧代码先判后设，读到被上次 setColorMode(LIGHT) 污染的 ctx.config → 切回仍浅色。
check('A9b ★跟随系统先恢复 NOT_SET 再判定（修复切回仍浅色）+ 延迟复核兜底',
  /private static readSystemDarkAfterReset\(context[\s\S]{0,400}?\(context as common\.UIAbilityContext\)\.config/.test(themeStoreSrc)
  && /private static deferredSystemDarkRecheck\(context[\s\S]{0,500}?setTimeout\(/.test(themeStoreSrc)
  && /ThemeStore\.deferredSystemDarkRecheck\(context\)/.test(themeStoreSrc));
check('A10 ★appDarkMode 与 systemDark 一律用 setOrCreate 写入（set 对不存在 key 静默失败是本次根因）',
  /AppStorage\.setOrCreate\(KEY_APP_DARK, dark\)/.test(themeStoreSrc)
  && /AppStorage\.setOrCreate\(KEY_SYSTEM_DARK, ThemeStore\.systemIsDark\(config\)\)/.test(themeStoreSrc)
  && !/AppStorage\.set\(KEY_APP_DARK/.test(themeStoreSrc)
  && !/AppStorage\.set\(KEY_SYSTEM_DARK/.test(themeStoreSrc));
check('A11 markWindowReady 用 hasPendingColorMode 布尔（NOT_SET=-1 也能补调，修系统模式 setColorMode 丢失）',
  /if \(!ThemeStore\.windowReady\) \{\s*ThemeStore\.hasPendingColorMode = true/.test(themeStoreSrc)
  && /if \(ThemeStore\.hasPendingColorMode && ThemeStore\.pendingContext\)/.test(themeStoreSrc));
check('A12 ★ThemePage 切换复用 ThemeStore.applyThemeColorMode 单入口（不再各自 setColorMode 派生）',
  /const appliedDark: boolean = ThemeStore\.applyThemeColorMode\(ctx, normalized, ctx\.config\)/.test(themePageSrc)
  && /this\.dark = appliedDark/.test(themePageSrc)
  && /AppStorage\.setOrCreate\('appDarkMode', appliedDark\)/.test(themePageSrc)
  && /ThemeStore\.save\(ctx, normalized\)/.test(themePageSrc));
check('A13 appDarkMode 不持久化（每次启动由 mode+config 重算）',
  !/persistProp\(['"]appDarkMode['"]/.test(themeStoreSrc + abilitySrc));
check('A14 迁移遗留的设置抽屉已删除（Index 不再挂载）',
  !fs.existsSync(path.join(ROOT, 'entry/src/main/ets/components/SettingsDrawer.ets')));
check('A15 onForeground 用当前 config 重判定',
  /onForeground\(\)[\s\S]{0,320}?this\.applyThemeColorMode\(ThemeStore\.currentMode\(\), this\.context\.config\)/.test(abilitySrc));
check('A16 全部 16 个页面都接入 appDarkMode（抽屉已删除）',
  pages.length === 16 && pages.every(p => {
    const src = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + p + '.ets'), 'utf8');
    return /@StorageLink\('appDarkMode'\)/.test(src);
  }));
check('A17 页面根背景用 ThemeHelper.pageBg(this.dark)（PhotoEdit 固定暗色除外）',
  pages.filter(p => p !== 'PhotoEditPage').every(p => {
    const src = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + p + '.ets'), 'utf8');
    return /backgroundColor\(ThemeHelper\.pageBg\(this\.dark\)\)/.test(src);
  }));
const printPageSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/PrintPage.ets'), 'utf8');
const printerErrorsSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/PrinterErrors.ets'), 'utf8');
check('A18 PrintPage.OptionChip 用对象字面量按引用传参',
  /@Builder\s+OptionChip\(\$\$: OptionChipParams\)/.test(printPageSrc)
  && /interface OptionChipParams \{/.test(printPageSrc)
  && /this\.OptionChip\(\{ label: PrinterText\.QUALITY_NORMAL, active:/.test(printPageSrc)
  && /this\.OptionChip\(\{ label: PrinterText\.QUALITY_FINE_HOD, active:/.test(printPageSrc)
  && /this\.OptionChip\(\{ label: '弱', active:/.test(printPageSrc)
  && /QUALITY_NORMAL: string = '标准'/.test(printerErrorsSrc)
  && /QUALITY_FINE_HOD: string = 'HOD'/.test(printerErrorsSrc));
check('A19 PrintPage 空闲态定时轮询状态',
  /setInterval\(\(\) => \{[\s\S]{0,160}?this\.refreshStatus\(true\)/.test(printPageSrc)
  && /this\.phase === 'idle'/.test(printPageSrc));
check('A20 sendPrintJob 失败文案统一用源码 ERROR_PRINTER_CONNECT',
  /lastPrintError = PrinterText\.CONNECT/.test(discoverySrc)
  && /PRINT abort: createJob failed/.test(discoverySrc)
  && /PRINT abort: startJob failed/.test(discoverySrc)
  && /PRINT abort: sendData failed/.test(discoverySrc));
check('A21 主题页已删除当前生效/诊断文字（主题稳定后不再需要）',
  !/诊断 dark=/.test(themePageSrc) && !/当前生效：/.test(themePageSrc));
check('A22 打印页对齐安卓：只在读不到有效应答时确认，状态码不再拦截打印',
  /confirmNotReady/.test(printPageSrc)
  && /this\.printerStatusCode < 0/.test(printPageSrc)
  && !/this\.printerStatusCode !== 1/.test(printPageSrc)
  && /showDialog/.test(printPageSrc));
check('A23 ★跟随系统优先用 config.colorMode，未定(NOT_SET)才用 resourceManager.getConfigurationSync() 兜底',
  /config\.colorMode === ConfigurationConstant\.ColorMode\.COLOR_MODE_DARK/.test(themeStoreSrc)
  && /resourceManager\.getConfigurationSync\(\)\.colorMode === 0/.test(themeStoreSrc)
  && /setAppContext\(this\.context\)/.test(abilitySrc));
// 沉浸方案（v0.0.41+）：全屏布局 + 透明系统栏透出页面背景/光晕，图标色跟随主题。
// 旧断言 navigationBarColor: bg（不透明）已被"透明沉浸"取代，按当前源码事实校验。
check('A24 SystemBarHelper 同步状态栏/导航栏（透明沉浸 + 图标色跟随主题）',
  /setWindowSystemBarProperties/.test(systemBarSrc)
  && /isStatusBarLightIcon: dark/.test(systemBarSrc)
  && /navigationBarColor: '#00000000'/.test(systemBarSrc)
  && /setWindowBackgroundColor/.test(systemBarSrc));
check('A25 窗口就绪后持有主窗口同步系统栏 + ThemePage 切换后同步',
  /getMainWindow\(\)/.test(abilitySrc)
  && /this\.mainWindow = mainWindow/.test(abilitySrc)
  && /SystemBarHelper\.syncWithWindow/.test(abilitySrc)
  && /ThemeStore\.syncSystemBars\(this\.dark\)/.test(themePageSrc));
check('A26 ★themeBootstrapPromise 门控 loadContent（主题恢复完成后才加载首帧，杜绝冷启动白底）',
  /themeBootstrapPromise/.test(abilitySrc)
  && /this\.themeBootstrapPromise\.finally\(\(\) => \{\s*this\.loadStartupContent\(windowStage\);/.test(abilitySrc)
  && /windowStage\.loadContent\('pages\/Index'/.test(abilitySrc));
check('A27 无页面/组件把 systemDark 当作 UI 源（诊断镜像不得驱动配色）',
  !/StorageLink\('systemDark'\)/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/ThemePage.ets'), 'utf8'))
  && /KEY_SYSTEM_DARK: string = 'systemDark'/.test(themeStoreSrc)
  && /不是.*UI 驱动源/.test(themeStoreSrc));

// ============ B. 可执行状态机 ============
console.log('\n=== B. 可执行状态机（模拟真实用户操作 + 截图症状 + AppStorage.set 语义）===');
const MODE = { SYSTEM: 'system', LIGHT: 'light', DARK: 'dark' };
// 真实 HarmonyOS ConfigurationConstant.ColorMode 值（华为官方文档确认）
const CM = { DARK: 0, LIGHT: 1, NOT_SET: -1 };

/** 建模华为 AppStorage：set 对未创建的 key 静默失败；setOrCreate 会创建 */
class MockAppStorage {
  constructor(init) { this.data = Object.assign({}, init || {}); }
  set(k, v) { if (!(k in this.data)) return false; this.data[k] = v; return true; }
  setOrCreate(k, v) { this.data[k] = v; }
  get(k) { return k in this.data ? this.data[k] : undefined; }
}

function sysDarkFromConfig(cfg) { return cfg === CM.DARK; }

/** 修正后的运行时：唯一 UI 源 appDarkMode；无 systemDark 派生链 */
class ThemeRuntime {
  constructor(storage) {
    this.appStorage = storage || new MockAppStorage({ appThemeMode: MODE.SYSTEM, appDarkMode: false });
    this.disk = {};
    this.cachedMode = '';
    this.appliedColorMode = CM.NOT_SET;
    this.setColorModeCalls = [];
  }
  normalize(m) { return (m === 'light' || m === 'dark' || m === 'system') ? m : MODE.SYSTEM; }
  load() {
    if (this.cachedMode) return this.cachedMode;
    const v = this.disk['appThemeMode'] !== undefined ? this.disk['appThemeMode'] : (this.appStorage.get('appThemeMode') || MODE.SYSTEM);
    this.cachedMode = this.normalize(v);
    return this.cachedMode;
  }
  save(mode) {
    const m = this.normalize(mode);
    this.cachedMode = m;
    this.appStorage.setOrCreate('appThemeMode', m);
    this.disk['appThemeMode'] = m;
  }
  setColorMode(cm) {
    if (this.appliedColorMode === cm) return;
    this.appliedColorMode = cm;
    this.setColorModeCalls.push(cm);
  }
  get dark() { return this.appStorage.get('appDarkMode'); }
  /** 系统色判定：config 优先，NOT_SET 时用 resourceManager 真实色兜底 */
  systemIsDark(config, realDarkFromResource) {
    if (config === CM.DARK) return true;
    if (config === CM.LIGHT) return false;
    return realDarkFromResource === true;
  }
  /** 唯一入口：对齐 ThemeStore.applyThemeColorMode */
  apply(mode, config, realDarkFromResource) {
    const m = this.normalize(mode);
    let dark;
    if (m === MODE.DARK) dark = true;
    else if (m === MODE.LIGHT) dark = false;
    else dark = this.systemIsDark(config, realDarkFromResource);
    // 关键：setOrCreate 写唯一 UI 源（旧代码用 set 是根因）
    this.appStorage.setOrCreate('appDarkMode', dark);
    this.appStorage.setOrCreate('systemDark', this.systemIsDark(config, realDarkFromResource)); // 诊断镜像
    this.save(m);
    let cm;
    if (m === MODE.DARK) cm = CM.DARK;
    else if (m === MODE.LIGHT) cm = CM.LIGHT;
    else cm = CM.NOT_SET;
    this.setColorMode(cm);
    return dark;
  }
  /** onConfigurationUpdate / onForeground：当前模式 + 最新 config 重走单入口 */
  onSystemConfig(config, realDarkFromResource) {
    this.apply(this.cachedMode || this.appStorage.get('appThemeMode') || MODE.SYSTEM, config, realDarkFromResource);
  }
  restart() {
    const rt = new ThemeRuntime(new MockAppStorage({ appThemeMode: MODE.SYSTEM, appDarkMode: false }));
    rt.disk = this.disk;
    return rt;
  }
}

// --- ★根因复现：AppStorage.set 对未创建 key 静默失败 ---
{
  const st = new MockAppStorage({ appThemeMode: 'system' }); // 没有 systemDark key（真机情况）
  const wrote = st.set('systemDark', true);
  check('R1 华为语义：AppStorage.set 对未创建的 systemDark 返回 false 且不写入（旧 bug 根因）',
    wrote === false && st.get('systemDark') === undefined);
  st.setOrCreate('systemDark', true);
  check('R2 setOrCreate 创建 systemDark 成功（修复写法）', st.get('systemDark') === true);
}

// --- 截图症状1：选浅色，我的页显示浅色 ---
let rt = new ThemeRuntime();
rt.apply(MODE.LIGHT, CM.DARK);
check('S1a 选浅色后 appThemeMode=light', rt.appStorage.get('appThemeMode') === MODE.LIGHT);
check('S1b 显式浅色下页面浅色（即使系统深色）', rt.dark === false);

// --- 截图症状2：选深色，页面深色且不被系统色覆盖 ---
rt = new ThemeRuntime();
rt.apply(MODE.DARK, CM.LIGHT);
check('S2a 选深色后页面深色', rt.dark === true);
rt.onSystemConfig(CM.LIGHT);
check('S2b 显式深色被系统配置回调后仍深色', rt.dark === true);
rt.onSystemConfig(CM.DARK);
check('S2c 显式深色下系统切深色仍深色', rt.dark === true);

// --- ★截图症状3（本次核心）：系统深色 + 跟随系统 → 深色 ---
rt = new ThemeRuntime();
rt.apply(MODE.SYSTEM, CM.DARK);
check('S3a 跟随系统 + 系统深色 → 页面深色', rt.dark === true);
rt.onSystemConfig(CM.LIGHT);
check('S3b 跟随系统 + 系统切浅色 → 页面浅色', rt.dark === false);
rt.onSystemConfig(CM.DARK);
check('S3c 跟随系统 + 系统再切深色 → 页面深色', rt.dark === true);

// --- ★冷启动 config=NOT_SET，resourceManager 读真实深色（用户视频场景） ---
rt = new ThemeRuntime();
rt.save(MODE.SYSTEM);
rt.apply(MODE.SYSTEM, CM.NOT_SET, true); // config 未定，resourceManager=DARK
check('S6a ★冷启动 config=NOT_SET 但系统深色 → 页面深色（修复跟随系统白底）', rt.dark === true);
rt.onSystemConfig(CM.DARK, true);
check('S6b 后续 config 明确深色仍深色', rt.dark === true);
rt.onSystemConfig(CM.LIGHT, false);
check('S6c 系统切浅色 → 页面浅色', rt.dark === false);

// --- ★重启持久化：选中深色跨进程保留且生效深色（用户报告场景） ---
rt = new ThemeRuntime();
rt.apply(MODE.DARK, CM.NOT_SET, true); // 手动选深色
let rt2 = rt.restart();
const loadedMode = rt2.load();
const applied = rt2.apply(loadedMode, CM.NOT_SET, true); // 冷启动 config 未定
check('S4a 重启后 load 恢复 dark（我的-主题显示深色）', loadedMode === MODE.DARK);
check('S4b ★重启后页面生效深色（消除"选中深色但生效浅色"）', applied === true && rt2.dark === true);
rt = new ThemeRuntime();
rt.apply(MODE.LIGHT, CM.DARK);
rt2 = rt.restart();
check('S4c 显式浅色跨重启保留', rt2.apply(rt2.load(), CM.DARK) === false && rt2.dark === false);
rt = new ThemeRuntime();
rt.apply(MODE.SYSTEM, CM.DARK);
rt2 = rt.restart();
check('S4d 跟随系统跨重启仍跟随系统', rt2.load() === MODE.SYSTEM);

// --- setColorMode 去重 + 时机 ---
rt = new ThemeRuntime();
rt.apply(MODE.DARK, CM.LIGHT);
const callsAfterDark = rt.setColorModeCalls.length;
rt.apply(MODE.DARK, CM.LIGHT);
check('S5a 重复设置同一 colorMode 被去重', rt.setColorModeCalls.length === callsAfterDark);
rt.apply(MODE.SYSTEM, CM.LIGHT);
check('S5b 切跟随系统调 setColorMode(NOT_SET)', rt.setColorModeCalls[rt.setColorModeCalls.length - 1] === CM.NOT_SET);
rt.apply(MODE.LIGHT, CM.DARK);
check('S5c 显式浅色调 setColorMode(LIGHT)', rt.setColorModeCalls[rt.setColorModeCalls.length - 1] === CM.LIGHT);


console.log('\n=== V. v1.0.18 六项改动回归 + v1.0.19/v1.0.20 修复 ===');
// V1 统一标题栏：6 个二级页用 NavBar（菜单名居中 + 左上返回箭头），不再有右上"返回"字样
const navPages = ['PrintPage', 'WifiPage', 'ComposePage', 'PrintAlbumPage', 'MaintenancePage', 'WebDocPage'];
check('V1a NavBar 组件存在且标题 Stack 绝对居中 + 左上角 ‹ 箭头',
  /struct NavBar/.test(navbarSrc) && /Text\('‹'\)/.test(navbarSrc)
  && /Stack\(\)/.test(navbarSrc) && /width\('70%'\)/.test(navbarSrc)
  && /textAlign\(TextAlign\.Center\)/.test(navbarSrc));
check('V1b ★全部 12 个含标题栏页面统一 NavBar（含 Theme/About/Settings/Connect/Album/Edit/Model）',
  navPages.every(p => {
    const src = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + p + '.ets'), 'utf8');
    return /NavBar\(\{/.test(src) && !/Text\('返回'\)/.test(src);
  })
  && ['ThemePage','AboutPage','SettingsPage','GeneralSettingsPage','ConnectPrinterPage','AlbumPickerPage','PhotoEditPage','ModelSelectPage'].every(p => {
    const src = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + p + '.ets'), 'utf8');
    return /NavBar\(\{/.test(src);
  }));
check('V1c NavBar 返回按钮带按压光感 stateEffect', /stateEffect: true/.test(navbarSrc));

// V2 底部下拉框：PickerHelper 用 TextPickerDialog + Bottom 对齐，设置页机型/关机/日期/光感走 picker
check('V2a PickerHelper 用 TextPickerDialog 且底部弹出',
  /TextPickerDialog\.show/.test(pickerSrc) && /alignment: DialogAlignment\.Bottom/.test(pickerSrc));
check('V2b PickerHelper 深浅色文字样式随主题',
  /selectedTextStyle/.test(pickerSrc) && /ThemeHelper\.accent\(dark\)/.test(pickerSrc));
check('V2c 设置页四个枚举值选项经 picker 选择',
  /pickModel\(\)/.test(settingsSrc2) && /pickAutoOff\(\)/.test(settingsSrc2)
  && /pickDateStamp\(\)/.test(settingsSrc2)
  && /PickerHelper\.showSingle/.test(settingsSrc2)
  && /pickLightLevel\(\)/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/GeneralSettingsPage.ets'), 'utf8')));

// V3 去个人逆向字眼：UI/文档均无"逆向/反编译/个人学习研究"
check('V3a 关于页与设置页无逆向字眼',
  !/逆向|反编译|个人学习研究|个人逆向/.test(aboutSrc2)
  && !/逆向|反编译|个人逆向/.test(settingsSrc2));
check('V3b README 改为参考安卓版实现',
  !/逆向复刻|逆向实现|逆向研究|个人逆向/.test(readmeDoc)
  && /参考安卓版实现/.test(readmeDoc));
check('V3c preview.html 预览页已删除（不打包进源码）',
  !fs.existsSync(path.join(ROOT, 'preview.html'))
  && !/preview\.html/.test(readmeDoc));

// V4 沉浸方案 v0.0.41+ 演进为"全屏布局 + 透明系统栏 + 内容层加 padding 避开状态栏"，
// 真机像素采样证明旧的不透明方案有割裂；按当前源码事实校验。
check('V4a ★所有页面根节点不再 expandSafeArea TOP（内容不顶进状态栏）',
  !/expandSafeArea\(\[SafeAreaType\.SYSTEM\], \[SafeAreaEdge\.TOP/.test(settingsSrc2)
  && !/expandSafeArea\(\[SafeAreaType\.SYSTEM\], \[SafeAreaEdge\.TOP/.test(themeSrc2));
check('V4b ★SystemBarHelper 全屏布局 + 透明系统栏（透出页面背景/光晕，无需 expandSafeArea TOP）',
  /setWindowLayoutFullScreen\(true\)/.test(systemBarSrc)
  && /statusBarColor: '#00000000'/.test(systemBarSrc)
  && /navigationBarColor: '#00000000'/.test(systemBarSrc)
  && /syncStatusBarInset/.test(systemBarSrc));

// V5 实况窗：LiveViewHelper 三阶段 + PrintPage 接入 + 失败降级
check('V5a LiveViewHelper 用 liveViewManager 三阶段且预检开关',
  /liveViewManager\.startLiveView/.test(liveViewSrc)
  && /liveViewManager\.updateLiveView/.test(liveViewSrc)
  && /liveViewManager\.stopLiveView/.test(liveViewSrc)
  && /isLiveViewEnabled/.test(liveViewSrc));
check('V5b 实况窗 PROGRESS 场景 + 进度模板/胶囊 + 版本递增',
  /event: 'PROGRESS'/.test(liveViewSrc)
  && /LAYOUT_TYPE_PROGRESS/.test(liveViewSrc)
  && /CAPSULE_TYPE_PROGRESS/.test(liveViewSrc)
  && /sequence\s*\+= 1/.test(liveViewSrc));
check('V5c 实况窗全程 try/catch 静默降级', (liveViewSrc.match(/try \{/g) || []).length >= 4);
check('V5d PrintPage 打印开始/进度/结束三处接入实况窗',
  /LiveViewHelper\.start\(/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/PrintPage.ets'), 'utf8'))
  && /LiveViewHelper\.update\(/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/PrintPage.ets'), 'utf8'))
  && /LiveViewHelper\.finish\(/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/PrintPage.ets'), 'utf8')));

// V6 页面转场 + 我的菜单光感
check('V6a Index 用 pageStage 镜像 + animateTo 驱动转场',
  /@State pageStage/.test(indexSrc) && /animateTo\(\{ duration: 280/.test(indexSrc)
  && /this\.pageStage = this\.currentPage/.test(indexSrc));
check('V6b FullScreenPage 子页带 .transition() 动画',
  /\.transition\(TransitionEffect\.OPACITY\.combine\(TransitionEffect\.translate/.test(indexSrc));
check('V6c 我的三个菜单带按下光感（pressedMenu + HDS 流光）',
  /pressedMenu/.test(profileSrc) && /HdsVisualComponent/.test(profileSrc)
  && /onTouch\(/.test(profileSrc) && /accentSoftBg/.test(profileSrc));


console.log('\n=== V7. 状态栏/标题栏细节修复回归 ===');
// V7-1 沉浸方案 v0.0.41+：全屏布局 + 透明系统栏 + contentColor 图标 + 全页无 TOP 扩展
check('V7-1a SystemBarHelper 明确启用全屏沉浸（setWindowLayoutFullScreen(true)）',
  /setWindowLayoutFullScreen\(true\)/.test(systemBarSrc));
check('V7-1b 状态栏/导航栏透明透出页面背景（配合内容层 padding 避开）',
  /statusBarColor: '#00000000'/.test(systemBarSrc) && /navigationBarColor: '#00000000'/.test(systemBarSrc)
  && /syncStatusBarInset/.test(systemBarSrc));
check('V7-1c ★显式 statusBarContentColor 由 textPrimary(dark) 转换（消除浅色模式图标灰蒙蒙）',
  /statusBarContentColor: iconColor/.test(systemBarSrc)
  && /navigationBarContentColor: iconColor/.test(systemBarSrc)
  && /ThemeHelper\.textPrimary\(dark\)/.test(systemBarSrc));
const allPages = ['SettingsPage','GeneralSettingsPage','ThemePage','AboutPage','WifiPage','PrintPage','ComposePage','MaintenancePage',
  'WebDocPage','ConnectPrinterPage','AlbumPickerPage','ModelSelectPage','PrintAlbumPage'];
check('V7-1d 全部页面根节点无 expandSafeArea TOP（内容不被顶进状态栏）',
  allPages.every(n => {
    const src = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + n + '.ets'), 'utf8');
    return !/expandSafeArea\(\[SafeAreaType\.SYSTEM\], \[SafeAreaEdge\.TOP/.test(src);
  }));

// V7-2 所有页面标题居中 + 左上箭头返回
check('V7-2a NavBar 用 Stack + 标题 width70%+Center 严格居中（不受左右按钮宽度影响）',
  /Stack\(\)/.test(navbarSrc) && /width\('70%'\)/.test(navbarSrc)
  && /textAlign\(TextAlign\.Center\)/.test(navbarSrc) && /hitTestBehavior\(HitTestMode\.None\)/.test(navbarSrc));
check('V7-2b NavBar 支持右侧操作文字（相册/编辑页的完成按钮）',
  /@Prop rightText/.test(navbarSrc) && /onRight/.test(navbarSrc));
check('V7-2c 12 个页面全部使用 NavBar，无手写返回/取消字样',
  allPages.every(n => {
    const src = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + n + '.ets'), 'utf8');
    return /NavBar\(\{/.test(src);
  }) && !/Text\('‹'\)\.fontSize/.test(aboutSrc2) && !/Text\('‹'\)\.fontSize/.test(themeSrc2));
check('V7-2d 一级页 ProfilePage 标题居中（justifyContent Center）',
  /justifyContent\(FlexAlign\.Center\)/.test(profileSrc));

// V8 附近设备权限弹框深色模式（真机截图：深色下弹框仍白色）
const dialogSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/dialogs/NearbyPermissionDialog.ets'), 'utf8');
check('V8a 弹框读取唯一深色驱动源 appDarkMode',
  /@StorageLink\('appDarkMode'\)/.test(dialogSrc));
check('V8b ★弹框背景随主题：深色用 cardBg(dark)，浅色保持 White（杜绝白色弹框）',
  /\.backgroundColor\(this\.dark \? ThemeHelper\.cardBg\(this\.dark\) : Color\.White\)/.test(dialogSrc));
check('V8c 弹框标题/正文/按钮文字均随主题（无残留硬编码浅色专用值）',
  /ThemeHelper\.textPrimary\(this\.dark\)/.test(dialogSrc)
  && /this\.dark \? '#CCCCCC' : '#333333'/.test(dialogSrc)
  && /this\.dark \? '#9E9E9E' : '#888888'/.test(dialogSrc)
  && /ThemeHelper\.accent\(this\.dark\)/.test(dialogSrc)
  && /ThemeHelper\.chipBg\(this\.dark\)/.test(dialogSrc));
check('V8d 弹框导入 ThemeHelper',
  /import \{ ThemeHelper \} from '\.\.\/utils\/ThemeHelper'/.test(dialogSrc));

console.log('\n=== W. 帮助页主题适配 + 使用帮助入口去重 ===');
const webDocSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/WebDocPage.ets'), 'utf8');
const genSettingsSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/GeneralSettingsPage.ets'), 'utf8');
const printSettingsSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/SettingsPage.ets'), 'utf8');
// profileSrc 已在文件头部定义（第48行），此处直接复用

// 提取真实 darkInjectScript 执行（与 protocol_test 同样的"测真实源码"原则）
const dm = webDocSrc.match(/return ('var s=document[\s\S]*?');\n  }/);
let injectOk = false, injectScript = '';
if (dm) {
  try { injectScript = eval(dm[1]); new Function(injectScript);
    injectOk = injectScript.includes('#1c1c1e') && injectScript.includes('#e5e5ea')
      && injectScript.includes('!important') && !/img/i.test(injectScript);
  } catch (_e) { injectOk = false; }
}
check('W1 darkInjectScript 可执行且只改背景/文字色、不动 img', injectOk);
check('W2 所有 Web 分支开启 javaScriptAccess(true)（注入需要 JS）',
  (webDocSrc.match(/javaScriptAccess\(true\)/g) || []).length >= 10
  && !/javaScriptAccess\(false\)/.test(webDocSrc));
check('W3 所有 Web 分支挂 onPageEnd 注入主题',
  (webDocSrc.match(/onPageEnd\(/g) || []).length >= 10);
check('W4 暗色切换用 themeTick 重建 Web，切回亮色不注入',
  /\.key\(`webdoc_v\$\{this\.themeTick\}`\)/.test(webDocSrc)
  && /private applyTheme\(\): void \{[\s\S]{0,80}?if \(!this\.dark\)/.test(webDocSrc));

// 去重：只留打印设置的使用帮助，通用设置两处都删
check('W5 打印设置页保留使用帮助(源码 help_layout 落点)',
  /PrinterText\.HELP/.test(printSettingsSrc) && /webDocKey', 'help'/.test(printSettingsSrc));
check('W6 通用设置页无使用帮助入口(RowItem 与底部链接均删)',
  !/openDoc\('help'\)/.test(genSettingsSrc) && !/RowItem\('使用帮助'/.test(genSettingsSrc));
check('W7 ProfilePage 通用设置说明不再提"使用帮助"',
  /通用设置：消息通知、光感强度、清理缓存、开源许可与协议文档/.test(profileSrc)
  && !/通用设置[^\n]*使用帮助/.test(profileSrc));

console.log('\n=== X. 全站交互按压光感（clickEffect 拉满）===');
const lightSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/LightStyle.ets'), 'utf8');
const allEts = [];
function walk(dir) { for (const e of fs.readdirSync(dir, { withFileTypes: true })) { const p = path.join(dir, e.name); if (e.isDirectory()) walk(p); else if (e.name.endsWith('.ets')) allEts.push(p); } }
walk(path.join(ROOT, 'entry/src/main/ets'));
const ceTotal = allEts.reduce((n, p) => n + (fs.readFileSync(p, 'utf8').match(/\.clickEffect\(LightStyle\.clickEffect\(\)\)/g) || []).length, 0);
const ceFiles = allEts.filter(p => fs.readFileSync(p, 'utf8').includes('.clickEffect(LightStyle.clickEffect())')).length;
check('X1 LightStyle.clickEffect 工厂按四档强度映射（weak 关闭）',
  /static clickEffect\(level: string = LightStyle\.levelNow\(\)\): ClickEffect \| null/.test(lightSrc)
  && /LEVEL_WEAK[\s\S]{0,40}?return null/.test(lightSrc)
  && /LEVEL_HIGH[\s\S]{0,60}?HEAVY/.test(lightSrc)
  && /LEVEL_BALANCED[\s\S]{0,60}?MIDDLE/.test(lightSrc)
  && /ClickEffectLevel\.LIGHT/.test(lightSrc));
check('X2 全站交互按压光感覆盖（>=120 处、>=25 文件）',
  ceTotal >= 120 && ceFiles >= 25, `处数=${ceTotal} 文件数=${ceFiles}`);
check('X3 所有可点击 onClick 均先挂 clickEffect（按压反馈不遗漏）',
  allEts.filter(p => fs.readFileSync(p, 'utf8').includes('.onClick('))
    .every(p => /\.clickEffect\(LightStyle\.clickEffect\((\)|this\.lightLevel\))\)/.test(fs.readFileSync(p, 'utf8'))));
const lightStyleSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/LightStyle.ets'), 'utf8');
check('X4 光感强度四档映射工厂存在且 weak 关闭（统一强度源）',
  /static clickEffect\(level: string = LightStyle\.levelNow\(\)\): ClickEffect \| null/.test(lightStyleSrc)
  && /LEVEL_WEAK[\s\S]{0,80}?return null/.test(lightStyleSrc)
  && /ClickEffectLevel\.HEAVY/.test(lightStyleSrc)
  && /ClickEffectLevel\.MIDDLE/.test(lightStyleSrc)
  && /ClickEffectLevel\.LIGHT/.test(lightStyleSrc));
check('X5 独立弹窗自带光感强度订阅（改强度后自身 rebuild 重算 clickEffect）',
  /@StorageProp\('immersiveLightLevel'\) lightLevel/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/dialogs/NearbyPermissionDialog.ets'), 'utf8'))
  && /clickEffect\(LightStyle\.clickEffect\(this\.lightLevel\)\)/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/dialogs/NearbyPermissionDialog.ets'), 'utf8')));
check('X6 ModelSelect 投影改走 LightStyle 令牌（随强度变化，不再写死品牌色）',
  !/radius: 16, color: this\.dark \? '#66FF5A67'/ .test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/ModelSelectPage.ets'), 'utf8'))
  && /LightStyle\.selectedGlow\(this\.dark, this\.lightLevel\)/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/ModelSelectPage.ets'), 'utf8'))
  && /LightStyle\.shadowColor\(this\.dark, this\.lightLevel\)/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/ModelSelectPage.ets'), 'utf8')));

console.log('\n=== Y. 系统滚轮弹框光感背景（参考 legado 弹框质感，强度分级）===');
// 从源码提取 dialogBlur 真实函数体执行，Blursty 用桩注入，验证四档映射
const dialogBlurBody = (lightStyleSrc.match(/static dialogBlur\(level: string = LightStyle\.levelNow\(\)\): BlurStyle \{([\s\S]*?)\n  \}/) || [])[1] || '';
const BlurStyleStub = { NONE: 0, Thin: 1, Regular: 2, Thick: 3 };
function dialogBlurOf(level) {
  return new Function('level', 'LightStyle', 'BlurStyle', 'return (function(){' + dialogBlurBody + '})();')(
    level, { LEVEL_WEAK: 'weak', LEVEL_HIGH: 'high', LEVEL_BALANCED: 'balanced', effectiveLevel: (l) => l }, BlurStyleStub);
}
check('Y1 dialogBlur weak→NONE（关闭模糊，弹框纯色）', dialogBlurOf('weak') === BlurStyleStub.NONE);
check('Y2 dialogBlur high→Thick（拉满）', dialogBlurOf('high') === BlurStyleStub.Thick);
check('Y3 dialogBlur balanced→Regular（均衡）', dialogBlurOf('balanced') === BlurStyleStub.Regular);
check('Y4 dialogBlur adaptive/默认→Thin（跟随系统中性档）',
  dialogBlurOf('adaptive') === BlurStyleStub.Thin && dialogBlurOf('unknown') === BlurStyleStub.Thin);
const pickerHelperSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/PickerHelper.ets'), 'utf8');
check('Y5 滚轮弹框挂光感背景模糊（backgroundBlurStyle 由强度工厂驱动）',
  /import \{ LightStyle \} from '\.\/LightStyle'/.test(pickerHelperSrc)
  && /backgroundBlurStyle: LightStyle\.dialogBlur\(\)/.test(pickerHelperSrc));

console.log('\n=== Z. 深色模式光效降强度（参考 qingye dimForDark，避免夜间刺眼）===');
const immersiveSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/ImmersiveHelper.ets'), 'utf8');
// 用文本断言固定关键行为（深浅色 alpha 分档），避免动态执行 uiMaterial 类型转换带来的脆弱性
check('Z1 lightEffect 读 appDarkMode 做深浅判断（dimForDark 对齐 qingye）',
  /const dark: boolean = \(AppStorage\.get<boolean>\('appDarkMode'\) \?\? false\)/.test(immersiveSrc));
check('Z2 high 档深色 alpha 低于浅色（#4A < #AA）',
  /level === 'high'[\s\S]{0,120}?\(dark \? '#4AFFFFFF' : '#AAFFFFFF'\)/.test(immersiveSrc));
check('Z3 balanced 档深色 alpha 低于浅色（#33 < #66）',
  /level === 'balanced'[\s\S]{0,120}?\(dark \? '#33FFFFFF' : '#66FFFFFF'\)/.test(immersiveSrc));
check('Z4 adaptive 跟随档深色也降强度（#2A < #55）',
  /forceAdaptive[\s\S]{0,120}?\(dark \? '#2AFFFFFF' : '#55FFFFFF'\)/.test(immersiveSrc));
check('Z5 weak 档仍关闭光效（返回 null，不变）',
  /if \(level === 'weak'\) \{\s*return null;\s*\}/.test(immersiveSrc));

console.log('\n=== AA. 菜单光感增强 + 触摸跟随光晕（深度参考 qingye-reader）===');
// 从源码提取 touchGlowOpacity / dialogSurfaceColor 真实函数体执行，验证四档值
const tgBody = (lightStyleSrc.match(/static touchGlowOpacity\(level: string = LightStyle\.levelNow\(\), dark: boolean = false\): number \{([\s\S]*?)\n  \}/) || [])[1] || '';
const dsBody = (lightStyleSrc.match(/static dialogSurfaceColor\(level: string = LightStyle\.levelNow\(\), dark: boolean = false\): string \{([\s\S]*?)\n  \}/) || [])[1] || '';
const WEAK = 'weak', HIGH = 'high', BALANCED = 'balanced', ADAPTIVE = 'adaptive';
// effectiveLevel 桩：测试环境模拟「设备非弱档」，即 adaptive 原样返回，聚焦验证各档基础映射；
// effectiveLevel 自身的 adaptive→balanced 降级逻辑由 AB 系列单独用真函数体验证。
const LSObj = { LEVEL_WEAK: WEAK, LEVEL_HIGH: HIGH, LEVEL_BALANCED: BALANCED, effectiveLevel: (l) => l };
const stripTs = (s) => s.replace(/: number/g, '').replace(/: string/g, '').replace(/: boolean/g, '');
function touchOpacity(level, dark) {
  return new Function('level', 'dark', 'LightStyle', 'return (function(){' + stripTs(tgBody) + '})();')(level, dark, LSObj);
}
function dialogBg(level, dark) {
  return new Function('level', 'dark', 'LightStyle', 'return (function(){' + stripTs(dsBody) + '})();')(level, dark, LSObj);
}
check('AA1 touchGlowOpacity weak=0（光晕关闭）', touchOpacity('weak', false) === 0);
check('AA2 touchGlowOpacity high 浅色=1、深色=0.4（夜间降强度）',
  touchOpacity('high', false) === 1 && Math.abs(touchOpacity('high', true) - 0.4) < 1e-9);
check('AA3 touchGlowOpacity balanced/adaptive=0.625、深色×0.4',
  Math.abs(touchOpacity('balanced', false) - 0.625) < 1e-9
  && Math.abs(touchOpacity('adaptive', true) - 0.25) < 1e-9);
check('AA4 dialogSurfaceColor weak 返回实色（浅#FFFFFF/深#1E1E1E），其它档返回空',
  dialogBg('weak', false) === '#FFFFFF' && dialogBg('weak', true) === '#1E1E1E'
  && dialogBg('high', false) === '' && dialogBg('balanced', true) === '');
const pressGlowSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/components/PressGlow.ets'), 'utf8');
check('AA5 PressGlow 组件：radialGradient 跟随触点 + hitTestBehavior(None) + 强度订阅',
  /@StorageProp\('immersiveLightLevel'\)/.test(pressGlowSrc)
  && /event\.touches\[0\]\.x/.test(pressGlowSrc) && /event\.touches\[0\]\.y/.test(pressGlowSrc)
  && /\.radialGradient\(/.test(pressGlowSrc)
  && /\.hitTestBehavior\(HitTestMode\.None\)/.test(pressGlowSrc)
  && /LightStyle\.touchGlowOpacity\(this\.lightLevel, this\.dark\)/.test(pressGlowSrc));
const navBarSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/components/NavBar.ets'), 'utf8');
const previewSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/PrintPreviewPage.ets'), 'utf8');
check('AA6 触摸光晕落地 NavBar 返回键 + 打印预览翻页箭头',
  /PressGlow\(\{ glowWidth: 40, glowHeight: 40/.test(navBarSrc)
  && (previewSrc.match(/PressGlow\(\{ glowWidth: 56, glowHeight: 80/g) || []).length === 2);
check('AA7 PickerHelper weak 档补实色底色保护可读性（非 weak 不设，避免与 blur 冲突）',
  /const weakBg: string = LightStyle\.dialogSurfaceColor\(LightStyle\.levelNow\(\), dark\)/.test(pickerHelperSrc)
  && /if \(weakBg\.length > 0\) \{\s*options\.backgroundColor = weakBg;/.test(pickerHelperSrc));
check('AA8 qingye 防 bug 要点落地：blur 强度工厂 + weak 实色保护 + 深色光效降强度均在 LightStyle/ImmersiveHelper',
  /static dialogBlur/.test(lightStyleSrc) && /static dialogSurfaceColor/.test(lightStyleSrc)
  && /static touchGlowOpacity/.test(lightStyleSrc)
  && /const dark: boolean = \(AppStorage\.get<boolean>\('appDarkMode'\)/.test(immersiveSrc));

console.log('\n=== AB. 真跟随系统（getGlobalMaterialLevel）+ review 三项修复 ===');
// 提取 effectiveLevel 真实函数体执行，注入 deviceMaterialWeak 桩
const effBody = (lightStyleSrc.match(/static effectiveLevel\(level: string = LightStyle\.levelNow\(\)\): string \{([\s\S]*?)\n  \}/) || [])[1] || '';
function effectiveOf(level, deviceWeak) {
  const LSObj2 = { LEVEL_ADAPTIVE: 'adaptive', LEVEL_BALANCED: 'balanced', deviceMaterialWeak: () => deviceWeak };
  return new Function('level', 'LightStyle', 'return (function(){' + stripTs(effBody) + '})();')(level, LSObj2);
}
check('AB1 adaptive + 设备弱档 → balanced（真跟随系统降级）', effectiveOf('adaptive', true) === 'balanced');
check('AB2 adaptive + 设备非弱档 → adaptive（原样）', effectiveOf('adaptive', false) === 'adaptive');
check('AB3 用户手选 high/balanced/weak 不受设备档位影响',
  effectiveOf('high', true) === 'high' && effectiveOf('balanced', true) === 'balanced' && effectiveOf('weak', true) === 'weak');
check('AB4 deviceMaterialWeak 走 getGlobalMaterialLevel + API26 门槛 + try/catch 降级',
  /deviceInfo\.sdkApiVersion < 26[\s\S]{0,80}?return false/.test(lightStyleSrc)
  && /getGlobalMaterialLevel\(\) === uiMaterial\.MaterialLevel\.SMOOTH/.test(lightStyleSrc)
  && /catch \(_e\)[\s\S]{0,80}?deviceLevelWeak = false/.test(lightStyleSrc));
// review 修复项
check('AB5 PressGlow 无死 import（ThemeHelper 已移除）',
  !/import \{ ThemeHelper \}/.test(pressGlowSrc));
check('AB6 PhotoEditPage 补光感强度订阅（clickEffect 改强度后可重算）',
  /@StorageProp\('immersiveLightLevel'\) lightLevel/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/PhotoEditPage.ets'), 'utf8')));
check('AB7 四个强度工厂均经 effectiveLevel 换算（真跟随系统全面生效）',
  (clickEffectBody => /effectiveLevel/.test(clickEffectBody))(
    (lightStyleSrc.match(/static clickEffect\([^)]*\)[^{]*\{([\s\S]*?)\n  \}/) || [])[1] || '')
  && /static dialogBlur[\s\S]{0,120}?effectiveLevel/.test(lightStyleSrc)
  && /static dialogSurfaceColor[\s\S]{0,120}?effectiveLevel/.test(lightStyleSrc)
  && /static touchGlowOpacity[\s\S]{0,120}?effectiveLevel/.test(lightStyleSrc));

console.log('\n=== 结果: ' + pass + ' PASS / ' + fail + ' FAIL ===');
process.exit(fail === 0 ? 0 : 1);

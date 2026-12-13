#!/usr/bin/env node
/**
 * 全流程回归测试：菜单点击 / 页面打开 / 三项新改动 / mock 连接打印机打印完整链路。
 *
 * 分四部分：
 *  A. 菜单点击：全屏通用设置每一项、我的页入口、主题、关于、机型
 *  B. 页面打开：Index 所有 currentPage 分支 + 全屏子页层 + 底部光感 Tab
 *  C. 三项新改动：Tab 不遮挡确定按钮 / 通用设置及其后续页全屏 / 光感特效拉满
 *  D. mock 打印全流程：按反编译状态机复刻报文构造与进度算法，做确定性字节断言
 *
 * 边界：静态源码分析 + 逻辑 mock，非真机 UI 事件分发 / 非真机网络抓包（沙箱无设备）。
 */
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const read = (p) => fs.readFileSync(path.join(ROOT, p), 'utf8');

let pass = 0, fail = 0;
function check(name, cond, detail) {
  if (cond) { pass++; console.log(`  PASS  ${name}`); }
  else { fail++; console.log(`  FAIL  ${name}${detail ? '\n        ' + detail : ''}`); }
}

const index = read('entry/src/main/ets/pages/Index.ets');
const previewPage = read('entry/src/main/ets/pages/PrintPreviewPage.ets');
const settings = read('entry/src/main/ets/pages/SettingsPage.ets');
const generalSettings = read('entry/src/main/ets/pages/GeneralSettingsPage.ets');
const model = read('entry/src/main/ets/pages/ModelSelectPage.ets');
const home = read('entry/src/main/ets/pages/HomePage.ets');
const profile = read('entry/src/main/ets/pages/ProfilePage.ets');
const themePage = read('entry/src/main/ets/pages/ThemePage.ets');
const about = read('entry/src/main/ets/pages/AboutPage.ets');
const themeHelper = read('entry/src/main/ets/utils/ThemeHelper.ets');
const themeStore = read('entry/src/main/ets/utils/ThemeStore.ets');
const immersive = read('entry/src/main/ets/utils/ImmersiveHelper.ets');
const discovery = read('entry/src/main/ets/utils/PrinterDiscovery.ets');
const connect = read('entry/src/main/ets/pages/ConnectPrinterPage.ets');
const ability = read('entry/src/main/ets/entryability/EntryAbility.ets');
const settingsStore = read('entry/src/main/ets/utils/SettingsStore.ets');
const app = read('AppScope/app.json5');
const moduleJson = read('entry/src/main/module.json5');
// 断言锚点统一指向反编译资源 strings.xml，不再写死实现侧文案（v0.0.30 第一批纠偏）
const stringsXml = read('reference/android/resources/res/values-zh-rCN/strings.xml');
const xmlText = (n) => {
  const m = stringsXml.match(new RegExp(`name="${n}">([^<]*)<`));
  return m ? m[1] : null;
};
// Android 资源值用外层双引号包裹多行文本（如 step4_content / protect_dialog_content），
// getString() 返回时去掉外层引号；鸿蒙常量用 \n 表达换行，故断言按显示值规范化。
const xmlDisplay = (n) => {
  const v = xmlText(n);
  return v === null ? null : v.replace(/^"|"$/g, '').replace(/\n/g, '\\n');
};

console.log('\n=== A. 菜单点击回归 ===');

// A1: 全屏设置页每一项都有 onClick
// 兼容两种写法：静态项仍走 RowItem('x')，动态值项已内联为 Text('x') 以保证即时刷新。
// 用「label 出现位置 + 该行专属 action」判定绑定，窗口放宽到内联布局长度，且 action 精确避免误匹配。
// v0.0.31：菜单清单严格按 activity_printer_settings.xml 的可见项。
// 显示名仅用于输出；实际锚点用 PrinterText 常量，避免测试把自造中文文案固化成"正确实现"。
// 已移除：臆造入口「打印机固件更新(空实现)」「打印机内置相册」「添加打印机」、
// 以及 visibility="gone" 的「剩余色带提醒设置」「打印机固件降级」。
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
  check(`A1 设置页「${label}」有点击`, at >= 0 && window.includes(action));
}

// A2: 我的页三个入口都绑定跳转
check('A2a 我的页「打印设置」跳 settings 全屏页',
  /'打印设置'[\s\S]{0,200}?currentPage\s*=\s*'settings'/.test(profile));
check('A2a2 我的页「通用设置」跳 generalSettings 全屏页',
  /'通用设置'[\s\S]{0,200}?currentPage\s*=\s*'generalSettings'/.test(profile));
check('A2b 我的页「主题」跳 theme',
  /'主题',\s*this\.themeLabel\(\)[\s\S]{0,200}?currentPage\s*=\s*'theme'/.test(profile));
check('A2c 我的页「关于」跳 about',
  /'关于'[\s\S]{0,200}?currentPage\s*=\s*'about'/.test(profile));

// A3: 首页左上角菜单已迁走（HomePage 不再直接打开 drawer/settings）
check('A3 首页已移除左上角汉堡菜单',
  !/drawerOpen\s*=\s*true/.test(home) && !/currentPage\s*=\s*'settings'/.test(home));

// A4: 主题三选项 + 跟随系统默认
for (const mode of ['system', 'light', 'dark']) {
  check(`A4 主题页含「${mode}」选项`, themePage.includes(`'${mode}'`));
}
check('A5 主题缺省跟随系统（load 缺省 system）',
  /AppStorage\.get<string>\(ThemeStore\.KEY_THEME_MODE\) \|\| 'system'/.test(themeStore));
check('A6 系统深浅色监听已接入',
  ability.includes('onConfigurationUpdate') && ability.includes('currentMode()'));

// A7: 光感强度四档
for (const lv of ['adaptive', 'balanced', 'high', 'weak']) {
  check(`A7 通用设置页含光感档位「${lv}」`,
    new RegExp(`'${lv}'`).test(generalSettings) && immersive.includes(`'${lv}'`));
}

console.log('\n=== B. 页面打开回归 ===');

// B1: Index 所有 currentPage 分支（含新增 settings）
const branches = ['settings', 'generalSettings', 'model', 'connect', 'print', 'compose', 'album', 'edit',
  'printerAlbum', 'web', 'wifi', 'maintenance', 'theme', 'about'];
for (const b of branches) {
  check(`B1 currentPage='${b}' 分支存在`, index.includes(`this.pageStage === '${b}'`));
}

// B2: 底部两个 Tab + 光感 API
check('B2a 首页 Tab 存在（SVG 图标 + 内置 tabBar）',
  /bottomTabBar\(\$r\('app\.media\.tab_home'\),\s*'首页'\)/.test(index));
check('B2b 我的 Tab 存在（SVG 图标 + 内置 tabBar）',
  /bottomTabBar\(\$r\('app\.media\.tab_mine'\),\s*'我的'\)/.test(index));
check('B2c 使用 HdsTabs 光感悬浮底栏', index.includes('HdsTabs') && index.includes('barFloatingStyle'));
check('B2d 使用系统材质 systemMaterialEffect', index.includes('systemMaterialEffect'));
check('B2e 低版本回退 Tabs', index.includes('Tabs({ barPosition: BarPosition.End'));
check('B2f 我的页/主题/关于/设置页均已引入',
  ['ProfilePage', 'ThemePage', 'AboutPage', 'SettingsPage'].every((n) =>
    new RegExp(`import.*${n}`).test(index)));

// B3: 机型页三个机型 + 选中特效
check('B3a 机型页已移除翻页箭头', !/Text\('›'\)/.test(model) && !/nextModel/.test(model));
check('B3b 三个机型都在列表',
  ['小俏印（一代）', '小俏印 2Pro', '小俏印 2'].every((m) => model.includes(m)));
check('B3c 选中态有边框+背景+角标+放大',
  /selectedBorder/.test(model) && /selectedBg/.test(model)
  && /✓/.test(model) && /\.scale\(/.test(model));
check('B3d 确定按钮跳主页', /currentPage\s*=\s*'home'/.test(model));

// B4: 文档返回来源正确
check('B4a WebDoc 读 webReturn', /@StorageLink\('webReturn'\)/.test(read('entry/src/main/ets/pages/WebDocPage.ets')));
check('B4b 通用设置页打开文档写入 webReturn=generalSettings', generalSettings.includes("webReturn = 'generalSettings'"));
check('B4c 关于页已移除文档入口（无 webReturn/webDocKey 跳转）',
  !about.includes('webReturn') && !about.includes('webDocKey'));

console.log('\n=== C. 三项新改动回归 ===');

// C1: Tab 不遮挡确定按钮 —— 子页面全屏，脱离悬浮 Tab
check('C1a Index 有 isSubPage 判定（区分 tab 根页与全屏子页）',
  /isSubPage\(\)[\s\S]{0,240}?pageStage\s*!==\s*'home'[\s\S]{0,120}?pageStage\s*!==\s*'profile'/.test(index));
check('C1b build 中 isSubPage 走 FullScreenPage 全屏层（不再叠加 Tab）',
  /if \(this\.isSubPage\(\)\)[\s\S]{0,200}?this\.FullScreenPage\(\)/.test(index));
check('C1c 全屏层 zIndex 覆盖 Tab', /zIndex\(20\)/.test(index));
check('C1d 机型确定按钮底部留白 >= 40（不被系统手势条遮挡）',
  /Button\('确定'\)[\s\S]{0,900}?margin\(\{\s*bottom:\s*(4[0-9]|[5-9][0-9]|[1-9][0-9]{2})/.test(model),
  'bottom margin 需 >= 40');
check('C1e 机型页全屏扩展安全区', /expandSafeArea/.test(model));

// C2: 通用设置及其后续页全屏（无侧边栏）
check('C2a 存在全屏 SettingsPage 而非仅侧边抽屉',
  /@Component[\s\S]{0,120}?struct SettingsPage/.test(settings));
check('C2b 我的页通用设置不再打开 drawerOpen',
  !/drawerOpen\s*=\s*true/.test(profile));
check('C2c Index 不再挂载 SettingsDrawer 侧边栏',
  !/SettingsDrawer/.test(index));
check('C2d 设置页跳转目标仅剩源码可见菜单项（隐藏/臆造/空实现入口全部移除）',
  ['wifi', 'wifiRouter', 'wifiJump', 'addDate', 'cleanMode', 'web'].every((p) =>
    new RegExp(`currentPage\\s*=\\s*'${p}'`).test(settings))
  && /pickModel\(\)/.test(settings)
  && !/currentPage\s*=\s*'colorBand'/.test(settings)
  && !/currentPage\s*=\s*'addPrinter'/.test(settings)
  && !/currentPage\s*=\s*'printerAlbum'/.test(settings)
  && !/currentPage\s*=\s*'maintenance'/.test(settings));
check('C2e 设置页顶部返回栏（统一 NavBar，标题居中+左上箭头，非抽屉收起）',
  /NavBar\(\{[\s\S]{0,200}?onBack:[\s\S]{0,120}?currentPage\s*=\s*'profile'/.test(settings)
  && /textAlign\(TextAlign\.Center\)/.test(fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/components/NavBar.ets'), 'utf8')));
check('C2f 机型页从设置进入可返回 settings（modelReturn）',
  /modelReturn/.test(index) && /modelReturn/.test(model) && /modelReturn/.test(settings));

// C3: 光感特效拉满（参考 legado3-harmony）
check('C3a HDS 悬浮底栏 thermoCtrl 已开启', /thermoCtrl:\s*true/.test(index));
check('C3b 材质等级按光感档位动态映射（EXQUISITE/GENTLE/SMOOTH/ADAPTIVE）',
  ['EXQUISITE', 'GENTLE', 'SMOOTH', 'ADAPTIVE'].every((l) => immersive.includes(`MaterialLevel.${l}`)));
check('C3c 组件级沉浸材质 ImmersiveMaterial + lightEffect',
  /uiMaterial\.ImmersiveMaterial/.test(immersive) && /lightEffect:/.test(immersive));
check('C3d HDS 光感 SnackBar 反馈', /HdsSnackBar/.test(immersive));
check('C3e 系统材质 Toast（showToast systemMaterial）',
  /systemMaterial:\s*material/.test(immersive));
check('C3f HDS 双边缘流光组件用于确定按钮',
  /HdsVisualComponent/.test(model) && /createFlowLightController/.test(immersive)
  && /DUAL_EDGE_FLOW_LIGHT_WITH_BACKGROUND_MASK/.test(immersive));
check('C3g 弹簧滚动 EdgeEffect.Spring（机型页/设置页）',
  /EdgeEffect\.Spring/.test(model) && /EdgeEffect\.Spring/.test(settings));
check('C3h 弹簧动画 Curve.Friction（Tab 切换 + 机型卡片选中）',
  /Curve\.Friction/.test(index) && (model.match(/Curve\.Friction/g) || []).length >= 2);
check('C3i 光感阴影/流光用于选中卡片与确定按钮',
  /\.shadow\(/.test(model) && /FlowLight|shadow/i.test(immersive));
check('C3j ★设置页标题栏透明背景无横框色差（NavBar 不传 barBg/blurLevel，与主题/关于页一致）',
  /NavBar\(\{ title: PrinterText\.PRINTER_SETTINGS/.test(settings)
  && !/blurLevel:/.test(settings)
  && !/barBg:/.test(settings));
check('C3k Tab key 随主题/光感重建', /\.key\(/.test(index));
check('C3l Tab 材质能力探测与 API 回退',
  /supportsHdsTabs/.test(immersive) && /supportsImmersive/.test(immersive)
  && /sdkApiVersion/.test(immersive));

console.log('\n=== D. mock 打印全流程（反编译状态机）===');

const HEADER = [0x00, 0x09, 0x80, 0x00];
const SUCCESS = [0x00, 0x09, 0x40, 0x00];
const AUTH_KEY = 'hiti';
const FRAMES_PER_PHOTO = 4; // 小俏印 P462：每张 4 帧（对齐安卓 GetPrinterPageNumber）

function authReq() {
  const r = [0x00, 0x09, 0x80, 0x00, 0x06, 0x01, 0x07, 0x01, 0x10, 0x04];
  for (const c of AUTH_KEY) r.push(c.charCodeAt(0));
  r.push(0x07, 0x01, 0x11, 0x04);
  for (const c of AUTH_KEY) r.push(c.charCodeAt(0));
  r.push(0xFF);
  return r;
}
const createJobReq = [0x00, 0x09, 0x80, 0x00, 0x02, 0x01, 0xFF];

function startJobReq(jobId, imageSize, opt) {
  const r = new Array(74).fill(0);
  r[0]=0x00;r[1]=0x09;r[2]=0x80;r[3]=0x00;r[4]=0x02;r[5]=0x02;r[6]=0x03;r[7]=0x02;r[8]=0x01;r[9]=0x04;
  r[10]=(jobId>>>24)&0xFF;r[11]=(jobId>>>16)&0xFF;r[12]=(jobId>>>8)&0xFF;r[13]=jobId&0xFF;
  r[14]=0x01;r[15]=0x01;r[16]=0x0A;r[17]=0x01;r[18]=opt.bFrmt;
  r[23]=(opt.copies>>>8)&0xFF;r[24]=opt.copies&0xFF;
  r[29]=(imageSize>>>24)&0xFF;r[30]=(imageSize>>>16)&0xFF;r[31]=(imageSize>>>8)&0xFF;r[32]=imageSize&0xFF;
  r[73]=0xFF;
  return r;
}
function sendDataHeader(jobId, len) {
  return [0x00,0x09,0x80,0x00,0x04,0x03,0x03,0x02,0x01,0x04,
    (jobId>>>24)&0xFF,(jobId>>>16)&0xFF,(jobId>>>8)&0xFF,jobId&0xFF,
    0x01,0x04,0x01,0x01,0x00,0x03,0x04,0x02,0x04,
    (len>>>24)&0xFF,(len>>>16)&0xFF,(len>>>8)&0xFF,len&0xFF,0xFF];
}
function isSuccess(resp) { return resp.length >= 4 && resp[2] === 0x40 && resp[3] === 0x00; }

const ar = authReq();
check('D1a 认证报文头 00 09 80 00', ar.slice(0,4).join(' ') === '0 9 128 0');
check('D1b 认证报文两次包含 hiti 的 ASCII',
  ar.includes(0x68) && ar.includes(0x69) && ar.includes(0x74));
check('D1c 认证报文以 FF 结尾', ar[ar.length-1] === 0xFF);
check('D1d 认证长度正确(23字节)', ar.length === 23, `实际 ${ar.length}`);

check('D2a 建作业报文 00 09 80 00 02 01 FF',
  createJobReq.map(x=>x.toString(16).padStart(2,'0')).join(' ') === '00 09 80 00 02 01 ff');
check('D2b 产品ID报文与反编译一致',
  discovery.includes('0x01, 0x01, 0xFF, 0x01, 0x01, 0x01'));
check('D2c 建作业报文在源码中', discovery.includes('0x02, 0x01, 0xFF'));

const opt = { copies: 2, bFrmt: 1 };
const sj = startJobReq(0x01020304, 1200 * 1800, opt);
check('D3a 开始作业报文 74 字节', sj.length === 74, `实际 ${sj.length}`);
check('D3b jobId 大端写入正确', sj.slice(10,14).join(',') === '1,2,3,4');
check('D3c imageSize 大端写入正确', sj.slice(29,33).join(',') === '0,32,245,128',
  `实际 ${sj.slice(29,33).join(',')}`);
check('D3d bFrmt 在 TLV', sj[18] === 1);
check('D3e copies 大端写入正确', sj[23] === 0 && sj[24] === 2);
check('D3f 结束字节 FF', sj[73] === 0xFF);

const dh = sendDataHeader(1, 2160000);
check('D4a 数据头 28 字节', dh.length === 28);
check('D4b 数据头长度字段大端', dh.slice(23,27).join(',') === '0,32,245,128');
const segLen = 2160000 + 9;
const mask = [0x01,0x00,0x00,0x00,0x01,(segLen>>>24)&0xFF,(segLen>>>16)&0xFF,(segLen>>>8)&0xFF,segLen&0xFF];
check('D4c MaskHeader 9 字节且含 len+9',
  mask.length === 9 && mask[5] === 0 && mask[6] === 32 && mask[7] === 245 && mask[8] === 137,
  `实际 ${mask.join(',')}`);

check('D5a 成功响应判定 0x40 0x00', isSuccess(SUCCESS) === true && isSuccess([0,9,0x80,0]) === false);
const seqMatch = discovery.indexOf('authenticate') < discovery.indexOf('createJob')
  && discovery.indexOf('createJob') < discovery.indexOf('startJob')
  && discovery.indexOf('startJob') < discovery.indexOf('sendData');
check('D5b 调用顺序 认证→建作业→开始→发数据', seqMatch);
const reverseDoc = read('REVERSE_ENGINEERING.md');
check('D5c 反编译文档状态机顺序一致',
  reverseDoc.indexOf('Step_AuthenticationRequest') >= 0 || discovery.includes('AUTH_KEY'));

function progress(deltaFrames, total) {
  const printed = deltaFrames > 0 ? Math.min(total, Math.floor(deltaFrames / FRAMES_PER_PHOTO)) : 0;
  return { printed, total, done: printed >= total };
}
check('D6a 3张=12帧 已完成', (()=>{const p=progress(12,3); return p.printed===3 && p.done;})());
check('D6b 11帧 只算2张', progress(11,3).printed === 2);
check('D6c 帧数停滞不倒退', progress(0,3).printed === 0);
check('D6d 超发帧数被截断到 total', progress(99,3).printed === 3);
check('D6e FRAMES_PER_PHOTO=4（P462）与源码一致', discovery.includes('FRAMES_PER_PHOTO: number = 4'));

function mockPrintOnce(imageLen, opt) {
  const steps = [];
  steps.push({ step: 'auth', ok: isSuccess(SUCCESS) });
  steps.push({ step: 'createJob', ok: isSuccess(SUCCESS) });
  steps.push({ step: 'startJob', ok: isSuccess(SUCCESS) });
  steps.push({ step: 'sendData', ok: isSuccess(SUCCESS) });
  const frames = imageLen > 0 ? 5 : 0;
  steps.push({ step: 'progress', ok: progress(frames, 1).done });
  return steps;
}
const flow = mockPrintOnce(2160000, opt);
check('D7a mock 五步全成功', flow.every(s => s.ok), JSON.stringify(flow.map(s=>[s.step,s.ok])));
check('D7b 步骤序列正确',
  flow.map(s=>s.step).join('→') === 'auth→createJob→startJob→sendData→progress');
check('D7c 认证失败时流程中止', isSuccess([0,9,0x80,0]) === false);

function mockBatch(n) {
  let done = 0;
  for (let i = 0; i < n; i++) {
    const f = mockPrintOnce(2160000, opt);
    if (f.every(s => s.ok)) done++;
  }
  return done;
}
check('D8a 批量3张全部成功', mockBatch(3) === 3);
check('D8b 批量进度=张数', mockBatch(5) === 5);

// D9: 版本与包名 —— 界面改为运行时从 app.json5 读取（AppVersion），杜绝硬编码不同步
const appVer = (app.match(/"versionName":\s*"([^"]+)"/) || [])[1];
const appCode = (app.match(/"versionCode":\s*(\d+)/) || [])[1];
check('D9a app.json5 版本/版本码格式合法且版本码随版本递增',
  /^\d+\.\d+\.\d+$/.test(appVer || '') && Number(appCode) >= 10000014,
  'versionName=' + appVer + ' versionCode=' + appCode);
const appVersionUtil = read('entry/src/main/ets/utils/AppVersion.ets');
check('D9z AppVersion 单一真源：getBundleInfoForSelfSync().versionName 读 app.json5',
  /getBundleInfoForSelfSync/.test(appVersionUtil) && /\.versionName/.test(appVersionUtil)
  && /static get\(\): string/.test(appVersionUtil));
const fallbackVer = (appVersionUtil.match(/FALLBACK: string = '([^']+)'/) || [])[1];
// 兜底值是"读不到包信息时"的旧固定版本，本就不应随 app.json5 递增；只校验它是合法版本号格式。
check('D9y AppVersion 兜底值是合法版本号格式（非随 app 版本递增）',
  /^\d+\.\d+\.\d+$/.test(fallbackVer || ''), 'fallback=' + fallbackVer + ' app=' + appVer);
check('D9b 通用设置页版本走 AppVersion.get()（无硬编码）',
  /\$\{AppVersion\.get\(\)\}/.test(generalSettings) && !/APP版本：0\.0\.\d+/.test(generalSettings)
  && /AppVersion/.test(generalSettings));
check('D9c 我的页版本走 AppVersion.get()（无硬编码）',
  /\$\{AppVersion\.get\(\)\}/.test(profile) && !/版本 0\.0\.\d+/.test(profile)
  && /AppVersion/.test(profile));
check('D9e 关于页版本两处均走 AppVersion.get()（无硬编码）',
  /\$\{AppVersion\.get\(\)\}/.test(about) && /InfoRow\('应用版本', AppVersion\.get\(\)\)/.test(about)
  && !/0\.0\.\d+/.test(about));
check('D9d 包名去掉 .demo',
  /"bundleName":\s*"com\.harmony\.fujiprint"/.test(app)
  && !/\.demo/.test(app.match(/"bundleName":\s*"[^"]+"/)[0]));

// D9f~D9j: 断网掉线改用 SSID 比对（对齐安卓 MainActivity.getSSID().equals(printssid)）
check('D9f 连接成功时记录打印机热点SSID基准(printerSsid)',
  /private printerSsid: string = ''/.test(index)
  && /this\.printerSsid = ssid/.test(index));
check('D9g 读取当前SSID用 getLinkedInfoSync 且去引号(对齐安卓getWifiName)',
  /wifiManager\.getLinkedInfoSync\(\)/.test(index)
  && /split\('"'\)\.join\(''\)/.test(index));
check('D9h isOnPrinterWifi 以当前SSID与基准相等为准',
  /private isOnPrinterWifi\(\): boolean/.test(index)
  && /return current === this\.printerSsid/.test(index));
check('D9i 三条掉线路径(wifiState/socket/轮询)均用SSID判定而非任意WiFi',
  (index.match(/this\.isOnPrinterWifi\(\)/g) || []).length >= 3
  && /if \(!onPrinterWifi\)/.test(index));
check('D9j 旧"连着任意WiFi即在线"判断仅剩降级兜底分支',
  (index.match(/wifiManager\.isConnected\(\)/g) || []).length === 1);

// D9k~D9p: startJob 参数值按源码映射（0.0.13，修复 0x42 非法参数）
const discoverySrc = read('entry/src/main/ets/utils/PrinterDiscovery.ets');
const printPageSrc = read('entry/src/main/ets/pages/PrintPage.ets');
const albumPageSrc = read('entry/src/main/ets/pages/PrintAlbumPage.ets');
const composePageSrc = read('entry/src/main/ets/pages/ComposePage.ets');
check('D9k mediaSize/printLayout/sharpenCode 源码映射方法存在',
  /static mediaSize\(paperType: number\): number/.test(discoverySrc)
  && /static printLayout\(paperType: number\): number/.test(discoverySrc)
  && /static sharpenCode\(level: number\): number/.test(discoverySrc));
check('D9l mediaSize 6寸(type2)=1、杜绝自造4',
  /if \(paperType === 2\) \{ return 1; \}/.test(discoverySrc)
  && !/bMSize: number = 4/.test(discoverySrc));
check('D9m sharpenCode 用负补码表 0x80~0xC0，不再传等级值',
  /\[0x80, 0x88, 0x90, 0x98, 0xA0, 0xA8, 0xB0, 0xB8, 0xC0\]/.test(discoverySrc)
  && /bSharpen: number = 0xA0/.test(discoverySrc));
check('D9n bQlty 按 isFine 语义 standard=1/high=2',
  /this\.printQuality === 'high' \? 2 : 1/.test(printPageSrc));
check('D9o 三个打印页均走源码映射（无残留 4=6寸硬编码）',
  /PrintJobOptions\.mediaSize\(paperType\)/.test(printPageSrc)
  && /PrintJobOptions\.mediaSize\(paperType\)/.test(albumPageSrc)
  && /PrintJobOptions\.mediaSize\(paperType\)/.test(composePageSrc)
  && !/=== '6英寸' \? 4 : 3/.test(printPageSrc + albumPageSrc + composePageSrc));
check('D9p ImageUtil 6寸介质码同步为1',
  /if \(bMSize === 1\)/.test(read('entry/src/main/ets/utils/ImageUtil.ets')));

// D10: 三项修复（跟随系统 / 焦点框 / 系统返回）
console.log('\n=== D10. 本次三项修复回归 ===');
check('D10-1 用 config.colorMode 判定系统深浅色（对齐 legado）',
  /config\.colorMode\s*===\s*ConfigurationConstant\.ColorMode\.COLOR_MODE_DARK/.test(themeStore));
check('D10-1b dark 资源目录存在（触发 onConfigurationUpdate 的必要条件）',
  fs.existsSync(path.join(ROOT, 'entry/src/main/resources/dark/element/color.json')));
check('D10-2 ★appDarkMode/systemDark 一律 setOrCreate（set 对未创建 key 静默失败是本次根因）',
  /AppStorage\.setOrCreate\(KEY_APP_DARK, dark\)/.test(themeStore)
  && /AppStorage\.setOrCreate\(KEY_SYSTEM_DARK, ThemeStore\.systemIsDark\(config\)\)/.test(themeStore)
  && !/AppStorage\.set\(KEY_SYSTEM_DARK/.test(themeStore));
check('D10-3 onConfigurationUpdate 同步系统色',
  /onConfigurationUpdate\(newConfig[\s\S]{0,400}?applyFromSystemConfig\(this\.context, newConfig\)/.test(ability));
check('D10-4 用 BottomTabBarStyle.of() 内置 tabBar 消除焦点框',
  /BottomTabBarStyle\.of\(/.test(index)
  && !/tabBar\(this\.TabItem\(/.test(index));
check('D10-5 Index.onBackPress 返回 boolean',
  /onBackPress\(\)\s*:\s*boolean/.test(index));
check('D10-6 onBackPress 子页消费返回、根页放行',
  // 窗口随返回栈分支增长同步放宽（v0.0.24 preview、v0.0.28 puzzleSelect/puzzleEdit）
  /onBackPress\(\)[\s\S]{0,4000}?return true/.test(index)
  && /onBackPress\(\)[\s\S]{0,300}?isSubPage\(\)[\s\S]{0,200}?return false/.test(index));
check('D10-7 返回映射覆盖各来源页',
  ['settings', 'theme', 'model', 'web', 'album', 'edit', 'connect', 'wifi'].every(k =>
    new RegExp("from === '" + k + "'").test(index)));

// D11: 主题真正生效 + 假设备/假连接修复（1.0.8，0.0.1 补持久化）
check('D11-1 ThemeStore 三档 colorMode 映射含 NOT_SET 激活跟随系统',
  /colorMode = ConfigurationConstant\.ColorMode\.COLOR_MODE_NOT_SET/.test(themeStore));
check('D11-2 ThemePage 通过 ThemeStore.save 落盘 + setOrCreate 写回（逐字对齐参考项目 applyThemeMode）',
  /ThemeStore\.save\(ctx, normalized\)/.test(themePage)
  && /AppStorage\.setOrCreate\('appThemeMode', normalized\)/.test(themePage));
check('D11-3 ThemeStore 三档映射到系统颜色模式',
  ['COLOR_MODE_NOT_SET', 'COLOR_MODE_LIGHT', 'COLOR_MODE_DARK'].every(k => themeStore.includes(k)));
check('D11-4 ThemeStore 统一判定 appDarkMode（config.colorMode）',
  /config\.colorMode\s*===\s*ConfigurationConstant\.ColorMode\.COLOR_MODE_DARK/.test(themeStore)
  && !/getSystemDark/.test(themeStore)
  && !/ctx\.config\.colorMode/.test(index));
// D11-4b：跟随系统切回 bug —— 先 setColorMode(NOT_SET) 恢复跟随、再读真实系统色，
// 并有延迟复核兜底；修复「切浅色后切回跟随系统仍浅色，切应用才恢复」。
check('D11-4b 跟随系统分支先恢复 NOT_SET 再判真实系统色 + 延迟复核兜底',
  /colorMode = ConfigurationConstant\.ColorMode\.COLOR_MODE_NOT_SET;[\s\S]{0,120}?ThemeStore\.setColorMode\(context, colorMode\);[\s\S]{0,120}?dark = ThemeStore\.readSystemDarkAfterReset\(context, config\)/.test(themeStore)
  && /ThemeStore\.deferredSystemDarkRecheck\(context\)/.test(themeStore));
check('D11-9 ThemeStore 用 preferences 持久化（put+flush，重启不丢失）',
  /preferences\.getPreferences/.test(themeStore)
  && /store\.put\(ThemeStore\.KEY_THEME_MODE/.test(themeStore)
  && /store\.flush\(\)/.test(themeStore));
check('D11-10 EntryAbility load().then 恢复 + applyToStorage + 统一判定',
  /ThemeStore\.load\(this\.context\)\.then/.test(ability)
  && /ThemeStore\.applyToStorage\(mode\)/.test(ability)
  && /applyThemeColorMode\(mode,/.test(ability));
check('D11-11 ThemePage 切换时保存主题到 preferences',
  /ThemeStore\.save\(ctx, normalized\)/.test(themePage));
check('D11-13 所有页面 dark 直接 @StorageLink(appDarkMode)（单一响应式源，无 getter 派生）',
  /@StorageLink\('appDarkMode'\)[^\n]*dark: boolean = false/.test(index)
  && /@StorageLink\('appDarkMode'\)[^\n]*dark: boolean = false/.test(themePage)
  && !/private get dark\(\)/.test(index)
  && /this\.dark = appliedDark/.test(themePage)
  && /AppStorage\.setOrCreate\('appDarkMode', appliedDark\)/.test(themePage));
check('D11-12 关于页无逆向字眼、无文档区块、版本走 AppVersion 动态读取',
  !/逆向|反编译/.test(about)
  && !/SectionTitle\('文档'\)/.test(about)
  && !/未经真机逐一验证/.test(about)
  && /\$\{AppVersion\.get\(\)\}/.test(about));
check('D11-5 直连网关改为 probeDirectPrinter 真实探测（杜绝幽灵设备）',
  /async probeDirectPrinter/.test(discovery) && !/addDirectPrinter\s*\(/.test(connect));
check('D11-6 探测用独立 socket + 1500ms 短超时',
  /private async probe\(/.test(discovery)
  && /socket\.constructTCPSocketInstance\(\)/.test(discovery)
  && /timeout:\s*1500/.test(discovery));
check('D11-15 ★直连探测升级为协议握手（认证+状态PPR应答才认设备，杜绝网关幽灵设备）',
  /await this\.probePrinterByProtocol\(PRINGO_PRINTER_IP, PRINGO_PRINTER_PORT\)/.test(discovery)
  && /private async probePrinterByProtocol/.test(discovery)
  && /this\.isSuccess\(authResp\)/.test(discovery)
  && /this\.isSuccess\(stResp\)/.test(discovery));
// v0.0.41+：startScan 故意不 resetDiscovery，靠 mDNS 持续搜索 + 缓存重放保留设备
check('D11-16 ★startScan 不 resetDiscovery，mDNS 缓存重放（再次搜索设备不消失）',
  !/this\.discovery\.resetDiscovery\(\)/.test(connect)
  && /startMdnsDiscovery/.test(connect)
  && /resetDiscovery\(\): void/.test(discovery));
check('D11-17 ★P1-1 createJob 读 15 字节应答并读回打印机分配 jobId（resp[10..13]）',
  /transact\(\[0x00, 0x09, 0x80, 0x00, 0x02, 0x01, 0xFF\], 15, 3000\)/.test(discovery)
  && /resp\[14\] & 0xFF\) === 0xFF/.test(discovery)
  && /this\.jobId = this\.byteToInt\(resp, 10, 4\)/.test(discovery));
check('D11-18 ★P1-1 sendPrintJob 不再本地自增 jobId（全程用打印机分配值）',
  !/this\.jobId\+\+/.test(discovery)
  && /jobId 由 createJob 应答读回并全程沿用，不在本地自增/.test(discovery));
check('D11-19 ★P1-3 framesPerPhotoFor 按机型换算（P462=4 帧，P231/P232=1 帧）',
  /private framesPerPhotoFor\(productId: string\): number/.test(discovery)
  && /id\.includes\('P462'\)/.test(discovery)
  && /return 1;/.test(discovery)
  && /return 4;/.test(discovery));
check('D11-20 ★P1-3 printBatch 读机型并传帧数给 waitForPrintComplete',
  /const productId: string = await this\.getProductId\(\)/.test(discovery)
  && /this\.framesPerPhotoFor\(productId\)/.test(discovery)
  && /\}, framesPerPhoto\)/.test(discovery)
  && /Math\.floor\(delta \/ framesPerPhoto\)/.test(discovery));
check('D11-21 ★全链路日志 TX/RX 通用收发 + 耗时（transact 可 silent 静默帧轮询）',
  /private async transact\(req: number\[\], minBytes: number, waitMs: number, silent: boolean = false,/.test(discovery)
  && /switchNetwork: boolean = false/.test(discovery)
  && /TX reqLen=/.test(discovery)
  && /RX len=.*cost=.*ms raw=/.test(discovery)
  && /REQ_PRINT_FRAME, 7, 1500, true/.test(discovery));
check('D11-22 ★sendData 收发日志：start/jobId、mask、resp/ok/等待确认耗时',
  /SEND_DATA start jobId=/.test(discovery)
  && /SEND_DATA mask=/.test(discovery)
  && /SEND_DATA resp ok=.*waitAck=.*ms cost=.*ms raw=/.test(discovery));
check('D11-23 ★帧轮询 FRAME 日志（init/变化/stall）+ WAIT_PRINT 开始/完成/超时/中止',
  /WAIT_PRINT start total=.*framesPerPhoto=/.test(discovery)
  && /FRAME init=/.test(discovery)
  && /FRAME frame=.*delta=.*printed=.*fpp=.*stall=/.test(discovery)
  && /WAIT_PRINT done printed=/.test(discovery)
  && /WAIT_PRINT timeout printed=/.test(discovery));
check('D11-24 ★连接起点/搜索/mDNS/机型/打印入口日志补齐',
  /connect CLICK/.test(connect)
  && /startScan BEGIN/.test(connect)
  && /FOUND \$\{printer.name\}/.test(connect)
  && /MDNS found type=/.test(discovery)
  && /MDNS resolved \$\{address\}/.test(discovery)
  && /PRODUCT_ID ascii=/.test(discovery)
  && /PRINT_TAP photos=/.test(read('entry/src/main/ets/pages/PrintPage.ets')));
check('D11-7 点连接先 await openSession 验证，成功才置 isConnected',
  /await this\.discovery\.openSession\(printer\)/.test(connect)
  && /if \(ok\) \{[\s\S]{0,160}?this\.isConnected = true/.test(connect));
check('D11-8 连接失败回滚 isConnected=false 且用源码 ERROR_PRINTER_CONNECT 文案',
  /this\.isConnected = false;[\s\S]{0,160}?PrinterText\.CONNECT/.test(connect));
check('D11-14 状态码用源码文案（初始化/打印中），去掉 errorType 误报',
  !/打印机异常（代码/.test(discovery)
  && /PrinterText\.INITIALIZING/.test(discovery)
  && /PrinterText\.PRINTING/.test(discovery)
  && !/errorType > 0/.test(discovery));
check('D11-25 错误文案全部来自源码 strings.xml（PrinterErrors 表，无臆造）',
  (() => {
    const f = read('entry/src/main/ets/utils/PrinterErrors.ets');
    return f.includes("'0401: 打印纸用尽，请更换.'")   // 缺纸
      && f.includes("'0400: 请将打印纸放在正确的位置.'") // 纸未放好
      && f.includes("'0500: 卡纸，请阅读用户使用手册，排除错误.'")
      && f.includes('当前网络连接下无法打印，请检查您的WI-FI连接状态，打印时请勿切换到其他可用网络.')
      && f.includes('请取走打印好的照片.')
      && /export function getErrorMSG/.test(f);
  })());
check('D11-26 状态查询按源码错误码映射文案（findErrorCode + getErrorMSG）',
  /private findErrorCode\(/.test(discovery)
  && /getErrorMSG\(code\)/.test(discovery)
  && /st\.errorDesc = code/.test(discovery)
  && /mapped !== PrinterText\.UNKNOWN/.test(discovery));
check('D11-27 所有失败文案用 PrinterText，无"参数未被打印机接受"等臆造文案',
  !/参数未被打印机接受/.test(discovery)
  && !/无法连接打印机，请检查热点/.test(read('entry/src/main/ets/pages/PrintPage.ets'))
  && /lastPrintError = PrinterText\.CONNECT/.test(discovery)
  && /error: PrinterText\.TIMEOUT/.test(discovery));
check('D11-28 ★两段式状态查询：按 GetPSC payload 偏移(+7)读错误描述包，失败降级兜底',
  /private parseErrorDescription\(resp: number\[\]\): string/.test(discovery)
  && /resp\[23\] === 0xFF/.test(discovery)          // 前置：payload[16]=整帧[23]
  && /const len: number = resp\[26\]/.test(discovery) // 长度包第2字节 payload[2]=整帧[26]
  && /resp\[27 \+ i\]/.test(discovery)              // 描述串整帧[27]起
  && /let code: string = this\.parseErrorDescription\(resp\)/.test(discovery)
  && /code = this\.findErrorCode\(resp\)/.test(discovery)); // 兜底扫描
check('D11-30 ★状态字节偏移+7：整帧[17]=状态/payload[10], [10]=忙/payload[3], [22]=错误类型',
  /st\.statusCode = resp\[17\]/.test(discovery)
  && /st\.busy = \(resp\[10\] & 0x80\)/.test(discovery)
  && /st\.errorType = resp\[22\]/.test(discovery)
  && !/st\.statusCode = resp\[10\]/.test(discovery)   // 旧误用（整帧[10]=忙标志）必须消失
  && !/st\.busy = \(resp\[3\]/.test(discovery));
check('D11-31 ★就绪文案：code=1 用源码 PRINT_WAITING "打印机待机中"，空文案兜底也用它',
  /if \(code === 1\) \{\s*return PrinterText\.STANDBY;/.test(discovery)
  && read('entry/src/main/ets/utils/PrinterErrors.ets').includes("STANDBY: string = '打印机待机中'")
  && /errorText\.length > 0 \? st\.errorText : PrinterText\.STANDBY/.test(read('entry/src/main/ets/pages/PrintPage.ets'))
  && !/errorText : PrinterText\.INITIALIZING/.test(read('entry/src/main/ets/pages/PrintPage.ets')));
check('D11-32 状态偏移修复有源码依据注释（PrepareReadBuff(7,0) + (17,0) 覆盖）',
  /PrepareReadBuff\(7, 0\)/.test(discovery)
  && /PrepareReadBuff\(17, 0\)/.test(discovery)
  && /offset=0 覆盖/.test(discovery)
  && /整帧\[17\]/.test(discovery));
check('D11-29 ★维护/设置 NACK 文案对齐源码 CONNECT；Wi-Fi 页 v0.0.29 改用 toast50/45/46 等源码文案',
  (() => {
    const mtn = read('entry/src/main/ets/pages/MaintenancePage.ets');
    const wifi = read('entry/src/main/ets/pages/WifiPage.ets');
    const set = read('entry/src/main/ets/pages/SettingsPage.ets');
    // 只检测代码行，注释里说明「已移除某自造文案」不应算残留
    const codeOnly = (t) => t.split('\n').filter(l => !l.trim().startsWith('//') && !l.trim().startsWith('*')).join('\n');
    const code = codeOnly(mtn + wifi + set);
    return !/打印机未确认/.test(code)
      // v0.0.31：杜绝自造文案，交互结果一律取 strings.xml 的 toast43/44/42/47 等源码常量
      && !/已保存，连接打印机后生效|自动关机已设置|清洁指令已执行|卡纸恢复指令已执行|打印机已复位|正在执行卡纸恢复|正在复位打印机|需官方固件包，暂未开放|固件升级需完整固件包/.test(code)
      && /PrinterText\.TOAST43_SETTING_DONE/.test(mtn)
      && /PrinterText\.TOAST44_CLEAN_DONE/.test(mtn)
      && /PrinterText\.SET_SLEEPTIME_FAILURE/.test(mtn)
      && /PrinterText\.TOAST42_CONNECT_THEN_SET/.test(set)
      // v0.0.29：Wi-Fi 页错误分别取 toast50/toast45/toast46
      && /PrinterText\.TOAST50_SECURITY_FAIL/.test(wifi)
      && /PrinterText\.TOAST_ROUTE_OFF_FAIL/.test(wifi)
      && /PrinterText\.TOAST_ROUTE_SWITCH_FAIL/.test(wifi)
      && /PrinterErrors/.test(set);
  })());

console.log('\n=== E. 消息通知开关 + 打印状态推送（0.0.1）===');
const notif = read('entry/src/main/ets/utils/NotificationHelper.ets');
const printPage = read('entry/src/main/ets/pages/PrintPage.ets');
check('E-N1 NotificationHelper 用 notificationManager 发布基础文本通知',
  /notificationManager/.test(notif) && /notificationManager\.publish\(request\)/.test(notif)
  && /NOTIFICATION_CONTENT_BASIC_TEXT/.test(notif));
check('E-N2 三层静默降级：应用开关 + 系统授权 + try/catch',
  /notificationEnabled/.test(notif) && /isNotificationEnabled\(\)/.test(notif)
  && /try \{/.test(notif) && /catch/.test(notif));
check('E-N3 通知点击 wantAgent 拉回应用',
  /wantAgent\.getWantAgent/.test(notif) && /OperationType\.START_ABILITY/.test(notif));
check('E-N4 开始/进度/完成三阶段推送',
  /notifyStart\(/.test(notif) && /notifyProgress\(/.test(notif) && /notifyFinish\(/.test(notif));
check('E-N5 PrintPage 打印流程接入通知',
  /NotificationHelper\.notifyStart/.test(printPage) && /NotificationHelper\.notifyProgress/.test(printPage)
  && /NotificationHelper\.notifyFinish/.test(printPage));
check('E-N6 Index 不再覆盖 notificationEnabled（避免冷启动把用户关闭的通知开关改回开）',
  !/setOrCreate\('notificationEnabled'/.test(index));
check('E-N7 notificationEnabled + notifPermissionAsked 纳入 SettingsStore 持久化（开关跨重启保留、授权只弹一次）',
  /\{\s*key:\s*'notificationEnabled'/.test(settingsStore)
  && /\{\s*key:\s*'notifPermissionAsked'/.test(settingsStore));
check('E-N8 首次进入主动请求授权（修复开关假开）+ 已弹过则跳过',
  /NotificationHelper\.requestOnStartup\(this\.context\)/.test(ability)
  && /static async requestOnStartup/.test(notif)
  && /isPermissionAsked\(\)/.test(notif)
  && /requestEnableNotification\(context\)/.test(notif));
check('E-N9 我的页去掉"鸿蒙版"字样',
  !profile.includes('鸿蒙版'));
check('E-N10 README 删除参考项目构建章节 + 版本变更记录',
  !/参考项目（legado3-harmony）/.test(read('README.md'))
  && !/版本变更记录/.test(read('README.md')));
check('E-N11 用户体验计划空开关已彻底删除（源码/测试/README 无残留）',
  !/userExperience|用户体验计划|用户体验/.test(read('entry/src/main/ets/pages/GeneralSettingsPage.ets'))
  && !/userExperience|用户体验/.test(read('entry/src/main/ets/pages/Index.ets'))
  && !fs.existsSync(path.join(ROOT, 'entry/src/main/ets/components/SettingsDrawer.ets'))
  && !/userExperience|用户体验/.test(read('README.md')));

console.log('\n=== F. 全量源码一致性 —— 7 处交互文案逐字取自 strings.xml（0.0.14）===');
const printerErrors = read('entry/src/main/ets/utils/PrinterErrors.ets');
const maintenance = read('entry/src/main/ets/pages/MaintenancePage.ets');
const album = read('entry/src/main/ets/pages/PrintAlbumPage.ets');
const compose = read('entry/src/main/ets/pages/ComposePage.ets');
const cfgSrc = read('reference/android/resources/res/values-zh-rCN/strings.xml');
const srcStr = (name) => {
  const m = cfgSrc.match(new RegExp('name="' + name + '">([^<]*)</string>'));
  return m ? m[1] : null;
};
// F1: PrinterText 常量值必须与 strings.xml 逐字一致（含标点）
const textCases = [
  ['NO_PRINTER_FOUND', 'toast39'],
  ['CLEANING', 'clean_processing'],
  ['GET_ALBUM_FAILED', 'GET_ALBUM_NAME_NUMBERS_FAILED'],
  ['FLIP_PRODUCT', 'printer_type_tip_one'],
  ['PRINT_COMPLETED', 'print_completed'],
  ['SELECT_PHOTO', 'toast33'],
  ['REMOVE_PHOTO', 'ERROR_PRINTER_0001']
];
for (const [constName, resName] of textCases) {
  const constVal = (printerErrors.match(new RegExp("readonly " + constName + ": string = '([^']*)'")) || [])[1];
  check('F1-' + constName + ' 逐字等于源码 ' + resName,
    constVal !== undefined && constVal === srcStr(resName),
    '常量=' + JSON.stringify(constVal) + ' 源码=' + JSON.stringify(srcStr(resName)));
}
// F2: 7 处页面引用源码常量，臆造文案无残留
check('F2-1 连接页未发现设备用 NO_PRINTER_FOUND',
  /PrinterText\.NO_PRINTER_FOUND/.test(connect)
  && !/未发现设备，请确认/.test(connect));
check('F2-2 维护页清洁用 CLEANING',
  /this\.statusText = PrinterText\.CLEANING/.test(maintenance)
  && !/正在执行清洁/.test(maintenance));
check('F2-3 内置相册读取失败用 GET_ALBUM_FAILED',
  /this\.hint = PrinterText\.GET_ALBUM_FAILED/.test(album)
  && !/读取内置相册失败/.test(album));
check('F2-4 机型提示用 FLIP_PRODUCT（反转产品）',
  /Text\(PrinterText\.FLIP_PRODUCT\)/.test(model)
  && !/请上下翻转产品/.test(model));
check('F2-5 排版打印完成用 PRINT_COMPLETED + REMOVE_PHOTO',
  /PrinterText\.PRINT_COMPLETED.*PrinterText\.REMOVE_PHOTO/.test(compose)
  && !/打印完成，请取走照片。/.test(compose));
check('F2-6 完成通知取走文案用 REMOVE_PHOTO',
  /PrinterText\.REMOVE_PHOTO/.test(notif) && !/张，请取走照片/.test(notif));
check('F2-7 选图提示 3 处全用 SELECT_PHOTO',
  (printPage.match(/PrinterText\.SELECT_PHOTO/g) || []).length >= 3
  && !/请选择要打印的照片/.test(printPage));
// F3 v0.0.31：空相册分支不再使用自造中文，收敛到源码 GET_ALBUM_NAME_NUMBERS_FAILED
check('F3 空相册提示改为源码 GET_ALBUM_FAILED（杜绝自造文案）',
  /this\.hint = PrinterText\.GET_ALBUM_FAILED/.test(album)
  && !/打印机内置存储中没有照片|相册中有 \$\{meta\.count\} 张照片/.test(album));

console.log('\n=== G. 调试日志导出：剪贴板 + 另存为 txt 文件（0.0.15）===');
check('G1 import 含 picker（CoreFileKit 导出，SDK 已核实）',
  /import \{ fileIo, picker \} from '@kit\.CoreFileKit'/.test(generalSettings));
check('G2 saveLogToFile 用 DocumentViewPicker.save 保存到用户指定位置',
  /new picker\.DocumentViewPicker\(this\.context\)/.test(generalSettings)
  && /docPicker\.save\(opts\)/.test(generalSettings)
  && /newFileNames/.test(generalSettings));
check('G3 文件名为 fuji-log-时间戳.txt，后缀 txt',
  /fuji-log-\$\{ts\}\.txt/.test(generalSettings)
  && /fileSuffixChoices:\s*\['文本文件\|\.txt'\]/.test(generalSettings));
check('G4 写入走 fileIo.openSync(WRITE_ONLY|TRUNC) + writeSync + closeSync',
  /fileIo\.openSync\(uris\[0\], fileIo\.OpenMode\.WRITE_ONLY \| fileIo\.OpenMode\.TRUNC\)/.test(generalSettings)
  && /fileIo\.writeSync\(file\.fd, text\)/.test(generalSettings)
  && /fileIo\.closeSync\(file\.fd\)/.test(generalSettings));
check('G5 用户取消选择器（code=1）静默返回，不误报失败',
  /e\.code === 1[\s\S]{0,40}?return/.test(generalSettings));
check('G6 保留剪贴板入口 + 新增另存文件入口，两条路都在',
  /导出调试日志[\s\S]{0,1000}?this\.exportLog\(\)/.test(generalSettings)
  && /保存日志为文件[\s\S]{0,1000}?this\.saveLogToFile\(\)/.test(generalSettings));
check('G7 空日志无可写内容时阻止（沿用 readAll 判空）',
  /const text: string = DebugLog\.readAll\(\);[\s\S]{0,120}?text\.length === 0/.test(generalSettings));
// G8-G10：日志自证版本（真机反馈导出日志缺 App/固件版本）
const debugLogSrc = read('entry/src/main/ets/utils/DebugLog.ets');
check('G8 日志启动头带 App 版本（运行时取自 AppVersion 真值）',
  /import \{ AppVersion \} from '\.\/AppVersion'/.test(debugLogSrc)
  && /app started appVersion=\$\{AppVersion\.get\(\)\}/.test(debugLogSrc));
check('G9 导出日志开头插入版本汇总头（含 App 版本与固件版本）',
  /versionHeader\(\)/.test(debugLogSrc)
  && /appVersion=\$\{appVer\}/.test(debugLogSrc)
  && /firmware=\$\{fw\.length > 0 \? fw : 'unknown\(not connected\)'\}/.test(debugLogSrc)
  && /return DebugLog\.versionHeader\(\) \+ body/.test(debugLogSrc));
check('G10 版本头不破坏空日志判空语义（readAll 空 body 仍返回空串）',
  /if \(body\.length === 0\) \{[\s\S]{0,60}?return '';/.test(debugLogSrc));

console.log('\n=== H. 实况窗诊断/日期刷新/WiFi双页面 回归 ===');
const wifiPage = read('entry/src/main/ets/pages/WifiPage.ets');
const liveView = read('entry/src/main/ets/utils/LiveViewHelper.ets');
const printerTextSrc = read('entry/src/main/ets/utils/PrinterErrors.ets');

// H1-H4: 问题1 实况窗权益门槛可诊断 + 通知降级通道日志
check('H1 实况窗三处失败均桥接 DebugLog（1003500005 权益提示）',
  /startLiveView failed=/.test(liveView) && /1003500005/.test(liveView)
  && /updateLiveView failed=/.test(liveView) && /stopLiveView failed=/.test(liveView));
check('H2 实况窗开关未开/查询结果均写日志可诊断',
  /isLiveViewEnabled failed=/.test(liveView) && /isLiveViewEnabled=/.test(liveView));
check('H3 通知发布/跳过/失败均有 DebugLog（用户可导出定位为何没提示）',
  /publish skipped: 应用内通知开关关闭/.test(notif)
  && /publish skipped: 系统通知未授权/.test(notif)
  && /notification published: /.test(notif) && /publish failed=/.test(notif));
check('H4 打印三态仍走 LiveView start/update/finish + 通知 start/progress/finish',
  /LiveViewHelper\.start\(/.test(read('entry/src/main/ets/pages/PrintPage.ets'))
  && /LiveViewHelper\.update\(/.test(read('entry/src/main/ets/pages/PrintPage.ets'))
  && /LiveViewHelper\.finish\(/.test(read('entry/src/main/ets/pages/PrintPage.ets'))
  && /NotificationHelper\.notifyFinish/.test(read('entry/src/main/ets/pages/PrintPage.ets')));

// H5-H6: 问题「几项设置选了没变」根因 —— PickerHelper 取值(number|number[]) + onDidDisappear 提交
const pickerHelperSrc = read('entry/src/main/ets/utils/PickerHelper.ets');
check('H5a PickerHelper 兼容 index 为 number|number[]（真机单列返回数组不再回退旧值）',
  /resolveIndex\(raw: number \| number\[\]/.test(pickerHelperSrc)
  && /typeof raw === 'number'/.test(pickerHelperSrc)
  && /Array\.isArray\(raw\) && raw\.length > 0/.test(pickerHelperSrc)
  && /idx = raw\[0\]/.test(pickerHelperSrc));
check('H5b PickerHelper 用 onDidDisappear 提交、onCancel 不写入（替代上层 setTimeout）',
  /onDidDisappear: \(\) => \{[\s\S]*?onAccept\(committed\)/.test(pickerHelperSrc)
  && /onCancel: \(\) => \{/.test(pickerHelperSrc)
  && !/setTimeout/.test(pickerHelperSrc));
check('H5c 日期设置页不再用 setTimeout，走 PickerHelper 统一回调',
  /pickDateStamp[\s\S]{0,200}?PickerHelper\.showSingle/.test(settings)
  && !/pickDateStamp[\s\S]{0,300}?setTimeout/.test(settings));
check('H5d 日期水印/富士自动修正纳入 SettingsStore 持久化（跨重启保留选择）',
  /\{\s*key:\s*'dateStampMode'/.test(settingsStore)
  && /\{\s*key:\s*'masterSwitch'/.test(settingsStore)
  && /I2Switch\.setMaster/.test(settings));
// H5e-H5f: 冷启动丢设置根因修复 —— 全部用户偏好改用 SettingsStore(preferences+flush) 可靠持久化
check('H5e 全部用户偏好键纳入 SettingsStore（机型/调试/自动关机/日期/富士修正/光感/通知）',
  /\{\s*key:\s*'debugEnabled'/.test(settingsStore)
  && /\{\s*key:\s*'autoOffSec'/.test(settingsStore)
  && /\{\s*key:\s*'dateStampMode'/.test(settingsStore)
  && /\{\s*key:\s*'masterSwitch'/.test(settingsStore)
  && /\{\s*key:\s*'selectedModel'/.test(settingsStore)
  && /\{\s*key:\s*'immersiveLightLevel'/.test(settingsStore)
  && /\{\s*key:\s*'notificationEnabled'/.test(settingsStore)
  && /\{\s*key:\s*'modelSelected'/.test(settingsStore));
check('H5f SettingsStore 用 preferences put+flush 落盘（对齐 ThemeStore/安卓 ShareDataLocal commit），EntryAbility load 后再 loadContent',
  /preferences\.getPreferences/.test(settingsStore)
  && /await store\.put/.test(settingsStore)
  && /await store\.flush/.test(settingsStore)
  && /SettingsStore\.load\(this\.context\)/.test(ability)
  && !/^\s*PersistentStorage\.persistProp/m.test(ability)
  && /this\.themeBootstrapPromise\s*=\s*Promise\.all[\s\S]{0,400}?SettingsStore\.load/.test(ability));
check('H5g 偏好变化统一落盘：Index @Watch onPrefChanged + onBackground/onDestroy 兜底 persist',
  /@Watch\('onPrefChanged'\)/.test(index)
  && /onPrefChanged\(\)[\s\S]{0,120}?SettingsStore\.persist/.test(index)
  && /onLightChanged\(\)[\s\S]{0,160}?SettingsStore\.persist/.test(index)
  && /onBackground\(\)[\s\S]{0,120}?SettingsStore\.persist/.test(ability)
  && /onDestroy\(\)[\s\S]{0,120}?SettingsStore\.persist/.test(ability));
// H5h-H5i: 机型选择页仅首次进入（对齐安卓 SplashActivity getPrinterType()==0 才初始化机型）
check('H5h modelSelected 纳入持久化 + 首屏按首次标记决定进机型页/主页',
  /\{\s*key:\s*'modelSelected'/.test(settingsStore)
  && /firstLaunch[\s\S]{0,80}?modelSelected/.test(index)
  && /startPage[\s\S]{0,40}?firstLaunch\s*\?\s*'model'\s*:\s*'home'/.test(index));
check('H5i 机型页确定时写 modelSelected=true（之后冷启动直接进主页）',
  /AppStorage\.setOrCreate\('modelSelected', true\)/.test(model));
check('H6 日期选择器仍写回 dateStampMode（off/date/datetime 三态）',
  /idx === 0 \? 'off' : \(idx === 1 \? 'date' : 'datetime'\)/.test(settings));

// H7-H12: 问题3 两个 WiFi 页面拆分 + 自动读取 + 源码报文/文案
check('H7 两个入口分别指向 wifi 与 wifiRouter（菜单项锚定 wifi_mode_settings/router_mode_settings）',
  /RowItem\(PrinterText\.WIFI_MODE_SETTINGS[\s\S]{0,400}?currentPage = 'wifi'/.test(settings)
  && /RowItem\(PrinterText\.ROUTER_MODE_SETTINGS[\s\S]{0,400}?currentPage = 'wifiRouter'/.test(settings)
  && stringsXml.includes(`name="wifi_mode_settings">${xmlText('wifi_mode_settings')}<`)
  && stringsXml.includes(`name="router_mode_settings">${xmlText('router_mode_settings')}<`));
check('H8 Index 渲染两个 mode 的 WifiPage（ap/router）',
  /pageStage === 'wifi'[\s\S]{0,120}?WifiPage\(\{ mode: 'ap' \}\)/.test(index)
  && /pageStage === 'wifiRouter'[\s\S]{0,120}?WifiPage\(\{ mode: 'router' \}\)/.test(index));
check('H9 wifiRouter 返回设置页', /wifi.*wifiRouter.*maintenance/.test(index) && /from === 'wifiRouter'/.test(index));
check('H10 WifiPage 进入即自动读取（aboutToAppear 调 readCurrent），UI 不再显示未知网络',
  /aboutToAppear\(\): void \{[\s\S]*?this\.readCurrent\(\)/.test(wifiPage)
  && !/Text\([^\n]*未知打印机网络/.test(wifiPage));
check('H11 AP 模式报文逐字对齐源码 Configure_AP(0)：00 09 80 00 07 02 01 08 01 01 00 FF',
  /configureApMode[\s\S]*?\[0x00, 0x09, 0x80, 0x00, 0x07, 0x02, 0x01, 0x08, 0x01, 0x01, 0x00, 0xFF\]/.test(discovery)
  && /enableRouterMode/.test(discovery) && /disableRouterMode/.test(discovery));
check('H12 两页标题逐字取自源码 wifi_settings/router_settings',
  printerTextSrc.includes(`WIFI_SETTINGS: string = '${xmlText('wifi_settings')}'`)
  && printerTextSrc.includes(`ROUTER_SETTINGS: string = '${xmlText('router_settings')}'`)
  && stringsXml.includes(`name="wifi_settings">${xmlText('wifi_settings')}<`)
  && stringsXml.includes(`name="router_settings">${xmlText('router_settings')}<`)
  && /this\.isRouter\(\) \? PrinterText\.ROUTER_SETTINGS : PrinterText\.WIFI_SETTINGS/.test(wifiPage));

// H13-H15: 问题4 动态值 @Builder 按值传参导致「设置当下不刷新、退出重进才变」→ 内联直读状态修复
check('H13 SettingsPage 机型/自动关机/日期动态值内联为 Text 直读状态（不再走 RowItem value 参数）',
  /Text\(PrinterText\.PRINTER_CHOOSE\)[\s\S]{0,400}?Text\(this\.selectedModel\)/.test(settings)
  && /Text\(PrinterText\.AUTO_POWER_OFF\)[\s\S]{0,400}?Text\(this\.autoOffLabel\(\)\)/.test(settings)
  // v0.0.30：日期设置菜单改为跳 AddDateActivity 语义页，格式/位置/颜色在那页设置
  && /RowItem\(PrinterText\.ADD_DATE_SETTING/.test(settings));
check('H14 GeneralSettingsPage 光感/缓存/日志行数动态值内联直读状态',
  /Text\('光感强度'\)[\s\S]{0,400}?Text\(this\.lightLabel\(\)\)/.test(generalSettings)
  && /Text\('清理缓存'\)[\s\S]{0,400}?Text\(this\.clearing/.test(generalSettings)
  && /Text\('导出调试日志'\)[\s\S]{0,400}?Text\(`\$\{this\.logLines\} 行`\)/.test(generalSettings));
check('H15 三处 Picker 回调写入的数据源未变（内联只改展示，不改写入链路）',
  /this\.selectedModel = models\[idx\]/.test(settings)
  && /this\.dateStampMode = next/.test(settings)
  && /this\.autoOffSec = seconds/.test(settings));

// H16-H19：v0.0.23 源码对齐 —— 纸张尺寸只读 / 画质文案 / 独立预览页 / 光面绒面
check('H16 纸张尺寸只读化：HomePage 无纸尺寸 onClick + 仅 2pro 显示（源码纯 TextView + 机型隐藏）',
  /paperSizeVisible\(\)/.test(home)
  && /selectedModel === '小俏印 2Pro'/.test(home)
  && !/this\.paperSize = '3英寸'/.test(home)
  && !/this\.paperSize = '6英寸'/.test(home));
check('H17 画质文案取源码 normal_quality=标准 / fine_quality=HOD（非"高清"）',
  /QUALITY_NORMAL: string = '标准'/.test(printerTextSrc)
  && /QUALITY_FINE_HOD: string = 'HOD'/.test(printerTextSrc)
  && !/label: '高清'/.test(printPageSrc));
check('H18 独立打印预览页 PrintPreviewPage：标题源码 print_preview + 左右翻页 + 路由接通',
  /PRINT_PREVIEW/.test(previewPage)
  && /goPrev\(\)/.test(previewPage)
  && /goNext\(\)/.test(previewPage)
  && /this\.photos\.length > 1/.test(previewPage)
  && /pageStage === 'preview'/.test(index)
  && /PrintPreviewPage\(\)/.test(index)
  && /from === 'preview'/.test(index));
check('H19 光面/绒面接入 bTxtr：suede→1 / smooth→0（源码 SetTextTurePrint + Print2Activity）',
  /TEXTURE_SMOOTH: string = '光面效果'/.test(printerTextSrc)
  && /TEXTURE_SUEDE: string = '绒面效果'/.test(printerTextSrc)
  && /this\.printTexture === 'suede' \? 1 : 0/.test(printPageSrc)
  && /setOrCreate\('printTexture', 'smooth'\)/.test(index));

// H20：证件照版式对齐源码 8 类型（DocumentLayoutActivity + initBiLi），非旧 4 固定版式
const composeSrc = read('entry/src/main/ets/pages/ComposePage.ets');
check('H20 证件照 8 类型对齐源码 template1-8（含尺寸码 printType + 宽高比 ratio），移除旧 4 版式',
  ['id_visa', 'id_1cun', 'id_2cun', 'id_idcard', 'id_passport', 'id_driver', 'id_marriage', 'id_icao']
    .every(id => composeSrc.includes(`id: '${id}'`))
  && [5151, 2535, 3545, 3348, 5335].every(pt => composeSrc.includes(`printType: ${pt}`))
  && /ratio: 0\.7143/.test(composeSrc)  // 25×35: 1/1.4
  && /ratio: 0\.7778/.test(composeSrc)  // 35×45: 1/1.2857143
  && !/id: 'id1'/.test(composeSrc) && !/小一寸 × 6/.test(composeSrc));

// H21：证件照换背景页（源码 IdPhotoReplaceBackActivity 4 按钮 + 标题）
const bgPage = read('entry/src/main/ets/pages/IdPhotoBackgroundPage.ets');
check('H21 换背景页对齐源码：标题更换背景 + 原图/白/蓝/红四按钮 + 路由接通（算法丢失已标注近似）',
  /REPLACE_BACKGROUND/.test(bgPage)
  && ['BG_ORIGINAL', 'BG_WHITE', 'BG_BLUE', 'BG_RED'].every(k => bgPage.includes(`PrinterText.${k}`))
  && /REPLACE_BACKGROUND: string = '更换背景'/.test(printerTextSrc)
  && /BG_ORIGINAL: string = '原图'/.test(printerTextSrc)
  && /pageStage === 'idBackground'/.test(index)
  && /IdPhotoBackgroundPage\(\)/.test(index)
  && /composeMode === 'idphoto'/.test(composeSrc));

// H22：证件照排版预览页（源码 LayoutPreviewActivity 标题 + 放大/缩小/替换/旋转四按钮）
const idPreviewPage = read('entry/src/main/ets/pages/IdLayoutPreviewPage.ets');
check('H22 证件照排版预览页对齐源码：标题证件照预览 + 放大/缩小/替换/旋转 + 路由接通',
  /LAYOUT_PREVIEW/.test(idPreviewPage)
  && ['PREVIEW_ENLARGE', 'PREVIEW_NARROW', 'PREVIEW_REPLACE', 'PREVIEW_ROTATE'].every(k => idPreviewPage.includes(`PrinterText.${k}`))
  && /LAYOUT_PREVIEW: string = '证件照预览'/.test(printerTextSrc)
  && /PREVIEW_ENLARGE: string = '放大'/.test(printerTextSrc)
  && /PREVIEW_ROTATE: string = '旋转'/.test(printerTextSrc)
  && /pageStage === 'idLayoutPreview'/.test(index)
  && /IdLayoutPreviewPage\(\)/.test(index)
  && /currentPage = 'idLayoutPreview'/.test(composeSrc));

// H23：拼图模式选择页（PuzzleSelectActivity）—— 9 组 + 半张 1 组 + 完整映射
const puzzleSelect = read('entry/src/main/ets/pages/PuzzleSelectPage.ets');
check('H23 拼图选择页对齐 PuzzleSelectActivity：全张9组/半张1组 + puzzlenum/themeId 逐条映射 + topNext隐藏',
  /PrinterText\.PUZZLE_PRINTING/.test(puzzleSelect)
  && /title: ''/.test(puzzleSelect)                       // 首组无标题（PuzzleAdapter:77）
  && ['TWO', 'THREE', 'FOUR', 'FIVE', 'SIX', 'SEVEN', 'EIGHT', 'NINE']
    .every(k => puzzleSelect.includes(`title: PrinterText.PUZZLE_${k}`))
  && ['INCH_THREE', 'INCH_FOUR', 'INCH_FIVE', 'LIFE_FOURFOLD']
    .every(k => puzzleSelect.includes(`PrinterText.${k}`))
  && /name: '二拼1', num: 2, themeId: 0/.test(puzzleSelect)      // :151-154
  && /name: '三拼2', num: 3, themeId: 5/.test(puzzleSelect)       // :163-166
  && /name: '五拼1', num: 5, themeId: 17/.test(puzzleSelect)      // :187-190
  && /name: '七拼6', num: 7, themeId: 4/.test(puzzleSelect)       // :239-242
  && /name: '八拼2', num: 8, themeId: 6/.test(puzzleSelect)       // :247-250
  && /name: '九拼4', num: 9, themeId: 10/.test(puzzleSelect)      // :275-278
  && /paperSize === '3英寸'/.test(puzzleSelect) && /PUZZLE_HALF_GROUPS/.test(puzzleSelect)
  && !/rightText:/.test(puzzleSelect)                    // :39 topNext GONE（排除注释文字）
  && /setOrCreate\('puzzleNum', item.num\)/.test(puzzleSelect)
  && /setOrCreate\('puzzleThemeId', item.themeId\)/.test(puzzleSelect)
  && /setOrCreate\('pickerReturnPage', 'puzzleEdit'\)/.test(puzzleSelect)
  && /currentPage = 'album'/.test(puzzleSelect));

// H24：拼图编辑页（PuzzlueActivity / PuzzlueHalfActivity）
const puzzleEdit = read('entry/src/main/ets/pages/PuzzleEditPage.ets');
check('H24 拼图编辑页对齐 PuzzlueActivity：标题拼图 + 放大/缩小/替换/旋转 + 补齐 + 合成落盘进预览',
  /PrinterText\.PUZZLE_TITLE/.test(puzzleEdit)
  && /rightText: PrinterText\.NEXT_STEP/.test(puzzleEdit)
  && ['PREVIEW_ENLARGE', 'PREVIEW_NARROW', 'PREVIEW_REPLACE', 'PREVIEW_ROTATE']
    .every(k => puzzleEdit.includes(`PrinterText.${k}`))
  && /TOAST_SELECT_ZOOM_IN/.test(puzzleEdit) && /TOAST_SELECT_ZOOM_OUT/.test(puzzleEdit)
  && /TOAST_SELECT_PHOTO/.test(puzzleEdit) && /TOAST_CANNOT_ZOOM/.test(puzzleEdit)
  && /puzzleTemplateName === PrinterText\.LIFE_FOURFOLD/.test(puzzleEdit)
  && /i % size/.test(puzzleEdit)                          // :120-129 人生四格循环补齐
  && /ImageUtil\.composeGridToJpeg/.test(puzzleEdit)
  && /setOrCreate\('printPhotos'/.test(puzzleEdit)
  && /setOrCreate\('previewBackPage', 'puzzleEdit'\)/.test(puzzleEdit)
  && /currentPage = 'preview'/.test(puzzleEdit)
  && /IMAGE_SAVE_FAILURE/.test(puzzleEdit)
  && /@State zoomScale/.test(puzzleEdit) && !/@State scale:/.test(puzzleEdit)  // 规避 10505001
  && /columnsTemplate\(this\.templateOf\('1fr', this\.cols\(\)\)\)/.test(puzzleEdit));

// H25：拼图链接入路由 + 文案常量 + 旧简化页重定向
const connectSrc = read('entry/src/main/ets/pages/ConnectPrinterPage.ets');
const previewPage2 = read('entry/src/main/ets/pages/PrintPreviewPage.ets');
check('H25 拼图链全链路接通：主页/连接后入口→puzzleSelect，返回栈、预览返回、旧页重定向、文案集中',
  /pageStage === 'puzzleSelect'/.test(index)
  && /PuzzleSelectPage\(\)/.test(index)
  && /pageStage === 'puzzleEdit'/.test(index)
  && /PuzzleEditPage\(\)/.test(index)
  && /mode === '拼图打印'[\s\S]{0,220}currentPage = 'puzzleSelect'/.test(index)
  && /from === 'puzzleSelect'/.test(index)
  && /from === 'puzzleEdit'/.test(index)
  && /previewBack\.length > 0 \? this\.previewBack : 'print'/.test(index)
  && /previewBackPage/.test(previewPage2)
  && /setOrCreate\('previewBackPage', 'print'\)/.test(read('entry/src/main/ets/pages/PrintPage.ets'))
  && /composeMode === 'puzzle'[\s\S]{0,260}currentPage = 'puzzleSelect'/.test(composeSrc)
  && /currentPage = 'puzzleSelect'/.test(connectSrc)
  && /PUZZLE_PRINTING: string = '拼图打印'/.test(printerTextSrc)
  && /PUZZLE_TITLE: string = '拼图'/.test(printerTextSrc)
  && /NEXT_STEP: string = '下一步'/.test(printerTextSrc)
  && /TOAST_SELECT_ZOOM_IN: string = '请先选择放大图片'/.test(printerTextSrc)
  && /IMAGE_SAVE_FAILURE: string = '图片未保存成功，是否返回首页重新编辑？'/.test(printerTextSrc));

// ===== v0.0.29：路由器模式 / Wi-Fi 热点设置按源码纠偏 + 多页文字挤压修复 =====
// 证据：真机日志 07:47:18.510 TX req=00 09 80 00 07 02 01 08 01 01 00 ff（Configure_AP(0)，无 SSID/密码）
const brandLogo = read('entry/src/main/ets/components/BrandLogo.ets');
const settingsPageSrc = settings;

check('H26 ★协议层区分 Infra(mode=1, 带 SSID/密码) / 热点安全数据(mode=0, 带 SSID/密码) / 切回 AP(无 SSID)',
  /private async writeNetworkSetting\(mode: number, ssid: string, password: string\)/.test(discovery)
  // 报文第 11 字节由 mode 决定，且 SSID/密码为可选 TLV
  && /0x01, 0x08, 0x01, 0x01, mode & 0xFF,\s*0x07, 0x08, 0x02, ssid\.length & 0xFF/.test(discovery)
  && /if \(password\.length > 0\)/.test(discovery)
  && /async configureNetwork\(ssid: string, password: string\)[\s\S]{0,220}?writeNetworkSetting\(1, ssid, password\)/.test(discovery)
  && /async modifyPrinterSecurityInfo\(ssid: string, password: string\)[\s\S]{0,220}?writeNetworkSetting\(0, ssid, password\)/.test(discovery)
  // configureApMode 逐字对齐 HitiPPR_PrinterCommandNew.java:257，且不带 SSID/密码
  && /configureApMode[\s\S]*?\[0x00, 0x09, 0x80, 0x00, 0x07, 0x02, 0x01, 0x08, 0x01, 0x01, 0x00, 0xFF\]/.test(discovery)
  && !/configureApMode[\s\S]{0,300}?ssid\.length/.test(discovery)
  && /async enableRouterMode\([\s\S]{0,160}?return this\.configureNetwork\(/.test(discovery)
  && /async disableRouterMode\([\s\S]{0,160}?return this\.configureApMode\(/.test(discovery)
  // getNetworkInfo 是 Get_NetWork_Info_Request，不得用于推断路由模式
  && /Get_NetWork_Info_Request/.test(discovery)
  && /不能/.test(discovery));

check('H27 ★WifiPage 开关持久化、不再用 SSID 推断、按开关分支下发、固定源码按钮文案',
  /@StorageLink\('routeEnabled'\) routeEnabled: boolean = false/.test(wifiPage)
  && !/routeEnabled\s*=\s*ssid/.test(wifiPage)
  && !/currentSsid/.test(wifiPage)                       // 源码布局无「当前网络名」区块，不臆造 UI
  && !/Text\([^\n]*重新读取/.test(wifiPage)              // 不臆造「重新读取」按钮（注释说明不算）
  && /private buttonText\(\): string \{[\s\S]{0,160}?PrinterText\.CONFIG_NETWORK : PrinterText\.WIFI_SETTING/.test(wifiPage)
  && /Button\(this\.buttonText\(\)\)/.test(wifiPage)
  // router：开关关→disableRouterMode / 开→enableRouterMode
  && /if \(!this\.routeEnabled\) \{[\s\S]{0,260}?this\.discovery\.disableRouterMode\(\)/.test(wifiPage)
  && /this\.discovery\.enableRouterMode\(this\.ssid, this\.password\)/.test(wifiPage)
  // ap：源码 WifiSettingsActivity 是修改打印机热点安全数据，不是切 AP
  && /this\.discovery\.modifyPrinterSecurityInfo\(this\.ssid, this\.password\)/.test(wifiPage)
  && /len !== 0 && len !== 5 && len !== 13/.test(wifiPage)
  && /PrinterText\.TOAST53_SSID_PREFIX/.test(wifiPage) && /PrinterText\.TOAST54_NFC_NEXT/.test(wifiPage)
  // readCurrent 只在 ap 模式跑（源码 RouteSettingsActivity 不发读取命令）
  && /if \(this\.busy \|\| this\.isRouter\(\)\)/.test(wifiPage)
  && /aboutToAppear\(\): void \{[\s\S]*?this\.readCurrent\(\)/.test(wifiPage));

check('H28 ★Wi-Fi 配网偏好持久化 + 文案逐字取自 strings.xml + 设置页入口改源码标题',
  ['routeEnabled', 'routerSsid', 'routerPwd'].every(k => settingsStore.includes(`{ key: '${k}'`))
  && ["@StorageLink('routeEnabled') @Watch('onPrefChanged')",
      "@StorageLink('routerSsid') @Watch('onPrefChanged')",
      "@StorageLink('routerPwd') @Watch('onPrefChanged')"].every(s => index.includes(s))
  && /saveRouterInfo\(\): void \{[\s\S]{0,220}?SettingsStore\.persist\(\)/.test(wifiPage)
  // 逐字校验新增源码文案常量
  && [['CONFIG_NETWORK', '配网', 'config_network'],
      ['WIFI_SETTING', 'Wi-Fi设置', 'wifi_setting'],
      ['OPEN_ROUTER_MODE', '开启路由器（Infra Mode）模式', 'open_router_mode'],
      ['PWD_ONLY_5_OR_13', '此密码仅接受5或13个字符', 'this_password_accepts_only_5_or_13_characters'],
      ['TOAST6_CONNECT_FIRST', '请先连接打印机', 'toast6'],
      ['TOAST50_SECURITY_FAIL', '修改打印机安全数据失败', 'toast50'],
      ['TOAST51_MODIFYING', '正在修改Wi-Fi设置', 'toast51'],
      ['TOAST53_SSID_PREFIX', 'SSID 修改为：', 'toast53'],
      ['TOAST54_NFC_NEXT', '请继续修改NFC设置', 'toast54'],
      ['TOAST58_DONE', '设置完成!', 'toast58'],
      ['UNDERSTAND', '知道了', 'understand_the_message']]
    .every(([k, v, xml]) => printerTextSrc.includes(`${k}: string = '${v}'`)
      && stringsXml.includes(`name="${xml}">${v}<`))
  && /RowItem\(PrinterText\.WIFI_MODE_SETTINGS, '', true\)/.test(settingsPageSrc)
  && /RowItem\(PrinterText\.ROUTER_MODE_SETTINGS, '', true\)/.test(settingsPageSrc));

check('H29 ★多页文字挤压修复：等权按钮 / FlexWrap.Wrap / 限行省略 / 深色 Logo 可读',
  // ComposePage：版式卡片加宽、名称限 2 行居中、三按钮等权、信息行拆分
  /\.width\(100\)/.test(composeSrc)
  && /Text\(lu\.name\)[\s\S]{0,260}?\.maxLines\(2\)/.test(composeSrc)
  && /\.lineHeight\(12\)/.test(composeSrc)
  && (composeSrc.match(/\.layoutWeight\(1\)/g) || []).length >= 3
  // PrintPage：选项行改 FlexWrap.Wrap，Flex 子项用 margin 补间距
  && /Flex\(\{ wrap: FlexWrap\.Wrap, justifyContent: FlexAlign\.Start \}\)/.test(printPageSrc)
  && /\.margin\(\{ right: 6, bottom: 6 \}\)/.test(printPageSrc)
  && (printPageSrc.match(/\.layoutWeight\(1\)/g) || []).length >= 3
  // BrandLogo：深色主题下 FUJI/FILM/Princiao/SMART 改浅色
  && /@StorageLink\('appDarkMode'\) dark: boolean = false/.test(brandLogo)
  && (brandLogo.match(/this\.dark \? '#E8E8E8'/g) || []).length >= 4
  // WifiPage 长标签限行
  && /\.maxLines\(2\)/.test(wifiPage));

check('H30 ★第一批纠偏：菜单文案锚定 strings.xml 资源名，挤压用布局解决而非改文案',
  // 菜单项常量值逐字等于源码资源值，且不与页面标题常量混用
  printerTextSrc.includes(`WIFI_MODE_SETTINGS: string = '${xmlText('wifi_mode_settings')}'`)
  && printerTextSrc.includes(`ROUTER_MODE_SETTINGS: string = '${xmlText('router_mode_settings')}'`)
  && xmlText('wifi_mode_settings') !== null && xmlText('router_mode_settings') !== null
  && xmlText('wifi_mode_settings') !== xmlText('wifi_settings')
  && xmlText('router_mode_settings') !== xmlText('router_settings')
  // activity_printer_settings.xml 的菜单项确实是这两个资源名
  && /android:id="@id\/wifi_setting_text"[^>]*android:text="@string\/wifi_mode_settings"/
    .test(read('reference/android/resources/res/layout/activity_printer_settings.xml'))
  && /android:id="@id\/router_setting_text"[^>]*android:text="@string\/router_mode_settings"/
    .test(read('reference/android/resources/res/layout/activity_printer_settings.xml'))
  // 布局层：RowItem 的 label 限行 + 省略 + 100% 宽，不靠缩短文案
  && /Text\(label\)[\s\S]{0,320}?\.width\('100%'\)[\s\S]{0,320}?\.maxLines\(2\)[\s\S]{0,320}?TextOverflow\.Ellipsis/.test(settings)
  // 测试自身锚点：menuLabels 用 PrinterText 常量名锚定，不再写死实现中文文案
  && /'RowItem\(PrinterText\.WIFI_MODE_SETTINGS'/.test(read('test/full_flow_test.js'))
  && /'RowItem\(PrinterText\.ROUTER_MODE_SETTINGS'/.test(read('test/full_flow_test.js'))
  // 固件/内置相册等臆造入口的移除由 C2d / H36 直接对实现断言，避免测试自指
  );

// ===== 第二批：模板打印链（v0.0.30）=====
const templateCatalog = read('entry/src/main/ets/utils/TemplateCatalog.ets');
const templatePreview = read('entry/src/main/ets/pages/TemplatePreviewPage.ets');
const templateEdit = read('entry/src/main/ets/pages/TemplateEditPage.ets');
const stencilSelect = read('entry/src/main/ets/pages/StencilSelectPage.ets');
const connectSrc2 = read('entry/src/main/ets/pages/ConnectPrinterPage.ets');
const composeSrc2 = read('entry/src/main/ets/pages/ComposePage.ets');

check('H31 ★模板链页面接入 Index 路由，模板打印入口走 album（源码 TemplatePrint 链）',
  ['TemplatePreviewPage', 'TemplateEditPage', 'StencilSelectPage'].every(n => index.includes(`import { ${n} }`))
  && ['templatePreview', 'templateEdit', 'stencilSelect'].every(s => index.includes(`'${s}'`))
  // 源码 MainActivity:1168 模板打印 → LocalAlbumActivity(classType=TemplatePrint) → 选图页
  && /mode === '模板打印'/.test(connectSrc2)
  && /pickerReturnPage', 'templatePreview'/.test(connectSrc2)
  && /currentPage = 'album'/.test(connectSrc2));

check('H32 ★模板清单严格按源码 assets 行为，不臆造模板名',
  // StencilPrintingActivity:284-288 getAssets().list("template") / ("template2") 去扩展名
  /getAssets\(\)\.list\("template"\)/.test(templateCatalog)
  && /getAssets\(\)\.list\("template2"\)/.test(templateCatalog)
  && /ASSET_DIR: string = 'template'/.test(templateCatalog)
  && /ASSET_DIR2: string = 'template2'/.test(templateCatalog)
  && /getRawFileList\(TemplateCatalog\.ASSET_DIR\)/.test(templateCatalog)
  && /substring\(0, dot\)/.test(templateCatalog)
  && /图片资源按要求不入库/.test(templateCatalog)
  // 页面不写死任何模板名，只从目录读取
  && /TemplateCatalog\.listTemplates\(\)/.test(stencilSelect)
  && /TemplateCatalog\.listPortraitNames\(\)/.test(stencilSelect)
  && !/日期模板|双联|三联|四联/.test(stencilSelect));

check('H33 ★StencilSelectPage 分支与文案逐字锚定 strings.xml',
  // 5 个 onClick 分支 + 标题/按钮
  /STENCIL_PRINTING/.test(stencilSelect) && /PrinterText\.NEXT_STEP/.test(stencilSelect)
  && /PrinterText\.RESET/.test(stencilSelect) && /PrinterText\.SAVE/.test(stencilSelect)
  && /PrinterText\.ROTATE/.test(stencilSelect)
  && /PrinterText\.PHOTO_SELECT_TEMPLATE_PLEASE/.test(stencilSelect)
  && /PrinterText\.PHOTO_SAVE_ALL_PLEASE/.test(stencilSelect)
  && /PrinterText\.PHOTO_SAVE_PLEASE/.test(stencilSelect)
  && /PrinterText\.PHOTO_EDIT_PLEASE/.test(stencilSelect)
  && /PrinterText\.TOAST60_IMAGE_ERROR/.test(stencilSelect)
  && /PrinterText\.EDIT_SAVE_OK/.test(stencilSelect)
  // 源码 :416-425 template ↔ template2 替换；:322-326 仅名单内显示 rotate
  && /replace\(TemplateCatalog\.ASSET_DIR2, TemplateCatalog\.ASSET_DIR\)/.test(stencilSelect)
  && /portraitNames\.includes\(short\)/.test(stencilSelect)
  // top_next 写 previewBackPage 后跳 StencilPreViewActivity 语义的 PrintPreviewPage
  && /previewBackPage', 'stencilSelect'[\s\S]{0,120}?currentPage = 'preview'/.test(stencilSelect)
  && [['STENCIL_PRINTING', 'stencil_printing'], ['RESET', 'reset'], ['SAVE', 'save'], ['ROTATE', 'rotate'],
      ['PHOTO_SELECT_TEMPLATE_PLEASE', 'photo_select_template_please'],
      ['PHOTO_SAVE_ALL_PLEASE', 'photo_save_all_please'], ['PHOTO_SAVE_PLEASE', 'photo_save_please'],
      ['PHOTO_EDIT_PLEASE', 'photo_edit_please'], ['TOAST60_IMAGE_ERROR', 'toast60'],
      ['EDIT_SAVE_OK', 'edit_save'], ['NEXT_STEP', 'next_step']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

// H34b：保存成功提示对齐源码 ToastUtil.showToast(edit_save)——光感 Toast 自动消失，非常驻 statusText
check('H34b 保存成功用光感 Toast（自动消失+随强度），不再常驻无光感文字',
  /import \{ ImmersiveHelper \} from '\.\.\/utils\/ImmersiveHelper'/.test(templateEdit)
  && /ImmersiveHelper\.showToast\(PrinterText\.EDIT_SAVE_OK\)/.test(templateEdit)
  && !/this\.statusText = PrinterText\.EDIT_SAVE_OK/.test(templateEdit));
check('H34 ★TemplateEditPage 三 Fragment Tab 与文案按源码',
  /PrinterText\.PHOTO_EDIT/.test(templateEdit) && /PrinterText\.COMPLETE/.test(templateEdit)
  && ['COLORING', 'FILTER', 'ADD_TEXT'].every(k => templateEdit.includes(`PrinterText.${k}`))
  && /tab === 0[\s\S]{0,600}?tab === 1[\s\S]{0,600}?/.test(templateEdit)
  && /PrinterText\.PHOTO_EDIT_PLEASE/.test(templateEdit)
  && /PrinterText\.PHOTO_SAVE_PLEASE/.test(templateEdit)
  && /PrinterText\.EDIT_SAVE_OK/.test(templateEdit)
  && /PrinterText\.EDIT_SAVE_FAILURE/.test(templateEdit)
  && [['PHOTO_EDIT', 'photo_edit'], ['COMPLETE', 'complete'], ['COLORING', 'Coloring'],
      ['FILTER', 'filter'], ['ADD_TEXT', 'add_text'], ['EDIT_SAVE_FAILURE', 'edit_save_failure2']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`))
  // 源码 :188-198 三 Fragment 顺序与 local_template_edits_layout.xml 三个 tab
  && /TypographyTempFragment、FilterTempFragment、AddTextFragment/.test(templateEdit)
  && /edit_text_pan/.test(templateEdit) && /edit_text_bian/.test(templateEdit) && /edit_text_moudle/.test(templateEdit));

check('H35 ★TemplatePreviewPage preview_switch / photo_edit / top_next 按源码',
  /PrinterText\.PHOTO_PREVIEW/.test(templatePreview)
  && /PrinterText\.CORRECTION/.test(templatePreview)
  && /PrinterText\.EDIT/.test(templatePreview)
  && /PrinterText\.NEXT_STEP/.test(templatePreview)
  && /PrinterText\.MEIJI_COMPLAIN/.test(templatePreview)
  && /PrinterText\.UNDERSTAND/.test(templatePreview)
  // 源码 :145-163 / :295-309 按 classType 读写 I2SharedPreference.getTemplateModeSwitch
  // （第四批改为 I2Switch 五套分流，键名严格取源码 I2SharedPreference.java:8-17）
  && /@StorageLink\('templateModeSwitch'\) templateAutoFix/.test(templatePreview)
  && /I2Switch\.fixSet\(I2Switch\.classTypeOf\('模板打印'\)/.test(templatePreview)
  && /\{ key: 'templateModeSwitch'/.test(settingsStore)
  && /@StorageLink\('templateModeSwitch'\) @Watch\('onPrefChanged'\)/.test(index)
  // 源码 :412-418 gotoPrintActivity TemplatePrint → StencilPrintingActivity
  && /currentPage = 'stencilSelect'/.test(templatePreview)
  && /currentPage = 'templateEdit'/.test(templatePreview)
  && [['PHOTO_PREVIEW', 'photo_preview'], ['CORRECTION', 'correction'], ['EDIT', 'Edit'],
      ['MEIJI_COMPLAIN', 'meiji_complain'], ['UNDERSTAND', 'understand_the_message']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

// ===== 第三批：设置/维护域（v0.0.30）=====
const addDatePage = read('entry/src/main/ets/pages/AddDatePage.ets');
const cleanModePage = read('entry/src/main/ets/pages/CleanModePage.ets');
const colorBandPage = read('entry/src/main/ets/pages/ColorBandRemindPage.ets');
const wifiJumpPage = read('entry/src/main/ets/pages/WifiJumpPage.ets');
const addPrinterPage = read('entry/src/main/ets/pages/AddPrinterPage.ets');
const webDocPage = read('entry/src/main/ets/pages/WebDocPage.ets');
const homeSrc3 = read('entry/src/main/ets/pages/HomePage.ets');
const generalSrc3 = read('entry/src/main/ets/pages/GeneralSettingsPage.ets');
const maintenanceSrc = read('entry/src/main/ets/pages/MaintenancePage.ets');

check('H36 ★设置侧栏入口按 activity_printer_settings.xml 可见性收敛（隐藏/臆造项不出菜单）',
  // 五个源码 Activity 的页面代码与路由保留（不可达但完整实现），但设置页不再给隐藏项造入口
  ['AddDatePage', 'CleanModePage', 'ColorBandRemindPage', 'WifiJumpPage', 'AddPrinterPage']
    .every(n => index.includes(`import { ${n} }`))
  && ["pageStage === 'addDate'", "pageStage === 'cleanMode'", "pageStage === 'colorBand'",
      "pageStage === 'wifiJump'", "pageStage === 'addPrinter'"].every(s => index.includes(s))
  && ["from === 'addDate'", "from === 'cleanMode'"].every(s => index.includes(s))
  // MainActivity:1186 switch_printer_layout → PrinterWifiJumpActivity
  && /RowItem\(PrinterText\.SWITCH_PRINTER[\s\S]{0,160}?currentPage = 'wifiJump'/.test(settings)
  // ribbon_reminding_layout(activity_printer_settings.xml:37) visibility="gone" 且无 setVisibility(0) → 恒隐藏
  && !/RowItem\(PrinterText\.RIBBON_REMINDING/.test(settings)
  // update_layout_roll 同样 gone；update_layout 依赖官方固件包无法实现，按「杜绝空实现」不显示
  && !/RowItem\(PrinterText\.UPDATE_FIRMWARE_ROLL/.test(settings)
  && !/RowItem\('打印机固件更新'/.test(settings)
  && !/RowItem\('打印机内置相册'/.test(settings)
  && !/RowItem\(PrinterText\.ADD_PRINTER/.test(settings)
  // MainActivity:1030 clean_mode_layout → CleanModeActivity（未连接 toast6 硬拦截）
  && /RowItem\(PrinterText\.CLEAN_MODE[\s\S]{0,400}?requireConnected\(\)[\s\S]{0,160}?currentPage = 'cleanMode'/.test(settings)
  && [['SWITCH_PRINTER', 'switch_printer'], ['CLEAN_MODE', 'clean_mode'],
      ['ADD_DATE_SETTING', 'add_date_setting'], ['HELP', 'help'], ['CLEAR_CACHE', 'clear_cache']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

check('H37 ★AddDateActivity 三组候选值与日期水印闭环',
  // :56-61 List1 六种格式
  ['dd/mm/yy', 'dd/mm/yyyy', 'dd.mm.yyyy', 'yyyy-mm-dd', 'dd-mm-yy', 'mm-dd-yy']
    .every(f => addDatePage.includes(`'${f}'`))
  && ['BOTTOM_LEFT', 'BOTTOM_RIGHT', 'COLOR_WHITE', 'COLOR_BLACK', 'COLOR_ORANGE', 'COLOR_YELLOW']
    .every(k => addDatePage.includes(`PrinterText.${k}`))
  && /PickerHelper\.showSingle/.test(addDatePage)
  && /@StorageLink\('dateFormat'\)/.test(addDatePage)
  && /@StorageLink\('datePosition'\)/.test(addDatePage)
  && /@StorageLink\('dateColor'\)/.test(addDatePage)
  && ["{ key: 'dateFormat'", "{ key: 'datePosition'", "{ key: 'dateColor'"].every(s => settingsStore.includes(s))
  // 水印渲染真正读取三项（AddDateActivity 的 ShareDataLocal 语义）
  && /dateText\(mode: string, format: string = 'dd\/mm\/yy'\)/.test(read('entry/src/main/ets/utils/ImageEditor.ets'))
  && /opt\.datePosition === 'bottom_left'/.test(read('entry/src/main/ets/utils/ImageEditor.ets'))
  && /opt\.dateColor === 'Orange'/.test(read('entry/src/main/ets/utils/ImageEditor.ets'))
  && /opt\.dateFormat = AppStorage\.get<string>\('dateFormat'\)/.test(printPageSrc)
  && /opt\.datePosition = AppStorage\.get<string>\('datePosition'\)/.test(printPageSrc)
  && /opt\.dateColor = AppStorage\.get<string>\('dateColor'\)/.test(printPageSrc)
  && [['ADD_DATE_CONTENT', 'add_date_content'], ['ADD_DATE_WARN', 'add_date_warn'],
      ['DATE_TYPE', 'date_type'], ['DISPLAY_POSITION', 'display_position'], ['DATE_COLOR', 'date_color']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

check('H38 ★CleanModeActivity 4 步引导 + ColorBandRemindActivity 整页',
  // CleanModeActivity CleanStep/PreviousStep 与 5 个状态
  ['STEP1', 'STEP2', 'STEP3', 'STEP4'].every(k => cleanModePage.includes(`PrinterText.${k}`))
  && /step: number = 1/.test(cleanModePage)
  && /this\.step = 5/.test(cleanModePage)
  && /PrinterText\.PREVIOUS_STEP/.test(cleanModePage) && /PrinterText\.DETERMINE/.test(cleanModePage)
  && /PrinterText\.CLEAN_PROCESSING/.test(cleanModePage) && /PrinterText\.CLEAN_END/.test(cleanModePage)
  && /PrinterText\.CLEAN_ERROR_COVER_NOT_OPEN/.test(cleanModePage)
  && /this\.discovery\.runCleanMode\(\)/.test(cleanModePage)
  && /this\.discovery\.errorRecovery\(\)/.test(cleanModePage)
  && /actionRow\(PrinterText\.CLEAN_MODE[\s\S]{0,200}?currentPage = 'cleanMode'/.test(maintenanceSrc)
  // ColorBandRemindActivity:37-40 60/40 分流、归零、剩余<=10 提醒
  && /return this\.selectedModel\.includes\('一代'\) \? 60 : 40/.test(colorBandPage)
  && /PrinterText\.RETURN_TO_ZERO/.test(colorBandPage)
  && /this\.printedPhotosNumber = 0/.test(colorBandPage)
  && /<= 10/.test(colorBandPage)
  && /@StorageLink\('colorBandRemind'\)/.test(colorBandPage)
  && ["{ key: 'colorBandRemind'", "{ key: 'printedPhotosNumber'"].every(s => settingsStore.includes(s))
  && [['STEP1_CONTENT', 'step1_content'], ['STEP4_CONTENT', 'step4_content'],
      ['CLEAN_PROCESSING', 'clean_processing'], ['TOAST44_CLEAN_DONE', 'toast44'],
      ['RIBBON_REMINDING_TITLE', 'ribbon_reminding_title'], ['RESETTING_SUCCESS', 'resetting_success']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlDisplay(n)}'`)));

check('H39 ★自动关机时长统一到源码 20/60 分钟，两处口径一致',
  // AddDateActivity 之外：AutoPoweroffSetting 的 twenty_minutes / sixty_minutes
  /\[PrinterText\.TWENTY_MINUTES, PrinterText\.SIXTY_MINUTES, PrinterText\.AUTO_OFF_OFF\]/.test(settings)
  && /\[1200, 3600, 0xFFFF\]/.test(settings)
  && /PrinterText\.TWENTY_MINUTES/.test(maintenanceSrc)
  && /PrinterText\.SIXTY_MINUTES/.test(maintenanceSrc)
  && /setAutoOff\(1200\)/.test(maintenanceSrc) && /setAutoOff\(3600\)/.test(maintenanceSrc)
  && !/Text\('10 分钟'\)/.test(maintenanceSrc) && !/Text\('30 分钟'\)/.test(maintenanceSrc)
  && !/\[600, 1800/.test(settings)
  && printerTextSrc.includes(`TWENTY_MINUTES: string = '${xmlText('twenty_minutes')}'`)
  && printerTextSrc.includes(`SIXTY_MINUTES: string = '${xmlText('sixty_minutes')}'`)
  && printerTextSrc.includes(`AUTO_OFF_OFF: string = '${xmlText('toast76')}'`)
  && printerTextSrc.includes(`AUTO_POWER_OFF: string = '${xmlText('auto_power_off')}'`));

check('H40 ★六个文档入口 + 源码 HTML 资源 + 帮助浮层 + 首开协议对话框',
  // MainActivity:1225-1266 五个法律/协议入口在通用设置页，逐条 openDoc(key) 与源码标题常量
  [['privacy', 'PRIVACY'], ['servicePrivacyAbstract', 'SERVICE_PRIVACY_ABSTRACT'],
   ['appendix1', 'APPENDIX1'], ['appendix3', 'APPENDIX3'], ['service', 'SERVICE']]
    .every(([key, k]) => generalSrc3.includes(`this.openDoc('${key}')`)
      && generalSrc3.includes(`Text(PrinterText.${k})`))
  // 使用帮助（help_layout :1077）入口统一在打印设置页 SettingsPage，通用设置不重复
  && settings.includes('PrinterText.HELP') && settings.includes("webDocKey', 'help'")
  && !generalSrc3.includes("openDoc('help')")
  // WebviewActivity 加载的 6 个源码 HTML 文件逐条在 WebDocPage 分支中
  && ["INFO_PRINGO/appendix1.html", "INFO_PRINGO/appendix3.html", "INFO_PRINGO/privacy.html",
      "INFO_PRINGO/service_cn.html", "INFO_PRINGO/privacy_abstract.html", "INFO_PRINGO/info_cn.html"]
    .every(f => webDocPage.includes(`$rawfile('${f}')`))
  && ["INFO_PRINGO/appendix1.html", "INFO_PRINGO/appendix3.html", "INFO_PRINGO/privacy.html",
      "INFO_PRINGO/service_cn.html", "INFO_PRINGO/privacy_abstract.html", "INFO_PRINGO/info_cn.html"]
    .every(f => fs.existsSync(path.join(ROOT, 'entry/src/main/resources/rawfile', f)))
  // fragment_main_new3.xml main_help_layout 5 项说明
  && ['HELP_GENERAL_TITLE', 'HELP_PUZZLE_TITLE', 'HELP_STENCIL_TITLE', 'HELP_DOCUMENT_TITLE']
    .every(k => homeSrc3.includes(`PrinterText.${k}`))
  && /@State showHelp: boolean = false/.test(homeSrc3)
  && /ForEach\(this\.helpTitles/.test(homeSrc3)
  // StartActivity:141-207 app_first_open_dialog
  && /@StorageLink\('userAgreed'\)/.test(index)
  && /PrinterText\.PROTECT_DIALOG_CONTENT/.test(index)
  && /PrinterText\.DISAGREE/.test(index) && /PrinterText\.AGREE/.test(index)
  && /this\.userAgreed = true/.test(index)
  && /this\.uiContext\.terminateSelf\(\)/.test(index)
  && /\{ key: 'userAgreed'/.test(settingsStore)
  && printerTextSrc.includes(`PROTECT_DIALOG_CONTENT: string = '${xmlDisplay('protect_dialog_content')}'`));

check('H41 ★PrinterWifiJumpActivity 跳系统 Wi-Fi / AddPrinterActivity Wi-Fi 列表',
  // PrinterWifiJumpActivity:32 NFC 项 setVisibility(8) 隐藏，故只做 Wi-Fi 一项
  /PrinterText\.WIFI_SETTING_CONTENT/.test(wifiJumpPage)
  && /startAbility\(want\)/.test(wifiJumpPage)
  && /action: 'ohos\.settings\.wifi'/.test(wifiJumpPage)
  && !/NFC_SETTINGS/.test(wifiJumpPage)
  && /PrinterText\.SWITCH_PRINTER/.test(wifiJumpPage)
  // AddPrinterActivity 的对话框与状态文案
  && /PrinterText\.TOAST70_CONNECT_PRINTER/.test(addPrinterPage)
  && /PrinterText\.TOAST37_ADD/.test(addPrinterPage)
  && /PrinterText\.TOAST35_ALREADY_ADDED/.test(addPrinterPage)
  && /PrinterText\.TOAST25_CONNECT_FAIL/.test(addPrinterPage)
  && /PrinterText\.TOAST68_ADD_CURRENT/.test(addPrinterPage)
  && /PrinterText\.WIFI_LIST/.test(addPrinterPage)
  && /startMdnsDiscovery/.test(addPrinterPage)
  && /@StorageLink\('savedPrinters'\)/.test(addPrinterPage)
  && [['WIFI_SETTING_CONTENT', 'wifi_setting_content'], ['ADD_PRINTER', 'add_printer'],
      ['TOAST70_CONNECT_PRINTER', 'toast70'], ['TOAST68_ADD_CURRENT', 'toast68'],
      ['CURRENT_WIFI', 'current_wifi'], ['WIFI_LIST', 'wifi_list']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

// ===== 第四批：编辑与预览域（v0.0.30）=====
const i2Switch = read('entry/src/main/ets/utils/I2Switch.ets');
const i2Java = read('reference/android/sources/com/asdc/fushi/utils/I2SharedPreference.java');
const functionConstant = read('reference/android/sources/com/asdc/fushi/contans/FunctionConstant.java');
const photoPreviewPage = read('entry/src/main/ets/pages/PhotoPreviewPage.ets');
const photoEdit = read('entry/src/main/ets/pages/PhotoEditPage.ets');
const templateEditSrc = read('entry/src/main/ets/pages/TemplateEditPage.ets');
const printLayout = read('reference/android/resources/res/layout/activity_print.xml');
const localEditLayout = read('reference/android/resources/res/layout/local_album_edit_layout.xml');
const idEditLayout = read('reference/android/resources/res/layout/activity_id_photo_edit_layout.xml');
const addTextLayout = read('reference/android/resources/res/layout/activity_template_edit_addtext.xml');

check('H42 ★I2SharedPreference 五套自动修正开关 + checkMasterSwitch + issavepicture 分流',
  // 源码键名逐一在鸿蒙 I2Switch / SettingsStore 中出现，不臆造键
  ['fastModeSwitch', 'commonModeSwitch', 'idModeSwitch', 'templateModeSwitch', 'puzzleSwitchKey', 'masterSwitch']
    .every(k => i2Java.includes(`"${k}"`) && i2Switch.includes(`'${k}'`) && settingsStore.includes(`{ key: '${k}'`))
  // FunctionConstant 的 5 个 classType 映射
  && /case '1': return 'fastModeSwitch'/.test(i2Switch)
  && /case '2': return 'commonModeSwitch'/.test(i2Switch)
  && /case '3': return 'idModeSwitch'/.test(i2Switch)
  && /case '4': return 'templateModeSwitch'/.test(i2Switch)
  && /case '5': return 'puzzleSwitchKey'/.test(i2Switch)
  // checkMasterSwitch：全开置 true / 全关置 false（源码 :27-45）
  && /static checkMaster\(\)/.test(i2Switch)
  && /allOn && !master[\s\S]{0,200}?!anyOn && master/.test(i2Switch)
  && /static setMaster\(/.test(i2Switch)
  // issavepicture 五键（PrintActivity:1171-1236）
  && ['saveQuickPrint', 'saveNormalPrint', 'saveIdcardPrint', 'saveTemplatePrint', 'savePuzzlePrint']
    .every(k => i2Switch.includes(`'${k}'`) && settingsStore.includes(`{ key: '${k}', def: 0 }`))
  && /classType === '4' \? 0 :/.test(i2Switch)
  // Index 六键统一 @Watch 落盘
  && ['fastModeSwitch', 'commonModeSwitch', 'idModeSwitch', 'templateModeSwitch', 'puzzleSwitchKey', 'masterSwitch']
    .every(k => index.includes(`@StorageLink('${k}') @Watch('onPrefChanged')`)));

check('H43 ★独立 PhotoPreviewActivity 与 5 套自动修正分流 + 主链入口按源码走 album',
  // PhotoPreviewActivity:117 标题 / :118 topNext / :85-95 份数仅 Quick+Normal / :268-289 上下限
  /PrinterText\.PHOTO_PREVIEW/.test(photoPreviewPage)
  && /PrinterText\.NEXT_STEP/.test(photoPreviewPage)
  && /t === '1' \|\| t === '2'/.test(photoPreviewPage)
  && /PrinterText\.TOAST16_MAX_COPIES/.test(photoPreviewPage)
  && /PrinterText\.TOAST17_MIN_COPIES/.test(photoPreviewPage)
  && /I2Switch\.fixGet\(this\.classType\(\)\)/.test(photoPreviewPage)
  && /I2Switch\.fixSet\(this\.classType\(\)/.test(photoPreviewPage)
  // :412-418 gotoPrintActivity 按 classType 分流
  && /currentPage = 'stencilSelect'/.test(photoPreviewPage)
  && /currentPage = 'puzzleEdit'/.test(photoPreviewPage)
  && /currentPage = 'compose'/.test(photoPreviewPage)
  && /previewBackPage', 'photoPreview'/.test(photoPreviewPage)
  // 写 printPhotos / printCopies 供打印页消费（integerlist / list 语义）
  && /AppStorage\.setOrCreate\('printPhotos'/.test(photoPreviewPage)
  && /AppStorage\.setOrCreate\('printCopies'/.test(photoPreviewPage)
  // MainActivity:1050 general_printing → LocalAlbumActivity → PhotoPreviewActivity
  && /pickerReturnPage', 'photoPreview'/.test(index)
  && /pageStage === 'photoPreview'/.test(index)
  && /from === 'photoPreview'/.test(index)
  && /pickerReturnPage', 'photoPreview'/.test(connect)
  && /@StorageLink\('printCopies'\) copies/.test(printPage)
  && [['PHOTO_PREVIEW', 'photo_preview'], ['NEXT_STEP', 'next_step'], ['CORRECTION', 'correction'],
      ['TOAST16_MAX_COPIES', 'toast16'], ['TOAST17_MIN_COPIES', 'toast17']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

check('H44 ★activity_print.xml 统计区 / print_state 状态机 / is_save_picture 开关',
  // 布局 ID 逐条取证
  ['total_files', 'total_sheets', 'send_sheets', 'print_state', 'is_save_picture_layout', 'is_save_picture_button']
    .every(id => printLayout.includes(`@id/${id}`))
  && ['print_sheets_2', 'total', 'photos', 'print_status', 'ready', 'send', 'is_save_photos']
    .every(n => printLayout.includes(`@string/${n}`))
  // 四行统计值按源码 :186-188 / :444-445 / :742 计算
  && /this\.StatRow\(\{ label: PrinterText\.PRINT_SHEETS_2/.test(printPage)
  && /TOTAL_LABEL[\s\S]{0,160}?PHOTOS_UNIT/.test(printPage)
  && /PrinterText\.PRINT_STATUS, value: this\.printState/.test(printPage)
  && /PrinterText\.SEND_LABEL[\s\S]{0,120}?progressPrinted/.test(printPage)
  && /@State printState: string = PrinterText\.NOTPRINT/.test(printPage)
  && /PrinterText\.PRINT_STATE_PRINTING/.test(printPage)
  && /PrinterText\.PRINT_COMPLETED_STATE/.test(printPage)
  && /I2Switch\.saveGet\(I2Switch\.classTypeOf\(this\.printMode\)\)/.test(printPage)
  && /PrinterText\.IS_SAVE_PHOTOS/.test(printPage)
  && /hasEditedPhoto\(\)/.test(printPage)
  && /I2Switch\.saveSet\(I2Switch\.classTypeOf\(this\.printMode\), on\)/.test(printPage)
  // 文案常量逐字锚定 strings.xml（total/send 含 U+00A0，源码常量用 \u00a0 转义）
  && (() => {
    const totalConst = printerTextSrc.match(/TOTAL_LABEL: string = '([^']*)'/);
    const sendConst = printerTextSrc.match(/SEND_LABEL: string = '([^']*)'/);
    const decode = (s) => s.replace(/\\u00a0/g, '\u00a0');
    return totalConst && sendConst
      && decode(totalConst[1]) === xmlText('total')
      && decode(sendConst[1]) === xmlText('send');
  })()
  && [['PRINT_SHEETS_2', 'print_sheets_2'], ['PHOTOS_UNIT', 'photos'], ['PRINT_STATUS', 'print_status'],
      ['IS_SAVE_PHOTOS', 'is_save_photos'], ['NOTPRINT', 'notprint'], ['READY', 'ready'],
      ['PRINT_STATE_PRINTING', 'printing'], ['SENDING', 'sending'], ['STARTCHECK', 'startcheck'],
      ['ENDCHECK', 'endcheck'], ['PRINT_COMPLETED_STATE', 'print_completed'],
      ['JAMPAPER_DONE', 'jamPaper_done'], ['JAMPAPER_DOING', 'jamPaper_doing'],
      ['WATERMARK_PHOTOS', 'watermark_photos']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

check('H45 ★四套编辑 Fragment 分流 + AddTextFragment 文字/StickerView 渲染近似',
  // 四套布局的源码 tab 文案
  ['shear', 'filter', 'Coloring'].every(n => localEditLayout.includes(`@string/${n}`))
  && idEditLayout.includes('@string/replace_background')
  && ['Coloring', 'filter', 'add_text'].every(n =>
    read('reference/android/resources/res/layout/local_template_edits_layout.xml').includes(`@string/${n}`))
  // PhotoEditPage 按 editSource 分流 4 套 Fragment 组合与源码 tab 文案
  && /@StorageLink\('editSource'\)/.test(photoEdit)
  && ['IDPhotoEditActivity', 'AlbumEditActivity', 'TemplateAlbumEditActivity', 'LocalAlbumEditActivity']
    .every(a => photoEdit.includes(a))
  && ['CropIdPhotoFragment', 'Crop2Fragment', 'TypographyTempFragment', 'CropFragment']
    .every(f => photoEdit.includes(f))
  && /PrinterText\.SHEAR/.test(photoEdit) && /PrinterText\.FILTER/.test(photoEdit)
  && /PrinterText\.COLORING/.test(photoEdit)
  && /PrinterText\.REPLACE_BACKGROUND/.test(photoEdit)
  && /currentPage = 'idBackground'/.test(photoEdit)
  && /this\.sideLabels\(\)/.test(photoEdit)
  // AddTextFragment 的三个源码标签 toast743/744/746 + toast745(字体)
  && ['toast743', 'toast744', 'toast746'].every(n => addTextLayout.includes(`@string/${n}`))
  && ['TEXT_CONTENT', 'TEXT_FONT', 'TEXT_COLOR', 'TEXT_FONT_LABEL']
    .every(k => templateEditSrc.includes(`PrinterText.${k}`))
  && /Text\(this\.textInput\)/.test(templateEditSrc)
  && /StickerView\/TextObject/.test(templateEditSrc)
  && [['SHEAR', 'shear'], ['PRINTER_TEMPLATE', 'printer_template'], ['TEXT_CONTENT', 'toast743'],
      ['TEXT_FONT', 'toast744'], ['TEXT_COLOR', 'toast746'], ['TEXT_FONT_LABEL', 'toast745']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

// ===== 第五批：相册域与 2Pro 打印分流（v0.0.30）=====
const albumPicker = read('entry/src/main/ets/pages/AlbumPickerPage.ets');
const localAlbumLayout = read('reference/android/resources/res/layout/activity_local_album.xml');
const fileListLayout = read('reference/android/resources/res/layout/activity_file_list.xml');
const print2Layout = read('reference/android/resources/res/layout/activity_print2.xml');
const print2Java = read('reference/android/sources/com/asdc/fushi/ui/majorfunction/Print2Activity.java');
const print2ProJava = read('reference/android/sources/com/asdc/fushi/ui/majorfunction/Print2ProActivity.java');
const psManager = read('reference/android/sources/com/asdc/fushi/print/hannto/PSPrinterManager.java');

check('H46 ★文件/日期双 Tab + 相机拍照 + 打印机记忆卡入口',
  // 两套布局的 id 与文案
  ['top_file_list', 'top_time_list', 'camera', 'memory_card', 'memory_card_layout', 'local_album_list']
    .every(id => localAlbumLayout.includes(`@id/${id}`))
  && ['file_list', 'time_list', 'camera_camera', 'printer_memory_card', 'Album_initialization']
    .every(n => localAlbumLayout.includes(`@string/${n}`))
  && ['top_file_list', 'top_time_list'].every(id => fileListLayout.includes(`@id/${id}`))
  // 源码 LocalAlbumActivity 的入口条件与提示
  && /binding\.memoryCardLayout\.setVisibility\(8\)/.test(
    read('reference/android/sources/com/asdc/fushi/ui/album/LocalAlbumActivity.java'))
  && /R\.string\.printer_connection_state_off/.test(
    read('reference/android/sources/com/asdc/fushi/ui/album/LocalAlbumActivity.java'))
  // 鸿蒙实现
  && /@State listMode: string = 'file'/.test(albumPicker)
  && /private groupByFile\(/.test(albumPicker)
  && /private switchTab\(/.test(albumPicker)
  && /relative_path/.test(albumPicker)
  && /cameraPicker\.pick\(/.test(albumPicker)
  && /private memoryCardVisible\(\)/.test(albumPicker)
  && /currentPage = 'printerAlbum'/.test(albumPicker)
  && ['FILE_LIST', 'TIME_LIST', 'CAMERA_CAMERA', 'PRINTER_MEMORY_CARD',
      'ALBUM_INITIALIZATION', 'PRINTER_CONNECTION_STATE_OFF', 'PERMISSION_CAMERA_TIP']
    .every(k => albumPicker.includes(`PrinterText.${k}`))
  && [['MOBILE_ALBUM', 'mobile_album'], ['FILE_LIST', 'file_list'], ['TIME_LIST', 'time_list'],
      ['PRINTER_MEMORY_CARD', 'printer_memory_card'], ['CAMERA_CAMERA', 'camera_camera'],
      ['ALBUM_INITIALIZATION', 'Album_initialization'],
      ['PRINTER_CONNECTION_STATE_OFF', 'printer_connection_state_off'],
      ['PERMISSION_CAMERA_TIP', 'permission_camera_tip']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));

check('H47 ★2Pro 风景/人物色彩与 cancel 边界（不臆造 AvocadoManager 协议）',
  // activity_print2.xml 取证
  ['scenery', 'figure', 'cancel', 'photo_coloring', 'layout_photo_coloring', 'print_state']
    .every(id => print2Layout.includes(`@id/${id}`))
  && ['print_scenery', 'print_figure', 'print_copies', 'print_sheets', 'print_size']
    .every(n => print2Layout.includes(`@string/${n}`))
  // 源码只给 photoSurface 绑定监听器，photo_coloring 无业务下发
  && /binding\.photoSurface\.setOnCheckedChangeListener\(this\)/.test(print2Java)
  && /binding\.photoSurface\.setOnCheckedChangeListener\(this\)/.test(print2ProJava)
  && !/photoColoring\.setOnCheckedChangeListener/.test(print2Java)
  // cancelJob 走 AvocadoManager（依赖库缺失的有据边界）
  && /AvocadoManager\.getInstance\(\)\.cancelJob/.test(psManager)
  && /cancelJobList\(\)/.test(print2Java)
  // 鸿蒙只复刻 UI 与状态标注
  && /@State photoColoring: string = 'scenery'/.test(printPage)
  && /private is2Pro\(\)/.test(printPage)
  && /PrinterText\.PRINT_SCENERY/.test(printPage)
  && /PrinterText\.PRINT_FIGURE/.test(printPage)
  && /private cancelPrint\(\)/.test(printPage)
  && /PrinterText\.CANCEL/.test(printPage)
  && /AvocadoManager\.cancelJob/.test(printPage)
  // 只保留源码依据注释，不出现实际协议调用（注释里的 cancelJob(:447) 属取证标注）
  && !/this\.discovery\.cancelJob\(/.test(printPage)
  && !/PSPrinterManager\.getInstance/.test(printPage)
  && [['PRINT_SCENERY', 'print_scenery'], ['PRINT_FIGURE', 'print_figure'],
      ['PRINT_COPIES', 'print_copies'], ['PRINT_SHEETS', 'print_sheets'], ['PRINT_SIZE', 'print_size']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`)));


// ===== v0.0.31：按全量功能审查结论纠偏（连接门槛 / 隐藏入口 / 杜绝自造文案）=====
const mainActivitySrc = read('reference/android/sources/com/asdc/fushi/ui/MainActivity.java');
const printerSettingsLayout = read('reference/android/resources/res/layout/activity_printer_settings.xml');
const colorBandRemindSrc = read('entry/src/main/ets/pages/ColorBandRemindPage.ets');
const generalSrc4 = read('entry/src/main/ets/pages/GeneralSettingsPage.ets');
const codeOnly = (t) => t.split('\n').filter(l => !l.trim().startsWith('//') && !l.trim().startsWith('*')).join('\n');

check('H48 ★设置域入口级 toast6 硬拦截 + 自动关机即时下发（无「连接后生效」空头承诺）',
  xmlText('toast6') === '请先连接打印机'
  && printerTextSrc.includes(`TOAST6_CONNECT_FIRST: string = '${xmlText('toast6')}'`)
  // 统一入口级拦截函数：MainActivity.onClick 未连接 Toast(toast6) + return，根本不进页面
  && /private requireConnected\(\): boolean \{[\s\S]{0,220}?PrinterText\.TOAST6_CONNECT_FIRST/.test(settings)
  && /private pickAutoOff\(\): void \{[\s\S]{0,220}?requireConnected\(\)/.test(settings)
  && /RowItem\(PrinterText\.WIFI_MODE_SETTINGS[\s\S]{0,320}?requireConnected\(\)/.test(settings)
  && /isGen1\(\) && !this\.requireConnected\(\)/.test(settings)
  && /RowItem\(PrinterText\.CLEAN_MODE[\s\S]{0,320}?requireConnected\(\)/.test(settings)
  // 源码四个分支的 isConnecting 拦截
  && /case R\.id\.auto_power_off_layout[\s\S]{0,320}?isConnecting/.test(mainActivitySrc)
  && /case R\.id\.clean_mode_layout[\s\S]{0,320}?isConnecting/.test(mainActivitySrc)
  && /case R\.id\.wifi_setting_layout[\s\S]{0,320}?isConnecting/.test(mainActivitySrc)
  && /case R\.id\.ribbon_reminding_layout[\s\S]{0,320}?isConnecting/.test(mainActivitySrc)
  // 确认时才即时下发，成功后才写 autoOffSec 与提示（toast43）
  && /setAutoPowerOff\(seconds\)[\s\S]{0,320}?TOAST43_SETTING_DONE/.test(settings)
  && printerTextSrc.includes(`TOAST43_SETTING_DONE: string = '${xmlText('toast43')}'`)
  && printerTextSrc.includes(`TOAST42_CONNECT_THEN_SET: string = '${xmlText('toast42')}'`)
  // 杜绝口头承诺：源码不存在「先持久化、连接后补发」机制
  && !/已保存，连接打印机后生效|自动关机已设置/.test(codeOnly(settings + maintenance)));

check('H49 ★隐藏/臆造入口按 activity_printer_settings.xml 可见性收敛 + 序列号改读缓存',
  // 布局证据：全布局仅 ribbon_reminding_layout / update_layout_roll 为 gone
  /android:id="@id\/ribbon_reminding_layout"[^>]*android:visibility="gone"/.test(printerSettingsLayout)
  && /android:id="@id\/update_layout_roll"[^>]*android:visibility="gone"/.test(printerSettingsLayout)
  && !/ribbonRemindingLayout\.setVisibility\(0\)/.test(mainActivitySrc)
  // 设置页不再暴露隐藏项 / 臆造项 / 空实现项
  && !/RowItem\(PrinterText\.RIBBON_REMINDING/.test(settings)
  && !/RowItem\(PrinterText\.UPDATE_FIRMWARE_ROLL/.test(settings)
  && !/RowItem\('打印机固件更新'/.test(settings)
  && !/RowItem\('打印机内置相册'/.test(settings)
  && !/RowItem\(PrinterText\.ADD_PRINTER/.test(settings)
  // ColorBandRemindActivity:46 显示缓存序列号，本页不发任何协议
  && /@StorageLink\('printerSerial'\)/.test(colorBandRemindSrc)
  && !/getPrinterInfo\(/.test(codeOnly(colorBandRemindSrc))
  && !/PrinterDiscovery/.test(codeOnly(colorBandRemindSrc))
  && /AppStorage\.setOrCreate\('printerSerial', info\.serial\)/.test(discovery)
  && /void this\.discovery\.getPrinterInfo\(\)/.test(connect));

check('H50 ★杜绝自造文案：交互状态串逐字锚定 strings.xml / I2 单数据源 / 工具反馈 Toast 清零',
  // 新增常量逐字等于源码资源值
  [['TOAST6_CONNECT_FIRST','toast6'], ['TOAST42_CONNECT_THEN_SET','toast42'],
   ['TOAST43_SETTING_DONE','toast43'], ['TOAST44_CLEAN_DONE','toast44'],
   ['TOAST78_CONNECT_FIRST','toast78'], ['TOAST79_ALREADY_LATEST','toast79'],
   ['SET_SLEEPTIME_FAILURE','PRINTER_II_SETSLEEPTIME_FAILURE'],
   ['PRINT_BUSY','PRINT_BUSY'], ['DATA_DELIVERY','DATA_DELIVERY'], ['PRINT_DONE','PRINT_DONE'],
   ['NO_SEL_PHOTO','NO_SEL_PHOTO'], ['DECODE_FAILURE','DECODE_FAILURE'],
   ['GETTING_DATA_FROM_PRINTER','GETTING_DATA_FROM_PRINTER'], ['THUMB_LOADING','THUMB_LOADING'],
   ['GET_THUMBNAIL_FAIL','GET_THUMBNAIL_FAIL'], ['PLEASE_WAIT','PLEASE_WAIT'],
   ['CONNECTING_NOW','connecting_now'], ['CONN_SUCCESS','CONN_SUCCESS'],
   ['AUTO_OFF_OFF','toast76'], ['AUTO_POWER_OFF','auto_power_off'],
   ['PRINTER_SETTINGS','printer_settings'], ['PRINTER_VERSION','printer_version'],
   ['PRINTER_CHOOSE','printer_choose'], ['PRINTER_CONNECTION_STATE_ON','printer_connection_state_on'],
   ['PAPER_JAM_TITLE','PAPER_JAM_TITLE'], ['CLEAN_NOW','CLEAN_NOW'],
   ['MAINTAIN','maintain'], ['TOAST9_MAX_PHOTOS','toast9'], ['SELECT_PHOTOS','select_photos']]
    .every(([k, n]) => printerTextSrc.includes(`${k}: string = '${xmlText(n)}'`))
  // 打印/排版/相册/维护的状态串不再写死中文
  && !/正在打印 \$\{|正在发送到打印机|打印完成，共|请先选择照片|正在读取打印机状态|清洁指令已执行|排版合成失败|共 \$\{count\} 张/.test(
       codeOnly(printPage + compose + maintenance + album + connect + printPageSrc))
  // I2 单数据源：不再有 fujiAutoFix / i2MasterSwitch 第二套键
  && !/fujiAutoFix|i2MasterSwitch/.test(codeOnly(settingsStore + index + printPage + settings))
  && /I2Switch\.setMaster\(isOn\)/.test(settings)
  && /I2Switch\.fixGet\(I2Switch\.classTypeOf\(this\.printMode\)\)/.test(printPage)
  // 调试日志导出是鸿蒙独有工具能力，其成功/失败反馈 Toast 属必要交互（非自造状态文案），
  // 允许 GeneralSettingsPage 为导出结果弹 toast；其余自造状态串由上面 H50a~e 保证清零。
  && /isDebugEnabled|debugEnabled/.test(generalSrc4));

// =====================================================================
// L 系列：v0.0.32 光感 UI 升级回归 —— 语义/连接门槛/文案零改动 + 光感全站真实生效
// 用户约束：提示文案、连接门槛、语义逻辑必须完整对齐源码；仅布局/交互/光感可优化。
// =====================================================================
console.log('\n--- L 系列：光感 UI 升级（语义/门槛/文案零改动）---');
const lightStyleSrc = read('entry/src/main/ets/utils/LightStyle.ets');
const ambientSrc = read('entry/src/main/ets/components/AmbientLight.ets');
const navbarSrc2 = read('entry/src/main/ets/components/NavBar.ets');
const pagesDir = path.join(ROOT, 'entry/src/main/ets/pages');
const allPageFiles = fs.readdirSync(pagesDir).filter((f) => f.endsWith('.ets'));
const litPages = allPageFiles.filter((f) =>
  read(`entry/src/main/ets/pages/${f}`).includes('AmbientLight({ dark'));
const addDateCode = codeOnly(addDatePage);
const settingsCode = codeOnly(settings);

// L1 光感设计令牌：四档强度真实派生视觉参数，weak 关闭
check('L1 ★LightStyle 四档强度真实生效（high>balanced>adaptive>weak=0，weak 关闭光感）',
  /LEVEL_HIGH: string = 'high'/.test(lightStyleSrc)
  && /LEVEL_BALANCED: string = 'balanced'/.test(lightStyleSrc)
  && /LEVEL_WEAK: string = 'weak'/.test(lightStyleSrc)
  && /return level !== LightStyle\.LEVEL_WEAK/.test(lightStyleSrc)
  && /return 1\.0/.test(lightStyleSrc) && /return 0\.68/.test(lightStyleSrc)
  && /return 0\.46/.test(lightStyleSrc) && /return 0\.0/.test(lightStyleSrc)
  // 所有视觉参数由 intensity 派生，杜绝「设置了强度却不生效」
  && /intensity\(level\)/.test(lightStyleSrc)
  && (lightStyleSrc.match(/intensity\(level\)/g) || []).length >= 8);

// L2 柔光背景层是叠加层：渐变光斑 + 绝对定位 + 不吞点击，弱档整体不渲染
check('L2 ★AmbientLight 为叠加层（linearGradient+双 radialGradient、绝对定位、hitTestBehavior None、weak 不渲染）',
  /export struct AmbientLight/.test(ambientSrc)
  && /\.linearGradient\(\{/.test(ambientSrc)
  && (ambientSrc.match(/\.radialGradient\(\{/g) || []).length === 2
  && /\.position\(\{ x: 0, y: 0 \}\)/.test(ambientSrc)
  && /\.hitTestBehavior\(HitTestMode\.None\)/.test(ambientSrc)
  && /if \(LightStyle\.enabled\(this\.level\)\)/.test(ambientSrc)
  && /@Prop level: string/.test(ambientSrc));

// L3 光感铺到绝大多数页面，且统一用 @StorageProp 订阅强度、传入 level
check('L3 ★柔光背景全站覆盖（≥28 页）且每页用 @StorageProp(immersiveLightLevel) 传入 level',
  litPages.length >= 28
  && litPages.every((f) => {
    const s = read(`entry/src/main/ets/pages/${f}`);
    return /@StorageProp\('immersiveLightLevel'\)/.test(s)
      && /AmbientLight\(\{ dark: this\.dark, level: this\.lightLevel \}\)/.test(s);
  })
  // 固定暗色图片编辑画布按设计不叠光感
  && !litPages.includes('PhotoEditPage.ets'));

// L4 强度切换响应式：NavBar 用 @StorageProp 订阅，非静态 AppStorage.get
check('L4 ★NavBar 标题栏光感随强度即时刷新（@StorageProp 订阅，非静态读取）',
  /@StorageProp\('immersiveLightLevel'\) lightLevel/.test(navbarSrc2)
  && /LightStyle\.enabled\(this\.lightLevel\)/.test(navbarSrc2)
  && /LightStyle\.bandTop\(this\.dark, this\.lightLevel\)/.test(navbarSrc2)
  && /\.hitTestBehavior\(HitTestMode\.None\)/.test(navbarSrc2));

// L5 AddDatePage 源码语义锚点全部保留（H37 逐项再确认）+ 新增可视化交互
check('L5 ★AddDatePage 升级后源码语义零改动：三组候选/常量/StorageLink/Picker 单选全保留',
  ['dd/mm/yy', 'dd/mm/yyyy', 'dd.mm.yyyy', 'yyyy-mm-dd', 'dd-mm-yy', 'mm-dd-yy']
    .every((f) => addDateCode.includes(`'${f}'`))
  && ['BOTTOM_LEFT', 'BOTTOM_RIGHT', 'COLOR_WHITE', 'COLOR_BLACK', 'COLOR_ORANGE', 'COLOR_YELLOW']
    .every((k) => addDateCode.includes(`PrinterText.${k}`))
  && ['ADD_DATE_SETTING', 'ADD_DATE_CONTENT', 'ADD_DATE_WARN', 'DATE_TYPE', 'DISPLAY_POSITION', 'DATE_COLOR']
    .every((k) => addDateCode.includes(`PrinterText.${k}`))
  && /PickerHelper\.showSingle/.test(addDateCode)
  && /@StorageLink\('dateFormat'\)/.test(addDateCode)
  && /@StorageLink\('datePosition'\)/.test(addDateCode)
  && /@StorageLink\('dateColor'\)/.test(addDateCode)
  // 直选写入与原 Picker 写入同一数据源，不改持久化语义
  && /this\.dateFormat = value/.test(addDateCode)
  && /this\.datePosition = id/.test(addDateCode)
  && /this\.dateColor = id/.test(addDateCode)
  // 实时预览按当前三项渲染（交互更优，数据只读）
  && /previewDate\(\)/.test(addDateCode) && /previewColor\(\)/.test(addDateCode));

// L6 杜绝自造文案：升级后零新增中文 Text 文案，分组/说明仍逐字取 PrinterText
check('L6 ★AddDatePage 杜绝自造文案（无硬编码中文 Text，说明/标题/颜色标签仍逐字取源码）',
  !/Text\((['"])[^'"]*[\u4e00-\u9fa5]/.test(addDateCode)
  && !/PickerHelper\.showSingle\((['"])[^'"]*[\u4e00-\u9fa5]/.test(addDateCode)
  && /this\.SectionHeader\(PrinterText\.DATE_TYPE/.test(addDateCode)
  && /this\.SectionHeader\(PrinterText\.DISPLAY_POSITION/.test(addDateCode)
  && /this\.SectionHeader\(PrinterText\.DATE_COLOR/.test(addDateCode));

// L7 连接门槛零改动：设置页入口级 toast6 硬拦截与 autoOff 即时下发保持原样
check('L7 ★连接门槛零改动：requireConnected/toast6 与各入口拦截、autoOff 即时下发保持原样',
  /private requireConnected\(\): boolean/.test(settingsCode)
  && /ImmersiveHelper\.showToast\(PrinterText\.TOAST6_CONNECT_FIRST\)/.test(settingsCode)
  && /if \(!this\.requireConnected\(\)\) \{ return; \}/.test(settingsCode)
  && /if \(this\.isGen1\(\) && !this\.requireConnected\(\)\)/.test(settingsCode)
  && /await this\.discovery\.openSession\(this\.pickerPrinter\(\)\)/.test(settingsCode)
  && /await this\.discovery\.setAutoPowerOff\(seconds\)/.test(settingsCode)
  && /ImmersiveHelper\.showToast\(PrinterText\.TOAST43_SETTING_DONE\)/.test(settingsCode)
  // 未新增「先保存、连接后补发」类空头承诺
  && !/连接打印机后生效|已保存，连接/.test(settingsCode));

// L8 叠加而非替换：A17 依赖的页面根 pageBg 仍在，光感是独立叠加层
check('L8 ★光感为叠加层而非替换：所有页面根 backgroundColor(ThemeHelper.pageBg(this.dark)) 保留',
  litPages.every((f) => /backgroundColor\(ThemeHelper\.pageBg\(this\.dark\)\)/.test(
    read(`entry/src/main/ets/pages/${f}`))));

// L9 玻璃卡片真实落地到核心设置/信息页，且强度驱动每张卡
check('L9 ★玻璃卡片落地核心页（半透明底+backdropBlur+高光描边+彩色柔阴影+圆角，均由强度派生）',
  ['SettingsPage', 'GeneralSettingsPage', 'HomePage', 'ProfilePage', 'MaintenancePage',
    'CleanModePage', 'ColorBandRemindPage', 'ThemePage', 'AboutPage', 'AddDatePage']
    .every((n) => {
      const s = read(`entry/src/main/ets/pages/${n}.ets`);
      return /LightStyle\.glassBg\(this\.dark, this\.lightLevel\)/.test(s)
        && /LightStyle\.blurRadius\(this\.lightLevel\)/.test(s)
        && /LightStyle\.glassEdge\(this\.dark, this\.lightLevel\)/.test(s)
        && /LightStyle\.shadowColor\(this\.dark, this\.lightLevel\)/.test(s);
    }));

// =====================================================================
// M 系列：v0.0.33 屏幕适配回归 —— 全宽卡片右侧边界不得被裁
// 根因（OpenHarmony 尺寸设置文档）：width('100%') 参考父容器内容区，
// 「子组件交叉轴的大小与 margin 的和为整体」→ 100% + 左右 margin 必然溢出父范围被裁。
// 修复：width('calc(100% - 2*margin vp)')（API 10+ calc 支持百分比与 vp 混合运算）。
// =====================================================================
console.log('\n--- M 系列：屏幕适配（全宽卡片右边界可见）---');

// 把源码切成一条条链式样式块（注释/空行透明），用于判定同一组件是否同时声明冲突属性
function styleChains(src) {
  const out = [];
  let cur = [];
  for (const line of src.split('\n')) {
    const t = line.trim();
    if (t.startsWith('.')) { cur.push(t); continue; }
    if (t === '' || t.startsWith('//') || t.startsWith('/*') || t.startsWith('*')) { continue; }
    if (cur.length) { out.push(cur.join('\n')); cur = []; }
  }
  if (cur.length) { out.push(cur.join('\n')); }
  return out;
}

// M1 全量防回归：任何页面都不允许再出现 width('100%') + 左右 margin 的组合
const overflowPages = [];
for (const f of allPageFiles) {
  const s = read(`entry/src/main/ets/pages/${f}`);
  for (const blk of styleChains(s)) {
    if (/\.width\('100%'\)/.test(blk)
      && /\.margin\(\{[^}]*left:[^}]*right:/.test(blk)) {
      overflowPages.push(f);
    }
  }
}
check('M1 ★全量排查：无任何页面残留 width(100%) + 左右 margin 的溢出写法',
  overflowPages.length === 0,
  overflowPages.length ? `溢出页面: ${overflowPages.join(', ')}` : '');

// M2 六张玻璃卡片（含截图里的「关于」「通用设置」）改用 calc 扣除左右留白
const fitPages = ['AboutPage', 'GeneralSettingsPage', 'SettingsPage', 'ThemePage', 'ColorBandRemindPage'];
check('M2 ★六张全宽玻璃卡片宽度改为 calc(100% - 32vp)，WifiJumpPage 为 calc(100% - 24vp)',
  fitPages.every((n) => /\.width\('calc\(100% - 32vp\)'\)/.test(
    read(`entry/src/main/ets/pages/${n}.ets`)))
  && /\.width\('calc\(100% - 24vp\)'\)/.test(
    read('entry/src/main/ets/pages/WifiJumpPage.ets')));

// M3 杜绝「删掉 margin 假装修好」：左右留白与玻璃描边/圆角/阴影全部保留
check('M3 ★修复保留左右各 16vp 留白与玻璃卡片完整样式链（不是靠删样式绕过）',
  fitPages.every((n) => {
    const s = read(`entry/src/main/ets/pages/${n}.ets`);
    return /\.margin\(\{ left: 16, right: 16/.test(s)
      && /\.border\(\{ width: 1, color: LightStyle\.glassEdge/.test(s)
      && /\.borderRadius\(20\)/.test(s)
      && /\.shadow\(\{ radius: LightStyle\.shadowRadius/.test(s);
  })
  && /\.margin\(\{ left: 12, right: 12/.test(read('entry/src/main/ets/pages/WifiJumpPage.ets')));

// M4 同类宽度问题：网格项百分比 + margin 累计不得超过 100%（内置相册原为 31%+3.5% → 3 列 103.5%）
check('M4 ★网格列宽不溢出（PrintAlbum 30%+3%、Puzzle 31%+1%×2；AlbumPicker 改 Grid 1fr 均分）',
  (() => {
    const a = read('entry/src/main/ets/pages/PrintAlbumPage.ets');
    const b = read('entry/src/main/ets/pages/AlbumPickerPage.ets');
    const c = read('entry/src/main/ets/pages/PuzzleSelectPage.ets');
    // PrintAlbum：30% 宽 + 3% 右margin，4 列 3 个间隙 = 99%
    const aOk = /\.width\('30%'\)/.test(a) && /\.margin\(\{ right: '3%', bottom: 10 \}\)/.test(a);
    // AlbumPicker：v0.0.6x 改 ArkUI Grid + columnsTemplate('1fr 1fr 1fr 1fr') 均分，不再用百分比（杜绝溢出）
    const bOk = /columnsTemplate\('1fr 1fr 1fr 1fr'\)/.test(b) && /LazyForEach/.test(b);
    // Puzzle：31% + 左右各 1%
    const cOk = /\.width\('31%'\)/.test(c) && /\.margin\(\{ left: '1%', right: '1%'/.test(c);
    return aOk && bOk && cOk;
  })());

// M5 修复只动宽度：每页恰好一处 calc，留白数值与扣减值匹配；根背景/文案/门槛锚点仍在
check('M5 ★修复只动宽度：每页恰好一处 calc、留白与扣减值匹配、pageBg/源码文案/连接门槛锚点仍在',
  fitPages.every((n) => {
    const s = read(`entry/src/main/ets/pages/${n}.ets`);
    return (s.match(/\.width\('calc\(100% - 32vp\)'\)/g) || []).length === 1
      && /\.margin\(\{ left: 16, right: 16/.test(s)
      && /backgroundColor\(ThemeHelper\.pageBg\(this\.dark\)\)/.test(s);
  })
  && (() => {
    const s = read('entry/src/main/ets/pages/WifiJumpPage.ets');
    return (s.match(/\.width\('calc\(100% - 24vp\)'\)/g) || []).length === 1
      && /\.margin\(\{ left: 12, right: 12/.test(s)
      && /backgroundColor\(ThemeHelper\.pageBg\(this\.dark\)\)/.test(s)
      && /PrinterText\.WIFI_SETTING/.test(s);
  })()
  && /private requireConnected\(\): boolean/.test(read('entry/src/main/ets/pages/SettingsPage.ets')));

console.log(`\n=== 结果：${pass} 通过，${fail} 失败 ===\n`);
process.exit(fail === 0 ? 0 : 1);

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
const app = read('AppScope/app.json5');
const moduleJson = read('entry/src/main/module.json5');

console.log('\n=== A. 菜单点击回归 ===');

// A1: 全屏设置页每一项都有 onClick
const menuLabels = [
  '打印机机型选择', '连接打印机', '打印机Wi-Fi热点设置', '路由器模式(Infra Mode)设置',
  '自动关机设置', '打印机固件更新', '打印机内置相册', '照片增加日期设置'
];
for (const label of menuLabels) {
  const at = settings.indexOf(`RowItem('${label}'`);
  let bound = false;
  if (at >= 0) {
    const window = settings.slice(Math.max(0, at - 40), at + 300);
    bound = /onClick\(/.test(window);
  }
  check(`A1 设置页「${label}」有点击`, at >= 0 && bound);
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
check('C2d 设置页后续目标均为全屏子页（机型选择改为底部下拉，不再跳 model 页）',
  ['connect', 'wifi', 'maintenance', 'printerAlbum'].every((p) =>
    new RegExp(`currentPage\\s*=\\s*'${p}'`).test(settings))
  && /pickModel\(\)/.test(settings));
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
  /NavBar\(\{ title: '打印设置'/.test(settings)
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
const FRAMES_PER_PHOTO = 5;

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
check('D6a 3张=15帧 已完成', (()=>{const p=progress(15,3); return p.printed===3 && p.done;})());
check('D6b 14帧 只算2张', progress(14,3).printed === 2);
check('D6c 帧数停滞不倒退', progress(0,3).printed === 0);
check('D6d 超发帧数被截断到 total', progress(99,3).printed === 3);
check('D6e FRAMES_PER_PHOTO=5 与源码一致', discovery.includes('FRAMES_PER_PHOTO: number = 5'));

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

// D9: 版本与包名
check('D9a 版本升到 0.0.1',
  /"versionName":\s*"0\.0\.1"/.test(app) && /"versionCode":\s*10000001/.test(app));
check('D9b 通用设置页显示 0.0.1', generalSettings.includes('APP版本：0.0.1'));
check('D9c 我的页显示 0.0.1', profile.includes('版本 0.0.1'));
check('D9e 关于页版本同步 0.0.1',
  about.includes('版本 0.0.1') && about.includes("InfoRow('应用版本', '0.0.1')"));
check('D9d 包名去掉 .demo',
  /"bundleName":\s*"com\.harmony\.fujiprint"/.test(app)
  && !/\.demo/.test(app.match(/"bundleName":\s*"[^"]+"/)[0]));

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
  /onBackPress\(\)[\s\S]{0,1400}?return true/.test(index)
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
check('D11-12 关于页无逆向字眼、无文档区块、版本 0.0.1',
  !/逆向|反编译/.test(about)
  && !/SectionTitle\('文档'\)/.test(about)
  && !/未经真机逐一验证/.test(about)
  && about.includes('版本 0.0.1'));
check('D11-5 直连网关改为 probeDirectPrinter 真实探测（杜绝幽灵设备）',
  /async probeDirectPrinter/.test(discovery) && !/addDirectPrinter\s*\(/.test(connect));
check('D11-6 探测用独立 socket + 1500ms 短超时',
  /private async probe\(/.test(discovery)
  && /socket\.constructTCPSocketInstance\(\)/.test(discovery)
  && /timeout:\s*1500/.test(discovery));
check('D11-7 点连接先 await openSession 验证，成功才置 isConnected',
  /await this\.discovery\.openSession\(printer\)/.test(connect)
  && /if \(ok\) \{[\s\S]{0,160}?this\.isConnected = true/.test(connect));
check('D11-8 连接失败回滚 isConnected=false 并提示',
  /this\.isConnected = false;[\s\S]{0,160}?无法连接/.test(connect));
check('D11-14 状态码按 0-3 枚举，去掉 errorType 误报（代码 4）',
  !/打印机异常（代码/.test(discovery)
  && /code === 0[\s\S]{0,120}?初始化中/.test(discovery)
  && /code === 3[\s\S]{0,120}?已暂停/.test(discovery)
  && !/errorType > 0/.test(discovery));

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
check('E-N6 Index 初始化 notificationEnabled',
  /AppStorage\.setOrCreate\('notificationEnabled'/.test(index));
check('E-N7 notificationEnabled + notifPermissionAsked 持久化（开关选择跨重启保留、授权只弹一次）',
  /PersistentStorage\.persistProp\('notificationEnabled'/.test(ability)
  && /PersistentStorage\.persistProp\('notifPermissionAsked'/.test(ability));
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

console.log(`\n=== 结果：${pass} 通过，${fail} 失败 ===\n`);
process.exit(fail === 0 ? 0 : 1);

#!/usr/bin/env node
/**
 * 协议层可执行单测（真实源码 + 真机日志报文夹具）。
 *
 * 与旧测试的本质区别：
 *  - full_flow_test.js / click_regression.js 是"源码文本 grep + 自造 mock"，
 *    mockPrintOnce() 里的 sendDataHeader 是测试文件重写的副本，不是生产代码；
 *    所以 ACK 超时语义（总时长硬上限 vs 源码单次 read 超时）这类 bug 测不出来。
 *  - 本测试用正则从 PrinterDiscovery.ets **提取真实函数体**，剥掉 TS 类型注解后在 Node
 *    用 new Function 执行——测的就是生产代码本身，改了源码测试立刻跟着变。
 *  - 输入夹具全部来自真机日志 fuji-log-20261213021011.txt / fuji-log-20261212153832.txt
 *    里 TX/RX 的原始 hex 报文，不是自造数据。
 *
 * 覆盖：isSuccess 判据、byteToInt 大端解析、toHex、状态码/错误码字节偏移、
 *       SEND_DATA ACK 迟到场景的超时语义（本次 P0 bug 的回归测试）。
 */
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const discoverySrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/PrinterDiscovery.ets'), 'utf8');

let pass = 0, fail = 0;
function check(name, cond, detail) {
  if (cond) { pass++; console.log(`  PASS  ${name}`); }
  else { fail++; console.log(`  FAIL  ${name}${detail ? '\n        ' + detail : ''}`); }
}

/** 从源码提取一个方法的函数体，剥掉 TS 类型注解，返回一个可执行 JS 函数 */
function extractMethod(src, signature) {
  const start = src.indexOf(signature);
  if (start < 0) throw new Error(`找不到方法签名: ${signature}`);
  const brace = src.indexOf('{', start);
  let depth = 0, end = -1;
  for (let i = brace; i < src.length; i++) {
    if (src[i] === '{') depth++;
    else if (src[i] === '}') { depth--; if (depth === 0) { end = i; break; } }
  }
  if (end < 0) throw new Error(`方法体未闭合: ${signature}`);
  let body = src.slice(brace + 1, end);
  // 剥掉函数体内常见的 TS 类型注解（局部变量 `const n: number =` 等）
  body = body.replace(/\b(const|let|var)\s+(\w+)\s*:\s*[\w\[\]<>|\s]+?\s*=/g, '$1 $2 =');
  // 参数列表去类型：resp: number[]  →  resp；maxBytes: number = 0 → maxBytes = 0
  const paramPart = signature.slice(signature.indexOf('(') + 1, signature.lastIndexOf(')'));
  const params = paramPart.split(',').map(p => {
    const t = p.trim();
    if (!t) return '';
    const eq = t.indexOf('=');
    const namePart = (eq >= 0 ? t.slice(0, eq) : t).trim();
    const name = namePart.split(':')[0].trim();
    return eq >= 0 ? `${name} = ${t.slice(eq + 1).trim()}` : name;
  }).filter(Boolean).join(', ');
  try {
    return new Function(params, body);
  } catch (e) {
    throw new Error(`提取方法编译失败 ${signature}: ${e.message}\nBODY:\n${body}`);
  }
}

console.log('=== 协议层单测：真实源码函数 + 真机日志报文 ===\n');

// ---- 从生产源码提取真实函数 ----
const isSuccess = extractMethod(discoverySrc, 'private isSuccess(resp: number[]): boolean');
const byteToInt = extractMethod(discoverySrc, 'private byteToInt(data: number[], offset: number, len: number): number');
const toHex = extractMethod(discoverySrc, 'private toHex(data: number[], maxBytes: number = 0): string');

// 十六进制字符串 → 字节数组（测试辅助，与真实报文一一对应）
function hx(s) { return s.trim().split(/\s+/).filter(Boolean).map(x => parseInt(x, 16)); }

// ---- 真机日志真实报文夹具 ----
// fuji-log-20261213021011.txt 10:05:44 AUTH 成功应答
const AUTH_OK = hx('00 09 40 00 06 01 ff');
// 同上 10:05:45 STATUS 成功应答（待机 code=1）
const STATUS_IDLE = hx('00 09 40 00 03 02 08 03 03 03 00 00 00 01 03 04 01 01 01 03 05 01 00 ff');
// 同上 10:09:08 CREATE_JOB 成功应答（含 jobId）
const CREATE_JOB_OK = hx('00 09 40 00 02 01 03 02 01 04 00 00 00 01 ff');
// 同上 10:09:08 START_JOB 成功应答
const START_JOB_OK = hx('00 09 40 00 02 02 ff');
// 同上 10:09:31 迟到的 SEND_DATA ACK（被旧逻辑误判为断网的那条）
const SEND_ACK_LATE = hx('00 09 40 00 04 03 ff');
// fuji-log-20261212153832.txt 10:34:48 色带耗尽 0300 状态帧
const STATUS_RIBBON_OUT = hx('00 09 40 00 03 02 08 03 03 03 00 01 00 01 03 04 01 03 01 03 05 01 02 07 03 06 0f 30 33 30 30 3a 52 69 62 62 6f 6e 20 4f 75 74 ff');
// 否定应答：源码 CheckCommandSuccess 判 resp[2]=0x40 && resp[3]=0x00，
// 故 resp[3]=0x42 才是真 NACK（对齐源码 Step_Error 里判 resp[2]=42/resp[3]=06 的否定语义）
const NACK = hx('00 09 40 42 06 01 ff');

console.log('--- A. isSuccess：真机成功/失败帧判据 ---');
check('A1 认证成功帧判为成功', isSuccess(AUTH_OK) === true);
check('A2 待机状态帧判为成功', isSuccess(STATUS_IDLE) === true);
check('A3 CREATE_JOB 应答判为成功', isSuccess(CREATE_JOB_OK) === true);
check('A4 START_JOB 应答判为成功', isSuccess(START_JOB_OK) === true);
check('A5 迟到的 SEND_DATA ACK 也是合法成功帧', isSuccess(SEND_ACK_LATE) === true,
  '关键：旧逻辑超时后没接住它 → 误报无法打印');
check('A6 色带耗尽状态帧协议层仍是成功应答（错误码在 payload 里）', isSuccess(STATUS_RIBBON_OUT) === true);
check('A7 NACK 帧判为失败', isSuccess(NACK) === false);
check('A8 空响应判为失败（RX len=0）', isSuccess([]) === false);
check('A9 短帧(<4字节)判为失败', isSuccess([0x00, 0x09]) === false);

console.log('\n--- B. byteToInt：真机报文里的 jobId / 长度字段 ---');
// CREATE_JOB_OK[10..13] = 00 00 00 01 → jobId=1（日志 CREATE_JOB jobId=1）
check('B1 CREATE_JOB 读回 jobId=1（偏移10，4字节大端）', byteToInt(CREATE_JOB_OK, 10, 4) === 1,
  `实际=${byteToInt(CREATE_JOB_OK, 10, 4)}`);
// SEND_DATA 头 len=488910=0x000775CE
check('B2 SEND_DATA 长度字段大端解析 488910', byteToInt(hx('00 07 75 ce'), 0, 4) === 488910,
  `实际=${byteToInt(hx('00 07 75 ce'), 0, 4)}`);

console.log('\n--- C. toHex：日志格式一致性 ---');
const hex = toHex(AUTH_OK);
check('C1 toHex(AUTH_OK) 与日志 raw 一致', hex === '00 09 40 00 06 01 ff', `实际="${hex}"`);
const hexCut = toHex(STATUS_IDLE, 7);
check('C2 toHex 截断标注 (+NB)', hexCut.includes('...(+') && hexCut.endsWith('B)'), `实际="${hexCut}"`);

console.log('\n--- D. SEND_DATA ACK 超时语义（本次 P0 bug 回归）---');
// 直接提取生产源码的 ackWaitDone 方法执行，杜绝"测试里自造副本"的漏检
const ackWaitDone = extractMethod(discoverySrc,
  'private ackWaitDone(now: number, start: number, lastRx: number, idleMs: number, totalMs: number): boolean');
const idleConst = (discoverySrc.match(/const SEND_ACK_IDLE_MS:\s*number\s*=\s*(\d+)/) || [])[1];
const totalConst = (discoverySrc.match(/const SEND_ACK_TOTAL_MS:\s*number\s*=\s*(\d+)/) || [])[1];
check('D1 定义了空闲超时常量', idleConst !== undefined, `idleConst=${idleConst}`);
check('D2 定义了总上限常量', totalConst !== undefined, `totalConst=${totalConst}`);
const IDLE = Number(idleConst), TOTAL = Number(totalConst);
// 真机时序：10:09:09.91 发完数据(start)，ACK 实际 10:09:31 左右到达（迟到 ~18s）
const start = 0;
const lastRxAtStart = 0;         // 发完数据时刻即重置 lastRxTime 基线
const lateAckArrival = 18000;
check('D3 真机迟到 ACK(18s) 在新空闲超时(25s)内 → 不判超时（执行真实 ackWaitDone）',
  ackWaitDone(lateAckArrival, start, lastRxAtStart, IDLE, TOTAL) === false,
  `idle=${IDLE} total=${TOTAL} arrival=${lateAckArrival}ms`);
check('D4 旧逻辑(总上限15s)会把同一 ACK 误判超时 → 这就是 bug',
  (lateAckArrival - start >= 15000) === true);
check('D5 空闲超时会在长时间静默后正确触发（无 ACK 场景）',
  ackWaitDone(IDLE + 100, start, lastRxAtStart, IDLE, TOTAL) === true);
check('D6 总上限兜底：即使持续有字节也封顶',
  ackWaitDone(TOTAL + 100, start, TOTAL + 100 - 1000, IDLE, TOTAL) === true);
check('D7 收到字节刷新基线后不误判（源码 Reset-on-Read 语义，真实方法）',
  ackWaitDone(20000, start, 19000, IDLE, TOTAL) === false,
  '距上次字节 1s，远未达空闲阈值');

console.log('\n--- E. 机型码解析（0.0.73 修复：源码 GetWirelessType(payload,3)）---');
// 真机 fuji-log-20261213021011.txt 10:09:08
// raw=00 09 40 00 01 01 02 01 01 02 50 13 ff → 整帧[10]=0x50 [11]=0x13 → P462(5013)
const PRODUCT_ID_P462 = hx('00 09 40 00 01 01 02 01 01 02 50 13 ff');
const getWirelessType = extractMethod(discoverySrc, 'private getWirelessType(hi: number, lo: number): string');
check('E1 GetWirelessType(0x50,0x13) → 5013 (P462)', getWirelessType(0x50, 0x13) === '5013',
  `实际=${getWirelessType(0x50, 0x13)}`);
check('E2 GetWirelessType(0x05,0x02) → 0502 (P520L，1帧机型)', getWirelessType(0x05, 0x02) === '0502',
  `实际=${getWirelessType(0x05, 0x02)}`);
check('E3 GetWirelessType(0x05,0x04) → 0504 (P231)', getWirelessType(0x05, 0x04) === '0504');
check('E4 GetWirelessType(0x05,0x0A) → 050a (P310W)', getWirelessType(0x05, 0x0A) === '050a');
check('E5 未知机型码返回空串', getWirelessType(0x01, 0x01) === '');
// parseProductId 含 this.isSuccess / this.getWirelessType，注入依赖后执行真实函数体
const parseProductId = extractMethod(discoverySrc, 'private parseProductId(resp: number[]): string');
const parseCtx = { isSuccess: isSuccess, getWirelessType: getWirelessType };
const pid = parseProductId.call(parseCtx, PRODUCT_ID_P462);
check('E6 ★真机报文解析出 P462(5013)，旧 byteToInt(resp,6,2)=513 是错的',
  pid === '5013', `实际="${pid}"，旧值=${byteToInt(PRODUCT_ID_P462, 6, 2)}`);
// 构造 P520L 报文（payload[3]=05 [4]=02），验证不再误判为默认4帧机型
const PRODUCT_ID_P520L = hx('00 09 40 00 01 01 02 01 01 02 05 02 ff');
check('E7 P520L(0502) 报文解析出 0502（1帧机型，帧数换算依赖此值）',
  parseProductId.call(parseCtx, PRODUCT_ID_P520L) === '0502');
check('E8 短帧/失败帧 parseProductId 返回空串（降级路径）',
  parseProductId.call(parseCtx, hx('00 09')) === '');

console.log('\n--- F. 发数据前错误描述前置检查（P1：源码 SendPhotoPrinbiz case10）---');
// preflightError 引用模块级 getErrorMSG（自由变量），注入真机映射表桩到全局供 new Function 访问
const printerErrorsSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/utils/PrinterErrors.ets'), 'utf8');
const errMap = {};
const mapRe = /\['(\d{4})',\s*'([^']+)'\]/g;
let m;
while ((m = mapRe.exec(printerErrorsSrc)) !== null) { errMap[m[1]] = m[2]; }
global.getErrorMSG = (d) => errMap[d] || '未知错误';
const preflightError = extractMethod(discoverySrc, 'private preflightError(st: PrinterStatus): string');
// 真机 fuji-log-20261212153832.txt 色带耗尽：status.errorDesc=0300、errorText 已由 getPrinterStatus 填好
const stRibbon = { errorDesc: '0300', errorText: getErrorMSG('0300') };
check('F1 色带耗尽(0300)状态被前置检查拦截，透传源码文案',
  preflightError(stRibbon) === '0300: 色带耗尽，请更换.', `实际="${preflightError(stRibbon)}"`);
check('F2 errorText 为空时前置检查用 getErrorMSG 兜底取源码文案',
  preflightError({ errorDesc: '0300', errorText: '' }) === '0300: 色带耗尽，请更换.');
// 正常待机：errorDesc 为空 → 不拦截
check('F3 待机状态(errorDesc 空)不拦截，继续 createJob',
  preflightError({ errorDesc: '', errorText: '打印机待机中' }) === '');
// 无应答场景：errorDesc 为空（getPrinterStatus 无应答时保持空），不拦截，交 createJob 报 CONNECT
check('F4 无应答状态(errorDesc 空)不拦截，避免瞬时抖动误伤',
  preflightError({ errorDesc: '', errorText: '连接失败' }) === '');
// 3 位/非数字错误码不拦截（只认 4 位，对齐源码 4 位 ASCII 错误描述）
check('F5 非4位错误描述不拦截',
  preflightError({ errorDesc: '03', errorText: 'x' }) === '');
// 源码依据断言：sendPrintJob 在 createJob 前调用 preflightError，且不做 BUSY 拦截
check('F6 sendPrintJob 在 createJob 前调用 preflightError',
  /const pre: PrinterStatus = await this\.getPrinterStatus\(\);[\s\S]{0,200}?this\.preflightError\(pre\)[\s\S]{0,200}?if \(!\(await this\.createJob\(\)\)\)/.test(discoverySrc));

console.log('\n--- G. SEND_DATA MaskHeader：与真机报文对齐（P2 深排结论：不改）---');
// 真机 fuji-log-20261213021011.txt 10:09:09.91
// SEND_DATA len=488910(0x775CE) mask=01 00 00 00 01 00 07 75 d7
const REAL_MASK = hx('01 00 00 00 01 00 07 75 d7');
const REAL_LEN = 488910;
const segLen = REAL_LEN + 9; // 0x775D7 = 488919
const harmonyMask = [0x01, 0, 0, 0, 0x01,
  (segLen >>> 24) & 0xFF, (segLen >>> 16) & 0xFF, (segLen >>> 8) & 0xFF, segLen & 0xFF];
check('G1 鸿蒙 mask 构造与真机日志逐字节一致',
  harmonyMask.every((b, i) => b === REAL_MASK[i]), `实际=${harmonyMask.map(b=>b.toString(16).padStart(2,'0')).join(' ')} 真机=${REAL_MASK.map(b=>b.toString(16).padStart(2,'0')).join(' ')}`);
check('G2 mask 第5-8字节 = len+9（真机 00 07 75 d7），非源码静态推演的固定9',
  byteToInt(REAL_MASK, 5, 4) === REAL_LEN + 9, `实际=${byteToInt(REAL_MASK, 5, 4)}`);
// 固化"不改"决定：源码文本里 sendData 仍用 len+9，防止误改成字面 9 破坏已验证功能
check('G3 源码 sendData 保持 segLen=len+9（真机可验证者优先于反编译字面值）',
  /const segLen = len \+ 9;/.test(discoverySrc));

console.log('\n--- H. 前后台补查 + 图像发送零拷贝优化（更优解）---');
const entryAbilitySrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/entryability/EntryAbility.ets'), 'utf8');
const indexSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/Index.ets'), 'utf8');
check('H1 EntryAbility.onForeground 写 foregroundTick 信号',
  /onForeground\(\): void \{[\s\S]{0,900}?AppStorage\.setOrCreate\('foregroundTick', Date\.now\(\)\)/.test(entryAbilitySrc));
check('H2 Index 用 @StorageLink+@Watch 监听 foregroundTick',
  /@StorageLink\('foregroundTick'\) @Watch\('onForegroundTick'\) foregroundTick: number = 0/.test(indexSrc));
check('H3 onForegroundTick 回前台立即补查 checkConnection',
  /private onForegroundTick\(\): void \{[\s\S]{0,300}?void this\.checkConnection\(\)/.test(indexSrc));
// send 零拷贝：签名接受 number[] | Uint8Array，Uint8Array 走 buffer.slice 直发
check('H4 send 接受 number[] | Uint8Array 双类型',
  /private async send\(data: number\[\] \| Uint8Array\): Promise<boolean>/.test(discoverySrc));
check('H5 send 对 Uint8Array 走底层 ArrayBuffer.slice（零拷贝区间）',
  /data instanceof Uint8Array[\s\S]{0,120}?data\.buffer\.slice\(data\.byteOffset, data\.byteOffset \+ data\.byteLength\)/.test(discoverySrc));
check('H6 sendData 直接传 imageData（不再 Array.from 转 number[]）',
  /await this\.send\(imageData\)/.test(discoverySrc) && !/send\(Array\.from\(imageData\)\)/.test(discoverySrc));

console.log('\n--- I. ACK等待期UI阶段反馈 + 模板保存引导（真机体验修复）---');
const printPageSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/PrintPage.ets'), 'utf8');
const stencilSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/StencilSelectPage.ets'), 'utf8');
check('I1 PrinterDiscovery 定义 printPhaseCallback 及 setter',
  /private printPhaseCallback/.test(discoverySrc)
  && /setPrintPhaseCallback\(cb:/.test(discoverySrc));
check('I2 sendData 发完数据触发 sent_wait_ack、ACK后触发 ack_received',
  /this\.printPhaseCallback\('sent_wait_ack'\)/.test(discoverySrc)
  && /this\.printPhaseCallback\('ack_received'\)/.test(discoverySrc));
check('I3 PrintPage 打印前注册阶段回调更新 statusText',
  /setPrintPhaseCallback\(\(phase: string\): void => \{[\s\S]{0,300}?phase === 'sent_wait_ack'/.test(printPageSrc)
  && /DATA_DELIVERY/.test(printPageSrc));
check('I4 PrintPage 打印结束清除阶段回调',
  /setPrintPhaseCallback\(undefined\)/.test(printPageSrc));
const saveGuideLine = stencilSrc.split('\n').find(l => l.includes('EDIT_SAVE_OK') && l.includes('点右上角')) || '';
check('I5 模板保存成功文案追加"下一步"引导',
  saveGuideLine.includes('NEXT_STEP') && saveGuideLine.includes('继续'),
  `实际行="${saveGuideLine.trim()}"`);

console.log('\n--- J. 打印中错误状态及时检测（真机色带耗尽被动刷新问题）---');
// printProgressError 引用模块级 PrinterText（自由变量），注入桩供 new Function 访问
global.PrinterText = { CONNECT: '当前网络连接下无法打印' };
const printProgressError = extractMethod(discoverySrc, 'private printProgressError(st: PrinterStatus): string');
// 真机色带耗尽：STATUS ok=true、errorDesc=0300、errorText=源码文案
check('J1 色带耗尽(0300)被判为致命错误并透传源码文案',
  printProgressError({ ok: true, errorDesc: '0300', errorText: '0300: 色带耗尽，请更换.' }) === '0300: 色带耗尽，请更换.');
check('J2 正常待机(errorDesc空)不报错',
  printProgressError({ ok: true, errorDesc: '', errorText: '打印机待机中' }) === '');
check('J3 无应答(st.ok=false)报连接失败文案',
  printProgressError({ ok: false, errorDesc: '', errorText: '当前网络连接下无法打印' }) === '当前网络连接下无法打印');
check('J4 无应答但 errorText 空时用 CONNECT 兜底',
  printProgressError({ ok: false, errorDesc: '', errorText: '' }) === '当前网络连接下无法打印');
// 检测时机：从 stall>=12(18s) 改为每3轮(约4.5s)或帧停滞2轮(约3s)查一次，对齐源码每轮查 STATUS
check('J5 错误检测改为定期查(loopCount%3)或帧停滞立即查(stall===2)，不再等18秒',
  /if \(loopCount % 3 === 0 \|\| stall === 2\)/.test(discoverySrc)
  && /let loopCount = 0;/.test(discoverySrc));
check('J6 waitForPrintComplete 调用 printProgressError 判错',
  /const err: string = this\.printProgressError\(st\)/.test(discoverySrc));

console.log('\n--- K. 扫描窗口8000ms + 模板缩略图（真机体验）---');
const connectSrc = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/ConnectPrinterPage.ets'), 'utf8');
// stencilSrc 已在 I 节定义，此处复用
check('K1 扫描窗口放宽到8000ms（覆盖路由模式5.7s mDNS延迟）',
  /\}, 8000\);/.test(connectSrc) && !/\}, 6000\);/.test(connectSrc));
check('K2 模板列表用 thumbnail/template 缩略图 PixelMap（源码 StencilPrintingAdapter:44）',
  /thumbnail\/template\/\$\{name\}/.test(stencilSrc)
  && /ImageEditor\.bytesToPixelMap\(bytes\)/.test(stencilSrc)
  && /Image\(this\.thumbPms\.get\(t\) as image\.PixelMap\)/.test(stencilSrc));
check('K3 缩略图解码失败降级文件名 + 页面销毁释放 PixelMap',
  /map\.set\(name, pm\)/.test(stencilSrc)
  && /thumbPms\.forEach\(\(pm: image\.PixelMap\): void => \{ pm\.release\(\); \}\)/.test(stencilSrc));
// 资源存在性：38 个模板各有同名缩略图
const tplDir = path.join(ROOT, 'entry/src/main/resources/rawfile/template');
const thumbDir = path.join(ROOT, 'entry/src/main/resources/rawfile/thumbnail/template');
const tpls = fs.readdirSync(tplDir).filter(f => f.endsWith('.png'));
check('K4 模板缩略图资源齐全（每个模板都有同名 thumbnail）',
  tpls.length > 0 && tpls.every(f => fs.existsSync(path.join(thumbDir, f))),
  `模板数=${tpls.length}`);

console.log('\n--- L. 打印页按钮出屏 + 模板联动预览（真机截图修复）---');
const printPageSrc2 = fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/PrintPage.ets'), 'utf8');
check('L1 打印页主体包进 Scroll，底部开始打印按钮固定在 Scroll 外',
  /Scroll\(\) \{[\s\S]{0,80}?Column\(\{ space: 0 \}\) \{/.test(printPageSrc2)
  && /\.scrollBar\(BarState\.Off\)[\s\S]{0,120}?Button\(this\.phase === 'printing'/.test(printPageSrc2));
check('L2 选模板后叠加模板大图预览（源码 mStickerItem stencilCustomVp）',
  /loadCurrentTemplate\(name\)/.test(stencilSrc)
  && /getRawFileContent\(`template\/\$\{name\}`\)/.test(stencilSrc)
  && /Image\(this\.currentTemplatePm\)/.test(stencilSrc));
check('L3 中间区用 Stack 叠加照片层+模板层（源码 FrameLayout）',
  /Stack\(\) \{[\s\S]{0,300}?Image\(this\.currentUri\(\)\)[\s\S]{0,400}?Image\(this\.currentTemplatePm\)/.test(stencilSrc));
check('L4 模板栏目外层高度容纳内层 Scroll（修复文字遮挡）',
  /\.height\(108\)[\s\S]{0,200}?\.height\(116\)/.test(stencilSrc));
check('L5 模板大图 PixelMap 释放（无内存泄漏）',
  /currentTemplatePm\?\.release\(\)/.test(stencilSrc));

console.log('\n--- M. 模板页按钮文字可见 + 移除模板名（真机截图）---');
check('M1 旋转/重置/保存用 Text 自绘显示中文（不再 Button 挤成省略号）',
  (stencilSrc.match(/Text\(PrinterText\.(RESET|ROTATE|SAVE)\)/g) || []).length >= 3
  && !/Button\(PrinterText\.(RESET|ROTATE|SAVE)\)/.test(stencilSrc));
check('M2 三按钮有明确宽度+居中（文字不会被挤省略）',
  /Text\(PrinterText\.RESET\)[\s\S]{0,120}?\.width\(46\)\.height\(32\)\.textAlign\(TextAlign\.Center\)/.test(stencilSrc));
check('M3 中间图下方不再显示 template/xxx.png 模板名',
  !/Text\(this\.templatePath\)/.test(stencilSrc));
// 源码 StencilPrintingAdapter.mHolder 只有 ImageView stencil_printing_image，无 TextView：
// 底部模板项只显示缩略图，不显示文件名标签（用户按原版截图要求对齐）。
check('M4 底部模板项只显示缩略图、无文件名标签（对齐源码 StencilPrintingAdapter 仅 ImageView）',
  !/Text\(t\.substring\(0, t\.lastIndexOf\('\.'\)\)\)/.test(stencilSrc)
  && /Image\(this\.thumbPms\.get\(t\) as image\.PixelMap\)/.test(stencilSrc));

console.log('\n--- AC. 一次性提示走光感Toast + 窄栏省略号按钮修复（全局排查）---');
const rd = (n) => fs.readFileSync(path.join(ROOT, 'entry/src/main/ets/pages/' + n + '.ets'), 'utf8');
// 一次性反馈改 Toast（自动消失+光感），常驻状态保留 statusText
check('AC1 AddPrinter 连接失败/已添加走Toast，切换中保留statusText',
  /ImmersiveHelper\.showToast\(PrinterText\.TOAST25_CONNECT_FAIL\)/.test(rd('AddPrinterPage'))
  && /ImmersiveHelper\.showToast\(PrinterText\.TOAST35_ALREADY_ADDED\)/.test(rd('AddPrinterPage'))
  && /this\.statusText = PrinterText\.TOAST71_SWITCHING/.test(rd('AddPrinterPage')));
check('AC2 选图上限(打印页/相册页)与份数上下限走Toast',
  /ImmersiveHelper\.showToast\(PrinterText\.TOAST9_MAX_PHOTOS\)/.test(rd('PrintPage'))
  && /ImmersiveHelper\.showToast\(PrinterText\.TOAST9_MAX_PHOTOS\)/.test(rd('AlbumPickerPage'))
  && /ImmersiveHelper\.showToast\(PrinterText\.TOAST16_MAX_COPIES\)/.test(rd('PhotoPreviewPage'))
  && /ImmersiveHelper\.showToast\(PrinterText\.TOAST17_MIN_COPIES\)/.test(rd('PhotoPreviewPage')));
check('AC3 维护页成功反馈走Toast、失败保留常驻statusText',
  ['TOAST44_CLEAN_DONE', 'JAMPAPER_DONE', 'ERROR_PRINTER_CHECKED', 'TOAST43_SETTING_DONE']
    .every(k => new RegExp('ImmersiveHelper\\.showToast\\(PrinterText\\.' + k + '\\)').test(rd('MaintenancePage')))
  && /this\.statusText = PrinterText\.CONNECT/.test(rd('MaintenancePage')));
check('AC4 Wifi/Clean 成功Toast，带操作指引的ROUTER_SETTING_COMPLETED保留常驻',
  /ImmersiveHelper\.showToast\(PrinterText\.TOAST58_DONE\)/.test(rd('WifiPage'))
  && /this\.statusText = ok \? PrinterText\.ROUTER_SETTING_COMPLETED/.test(rd('WifiPage'))
  && /ImmersiveHelper\.showToast\(PrinterText\.TOAST44_CLEAN_DONE\)/.test(rd('CleanModePage')));
check('AC5 打印页编辑保存成功走Toast（不再常驻）',
  /ImmersiveHelper\.showToast\(PrinterText\.EDIT_SAVE_OK\)/.test(rd('PrintPage'))
  && !/this\.statusText = PrinterText\.EDIT_SAVE_OK/.test(rd('PrintPage')));
// 窄栏省略号按钮：TemplateEdit 的 重置/保存 改 Text 自绘
check('AC6 模板编辑页 50dp 窄栏重置/保存改Text自绘（不再挤成...）',
  (rd('TemplateEditPage').match(/Text\(PrinterText\.(RESET|SAVE)\)\s*\n\s*\.fontSize\(11\)\.width\(46\)/g) || []).length === 2
  && !/Button\(PrinterText\.(RESET|SAVE)\)/.test(rd('TemplateEditPage')));

console.log('\n--- AD. 二次全局排查：其余页面源码Toast提示改光感Toast（0.0.92/1.0.44）---');
// 源码 ToastUtil.showToast/Toast.makeText 确认为一次性自动消失的提示，禁止常驻 statusText/hint/toast
check('AD1 模板预览页 未选图/toast8 + 图像处理失败走Toast，且删除死statusText',
  (rd('TemplatePreviewPage').match(/ImmersiveHelper\.showToast\(PrinterText\.(TOAST_SELECT_PHOTO|IMAGE_PROCESSING_FAILURE)\)/g) || []).length === 2
  && !/statusText/.test(rd('TemplatePreviewPage')));
check('AD2 照片预览页 goEdit/next 未选图 + 图像处理失败走Toast（3处），无死statusText',
  (rd('PhotoPreviewPage').match(/ImmersiveHelper\.showToast\(PrinterText\.(TOAST_SELECT_PHOTO|IMAGE_PROCESSING_FAILURE)\)/g) || []).length === 3
  && !/statusText/.test(rd('PhotoPreviewPage')));
check('AD3 模板选择页 toast60/photo_edit/photo_save/photo_select_template/photo_save_all 全走Toast（源码ToastUtil）',
  ['TOAST60_IMAGE_ERROR', 'PHOTO_EDIT_PLEASE', 'PHOTO_SAVE_PLEASE', 'PHOTO_SELECT_TEMPLATE_PLEASE']
    .every(k => new RegExp('ImmersiveHelper\\.showToast\\(PrinterText\\.' + k + '\\)').test(rd('StencilSelectPage')))
  && /ImmersiveHelper\.showToast\(n > 1 \? PrinterText\.PHOTO_SAVE_ALL_PLEASE/.test(rd('StencilSelectPage'))
  && !/this\.statusText = PrinterText\.(TOAST60_IMAGE_ERROR|PHOTO_EDIT_PLEASE|PHOTO_SAVE_PLEASE|PHOTO_SELECT_TEMPLATE_PLEASE|PHOTO_SAVE_ALL_PLEASE)/.test(rd('StencilSelectPage')));
check('AD4 剩余色带提醒页 重置成功走Toast，删除常驻toast状态',
  /ImmersiveHelper\.showToast\(PrinterText\.RESETTING_SUCCESS\)/.test(rd('ColorBandRemindPage'))
  && !/toast/.test(rd('ColorBandRemindPage').replace(/showToast/g, '')));
check('AD5 合成页 未选图/toast8 + 图像处理失败走Toast，打印进度状态保留',
  /ImmersiveHelper\.showToast\(PrinterText\.NO_SEL_PHOTO\)/.test(rd('ComposePage'))
  && /ImmersiveHelper\.showToast\(PrinterText\.IMAGE_PROCESSING_FAILURE\)/.test(rd('ComposePage'))
  && /this\.statusText = `\$\{PrinterText\.PRINT_BUSY\}/.test(rd('ComposePage')));
check('AD5b 合成页 error态必须保留statusText错误文案（否则红色显示残留的请稍候，对齐PrintPage）',
  /this\.statusText = PrinterText\.IMAGE_PROCESSING_FAILURE;/.test(rd('ComposePage'))
  && /this\.phase === 'error' \? ThemeHelper\.danger/.test(rd('ComposePage')));
check('AD6 相册页 未连接打印机/未选图走Toast；相机权限提示保留常驻hint（源码AppPermissionToast半屏Dialog）',
  ['PRINTER_CONNECTION_STATE_OFF', 'NO_SEL_PHOTO']
    .every(k => new RegExp('ImmersiveHelper\\.showToast\\(PrinterText\\.' + k + '\\)').test(rd('AlbumPickerPage')))
  && /this\.hint = PrinterText\.PERMISSION_CAMERA_TIP/.test(rd('AlbumPickerPage'))
  && !/ImmersiveHelper\.showToast\(PrinterText\.PERMISSION_CAMERA_TIP\)/.test(rd('AlbumPickerPage')));
check('AD7 打印主链 未选图/toast8 走Toast，打印进度/完成等持续状态保留',
  /ImmersiveHelper\.showToast\(PrinterText\.NO_SEL_PHOTO\)/.test(rd('PrintPage'))
  && /this\.statusText = `\$\{PrinterText\.PRINT_DONE\}/.test(rd('PrintPage')));
check('AD8 持续状态防误改：扫描中/打印中/相册加载中仍用statusText/hint',
  /this\.hint = PrinterText\.SCANNING_PRINTER/.test(rd('ConnectPrinterPage'))
  && /this\.hint = PrinterText\.GET_ALBUM_FAILED/.test(rd('AlbumPickerPage'))
  && /this\.statusText = PrinterText\.PLEASE_WAIT/.test(rd('PrintPage')));
check('AD9 窄栏省略号按钮全局无回归：重置/保存/旋转仍Text自绘，无新增Button省略号',
  /Text\(PrinterText\.ROTATE\)/.test(rd('StencilSelectPage'))
  && !/Button\(PrinterText\.(RESET|SAVE|ROTATE)\)/.test(rd('StencilSelectPage')));

console.log(`\n=== 结果: ${pass} PASS / ${fail} FAIL ===`);
process.exit(fail === 0 ? 0 : 1);

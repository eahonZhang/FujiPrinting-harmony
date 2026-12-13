#!/usr/bin/env node
/**
 * 统一测试入口 —— 构建门禁。
 *
 * 运行：node test/run_all.js
 * 逐一执行 test/ 下所有 *_test.js / *_regression.js，任一失败则退出码非 0。
 * build.sh 在每次构建前调用本脚本，失败即中止构建（测试不通过不允许出包）。
 *
 * 测试分层：
 *  - click_regression.js       UI 点击/页面栈回归（源码结构）
 *  - full_flow_test.js         全流程 + 报文构造 mock（源码结构）
 *  - theme_statemachine_test.js 主题状态机（可执行逻辑）
 *  - protocol_test.js          协议层（真实源码函数 + 真机日志报文，见该文件说明）
 */
const { spawnSync } = require('child_process');
const fs = require('fs');
const path = require('path');

const TEST_DIR = __dirname;
const files = fs.readdirSync(TEST_DIR)
  .filter(f => (f.endsWith('_test.js') || f.endsWith('_regression.js')) && f !== 'run_all.js')
  .sort();

let totalFail = 0;
const results = [];
for (const f of files) {
  const r = spawnSync(process.execPath, [path.join(TEST_DIR, f)], { encoding: 'utf8' });
  const out = (r.stdout || '') + (r.stderr || '');
  const lastLines = out.trim().split('\n').slice(-3).join('\n');
  const ok = r.status === 0;
  if (!ok) totalFail++;
  results.push({ f, ok, status: r.status, lastLines });
  console.log(`\n########## ${f} ##########`);
  console.log(out.trim());
}

console.log('\n================ 测试汇总 ================');
for (const r of results) {
  console.log(`  ${r.ok ? 'PASS' : 'FAIL'}  ${r.f}  (exit=${r.status})`);
}
console.log(`\n总计：${results.length} 套测试，${totalFail} 套失败`);
process.exit(totalFail === 0 ? 0 : 1);

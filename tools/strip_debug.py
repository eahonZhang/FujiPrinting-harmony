#!/usr/bin/env python3
"""把源码树裁剪成『正式包（无 debug）』变体。

用法: strip_debug.py <ets源目录>
原地修改该目录下的 .ets 文件（调用方应先备份，构建后还原）：
  1) 删除所有单行的 DebugLog.log(...) / DebugLog.section(...) 调用语句；
  2) 删除 // #debug-ui-begin ... // #debug-ui-end 之间的设置页调试 UI 块；
  3) 将 utils/DebugLog.ets 整体替换为 tools/DebugLog.release.ets 的空实现。

日志调用均为单行（构建前校验），因此按行处理是安全的。
"""
import os
import re
import sys

CALL_RE = re.compile(r'^\s*DebugLog\.(log|section)\s*\(')
UI_BEGIN = '// #debug-ui-begin'
UI_END = '// #debug-ui-end'


def strip_calls(text: str) -> str:
    out = []
    for line in text.splitlines(keepends=True):
        if CALL_RE.match(line):
            stripped = line.rstrip()
            if not (stripped.endswith(');') or stripped.endswith(')')):
                raise SystemExit(f'跨行日志调用，无法安全剥离: {line!r}')
            continue
        out.append(line)
    return ''.join(out)


def strip_debug_ui(text: str) -> str:
    out = []
    skipping = False
    for line in text.splitlines(keepends=True):
        if UI_BEGIN in line:
            skipping = True
            continue
        if UI_END in line:
            skipping = False
            continue
        if skipping:
            continue
        out.append(line)
    return ''.join(out)


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit('usage: strip_debug.py <ets_dir>')
    ets_dir = os.path.abspath(sys.argv[1])
    # ets_dir = <root>/entry/src/main/ets → 项目根为其上四级
    root_dir = os.path.abspath(os.path.join(ets_dir, '..', '..', '..', '..'))
    release_impl = os.path.join(root_dir, 'tools', 'DebugLog.release.ets')
    if not os.path.isfile(release_impl):
        raise SystemExit(f'缺空实现模板: {release_impl}')

    count_calls = 0
    count_ui = 0
    for dp, _, files in os.walk(ets_dir):
        for fn in files:
            if not fn.endswith('.ets'):
                continue
            path = os.path.join(dp, fn)
            with open(path, encoding='utf-8') as f:
                text = f.read()
            before = text
            text = strip_calls(text)
            text = strip_debug_ui(text)
            if fn == 'DebugLog.ets':
                with open(release_impl, encoding='utf-8') as f:
                    text = f.read()
            if text != before:
                with open(path, 'w', encoding='utf-8') as f:
                    f.write(text)
                count_calls += before.count('DebugLog.log(') + before.count('DebugLog.section(')
                if UI_BEGIN in before:
                    count_ui += 1
    print(f'[strip_debug] 剥离日志调用约 {count_calls} 处, 调试UI块 {count_ui} 处')


if __name__ == '__main__':
    main()

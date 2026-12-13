import { ThemeHelper } from './ThemeHelper';
import { DebugLog } from './DebugLog';
import { LightStyle } from './LightStyle';

/**
 * 底部滚轮选择器封装（参考 legado3-harmony 的「图片缓存」下半部分下拉框）。
 * 用系统 TextPickerDialog，天然从屏幕下半部分弹出、选中项居中高亮，
 * 并按当前深浅色主题设置文字颜色，避免白底黑字与暗色页面割裂。
 */
export class PickerHelper {
  /**
   * 显示底部滚轮单选。
   * @param title   弹窗标题（如「照片增加日期设置」）
   * @param items   候选项文本
   * @param selected 当前选中下标
   * @param dark    当前是否深色主题
   * @param onAccept 确定回调，返回选中的下标
   */
  static showSingle(title: string, items: string[], selected: number, dark: boolean,
    onAccept: (index: number) => void): void {
    const normal: PickerTextStyle = { color: ThemeHelper.textPrimary(dark), font: { size: 16 } };
    const selectedStyle: PickerTextStyle = { color: ThemeHelper.accent(dark), font: { size: 18, weight: FontWeight.Medium } };
    const disappear: PickerTextStyle = { color: ThemeHelper.textHint(dark), font: { size: 14 } };
    // 用户点「确定」时暂存解析出的下标；真正的业务写入推迟到 onDidDisappear（弹窗完全消失后），
    // 避开弹窗关闭动画期间旧帧把新值读走导致「选了没变」。点「取消」则清空，不写入。
    let pending: number = -1;
    // 光感背景：系统滚轮弹框按光感强度分级模糊（weak=NONE 纯色、adaptive=Thin、balanced=Regular、high=Thick）。
    // 对齐 qingye-reader systemSurfaceBackgroundColor 的防 bug 要点：
    // - 非 weak 档用模糊材质，不设 backgroundColor（SDK 约束 blur 非 NONE 时不可同设背景色，否则颜色异常）；
    // - weak 档无模糊，补实色主题底色保护文字可读性，避免露出背后内容看不清。
    const weakBg: string = LightStyle.dialogSurfaceColor(LightStyle.levelNow(), dark);
    const options: TextPickerDialogOptions = {
      range: items,
      selected: selected < 0 ? 0 : selected,
      canLoop: false,
      alignment: DialogAlignment.Bottom,
      backgroundBlurStyle: LightStyle.dialogBlur(),
      selectedTextStyle: selectedStyle,
      textStyle: normal,
      disappearTextStyle: disappear,
      onAccept: (value: TextPickerResult) => {
        pending = PickerHelper.resolveIndex(value.index, selected, items.length);
        DebugLog.log('PickerHelper', `${title}: onAccept index=${JSON.stringify(value.index)} → pending=${pending}`);
      },
      onCancel: () => {
        DebugLog.log('PickerHelper', `${title}: onCancel，不写入`);
      },
      onDidDisappear: () => {
        if (pending >= 0) {
          DebugLog.log('PickerHelper', `${title}: onDidDisappear 提交 pending=${pending}`);
          const committed: number = pending;
          pending = -1;
          onAccept(committed);
        }
      }
    };
    // weak 档才设实色背景；非 weak 档保持 backgroundColor 未设置，避免与 blur 冲突。
    if (weakBg.length > 0) {
      options.backgroundColor = weakBg;
    }
    TextPickerDialog.show(options);
  }

  /**
   * TextPickerResult.index 的 SDK 类型是 number | number[]：
   * 单列滚轮在部分机型/系统版本上会返回数组 [n]，旧逻辑 typeof==='number' 判断失败后
   * 回退到 selected（旧值），导致「选了没变」。这里统一兼容两种形态。
   */
  private static resolveIndex(raw: number | number[], fallback: number, size: number): number {
    let idx: number = -1;
    if (typeof raw === 'number') {
      idx = raw;
    } else if (Array.isArray(raw) && raw.length > 0) {
      idx = raw[0];
    }
    if (idx < 0 || idx >= size) {
      DebugLog.log('PickerHelper', `resolveIndex 越界 idx=${idx} size=${size}，回退 ${fallback}`);
      idx = fallback;
    }
    return idx;
  }
}

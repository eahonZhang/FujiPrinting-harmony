import { ThemeHelper } from './ThemeHelper';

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
    TextPickerDialog.show({
      range: items,
      selected: selected < 0 ? 0 : selected,
      canLoop: false,
      alignment: DialogAlignment.Bottom,
      selectedTextStyle: selectedStyle,
      textStyle: normal,
      disappearTextStyle: disappear,
      onAccept: (value: TextPickerResult) => {
        const picked: number = typeof value.index === 'number' ? value.index : selected;
        onAccept(picked);
      }
    });
  }
}

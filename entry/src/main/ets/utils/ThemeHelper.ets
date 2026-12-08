/**
 * 主题运行时：浅色 / 深色 / 跟随系统。
 * - themeMode 存于 AppStorage（'light' | 'dark' | 'system'），默认 'system'
 * - systemDark 由 EntryAbility.onConfigurationUpdate 写入（系统当前深浅色）
 * 所有页面通过 isDark(themeMode, systemDark) 计算实际配色，保证跟随系统实时生效。
 */
export class ThemeHelper {
  static readonly MODE_LIGHT: string = 'light';
  static readonly MODE_DARK: string = 'dark';
  static readonly MODE_SYSTEM: string = 'system';

  /** 计算实际是否深色：显式模式优先，否则跟随系统 */
  static isDark(mode: string, systemDark: boolean): boolean {
    if (mode === ThemeHelper.MODE_DARK) {
      return true;
    }
    if (mode === ThemeHelper.MODE_LIGHT) {
      return false;
    }
    return systemDark;
  }

  static pageBg(dark: boolean): string {
    return dark ? '#121212' : '#FFFFFF';
  }

  static cardBg(dark: boolean): string {
    return dark ? '#1E1E1E' : '#FFFFFF';
  }

  static subtleBg(dark: boolean): string {
    return dark ? '#262626' : '#F7F7F7';
  }

  static textPrimary(dark: boolean): string {
    return dark ? '#EDEDED' : '#1A1A1A';
  }

  static textSecondary(dark: boolean): string {
    return dark ? '#A8A8A8' : '#666666';
  }

  static textHint(dark: boolean): string {
    return dark ? '#757575' : '#AAAAAA';
  }

  static divider(dark: boolean): string {
    return dark ? '#333333' : '#EEEEEE';
  }

  static accent(dark: boolean): string {
    return dark ? '#FF5A67' : '#E60012';
  }

  static accentSoftBg(dark: boolean): string {
    return dark ? '#3A1518' : '#FFF2F2';
  }

  /** 成功/完成态文字（打印完成） */
  static success(dark: boolean): string {
    return dark ? '#66BB6A' : '#2E7D32';
  }

  /** 失败/错误态文字（打印中断） */
  static danger(dark: boolean): string {
    return dark ? '#FF6B6B' : '#D32F2F';
  }

  /** 次要按钮/未选中 Chip 背景 */
  static chipBg(dark: boolean): string {
    return dark ? '#2C2C2C' : '#F2F2F2';
  }

  /** 选中态边框/背景（机型卡片等需要明显反馈的地方） */
  static selectedBorder(dark: boolean): string {
    return dark ? '#FF5A67' : '#E60012';
  }

  static selectedBg(dark: boolean): string {
    return dark ? '#2A1618' : '#FFF6F6';
  }
}

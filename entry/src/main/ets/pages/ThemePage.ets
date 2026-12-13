import { ThemeHelper } from '../utils/ThemeHelper';
import { ThemeStore } from '../utils/ThemeStore';
import { common } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { NavBar } from '../components/NavBar';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/** 主题设置：浅色 / 深色 / 跟随系统，默认跟随系统 */
@Component
export struct ThemePage {
  // 装饰器 key 必须用字符串字面量（对齐 legado3-harmony Settings.ets），不用常量表达式
  @StorageLink('appThemeMode') themeMode: string = 'system';
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  // ThemeStore 切换主题 / 系统配置变化时写此 key，@StorageLink 触发本页立即重绘。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'profile';

  @Builder
  ThemeOption(label: string, sub: string, mode: string, icon: string) {
    Row({ space: 12 }) {
      Text(icon).fontSize(22).fontColor(ThemeHelper.textSecondary(this.dark))
        .width(32).textAlign(TextAlign.Center)
      Column({ space: 3 }) {
        Text(label).fontSize(15).fontColor(ThemeHelper.textPrimary(this.dark))
        Text(sub).fontSize(12).fontColor(ThemeHelper.textHint(this.dark))
      }
      .alignItems(HorizontalAlign.Start)
      .layoutWeight(1)
      if (this.themeMode === mode) {
        Text('✓').fontSize(18).fontColor(ThemeHelper.accent(this.dark))
      }
    }
    .width('100%')
    .padding({ top: 14, bottom: 14, left: 8, right: 8 })
    .backgroundColor(this.themeMode === mode ? ThemeHelper.selectedBg(this.dark) : ThemeHelper.cardBg(this.dark))
    .border({
      width: this.themeMode === mode ? 1.5 : 0,
      color: ThemeHelper.selectedBorder(this.dark)
    })
    .borderRadius(10)
    .margin({ bottom: 10 })
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => {
      const ctx = getContext(this) as common.UIAbilityContext;
      const normalized: string = ThemeStore.normalizeMode(mode);
      // 单一入口：与 EntryAbility 完全共用 ThemeStore.applyThemeColorMode，
      // 内部对 appDarkMode 一律 setOrCreate（set 对未创建 key 静默失败，是历史故障根因）。
      // 跟随系统时的深色判定也统一走 systemIsDark(config)（config 未定再用 resourceManager 兜底）。
      const appliedDark: boolean = ThemeStore.applyThemeColorMode(ctx, normalized, ctx.config);
      this.themeMode = normalized;
      AppStorage.setOrCreate('appThemeMode', normalized);
      ThemeStore.save(ctx, normalized);
      this.dark = appliedDark;
      AppStorage.setOrCreate('appDarkMode', appliedDark);
      this.themeTick += 1;
      // 同步系统栏（状态栏/导航栏图标与颜色跟随主题，消除割裂）
      ThemeStore.syncSystemBars(this.dark);
      hilog.info(0x0000, 'ThemePage', 'applyThemeMode: mode=%{public}s dark=%{public}s',
        normalized, this.dark ? 'true' : 'false');
    })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({ title: '主题', dark: this.dark, fontSize: 18, onBack: () => {
        this.currentPage = 'profile';
      } })
      .width('100%')
      .height(52)

      Text('选择应用外观模式')
        .fontSize(13).fontColor(ThemeHelper.textHint(this.dark))
        .alignSelf(ItemAlign.Start)
        .margin({ left: 20, top: 8, bottom: 14 })

      Column() {
        this.ThemeOption('跟随系统', '自动匹配系统的浅色/深色设置（推荐）', 'system', '◐')
        this.ThemeOption('浅色', '始终使用浅色主题', 'light', '☀')
        this.ThemeOption('深色', '始终使用深色主题', 'dark', '☾')
      }
      .width('calc(100% - 32vp)')
      .padding({ left: 14, right: 14, top: 8, bottom: 8 })
      .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
      .backdropBlur(LightStyle.blurRadius(this.lightLevel))
      .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
      .borderRadius(20)
      .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 8 })
      .margin({ left: 16, right: 16, top: 4 })

    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`theme_v${this.themeTick}`) // themeTick 变化强制重建整棵子树（对齐 legado3-harmony 的 renderBranch）
  }
}

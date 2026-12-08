import { FujiLogo, PrinciaoLogo } from '../components/BrandLogo';
import { ModeIcon } from '../components/PrintModeIcon';
import { ThemeHelper } from '../utils/ThemeHelper';

/**
 * 功能主页：还原安卓版第二屏（纸张尺寸 + 四种打印模式 + 连接状态）。
 * 左上角菜单已迁到「我的 → 通用设置」。
 */
@Component
export struct HomePage {
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('isConnected') isConnected: boolean = false;
  @StorageLink('paperSize') paperSize: string = '6英寸';
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  // ThemeStore 切换主题 / 系统配置变化时写此 key，@StorageLink 触发本页立即重绘。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  onPrintMode: (mode: string) => void = () => {};

  @Builder
  ModeTile(iconKind: string, label: string) {
    Column({ space: 10 }) {
      ModeIcon({ kind: iconKind, color: this.dark ? '#A8A8A8' : '#8A8A8A', boxSize: 52 })
      Text(label)
        .fontSize(15)
        .fontColor(ThemeHelper.textPrimary(this.dark))
    }
    .width('46%')
    .padding({ top: 20, bottom: 20 })
    .onClick(() => {
      this.onPrintMode(label);
    })
  }

  build() {
    Column({ space: 0 }) {
      // 顶部 logo（菜单已迁到「我的」页）
      Stack() {
        FujiLogo({ logoSize: 30 })
          .margin({ top: 18 })
      }
      .height(70)

      // 纸张尺寸
      Row() {
        Text('纸张尺寸')
          .fontSize(17)
          .fontColor(ThemeHelper.textPrimary(this.dark))

        Row({ space: 12 }) {
          Text('3英寸')
            .fontSize(14)
            .fontColor(this.paperSize === '3英寸' ? ThemeHelper.accent(this.dark) : ThemeHelper.textHint(this.dark))
            .padding({ left: 18, right: 18, top: 7, bottom: 7 })
            .border({ width: 1, color: this.paperSize === '3英寸' ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
            .borderRadius(20)
            .onClick(() => {
              this.paperSize = '3英寸';
            })

          Text('6英寸')
            .fontSize(14)
            .fontColor(this.paperSize === '6英寸' ? ThemeHelper.accent(this.dark) : ThemeHelper.textHint(this.dark))
            .padding({ left: 18, right: 18, top: 7, bottom: 7 })
            .border({ width: 1, color: this.paperSize === '6英寸' ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
            .borderRadius(20)
            .onClick(() => {
              this.paperSize = '6英寸';
            })
        }
        .margin({ left: 12 })
      }
      .width('88%')
      .justifyContent(FlexAlign.SpaceBetween)
      .padding({ top: 18, bottom: 18 })
      .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })

      // 四种打印模式
      Column({ space: 8 }) {
        Row() {
          this.ModeTile('normal', '一般打印')
          this.ModeTile('collage', '拼图打印')
        }
        .width('88%')
        .justifyContent(FlexAlign.SpaceBetween)

        Row() {
          this.ModeTile('id', '证件照打印')
          this.ModeTile('template', '模板打印')
        }
        .width('88%')
        .justifyContent(FlexAlign.SpaceBetween)
      }
      .margin({ top: 6 })
      .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
      .padding({ bottom: 12 })

      // 连接状态
      Column({ space: 8 }) {
        Stack() {
          Circle({ width: 46, height: 46 })
            .fill(ThemeHelper.subtleBg(this.dark))
          Text('🖨')
            .fontSize(24)
        }
        .margin({ top: 46 })

        Text(this.isConnected
          ? `${this.selectedModel}打印机已连接`
          : `未连接${this.selectedModel}打印机`)
          .fontSize(15)
          .fontColor(ThemeHelper.textSecondary(this.dark))

        if (!this.isConnected) {
          Text('请确认您手机的Wi-Fi功能已开启\n并与打印机的Wi-Fi做联机')
            .fontSize(12)
            .fontColor(ThemeHelper.textHint(this.dark))
            .textAlign(TextAlign.Center)
            .lineHeight(18)
        }
      }
      .layoutWeight(1)

      PrinciaoLogo({ logoSize: 24 })
        .margin({ bottom: 90 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`theme_v${this.themeTick}`) // themeTick 变化强制重建整棵子树（对齐 legado3-harmony 的 renderBranch）
  }
}

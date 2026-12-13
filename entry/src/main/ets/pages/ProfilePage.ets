import { FujiLogo } from '../components/BrandLogo';
import { PrinterText } from '../utils/PrinterErrors';
import { ThemeHelper } from '../utils/ThemeHelper';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { HdsSceneController, HdsVisualComponent } from '@kit.UIDesignKit';
import { AppVersion } from '../utils/AppVersion';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 我的页：原首页左上角汉堡菜单迁到这里。
 * - 通用设置：打开全屏通用设置页（GeneralSettingsPage）
 * - 主题：浅色/深色/跟随系统
 * - 关于：项目说明与文档
 */
@Component
export struct ProfilePage {
  // 主题模式：仅用于「当前主题：浅色/深色/跟随系统」文案展示，与主题页选中态同源
  @StorageLink('appThemeMode') themeMode: string = 'system';
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'profile';
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('isConnected') isConnected: boolean = false;
  // 菜单光感：当前按下的菜单项 key + HDS 双边缘流光控制器
  @State pressedMenu: string = '';
  private flowController: HdsSceneController | null = null;
  aboutToAppear(): void {
    this.flowController = ImmersiveHelper.createFlowLightController(this.dark);
    // 与 ModelSelectPage 保持一致：创建后必须 start()，否则菜单按压流光不显示
    if (this.flowController) {
      try {
        this.flowController.start();
      } catch (_e) {
        this.flowController = null;
      }
    }
  }
  aboutToDisappear(): void {
    // 正常停止控制器，避免残留流光场景
    if (this.flowController) {
      try {
        this.flowController.stop();
      } catch (_e) {
        // 忽略
      }
    }
    this.flowController = null;
  }

  private themeLabel(): string {
    if (this.themeMode === 'light') {
      return '浅色';
    }
    if (this.themeMode === 'dark') {
      return '深色';
    }
    return '跟随系统';
  }

  @Builder
  MenuItem(icon: string, label: string, value: string, key: string, onClick: () => void) {
    Stack() {
      Row({ space: 14 }) {
        Text(icon).fontSize(20).fontColor(ThemeHelper.accent(this.dark))
          .width(26).textAlign(TextAlign.Center)
        Text(label).fontSize(15).fontColor(ThemeHelper.textPrimary(this.dark)).layoutWeight(1)
        if (value.length > 0) {
          Text(value).fontSize(13).fontColor(ThemeHelper.textHint(this.dark))
        }
        Text('›').fontSize(22).fontColor(ThemeHelper.textHint(this.dark))
      }
      .width('100%')
      .padding({ left: 8, right: 8, top: 15, bottom: 15 })
      .backgroundColor(this.pressedMenu === key ? ThemeHelper.accentSoftBg(this.dark) : Color.Transparent)
      .borderRadius(10)
      .animation({ duration: 180, curve: Curve.EaseOut })
      .scale({ x: this.pressedMenu === key ? 0.98 : 1, y: this.pressedMenu === key ? 0.98 : 1 })
      .onTouch((event: TouchEvent) => {
        if (event.type === TouchType.Down) {
          this.pressedMenu = key;
        } else if (event.type === TouchType.Up || event.type === TouchType.Cancel) {
          this.pressedMenu = '';
        }
      })
      .clickEffect(LightStyle.clickEffect())
      .onClick(onClick)
      // 选中/按下时的光感流光（API 20+ 有 HDS 才显示，不吞点击）
      if (this.pressedMenu === key && this.flowController) {
        HdsVisualComponent()
          .scene(ImmersiveHelper.flowSceneType(), this.flowController as HdsSceneController)
          .width('100%')
          .height(52)
          .borderRadius(10)
          .hitTestBehavior(HitTestMode.Transparent)
      }
    }
    .width('100%')
    .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      // 顶部标题（一级页无返回目标，标题居中）
      Row() {
        Text('我的').fontSize(20).fontWeight(FontWeight.Medium)
          .fontColor(ThemeHelper.textPrimary(this.dark))
      }
      .width('100%')
      .justifyContent(FlexAlign.Center)
      .padding({ top: 4, bottom: 8 })

      Scroll() {
        Column({ space: 0 }) {
          // 用户/设备卡片
          Row({ space: 14 }) {
            Stack() {
              Circle({ width: 56, height: 56 }).fill(ThemeHelper.accentSoftBg(this.dark))
              Text('📷').fontSize(26)
            }
            Column({ space: 5 }) {
              Text('富士小俏印').fontSize(16).fontWeight(FontWeight.Medium)
                .fontColor(ThemeHelper.textPrimary(this.dark))
              Text(this.isConnected ? PrinterText.PRINTER_CONNECTION_STATE_ON : PrinterText.PRINTER_CONNECTION_STATE_OFF)
                .fontSize(12).fontColor(ThemeHelper.textSecondary(this.dark))
              Text(`版本 ${AppVersion.get()}`).fontSize(11).fontColor(ThemeHelper.textHint(this.dark))
            }
            .alignItems(HorizontalAlign.Start)
          }
          .width('100%')
          .padding({ top: 18, bottom: 18 })
          .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
          .backdropBlur(LightStyle.blurRadius(this.lightLevel))
          .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
          .borderRadius(18)
          .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 8 })
          .margin({ bottom: 18 })

          Text('偏好设置').fontSize(13).fontColor(ThemeHelper.accent(this.dark))
            .fontWeight(FontWeight.Medium).alignSelf(ItemAlign.Start).margin({ bottom: 2 })

          this.MenuItem('⚙', '打印设置', '', 'printerSettings', () => {
            this.currentPage = 'settings';
          })
          this.MenuItem('⚙', '通用设置', '', 'general', () => {
            this.currentPage = 'generalSettings';
          })
          this.MenuItem('◐', '主题', this.themeLabel(), 'theme', () => {
            this.currentPage = 'theme';
          })
          this.MenuItem('ⓘ', '关于', '项目说明', 'about', () => {
            this.currentPage = 'about';
          })

          Column({ space: 4 }) {
            Text('打印设置：机型选择、连接打印机、Wi-Fi 配网、自动关机、固件入口、内置相册、日期水印、富士自动修正。')
              .fontSize(11).fontColor(ThemeHelper.textHint(this.dark)).lineHeight(17)
            Text('通用设置：消息通知、光感强度、清理缓存、开源许可与协议文档。')
              .fontSize(11).fontColor(ThemeHelper.textHint(this.dark)).lineHeight(17)
          }
          .width('100%')
          .padding({ top: 16, bottom: 30 })
        }
        .width('100%')
        .padding({ left: 20, right: 20 })
      }
      .scrollable(ScrollDirection.Vertical)
      .layoutWeight(1)
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`theme_v${this.themeTick}`) // themeTick 变化强制重建整棵子树（对齐 legado3-harmony 的 renderBranch）
  }
}

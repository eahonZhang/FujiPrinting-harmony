import { FujiLogo } from '../components/BrandLogo';
import { ThemeHelper } from '../utils/ThemeHelper';
import { NavBar } from '../components/NavBar';
import { AppVersion } from '../utils/AppVersion';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/** 关于页：项目说明、版本、能力边界 */
@Component
export struct AboutPage {
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }
  @StorageLink('currentPage') currentPage: string = 'home';

  @Builder
  InfoRow(label: string, value: string) {
    Row() {
      Text(label).fontSize(14).fontColor(ThemeHelper.textSecondary(this.dark))
      Blank()
      Text(value).fontSize(14).fontColor(ThemeHelper.textPrimary(this.dark))
    }
    .width('100%')
    .padding({ top: 11, bottom: 11 })
    .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
  }

  @Builder
  SectionTitle(text: string) {
    Text(text)
      .fontSize(13)
      .fontColor(ThemeHelper.accent(this.dark))
      .fontWeight(FontWeight.Medium)
      .margin({ top: 18, bottom: 4 })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({ title: '关于', dark: this.dark, fontSize: 18, onBack: () => {
        this.currentPage = 'profile';
      } })
      .width('100%')
      .height(52)

      Scroll() {
        Column({ space: 0 }) {
          Column({ space: 6 }) {
            FujiLogo({ logoSize: 30 })
            Text('富士小俏印 · 鸿蒙版').fontSize(17).fontWeight(FontWeight.Bold)
              .fontColor(ThemeHelper.textPrimary(this.dark))
            Text(`版本 ${AppVersion.get()}（HarmonyOS NEXT）`).fontSize(12)
              .fontColor(ThemeHelper.textHint(this.dark))
          }
          .width('100%')
          .padding({ top: 18, bottom: 18 })
          .alignItems(HorizontalAlign.Center)

          this.SectionTitle('项目说明')
          Text('本应用是富士小俏印照片打印机的鸿蒙平台客户端，用于学习与互操作性研究。'
            + '界面按官方应用截图高保真还原，打印功能通过 HiTi PPR 私有协议实现：本机发现打印机、'
            + '认证、创建作业、发送图像、轮询进度，全程仅在本地局域网完成。')
            .fontSize(13).fontColor(ThemeHelper.textSecondary(this.dark)).lineHeight(20)
            .width('100%')

          this.SectionTitle('功能范围')
          Text('已覆盖机型选择、一般/拼图/证件照/模板打印、自建相册与照片编辑（裁剪/滤镜/调色/日期水印）、'
            + 'Wi-Fi 配网、打印机维护、内置相册浏览与深浅色主题。固件升级因需官方签名固件包未开放；'
            + '画质相关的 native 库（色彩 profile / 抖动 / AI 修正）为 ARM 二进制，无法移植，'
            + '已用纯算法做等价替代。')
            .fontSize(13).fontColor(ThemeHelper.textSecondary(this.dark)).lineHeight(20)
            .width('100%')

          this.SectionTitle('信息')
          this.InfoRow('应用版本', AppVersion.get())
          this.InfoRow('目标平台', 'HarmonyOS NEXT · API 26')
          this.InfoRow('协议', 'HiTi PPR（TCP 54321）')

          Text('FUJIFILM、Princiao 等商标归富士胶片所有。')
            .fontSize(11).fontColor(ThemeHelper.textHint(this.dark)).lineHeight(17)
            .margin({ top: 20, bottom: 30 })
        }
        .width('calc(100% - 32vp)')
        .padding({ left: 16, right: 16, top: 12, bottom: 24 })
        .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
        .backdropBlur(LightStyle.blurRadius(this.lightLevel))
        .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
        .borderRadius(20)
        .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 8 })
        .margin({ left: 16, right: 16, top: 12 })
      }
      .scrollable(ScrollDirection.Vertical)
      .layoutWeight(1)
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`theme_v${this.themeTick}`) // themeTick 变化强制重建整棵子树（对齐 legado3-harmony 的 renderBranch）
  }
}

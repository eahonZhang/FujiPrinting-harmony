import { ThemeHelper } from '../utils/ThemeHelper';
import { PrinterText } from '../utils/PrinterErrors';
import { webview } from '@kit.ArkWeb';
import { NavBar } from '../components/NavBar';
import { AmbientLight } from '../components/AmbientLight';

/**
 * 内嵌文档页 —— 对齐安卓 WebviewActivity（86 行，activity_webview.xml 加载 assets HTML）。
 *
 * 源码依据（MainActivity 六个文档入口，:1225-1266）：
 * - textview_appendix1 → INFO_PRINGO/appendix1.html，title=appendix1《收集个人信息明示清单》
 * - textview_appendix3 → INFO_PRINGO/appendix3.html，title=appendix3《第三方信息共享清单》
 * - textview_privacy → INFO_PRINGO/privacy.html，title=privacy《隐私政策》
 * - textview_service → INFO_PRINGO/service_cn.html（简体中文），title=service《服务协议》
 * - textview_service_privacy → INFO_PRINGO/privacy.html，title=privacy
 * - textview_service_privacy_abstract → INFO_PRINGO/privacy_abstract.html，
 *   title=service_privacy_abstract《隐私政策摘要》
 * - help_layout（:1077-1093）→ INFO_PRINGO/info_cn.html，title=help《使用帮助》
 * - StartActivity:166-178 首开协议可点击 span → privacy.html / appendix1.html /
 *   appendix3.html / appendix4.html（儿童个人信息保护政策）。
 *
 * rawfile/INFO_PRINGO 为反编译 assets 的逐字副本（文本资源，非图片），CSS/JS 相对路径同目录可用；
 * 旧的 terms/license 自造简化文档保留兼容，但源码 6 入口一律指向源码 HTML。
 */
@Component
export struct WebDocPage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('webDocKey') webDocKey: string = 'help';
  @StorageLink('webReturn') webReturn: string = 'home';

  private controller: webview.WebviewController = new webview.WebviewController();

  /** 标题逐字取自源码 putExtra("title", getString(...)) */
  private title(): string {
    switch (this.webDocKey) {
      case 'appendix1': return PrinterText.APPENDIX1;
      case 'appendix3': return PrinterText.APPENDIX3;
      case 'privacy': return PrinterText.PRIVACY;
      case 'service': return PrinterText.SERVICE;
      case 'servicePrivacyAbstract': return PrinterText.SERVICE_PRIVACY_ABSTRACT;
      case 'help': return PrinterText.HELP;
      case 'appendix4': return '《儿童个人信息保护政策》';
      case 'terms': return '用户协议';
      case 'license': return '开源许可与声明';
      default: return PrinterText.HELP;
    }
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      Column() {
        NavBar({ title: this.title(), dark: this.dark, fontSize: 16, onBack: () => {
          this.currentPage = this.webReturn.length > 0 ? this.webReturn : 'home';
        } })
      }
      .width('100%')
      .padding({ left: 6, right: 6 })
      .backgroundColor(ThemeHelper.cardBg(this.dark))
      .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })

      // $rawfile 需编译期字面量，故按源码入口逐条分支
      if (this.webDocKey === 'appendix1') {
        Web({ src: $rawfile('INFO_PRINGO/appendix1.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else if (this.webDocKey === 'appendix3') {
        Web({ src: $rawfile('INFO_PRINGO/appendix3.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else if (this.webDocKey === 'privacy') {
        Web({ src: $rawfile('INFO_PRINGO/privacy.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else if (this.webDocKey === 'service') {
        Web({ src: $rawfile('INFO_PRINGO/service_cn.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else if (this.webDocKey === 'servicePrivacyAbstract') {
        Web({ src: $rawfile('INFO_PRINGO/privacy_abstract.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else if (this.webDocKey === 'appendix4') {
        Web({ src: $rawfile('INFO_PRINGO/appendix4.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else if (this.webDocKey === 'help') {
        // 源码 help_layout → info_cn.html
        Web({ src: $rawfile('INFO_PRINGO/info_cn.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else if (this.webDocKey === 'terms') {
        Web({ src: $rawfile('terms.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else if (this.webDocKey === 'license') {
        Web({ src: $rawfile('license.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      } else {
        Web({ src: $rawfile('apphelp.html'), controller: this.controller })
          .width('100%').layoutWeight(1).javaScriptAccess(false).domStorageAccess(false).fileAccess(false)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
    .key(`webdoc_v${this.themeTick}`)
  }
}

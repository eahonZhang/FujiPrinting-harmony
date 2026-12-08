import { ThemeHelper } from '../utils/ThemeHelper';
import { webview } from '@kit.ArkWeb';
import { NavBar } from '../components/NavBar';

/**
 * 内嵌文档页：帮助说明 / 隐私政策 / 用户协议 / 开源许可。
 * 使用 rawfile 本地 HTML，离线可读，不发起任何网络请求。
 */
@Component
export struct WebDocPage {
  // 主题唯一驱动源，对齐 legado3-harmony
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void { this.themeTick += 1; }
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('webDocKey') webDocKey: string = 'help';
  @StorageLink('webReturn') webReturn: string = 'home';

  private controller: webview.WebviewController = new webview.WebviewController();

  private title(): string {
    if (this.webDocKey === 'privacy') {
      return '隐私政策';
    }
    if (this.webDocKey === 'terms') {
      return '用户协议';
    }
    if (this.webDocKey === 'license') {
      return '开源许可与声明';
    }
    return '使用帮助';
  }

  build() {
    Column({ space: 0 }) {
      Column() {
        NavBar({ title: this.title(), dark: this.dark, fontSize: 16, onBack: () => {
          this.currentPage = this.webReturn.length > 0 ? this.webReturn : 'home';
        } })
      }
      .width('100%')
      .padding({ left: 6, right: 6 })
      .backgroundColor(ThemeHelper.cardBg(this.dark))
      .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })

      if (this.webDocKey === 'privacy') {
        Web({ src: $rawfile('privacy.html'), controller: this.controller })
          .width('100%')
          .layoutWeight(1)
          .javaScriptAccess(false)
          .domStorageAccess(false)
          .fileAccess(false)
      } else if (this.webDocKey === 'terms') {
        Web({ src: $rawfile('terms.html'), controller: this.controller })
          .width('100%')
          .layoutWeight(1)
          .javaScriptAccess(false)
          .domStorageAccess(false)
          .fileAccess(false)
      } else if (this.webDocKey === 'license') {
        Web({ src: $rawfile('license.html'), controller: this.controller })
          .width('100%')
          .layoutWeight(1)
          .javaScriptAccess(false)
          .domStorageAccess(false)
          .fileAccess(false)
      } else {
        Web({ src: $rawfile('help.html'), controller: this.controller })
          .width('100%')
          .layoutWeight(1)
          .javaScriptAccess(false)
          .domStorageAccess(false)
          .fileAccess(false)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

import { FujiLogo, PrinciaoLogo } from '../components/BrandLogo';
import { PrinterIllustration } from '../components/PrinterIllustration';
import { ThemeHelper } from '../utils/ThemeHelper';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';
import { HdsSceneController, HdsVisualComponent } from '@kit.UIDesignKit';
import { NavBar } from '../components/NavBar';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';

/**
 * 机型选择页：还原安卓版第一屏。
 * 三个机型同屏纵向列出，选中态用红色边框 + 浅红背景 + 勾选角标 + 轻微放大强化反馈。
 * 全屏显示（不叠加悬浮 Tab），底部确定按钮不会被遮挡。
 */
@Component
export struct ModelSelectPage {
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('currentPage') currentPage: string = 'model';
  @StorageLink('modelReturn') modelReturn: string = '';
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }

  private flowController: HdsSceneController | null = null;

  aboutToAppear(): void {
    this.flowController = ImmersiveHelper.createFlowLightController(this.dark);
    if (this.flowController) {
      try {
        this.flowController.start();
      } catch (_e) {
        this.flowController = null;
      }
    }
  }

  aboutToDisappear(): void {
    if (this.flowController) {
      try {
        this.flowController.stop();
      } catch (_e) {
        // 忽略
      }
    }
  }

  private isSelected(name: string): boolean {
    return this.selectedModel === name;
  }

  private confirm(): void {
    // 标记已完成首次机型选择，之后冷启动直接进主页（对齐安卓 SplashActivity 的 printerType!=0 分支）。
    AppStorage.setOrCreate('modelSelected', true);
    AppStorage.setOrCreate('currentPage', 'home');
    this.currentPage = 'home';
    ImmersiveHelper.showToast(this.selectedModel);
  }

  private back(): void {
    const target: string = this.modelReturn.length > 0 ? this.modelReturn : 'home';
    this.currentPage = target;
  }

  @Builder
  ColorDots(colors: string[], activeIndex: number) {
    Row({ space: 8 }) {
      ForEach(colors, (color: string, index: number) => {
        Circle({ width: 12, height: 12 })
          .fill(color)
          .opacity(index === activeIndex ? 1 : 0.45)
          .border({ width: index === activeIndex ? 2 : 0, color: ThemeHelper.textHint(this.dark) })
      }, (color: string, index: number) => `${color}-${index}`)
    }
    .justifyContent(FlexAlign.Center)
  }

  /** 单个机型卡片：选中态有明显视觉反馈 + 光感阴影 */
  @Builder
  ModelCard(name: string, bodyColor: string, accentColor: string, newBadge: boolean, colors: string[], activeColor: number) {
    Column({ space: 0 }) {
      Stack() {
        PrinterIllustration({
          bodyColor: bodyColor,
          accentColor: accentColor,
          widthValue: 210,
          newBadge: newBadge
        })
        if (this.isSelected(name)) {
          Row() {
            Text('✓').fontSize(12).fontColor(Color.White)
          }
          .width(24)
          .height(24)
          .borderRadius(12)
          .backgroundColor(ThemeHelper.accent(this.dark))
          .translate({ x: 92, y: -78 })
        }
      }
      .clickEffect(LightStyle.clickEffect())
      .onClick(() => { this.selectedModel = name; })

      Text(name)
        .fontSize(16)
        .fontWeight(this.isSelected(name) ? FontWeight.Bold : FontWeight.Medium)
        .fontColor(this.isSelected(name) ? ThemeHelper.accent(this.dark) : ThemeHelper.textPrimary(this.dark))
        .margin({ top: 8, bottom: 10 })
        .clickEffect(LightStyle.clickEffect())
        .onClick(() => { this.selectedModel = name; })

      this.ColorDots(colors, activeColor)
    }
    .width('100%')
    .padding({ top: 12, bottom: 12 })
    .backgroundColor(this.isSelected(name) ? ThemeHelper.selectedBg(this.dark) : ThemeHelper.cardBg(this.dark))
    .border({
      width: this.isSelected(name) ? 2 : 1,
      color: this.isSelected(name) ? ThemeHelper.selectedBorder(this.dark) : ThemeHelper.divider(this.dark)
    })
    .borderRadius(14)
    .scale({ x: this.isSelected(name) ? 1.02 : 1, y: this.isSelected(name) ? 1.02 : 1 })
    .shadow(this.isSelected(name)
      ? { radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.selectedGlow(this.dark, this.lightLevel), offsetY: 4 }
      : { radius: 8, color: this.dark ? '#33000000' : '#14000000', offsetY: 2 })
    .animation({ duration: 300, curve: Curve.Friction })
    .clickEffect(LightStyle.clickEffect())
    .onClick(() => {
      animateTo({ duration: 300, curve: Curve.Friction }, () => {
        this.selectedModel = name;
      });
    })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      // 从通用设置进入时显示统一标题栏（标题居中 + 左上返回箭头）
      if (this.modelReturn.length > 0) {
        NavBar({ title: '选择机型', dark: this.dark, fontSize: 18, onBack: () => {
          this.back();
        } })
        .width('100%')
      }

      FujiLogo({ logoSize: 32 })
        .margin({ top: this.modelReturn.length > 0 ? 4 : 18, bottom: 22 })

      Text(PrinterText.PRINTER_SHOW_INFO)
        .fontSize(18)
        .fontWeight(FontWeight.Bold)
        .fontColor(ThemeHelper.textPrimary(this.dark))
        .alignSelf(ItemAlign.Start)
        .margin({ left: 28, bottom: 8 })

      Scroll() {
        Column({ space: 16 }) {
          this.ModelCard('小俏印（一代）', '#FDFDFD', '#3A3A3A', false,
            ['#FDFDFD', '#D8D8D8', '#E7DCCB'], 0)
          this.ModelCard('小俏印 2Pro', '#F2EFE7', '#C9A227', true,
            ['#E8E3D3', '#DCE8D9', '#E6C4D2'], 2)
          this.ModelCard('小俏印 2', '#F5F5F5', '#8E2C3A', false,
            ['#E6E6E6', '#CFE0EA', '#EAC4CE', '#DCCFE4'], 0)

          Column({ space: 6 }) {
            Text(PrinterText.FLIP_PRODUCT).fontSize(13).fontColor(ThemeHelper.textHint(this.dark))
            Text('查看底部标签确认型号').fontSize(13).fontColor(ThemeHelper.textHint(this.dark))
          }
          .margin({ top: 10 })
        }
        .width('100%')
        .padding({ left: 24, right: 24, bottom: 10 })
      }
      .scrollable(ScrollDirection.Vertical)
      .edgeEffect(EdgeEffect.Spring, { alwaysEnabled: true })
      .layoutWeight(1)

      PrinciaoLogo({ logoSize: 24 })
        .margin({ top: 6, bottom: 12 })

      Stack() {
        // 确定按钮
        Button('确定')
          .fontSize(16)
          .fontColor(Color.White)
          .backgroundColor(ThemeHelper.accent(this.dark))
          .width('72%')
          .height(44)
          .borderRadius(22)
          .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetY: 4 })
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.confirm(); })
        // HDS 双边缘流光（不吞点击）
        if (this.flowController) {
          HdsVisualComponent()
            .scene(ImmersiveHelper.flowSceneType(), this.flowController as HdsSceneController)
            .width('72%')
            .height(44)
            .borderRadius(22)
            .hitTestBehavior(HitTestMode.Transparent)
        }
      }
      .width('72%')
      .height(44)
      .margin({ bottom: 40 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`theme_v${this.themeTick}`) // themeTick 变化强制重建整棵子树（对齐 legado3-harmony 的 renderBranch）
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

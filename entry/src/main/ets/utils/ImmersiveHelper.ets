import { deviceInfo } from '@kit.BasicServicesKit';
import { promptAction, uiMaterial } from '@kit.ArkUI';
import { hdsMaterial, HdsSnackBar, SnackBarIconOptions, SnackBarMessageOptions,
  SnackBarOperationOptions, SnackBarOperationType, HdsSceneController,
  HdsSceneType, DualEdgeFlowLightWithMaskParam } from '@kit.UIDesignKit';
import { UIContext } from '@kit.ArkUI';

/**
 * 沉浸光感能力中心（参考 legado3-harmony 的 ImmersiveMaterialRuntime / HdsFeedback）。
 * - HDS 悬浮材质：API 23 起
 * - ArkUI uiMaterial.ImmersiveMaterial / 组件光感反馈：API 26 起
 * 统一做能力探测与兼容回退，避免低版本设备崩溃。
 */
export class ImmersiveHelper {
  static readonly KEY_LIGHT_LEVEL: string = 'immersiveLightLevel'; // adaptive|high|balanced|weak

  private static resolvedMaterial: boolean = false;
  private static resolvedType: hdsMaterial.MaterialType = hdsMaterial.MaterialType.ADAPTIVE;
  private static hdsSupported: boolean | null = null;
  private static immersiveSupported: boolean | null = null;

  /** HDS Tabs / 悬浮栏 / 系统材质：HarmonyOS 6 / API 23 起 */
  static supportsHdsTabs(): boolean {
    return deviceInfo.sdkApiVersion >= 23;
  }

  /** ArkUI 沉浸式材质（组件光感、材质 Toast）：API 26 起 */
  static supportsImmersive(): boolean {
    if (deviceInfo.sdkApiVersion < 26) {
      return false;
    }
    if (ImmersiveHelper.immersiveSupported !== null) {
      return ImmersiveHelper.immersiveSupported;
    }
    try {
      ImmersiveHelper.immersiveSupported = uiMaterial.isImmersiveMaterialSupported();
    } catch (_e) {
      ImmersiveHelper.immersiveSupported = false;
    }
    return ImmersiveHelper.immersiveSupported;
  }

  static supportsHdsMaterial(): boolean {
    if (!ImmersiveHelper.supportsHdsTabs()) {
      return false;
    }
    if (ImmersiveHelper.hdsSupported !== null) {
      return ImmersiveHelper.hdsSupported;
    }
    try {
      const types: Array<hdsMaterial.MaterialType> = hdsMaterial.getSystemMaterialTypes();
      ImmersiveHelper.hdsSupported = types.indexOf(hdsMaterial.MaterialType.IMMERSIVE) >= 0 ||
        types.indexOf(hdsMaterial.MaterialType.ADAPTIVE) >= 0;
    } catch (_e) {
      ImmersiveHelper.hdsSupported = false;
    }
    return ImmersiveHelper.hdsSupported;
  }

  /** 悬浮底栏使用的系统材质类型：优先 IMMERSIVE，其次 ADAPTIVE */
  static materialType(): hdsMaterial.MaterialType {
    if (!ImmersiveHelper.supportsHdsMaterial()) {
      return hdsMaterial.MaterialType.NONE;
    }
    if (ImmersiveHelper.resolvedMaterial) {
      return ImmersiveHelper.resolvedType;
    }
    ImmersiveHelper.resolvedMaterial = true;
    try {
      const types: Array<hdsMaterial.MaterialType> = hdsMaterial.getSystemMaterialTypes();
      ImmersiveHelper.resolvedType = types.indexOf(hdsMaterial.MaterialType.IMMERSIVE) >= 0 ?
        hdsMaterial.MaterialType.IMMERSIVE :
        (types.indexOf(hdsMaterial.MaterialType.ADAPTIVE) >= 0 ?
          hdsMaterial.MaterialType.ADAPTIVE : hdsMaterial.MaterialType.NONE);
    } catch (_e) {
      ImmersiveHelper.resolvedType = hdsMaterial.MaterialType.NONE;
    }
    return ImmersiveHelper.resolvedType;
  }

  /** 光感强度映射为 HDS 材质等级：拉满=EXQUISITE */
  static materialLevel(): hdsMaterial.MaterialLevel {
    const level: string = ImmersiveHelper.configuredLightLevel();
    if (level === 'high') {
      return hdsMaterial.MaterialLevel.EXQUISITE;
    }
    if (level === 'balanced') {
      return hdsMaterial.MaterialLevel.GENTLE;
    }
    if (level === 'weak') {
      return hdsMaterial.MaterialLevel.SMOOTH;
    }
    return hdsMaterial.MaterialLevel.ADAPTIVE;
  }

  /** 组件级沉浸式材质样式 */
  static materialStyle(): uiMaterial.ImmersiveStyle {
    const level: string = ImmersiveHelper.configuredLightLevel();
    if (level === 'high') {
      return uiMaterial.ImmersiveStyle.ULTRA_THIN;
    }
    if (level === 'weak') {
      return uiMaterial.ImmersiveStyle.THICK;
    }
    return uiMaterial.ImmersiveStyle.REGULAR;
  }

  /**
   * 触摸光感反馈颜色；weak 关闭，拉满用更亮的白。
   * 对齐 qingye-reader ImmersiveMaterialRuntime.lightEffect 的 dimForDark：
   * 深色表面上跟手光效白光过亮刺眼，夜间统一降到约四成强度（各档 alpha 折减），
   * 浅色保持原亮度。forceAdaptive 用于跟随系统档的组件级材质。
   */
  static lightEffect(forceAdaptive: boolean = false): uiMaterial.LightEffectOptions | null | undefined {
    const level: string = ImmersiveHelper.configuredLightLevel();
    if (level === 'weak') {
      return null;
    }
    const dark: boolean = (AppStorage.get<boolean>('appDarkMode') ?? false);
    if (level === 'high') {
      return { color: (dark ? '#4AFFFFFF' : '#AAFFFFFF') } as uiMaterial.LightEffectOptions;
    }
    if (level === 'balanced') {
      return { color: (dark ? '#33FFFFFF' : '#66FFFFFF') } as uiMaterial.LightEffectOptions;
    }
    if (forceAdaptive) {
      return { color: (dark ? '#2AFFFFFF' : '#55FFFFFF') } as uiMaterial.LightEffectOptions;
    }
    return undefined;
  }

  static configuredLightLevel(): string {
    return (AppStorage.get<string>(ImmersiveHelper.KEY_LIGHT_LEVEL) || 'adaptive').trim().toLowerCase();
  }

  /** 组件沉浸式材质（用于搜索框/卡片等需要系统材质的地方） */
  static componentMaterial(dark: boolean): uiMaterial.ImmersiveMaterial | undefined {
    if (!ImmersiveHelper.supportsImmersive()) {
      return undefined;
    }
    try {
      return new uiMaterial.ImmersiveMaterial({
        style: ImmersiveHelper.materialStyle(),
        materialColor: dark ? '#35B0B0B0' : '#35FFFFFF',
        applyShadow: true,
        interactive: ImmersiveHelper.configuredLightLevel() !== 'weak',
        lightEffect: ImmersiveHelper.lightEffect(true)
      });
    } catch (_e) {
      return undefined;
    }
  }

  /** 光感 Toast：API 26+ 用系统材质，否则普通 Toast */
  static showToast(message: string): void {
    try {
      if (ImmersiveHelper.supportsImmersive()) {
        const material: uiMaterial.ImmersiveMaterial = new uiMaterial.ImmersiveMaterial({
          style: ImmersiveHelper.materialStyle(),
          applyShadow: true,
          interactive: ImmersiveHelper.configuredLightLevel() !== 'weak',
          lightEffect: ImmersiveHelper.lightEffect()
        });
        promptAction.showToast({ message: message, systemMaterial: material });
        return;
      }
    } catch (_e) {
      // 回退普通 Toast
    }
    promptAction.showToast({ message: message });
  }

  /** 双边缘流光场景控制器：给关键按钮/卡片加流光（HDS 视觉组件，API 20+）。
   *  调用方持有 controller 并在 aboutToAppear 中 start，aboutToDisappear 中 stop。 */
  static createFlowLightController(dark: boolean): HdsSceneController | null {
    if (deviceInfo.sdkApiVersion < 20) {
      return null;
    }
    try {
      const controller: HdsSceneController = new HdsSceneController();
      const params: DualEdgeFlowLightWithMaskParam = {
        backgroundMaskColors: dark ? ['#33000000', '#00000000'] : ['#14FFFFFF', '#00000000'],
        firstEdgeFlowLight: {
          startPos: 0,
          endPos: 0.25,
          color: dark ? '#66FF5A67' : '#66E60012'
        },
        secondEdgeFlowLight: {
          startPos: 0.5,
          endPos: 0.75,
          color: dark ? '#44FF8A94' : '#44FF6B75'
        }
      };
      controller.setSceneParams(params);
      return controller;
    } catch (_e) {
      return null;
    }
  }

  static flowSceneType(): HdsSceneType {
    return HdsSceneType.DUAL_EDGE_FLOW_LIGHT_WITH_BACKGROUND_MASK;
  }

  /** HDS 光感 SnackBar：API 26+，失败时回退光感 Toast */
  static showFeedback(uiContext: UIContext | null, message: string): boolean {
    if (uiContext === null || deviceInfo.sdkApiVersion < 26) {
      return false;
    }
    try {
      const snackBar: HdsSnackBar = new HdsSnackBar(uiContext);
      const icon: SnackBarIconOptions = {};
      const content: SnackBarMessageOptions = { title: message };
      const operation: SnackBarOperationOptions = {
        operationType: SnackBarOperationType.TEXT_ONLY,
        content: ''
      };
      snackBar.show(icon, content, operation);
      return true;
    } catch (_e) {
      ImmersiveHelper.showToast(message);
      return false;
    }
  }
}

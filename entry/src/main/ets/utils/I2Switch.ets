import { SettingsStore } from './SettingsStore';

/**
 * 富士自动修正 5 套分流开关 + 保存编辑图偏好 —— 严格对齐安卓 I2SharedPreference.java。
 *
 * 源码依据：
 * - I2SharedPreference.java:8-17 键名 dataName="I2Data"：
 *   fastModeSwitch / commonModeSwitch / idModeSwitch / templateModeSwitch / puzzleSwitchKey / masterSwitch；
 * - :27-45 checkMasterSwitch：五个全 true 且 master=false 时把 master 置 true；
 *   五个全 false 且 master=true 时把 master 置 false（即"总开关 = 是否有任一模式开启"）；
 * - :47-59 setMasterSwitch：一次性把 6 个键设为同一值（photographSwitch 亦在内）；
 * - :65-109 setXxxSwitch / :111-145 getXxxSwitch 默认值均为 false；
 * - PhotoPreviewActivity:145-163 按 mClass 读对应开关：
 *   QuickPrint('1')→getFastModeSwitch、NormalPrint('2')→getCommonModeSwitch、
 *   IdcardPrint('3')→getIdModeSwitch、TemplatePrint('4')→getTemplateModeSwitch、
 *   PuzzlePrint('5')→getPuzzleSwitch；:295-309 点击写回并 checkMasterSwitch。
 * - FunctionConstant.java：QuickPrint=1 / NormalPrint=2 / IdcardPrint=3 / TemplatePrint=4 / PuzzlePrint=5。
 * - PrintActivity:1171-1236 isSave()/getIsSavePictureButton()：issavepicture 偏好按
 *   NormalPrint / IdcardPrint / PuzzlePrint / QuickPrint / TemplatePrint 五个键分别存 0/1。
 *
 * 鸿蒙用 AppStorage + SettingsStore(preferences) 承载同名语义键；I2Switch 是唯一读写入口。
 */
export class I2Switch {
  /** 源码 FunctionConstant 的 classType 值 → 中文打印模式标签 */
  static classTypeOf(mode: string): string {
    switch (mode) {
      case '一般打印': return '2';
      case '证件照打印': return '3';
      case '模板打印': return '4';
      case '拼图打印': return '5';
      case '快速打印': return '1';
      default: return '2';
    }
  }

  /** PhotoPreviewActivity:145-163 的 5 套分流 */
  static fixKey(classType: string): string {
    switch (classType) {
      case '1': return 'fastModeSwitch';
      case '2': return 'commonModeSwitch';
      case '3': return 'idModeSwitch';
      case '4': return 'templateModeSwitch';
      case '5': return 'puzzleSwitchKey';
      default: return 'commonModeSwitch';
    }
  }

  static fixGet(classType: string): boolean {
    return AppStorage.get<boolean>(I2Switch.fixKey(classType)) ?? false;
  }

  static fixSet(classType: string, value: boolean): void {
    AppStorage.setOrCreate(I2Switch.fixKey(classType), value);
    I2Switch.checkMaster();
    void SettingsStore.persist();
  }

  /** 源码 :27-45 checkMasterSwitch：总开关随 5 个模式开关的"是否全开/全关"翻转 */
  static checkMaster(): void {
    const keys: string[] = ['fastModeSwitch', 'commonModeSwitch', 'idModeSwitch',
      'templateModeSwitch', 'puzzleSwitchKey'];
    let allOn: boolean = true;
    let anyOn: boolean = false;
    for (const k of keys) {
      const v: boolean = AppStorage.get<boolean>(k) ?? false;
      allOn = allOn && v;
      anyOn = anyOn || v;
    }
    const master: boolean = AppStorage.get<boolean>('masterSwitch') ?? false;
    if (allOn && !master) {
      AppStorage.setOrCreate('masterSwitch', true);
    } else if (!anyOn && master) {
      AppStorage.setOrCreate('masterSwitch', false);
    }
  }

  /** 源码 setMasterSwitch：把 6 个键同步为同一值 */
  static setMaster(value: boolean): void {
    for (const k of ['masterSwitch', 'fastModeSwitch', 'commonModeSwitch', 'idModeSwitch',
      'templateModeSwitch', 'puzzleSwitchKey']) {
      AppStorage.setOrCreate(k, value);
    }
    void SettingsStore.persist();
  }

  /** PrintActivity:1171-1236 issavepicture 的五个按键 */
  static saveKey(classType: string): string {
    switch (classType) {
      case '1': return 'saveQuickPrint';
      case '2': return 'saveNormalPrint';
      case '3': return 'saveIdcardPrint';
      case '4': return 'saveTemplatePrint';
      case '5': return 'savePuzzlePrint';
      default: return 'saveNormalPrint';
    }
  }

  static saveGet(classType: string): boolean {
    return (AppStorage.get<number>(I2Switch.saveKey(classType)) ?? 0) !== 0;
  }

  static saveSet(classType: string, value: boolean): void {
    // 源码 isSave():1210-1216 TemplatePrint 分支无论开关是否选中都 put("TemplatePrint", 0)
    // （安卓原版自身逻辑），此处按源码保留该行为；其余 4 个 classType 写 1/0。
    const v: number = classType === '4' ? 0 : (value ? 1 : 0);
    AppStorage.setOrCreate(I2Switch.saveKey(classType), v);
    void SettingsStore.persist();
  }
}

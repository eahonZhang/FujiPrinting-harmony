import { common } from '@kit.AbilityKit';

const TAG: string = 'DebugLog';

/**
 * 正式包（无 debug）专用空实现 —— 由构建脚本在打正式包时替换 utils/DebugLog.ets。
 *
 * 目的：正式包不编译进任何日志写入代码，做到零开销、包更小。
 * - 所有方法保留与调试版一致的对外签名，避免调用点/import 编译报错；
 * - log/section 为空函数体，构建脚本还会把业务代码里的 DebugLog.log/section 调用整行剥离，
 *   连参数构造（toHex/JSON.stringify/模板串）都不留；
 * - init/isEnabled/readAll/clear/exportPath/diagVisible 返回无害默认值，
 *   使设置页（调试 UI 已被剥离）、PrintPage 诊断分支恒不触发。
 */
export class DebugLog {
  static init(_context: common.UIAbilityContext): void {
    // 正式包：不创建日志目录、不写启动标记
  }

  static isEnabled(): boolean {
    return false;
  }

  static log(_tag: string, _msg: string): void {
    // 正式包：空实现
  }

  static readAll(): string {
    return '';
  }

  static clear(): void {
    // 正式包：空实现
  }

  static exportPath(): string {
    return '';
  }

  static diagVisible(): boolean {
    return false;
  }

  static section(_title: string): void {
    // 正式包：空实现
  }

  // 供极少数调用点-if 结构占位；正式包无 UI 引用，保留仅为兼容
  static get TAG(): string {
    return TAG;
  }
}

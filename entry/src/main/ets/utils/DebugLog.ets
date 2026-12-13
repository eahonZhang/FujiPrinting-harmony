import { common } from '@kit.AbilityKit';
import { fileIo } from '@kit.CoreFileKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { util } from '@kit.ArkTS';
import { AppVersion } from './AppVersion';

/**
 * 调试日志：默认关闭；用户在「通用设置」打开「调试日志」后，
 * 把关键链路（连接/协议收发/状态解析/打印流程）落盘到应用沙箱，
 * 并可在设置页导出为文本文件，便于真机问题排查。
 *
 * 设计要点：
 * - 开关来自 AppStorage('debugEnabled')，经 PersistentStorage 持久化；每次写前读取，改开关即时生效。
 * - 单文件追加写，带时间戳；超过上限时保留后半段（轮转），避免无限增长。
 * - 写日志全程 try/catch 静默降级：日志失败绝不影响业务主流程。
 * - 同时保留 hilog 输出（系统日志），App 日志是给用户的可导出副本。
 */
const TAG: string = 'DebugLog';
const LOG_DIR: string = 'debug';
const LOG_FILE: string = 'app.log';
const MAX_LOG_BYTES: number = 1024 * 1024; // 1MB 上限

export class DebugLog {
  private static context: common.UIAbilityContext | null = null;
  private static writeChain: Promise<void> = Promise.resolve();

  /** 在 EntryAbility.onCreate 注入上下文 */
  static init(context: common.UIAbilityContext): void {
    DebugLog.context = context;
    try {
      const dir: string = `${context.filesDir}/${LOG_DIR}`;
      if (!fileIo.accessSync(dir)) {
        fileIo.mkdirSync(dir, true);
      }
    } catch (_e) {
      // 目录创建失败不影响业务
    }
    // 版本头：调试日志必须自证版本，便于真机日志与构建对号入座。
    // App 版本取运行时 app.json5 真值（AppVersion.get），固件版本连接成功后写入
    // AppStorage('firmwareVersion')，此处可能尚为空——连接日志段另有 PRINTER_INFO fw= 记录。
    DebugLog.log(TAG, `==== app started appVersion=${AppVersion.get()} ====`);
  }

  /** 版本汇总头（导出专用）：App 版本 + 固件版本，落在导出文本最前，不受日志轮转截断影响 */
  private static versionHeader(): string {
    const appVer: string = AppVersion.get();
    const fw: string = (AppStorage.get<string>('firmwareVersion') || '').trim();
    return `==== fuji-print log | appVersion=${appVer} | firmware=${fw.length > 0 ? fw : 'unknown(not connected)'} ====\n`;
  }

  static isEnabled(): boolean {
    return AppStorage.get<boolean>('debugEnabled') ?? false;
  }

  /** 时间戳（本地时间，便于用户对照） */
  private static stamp(): string {
    const d: Date = new Date();
    const p = (n: number): string => n < 10 ? `0${n}` : `${n}`;
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ` +
      `${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}.${p(d.getMilliseconds())}`;
  }

  /** 写一行日志（开关关闭时只走 hilog，不落盘） */
  static log(tag: string, msg: string): void {
    // 开关判断前置（v0.0.46）：关闭时直接返回，避免每次都做 stamp() 的 new Date()/格式化
    // 与 line 字符串拼接。调用方参数构造（toHex/JSON.stringify 等）无法在此层消除，
    // 但正式包由构建脚本整体剥离 DebugLog 调用，可做到零残留、零开销。
    if (!DebugLog.isEnabled()) {
      return;
    }
    const line: string = `[${DebugLog.stamp()}] [${tag}] ${msg}`;
    // 系统日志始终输出，便于 DevEco 控制台排查
    // （hilog 由各调用方按需另行输出，这里不重复，避免刷屏）
    const ctx: common.UIAbilityContext | null = DebugLog.context;
    if (!ctx) {
      return;
    }
    // 串行化写入，避免并发事务日志交错/丢行
    DebugLog.writeChain = DebugLog.writeChain.then(() => {
      DebugLog.appendLine(ctx, line + '\n');
    }).catch(() => {
      // 写失败静默
    });
  }

  private static appendLine(ctx: common.UIAbilityContext, text: string): void {
    let file: fileIo.File | undefined = undefined;
    try {
      const path: string = `${ctx.filesDir}/${LOG_DIR}/${LOG_FILE}`;
      let needTrim: boolean = false;
      try {
        const st = fileIo.statSync(path);
        needTrim = st.size > MAX_LOG_BYTES;
      } catch (_e) {
        // 文件不存在，首次创建
      }
      if (needTrim) {
        const old: string = DebugLog.readRaw(path);
        // 保留后半段，避免丢失最近的关键信息
        DebugLog.writeRaw(path, old.slice(Math.floor(old.length / 2)), false);
      }
      file = fileIo.openSync(path, fileIo.OpenMode.APPEND | fileIo.OpenMode.CREATE | fileIo.OpenMode.WRITE_ONLY);
      fileIo.writeSync(file.fd, text);
    } catch (err) {
      const e = err as BusinessError;
      // 日志失败静默降级，绝不影响业务
      void e;
    } finally {
      if (file) {
        try {
          fileIo.closeSync(file.fd);
        } catch (_e) {
          // ignore
        }
      }
    }
  }

  /** 读取文件全部文本（底层，用 openSync + readSync + TextDecoder） */
  private static readRaw(path: string): string {
    let file: fileIo.File | undefined = undefined;
    try {
      if (!fileIo.accessSync(path)) {
        return '';
      }
      const st = fileIo.statSync(path);
      if (st.size <= 0) {
        return '';
      }
      file = fileIo.openSync(path, fileIo.OpenMode.READ_ONLY);
      const buf = new ArrayBuffer(st.size);
      fileIo.readSync(file.fd, buf);
      const decoder = new util.TextDecoder();
      return decoder.decode(new Uint8Array(buf));
    } catch (_e) {
      return '';
    } finally {
      if (file) {
        try {
          fileIo.closeSync(file.fd);
        } catch (_e) {
          // ignore
        }
      }
    }
  }

  /** 写入文件文本（append=false 时截断重写） */
  private static writeRaw(path: string, text: string, append: boolean): void {
    let file: fileIo.File | undefined = undefined;
    try {
      const flags: number = append
        ? (fileIo.OpenMode.APPEND | fileIo.OpenMode.CREATE | fileIo.OpenMode.WRITE_ONLY)
        : (fileIo.OpenMode.TRUNC | fileIo.OpenMode.CREATE | fileIo.OpenMode.WRITE_ONLY);
      file = fileIo.openSync(path, flags);
      fileIo.writeSync(file.fd, text);
    } catch (_e) {
      // ignore
    } finally {
      if (file) {
        try {
          fileIo.closeSync(file.fd);
        } catch (_e) {
          // ignore
        }
      }
    }
  }

  /** 读取全部日志文本（查看/导出用），开头插入版本汇总头 */
  static readAll(): string {
    const ctx: common.UIAbilityContext | null = DebugLog.context;
    if (!ctx) {
      return '';
    }
    const body: string = DebugLog.readRaw(`${ctx.filesDir}/${LOG_DIR}/${LOG_FILE}`);
    // 空日志仍返回空串，保持「无可导出内容」判空语义（GeneralSettingsPage G7）
    if (body.length === 0) {
      return '';
    }
    return DebugLog.versionHeader() + body;
  }

  /** 清空日志 */
  static clear(): void {
    const ctx: common.UIAbilityContext | null = DebugLog.context;
    if (!ctx) {
      return;
    }
    try {
      const path: string = `${ctx.filesDir}/${LOG_DIR}/${LOG_FILE}`;
      if (fileIo.accessSync(path)) {
        fileIo.unlinkSync(path);
      }
    } catch (_e) {
      // ignore
    }
  }

  /** 导出目标文件路径（供系统分享） */
  static exportPath(): string {
    const ctx: common.UIAbilityContext | null = DebugLog.context;
    if (!ctx) {
      return '';
    }
    return `${ctx.filesDir}/${LOG_DIR}/${LOG_FILE}`;
  }

  /** 是否在调试模式下显示诊断信息（UI 用） */
  static diagVisible(): boolean {
    return DebugLog.isEnabled();
  }

  /** 给日志加一条分隔标题（便于区分多次排查） */
  static section(title: string): void {
    DebugLog.log('----', `==== ${title} ====`);
  }
}

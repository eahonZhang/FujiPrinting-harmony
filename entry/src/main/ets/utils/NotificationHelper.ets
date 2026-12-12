import { notificationManager } from '@kit.NotificationKit';
import { common, wantAgent, WantAgent } from '@kit.AbilityKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { PrinterText } from './PrinterErrors';
import { DebugLog } from './DebugLog';

const TAG: string = 'NotificationHelper';
const DOMAIN: number = 0x0000;
/** 打印通知固定 ID：同一条通知重复 publish 即更新进度，避免刷屏 */
const PRINT_NOTIFICATION_ID: number = 20261208;
/** 高等级通知渠道：SERVICE_INFORMATION 默认 LEVEL_HIGH（状态栏图标 + 横幅 + 提示音）。
 *  不指定 slot 时系统按 OTHER_TYPES(LEVEL_MIN，无图标/无横幅/无声) 处理，
 *  这正是"只有状态栏静默通知、没有横幅弹窗"的根因。依据 @ohos.notificationManager.d.ts:
 *  addSlot() 说明 + SlotType/SlotLevel 枚举（SOCIAL_COMMUNICATION / SERVICE_INFORMATION → LEVEL_HIGH）。 */
const PRINT_SLOT_TYPE: notificationManager.SlotType = notificationManager.SlotType.SERVICE_INFORMATION;

/**
 * 打印任务通知：任务提交 / 进度 / 完成 / 失败的状态反馈。
 * - 用 notificationManager 基础文本通知（ContentType.NOTIFICATION_CONTENT_BASIC_TEXT）。
 * - wantAgent 点击通知拉回应用首页（bundleName + EntryAbility 固定）。
 * - 三层静默降级：应用内开关关闭 / 系统通知未授权 / 系统不支持，均不影响打印主流程。
 */
export class NotificationHelper {
  /** 应用内开关（通用设置页「消息通知」） */
  static isEnabled(): boolean {
    return AppStorage.get<boolean>('notificationEnabled') ?? true;
  }

  /** 系统通知是否已授权 */
  static async isSystemEnabled(): Promise<boolean> {
    try {
      return await notificationManager.isNotificationEnabled();
    } catch (_e) {
      return false;
    }
  }

  /** 是否已向用户弹过系统通知授权框（持久化；官方规定用户拒绝后无法再次弹框，故只能弹一次） */
  static isPermissionAsked(): boolean {
    return AppStorage.get<boolean>('notifPermissionAsked') ?? false;
  }

  /** 开关打开时请求系统通知授权（必须在 UI 已加载后调用） */
  static async requestEnable(context: common.UIAbilityContext): Promise<boolean> {
    try {
      await notificationManager.requestEnableNotification(context);
      // 已弹过（同意或拒绝都算），后续不再重复打扰；用户拒绝后系统也不允许再次弹框
      AppStorage.setOrCreate('notifPermissionAsked', true);
      return true;
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'requestEnableNotification failed: %{public}s', JSON.stringify(e));
      // 401/1600013 等异常也视为已尝试，避免冷启动反复弹框
      AppStorage.setOrCreate('notifPermissionAsked', true);
      return false;
    }
  }

  /**
   * 首次进入程序、UI 加载完成后主动请求一次系统通知授权。
   * 修复「开关默认开但从未弹框 → publish 因未授权静默跳过」的假开问题。
   * - 已弹过：不再打扰（同意/拒绝都算）
   * - 系统已授权：记为已处理，直接返回
   * - 开关已关闭：尊重用户选择，不主动弹，但记为已处理避免每次冷启动都弹
   */
  static async requestOnStartup(context: common.UIAbilityContext): Promise<void> {
    try {
      if (NotificationHelper.isPermissionAsked()) {
        return;
      }
      if (await NotificationHelper.isSystemEnabled()) {
        AppStorage.setOrCreate('notifPermissionAsked', true);
        return;
      }
      if (!NotificationHelper.isEnabled()) {
        AppStorage.setOrCreate('notifPermissionAsked', true);
        return;
      }
      await NotificationHelper.requestEnable(context);
      hilog.info(DOMAIN, TAG, 'startup notification permission requested');
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'requestOnStartup failed: %{public}s', JSON.stringify(e));
    }
  }

  /** 点击通知回到应用 */
  private static async buildWantAgent(): Promise<WantAgent | undefined> {
    try {
      const info: wantAgent.WantAgentInfo = {
        wants: [{ bundleName: 'com.harmony.fujiprint', abilityName: 'EntryAbility' }],
        operationType: wantAgent.OperationType.START_ABILITY,
        requestCode: 0
      };
      return await wantAgent.getWantAgent(info);
    } catch (_e) {
      return undefined;
    }
  }

  /** 确保高等级通知渠道已创建（幂等：同类型 slot 只能建一次，重复 addSlot 系统会忽略/报错，故吞掉异常）。
   *  必须在 publish 前调用一次；横幅由 slot 的 LEVEL_HIGH 决定，与运行时 NotificationSetting.bannerEnabled
   *  （API 26 只读查询）无关。 */
  private static slotEnsured: boolean = false;

  private static async ensureSlot(): Promise<void> {
    if (NotificationHelper.slotEnsured) {
      return;
    }
    try {
      await notificationManager.addSlot(PRINT_SLOT_TYPE);
      DebugLog.log(TAG, `addSlot OK type=${PRINT_SLOT_TYPE} (LEVEL_HIGH → 横幅+提示音)`);
    } catch (e) {
      // 同类型 slot 只允许建一次，重复调用报错属正常；一律按"渠道已就绪"处理，不阻断发布
      DebugLog.log(TAG, `addSlot skipped=${JSON.stringify(e)} (渠道可能已存在)`);
    }
    NotificationHelper.slotEnsured = true;
  }

  /** 发布/更新一条打印通知 */
  static async publish(title: string, text: string): Promise<void> {
    try {
      if (!NotificationHelper.isEnabled()) {
        DebugLog.log(TAG, `publish skipped: 应用内通知开关关闭 (${title})`);
        return;
      }
      if (!(await NotificationHelper.isSystemEnabled())) {
        DebugLog.log(TAG, `publish skipped: 系统通知未授权 (${title})，请到系统设置开启本应用通知`);
        return;
      }
      // 先建高等级渠道，再发布时显式指定 slot 类型 —— 两者缺一都会退回无横幅的默认渠道
      await NotificationHelper.ensureSlot();
      const agent: WantAgent | undefined = await NotificationHelper.buildWantAgent();
      const request: notificationManager.NotificationRequest = {
        id: PRINT_NOTIFICATION_ID,
        notificationSlotType: PRINT_SLOT_TYPE,
        wantAgent: agent,
        content: {
          notificationContentType: notificationManager.ContentType.NOTIFICATION_CONTENT_BASIC_TEXT,
          normal: { title: title, text: text }
        }
      };
      await notificationManager.publish(request);
      hilog.info(DOMAIN, TAG, `notification published: ${title}`);
      DebugLog.log(TAG, `notification published: ${title} / ${text}`);
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'publish failed: %{public}s', JSON.stringify(e));
      DebugLog.log(TAG, `publish failed=${JSON.stringify(e)} (${title})`);
    }
  }

  /** 任务提交/开始 */
  static async notifyStart(total: number): Promise<void> {
    await NotificationHelper.publish('富士小俏印 · 打印任务已提交', `共 ${total} 张，正在准备…`);
  }

  /** 进度：沿用同一 ID 更新，避免多条通知刷屏 */
  static async notifyProgress(printed: number, total: number): Promise<void> {
    await NotificationHelper.publish('富士小俏印 · 打印中', `已完成 ${printed}/${total} 张`);
  }

  /** 完成 / 中断 */
  static async notifyFinish(done: boolean, printed: number, total: number, detail: string): Promise<void> {
    const title: string = done ? '富士小俏印 · 打印完成' : '富士小俏印 · 打印中断';
    const text: string = done
      ? `已完成 ${printed}/${total} 张，${PrinterText.REMOVE_PHOTO}`
      : `已完成 ${printed}/${total} 张${detail.length > 0 ? `：${detail}` : ''}`;
    await NotificationHelper.publish(title, text);
  }
}

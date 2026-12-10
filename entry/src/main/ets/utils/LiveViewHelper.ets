import { liveViewManager } from '@kit.LiveViewKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { DebugLog } from './DebugLog';

const TAG: string = 'LiveViewHelper';
const DOMAIN: number = 0x0000;

/**
 * 打印实况窗：把打印进度投送到状态栏胶囊 / 通知面板 / 锁屏，参考 PPR 打印流程的阶段推进。
 * - 用 PROGRESS 场景 + 进度可视化模板（LAYOUT_TYPE_PROGRESS）+ 进度胶囊。
 * - 全程 try/catch + isLiveViewEnabled 预检：用户关闭实况窗权限或系统不支持时静默降级，
 *   绝不影响打印主流程。
 * - sequence 递增：update/stop 的版本号必须大于当前，否则系统会拒绝。
 */
export class LiveViewHelper {
  private static readonly VIEW_ID: number = 20261208;
  private static sequence: number = 0;
  private static active: boolean = false;
  private static enabledChecked: boolean = false;
  private static enabled: boolean = false;

  /** 构造带进度的实况窗对象；status=1 表示进行中，-1 表示结束 */
  private static build(title: string, content: string, progress: number, status: number): liveViewManager.LiveView {
    LiveViewHelper.sequence += 1;
    const rich: liveViewManager.RichText = { text: content, textColor: '#FFE60012' };
    const layout: liveViewManager.ProgressLayout = {
      layoutType: liveViewManager.LayoutType.LAYOUT_TYPE_PROGRESS,
      progress: progress,
      color: '#FFE60012'
    };
    const capsule: liveViewManager.ProgressCapsule = {
      type: liveViewManager.CapsuleType.CAPSULE_TYPE_PROGRESS,
      status: status,
      progress: progress,
      max: 100
    };
    const primary: liveViewManager.PrimaryData = {
      title: title,
      content: [rich],
      keepTime: 60,
      layoutData: layout
    };
    const data: liveViewManager.LiveViewData = { primary: primary, capsule: capsule };
    return {
      id: LiveViewHelper.VIEW_ID,
      event: 'PROGRESS',
      sequence: LiveViewHelper.sequence,
      isMute: true,
      liveViewData: data
    };
  }

  /** 预检：系统实况窗开关是否开启（只查一次） */
  private static async checkEnabled(): Promise<boolean> {
    if (LiveViewHelper.enabledChecked) {
      return LiveViewHelper.enabled;
    }
    try {
      LiveViewHelper.enabled = await liveViewManager.isLiveViewEnabled();
    } catch (e) {
      LiveViewHelper.enabled = false;
      DebugLog.log(TAG, `isLiveViewEnabled failed=${JSON.stringify(e)}`);
    }
    DebugLog.log(TAG, `isLiveViewEnabled=${LiveViewHelper.enabled}`);
    LiveViewHelper.enabledChecked = true;
    return LiveViewHelper.enabled;
  }

  /** 打印开始：创建实况窗 */
  static async start(total: number): Promise<void> {
    try {
      if (!(await LiveViewHelper.checkEnabled())) {
        DebugLog.log(TAG, 'start skipped: 系统实况窗开关未开启（设置>应用>实况窗）');
        return;
      }
      // 若上一轮未正常结束，先停止，避免 1003500006 already exists
      if (LiveViewHelper.active) {
        await LiveViewHelper.stop('', 0, 0);
      }
      // sequence 必须单调递增：重置为 0 会让新序号小于系统当前值而被拒绝
      // （上一轮 stop 失败但系统实况窗仍在时会触发）。build() 已自增，这里不重置。
      await liveViewManager.startLiveView(
        LiveViewHelper.build('富士小俏印 · 打印中', `正在准备 ${total} 张照片`, 0, 1));
      LiveViewHelper.active = true;
      hilog.info(DOMAIN, TAG, 'live view started');
      DebugLog.log(TAG, `startLiveView OK total=${total}（若状态栏无实况窗，说明该场景未获AGC权益或机型不支持）`);
    } catch (e) {
      LiveViewHelper.active = false;
      hilog.warn(DOMAIN, TAG, 'startLiveView failed: %{public}s', JSON.stringify(e));
      DebugLog.log(TAG, `startLiveView failed=${JSON.stringify(e)}（1003500005=未在AGC开通实况窗权益/Profile未含权益，个人签名无法开通；此时以消息通知作为状态反馈通道）`);
    }
  }

  /** 打印进度更新：printed/total -> 百分比 */
  static async update(printed: number, total: number): Promise<void> {
    if (!LiveViewHelper.active) {
      return;
    }
    try {
      const pct: number = total > 0 ? Math.min(100, Math.max(0, Math.round(printed * 100 / total))) : 0;
      await liveViewManager.updateLiveView(
        LiveViewHelper.build('富士小俏印 · 打印中', `正在打印 ${printed}/${total} 张`, pct, 1));
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'updateLiveView failed: %{public}s', JSON.stringify(e));
      DebugLog.log(TAG, `updateLiveView failed=${JSON.stringify(e)}`);
    }
  }

  /** 打印结束：done=true 完成，否则中断；结束即停止实况窗 */
  static async finish(done: boolean, printed: number, total: number): Promise<void> {
    if (!LiveViewHelper.active) {
      return;
    }
    const content: string = done ? `打印完成 ${printed}/${total} 张` : `打印中断（${printed}/${total}）`;
    DebugLog.log(TAG, `finish done=${done} content=${content}`);
    await LiveViewHelper.stop(content, done ? 100 : 0, -1);
  }

  private static async stop(content: string, progress: number, status: number): Promise<void> {
    try {
      await liveViewManager.stopLiveView(LiveViewHelper.build('富士小俏印 · 打印', content, progress, status));
      hilog.info(DOMAIN, TAG, 'live view stopped');
    } catch (e) {
      hilog.warn(DOMAIN, TAG, 'stopLiveView failed: %{public}s', JSON.stringify(e));
      DebugLog.log(TAG, `stopLiveView failed=${JSON.stringify(e)}`);
    } finally {
      LiveViewHelper.active = false;
    }
  }
}

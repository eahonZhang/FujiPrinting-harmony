import { common } from '@kit.AbilityKit';
import { fileIo, picker } from '@kit.CoreFileKit';
import { BusinessError, pasteboard } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { ThemeHelper } from '../utils/ThemeHelper';
import { PickerHelper } from '../utils/PickerHelper';
import { NotificationHelper } from '../utils/NotificationHelper';
import { AppVersion } from '../utils/AppVersion';
import { DebugLog } from '../utils/DebugLog';
import { NavBar } from '../components/NavBar';
import { PrinterText } from '../utils/PrinterErrors';
import { AmbientLight } from '../components/AmbientLight';
import { LightStyle } from '../utils/LightStyle';
import { ImmersiveHelper } from '../utils/ImmersiveHelper';

const TAG: string = 'GeneralSettingsPage';
const DOMAIN: number = 0x0000;

/**
 * 通用设置（与打印业务无关）：消息通知、光感强度、清理缓存、开源许可与协议文档。
 * 打印业务相关设置已迁至「打印设置」页；使用帮助入口统一在打印设置页（源码 help_layout 落点）。
 */
@Component
export struct GeneralSettingsPage {
  @StorageLink('notificationEnabled') @Watch('onNotificationToggle') notificationEnabled: boolean = true;
  @StorageLink('currentPage') currentPage: string = 'profile';
  @StorageLink('webReturn') webReturn: string = 'generalSettings';
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  @State themeTick: number = 0;
  @StorageProp('immersiveLightLevel') lightLevel: string = 'adaptive';
  @StorageLink('cacheSize') cacheSize: string = '—';
  @StorageLink('debugEnabled') @Watch('onDebugToggle') debugEnabled: boolean = false;
  @State clearing: boolean = false;
  @State notifPending: boolean = false;
  @State logLines: number = 0;

  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }

  /** 开关打开时请求系统通知授权；失败则回滚开关并提示 */
  async onNotificationToggle(): Promise<void> {
    if (!this.notificationEnabled || this.notifPending) {
      return;
    }
    this.notifPending = true;
    const ok: boolean = await NotificationHelper.requestEnable(this.context);
    this.notifPending = false;
    if (!ok) {
      this.notificationEnabled = false;
    }
    // 授权结果由开关状态自反馈；源码无对应交互提示，不使用自造文案
    hilog.info(DOMAIN, TAG, `notification toggle result=${ok}`);
  }

  /** 调试开关：打开时写一条标记，方便在日志里区分开关时段 */
  onDebugToggle(): void {
    // 「调试日志已开启/关闭」是 DebugLog 的分节锚点（真机排查依赖），属日志内容而非 UI 提示文案
    DebugLog.section(this.debugEnabled ? '调试日志已开启' : '调试日志已关闭');
    this.logLines = DebugLog.readAll().split('\n').length - 1;
  }

  aboutToAppear(): void {
    this.cacheSize = this.computeCacheSize();
    this.logLines = DebugLog.readAll().split('\n').length - 1;
  }

  /** 导出日志：复制到剪贴板，用户可直接粘贴发给我排查；同时落一份到缓存目录供文件分享 */
  exportLog(): void {
    const text: string = DebugLog.readAll();
    if (text.length === 0) {
      // 无日志也给出明确反馈，避免"点了没反应"的错觉
      ImmersiveHelper.showToast('暂无调试日志，请先打开调试开关');
      hilog.info(DOMAIN, TAG, 'exportLog skipped: no debug log');
      return;
    }
    try {
      const data = pasteboard.createData(pasteboard.MIMETYPE_TEXT_PLAIN, text);
      pasteboard.getSystemPasteboard().setData(data);
      // 同时写一份到缓存目录，便于需要时按文件分享（`exportPath()` 给出沙箱路径）
      try {
        const src: string = DebugLog.exportPath();
        if (src.length > 0 && fileIo.accessSync(src)) {
          fileIo.copyFileSync(src, `${this.context.cacheDir}/debug-log.txt`);
        }
      } catch (_e) {
        // 副本写入失败不影响剪贴板导出
      }
      // 剪贴板操作无系统 UI 反馈，这里显式 toast，让用户知道已复制
      ImmersiveHelper.showToast(`调试日志已复制到剪贴板（${this.logLines} 行）`);
      hilog.info(DOMAIN, TAG, `debug log exported, ${text.length} chars`);
    } catch (err) {
      const e = err as BusinessError;
      ImmersiveHelper.showToast('导出失败，请重试');
      hilog.error(DOMAIN, TAG, `exportLog failed: ${JSON.stringify(e)}`);
    }
  }

  /** 另存日志为 txt 文件：日志较大时剪贴板不便，用文件选择器保存到用户指定位置 */
  async saveLogToFile(): Promise<void> {
    const text: string = DebugLog.readAll();
    if (text.length === 0) {
      hilog.info(DOMAIN, TAG, 'saveLogToFile skipped: no debug log');
      return;
    }
    try {
      // 时间戳文件名，避免多次导出互相覆盖
      const ts: string = new Date().toISOString().replace(/[-:T]/g, '').slice(0, 14);
      const docPicker = new picker.DocumentViewPicker(this.context);
      const opts: picker.DocumentSaveOptions = {
        newFileNames: [`fuji-log-${ts}.txt`],
        // fileSuffixChoices 的后缀必须带点（官方格式 '描述|.后缀'）。
        // 旧写法 '文本文件|txt' 少了点，Picker 会把主名与裸后缀直接拼接，
        // 导出成 fuji-log-xxxxx.txttxt（扩展名黏在文件名后），因此补上点号。
        fileSuffixChoices: ['文本文件|.txt']
      };
      const uris: string[] = await docPicker.save(opts);
      if (uris.length === 0) {
        return; // 用户取消，不提示失败
      }
      const file = fileIo.openSync(uris[0], fileIo.OpenMode.WRITE_ONLY | fileIo.OpenMode.TRUNC);
      try {
        fileIo.writeSync(file.fd, text);
      } finally {
        fileIo.closeSync(file.fd);
      }
      hilog.info(DOMAIN, TAG, `debug log saved to file, ${text.length} chars`);
    } catch (err) {
      const e = err as BusinessError;
      // 用户主动取消选择器（code=1）属正常操作，静默返回
      if (e.code === 1) {
        return;
      }
      hilog.error(DOMAIN, TAG, `saveLogToFile failed: ${JSON.stringify(e)}`);
    }
  }

  /** 清空日志 */
  clearLog(): void {
    DebugLog.clear();
    this.logLines = 0;   // 行数归零即为 UI 反馈，源码无对应完成提示
  }

  private computeCacheSize(): string {
    let total: number = 0;
    try {
      const files: string[] = fileIo.listFileSync(this.context.cacheDir, { recursion: true, listNum: 5000 });
      for (const name of files) {
        try {
          const st = fileIo.statSync(`${this.context.cacheDir}/${name}`);
          if (st.isFile()) {
            total += st.size;
          }
        } catch (_e) {
          // 忽略单个文件错误
        }
      }
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `computeCacheSize failed: ${JSON.stringify(e)}`);
    }
    if (total >= 1024 * 1024) {
      return `${(total / 1024 / 1024).toFixed(1)}MB`;
    }
    return `${Math.max(1, Math.round(total / 1024))}KB`;
  }

  private clearCache(): void {
    if (this.clearing) {
      return;
    }
    this.clearing = true;
    let count: number = 0;
    try {
      const files: string[] = fileIo.listFileSync(this.context.cacheDir, { recursion: true, listNum: 5000 });
      for (const name of files) {
        const full = `${this.context.cacheDir}/${name}`;
        try {
          if (fileIo.statSync(full).isFile()) {
            fileIo.unlinkSync(full);
            count++;
          }
        } catch (_e) {
          // 忽略单个文件错误
        }
      }
    } catch (err) {
      const e = err as BusinessError;
      hilog.error(DOMAIN, TAG, `clearCache failed: ${JSON.stringify(e)}`);
    }
    this.clearing = false;
    this.cacheSize = this.computeCacheSize();   // 缓存数值刷新即为 UI 反馈（源码 cleanCacheDialog 静默）
    hilog.info(DOMAIN, TAG, `cache cleared, ${count} files`);
  }

  private openDoc(key: string): void {
    AppStorage.setOrCreate('webDocKey', key);
    this.webReturn = 'generalSettings';
    this.currentPage = 'web';
  }

  private pickLightLevel(): void {
    const opts: string[] = ['跟随系统', '均衡', '高', '关闭'];
    const vals: string[] = ['adaptive', 'balanced', 'high', 'weak'];
    PickerHelper.showSingle('光感强度', opts, Math.max(0, vals.indexOf(this.lightLevel)), this.dark, (idx: number) => {
      AppStorage.setOrCreate('immersiveLightLevel', vals[idx]);   // lightLabel() 刷新即为 UI 反馈
    });
  }

  private lightLabel(): string {
    if (this.lightLevel === 'adaptive') {
      return '跟随系统';
    }
    if (this.lightLevel === 'balanced') {
      return '均衡';
    }
    if (this.lightLevel === 'high') {
      return '高';
    }
    return '关闭';
  }

  @Builder
  RowItem(label: string, sub: string, hasArrow: boolean, value: string = '') {
    Row() {
      Column({ space: 3 }) {
        Text(label)
          .fontSize(16)
          .fontWeight(FontWeight.Medium)
          .fontColor(ThemeHelper.textPrimary(this.dark))
        if (sub.length > 0) {
          Text(sub)
            .fontSize(13)
            .fontColor(ThemeHelper.accent(this.dark))
        }
      }
      .alignItems(HorizontalAlign.Start)
      .layoutWeight(1)

      if (value.length > 0) {
        Text(value)
          .fontSize(14)
          .fontColor(ThemeHelper.textHint(this.dark))
          .margin({ right: 8 })
      }
      if (hasArrow) {
        Text('›')
          .fontSize(26)
          .fontColor(ThemeHelper.textHint(this.dark))
      }
    }
    .width('100%')
    .padding({ top: 14, bottom: 14 })
    .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
  }

  @Builder
  SwitchItem(label: string, sub: string, checked: boolean, onChange: (v: boolean) => void) {
    Row() {
      Column({ space: 3 }) {
        Text(label)
          .fontSize(16)
          .fontWeight(FontWeight.Medium)
          .fontColor(ThemeHelper.textPrimary(this.dark))
        if (sub.length > 0) {
          Text(sub)
            .fontSize(13)
            .fontColor(ThemeHelper.textHint(this.dark))
        }
      }
      .alignItems(HorizontalAlign.Start)
      .layoutWeight(1)
      Toggle({ type: ToggleType.Switch, isOn: checked })
        .selectedColor(ThemeHelper.accent(this.dark))
        .onChange(onChange)
    }
    .width('100%')
    .padding({ top: 12, bottom: 12 })
    .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
  }

  build() {
    Column({ space: 0 }) {
      AmbientLight({ dark: this.dark, level: this.lightLevel })
      NavBar({ title: '通用设置', dark: this.dark, fontSize: 18, onBack: () => {
        this.currentPage = 'profile';
      } })
      .width('100%')
      .height(52)

      Scroll() {
        Column({ space: 0 }) {
          // 消息通知
          this.SwitchItem('消息通知', '打印任务的提交、进度与完成状态反馈', this.notificationEnabled,
            (isOn: boolean) => { this.notificationEnabled = isOn; })

          // 光感强度（合并为唯一一项，底部滚轮下拉）：动态值内联，Text 直读状态保证即时刷新
          Row() {
            Column({ space: 3 }) {
              Text('光感强度')
                .fontSize(16)
                .fontWeight(FontWeight.Medium)
                .fontColor(ThemeHelper.textPrimary(this.dark))
              Text('设备支持时生效')
                .fontSize(13)
                .fontColor(ThemeHelper.accent(this.dark))
            }
            .alignItems(HorizontalAlign.Start)
            .layoutWeight(1)
            Text(this.lightLabel())
              .fontSize(14)
              .fontColor(ThemeHelper.textHint(this.dark))
              .margin({ right: 8 })
            Text('›').fontSize(26).fontColor(ThemeHelper.textHint(this.dark))
          }
          .width('100%')
          .padding({ top: 14, bottom: 14 })
          .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.pickLightLevel(); })

          // 清理缓存：动态值内联
          Row() {
            Column({ space: 3 }) {
              Text('清理缓存')
                .fontSize(16)
                .fontWeight(FontWeight.Medium)
                .fontColor(ThemeHelper.textPrimary(this.dark))
              Text('删除编辑产生的临时图片')
                .fontSize(13)
                .fontColor(ThemeHelper.accent(this.dark))
            }
            .alignItems(HorizontalAlign.Start)
            .layoutWeight(1)
            Text(this.clearing ? '清理中…' : this.cacheSize)
              .fontSize(14)
              .fontColor(ThemeHelper.textHint(this.dark))
              .margin({ right: 8 })
            Text('›').fontSize(26).fontColor(ThemeHelper.textHint(this.dark))
          }
          .width('100%')
          .padding({ top: 14, bottom: 14 })
          .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.clearCache(); })

          // #debug-ui-begin （正式包构建脚本会剥离本标记到 #debug-ui-end 之间的全部内容）
          // 调试日志（默认关闭；开启后记录连接/协议/打印关键链路，可导出排查）
          this.SwitchItem('调试日志', '记录连接与打印关键过程，用于问题排查', this.debugEnabled,
            (isOn: boolean) => { this.debugEnabled = isOn; })

          if (this.debugEnabled) {
            Row() {
              Column({ space: 3 }) {
                Text('导出调试日志')
                  .fontSize(16)
                  .fontWeight(FontWeight.Medium)
                  .fontColor(ThemeHelper.textPrimary(this.dark))
                Text('复制到剪贴板，适合短日志直接粘贴发送')
                  .fontSize(13)
                  .fontColor(ThemeHelper.accent(this.dark))
              }
              .alignItems(HorizontalAlign.Start)
              .layoutWeight(1)
              Text(`${this.logLines} 行`)
                .fontSize(14)
                .fontColor(ThemeHelper.textHint(this.dark))
                .margin({ right: 8 })
              Text('›').fontSize(26).fontColor(ThemeHelper.textHint(this.dark))
            }
            .width('100%')
            .padding({ top: 14, bottom: 14 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.exportLog(); })

            Row() {
              this.RowItem('保存日志为文件', '长日志另存为 txt，便于发送与留存', true)
            }
            .width('100%')
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.saveLogToFile(); })

            Row() {
              this.RowItem('清空调试日志', '删除已记录的日志内容', true)
            }
            .width('100%')
            .clickEffect(LightStyle.clickEffect())
            .onClick(() => { this.clearLog(); })
          }
          // #debug-ui-end

          // 使用帮助入口统一在「打印设置」页（源码 MainActivity:1077 help_layout 落点），
          // 本页不再重复放置，避免两处设置都有"使用帮助"。

          // 开源许可与声明
          Row() {
            this.RowItem('开源许可与声明', '', true)
          }
          .width('100%')
          .clickEffect(LightStyle.clickEffect())
          .onClick(() => { this.openDoc('license'); })

          Column({ space: 6 }) {
            Text(`APP版本：${AppVersion.get()}（鸿蒙版）`)
              .fontSize(12)
              .fontColor(ThemeHelper.textHint(this.dark))
            Text('参考安卓版实现，与富士胶片无隶属关系')
              .fontSize(12)
              .fontColor(ThemeHelper.textHint(this.dark))
            // 源码 MainActivity:1225-1266 六个文档入口（逐字标题，逐条对应 assets HTML）
            Text(PrinterText.PRIVACY)
              .fontSize(12).fontColor(ThemeHelper.linkColor(this.dark)).lineHeight(20)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.openDoc('privacy'); })
            Text(PrinterText.SERVICE_PRIVACY_ABSTRACT)
              .fontSize(12).fontColor(ThemeHelper.linkColor(this.dark)).lineHeight(20)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.openDoc('servicePrivacyAbstract'); })
            Text(PrinterText.APPENDIX1)
              .fontSize(12).fontColor(ThemeHelper.linkColor(this.dark)).lineHeight(20)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.openDoc('appendix1'); })
            Text(PrinterText.APPENDIX3)
              .fontSize(12).fontColor(ThemeHelper.linkColor(this.dark)).lineHeight(20)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.openDoc('appendix3'); })
            Text(PrinterText.SERVICE)
              .fontSize(12).fontColor(ThemeHelper.linkColor(this.dark)).lineHeight(20)
              .clickEffect(LightStyle.clickEffect())
              .onClick(() => { this.openDoc('service'); })
            // 使用帮助：统一在「打印设置」页入口，本页文档链接区只列法律/协议类文档
          }
          .alignItems(HorizontalAlign.Start)
          .margin({ top: 24, bottom: 40 })
        }
        .width('calc(100% - 32vp)')
        .padding({ left: 14, right: 14, top: 6, bottom: 6 })
        .backgroundColor(LightStyle.glassBg(this.dark, this.lightLevel))
        .backdropBlur(LightStyle.blurRadius(this.lightLevel))
        .border({ width: 1, color: LightStyle.glassEdge(this.dark, this.lightLevel) })
        .borderRadius(20)
        .shadow({ radius: LightStyle.shadowRadius(this.lightLevel), color: LightStyle.shadowColor(this.dark, this.lightLevel), offsetX: 0, offsetY: 8 })
        .margin({ left: 16, right: 16, top: 12, bottom: 24 })
      }
      .scrollable(ScrollDirection.Vertical)
      .edgeEffect(EdgeEffect.Spring, { alwaysEnabled: true })
      .layoutWeight(1)
    }
    .width('100%')
    .height('100%')
    .backgroundColor(ThemeHelper.pageBg(this.dark))
    .key(`general_settings_v${this.themeTick}`)
    .expandSafeArea([SafeAreaType.SYSTEM], [SafeAreaEdge.BOTTOM])
  }
}

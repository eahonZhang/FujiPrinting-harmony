import { common } from '@kit.AbilityKit';
import { fileIo } from '@kit.CoreFileKit';
import { BusinessError } from '@kit.BasicServicesKit';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { ThemeHelper } from '../utils/ThemeHelper';

const TAG: string = 'SettingsDrawer';
const DOMAIN: number = 0x0000;

/**
 * 侧边抽屉：高保真还原安卓版「打印机设置」菜单。
 * 字段用 @StorageLink 直接绑定全局状态，避免父子组件双向绑定写法差异。
 */
@Component
export struct SettingsDrawer {
  @StorageLink('drawerOpen') isOpen: boolean = false;
  @StorageLink('selectedModel') selectedModel: string = '小俏印（一代）';
  @StorageLink('isConnected') isConnected: boolean = false;
  @StorageLink('fujiAutoFix') fujiAutoFix: boolean = false;
  @StorageLink('userExperience') userExperience: boolean = false;
  @StorageLink('currentPage') currentPage: string = 'home';
  @StorageLink('dateStampMode') dateStampMode: string = 'off';
  @StorageLink('stampColor') stampColor: string = 'white';
  @StorageLink('firmwareVersion') firmwareVersion: string = '';
  @StorageLink('cacheSize') cacheSize: string = '—';
  // 唯一深浅色驱动源，直接对齐 legado3-harmony：页面所有配色读 @StorageLink('appDarkMode')。
  @StorageLink('appDarkMode') @Watch('onAppDarkModeChanged') dark: boolean = false;
  // 主题切换强制重建开关（保留双保险：状态变量刷新 + 子树重建）
  @State themeTick: number = 0;
  onAppDarkModeChanged(): void {
    this.themeTick += 1;
  }

  @State showDateOptions: boolean = false;
  @State clearing: boolean = false;
  onConnect?: () => void;

  private context: common.UIAbilityContext = getContext(this) as common.UIAbilityContext;

  aboutToAppear(): void {
    this.cacheSize = this.computeCacheSize();
  }

  private markCacheDirty(): void {
    this.cacheSize = this.computeCacheSize();
  }

  /** 统计缓存目录占用 */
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

  /** 清理缓存目录中的文件（保留目录结构） */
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
    this.cacheSize = this.computeCacheSize();
    hilog.info(DOMAIN, TAG, `cache cleared, ${count} files`);
  }

  private openDoc(key: string): void {
    AppStorage.setOrCreate('webDocKey', key);
    this.isOpen = false;
    this.currentPage = 'web';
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
  DateChip(label: string, value: string) {
    Text(label)
      .fontSize(12)
      .fontColor(this.dateStampMode === value ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
      .padding({ left: 12, right: 12, top: 5, bottom: 5 })
      .backgroundColor(this.dateStampMode === value ? ThemeHelper.accentSoftBg(this.dark) : ThemeHelper.subtleBg(this.dark))
      .border({ width: 1, color: this.dateStampMode === value ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
      .borderRadius(12)
      .onClick(() => {
        this.dateStampMode = value;
      })
  }

  build() {
    Stack() {
      // 遮罩
      if (this.isOpen) {
        Row()
          .width('100%')
          .height('100%')
          .backgroundColor('#99000000')
          .onClick(() => {
            this.isOpen = false;
          })
      }

      // 抽屉面板
      Column({ space: 0 }) {
        // 顶部 FUJIFILM + 菜单标题
        Column() {
          Row() {
            Text('FUJI').fontSize(26).fontWeight(FontWeight.Bolder).fontColor(ThemeHelper.textPrimary(this.dark)).letterSpacing(-1)
            Text('I').fontSize(26).fontWeight(FontWeight.Bolder).fontColor('#E60012').letterSpacing(-1)
            Text('FILM').fontSize(26).fontWeight(FontWeight.Bolder).fontColor(ThemeHelper.textPrimary(this.dark)).letterSpacing(-1)
          }
          .margin({ bottom: 22 })

          Text('打印机设置')
            .fontSize(22)
            .fontWeight(FontWeight.Bold)
            .fontColor(ThemeHelper.textPrimary(this.dark))
            .alignSelf(ItemAlign.Start)
        }
        .width('100%')
        .padding({ top: 20, left: 22, right: 22, bottom: 8 })

        Scroll() {
          Column({ space: 0 }) {
            this.RowItem('打印机软件版本',
              this.isConnected ? (this.firmwareVersion.length > 0 ? this.firmwareVersion : '已连接') : '未连接打印机', false)
            Row() {
              this.RowItem('打印机机型选择', '', true, this.selectedModel)
            }
            .width('100%')
            .onClick(() => {
              this.isOpen = false;
              this.currentPage = 'model';
            })
            Row() {
              this.RowItem('连接打印机', '', true)
            }
            .width('100%')
            .onClick(() => {
              this.isOpen = false;
              this.onConnect?.();
            })
            Row() {
              this.RowItem('打印机Wi-Fi热点设置', '', true)
            }
            .width('100%')
            .onClick(() => {
              this.isOpen = false;
              this.currentPage = 'wifi';
            })
            Row() {
              this.RowItem('路由器模式(Infra Mode)设置', '', true)
            }
            .width('100%')
            .onClick(() => {
              this.isOpen = false;
              this.currentPage = 'wifi';
            })
            Row() {
              this.RowItem('自动关机设置', '', true, '10/30分钟')
            }
            .width('100%')
            .onClick(() => {
              this.isOpen = false;
              this.currentPage = 'maintenance';
            })
            Row() {
              this.RowItem('打印机固件更新', '需官方固件包，暂未开放', true)
            }
            .width('100%')
            .onClick(() => {
              this.isOpen = false;
              this.currentPage = 'maintenance';
            })
            Row() {
              this.RowItem('打印机内置相册', '浏览打印机存储中的照片', true)
            }
            .width('100%')
            .onClick(() => {
              this.isOpen = false;
              this.currentPage = 'printerAlbum';
            })

            // 照片日期设置（可展开）
            Column({ space: 8 }) {
              Row() {
                this.RowItem('照片增加日期设置', '', true,
                  this.dateStampMode === 'off' ? '关闭' : (this.dateStampMode === 'date' ? '日期' : '日期+时间'))
              }
              .width('100%')
              .onClick(() => {
                this.showDateOptions = !this.showDateOptions;
              })

              if (this.showDateOptions) {
                Row({ space: 8 }) {
                  this.DateChip('关闭', 'off')
                  this.DateChip('日期', 'date')
                  this.DateChip('日期 + 时间', 'datetime')
                }
                .width('100%')
                Row({ space: 8 }) {
                  Text('颜色').fontSize(12).fontColor(ThemeHelper.textHint(this.dark))
                  Text('白色')
                    .fontSize(12)
                    .fontColor(this.stampColor === 'white' ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
                    .padding({ left: 10, right: 10, top: 4, bottom: 4 })
                    .border({ width: 1, color: this.stampColor === 'white' ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
                    .borderRadius(10)
                    .onClick(() => { this.stampColor = 'white'; })
                  Text('橙色')
                    .fontSize(12)
                    .fontColor(this.stampColor === 'orange' ? ThemeHelper.accent(this.dark) : ThemeHelper.textSecondary(this.dark))
                    .padding({ left: 10, right: 10, top: 4, bottom: 4 })
                    .border({ width: 1, color: this.stampColor === 'orange' ? ThemeHelper.accent(this.dark) : ThemeHelper.divider(this.dark) })
                    .borderRadius(10)
                    .onClick(() => { this.stampColor = 'orange'; })
                }
                .width('100%')
                .padding({ bottom: 10 })
              }
            }
            .width('100%')
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })

            // 开关项
            Row() {
              Text('富士自动修正功能')
                .fontSize(16)
                .fontWeight(FontWeight.Medium)
                .fontColor(ThemeHelper.textPrimary(this.dark))
                .layoutWeight(1)
              Toggle({ type: ToggleType.Switch, isOn: this.fujiAutoFix })
                .selectedColor(ThemeHelper.accent(this.dark))
                .onChange((isOn: boolean) => {
                  this.fujiAutoFix = isOn;
                })
            }
            .width('100%')
            .padding({ top: 10, bottom: 10 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })

            Row() {
              this.RowItem('清理缓存', '删除编辑产生的临时图片', true,
                this.clearing ? '清理中…' : this.cacheSize)
            }
            .width('100%')
            .onClick(() => {
              this.clearCache();
            })

            Row() {
              Text('用户体验计划')
                .fontSize(16)
                .fontWeight(FontWeight.Medium)
                .fontColor(ThemeHelper.textPrimary(this.dark))
                .layoutWeight(1)
              Toggle({ type: ToggleType.Switch, isOn: this.userExperience })
                .selectedColor(ThemeHelper.accent(this.dark))
                .onChange((isOn: boolean) => {
                  this.userExperience = isOn;
                })
            }
            .width('100%')
            .padding({ top: 10, bottom: 10 })
            .border({ width: { bottom: 0.5 }, color: ThemeHelper.divider(this.dark) })

            Row() {
              this.RowItem('使用帮助', '连接/打印/常见问题', true)
            }
            .width('100%')
            .onClick(() => { this.openDoc('help'); })

            Row() {
              this.RowItem('开源许可与声明', '', true)
            }
            .width('100%')
            .onClick(() => { this.openDoc('license'); })

            // 底部信息
            Column({ space: 6 }) {
              Text('APP版本：1.0.20（鸿蒙版）')
                .fontSize(12)
                .fontColor(ThemeHelper.textHint(this.dark))
              Text('参考安卓版实现，与富士胶片无隶属关系')
                .fontSize(12)
                .fontColor(ThemeHelper.textHint(this.dark))
              Text('《隐私政策》 《用户协议》 《开源许可》')
                .fontSize(11)
                .fontColor('#7B9CE8')
                .lineHeight(18)
                .onClick(() => { this.openDoc('privacy'); })
            }
            .alignItems(HorizontalAlign.Start)
            .margin({ top: 24, bottom: 30 })
          }
          .width('100%')
          .padding({ left: 22, right: 22 })
        }
        .scrollable(ScrollDirection.Vertical)
        .layoutWeight(1)
      }
      .width('86%')
      .height('100%')
      .backgroundColor(ThemeHelper.pageBg(this.dark))
      .alignItems(HorizontalAlign.Start)
      .translate({ x: this.isOpen ? 0 : -400, y: 0 })
      .animation({ duration: 260, curve: Curve.EaseOut })
      // 关闭时彻底不渲染、不参与命中测试，否则全屏覆盖层会吞掉下层页面（如机型页）的点击
      .visibility(this.isOpen ? Visibility.Visible : Visibility.None)
    }
    .width('100%')
    .height('100%')
    .alignContent(Alignment.TopStart)
    .key(`theme_drawer_${this.themeTick}`) // 主题重建开关
  }
}

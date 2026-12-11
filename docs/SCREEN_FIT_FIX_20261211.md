# v0.0.33 —— 屏幕适配修复（全宽卡片右边界被裁）

> 日期：2026-12-11　版本：`0.0.33`（versionCode `10000033`）
> 触发：用户截图反馈「关于」「通用设置」两页玻璃卡片右边看不到边界，并要求排查其他页面是否有同样问题。

## 1. 结论

**是同一个 bug，共 7 个页面受影响；另有 1 个页面存在同类宽度累加问题，一并修复。**

v0.0.32 给玻璃卡片追加样式链时，把 `.margin({ left: 16, right: 16 })` 加在原本已经是 `.width('100%')` 的容器上。ArkUI 里百分比宽度参考父容器内容区，而 margin 在组件宽度之外额外占位，于是卡片整体宽度 = 100% + 32vp，右侧 16vp 被父容器裁掉 —— 这就是截图里左边缘圆角可见、右边缘描边/圆角/阴影都看不到的原因。用户看到的现象与代码完全对应，不是屏幕兼容性玄学。

## 2. 依据（不是猜测）

OpenHarmony《尺寸设置》文档（[ts-universal-attributes-size.md](https://gitee.com/openharmony/docs/blob/0362fcfb34c68910e7f75c7f86ee4eb266d1471f/zh-cn/application-dev/reference/apis-arkui/arkui-ts/ts-universal-attributes-size.md)）原文：

> 「在 Row、Column、Flex 交叉轴上布局时，子组件交叉轴的大小与 margin 的和为整体。」

> 「若子组件的宽大于父组件的宽，则会画出父组件的范围。」

> width / padding / margin「从 API version 10 开始，该接口支持 calc 计算特性」。

因此 `calc(100% - 32vp)` 是官方支持的、用来表达「占满父容器但左右各留 16vp」的标准写法（运算符两侧需保留空格）。项目 SDK 为 HarmonyOS NEXT（≥ API 10），能力可用；且 `hvigorw assembleHap` 已实际编译通过。

## 3. 全量排查结果

排查方法：把每个 `.ets` 按连续属性链切块，在同一组件链内检测 `.width('百分比')` 与 `.margin({ left, right })` 共存的组合；再单独核对网格项百分比 + margin 的每行累计值，以及玻璃卡片父级是否提供留白。

| 页面 / 容器 | 原写法 | 判定 | 处理 |
|---|---|---|---|
| `AboutPage` 关于卡 | `width('100%') + margin 16/16` | **溢出 16vp，右边界被裁** | `calc(100% - 32vp)` |
| `GeneralSettingsPage` 通用设置卡 | 同上 | **溢出 16vp** | `calc(100% - 32vp)` |
| `SettingsPage` 打印机设置卡 | 同上 | **溢出 16vp** | `calc(100% - 32vp)` |
| `ThemePage` 主题卡 | 同上 | **溢出 16vp** | `calc(100% - 32vp)` |
| `ColorBandRemindPage` 色带提醒卡 | 同上 | **溢出 16vp** | `calc(100% - 32vp)` |
| `WifiJumpPage` Wi-Fi 说明卡 | `width('100%') + margin 12/12` | **溢出 12vp**（普通卡片，同样看不到右边框） | `calc(100% - 24vp)` |
| `PrintAlbumPage` 内置相册网格项 | `width('31%') + margin right 3.5%` | 3 列累计 **103.5%**，换行错乱 | `width('30%') + margin right 3%`（3 列 99%） |
| `AddDatePage` 5 张玻璃卡 | `width('100%')`，父级 `padding 16/16` | 父级 padding 已提供留白，**无溢出** | 不改 |
| `CleanModePage` / `ProfilePage` | `width('100%')`，父级 `padding 12~20` | 父级 padding 提供留白，**无溢出** | 不改 |
| `HomePage` 模式卡 | `width('46%')`，双列 | 2×46% + 间距 < 100%，**无溢出** | 不改 |
| `MaintenancePage` 维护卡 | `width('88%')` 居中 | 自动居中留白，**无溢出** | 不改 |
| `AlbumPickerPage` 网格项 | `23% + 2%` × 4 = 100% | 合规 | 不改 |
| `PuzzleSelectPage` 网格项 | `31% + 1% + 1%` × 3 = 99% | 合规 | 不改 |
| `NavBar` 标题栏 | `width('100%') + padding 8/8` | padding 为内边距（border-box 内含），**非 margin 冲突** | 不改 |
| 其余 29 页 `AmbientLight` 柔光层 | 绝对定位铺满、不占布局流 | 与宽度问题无关 | 不改 |

补充说明：`width('100%') + padding 左右` 不会溢出（padding 是内边距，包含在组件尺寸内），这与截图里「左留白正常、只是右边界被裁」一致；真正额外占位的只有 margin。这也是为什么 `AddDatePage`、`ProfilePage` 等同样用 `width('100%')` 却没有问题。

## 4. 修复内容（只动宽度）

每个受影响页面**仅修改一行 `.width()`**，其余全部原样保留：左右 margin（留白）、玻璃底 `glassBg`、`backdropBlur`、1px 高光描边、`borderRadius(20)`、彩色柔阴影、`@StorageProp('immersiveLightLevel')` 强度联动、页面根 `pageBg`、所有 `PrinterText` 文案、`onClick` 与 `requireConnected` / `toast6` 连接门槛。

```diff
- .width('100%')
+ .width('calc(100% - 32vp)')   // 16vp + 16vp 留白，整体正好等于父宽
  .margin({ left: 16, right: 16, top: 12, bottom: 24 })
```

`WifiJumpPage` 为 `calc(100% - 24vp)`（12+12）；`PrintAlbumPage` 网格项 `31%/3.5%` → `30%/3%`。
**零新增文案、零改动语义、零改动数据源、零改动光感强度逻辑。**

## 5. 验证（可复核，非口头承诺）

| 项 | 结果 |
|---|---|
| `full_flow_test.js` | **266 通过 / 0 失败**（新增 M1–M5 屏幕适配断言） |
| `click_regression.js` | **98 通过 / 0 失败** |
| `theme_statemachine_test.js` | **78 通过 / 0 失败** |
| `hvigorw assembleHap` | **BUILD SUCCESSFUL** |
| 浏览器实测（[screen-fit-check.html](./screen-fit-check.html)） | 见下表 |

M1 是关键防回归断言：全量扫描所有页面，禁止再出现 `width('100%')` 与左右 margin 共存的链式写法；M3 同时要求留白与玻璃样式链仍在，杜绝「删掉 margin 假装修好」。

浏览器按 CSS `box-sizing:border-box` 等价复现两种盒模型，用 `getBoundingClientRect()` 实测卡片右边界：

| 屏宽 | 修复前右边界 / 溢出 / 可见 | 修复后右边界 / 溢出 / 可见 |
|---|---|---|
| 320 vp | 320px / +16px / 否 | 288px / −16px / 是 |
| 360 vp | 360px / +16px / 否 | 328px / −16px / 是 |
| 420 vp | 420px / +16px / 否 | 388px / −16px / 是 |

修复后右边界恒为「屏宽 − 16vp」，且随屏宽自适应，证明 `calc` 不是写死宽度。截图对照见 `screen-fit-check.html`（左侧红色边界线被裁、右侧绿色边界线完整可见）。

## 6. 边界（如实说明）

- `screen-fit-check.html` 是 CSS 等价示意，用来可视化盒模型与实测坐标；它不是 ArkTS 渲染器。ArkTS 侧已经过编译器类型检查、静态断言与 HAP 构建，但 `calc()` / `backdropBlur` 的**最终真机观感**仍需 HarmonyOS NEXT 设备确认。
- 本次是布局缺陷修复，不涉及任何源码语义变更；v0.0.32 的交互/光感升级全部保留。
- 若真机上某页仍显得贴边，可在对应页面把 margin 从 16vp 调到 20~24vp 并同步把 `calc` 扣减值改为 `40vp`/`48vp`，两者必须成对修改，否则会重新溢出。

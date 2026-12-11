# v0.0.32 —— 光感 UI 升级（布局 / 交互 / 光感）

> 日期：2026-12-11　版本：`0.0.32`（versionCode `10000032`）
> 交互预览：[`docs/light-ui-preview.html`](./light-ui-preview.html)（可切换深浅色 / 光感强度 / 对照页，日期三项可点击联动）

## 一、需求与硬性边界

用户诉求：**提示文案、连接门槛、语义逻辑必须完整对齐源码**；在此前提下，交互方式与页面布局采用鸿蒙端更优方案，重点解决「照片增加日期设置页太丑」并**加入光感效果**；杜绝自造文案、口头承诺、空实现。

据此确立本次唯一改动面：

| 维度 | 是否允许改 | 本次处理 |
|---|---|---|
| 提示 / 报错 / 状态 / 按钮 / 标签文案 | ❌ 禁止 | 全部仍取 `PrinterText`（逐字 `strings.xml`） |
| 连接门槛（未连接 toast6 硬拦截、autoOff 即时下发） | ❌ 禁止 | 一行业务逻辑未动，L7 断言锁定 |
| 数据源、持久化时机、水印渲染闭环 | ❌ 禁止 | `@StorageLink('dateFormat'/'datePosition'/'dateColor')` 原样 |
| 页面布局、可视化交互、视觉光感 | ✅ 允许 | 本次全部内容 |

## 二、鸿蒙端「更优方案」的依据

源码 `AddDateActivity` 用 `SpinerPopWindow` 弹出三组候选（:91-148），`activity_add_date.xml` 是「两行说明 + 三个 TextView 点击项」。这是安卓的交互形态；鸿蒙端有更优解，判断依据均为 **ArkUI 通用属性 / 已有工程能力**，非臆造：

- **可视化直选**：ArkUI `@Builder` + `Flex`/`ForEach` + 状态驱动，可让候选项常驻可见、一次点击即生效，比「点开滚轮→确认」更短路径；
- **实时预览**：`Stack({ alignContent })` + `linearGradient` 可把「当前三项」即时渲染成水印效果，做到所见即所得（源码无此能力，属纯 UI 增强，不改数据）；
- **光感**：`linearGradient`（光带）、`radialGradient`（冷暖光斑）、`backdropBlur`（毛玻璃）、`shadow`（彩色柔阴影）、`hitTestBehavior(HitTestMode.None)`（不吞点击）——全部是声明式通用属性；工程内 `NavBar` 早已使用 `backdropBlur`/`hitTestBehavior`，`ImmersiveHelper` 早已定义 `immersiveLightLevel` 四档强度。
- **系统材质**：底栏 `HdsTabs + barFloatingStyle`、`uiMaterial.ImmersiveMaterial`、HDS 双边缘流光（`ProfilePage`/`ModelSelectPage`）为上一版本既有能力，本次沿用不重复造轮子。

关键取舍：**光感是「叠加层」而非「替换层」**。页面根仍 `.backgroundColor(ThemeHelper.pageBg(this.dark))`（主题跟随 + A17 断言依赖），柔光层在其上绝对定位、先绘制处于内容下层。因此不改任何主题语义。

## 三、本次改动清单

### 1. 新增光感设计系统（2 个文件）
- `utils/LightStyle.ets`：唯一视觉参数源。`levelNow()` 读 `immersiveLightLevel`，`intensity()` 四档派生 `adaptive=0.46 / balanced=0.68 / high=1.0 / weak=0`；`enabled(weak)=false`；`tint()` 拼 8 位 ARGB。所有颜色/半径/模糊/透明度均由强度线性派生。
- `components/AmbientLight.ets`：页面级柔光背景。1 个 `linearGradient` 顶部光带 + 2 个 `radialGradient`（右上品牌红主光斑、左下冷色副光斑），`position({x:0,y:0})` 铺满、`hitTestBehavior(None)` 不吞点击；weak 档整体不渲染。

### 2. `NavBar.ets` 统一标题栏光感
新增 `@StorageProp('immersiveLightLevel')` 响应式订阅（**非静态 `AppStorage.get`**），标题栏底层加极淡高光带；`stateEffect` 按压光感、Stack 标题严格居中、左右按钮布局全部保留（V1/V7/C3j 断言不变）。

### 3. `AddDatePage.ets` 重做（重点页）
「两行说明 + 三个 label/灰框」→：

- **实时预览卡**：按当前格式/位置/颜色即时渲染日期水印（`previewDate()` / `previewColor()`，仅数值与色值，零新增文案）；
- **源码说明卡**：`ADD_DATE_CONTENT` / `ADD_DATE_WARN` 逐字；
- **三组可视化直选**：6 个格式 chip、2 个位置角标卡（左下/右下）、4 个颜色色卡（白/黑/橙/黄），选中态带品牌红辉光；
- **玻璃卡片**：半透明底 + `backdropBlur` + 1px 高光描边 + 彩色柔阴影 + 大圆角。

**语义保全要点**：`PickerHelper.showSingle` 保留为「分组标题 › 展开全部候选」的活代码（对齐源码 `SpinerPopWindow` 单选语义），直选与弹窗写入**同一数据源**；三个 `@StorageLink`、`SettingsStore` 落盘、`ImageEditor` 水印渲染读取（`dateText` / `opt.datePosition` / `opt.dateColor`）闭环全部原样；`add_date_setting_layout` 为源码纯本地项，本页**不设连接门槛**。

### 4. 全站铺光感（29 页 + 重做页）
`AmbientLight` 注入全部含 `pageBg` 的页面（29 个），每页 `@StorageProp('immersiveLightLevel')` 并把 `level` 传入；**PhotoEditPage 固定暗色图片画布按设计排除**。其中 10 个核心页容器玻璃卡片化：

`SettingsPage` / `GeneralSettingsPage` / `HomePage` / `ProfilePage` / `MaintenancePage` / `CleanModePage` / `ColorBandRemindPage` / `ThemePage` / `AboutPage` / `AddDatePage`

注入方式：仅追加 `import`、1 个状态字段、1 个背景组件调用、视觉样式链；**未新增任何中文文案、未改任何 `onClick` / `if` / 门槛 / 数据源**。

### 5. 光感强度从「空实现」变为「真实生效」
上一版本 `immersiveLightLevel` 仅驱动底栏 `barFloatingStyle` 与材质 Toast，用户改「光感强度」后**页面主体无变化**。本次把 `LightStyle` 接到全站背景、卡片、标题栏、选中辉光：四档强度实时改变光斑浓度、毛玻璃半径、阴影与辉光；weak 档退化为纯色。杜绝「设置了却没变化」。

## 四、验证结果

| 项 | 结果 |
|---|---|
| `hvigorw assembleHap` 编译 | **BUILD SUCCESSFUL**（多次冒烟 + 正式构建） |
| `full_flow_test.js` | **261 通过 / 0 失败**（新增 L1–L9） |
| `click_regression.js` | **98 通过 / 0 失败** |
| `theme_statemachine_test.js` | **78 通过 / 0 失败** |

新增 L 系列断言把「零改动」固化为回归门禁：
- L1 四档强度真实派生；L2 柔光为不吞点击的叠加层；L3 ≥28 页覆盖且每页订阅强度；L4 标题栏响应式订阅；
- L5 AddDatePage 源码三组候选/常量/StorageLink/Picker 单选全保留 + 直选写同一数据源 + 实时预览只读；
- L6 **杜绝自造文案**（无硬编码中文 `Text`，分组/说明逐字取 `PrinterText`）；
- L7 **连接门槛零改动**（`requireConnected` / `toast6` / 各入口拦截 / autoOff 即时下发，且无「连接后生效」空头承诺）；
- L8 A17 依赖的页面根 `pageBg` 全保留；L9 玻璃卡片真实落地 10 个核心页。

## 五、已知边界（如实说明）

- 光感涉及 `backdropBlur` 真机毛玻璃合成与系统材质（HDS），**静态源码断言 + HAP 编译**可验证语法与逻辑，但最终观感需在 HarmonyOS NEXT 真机 / DevEco 预览确认；本目录 `light-ui-preview.html` 为与 ArkTS 参数等价的视觉稿。
- `PhotoEditPage` 为固定暗色图片编辑画布，叠柔光会污染取色判断，按设计排除；其余页面全覆盖。
- 未引入新交互提示文案：预览卡仅显示日期数值与色值；`PickerHelper` 弹窗标题仍取 `PrinterText.DATE_TYPE` 等源码常量。
- 连接门槛 / 语义逻辑沿用 v0.0.31 结论，见 `docs/SETTINGS_CONNECTION_GATE_REVIEW_20261211.md` 与 `docs/FULL_SOURCE_COMPLIANCE_AUDIT.md`。

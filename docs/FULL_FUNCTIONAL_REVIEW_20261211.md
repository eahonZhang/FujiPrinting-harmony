# 全量功能回填审计（按页面类清单，不按维度）

> 审计日期：2026-12-11　基准：`reference/android/` 反编译源码与资源　被审对象：`entry/src/main/ets/`（v0.0.29）
> 触发：用户指出此前"完整 review"仍有严重遗漏。本轮改变审计单位，承诺**覆盖全部页面类**，逐页给出结论与证据。
> 原则：每条结论给源码 `文件:行号` 或布局/资源名；无源码依据的鸿蒙实现一律标为臆造，不美化。

## 0. 方法与覆盖承诺

**与前两次审计的根本区别**：12/09 Review 与 12/10 全量审计按「维度」切（协议字节/文案/参数/状态机/辅助逻辑），且 12/10 文档把范围写死为「协议层 47 个 java 文件」；12/10 逐页差异矩阵只有 15 行且全是打印链页面。三者都**没有把 `ui/setting/`、`ui/template/`、`ui/edit/`、`ui/sdcardprint/` 等目录纳入清单**。本轮改为：以安卓 `ui/` 下全部页面类为审计单位，逐页三列对照。

| 清单 | 数量 | 说明 |
|---|---|---|
| `*Activity.java`（业务） | 45 | 含 2 个 Base* 框架类 |
| 非 Activity 命名的页面类 | 3 | `AutoPoweroffSetting` / `AutoPoweroffSetting2` / `SDAlbumDetail` |
| 编辑承载 Fragment / 编辑类 | 17 | 4 套 Crop/Filter/Typography + AddText + BackgroundReplacement + 4 个 Base |
| `ui/` 下 java 文件总数 | 96 | 其余为 Adapter/Helper/Listener/Singleton 等支撑类，随所属页面一并核对 |
| 布局 XML | 158 | 业务布局约 100，其余为 support/notification/item 通用件 |
| `values-zh-rCN/strings.xml` | 636 条 | 逐字核对文案 |
| 鸿蒙 ets 文件 | 43 | 26 页面 + 4 组件 + 12 工具 + 1 ability |

**逐页三列对照**：布局 XML 元素 → 鸿蒙组件 → 协议命令及**触发时机**（上批纠偏时承诺补上的"时机"维度，本轮纳入）。
**取证**：脚本全量提取 id/`@string`/onClick 分支/管理器调用 → 人工复核关键 Activity 与布局全文 → 与鸿蒙页面/工具逐项比对。

**结论等级**：✅ 已对齐｜🟡 部分对齐/渲染近似/合并页｜❌ 缺失（源码有、鸿蒙无）｜🔴 臆造（鸿蒙有、源码无）｜⚪ 不适用（框架/依赖/有据边界）

---

## 1. 全量对照矩阵

### 域 A：启动 / 主页 / 框架（3 + 2）

| 源码类 | 布局 | 源码关键行为 | 鸿蒙现状 | 结论 |
|---|---|---|---|---|
| `SplashActivity`(106行) | `activity_splash.xml` | 启动判定 `getPrinterType()==0` 才初始化机型；跳 `StartActivity`/`MainActivity` | `EntryAbility` + `Index` 的 `modelSelected` 首屏判断 | 🟡 语义对齐，无独立闪屏页 |
| `StartActivity`(235行) | `activity_start.xml`、`app_first_open_dialog.xml` | 首开对话框、隐私协议入口、跳 `WebviewActivity` | 无首开对话框；`AboutPage`/`GeneralSettingsPage` 有文档入口 | ❌ 首开协议流程缺失 |
| `MainActivity`(2321行) | `activity_main.xml` + `fragment_main_new3.xml` + `activity_printer_settings.xml` | 27 个 onClick 分支；4 主页入口；抽屉设置菜单 17 项；固件升级/降级流程 | `HomePage`(4入口) + `SettingsPage`(8项) + `MaintenancePage` | ❌ 菜单与分支覆盖不全（详见 §2） |
| `BaseActivity`(151行) | — | 基类（状态栏/生命周期） | `SystemBarHelper`/`ImmersiveHelper` | ⚪ 框架类，不适用 |
| `BaseFragmentActivity`(58行) | — | 基类 | 无 Fragment 体系 | ⚪ 框架类，不适用 |

`fragment_main_new3.xml` 实证主页**只有 4 个入口**：`general_printing`/`puzzle_printing`/`document_printing`/`stencil_printing`；`rapid_printing` 仅出现在 `main_help_layout` 帮助说明图（`main_help_rapid_img`）中，`MainActivity:1125` 的 case 属旧布局死代码。**此前"不补快速打印入口"的勘误结论成立**。纸张尺寸 `txt_paper_size_3/6` 为纯 TextView 无 click，v0.0.23 已改只读 ✅。

### 域 B：相册 / 选图（7）

| 源码类 | 布局 | 源码关键行为 | 鸿蒙现状 | 结论 |
|---|---|---|---|---|
| `LocalAlbumActivity`(421行) | `activity_local_album.xml` | 相册文件夹列表；按 `classType` 分流；跳 `LocalAlbumDetail`/`FileList`/`PhotoPreview`/`SDAlbum` | `AlbumPickerPage`：单页网格 + 系统选择器 | 🟡 合并近似，无 classType 分流 |
| `LocalAlbumDetailActivity`(211行) | `local_album_detail.xml` | 文件夹内缩略图网格，跳 `UndeterminedPhotosActivity` | 同上，合并 | 🟡 合并近似 |
| `FileListActivity`(250行) | `activity_file_list.xml` | 文件列表/日期列表双 Tab；相机拍照、打印机记忆卡入口 | 无 | ❌ 双 Tab 与记忆卡入口缺失 |
| `FileListDetailsActivity`(137行) | `activity_file_list_details.xml` | 日期分组详情 | 无 | ❌ 缺失 |
| `SDAlbumActivity`(305行) + `SDAlbumDetail`(非 Activity) | `activity_local_album.xml` | 打印机内置存储/SD 卡相册，跳 `SDAlbumDetail` | `PrintAlbumPage`（读打印机内置存储，自标注"未经真机校验"） | 🟡 语义近似，路径不同 |
| `UndeterminedPhotosActivity`(1269行) | `activity_undetermined_photos.xml` | 7 个 onClick 分支：全选、富士自动修正、编辑、份数、top_next；`getOriginalImage` | `AlbumPickerPage` 多选 + `PhotoEditPage` | 🟡 合并近似，`getOriginalImage` 未复刻 |
| `PhotoPreviewActivity`(546行) | `activity_photo_preview.xml` | 6 分支：预览开关(5 套 `I2SharedPreference` 分流)、编辑、份数、top_next；`gotoPrintActivity(:421-432)` 按 classType 分到 8 个下游页 | 无独立预览页；分流逻辑散在 `Index.gotoMode` / `ConnectPrinterPage` | ❌ 独立预览页与 5 套自动修正开关缺失 |

### 域 C：一般打印编辑 / 预览 / 确认（6）

| 源码类 | 布局 | 源码关键行为 | 鸿蒙现状 | 结论 |
|---|---|---|---|---|
| `LocalAlbumEditActivity`(958行) | `local_album_edit_layout.xml` | 7 分支（左/右旋转、剪切、调色、滤镜、模板/边框）；承载 `CropFragment`/`FilterFragment`/`TypographyFragment` | `PhotoEditPage` + `ImageEditor` | 🟡 裁剪/旋转/滤镜/调色/自动修正/日期水印合并近似；文字/边框/贴图无 |
| `LayoutPuzzlueActivity`(602行) | `activity_layout_preview.xml` | 4 分支：放大/缩小/替换/旋转，跳 `DocumentReplaceActivity` | `IdLayoutPreviewPage` 四按钮（证件照链） | 🟡 复用近似 |
| `PrintPreViewActivity`(149行) | `activity_stencil_preview.xml` | 多图左右翻页预览，跳 `PrintActivity` | `PrintPreviewPage` | ✅ 已对齐（v0.0.24，含 `previewBackPage` 返回栈） |
| `PrintActivity`(1307行) | `activity_print.xml` | 9 分支：光面/绒面、标准/HOD、份数±、日期水印、打印、top_right；`printPhotoFromMobile` 等 | `PrintPage`（合并页） | 🟡 主要参数已对齐；`is_save_picture_button`（是否保存编辑图至相册）、`print_sheets_text/total_sheets/send_sheets/print_state` 统计区未复刻 |
| `Print2Activity`(1676行) | `activity_print2.xml` | 11 分支，多 `print_scenery`/`print_figure` 风景/人物色彩；`printJob`/`printJobForHalf`/`cancelJob` | `PrintPage` | ❌ 风景/人物色彩、取消作业未复刻；🟡 其余合并 |
| `Print2ProActivity`(1756行) | `activity_print2.xml` | 同上（2Pro 分流） | `PrintPage` | ❌ 同上，且无机型分流 |

`activity_print.xml` 字段覆盖核对：`smooth`/`suede` ✅、`normal`/`fine`(HOD) ✅、`print_copies` ✅、`add_date_button`(watermark_photos) ✅（鸿蒙 `dateStampMode`）、`print_status`/`send_sheets`/`total`/`general_files`/`total_files` ❌、`is_save_picture_layout` ❌、`print_size`(4x6) 🟡（鸿蒙 `paperSize`）。

### 域 D：拼图（5）

| 源码类 | 布局 | 源码关键行为 | 鸿蒙现状 | 结论 |
|---|---|---|---|---|
| `PuzzleSelectActivity`(299行) | `puzzle_photoselect_layout.xml` | 全张 9 组/半张 1 组；36 模板 `puzzlenum`+`themeId` | `PuzzleSelectPage` | ✅ v0.0.28 逐条对齐 |
| `PuzzlueActivity`(673行) / `PuzzlueHalfActivity`(666行) | `activity_preview.xml` | 4 分支：放大/缩小/替换/旋转；补齐；合成 1 张图 | `PuzzleEditPage`（用 `paperSize` 分流合并） | ✅ 数据对齐 + 🟡 网格渲染近似（已如实标注） |
| `PuzzlePreViewActivity`(144行) | `activity_stencil_preview.xml` | 单图预览，跳 `PrintActivity` | `PrintPreviewPage`（`previewBackPage='puzzleEdit'`） | ✅ 复用有据 |
| `AlbumEditActivity`(850行) | `activity_album_edit.xml` | 拼图单图编辑；`Crop2Fragment`/`Filter2Fragment`/`Typography2Fragment` | 无 | ❌ 缺失（v0.0.28 已明确"留后续批次"） |

### 域 E：证件照（8）

| 源码类 | 布局 | 源码关键行为 | 鸿蒙现状 | 结论 |
|---|---|---|---|---|
| `DocumentLayoutActivity`(390行) | `activity_document_layout.xml` | 3 分支（两级下拉：版式类型/尺寸/宽高复印个数）；跳 `LayoutPreview`/`HalfLayoutPreview` | `ComposePage` 证件照模式（`ID_LAYOUTS` 8 类型） | ✅ 数据对齐；🟡 两级下拉改单选列表 |
| `DocumentReplaceActivity`(85行) | `activity_local_album_detail.xml` | 替换照片，跳 `LayoutPreviewActivity` | `IdLayoutPreviewPage` 的替换按钮 | 🟡 语义近似 |
| `IdPhotoReplaceBackActivity`(48行) | `activity_id_photo_replace_back.xml` | 原图/白/蓝/红四按钮 | `IdPhotoBackgroundPage` | ✅ 已对齐（v0.0.26） |
| `IDPhotoEditActivity`(860行) | `activity_id_photo_edit_layout.xml` | 9 分支 + `edit_text_replace_back`；`*IdPhotoFragment` 三件套 | `PhotoEditPage` 通用编辑 | ❌ 独立证件照编辑页与换背景入口内嵌缺失 |
| `LayoutPreviewActivity`(937行) / `HalfLayoutPreviewActivity`(648行) | `activity_layout_id_photo_preview.xml` | 4 分支 + 排版 recycle；跳 `IDPhotoPreViewActivity` | `IdLayoutPreviewPage`（合并） | 🟡 合并近似，半张分支无 |
| `IDPhotoPreViewActivity`(144行) / `IDPhotoViewActivity`(142行) | `activity_stencil_preview.xml` | 合成图预览，跳 `PrintActivity` | `PrintPreviewPage`（`previewBackPage='idLayoutPreview'`） | ✅ 复用有据 |

### 域 F：模板（3）—— 本轮最严重缺口

| 源码类 | 布局 | 源码关键行为 | 鸿蒙现状 | 结论 |
|---|---|---|---|---|
| `StencilPrintingActivity`(653行) | `activity_stencil_printing.xml` | `:284-296` 读 `getAssets().list("template")` 与 `("template2")` 生成模板列表；`StencilPrintingAdapter` + `StaggeredGridLayoutManager`；`stencilStickerPanel` 贴图；6 分支；跳 `StencilPreViewActivity` | `ComposePage` 模板模式的 `TEMPLATE_LAYOUTS`（自造 4 个固定版式，含"日期模板"） | 🔴 **臆造页面** + ❌ **整链缺失** |
| `TemplateAlbumEditActivity`(1036行) | `local_template_edits_layout.xml` | 9 分支；`AddTextFragment`（文字内容/字体/颜色）+ `StickerView` 贴图 + `FilterTempFragment`/`TypographyTempFragment`；`topNext=complete` | `PhotoEditPage`（无文字/贴图） | ❌ 缺失 |
| `StencilPreViewActivity`(133行) | `activity_stencil_preview.xml` | 模板预览，跳 `PrintActivity` | `PrintPreviewPage` 通用预览（模板链未接入） | ❌ 链路未接通 |

源码分流实证：`MainActivity:1168 stencil_printing` → `LocalAlbumActivity`(classType=TemplatePrint) → `PhotoPreviewActivity:103-106, 159-160`（`getTemplateModeSwitch`）→ `StencilPrintingActivity`。鸿蒙 `ComposePage.aboutToAppear()` 仅对 `composeMode==='puzzle'` 重定向到源码链，**template 模式仍走自造网格** —— 与 v0.0.28 修拼图时同样的臆造问题，当时只处理了 puzzle 分支。

### 域 G：设置 / 配网 / 维护（11 + 2）

| 源码类 | 布局 | 源码关键行为 | 鸿蒙现状 | 结论 |
|---|---|---|---|---|
| `AddDateActivity`(156行) | `activity_add_date.xml` | 3 分支：`date_type_text`(日期格式)、`display_position`(显示位置)、`date_color`(日期颜色) | `SettingsPage.pickDateStamp()` 只切 off/date/datetime 三态 | ❌ 格式/位置/颜色三种设置缺失 |
| `AutoPoweroffSetting` / `AutoPoweroffSetting2` | `activity_auto_poweroff_setting.xml` | 20/60 分钟开关 + 确认按钮；`please_connect_the_printer` | `MaintenancePage` 10/30 分钟/关闭 + `setAutoPowerOff`；`SettingsPage` 另有一个自动关机 Picker | 🟡 时长值不一致（源码 20/60，鸿蒙 10/30） |
| `CleanModeActivity`(264行) | `activity_clean_mode.xml` | 4 步引导（step1~step4_content）+ 上一步/下一步；`cleanPrinter`/`recovery`；`toast44` | `MaintenancePage.runClean()` 单按钮 | ❌ 分步引导缺失 |
| `ColorBandRemindActivity`(102行) | `activity_save_number_pictures.xml` | 剩余色带提醒、序列号、已打印/还可打印、`return_to_zero` 重置 | 无（仅 `MaintenancePage` 显示 `距上次清洁已打印 N 张`） | ❌ 整页缺失 |
| `PrinterTypeActivity`(190行) | `activity_printertype_choose*.xml` | 三种机型 ViewPager 选择；`printer_selected` | `ModelSelectPage` | ✅ 已对齐（v0.0.5 起） |
| `PrinterWifiJumpActivity`(79行) | `activity_mobile_setting.xml` | 2 分支：跳手机系统 Wi-Fi 设置 / NFC 设置；`toast22` | `ConnectPrinterPage`（仅应用内搜索） | ❌ 跳系统设置页缺失 |
| `RouteSettingsActivity`(257行) | `activity_route_settings.xml` | 开关控显隐；`closeInfraMode`/`openInfraMode` | `WifiPage(mode='router')` | ✅ v0.0.29 已按源码重写 |
| `WifiSettingsActivity`(323行) | `activity_wifi_settings.xml` | SSID/密码(0/5/13)+确认；`modifyPrinterSecurityInfo`；NFC 写标签区 | `WifiPage(mode='ap')` | ✅ 主链路；⚪ NFC 写标签区未复刻（依赖 `com.hiti.nfc`） |
| `RouteSettings2Activity`(872行) | `activity_route_settings.xml` | 2Pro BLE 配网全状态机（认证/连蓝牙/发数据/连 WLAN/成功失败共 12 条文案） | 无 | ⚪ 依赖 `AvocadoManager` BLE，未复刻（已如实标注） |
| `WifiSettings2Activity`(114行) | `activity_wifi_settings.xml` | `setApPwd`（WLAN HTTP） | 无 | ⚪ 同 2Pro 边界 |
| `WebviewActivity`(86行) | `activity_webview.xml` | 加载 assets HTML 文档 | `WebDocPage` | 🟡 有页；❌ 6 个文档入口（appendix1/3、privacy、service、service_privacy、abstract、help）未齐 |
| `AddPrinterActivity`(549行) | `activity_add_printer.xml` | 扫描 Wi-Fi 列表、添加/切换打印机（toast25/27/35/36/38/68/69/70/71） | `ConnectPrinterPage`（mDNS + 直连探测） | ❌ Wi-Fi 列表切换流程缺失 |
| `MaintenancePage` 对应源码 `MainActivity.update_layout`(L1270) / `update_layout_roll`(L1300) | `activity_update_firmware.xml` | 固件升级/降级（产品名称/固件版本/序列号/升级按钮） | `MaintenancePage` 明确写"固件升级需完整固件包，风险较高，暂未开放" | ⚪ 有据未开放 |

### 域 H：编辑 Fragment 承载类（17）

| 源码类组 | 能力 | 鸿蒙现状 | 结论 |
|---|---|---|---|
| `CropFragment` / `FilterFragment` / `TypographyFragment`（一般打印） | 裁剪+旋转 / 滤镜 / 亮度·饱和度·对比度 SeekBar | `PhotoEditPage` + `ImageEditor` | 🟡 合并近似 |
| `CropIdPhotoFragment` / `FilterIdPhotoFragment` / `TypographyIdPhotoFragment`（证件照） | 同上 | 复用通用编辑页 | 🟡 无分流 |
| `Crop2Fragment` / `Filter2Fragment` / `Typography2Fragment`（拼图单图） | 同上 | 无 | ❌ 随 `AlbumEditActivity` 缺失 |
| `FilterTempFragment` / `TypographyTempFragment`（模板） | 滤镜 / 调色 | 无 | ❌ 随模板链缺失 |
| `AddTextFragment`(314行) | 文字内容/字体/颜色 + 编辑 | 无 | ❌ 缺失 |
| `BackgroundReplacement`(27行) | 换背景算法载体 | `IdPhotoBackgroundPage` + `ImageEditor` | 🟡 纯色替换近似（算法源码失真） |
| `BaseEditFragment` / `BaseIdPhotoEditFragment` / `BaseEdit2Fragment` / `BaseEditTempFragment` | 基类 | — | ⚪ 框架类 |

---

## 2. 本轮新发现（分级，逐条证据）

### P0-1 ★ v0.0.29 刚交付的修复本身引入了新文案偏差

`activity_printer_settings.xml` 中侧栏菜单项文案是：
- `wifi_setting_text` → `@string/wifi_mode_settings` = **打印机Wi-Fi热点设置**
- `router_setting_text` → `@string/router_mode_settings` = **路由器模式(Infra Mode)设置**

而 `SettingsPage.ets:201/206` 在 v0.0.29 改成了 `PrinterText.WIFI_SETTINGS`(打印机Wi-Fi设置) / `ROUTER_SETTINGS`(路由器设置)，这两个是**被启动 Activity 的标题**（`WifiSettingsActivity.initView` 的 `topTitle.setText(R.string.wifi_settings)`、`RouteSettingsActivity.initView` 的 `router_settings`），不是菜单项文案。

**根因**：上一批为缓解"文字挤压"，把长菜单文案换成短标题，属于用改文案代替改布局，违反"所有文案按源码"原则。正确做法是恢复 `wifi_mode_settings`/`router_mode_settings`，用 `maxLines`/`fontSize`/`layoutWeight` 解决挤压。此问题在旧测试断言里被固化（`menuLabels` 曾写死旧文案，v0.0.29 又改成页面标题），是"断言锚定实现而非源码"的又一实例。

### P0-2 ★ 模板打印链整条缺失，且用自造版式冒充

`StencilPrintingActivity:284-296` 明确从 assets 的 `template`/`template2` 目录加载模板列表并用 RecyclerView 展示，`TemplateAlbumEditActivity` 提供文字/贴图/滤镜/调色编辑，`StencilPreViewActivity` 预览后跳打印确认页。鸿蒙 `ComposePage` 的 `TEMPLATE_LAYOUTS`（`ComposePage.ets:81-86`，含"日期模板"等 4 个固定版式）在**源码中不存在**，与 v0.0.28 已停用但至少做了重定向的 `PUZZLE_LAYOUTS` 不同 —— template 分支仍在正常展示自造页面（`aboutToAppear` 只重定向了 `composeMode==='puzzle'`）。属用户明确禁止的"自己瞎造页面"。

### P1 级（功能缺失，有明确源码依据）

| # | 缺失项 | 证据 | 影响 |
|---|---|---|---|
| P1-1 | 照片日期设置的格式/位置/颜色 | `AddDateActivity` 3 个 onClick id + `activity_add_date.xml` | 日期水印只能开关，不能设格式/位置/颜色 |
| P1-2 | 清洁模式 4 步引导 | `activity_clean_mode.xml` step1~4_content + `CleanModeActivity` previous/next | 直接下发清洁命令，无操作引导 |
| P1-3 | 剩余色带提醒整页 | `activity_save_number_pictures.xml` + `ColorBandRemindActivity` | 无法查看序列号/已打印/还可打印/归零 |
| P1-4 | 固件升级/降级流程 | `MainActivity:1270/1300` + `activity_update_firmware.xml` | 鸿蒙标注"暂未开放"，属有据边界但功能缺失 |
| P1-5 | 独立照片预览页与 5 套自动修正开关 | `PhotoPreviewActivity:154-163` 的 `getFastModeSwitch`/`getCommonModeSwitch`/`getIdModeSwitch`/`getTemplateModeSwitch`/`getPuzzleSwitch` | 自动修正只有全局 `fujiAutoFix`，无按模式分流 |
| P1-6 | 打印确认页统计区与"保存编辑图至相册" | `activity_print.xml` 的 print_state/send_sheets/total_sheets/is_save_picture_button | 打印过程信息不全 |
| P1-7 | 2Pro 打印分流（风景/人物色彩、取消作业） | `activity_print2.xml` print_scenery/print_figure/cancel；`Print2*Activity` cancelJob | 2Pro 用户无对应选项 |
| P1-8 | 添加打印机 / 跳系统 Wi-Fi·NFC 设置 | `AddPrinterActivity` 549行、`PrinterWifiJumpActivity:2分支` | 只能通过 mDNS 搜索，不能切换系统 Wi-Fi |
| P1-9 | 文档入口 6 项 | `MainActivity:1225-1262` 六个 `textview_*` case | `WebDocPage` 有页但入口不全 |
| P1-10 | 帮助浮层 5 项说明 | `fragment_main_new3.xml` `main_help_layout` | 主页 help 入口缺失 |
| P1-11 | 首开隐私对话框 | `StartActivity` + `app_first_open_dialog.xml`(close/ok) | 首次启动无协议确认 |
| P1-12 | 拼图单图编辑、证件照独立编辑、模板编辑 Fragment 套件 | 见域 D/E/F/H | 编辑能力只有通用合并页 |
| P1-13 | 文件列表/日期列表双 Tab、相机拍照、打印机记忆卡入口 | `activity_file_list.xml` / `activity_local_album.xml` | 选图路径单一 |

### P2 级（数值/语义细节偏差）

- **自动关机时长**：源码 20/60 分钟（`twenty_minutes`/`sixty_minutes`），鸿蒙 `MaintenancePage` 为 10/30 分钟；`SettingsPage.pickAutoOff()` 另有一套 Picker，两处口径需统一到源码。
- **`SDAlbumActivity`/`PrintAlbumPage`** 路径语义近似但报文自标注"未经真机校验"，属已知边界。
- **机型文案**：源码 `printer_first_info=小俏印 1`，鸿蒙默认机型名为「小俏印（一代）」（`SettingsStore.ets`），属意译非逐字。
- **2Pro BLE/NFC、NFC 写标签、AvocadoManager**：⚪ 依赖库缺失，已如实标注，不计为缺陷。

---

## 3. 协议命令与「触发时机」对照（补上批承诺的维度）

上批审计只比"报文结构"不比"何时发"，本轮补上。依据 `HitiPPR_PrinterCommandNew.java:199-259`、`HitiPPR_PrinterCommand.java:1070`、`PrintCommand.java:286-288`、`PHPrinterManager.java:85-113`：

| 命令 | 报文关键字节 | 源码触发点 | 鸿蒙实现 | 结论 |
|---|---|---|---|---|
| `Configure_Infra_NetWork_Setting_Request(1,ssid,pwd)` | `bArr[10]=1`，`[11..14]=07 08 02 <len>` + SSID，密码非空追加 TLV | `RouteSettingsActivity.onClick` 开关 checked → `openInfraMode` → `setWifiMode(job,1)` | `WifiPage.configure()` routeEnabled → `enableRouterMode` → `writeNetworkSetting(1,...)` | ✅ |
| `Configure_NetWork_Setting_Request(ssid,pwd)` | `mode=0` + SSID/密码 | `WifiSettingsActivity.onClick` → `modifyPrinterSecurityInfo` → `setSecurityInfo(job)` | `WifiPage` ap → `modifyPrinterSecurityInfo` → `writeNetworkSetting(0,...)` | ✅ |
| `Configure_AP_NetWork_Setting_Request(0)` | 12 字节无 SSID | `RouteSettingsActivity.onClick` 未 checked → `closeInfraMode` → `setWifiMode(job,0)` | `WifiPage` !routeEnabled → `disableRouterMode` → `configureApMode` | ✅ |
| `Get_NetWork_Info_Request` | `00 09 80 00 07 01 FF 00` | `MainActivity:606` printerMessage / `:816` getWifiName → intent `ssidKey` → `WifiSettingsActivity:73` 预填 | `WifiPage.readCurrent()` 仅 ap 模式预填 | ✅ 时机已对齐 |
| `Get_NetWork_Current_Config_Request` | `00 09 80 00 07 01 FF 02` | `HitiPPR_GetWifiConfig.java:98` `GetAttrWifiMode()` 读 `m_lpReadData[3]` | 无；开关以本地持久化为准 | ❌ 未实现（P2 边界项） |
| `setAutoPowerOff` | `HitiPPR_SetAutoPowerOff` | `AutoPoweroffSetting*`/`MaintenancePage` | `MaintenancePage.setAutoOff` + `SettingsPage.applyAutoOff` | 🟡 时长值不一致 |
| `cleanPrinter` / `recovery` / `jamPaperPrecess` | `PrintCommand` | `CleanModeActivity`/`PrintActivity` | `MaintenancePage.runClean`/`fixPaperJam`/`recoverError` | ✅ 命令；❌ 引导流程 |

---

## 4. 有据边界（不计缺陷，如实标注）

- `RouteSettings2Activity` / `WifiSettings2Activity`（2Pro BLE 配网、`setApPwd` WLAN HTTP）：依赖 `com.hannto.avocado` 与蓝牙栈，鸿蒙侧无对应库，未复刻。
- `WifiSettingsActivity` NFC 写标签区（`:171-196`）与 `write_nfc_dialog.xml`：依赖 `com.hiti.nfc`，未复刻。
- 渲染近似：`PuzzleView`(1451行)、`SquarePuzzleView`、滤镜/换背景算法因反编译失真或无算法源码，采用"数据对齐 + 渲染近似"，v0.0.28 已标注。
- 图片资源按要求不入库，模板/拼图图标用文字标签替代；名称/张数/themeId 为源码真实数据。
- `Base*` 框架类、support/notification 布局、`Adapter`/`Helper`/`Singleton` 支撑类不适用页面对照。

---

## 5. 结论与修复顺序建议

**覆盖结论**：48 个类（45 个 `*Activity.java`，其中 2 个 `Base*` 框架类标为不适用；另 3 个非 Activity 命名的页面类）+ 17 个编辑承载类全部给出结论，无跳过项。报告中带结论的表格行共 58 行，等级分布 ✅ 15、🟡 19、❌ 23、🔴 1、⚪ 7（部分行同时标注多个等级，故合计大于 58；以表格逐行结论为准）。

**最关键的两条**：P0-1 说明**上一批修复自身仍带偏差**，必须先把断言锚点从"实现"改回"源码"；P0-2 说明**"只修被报的那一页"的模式还会继续漏**，模板链与设置域是下一批必须整块处理的区域。

建议修复批次（每批仍按"先取证 → 再实现 → 断言锚定源码 → 编译 → 交付"）：
1. **第一批（纠偏）**：恢复两个菜单项源码文案并用布局解决挤压；同步把 `menuLabels`/H7/H12/D11-29 等断言改为直接锚定 `strings.xml` 资源名，去掉"断言允许实现自造文案"的口子。
2. **第二批（模板链）**：`StencilPrintingActivity` assets 模板列表 → `TemplateAlbumEditActivity` 文字/贴图/滤镜 → `StencilPreViewActivity` → 打印确认；停用 `TEMPLATE_LAYOUTS` 并重定向（同 v0.0.28 处置拼图的方式）。
3. **第三批（设置/维护域）**：日期设置三项、清洁 4 步引导、剩余色带提醒、自动关机时长对齐、固件入口边界确认、跳系统设置与添加打印机。
4. **第四批（编辑与预览）**：通用编辑页按 4 套 Fragment 分流补文字/贴图；独立 `PhotoPreviewActivity` 与 5 套自动修正开关；打印统计区。
5. **第五批（相册域与 2Pro）**：文件/日期双 Tab、记忆卡入口、2Pro 打印分流；BLE/NFC 链路单独评估可行性。

> 本报告只做审计与取证，**未改动任何代码**。修复需按上述批次逐批推进并各跑三套件 + 编译 + 交付。

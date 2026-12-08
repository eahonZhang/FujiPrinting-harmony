# 富士小俏印 HarmonyOS 客户端 —— NFC 移植可行性与方案设计

- 分析日期：2026-12-08
- 分析基准：原始安卓 APK `/tmp/fushi.apk`（包名 `com.asdc.fushi`）+ 反编译 `com.hiti.nfc.*` 全部 11 个类 + 华为官方 NFC 标签开发指南 / 精准碰一碰公开实践
- 方法：dex 字节码级反编译（androguard 4.1.4），不臆测；结论区分「一手证据」与「需真机验证」

---

## 〇、直接回答用户的问题

> **问：通过打印机的 NFC，能否直接跳转到我们的 App 连接界面？**

**结论：用打印机出厂标签「原样」碰鸿蒙手机，不能直接拉起我们的 App 连接界面；但「改造标签 + 改造 App」后，完全可以实现触碰直达连接界面。**

分两层说清楚：

1. **为什么现在不行**：打印机出厂 NFC 标签写的是 **Android 专用格式**——自定义 MIME 记录（`application/asdc.fushi`）+ **Android Application Record（AAR，`android.com:pkg`）**。AAR 是 Android 系统独有的拉起机制，鸿蒙不认；鸿蒙碰一碰拉起走的是「NDEF URI + 应用 skills uris 匹配 + App Linking」。所以鸿蒙手机碰上去最多识别为「未知/文本标签」，不会拉起本 App。

2. **改了就能行**：标签数据是可读写的（`MifareCommand.writeNFCData` / `NfcVCommand.writeNFCData` 证明该标签为可擦写 NDEF 标签，大概率 NTAG213/216）。只要把标签改写成鸿蒙能识别的 **NDEF URI**（如 `https://<已校验域名>/fuji?ssid=xxx&printer=xxx`，或 `fujiprint://connect?...`），并在 App 的 `module.json5` 配好 `skills`、在 `EntryAbility.onCreate`+`onNewWant` 解析 want，即可实现「碰一下 → 拉起 App → 直达连接界面并自动带出配网信息」。

---

## 一、安卓原版 NFC 机制（反编译一手证据）

### 1.1 反编译得到的类清单

| 类 | 职责 |
| --- | --- |
| `com.hiti.nfc.Nfc` | 主入口：`Ndef` 标签读写、`enableForegroundDispatch` 前台分发、`produceNdefMessage` 生成 NDEF |
| `com.hiti.nfc.DataParser` | 解析 NDEF：`getAppName` / `getPrinter` / `getSSID` / `getUUID` / `getTechArray` |
| `com.hiti.nfc.ByteUtility` | `Ascii2string` / `byte2Int` / `printHexString` 字节工具 |
| `com.hiti.nfc.mifare.MifareCommand` / `MifareUltraTech` | MifareUltralight 标签原始块读写 |
| `com.hiti.nfc.nfcv.NfcVCommand` / `NfcvTech` | NfcV（ISO15693）标签原始块读写 |

### 1.2 NDEF 标签的数据结构（关键）

`Nfc.produceNdefMessage(String, String, String)` 字节码明确生成 **3 条 record**：

```java
// 反编译还原（伪代码，来自字节码）
NdefRecord r1 = NdefRecord.createMime("application/" + appName, appName.getBytes()); // 自定义 MIME：application/asdc.fushi
NdefRecord r2 = NdefRecord.createApplicationRecord(pkgName);                          // ★ Android AAR：android.com:pkg
NdefRecord r3 = NdefRecord.createMime("printer/" + printer, printer.getBytes());      // 自定义 MIME：printer/<打印机标识>
NdefMessage msg = new NdefMessage(r1, r2, r3);
```

`DataParser` 的解析逻辑与之一一对应：
- `getAppName()`：遍历 record，找 `type` 含 `"application/"`，去掉前缀得到 appName
- `getPrinter()`：找 `type` 含 `"printer/"`，去掉前缀得到打印机标识
- `getSSID()`：取 MIME record 的 payload（ASCII）作为 SSID

### 1.3 触碰唤醒链路

| 环节 | 证据 |
| --- | --- |
| Manifest intent filter | `MainActivity` 声明 `NDEF_DISCOVERED` / `TAG_DISCOVERED` / `TECH_DISCOVERED`，`mimeType = application/asdc.fushi` |
| AAR 强拉起 | `createApplicationRecord(pkgName)` —— Android 系统读到此 record 会强制打开指定包名 App |
| 前台优先 | `enableNdefExchangeMode` → `NfcAdapter.enableForegroundDispatch(activity, pendingIntent, filters, techList)`，techList 含 `MifareUltralight` / `NfcV` |
| 唤醒后动作 | 官方文案：「NFC 连线成功后会自动连接打印机并唤醒富士打印 APP」——即读标签 → 拿 SSID/打印机 → 连热点并进入 App |

**一句话**：Android 靠「自定义 MIME + AAR」在系统层把 App 拉起来，标签里带的是 **SSID 与打印机标识（配网信息）**，不是 PPR 打印数据。

---

## 二、鸿蒙 NFC 能力边界（与 Android 的关键差异）

### 2.1 鸿蒙碰一碰拉起机制（多个公开实践 + 官方指南一致）

鸿蒙拉起 App 走的是与 Android **不同**的链路：

1. `module.json5` 给 ability 配 `skills`：
   ```json5
   {
     "actions": ["ohos.nfc.tag.action.TAG_FOUND"],
     "uris": [{ "type": "vnd.android.nfc", "scheme": "app", "host": "com.xxx.app", "path": "connect" }]
   }
   ```
2. 标签写入 **NDEF URI**（如 `https://域名/connect?ssid=...` 或 `fujiprint://connect?...`）
3. 系统读到 URI → 匹配 skills → 封装成 `Want` → 拉起 App
4. `EntryAbility.onCreate`（冷启动）+ `onNewWant`（已启动/后台）里用 `tag.getTagInfo(want)` 取标签，解析 URI 参数
5. 用 `AppStorage` / `EventHub` 把参数交给 UI，路由到目标页
6. 若用 https 的 App Linking，**域名需在 AGC 后台校验**

### 2.2 决定性差异对照表

| 维度 | Android 原版 | HarmonyOS NEXT |
| --- | --- | --- |
| 拉起机制 | 自定义 MIME intent filter + **AAR** | **NDEF URI** + skills uris 匹配（App Linking） |
| AAR（`android.com:pkg`） | ✅ 系统强制拉起指定包名 | ❌ 不识别 |
| 自定义 MIME（`application/asdc.fushi`） | ✅ 作为 intent filter | ❌ 鸿蒙 skills 主要按 URI scheme/host/path 匹配 |
| 标签数据 | SSID + 打印机标识 | 需改成 NDEF URI 携带参数 |
| 前台读标签 | `enableForegroundDispatch` | `tag.on('readerMode', elementName, techList, cb)` |
| 标签技术 | MifareUltralight / NfcV / Ndef | NFC_A/B/F/V，Ndef；底层原始块能力弱于 Android |
| 后台/未启动拉起 | AAR + manifest filter | want 分发到 onCreate/onNewWant，需 skills 命中 URI |

> 说明：2.1/2.2 中鸿蒙侧机制来自华为官方 NFC 标签开发指南（search 摘要）+ 多个一致的一线实践（精准碰一碰/竞赛复盘）。**具体 skills 字段是否支持 `vnd.android.nfc` 兼容层、自定义 MIME 能否直接命中，需真机 + 官方最新文档二次确认**——这是本方案标注的唯一不确定点，不影响总体可行性结论。

---

## 三、移植方案设计

### 3.1 总体架构

```
打印机NFC标签(NDEF URI)  ──触碰──>  鸿蒙系统解析URI
                                        │ skills uris 匹配
                                        ▼
                              EntryAbility.onCreate / onNewWant
                                        │ tag.getTagInfo(want) / want.uri
                                        ▼
                              解析参数(ssid/printer/model)
                                        │ AppStorage.setOrCreate('nfcHandshake', ...)
                                        ▼
                              Index 路由 → 连接界面(ConnectPrinterPage)
                                        │ 预填 SSID/机型 + 自动探测/连接
                                        ▼
                              "NFC 已识别打印机 → 一键连接"
```

### 3.2 三步落地

**第一步：改写打印机 NFC 标签（一次性，需工具 + 真机）**

- 用安卓手机 + NFC Tools，或鸿蒙写码工具，把出厂标签重写为 NDEF URI：
  - 推荐 App Linking：`https://<你的已校验域名>/fuji/connect?ssid=<热点名>&printer=<机型>&model=<型号>`
  - 或自定义 scheme：`fujiprint://connect?ssid=...&printer=...`
- 标签容量：NTAG213 约 144B / NTAG216 约 888B，参数控制在 100B 内。
- **必须先真机读出出厂标签原始内容**（用本方案附带的读取工具），确认标签类型（Ndef / MifareUltralight / NfcV）与是否可写，再决定改写方式。

**第二步：App 侧改造（代码可控，可先行）**

1. `module.json5`：
   - `requestPermissions` 增加 `ohos.permission.NFC_TAG`（normal 级，声明即用）
   - ability `skills` 增加 `ohos.nfc.tag.action.TAG_FOUND` + uris（scheme/host/path 按第一步的 URI）
2. `EntryAbility`：`onCreate` 与 `onNewWant` 都调用统一的 `handleNfcWant(want)`：
   - 取 `want.uri`（为空则兜底 `want.parameters`）
   - 解析 query 参数 → `AppStorage.setOrCreate('nfcHandshake', {ssid, printer, model, ts})`
   - 设置 `AppStorage.setOrCreate('currentPage', 'connect')`（首帧未就绪时先存，Index 加载后消费）
3. `Index.ets`：`aboutToAppear` 消费 `nfcHandshake`，路由到 `connect` 页（这条路径已存在，复用即可）。
4. `ConnectPrinterPage.ets`：读取 `nfcHandshake`，预填 SSID/机型，给出「NFC 已识别打印机」提示，复用现有 `probeDirectPrinter` / `openSession` 真实连接逻辑。
5. （可选）前台读标签：`onForeground` 里 `tag.on('readerMode', ...)`，让已打开 App 时碰标签也能刷新（EventHub/AppStorage 通知页面）。
6. `NfcHelper.ets`（新增）：封装 want 解析、URI 参数提取、标签类型判断，集中 try/catch 静默降级。

**第三步：真机联调**

- 用 NFC Tools 写测试标签 → 碰鸿蒙手机 → 验证冷启动/热启动两条路径
- 重点验证：skills 是否命中、want.uri 是否为空（需 parameters 兜底）、AGC 域名校验（若用 https）、标签被其他应用抢占

### 3.3 与现有能力的复用（不重复造轮子）

| 已有能力 | NFC 复用方式 |
| --- | --- |
| `ConnectPrinterPage` + `PrinterDiscovery.probeDirectPrinter/openSession` | 触碰后自动探测并连接，真实 TCP 校验，杜绝假连接 |
| `currentPage` 路由 + `pageStage` 转场 | NFC 拉起直接跳 `connect`，复用全屏子页体系 |
| `AppStorage` 状态总线 | 传递握手参数，与主题/通知等既有模式一致 |
| `NotificationHelper` / `LiveViewHelper` | 连接成功后可复用通知/实况窗反馈 |

---

## 四、风险与边界

| 项 | 说明 | 应对 |
| --- | --- | --- |
| 出厂标签格式不兼容 | AAR + 自定义 MIME 鸿蒙不认 | 必须改写标签为 NDEF URI（见 3.2 第一步） |
| 标签可能只读/锁死 | 需真机确认 | 先读取验证；只读则提供「NFC 说明卡」引导手动配网 |
| skills 匹配细节不确定 | 自定义 MIME / vnd.android.nfc 兼容层需实测 | 优先用标准 https App Linking；AGC 校验域名 |
| 域名需公网 + 校验 | https 方案前提 | 或用自定义 scheme 绕开（体验略降，无需 AGC） |
| PrinterDiscovery 未用 NFC 数据 | 当前连接靠热点/局域网 | NFC 仅带配网信息，连接仍走现有 TCP 逻辑，不碰 PPR 私有协议 |
| 安全 | 标签可被伪造 | 参数校验白名单（机型枚举、SSID 长度），不执行标签内任意指令 |

---

## 五、结论

1. **NFC 确实是功能缺口**，安卓原版用「自定义 MIME + AAR」实现触碰唤醒+配网，鸿蒙无 AAR 机制。
2. **不能照搬**：出厂标签格式鸿蒙不识别；但可以「改写标签为 NDEF URI + App 侧加 skills/onNewWant/解析」实现同等甚至更好的「触碰直达连接界面」。
3. **推荐路径**：自定义 scheme `fujiprint://connect?...`（无需 AGC 域名校验，落地最快）作为一期；二期视需要升级为 https App Linking。
4. **前置条件**：需要一台带 NFC 的鸿蒙真机 + 一台可写标签工具，先读出并验证出厂标签内容——这是唯一无法在沙箱完成、必须由用户在真机上确认的环节。

---

## 附：反编译证据文件

- `/tmp/nfc_bytecode.txt`：11 个 NFC 类的字段与方法签名
- `/tmp/nfc_full_bytecode.txt`：关键方法字节码（`produceNdefMessage` / `DataParser.getAppName|getPrinter|getSSID` / `Nfc$1.run` / `Nfc$2.run` / `enableNdefExchangeMode` / `getNfcInstance`）
- 反编译工具：`/tmp/androenv`（androguard 4.1.4 venv）

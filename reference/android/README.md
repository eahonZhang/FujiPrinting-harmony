# 安卓版完整反编译参考源码

本目录是**安卓原版 `com.asdc.fushi`（富士打印，版本 `5.36.K01-CN`）的完整反编译 Java 源码**，供鸿蒙版移植时逐类参考，避免每次需要参考某个功能时重复反编译。

## 目录结构

```
reference/android/
├── sources/                  # jadx 全量反编译输出的 6175 个 .java 文件（约 51 MB）
│   ├── com/asdc/fushi/       # ★ 应用自身代码（394 个类），MainActivity、UI、图片编辑等
│   ├── com/hiti/             # ★ 打印协议栈（printerprotocol / utility / nfc / mdns）
│   ├── com/hannto/           # 打印 SDK / 激光相关
│   ├── com/bumptech/glide/   # 图片加载库
│   ├── androidx/ kotlin/ ... # 第三方依赖（仅在与官方行为有差异时才需参考）
│   └── AndroidManifest / R / BuildConfig 等
├── resources/                # apktool 解码出的资源（约 19 MB，v0.0.9 补入）
│   ├── res/                  # ★ 全部资源：values*/strings.xml 文案、layout、drawable 等
│   │   └── values-zh-rCN/strings.xml  # ★ 中文文案真源：ERROR_PRINTER_0401 等错误码文案
│   ├── assets/               # 帮助/说明 HTML、CSS、JS（含 ERROR_PRINGO 缺纸指引页）
│   ├── AndroidManifest.xml   # 反编译后的清单
│   ├── apktool.yml           # apktool 解码配置（记录 APK 包名/版本/SDK）
│   ├── unknown/              # 第三方库版本标记
│   └── original/             # 原始 AndroidManifest
└── README.md                 # 本说明
```

> **为什么 `sources/` 早期没有文案资源**：当初反编译用的是 `jadx -r`（`-r` = 跳过资源解码），只产出 Java 源码，而全部文案在 APK 的 `res/values-*/strings.xml` 里，从未被解出。v0.0.9 为"提示/报错按源码错误码文案"改用 apktool 解码资源，才补入 `resources/`。鸿蒙侧文案表 `entry/src/main/ets/utils/PrinterErrors.ets` 即逐字摘自 `resources/res/values-zh-rCN/strings.xml`。

## 关键类速查

| 关注点 | 路径 |
|---|---|
| 应用主入口 / 权限弹框 / NFC 回调 / 连接逻辑 | `sources/com/asdc/fushi/ui/MainActivity.java`（内部类已内联，可搜 `onResponse`、`class ...$34`） |
| 打印协议命令基类与常量（IP `192.168.5.1:54321`、`m_strInputPassword=hiti`、超时） | `sources/com/hiti/printerprotocol/request/HitiPPR_PrinterCommand.java` |
| 查询打印机状态 `HitiPPR_GetPSC` | `sources/com/hiti/printerprotocol/request/HitiPPR_GetPSC.java` |
| 创建/启动打印 Job、发送照片 | `sources/com/hiti/printerprotocol/request/HitiPPR_QuickPrint.java`、`HitiPPR_SendPhotoPrinbiz.java`、`HitiPPR_PrinterCommandNew.java` |
| 附近设备发现（mDNS） | `sources/com/hiti/utility/mdns/DeviceScan.java`、`NsdHelper.java` |
| NFC（自定义 MIME + AAR） | `sources/com/hiti/nfc/`、`sources/com/hit/nfc/` |

> 提示：jadx 会把 `Foo$34` 这类匿名/内部类内联进 `Foo.java`，直接用文本搜索匿名类里的回调方法（如 `onResponse`）即可定位，不必找独立的 `.java` 文件。

## 重新生成

原始 APK 位于 `/tmp/fushi.apk`（若环境重建丢失，需重新提供）。

**1) Java 源码**（jadx 1.5.0）：

```bash
export JAVA_HOME=/opt/jdk21
/opt/jadx/bin/jadx -j 4 --show-bad-code -r -d reference/android /tmp/fushi.apk
```

- `-r`：跳过资源解码（只反编译代码，速度快）；资源走下面的 apktool。
- `--show-bad-code`：保留反编译不完整的方法（带 `/* JADX WARN */` 注释），便于人工核对。
- 输出 6175 个类，日志末尾 `finished with errors, count: 2` 为 2 个无关类的反编译告警，核心业务类均完整。

**2) 资源（含文案 strings.xml）**（apktool 2.11.1）：

```bash
export JAVA_HOME=/opt/jdk21
java -jar /tmp/apktool.jar decode -f -s -o /tmp/fushi-apktool /tmp/fushi.apk
# 把文本资源拷入仓库（排除 dex/so/签名等二进制）
cp /tmp/fushi-apktool/AndroidManifest.xml /tmp/fushi-apktool/apktool.yml reference/android/resources/
cp -r /tmp/fushi-apktool/res /tmp/fushi-apktool/unknown reference/android/resources/
mkdir -p reference/android/resources/original
cp /tmp/fushi-apktool/original/AndroidManifest.xml reference/android/resources/original/
cd /tmp/fushi-apktool/assets && find . -type f \( -name '*.html' -o -name '*.css' -o -name '*.js' -o -name '*.json' -o -name '*.txt' -o -name '*.xml' \) -print0 | tar --null -T - -cf - | (cd /workspace/fuji-print-harmony/reference/android/resources/assets && tar xf -)
```

> 未入库的纯二进制：`classes*.dex`（与 `sources/` 的 Java 等价）、`lib/*.so`（native 库，约 60 MB）、`assets/` 图片/字体/template（约 140 MB）、`original/META-INF/` 签名材料（证书，绝不入库）。这些对源码参考无文本价值 / 有合规风险。

## 说明

- 本目录为**只读参考**，不参与鸿蒙版编译，不入库也不会被打包进 HAP。
- 项目根目录旧的 `DECOMPILED_SOURCE.txt` 仅含 7 个协议类的早期手工提取，已被本目录完整取代；保留仅为历史记录。
- 移植结论与 NFC 分析见项目根目录 `REVERSE_ENGINEERING.md`。

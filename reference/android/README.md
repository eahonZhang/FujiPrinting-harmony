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
└── README.md                 # 本说明
```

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

原始 APK 位于 `/tmp/fushi.apk`（若环境重建丢失，需重新提供）。使用 jadx 1.5.0 全量反编译：

```bash
export JAVA_HOME=/opt/jdk21
/opt/jadx/bin/jadx -j 4 --show-bad-code -r -d reference/android /tmp/fushi.apk
```

- `-r`：跳过资源解码（只反编译代码，速度快）；如需 layout/字符串资源，去掉该参数。
- `--show-bad-code`：保留反编译不完整的方法（带 `/* JADX WARN */` 注释），便于人工核对。
- 输出 6175 个类，日志末尾 `finished with errors, count: 2` 为 2 个无关类的反编译告警，核心业务类均完整。

## 说明

- 本目录为**只读参考**，不参与鸿蒙版编译，不入库也不会被打包进 HAP。
- 项目根目录旧的 `DECOMPILED_SOURCE.txt` 仅含 7 个协议类的早期手工提取，已被本目录完整取代；保留仅为历史记录。
- 移植结论与 NFC 分析见项目根目录 `REVERSE_ENGINEERING.md`。

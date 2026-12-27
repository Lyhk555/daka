# 吃药打卡 · Daka

一个装在 Android 手机上的吃药打卡小工具：多时段提醒 + 每个时段的药品清单（名称 / 数量 / 剂量），到点由系统闹钟弹通知。

## 下载安装

现成安装包在仓库里，直接下载：

**[apk/daka_v1.1.3_20261227_200757.apk](apk/daka_v1.1.3_20261227_200757.apk)** —— 约 860 KB，debug 签名，可直接安装

装好首次打开会请求通知权限，必须允许，否则闹钟到点不会响。国产 ROM（小米 / 华为 / OPPO / vivo 等）还要到系统设置里打开自启动、后台运行、电池优化白名单，不然进程被清理后提醒会失效。

## 功能

- 默认早 08:00、中 12:30、晚 19:00 三个时段，时间可改，也能任意增删自定义时段
- 每个时段可挂多味药，依次填药名、数量、剂量，打卡时清单自动带出
- 到点弹系统通知（锁屏也能响），点通知直接打开应用完成打卡
- 首页显示今日完成进度条；下方是最近 30 天的完成情况和满勤统计
- 数据全部保存在本机，不联网、不上传

## 技术实现

| 部分 | 说明 |
| --- | --- |
| 原生壳 | `MainActivity`：WebView + JS Bridge（`AndroidBridge`） |
| 界面 | `app/src/main/assets/checkin.html`，纯 HTML/CSS/JS，数据存 localStorage |
| 提醒 | `ReminderScheduler`：`AlarmManager.setExactAndAllowWhileIdle` 排闹钟 |
| 通知 | `ReminderReceiver`：收广播弹通知，并自动续排第二天 |
| 兜底 | 开机（`BOOT_COMPLETED`）与重装（`MY_PACKAGE_REPLACED`）后自动重排闹钟 |

提醒时间的唯一数据源是网页里的时段列表，每次改动都会通过 Bridge 推给原生重新排闹钟。

## 构建

需要 JDK 17+ 与 Android SDK（compileSdk 37 / minSdk 21）。

```bash
./gradlew :app:assembleDebug
```

打包任务 `exportApkToLyAppDebug` 会自动把 APK 复制到 `D:/LYAPP`，文件名 `daka_v<版本号>_<时间戳>.apk`，导出逻辑写在 `app/build.gradle.kts`。

## 版本

- **1.1.3**：版权信息补全（作者、邮箱、仓库、MIT 许可），新增 LICENSE 文件
- **1.1.2**：设置页底部版权卡（版本号/build/包名）
- **1.1.1**：提醒时间改为自绘 24 小时制选择器
- **1.1**：时段自定义、药品明细（名称/数量/剂量）、系统级通知提醒、设置页版本信息
- **1.0**：单日一次打卡，本地记录

## 注意

国产 ROM（小米 / 华为 / OPPO / vivo 等）默认限制后台运行，装好后需要到「设置 → 应用管理 → 吃药打卡」把 **自启动、后台运行、电池优化白名单** 打开，否则进程被清理后闹钟不会响。这是系统限制，代码层面绕不过去。

## 作者

- 作者：LYHK555
- 邮箱：lyhk75@gmail.com
- 仓库：https://github.com/Lyhk555

## 许可证

本项目基于 [MIT License](LICENSE) 开源，Copyright © 2026 LYHK555。

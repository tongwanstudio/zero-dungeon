# 本改版的修改说明

本目录是 **零号像素地牢（Zero Pixel Dungeon）** 的完整源码，它是
[Shattered Pixel Dungeon](https://shatteredpixel.com/shatteredpd/) 的非官方第三方改版。

依据 GNU GPL-3.0 第 5(a) 条，此处显著声明：**本版本已被修改，修改日期自 2026 年 11 月起，最近一次修改 2026-12-13。**

## 上游来源

| 项目 | 说明 |
|---|---|
| 上游项目 | Shattered Pixel Dungeon 4.0.3 |
| 上游作者 | Evan Debenham |
| 上游源码 | https://github.com/00-Evan/shattered-pixel-dungeon |
| 上游协议 | GNU GPL-3.0 |
| 更上游 | Pixel Dungeon，作者 Watabou，https://watabou.itch.io/ |

## 本改版做了什么

本改版**不改变游戏玩法、数值、关卡与平衡性**，改动集中在品牌、界面与入口三块：

- **品牌替换**：应用名、包名（`com.tongwan.zerodungeon`）、图标、启动页、关于页改为「零号像素地牢 / Zero Pixel Dungeon」，署名方为同万工作室。
- **启动署名**：新增启动场景 `StudioScene`，冷启动时以黑底居中显示工作室标志，淡入、停留、淡出后进入标题页，中途点击屏幕或按返回键可跳过；标志素材为 `core/src/main/assets/splashes/studio.png`，按启动画面需要另行重建，未沿用原图。原首次启动的欢迎与版本说明逻辑保持不变。
- **语言包裁剪**：仅保留简体中文与 English，删除其余语言资产。
- **界面重排**：标题页、改动页、关于页重新排版；设置页「网络设置」改为「数据设置」，内含自动检查新闻、自动检查更新、仅在 WIFI 环境下检查、存档备份与恢复四项。
- **改动页**：版本记录改为只显示本作的版本条目，界面底部原有的一组上游版本切换按钮被移除；上游日志文案文件保留在工程内未删除，仅不再从界面进入。
- **文案组织**：本作自有词条（改动页版本记录、欢迎语等）独立存放在 `core/src/main/assets/messages/zero/`，不再写入上游语言文件；键名与调用方式保持不变。
- **更新检查**：接入自有的「同万 App 更新接口」，启动时联网拉取服务端下发的 `versionCode` 并与本机版本码比较，仅在服务端大于本机时于标题页提示；提示中的按钮跳转下载页，应用内不下载、不安装安装包。更新接口地址见 `services/updates/tongwanUpdates`，与桌面版共用同一条。关于页的「游戏官网」入口指向同一地址。
- **游戏内新闻**：标题页「新闻」按钮进入游戏公告列表，内容来自本站 WordPress 分类 feed（父分类「零号像素地牢」及其「版本／更新／活动／其他」子分类），图标按子分类一一对应，多分类与未分类统一显示卷轴；未读判定以文章发布日期为准；列表底部「查阅更多」跳转分类归档页。对应实现为新增的 `services/news/pandoNews` 模块，上游 `shatteredNews` 模块保留未动。
- **外链管理**：社区、官网、工作室、隐私政策等外链统一由 `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/BrandLinks.java` 管理。关于页提供游戏官网、社区、关于工作室、隐私政策与许可证五个入口；许可证全文随应用打包（`assets/LICENSE.txt`），点击后本地阅读，不联网。
- **构建调整**：仅输出 arm64-v8a；版本码为手写常量 `BrandVersion.VERSION_CODE`（与版本名同文件、同处修改），不再由 git 提交数推算，保证不同机器、不同 clone 深度构建出的版本码一致。
- **桌面版**：以 jpackage 生成免安装的桌面包（Windows 是一个文件夹加 exe，内置精简 JRE，玩家不必另装 Java）。因 jpackage 在 Windows 上不接受非 ASCII 应用名，Windows 可执行文件名与文件夹名为 `ZeroPixelDungeon`，游戏内窗口标题与存档目录仍是「零号像素地牢」；桌面图标与安卓端统一为「0」门洞图标。Windows 包由仓库内 `.github/workflows/desktop-windows.yml` 在 GitHub Actions 上构建，包内附「使用说明.txt」说明启动方式与存档位置。
- **统计与隐私**：接入百度移动统计，仅上报「启动」与「活跃」两项，用于了解游戏在各类设备上的运行情况，不对玩家行为做画像。该 SDK 为闭源 jar，不随本仓库分发；统计实现单独放在 `android/src/analytics` 源集，本机没有 jar 时自动退化为空实现，主工程可正常编译。启动前新增隐私告知页，`PrivacyActivity` 为唯一入口，同意或拒绝都可正常进入游戏；拒绝时统计 SDK 完全不初始化，事后可在设置「隐私与数据」中随时更改，说明文案随游戏语言中英切换。

具体逐条改动可用 `git log` 在本仓库查看，每个提交都写明了改动范围。

## 未改动的部分

游戏内容、美术资源与音效均沿用上游或其原始来源，未作改动。主题曲替换为两首 Pixabay 曲目，用于欢迎页、标题页、排行、日志与改动五个菜单页面（见 `NOTICE.md`「音乐（本改版新增）」），游戏内其余场景仍使用上游配乐。相应的第三方署名见 `NOTICE.md`，以及游戏内「关于」页。

## 开发工具说明

本改版在开发过程中使用了 AI 编程助手辅助，范围如下：

- **代码**：界面改造、启动流程、统计接入与隐私告知模块，部分实现与代码复核由 AI 助手协助完成
- **文案**：游戏内中英文词条、隐私说明、更新公告与项目文档，初稿由 AI 助手协助撰写
- **决策与验证**：功能取舍、交互设计、真机测试、打包签名与发布，由上架方同万工作室负责

AI 生成内容均经人工逐项审阅、修改、编译验证后采用，不存在未经检查直接进入发行版本的内容。游戏玩法、数值、关卡与美术资源为上游 Shattered Pixel Dungeon 的成果，与 AI 无关。

本节仅作事实披露。

## 授权

本改版整体以 **GNU GPL-3.0** 授权发布，许可证全文见 `LICENSE.txt`。
分发本改版的二进制（APK 与桌面版）时，对应源码可从下载页获取：
https://www.1155wan.com/linghao-xiangsu-dilao
源码同时托管在公开仓库：https://github.com/tongwanstudio/zero-dungeon

## 免责

本版本与 Shattered Pixel Dungeon 原作者 Evan Debenham 无关，未获其背书。
原作者与上游项目不对本改版的任何问题负责。

## 联系

同万工作室 · https://www.1155wan.com/
社区 · https://forum.1155wan.com/t/linghao-xiangsu-dilao
# 第三方资源与署名

本改版继承了 Shattered Pixel Dungeon 及其上游 Pixel Dungeon 的全部资源与署名要求。
分发时请一并保留本文件与游戏内「关于」页的署名内容。

## 代码

| 项目 | 作者 | 协议 |
|---|---|---|
| Shattered Pixel Dungeon | Evan Debenham | GPL-3.0 |
| Pixel Dungeon（更上游） | Watabou | GPL-3.0 |
| libGDX | libGDX 团队 | Apache-2.0 |

## 分析服务

Android 版本可选接入百度移动统计（Baidu Mobile Statistics，北京百度网讯科技有限公司），用于统计启动与活跃数据，了解游戏在不同设备上的运行情况。该 SDK 为闭源组件，不随本仓库分发，本机未放置 jar 时统计功能自动关闭。

统计仅在玩家于隐私告知页明确同意后启用，拒绝后不做任何初始化。对应隐私政策：
https://www.1155wan.com/linghao-xiangsu-dilao-privacy

## 美术

游戏内像素美术由 Evan Debenham 绘制（Shattered Pixel Dungeon）。
本改版新增的图标、标题字与页面插画由同万工作室制作，随本改版以 GPL-3.0 一并授权。

## 音乐

游戏内战斗与关卡音乐由 **Cube Code** 创作，随 Shattered Pixel Dungeon 一并分发。

## 音乐（本改版新增）

本改版的欢迎页、标题页、排行、日志与改动页统一使用以下两首主题曲，来自 [Pixabay](https://pixabay.com/music/)，遵循 Pixabay Content License（可免费商用、不强制署名；禁止将曲目以原样或近似原样的形式单独再分发或转售）：

| 曲目 | 作者 | 来源 |
|---|---|---|
| Galactic Arcade | kissan4 | https://pixabay.com/zh/users/kissan4-10387284/ |
| Cyberpunk Night Drive | Omar Faruque | https://pixabay.com/zh/users/desifreemusic-28163210/ |

两首均为截取与转码后的版本（44.1kHz OGG Vorbis），仅用于上述菜单页面，未单独分发原始文件。上游原主题曲仍随游戏分发、仍用于其他场景，其署名见上方「音乐」一节。

## 音效

以下音效取自 [freesound.org](https://www.freesound.org)：

**Creative Commons Attribution（CC-BY）**

- _SFX ATTACK SWORD 001.wav_ — JoelAudio
- _Pack: Slingshots and Longbows_ — saturdaysoundguy
- _Cracking/Crunching, A.wav_ — InspectorJ
- _Extracting a sword.mp3_ — Taira Komori
- _Pack: Uni Sound Library_ — timmy h123

**Creative Commons Zero（CC0）**

- _Pack: Movie Foley: Swords_ — Black Snow
- _machine gun shot 2.flac_ — qubodup
- _m240h machine gun burst 4.flac_ — qubodup
- _Pack: Onomatopoeia_ — Adam N
- _Pack: Watermelon_ — lolamadeus
- _metal chain_ — Mediapaja2009
- _Pack: Sword Clashes Pack_ — JohnBuhr
- _Pack: Metal Clangs and Pings_ — wilhellboy
- _Pack: Stabbing Stomachs & Crushing Skulls_ — TheFilmLook
- _Sheep bleating_ — zachrau
- _Lemon,Juicy,Squeeze,Fruit.wav_ — Filipe Chagas
- _Lemon,Squeeze,Squishy,Fruit.wav_ — Filipe Chagas

以上逐条署名同时收录在游戏内「关于」页，代码位置：
`core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/AboutScene.java`
/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.android;

import android.content.Context;

import java.io.File;

import java.util.Locale;

/**
 * 隐私相关的全部界面文案，中英两套。
 *
 * 游戏本体是多语言的：语言设成英文时，设置页里的隐私 tab 会显示 Privacy & Data / Usage analytics，
 * 如果点进去却是一整页中文，前后就对不上了。这里按同一套判定给出对应语言，
 * 原生页没有走 /messages 下的 properties，所以需要单独备一份。
 *
 * 判定顺序：游戏内已选语言（settings 共享偏好里的 language 键）→ 系统语言 → 英文。
 * 未满 14 岁与第三方 SDK 四要素这几段是合规要求，翻译时不要删减。
 */
final class PrivacyStrings {

	static final String POLICY_URL = "https://tongji.baidu.com/web/help/article?id=330&type=0";

	//延迟构造，synchronized 之外还有读线程，字段本身要 volatile，否则可能读到半构造对象
	private static volatile PrivacyStrings zh;
	private static volatile PrivacyStrings en;

	/** 通知页标题，同时用作首次启动页的标题 */
	final String title;
	/** 完整告知正文 */
	final String notice;
	/** 首次启动页的两个按钮 */
	final String agree;
	final String decline;

	/** 拒绝二次确认 */
	final String declineTitle;
	final String declineSummary;
	final String declineDetail;
	final String expand;
	final String collapse;
	final String continueGame;
	final String back;

	/** 说明页与崩溃页 */
	final String close;
	final String crashTitle;
	final String crashClear;

	private PrivacyStrings(String title, String notice, String agree, String decline,
			String declineTitle, String declineSummary, String declineDetail,
			String expand, String collapse, String continueGame, String back,
			String close, String crashTitle, String crashClear) {
		this.title = title;
		this.notice = notice;
		this.agree = agree;
		this.decline = decline;
		this.declineTitle = declineTitle;
		this.declineSummary = declineSummary;
		this.declineDetail = declineDetail;
		this.expand = expand;
		this.collapse = collapse;
		this.continueGame = continueGame;
		this.back = back;
		this.close = close;
		this.crashTitle = crashTitle;
		this.crashClear = crashClear;
	}

	static PrivacyStrings get (Context context) {
		return isChinese(context) ? zh() : en();
	}

	private static boolean isChinese (Context context) {
		String code = gameLanguage(context);
		if (code == null || code.isEmpty()) {
			//游戏里没改过语言，说明它跟着系统走，这样判断才对得上界面
			code = Locale.getDefault().getLanguage();
		}
		return code != null && code.toLowerCase(Locale.ROOT).startsWith("zh");
	}

	/**
	 * 读游戏当前的语言代码。
	 *
	 * 游戏设置走 libGDX 的 Preferences，落到 Android 上就是 shared_prefs 下的某个 xml，
	 * 文件名在不同 libGDX 版本里可能是 settings.xml、settings，或再被拼一层后缀。
	 * 名字猜错会一路回退到系统语言，玩家在游戏里切成英文、系统还是中文时就会对不上，
	 * 所以这里先试常见名字，再直接扫一遍目录，谁的 xml 里有 language 键就用谁的。
	 */
	private static String gameLanguage (Context context) {
		//AndroidLauncher 里用的是 getPreferences("ShatteredPixelDungeon")，这是游戏实际的文件名
		for (String name : new String[]{"ShatteredPixelDungeon", "settings.xml", "settings"}) {
			String v = languageFrom(context, name);
			if (v != null && !v.isEmpty()) return v;
		}
		try {
			File dir = new File(context.getApplicationInfo().dataDir, "shared_prefs");
			File[] files = dir.listFiles();
			if (files != null) {
				for (File f : files) {
					String name = f.getName();
					if (!name.endsWith(".xml")) continue;
					//getSharedPreferences 会自己补 .xml，这里要去掉
					String v = languageFrom(context, name.substring(0, name.length() - 4));
					if (v != null && !v.isEmpty()) return v;
				}
			}
		} catch (Throwable ignored) {
			// 扫描失败就交给系统语言兜底
		}
		return null;
	}

	private static String languageFrom (Context context, String prefsName) {
		try {
			return context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
					.getString("language", null);
		} catch (Throwable t) {
			return null;
		}
	}

	private static synchronized PrivacyStrings zh () {
		if (zh == null) {
			zh = new PrivacyStrings(
					"隐私说明",
					"本游戏会收集少量使用数据，用于了解游戏运行情况、改进体验。"
							+ "你可以不同意，游戏功能不受任何影响，只是不会采集这些数据。\n\n"
							+ "【我们使用的第三方服务】\n"
							+ "第三方SDK名称：百度移动统计SDK\n"
							+ "公司名称：北京百度网讯科技有限公司\n"
							+ "使用目的：对应用的使用情况进行数据分析\n"
							+ "收集个人信息类型：设备信息（Android ID、OAID、OpenUDID、操作系统版本及系统情况、"
							+ "设备配置、设备标识符、终端品牌、终端制造厂商）、设备连接信息（浏览器类型、"
							+ "电信运营商、使用的语言）\n"
							+ "隐私政策链接：" + POLICY_URL + "\n\n"
							+ "以上信息仅用于统计分析，不涉及姓名、账号、通讯录、相册或位置信息。"
							+ "本游戏可离线运行，不收集上述数据也能正常游玩。\n\n"
							+ "如果你未满14周岁，请在父母或其他监护人陪同下阅读本说明，并由监护人代为决定。\n\n"
							+ "你可以随时撤回这项授权：游戏内 设置 → 隐私与数据 → 数据统计，"
							+ "关掉即停止采集，不需要重启，也不影响继续游玩。",
					"同意并继续",
					"不同意",
					"确认不接受数据采集？",
					"不同意也能正常游玩，所有功能不受影响。",
					"只是我们无法了解游戏在你设备上的运行情况，遇到兼容性问题时会缺少排查依据，"
							+ "后续优化也可能覆盖不到你的机型。\n\n"
							+ "你可以随时在游戏设置里改变这个选择。",
					"查看更多 ▾",
					"收起 ▴",
					"继续游戏",
					"返回",
					"关闭",
					"上次启动出错了",
					"清除记录并继续");
		}
		return zh;
	}

	private static synchronized PrivacyStrings en () {
		if (en == null) {
			en = new PrivacyStrings(
					"Privacy Notice",
					"This game collects a small amount of usage data, to understand how it runs "
							+ "and to improve the experience. You can decline: the game works exactly "
							+ "the same, we simply won't collect that data.\n\n"
							+ "[Third-party services we use]\n"
							+ "SDK name: Baidu Mobile Statistics SDK\n"
							+ "Company: Beijing Baidu Netcom Science Technology Co., Ltd.\n"
							+ "Purpose: data analysis of how the app is used\n"
							+ "Personal information collected: device information (Android ID, OAID, "
							+ "OpenUDID, OS version and system status, device configuration, device "
							+ "identifiers, device brand, device manufacturer), connection information "
							+ "(browser type, carrier, language in use)\n"
							+ "Privacy policy: " + POLICY_URL + "\n\n"
							+ "This information is used for statistical analysis only. It does not "
							+ "include your name, accounts, contacts, photos or location. The game runs "
							+ "offline and plays normally without this data.\n\n"
							+ "If you are under 14, please read this notice together with a parent or "
							+ "guardian, and let them decide on your behalf.\n\n"
							+ "You can withdraw this consent at any time: in-game Settings → Privacy & "
							+ "Data → Usage analytics. Turning it off stops collection immediately, "
							+ "needs no restart, and does not affect gameplay.",
					"Agree and continue",
					"Decline",
					"Decline data collection?",
					"Declining is fine, the game works normally with all features unaffected.",
					"We just won't be able to see how the game runs on your device, so compatibility "
							+ "problems will be harder to diagnose and future optimizations may miss "
							+ "your device model.\n\n"
							+ "You can change this choice any time in the game settings.",
					"More ▾",
					"Collapse ▴",
					"Continue playing",
					"Back",
					"Close",
					"Last launch failed",
					"Clear and continue");
		}
		return en;
	}

}
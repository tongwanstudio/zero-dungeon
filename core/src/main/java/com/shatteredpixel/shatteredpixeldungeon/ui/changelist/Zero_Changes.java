/*
 * 零号像素地牢
 *
 * 本文件属于对 Shattered Pixel Dungeon 的修改部分。
 * Shattered Pixel Dungeon Copyright (C) 2014-2026 Evan Debenham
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


package com.shatteredpixel.shatteredpixeldungeon.ui.changelist;

import com.shatteredpixel.shatteredpixeldungeon.BrandVersion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.ArrayList;

/**
 * 本作的更新记录。历史版本号在这里写死，不用 BrandVersion.VERSION，
 * 否则旧版本会跟着当前版本号一起变；最新一版用 LATEST_VERSION，并与 BrandVersion 做一致性检查。
 * 只写玩家能感知的内容，不罗列与上游的差异；最新的版本排在最上面。
 *
 * 排版完全沿用上游：每个版本一个 major 标题块（版本号 + 日期），
 * 条目按「新内容 / 改动」分进带小标题的非 major 块，
 * 由 ChangesScene 排成左右两栏、中间画列分隔线。
 * 分组标题直接复用上游已有的 changesscene.new / changesscene.changes，不新增词条。
 */
public class Zero_Changes {

	/** 日志页最新一版的版本号，发版时与 BrandVersion.VERSION 一起改。 */
	private static final String LATEST_VERSION = "v0.3.8";

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos ){

		checkLatestVersion();

		ChangeInfo head = new ChangeInfo(
				Messages.get(ChangesScene.class, "zd_title"), true,
				Messages.get(ChangesScene.class, "zd_intro"));
		head.hardlight(Window.TITLE_COLOR);
		//[代号零] 顶部大标题配一句说明，上游的 2 像素间距太挤，这里单独拉开。
		head.setTitleGap(5);
		changeInfos.add(head);

		// ---------------------------------------------------------------- v0.3.8

		version(changeInfos, LATEST_VERSION, "zd_038_date");
		ChangeInfo g = soloGroup(changeInfos, "changes");
		item(g, Icons.DISPLAY, "zd_038_1");
		item(g, Icons.DISPLAY_LAND, "zd_038_2");
		item(g, Icons.RANKINGS, "zd_038_3");
		item(g, Icons.CHANGES, "zd_038_4");
		item(g, Icons.INFO, "zd_038_5");

		// ---------------------------------------------------------------- v0.3.7

		version(changeInfos, "v0.3.7", "zd_037_date");
		g = soloGroup(changeInfos, "changes");
		item(g, Icons.PREFS, "zd_037_1");
		item(g, Icons.NEWS, "zd_037_2");
		item(g, Icons.INFO, "zd_037_3");

		// ---------------------------------------------------------------- v0.3.6

		version(changeInfos, "v0.3.6", "zd_036_date");
		g = soloGroup(changeInfos, "changes");
		item(g, Icons.PREFS, "zd_036_1");

		// ---------------------------------------------------------------- v0.3.5

		version(changeInfos, "v0.3.5", "zd_035_date");
		g = soloGroup(changeInfos, "changes");
		item(g, Icons.PREFS, "zd_035_1");
		item(g, Icons.INFO, "zd_035_2");

		// ---------------------------------------------------------------- v0.3.4

		version(changeInfos, "v0.3.4", "zd_034_date");
		g = group(changeInfos, "new");
		item(g, Icons.INFO, "zd_034_1");
		g = group(changeInfos, "changes");
		item(g, Icons.PREFS, "zd_034_2");
		item(g, Icons.WARNING, "zd_034_3");

		// ---------------------------------------------------------------- v0.3.3

		version(changeInfos, "v0.3.3", "zd_033_date");
		g = group(changeInfos, "new");
		item(g, Icons.ENTER, "zd_033_3");
		g = group(changeInfos, "changes");
		item(g, Icons.SHUFFLE, "zd_033_1");
		item(g, Icons.PREFS, "zd_033_2");

		// ---------------------------------------------------------------- v0.3.2

		version(changeInfos, "v0.3.2", "zd_032_date");
		g = group(changeInfos, "new");
		item(g, Icons.REPEAT, "zd_032_1");
		g = group(changeInfos, "changes");
		item(g, Icons.INFO, "zd_032_2");

		// ---------------------------------------------------------------- v0.3.1

		version(changeInfos, "v0.3.1", "zd_031_date");
		g = soloGroup(changeInfos, "new");
		item(g, Icons.NEWS, "zd_031_1");

		// ---------------------------------------------------------------- v0.3.0

		version(changeInfos, "v0.3.0", "zd_030_date");
		g = soloGroup(changeInfos, "new");
		item(g, Icons.STAIRS, "zd_030_1");
		item(g, Icons.INFO, "zd_030_2");
	}

	/**
	 * 日志页顶部版本号是手写常量，与 BrandVersion.VERSION 不一致时，说明发版时漏改了一处。
	 * 只往标准错误输出（Android 上同时进 logcat）喊一声，不弹窗、不中断。
	 */
	private static void checkLatestVersion(){
		String actual = "v" + BrandVersion.VERSION;
		if (!LATEST_VERSION.equals(actual)){
			System.err.println("[Zero_Changes] 日志最新条目为 " + LATEST_VERSION
					+ "，BrandVersion.VERSION 为 " + actual + "，发版前请对齐。");
		}
	}

	/** 版本标题行：版本号居中，日期在左。 */
	private static void version( ArrayList<ChangeInfo> list, String name, String dateKey ){
		ChangeInfo info = new ChangeInfo(name, true, Messages.get(ChangesScene.class, dateKey));
		info.hardlight(Window.TITLE_COLOR);
		list.add(info);
	}

	/** 分组块，和下一个分组块并排成左右两栏。 */
	private static ChangeInfo group( ArrayList<ChangeInfo> list, String titleKey ){
		ChangeInfo info = new ChangeInfo(Messages.get(ChangesScene.class, titleKey), false, null);
		info.hardlight(Window.TITLE_COLOR);
		list.add(info);
		return info;
	}

	/** 单栏分组块：该版本只有这一个分组时用，隐藏右侧那条没有对应栏目的列分隔线。 */
	private static ChangeInfo soloGroup( ArrayList<ChangeInfo> list, String titleKey ){
		ChangeInfo info = group(list, titleKey);
		info.line.visible = false;
		return info;
	}

	/** 一个条目：图标 + 标题 + 正文，键名按 base + "_title" / "_body" 取。 */
	private static void item( ChangeInfo group, Icons icon, String base ){
		group.addButton( new ChangeButton( Icons.get(icon),
				Messages.get(ChangesScene.class, base + "_title"),
				Messages.get(ChangesScene.class, base + "_body") ) );
	}
}
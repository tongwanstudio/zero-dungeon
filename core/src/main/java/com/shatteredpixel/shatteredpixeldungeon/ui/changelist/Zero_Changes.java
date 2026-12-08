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
 * 本改版自身的更新记录。上游 Shattered Pixel Dungeon 的记录仍在 v0_X/v1_X… 中。
 */
public class Zero_Changes {

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos ){

		ChangeInfo changes = new ChangeInfo(
				Messages.get(ChangesScene.class, "zd_title"), true,
				Messages.get(ChangesScene.class, "zd_intro"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		//版本号标题
		changes = new ChangeInfo("v" + BrandVersion.VERSION, true, "");
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes = new ChangeInfo("", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton( new ChangeButton( Icons.get(Icons.PREFS),
				Messages.get(ChangesScene.class, "zd_ver_title"),
				Messages.get(ChangesScene.class, "zd_ver_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.CHANGES),
				Messages.get(ChangesScene.class, "zd_011_1_title"),
				Messages.get(ChangesScene.class, "zd_011_1_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.NEWS),
				Messages.get(ChangesScene.class, "zd_011_2_title"),
				Messages.get(ChangesScene.class, "zd_011_2_body") ) );

		//上一个版本
		changes = new ChangeInfo("v0.1.0", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton( new ChangeButton( Icons.get(Icons.SHPX),
				Messages.get(ChangesScene.class, "zd_010_1_title"),
				Messages.get(ChangesScene.class, "zd_010_1_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.PREFS),
				Messages.get(ChangesScene.class, "zd_010_2_title"),
				Messages.get(ChangesScene.class, "zd_010_2_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.LANGS),
				Messages.get(ChangesScene.class, "zd_010_3_title"),
				Messages.get(ChangesScene.class, "zd_010_3_body") ) );
	}
}

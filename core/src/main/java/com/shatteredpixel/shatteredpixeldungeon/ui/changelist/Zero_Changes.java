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
 * 本作的更新记录。首个公开版本按「初始版本」呈现，
 * 只写玩家能感知的内容，不罗列与上游的差异。
 */
public class Zero_Changes {

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos ){

		ChangeInfo changes = new ChangeInfo(
				Messages.get(ChangesScene.class, "zd_title"), true,
				Messages.get(ChangesScene.class, "zd_intro"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		//版本号标题
		changes = new ChangeInfo("v" + BrandVersion.VERSION, true,
				Messages.get(ChangesScene.class, "zd_030_date"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes = new ChangeInfo("", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS),
				Messages.get(ChangesScene.class, "zd_030_1_title"),
				Messages.get(ChangesScene.class, "zd_030_1_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.TALENT),
				Messages.get(ChangesScene.class, "zd_030_2_title"),
				Messages.get(ChangesScene.class, "zd_030_2_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.LANGS),
				Messages.get(ChangesScene.class, "zd_030_3_title"),
				Messages.get(ChangesScene.class, "zd_030_3_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.DATA),
				Messages.get(ChangesScene.class, "zd_030_4_title"),
				Messages.get(ChangesScene.class, "zd_030_4_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.GOLD),
				Messages.get(ChangesScene.class, "zd_030_5_title"),
				Messages.get(ChangesScene.class, "zd_030_5_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.INFO),
				Messages.get(ChangesScene.class, "zd_030_6_title"),
				Messages.get(ChangesScene.class, "zd_030_6_body") ) );
	}
}
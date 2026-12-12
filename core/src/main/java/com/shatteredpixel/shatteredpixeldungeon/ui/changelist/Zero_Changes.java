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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.ArrayList;

/**
 * 本作的更新记录。版本号在这里写死，不用 BrandVersion.VERSION，
 * 否则历史版本会跟着当前版本号一起变。
 * 只写玩家能感知的内容，不罗列与上游的差异；最新的版本排在最上面。
 */
public class Zero_Changes {

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos ){

		ChangeInfo changes = new ChangeInfo(
				Messages.get(ChangesScene.class, "zd_title"), true,
				Messages.get(ChangesScene.class, "zd_intro"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		// ---------------------------------------------------------------- v0.3.4

		changes = new ChangeInfo("v0.3.4", true, Messages.get(ChangesScene.class, "zd_034_date"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes = new ChangeInfo("", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton( new ChangeButton( Icons.get(Icons.INFO),
				Messages.get(ChangesScene.class, "zd_034_1_title"),
				Messages.get(ChangesScene.class, "zd_034_1_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.PREFS),
				Messages.get(ChangesScene.class, "zd_034_2_title"),
				Messages.get(ChangesScene.class, "zd_034_2_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.WARNING),
				Messages.get(ChangesScene.class, "zd_034_3_title"),
				Messages.get(ChangesScene.class, "zd_034_3_body") ) );

		// ---------------------------------------------------------------- v0.3.3

		changes = new ChangeInfo("v0.3.3", true, Messages.get(ChangesScene.class, "zd_033_date"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes = new ChangeInfo("", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton( new ChangeButton( Icons.get(Icons.SHUFFLE),
				Messages.get(ChangesScene.class, "zd_033_1_title"),
				Messages.get(ChangesScene.class, "zd_033_1_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.PREFS),
				Messages.get(ChangesScene.class, "zd_033_2_title"),
				Messages.get(ChangesScene.class, "zd_033_2_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.ENTER),
				Messages.get(ChangesScene.class, "zd_033_3_title"),
				Messages.get(ChangesScene.class, "zd_033_3_body") ) );

		// ---------------------------------------------------------------- v0.3.2

		changes = new ChangeInfo("v0.3.2", true, Messages.get(ChangesScene.class, "zd_032_date"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes = new ChangeInfo("", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton( new ChangeButton( Icons.get(Icons.REPEAT),
				Messages.get(ChangesScene.class, "zd_032_1_title"),
				Messages.get(ChangesScene.class, "zd_032_1_body") ) );

		changes.addButton( new ChangeButton( Icons.get(Icons.INFO),
				Messages.get(ChangesScene.class, "zd_032_2_title"),
				Messages.get(ChangesScene.class, "zd_032_2_body") ) );

		// ---------------------------------------------------------------- v0.3.1

		changes = new ChangeInfo("v0.3.1", true, Messages.get(ChangesScene.class, "zd_031_date"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes = new ChangeInfo("", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton( new ChangeButton( Icons.get(Icons.NEWS),
				Messages.get(ChangesScene.class, "zd_031_1_title"),
				Messages.get(ChangesScene.class, "zd_031_1_body") ) );

		// ---------------------------------------------------------------- v0.3.0

		changes = new ChangeInfo("v0.3.0", true, Messages.get(ChangesScene.class, "zd_030_date"));
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes = new ChangeInfo("", false, null);
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);

		changes.addButton( new ChangeButton( Icons.get(Icons.STAIRS),
				Messages.get(ChangesScene.class, "zd_030_launch_title"),
				Messages.get(ChangesScene.class, "zd_030_launch_body") ) );
	}
}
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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 标题页「怎么玩」说明窗。
 *
 * 排版顺序遵循本项目已验证的做法：先确定窗口尺寸（resize），再挂子控件，
 * 否则窗口底部会被切掉。横屏可视高度有限，正文过高时按 10 格加宽重排。
 */
public class WndHowTo extends Window {

	private static final int BTN_HEIGHT = 16;
	private static final int MARGIN     = 2;

	//是否需要强制确认（只有第一层的首次弹窗需要，标题页的手动查看不算）
	private final boolean mustConfirm;

	public WndHowTo(){
		this(false);
	}

	public WndHowTo( boolean mustConfirm ){
		super();
		this.mustConfirm = mustConfirm;

		int width = PixelScene.landscape() ? 130 : 116;

		IconTitle title = new IconTitle(Icons.get(Icons.INFO), Messages.get(this, "title"));
		title.setRect(0, 0, width, 0);

		RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(this, "body"), 6);
		text.maxWidth(width);
		text.setPos(0, title.bottom() + 2*MARGIN);

		//横屏时正文可能撑出可视区域，加宽重排以压低高度
		while (PixelScene.landscape()
				&& title.height() + text.height() + 4*MARGIN + BTN_HEIGHT > 78
				&& width < 210){
			width += 10;
			title.setRect(0, 0, width, 0);
			text.maxWidth(width);
			text.setPos(0, title.bottom() + 2*MARGIN);
		}

		//底部多留 16 格，否则「知道了」按钮会被窗口边框压掉一半
		int winH = (int)(title.height() + text.height() + 4*MARGIN + BTN_HEIGHT + 16);

		//先定尺寸，再挂控件
		resize(width, winH);

		title.setRect(0, 0, width, 0);
		add(title);

		text.setPos(0, title.bottom() + 2*MARGIN);
		add(text);

		RedButton btnOkay = new RedButton(Messages.get(this, "ok")){
			@Override
			protected void onClick() {
				hide();
			}
		};
		btnOkay.setRect(0, text.bottom() + 2*MARGIN, width, BTN_HEIGHT);
		add(btnOkay);
	}

	/**
	 * 强制确认时，只能点「知道了」关闭；否则维持窗口默认行为（点外部 / 返回键可关）。
	 */
	@Override
	public void onBackPressed() {
		if (!mustConfirm){
			super.onBackPressed();
		}
	}
}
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

import com.badlogic.gdx.Files;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.FileUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 本地许可证阅读窗。许可证全文随应用打包在 assets/LICENSE.txt，
 * 打开即读，不联网、不依赖外部站点。
 */
public class WndLicense extends Window {

	private static final String ASSET = "LICENSE.txt";
	private static final int CHARS_PER_PAGE = 900;

	private static final int MAX_WIDTH = 135;
	private static final int BTN_HEIGHT = 16;
	private static final int BTN_WIDTH = 20;

	private static List<String> pages;

	private int page = 0;
	private float winW, winH;
	private ScrollPane scroll;
	private StyledButton btnPrev, btnNext;
	private RenderedTextBlock pageLabel;

	public WndLicense() {
		super();

		if (pages == null) pages = load();

		// 以 UI 相机尺寸为准：Window 自带的 camera 与它同缩放，窗口才不会偏出屏幕
		Camera cam = PixelScene.uiCamera != null ? PixelScene.uiCamera : Camera.main;

		winW = Math.min(MAX_WIDTH, cam.width);
		winH = Math.min(cam.height - 20, 200);

		// 先定窗口尺寸，后面的坐标都基于 winW / winH
		resize((int) winW, (int) winH);

		scroll = new ScrollPane(new Component());
		add(scroll);
		scroll.setRect(0, 0, winW, winH - BTN_HEIGHT - 2);

		btnPrev = new StyledButton(Chrome.Type.GREY_BUTTON_TR, "<", 6) {
			@Override
			protected void onClick() {
				super.onClick();
				show(page - 1);
			}
		};
		btnPrev.setRect(0, winH - BTN_HEIGHT, BTN_WIDTH, BTN_HEIGHT);
		add(btnPrev);

		btnNext = new StyledButton(Chrome.Type.GREY_BUTTON_TR, ">", 6) {
			@Override
			protected void onClick() {
				super.onClick();
				show(page + 1);
			}
		};
		btnNext.setRect(winW - BTN_WIDTH, winH - BTN_HEIGHT, BTN_WIDTH, BTN_HEIGHT);
		add(btnNext);

		pageLabel = PixelScene.renderTextBlock(Messages.get(this, "index", 1, pages.size()), 6);
		add(pageLabel);

		show(0);
	}

	private void show(int idx) {
		page = Math.max(0, Math.min(pages.size() - 1, idx));

		Component content = scroll.content();
		content.clear();

		RenderedTextBlock body = PixelScene.renderTextBlock(pages.get(page), 6);
		body.maxWidth((int) winW - 2);
		body.setPos(1, 0);
		content.add(body);
		content.setSize(winW, body.height());

		scroll.scrollTo(0, 0);

		pageLabel.text(Messages.get(this, "index", page + 1, pages.size()));
		pageLabel.maxWidth((int) (winW - BTN_WIDTH * 2 - 2));
		pageLabel.align(RenderedTextBlock.CENTER_ALIGN);
		pageLabel.setPos(BTN_WIDTH + 1 + (winW - BTN_WIDTH * 2 - 2 - pageLabel.width()) / 2f,
				winH - BTN_HEIGHT + (BTN_HEIGHT - pageLabel.height()) / 2f);
		PixelScene.align(pageLabel);

		btnPrev.enable(page > 0);
		btnNext.enable(page < pages.size() - 1);
	}

	/**
	 * 按空行切段再按字符量分页，避免把一句话拆到两页上。
	 */
	private static List<String> load() {
		String text;
		try {
			text = FileUtils.getFileHandle(Files.FileType.Internal, ASSET).readString("UTF-8");
		} catch (Exception e) {
			text = Messages.get(WndLicense.class, "missing");
		}

		List<String> result = new ArrayList<>();
		String[] paragraphs = text.replace("\r\n", "\n").split("\n{2,}");

		StringBuilder sb = new StringBuilder();
		for (String p : paragraphs) {
			String para = p.trim();
			if (para.isEmpty()) continue;

			if (sb.length() > 0 && sb.length() + para.length() > CHARS_PER_PAGE) {
				result.add(sb.toString());
				sb.setLength(0);
			}
			if (sb.length() > 0) sb.append("\n\n");
			sb.append(para);
		}
		if (sb.length() > 0) result.add(sb.toString());
		if (result.isEmpty()) result.add(text);

		return result;
	}
}
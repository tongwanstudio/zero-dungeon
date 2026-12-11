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


package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

/**
 * 启动署名场景：黑底居中展示工作室标志，播完进入 WelcomeScene（由它决定后续走向）。
 *
 * 时间轴固定为 淡入 0.26s → 静止 0.50s → 淡出 0.26s，总长 1.02s。
 * 开头 0.30s 内点击无效，避免玩家点桌面图标启动时误触跳过。
 * 每次冷启动都会经过这里；从后台恢复不会重建场景，因此不会重复播放。
 */
public class StudioScene extends PixelScene {

	private static final float FADE_IN  = 0.26f;
	private static final float HOLD     = 0.55f;
	private static final float FADE_OUT = 0.55f;
	private static final float SKIP_AFTER = 0.30f;

	//标志占屏宽比例：竖屏留白更多，横屏收窄
	private static final float RATIO_PORT = 0.65f;
	private static final float RATIO_LAND = 0.42f;

	private Image logo;
	private float elapsed;
	private boolean leaving;

	@Override
	public void create() {
		super.create();

		int w = Camera.main.width;
		int h = Camera.main.height;

		ColorBlock bg = new ColorBlock(w, h, 0xFF000000);
		add(bg);

		logo = new Image(Assets.Splashes.STUDIO);
		float scale = (w * (w < h ? RATIO_PORT : RATIO_LAND)) / logo.width();
		logo.scale.set(scale);
		logo.x = (w - logo.width()) / 2f;
		logo.y = (h - logo.height()) / 2f;
		logo.alpha(0f);
		add(logo);

		PointerArea skip = new PointerArea(0, 0, w, h) {
			@Override
			protected void onPointerDown(PointerEvent event) {
				if (elapsed >= SKIP_AFTER) {
					finish();
				}
			}
		};
		add(skip);
	}

	@Override
	public void update() {
		super.update();

		if (leaving) {
			return;
		}

		elapsed += Game.elapsed;

		float alpha;
		if (elapsed < FADE_IN) {
			alpha = smooth(elapsed / FADE_IN);
		} else if (elapsed < FADE_IN + HOLD) {
			alpha = 1f;
		} else if (elapsed < FADE_IN + HOLD + FADE_OUT) {
			alpha = 1f - smooth((elapsed - FADE_IN - HOLD) / FADE_OUT);
		} else {
			alpha = 0f;
			finish();
		}

		logo.alpha(Math.max(0f, Math.min(1f, alpha)));
	}

	//两端导数趋零的 S 曲线，进出都没有硬拐点
	private static float smooth(float t) {
		t = Math.max(0f, Math.min(1f, t));
		return t * t * (3f - 2f * t);
	}

	private void finish() {
		if (leaving) {
			return;
		}
		leaving = true;
		ShatteredPixelDungeon.switchNoFade(WelcomeScene.class);
	}

	@Override
	protected void onBackPressed() {
		//署名页不响应退出，按返回等同于跳过
		finish();
	}
}
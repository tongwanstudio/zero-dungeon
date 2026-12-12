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

package com.shatteredpixel.shatteredpixeldungeon.android;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.text.util.Linkify;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 原生页面的统一样式。
 *
 * 隐私相关的几个界面（首次启动、拒绝确认、说明页）是系统控件搭的，
 * 默认长相和游戏完全不搭。这里把颜色、圆角、字号、间距收在一处，
 * 几处共用一套，改风格时只动这个文件。
 *
 * 配色对齐游戏里的对话框：深灰面板、黄标题、红按钮。
 * 没有使用游戏内的像素字体：那套字体缺中文字形，长段文案依赖系统回退会大小不一。
 */
final class UiStyle {

	/** 页面底色 */
	static final int BG = 0xFF121212;
	/** 卡片（对话框面板） */
	static final int CARD = 0xFF3C3C3C;
	/** 卡片描边 */
	static final int CARD_STROKE = 0xFF8C8C8C;
	/** 标题，对应游戏里的黄色标题 */
	static final int TITLE = 0xFFFFD800;
	/** 正文 */
	static final int TEXT = 0xFFDCDCDC;
	/** 主按钮，对应游戏里的红色按钮 */
	static final int BTN_PRIMARY = 0xFFA8231F;
	/** 次按钮 */
	static final int BTN_SECONDARY = 0xFF4A4A4A;
	/** 按钮描边 */
	static final int BTN_STROKE = 0xFFC8C8C8;
	/** 警示色，用于崩溃页标题 */
	static final int DANGER = 0xFFFF6B6B;

	private UiStyle() {}

	static int dp(Context context, float value) {
		return Math.round(TypedValue.applyDimension(
				TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
	}

	/** 圆角方块，radiusDp 为 0 表示不带圆角 */
	static GradientDrawable rounded(Context context, int color, int strokeColor, float radiusDp) {
		GradientDrawable d = new GradientDrawable();
		d.setColor(color);
		d.setCornerRadius(dp(context, radiusDp));
		if (strokeColor != Color.TRANSPARENT) {
			d.setStroke(Math.max(1, dp(context, 1.5f)), strokeColor);
		}
		return d;
	}

	/** 卡片容器：深灰面板 + 描边 + 内边距 */
	static LinearLayout card(Context context) {
		LinearLayout card = new LinearLayout(context);
		card.setOrientation(LinearLayout.VERTICAL);
		card.setBackground(rounded(context, CARD, CARD_STROKE, 6f));
		int pad = dp(context, 20);
		card.setPadding(pad, pad, pad, pad);
		return card;
	}

	/** 标题：黄色、加粗、字距略松，跟游戏标题一个调子 */
	static TextView title(Context context, String text, int color) {
		return title(context, text, color, 21);
	}

	static TextView title(Context context, String text, int color, float sizeSp) {
		TextView view = new TextView(context);
		view.setText(text);
		view.setTextColor(color);
		view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
		view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
		view.setLetterSpacing(0.04f);
		view.setPadding(0, 0, 0, dp(context, 14));
		return view;
	}

	/** 正文：行距放宽，长文案才好读 */
	static TextView body(Context context, String text) {
		TextView view = new TextView(context);
		view.setText(text);
		view.setTextColor(TEXT);
		view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
		view.setLineSpacing(dp(context, 7), 1f);
		return view;
	}

	/**
	 * 隐私告知正文：首次启动页与设置里的说明页都用这一个，保证两处手感一致——
	 * 都能长按选中复制、都能点开里面的政策链接。之前只有说明页开了选中，两处不一样。
	 */
	static TextView noticeBody(Context context, String text) {
		TextView view = body(context, text);
		view.setTextIsSelectable(true);
		//政策链接要能直接点开，别让人手抄
		view.setAutoLinkMask(Linkify.WEB_URLS);
		return view;
	}

	/** 按钮：方角偏圆的黑描边块，主次靠底色区分 */
	static Button button(Context context, String text, int background, boolean primary) {
		Button btn = new Button(context);
		btn.setText(text);
		btn.setAllCaps(false);
		btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, primary ? 17 : 15);
		btn.setTextColor(primary ? 0xFFFFFFFF : 0xFFE0E0E0);
		btn.setTypeface(btn.getTypeface(), primary
				? android.graphics.Typeface.BOLD
				: android.graphics.Typeface.NORMAL);
		btn.setGravity(Gravity.CENTER);
		btn.setBackground(rounded(context, background, BTN_STROKE, 5f));
		//系统按钮默认带海拔阴影和最小宽度，跟方正的像素面板不搭，去掉
		btn.setStateListAnimator(null);
		btn.setMinWidth(0);
		btn.setMinimumWidth(0);
		btn.setMinHeight(0);
		btn.setMinimumHeight(0);
		btn.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));
		return btn;
	}

	static Button primaryButton(Context context, String text) {
		return button(context, text, BTN_PRIMARY, true);
	}

	static Button secondaryButton(Context context, String text) {
		return button(context, text, BTN_SECONDARY, false);
	}

}
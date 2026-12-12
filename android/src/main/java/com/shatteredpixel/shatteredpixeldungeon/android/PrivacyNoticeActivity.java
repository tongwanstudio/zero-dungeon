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

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * 设置页里打开的隐私说明。
 *
 * 做成原生页面而不是游戏内窗口：文案篇幅长，游戏窗口得自己量高度、自己做滚动，
 * 竖屏小屏上很容易被切掉或排版错乱；系统控件天生支持滚动、选择文字和长按识别链接，
 * 对这类合规文本更合适。
 *
 * 不参与首次启动的流程，不影响游戏主流程，关闭后回到游戏。
 */
public class PrivacyNoticeActivity extends Activity {

	@Override
	protected void onCreate (Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().setStatusBarColor(UiStyle.BG);
		getWindow().setNavigationBarColor(UiStyle.BG);
		setContentView(buildUi());
	}

	private ScrollView buildUi () {
		LinearLayout card = UiStyle.card(this);

		PrivacyStrings text = PrivacyStrings.get(this);
		card.addView(UiStyle.title(this, text.title, UiStyle.TITLE));

		TextView body = UiStyle.noticeBody(this, text.notice);
		card.addView(body);

		Button close = UiStyle.primaryButton(this, text.close);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		lp.topMargin = UiStyle.dp(this, 20);
		close.setOnClickListener(v -> finish());
		card.addView(close, lp);

		LinearLayout root = new LinearLayout(this);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setGravity(Gravity.CENTER);
		int pad = UiStyle.dp(this, 18);
		root.setPadding(pad, pad, pad, pad);
		root.addView(card, new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		ScrollView scroll = new ScrollView(this);
		scroll.setBackgroundColor(UiStyle.BG);
		//避开状态栏与导航栏，否则标题会顶到系统栏上
		scroll.setFitsSystemWindows(true);
		scroll.setFillViewport(true);
		scroll.addView(root, new ScrollView.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
		return scroll;
	}

}
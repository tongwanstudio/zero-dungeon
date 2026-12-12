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
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;


/**
 * 首次启动的隐私告知页。
 *
 * 做成独立 Activity 而不是游戏 Activity 里的对话框：游戏窗口是全屏半透明主题，
 * 在它上面弹系统对话框在 Android 14/15 上不可靠（首帧未绘制时窗口 token 还不稳定），
 * 独立页面用纯系统主题，不依赖 libGDX 的生命周期。
 *
 * 另外这里装了崩溃记录：游戏启动阶段出问题时没有系统提示，也拿不到日志，
 * 于是把未捕获异常写到私有目录，下次打开直接把堆栈显示出来。
 */
public class PrivacyActivity extends Activity {

	@Override
	protected void onCreate (Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		//页面固定深色，系统栏也压成同色，免得系统是浅色主题时顶部横一道白
		getWindow().setStatusBarColor(UiStyle.BG);
		getWindow().setNavigationBarColor(UiStyle.BG);

		CrashLog.install(this);

		// 上次启动崩过就先显示原因，别又一头撞进去
		String crash = CrashLog.read(this);
		if (crash != null) {
			try {
				setContentView(buildCrashUi(crash));
				return;
			} catch (Throwable t) {
				//崩溃页也起不来时，清掉记录继续走正常流程，别把入口堵死
				CrashLog.clear(this);
			}
		}

		// 已经做过选择（同意或拒绝）就直接进游戏，不再重复打扰
		if (PrivacyConsent.isDecided(this)) {
			goGame();
			return;
		}

		try {
			setContentView(buildPrivacyUi());
		} catch (Throwable t) {
			//首屏自己崩了就等于把玩家锁在门外，这里退回到系统控件再试一次
			CrashLog.record(this, t);
			showFallbackUi();
		}
	}

	/**
	 * 兜底告知：纯系统控件，不依赖 UiStyle，样式会朴素一些，
	 * 但至少保证告知能显示、能做出选择，而不是直接把游戏卡死。
	 */
	private void showFallbackUi () {
		try {
			PrivacyStrings text = PrivacyStrings.get(this);
			new AlertDialog.Builder(this)
					.setTitle(text.title)
					.setMessage(text.notice)
					.setPositiveButton(text.agree, (d, w) -> {
						PrivacyConsent.accept(this);
						goGame();
					})
					.setNegativeButton(text.decline, (d, w) -> {
						PrivacyConsent.decline(this);
						goGame();
					})
					.setCancelable(false)
					.show();
		} catch (Throwable t) {
			//连系统弹窗都起不来，只能先放人进去；此时授权仍是未决，不会采集
			CrashLog.record(this, t);
			goGame();
		}
	}

	/* ---------- 隐私告知 ---------- */

	private ScrollView buildPrivacyUi () {
		LinearLayout card = UiStyle.card(this);

		PrivacyStrings text = PrivacyStrings.get(this);
		card.addView(UiStyle.title(this, text.title, UiStyle.TITLE));

		//文案与设置页的说明页共用一份，避免两处措辞不一致
		//选中复制、链接可点的处理也统一走 UiStyle.noticeBody，两处体验一致
		card.addView(UiStyle.noticeBody(this, text.notice));

		Button agree = UiStyle.primaryButton(this, text.agree);
		LinearLayout.LayoutParams agreeLp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		agreeLp.topMargin = UiStyle.dp(this, 20);
		agree.setOnClickListener(v -> {
			PrivacyConsent.accept(this);
			goGame();
		});
		card.addView(agree, agreeLp);

		Button deny = UiStyle.secondaryButton(this, text.decline);
		LinearLayout.LayoutParams denyLp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		denyLp.topMargin = UiStyle.dp(this, 10);
		// 拒绝同样能玩，只是统计不采集。先确认一次，避免误触。
		deny.setOnClickListener(v -> showDeclineConfirm());
		card.addView(deny, denyLp);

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

	/* ---------- 拒绝前的确认 ---------- */

	/** 拒绝确认弹窗。保存引用是为了横竖屏切换时能重排，否则宽度会停在创建时的数值。 */
	private Dialog declineDialog;
	private LinearLayout declineCard;
	private ScrollView declineDetailScroll;
	private View declineDetailInner;

	/**
	 * 拒绝采集时的二次确认。
	 *
	 * 自己搭而不用系统 AlertDialog：系统弹窗的圆角和配色跟这套面板对不上，
	 * 而且按钮样式改起来别扭。这里本身就是普通 Activity，自己画对话框没有窗口 token 的风险。
	 */
	private void showDeclineConfirm () {
		final Dialog dialog = new Dialog(this);
		dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

		LinearLayout card = UiStyle.card(this);
		final PrivacyStrings text = PrivacyStrings.get(this);
		card.addView(UiStyle.title(this, text.declineTitle, UiStyle.TITLE, 17));
		//收起态只留一句结论，完整说明点开再看，避免一上来就铺满整屏
		card.addView(UiStyle.body(this, text.declineSummary));

		final TextView detail = UiStyle.body(this, text.declineDetail);

		final ScrollView detailScroll = new ScrollView(this);
		detailScroll.addView(detail);
		detailScroll.setVisibility(View.GONE);

		LinearLayout.LayoutParams detailLp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		detailLp.topMargin = UiStyle.dp(this, 12);
		card.addView(detailScroll, detailLp);

		final TextView toggle = new TextView(this);
		toggle.setText(text.expand);
		toggle.setTextColor(UiStyle.TITLE);
		toggle.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
		toggle.setPadding(0, UiStyle.dp(this, 12), 0, 0);
		card.addView(toggle);

		toggle.setOnClickListener(v -> {
			boolean expand = detailScroll.getVisibility() != View.VISIBLE;
			if (expand) {
				detailScroll.setVisibility(View.VISIBLE);
				toggle.setText(text.collapse);
			} else {
				detailScroll.setVisibility(View.GONE);
				toggle.setText(text.expand);
			}
			//展开与收起都按当前屏幕重新算一次高度
			applyDeclineLayout();
		});

		Button go = UiStyle.primaryButton(this, text.continueGame);
		LinearLayout.LayoutParams goLp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		goLp.topMargin = UiStyle.dp(this, 18);
		go.setOnClickListener(v -> {
			dialog.dismiss();
			PrivacyConsent.decline(this);
			goGame();
		});
		card.addView(go, goLp);

		Button back = UiStyle.secondaryButton(this, text.back);
		LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		backLp.topMargin = UiStyle.dp(this, 10);
		back.setOnClickListener(v -> dialog.dismiss());
		card.addView(back, backLp);

		dialog.setContentView(card);
		Window window = dialog.getWindow();
		if (window != null) {
			window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
			//没有遮罩时弹窗和底下的页面糊在一起，看不出层级
			window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
			WindowManager.LayoutParams attrs = window.getAttributes();
			attrs.dimAmount = 0.72f;
			window.setAttributes(attrs);
		}

		declineDialog = dialog;
		declineCard = card;
		declineDetailScroll = detailScroll;
		declineDetailInner = detail;

		dialog.setOnDismissListener(d -> {
			declineDialog = null;
			declineCard = null;
			declineDetailScroll = null;
			declineDetailInner = null;
		});

		dialog.show();
		applyDeclineLayout();
	}

	/**
	 * 按当前屏幕重新排布拒绝弹窗。
	 *
	 * 弹窗的宽度是像素值，一旦算死在创建时的屏幕上，转屏后就不会跟着变，横屏时高度不够还会把按钮顶出屏幕。
	 * 这里每次都重新取屏幕尺寸：除了展开区以外的部分高度是固定的，剩下的才留给展开区，
	 * 内容再长也只在框内滚动，两个按钮始终留在外面。
	 */
	private void applyDeclineLayout () {
		if (declineDialog == null || declineCard == null || declineDetailScroll == null) return;
		Window window = declineDialog.getWindow();
		if (window == null) return;

		DisplayMetrics dm = getResources().getDisplayMetrics();
		//横屏时 90% 屏宽会让每行塞进太多字，加个上限，宽屏上也保持易读的行长
		final int width = Math.min((int) (dm.widthPixels * 0.9f), UiStyle.dp(this, 520));
		//留出状态栏与底部导航条，横屏时这两块很占地方
		final int maxHeight = (int) (dm.heightPixels * 0.82f);
		window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);

		declineCard.post(() -> {
			if (declineDialog == null || !declineDialog.isShowing()) return;

			int innerWidth = Math.max(1,
					width - declineCard.getPaddingLeft() - declineCard.getPaddingRight());

			//先把展开区放回自适应，这样量出来的高度才是"内容真正需要多高"。
			//直接读 getMeasuredHeight 会拿到上一轮布局的旧值，展开那一刻尤其不准。
			ViewGroup.LayoutParams reset = declineDetailScroll.getLayoutParams();
			reset.height = ViewGroup.LayoutParams.WRAP_CONTENT;
			declineDetailScroll.setLayoutParams(reset);

			declineCard.measure(
					View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
					View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
			int natural = declineCard.getMeasuredHeight();

			if (declineDetailScroll.getVisibility() != View.VISIBLE) {
				return;
			}

			declineDetailInner.measure(
					View.MeasureSpec.makeMeasureSpec(innerWidth, View.MeasureSpec.EXACTLY),
					View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
			int innerHeight = declineDetailInner.getMeasuredHeight();

			//除展开区以外的总占用（标题、摘要、按钮、间距、内边距），都已含在自然高度里
			int other = Math.max(0, natural - innerHeight);
			int minVisible = UiStyle.dp(this, 56);
			int available = Math.max(minVisible, maxHeight - other);
			int target = Math.min(innerHeight, available);

			if (target < innerHeight) {
				ViewGroup.LayoutParams scrollLp = declineDetailScroll.getLayoutParams();
				scrollLp.height = target;
				declineDetailScroll.setLayoutParams(scrollLp);
			}
		});
	}

	@Override
	public void onConfigurationChanged (android.content.res.Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		//转屏后按新尺寸重排，否则弹窗还停在旧屏幕的宽度和高度上
		applyDeclineLayout();
	}

	@Override
	protected void onDestroy () {
		//弹窗还开着时 Activity 被销毁会漏窗口，这里先收掉
		if (declineDialog != null) {
			declineDialog.dismiss();
			declineDialog = null;
		}
		super.onDestroy();
	}

	/* ---------- 崩溃显示 ---------- */

	private ScrollView buildCrashUi (String crash) {
		LinearLayout card = UiStyle.card(this);

		PrivacyStrings text = PrivacyStrings.get(this);
		card.addView(UiStyle.title(this, text.crashTitle, UiStyle.DANGER, 18));

		TextView body = UiStyle.body(this, crash);
		body.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 11);
		body.setTypeface(Typeface.MONOSPACE);
		body.setTextIsSelectable(true);
		card.addView(body);

		Button clear = UiStyle.primaryButton(this, text.crashClear);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		lp.topMargin = UiStyle.dp(this, 18);
		clear.setOnClickListener(v -> {
			CrashLog.clear(this);
			recreate();
		});
		card.addView(clear, lp);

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

	/* ---------- 跳转 ---------- */

	/** 防连点：入口页一闪就 finish，手快的人两下点击可能拉起两个游戏 Activity，
	 *  后一个会在 onResume 里把前一个当成重复实例连任务一起清掉，表现就是刚进就退。 */
	private boolean navigating = false;

	private void goGame () {
		if (navigating) return;
		navigating = true;
		startActivity(new Intent(this, AndroidLauncher.class));
		finish();
	}

}
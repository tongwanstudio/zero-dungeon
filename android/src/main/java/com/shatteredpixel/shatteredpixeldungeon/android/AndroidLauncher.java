/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.ViewConfiguration;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.badlogic.gdx.backends.android.AndroidAudio;
import com.badlogic.gdx.backends.android.AsynchronousAndroidAudio;
import com.badlogic.gdx.graphics.g2d.freetype.FreeType;
import com.badlogic.gdx.utils.GdxNativesLoader;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.PrivacySettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.android.analytics.Analytics;
import com.shatteredpixel.shatteredpixeldungeon.android.analytics.AnalyticsProvider;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.services.news.NewsImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.UpdateImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.Updates;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Game;
import com.watabou.utils.FileUtils;

public class AndroidLauncher extends AndroidApplication {
	
	public static AndroidApplication instance;

	/** 本进程是否已经调用过 start，避免在设置页反复开关时重复计入启动次数 */
	private static boolean analyticsStarted = false;

	/** 本进程是否已经初始化过 SDK，Activity 重建时不再重复 init */
	private static boolean analyticsInitialized = false;
	
	private static AndroidPlatformSupport support;
	
	@SuppressLint("SetTextI18n")
	@Override
	protected void onCreate (Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		//入口是 PrivacyActivity，走到这里说明隐私关已经过了、可以初始化游戏。
		//本 Activity 自己不做跳转：libGDX 的 onDestroy 会无条件调用 keyboardHeightProvider.close()，
		//在 initialize() 之前被 finish 就会空指针，表现出来就是一闪而退。
		launch();
	}

	private void launch () {

		try {
			GdxNativesLoader.load();
			FreeType.initFreeType();
		} catch (Exception e){
			GdxNativesLoader.disableNativesLoading = true;
			AndroidMissingNativesHandler.error = e;
			Intent intent = new Intent(this, AndroidMissingNativesHandler.class);
			startActivity(intent);
			finish();
			//let initialization continue for a moment so that we can set up things libGDX expects to be set up
		}

		//there are some things we only need to set up on first launch
		if (instance == null) {

			instance = this;

			try {
				Game.version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
			} catch (PackageManager.NameNotFoundException e) {
				Game.version = "???";
			}
			try {
				Game.versionCode = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
			} catch (PackageManager.NameNotFoundException e) {
				Game.versionCode = 0;
			}

			Gdx.app = this;

			//we want to try and ID if we were installed by a 3rd party appstore.
			// If so we vary update and news checking a bit.
			String installer;
			try {
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R){
					installer = getPackageManager().getInstallSourceInfo(getPackageName()).getInstallingPackageName();
				} else {
					installer = getPackageManager().getInstallerPackageName(getPackageName());
				}
				if (installer == null) installer = "???";
			} catch (Exception e) {
				installer = "???";
			}

			//if we were installed by a known 3rd party appstore that auto-updates, disable update checking
			if (UpdateImpl.supportsUpdates()
					&& !installer.contains("fdroid") && !installer.contains("com.looker.droidify") && !installer.contains("com.uptodown")) {
				Updates.service = UpdateImpl.getUpdateService();
			}

			//F-Droid specifically considers auto news checking to be an 'anti-feature', so default it to false
			if (NewsImpl.supportsNews()) {
				if (installer.contains("fdroid") || installer.contains("com.looker.droidify")){
					SPDSettings.newsDefault = false;
				}
				News.service = NewsImpl.getNewsService();
			}

			FileUtils.setDefaultFileProperties(Files.FileType.Local, "");

			// grab preferences directly using our instance first
			// so that we don't need to rely on Gdx.app, which isn't initialized yet.
			// Note that we use a different prefs name on android for legacy purposes,
			// this is the default prefs filename given to an android app (.xml is automatically added to it)
			SPDSettings.set(instance.getPreferences("ShatteredPixelDungeon"));

		} else {
			instance = this;
		}

		//Shattered still overrides the back gesture behaviour, but we need to do it in a new way
		// (API added in Android 13, functionality enforced in Android 16)
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			//we post this to a runnable so that it's delayed and overrides
			// default GDX back handling, which only sends a key down event
			runnables.add(new Runnable() {
				@Override
				public void run() {
					getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, new OnBackInvokedCallback() {
						@Override
						public void onBackInvoked() {
							KeyEvent.addKeyEvent(new KeyEvent(Input.Keys.BACK, true));
							KeyEvent.addKeyEvent(new KeyEvent(Input.Keys.BACK, false));
						}
					});
				}
			});
		}

		AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
		config.depth = 0;

		//we manage this ourselves
		config.useImmersiveMode = false;
		
		config.useCompass = false;
		config.useAccelerometer = false;
		
		if (support == null) support = new AndroidPlatformSupport();
		else                 support.reloadGenerators();
		
		support.updateSystemUI();

		Button.longClick = ViewConfiguration.getLongPressTimeout()/1000f;

		//启动与活跃统计：进程内只在这里调一次，热启动不会重复计入启动次数。
		//用户拒绝采集时照常进游戏，但完全不碰 SDK——不 init 也不 start，
		//这样"未确认前零采集"不依赖 SDK 自身对 init 的行为，从调用链上就不给它机会。
		if (PrivacyConsent.isAccepted(this)) {
			Analytics analytics = AnalyticsProvider.get();
			if (!analyticsInitialized) {
				analytics.init(this, true);
				analyticsInitialized = true;
			}
			if (!analyticsStarted) {
				analytics.start(this);
				analyticsStarted = true;
			}
		}

		//把开关接到游戏内的设置页（隐私 tab）。core 不依赖平台实现，只认这里注入的这层。
		//这里只拿 Application 上下文：这层是进程级的静态引用，抓住 Activity 会在重建后泄漏。
		final Context appContext = getApplicationContext();
		PrivacySettings.handler(new PrivacySettings.Handler() {
			@Override
			public boolean supported() {
				//本地没放 jar 时实现类不存在，这时开关应该置灰而不是假装能点
				//用 available() 而不是 get()：后者会真的实例化，拒绝授权的用户不该被牵连到
				return AnalyticsProvider.available();
			}

			@Override
			public boolean enabled() {
				return PrivacyConsent.isAccepted(appContext);
			}

			@Override
			public void setEnabled(boolean enabled) {
				Analytics a = AnalyticsProvider.get();
				if (enabled) {
					PrivacyConsent.accept(appContext);
					//第一次开启时才真正初始化，之后只是把授权状态改回 true
					if (!analyticsInitialized) {
						a.init(appContext, true);
						analyticsInitialized = true;
					}
					a.setEnabled(appContext, true);
					if (!analyticsStarted) {
						a.start(appContext);
						analyticsStarted = true;
					}
				} else {
					PrivacyConsent.decline(appContext);
					//撤权立即停止采集，不等下次启动
					a.setEnabled(appContext, false);
				}
			}

			@Override
			public void openNotice() {
				Intent intent = new Intent(appContext, PrivacyNoticeActivity.class);
				//用 Application 上下文启动页面，必须带这个标记
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				appContext.startActivity(intent);
			}
		});

		initialize(new ShatteredPixelDungeon(support), config);
		
	}

	@Override
	public AndroidAudio createAudio(Context context, AndroidApplicationConfiguration config) {
		return new AsynchronousAndroidAudio(context, config);
	}

	@Override
	protected void onResume() {
		//prevents weird rare cases where the app is running twice
		//instance 还没建立说明首次启动还没走到 launch()（例如正在显示隐私告知），
		//这时不能把自己当成重复实例关掉，否则弹窗刚出来就被销毁
		if (instance != null && instance != this){
			finishAndRemoveTask();
		}
		super.onResume();
	}

	@SuppressLint("GestureBackNavigation")
	@Override
	public void onBackPressed() {
		//do nothing, game should catch all back presses
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		support.updateSystemUI();
	}
	
	@Override
	public void onMultiWindowModeChanged(boolean isInMultiWindowMode) {
		super.onMultiWindowModeChanged(isInMultiWindowMode);
		support.updateSystemUI();
	}
}
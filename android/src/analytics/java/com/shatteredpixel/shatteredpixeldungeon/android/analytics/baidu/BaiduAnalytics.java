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

package com.shatteredpixel.shatteredpixeldungeon.android.analytics.baidu;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import com.baidu.mobstat.StatService;
import com.shatteredpixel.shatteredpixeldungeon.android.analytics.Analytics;

/**
 * 百度移动统计实现。
 *
 * AppKey 与渠道从 AndroidManifest 的 meta-data 读取，不在代码里再写一份，避免两处配置失配。
 * 本文件所在的源集是否参与编译，取决于本地是否放了 SDK 的 jar，见 android/build.gradle。
 */
public class BaiduAnalytics implements Analytics {

	private static final String META_APP_KEY = "BaiduMobAd_STAT_ID";
	private static final String META_CHANNEL = "BaiduMobAd_CHANNEL";
	private static final String DEFAULT_CHANNEL = "tongwan";

	@Override
	public void init (Context context, boolean authorized) {
		try {
			String appKey = meta(context, META_APP_KEY);
			if (appKey == null || appKey.isEmpty()) {
				// 清单没配 key 就不启用，避免 SDK 内部出现空 key 的无意义请求
				return;
			}

			String channel = meta(context, META_CHANNEL);
			if (channel == null || channel.isEmpty()) {
				channel = DEFAULT_CHANNEL;
			}

			// 传 Application 上下文：SDK 内部会按 Application 处理，传 Activity 有被强转的风险
			Context app = context.getApplicationContext();

			// 授权状态必须在任何初始化动作之前确立，否则 SDK 可能已经按默认值开始采集
			StatService.setAuthorizedState(app, authorized);
			StatService.init(app, appKey, channel);
		} catch (Throwable t) {
			// 统计失败绝不能连累游戏启动
		}
	}

	@Override
	public void start (Context context) {
		try {
			StatService.start(context.getApplicationContext());
		} catch (Throwable t) {
			// 同上
		}
	}

	@Override
	public void setEnabled (Context context, boolean enabled) {
		try {
			StatService.setAuthorizedState(context.getApplicationContext(), enabled);
		} catch (Throwable t) {
			// 同上
		}
	}

	private static String meta (Context context, String name) {
		try {
			ApplicationInfo info = context.getPackageManager()
					.getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
			Bundle data = info.metaData;
			return data == null ? null : data.getString(name);
		} catch (Exception e) {
			return null;
		}
	}

}
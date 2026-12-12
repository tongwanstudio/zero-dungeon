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

package com.shatteredpixel.shatteredpixeldungeon.android.analytics;

import android.content.Context;

/**
 * 统计分析实现的装载点。
 *
 * 实现类名以字符串给出，只有本地放了 SDK 的 jar、源集被编入时才能找到；
 * 找不到就用空实现顶上。这是全项目唯一一处反射，目的只是让源码在没有闭源 SDK 时也能编译。
 */
public final class AnalyticsProvider {

	private static final String IMPL_CLASS =
			"com.shatteredpixel.shatteredpixeldungeon.android.analytics.baidu.BaiduAnalytics";

	private static volatile Analytics instance;

	/** 实现类在不在，查一次就够 */
	private static volatile Boolean implAvailable;

	private AnalyticsProvider () {}

	public static Analytics get () {
		Analytics local = instance;
		if (local == null) {
			synchronized (AnalyticsProvider.class) {
				local = instance;
				if (local == null) {
					local = load();
					instance = local;
				}
			}
		}
		return local;
	}

	/**
	 * 只判断实现类在不在，不实例化。
	 * 设置页判断开关能不能点时会用到：用户拒绝授权时连 SDK 的类都不该被加载，
	 * 这里用不初始化类的方式查一次，查得到才算可用。
	 */
	public static boolean available () {
		Boolean cached = implAvailable;
		if (cached != null) return cached;
		boolean ok;
		try {
			Class.forName(IMPL_CLASS, false, AnalyticsProvider.class.getClassLoader());
			ok = true;
		} catch (Throwable t) {
			ok = false;
		}
		implAvailable = ok;
		return ok;
	}

	private static Analytics load () {
		try {
			return (Analytics) Class.forName(IMPL_CLASS).newInstance();
		} catch (Throwable t) {
			// 没放 jar 属于正常情况，静默退回空实现
			return NOOP;
		}
	}

	public static final Analytics NOOP = new Analytics() {
		@Override
		public void init (Context context, boolean authorized) {}

		@Override
		public void start (Context context) {}

		@Override
		public void setEnabled (Context context, boolean enabled) {}
	};

}
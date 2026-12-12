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
 * 统计分析入口。
 *
 * 具体实现放在可选源集 src/analytics 中，只在本地存在统计 SDK 的 jar 时参与编译；
 * 没有 jar 时由 {@link AnalyticsProvider} 退回空实现，构建与游戏运行都不受影响。
 *
 * 加新统计能力时在接口里补方法，在实现里写正常调用即可，不要在调用点写反射。
 */
public interface Analytics {

	/**
	 * 初始化。必须在 {@link #start} 之前调用，且 authorized 为 false 时不得采集。
	 */
	void init (Context context, boolean authorized);

	/**
	 * 开始一次会话统计，进程内只应调用一次。
	 */
	void start (Context context);

	/**
	 * 运行时开关授权状态，用于用户回心转意或撤回同意。
	 * 关闭后不得继续采集个人信息。
	 */
	void setEnabled (Context context, boolean enabled);

}
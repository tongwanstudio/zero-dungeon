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
import android.content.SharedPreferences;

/**
 * 隐私授权状态的读写。
 *
 * 三态而不是布尔：未决 / 同意 / 拒绝。
 * 未决表示还没问过，要弹隐私页；拒绝表示问过但不同意，同样不再重复打扰，
 * 而且必须照常进游戏，只是统计 SDK 不采集——这是《个人信息保护法》的要求，
 * 统计属于非必要处理，不能以拒绝为由拒绝提供基本功能。
 *
 * 界面在 {@link PrivacyActivity}，这里只负责落盘。
 */
public final class PrivacyConsent {

	public static final int UNDECIDED = 0;
	public static final int ACCEPTED = 1;
	public static final int DECLINED = 2;

	private static final String PREFS = "zero_privacy";
	private static final String KEY_STATE = "state";

	/** 旧版本只有一个布尔值，升级后读出来迁移成三态，避免老用户被重新弹一次。 */
	private static final String KEY_LEGACY_ACCEPTED = "accepted";

	private PrivacyConsent () {}

	public static int state (Context context) {
		SharedPreferences prefs = prefs(context);
		int state = prefs.getInt(KEY_STATE, UNDECIDED);
		if (state != UNDECIDED) {
			return state;
		}
		// 迁移：旧版本点过同意就视为已同意
		if (prefs.getBoolean(KEY_LEGACY_ACCEPTED, false)) {
			prefs.edit().putInt(KEY_STATE, ACCEPTED).remove(KEY_LEGACY_ACCEPTED).apply();
			return ACCEPTED;
		}
		return UNDECIDED;
	}

	/** 是否已经做过选择，做过就不再弹窗。 */
	public static boolean isDecided (Context context) {
		return state(context) != UNDECIDED;
	}

	/** 是否允许采集。只有明确同意才是 true。 */
	public static boolean isAccepted (Context context) {
		return state(context) == ACCEPTED;
	}

	public static void accept (Context context) {
		write(context, ACCEPTED);
	}

	/** 拒绝。拒绝之后游戏照常可用，仅统计不采集。 */
	public static void decline (Context context) {
		write(context, DECLINED);
	}

	/** 恢复成未决，下次启动重新征询。设置页里想重新走一遍流程时用。 */
	public static void reset (Context context) {
		prefs(context).edit().remove(KEY_STATE).remove(KEY_LEGACY_ACCEPTED).apply();
	}

	private static void write (Context context, int state) {
		prefs(context).edit()
				.putInt(KEY_STATE, state)
				.remove(KEY_LEGACY_ACCEPTED)
				.apply();
	}

	private static SharedPreferences prefs (Context context) {
		return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}

}
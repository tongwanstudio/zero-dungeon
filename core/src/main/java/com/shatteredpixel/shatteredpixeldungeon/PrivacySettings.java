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

package com.shatteredpixel.shatteredpixeldungeon;

/**
 * 第三方统计授权的桥接层。
 *
 * core 是跨平台代码，统计只存在于 Android 侧，所以这里不写任何平台实现，
 * 只留一个可注入的 Handler：Android 在启动时注入，桌面与其它平台不注入，
 * 设置页据此把开关置灰，避免出现"能点但没用"的控件。
 *
 * 后续再接别的第三方 SDK 时，在这里补方法即可，设置页的隐私 tab 统一读这里。
 */
public final class PrivacySettings {

	public interface Handler {
		/** 当前平台是否真的接了统计，没有就只展示不可操作。 */
		boolean supported();

		/** 用户当前是否授权采集。 */
		boolean enabled();

		/** 改变授权。必须立即生效，不能等到下次启动。 */
		void setEnabled(boolean enabled);

		/** 打开完整的隐私说明。文案较长，交给平台自带的滚动页面展示。 */
		void openNotice();
	}

	private static Handler handler;

	private PrivacySettings() {}

	public static void handler(Handler h) {
		handler = h;
	}

	public static boolean supported() {
		return handler != null && handler.supported();
	}

	public static boolean enabled() {
		return handler != null && handler.enabled();
	}

	public static void setEnabled(boolean enabled) {
		if (handler != null) handler.setEnabled(enabled);
	}

	public static void openNotice() {
		if (handler != null) handler.openNotice();
	}

}
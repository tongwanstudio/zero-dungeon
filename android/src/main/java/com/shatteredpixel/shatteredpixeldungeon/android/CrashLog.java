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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * 启动阶段崩溃的本地记录。
 *
 * 有些机型上启动失败是不带任何系统提示的，玩家只看到一闪就退回桌面，
 * 开发侧也拿不到 logcat。这里把未捕获异常写进应用私有目录，
 * 下次启动由 {@link PrivacyActivity} 把内容显示在屏幕上，方便直接截图。
 */
public final class CrashLog {

	private static final String FILE_NAME = "last_crash.txt";
	private static final int MAX_LINES = 80;

	/** 同一进程里只装一次，避免重复包装异常处理器导致调用链越叠越长。 */
	private static boolean installed = false;

	private CrashLog () {}

	/** 安装未捕获异常记录器，沿用系统原有的处理，不改变崩溃行为。 */
	public static void install (final Context context) {
		if (installed) return;
		installed = true;

		final Context app = context.getApplicationContext();
		final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
		Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
			try {
				StringWriter sw = new StringWriter();
				throwable.printStackTrace(new PrintWriter(sw));
				try (FileOutputStream out = new FileOutputStream(file(app))) {
					out.write(sw.toString().getBytes("UTF-8"));
				}
			} catch (Throwable ignored) {
			}
			if (previous != null) {
				previous.uncaughtException(thread, throwable);
			}
		});
	}

	/** 主动记一条异常，用于不该崩但崩了的地方（比如首屏构建失败）。 */
	public static void record (Context context, Throwable throwable) {
		try {
			StringWriter sw = new StringWriter();
			throwable.printStackTrace(new PrintWriter(sw));
			try (FileOutputStream out = new FileOutputStream(file(context.getApplicationContext()))) {
				out.write(sw.toString().getBytes("UTF-8"));
			}
		} catch (Throwable ignored) {
		}
	}

	public static boolean has (Context context) {
		return file(context.getApplicationContext()).exists();
	}

	public static String read (Context context) {
		File f = file(context.getApplicationContext());
		if (!f.exists()) return null;

		StringBuilder sb = new StringBuilder();
		try (BufferedReader r = new BufferedReader(new FileReader(f))) {
			String line;
			int lines = 0;
			while ((line = r.readLine()) != null && lines < MAX_LINES) {
				sb.append(line).append('\n');
				lines++;
			}
		} catch (Exception e) {
			return null;
		}
		return sb.length() == 0 ? null : sb.toString();
	}

	public static void clear (Context context) {
		//noinspection ResultOfMethodCallIgnored
		file(context.getApplicationContext()).delete();
	}

	private static File file (Context appContext) {
		return new File(appContext.getFilesDir(), FILE_NAME);
	}

}
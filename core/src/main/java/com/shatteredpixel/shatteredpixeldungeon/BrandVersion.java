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
 * 版本号唯一来源。
 * VERSION 是本改版自己的版本号（0.x = 代号零阶段，正式定名后升 1.0.0）；
 * BASE_VERSION 是所基于的上游 Shattered Pixel Dungeon 版本，只在关于页与改动页出现。
 * 注意：与 build.gradle 的 appVersionName 保持一致。
 */
public class BrandVersion {

	public static final String VERSION = "0.1.5";
	public static final String BASE_VERSION = "4.0.3";

	public static String display(){
		return "v" + VERSION;
	}
}

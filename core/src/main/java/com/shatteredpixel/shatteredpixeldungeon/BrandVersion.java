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
 * VERSION_CODE 是给系统看的整数版本码，必须严格递增，发版时与 VERSION 一起改；
 * BASE_VERSION 是所基于的上游 Shattered Pixel Dungeon 版本，只在关于页与改动页出现。
 * 注意：与 build.gradle 的 appVersionName / appVersionCode 保持一致。
 *
 * 版本码不再由 git 提交数推算：那样会随上游历史深度、clone 深浅、历史改写而漂移。
 * 现在它就是一个手写常量，任何机器构建出来的值都相同，归档可复现。
 * 取值规则：起点 933000 对应 0.3.0 首发，此后每发一个包 +1。
 */
public class BrandVersion {

	public static final String VERSION = "0.3.8";
	public static final int VERSION_CODE = 933086;
	public static final String BASE_VERSION = "4.0.3";

	public static String display(){
		return "v" + VERSION;
	}
}

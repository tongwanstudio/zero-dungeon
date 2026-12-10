/*
 * 零号像素地牢（PANDO 社区）
 *
 * 本文件为本改版新增，不来自上游 Shattered Pixel Dungeon。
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

package com.shatteredpixel.shatteredpixeldungeon.services.news;

public class NewsImpl {

	private static final NewsService newsChecker = new PandoNews();

	public static NewsService getNewsService(){
		return newsChecker;
	}

	public static boolean supportsNews(){
		//正式包（android release / desktop）用的就是这个实现，恒为 true。
		//数据设置页的"自动检查新闻"和"仅在WIFI环境下检查"两个开关挂在它下面，
		//所以正式包里这两个开关始终显示；debug 包接的是 debugNews，那边返回 false。
		return true;
	}

}
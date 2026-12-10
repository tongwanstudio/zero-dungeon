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

package com.shatteredpixel.shatteredpixeldungeon.services.news;

public class NewsImpl {

	private static NewsService newsChecker = null;

	public static NewsService getNewsService(){
		return newsChecker;
	}

	public static boolean supportsNews(){
		//本分支关闭官方新闻拉取，改为外链。
		//注意：这是 debug 包专用的实现，android release 和 desktop 接的是
		//services/news/pandoNews，那边 supportsNews() 恒为 true，
		//所以判断正式包行为时不要看这个返回值。
		return false;
	}

}

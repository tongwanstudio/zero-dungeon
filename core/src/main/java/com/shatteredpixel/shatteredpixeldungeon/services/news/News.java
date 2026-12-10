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

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public class News {

	public static NewsService service;

	public static boolean supportsNews(){
		return service != null;
	}

	private static Date lastCheck = null;
	private static final long CHECK_DELAY = 1000*60*60; //1 hour

	//正在进行的请求，避免弱网下反复进出标题页时叠加多个并发请求
	private static long checkStarted = 0;
	//超过这个时间还没回调，就认为那次请求已经失效，允许重新发起
	private static final long CHECK_STALE = 1000*30;

	public static void checkForNews(){
		if (!supportsNews()) return;
		if (checkStarted != 0 && (new Date().getTime() - checkStarted) < CHECK_STALE) return;
		if (lastCheck != null && (new Date().getTime() - lastCheck.getTime()) < CHECK_DELAY) return;

		boolean useHTTPS = true;
		if (Gdx.app.getType() == Application.ApplicationType.Android && Gdx.app.getVersion() < 20){
			useHTTPS = false; //android versions below 5.0 don't support TLSv1.2 by default
		}
		checkStarted = new Date().getTime();
		service.checkForArticles(!SPDSettings.WiFi(), useHTTPS, new NewsService.NewsResultCallback() {
			@Override
			public void onArticlesFound(ArrayList<NewsArticle> articles) {
				checkStarted = 0;
				lastCheck = new Date();
				News.articles = articles;
			}

			@Override
			public void onConnectionFailed() {
				checkStarted = 0;
				//清掉检查时间，下次进标题页会立刻重试
				lastCheck = null;
				//已加载的文章保留，避免一次超时或服务器抖动就把列表整个清空
				//本改版改动：上游此处为 News.articles = null;
			}
		});

	}

	private static ArrayList<NewsArticle> articles;

	public static synchronized boolean articlesAvailable(){
		return articles != null && !articles.isEmpty();
	}

	public static synchronized ArrayList<NewsArticle> articles(){
		return new ArrayList<>(articles);
	}

	public static synchronized int unreadArticles(Date lastRead) {
		int unread = 0;
		if (articles != null) {
			for (NewsArticle article : articles) {
				if (article.date.after(lastRead)) unread++;
			}
		}
		return unread;
	}

	public static synchronized void clearArticles(){
		articles = null;
		lastCheck = null;
		//主动清空（关新闻、切WIFI、点重试）时一并放开请求锁，让下一次调用立刻生效
		checkStarted = 0;
	}

	public static Image parseArticleIcon(NewsArticle article){
		return parseIcon(article == null ? null : article.icon);
	}

	public static Image parseIcon(String spec){

		try {

			//recognized formats are:
			//"ICON: <name of enum constant in Icons.java>"
			if (spec.startsWith("ICON: ")){
				return Icons.get(Icons.valueOf(spec.replace("ICON: ", "")));
			//"ITEM: <integer constant corresponding to values in ItemSpriteSheet.java>"
			} else if (spec.startsWith("ITEM: ")){
				return new ItemSprite(Integer.parseInt(spec.replace("ITEM: ", "")));
			//"<asset filename>, <tx left>, <tx top>, <width>, <height>"
			} else {
				String[] split = spec.split(", ");
				return new Image( split[0],
						Integer.parseInt(split[1]),
						Integer.parseInt(split[2]),
						Integer.parseInt(split[3]),
						Integer.parseInt(split[4]));
			}

		//if we run into any formatting errors (or icon is null), default to the news icon
		} catch (Exception e){
			if (spec != null) ShatteredPixelDungeon.reportException(e);
			return Icons.get(Icons.NEWS);
		}
	}

	public static String parseArticleDate(NewsArticle article){
		Calendar cal = GregorianCalendar.getInstance();
		cal.setTime(article.date);
		return cal.get(Calendar.YEAR)
				+ "-" + String.format("%02d", cal.get(Calendar.MONTH)+1)
				+ "-" + String.format("%02d", cal.get(Calendar.DAY_OF_MONTH));
	}

}

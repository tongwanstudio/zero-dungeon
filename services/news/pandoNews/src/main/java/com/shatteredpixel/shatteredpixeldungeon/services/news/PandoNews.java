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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.XmlReader;
import com.watabou.noosa.Game;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * 从 WordPress 分类 Atom feed 拉取游戏公告，转成上游的 NewsArticle。
 *
 * 数据源：https://www.1155wan.com/?cat=70,71,72,73,74&feed=atom
 * cat=70 是「零号像素地牢」父分类，71~74 是它的子分类：版本、更新、活动、其他。
 * 多个 ID 用逗号分隔是 OR 关系，后台只管勾子分类即可，不必再勾父分类。
 * 用 ?cat=ID 而不是 /category/slug/，避免中文 slug 编码问题。
 *
 * 与上游 ShatteredNews 完全解耦：上游那个类保持原样，这里只负责把 WP 的 Atom
 * 转成客户端能吃的结构（日期转 Date、摘要去 HTML、图标转 ICON: 标记）。
 */
public class PandoNews extends NewsService {

	private static final String FEED_URL = "https://www.1155wan.com/?cat=70,71,72,73,74&feed=atom";

	private static final int MAX_SUMMARY = 140;

	@Override
	public void checkForArticles(boolean useMetered, boolean forceHTTPS, NewsResultCallback callback) {

		if (!useMetered && !Game.platform.connectedToUnmeteredNetwork()) {
			callback.onConnectionFailed();
			return;
		}

		Net.HttpRequest httpGet = new Net.HttpRequest(Net.HttpMethods.GET);
		httpGet.setUrl(FEED_URL);
		httpGet.setHeader("Accept", "application/atom+xml");
		httpGet.setTimeOut(15000);

		Gdx.net.sendHttpRequest(httpGet, new Net.HttpResponseListener() {
			@Override
			public void handleHttpResponse(Net.HttpResponse httpResponse) {
				try {
					XmlReader reader = new XmlReader();
					XmlReader.Element feed = reader.parse(httpResponse.getResultAsStream());

					ArrayList<NewsArticle> articles = new ArrayList<>();

					for (XmlReader.Element entry : feed.getChildrenByName("entry")) {

						// 没有日期的条目直接丢掉，未读统计依赖 date，不能留空
						Date date = parseDate(entry.get("published", ""));
						if (date == null) {
							continue;
						}

						NewsArticle article = new NewsArticle();
						article.title = plainText(entry.get("title", ""));
						article.summary = summary(entry.get("summary", ""), article.title);
						article.date = date;
						article.icon = iconFor(entry.getChildrenByName("category"));

						// 优先取 rel=alternate 的正文链接，没有就退回第一个 link
						for (XmlReader.Element link : entry.getChildrenByName("link")) {
							String rel = link.getAttribute("rel", "");
							if ("alternate".equals(rel) || article.URL == null) {
								article.URL = link.getAttribute("href", null);
								if ("alternate".equals(rel)) break;
							}
						}

						if (!article.title.isEmpty()) {
							articles.add(article);
						}
					}

					if (articles.isEmpty()) {
						callback.onConnectionFailed();
					} else {
						callback.onArticlesFound(articles);
					}

				} catch (Exception e) {
					Game.reportException(e);
					callback.onConnectionFailed();
				}
			}

			@Override
			public void failed(Throwable t) {
				callback.onConnectionFailed();
			}

			@Override
			public void cancelled() {
				callback.onConnectionFailed();
			}
		});
	}

	/** WP 的 published 形如 2026-12-08T21:56:16Z，是 UTC */
	static Date parseDate(String raw) {
		if (raw == null || raw.length() < 19) {
			return null;
		}
		try {
			SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH);
			fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
			return fmt.parse(raw.substring(0, 19));
		} catch (ParseException e) {
			return null;
		}
	}

	private static String summary(String raw, String title) {
		String text = plainText(raw);
		// 主题会在摘要尾部补一段「<a>标题</a>最先出现在 <a>站名</a>。」，连同重复的标题一起砍掉
		int tail = text.indexOf("最先出现在");
		if (tail > 0) {
			text = text.substring(0, tail).trim();
			if (title != null && !title.isEmpty() && text.endsWith(title)) {
				text = text.substring(0, text.length() - title.length()).trim();
			}
		}
		if (text.length() > MAX_SUMMARY) {
			text = text.substring(0, MAX_SUMMARY).trim() + "…";
		}
		return text;
	}

	/** 去标签、解常见实体、压空白 */
	private static String plainText(String raw) {
		if (raw == null) {
			return "";
		}
		String text = raw.replaceAll("<[^>]*>", " ");
		text = text.replace("&nbsp;", " ")
				.replace("&amp;", "&")
				.replace("&lt;", "<")
				.replace("&gt;", ">")
				.replace("&quot;", "\"")
				.replace("&#39;", "'")
				.replace("&#8211;", "-")
				.replace("&#8212;", "—")
				.replace("&#8230;", "…")
				.replace("&hellip;", "…");
		return text.replaceAll("\\s+", " ").trim();
	}

	/** 子分类与图标的对应关系，改分类名时这里要同步改 */
	private static final String[][] SUBCATEGORY_ICONS = {
			{"版本", "ICON: CHANGES"},
			{"更新", "ICON: JOURNAL"},
			{"活动", "ICON: CALENDAR"},
			{"其他", "ICON: INFO"},
	};

	/**
	 * 只挂一个子分类时显示该分类的图标；挂多个或者一个都没挂，一律用卷轴，
	 * 避免列表项里堆一串图标把标题挤没。
	 */
	private static String iconFor(Array<XmlReader.Element> categories) {
		String found = null;
		int matched = 0;
		if (categories != null) {
			for (String[] pair : SUBCATEGORY_ICONS) {
				for (XmlReader.Element c : categories) {
					if (pair[0].equals(c.getAttribute("term", "").trim())) {
						matched++;
						found = pair[1];
						break;
					}
				}
			}
		}
		return matched == 1 ? found : "ICON: NEWS";
	}
}

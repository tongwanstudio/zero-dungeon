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

package com.shatteredpixel.shatteredpixeldungeon.services.updates;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.watabou.noosa.Game;
import com.watabou.utils.DeviceCompat;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import javax.net.ssl.SSLProtocolException;

/**
 * 同万更新接口的客户端实现。
 *
 * 服务端是 WordPress 插件「同万App更新接口」，每个应用一条独立地址，
 * 返回 {"versionCode":int,"versionName":str,"desc":str,"url":str}。
 * 只比对 versionCode，点击更新打开下载页，不下载安装包本体。
 */
public class TongwanUpdates extends UpdateService {

	// 更新地址由后台插件生成，一个平台一条，互不干扰。
	// 安卓与 PC 是两个不同的分发包，版本推进节奏不同，必须分开维护。
	public static final String UPDATE_URL_ANDROID = "https://www.1155wan.com/linghao-xiangsu-dilao-update/";
	public static final String UPDATE_URL_DESKTOP = "https://www.1155wan.com/linghao-xiangsu-dilao-pc-update/";

	private static final int TIMEOUT_MS = 8000;

	// 便于在服务端日志里区分来源，也避免某些 WAF 拦截空 UA
	private static final String USER_AGENT = "TongwanUpdates/1.0";

	// 当前平台对应的更新地址：安卓走安卓那条，桌面走 PC 那条
	public static String updateUrl() {
		return DeviceCompat.isDesktop() ? UPDATE_URL_DESKTOP : UPDATE_URL_ANDROID;
	}

	@Override
	public boolean supportsUpdatePrompts() {
		return true;
	}

	@Override
	public boolean supportsBetaChannel() {
		// 没有 beta 通道，设置页不显示该开关
		return false;
	}

	@Override
	public void checkForUpdate(boolean useMetered, boolean includeBetas, final UpdateResultCallback callback) {

		// 与上游一致：非 WiFi 且用户不允许走流量时不联网
		if (!useMetered && !Game.platform.connectedToUnmeteredNetwork()) {
			callback.onConnectionFailed();
			return;
		}

		Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
		request.setUrl(updateUrl());
		request.setTimeOut(TIMEOUT_MS);
		request.setHeader("Accept", "application/json");
		request.setHeader("User-Agent", USER_AGENT);

		Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {

			@Override
			public void handleHttpResponse(final Net.HttpResponse response) {
				// libGDX 的 net 回调在工作线程，回调里的游戏状态一律回主线程再改
				onMainThread(new Runnable() {
					@Override
					public void run() {
						try {
							int status = response.getStatus().getStatusCode();
							if (status < 200 || status >= 300) {
								callback.onConnectionFailed();
								return;
							}

							String body = response.getResultAsString();
							if (body == null || body.trim().isEmpty()) {
								callback.onConnectionFailed();
								return;
							}

							AvailableUpdateData update = parse(body, Game.versionCode);
							if (update == null) {
								callback.onNoUpdateFound();
							} else {
								callback.onUpdateAvailable(update);
							}

						} catch (Exception e) {
							// 解析失败多半是 CDN 或防火墙返回了 HTML
							Game.reportException(e);
							callback.onConnectionFailed();
						}
					}
				});
			}

			@Override
			public void failed(final Throwable t) {
				onMainThread(new Runnable() {
					@Override
					public void run() {
						// 老系统 TLS 协商失败的常见情形，静默当作没有更新，避免反复弹错
						if (t instanceof SSLProtocolException) {
							callback.onNoUpdateFound();

						// 断网、超时、连不上都是常见网络状况，不该当成程序异常上报
						} else if (t instanceof UnknownHostException
								|| t instanceof SocketTimeoutException
								|| t instanceof ConnectException) {
							callback.onConnectionFailed();

						} else {
							Game.reportException(t);
							callback.onConnectionFailed();
						}
					}
				});
			}

			@Override
			public void cancelled() {
				onMainThread(new Runnable() {
					@Override
					public void run() {
						callback.onConnectionFailed();
					}
				});
			}
		});
	}

	/**
	 * 把动作投递到游戏主线程执行。
	 * 网络回调在 libGDX 的工作线程，直接改 Updates 里的状态会和渲染线程抢数据。
	 */
	private static void onMainThread(Runnable action) {
		if (Gdx.app != null) {
			Gdx.app.postRunnable(action);
		} else {
			// 没有应用实例时（测试或提前退出），就地执行
			action.run();
		}
	}

	@Override
	public void initializeUpdate(AvailableUpdateData update) {
		// 打开下载页，由用户在浏览器里下载，不在应用内直接装包
		Game.platform.openURI(update.URL);
	}

	/**
	 * 把接口返回的 JSON 解析成更新数据。
	 *
	 * @param body             响应正文
	 * @param localVersionCode 本地版本码，用于判断是否真的更新
	 * @return 有可用更新时返回数据，否则返回 null（无更新）
	 * @throws Exception 正文不是合法 JSON 时抛出
	 */
	static AvailableUpdateData parse(String body, int localVersionCode) throws Exception {
		JsonValue json = new JsonReader().parse(body);

		int remoteCode = json.getInt("versionCode", 0);

		// 0 表示服务端把该应用标为暂无更新，不能当成"有更新"
		if (remoteCode <= 0) {
			return null;
		}

		// 本地版本码读不到时不做判断，否则任何正数都会被当成新版本
		if (localVersionCode <= 0) {
			return null;
		}

		// 只有严格大于本地版本才提示，用 != 会在版本回退时误报
		if (remoteCode <= localVersionCode) {
			return null;
		}

		// 没有下载页就等于没有可用更新，别弹出点了没反应的窗
		String url = json.getString("url", "");
		if (url == null || url.trim().isEmpty()) {
			return null;
		}

		AvailableUpdateData update = new AvailableUpdateData();
		update.versionCode = remoteCode;
		// 空值保持 null，由界面回落到本地化文案，这里不塞任何硬编码字符串
		update.versionName = emptyToNull(json.getString("versionName", ""));
		update.desc = emptyToNull(json.getString("desc", ""));
		update.URL = url.trim();

		return update;
	}

	private static String emptyToNull(String s) {
		if (s == null) {
			return null;
		}
		s = s.trim();
		return s.isEmpty() ? null : s;
	}

	@Override
	public boolean supportsReviews() {
		return false;
	}

	@Override
	public void initializeReview(ReviewResultCallback callback) {
		callback.onComplete();
	}

	@Override
	public void openReviewURI() {
		// no review functionality
	}
}
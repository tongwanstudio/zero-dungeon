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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toast;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndLicense;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;

/**
 * 社区外链统一管理。链接未就绪时使用占位符 "#"，点击只提示不跳转。
 */
public class BrandLinks {

	public static final String UPDATE_URL = "https://www.1155wan.com/linghao-xiangsu-dilao";
	public static final String COMMUNITY_URL = "https://forum.1155wan.com/t/linghao-xiangsu-dilao";
	//源代码下载入口统一由下载页提供，指向页面「关于」区
	public static final String SOURCE_URL = "https://www.1155wan.com/linghao-xiangsu-dilao#about";
	public static final String STUDIO_URL = "https://www.1155wan.com/";
	//游戏内公告列表底部的「查阅更多」，指向本站零号像素地牢分类归档
	public static final String NEWS_URL = "https://www.1155wan.com/topics/linghao-xiangsu-dilao/";
	//隐私政策网页版：关于页的「隐私政策」入口使用，需与 NOTICE.md 中的地址保持一致。
	//设置里的「隐私与数据」走的是应用内说明（PrivacySettings.openNotice），不读这里。
	public static final String PRIVACY_URL = "https://www.1155wan.com/linghao-xiangsu-dilao-privacy";
	//GPL-3.0 许可证全文已随应用打包（assets/LICENSE.txt），此标记只用于触发本地阅读窗，不是网址
	public static final String LICENSE_URL = "local:license";

	private static final String PLACEHOLDER = "#";

	public static boolean isPlaceholder( String url ){
		return url == null || url.isEmpty() || PLACEHOLDER.equals(url);
	}

	public static void open( String url ){
		if (LICENSE_URL.equals(url)) {
			Scene scene = ShatteredPixelDungeon.scene();
			if (scene != null) scene.addToFront( new WndLicense() );
			return;
		}
		if (isPlaceholder(url)) {
			toast(Messages.get(BrandLinks.class, "pending"));
			return;
		}
		ShatteredPixelDungeon.platform.openURI( url );
	}

	private static Toast currentToast;

	private static void toast( String text ){
		Scene scene = ShatteredPixelDungeon.scene();
		if (scene == null || PixelScene.uiCamera == null) {
			return;
		}
		dismissToast();
		currentToast = new Toast( text ){
			private float life = 3f;
			@Override
			protected void onClose(){
				dismissToast();
			}
			@Override
			public void update(){
				super.update();
				life -= Game.elapsed;
				if (life <= 0f) dismissToast();
			}
		};
		currentToast.camera = PixelScene.uiCamera;
		currentToast.setPos( (PixelScene.uiCamera.width - currentToast.width())/2, PixelScene.uiCamera.height - 60 );
		scene.add( currentToast );
	}

	private static void dismissToast(){
		if (currentToast != null){
			if (currentToast.parent != null) currentToast.parent.remove( currentToast );
			currentToast.destroy();
			currentToast = null;
		}
	}

}
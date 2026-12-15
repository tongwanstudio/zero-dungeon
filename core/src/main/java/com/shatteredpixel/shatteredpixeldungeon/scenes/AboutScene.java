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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.BrandLinks;
import com.shatteredpixel.shatteredpixeldungeon.BrandVersion;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

public class AboutScene extends PixelScene {

	@Override
	public void create() {
		super.create();

		final float colWidth = landscape() ? 120 : 130;
		final float fullWidth = colWidth * (landscape() ? 2 : 1);

		int w = Camera.main.width;
		int h = Camera.main.height;

		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground( w, h );
		add( BG );

		//darkens the arches
		add(new ColorBlock(w, h, 0x44000000));

		ScrollPane list = new ScrollPane( new Component() );
		add( list );

		Component content = list.content();
		content.clear();

		//*** 本改版（置顶） ***

		CreditsBlock ours = new CreditsBlock(true, Window.TITLE_COLOR,
				"零号像素地牢",
				Icons.ZERO.get(),
				"v" + BrandVersion.VERSION + "\nPANDO 社区出品 · 同万工作室制作与维护\n基于 Shattered Pixel Dungeon 4.0.3 的非官方改版，改动集中在界面、图标与各类入口\n整体以 GPL-3.0 授权"
						+ "\n\n音乐\n_kissan4_《Galactic Arcade》· _Omar Faruque_《Cyberpunk Night Drive》，均来自 Pixabay",
				"游戏官网",
				BrandLinks.UPDATE_URL,
				"社区",
				BrandLinks.COMMUNITY_URL,
				"关于工作室",
				BrandLinks.STUDIO_URL,
				"隐私政策",
				BrandLinks.PRIVACY_URL,
				"GPL-3.0 许可证",
				BrandLinks.LICENSE_URL);

		ours.setExtraGap(6);

		float topY = insets.top + (landscape() ? 26 : 6);
		ours.setRect((w - fullWidth)/2f, topY, colWidth, 0);
		if (landscape()) ours.setRect((w - fullWidth)/2f - 6, topY, fullWidth, 0);
		content.add(ours);

		float creditsY = ours.bottom() + 12;

		//*** Shattered Pixel Dungeon Credits ***

		CreditsBlock shpx = new CreditsBlock(true, Window.SHPX_COLOR,
				"Shattered Pixel Dungeon",
				Icons.SHPX.get(),
				"Developed by: _Evan Debenham_\nBased on Pixel Dungeon's open source",
				"ShatteredPixel.com",
				"https://ShatteredPixel.com");
		if (landscape()){
			shpx.setRect((w - fullWidth)/2f - 6, creditsY, 120, 0);
		} else {
			shpx.setRect((w - fullWidth)/2f, creditsY, 120, 0);
		}
		content.add(shpx);

		addLine(shpx.top() - 4, content);

		CreditsBlock aleks = new CreditsBlock(false, Window.SHPX_COLOR,
				"Splash & Dungeon Art:",
				Icons.ALEKS.get(),
				"Aleksandar Komitov",
				"alekskomitov.com",
				"https://www.alekskomitov.com/");
		aleks.setSize(colWidth/2f, 0);
		if (landscape()){
			aleks.setPos(shpx.right(), creditsY);
		} else {
			aleks.setPos(w/2f - colWidth/2f, shpx.bottom()+6);
		}
		content.add(aleks);

		CreditsBlock lumine = new CreditsBlock(false, Window.SHPX_COLOR,
				"Composer:",
				Icons.LUMINE.get(),
				"Lumine Haaristo",
				"youtube.com/@Lumine...",
				"https://www.youtube.com/@LumineThomasHaaristo");
		lumine.setRect(aleks.right(), aleks.top(), colWidth/2f, 0);
		content.add(lumine);

		CreditsBlock pumpkin = new CreditsBlock(false, Window.SHPX_COLOR,
				"Item Pixel Art:",
				Icons.PUMPKINVOLT.get(),
				"PumpkinVolt",
				null,
				null);
		pumpkin.setSize(colWidth/2f, 0);
		pumpkin.setRect(aleks.left(), aleks.bottom()+6, colWidth/2f, 0);
		content.add(pumpkin);

		CreditsBlock celesti = new CreditsBlock(false, Window.SHPX_COLOR,
				"Sound Effects:",
				Icons.CELESTI.get(),
				"Celesti",
				"celesti-whispers.itch.io",
				"https://celesti-whispers.itch.io/");
		celesti.setRect(pumpkin.right(), pumpkin.top(), colWidth/2f, 0);
		content.add(celesti);

		CreditsBlock alastair = new CreditsBlock(false, Window.SHPX_COLOR,
				"Additional Pixel Art:",
				Icons.ALASTAIR.get(),
				"Alastair Braun",
				null,
				null);
		alastair.setSize(colWidth/2f, 0);
		alastair.setRect(pumpkin.left(), celesti.bottom()+6, colWidth/2f, 0);
		content.add(alastair);

		//*** Pixel Dungeon Credits ***

		final int WATA_COLOR = 0x55AAFF;
		CreditsBlock wata = new CreditsBlock(true, WATA_COLOR,
				"Pixel Dungeon",
				Icons.WATA.get(),
				"Developed by: _Watabou_\nInspired by Brian Walker's Brogue",
				"watabou.itch.io",
				"https://watabou.itch.io/");
		if (landscape()){
			wata.setRect(shpx.left(), alastair.bottom() + 8, colWidth, 0);
		} else {
			wata.setRect(shpx.left(), alastair.bottom() + 8, colWidth, 0);
		}
		content.add(wata);

		addLine(wata.top() - 4, content);

		CreditsBlock cube = new CreditsBlock(false, WATA_COLOR,
				"Music:",
				Icons.CUBE_CODE.get(),
				"Cube Code",
				null,
				null);
		cube.setSize(colWidth/2f, 0);
		if (landscape()){
			cube.setPos(wata.right() + colWidth/4f, wata.top() + (wata.height() - cube.height())/2f);
		} else {
			cube.setPos(aleks.left() + colWidth/4f, wata.bottom()+6);
		}
		content.add(cube);

		//*** libGDX Credits ***

		final int GDX_COLOR = 0xE44D3C;
		CreditsBlock gdx = new CreditsBlock(true,
				GDX_COLOR,
				"libGDX",
				Icons.LIBGDX.get(),
				"ShatteredPD is powered by _libGDX_!",
				"libgdx.com",
				"https://libgdx.com/");
		if (landscape()){
			gdx.setRect(wata.left(), wata.bottom() + 8, colWidth, 0);
		} else {
			gdx.setRect(wata.left(), cube.bottom() + 8, colWidth, 0);
		}
		content.add(gdx);

		addLine(gdx.top() - 4, content);

		CreditsBlock arcnor = new CreditsBlock(false, GDX_COLOR,
				"Pixel Dungeon GDX:",
				Icons.ARCNOR.get(),
				"Edu García",
				"gamedev.place/@arcnor",
				"https://mastodon.gamedev.place/@arcnor");
		arcnor.setSize(colWidth/2f, 0);
		if (landscape()){
			arcnor.setPos(gdx.right(), gdx.top() + (gdx.height() - arcnor.height())/2f);
		} else {
			arcnor.setPos(aleks.left(), gdx.bottom()+6);
		}
		content.add(arcnor);

		CreditsBlock purigro = new CreditsBlock(false, GDX_COLOR,
				"Shattered GDX Help:",
				Icons.PURIGRO.get(),
				"Kevin MacMartin",
				"github.com/prurigro",
				"https://github.com/prurigro/");
		purigro.setRect(arcnor.right()+2, arcnor.top(), colWidth/2f, 0);
		content.add(purigro);

		//*** Transifex Credits ***

		CreditsBlock transifex = new CreditsBlock(true,
				Window.TITLE_COLOR,
				null,
				null,
				"ShatteredPD is community-translated via _Transifex_! Thank you so much to all of Shattered's volunteer translators!",
				"transifex.com/shattered-pixel/...",
				"https://explore.transifex.com/shattered-pixel/shattered-pixel-dungeon/");
		transifex.setRect((Camera.main.width - colWidth)/2f, purigro.bottom() + 12, colWidth, 0);
		content.add(transifex);

		addLine(transifex.top() - 4, content);

		addLine(transifex.bottom() + 4, content);

		//*** Freesound Credits ***

		CreditsBlock freesound = new CreditsBlock(true,
				Window.TITLE_COLOR,
				null,
				null,
				"Shattered Pixel Dungeon uses the following sound samples from _freesound.org_:\n\n" +

				"Creative Commons Attribution License:\n" +
				"_SFX ATTACK SWORD 001.wav_ by _JoelAudio_\n" +
				"_Pack: Slingshots and Longbows_ by _saturdaysoundguy_\n" +
				"_Cracking/Crunching, A.wav_ by _InspectorJ_\n" +
				"_Extracting a sword.mp3_ by _Taira Komori_\n" +
				"_Pack: Uni Sound Library_ by _timmy h123_\n\n" +

				"Creative Commons Zero License:\n" +
				"_Pack: Movie Foley: Swords_ by _Black Snow_\n" +
				"_machine gun shot 2.flac_ by _qubodup_\n" +
				"_m240h machine gun burst 4.flac_ by _qubodup_\n" +
				"_Pack: Onomatopoeia_ by _Adam N_\n" +
				"_Pack: Watermelon_ by _lolamadeus_\n" +
				"_metal chain_ by _Mediapaja2009_\n" +
				"_Pack: Sword Clashes Pack_ by _JohnBuhr_\n" +
				"_Pack: Metal Clangs and Pings_ by _wilhellboy_\n" +
				"_Pack: Stabbing Stomachs & Crushing Skulls_ by _TheFilmLook_\n" +
				"_Sheep bleating_ by _zachrau_\n" +
				"_Lemon,Juicy,Squeeze,Fruit.wav_ by _Filipe Chagas_\n" +
				"_Lemon,Squeeze,Squishy,Fruit.wav_ by _Filipe Chagas_",
				"freesound.org",
				"https://www.freesound.org");
		freesound.setRect(transifex.left()-10, transifex.bottom() + 8, colWidth+20, 0);
		content.add(freesound);

		content.setSize( fullWidth, freesound.bottom()+10 + insets.bottom );

		list.setRect( 0, 0, w, h );
		list.scrollTo(0, 0);

		ExitButton btnExit = new ExitButton();
		int ofs = PixelScene.landscape() ? 0 : 4;
		btnExit.setPos( Camera.main.width - btnExit.width() - ofs, ofs );
		add( btnExit );

		//fadeIn();
	}
	
	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchScene(TitleScene.class);
	}

	private void addLine( float y, Group content ){
		ColorBlock line = new ColorBlock(Camera.main.width, 1, 0xFF333333);
		line.y = y;
		content.add(line);
	}

	private static class CreditsBlock extends Component {

		boolean large;
		RenderedTextBlock title;
		Image avatar;
		Flare flare;
		RenderedTextBlock body;

		//[代号零] 本改版区块额外加的纵向间隙：标题→头像、头像→正文、正文→链接三处各加一次；
		//默认 0，上游各区块的行为与原来完全一致
		private float extraGap = 0;

		java.util.List<RenderedTextBlock> links = new java.util.ArrayList<>();
		java.util.List<ColorBlock> linkUnderlines = new java.util.ArrayList<>();
		java.util.List<PointerArea> linkButtons = new java.util.ArrayList<>();

		//many elements can be null, but body is assumed to have content.
		//links come in text/url pairs, 0~3 pairs supported
		private CreditsBlock(boolean large, int highlight, String title, Image avatar, String body, final String... links){
			super();

			this.large = large;

			if (title != null) {
				this.title = PixelScene.renderTextBlock(title, large ? 8 : 6);
				if (highlight != -1) this.title.hardlight(highlight);
				add(this.title);
			}

			if (avatar != null){
				this.avatar = avatar;
				add(this.avatar);
			}

			if (large && highlight != -1 && this.avatar != null){
				this.flare = new Flare( 7, 24 ).color( highlight, true ).show(this.avatar, 0);
				this.flare.angularSpeed = 20;
			}

			this.body = PixelScene.renderTextBlock(body, 6);
			if (highlight != -1) this.body.setHightlighting(true, highlight);
			if (large) this.body.align(RenderedTextBlock.CENTER_ALIGN);
			add(this.body);

			int color = 0xFFFFFFFF;
			if (highlight != -1) color = 0xFF000000 | highlight;

			for (int i = 0; i + 1 < links.length; i += 2){
				final String url = links[i+1];
				if (links[i] == null || url == null) continue;

				ColorBlock underline = new ColorBlock(1, 1, color);
				add(underline);
				linkUnderlines.add(underline);

				RenderedTextBlock text = PixelScene.renderTextBlock(links[i], 6);
				if (highlight != -1) text.hardlight(highlight);
				add(text);
				this.links.add(text);

				PointerArea area = new PointerArea(0, 0, 0, 0){
					@Override
					protected void onClick( PointerEvent event ) {
						BrandLinks.open( url );
					}
				};
				add(area);
				linkButtons.add(area);
			}
		}

		/** [代号零] 给本区块的标题、正文、链接之间各加一点间隙。 */
		private void setExtraGap( float extraGap ){
			this.extraGap = extraGap;
		}

		@Override
		protected void layout() {
			super.layout();

			float topY = top();

			if (title != null){
				title.maxWidth((int)width());
				title.setPos( x + (width() - title.width())/2f, topY);
				topY += title.height() + (large ? 2 : 1) + extraGap;
			}

			if (large){

				if (avatar != null){
					avatar.x = x + (width()-avatar.width())/2f;
					avatar.y = topY;
					PixelScene.align(avatar);
					if (flare != null){
						flare.point(avatar.center());
					}
					topY = avatar.y + avatar.height() + 2 + extraGap;
				}

				body.maxWidth((int)width());
				body.setPos( x + (width() - body.width())/2f, topY);
				topY += body.height() + 2 + extraGap;

			} else {

				if (avatar != null){
					avatar.x = x;
					body.maxWidth((int)(width() - avatar.width - 1));

					float fullAvHeight = Math.max(avatar.height(), 16);
					if (fullAvHeight > body.height()){
						avatar.y = topY + (fullAvHeight - avatar.height())/2f;
						PixelScene.align(avatar);
						body.setPos( avatar.x + avatar.width() + 1, topY + (fullAvHeight - body.height())/2f);
						topY += fullAvHeight + 1;
					} else {
						avatar.y = topY + (body.height() - fullAvHeight)/2f;
						PixelScene.align(avatar);
						body.setPos( avatar.x + avatar.width() + 1, topY);
						topY += body.height() + 2;
					}

				} else {
					topY += 1;
					body.maxWidth((int)width());
					body.setPos( x, topY);
					topY += body.height()+2;
				}

			}

			if (!links.isEmpty()){
				if (large) topY += 1;
				float gap = 8;

				for (RenderedTextBlock l : links){
					l.maxWidth((int)width());
				}

				//先把链接按宽度折行，再逐行居中
				java.util.List<java.util.List<Integer>> rows = new java.util.ArrayList<>();
				java.util.List<Integer> row = new java.util.ArrayList<>();
				float rowW = 0;
				for (int i = 0; i < links.size(); i++){
					float w = links.get(i).width();
					if (!row.isEmpty() && rowW + gap + w > width()){
						rows.add(row);
						row = new java.util.ArrayList<>();
						rowW = 0;
					}
					rowW += (row.isEmpty() ? 0 : gap) + w;
					row.add(i);
				}
				if (!row.isEmpty()) rows.add(row);

				for (java.util.List<Integer> r : rows){
					float totalW = 0;
					for (int i : r) totalW += links.get(i).width();
					totalW += gap * (r.size() - 1);

					float lx = x + (width() - totalW)/2f;
					float lineH = 0;
					for (int i : r){
						RenderedTextBlock l = links.get(i);
						l.setPos( lx, topY );
						lx += l.width() + gap;
						lineH = Math.max(lineH, l.height());

						ColorBlock u = linkUnderlines.get(i);
						u.size(l.width(), PixelScene.align(0.49f));
						u.x = l.left();
						u.y = l.bottom()+1;

						PointerArea a = linkButtons.get(i);
						a.x = l.left()-1;
						a.y = l.top()-1;
						a.width = l.width()+2;
						a.height = l.height()+2;
					}
					topY += lineH + 2;
				}
			}

			topY -= 2;

			height = Math.max(height, topY - top());
		}
	}
}

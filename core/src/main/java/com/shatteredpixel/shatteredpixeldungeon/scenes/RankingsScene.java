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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDailies;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndRanking;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndVictoryCongrats;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;

public class RankingsScene extends PixelScene {
	
	private static final float ROW_HEIGHT_MAX	= 20;
	private static final float ROW_HEIGHT_MIN	= 12;

	//[代号零] 横屏高缩放（2412×1080、缩放 6 → 世界高 180）时 11 条记录只分到 14 格：
	//既压不住 16 高的徽章/职业图标，又正好触发上游「行高 ≤14 左右交错」，会叠成一团。
	//这种情况改成固定行高 20 + 滚动列表；竖屏能顶到 20，仍走上游原排法。
	private static final float ROW_HEIGHT_LANDSCAPE_SCROLL = 20;
	//横屏单行分不到 15 格才转滚动。阈值不是图标高度 16：行高 15 与图标只差 1 格，肉眼看不出；
	//这样 4:3 平板横屏（世界高 200，单行约 15.8）还能保持一屏全显，只有真正挤成一团时才滚。
	private static final float ROW_HEIGHT_SCROLL_TRIGGER = 15;
	//滚动内容的左右留白：光圈中心在行左缘往右 8 格、半径 24，最左伸到行外 16 格；
	//内容由 ScrollPane 的独立相机裁切，这里留 22（必需 16 + 6 格余量），不会被左边线切掉一角。
	private static final float ROW_PAD_X = 22;
	//光圈在行的上下方向最多伸出 14（中心 10、半径 24），只在光圈所在行贴着内容边缘时才需要留
	private static final float ROW_PAD_Y = 14;

	private static final float MAX_ROW_WIDTH    = 160;

	private static final float GAP	= 4;

	@Override
	public void create() {
		
		super.create();

		//[代号零] 与标题页共用同一套主题曲，列表一致时进出不重启音乐；
		//死亡后或结局后进入本页同样播这首
		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_TITLE_1, Assets.Music.THEME_TITLE_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;
		
		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground(w, h);
		add( BG );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		Rankings.INSTANCE.load();

		IconTitle title = new IconTitle( Icons.RANKINGS.get(), Messages.get(this, "title"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);
		
		if (Rankings.INSTANCE.records.size() > 0) {

			float fitHeight = (h - 26)/Rankings.INSTANCE.records.size();

			//[代号零] 横屏单行分不到 15 格时改走固定行高 + 滚动列表，其余情况走上游原排法。
			//两种排法各自独立成方法，其中 layoutRecords() 是上游原文搬运（仅少一层缩进），
			//合并上游更新时把上游那一块整体贴回去即可。
			if (landscape() && fitHeight < ROW_HEIGHT_SCROLL_TRIGGER) {
				layoutRecordsScrolling( insets, w, h );
			} else {
				layoutRecords( insets, w, h );
			}
			
			if (Rankings.INSTANCE.totalNumber >= Rankings.TABLE_SIZE) {
				
				RenderedTextBlock label = PixelScene.renderTextBlock( 8 );
				label.hardlight( 0xCCCCCC );
				label.setHightlighting(true, Window.SHPX_COLOR);
				label.text( Messages.get(this, "total") + " _" + Rankings.INSTANCE.wonNumber + "_/" + Rankings.INSTANCE.totalNumber );
				add( label );
				
				label.setPos(
						insets.left + (w - label.width()) / 2,
						insets.top + h - label.height() - 2*GAP
				);
				align(label);

			}
			
		} else {

			RenderedTextBlock noRec = PixelScene.renderTextBlock(Messages.get(this, "no_games"), 8);
			noRec.hardlight( 0xCCCCCC );
			noRec.setPos(
					insets.left + (w - noRec.width()) / 2,
					insets.top + (h - noRec.height()) / 2
			);
			align(noRec);
			add(noRec);
			
		}

		ExitButton btnExit = new ExitButton();
		btnExit.setPos( Camera.main.width - btnExit.width() - insets.right, insets.top );
		add( btnExit );

		float left = insets.left + (PixelScene.landscape() && !DeviceCompat.isDesktop() ? 10 : 0);

		if (Rankings.INSTANCE.latestDaily != null) {
			IconButton btnDailies = new IconButton(Icons.CALENDAR.get()) {
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront(new WndDailies());
				}

				@Override
				protected void onPointerUp() {
					icon.hardlight(0.5f, 1f, 2f);
				}
			};
			btnDailies.icon().hardlight(0.5f, 1f, 2f);
			btnDailies.setRect( left, insets.top, 16, 20 );
			left += 16;
			add(btnDailies);
		}

		if (Dungeon.daily){
			addToFront(new WndDailies());
		} else if (Badges.isUnlocked(Badges.Badge.VICTORY) && !SPDSettings.victoryNagged()) {
			SPDSettings.victoryNagged(true);
			add(new WndVictoryCongrats());
		}

		fadeIn();
	}

	//[代号零] 上游原排法：正文逐行取自 upstream RankingsScene.create()，仅整体少一层缩进，
	//便于合并上游更新时逐行对齐。
	private void layoutRecords( RectF insets, int w, int h ) {
		//attempts to give each record as much space as possible, ideally as much space as portrait mode
		float rowHeight = GameMath.gate(ROW_HEIGHT_MIN, (h - 26)/Rankings.INSTANCE.records.size(), ROW_HEIGHT_MAX);

		float left = (w - Math.min( MAX_ROW_WIDTH, w )) / 2 + GAP;
		float top = (h - rowHeight  * Rankings.INSTANCE.records.size()) / 2;
		
		int pos = 0;
		
		for (Rankings.Record rec : Rankings.INSTANCE.records) {
			Record row = new Record( pos, pos == Rankings.INSTANCE.lastRecord, rec );
			float offset = 0;
			if (rowHeight <= 14){
				offset = (pos % 2 == 1) ? 5 : -5;
			}
			row.setRect( insets.left + left+offset, insets.top + top + pos * rowHeight, w - left * 2, rowHeight );
			add(row);
			
			pos++;
		}
	}

	//[代号零] 横屏装不下时的滚动列表：固定行高 20，标题与底部计数保持固定。
	private void layoutRecordsScrolling( RectF insets, int w, int h ) {

		float rowHeight = ROW_HEIGHT_LANDSCAPE_SCROLL;
		float left = (w - Math.min( MAX_ROW_WIDTH, w )) / 2 + GAP;
		float rowWidth = w - left * 2;
		int count = Rankings.INSTANCE.records.size();

		//只在「光圈所在行贴着内容边缘」时才留出竖直余量，平时不留空档
		float padTop    = (Rankings.INSTANCE.lastRecord == 0)       ? ROW_PAD_Y : 0;
		float padBottom = (Rankings.INSTANCE.lastRecord == count-1) ? ROW_PAD_Y : 0;

		Component content = new Component();
		content.setSize( rowWidth + ROW_PAD_X*2, padTop + rowHeight*count + padBottom );

		float listTop = insets.top + 22;
		float listBottom = insets.top + h - 16;
		if (Rankings.INSTANCE.totalNumber >= Rankings.TABLE_SIZE) listBottom -= 10;

		ScrollPane list = new ScrollPane( content );
		add( list );
		list.setRect( insets.left + left - ROW_PAD_X, listTop,
				rowWidth + ROW_PAD_X*2, Math.max( rowHeight, listBottom - listTop ) );
		list.scrollTo( 0, 0 );

		int pos = 0;
		for (Rankings.Record rec : Rankings.INSTANCE.records) {
			Record row = new Record( pos, pos == Rankings.INSTANCE.lastRecord, rec );
			row.useScroll( list.content().camera );
			row.setRect( ROW_PAD_X, padTop + pos*rowHeight, rowWidth, rowHeight );
			content.add( row );
			pos++;
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		//so that opening daily records does not trigger WndDailies opening on future visits
		Dungeon.daily = Dungeon.dailyReplay = false;
	}

	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade(TitleScene.class);
	}
	
	public static class Record extends Button {
		
		private static final float GAP	= 4;
		
		private static final int[] TEXT_WIN	= {0xFFFF88, 0xB2B25F};
		private static final int[] TEXT_LOSE= {0xDDDDDD, 0x888888};
		private static final int FLARE_WIN	= 0x888866;
		private static final int FLARE_LOSE	= 0x666666;
		
		private Rankings.Record rec;

		//[代号零] 处于滚动列表时的滚动相机，用于区分点击与拖动
		private Camera scrollCamera;
		private float pressScrollY;
		
		protected Image shield;
		private Flare flare;
		private BitmapText position;
		private RenderedTextBlock desc;
		private Image steps;
		private BitmapText depth;
		private Image classIcon;
		private BitmapText level;
		
		public Record( int pos, boolean latest, Rankings.Record rec ) {
			super();
			
			this.rec = rec;
			
			if (latest) {
				flare = new Flare( 6, 24 );
				flare.angularSpeed = 90;
				flare.color( rec.win ? FLARE_WIN : FLARE_LOSE );
				addToBack( flare );
			}

			if (pos != Rankings.TABLE_SIZE-1) {
				position.text(Integer.toString(pos + 1));
			} else
				position.text(" ");
			position.measure();
			
			desc.text( Messages.titleCase(rec.desc()) );

			int odd = pos % 2;
			
			if (rec.win) {
				shield.copy( new ItemSprite(ItemSpriteSheet.AMULET, null) );
				position.hardlight( TEXT_WIN[odd] );
				desc.hardlight( TEXT_WIN[odd] );
				depth.hardlight( TEXT_WIN[odd] );
				level.hardlight( TEXT_WIN[odd] );
			} else {
				position.hardlight( TEXT_LOSE[odd] );
				desc.hardlight( TEXT_LOSE[odd] );
				depth.hardlight( TEXT_LOSE[odd] );
				level.hardlight( TEXT_LOSE[odd] );

				if (rec.depth != 0){
					depth.text( Integer.toString(rec.depth) );
					depth.measure();
					steps.copy(Icons.STAIRS.get());

					add(steps);
					add(depth);
				}

				if (rec.ascending){
					shield.copy( new ItemSprite(ItemSpriteSheet.AMULET, null) );
					shield.hardlight(0.4f, 0.4f, 0.7f);
				}

			}

			if (rec.daily){
				shield.copy( Icons.get(Icons.CALENDAR) );
				shield.hardlight(0.5f, 1f, 2f);
			} else if (!rec.customSeed.isEmpty()){
				shield.copy( Icons.get(Icons.SEED) );
				shield.hardlight(1f, 1.5f, 0.67f);
			}

			if (rec.herolevel != 0){
				level.text( Integer.toString(rec.herolevel) );
				level.measure();
				add(level);
			}
			
			classIcon.copy( Icons.get( rec.heroClass ) );
			if (rec.heroClass == HeroClass.ROGUE){
				//cloak of shadows needs to be brightened a bit
				classIcon.brightness(2f);
			}
		}
		
		@Override
		protected void createChildren() {
			
			super.createChildren();
			
			shield = new Image(new ItemSprite( ItemSpriteSheet.TOMB, null ));
			add( shield );
			
			position = new BitmapText( PixelScene.pixelFont);
			add( position );
			
			desc = renderTextBlock( 7 );
			add( desc );

			depth = new BitmapText( PixelScene.pixelFont);

			steps = new Image();
			
			classIcon = new Image();
			add( classIcon );

			level = new BitmapText( PixelScene.pixelFont);
		}
		
		@Override
		protected void layout() {
			
			super.layout();
			
			shield.x = x + (16 - shield.width) / 2f;
			shield.y = y + (height - shield.height) / 2f;
			align(shield);
			
			position.x = shield.x + (shield.width - position.width()) / 2f;
			position.y = shield.y + (shield.height - position.height()) / 2f + 1;
			align(position);
			
			if (flare != null) {
				flare.point( shield.center() );
			}

			classIcon.x = x + width - 16 + (16 - classIcon.width())/2f;
			classIcon.y = shield.y + (16 - classIcon.height())/2f;
			align(classIcon);

			level.x = classIcon.x + (classIcon.width - level.width()) / 2f;
			level.y = classIcon.y + (classIcon.height - level.height()) / 2f + 1;
			align(level);

			steps.x = x + width - 32 + (16 - steps.width())/2f;
			steps.y = shield.y + (16 - steps.height())/2f;
			align(steps);

			depth.x = steps.x + (steps.width - depth.width()) / 2f;
			depth.y = steps.y + (steps.height - depth.height()) / 2f + 1;
			align(depth);

			desc.maxWidth((int)(steps.x - (x + 16 + GAP)));
			desc.setPos(x + 16 + GAP, shield.y + (shield.height - desc.height()) / 2f + 1);
			align(desc);
		}

		//TODO these elements should have a background or something so they are more clearly buttons
		// (a bit like games in progress)

		//[代号零] 放进滚动列表时行内 hotArea 默认会独占指针流（BLOCK_WHEN_ACTIVE），
		//ScrollPane 就收不到拖动、列表滚不动。这里放开阻挡，并在松开时判断
		//「滚动位置有没有变过」，拖过就不当点击，避免滑动结束时误开详情。
		public void useScroll( Camera scrollCamera ) {
			this.scrollCamera = scrollCamera;
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;
		}

		@Override
		protected void onPointerDown() {
			if (scrollCamera != null) pressScrollY = scrollCamera.scroll.y;
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onClick() {
			if (scrollCamera != null && Math.abs( scrollCamera.scroll.y - pressScrollY ) > 2f) return;
			parent.add( new WndRanking( rec ) );
		}
	}
}

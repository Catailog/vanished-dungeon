/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Vanished Dungeon
 * Copyright (C) 2026 Catailog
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

package dev.catailog.vanisheddungeon.scenes;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.ui.Button;
import dev.catailog.vanisheddungeon.ui.ExitButton;
import dev.catailog.vanisheddungeon.ui.GreyTexture;
import dev.catailog.vanisheddungeon.ui.HeroLevelIcon;
import dev.catailog.vanisheddungeon.ui.IconBox;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RankingsTabs;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndLegacy;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndRanking;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;

import java.util.List;

public class RankingsScene extends PixelScene {
	
	private static final float ROW_HEIGHT_MAX	= 20;
	private static final float ROW_HEIGHT_MIN	= 12;

	private static final float MAX_ROW_WIDTH    = 160;

	private static final float GAP	= 4;

	private static final float TABS_WIDTH = 120;

	@Override
	public void create() {
		
		super.create();

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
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

		IconTitle title = new IconTitle( Icons.RANKINGS.get(), Messages.get(TitleScene.class, "rankings"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);
		
		int last = Rankings.INSTANCE.lastRecord;
		Rankings.Record latest = last >= 0 && last < Rankings.INSTANCE.records.size() ? Rankings.INSTANCE.records.get(last) : null;
		if (RankingsTabs.shownCategory == null) {
			RankingsTabs.shownCategory = latest != null ? Rankings.Category.of( latest ) : Rankings.Category.NORMAL;
		}

		RankingsTabs tabs = new RankingsTabs();
		tabs.setRect( insets.left + (w - TABS_WIDTH) / 2f, insets.top + 20, TABS_WIDTH, RankingsTabs.HEIGHT );
		align(tabs);
		add(tabs);

		List<Rankings.Record> shown = RankingsTabs.shownRecords();

		float stripSpace = 0;
		if (RankingsTabs.shownClass != null) {
			RankingsTabs.HeroStrip strip = new RankingsTabs.HeroStrip();
			//가로 화면은 높이가 모자라 영웅 버튼을 목록 왼쪽에 세로로 세운다
			if (PixelScene.landscape()) {
				float listLeft = (w - Math.min( MAX_ROW_WIDTH, w )) / 2 + GAP;
				float stripTop = 20 + RankingsTabs.HEIGHT + GAP;
				strip.setRect( insets.left + listLeft - RankingsTabs.HeroStrip.WIDTH - 2*GAP, insets.top + stripTop,
						RankingsTabs.HeroStrip.WIDTH, h - stripTop );
			} else {
				strip.setRect( insets.left, insets.top + h - RankingsTabs.HeroStrip.HEIGHT - GAP, w, RankingsTabs.HeroStrip.HEIGHT );
				stripSpace = RankingsTabs.HeroStrip.HEIGHT + GAP;
			}
			add( strip );
		}
		if (shown.size() > 0) {

			RenderedTextBlock footer = null;
			if (RankingsTabs.shownCategory != Rankings.Category.NORMAL) {
				footer = PixelScene.renderTextBlock( Messages.get(this, "unpaid"), 6 );
				footer.maxWidth( (int)Math.min( MAX_ROW_WIDTH, w ) );
				footer.hardlight( 0x999999 );
			} else if (RankingsTabs.shownClass == null && Rankings.INSTANCE.totalNumber >= Rankings.TABLE_SIZE) {
				footer = PixelScene.renderTextBlock( 8 );
				footer.hardlight( 0xCCCCCC );
				footer.setHightlighting(true, Window.SHPX_COLOR);
				footer.text( Messages.get(this, "total") + " _" + Rankings.INSTANCE.wonNumber + "_/" + Rankings.INSTANCE.totalNumber );
			}
			float totalSpace = footer != null ? footer.height() + 2*GAP : 0;

			//attempts to give each record as much space as possible, ideally as much space as portrait mode
			float rowHeight = GameMath.gate(ROW_HEIGHT_MIN, (h - 26 - RankingsTabs.HEIGHT - stripSpace - totalSpace)/shown.size(), ROW_HEIGHT_MAX);

			float left = (w - Math.min( MAX_ROW_WIDTH, w )) / 2 + GAP;
			float top = Math.max( 20 + RankingsTabs.HEIGHT, (h - stripSpace - totalSpace - rowHeight  * shown.size()) / 2 );
			
			int pos = 0;
			
			for (Rankings.Record rec : shown) {
				Record row = new Record( pos, rec == latest, rec );
				float offset = 0;
				if (rowHeight <= 14){
					offset = (pos % 2 == 1) ? 5 : -5;
				}
				row.setRect( insets.left + left+offset, insets.top + top + pos * rowHeight, w - left * 2, rowHeight );
				add(row);
				
				pos++;
			}
			
			if (footer != null) {
				add( footer );
				footer.setPos(
						insets.left + (w - footer.width()) / 2,
						insets.top + h - stripSpace - footer.height() - 2*GAP
				);
				align(footer);
			}
			
		} else {

			RenderedTextBlock noRec = PixelScene.renderTextBlock(Messages.get(this, "no_games"), 8);
			noRec.hardlight( 0xCCCCCC );
			if (noRec.width() > w) {
				noRec.maxWidth( (int)w );
				noRec.align( RenderedTextBlock.CENTER_ALIGN );
			}
			noRec.setPos(
					insets.left + (w - noRec.width()) / 2,
					insets.top + (h - stripSpace - noRec.height()) / 2
			);
			align(noRec);
			add(noRec);
			
		}

		ExitButton btnExit = new ExitButton() {
			@Override
			protected void onClick() {
				onBackPressed();
			}
		};
		btnExit.setPos( Camera.main.width - btnExit.width() - insets.right, insets.top );
		add( btnExit );

		tellEarnings( this );

		fadeIn();
	}

	private static void tellEarnings( PixelScene scene ) {
		int earned = Legacy.unseenEarnings();
		int firstEscape = Legacy.unseenFirstEscape();
		if (earned <= 0) return;

		String message = Messages.get(RankingsScene.class, "obols_earned", earned, Legacy.obols());
		if (firstEscape > 0) message += "\n\n" + Messages.get(RankingsScene.class, "obols_first_escape", firstEscape);
		scene.addToFront(new WndOptions( Icons.OBOL.get(),
				Messages.get(RankingsScene.class, "obols_title"),
				message,
				Messages.get(RankingsScene.class, "obols_legacy"),
				Messages.get(RankingsScene.class, "obols_close")){
			//화면을 돌리면 hide() 없이 치워지므로, 새 화면이 다시 띄운다
			@Override
			public void hide() {
				Legacy.earningsSeen();
				super.hide();
			}

			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					VanishedDungeon.scene().addToFront(new WndLegacy());
				}
			}
		});
	}

	@Override
	public void destroy() {
		super.destroy();
		//기록 창이 그 판의 일일 도전 여부를 불러오므로 나갈 때 지운다
		Dungeon.daily = Dungeon.dailyReplay = false;
	}

	@Override
	protected void onBackPressed() {
		//다음에 순위표를 열면 방금 끝난 판이 있는 분류의 전체 기록부터 보이게
		RankingsTabs.reset();
		VanishedDungeon.switchNoFade(TitleScene.class);
	}
	
	public static class Record extends Button {
		
		private static final float GAP	= 4;

		private static final int[] TEXT_WIN	= {0xFFFF88, 0xB2B25F};
		private static final int[] TEXT_LOSE= {0xDDDDDD, 0x888888};
		private static final int FLARE_WIN	= 0x888866;
		private static final int FLARE_LOSE	= 0x666666;
		
		private Rankings.Record rec;
		
		private Image avatar;
		private Flare flare;
		private BitmapText position;
		private RenderedTextBlock desc;
		private Image outcomeIcon;
		private BitmapText outcome;
		private HeroLevelIcon classLevel;
		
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

			int color = textColor( rec.win, pos );
			position.hardlight( color );
			desc.hardlight( color );
			outcome.hardlight( color );
			
			avatar.copy( HeroSprite.avatar( rec.heroClass, rec.armorTier ) );

			if (rec.win) {
				outcome.text( Integer.toString(rec.score) );
				outcome.measure();
				outcomeIcon.copy(Icons.OBOL.get());

				add(outcomeIcon);
				add(outcome);
			} else {
				RectF frame = avatar.frame();
				avatar.texture( GreyTexture.get( rec.heroClass.spritesheet() ) );
				avatar.frame( frame );

				if (rec.depth != 0){
					outcome.text( Integer.toString(rec.depth) );
					outcome.measure();
					outcomeIcon.copy(Icons.STAIRS.get());

					add(outcomeIcon);
					add(outcome);
				}
			}

			classLevel = new HeroLevelIcon( rec.heroClass, rec.subClass(), rec.mastery(), rec.herolevel, color );
			add( classLevel );
		}

		public static int textColor( boolean win, int pos ) {
			return (win ? TEXT_WIN : TEXT_LOSE)[pos % 2];
		}
		
		@Override
		protected void createChildren() {
			
			super.createChildren();

			avatar = new Image();
			add( avatar );
			
			position = new BitmapText( PixelScene.pixelFont);
			add( position );
			
			desc = renderTextBlock( 7 );
			add( desc );

			outcome = new BitmapText( PixelScene.pixelFont);

			outcomeIcon = new Image();
		}
		
		@Override
		protected void layout() {
			
			super.layout();

			float iconTop = y + (height - IconBox.SIZE) / 2f;

			IconBox.place(avatar, position, x, iconTop);

			if (flare != null) {
				flare.point( avatar.center() );
			}

			classLevel.setPos(IconBox.fromRight(x + width, 0), iconTop);
			IconBox.place(outcomeIcon, outcome, IconBox.fromRight(x + width, 1), iconTop);

			desc.maxWidth((int)(outcomeIcon.x - (x + IconBox.SIZE + GAP)));
			desc.setPos(x + IconBox.SIZE + GAP, iconTop + (IconBox.SIZE - desc.height()) / 2f + 1);
			align(desc);
		}

		@Override
		protected void onClick() {
			parent.add( new WndRanking( rec ) );
		}
	}
}

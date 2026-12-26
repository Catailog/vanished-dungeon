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

import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.ui.IconBox;
import dev.catailog.vanisheddungeon.ui.Button;
import dev.catailog.vanisheddungeon.ui.ExitButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.MarqueeText;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.windows.WndLegacy;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.PaddedScroll;
import dev.catailog.vanisheddungeon.windows.WndGameInProgress;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

import java.util.ArrayList;

public class StartScene extends PixelScene {
	
	private static final int SLOT_WIDTH = 120;
	private static final int SLOT_HEIGHT = 22;
	private static final int LEGACY_HEIGHT = 20;
	//스크롤 막대가 칸을 가리지 않게 옆에 두는 자리
	private static final int SCROLL_ROOM = 4;
	
	@Override
	public void create() {
		super.create();
		
		Badges.loadGlobal();
		Journal.loadGlobal();
		
		uiCamera.visible = false;

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground(w, h);
		add( BG );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;
		
		ExitButton btnExit = new ExitButton();
		btnExit.setPos( insets.left + w - btnExit.width(), insets.top );
		add( btnExit );
		
		IconTitle title = new IconTitle( Icons.ENTER.get(), Messages.get(this, "title"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);
		
		ArrayList<GamesInProgress.Info> games = GamesInProgress.checkAll();
		
		int slotCount = Math.min(GamesInProgress.MAX_SLOTS, games.size()+1);
		SlotLayout slots = new SlotLayout( slotCount, insets.top, h, title.bottom() );
		float slotLeft = insets.left + (w - SLOT_WIDTH) / 2f;

		Component slotList = new Component();
		float yPos = slots.scrolls ? 0 : slots.listTop;
		float xPos = slots.scrolls ? 0 : slotLeft;

		for (GamesInProgress.Info game : games) {
			SaveSlotButton existingGame = new SaveSlotButton();
			existingGame.set(game.slot);
			existingGame.setRect(xPos, yPos, SLOT_WIDTH, SLOT_HEIGHT);
			yPos += SLOT_HEIGHT + slots.gap;
			align(existingGame);
			slotList.add(existingGame);
			
		}
		
		if (games.size() < GamesInProgress.MAX_SLOTS){
			SaveSlotButton newGame = new SaveSlotButton();
			newGame.set(GamesInProgress.firstEmpty());
			newGame.setRect(xPos, yPos, SLOT_WIDTH, SLOT_HEIGHT);
			yPos += SLOT_HEIGHT + slots.gap;
			align(newGame);
			slotList.add(newGame);
		}

		if (slots.scrolls) {
			slotList.setSize( SLOT_WIDTH, slots.contentHeight );
			PaddedScroll scroll = new PaddedScroll( slotList );
			add( scroll );
			scroll.setRect( slotLeft, slots.listTop, SLOT_WIDTH + SCROLL_ROOM, slots.listHeight );
			scroll.scrollTo( 0, 0 );
		} else {
			add( slotList );
		}
		
		StyledButton btnLegacy = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(HeroSelectScene.class, "legacy")){
			@Override
			protected void onClick() {
				super.onClick();
				VanishedDungeon.scene().addToFront(new WndLegacy());
			}
		};
		btnLegacy.icon(Icons.get(Icons.OBOL));
		btnLegacy.setRect(slotLeft, slots.legacyTop, SLOT_WIDTH, LEGACY_HEIGHT);
		align(btnLegacy);
		add(btnLegacy);
		yPos = slots.legacyTop + LEGACY_HEIGHT + slots.gap;

		GamesInProgress.curSlot = 0;

		String sortText = "";
		switch (VDSettings.gamesInProgressSort()){
			case "level":
				sortText = Messages.get(this, "sort_level");
				break;
			case "last_played":
				sortText = Messages.get(this, "sort_recent");
				break;
		}

		StyledButton btnSort = new StyledButton(Chrome.Type.GREY_BUTTON_TR, sortText, 6){
			@Override
			protected void onClick() {
				super.onClick();

				if (VDSettings.gamesInProgressSort().equals("level")){
					VDSettings.gamesInProgressSort("last_played");
				} else {
					VDSettings.gamesInProgressSort("level");
				}

				VanishedDungeon.seamlessResetScene();
			}
		};
		btnSort.textColor(0xCCCCCC);

		if (yPos + 10 > Camera.main.height) {
			btnSort.setRect(slotLeft - btnSort.reqWidth() - 6, Camera.main.height - 14, btnSort.reqWidth() + 4, 12);
		} else {
			btnSort.setRect(slotLeft, yPos, btnSort.reqWidth() + 4, 12);
		}
		if (games.size() >= 2) add(btnSort);


		fadeIn();
		
	}

	@Override
	protected void onBackPressed() {
		VanishedDungeon.switchNoFade( TitleScene.class );
	}
	
	public static String timeAgo( long time ){
		long diff = Game.realTime - time;
		if (diff > 99L * 30 * 24 * 60 * 60_000){
			return " "; //show no text for >99 months ago
		} else if (diff < 60_000){
			return Messages.get(StartScene.class, "one_minute_ago");
		} else if (diff < 2 * 60 * 60_000){
			return Messages.get(StartScene.class, "minutes_ago", diff / 60_000);
		} else if (diff < 2 * 24 * 60 * 60_000){
			return Messages.get(StartScene.class, "hours_ago", diff / (60 * 60_000));
		} else if (diff < 2L * 30 * 24 * 60 * 60_000){
			return Messages.get(StartScene.class, "days_ago", diff / (24 * 60 * 60_000));
		} else {
			return Messages.get(StartScene.class, "months_ago", diff / (30L * 24 * 60 * 60_000));
		}
	}

	//제목 아래에 저장 칸을 세로로 늘어놓고 그 밑에 유산 단추를 둔다. 다 들어가지 않으면 유산 단추를
	//화면 아래에 붙이고 저장 칸은 그 사이에서 스크롤한다
	static class SlotLayout {

		final int gap;
		final float listTop, listHeight, contentHeight, legacyTop;
		final boolean scrolls;

		SlotLayout( int slotCount, float top, float height, float titleBottom ) {
			int slotGap = 10 - slotCount;
			int slotsHeight = slotCount*SLOT_HEIGHT + (slotCount-1)* slotGap;
			slotsHeight += 14 + LEGACY_HEIGHT + slotGap;

			while (slotGap >= 2 && slotsHeight > (height-titleBottom-2)){
				slotGap--;
				slotsHeight -= slotCount-1;
			}
			gap = slotGap;
			contentHeight = slotCount*SLOT_HEIGHT + (slotCount-1)*gap;

			float first = Math.max( top + (height - slotsHeight + titleBottom + 2)/2f - 4, titleBottom + 2 );
			float bottom = top + height;
			scrolls = first + contentHeight + gap + LEGACY_HEIGHT > bottom;
			if (scrolls) {
				listTop = titleBottom + 2;
				legacyTop = bottom - LEGACY_HEIGHT - 2;
				listHeight = legacyTop - 2 - listTop;
			} else {
				listTop = first;
				listHeight = contentHeight;
				legacyTop = first + contentHeight + gap;
			}
		}
	}

	private static class SaveSlotButton extends Button {

		private static final int EDGE = 8;

		private NinePatch bg;
		
		private Image hero;
		private MarqueeText name;
		private RenderedTextBlock lastPlayed;
		
		private Image steps;
		private BitmapText depth;
		private Image classIcon;
		private BitmapText level;
		
		private int slot;
		private boolean newGame;
		
		@Override
		protected void createChildren() {
			super.createChildren();
			
			bg = Chrome.get(Chrome.Type.GREY_BUTTON_TR);
			add( bg );
			
			name = new MarqueeText(9);
			add(name);

			lastPlayed = PixelScene.renderTextBlock(6);
			add(lastPlayed);
		}
		
		public void set( int slot ){
			this.slot = slot;
			GamesInProgress.Info info = GamesInProgress.check(slot);
			newGame = info == null;
			if (newGame){
				name.text( Messages.get(StartScene.class, "new"));
				
				if (hero != null){
					remove(hero);
					hero = null;
					remove(steps);
					steps = null;
					remove(depth);
					depth = null;
					remove(classIcon);
					classIcon = null;
					remove(level);
					level = null;
				}
			} else {
				
				name.text(Messages.titleCase(info.displayName()));
				
				if (hero == null){
					hero = new Image(info.heroClass.spritesheet());
					hero.frame(HeroSprite.frame(hero.texture, info.armorTier, 0));
					add(hero);
					
					steps = new Image(Icons.get(Icons.STAIRS));
					add(steps);
					depth = new BitmapText(PixelScene.pixelFont);
					add(depth);
					
					classIcon = new Image(Icons.get(info.heroClass, info.subClass, info.mastery));
					add(classIcon);
					level = new BitmapText(PixelScene.pixelFont);
					add(level);
				} else {
					hero.copy(new Image(info.heroClass.spritesheet()));
					hero.frame(HeroSprite.frame(hero.texture, info.armorTier, 0));

					classIcon.copy(Icons.get(info.heroClass, info.subClass, info.mastery));
				}

				lastPlayed.text(timeAgo(info.lastPlayed));
				
				depth.text(Integer.toString(info.depth));
				depth.measure();
				
				level.text(Integer.toString(info.level));
				level.measure();
				
				if (info.challenges > 0){
					name.hardlight(Window.TITLE_COLOR);
					lastPlayed.hardlight(Window.TITLE_COLOR);
					depth.hardlight(Window.TITLE_COLOR);
					level.hardlight(Window.TITLE_COLOR);
				} else {
					name.resetColor();
					lastPlayed.resetColor();
					depth.resetColor();
					level.resetColor();
				}

				if (info.daily){
					if (info.dailyReplay){
						steps.hardlight(1f, 0.5f, 2f);
					} else {
						steps.hardlight(0.5f, 1f, 2f);
					}
				} else if (!info.customSeed.isEmpty()){
					steps.hardlight(1f, 1.5f, 0.67f);
				}
				
			}
			
			layout();
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			bg.x = x;
			bg.y = y;
			bg.size( width, height );
			
			if (hero != null){
				hero.x = x + EDGE;
				hero.y = y + (height - hero.height())/2f;
				align(hero);

				float iconTop = y + (height - IconBox.SIZE) / 2f;
				float iconsRight = x + width - EDGE;

				IconBox.place( classIcon, level, IconBox.fromRight( iconsRight, 0 ), iconTop );
				IconBox.place( steps, depth, IconBox.fromRight( iconsRight, 1 ), iconTop );

				name.fit( steps.x - (hero.x + hero.width() + 6) );

				name.setPos(
						hero.x + hero.width() + 6,
						y + (height - name.height() - lastPlayed.height() - 2)/2f
				);
				align(name);

				lastPlayed.setPos(
						hero.x + hero.width() + 6,
						name.bottom()+2
				);
				
			} else {
				name.fit( width );
				name.setPos(
						x + (width - name.width())/2f,
						y + (height - name.height())/2f
				);
				align(name);
			}
			
			
		}
		
		@Override
		protected void onClick() {
			if (newGame) {
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				VanishedDungeon.switchScene(HeroSelectScene.class);
			} else {
				VanishedDungeon.scene().add( new WndGameInProgress(slot));
			}
		}
	}
}

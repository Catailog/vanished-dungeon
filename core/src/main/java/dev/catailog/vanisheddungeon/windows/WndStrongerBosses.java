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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollingGridPane;
import dev.catailog.vanisheddungeon.ui.TapArea;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndStrongerBosses extends WndScaffold {

	private static final int ITEM_SIZE = ScrollingGridPane.ITEM_SIZE;
	private static final int COLUMNS   = 8;

	private final RenderedTextBlock intro;

	//ScrollingGridPane을 본문에 넣으면 스크롤 창 안에 스크롤 창이 생겨 만드는 도중 튕기므로,
	//칸만 꺼내 놓고 칸마다 누를 영역을 따로 둠. 제목 줄의 자리는 null
	private final ArrayList<Component> cells = new ArrayList<>();
	private final ArrayList<TapArea> hotspots = new ArrayList<>();

	public WndStrongerBosses() {
		super();

		Journal.loadGlobal();

		intro = PixelScene.renderTextBlock( Messages.get( Challenges.class, "stronger_bosses_desc" ), 6 );
		addToBody( intro );

		addGroup( Messages.get( this, "regional" ), false );
		addGroup( Bestiary.HIDDEN_BOSSES.title(), true );

		layoutWindow();
	}

	private void addGroup( String title, boolean hidden ) {
		ScrollingGridPane.GridHeader header = new ScrollingGridPane.GridHeader(
				"_" + Messages.titleCase( title ) + "_" );
		addToBody( header );
		cells.add( header );
		hotspots.add( null );

		for (Class<?> boss : Challenges.STRONGER_BOSS_LIST) {
			if (Bestiary.HIDDEN_BOSSES.entities().contains( boss ) == hidden) addBoss( boss );
		}
	}

	private void addBoss( Class<?> boss ) {
		boolean seen = Bestiary.isSeen( boss );

		Image icon = WndJournal.catalogMobIcon( WndJournal.catalogMob( boss ) );
		if (!seen) icon.lightness( 0f );

		ScrollingGridPane.GridItem item = new ScrollingGridPane.GridItem( icon );
		if (!seen) item.hardLightBG( 2f, 1f, 2f );
		addToBody( item );
		cells.add( item );

		TapArea hotspot = new TapArea( 0, 0, 0, 0 ) {
			@Override
			protected void onTap( PointerEvent event ) {
				Mob mob = WndJournal.catalogMob( boss );
				Window info;
				if (seen) {
					info = new WndJournalItem( mob.sprite(), Messages.titleCase( mob.name() ), Challenges.strongerBossDesc( boss ) );
				} else {
					info = new WndJournalItem( new Image( icon ), "???", WndJournal.notSeenMobDesc( mob ) );
				}

				if (VanishedDungeon.scene() instanceof GameScene) {
					GameScene.show( info );
				} else {
					VanishedDungeon.scene().addToFront( info );
				}
			}
		};
		addToBody( hotspot );
		hotspots.add( hotspot );
	}

	@Override
	protected int fixedWidth() {
		return COLUMNS * (ITEM_SIZE + 1) - 1 + 2 * BODY_PAD;
	}

	@Override
	protected float layoutBody( int width ) {
		intro.maxWidth( width );
		intro.setPos( 0, 0 );

		float left = 0;
		float top = intro.bottom() + 2 * GAP;

		for (int i = 0; i < cells.size(); i++) {
			Component cell = cells.get( i );
			TapArea hotspot = hotspots.get( i );

			if (hotspot == null) {
				if (left > 0) {
					left = 0;
					top += ITEM_SIZE + 2;
				}
				cell.setRect( 0, top, width, cell.height() );
				top += cell.height() + 1;

			} else {
				if (left + ITEM_SIZE > width) {
					left = 0;
					top += ITEM_SIZE + 1;
				}
				cell.setRect( left, top, ITEM_SIZE, ITEM_SIZE );
				hotspot.x = left;
				hotspot.y = top;
				hotspot.width = ITEM_SIZE;
				hotspot.height = ITEM_SIZE;
				left += ITEM_SIZE + 1;
			}
		}

		return left > 0 ? top + ITEM_SIZE : top;
	}
}

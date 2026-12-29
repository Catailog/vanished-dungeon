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

import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.debug.ModalParade;
import dev.catailog.vanisheddungeon.debug.PretendInstalled;
import dev.catailog.vanisheddungeon.debug.RankingExamples;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.journal.VisitedDungeons;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.ChangesScene;
import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WndTitleDebug extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;
	private static final int OBOLS_ADDED = 100;

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndTitleDebug() {
		super();

		addAction( "unlock_all", Icons.get( Icons.JOURNAL ), Document::unlockAll );
		addAction( "reset_all", Icons.get( Icons.JOURNAL ), Document::resetAll );

		addAction( "unlock_guide", new ItemSprite( ItemSpriteSheet.MASTERY ), () -> Document.unlock( Document.ADVENTURERS_GUIDE ) );
		addAction( "reset_guide", new ItemSprite( ItemSpriteSheet.MASTERY ), () -> Document.reset( Document.ADVENTURERS_GUIDE ) );

		addAction( "unlock_alchemy", Icons.get( Icons.ALCHEMY ), () -> Document.unlock( Document.ALCHEMY_GUIDE ) );
		addAction( "reset_alchemy", Icons.get( Icons.ALCHEMY ), () -> Document.reset( Document.ALCHEMY_GUIDE ) );

		addAction( "unlock_lore", new ItemSprite( ItemSpriteSheet.SEWER_PAGE ), Document::unlockLore );
		addAction( "reset_lore", new ItemSprite( ItemSpriteSheet.SEWER_PAGE ), Document::resetLore );

		addAction( "fill_catalogs", Icons.get( Icons.CATALOG ), WndTitleDebug::fillCatalogs );

		if (Purchases.ownsTitleDungeons()) {
			addAction( "unlock_title_dungeons", Icons.get( Icons.STAIRS ), VisitedDungeons::unlockAll );
			addAction( "reset_title_dungeons", Icons.get( Icons.STAIRS ), VisitedDungeons::resetAll );
		}

		RedButton heroes = new RedButton( Messages.get( WndTitleDebug.class, "heroes" ) ) {
			@Override
			protected void onClick() {
				hide();
				VanishedDungeon.scene().add( new WndTitleDebugHeroes() );
			}
		};
		heroes.icon( HeroSprite.avatar( HeroClass.WARRIOR, 0 ) );
		buttons.add( heroes );

		RedButton obols = new RedButton( obolLabel() ) {
			@Override
			protected void onClick() {
				Legacy.setObols( Legacy.obols() + OBOLS_ADDED );
				text( obolLabel() );
			}
		};
		obols.icon( Icons.get( Icons.OBOL_SML ) );
		buttons.add( obols );

		RedButton examples = new RedButton( Messages.get( WndTitleDebug.class, RankingExamples.shown().isEmpty() ? "fill_rankings" : "clear_rankings" ) ) {
			@Override
			protected void onClick() {
				hide();
				if (RankingExamples.shown().isEmpty()) {
					RankingExamples.fill();
					RankingExamples.open();
				} else {
					RankingExamples.clear();
					GLog.i( Messages.get( WndTitleDebug.class, "done" ) );
				}
			}
		};
		examples.icon( Icons.get( Icons.RANKINGS ) );
		buttons.add( examples );

		String pretended = PretendInstalled.name();
		RedButton installed = new RedButton( pretended != null ? Messages.get( WndTitleDebug.class, "installed", pretended )
				: Messages.get( WndTitleDebug.class, "installed_actual" ) ) {
			@Override
			protected void onClick() {
				hide();
				PretendInstalled.next();
				ChangesScene.enter();
			}
		};
		installed.icon( Icons.get( Icons.CHANGES ) );
		buttons.add( installed );

		RedButton parade = new RedButton( Messages.get( WndTitleDebug.class, "parade" ) ) {
			@Override
			protected void onClick() {
				hide();
				VanishedDungeon.scene().add( new ModalParade() );
			}
		};
		parade.icon( Icons.get( Icons.DISPLAY ) );
		buttons.add( parade );

		for (RedButton b : buttons) addToBody( b );

		layoutWindow();
	}

	private interface Action { void run(); }

	private static String obolLabel() {
		return Messages.get( WndTitleDebug.class, "obols", OBOLS_ADDED, Legacy.obols() );
	}

	private static void fillCatalogs() {
		for (Catalog cat : Catalog.values()) {
			for (Class<?> item : cat.items()) Catalog.setSeen( item );
		}
		for (Bestiary cat : Bestiary.values()) {
			for (Class<?> entity : cat.entities()) Bestiary.setSeen( entity );
		}
	}

	private void addAction( String key, Image icon, Action action ) {
		RedButton btn = new RedButton( Messages.get( WndTitleDebug.class, key ) ) {
			@Override
			protected void onClick() {
				action.run();
				Journal.saveGlobal( true );
				GLog.i( Messages.get( WndTitleDebug.class, "done" ) );
				hide();
			}
		};
		btn.icon( icon );
		buttons.add( btn );
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		float y = 0;
		for (int i = 0; i < buttons.size(); i++) {
			if (i > 0) y += GAP;
			buttons.get( i ).setRect( 0, y, width, BTN_HEIGHT );
			y += BTN_HEIGHT;
		}
		return y;
	}
}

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
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.ObolAmount;
import dev.catailog.vanisheddungeon.ui.ObolButton;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;

import java.util.ArrayList;

public class WndLegacyHint extends WndScaffold {

	private static final int BTN_HEIGHT    = 20;
	private static final int PARAGRAPH_GAP = 6;

	private final ObolAmount balance;
	private final RenderedTextBlock text;

	public WndLegacyHint( final Runnable onBought ) {
		super();

		header( new IconTitle( WndLegacy.hintIcon(), Messages.titleCase( Messages.get( WndLegacy.class, "hint_title" ) ) ) );

		balance = new ObolAmount( Legacy.obols(), 6 );
		addToBody( balance );

		String desc = Messages.get( this, "desc", Legacy.HINT_PRICE );
		if (Legacy.hintsLeft().isEmpty()) desc += "\n\n" + Messages.get( this, "all_found" );
		text = PixelScene.renderTextBlock( desc, 6 );
		addToBody( text );

		RedButton buy = new ObolButton( Legacy.HINT_PRICE ) {
			@Override
			protected void onClick() {
				choose( onBought );
			}
		};
		buy.enable( Legacy.canBuyHint() );
		footer( buy, BTN_HEIGHT );

		layoutWindow();
	}

	private void choose( final Runnable onBought ) {
		final ArrayList<Document> left = Legacy.hintsLeft();
		String[] options = new String[left.size()];
		for (int i = 0; i < options.length; i++) {
			Document doc = left.get( i );
			int found = 0;
			for (String page : doc.pageNames()) {
				if (doc.isPageFound( page )) found++;
			}
			options[i] = Messages.get( this, "doc", Messages.titleCase( doc.title() ), found, doc.pageNames().size() );
		}
		VanishedDungeon.scene().addToFront( new WndOptions( WndLegacy.hintIcon(),
				Messages.titleCase( Messages.get( WndLegacy.class, "hint_title" ) ),
				Messages.get( this, "choose" ), options ) {
			@Override
			protected void onSelect( int index ) {
				Document doc = left.get( index );
				String page = Legacy.buyHint( doc );
				if (page == null) return;
				WndLegacyHint.this.hide();
				onBought.run();
				doc.readPage( page );
				Journal.saveGlobal();
				VanishedDungeon.scene().addToFront( new WndStory( doc.pageSprite( page ), doc.pageTitle( page ), doc.pageBody( page ) ) );
			}
		} );
	}

	@Override
	protected float layoutBody( int width ) {
		balance.setPos( 0, 0 );
		text.maxWidth( width );
		text.setPos( 0, balance.bottom() + PARAGRAPH_GAP );
		return text.bottom();
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}
}

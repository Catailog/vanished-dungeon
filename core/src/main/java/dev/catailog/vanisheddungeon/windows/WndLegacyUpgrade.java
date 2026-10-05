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
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.ObolAmount;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;

public class WndLegacyUpgrade extends WndScaffold {

	private static final int BTN_HEIGHT    = 20;
	private static final int PARAGRAPH_GAP = 6;

	private final ObolAmount balance;
	private final RenderedTextBlock text;

	public WndLegacyUpgrade( final Legacy.Upgrade upgrade, final Runnable onBought ) {
		super();

		int level = Legacy.level( upgrade );
		int max = upgrade.maxLevel();

		header( new IconTitle( WndLegacy.icon( upgrade ), Messages.titleCase( Messages.get( this, "name", upgrade.title(), level, max ) ) ) );

		balance = new ObolAmount( Legacy.obols(), 6 );
		addToBody( balance );

		StringBuilder desc = new StringBuilder();
		if (level > 0) desc.append( Messages.get( this, "now", upgrade.desc( level ) ) ).append( "\n\n" );
		if (level < max) {
			desc.append( Messages.get( this, "next", upgrade.desc( level + 1 ) ) );
		} else {
			desc.append( Messages.get( this, "maxed" ) );
		}
		text = PixelScene.renderTextBlock( desc.toString(), 6 );
		addToBody( text );

		if (level < max) {
			RedButton buy = new RedButton( Messages.get( this, "buy", Legacy.nextPrice( upgrade ) ) ) {
				@Override
				protected void onClick() {
					if (Legacy.buy( upgrade )) {
						hide();
						onBought.run();
					}
				}
			};
			buy.enable( Legacy.canBuy( upgrade ) );
			footer( buy, BTN_HEIGHT );
		}

		layoutWindow();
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

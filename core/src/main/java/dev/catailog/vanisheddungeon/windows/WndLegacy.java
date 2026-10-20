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

import com.watabou.noosa.Image;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.LegacyButton;
import dev.catailog.vanisheddungeon.ui.ObolAmount;
import dev.catailog.vanisheddungeon.ui.Window;

import java.util.ArrayList;

public class WndLegacy extends WndScaffold {

	private static final int CELL_WIDTH  = LegacyButton.WIDTH;
	private static final int CELL_GAP    = 4;
	private static final int ROW_GAP     = 6;

	private final ObolAmount balance;
	private final ArrayList<LegacyButton> cells = new ArrayList<>();

	public WndLegacy() {
		super();

		header( new IconTitle( Icons.get( Icons.OBOL ), Messages.titleCase( Messages.get( this, "title" ) ) ) );

		balance = new ObolAmount( Legacy.obols(), 8 );
		balance.hardlight( Window.TITLE_COLOR );
		addToBody( balance );

		for (final Legacy.Upgrade upgrade : Legacy.Upgrade.values()) {
			LegacyButton cell = new LegacyButton( icon( upgrade ), upgrade.title(),
					Legacy.level( upgrade ), upgrade.maxLevel(), Legacy.nextPrice( upgrade ), Legacy.obols(),
					() -> ShatteredPixelDungeon.scene().addToFront( new WndLegacyUpgrade( upgrade, this::reopen ) ) );
			cells.add( cell );
			addToBody( cell );
		}

		layoutWindow();
	}

	public static Image icon( Legacy.Upgrade upgrade ) {
		switch (upgrade) {
			case HEALTH:         return Icons.get( Icons.HEART_SML );
			case START_POTION:   return new ItemSprite( new PotionOfHealing() );
			case START_SCROLL:   return new ItemSprite( new ScrollOfIdentify() );
			case START_GOLD:     return new ItemSprite( ItemSpriteSheet.GOLD );
			case BOSS_BONUS:     return Icons.get( Icons.SKULL );
			case START_STRENGTH: return new ItemSprite( new PotionOfStrength() );
			case REVIVE:         return new ItemSprite( ItemSpriteSheet.ANKH );
			case TRINKET_REROLL: return new ItemSprite( ItemSpriteSheet.TRINKET_CATA );
			default:             return Icons.get( Icons.OBOL );
		}
	}

	private void reopen() {
		hide();
		ShatteredPixelDungeon.scene().add( new WndLegacy() );
	}

	@Override
	protected float layoutBody( int width ) {
		balance.setPos( 0, 0 );
		float y = balance.bottom() + ROW_GAP;

		int columns = Math.max( 1, (width + CELL_GAP) / (CELL_WIDTH + CELL_GAP) );
		float left = (width - (columns * CELL_WIDTH + (columns - 1) * CELL_GAP)) / 2f;

		float rowHeight = 0;
		for (int i = 0; i < cells.size(); i++) {
			LegacyButton cell = cells.get( i );
			int column = i % columns;
			if (column == 0 && i > 0) {
				y += rowHeight + ROW_GAP;
				rowHeight = 0;
			}
			cell.setRect( left + column * (CELL_WIDTH + CELL_GAP), y, CELL_WIDTH, 0 );
			rowHeight = Math.max( rowHeight, cell.height() );
		}
		return y + rowHeight;
	}
}

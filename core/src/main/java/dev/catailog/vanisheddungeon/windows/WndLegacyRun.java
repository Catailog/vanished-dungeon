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
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.LegacyButton;
import dev.catailog.vanisheddungeon.ui.LegacyGroups;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;

public class WndLegacyRun extends WndScaffold {

	private final LegacyGroups groups;
	private final RenderedTextBlock empty;

	public WndLegacyRun() {
		super();

		header( new IconTitle( Icons.get( Icons.OBOL ), Messages.titleCase( Messages.get( this, "title" ) ) ) );

		groups = new LegacyGroups( upgrade -> {
			int level = Legacy.active( upgrade );
			if (level == 0) return null;
			return new LegacyButton( WndLegacy.icon( upgrade ), upgrade.title(), level, upgrade.maxLevel(),
					() -> show( new WndTitledMessage( WndLegacy.icon( upgrade ),
							Messages.titleCase( Messages.get( WndLegacyUpgrade.class, "name", upgrade.title(), level, upgrade.maxLevel() ) ),
							upgrade.desc( level ) ) ) );
		} );

		if (groups.isEmpty()) {
			empty = PixelScene.renderTextBlock( Messages.get( this, Legacy.runEnabled() ? "none" : "turned_off" ), 6 );
			addToBody( empty );
		} else {
			empty = null;
			addToBody( groups );
		}

		layoutWindow();
	}

	public static void show( Window window ) {
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.show( window );
		} else {
			ShatteredPixelDungeon.scene().addToFront( window );
		}
	}

	@Override
	protected float layoutBody( int width ) {
		if (empty != null) {
			empty.maxWidth( width );
			empty.setPos( 0, 0 );
			return empty.bottom();
		}
		groups.setRect( 0, 0, width, 0 );
		return groups.bottom();
	}
}

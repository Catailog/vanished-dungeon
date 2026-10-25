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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.HeroSelectScene;
import dev.catailog.vanisheddungeon.windows.WndLegacy;

public class LegacyIconButton extends IconButton {

	public static final int WIDTH = 18;
	public static final int HEIGHT = 20;

	public LegacyIconButton() {
		super( Icons.get( Icons.OBOL ) );
	}

	@Override
	protected void onClick() {
		super.onClick();
		ShatteredPixelDungeon.scene().addToFront( new WndLegacy() );
	}

	@Override
	protected String hoverText() {
		return Messages.get( HeroSelectScene.class, "legacy" );
	}
}

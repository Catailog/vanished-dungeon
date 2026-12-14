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

import dev.catailog.vanisheddungeon.extras.ExtrasSettings;
import dev.catailog.vanisheddungeon.extras.Borders;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.watabou.noosa.NinePatch;

import java.util.ArrayList;

//창 테두리를 고르는 창. 칸마다 그 테두리로 그린 작은 창을 보여 준다
public class WndWindowBorder extends WndThumbPicker {

	public WndWindowBorder( Runnable onChange ) {
		super( onChange );

		ArrayList<BorderEntry> entries = new ArrayList<>();
		for (int border = 0; border <= Borders.BORDERS; border++) entries.add( new BorderEntry( border ) );

		layoutGrid( Messages.get( this, "title" ), entries, null );
	}

	public static String name( int border ) {
		return Messages.get( WndWindowBorder.class, "border_" + border );
	}

	private class BorderEntry extends Entry {

		private final int border;

		BorderEntry( int border ) {
			super( true, border == Borders.border() );
			this.border = border;

			NinePatch frame = Borders.window( border );
			frame.size( THUMB_W, THUMB_H );
			part( frame, 0, 0 );

			label( name( border ) );
		}

		@Override
		protected void select() {
			ExtrasSettings.windowBorder( border );
		}
	}
}

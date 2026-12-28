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
import com.watabou.noosa.ui.Component;

public class WndTitledMessage extends WndScaffold {

	private CellNotes notes;

	public WndTitledMessage( Image icon, String title, String message ) {
		this( new IconTitle( icon, title ), message );
	}

	public WndTitledMessage( Component titlebar, String message ) {
		this( titlebar, message, true );
	}

	protected WndTitledMessage( Component titlebar, String message, boolean layOut ) {
		super();
		header( titlebar );
		if (message != null && !message.isEmpty()) textBody( message );
		if (layOut) layoutWindow();
	}

	protected WndTitledMessage( Component titlebar, String message, CellNotes notes, boolean layOut ) {
		this( titlebar, message, false );
		if (notes != null && !notes.isEmpty()) {
			this.notes = notes;
			addToBody( notes );
		}
		if (layOut) layoutWindow();
	}

	@Override
	protected float layoutBody( int width ) {
		float y = super.layoutBody( width );
		if (notes == null) return y;
		notes.setRect( 0, y > 0 ? y + 3 * GAP : 0, width, 0 );
		return notes.bottom();
	}

	@Override
	protected final float targetBodyHeight() {
		return targetHeight();
	}

	protected float targetHeight() {
		return super.targetBodyHeight();
	}
}

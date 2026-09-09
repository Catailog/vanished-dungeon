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

import dev.catailog.vanisheddungeon.ui.RedButton;
import com.watabou.noosa.Image;

import java.util.ArrayList;

//similar to WndOptions, but tries to place multiple buttons per row
public class WndOptionsCondensed extends WndOptions {

	public WndOptionsCondensed( Image icon, String title, String message, String... options ) {
		super( icon, title, message, options );
	}

	public WndOptionsCondensed( String title, String message, String... options ) {
		super( title, message, options );
	}

	@Override
	protected float layoutOptions( int width, float pos ) {

		ArrayList<RedButton> remaining = new ArrayList<>();
		for (RedButton b : optButtons) {
			b.setSize( b.reqWidth(), BUTTON_HEIGHT );
			remaining.add( b );
		}

		ArrayList<RedButton> curRow = new ArrayList<>();
		float widthLeftThisRow = width;

		while (!remaining.isEmpty()) {
			RedButton btn = remaining.get( 0 );

			widthLeftThisRow -= btn.width();
			if (curRow.isEmpty()) {
				curRow.add( btn );
				remaining.remove( btn );
			} else {
				widthLeftThisRow -= MARGIN;
				if (widthLeftThisRow >= 0) {
					curRow.add( btn );
					remaining.remove( btn );
				}
			}

			if (remaining.isEmpty() || widthLeftThisRow <= 0 || curRow.size() >= 5) {

				widthLeftThisRow = width - (curRow.size() - 1);
				for (RedButton b : curRow) {
					widthLeftThisRow -= b.width();
				}

				while (widthLeftThisRow > 0) {

					ArrayList<RedButton> shortest = new ArrayList<>();
					RedButton secondShortest = null;

					for (RedButton b : curRow) {
						if (shortest.isEmpty()) {
							shortest.add( b );
						} else {
							if (b.width() < shortest.get( 0 ).width()) {
								secondShortest = shortest.get( 0 );
								shortest.clear();
								shortest.add( b );
							} else if (b.width() == shortest.get( 0 ).width()) {
								shortest.add( b );
							} else if (secondShortest == null || secondShortest.width() > b.width()) {
								secondShortest = b;
							}
						}
					}

					float widthToGrow;

					if (secondShortest == null) {
						widthToGrow = widthLeftThisRow / shortest.size();
						widthLeftThisRow = 0;
					} else {
						widthToGrow = secondShortest.width() - shortest.get( 0 ).width();
						if ((widthToGrow * shortest.size()) >= widthLeftThisRow) {
							widthToGrow = widthLeftThisRow / shortest.size();
							widthLeftThisRow = 0;
						} else {
							widthLeftThisRow -= widthToGrow * shortest.size();
						}
					}

					for (RedButton toGrow : shortest) {
						toGrow.setRect( 0, 0, toGrow.width() + widthToGrow, toGrow.height() );
					}
				}

				//finally set positions
				float x = 0;
				for (RedButton b : curRow) {
					b.setRect( x, pos, b.width(), b.height() );
					x += b.width() + 1;
				}

				pos += BUTTON_HEIGHT + MARGIN;
				widthLeftThisRow = width;
				curRow.clear();
			}
		}

		return pos;
	}

	@Override
	protected boolean hasInfo( int index ) {
		return false; //does nothing here, no room
	}
}

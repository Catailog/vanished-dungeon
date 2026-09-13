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

import com.watabou.noosa.ui.Component;

public class CenteredRow extends Component {

	private final Component[] items;
	private final int itemSize;
	private final int gap;

	public CenteredRow( int itemSize, int gap, Component... items ) {
		this.items = items;
		this.itemSize = itemSize;
		this.gap = gap;
		for (Component c : items) {
			add( c );
		}
	}

	@Override
	protected void layout() {
		int perRow = Math.max(1, (int) ((width + gap) / (itemSize + gap)));
		int rows = (int) Math.ceil(items.length / (float) perRow);

		int placed = 0;
		for (int row = 0; row < rows; row++) {
			int rowCount = Math.min(perRow, items.length - placed);
			float totalW = rowCount * itemSize + (rowCount - 1) * gap;
			float itemX = x + (width - totalW) / 2;
			float itemY = y + row * (itemSize + gap);
			for (int c = 0; c < rowCount; c++) {
				items[placed++].setRect( itemX, itemY, itemSize, itemSize );
				itemX += itemSize + gap;
			}
		}
		height = rows * itemSize + (rows - 1) * gap;
	}
}

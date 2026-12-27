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

import dev.catailog.vanisheddungeon.ui.StyledButton;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class ButtonRow extends Component {

	private final Component[] items;
	private final int itemHeight;
	private final int gap;

	public ButtonRow( int itemHeight, int gap, Component... items ) {
		this.items = items;
		this.itemHeight = itemHeight;
		this.gap = gap;
		for (Component c : items) {
			add( c );
		}
	}

	@Override
	protected void layout() {
		float totalGap = gap * (items.length - 1);
		float itemWidth = (width - totalGap) / items.length;
		float x = this.x;
		for (int i = 0; i < items.length; i++) {
			boolean last = i == items.length - 1;
			items[i].setRect( x, this.y, last ? (this.x + width - x) : itemWidth, itemHeight );
			x = items[i].right() + gap;
		}
		height = itemHeight;

		ArrayList<StyledButton> buttons = new ArrayList<>();
		for (Component c : items) {
			if (c instanceof StyledButton) buttons.add( (StyledButton) c );
		}
		StyledButton.fitText( buttons.toArray( new StyledButton[0] ) );
	}
}

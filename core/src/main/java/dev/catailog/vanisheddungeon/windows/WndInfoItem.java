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

import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.ui.ItemSlot;

public class WndInfoItem extends WndTitledMessage {

	//only one WndInfoItem can appear at a time
	private static WndInfoItem INSTANCE;

	public WndInfoItem( Heap heap ) {
		this( heap.type == Heap.Type.HEAP ? heap.peek() : null, heap );
	}

	private WndInfoItem( Item peeked, Heap heap ) {
		this( peeked != null ? titleFor( peeked ) : titleFor( heap ),
				peeked != null ? peeked.info() : heap.info() );
	}

	public WndInfoItem( Item item ) {
		this( item, true );
	}

	protected WndInfoItem( Item item, boolean layOut ) {
		this( titleFor( item ), item.info(), layOut );
	}

	protected WndInfoItem( IconTitle title, String info ) {
		this( title, info, true );
	}

	protected WndInfoItem( IconTitle title, String info, boolean layOut ) {
		super( title, info, false );

		if (INSTANCE != null) {
			INSTANCE.hide();
		}
		INSTANCE = this;

		if (layOut) layoutWindow();
	}

	@Override
	public void hide() {
		super.hide();
		if (INSTANCE == this) {
			INSTANCE = null;
		}
	}

	private static IconTitle titleFor( Item item ) {
		int color = TITLE_COLOR;
		if (item.levelKnown && item.level() > 0) {
			color = ItemSlot.UPGRADED;
		} else if (item.levelKnown && item.level() < 0) {
			color = ItemSlot.DEGRADED;
		}
		IconTitle title = new IconTitle( item );
		title.color( color );
		return title;
	}

	private static IconTitle titleFor( Heap heap ) {
		IconTitle title = new IconTitle( heap );
		title.color( TITLE_COLOR );
		return title;
	}
}

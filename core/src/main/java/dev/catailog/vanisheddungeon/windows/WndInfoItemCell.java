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

//아이템 정보 밑에 구분선을 긋고 그 칸의 지형 정보를 이어 보여 준다
public class WndInfoItemCell extends WndInfoItem {

	private final WndInfoCell.Details terrain;

	public WndInfoItemCell( Heap heap ) {
		super( heap, false );
		terrain = new WndInfoCell.Details( heap.pos, true );
		addToBody( terrain );
		layoutWindow();
	}

	@Override
	protected float layoutBody( int width ) {
		float y = super.layoutBody( width );
		terrain.setRect( 0, y, width, 0 );
		return terrain.bottom();
	}
}

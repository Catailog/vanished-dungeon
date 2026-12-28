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

package dev.catailog.vanisheddungeon.tiles.custom;

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CarpetAtlas;
import com.watabou.utils.Bundle;

//가운데가 불에 탄 카펫. 불탄 자리(5x5, 층 좌표의 왼쪽 위 칸)가 덮는 칸은 불탄 카펫 그림으로 깐다.
//그림은 카펫 십자 가운데에 맞춰 그려져 있어 십자로 겹쳐 깐 두 카펫이 같은 불탄 자리를 쓴다
public class BurntCarpet extends Carpet {

	private int burntX, burntY;

	public BurntCarpet burnt( int x, int y ) {
		burntX = x;
		burntY = y;
		return this;
	}

	@Override
	protected int plainTile( int x, int y ) {
		if (burntAt( x, y )) {
			return BURNT + (tileX + x - burntX) + (tileY + y - burntY) * CarpetAtlas.BURNT_SIZE;
		}
		return super.plainTile( x, y );
	}

	private boolean burntAt( int x, int y ) {
		int bx = tileX + x - burntX, by = tileY + y - burntY;
		return bx >= 0 && by >= 0 && bx < CarpetAtlas.BURNT_SIZE && by < CarpetAtlas.BURNT_SIZE;
	}

	@Override
	public int floorIcon( int tileX, int tileY ) {
		return burntAt( tileX, tileY ) ? CellIcon.BURNT_CARPET : CellIcon.CARPET;
	}

	@Override
	public String name( int tileX, int tileY ) {
		return burntAt( tileX, tileY ) ? Messages.get( BurntCarpet.class, "name" ) : super.name( tileX, tileY );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		return burntAt( tileX, tileY ) ? Messages.get( BurntCarpet.class, "desc" ) : super.desc( tileX, tileY );
	}

	private static final String BURNT_X = "burnt_x";
	private static final String BURNT_Y = "burnt_y";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BURNT_X, burntX );
		bundle.put( BURNT_Y, burntY );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		burntX = bundle.getInt( BURNT_X );
		burntY = bundle.getInt( BURNT_Y );
	}
}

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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;

//제단 방 가운데 5x5칸 바닥에 박은 금 상감. 바탕이 투명해 지역마다 다른 바닥 위에 얹히고, 가운데 받침대 칸은 비운다
public abstract class AltarInlay extends CustomTilemap {

	public static final int SIZE = 5;

	{
		texture = Assets.Environment.ALTAR_INLAY;
		tileW = SIZE;
		tileH = SIZE;
	}

	//altar_inlay.png에서 이 무늬가 놓인 칸 열(5칸 단위)
	protected abstract int design();

	@Override
	protected boolean hidesOverChasm() {
		return true;
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		int[] data = new int[tileW * tileH];
		int cols = 2 * SIZE;
		for (int y = 0; y < tileH; y++) {
			for (int x = 0; x < tileW; x++) {
				boolean pedestal = x == SIZE / 2 && y == SIZE / 2;
				data[x + y * tileW] = pedestal ? -1 : y * cols + design() * SIZE + x;
			}
		}
		v.map( data, tileW );
		return v;
	}

	@Override
	public Image image( int tileX, int tileY ) {
		return null;
	}

	@Override
	public Image floorMark( int tileX, int tileY ) {
		return super.image( tileX, tileY );
	}

	@Override
	public String name( int tileX, int tileY ) {
		return Messages.get( this, "name" );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		return Messages.get( this, "desc" );
	}

	public static class Magatama extends AltarInlay {
		@Override
		protected int design() {
			return 0;
		}
	}

	public static class Orbs extends AltarInlay {
		@Override
		protected int design() {
			return 1;
		}
	}
}

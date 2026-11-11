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

package dev.catailog.vanisheddungeon.levels.rooms.special;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.tiles.custom.AltarInlay;
import com.watabou.utils.Point;

//꼭 얻어야 하는 물건이라 잠그지 않은 문 하나짜리 막다른 방이다
public class ElementalAltarRoom extends SpecialRoom {

	//제단이 정가운데에 오도록 홀수로 고정한다. 벽과 책장 둘레 안쪽에 바닥 무늬가 다 보이도록 한 칸씩 여유를 둔다
	private static final int SIZE = AltarInlay.SIZE + 6;

	@Override
	public int minWidth() { return SIZE; }
	@Override
	public int maxWidth() { return SIZE; }
	@Override
	public int minHeight() { return SIZE; }
	@Override
	public int maxHeight() { return SIZE; }

	@Override
	public void paint( Level level ) {

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		//벽을 따라 책장을 두르고, 가운데에 특수 바닥을 깐다. 문에서 가운데까지는 책장을 비운다
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.BOOKSHELF );
		Painter.fill( level, this, 2, Terrain.EMPTY_SP );
		for (Door door : connected.values()) {
			Painter.drawInside( level, this, door, 2, Terrain.EMPTY_SP );
		}

		Point c = center();
		int altarCell = c.x + level.width() * c.y;

		Painter.set( level, altarCell, Terrain.PEDESTAL );

		AltarInlay inlay = new AltarInlay.Magatama();
		inlay.setRect( c.x - AltarInlay.SIZE / 2, c.y - AltarInlay.SIZE / 2, AltarInlay.SIZE, AltarInlay.SIZE );
		level.customTiles.add( inlay );

		Dungeon.elementalAltarPos = altarCell;
		level.drop( new ElementalOrb(), altarCell );
	}

	public static void ensureOrbPresent( Level level ) {
		int pos = Dungeon.elementalAltarPos;
		if (pos < 0 || pos >= level.length()) {
			return;
		}
		if (Dungeon.hero != null && Dungeon.hero.belongings.getItem( ElementalOrb.class ) != null) {
			return;
		}
		for (Heap h : level.heaps.valueList()) {
			for (Item i : h.items) {
				if (i instanceof ElementalOrb) {
					return;
				}
			}
		}
		if (level.solid[pos]) {
			pos = level.entrance();
		}
		level.drop( new ElementalOrb(), pos );
	}

	@Override
	public boolean canPlaceItem( Point p, Level l ) {
		return false;
	}

	@Override
	public boolean canPlaceCharacter( Point p, Level l ) {
		return super.canPlaceCharacter( p, l )
				&& l.distance( l.pointToCell( p ), l.pointToCell( center() ) ) >= 2;
	}

	@Override
	public boolean keepsTerrain(){
		return true;
	}
}

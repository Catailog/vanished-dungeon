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
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;

public class ElementalAltarRoom extends StandardRoom {

	@Override
	public int minWidth() {
		return Math.max( super.minWidth(), 7 );
	}

	@Override
	public int minHeight() {
		return Math.max( super.minHeight(), 7 );
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{ 1, 0, 0 };
	}

	@Override
	public void paint( Level level ) {

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );

		Point c = center();
		int altarCell = c.x + level.width() * c.y;

		Painter.set( level, altarCell, Terrain.PEDESTAL );
		Painter.set( level, altarCell - 1 - level.width(), Terrain.STATUE );
		Painter.set( level, altarCell + 1 - level.width(), Terrain.STATUE );
		Painter.set( level, altarCell - 1 + level.width(), Terrain.STATUE );
		Painter.set( level, altarCell + 1 + level.width(), Terrain.STATUE );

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
}

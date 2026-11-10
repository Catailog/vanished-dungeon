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

package dev.catailog.vanisheddungeon.levels.rooms.quest;

import dev.catailog.vanisheddungeon.actors.mobs.ArmorCaptain;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;

public class GuardHallRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 10; }
	public int maxWidth() { return 12; }
	public int minHeight() { return 10; }
	public int maxHeight() { return 12; }

	public void paint( Level level ) {

		entrance().set( Door.Type.REGULAR );

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );
		Painter.fill( level, this, 3, Terrain.EMPTY_SP );

		for (int y = top + 2; y < bottom - 1; y += 2) {
			Painter.set( level, left + 2, y, Terrain.STATUE );
			Painter.set( level, right - 2, y, Terrain.STATUE );
		}

		ArmorCaptain captain = new ArmorCaptain();
		captain.pos = level.pointToCell( center() );
		level.mobs.add( captain );
	}

	@Override
	public boolean keepsTerrain(){
		return true;
	}

}

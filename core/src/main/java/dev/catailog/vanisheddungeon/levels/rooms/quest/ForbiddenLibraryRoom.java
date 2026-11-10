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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.DriftingTome;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.TomeKeeper;
import dev.catailog.vanisheddungeon.items.keys.IronKey;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;

public class ForbiddenLibraryRoom extends SpecialRoom {

	private static final int TOMES = 3;

	@Override
	public int minWidth() { return 11; }
	public int maxWidth() { return 11; }
	public int minHeight() { return 9; }
	public int maxHeight() { return 11; }

	public void paint( Level level ) {

		Door entrance = entrance();
		entrance.set( Door.Type.LOCKED );
		level.addItemToSpawn( new IronKey( Dungeon.depth ) );

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );
		Painter.set( level, entrance, Terrain.LOCKED_DOOR );

		for (int x = left + 2; x <= right - 2; x += 2) {
			for (int y = top + 2; y <= bottom - 2; y++) {
				Painter.set( level, x, y, Terrain.BOOKSHELF );
			}
		}

		place( level, new TomeKeeper() );
		for (int i = 0; i < TOMES; i++) {
			place( level, new DriftingTome() );
		}
	}

	private void place( Level level, Mob mob ) {
		do {
			mob.pos = level.pointToCell( random( 1 ) );
		} while (level.map[mob.pos] != Terrain.EMPTY_SP || level.findMob( mob.pos ) != null);
		level.mobs.add( mob );
	}

	@Override
	public boolean keepsTerrain(){
		return true;
	}

}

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

package dev.catailog.vanisheddungeon.levels.rooms.standard.entrance;

import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;

//1층 맨 처음 시작 자리의 빈 방. 다른 층의 입구 방은 그 던전 일반 방에 계단을 놓은 것이다
public class EntranceRoom extends StandardRoom {

	{
		markStairs( StairRole.ENTRANCE );
	}
	
	@Override
	public int minWidth() {
		return Math.max(super.minWidth(), 5);
	}
	
	@Override
	public int minHeight() {
		return Math.max(super.minHeight(), 5);
	}

	public void paint(Level level ) {
		
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );
		
		for (Room.Door door : connected.values()) {
			door.set( Room.Door.Type.REGULAR );
		}

	}

	//원작처럼 벽에서 한 칸 떨어진 칸 중 아무 데나
	@Override
	protected boolean stairZone( Level level, Point p ) {
		return p.x > left + 1 && p.x < right - 1 && p.y > top + 1 && p.y < bottom - 1;
	}

	@Override
	protected float stairOrder( Level level, Point p ) {
		return 0;
	}

}

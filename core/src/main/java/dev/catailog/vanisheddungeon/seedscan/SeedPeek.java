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

package dev.catailog.vanisheddungeon.seedscan;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import com.watabou.utils.Rect;

import java.util.Arrays;

//아이템이 있는 방만 드러난 층 하나. 층을 모두 들고 있으면 메모리를 많이 쓰므로 볼 때마다 1층부터 다시 짓는다
public final class SeedPeek extends Rehearsal {

	//방이 아닌 자리는 둘레를 이만큼 보여 준다
	private static final int AROUND = 4;

	private final long seed;
	public final int depth;
	public final int cell;

	private Rect area;
	private long variance;
	private volatile Level level;

	public SeedPeek( long seed, HeroClass hero, int challenges, int depth, int cell, boolean otherBoss ) {
		super( hero, challenges );
		this.seed = seed;
		this.depth = depth;
		this.cell = cell;
		descent.otherBoss = otherBoss;
		start( "seed peek" );
	}

	@Override
	void build() {
		descent.begin( seed );
		for (int i = 1; i <= depth; i++) {
			if (stopped) return;
			descent.next();
		}
		Level built = Dungeon.level;
		area = area( built, cell );
		variance = Dungeon.seedCurDepth();
		reveal( built, area );
		level = built;
	}

	//다 짓지 못했으면 null
	public Level level() {
		return level;
	}

	//칸 번호로 잰 자리. 오른쪽과 아래 끝은 넣지 않는다
	public Rect area() {
		return area;
	}

	public long variance() {
		return variance;
	}

	static Rect area( Level built, int cell ) {
		int x = cell % built.width(), y = cell / built.width();
		Room room = built instanceof RegularLevel ? ((RegularLevel) built).room( cell ) : null;
		Rect area = room != null ? new Rect( room.left, room.top, room.right + 1, room.bottom + 1 )
				: new Rect( x - AROUND, y - AROUND, x + AROUND + 1, y + AROUND + 1 );
		return area.intersect( new Rect( 0, 0, built.width(), built.height() ) );
	}

	//숨은 문과 함정은 드러난 모습으로 보여 준다
	private static void reveal( Level built, Rect area ) {
		Arrays.fill( built.visited, false );
		Arrays.fill( built.mapped, false );
		Arrays.fill( built.heroFOV, false );
		for (int y = area.top; y < area.bottom; y++) {
			for (int x = area.left; x < area.right; x++) {
				int cell = x + y * built.width();
				built.visited[cell] = built.heroFOV[cell] = true;
				if (built.map[cell] == Terrain.SECRET_DOOR) built.map[cell] = Terrain.DOOR;
				else if (built.map[cell] == Terrain.SECRET_TRAP) built.map[cell] = Terrain.TRAP;
				Trap trap = built.traps.get( cell );
				if (trap != null) trap.visible = true;
			}
		}
	}
}

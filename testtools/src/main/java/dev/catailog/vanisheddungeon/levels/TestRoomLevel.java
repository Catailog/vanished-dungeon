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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.debug.FleeingDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.TargetDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.WanderingDummy;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.traps.AlarmTrap;
import dev.catailog.vanisheddungeon.levels.traps.WornDartTrap;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

//
public class TestRoomLevel extends TestLevel {

	public static final int LAST_DEPTH = 26;

	private static final int W = 17;
	private static final int H = 13;
	private static final int WALL_ROW = 7;
	private static final int STAIRS_ROW = 2;
	private static final int SECRET_DOOR_COL = 3;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	private int cell( int x, int y ) {
		return x + y * W;
	}

	@Override
	protected boolean build() {
		setSize( W, H );
		for (int y = 1; y < H - 1; y++) {
			for (int x = 1; x < W - 1; x++) {
				map[cell( x, y )] = y == WALL_ROW ? Terrain.WALL : Terrain.EMPTY;
			}
		}
		map[cell( W / 2, WALL_ROW )] = Terrain.DOOR;

		map[cell( SECRET_DOOR_COL, WALL_ROW )] = Terrain.SECRET_DOOR;
		int dartTrap = cell( 2, STAIRS_ROW + 2 );
		map[dartTrap] = Terrain.SECRET_TRAP;
		setTrap( new WornDartTrap().hide(), dartTrap );
		int alarmTrap = cell( W - 3, STAIRS_ROW + 2 );
		map[alarmTrap] = Terrain.SECRET_TRAP;
		setTrap( new AlarmTrap().hide(), alarmTrap );

		int depth = Dungeon.depth;
		int entrance = cell( W / 2 - 1, STAIRS_ROW );
		map[entrance] = Terrain.ENTRANCE;
		if (depth > 1) {
			transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE,
					depth - 1, TestMode.TEST_BRANCH, LevelTransition.Type.REGULAR_EXIT ) );
		} else {
			transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE,
					0, 0, LevelTransition.Type.REGULAR_EXIT ) );
		}
		if (depth < LAST_DEPTH) {
			int exit = cell( W / 2 + 1, STAIRS_ROW );
			map[exit] = Terrain.EXIT;
			transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT,
					depth + 1, TestMode.TEST_BRANCH, LevelTransition.Type.REGULAR_ENTRANCE ) );
		}
		return true;
	}

	@Override
	public ArrayList<ArrayList<Integer>> hiddenRoomEntrances() {
		ArrayList<ArrayList<Integer>> entrances = new ArrayList<>();
		int door = cell( SECRET_DOOR_COL, WALL_ROW );
		if (map[door] == Terrain.SECRET_DOOR) entrances.add( new ArrayList<>( Collections.singletonList( door ) ) );
		return entrances;
	}

	@Override
	protected void createMobs() {
		int[] front = { cell( 3, 5 ), cell( 6, 5 ), cell( 10, 5 ), cell( 13, 5 ) };
		place( new TargetDummy(), front[0] );
		place( new TargetDummy(), front[1] );
		place( new WanderingDummy(), front[2] );
		place( new FleeingDummy(), front[3] );
		place( new TargetDummy(), cell( 4, WALL_ROW + 3 ) );
		place( new TargetDummy(), cell( 12, WALL_ROW + 3 ) );
	}

	private void place( Mob mob, int cell ) {
		mob.pos = cell;
		mobs.add( mob );
	}

	@Override
	protected void createItems() {
		int gold = 30 * Math.max( 1, Dungeon.depth );
		drop( new Gold( gold ), cell( 2, WALL_ROW + 2 ) );
		drop( new Gold( gold ), cell( W / 2, WALL_ROW + 4 ) );
		drop( new Gold( gold ), cell( W - 3, WALL_ROW + 2 ) );
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		for (int tries = 0; tries < 100; tries++) {
			int cell = Random.Int( length() );
			if (passable[cell] && Actor.findChar( cell ) == null) return cell;
		}
		return -1;
	}
}

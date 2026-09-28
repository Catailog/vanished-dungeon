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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;

public class TileGalleryLevel extends TestLevel {

	private static final int W = 32;
	private static final int H = 34;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public String tilesTex() {
		switch (Dungeon.depth) {
			case -3:
				return Assets.Environment.TILES_HALLS;
			case -2:
				return Assets.Environment.TILES_FORGE;
			default:
				return Assets.Environment.TILES_QUARTZ_CAVES;
		}
	}

	@Override
	protected Class<?> textClass() {
		switch (Dungeon.depth) {
			case -3:
				return HallsLevel.class;
			case -2:
				return ForgeLevel.class;
			default:
				return QuartzCavesLevel.class;
		}
	}

	@Override
	public boolean regionDecoAltStitchesWater() {
		return Dungeon.depth == -2 || Dungeon.depth == -3;
	}

	@Override
	public String waterTex() {
		switch (Dungeon.depth) {
			case -3:
				return Assets.Environment.WATER_HALLS;
			case -2:
				return Assets.Environment.WATER_FORGE;
			default:
				return Assets.Environment.WATER_QUARTZ_CAVES;
		}
	}

	@Override
	public String featuresTex() {
		switch (Dungeon.depth) {
			case -3:
				return Assets.Environment.TERRAIN_FEATURES;
			case -2:
				return Assets.Environment.TERRAIN_FEATURES_FORGE;
			default:
				return Assets.Environment.TERRAIN_FEATURES_QUARTZ_CAVES;
		}
	}

	private void fill( int x, int y, int w, int h, int terrain ) {
		for (int j = y; j < y + h; j++) {
			for (int i = x; i < x + w; i++) {
				map[j * width() + i] = terrain;
			}
		}
	}

	private void set( int x, int y, int terrain ) {
		map[y * width() + x] = terrain;
	}

	@Override
	protected boolean build() {

		setSize( W, H );

		fill( 1, 1, W - 2, H - 2, Terrain.EMPTY );

		int[] floors = { Terrain.EMPTY, Terrain.EMPTY_DECO, Terrain.EMPTY_SP, Terrain.EMBERS, Terrain.GRASS };
		for (int i = 0; i < floors.length; i++) {
			fill( 2 + i * 4, 2, 3, 3, floors[i] );
		}

		fill( 2, 6, 4, 3, Terrain.HIGH_GRASS );
		fill( 7, 6, 4, 3, Terrain.FURROWED_GRASS );
		fill( 12, 6, 2, 3, Terrain.HIGH_GRASS );
		fill( 14, 6, 2, 3, Terrain.FURROWED_GRASS );
		fill( 17, 6, 4, 3, Terrain.WATER );
		fill( 22, 6, 4, 3, Terrain.CHASM );

		int[] objects = { Terrain.WELL, Terrain.EMPTY_WELL, Terrain.PEDESTAL, Terrain.ALCHEMY, Terrain.BARRICADE,
				Terrain.STATUE, Terrain.STATUE_SP, Terrain.REGION_DECO, Terrain.REGION_DECO_ALT,
				Terrain.ENTRANCE, Terrain.ENTRANCE_SP, Terrain.EXIT };
		for (int i = 0; i < objects.length; i++) {
			set( 2 + i * 2, 11, objects[i] );
		}

		int[] wallKinds = { Terrain.WALL, Terrain.WALL_DECO, Terrain.BOOKSHELF, Terrain.SECRET_DOOR, Terrain.WALL, Terrain.WALL_DECO };
		for (int i = 0; i < wallKinds.length; i++) {
			fill( 2 + i * 4, 14, 4, 3, wallKinds[i] );
		}

		int[] doors = { Terrain.DOOR, Terrain.OPEN_DOOR, Terrain.LOCKED_DOOR, Terrain.CRYSTAL_DOOR, Terrain.HERO_LKD_DR };
		for (int i = 0; i < doors.length; i++) {
			int x = 2 + i * 6;
			fill( x, 19, 5, 1, Terrain.WALL );
			set( x + 2, 19, doors[i] );
		}

		for (int i = 0; i < doors.length; i++) {
			int x = 4 + i * 6;
			fill( x, 24, 1, 5, Terrain.WALL );
			set( x, 26, doors[i] );
		}

		int exit = 31 * width() + W / 2;
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT ) );
		map[exit] = Terrain.EXIT;

		if (Dungeon.depth > -4) {
			int entrance = 31 * width() + W / 2 - 3;
			transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
			map[entrance] = Terrain.ENTRANCE;
		}

		return true;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return entrance();
	}
}

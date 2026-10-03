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
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.journal.VanishedPage;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Group;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class LastLevel extends Level {

	{
		color1 = 0x801500;
		color2 = 0xa68521;

		viewDistance = Math.min(4, viewDistance);
	}

	@Override
	protected Class<?> textClass() {
		return HallsLevel.class;
	}

	@Override
	public void playLevelMusic() {
		if (Aion.fightActive()) {
			//저장 후 전투 도중에 로드했을 때 전투를 이어 가게 하는 것도 이거
			Aion.onFightEntered();
		} else if (Statistics.amuletObtained) {
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.play(Assets.Music.THEME_FINALE, true);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_HALLS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HALLS;
	}

	@Override
	public void create() {
		super.create();
		applyFlags();
	}

	private void applyFlags() {
		for (int i=0; i < length(); i++) {
			int flags = Terrain.flags[map[i]];
			if ((flags & Terrain.PIT) != 0){
				passable[i] = avoid[i] = false;
				solid[i] = true;
			}
		}
		for (int i = (STORY_HEIGHT-ROOM_TOP+2)*width; i < STORY_HEIGHT*width; i++){
			passable[i] = avoid[i] = false;
			solid[i] = true;
		}
		for (int i = (STORY_HEIGHT-ROOM_TOP+1)*width; i < STORY_HEIGHT*width; i++){
			if (i % width < 4 || i % width > 12 || i >= (STORY_HEIGHT-1)*width){
				discoverable[i] = false;
			} else {
				visited[i] = true;
			}
		}
		for (int i = STORY_HEIGHT*width; i < length(); i++){
			discoverable[i] = false;
		}
	}

	private static final int ROOM_TOP = 10;
	private static final int WIDTH = 16;
	private static final int MID = WIDTH/2;
	public static int AMULET_POS = 12*WIDTH + MID;

	private static final int STORY_HEIGHT = 64;
	private static final int ARENA_RADIUS = 6;
	private static final int ARENA_CX = MID - 1;
	private static final int ARENA_CY = STORY_HEIGHT + 1 + ARENA_RADIUS;
	private static final int HEIGHT = STORY_HEIGHT + 2*ARENA_RADIUS + 3;

	public static final int ARENA_CENTER = ARENA_CY*WIDTH + ARENA_CX;
	public static final int ARENA_HERO_START = (ARENA_CY + ARENA_RADIUS - 2)*WIDTH + ARENA_CX;

	public static final int GEAR_COUNT = 12;
	private static final int GEAR_RADIUS = 5;

	public static int gearCell( int index ) {
		double angle = Math.toRadians( 360.0 * index / GEAR_COUNT );
		int dx = roundAway( GEAR_RADIUS * Math.sin( angle ) );
		int dy = -roundAway( GEAR_RADIUS * Math.cos( angle ) );
		return (ARENA_CY + dy)*WIDTH + ARENA_CX + dx;
	}

	//작은 보정값은 부동소수점 때문에 0.5 바로 밑으로 나온 값(sin 30도가 0.49999999999999994)이
	//엉뚱한 쪽으로 반올림되는 걸 막음
	private static int roundAway( double value ) {
		return (int) (Math.signum( value ) * Math.floor( Math.abs( value ) + 0.5 + 1e-9 ));
	}

	public static boolean inArena( int cell ) {
		int dx = cell % WIDTH - ARENA_CX;
		int dy = cell / WIDTH - ARENA_CY;
		return dx*dx + dy*dy <= ARENA_RADIUS*ARENA_RADIUS + ARENA_RADIUS;
	}

	//투기장이 없던 때 저장했거나 투기장 위치가 다른 저장은 레벨 모양이 다름
	public boolean hasArena() {
		return height >= HEIGHT;
	}

	public boolean[] arenaZone() {
		boolean[] zone = new boolean[length()];
		for (int i = STORY_HEIGHT*WIDTH; i < length(); i++) {
			zone[i] = inArena( i );
		}
		return zone;
	}

	public void revealArena() {
		for (int i = STORY_HEIGHT*WIDTH; i < length(); i++) {
			if (inArena( i )) visited[i] = true;
		}
		GameScene.updateFog( 0, STORY_HEIGHT, WIDTH, height - STORY_HEIGHT );
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		Aion.onCellOccupied( ch );
	}

	private void paintArena() {
		Painter.fill( this, 0, STORY_HEIGHT, WIDTH, HEIGHT - STORY_HEIGHT, Terrain.WALL );
		for (int i = STORY_HEIGHT*WIDTH; i < length(); i++) {
			if (inArena( i )) map[i] = Terrain.EMPTY;
		}
		map[ARENA_CENTER] = Terrain.EMPTY_SP;
		for (int i = 0; i < GEAR_COUNT; i++) {
			map[gearCell( i )] = Terrain.EMPTY_SP;
		}
	}

	@Override
	protected boolean build() {
		
		setSize(WIDTH, HEIGHT);
		Arrays.fill( map, Terrain.CHASM );

		final int MID = width/2;

		Painter.fill( this, 0, STORY_HEIGHT-1, width, 1, Terrain.WALL );
		Painter.fill( this, MID - 1, 10, 3, (STORY_HEIGHT-11), Terrain.EMPTY);
		Painter.fill( this, MID - 2, STORY_HEIGHT - 3, 5, 1, Terrain.EMPTY);
		Painter.fill( this, MID - 3, STORY_HEIGHT - 2, 7, 1, Terrain.EMPTY);

		int entrance = (STORY_HEIGHT-ROOM_TOP) * width() + MID;
		Painter.fill(this, 0, STORY_HEIGHT - ROOM_TOP, width, 2, Terrain.WALL);
		map[entrance] = Terrain.ENTRANCE;
		map[entrance+width] = Terrain.ENTRANCE;
		LevelTransition entry = new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE);
		entry.left--;
		entry.right++;
		entry.bottom += 2;
		transitions.add(entry);
		Painter.fill(this, 0, STORY_HEIGHT - ROOM_TOP + 2, width, 8, Terrain.EMPTY);
		Painter.fill(this, MID-1, STORY_HEIGHT - ROOM_TOP + 2, 3, 1, Terrain.ENTRANCE);

		for (int i=0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int( 5 ) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}

		Painter.fill( this, MID - 2, 9, 5, 7, Terrain.EMPTY);
		Painter.fill( this, MID - 3, 10, 7, 5, Terrain.EMPTY);

		paintArena();

		feeling = Feeling.NONE;
		viewDistance = 4;

		CustomTilemap vis = new CustomFloor();
		vis.setRect( 5, 0, 7, STORY_HEIGHT - ROOM_TOP);
		customTiles.add(vis);

		vis = new CenterPieceVisuals();
		vis.pos(0, STORY_HEIGHT - ROOM_TOP);
		customTiles.add(vis);

		vis = new CenterPieceWalls();
		vis.pos(0, STORY_HEIGHT - ROOM_TOP-1);
		customWalls.add(vis);

		return true;
	}
	
	@Override
	public Mob createMob() {
		return null;
	}
	
	@Override
	protected void createMobs() {
	}

	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		drop( new Amulet(), AMULET_POS );
		if (!Document.VANISHED_RECORD.isPageFound(Document.VANISHED_INTRO)){
			VanishedPage page = new VanishedPage();
			page.page(Document.VANISHED_INTRO);
			drop( page, AMULET_POS );
		}
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = entrance() + i;
			if (passable[cell]
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				candidates.add(cell);
			}
		}

		if (candidates.isEmpty()){
			return -1;
		} else {
			return Random.element(candidates);
		}
	}

	@Override
	public Group addVisuals () {
		super.addVisuals();
		HallsLevel.addHallsVisuals(this, visuals);
		return visuals;
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		applyFlags();
	}

	public static class CustomFloor extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;
		}

		private static final int[] CANDLES = new int[]{
				-1, 42, 46, 46, 46, 43, -1,
				42, 46, 46, 46, 46, 46, 43,
				46, 46, 45, 19, 44, 46, 46,
				46, 46, 19, 19, 19, 46, 46,
				46, 46, 43, 19, 42, 46, 46,
				44, 46, 46, 19, 46, 46, 45,
				-1, 44, 45, 19, 44, 45, -1
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();

			int candlesStart = AMULET_POS - 3 - 3*Dungeon.level.width();

			int cell = tileX + tileY * Dungeon.level.width();
			int[] map = Dungeon.level.map;
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++){
				if (i % tileW == 0){
					cell = tileX + (tileY + i / tileW) * Dungeon.level.width();
				}
				if (cell == candlesStart){
					for (int candle : CANDLES) {
						if (data[i] == 0) data[i] = candle;

						if (data[i] == 46 && DungeonTileSheet.tileVariance[cell] >= 50){
							data[i] ++;
						}

						if (Statistics.amuletObtained && data[i] > 40){
							data[i] += 8;
						}

						if (map[cell] != Terrain.CHASM && map[cell+Dungeon.level.width] == Terrain.CHASM) {
							data[i+tileW] = 6;
						}

						i++;
						cell++;
						if (i % tileW == 0){
							cell = tileX + (tileY + i / tileW) * Dungeon.level.width();
						}
					}
				}
				if (map[cell] == Terrain.EMPTY_DECO) {
					if (Statistics.amuletObtained){
						data[i] = 31;
					} else {
						data[i] = 27;
					}
				} else if (map[cell] == Terrain.EMPTY) {
					data[i] = 19;
				} else if (data[i] == 0) {
					data[i] = -1;
				}
				cell++;
			}
			v.map( data, tileW );
			return v;
		}

	}

	public static class CenterPieceVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;

			tileW = 16;
			tileH = 10;
		}

		private static final int[] map = new int[]{
				-1, -1, -1, -1, -1, -1, -1, -1, 19, -1, -1, -1, -1, -1, -1, -1,
				 0,  0,  0,  0,  8,  9, 10, 11, 19, 11, 12, 13, 14,  0,  0,  0,
				 0,  0,  0,  0, 16, 17, 18, 31, 19, 31, 20, 21, 22,  0,  0,  0,
				 0,  0,  0,  0, 24, 25, 26, 19, 19, 19, 28, 29, 30,  0,  0,  0,
				 0,  0,  0,  0, 24, 25, 26, 19, 19, 19, 28, 29, 30,  0,  0,  0,
				 0,  0,  0,  0, 24, 25, 26, 19, 19, 19, 28, 29, 30,  0,  0,  0,
				 0,  0,  0,  0, 24, 25, 34, 35, 35, 35, 34, 29, 30,  0,  0,  0,
				 0,  0,  0,  0, 40, 41, 36, 36, 36, 36, 36, 40, 41,  0,  0,  0,
				 0,  0,  0,  0, 48, 49, 36, 36, 36, 36, 36, 48, 49,  0,  0,  0,
				 0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(map, tileW);
			return v;
		}
	}

	public static class CenterPieceWalls extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;

			tileW = 16;
			tileH = 9;
		}

		private static final int[] map = new int[]{
				 4,  4,  4,  4,  4,  4,  4,  5,  7,  3,  4,  4,  4,  4,  4,  4,
				 0,  0,  0,  0,  0,  0,  0,  1, 15,  2,  0,  0,  0,  0,  0,  0,
				-1, -1, -1, -1, -1, -1, -1, -1, 23, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, 32, 33, -1, -1, -1, -1, -1, 32, 33, -1, -1, -1,
				-1, -1, -1, -1, 40, 41, -1, -1, -1, -1, -1, 40, 41, -1, -1, -1,
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(map, tileW);
			return v;
		}
	}
}

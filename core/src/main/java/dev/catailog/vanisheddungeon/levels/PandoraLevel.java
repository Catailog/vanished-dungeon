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
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Pandora;
import dev.catailog.vanisheddungeon.actors.mobs.PandoraBox;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PandoraLevel extends Level {

	public static final int DEPTH = 12;
	public static final int BRANCH = 13;

	public static final int SIZE = 19;
	private static final int MIDDLE = SIZE / 2;
	private static final int RADIUS_SQUARED = 58;

	public static final int CENTRE = MIDDLE + MIDDLE * SIZE;
	public static final int ARRIVAL = MIDDLE + (MIDDLE + 3) * SIZE;
	public static final int BOSS_START = MIDDLE + (MIDDLE - 3) * SIZE;

	//고른 시작 단계마다 이미 열려 있는 상자의 수
	private static final int[] OPENED = { 0, 2, 4 };
	private static final int[][] PILLARS = { { 6, 7 }, { 12, 7 }, { 6, 11 }, { 12, 11 } };
	private static final int[][] BOXES = { { 9, 3 }, { 13, 5 }, { 13, 13 }, { 9, 15 }, { 5, 13 }, { 5, 5 } };
	private static final int[][] POOLS = { { 3, 9 }, { 15, 9 } };

	//옮겨 가는 동안과, 잠긴 층에서 되살아나 층을 새로 지을 때 넘겨받음
	private static int comingDepth = 1;
	private static int comingBranch = 0;
	private static int comingCell = -1;
	private static int comingPhase = 1;

	private int returnDepth = 1;
	private int returnBranch = 0;
	private int returnCell = -1;
	private int startPhase = 1;

	{
		color1 = 0x2e6222;
		color2 = 0x4e8c2c;
		viewDistance = SIZE;
	}

	public static void enter( int phase ) {
		if (Dungeon.level instanceof PandoraLevel) {
			((PandoraLevel) Dungeon.level).rememberWayBack();
		} else {
			comingDepth = Dungeon.depth;
			comingBranch = Dungeon.branch;
			comingCell = Dungeon.hero.pos;
		}
		comingPhase = phase;
		Dungeon.generatedLevels.remove( Integer.valueOf( DEPTH + 1000 * BRANCH ) );
		travel( DEPTH, BRANCH, ARRIVAL );
	}

	public int returnDepth() {
		return returnDepth;
	}

	public int returnBranch() {
		return returnBranch;
	}

	public int returnCell() {
		return returnCell;
	}

	private void rememberWayBack() {
		comingDepth = returnDepth;
		comingBranch = returnBranch;
		comingCell = returnCell;
		comingPhase = startPhase;
	}

	private static void travel( int depth, int branch, int pos ) {
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = branch;
		InterlevelScene.returnPos = pos;
		Game.switchScene( InterlevelScene.class );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_COLOSSEUM;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_COLOSSEUM;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_COLOSSEUM;
	}

	@Override
	protected Class<?> textClass() {
		return ColosseumLevel.class;
	}

	@Override
	public void playLevelMusic() {
		if (Pandora.live() != null) {
			Pandora.onFightEntered();
			Music.INSTANCE.play( Assets.Music.CITY_BOSS, true );
		} else {
			Music.INSTANCE.end();
		}
	}

	@Override
	protected boolean build() {
		setSize( SIZE, SIZE );
		for (int cell = 0; cell < length(); cell++) {
			int dx = cell % SIZE - MIDDLE, dy = cell / SIZE - MIDDLE;
			map[cell] = dx * dx + dy * dy <= RADIUS_SQUARED ? Terrain.EMPTY : Terrain.WALL;
		}
		for (int[] pool : POOLS) {
			map[cell( pool )] = Terrain.WATER;
			map[cell( pool ) - SIZE] = map[cell( pool ) + SIZE] = Terrain.WATER;
			map[cell( pool ) + (pool[0] < MIDDLE ? 1 : -1)] = Terrain.WATER;
		}
		for (int[] pillar : PILLARS) {
			map[cell( pillar )] = Terrain.STATUE_SP;
			recordFloorBeneath( cell( pillar ), Terrain.EMPTY );
		}

		returnDepth = comingDepth;
		returnBranch = comingBranch;
		returnCell = comingCell;
		startPhase = comingPhase;

		transitions.add( new LevelTransition( this, ARRIVAL, LevelTransition.Type.BRANCH_ENTRANCE,
				returnDepth, returnBranch, LevelTransition.Type.REGULAR_ENTRANCE ) );
		feeling = Feeling.NONE;
		return true;
	}

	private static int cell( int[] point ) {
		return point[0] + point[1] * SIZE;
	}

	public static ArrayList<Integer> boxSpots() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int[] box : BOXES) cells.add( cell( box ) );
		return cells;
	}

	//풀려난 어둠이 시야를 막아도 어디로 달려가 무엇을 열지는 보여야 함
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (!(c instanceof Hero)) return;
		for (Mob mob : mobs) if (mob instanceof PandoraBox) fieldOfView[mob.pos] = true;
	}

	@Override
	protected void createMobs() {
		//층은 시드로 지어지지만 여섯 자리 가운데 어디에 어느 상자가 놓이는지는 싸울 때마다 다름
		Random.pushGenerator();
			Pandora.place( this, OPENED[startPhase - 1] );
		Random.popGenerator();
	}

	public void openExit() {
		Level.set( CENTRE, Terrain.EXIT, this );
		GameScene.updateMap( CENTRE );
		transitions.clear();
		transitions.add( new LevelTransition( this, CENTRE, LevelTransition.Type.BRANCH_ENTRANCE,
				returnDepth, returnBranch, LevelTransition.Type.REGULAR_ENTRANCE ) );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (locked || transition.cell() != CENTRE) return false;
		travel( returnDepth, returnBranch, returnCell );
		return true;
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
	protected void createItems() {
	}

	//상자는 싸움이 끝나도 남아 있어, 그 칸에 떨어진 것은 집을 수 없음
	@Override
	public Heap drop( Item item, int cell ) {
		return super.drop( item, holdsBox( cell ) ? besideBox( cell ) : cell );
	}

	private boolean holdsBox( int cell ) {
		for (Mob mob : mobs) if (mob instanceof PandoraBox && mob.pos == cell) return true;
		return false;
	}

	private int besideBox( int box ) {
		ArrayList<Integer> free = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) if (passable[box + n]) free.add( box + n );
		return free.isEmpty() ? box : Random.element( free );
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		for (int tries = 0; tries < 200; tries++) {
			int cell = Random.Int( length() );
			if (passable[cell] && Actor.findChar( cell ) == null) return cell;
		}
		return ARRIVAL;
	}

	private static final String RETURN_DEPTH = "return_depth";
	private static final String RETURN_BRANCH = "return_branch";
	private static final String RETURN_CELL = "return_cell";
	private static final String START_PHASE = "start_phase";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RETURN_DEPTH, returnDepth );
		bundle.put( RETURN_BRANCH, returnBranch );
		bundle.put( RETURN_CELL, returnCell );
		bundle.put( START_PHASE, startPhase );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		returnDepth = bundle.getInt( RETURN_DEPTH );
		returnBranch = bundle.getInt( RETURN_BRANCH );
		returnCell = bundle.getInt( RETURN_CELL );
		startPhase = bundle.getInt( START_PHASE );
		rememberWayBack();
	}
}

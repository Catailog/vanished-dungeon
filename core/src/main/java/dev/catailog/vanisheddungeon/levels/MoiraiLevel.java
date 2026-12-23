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
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.effects.FateStrings;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class MoiraiLevel extends Level {

	public static final int BRANCH = 5;

	public static final int WIDTH = 15;
	public static final int HEIGHT = 16;
	private static final int MIDDLE = 7;
	private static final int RADIUS_SQUARED = 42;

	//자매 순서. 가운데에서 4칸 떨어진 삼각형
	private static final int[][] STELES = { { 7, 3 }, { 3, 9 }, { 11, 9 } };
	private static final int[][] PILLARS = { { 3, 5 }, { 11, 5 }, { 7, 11 }, { 5, 6 }, { 9, 6 }, { 7, 9 } };

	public static final int CENTRE = MIDDLE + MIDDLE * WIDTH;
	public static final int ARRIVAL = MIDDLE + 14 * WIDTH;

	//옮겨 가는 동안만 들고 있다가 층을 지을 때 넘김
	private static int[] comingRunes = null;
	private static int comingReturn = -1;

	private int returnCell = -1;

	{
		color1 = 0x56723d;
		color2 = 0x68924c;
	}

	public static void enter( int[] runes, int returnCell ) {
		Dungeon.generatedLevels.remove( Integer.valueOf( Dungeon.depth + 1000 * BRANCH ) );
		comingRunes = runes;
		comingReturn = returnCell;
		Moirai.announceLater();
		travel( Dungeon.depth, BRANCH, ARRIVAL );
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
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play( Assets.Music.CITY_TENSE, true );
	}

	@Override
	protected Class<?> textClass() {
		return CityLevel.class;
	}

	@Override
	protected boolean build() {
		setSize( WIDTH, HEIGHT );

		for (int cell = 0; cell < length(); cell++) {
			int dx = cell % WIDTH - MIDDLE, dy = cell / WIDTH - MIDDLE;
			map[cell] = insideMap( cell ) && dx * dx + dy * dy <= RADIUS_SQUARED ? Terrain.EMPTY : Terrain.WALL;
		}
		map[ARRIVAL] = Terrain.EMPTY;
		for (int[] p : PILLARS) map[cell( p )] = Terrain.STATUE;
		for (int i = 0; i < STELES.length; i++) {
			map[stele( i )] = Terrain.STATUE_SP;
			if (comingRunes != null) carveRune( stele( i ), comingRunes[i] );
		}
		returnCell = comingReturn;
		comingRunes = null;
		comingReturn = -1;

		//도착 자리. 되돌아갈 수는 없음
		transitions.add( new LevelTransition( this, ARRIVAL, LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth, 0, LevelTransition.Type.REGULAR_ENTRANCE ) );
		return true;
	}

	private static int cell( int[] point ) {
		return point[0] + point[1] * WIDTH;
	}

	public static int stele( int sister ) {
		return cell( STELES[sister] );
	}

	public boolean steleStands( int sister ) {
		return runeStele( stele( sister ) );
	}

	public void breakStele( int sister ) {
		if (!steleStands( sister )) return;
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		shatter( stele( sister ) );
	}

	public boolean stone( int cell ) {
		return map[cell] == Terrain.STATUE || map[cell] == Terrain.STATUE_SP;
	}

	public boolean wall( int cell ) {
		return !insideMap( cell ) || map[cell] == Terrain.WALL || map[cell] == Terrain.WALL_DECO;
	}

	@Override
	public int[] runeColors( int cell ) {
		for (int i = 0; i < STELES.length; i++) {
			if (cell == stele( i )) return Moirai.Sister.values()[i].colors;
		}
		return super.runeColors( cell );
	}

	@Override
	public String cellDesc( int cell ) {
		for (int i = 0; i < STELES.length; i++) {
			if (cell == stele( i ) && steleStands( i )) {
				return Messages.get( CityLevel.class, "fate_stele_" + Moirai.Sister.values()[i].key() );
			}
		}
		return super.cellDesc( cell );
	}

	//돌기둥은 폭발에 부서지고 비석은 자매와 함께만 무너짐
	@Override
	protected boolean breaksDespiteBoss( int cell ) {
		return map[cell] == Terrain.STATUE;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CityLevel.addCityVisuals( this, visuals );
		return visuals;
	}

	@Override
	public Group addWallVisuals() {
		super.addWallVisuals();
		CityLevel.addCityWallVisuals( this, wallVisuals );
		shownStrings = (FateStrings) wallVisuals.add( new FateStrings( this ) );
		return wallVisuals;
	}

	//화면 스레드가 읽음
	private volatile int[][] strings = null;
	private FateStrings shownStrings = null;

	//줄마다의 비석과 과녁. 끊긴 줄은 null
	public void showStrings( int lines, int[] aims ) {
		int[][] left = new int[aims.length][];
		for (int i = 0; i < aims.length; i++) {
			if ((lines >> i & 1) != 0) left[i] = new int[]{ stele( i ), aims[i] };
		}
		strings = lines == 0 ? null : left;
	}

	public int[][] strings() {
		return strings;
	}

	public void flashStrings() {
		if (shownStrings != null) shownStrings.flash();
	}

	public void openExit() {
		Level.set( CENTRE, Terrain.EXIT, this );
		GameScene.updateMap( CENTRE );
		transitions.clear();
		transitions.add( new LevelTransition( this, CENTRE, LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth, 0, LevelTransition.Type.REGULAR_ENTRANCE ) );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (locked || transition.cell() != CENTRE) return false;
		travel( Dungeon.depth, 0, returnCell );
		return true;
	}

	public int returnCell() {
		return returnCell;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
	}

	//첫 자매가 나왔는지. 영웅이 들어온 칸을 떠날 때 나옴
	private boolean appeared = false;

	public boolean sistersCame() {
		return appeared;
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch == Dungeon.hero && !appeared && ch.pos != ARRIVAL) {
			appeared = true;
			Moirai.comeForth( this );
		}
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		for (int tries = 0; tries < 200; tries++) {
			int cell = Random.Int( length() );
			if (passable[cell] && cell != ARRIVAL && Actor.findChar( cell ) == null) return cell;
		}
		return ARRIVAL;
	}

	private static final String RETURN_CELL = "return_cell";
	private static final String APPEARED = "appeared";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RETURN_CELL, returnCell );
		bundle.put( APPEARED, appeared );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		returnCell = bundle.getInt( RETURN_CELL );
		//이 기록이 없는 저장은 들어올 때부터 자매가 놓여 있던 때의 것
		appeared = !bundle.contains( APPEARED ) || bundle.getBoolean( APPEARED );
		//아직 나서지 않은 자매는 다음에 움직일 때 다시 나옴
		if (mobs.removeIf( m -> m instanceof Moirai && !((Moirai) m).started() )) appeared = false;
		//불러오면 시전이 취소되므로 예고 칸도 지움
		TargetedCell.cells.clear();
		for (Mob mob : mobs) {
			if (mob instanceof Moirai) ((Moirai) mob).restoreStrings( this );
		}
	}
}

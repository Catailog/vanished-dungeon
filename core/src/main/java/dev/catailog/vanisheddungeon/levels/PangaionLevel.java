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

import dev.catailog.vanisheddungeon.extras.Extras;
import com.watabou.noosa.Group;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.rooms.quest.MineEntrance;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PangaionLevel extends Level {

	public static final int BRANCH = 2;

	//살아있는 광산으로 내려가면 항상 새로 만듦. 한 판에 한 번만 내려가지만
	//디버그 메뉴로 영웅을 다시 보낼 수 있고, 판가이온이 사라진 옛 광산이
	//깨어 있는 광산 대신 로드될 수 있음
	public static void forgetOldMine() {
		Dungeon.generatedLevels.remove( Integer.valueOf( Dungeon.depth + 1000 * BRANCH ) );
	}

	private static final int SIZE = 33;
	public static final int MARGIN = 3;
	private static final int VEINS = 36;

	private static final int RING_RADIUS = 4;

	public boolean quartz;
	public static Boolean forcedQuartz = null;

	{
		color1 = 0x8c9b52;
		color2 = 0xb9d661;
	}

	@Override
	public int leafColor() {
		return quartz ? ColorMath.random( QuartzCavesLevel.LEAF_COLOR1, QuartzCavesLevel.LEAF_COLOR2 ) : super.leafColor();
	}

	@Override
	public String tilesTex() {
		return quartz ? Assets.Environment.TILES_PANGAION_QUARTZ_CAVES : Assets.Environment.TILES_PANGAION_CAVES;
	}

	@Override
	public String waterTex() {
		return quartz ? Assets.Environment.WATER_QUARTZ_CAVES : Assets.Environment.WATER_CAVES;
	}

	@Override
	public String featuresTex() {
		return quartz ? Assets.Environment.TERRAIN_FEATURES_PANGAION_QUARTZ_CAVES : Assets.Environment.TERRAIN_FEATURES_PANGAION_CAVES;
	}

	@Override
	public String raisedTerrainTex() {
		return quartz ? Assets.Environment.RAISED_TERRAIN_QUARTZ_CAVES : super.raisedTerrainTex();
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play( Assets.Music.CAVES_TENSE, true );
	}

	public int weakTerrain() {
		return Terrain.WALL_DECO;
	}

	@Override
	protected boolean build() {
		setSize( SIZE, SIZE );
		quartz = forcedQuartz != null ? forcedQuartz : Dungeon.quartzCaves();
		forcedQuartz = null;

		for (int i = 0; i < length(); i++) map[i] = Terrain.WALL;

		int centre = centre();
		int entrance = pointToCell( new Point( SIZE / 2, SIZE - MARGIN - 1 ) );
		for (int cell = 0; cell < length(); cell++) {
			if (inRing( cell )) map[cell] = Terrain.EMPTY;
		}
		for (int i : PathFinder.NEIGHBOURS8) map[entrance + i] = Terrain.EMPTY;

		int dig = entrance;
		while (dig / width() > centre / width()) {
			int next = Random.Int( 10 ) < 7 ? dig - width() : dig + (Random.Int( 2 ) == 0 ? -1 : 1);
			if (insideCarving( next )) dig = next;
			map[dig] = Terrain.EMPTY;
		}
		while (dig % width() != centre % width()) {
			dig += dig % width() < centre % width() ? 1 : -1;
			map[dig] = Terrain.EMPTY;
		}

		for (int placed = 0, tries = 0; placed < VEINS && tries < 2000; tries++) {
			int cell = Random.Int( length() );
			if (map[cell] == Terrain.WALL && insideCarving( cell ) && touchesOpen( cell )) {
				map[cell] = weakTerrain();
				placed++;
			}
		}

		map[entrance] = Terrain.ENTRANCE;
		customTiles.addAll( stairs( entrance ) );

		transitions.add( new LevelTransition( this,
				entrance,
				LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth,
				0,
				LevelTransition.Type.BRANCH_EXIT ) );
		return true;
	}

	public int centre() {
		return pointToCell( new Point( width() / 2, height() / 2 ) );
	}

	public boolean inRing( int cell ) {
		Point c = cellToPoint( centre() );
		Point p = cellToPoint( cell );
		int dx = p.x - c.x, dy = p.y - c.y;
		return dx * dx + dy * dy <= RING_RADIUS * RING_RADIUS && insideMap( cell );
	}

	public ArrayList<Integer> openOutsideRing() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (passable[cell] && !inRing( cell )) cells.add( cell );
		}
		return cells;
	}

	private static ArrayList<CustomTilemap> stairs( int entrance ) {
		return MineEntrance.exitTiles( new Stairs(), entrance, SIZE );
	}

	public static class Stairs extends MineEntrance.QuestExit {
		@Override
		protected boolean quartz() {
			return ((PangaionLevel) Dungeon.level).quartz;
		}

		@Override
		protected MineEntrance.ExitPlate plate() {
			return new StairsPlate();
		}
	}

	public static class StairsPlate extends MineEntrance.ExitPlate {
		@Override
		protected boolean quartz() {
			return ((PangaionLevel) Dungeon.level).quartz;
		}
	}

	public void buryStairs() {
		for (CustomTilemap t : customTiles.toArray( new CustomTilemap[0] )) {
			if (t instanceof Stairs || t instanceof StairsPlate) {
				((MineEntrance.MineTile) t).remove();
				customTiles.remove( t );
			}
		}
	}

	public void openUp( int heroPos ) {
		int centre = centre();
		for (int cell = 0; cell < length(); cell++) {
			if (inRing( cell )) clear( cell );
		}
		for (int cell : straightLine( heroPos, centre )) clear( cell );
		for (int cell : straightLine( centre, entrance() )) clear( cell );

		for (int i : PathFinder.NEIGHBOURS8) clear( entrance() + i );
		Level.set( entrance(), Terrain.ENTRANCE, this );
		boolean shown = false;
		for (CustomTilemap t : customTiles) shown |= t instanceof Stairs;
		if (!shown) {
			for (CustomTilemap vis : stairs( entrance() )) {
				customTiles.add( vis );
				GameScene.add( vis, false );
			}
		}
	}

	private void clear( int cell ) {
		if (solid[cell] && insideMap( cell )) {
			Level.set( cell, Terrain.EMPTY, this );
		}
	}

	private ArrayList<Integer> straightLine( int from, int to ) {
		ArrayList<Integer> cells = new ArrayList<>();
		Point a = cellToPoint( from ), b = cellToPoint( to );
		int steps = Math.max( Math.abs( b.x - a.x ), Math.abs( b.y - a.y ) );
		for (int i = 0; i <= steps; i++) {
			int x = a.x + Math.round( (b.x - a.x) * i / (float) Math.max( 1, steps ) );
			int y = a.y + Math.round( (b.y - a.y) * i / (float) Math.max( 1, steps ) );
			cells.add( pointToCell( new Point( x, y ) ) );
		}
		return cells;
	}

	public boolean insideCarving( int cell ) {
		int x = cell % width();
		int y = cell / width();
		return x >= MARGIN && y >= MARGIN && x < width() - MARGIN && y < height() - MARGIN;
	}

	private boolean touchesOpen( int cell ) {
		for (int i : PathFinder.NEIGHBOURS4) {
			if (map[cell + i] == Terrain.EMPTY) return true;
		}
		return false;
	}

	public static int besideEntrance( Level caves ) {
		LevelTransition way = caves.getTransition( LevelTransition.Type.BRANCH_EXIT );
		if (way != null) {
			for (int i : PathFinder.NEIGHBOURS8) {
				int cell = way.cell() + i;
				if (caves.passable[cell] && caves.findMob( cell ) == null) return cell;
			}
		}
		int cell = caves.randomRespawnCell( null );
		return cell >= 0 ? cell : caves.entrance();
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		Pangaion boss = new Pangaion();
		//광산 본체는 몸이 없음. 아무도 보거나 닿을 수 없는 구석 바위 안에 있음
		boss.pos = 0;
		mobs.add( boss );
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
		//싸우는 동안에는 계단이 바위에 묻혀 있어, 자리가 없어도 계단 칸을 줄 수 없다
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) cells.add( cell );
		return randomFreeCell( cells, ch );
	}

	@Override
	public boolean allowsMining() {
		return true;
	}

	@Override
	public boolean rockGivesWay() {
		return !Pangaion.asleep();
	}

	@Override
	public boolean veinsYieldOre() {
		return false;
	}

	@Override
	public boolean invalidHeroPos( int tile ) {
		return false;
	}

	@Override
	protected Class<?> textClass() {
		return quartz ? QuartzCavesLevel.class : CavesLevel.class;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WALL:
				return Messages.get( PangaionLevel.class, "wall_name" );
			case Terrain.WALL_DECO:
				return quartz ? super.tileName( tile ) : Messages.get( PangaionLevel.class, "vein_name" );
			case Terrain.MINE_CRYSTAL:
				return quartz ? Messages.get( PangaionLevel.class, "quartz_spike_name" ) : Messages.get( MiningLevel.class, "crystal_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WALL:
				return Messages.get( PangaionLevel.class, "wall_desc" );
			case Terrain.WALL_DECO:
				return Messages.get( PangaionLevel.class, quartz ? "quartz_vein_desc" : "vein_desc" );
			case Terrain.MINE_CRYSTAL:
				return Messages.get( PangaionLevel.class, quartz ? "quartz_spike_desc" : "crystal_desc" );
			default:
				return super.tileDesc( tile );
		}
	}

	private static final String QUARTZ = "quartz";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( QUARTZ, quartz );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		quartz = bundle.getBoolean( QUARTZ );
		MineEntrance.layOldExitPlates( this );
	}

	@Override
	protected boolean quartzRegion() {
		return quartz;
	}

	@Override
	public Group addVisualsOverWalls() {
		Group visuals = super.addVisualsOverWalls();
		if (Extras.dungeonEffects()) CavesLevel.addCavesVisuals( this, visuals, true );
		return visuals;
	}
}

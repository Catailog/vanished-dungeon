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
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.rooms.quest.MineEntrance;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class PangaionLevel extends Level {

	public static final int BRANCH = 2;

	private static final int SIZE = 33;
	public static final int MARGIN = 3;
	private static final int TUNNEL_WALKERS = 4;
	private static final int TUNNEL_STEPS = 70;
	private static final int VEINS = 36;

	public boolean quartz;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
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
	public void playLevelMusic() {
		Music.INSTANCE.play( Assets.Music.CAVES_TENSE, true );
	}

	public int weakTerrain() {
		return quartz ? Terrain.MINE_CRYSTAL : Terrain.WALL_DECO;
	}

	@Override
	protected boolean build() {
		setSize( SIZE, SIZE );
		quartz = Dungeon.quartzCaves();

		for (int i = 0; i < length(); i++) map[i] = Terrain.WALL;

		int entrance = pointToCell( new Point( SIZE / 2, SIZE - MARGIN - 1 ) );
		for (int i : PathFinder.NEIGHBOURS8) map[entrance + i] = Terrain.EMPTY;

		for (int w = 0; w < TUNNEL_WALKERS; w++) {
			int cell = entrance;
			for (int step = 0; step < TUNNEL_STEPS; step++) {
				int next = cell + PathFinder.NEIGHBOURS4[Random.Int( 4 )];
				if (!insideCarving( next )) continue;
				cell = next;
				map[cell] = Terrain.EMPTY;
			}
		}

		for (int placed = 0, tries = 0; placed < VEINS && tries < 2000; tries++) {
			int cell = Random.Int( length() );
			if (map[cell] == Terrain.WALL && insideCarving( cell ) && touchesOpen( cell )) {
				map[cell] = weakTerrain();
				placed++;
			}
		}

		map[entrance] = Terrain.ENTRANCE;
		MineEntrance.QuestExit vis = new MineEntrance.QuestExit();
		vis.pos( entrance % width() - 1, entrance / width() - 1 );
		customTiles.add( vis );

		transitions.add( new LevelTransition( this,
				entrance,
				LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth,
				0,
				LevelTransition.Type.BRANCH_EXIT ) );
		return true;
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

	public boolean protectedCell( int cell ) {
		return distance( cell, entrance() ) <= 1;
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
		for (int tries = 0; tries < 200; tries++) {
			int cell = Random.Int( length() );
			if (passable[cell] && Actor.findChar( cell ) == null) return cell;
		}
		return entrance();
	}

	@Override
	public boolean allowsMining() {
		return true;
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
				return Messages.get( PangaionLevel.class, "vein_name" );
			case Terrain.MINE_CRYSTAL:
				return Messages.get( MiningLevel.class, "crystal_name" );
			case Terrain.MINE_BOULDER:
				return Messages.get( MiningLevel.class, "boulder_name" );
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
				return Messages.get( PangaionLevel.class, "vein_desc" );
			case Terrain.MINE_CRYSTAL:
				return Messages.get( PangaionLevel.class, "crystal_desc" );
			case Terrain.MINE_BOULDER:
				return Messages.get( MiningLevel.class, "boulder_desc" );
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
	}
}

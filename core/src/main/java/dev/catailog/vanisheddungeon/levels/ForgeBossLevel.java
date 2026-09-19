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
import dev.catailog.vanisheddungeon.Bones;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.RoyalBlacksmith;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class ForgeBossLevel extends Level {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;

		viewDistance = 12;
	}

	private static final int WIDTH  = 17;
	private static final int HEIGHT = 30;

	private static final int CX = 8;

	private static final Point ENTRANCE_POINT = new Point( CX, 2 );
	private static final Point EXIT_POINT     = new Point( CX, HEIGHT - 3 );

	private static final Rect ARENA = new Rect( 0, 6, WIDTH, 23 );

	private static final Point ENTRY_DOOR = new Point( CX, ARENA.top );
	private static final Point EXIT_DOOR  = new Point( CX, ARENA.bottom - 1 );

	public static final int anvil;

	static {
		Point c = ARENA.center();
		anvil = c.x + c.y * WIDTH;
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
		if (locked) {
			Music.INSTANCE.play( Assets.Music.CITY_BOSS, true );
		} else {
			Music.INSTANCE.playTracks( CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false );
		}
	}

	private void fillOctagon( Rect rect, int margin, int chamfer, int value ) {
		int left = rect.left + margin, top = rect.top + margin;
		int w = rect.width() - 2*margin, h = rect.height() - 2*margin;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				if (x + y < chamfer) continue;
				if ((w-1-x) + y < chamfer) continue;
				if (x + (h-1-y) < chamfer) continue;
				if ((w-1-x) + (h-1-y) < chamfer) continue;
				Painter.set( this, left+x, top+y, value );
			}
		}
	}

	@Override
	protected boolean build() {
		setSize( WIDTH, HEIGHT );

		Painter.fill( this, 0, 0, WIDTH, HEIGHT, Terrain.WALL );

		Painter.fill( this, CX-1, 0, 3, ARENA.top, Terrain.EMPTY );
		Painter.set( this, ENTRANCE_POINT, Terrain.ENTRANCE );
		transitions.add( new LevelTransition( this, pointToCell( ENTRANCE_POINT ), LevelTransition.Type.REGULAR_ENTRANCE ) );

		Painter.fill( this, CX-1, ARENA.bottom, 3, HEIGHT - ARENA.bottom, Terrain.EMPTY );
		Painter.set( this, EXIT_POINT, Terrain.EXIT );
		transitions.add( new LevelTransition( this, pointToCell( EXIT_POINT ), LevelTransition.Type.REGULAR_EXIT ) );

		fillOctagon( ARENA, 1, 4, Terrain.EMPTY );

		Point c = ARENA.center();
		Painter.set( this, c.x-3, c.y-3, Terrain.STATUE );
		Painter.set( this, c.x+3, c.y-3, Terrain.STATUE );
		Painter.set( this, c.x-3, c.y+3, Terrain.STATUE );
		Painter.set( this, c.x+3, c.y+3, Terrain.STATUE );

		Painter.set( this, ENTRY_DOOR, Terrain.DOOR );
		Painter.set( this, EXIT_DOOR, Terrain.DOOR );

		return true;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
		ArrayList<Item> bonesItems = Bones.get();
		if (bonesItems != null) {
			int pos = pointToCell( new Point( ENTRANCE_POINT.x, ENTRANCE_POINT.y + 1 ) );
			for (Item i : bonesItems) {
				drop( i, pos ).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		int entrance = entrance();
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = entrance + i;
			if (passable[cell] && Actor.findChar( cell ) == null) {
				return cell;
			}
		}
		return -1;
	}

	//영웅이 아레나 벽 고리를 실제로 넘은 뒤에 true. 문 칸 자체는 안 침
	//ElementalBossLevel.roomOf()와 같은 이유
	private boolean insideArena( int cell ) {
		Point p = cellToPoint( cell );
		return p.x > ARENA.left && p.x < ARENA.right - 1 && p.y > ARENA.top && p.y < ARENA.bottom - 1;
	}

	public ArrayList<Integer> arenaInteriorCells() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int y = ARENA.top + 1; y < ARENA.bottom - 1; y++) {
			for (int x = ARENA.left + 1; x < ARENA.right - 1; x++) {
				int cell = x + width() * y;
				if (passable[cell]) cells.add( cell );
			}
		}
		return cells;
	}

	private boolean fightTriggered = false;
	private boolean fighting = false;
	private boolean warned = false;

	public boolean fighting() {
		return fighting;
	}

	@Override
	public void occupyCell( Char ch ) {
		if (ch == Dungeon.hero) {
			if (!warned) {
				warned = true;
				GLog.w( Messages.get(ForgeBossLevel.class, "weapon_warning") );
			}
			if (!fightTriggered && insideArena( ch.pos )) {
				startFight();
			}
		}
		super.occupyCell( ch );
	}

	private void startFight() {
		fightTriggered = true;
		fighting = true;
		seal();
		Statistics.qualifiedForBossChallengeBadge = true;
		transitions.clear();
		set( pointToCell( ENTRY_DOOR ), Terrain.WALL );
		set( pointToCell( EXIT_DOOR ), Terrain.WALL );

		forgetOutsideArena();

		RoyalBlacksmith boss = new RoyalBlacksmith();
		boss.state = boss.WANDERING;
		boss.pos = anvil;
		GameScene.add( boss );
		boss.beckon( Dungeon.hero.pos );
		boss.notice();

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( Assets.Music.CITY_BOSS, true );
			}
		} );
	}

	private void forgetOutsideArena() {
		buildFlagMaps();
		cleanWalls();
		BArray.setFalse( visited );
		BArray.setFalse( mapped );
		GameScene.resetMap();
		Dungeon.observe();
	}

	@Override
	public void unseal() {
		super.unseal();

		fighting = false;

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut( 5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				} );
			}
		} );

		set( pointToCell( ENTRY_DOOR ), Terrain.DOOR );
		set( pointToCell( EXIT_DOOR ), Terrain.DOOR );
		forgetOutsideArena();

		transitions.add( new LevelTransition( this, pointToCell( ENTRANCE_POINT ), LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, pointToCell( EXIT_POINT ), LevelTransition.Type.REGULAR_EXIT ) );
	}

	private static final String FIGHT_TRIGGERED = "fight_triggered";
	private static final String FIGHTING = "fighting";
	private static final String WARNED = "warned";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FIGHT_TRIGGERED, fightTriggered );
		bundle.put( FIGHTING, fighting );
		bundle.put( WARNED, warned );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		fightTriggered = bundle.getBoolean( FIGHT_TRIGGERED );
		fighting = bundle.getBoolean( FIGHTING );
		warned = bundle.getBoolean( WARNED );
	}
}

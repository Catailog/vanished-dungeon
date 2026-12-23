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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ImpShopRoom;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;

import java.util.ArrayList;

//입구 복도, 팔각형 아레나, 임프 상점이 있는 출구 홀로 이루어진 20층 보스층
public abstract class ArenaHallBossLevel extends Level implements ImpShopLevel {

	{
		viewDistance = 12;
	}

	protected static final int WIDTH  = 17;
	protected static final int HEIGHT = 38;

	protected static final int CX = 8;

	private static final Point ENTRANCE_POINT = new Point( CX, 2 );
	private static final Point EXIT_POINT     = new Point( CX, HEIGHT - 2 );

	private static final int HALL_WIDTH = 7;

	protected static final Rect ARENA = new Rect( 0, 6, WIDTH, 23 );

	protected static final Point ENTRY_DOOR = new Point( CX, ARENA.top );
	private static final Point EXIT_DOOR  = new Point( CX, ARENA.bottom - 1 );

	@Override
	public void playLevelMusic() {
		if (locked) {
			Music.INSTANCE.play( Assets.Music.CITY_BOSS, true );
		} else {
			Music.INSTANCE.playTracks( CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false );
		}
	}

	protected void fillOctagon( Rect rect, int margin, int chamfer, int value ) {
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

	protected void paintArena() {
		fillOctagon( ARENA, 1, 4, Terrain.EMPTY );
	}

	@Override
	protected boolean build() {
		setSize( WIDTH, HEIGHT );

		Painter.fill( this, 0, 0, WIDTH, HEIGHT, Terrain.WALL );

		//입구 복도. 맵 위쪽 끝에서 1칸 띄워서, 복도 끝이 0행에서 바로 끝나지 않고 진짜 벽 칸으로 막히게 함
		//ElementalBossLevel의 입구 공간도 같음
		Painter.fill( this, CX-1, 1, 3, ARENA.top-1, Terrain.EMPTY );
		Painter.set( this, ENTRANCE_POINT, Terrain.ENTRANCE );
		transitions.add( new LevelTransition( this, pointToCell( ENTRANCE_POINT ), LevelTransition.Type.REGULAR_ENTRANCE ) );

		//출구 홀. 아래쪽 끝에서 마찬가지로 1칸 띄움. 출구는 상점보다 몇 행 아래에 있어서
		//상점이 아래로 커져도, 상점이 아래로 밀어낸 아이템(ImpShopRoom.placeItems())도 출구에 닿지 않음
		Painter.fill( this, CX - HALL_WIDTH/2, ARENA.bottom, HALL_WIDTH, HEIGHT - ARENA.bottom - 1, Terrain.EMPTY );
		Painter.set( this, EXIT_POINT, Terrain.EXIT );
		transitions.add( new LevelTransition( this, pointToCell( EXIT_POINT ), LevelTransition.Type.REGULAR_EXIT ) );

		impShop = new ImpShopRoom();
		impShop.set( CX - HALL_WIDTH/2 - 1, ARENA.bottom + 1, CX + HALL_WIDTH/2 + 1, ARENA.bottom + 9 );
		Painter.set( this, impShop.center(), Terrain.PEDESTAL );
		Painter.set( this, impShop.left+2, impShop.top, Terrain.STATUE );
		Painter.set( this, impShop.left+6, impShop.top, Terrain.STATUE );
		impShop.paint( this );

		paintArena();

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
		if (fighting) return randomFreeCell( arenaInteriorCells(), ch );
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
	protected boolean insideArena( int cell ) {
		Point p = cellToPoint( cell );
		return p.x > ARENA.left && p.x < ARENA.right - 1 && p.y > ARENA.top && p.y < ARENA.bottom - 1;
	}

	public int arenaCentre() {
		return pointToCell( ARENA.center() );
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

	protected boolean fightTriggered = false;
	private boolean fighting = false;

	public boolean fighting() {
		return fighting;
	}

	protected void closeArena() {
		fightTriggered = true;
		fighting = true;
		seal();
		transitions.clear();
		int door = pointToCell( ENTRY_DOOR );
		set( door, Terrain.WALL );
		set( pointToCell( EXIT_DOOR ), Terrain.WALL );

		Mob.holdAllies( this, door );
		Mob.restoreAllies( this, Dungeon.hero.pos, door );

		forgetMap();
	}

	protected void playBossMusic() {
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( Assets.Music.CITY_BOSS, true );
			}
		} );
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
		restoreMap();

		transitions.add( new LevelTransition( this, pointToCell( ENTRANCE_POINT ), LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, pointToCell( EXIT_POINT ), LevelTransition.Type.REGULAR_EXIT ) );

		if (impShop != null && Imp.Quest.opensShop()) {
			impShop.spawnShop( this );
		}
		Dungeon.observe();
	}

	private ImpShopRoom impShop;

	@Override
	public ImpShopRoom impShop() {
		return impShop;
	}

	private boolean bossDefeated() {
		return fightTriggered && !fighting;
	}

	private static final String FIGHT_TRIGGERED = "fight_triggered";
	private static final String FIGHTING = "fighting";
	private static final String IMP_SHOP = "imp_shop";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FIGHT_TRIGGERED, fightTriggered );
		bundle.put( FIGHTING, fighting );
		if (impShop != null) bundle.put( IMP_SHOP, impShop );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		fightTriggered = bundle.getBoolean( FIGHT_TRIGGERED );
		fighting = bundle.getBoolean( FIGHTING );
		impShop = bundle.contains( IMP_SHOP ) ? (ImpShopRoom) bundle.get( IMP_SHOP ) : null;
		if (impShop != null && bossDefeated() && Imp.Quest.opensShop() && !impShop.shopSpawned()) {
			impShop.spawnShop( this );
		}
	}
}

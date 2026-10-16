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
import dev.catailog.vanisheddungeon.actors.mobs.ForgeAnvil;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.RoyalBlacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ImpShopRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class ForgeBossLevel extends Level implements ImpShopLevel {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;

		viewDistance = 12;
	}

	private static final int WIDTH  = 17;
	private static final int HEIGHT = 38;

	private static final int CX = 8;

	private static final Point ENTRANCE_POINT = new Point( CX, 2 );
	private static final Point EXIT_POINT     = new Point( CX, HEIGHT - 2 );

	private static final int HALL_WIDTH = 7;

	private static final Rect ARENA = new Rect( 0, 6, WIDTH, 23 );

	private static final Point ENTRY_DOOR = new Point( CX, ARENA.top );
	private static final Point EXIT_DOOR  = new Point( CX, ARENA.bottom - 1 );

	public static final int anvil;

	public static final int anvilGuardPos;

	static {
		Point c = ARENA.center();
		anvil = c.x + c.y * WIDTH;
		anvilGuardPos = anvil + WIDTH;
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

		fillOctagon( ARENA, 1, 4, Terrain.EMPTY );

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

	//입장 확인창이 이미 열려 있거나 렌더 스레드에서 만들어지는 중일 때 다시 띄우지 않게 막음
	//저장 안 함. 로드 후 확인창이 하나 더 뜨는 건 무해하지만, 확인창 도중 저장해서 영원히 막히면 곤란함
	private boolean entryPromptShown = false;

	public boolean fighting() {
		return fighting;
	}

	@Override
	public void occupyCell( Char ch ) {
		if (ch == Dungeon.hero && !fightTriggered && !entryPromptShown && insideArena( ch.pos )) {
			entryPromptShown = true;
			final int returnCell = pointToCell( ENTRY_DOOR );
			//occupyCell은 액터 스레드에서 돌지만(Char.move -> Hero.move) 창을 만들면 텍스트를 측정하고 그건 렌더 스레드가 필요함
			//여기서 직접 만들면 영웅이 문을 지나는 순간 "Text measured from the actor thread!"로 크래시
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					GameScene.show( new WndOptions(
							Icons.get( Icons.WARNING ),
							Messages.get( ForgeBossLevel.class, "title" ),
							Messages.get( ForgeBossLevel.class, "weapon_warning" ),
							Messages.get( ForgeBossLevel.class, "enter_yes" ),
							Messages.get( ForgeBossLevel.class, "enter_no" ) ){
						@Override
						protected void onSelect( int index ) {
							entryPromptShown = false;
							if (index == 0) {
								startFight();
							} else {
								ScrollOfTeleportation.appear( Dungeon.hero, returnCell );
							}
						}
					} );
				}
			} );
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

		forgetMap();

		ForgeAnvil forgeAnvil = new ForgeAnvil();
		forgeAnvil.pos = anvil;
		GameScene.add( forgeAnvil );

		RoyalBlacksmith boss = new RoyalBlacksmith();
		boss.state = boss.HUNTING;
		boss.pos = anvilGuardPos;
		GameScene.add( boss );
		forgeAnvil.source( boss );
		boss.notice();

		//이 메서드 전체가 확인창 버튼 클릭에서 돌아서 액터 스레드의 일반 턴 주기 밖임
		//Hero.visibleEnemies()는 원래 턴마다 한 번만 갱신되는 캐시라
		//이걸 안 하면 영웅이 실제로 다시 움직일 때까지 위험 표시가 비어 있음
		Dungeon.hero.checkVisibleMobs();

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( Assets.Music.CITY_BOSS, true );
			}
		} );
	}

	//모루는 자체 사망이 없음(체력은 겉보기용, ForgeAnvil.damage() 확인)
	//전투가 끝났을 때(unseal())와 보스가 최종 형태에 들어선 순간 둘 다 씀
	//후자는 모루가 영영 사라짐(RoyalBlacksmith.enterFinalForm())
	//DwarfKing.die()가 남은 소환물을 치우는 것과 같은 방식
	public void destroyAnvil() {
		Bestiary.skipCountingEncounters = true;
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
			if (m instanceof ForgeAnvil) {
				m.die( null );
			}
		}
		Bestiary.skipCountingEncounters = false;
	}

	@Override
	public void unseal() {
		super.unseal();

		fighting = false;
		destroyAnvil();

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

		if (impShop != null && Imp.Quest.isCompleted()) {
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
		if (impShop != null && bossDefeated() && Imp.Quest.isCompleted() && !impShop.shopSpawned()) {
			impShop.spawnShop( this );
		}
	}
}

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
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.CityPainter;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ImpShopRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.HashSet;

public class CityBossLevel extends Level implements ImpShopLevel {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
	}

	private static int WIDTH = 15;
	private static int HEIGHT = 48;

	private static final Rect entry = new Rect(1, 37, 14, 48);
	private static final Rect arena = new Rect(1, 25, 14, 38);
	private static final Rect end = new Rect(0, 0, 15, 22);

	private static final int bottomDoor = 7 + (arena.bottom-1)*15;
	private static final int topDoor = 7 + arena.top*15;

	public static final int throne;
	private static final int[] pedestals = new int[4];

	static {
		Point c = arena.center();
		throne = c.x + (c.y) * WIDTH;
		pedestals[0] = c.x-3 + (c.y-3) * WIDTH;
		pedestals[1] = c.x+3 + (c.y-3) * WIDTH;
		pedestals[2] = c.x+3 + (c.y+3) * WIDTH;
		pedestals[3] = c.x-3 + (c.y+3) * WIDTH;
	}

	private ImpShopRoom impShop;

	@Override
	protected Class<?> textClass() {
		return CityLevel.class;
	}

	@Override
	public void playLevelMusic() {
		if (locked){
			if (BossHealthBar.isBleeding()){
				Music.INSTANCE.play(Assets.Music.CITY_BOSS_FINALE, true);
			} else {
				Music.INSTANCE.play(Assets.Music.CITY_BOSS, true);
			}
		//if top door isn't unlocked
		} else if (map[topDoor] == Terrain.LOCKED_DOOR){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	protected boolean breaksDespiteBoss( int cell ) {
		return true;
	}

	//옥좌 석상은 두 칸이 한 석상이라 함께 부서진다
	@Override
	public void shatter( int cell ) {
		super.shatter( cell );
		if (cell < width() * 22 || cell >= width() * 32) return;
		for (int side : new int[]{ -1, 1 }) {
			if (map[cell + side] == Terrain.STATUE && breakable( cell + side )) shatter( cell + side );
		}
	}

	//경기장과 입구 길의 카펫은 덧그림이 그린다. 물은 카펫 위에 고이고 마르면 카펫이 돌아온다
	@Override
	public boolean carpetFloor( int cell ) {
		return map[cell] == Terrain.CUSTOM_DECO_EMPTY && cell >= width() * 22;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	private static final String IMP_SHOP = "imp_shop";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( IMP_SHOP, impShop );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		impShop = (ImpShopRoom) bundle.get( IMP_SHOP );
		if (map[topDoor] != Terrain.LOCKED_DOOR && Imp.Quest.opensShop() && !impShop.shopSpawned()){
			impShop.spawnShop(this);
		}
	}

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);

		//entrance room
		Painter.fill(this, entry, Terrain.WALL);
		Painter.fill(this, entry, 1, Terrain.BOOKSHELF);
		Painter.fill(this, entry, 2, Terrain.EMPTY);

		Painter.fill(this, entry.left+3, entry.top+3, 1, 5, Terrain.BOOKSHELF);
		Painter.fill(this, entry.right-4, entry.top+3, 1, 5, Terrain.BOOKSHELF);

		Painter.set(this, entry.left+5, entry.top+1, Terrain.REGION_DECO);
		Painter.set(this, entry.left+7, entry.top+1, Terrain.REGION_DECO);

		Point c = entry.center();

		Painter.fill(this, c.x-1, c.y-2, 3, 1, Terrain.STATUE);
		Painter.fill(this, c.x-1, c.y, 3, 1, Terrain.STATUE);
		Painter.fill(this, c.x-1, c.y+2, 3, 1, Terrain.STATUE);
		Painter.fill(this, c.x, entry.top+1, 1, 6, Terrain.CUSTOM_DECO_EMPTY);

		Painter.set(this, c.x, entry.top, Terrain.DOOR);

		int entrance = c.x + (c.y+2)*width();
		Painter.set(this, entrance, Terrain.ENTRANCE);
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));

		//DK's throne room
		Painter.fillDiamond(this, arena, 1, Terrain.EMPTY);

		Painter.fill(this, arena, 5, Terrain.CUSTOM_DECO_EMPTY);
		Painter.fill(this, arena, 6, Terrain.CUSTOM_DECO);

		c = arena.center();
		Painter.set(this, c.x-3, c.y, Terrain.STATUE);
		Painter.set(this, c.x-4, c.y, Terrain.STATUE);
		Painter.set(this, c.x+3, c.y, Terrain.STATUE);
		Painter.set(this, c.x+4, c.y, Terrain.STATUE);

		Painter.set(this, pedestals[0], Terrain.PEDESTAL);
		Painter.set(this, pedestals[1], Terrain.PEDESTAL);
		Painter.set(this, pedestals[2], Terrain.PEDESTAL);
		Painter.set(this, pedestals[3], Terrain.PEDESTAL);

		Painter.fill(this, c.x, c.y+2, 1, 4, Terrain.CUSTOM_DECO_EMPTY);

		Painter.set(this, c.x, arena.top, Terrain.LOCKED_DOOR);

		//exit hallway
		Painter.fill(this, end, Terrain.CHASM);
		Painter.fill(this, end.left+4, end.top+5, 7, 18, Terrain.EMPTY);
		Painter.fill(this, end.left+4, end.top+5, 7, 4, Terrain.EXIT);

		int exitCell = end.left+7 + (end.top+8)*width();
		LevelTransition exit = new LevelTransition(this, exitCell, LevelTransition.Type.REGULAR_EXIT);
		exit.set(end.left+4, end.top+4, end.left+4+6, end.top+4+4);
		transitions.add(exit);

		impShop = new ImpShopRoom();
		impShop.set(end.left+3, end.top+12, end.left+11, end.top+20);
		Painter.set(this, impShop.center(), Terrain.PEDESTAL);

		Painter.set(this, impShop.left+2, impShop.top, Terrain.STATUE);
		Painter.set(this, impShop.left+6, impShop.top, Terrain.STATUE);

		Painter.fill(this, end.left+5, end.bottom+1, 5, 1, Terrain.EMPTY);
		Painter.fill(this, end.left+6, end.bottom+2, 3, 1, Terrain.EMPTY);

		impShop.paint(this);
		new CityPainter().paint(this, null);

		//pillars last, no deco on these
		Painter.fill(this, end.left+1, end.top+2, 2, 2, Terrain.WALL);
		Painter.fill(this, end.left+1, end.top+7, 2, 2, Terrain.WALL);
		Painter.fill(this, end.left+1, end.top+12, 2, 2, Terrain.WALL);
		Painter.fill(this, end.left+1, end.top+17, 2, 2, Terrain.WALL);

		Painter.fill(this, end.right-3, end.top+2, 2, 2, Terrain.WALL);
		Painter.fill(this, end.right-3, end.top+7, 2, 2, Terrain.WALL);
		Painter.fill(this, end.right-3, end.top+12, 2, 2, Terrain.WALL);
		Painter.fill(this, end.right-3, end.top+17, 2, 2, Terrain.WALL);

		CustomTilemap customVisuals = new CustomGroundVisuals();
		customVisuals.setRect(0, 0, width(), height());
		customTiles.add(customVisuals);

		customVisuals = new CustomTerrainVisuals();
		customVisuals.setRect(0, 0, width(), height());
		customTerrain.add(customVisuals);

		customVisuals = new CustomWallVisuals();
		customVisuals.setRect(0, 0, width(), height());
		customWalls.add(customVisuals);

		return true;
	}

	//returns a random pedestal that doesn't already have a summon inbound on it
	public int getSummoningPos(){
		Mob king = getKing();
		HashSet<DwarfKing.Summoning> summons = king.buffs(DwarfKing.Summoning.class);
		ArrayList<Integer> positions = new ArrayList<>();
		for (int pedestal : pedestals) {
			boolean clear = true;
			for (DwarfKing.Summoning s : summons) {
				if (s.getPos() == pedestal) {
					clear = false;
					break;
				}
			}
			if (clear) {
				positions.add(pedestal);
			}
		}
		if (positions.isEmpty()){
			return -1;
		} else {
			return Random.element(positions);
		}
	}

	private Mob getKing(){
		for (Mob m : mobs){
			if (m instanceof DwarfKing) return m;
		}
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
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = randomRespawnCell(null);
				} while (pos == entrance());
				for (Item i : bonesItems) {
					drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();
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
	public boolean invalidHeroPos(int tile) {
		//hero cannot be above top door if it is locked
		if (map[topDoor] == Terrain.LOCKED_DOOR && tile <= topDoor){
			return true;
		}
		return super.invalidHeroPos(tile);
	}

	@Override
	public void occupyCell( Char ch ) {
		if (map[bottomDoor] != Terrain.LOCKED_DOOR && map[topDoor] == Terrain.LOCKED_DOOR
				&& ch.pos < bottomDoor && ch == Dungeon.hero) {
			seal();
		}

		super.occupyCell( ch );
	}

	@Override
	public void seal() {
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = true;

		//moves intelligent allies with the hero, preferring closer pos to entrance door
		int doorPos = pointToCell(new Point(arena.left + arena.width()/2, arena.bottom));
		Mob.holdAllies(this, doorPos);
		Mob.restoreAllies(this, Dungeon.hero.pos, doorPos);

		DwarfKing boss = new DwarfKing();
		boss.state = boss.WANDERING;
		boss.pos = pointToCell(arena.center());
		GameScene.add( boss );
		boss.beckon(Dungeon.hero.pos);

		if (heroFOV[boss.pos]) {
			boss.notice();
			boss.sprite.alpha( 0 );
			boss.sprite.parent.add( new AlphaTweener( boss.sprite, 1, 0.1f ) );
		}

		set( bottomDoor, Terrain.LOCKED_DOOR );
		GameScene.updateMap( bottomDoor );
		Dungeon.observe();

		Heap h = heaps.get(bottomDoor);
		if (h != null){
			for (Item i : h.items){
				drop(i, bottomDoor-width()).sprite.drop(bottomDoor);
			}
			h.destroy();
		}

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CITY_BOSS, true);
			}
		});
	}

	@Override
	public void unseal() {
		super.unseal();

		set( bottomDoor, Terrain.DOOR );
		GameScene.updateMap( bottomDoor );

		set( topDoor, Terrain.DOOR );
		GameScene.updateMap( topDoor );

		if (Imp.Quest.opensShop()) {
			impShop.spawnShop(this);
		}
		Dungeon.observe();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				});
			}
		});
	}

	@Override
	public ImpShopRoom impShop() {
		return impShop;
	}

	@Override
	public Group addVisuals( ) {
		super.addVisuals();
		CityLevel.addCityVisuals(this, visuals);
		return visuals;
	}

	@Override
	public Group addWallVisuals() {
		super.addWallVisuals();
		CityLevel.addCityWallVisuals( this, wallVisuals );
		return wallVisuals;
	}

	public static class CustomGroundVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.CITY_BOSS;
			tileW = 15;
			tileH = 48;
		}

		private static final int STAIR_ROWS = 7;

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];

			int[] map = level.map;

			int stairsTop = -1;

			//upper part of the level, mostly demon halls tiles
			for (int i = tileW; i < tileW*22; i++){

				if (map[i] == Terrain.EXIT && stairsTop == -1){
					stairsTop = i;
				}

				//pillars
				if (map[i] == Terrain.WALL && map[i-tileW] == Terrain.CHASM){
					data[i] = 13*8 + 6;
					data[++i] = 13*8 + 7;
				} else if (map[i] == Terrain.WALL && map[i-tileW] == Terrain.WALL){
					data[i] = 14*8 + 6;
					data[++i] = 14*8 + 7;
				} else if (i > tileW && map[i] == Terrain.CHASM && map[i-tileW] == Terrain.WALL) {
					data[i] = 15*8 + 6;
					data[++i] = 15*8 + 7;

				//imp's pedestal
				} else if (map[i] == Terrain.PEDESTAL) {
					data[i] = 12*8 + 5;

				//skull piles
				} else if (map[i] == Terrain.STATUE) {
					data[i] = 15*8 + 5;

				//ground tiles
				} else if (hallsFloor( map[i] )){

					//final ground stiching with city tiles
					if (i/tileW == 21){
						data[i] = 11*8 + 0;
						data[++i] = 11*8 + 1;
						data[++i] = 11*8 + 2;
						data[++i] = 11*8 + 3;
						data[++i] = 11*8 + 4;
						data[++i] = 11*8 + 5;
						data[++i] = 11*8 + 6;
					} else {
						data[i] = hallsGround( map, i );
					}

					//otherwise no tile here
				} else {
					data[i] = -1;
				}
			}

			//custom for stairs
			for (int i = 0; i < STAIR_ROWS; i++){
				for (int j = 0; j < 7; j++){
					data[stairsTop+j] = (i+4)*8 + j;
				}
				stairsTop += tileW;
			}

			//lower part: statues, pedestals, and carpets
			for (int i = tileW*22; i < tileW * tileH; i++){

				//pedestal spawners
				if (map[i] == Terrain.PEDESTAL){
					data[i] = 13*8 + 4;

				//statues
				} else if (map[i] == Terrain.STATUE) {

					//throne statues
					if (i < tileW*32){
						//facing left
						if (i%tileW > 7) {
							data[i] = 10 * 8 + 7;

							i++;
							data[i] = 11 * 8 + 7;

						} else {
							data[i] = 8 * 8 + 7;
							i++;
							data[i] = 9 * 8 + 7;
						}
					} else {

						//regular statues facing left
						if (i % tileW > 7) {
							data[i] = 15 * 8 + 4;
						} else {
							data[i] = -1;
						}

					}

				//carpet tiles, uses both terrain types for compatibility with pre-v4.0 saves
				} else if (map[i] == Terrain.CUSTOM_DECO_EMPTY || map[i] == Terrain.EMPTY_SP) {
					//top row of DK's throne
					if ((map[i + 1] == Terrain.CUSTOM_DECO_EMPTY && map[i + tileW] == Terrain.CUSTOM_DECO_EMPTY)
						|| (map[i + 1] == Terrain.EMPTY_SP && map[i + tileW] == Terrain.EMPTY_SP)) {
						data[i] = 13 * 8 + 1;
						data[++i] = 13 * 8 + 2;
						data[++i] = 13 * 8 + 3;

					//mid row of DK's throne
					}else if (map[i + 1] == Terrain.CUSTOM_DECO) {
						data[i] = 14 * 8 + 1;
						data[++i] = 14 * 8 + 2;
						data[++i] = 14 * 8 + 3;

					//bottom row of DK's throne
					} else if ((map[i+1] == Terrain.CUSTOM_DECO_EMPTY && map[i-tileW] == Terrain.CUSTOM_DECO_EMPTY)
						|| (map[i+1] == Terrain.EMPTY_SP && map[i-tileW] == Terrain.EMPTY_SP) ){
						data[i] = 15*8 + 1;
						data[++i] = 15*8 + 2;
						data[++i] = 15*8 + 3;

					//otherwise entrance carpets
					} else if ((map[i-tileW] != Terrain.CUSTOM_DECO_EMPTY && map[i-tileW] != Terrain.EMPTY_SP) || map[i-2*tileW] == Terrain.CUSTOM_DECO){
						data[i] = 13*8 + 0;
					} else if (map[i+tileW] != Terrain.CUSTOM_DECO_EMPTY && map[i+tileW] != Terrain.EMPTY_SP){
						data[i] = 15*8 + 0;
					} else {
						data[i] = 14*8 + 0;
					}

				//otherwise no tile here
				} else {

					data[i] = -1;
				}
			}

			return data;
		}

		private static boolean hallsFloor( int terrain ) {
			return terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_DECO
					|| terrain == Terrain.EMBERS || terrain == Terrain.GRASS
					|| terrain == Terrain.HIGH_GRASS || terrain == Terrain.FURROWED_GRASS;
		}

		private static final int SKULLS = 15*8 + 5;

		private static boolean brokenStatue( int cell, int[] data ) {
			if (data[cell] == -1 || Dungeon.level.map[cell] == Terrain.STATUE || !statueArt( data[cell] )) return false;
			data[cell] = -1;
			return true;
		}

		private static boolean statueArt( int tile ) {
			return tile == 8*8 + 7 || tile == 9*8 + 7 || tile == 10*8 + 7 || tile == 11*8 + 7 || tile == 15*8 + 4;
		}

		private static final int HALLS_GROUND_FIRST = 12*8 + 1;
		private static final int HALLS_GROUND_LAST = 12*8 + 4;

		private static int hallsGround( int[] map, int i ) {
			if (map[i - 1] == Terrain.CHASM) {
				return 12 * 8 + 1;
			} else if (map[i + 1] == Terrain.CHASM) {
				return 12 * 8 + 3;
			} else if (map[i] == Terrain.EMPTY_DECO) {
				return 12 * 8 + 4;
			} else {
				return 12 * 8 + 2;
			}
		}

		//윗부분은 책장과 문이 타서 불씨가 된 자리처럼 뒤에 바닥이 된 칸에도 전당 바닥을 깐다.
		//마지막 줄(도시 바닥과 잇는 줄), 계단, 기둥은 만들 때 정한 그대로 둔다
		@Override
		protected boolean updateCell( int cell, int[] data ) {
			if (cell >= tileW*22) return brokenStatue( cell, data );
			if (cell < tileW || cell >= tileW*21) return false;
			int old = data[cell];
			if (old == SKULLS && Dungeon.level.map[cell] != Terrain.STATUE) old = -1;
			if (old != -1 && (old < HALLS_GROUND_FIRST || old > HALLS_GROUND_LAST)) return false;
			int[] map = Dungeon.level.map;
			int tile = hallsFloor( map[cell] ) ? hallsGround( map, cell ) : -1;
			if (tile == old) return false;
			data[cell] = tile;
			return true;
		}

		@Override
		public String name(int tileX, int tileY) {
			int cell = (this.tileX + tileX) + (this.tileY + tileY)*tileW;

			//demon halls tiles
			if (cell < Dungeon.level.width*22){
				if (Dungeon.level.map[cell] == Terrain.STATUE){
					return Messages.get(HallsLevel.class, "statue_name");
				}

			//DK arena tiles
			} else {
				if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
					return Messages.get(CityBossLevel.class, "throne_name");
				} else if (Dungeon.level.map[cell] == Terrain.PEDESTAL){
					return Messages.get(CityBossLevel.class, "summoning_name");
				} else if (isCarpet(cell)){
					return Messages.get(Carpet.class, "name");
				}
			}

			return super.name(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			int cell = (this.tileX + tileX) + (this.tileY + tileY)*tileW;

			//demon halls tiles
			if (cell < Dungeon.level.width*22){
				if (Dungeon.level.map[cell] == Terrain.EXIT){
					return Messages.get(HallsLevel.class, "exit_desc");
				} else if (Dungeon.level.map[cell] == Terrain.STATUE){
					return Messages.get(HallsLevel.class, "statue_desc");
				}

			//DK arena tiles
			} else {
				if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
					return Messages.get(CityBossLevel.class, "throne_desc");
				} else if (Dungeon.level.map[cell] == Terrain.PEDESTAL){
					return Messages.get(CityBossLevel.class, "summoning_desc");
				} else if (isCarpet(cell)){
					return Messages.get(Carpet.class, "desc");
				}
			}

			return super.desc(tileX, tileY);
		}

		private boolean isCarpet(int cell){
			return Dungeon.level.map[cell] == Terrain.CUSTOM_DECO_EMPTY || Dungeon.level.map[cell] == Terrain.EMPTY_SP;
		}
	}

	public static class CustomTerrainVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.CITY_BOSS;
			tileW = 15;
			tileH = 48;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			int[] map = level.map;

			//upper part of the level, skull statues
			for (int i = tileW; i < tileW*22; i++){
				if (map[i] == Terrain.STATUE) {
					data[i] = 15*8 + 5;
				} else {
					data[i] = -1;
				}
			}

			//lower part: statues and banners
			for (int i = tileW*22; i < tileW * tileH; i++){

				if (map[i] == Terrain.STATUE) {

					//throne statues
					if (i < tileW*32){
						//facing left
						if (i%tileW > 7) {
							data[i] = 10 * 8 + 7;

							i++;
							data[i] = 11 * 8 + 7;

						} else {
							data[i] = 8 * 8 + 7;
							i++;
							data[i] = 9 * 8 + 7;
						}
					} else {

						//regular statues facing left
						if (i % tileW > 7) {
							data[i] = 15 * 8 + 4;
						} else {
							data[i] = -1;
						}

					}

				//banners along walls
				} else if (i < tileW*32 && map[i] == Terrain.WALL_DECO && map[i+tileW] != Terrain.WALL) {
					data[i] = 6*8 + 7;
				} else if (i < tileW*32 && (map[i] == Terrain.EMPTY || map[i] == Terrain.EMPTY_DECO) && map[i-tileW] == Terrain.WALL_DECO) {
					data[i] = 7*8 + 7;

				//otherwise no tile here
				} else {

					data[i] = -1;
				}
			}

			return data;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			if (data[cell] == -1 || data[cell] == 6*8 + 7 || data[cell] == 7*8 + 7 || Dungeon.level.map[cell] == Terrain.STATUE) return false;
			data[cell] = -1;
			return true;
		}

		//해골 더미, 옥좌 석상, 왼쪽을 보는 석상은 이 그림이 그린다. 오른쪽을 보는 아래쪽 석상만 장식 층이 그린다
		@Override
		public boolean hidesObstacle( int tileX, int tileY ) {
			if (tileX < 0 || tileY < 0 || tileX >= tileW || tileY >= tileH) return false;
			if (Dungeon.level.map[this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width()] != Terrain.STATUE) return false;
			return tileY < 32 || tileX > 7;
		}

		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}
	}

	public static class CustomWallVisuals extends CustomTilemap {
		{
			texture = Assets.Environment.CITY_BOSS;
			tileW = 15;
			tileH = 48;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			int above = cell - tileW;
			if (above < 0 || Dungeon.level.map[cell] == Terrain.STATUE) return false;
			if (data[above] != 14*8 + 4 && data[above] != 14*8 + 5) return false;
			data[above] = -1;
			return true;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];

			int[] map = Dungeon.level.map;

			int shadowTop = -1;

			//upper part of the level, mostly demon halls tiles
			for (int i = tileW; i < tileW*21; i++) {

				if (map[i] == Terrain.EXIT && shadowTop == -1){
					shadowTop = i - tileW*4;
				}

				//pillars
				if (map[i] == Terrain.CHASM && map[i+tileW] == Terrain.WALL) {
					data[i] = 12*8 + 6;
					data[++i] = 12*8 + 7;
				} else if (map[i] == Terrain.WALL && map[i-tileW] == Terrain.CHASM) {
					data[i] = 13 * 8 + 6;
					data[++i] = 13 * 8 + 7;

				//skull tops
				} else if (map[i+tileW] == Terrain.STATUE) {
					data[i] = 14*8 + 5;

				//otherwise no tile here
				} else {
					data[i] = -1;
				}
			}

			//custom shadow  for stairs
			for (int i = 0; i < 8; i++){
				if (i < 4){
					data[shadowTop] = i*8 + 0;
					data[shadowTop+1] = data[shadowTop+2] = data[shadowTop+3] = data[shadowTop+4] =
							data[shadowTop+5] = data[shadowTop+6] = i*8 + 1;
					data[shadowTop+7] = i*8 + 2;
				} else {
					int j = i - 4;
					data[shadowTop] = j*8 + 3;
					data[shadowTop+1] = data[shadowTop+2] = data[shadowTop+3] = data[shadowTop+4] =
							data[shadowTop+5] = data[shadowTop+6] = j*8 + 4;
					data[shadowTop+7] = j*8 + 5;
				}

				shadowTop += tileW;
			}

			//lower part. Statues and DK's throne
			for (int i = tileW*21; i < tileW * tileH; i++){

				//Statues that need to face left instead of right
				if (map[i] == Terrain.STATUE && i%tileW > 7){
					data[i-tileW] = 14*8 + 4;
				} else if (map[i] == Terrain.CUSTOM_DECO){
					data[i-tileW] = 13*8 + 5;
				}

				//always no tile here (as the above statements are modifying previous tiles)
				data[i] = -1;
			}

			v.map( data, tileW );
			return v;
		}
	}
}

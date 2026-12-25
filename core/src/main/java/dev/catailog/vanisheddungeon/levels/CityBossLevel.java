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
import dev.catailog.vanisheddungeon.actors.CellSharing;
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
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonWallsTilemap;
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
import java.util.Arrays;
import java.util.HashSet;

public class CityBossLevel extends Level implements ImpShopLevel {

	{
		color1 = 0x56723d;
		color2 = 0x68924c;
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
		} else if (shut( topDoor )){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	//다음 층 계단에 가까운 위쪽 길(0-20행)은 다음 지역인 전당 그림을 덧그린다(HallsGround, HallsStatues, HallsWalls).
	//층 타일셋은 도시라 게임 중에 생기는 풀, 불씨, 물은 도시 것이다
	public static final int HALLS_LAST_ROW = 20;

	private boolean hallsArt( int cell ) {
		return cell / width() <= HALLS_LAST_ROW;
	}

	//도시 연출(분수대 물, 룬 비석, 닳은 벽 연기, 초록 불꽃)은 도시 그림인 칸에만 붙는다
	@Override
	protected boolean cityArt( int cell ) {
		return !hallsArt( cell );
	}

	//덧그림 그림 칸으로는 받침대, 기둥 윗줄, 출구의 지형을 알 수 없어 위쪽 길은 지형으로 전당 이름을 고른다
	@Override
	public String cellName( int cell ) {
		String halls = hallsNamed( cell ) ? regionText( HallsLevel.class, map[cell], "_name" ) : null;
		return halls != null ? halls : super.cellName( cell );
	}

	@Override
	public String cellDesc( int cell ) {
		String halls = hallsNamed( cell ) ? regionText( HallsLevel.class, map[cell], "_desc" ) : null;
		return halls != null ? halls : super.cellDesc( cell );
	}

	//게임 중에 생기는 풀, 불씨, 물은 도시 것이라 도시 이름이다
	private boolean hallsNamed( int cell ) {
		if (!hallsArt( cell )) return false;
		switch (map[cell]) {
			case Terrain.GRASS: case Terrain.HIGH_GRASS: case Terrain.FURROWED_GRASS: case Terrain.EMBERS: case Terrain.WATER:
				return false;
			default:
				return true;
		}
	}

	@Override
	public int breakEffects( int terrain ) {
		return terrain == Terrain.REGION_DECO ? BREAK_WATER : super.breakEffects( terrain );
	}

	@Override
	protected boolean breaksDespiteBoss( int cell ) {
		return true;
	}

	//옥좌 석상은 두 칸이 한 석상이라 함께 부서진다
	@Override
	public void shatter( int cell ) {
		int terrain = map[cell];
		super.shatter( cell );
		if (terrain == Terrain.REGION_DECO) spill( cell );
		if (cell < width() * 22 || cell >= width() * 32) return;
		for (int side : new int[]{ -1, 1 }) {
			if (map[cell + side] == Terrain.STATUE && breakable( cell + side )) shatter( cell + side );
		}
	}

	@Override
	public boolean fixedObstacle( int cell ) {
		return cell == pointToCell( arena.center() );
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
		boolean halls = false;
		for (CustomTilemap t : customTiles) halls |= t instanceof HallsGround;
		if (!halls) addHallsArt();
		boolean shaded = false;
		for (CustomTilemap t : customTiles) shaded |= t instanceof ExitShade;
		if (!shaded) addExitShade();
		if (!shut( topDoor ) && Imp.Quest.opensShop() && !impShop.shopSpawned()){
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

		addHallsArt();
		addExitShade();

		return true;
	}

	//전당 바닥은 출구 어둠보다 밑에 깔려야 한다
	private void addHallsArt() {
		int at = customTiles.size();
		for (int i = 0; i < customTiles.size(); i++) {
			if (customTiles.get( i ) instanceof ExitShade) {
				at = i;
				break;
			}
		}
		CustomTilemap ground = new HallsGround();
		ground.setRect( 0, 0, width(), HALLS_LAST_ROW + 1 );
		customTiles.add( at, ground );

		CustomTilemap statues = new HallsStatues();
		statues.setRect( 0, 0, width(), HALLS_LAST_ROW + 1 );
		customTerrain.add( statues );

		CustomTilemap walls = new HallsWalls();
		walls.setRect( 0, 0, width(), HALLS_LAST_ROW + 1 );
		customWalls.add( walls );
	}

	private void addExitShade() {
		LevelTransition exit = getTransition( LevelTransition.Type.REGULAR_EXIT );
		CustomTilemap shade = new ExitShade();
		shade.setRect( exit.left, exit.top + 1, ExitShade.SIZE, ExitShade.SIZE );
		customTiles.add( shade );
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
		if (shut( topDoor ) && tile <= topDoor){
			return true;
		}
		return super.invalidHeroPos(tile);
	}

	@Override
	public void occupyCell( Char ch ) {
		if (!shut( bottomDoor ) && shut( topDoor )
				&& ch.pos < bottomDoor && ch == Dungeon.hero) {
			seal();
		}

		super.occupyCell( ch );
	}

	//위쪽 문은 제왕을 만나기 전에는 잠겨 있고, 싸우는 동안에는 두 문이 모두 벽이다. 예전 세이브의 싸움에는 잠긴 문이 남아 있다
	private boolean shut( int door ) {
		return map[door] == Terrain.LOCKED_DOOR || map[door] == Terrain.WALL;
	}

	private void setDoors( int terrain ) {
		set( topDoor, terrain );
		set( bottomDoor, terrain );
		cleanWalls();
		GameScene.updateMap( topDoor );
		GameScene.updateMap( bottomDoor );
	}

	@Override
	public void seal() {
		super.seal();

		//moves intelligent allies with the hero, preferring closer pos to entrance door
		int doorPos = pointToCell(new Point(arena.left + arena.width()/2, arena.bottom));
		Mob.holdAllies(this, doorPos);
		Mob.restoreAllies(this, Dungeon.hero.pos, doorPos);

		//먼저 잠가야, 아래에서 비켜난 영웅이 칸에 들어서며 이 싸움을 또 시작하지 않는다
		setDoors( Terrain.WALL );
		DwarfKing boss = new DwarfKing();
		boss.state = boss.WANDERING;
		boss.pos = pointToCell(arena.center());
		CellSharing.makeRoom( boss.pos );
		GameScene.add( boss );
		boss.beckon(Dungeon.hero.pos);

		if (heroFOV[boss.pos]) {
			boss.notice();
			boss.sprite.alpha( 0 );
			boss.sprite.parent.add( new AlphaTweener( boss.sprite, 1, 0.1f ) );
		}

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
	protected boolean exitTakesWater( int cell ) {
		return !shut( topDoor );
	}

	@Override
	public void unseal() {
		super.unseal();

		setDoors( Terrain.DOOR );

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

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		private static final int STITCH_FIRST = 11*8, STITCH_LAST = 11*8 + 6;

		//21행 이음 줄은 두 지역 바닥을 잇는 칸이라 풀이 자란다
		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			int art = artTiles( level )[tileX + tileY * tileW];
			if (art >= STITCH_FIRST && art <= STITCH_LAST) return false;
			return super.coversGround( level, tileX, tileY );
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];

			int[] map = level.dryMap();

			//위쪽 길은 HallsGround가 그린다. 그 바로 아래 줄(21행)에만 전당 바닥과 잇는 줄을 얹는다
			Arrays.fill( data, 0, tileW*22, -1 );
			for (int i = tileW*21; i < tileW*22; i++){
				if (hallsFloor( map[i] )){
					for (int j = STITCH_FIRST; j <= STITCH_LAST; j++) data[i++] = j;
					i--;
				}
			}

			//lower part: statues, pedestals, and carpets
			for (int i = tileW*22; i < tileW * tileH; i++){

				//pedestal spawners
				if (map[i] == Terrain.PEDESTAL){
					data[i] = 13*8 + 4;

				//statues
				} else if (map[i] == Terrain.STATUE) {

					//옥좌 석상 밑은 아래 카펫 조각이 그린다
					if (i < tileW*32){
						data[i] = -1;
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

			//옥좌 석상 둘씩이 선 카펫 조각. 석상이 부서져도 남도록 지형이 아니라 자리로 정한다
			Point c = arena.center();
			int row = c.y * tileW;
			data[row + c.x - 4] = data[row + c.x + 3] = THRONE_CARPET;
			data[row + c.x - 3] = data[row + c.x + 4] = THRONE_CARPET + 1;

			return data;
		}

		private static final int THRONE_CARPET = 6;

		private static boolean throneCarpet( int tile ) {
			return tile == THRONE_CARPET || tile == THRONE_CARPET + 1;
		}

		private static boolean hallsFloor( int terrain ) {
			return terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_DECO
					|| terrain == Terrain.EMBERS || terrain == Terrain.GRASS
					|| terrain == Terrain.HIGH_GRASS || terrain == Terrain.FURROWED_GRASS;
		}

		private static boolean brokenStatue( int cell, int[] data ) {
			if (data[cell] != 15*8 + 4 || Dungeon.level.map[cell] == Terrain.STATUE) return false;
			data[cell] = -1;
			return true;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			return cell >= tileW*22 && brokenStatue( cell, data );
		}

		@Override
		public String name(int tileX, int tileY) {
			int cell = (this.tileX + tileX) + (this.tileY + tileY)*tileW;

			//DK arena tiles
			if (cell >= Dungeon.level.width*22){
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

			//DK arena tiles
			if (cell >= Dungeon.level.width*22){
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
			return Dungeon.level.map[cell] == Terrain.CUSTOM_DECO_EMPTY || Dungeon.level.map[cell] == Terrain.EMPTY_SP
					|| throneCarpet( tileAt( cell ) );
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
			int[] map = level.dryMap();

			//위쪽 길의 해골 더미는 HallsStatues가 그린다
			Arrays.fill( data, 0, tileW*22, -1 );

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
					data[i] = BANNER;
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
			if (data[cell] == -1 || data[cell] == BANNER || data[cell] == 7*8 + 7 || Dungeon.level.map[cell] == Terrain.STATUE) return false;
			data[cell] = -1;
			return true;
		}

		//옥좌 석상과 왼쪽을 보는 석상은 이 그림이 그린다. 오른쪽을 보는 아래쪽 석상은 장식 층이, 위쪽 길의 해골 더미는 HallsStatues가 그린다
		@Override
		public boolean hidesObstacle( int tileX, int tileY ) {
			if (tileX < 0 || tileY < 22 || tileX >= tileW || tileY >= tileH) return false;
			if (Dungeon.level.map[this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width()] != Terrain.STATUE) return false;
			return tileY < 32 || tileX > 7;
		}

		//석상과 해골 더미 그림은 조사 창에서 빠져야 그 칸 지형(석상)의 이름이 나온다
		@Override
		public Image image(int tileX, int tileY) {
			return tileAt( this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width() ) == BANNER ? super.image( tileX, tileY ) : null;
		}

		private static final int BANNER = 6*8 + 7;
	}

	public static class CustomWallVisuals extends CustomTilemap {
		{
			texture = Assets.Environment.CITY_BOSS;
			tileW = 15;
			tileH = 48;
		}

		private static final int STATUE_TOP_RIGHT = 4*8 + 7;

		//출구 위 원작 어둠의 왼쪽 위 칸: 출구 구역 맨 윗칸 줄의 왼쪽 끝에서 네 줄 위.
		//출구 칸을 찾지 않고 구역으로 정한다. 이긴 뒤 출구 칸에 물이 들면 출구 칸이 없어지기 때문이다
		static int shadowTop( Level level ) {
			LevelTransition exit = level.getTransition( LevelTransition.Type.REGULAR_EXIT );
			return (exit.top + 1 - 4) * level.width() + exit.left;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			int above = cell - tileW;
			if (above < 0 || Dungeon.level.map[cell] == Terrain.STATUE) return false;
			if (data[above] != 14*8 + 4 && data[above] != STATUE_TOP_RIGHT) return false;
			data[above] = -1;
			return true;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];

			int[] map = Dungeon.level.map;

			//위쪽 길의 기둥과 해골 더미 윗부분은 HallsWalls가 그린다. 출구 위 원작 어둠만 얹는다
			for (int i = tileW; i < tileW*21; i++) data[i] = -1;
			int shadowTop = shadowTop( Dungeon.level );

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
				//오른쪽을 보는 옥좌 석상도 지형 덧그림이 그리므로 벽 층이 윗부분을 그리지 않아 여기서 그린다
				} else if (map[i] == Terrain.STATUE && i < tileW*32){
					data[i-tileW] = STATUE_TOP_RIGHT;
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

	//출구 7x7을 덮는 어둠(물 위까지). 출구 칸은 설치물 대신 바닥(그 위에 HallsGround의 전당 바닥)을 그리고 그 위를 덮는다
	public static class ExitShade extends CustomTilemap {

		{
			texture = Assets.Environment.CITY_BOSS_UPPER;
		}

		static final int SIZE = 7;

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++) data[i] = i;
			return data;
		}

		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return true;
		}

		@Override
		public boolean replacesFixture() {
			return true;
		}

		@Override
		public Image image( int tileX, int tileY ) {
			return null;
		}
	}

	//위쪽 길의 전당 바닥, 낭떠러지 가장자리, 기둥 앞면, 임프 받침대. 전당 타일 시트 칸을 지형 층과 같은 규칙으로 고른다
	public static class HallsGround extends CustomTilemap {

		{
			texture = Assets.Environment.TILES_HALLS;
		}

		@Override
		protected Object borrowedSheet() {
			return Assets.Environment.TILES_HALLS;
		}

		@Override
		protected Class<?> borrowedText() {
			return HallsLevel.class;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		//그냥 전당 바닥이라 풀이 자란다
		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			return false;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] dry = level.dryMap();
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++) {
				data[i] = art( level, dry, tileX + i % tileW + (tileY + i / tileW) * level.width() );
			}
			return data;
		}

		private static int art( Level level, int[] dry, int cell ) {
			int w = level.width();
			int terrain = dry[cell];
			if (terrain == Terrain.PEDESTAL) return DungeonTileSheet.PEDESTAL;
			if (terrain == Terrain.CHASM) {
				return DungeonTileSheet.stitchChasmTile(
						cell > w ?                          ground( level, dry, cell - w ) : -1,
						cell > w && cell % w != 0 ?         ground( level, dry, cell - w - 1 ) : -1,
						cell > w && (cell + 1) % w != 0 ?   ground( level, dry, cell - w + 1 ) : -1 );
			}
			if (DungeonTileSheet.wallStitcheable( terrain )) {
				return DungeonTileSheet.getRaisedWallTile( terrain, cell,
						(cell + 1) % w != 0 ?       dry[cell + 1] : -1,
						cell + w < dry.length ?     dry[cell + w] : -1,
						cell % w != 0 ?             dry[cell - 1] : -1 );
			}
			int floor = DungeonTileSheet.directVisuals.get( level.floorAt( cell ), -1 );
			return floor == -1 ? -1 : DungeonTileSheet.getVisualWithAlts( floor, cell );
		}

		//낭떠러지 가장자리는 장애물 대신 그 밑 바닥을 보고 잇는다
		private static int ground( Level level, int[] dry, int cell ) {
			int beneath = level.drawnBeneath( cell );
			return beneath != Level.NO_FLOOR ? beneath : dry[cell];
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			return refreshArt( data );
		}

		//출구, 받침대, 해골 더미 칸은 바닥 이름이 아니라 그 위에 선 것의 이름이 나와야 한다
		@Override
		public String name( int tileX, int tileY ) {
			return standsOn( tileX, tileY ) ? null : super.name( tileX, tileY );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return standsOn( tileX, tileY ) ? null : super.desc( tileX, tileY );
		}

		private boolean standsOn( int tileX, int tileY ) {
			int terrain = Dungeon.level.map[this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width()];
			return Level.fixture( terrain ) || Level.obstacle( terrain );
		}
	}

	//위쪽 길의 해골 더미. 석상 지형인 칸에만 전당 장식 시트의 석상을 얹는다
	public static class HallsStatues extends CustomTilemap {

		{
			texture = Assets.Environment.TERRAIN_FEATURES_HALLS;
		}

		//장식 시트의 석상 칸
		private static final int SKULLS = 136;

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++) {
				int cell = tileX + i % tileW + (tileY + i / tileW) * level.width();
				data[i] = level.map[cell] == Terrain.STATUE ? SKULLS : -1;
			}
			return data;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			return refreshArt( data );
		}

		@Override
		public boolean hidesObstacle( int tileX, int tileY ) {
			if (tileX < 0 || tileY < 0 || tileX >= tileW || tileY >= tileH) return false;
			return Dungeon.level.map[this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width()] == Terrain.STATUE;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Dungeon.level.cellName( this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width() );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Dungeon.level.cellDesc( this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width() );
		}
	}

	//위쪽 길의 기둥 윗면과 처마, 해골 더미 윗부분. 도시 처마가 전당 처마보다 길어, 이 그림이 그리는 칸은 기본 벽 층이 비운다
	public static class HallsWalls extends CustomTilemap {

		{
			texture = Assets.Environment.TILES_HALLS;
		}

		@Override
		protected Object borrowedSheet() {
			return Assets.Environment.TILES_HALLS;
		}

		@Override
		protected Class<?> borrowedText() {
			return HallsLevel.class;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++) {
				data[i] = art( level.map, level.width(), tileX + i % tileW + (tileY + i / tileW) * level.width() );
			}
			return data;
		}

		//풀 윗부분은 도시 그림이라 기본 벽 층에 둔다
		private static int art( int[] map, int w, int cell ) {
			int below = cell + w;
			if (DungeonTileSheet.wallStitcheable( map[cell] )
					|| below < map.length && DungeonTileSheet.wallStitcheable( map[below] )) {
				return DungeonWallsTilemap.sheetVisual( map, w, cell );
			}
			return below < map.length && map[below] == Terrain.STATUE ? DungeonTileSheet.STATUE_OVERHANG : -1;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			return refreshArt( data );
		}

		@Override
		public boolean drawsWalls( int tileX, int tileY ) {
			if (tileX < 0 || tileY < 0 || tileX >= tileW || tileY >= tileH) return false;
			int w = Dungeon.level.width();
			return art( Dungeon.level.map, w, this.tileX + tileX + (this.tileY + tileY) * w ) >= 0;
		}
	}
}

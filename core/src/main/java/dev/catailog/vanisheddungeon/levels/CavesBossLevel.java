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

import dev.catailog.vanisheddungeon.effects.classic.ClassicSparkParticle;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Bones;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Electricity;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.mobs.DM300;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Pylon;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.CavesPainter;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.HashSet;

public class CavesBossLevel extends Level {

	{
		color1 = 0x8c9b52;
		color2 = 0xb9d661;
	}

	@Override
	protected Class<?> textClass() {
		return CavesLevel.class;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.STATUE) return Messages.get(CityLevel.class, "statue_name");
		if (tile == Terrain.EXIT) return Messages.get(CityLevel.class, "exit_name");
		//노출된 전력관 칸의 지형이다. 함정이 아니라 전력관이 지나는 바위 바닥이다
		if (tile == Terrain.INACTIVE_TRAP) return super.tileName( Terrain.EMPTY );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.INACTIVE_TRAP:
				return super.tileDesc( Terrain.EMPTY );
			case Terrain.EXIT:
				return Messages.get(CityLevel.class, "exit_desc");
			case Terrain.STATUE:
				return Messages.get(CityLevel.class, "statue_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public void playLevelMusic() {
		if (locked){
			if (BossHealthBar.isBleeding()){
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS_FINALE, true);
			} else {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			}
		//if wall isn't broken
		} else if (map[14 + 13*width()] == Terrain.CUSTOM_DECO){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	private static int WIDTH = 33;
	private static int HEIGHT = 42;

	public static Rect diggableArea = new Rect(2, 11, 31, 40);
	public static Rect mainArena = new Rect(5, 14, 28, 37);
	public static Rect gate = new Rect(14, 13, 19, 14);
	public static int[] pylonPositions = new int[]{ 4 + 13*WIDTH, 28 + 13*WIDTH, 4 + 37*WIDTH, 28 + 37*WIDTH };

	private ArenaVisuals customArenaVisuals;

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);

		Painter.fill(this, gate, Terrain.CUSTOM_DECO);

		//set up main boss arena
		Painter.fillEllipse(this, mainArena, Terrain.EMPTY);

		boolean[] patch = Patch.generate( width, height-14, 0.15f, 2, true );
		for (int i= 14*width(); i < length(); i++) {
			if (map[i] == Terrain.EMPTY) {
				if (patch[i - 14*width()]){
					map[i] = Terrain.WATER;
				} else if (Random.Int(Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 4 : 8) == 0){
					map[i] = Terrain.INACTIVE_TRAP;
				}
			}
		}

		buildEntrance();
		buildCorners();

		new CavesPainter().paint(this, null);

		//setup exit area above main boss arena
		Painter.fill(this, 0, 3, width(), 4, Terrain.CHASM);
		Painter.fill(this, 6, 7, 21, 1, Terrain.CHASM);
		raiseGirders();
		Painter.fill(this, 10, 8, 13, 1, Terrain.CHASM);
		Painter.fill(this, 12, 9, 9, 1, Terrain.CHASM);
		Painter.fill(this, 13, 10, 7, 1, Terrain.CHASM);
		Painter.fill(this, 14, 3, 5, 10, Terrain.EMPTY);

		//fill in special floor, statues, and exits
		//특수 바닥은 카펫이 깔린 칸뿐이다. 석상 맨 윗줄 바로 위 두 칸은 카펫 밖 돌바닥이라 맨바닥이다
		Painter.fill(this, 15, 2, 3, 2, Terrain.EMPTY_SP);
		Painter.fill(this, 15, 5, 3, 1, Terrain.STATUE);
		Painter.fill(this, 15, 7, 3, 1, Terrain.STATUE);
		Painter.fill(this, 15, 9, 3, 1, Terrain.STATUE);
		Painter.fill(this, 16, 4, 1, 7, Terrain.EMPTY_SP);
		Painter.fill(this, 15, 0, 3, 3, Terrain.EXIT);

		int exitCell = 16 + 2*width();
		LevelTransition exit = new LevelTransition(this, exitCell, LevelTransition.Type.REGULAR_EXIT);
		exit.set(14, 0, 18, 2);
		transitions.add(exit);

		CustomTilemap customVisuals = new CityEntrance();
		customVisuals.setRect(0, 0, width(), 11);
		customTiles.add(customVisuals);
		layEntranceCarpets();

		customVisuals = new EntranceTerrain();
		customVisuals.setRect(WIDTH/2-2, 0, 5, 11);
		customTerrain.add(customVisuals);

		customVisuals = new EntranceOverhang();
		customVisuals.setRect(0, 0, width(), 11);
		customWalls.add(customVisuals);

		customVisuals = customArenaVisuals = new ArenaVisuals();
		customVisuals.setRect(0, 12, width(), 27);
		customTiles.add(customVisuals);

		//ensures that all pylons can be reached without stepping over water or wires
		boolean[] pass = new boolean[length];
		for (int i = 0; i < length; i++){
			pass[i] = map[i] == Terrain.EMPTY || map[i] == Terrain.EMPTY_SP || map[i] == Terrain.EMPTY_DECO;
		}
		PathFinder.buildDistanceMap(16 + 25*width(), pass);
		for (int i : pylonPositions){
			if (PathFinder.distance[i] == Integer.MAX_VALUE){
				return false;
			}
		}
		return true;

	}

	private static final int[] GIRDER_COLUMNS = { 9, 23 };
	private static final int GIRDER_TOP = 3, GIRDER_HEIGHT = 6;

	private void raiseGirders() {
		for (int x : GIRDER_COLUMNS) {
			Painter.fill( this, x, GIRDER_TOP, 1, GIRDER_HEIGHT, Terrain.REGION_DECO );
			for (int y = GIRDER_TOP; y < GIRDER_TOP + GIRDER_HEIGHT; y++) spanChasm( x + y * width() );
		}
	}

	@Override
	protected boolean breaksDespiteBoss( int cell ) {
		return true;
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);

		//두 줄이 권양기였던 세이브
		for (int x : GIRDER_COLUMNS) {
			for (int y = GIRDER_TOP; y < GIRDER_TOP + GIRDER_HEIGHT; y++) {
				int cell = x + y * width();
				if (map[cell] != Terrain.REGION_DECO_ALT) continue;
				map[cell] = Terrain.REGION_DECO;
				spanChasm( cell );
			}
		}

		//석상 맨 윗줄 바로 위 두 칸이 특수 바닥이던 세이브
		for (int x = WIDTH/2 - 1; x <= WIDTH/2 + 1; x += 2) {
			int cell = x + 4 * width();
			if (map[cell] == Terrain.EMPTY_SP) map[cell] = Terrain.EMPTY;
		}

		if (bundle.contains( DROWNED_WIRES )) {
			for (int cell : bundle.getIntArray( DROWNED_WIRES )) drownedWires.add( cell );
		}

		boolean carpeted = false;
		for (CustomTilemap c : customTiles){
			if (c instanceof ArenaVisuals){
				customArenaVisuals = (ArenaVisuals) c;
			}
			carpeted |= c instanceof Carpet;
		}
		//입구 길 카펫을 덧그림 칸으로 그리던 세이브
		if (!carpeted) layEntranceCarpets();
	}

	//입구 길 카펫: 출구 아래 넓은 카펫과 석상 사이로 내려오는 한 칸 폭 카펫. 맨 윗줄은 출구 어둠이 덮는다
	private void layEntranceCarpets() {
		Carpet hall = new Carpet();
		hall.setRect( WIDTH/2 - 1, 0, 3, 4 );
		customTiles.add( hall );
		Carpet runner = new Carpet();
		runner.setRect( WIDTH/2, 4, 1, 7 );
		customTiles.add( runner );
	}

	//위층 도시로 오르는 입구 길이라 도시 카펫을 깐다
	@Override
	public int carpetRegion() {
		return CITY_REGION;
	}

	private static final int CITY_REGION = 3;

	@Override
	protected void createMobs() {
		for (int i : pylonPositions) {
			Pylon pylon = new Pylon();
			pylon.pos = i;
			mobs.add(pylon);
		}
	}

	@Override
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

	//출구 3x3 전부. 문이 열리기 전에도 든다
	@Override
	protected boolean exitTakesWater( int cell ) {
		return true;
	}

	@Override
	public boolean setCellToWater(int cell) {
		for (int i : pylonPositions){
			if (Dungeon.level.distance(cell, i) <= 1){
				return false;
			}
		}

		boolean wire = map[cell] == Terrain.INACTIVE_TRAP;
		if (!super.setCellToWater(cell)) return false;
		if (wire) drownedWires.add( cell );
		else      drownedWires.remove( cell );
		return true;
	}

	//물에 잠긴 전력관. 망가지지 않는 함정처럼 물 밑에서도 그대로 작동하고, 물이 마르면 다시 드러난다
	private final HashSet<Integer> drownedWires = new HashSet<>();

	public boolean drownedWire( int cell ) {
		return map[cell] == Terrain.WATER && drownedWires.contains( cell );
	}

	public static boolean wire( Level level, int cell ) {
		return level.map[cell] == Terrain.INACTIVE_TRAP
				|| level instanceof CavesBossLevel && ((CavesBossLevel) level).drownedWire( cell );
	}

	@Override
	public void dryWater( int cell ) {
		if (drownedWire( cell )) {
			drownedWires.remove( cell );
			set( cell, Terrain.INACTIVE_TRAP, this );
			return;
		}
		super.dryWater( cell );
	}

	private static final String DROWNED_WIRES = "drowned_wires";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		int[] cells = new int[drownedWires.size()];
		int i = 0;
		for (int cell : drownedWires) cells[i++] = cell;
		bundle.put( DROWNED_WIRES, cells );
	}

	@Override
	public boolean invalidHeroPos(int tile) {
		//hero cannot be above gate, or above arena, when gate is closed
		if (map[gate.left + gate.top*width()] == Terrain.CUSTOM_DECO){
			Point p = cellToPoint(tile);
			if (p.y < diggableArea.top){
				return true;
			} else if (p.y < gate.bottom && p.x >= gate.left && p.x < gate.right){
				return true;
			}
		}
		return super.invalidHeroPos(tile);
	}

	@Override
	public void occupyCell(Char ch) {
		//seal the level when the hero moves near to a pylon, the level isn't already sealed, and the gate hasn't been destroyed
		int gatePos = pointToCell(new Point(gate.left, gate.top));
		if (ch == Dungeon.hero && !locked && solid[gatePos]){
			for (int pos : pylonPositions){
				if (Dungeon.level.distance(ch.pos, pos) <= 3){
					seal();
					break;
				}
			}
		}

		super.occupyCell(ch);
	}

	@Override
	public void seal() {
		super.seal();

		int entrance = entrance();
		set( entrance, Terrain.WALL );

		Heap heap = Dungeon.level.heaps.get( entrance );
		while (heap != null && !heap.isEmpty()) {
			int n;
			do {
				n = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
			} while (!Dungeon.level.passable[n]);
			Heap dropped = Dungeon.level.drop(heap.pickUp(), n);
			dropped.seen = heap.seen;
		}

		GameScene.updateMap( entrance );
		Dungeon.observe();

		CellEmitter.get( entrance ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 );
		PixelScene.shake( 3, 0.7f );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );

		DM300 boss = new DM300();
		boss.state = boss.WANDERING;
		do {
			boss.pos = pointToCell(Random.element(mainArena.getPoints()));
		} while (!openSpace[boss.pos] || map[boss.pos] == Terrain.EMPTY_SP || Actor.findChar(boss.pos) != null);
		GameScene.add( boss );

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			}
		});

	}

	@Override
	public void unseal() {
		super.unseal();

		blobs.get(PylonEnergy.class).fullyClear();

		set( entrance(), Terrain.ENTRANCE );
		int i = gate.top*width();
		for (int j = gate.left; j < gate.right; j++){
			set( i+j, Terrain.EMPTY );
			if (Dungeon.level.heroFOV[i+j]){
				CellEmitter.get(i+j).burst(BlastParticle.FACTORY, 10);
			}
		}
		GameScene.updateMap();

		if (customArenaVisuals != null) customArenaVisuals.updateState();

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

	public void activatePylon(){
		ArrayList<Pylon> pylons = new ArrayList<>();
		for (Mob m : mobs){
			if (m instanceof Pylon && m.alignment == Char.Alignment.NEUTRAL){
				pylons.add((Pylon) m);
			}
		}

		if (pylons.size() == 1){
			pylons.get(0).activate();
		} else if (!pylons.isEmpty()) {
			Pylon closest = null;
			for (Pylon p : pylons){
				if (closest == null || trueDistance(p.pos, Dungeon.hero.pos) < trueDistance(closest.pos, Dungeon.hero.pos)){
					closest = p;
				}
			}
			pylons.remove(closest);
			Random.element(pylons).activate();
		}

		for( int i = (mainArena.top-1)*width; i <length; i++){
			if (wire( this, i ) || map[i] == Terrain.CUSTOM_DECO){
				GameScene.add(Blob.seed(i, 1, PylonEnergy.class));
			}
		}

	}

	public void eliminatePylon(){
		if (customArenaVisuals != null) customArenaVisuals.updateState();
		int pylonsRemaining = 0;
		for (Mob m : mobs){
			if (m instanceof DM300){
				((DM300) m).loseSupercharge();
				PylonEnergy.energySourceSprite = m.sprite;
			} else if (m instanceof Pylon){
				pylonsRemaining++;
			}
		}
		int finalPylonsRemaining = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 1 : 2;
		if (pylonsRemaining > finalPylonsRemaining) {
			blobs.get(PylonEnergy.class).fullyClear();
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CavesLevel.addCavesVisuals(this, visuals);
		return visuals;
	}

	/**
	 * semi-randomized setup for entrance and corners
	 */

	private static final short n = -1; //used when a tile shouldn't be changed
	private static final short W = Terrain.WALL;
	private static final short e = Terrain.EMPTY;
	private static final short s = Terrain.EMPTY_SP;

	private static short[] entrance1 = {
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, n,
			n, n, n, n, W, e, W, W,
			n, n, n, W, W, e, W, W,
			n, n, W, W, e, e, e, e,
			n, n, e, e, e, W, W, e,
			n, n, W, W, e, W, e, e,
			n, n, W, W, e, e, e, e
	};

	private static short[] entrance2 = {
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, e, e, e,
			n, n, n, W, e, W, W, e,
			n, n, n, e, e, e, e, e,
			n, n, e, W, e, W, W, e,
			n, n, e, W, e, W, e, e,
			n, n, e, e, e, e, e, e
	};

	private static short[] entrance3 = {
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, n,
			n, n, n, W, W, e, W, W,
			n, n, n, W, W, e, W, W,
			n, n, n, e, e, e, e, e,
			n, n, n, W, W, e, W, e,
			n, n, n, W, W, e, e, e
	};

	private static short[] entrance4 = {
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, e,
			n, n, n, n, n, n, W, e,
			n, n, n, n, n, W, W, e,
			n, n, n, n, W, W, W, e,
			n, n, n, W, W, W, W, e,
			n, n, W, W, W, W, e, e,
			n, e, e, e, e, e, e, e
	};

	private static short[][] entranceVariants = {
			entrance1,
			entrance2,
			entrance3,
			entrance4
	};

	private void buildEntrance(){
		int entrance = 16 + 25*width();

		//entrance area
		int NW = entrance - 7 - 7*width();
		int NE = entrance + 7 - 7*width();
		int SE = entrance + 7 + 7*width();
		int SW = entrance - 7 + 7*width();

		short[] entranceTiles = Random.oneOf(entranceVariants);
		for (int i = 0; i < entranceTiles.length; i++){
			if (i % 8 == 0 && i != 0){
				NW += (width() - 8);
				NE += (width() + 8);
				SE -= (width() - 8);
				SW -= (width() + 8);
			}

			if (entranceTiles[i] != n) map[NW] = map[NE] = map[SE] = map[SW] = entranceTiles[i];
			NW++; NE--; SW++; SE--;
		}

		Painter.set(this, entrance, Terrain.ENTRANCE);
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
	}

	private static short[] corner1 = {
			W, W, W, W, W, W, W, W, W, W,
			W, s, s, s, e, e, e, W, W, W,
			W, s, s, s, W, W, e, e, W, W,
			W, s, s, s, W, W, W, e, e, W,
			W, e, W, W, W, W, W, W, e, n,
			W, e, W, W, W, W, W, n, n, n,
			W, e, e, W, W, W, n, n, n, n,
			W, W, e, e, W, n, n, n, n, n,
			W, W, W, e, e, n, n, n, n, n,
			W, W, W, W, n, n, n, n, n, n,
	};

	private static short[] corner2 = {
			W, W, W, W, W, W, W, W, W, W,
			W, s, s, s, W, W, W, W, W, W,
			W, s, s, s, e, e, e, e, e, W,
			W, s, s, s, W, W, W, W, e, e,
			W, W, e, W, W, W, W, W, W, e,
			W, W, e, W, W, W, W, n, n, n,
			W, W, e, W, W, W, n, n, n, n,
			W, W, e, W, W, n, n, n, n, n,
			W, W, e, e, W, n, n, n, n, n,
			W, W, W, e, e, n, n, n, n, n,
	};

	private static short[] corner3 = {
			W, W, W, W, W, W, W, W, W, W,
			W, s, s, s, W, W, W, W, W, W,
			W, s, s, s, e, e, e, e, W, W,
			W, s, s, s, W, W, W, e, W, W,
			W, W, e, W, W, W, W, e, W, n,
			W, W, e, W, W, W, W, e, e, n,
			W, W, e, W, W, W, n, n, n, n,
			W, W, e, e, e, e, n, n, n, n,
			W, W, W, W, W, e, n, n, n, n,
			W, W, W, W, n, n, n, n, n, n,
	};

	private static short[] corner4 = {
			W, W, W, W, W, W, W, W, W, W,
			W, s, s, s, W, W, W, W, W, W,
			W, s, s, s, e, e, e, W, W, W,
			W, s, s, s, W, W, e, W, W, W,
			W, W, e, W, W, W, e, W, W, n,
			W, W, e, W, W, W, e, e, n, n,
			W, W, e, e, e, e, e, n, n, n,
			W, W, W, W, W, e, n, n, n, n,
			W, W, W, W, W, n, n, n, n, n,
			W, W, W, W, n, n, n, n, n, n,
	};

	private static short[][] cornerVariants = {
			corner1,
			corner2,
			corner3,
			corner4
	};

	private void buildCorners(){
		int NW = 2 + 11*width();
		int NE = 30 + 11*width();
		int SE = 30 + 39*width();
		int SW = 2 + 39*width();

		short[] cornerTiles = Random.oneOf(cornerVariants);
		for(int i = 0; i < cornerTiles.length; i++){
			if (i % 10 == 0 && i != 0){
				NW += (width() - 10);
				NE += (width() + 10);
				SE -= (width() - 10);
				SW -= (width() + 10);
			}

			if (cornerTiles[i] != n) map[NW] = map[NE] = map[SE] = map[SW] = cornerTiles[i];
			NW++; NE--; SW++; SE--;
		}
	}

	/**
	 * Visual Effects
	 */

	public static class CityEntrance extends CustomTilemap{

		{
			texture = Assets.Environment.CAVES_BOSS;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		//카펫 밑 바닥(64-70)과 석상 밑 돌바닥까지 그린다. 카펫은 카펫 층(layEntranceCarpets), 석상은 EntranceTerrain이 그 위에 그린다.
		//양옆 75, 76은 깃발을 건 벽이다
		private static short[] entryWay = new short[]{
				-1,  7,  7,  7, -1,
				-1, 64, 64, 65, -1,
				75, 64, 64, 65, 76,
				16, 16, 66, 67, 20,
				16, 16, 68, 20, 20,
				16, 16, 69, 20, 20,
				16, 16, 69, 20, 20,
				16, 16, 69, 20, 20,
				16, 16, 69, 20, 20,
				16, 16, 69, 20, 20,
				24, 25, 70, 27, 28
		};

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			int entryPos = 0;
			for (int i = 0; i < data.length; i++){

				//override the entryway
				if (i % tileW == tileW/2 - 2){
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i] = entryWay[entryPos++];

				//otherwise check if we are on row 2 or 3, in which case we need to override walls
				} else {
					if (i / tileW == 2) {
						data[i] = 13;
					} else if (i / tileW == 3) {
						//except on two columns specifically, where we have metal structures
						if (i % tileW == 9 || i % tileW == 23){
							data[i] = -1;
						} else {
							data[i] = 21;
						}
					} else {
						data[i] = -1;
					}
				}
			}

			return data;
		}

		//길에는 풀이 자란다. 출구 칸과 그 아래 계단 쪽 카펫 밑 6칸만 막는다
		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			switch (artTiles( level )[tileX + tileY * tileW]) {
				case 7: case 64: case 65:
					return super.coversGround( level, tileX, tileY );
				default:
					return false;
			}
		}

		@Override
		public boolean namesFloor( int tileX, int tileY ) {
			return stoneFloor( tileAt( this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width() ) );
		}

		private static boolean stoneFloor( int art ) {
			switch (art) {
				case 16: case 20: case 24: case 25: case 27: case 28:
					return true;
				default:
					return false;
			}
		}

		//벽 아랫단이 검게 사라지는 21번 칸은 그 칸 지형인 낭떠러지다(다음 지역 시트의 벽 아래 낭떠러지 칸과 같은 그림)
		@Override
		public String name( int tileX, int tileY ) {
			return chasm( tileX, tileY ) ? null : super.name( tileX, tileY );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return chasm( tileX, tileY ) ? null : super.desc( tileX, tileY );
		}

		private boolean chasm( int tileX, int tileY ) {
			return Dungeon.level.map[this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width()] == Terrain.CHASM;
		}

	}

	public static class EntranceTerrain extends CustomTilemap {

		{
			texture = Assets.Environment.CAVES_BOSS;
		}

		//도시 장식 시트의 드워프 석상(136번)을 옮겨 둔 칸. 윗부분은 EntranceOverhang의 78번(도시 타일 시트 240번)
		private static final int STATUE = 77;

		private static short[] entryWay = new short[]{
				-1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1,
				-1, 77, -1, 77, -1,
				-1, -1, -1, -1, -1,
				-1, 77, -1, 77, -1,
				-1, -1, -1, -1, -1,
				-1, 77, -1, 77, -1,
				-1, -1, -1, -1, -1
		};

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++){
				int cell = tileX + i % tileW + (tileY + i / tileW) * level.width();
				data[i] = level.map[cell] == Terrain.STATUE ? entryWay[i] : -1;
			}
			return data;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			return refreshArt( data );
		}

		//입구 양옆 석상은 이 그림이 그린다
		@Override
		public boolean hidesObstacle( int tileX, int tileY ) {
			if (tileX < 0 || tileY < 0 || tileX >= tileW || tileY >= tileH) return false;
			int art = entryWay[tileX + tileY * tileW];
			return art == STATUE;
		}
	}

	public static class EntranceOverhang extends CustomTilemap{

		{
			texture = Assets.Environment.CAVES_BOSS;
		}

		private static short[] entryWay = new short[]{
				 0,  7,  7,  7,  4,
				 0, 15, 15, 15,  4,
				-1, 23, 23, 23, -1,
				-1, -1, -1, -1, -1,
				-1, 78, -1, 78, -1,
				-1, -1, -1, -1, -1,
				-1, 78, -1, 78, -1,
				-1, -1, -1, -1, -1,
				-1, 78, -1, 78, -1,
				-1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1,
		};

		//석상 윗부분(도시 타일 시트 240번을 옮긴 78번)은 바로 아래 석상이 부서지면 그리지 않는다
		private static final int STATUE_TOP = 78;

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			int entryPos = 0;
			for (int i = 0; i < data.length; i++){

				//copy over this row of the entryway
				if (i % tileW == tileW/2 - 2){
					for (int k = 0; k < 5; k++, i++) {
						int art = entryWay[entryPos++];
						int below = tileX + i % tileW + (tileY + i / tileW + 1) * level.width();
						boolean top = art == STATUE_TOP;
						data[i] = top && level.map[below] != Terrain.STATUE ? -1 : art;
					}
					i--;
				} else {
					data[i] = -1;
				}
			}
			return data;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			return refreshArt( data );
		}

	}

	public static class ArenaVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.CAVES_BOSS;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		public void updateState( ){
			if (vis != null) vis.map( artTiles( Dungeon.level ), tileW );
		}

		//철문은 부서진 뒤에도 문이라 물이 들지 않는다
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return !gate.inside( new Point( this.tileX + tileX, this.tileY + tileY ) ) && super.allowWater( tileX, tileY );
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			return refreshArt( data );
		}

		//바닥 없이 그린 전선 무늬와 문(다섯 칸). 밑은 동굴 타일 시트 바닥이다
		private static final int WIRES = 74, BROKEN_GATE = 80, CLOSED_GATE = 88;

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			int j = level.width() * tileY;
			for (int i = 0; i < data.length; i++){

				if (level.map[j] == Terrain.EMPTY_SP) {
					for (int k : pylonPositions) {
						if (k == j) {
							if (level.locked
									&& !(Actor.findChar(k) instanceof Pylon)) {
								data[i] = 38;
							} else {
								data[i] = -1;
							}
						} else if (level.adjacent(k, j)) {
							int w = level.width;
							data[i] = 54 + (j % w + 8 * (j / w)) - (k % w + 8 * (k / w));
						}
					}
				} else if (wire( level, j )){
					data[i] = WIRES;
				} else if (gate.inside(level.cellToPoint(j))){
					int idx = level.solid[j] ? CLOSED_GATE : BROKEN_GATE;
					data[i++] = idx++;
					data[i++] = idx++;
					data[i++] = idx++;
					data[i++] = idx++;
					data[i] = idx;
					j += 4;
				} else {
					data[i] = -1;
				}

				j++;
			}
			return data;
		}

		@Override
		public String name(int tileX, int tileY) {
			int i = tileX + tileW*(tileY + this.tileY);
			if (Dungeon.level.map[i] == Terrain.INACTIVE_TRAP){
				return Messages.get(CavesBossLevel.class, "wires_name");
			} else if (gate.inside(Dungeon.level.cellToPoint(i))){
				return Messages.get(CavesBossLevel.class, Dungeon.level.solid[i] ? "gate_name" : "gate_name_broken");
			}

			return super.name(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			int i = tileX + tileW*(tileY + this.tileY);
			if (Dungeon.level.map[i] == Terrain.INACTIVE_TRAP){
				return Messages.get(CavesBossLevel.class, "wires_desc");
			} else if (gate.inside(Dungeon.level.cellToPoint(i))){
				if (Dungeon.level.solid[i]){
					return Messages.get(CavesBossLevel.class, "gate_desc");
				} else {
					return Messages.get(CavesBossLevel.class, "gate_desc_broken");
				}
			}
			return super.desc(tileX, tileY);
		}

		@Override
		public Image image(int tileX, int tileY) {
			int i = tileX + tileW*(tileY + this.tileY);
			for (int k : pylonPositions){
				if (Dungeon.level.distance(i, k) <= 1){
					return null;
				}
			}

			return super.image(tileX, tileY);

		}
	}

	public static class PylonEnergy extends Blob {

		{
			harmful = true;
		}

		@Override
		public boolean underfoot() {
			return !EffectLook.classic();
		}

		@Override
		protected void evolve() {
			spreadThroughWater();
			for (int cell = 0; cell < Dungeon.level.length(); cell++) {
				if (Dungeon.level.insideMap(cell)) {
					off[cell] = cur[cell];

					volume += off[cell];

					if (off[cell] > 0){
						Char ch = Actor.findChar(cell);
						if (ch != null && !(ch instanceof DM300) && !ch.flying) {
							if (ch instanceof Mob){
								//incredibly specific but I'll 100% get a bug report in a year if I don't add this
								Buff.prolong(ch, Trap.HazardAssistTracker.class, Trap.HazardAssistTracker.DURATION);
							}

							Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
							ch.damage( Random.NormalIntRange(6, 12), new Electricity().by(dm300()));
							ch.sprite.flash();

							if (ch == Dungeon.hero){
								Statistics.bossScores[2] -= 200;
								if ( !ch.isAlive()) {
									Dungeon.fail(DM300.class);
									GLog.n(GLog.HERO | GLog.DUNGEON, Messages.get(Electricity.class, "ondeath"));
								}
							}
						}
					}
				}
			}
		}

		private static Char dm300() {
			for (Mob mob : Dungeon.level.mobs) {
				if (mob instanceof DM300) return mob;
			}
			return null;
		}

		//물에 잠긴 전력관에 흐르는 전기는 이어진 물 전체로 퍼진다. 퍼진 칸은 물이 마르거나 이어짐이 끊기면 없어지도록 매 턴 다시 잰다
		private void spreadThroughWater() {
			Level level = Dungeon.level;
			ArrayDeque<Integer> open = new ArrayDeque<>();
			for (int cell = 0; cell < level.length(); cell++) {
				if (cur[cell] <= 0) continue;
				if (wire( level, cell ) || level.map[cell] == Terrain.CUSTOM_DECO) {
					if (level.water[cell]) open.add( cell );
				} else {
					cur[cell] = 0;
				}
			}
			while (!open.isEmpty()) {
				int cell = open.poll();
				for (int n : PathFinder.NEIGHBOURS4) {
					int c = cell + n;
					if (level.insideMap( c ) && level.water[c] && cur[c] == 0) {
						cur[c] = 1;
						area.union( c % level.width(), c / level.width() );
						open.add( c );
					}
				}
			}
		}

		@Override
		public void fullyClear() {
			super.fullyClear();
			energySourceSprite = null;
		}

		private static CharSprite energySourceSprite = null;

		private static Emitter.Factory DIRECTED_SPARKS = new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				if (energySourceSprite == null){
					for (Char c : Actor.chars()){
						if (c instanceof Pylon && c.alignment != Char.Alignment.NEUTRAL){
							energySourceSprite = c.sprite;
							break;
						} else if (c instanceof DM300){
							energySourceSprite = c.sprite;
						}
					}
					if (energySourceSprite == null){
						return;
					}
				}

				float dist = (float)Math.max( Math.abs(energySourceSprite.x - x), Math.abs(energySourceSprite.y - y) );
				dist = GameMath.gate(0, dist-40, 320);
				//more sparks closer up
				if (Random.Float(360) > dist) {

					if (EffectLook.classic()) ((ClassicSparkParticle) emitter.recycle(ClassicSparkParticle.class)).resetAttracting(x, y, energySourceSprite);
					else ((SparkParticle) emitter.recycle(SparkParticle.class)).resetAttracting(x, y, energySourceSprite);
				}
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		@Override
		public int tileIcon() {
			return BuffIndicator.PARALYSIS;
		}

		@Override
		public String tileDesc() {
			return Messages.get(CavesBossLevel.class, "energy_desc");
		}

		@Override
		public String tileName() {
			return Messages.get(Electricity.class, "name");
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			energySourceSprite = null;
			emitter.pour(DIRECTED_SPARKS, 0.08f);
		}

	}
}

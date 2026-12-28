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

import dev.catailog.vanisheddungeon.effects.CellParticles;
import dev.catailog.vanisheddungeon.effects.AreaBurst;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Bones;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.CellSharing;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.buffs.MagicalSight;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.mechanics.ShadowCaster;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.ui.TargetHealthIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ElementalBossLevel extends Level {

	{
		color1 = 0x284a24;
		color2 = 0x467434;

		viewDistance = 12;
	}

	//# 벽, . 바닥, p 옷장(불에 탐), L 석등, D 저택 문, K 잠긴 저택 문, E 입구, X 출구
	//홀 둘레 복도로 홀을 돌아 출구 쪽 저택 문에 닿을 수 있어서, 그 문은 시노비를 쓰러뜨릴 때까지 잠가 둠
	//저택 바깥에 벽을 두 줄 두름. 들보 위로 숨은 시노비가 서 있는 칸(PERCH)이 그 안쪽 줄에 있어서
	//저택 안 어디서도 보이지 않고, 맵 맨 가장자리 칸이 아니라 이웃 칸 계산이 맵 밖으로 나가지 않음
	private static final String[] MAP = {
			"#############################",
			"############.....############",
			"############..E..############",
			"############.....############",
			"##############.##############",
			"##############.##############",
			"##############.##############",
			"##############.##############",
			"##############D##############",
			"###.....p...........p.....###",
			"###.....p...........p.....###",
			"###..L..p..pp...pp..p..L..###",
			"###.....p...........p.....###",
			"###.......................###",
			"###pppp.pppppp.pppppp.pppp###",
			"###.....p...........p.....###",
			"###.....p.L.......L.p.....###",
			"###.....p...........p.....###",
			"###..p..p...........p..p..###",
			"###..p.................p..###",
			"###..p..p...........p..p..###",
			"###.....p...........p.....###",
			"###.....p.L.......L.p.....###",
			"###.....p...........p.....###",
			"###pppp.pppppp.pppppp.pppp###",
			"###.......................###",
			"###.....p...........p.....###",
			"###..L..p..pp...pp..p..L..###",
			"###.....p...........p.....###",
			"###.....p...........p.....###",
			"##############K##############",
			"##############.##############",
			"##############.##############",
			"##############.##############",
			"############.....############",
			"############..X..############",
			"############.....############",
			"#############################",
	};

	private static final Point ENTRY_DOOR = new Point( 14, 8 );
	private static final Point EXIT_DOOR  = new Point( 14, 30 );

	private static final Rect MANSION = new Rect( 3, 9, 26, 30 );

	//방은 벽 칸을 포함한 사각형. roomOf()는 벽 안쪽만 그 방으로 침
	public static final int HALL = 0;
	private static final Rect[] ROOMS = new Rect[]{
			new Rect( 8, 14, 21, 25 ),  //홀
			new Rect( 2, 8, 9, 15 ),    //별채 네 곳
			new Rect( 20, 8, 27, 15 ),
			new Rect( 2, 24, 9, 31 ),
			new Rect( 20, 24, 27, 31 ),
	};

	//홀을 두른 옷장 줄의 네 입구. 전투가 시작되면 옷장으로 메워지고, 3페이즈에 다른 옷장과 함께 타 없어짐
	private static final Point[] HALL_OPENINGS = new Point[]{
			new Point( 14, 14 ), new Point( 14, 24 ), new Point( 8, 19 ), new Point( 20, 19 ),
	};

	private static final Point HALL_CENTER = new Point( 14, 19 );
	private static final Point PERCH = new Point( 1, 19 );

	//앞의 넷이 홀 석등. 전투가 시작될 때는 이 넷만 꺼지고, 이 넷이 모두 켜져야 홀 전체가 밝아짐.
	//연막탄은 별채 석등까지 끔. 옷장을 태우고 홀 밖으로 나가도 어둠이 이어지게 하려는 것
	private static final int HALL_LANTERNS = 4;
	private static final Point[] LANTERNS = new Point[]{
			new Point( 10, 16 ), new Point( 18, 16 ), new Point( 10, 22 ), new Point( 18, 22 ),
			new Point( 5, 11 ), new Point( 23, 11 ), new Point( 5, 27 ), new Point( 23, 27 ),
	};

	//2페이즈에 솟아오르는 나무 장애물. 가운데 칸은 비워서 홀 안이 막다른 곳으로 갈리지 않게 함
	private static final Point[] RAISED_BARRICADES = new Point[]{
			new Point( 11, 17 ), new Point( 12, 17 ), new Point( 16, 17 ), new Point( 17, 17 ),
			new Point( 11, 21 ), new Point( 12, 21 ), new Point( 16, 21 ), new Point( 17, 21 ),
			new Point( 13, 19 ), new Point( 15, 19 ),
	};

	public static final int DARK_SIGHT = 2;
	private static final int LANTERN_RADIUS = 2;

	private static final int HIDE_MIN_DIST = 3;
	private static final int HIDE_MAX_DIST = 8;
	//1페이즈에 숨는 거리. 영웅의 어둠 시야 바로 밖이라 몇 걸음이면 닿음
	private static final int SHADOW_MIN_DIST = DARK_SIGHT + 1;
	private static final int SHADOW_MAX_DIST = 4;
	private static final int DECOY_SPACING = 3;
	private final int DECOYS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 4 : 3;
	private static final int DECOY_GAS = 100;

	private static final float BURNING_RAFTER_CHANCE = 0.25f;

	private ElementalOrb.Element element = ElementalOrb.Element.EMBER;

	public void setElement( ElementalOrb.Element element ) {
		this.element = element;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_RESIDENCE_SHINOBI;
	}

	//지형 효과 층이 석상 칸을 한 번 더 덧그리므로 관저 시트의 화분 대신 석등을 그린 시트를 씀
	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_SHINOBI;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_RESIDENCE;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_RESIDENCE;
	}

	@Override
	protected Class<?> textClass() {
		return ResidenceLevel.class;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.STATUE) return Messages.get( ElementalBossLevel.class, "statue_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.STATUE) return Messages.get( ElementalBossLevel.class, "statue_desc" );
		if (tile == Terrain.BARRICADE) return Messages.get( ElementalBossLevel.class, "barricade_desc" );
		return super.tileDesc( tile );
	}

	@Override
	public void playLevelMusic() {
		if (locked) {
			Music.INSTANCE.play( Assets.Music.PRISON_BOSS, true );
		} else {
			Music.INSTANCE.playTracks( PrisonLevel.PRISON_TRACK_LIST, PrisonLevel.PRISON_TRACK_CHANCES, false );
		}
	}

	@Override
	protected boolean build() {
		setSize( MAP[0].length(), MAP.length );

		int entrance = -1;
		int exit = -1;
		for (int y = 0; y < height(); y++) {
			for (int x = 0; x < width(); x++) {
				int cell = x + y * width();
				switch (MAP[y].charAt( x )) {
					case '.': map[cell] = Terrain.EMPTY; break;
					case 'p': map[cell] = Terrain.BOOKSHELF; break;
					case 'L': map[cell] = Terrain.STATUE; break;
					case 'D': map[cell] = Terrain.DOOR; break;
					case 'K': map[cell] = Terrain.LOCKED_DOOR; break;
					case 'E': map[cell] = Terrain.ENTRANCE; entrance = cell; break;
					case 'X': map[cell] = Terrain.EXIT; exit = cell; break;
					default:  map[cell] = Terrain.WALL; break;
				}
			}
		}

		transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT ) );

		return true;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
		ArrayList<Item> bonesItems = Bones.get();
		if (bonesItems != null) {
			int pos = entrance() + width();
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
		if (fighting) return randomFreeCell( roomInteriorCells( HALL ), ch );
		int entrance = entrance();
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = entrance + i;
			if (passable[cell] && Actor.findChar( cell ) == null) {
				return cell;
			}
		}
		return -1;
	}

	//fightTriggered는 영웅이 홀에 처음 들어갈 때 영구히 켜지고 초기화되지 않음
	//locked/fighting은 시노비가 죽으면 되돌아가서 최초 발동 판정에 쓸 수 없음
	//그러면 보스가 계속 다시 나오는 버그가 생김
	private boolean fightTriggered = false;
	private boolean fighting = false;
	private Shinobi shinobi;

	private ArrayList<Shinobi.Decoy> decoys = new ArrayList<>();

	private final boolean[] lanternLit = new boolean[LANTERNS.length];
	{
		Arrays.fill( lanternLit, true );
	}

	private boolean darkness = false;

	//전투가 시작될 때 시노비가 모습을 보인 홀 가운데. 그녀의 첫 턴까지 어둠 속에서도 영웅에게 보임
	private int revealedCell = -1;

	private boolean[] litCells;

	@Override
	public void occupyCell( Char ch ) {
		if (ch == Dungeon.hero) {
			if (!fightTriggered && roomOf( ch.pos ) == HALL) {
				startFight();
			} else if (darkness) {
				relightLanternsNear( ch.pos );
			} else if (!fightTriggered) {
				lockExitDoorBehind( ch.pos );
			}
		}
		super.occupyCell( ch );
	}

	//출시한 판에서 만든 층은 출구 쪽 저택 문이 잠기지 않은 문으로 저장돼 있다.
	//불러오자마자 잠그면 이미 문 아래쪽에 내려가 있던 영웅이 입구로 돌아갈 수 없어서, 문 위쪽에 들어선 뒤에 잠금
	private void lockExitDoorBehind( int heroPos ) {
		int door = pointToCell( EXIT_DOOR );
		if (map[door] == Terrain.DOOR && heroPos < door) {
			set( door, Terrain.LOCKED_DOOR );
			GameScene.updateMap( door );
		}
	}

	@Override
	public boolean bossLocked( int cell ) {
		return cell == pointToCell( EXIT_DOOR );
	}

	//Rect.inside()만 쓰면 홀 입구 칸도 홀로 판정돼서, 입구에 발만 걸쳐도 전투가 시작됨
	public int roomOf( int cell ) {
		Point p = cellToPoint( cell );
		for (int i = 0; i < ROOMS.length; i++) {
			Rect r = ROOMS[i];
			if (p.x > r.left && p.x < r.right - 1 && p.y > r.top && p.y < r.bottom - 1) return i;
		}
		return -1;
	}

	public ArrayList<Integer> roomInteriorCells( int room ) {
		Rect r = ROOMS[room];
		ArrayList<Integer> cells = new ArrayList<>();
		for (int y = r.top + 1; y < r.bottom - 1; y++) {
			for (int x = r.left + 1; x < r.right - 1; x++) {
				cells.add( x + width() * y );
			}
		}
		return cells;
	}

	private boolean inMansion( int cell ) {
		Point p = cellToPoint( cell );
		return MANSION.inside( p );
	}

	public int perchCell() {
		return pointToCell( PERCH );
	}

	private void startFight() {
		fightTriggered = true;
		fighting = true;
		seal();
		transitions.clear();
		set( pointToCell( ENTRY_DOOR ), Terrain.WALL );
		set( pointToCell( EXIT_DOOR ), Terrain.WALL );
		Mob.holdAllies( this );
		for (Point p : HALL_OPENINGS) {
			int cell = pointToCell( p );
			Char there = Actor.findChar( cell );
			if (there != null && !Mob.isHeld( there )) continue;
			set( cell, Terrain.BOOKSHELF );
			CellEmitter.get( cell ).burst( Speck.factory( Speck.DUST ), 4 );
		}
		buildFlagMaps();
		cleanWalls();
		GameScene.updateMap();
		Mob.restoreAllies( this, Dungeon.hero.pos );

		darkness = true;
		Arrays.fill( lanternLit, 0, HALL_LANTERNS, false );
		litCells = null;

		shinobi = new Shinobi();
		shinobi.pos = pointToCell( HALL_CENTER );
		CellSharing.makeRoom( shinobi.pos );
		shinobi.state = shinobi.HUNTING;
		GameScene.add( shinobi, 1 );
		revealedCell = shinobi.pos;

		forgetMap();

		shinobi.notice();
		CellEmitter.get( shinobi.pos ).burst( Speck.factory( Speck.WOOL ), 8 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );
		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Shinobi.class, "fight_start" ) );
		shinobi.greet();

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();

		//playLevelMusic()은 장면을 만들 때 한 번만 돌아서 영웅이 홀에 오기 훨씬 전임
		//그래서 여기서 locked를 true로 바꾸는 것만으로는 음악이 안 바뀜
		//텐구의 전투 시작과 같은 직접 호출(렌더 스레드로 미루는 것도 같음)
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( Assets.Music.PRISON_BOSS, true );
			}
		} );
	}

	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );

		if (c != Dungeon.hero || !darkness || c.buff( MagicalSight.class ) != null) return;

		boolean[] lit = litCells();
		for (int i = 0; i < fieldOfView.length; i++) {
			if (fieldOfView[i] && !lit[i] && i != revealedCell && distance( c.pos, i ) > DARK_SIGHT) {
				fieldOfView[i] = false;
			}
		}
	}

	public boolean isLit( int cell ) {
		return litCells()[cell];
	}

	private boolean[] litCells() {
		if (litCells == null || litCells.length != length()) {
			litCells = new boolean[length()];
			boolean[] light = new boolean[length()];
			for (int i = 0; i < LANTERNS.length; i++) {
				if (!lanternLit[i]) continue;
				Point p = LANTERNS[i];
				ShadowCaster.castShadow( p.x, p.y, width(), light, losBlocking, LANTERN_RADIUS );
				for (int c = 0; c < light.length; c++) {
					litCells[c] |= light[c];
				}
			}
			if (darkness && hallLanternsLit()) {
				for (int c : roomInteriorCells( HALL )) litCells[c] = true;
			}
		}
		return litCells;
	}

	private boolean hallLanternsLit() {
		for (int i = 0; i < HALL_LANTERNS; i++) {
			if (!lanternLit[i]) return false;
		}
		return true;
	}

	public boolean lanternLit( int index ) {
		return lanternLit[index];
	}

	//석등 빛이 닿는 칸이거나 켜진 석등 바로 둘레(벽 너머 포함)
	public boolean inLanternLight( int cell ) {
		if (isLit( cell )) return true;
		for (int i = 0; i < LANTERNS.length; i++) {
			if (lanternLit[i] && distance( cell, pointToCell( LANTERNS[i] ) ) <= LANTERN_RADIUS) return true;
		}
		return false;
	}

	private int lanternAt( int cell ) {
		for (int i = 0; i < LANTERNS.length; i++) {
			if (pointToCell( LANTERNS[i] ) == cell) return i;
		}
		return -1;
	}

	@Override
	public boolean isUnlitLantern( int cell ) {
		int i = lanternAt( cell );
		return darkness && i != -1 && !lanternLit[i];
	}

	//바로 옆에 선 채로 석등이 꺼졌을 때, 물러났다 다시 다가오지 않고 석등을 눌러 켬
	@Override
	public void lightLantern( int cell ) {
		if (!isUnlitLantern( cell )) return;
		kindle( lanternAt( cell ) );
		onLanternsRelit();
		Dungeon.observe();
	}

	public void revealShinobi( int cell ) {
		if (revealedCell == cell) return;
		revealedCell = cell;
		if (darkness) Dungeon.observe();
	}

	private void relightLanternsNear( int cell ) {
		boolean relit = false;
		for (int i = 0; i < LANTERNS.length; i++) {
			if (!lanternLit[i] && adjacent( cell, pointToCell( LANTERNS[i] ) )) {
				kindle( i );
				relit = true;
			}
		}
		if (relit) onLanternsRelit();
	}

	private void kindle( int index ) {
		lanternLit[index] = true;
		CellEmitter.get( pointToCell( LANTERNS[index] ) ).burst( FlameParticle.FACTORY, 6 );
	}

	private void onLanternsRelit() {
		litCells = null;
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
		if (hallLanternsLit() && shinobi != null) {
			GLog.p( GLog.MONSTER | GLog.DUNGEON, Messages.get( Shinobi.class, "hall_lit" ) );
			//드러난 시노비 위에 빈틈이 뜨려면 시야를 먼저 새로 고쳐 모습이 보여야 한다
			Dungeon.observe();
			shinobi.flushOut();
		} else {
			GLog.i( GLog.MONSTER | GLog.DUNGEON, Messages.get( Shinobi.class, "lantern_lit" ) );
		}
	}

	public void smokeOutLanterns() {
		for (int i = 0; i < LANTERNS.length; i++) {
			if (!lanternLit[i]) continue;
			lanternLit[i] = false;
			CellEmitter.get( pointToCell( LANTERNS[i] ) ).burst( Speck.factory( Speck.WOOL ), 6 );
		}
		litCells = null;
		for (int cell : roomInteriorCells( HALL )) {
			if (Random.Int( 4 ) == 0) CellEmitter.get( cell ).burst( Speck.factory( Speck.WOOL ), 2 );
		}
		Sample.INSTANCE.play( Assets.Sounds.PUFF );
		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Shinobi.class, "smoke_bomb" ) );
		Dungeon.observe();
	}

	//시노비가 숨거나 분신이 설 칸. 영웅과 적당히 떨어져 있고 표창이 닿는 칸을 고르되,
	//그런 칸이 없으면 조건을 하나씩 풀어서 항상 어딘가를 돌려줌
	public int hidingSpot( Char target, boolean preferDark, List<Integer> keepAwayFrom ) {
		return hidingSpot( target, preferDark, keepAwayFrom, HIDE_MIN_DIST, HIDE_MAX_DIST );
	}

	public int shadowSpot( Char target ) {
		return hidingSpot( target, true, new ArrayList<Integer>(), SHADOW_MIN_DIST, SHADOW_MAX_DIST );
	}

	private boolean hallSealed() {
		return fighting && map[pointToCell( HALL_OPENINGS[0] )] == Terrain.BOOKSHELF;
	}

	private int hidingSpot( Char target, boolean preferDark, List<Integer> keepAwayFrom, int minDist, int maxDist ) {
		ArrayList<Integer> best = new ArrayList<>();
		ArrayList<Integer> inRange = new ArrayList<>();
		ArrayList<Integer> any = new ArrayList<>();
		boolean hallOnly = hallSealed();

		for (int cell = 0; cell < length(); cell++) {
			if (!inMansion( cell ) || !passable[cell] || map[cell] == Terrain.DOOR
					|| traps.get( cell ) != null || Actor.findChar( cell ) != null
					|| (hallOnly && roomOf( cell ) != HALL)) {
				continue;
			}
			int dist = distance( cell, target.pos );
			if (dist < minDist) continue;

			boolean crowded = false;
			for (int other : keepAwayFrom) {
				if (distance( cell, other ) < DECOY_SPACING) {
					crowded = true;
					break;
				}
			}
			if (crowded) continue;

			any.add( cell );
			if (dist > maxDist) continue;
			if (new Ballistica( cell, target.pos, Ballistica.PROJECTILE ).collisionPos != target.pos) continue;
			inRange.add( cell );
			if (preferDark && inLanternLight( cell )) continue;
			best.add( cell );
		}

		if (!best.isEmpty()) return Random.element( best );
		if (!inRange.isEmpty()) return Random.element( inRange );
		if (!any.isEmpty()) return Random.element( any );
		return -1;
	}

	public void onPhaseTwo() {
		darkness = false;
		revealedCell = -1;
		Arrays.fill( lanternLit, true );

		for (Point p : RAISED_BARRICADES) {
			int cell = pointToCell( p );
			if (Actor.findChar( cell ) == null && heaps.get( cell ) == null && traps.get( cell ) == null) {
				set( cell, Terrain.BARRICADE );
				CellEmitter.get( cell ).burst( Speck.factory( Speck.DUST ), 4 );
			}
		}
		buildFlagMaps();
		cleanWalls();
		litCells = null;
		GameScene.updateMap();
		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Shinobi.class, "barricades" ) );

		reshuffle();
	}

	public void onPhaseThree() {
		clearDecoys();

		ArrayList<Integer> burnt = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (map[cell] == Terrain.BOOKSHELF || map[cell] == Terrain.BARRICADE) {
				set( cell, Terrain.EMBERS );
				burnt.add( cell );
			}
		}
		AreaBurst.show( burnt, CellParticles.Grain.FLAME );
		buildFlagMaps();
		cleanWalls();
		litCells = null;
		GameScene.updateMap();
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Shinobi.class, "burn" ) );

		Shinobi.triggerRockfall( shinobi, roomInteriorCells( HALL ), BURNING_RAFTER_CHANCE );
		Dungeon.observe();
	}

	public void reshuffle() {
		clearDecoys();
		forgetTarget();

		ArrayList<Integer> spots = new ArrayList<>();
		for (int i = 0; i <= DECOYS; i++) {
			int cell = hidingSpot( Dungeon.hero, false, spots );
			if (cell == -1) break;
			spots.add( cell );
		}
		if (spots.isEmpty()) return;

		int real = Random.Int( spots.size() );
		for (int i = 0; i < spots.size(); i++) {
			if (i == real) {
				shinobi.vanishTo( spots.get( i ) );
			} else {
				spawnDecoy( spots.get( i ) );
			}
		}
		Dungeon.observe();
		Dungeon.hero.checkVisibleMobs();
	}

	//영웅이 마지막으로 노린 대상은 체력 바가 더 크게 뜨고 투척 조준도 그 대상을 따라감.
	//자리를 다시 잡은 진짜에게 그게 남아 있으면 분신과 바로 구분되므로 끊음
	private void forgetTarget() {
		if (TargetHealthIndicator.instance != null && isShinobiOrDecoy( TargetHealthIndicator.instance.target() )) {
			TargetHealthIndicator.instance.target( null );
		}
		if (isShinobiOrDecoy( QuickSlotButton.lastTarget )) {
			QuickSlotButton.lastTarget = null;
		}
		Dungeon.hero.interrupt();
	}

	private static boolean isShinobiOrDecoy( Char ch ) {
		return ch instanceof Shinobi || ch instanceof Shinobi.Decoy;
	}

	private void spawnDecoy( int cell ) {
		Shinobi.Decoy decoy = new Shinobi.Decoy();
		//진짜 시노비의 체력 바와 똑같이 맞춤
		//안 그러면 한 대 치기도 전에 체력 바만 봐도 어느 쪽이 허수아비인지 알 수 있음
		decoy.HT = shinobi.HT;
		decoy.HP = shinobi.HP;
		decoy.pos = cell;
		decoy.state = decoy.HUNTING;
		GameScene.add( decoy, 1 );
		decoys.add( decoy );
		decoy.updateShimmer();
		if (heroFOV[cell]) CellEmitter.get( cell ).burst( Speck.factory( Speck.WOOL ), 6 );
	}

	public void onDecoyPopped( Shinobi.Decoy decoy ) {
		decoys.remove( decoy );
		if (shinobi != null && shinobi.isAlive()) {
			GameScene.add( Blob.seed( decoy.pos, DECOY_GAS, ToxicGas.class ) );
		}
	}

	private void clearDecoys() {
		for (Shinobi.Decoy decoy : decoys) {
			if (decoy.isAlive()) Actor.remove( decoy );
			mobs.remove( decoy );
			if (decoy.sprite != null) decoy.sprite.killAndErase();
		}
		decoys.clear();
	}

	@Override
	public void unseal() {
		super.unseal();

		fighting = false;
		darkness = false;
		revealedCell = -1;
		Arrays.fill( lanternLit, true );
		litCells = null;
		clearDecoys();

		//텐구의 WON 전환과 같은 페이드 아웃(PrisonBossLevel.progress() case FIGHT_ARENA 확인)
		//playLevelMusic()의 locked 검사는 다음에 실제로 호출될 때(예: 나중에 레벨에 다시 들어올 때)에야 일반 곡으로 돌아감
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

		//시노비가 걸어 둔 낙석과 폭탄은 그녀가 죽어도 떨어지지 않음
		//(Char.destroy()가 떼는 건 다른 캐릭터가 가진, 그를 대상으로 하는 버프뿐. 예: 매혹/두려움)
		//그대로 두면 먼지 낙하 효과와 예고가 영원히 남음
		if (shinobi != null) {
			shinobi.clearPendingStrikes();
		}

		set( pointToCell( ENTRY_DOOR ), Terrain.DOOR );
		set( pointToCell( EXIT_DOOR ), Terrain.DOOR );
		restoreMap();

		//entrance()/exit()은 transitions에서 찾는데 전투 중엔 비워 두어서 지도에서 직접 찾음
		transitions.add( new LevelTransition( this, findTerrain( Terrain.ENTRANCE ), LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, findTerrain( Terrain.EXIT ), LevelTransition.Type.REGULAR_EXIT ) );
	}

	private int findTerrain( int terrain ) {
		for (int cell = 0; cell < length(); cell++) {
			if (map[cell] == terrain) return cell;
		}
		return -1;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		for (int i = 0; i < LANTERNS.length; i++) {
			visuals.add( new LanternFlame( i, pointToCell( LANTERNS[i] ) ) );
		}
		return visuals;
	}

	private static class LanternFlame extends Emitter {

		private final int index;
		private final int pos;

		LanternFlame( int index, int pos ) {
			super();

			this.index = index;
			this.pos = pos;

			PointF p = DungeonTilemap.tileCenterToWorld( pos );
			pos( p.x - 1, p.y - 6, 2, 0 );

			pour( FlameParticle.FACTORY, 0.15f );

			add( new Halo( 16, 0xFFDDAA, 0.35f ).point( p.x, p.y - 5 ) );
		}

		@Override
		public void update() {
			if (visible = Dungeon.level instanceof ElementalBossLevel
					&& ((ElementalBossLevel) Dungeon.level).lanternLit( index )
					&& pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos]) {
				super.update();
			}
		}
	}

	private static final String ELEMENT = "element";
	private static final String FIGHT_TRIGGERED = "fight_triggered";
	private static final String FIGHTING = "fighting";
	private static final String LANTERNS_LIT = "lanterns_lit";
	private static final String DARKNESS = "darkness";
	private static final String REVEALED_CELL = "revealed_cell";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ELEMENT, element.name() );
		bundle.put( FIGHT_TRIGGERED, fightTriggered );
		bundle.put( FIGHTING, fighting );
		bundle.put( LANTERNS_LIT, lanternLit );
		bundle.put( DARKNESS, darkness );
		bundle.put( REVEALED_CELL, revealedCell );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		fightTriggered = bundle.getBoolean( FIGHT_TRIGGERED );
		fighting = bundle.getBoolean( FIGHTING );
		darkness = bundle.getBoolean( DARKNESS );
		if (bundle.contains( REVEALED_CELL )) revealedCell = bundle.getInt( REVEALED_CELL );
		if (bundle.contains( LANTERNS_LIT )) {
			boolean[] restored = bundle.getBooleanArray( LANTERNS_LIT );
			System.arraycopy( restored, 0, lanternLit, 0, Math.min( restored.length, lanternLit.length ) );
		}
		if (bundle.contains( ELEMENT )) {
			element = ElementalOrb.Element.valueOf( bundle.getString( ELEMENT ) );
		}
		if (fighting) {
			//몹은 레벨이 로드된 뒤에야 액터에 합류함
			for (Mob mob : mobs) {
				if (mob instanceof Shinobi) shinobi = (Shinobi) mob;
				else if (mob instanceof Shinobi.Decoy) decoys.add( (Shinobi.Decoy) mob );
			}
		}
	}
}

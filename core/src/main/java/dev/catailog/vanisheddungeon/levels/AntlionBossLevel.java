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
import dev.catailog.vanisheddungeon.actors.mobs.Antlion;
import dev.catailog.vanisheddungeon.actors.mobs.AntlionBoulder;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class AntlionBossLevel extends Level {

	{
		color1 = QuartzCavesLevel.LEAF_COLOR1;
		color2 = QuartzCavesLevel.LEAF_COLOR2;

		viewDistance = 12;
	}

	private static final int WIDTH  = 25;
	private static final int HEIGHT = 34;

	private static final int CX = 12;
	private static final int CY = 16;

	//중심에서의 거리 제곱. 반지름 약 10.5 안이 아레나이고 벽까지 모래가 깔림
	private static final int ARENA_R2 = 110;

	private static final int ARENA_RADIUS = 11;
	private static final int PIT_RADIUS = 10;

	private static final Point ENTRANCE_POINT = new Point( CX, 2 );
	private static final Point ENTRY_DOOR     = new Point( CX, CY - ARENA_RADIUS );
	private static final Point EXIT_DOOR      = new Point( CX, CY + ARENA_RADIUS );
	private static final Point EXIT_POINT     = new Point( CX, HEIGHT - 3 );

	public static final int CENTER = CX + CY * WIDTH;

	//2페이즈에 무너지는 바깥 디딤돌, 3페이즈에 무너지는 안쪽 디딤돌, 끝까지 남는 디딤돌
	private static final int[][] OUTER_STONES = { {0, -6}, {6, 0}, {0, 6}, {-6, 0} };
	private static final int[][] INNER_STONES = { {3, 3}, {-3, 3}, {3, -3}, {-3, -3} };
	private static final int[][] LASTING_STONES = {
			{4, 4}, {-4, 4}, {4, -4}, {-4, -4},
			{4, 0}, {-4, 0}, {0, 4}, {0, -4},
			{7, 3}, {-7, 3}, {7, -3}, {-7, -3},
			{3, 7}, {-3, 7}, {3, -7}, {-3, -7} };

	private static final int[][] BOULDERS = { {2, -5}, {5, 2}, {-2, 5}, {-5, -2} };

	private static final int ROCK_DROP_MIN_R2 = 25;
	private static final int ROCK_DROP_MAX_R2 = 50;

	private static final float SLIDE_TIME = 0.4f;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_QUARTZ_CAVES_ANTLION;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_QUARTZ_CAVES;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_QUARTZ_CAVES;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_QUARTZ_CAVES;
	}

	@Override
	protected Class<?> textClass() {
		return QuartzCavesLevel.class;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO:
				return Messages.get( AntlionBossLevel.class, "sand_name" );
			case Terrain.EMPTY_SP:
				return Messages.get( AntlionBossLevel.class, "stone_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO:
				return Messages.get( AntlionBossLevel.class, "sand_desc" );
			case Terrain.EMPTY_SP:
				return Messages.get( AntlionBossLevel.class, "stone_desc" );
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public void playLevelMusic() {
		if (locked) {
			if (BossHealthBar.isBleeding()) {
				Music.INSTANCE.play( Assets.Music.CAVES_BOSS_FINALE, true );
			} else {
				Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
			}
		} else {
			Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
		}
	}

	private static int dist2( int cell ) {
		return dist2( cell, CENTER );
	}

	private static int dist2( int a, int b ) {
		int dx = a % WIDTH - b % WIDTH;
		int dy = a / WIDTH - b / WIDTH;
		return dx*dx + dy*dy;
	}

	private int offset( int[] d ) {
		return CENTER + d[0] + d[1] * WIDTH;
	}

	@Override
	protected boolean build() {
		setSize( WIDTH, HEIGHT );

		Painter.fill( this, 0, 0, WIDTH, HEIGHT, Terrain.WALL );

		for (int cell = 0; cell < length(); cell++) {
			int d2 = dist2( cell );
			if (d2 <= ARENA_R2) {
				map[cell] = Terrain.EMPTY_DECO;
			}
		}

		for (int[][] stones : new int[][][]{ OUTER_STONES, INNER_STONES, LASTING_STONES }) {
			for (int[] d : stones) map[offset( d )] = Terrain.EMPTY_SP;
		}

		for (int cell = 0; cell < length(); cell++) {
			if (map[cell] != Terrain.WALL || dist2( cell ) > (ARENA_RADIUS+1)*(ARENA_RADIUS+1)) continue;
			for (int n : PathFinder.NEIGHBOURS4) {
				int c = cell + n;
				if (c >= 0 && c < length() && (map[c] == Terrain.EMPTY || map[c] == Terrain.EMPTY_DECO) && Random.Int( 6 ) == 0) {
					map[cell] = Terrain.WALL_DECO;
					break;
				}
			}
		}

		Painter.fill( this, CX-1, 1, 3, ENTRY_DOOR.y - 1, Terrain.EMPTY );
		Painter.set( this, ENTRANCE_POINT, Terrain.ENTRANCE );
		transitions.add( new LevelTransition( this, pointToCell( ENTRANCE_POINT ), LevelTransition.Type.REGULAR_ENTRANCE ) );

		Painter.fill( this, CX-2, EXIT_DOOR.y + 1, 5, HEIGHT - EXIT_DOOR.y - 2, Terrain.EMPTY );
		Painter.set( this, EXIT_POINT, Terrain.EXIT );
		transitions.add( new LevelTransition( this, pointToCell( EXIT_POINT ), LevelTransition.Type.REGULAR_EXIT ) );

		Painter.set( this, ENTRY_DOOR, Terrain.DOOR );
		Painter.set( this, EXIT_DOOR, Terrain.DOOR );

		CustomTilemap pit = new PitSand();
		pit.setRect( CX - PIT_RADIUS, CY - PIT_RADIUS, 2 * PIT_RADIUS + 1, 2 * PIT_RADIUS + 1 );
		customTiles.add( pit );

		return true;
	}

	@Override
	protected void createMobs() {
		for (int[] d : BOULDERS) {
			AntlionBoulder boulder = new AntlionBoulder();
			boulder.pos = offset( d );
			mobs.add( boulder );
		}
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
		if (fighting) return randomFreeCell( arenaCells(), ch );
		int entrance = entrance();
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = entrance + i;
			if (passable[cell] && Actor.findChar( cell ) == null) {
				return cell;
			}
		}
		return -1;
	}

	public boolean inArena( int cell ) {
		return cell >= 0 && cell < length() && dist2( cell ) <= ARENA_R2;
	}

	private ArrayList<Integer> arenaCells() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (inArena( cell )) cells.add( cell );
		}
		return cells;
	}

	public boolean isSand( int cell ) {
		return inArena( cell ) && map[cell] == Terrain.EMPTY_DECO;
	}

	public ArrayList<Integer> sandCells() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (isSand( cell )) cells.add( cell );
		}
		return cells;
	}

	public int toward( int cell, int target ) {
		return toward( cell, target, null );
	}

	//target에 가장 가까워지는 빈 이웃 칸. 누가 서 있는 칸은 건너뛰고 그다음으로 가까워지는 칸을 고름.
	//ignore가 서 있는 칸은 빈 칸으로 봄(그 자리를 떠난 뒤를 미리 계산할 때)
	public int toward( int cell, int target, Char ignore ) {
		if (!inArena( cell )) return -1;
		int best = -1;
		int bestD = dist2( cell, target );
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = cell + n;
			if (!inArena( c ) || solid[c]) continue;
			Char there = Actor.findChar( c );
			if (there != null && there != ignore) continue;
			int d = dist2( c, target );
			if (d < bestD) {
				bestD = d;
				best = c;
			}
		}
		return best;
	}

	//ch가 from 칸에 서 있을 때 다음 모래 흐름에 미끄러져 갈 칸. 미끄러지지 않으면 from
	public int slideDestination( Char ch, int from ) {
		if (!canSlide( ch ) || !isSand( from )) return from;
		int to = toward( from, CENTER, ch );
		return to == -1 ? from : to;
	}

	//모래 위에서 target 쪽으로 steps칸까지 끌어당김. 돌 위에 닿으면 거기서 멈춤
	public boolean pull( Char ch, int target, int steps ) {
		int from = ch.pos;
		int to = from;
		int moved = 0;
		while (moved < steps) {
			int next = toward( to, target );
			if (next == -1) break;
			to = next;
			moved++;
			if (!isSand( to )) break;
		}
		if (moved == 0) return false;
		Pushing.slide( ch, to, SLIDE_TIME * moved );
		return true;
	}

	//source에서 멀어지는 빈 이웃 칸으로 한 칸 밀쳐냄. 모래 칸이 있으면 모래 칸으로
	public boolean shoveAway( Char ch, int source ) {
		int best = -1;
		int bestScore = 0;
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = ch.pos + n;
			if (!inArena( c ) || !passable[c] || Actor.findChar( c ) != null) continue;
			int score = dist2( c, source ) - dist2( ch.pos, source );
			if (score <= 0) continue;
			if (isSand( c )) score += 1000;
			if (score > bestScore) {
				bestScore = score;
				best = c;
			}
		}
		if (best == -1) return false;
		Pushing.slide( ch, best, SLIDE_TIME );
		return true;
	}

	public void slideAll( ArrayList<Char> chars ) {
		pullAll( chars, CENTER, 1 );
	}

	//target에 가까운 것부터 옮겨야 바깥에 있던 것이 안쪽 칸이 비기 전에 막히지 않음
	public void pullAll( ArrayList<Char> chars, final int target, int steps ) {
		Collections.sort( chars, new Comparator<Char>() {
			@Override
			public int compare( Char a, Char b ) {
				return Integer.compare( dist2( a.pos, target ), dist2( b.pos, target ) );
			}
		} );
		for (Char ch : chars) {
			if (ch.isAlive()) pull( ch, target, steps );
		}
	}

	public void flow( int target ) {
		ArrayList<Char> movers = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (canSlide( ch ) && isSand( ch.pos )) movers.add( ch );
		}
		pullAll( movers, target, 1 );
	}

	public ArrayList<Integer> area3x3( int center ) {
		ArrayList<Integer> cells = new ArrayList<>();
		cells.add( center );
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = center + n;
			if (inArena( c ) && !solid[c]) cells.add( c );
		}
		return cells;
	}

	public static boolean canSlide( Char ch ) {
		return !(ch instanceof Antlion) && !(ch instanceof AntlionBoulder)
				&& !ch.flying && !ch.rooted
				&& !Char.hasProp( ch, Char.Property.IMMOVABLE );
	}

	public void crumbleStones( boolean inner ) {
		for (int[] d : inner ? INNER_STONES : OUTER_STONES) {
			int cell = offset( d );
			set( cell, Terrain.EMPTY_DECO );
			GameScene.updateMap( cell );
			CellEmitter.get( cell ).burst( Speck.factory( Speck.RUBBLE ), 4 );
		}
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
	}

	public int boulderCount() {
		int count = 0;
		for (Mob m : mobs) {
			if (m instanceof AntlionBoulder) count++;
		}
		return count;
	}

	public boolean canHoldBoulder( int cell ) {
		int d2 = dist2( cell );
		return isSand( cell ) && d2 >= ROCK_DROP_MIN_R2 && d2 <= ROCK_DROP_MAX_R2 && Actor.findChar( cell ) == null;
	}

	public void placeBoulder( int cell ) {
		AntlionBoulder boulder = new AntlionBoulder();
		boulder.pos = cell;
		GameScene.add( boulder );
		obstacleEnters( boulder );
		CellEmitter.get( cell ).burst( Speck.factory( Speck.RUBBLE ), 8 );
	}

	public void dropBoulders( int count ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int cell : sandCells()) {
			if (canHoldBoulder( cell )) candidates.add( cell );
		}
		Random.shuffle( candidates );
		for (int i = 0; i < count && i < candidates.size(); i++) {
			placeBoulder( candidates.get( i ) );
		}
		if (count > 0 && !candidates.isEmpty()) {
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( AntlionBossLevel.class, "rocks_fall" ) );
		}
	}

	public void clearBoulders() {
		for (Mob m : new ArrayList<>( mobs )) {
			if (m instanceof AntlionBoulder) ((AntlionBoulder) m).shatter();
		}
	}

	//가운데로 갈수록 어두워지는 구덩이 그늘. 디딤돌 칸은 비워 그늘에 덮이지 않게 하고, 디딤돌이 무너져 모래가 되면 그 칸도 덮는다
	public static class PitSand extends CustomTilemap {

		//모래 구덩이라 물이 고이지 않고 흘러내린다. 그늘을 칠하지 않은 디딤돌에는 물이 든다
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return artTiles( Dungeon.level )[tileX + tileY * tileW] < 0;
		}

		{
			texture = Assets.Environment.ANTLION_PIT;
		}

		private static final int TEXTURE_WIDTH = 512;

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = mapSimpleImage( 0, 0, TEXTURE_WIDTH );
			for (int i = 0; i < data.length; i++) {
				if (!shaded( level, tileX + i % tileW + (tileY + i / tileW) * level.width() )) data[i] = -1;
			}
			return data;
		}

		private static boolean shaded( Level level, int cell ) {
			if (!(level instanceof AntlionBossLevel)) return false;
			AntlionBossLevel pit = (AntlionBossLevel) level;
			return pit.isSand( cell ) || pit.inArena( cell ) && pit.drawnBeneath( cell ) == Terrain.EMPTY_DECO;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			int x = cell % Dungeon.level.width() - tileX;
			int y = cell / Dungeon.level.width() - tileY;
			int tile = shaded( Dungeon.level, cell ) ? x + y * TEXTURE_WIDTH / SIZE : -1;
			if (data[x + y * tileW] == tile) return false;
			data[x + y * tileW] = tile;
			return true;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

	}

	private boolean fightTriggered = false;
	private boolean fighting = false;

	public boolean fighting() {
		return fighting;
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch == Dungeon.hero && !fightTriggered && dist2( ch.pos ) <= ARENA_R2) {
			startFight();
		}
	}

	private void setDoors( int terrain ) {
		set( pointToCell( ENTRY_DOOR ), terrain );
		set( pointToCell( EXIT_DOOR ), terrain );
		buildFlagMaps();
		cleanWalls();
		GameScene.updateMap( pointToCell( ENTRY_DOOR ) );
		GameScene.updateMap( pointToCell( EXIT_DOOR ) );
	}

	private void startFight() {
		fightTriggered = true;
		fighting = true;
		seal();
		transitions.clear();
		setDoors( Terrain.WALL );

		int door = pointToCell( ENTRY_DOOR );
		Mob.holdAllies( this, door );
		Mob.restoreAllies( this, Dungeon.hero.pos, door );

		CellSharing.makeRoom( CENTER );
		Antlion boss = new Antlion();
		boss.pos = CENTER;
		GameScene.add( boss );
		CellEmitter.get( CENTER ).burst( Speck.factory( Speck.RUBBLE ), 12 );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		boss.notice();

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
			}
		} );
	}

	@Override
	public void unseal() {
		super.unseal();

		fighting = false;
		clearBoulders();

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

		setDoors( Terrain.DOOR );

		transitions.add( new LevelTransition( this, pointToCell( ENTRANCE_POINT ), LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, pointToCell( EXIT_POINT ), LevelTransition.Type.REGULAR_EXIT ) );

		Dungeon.observe();
	}

	private static final String FIGHT_TRIGGERED = "fight_triggered";
	private static final String FIGHTING = "fighting";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FIGHT_TRIGGERED, fightTriggered );
		bundle.put( FIGHTING, fighting );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		fightTriggered = bundle.getBoolean( FIGHT_TRIGGERED );
		fighting = bundle.getBoolean( FIGHTING );
	}

	//광부 랜턴 기둥은 석영 계열 시트마다 그림이 달라 장식 시트 한 칸에 담을 수 없다
	@Override
	protected boolean drawsApart( int terrain ) {
		return terrain != Terrain.STATUE_SP;
	}

	@Override
	protected boolean quartzRegion() {
		return true;
	}
}

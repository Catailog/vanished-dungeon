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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.PangaionHeartstone;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.quest.ThracianPickaxe;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.PangaionLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.PangaionRaisedSprite;
import dev.catailog.vanisheddungeon.sprites.PangaionSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class Pangaion extends Mob {

	private static final int CLOSE_AFTER = 5;
	private static final int CLOSE_EVERY = 5;
	private static final int CLOSE_EVERY_NODES = 3;
	private static final int CLOSE_MAX = 6;

	private static final int PUSH_EVERY = 4;
	private static final int PUSH_FRONTS = 3;
	private static final int PUSH_RANGE = 4;

	private static final int RING_EVERY = 6;
	private static final int BREATH_EVERY = 8;
	private static final int LAST_RING = 12;
	private static final int BREATH_KEEP = 2;
	private static final int BREATH_TUNNELS = 3;
	private static final int BREATH_TUNNEL_STEPS = 22;
	private static final int BREATH_VEINS = 6;
	private static final int HEART_MIN = 4;
	private static final int HEART_MAX = 7;

	private static final int[] SUMMONS = { 2, 3, 4 };
	private static final int[] ROCKS = { 6, 8, 10 };
	private static final int ROCKFALL_RANGE = 2;
	private static final int ROCKFALL_PARALYSIS = 3;

	private static final int FAULT_SHIFT = 2;
	private static final int FAULT_REACH = 6;
	private static final int BARRIER_MIN = 1;
	private static final int BARRIER_MAX = 2;

	private static final int[] CLOSE_DMG = { 10, 15 };
	private static final int[] ROCKFALL_DMG = { 25, 35 };
	private static final int[] CRUSH_DMG = { 30, 45 };
	private static final int[] FAULT_DMG = { 15, 25 };
	private static final int[] RING_DMG = { 20, 30 };

	private static final float WEAK_FACTOR = 2f;
	private static final float PHASE_THREE_ROCK_FACTOR = 0.5f;

	private static final int TELEGRAPH = 0xFF0000;

	private final HiddenBossThresholds thresholds = new HiddenBossThresholds();

	private boolean started = false;
	private int turns = 0;
	private HashMap<Integer, Integer> dug = new HashMap<>();
	private int ring = PangaionLevel.MARGIN;
	private int heart = -1;
	private int lastHitCell = -1;

	private ArrayList<Runnable> pending = new ArrayList<>();
	private boolean casting = false;
	private boolean blowLanding = false;
	private Emitter heartGlow;

	{
		spriteClass = PangaionSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 750 : 500;
		EXP = 60;
		defenseSkill = 0;

		alignment = Alignment.NEUTRAL;
		state = PASSIVE;

		properties.add( Property.BOSS );
		properties.add( Property.IMMOVABLE );
		properties.add( Property.STATIC );
		properties.add( Property.INORGANIC );
	}

	private static PangaionLevel mine() {
		return (PangaionLevel) Dungeon.level;
	}

	int phase() {
		return thresholds.phase();
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return casting || super.isInvulnerable( effect );
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	void takeBlow( int dmg, Object src, int cell ) {
		lastHitCell = cell;
		blowLanding = true;
		damage( dmg, src );
		blowLanding = false;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!blowLanding) return;
		int floor = HiddenBossThresholds.nextThresholdHp( HP, HT );
		super.damage( HiddenBossThresholds.cappedDamage( HP, HT, dmg ), src );
		if (floor >= 0 && isAlive() && HP < floor) HP = floor;
		if (isAlive()) onHealthChanged();
	}

	private void onHealthChanged() {
		final int slot = thresholds.update( HP, HT, !casting );
		if (slot < 0) return;

		//임계점을 넘긴 타격의 처리가 끝난 뒤에 패턴을 보임
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				cast( slot );
				return true;
			}
		} );
	}

	private void cast( int slot ) {
		if (!isAlive() || casting) return;
		boolean quartz = mine().quartz;
		switch (thresholds.phase()) {
			case 1:
				if (quartz) growSprouts( slot );
				else warnRockfall( slot );
				break;
			case 2:
				if (quartz) {
					warnShatter( slot );
					warnBarrier();
				} else {
					warnFault( slot );
				}
				break;
			case 3:
				warnBreath( true );
				break;
			default:
				break;
		}
	}

	@Override
	protected boolean act() {
		if (!started) begin();
		turns++;
		if (heart >= 0 && heartGlow == null) showHeart();

		ArrayList<Runnable> due = pending;
		pending = new ArrayList<>();
		casting = false;
		for (Runnable step : due) {
			if (isAlive()) step.run();
		}
		if (!due.isEmpty()) afterTerrainChange();

		int every = raisedAlive( VeinNode.class ) ? CLOSE_EVERY_NODES : CLOSE_EVERY;
		if (turns % every == 0) warnClose();
		if (phase() >= 2 && turns % PUSH_EVERY == 0) warnPush();
		if (phase() >= 3 && turns % RING_EVERY == 0) warnRing();
		if (phase() >= 3 && turns % BREATH_EVERY == 0) warnBreath( false );

		spend( TICK );
		return true;
	}


	public static void onMined( int cell, int terrain ) {
		Pangaion boss = live();
		if (boss != null) boss.mined( cell, terrain );
	}

	private void mined( int cell, int terrain ) {
		dug.put( cell, turns );

		ThracianPickaxe pick = Dungeon.hero.belongings.getItem( ThracianPickaxe.class );
		if (pick == null) return;

		float factor = 1f;
		if (cell == heart || terrain == mine().weakTerrain()) factor = WEAK_FACTOR;
		if (phase() >= 3 && cell != heart) factor *= PHASE_THREE_ROCK_FACTOR;

		boolean wasHeart = cell == heart;
		takeBlow( Math.max( 1, Math.round( pick.damageRoll( Dungeon.hero ) * factor ) ), pick, cell );
		if (wasHeart && isAlive()) moveHeart();
	}


	private void warn( Collection<Integer> cells ) {
		if (sprite != null && sprite.parent != null) {
			for (int cell : cells) {
				sprite.parent.add( new TargetedCell( cell, TELEGRAPH, 1 ) );
			}
		}
		Dungeon.hero.interrupt();
	}

	private static boolean openCell( int cell ) {
		return Dungeon.level.passable[cell];
	}

	private static boolean isRock( int terrain ) {
		return terrain == Terrain.WALL || terrain == Terrain.WALL_DECO
				|| terrain == Terrain.MINE_CRYSTAL || terrain == Terrain.MINE_BOULDER;
	}

	private static int ringOf( int cell ) {
		int w = Dungeon.level.width();
		int h = Dungeon.level.height();
		int x = cell % w;
		int y = cell / w;
		return Math.min( Math.min( x, y ), Math.min( w - 1 - x, h - 1 - y ) );
	}

	private void warnClose() {
		final ArrayList<Integer> cells = new ArrayList<>();
		for (Map.Entry<Integer, Integer> e : dug.entrySet()) {
			int cell = e.getKey();
			if (turns - e.getValue() >= CLOSE_AFTER && openCell( cell ) && !mine().protectedCell( cell )
					&& cell != pos) {
				cells.add( cell );
			}
		}
		if (cells.isEmpty()) return;
		final int hero = Dungeon.hero.pos;
		cells.sort( ( a, b ) -> Dungeon.level.distance( a, hero ) - Dungeon.level.distance( b, hero ) );
		while (cells.size() > CLOSE_MAX) cells.remove( cells.size() - 1 );

		warn( cells );
		pending.add( () -> {
			closeCells( cells, Terrain.WALL, CLOSE_DMG );
			for (int cell : cells) dug.remove( cell );
		} );
	}

	private void closeCells( Collection<Integer> cells, int terrain, int[] dmg ) {
		HashSet<Integer> closed = new HashSet<>();
		for (int cell : cells) {
			if (!openCell( cell ) || mine().protectedCell( cell )) continue;
			Level.set( cell, terrain );
			GameScene.updateMap( cell );
			CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 2 );
			closed.add( cell );
		}
		for (int cell : closed) evict( cell, dmg );
		if (!closed.isEmpty()) {
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			Camera.main.shake( 1, 0.3f );
		}
	}

	private void evict( int cell, int[] dmg ) {
		Char ch = Actor.findChar( cell );
		Heap heap = Dungeon.level.heaps.get( cell );
		if ((ch == null || ch == this) && heap == null) return;

		int dest = nearestFree( cell );

		if (ch != null && ch != this) {
			if (dest < 0 || Char.hasProp( ch, Property.IMMOVABLE )) {
				if (ch == Dungeon.hero) {
					ch.damage( Random.NormalIntRange( CRUSH_DMG[0], CRUSH_DMG[1] ), this );
				} else {
					ch.die( this );
				}
			} else {
				moveChar( ch, dest );
				if (dmg != null) hurt( ch, dmg );
			}
		}

		if (heap != null && dest >= 0) {
			Item item;
			while ((item = heap.pickUp()) != null) {
				Dungeon.level.drop( item, dest ).sprite.drop( cell );
			}
		}
	}

	private static int nearestFree( int cell ) {
		PathFinder.buildDistanceMap( cell, Dungeon.level.passable );
		int best = -1;
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (c == cell || !Dungeon.level.passable[c] || Actor.findChar( c ) != null) continue;
			if (PathFinder.distance[c] == Integer.MAX_VALUE) continue;
			if (best < 0 || PathFinder.distance[c] < PathFinder.distance[best]) best = c;
		}
		if (best >= 0) return best;
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (c == cell || !Dungeon.level.passable[c] || Actor.findChar( c ) != null) continue;
			if (best < 0 || Dungeon.level.distance( c, cell ) < Dungeon.level.distance( best, cell )) best = c;
		}
		return best;
	}

	private static void moveChar( Char ch, int dest ) {
		Actor.add( new Pushing( ch, ch.pos, dest ) );
		ch.pos = dest;
		Dungeon.level.occupyCell( ch );
		if (ch == Dungeon.hero) Dungeon.hero.interrupt();
	}

	private void hurt( Char ch, int[] dmg ) {
		if (ch.isAlive()) ch.damage( Random.NormalIntRange( dmg[0], dmg[1] ), this );
	}

	//각 패턴이 바꾼 칸을 직접 다시 그림(일부는 하나씩 순서대로, revealOneByOne 참고).
	//여기서 지도 전체를 다시 그리면 변화가 한꺼번에 보이게 됨
	private void afterTerrainChange() {
		GameScene.updateMap();
		Dungeon.observe();
		Dungeon.hero.checkVisibleMobs();
	}

	private void warnRockfall( int slot ) {
		Hero hero = Dungeon.hero;
		ArrayList<Integer> around = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (openCell( c ) && !mine().protectedCell( c ) && Dungeon.level.distance( c, hero.pos ) <= ROCKFALL_RANGE) {
				around.add( c );
			}
		}
		ArrayList<Integer> safe = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8) {
			if (around.contains( hero.pos + i )) safe.add( hero.pos + i );
		}
		if (!safe.isEmpty()) around.remove( Random.element( safe ) );

		final ArrayList<Integer> cells = new ArrayList<>();
		while (cells.size() < ROCKS[slot] && !around.isEmpty()) {
			cells.add( around.remove( Random.Int( around.size() ) ) );
		}
		if (cells.isEmpty()) return;

		casting = true;
		warn( cells );
		pending.add( () -> rockfall( cells, slot ) );
	}

	private void rockfall( ArrayList<Integer> cells, int slot ) {
		ArrayList<Integer> boulders = new ArrayList<>();
		for (int cell : cells) {
			CellEmitter.get( cell ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 );
			Char ch = Actor.findChar( cell );
			if (ch != null && ch != this) {
				hurt( ch, ROCKFALL_DMG );
				if (ch.isAlive()) Buff.prolong( ch, Paralysis.class, ROCKFALL_PARALYSIS );
			} else if (openCell( cell ) && Dungeon.level.heaps.get( cell ) == null) {
				Level.set( cell, Terrain.MINE_BOULDER );
				GameScene.updateMap( cell );
				boulders.add( cell );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		Camera.main.shake( 3, 0.7f );

		for (int i = 0; i < SUMMONS[slot] && !boulders.isEmpty(); i++) {
			int cell = boulders.remove( Random.Int( boulders.size() ) );
			Level.set( cell, Terrain.EMPTY );
			GameScene.updateMap( cell );
			raise( new RubbleLump(), cell );
		}
	}

	private void growSprouts( int slot ) {
		Hero hero = Dungeon.hero;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			int d = Dungeon.level.distance( c, hero.pos );
			if (d >= 2 && d <= 4 && openCell( c ) && Actor.findChar( c ) == null && !mine().protectedCell( c )) {
				cells.add( c );
			}
		}
		for (int i = 0; i < SUMMONS[slot] && !cells.isEmpty(); i++) {
			raise( new CrystalSprout(), cells.remove( Random.Int( cells.size() ) ) );
		}
		Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		Dungeon.hero.interrupt();
	}

	private void warnFault( int slot ) {
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		int hx = hero.pos % w;
		int hy = hero.pos / w;

		for (int tries = 0; tries < 8; tries++) {
			final boolean vertical = Random.Int( 2 ) == 0;
			final int line = (vertical ? hx : hy) + (Random.Int( 2 ) == 0 ? -1 : 1);
			final int side = Random.Int( 2 ) == 0 ? -1 : 1;
			final int shift = Random.Int( 2 ) == 0 ? -FAULT_SHIFT : FAULT_SHIFT;

			final HashSet<Integer> region = new HashSet<>();
			boolean touchesStairs = false;
			for (int a = 1; a <= FAULT_REACH; a++) {
				for (int b = -FAULT_REACH; b <= FAULT_REACH; b++) {
					int x = vertical ? line + side * a : hx + b;
					int y = vertical ? hy + b : line + side * a;
					if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
					int cell = x + y * w;
					if (!mine().insideCarving( cell )) continue;
					if (mine().protectedCell( cell )) touchesStairs = true;
					region.add( cell );
				}
			}
			if (touchesStairs || region.isEmpty()) continue;

			ArrayList<Integer> lineCells = new ArrayList<>();
			for (int b = -FAULT_REACH; b <= FAULT_REACH; b++) {
				int x = vertical ? line : hx + b;
				int y = vertical ? hy + b : line;
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				lineCells.add( x + y * w );
			}

			casting = true;
			warn( lineCells );
			final int step = vertical ? shift * w : shift;
			pending.add( () -> fault( region, step, lineCells, slot ) );
			return;
		}
	}

	private void fault( HashSet<Integer> region, int step, ArrayList<Integer> lineCells, int slot ) {
		int[] map = Dungeon.level.map;
		HashMap<Integer, Integer> moved = new HashMap<>();
		for (int cell : region) {
			int from = cell - step;
			moved.put( cell, region.contains( from ) ? map[from] : Terrain.WALL );
		}

		HashMap<Char, Integer> riders = new HashMap<>();
		ArrayList<Heap> heaps = new ArrayList<>();
		for (int cell : region) {
			Char ch = Actor.findChar( cell );
			if (ch != null && ch != this) riders.put( ch, cell );
			Heap heap = Dungeon.level.heaps.get( cell );
			if (heap != null) heaps.add( heap );
		}

		HashMap<Integer, Integer> movedDug = new HashMap<>();
		for (Map.Entry<Integer, Integer> e : moved.entrySet()) {
			Level.set( e.getKey(), e.getValue() );
			GameScene.updateMap( e.getKey() );
			if (dug.containsKey( e.getKey() - step ) && region.contains( e.getKey() - step )) {
				movedDug.put( e.getKey(), dug.get( e.getKey() - step ) );
			}
		}
		for (int cell : region) dug.remove( cell );
		dug.putAll( movedDug );

		for (Map.Entry<Char, Integer> e : riders.entrySet()) {
			Char ch = e.getKey();
			int dest = e.getValue() + step;
			if (region.contains( dest ) && openCell( dest ) && Actor.findChar( dest ) == null
					&& !Char.hasProp( ch, Property.IMMOVABLE )) {
				moveChar( ch, dest );
				hurt( ch, FAULT_DMG );
			} else if (!openCell( ch.pos )) {
				evict( ch.pos, FAULT_DMG );
			}
		}
		for (Heap heap : heaps) {
			if (!openCell( heap.pos )) evict( heap.pos, null );
		}

		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		Camera.main.shake( 4, 0.8f );

		ArrayList<Integer> edge = new ArrayList<>();
		for (int cell : lineCells) {
			for (int i : PathFinder.NEIGHBOURS9) {
				int c = cell + i;
				if (c >= 0 && c < Dungeon.level.length() && openCell( c ) && Actor.findChar( c ) == null
						&& !mine().protectedCell( c ) && !edge.contains( c )) {
					edge.add( c );
				}
			}
		}
		for (int i = 0; i < SUMMONS[slot] && !edge.isEmpty(); i++) {
			raise( new VeinNode(), edge.remove( Random.Int( edge.size() ) ) );
		}
	}

	private void warnShatter( int slot ) {
		final int hero = Dungeon.hero.pos;
		final ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (Dungeon.level.map[c] == Terrain.MINE_CRYSTAL && mine().insideCarving( c )) cells.add( c );
		}
		cells.sort( ( a, b ) -> Dungeon.level.distance( a, hero ) - Dungeon.level.distance( b, hero ) );
		while (cells.size() > 2 * SUMMONS[slot]) cells.remove( cells.size() - 1 );
		if (cells.isEmpty()) return;

		casting = true;
		warn( cells );
		pending.add( () -> {
			for (int cell : cells) {
				if (Dungeon.level.map[cell] != Terrain.MINE_CRYSTAL) continue;
				Splash.at( cell, 0xFFFFFF, 5 );
				Level.set( cell, Terrain.EMPTY );
				GameScene.updateMap( cell );
			}
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
			for (int i = 0; i < SUMMONS[slot] && i < cells.size(); i++) {
				if (openCell( cells.get( i ) ) && Actor.findChar( cells.get( i ) ) == null) {
					raise( new CrystalShard(), cells.get( i ) );
				}
			}
		} );
	}

	private void warnBarrier() {
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		int hx = hero.pos % w;
		int hy = hero.pos / w;

		boolean vertical = Random.Int( 2 ) == 0;
		int line = (vertical ? hx : hy) + (Random.Int( 2 ) == 0 ? -1 : 1) * Random.IntRange( BARRIER_MIN, BARRIER_MAX );

		final ArrayList<Integer> cells = new ArrayList<>();
		for (int b = -FAULT_REACH; b <= FAULT_REACH; b++) {
			int x = vertical ? line : hx + b;
			int y = vertical ? hy + b : line;
			if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
			int cell = x + y * w;
			if (mine().insideCarving( cell ) && openCell( cell ) && !mine().protectedCell( cell )) cells.add( cell );
		}
		if (cells.isEmpty()) return;

		casting = true;
		warn( cells );
		pending.add( () -> {
			closeCells( cells, Terrain.MINE_CRYSTAL, FAULT_DMG );
			for (int cell : cells) dug.remove( cell );
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		} );
	}

	private void warnPush() {
		Hero hero = Dungeon.hero;
		ArrayList<int[]> fronts = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (!openCell( c ) || mine().protectedCell( c ) || Dungeon.level.distance( c, hero.pos ) > PUSH_RANGE) {
				continue;
			}
			int toward = towardHero( c, hero.pos );
			if (toward == 0) continue;
			int behind = c - toward;
			if (behind >= 0 && behind < Dungeon.level.length() && isRock( Dungeon.level.map[behind] )
					&& mine().insideCarving( c )) {
				fronts.add( new int[]{ c, toward } );
			}
		}
		if (fronts.isEmpty()) return;

		final ArrayList<int[]> chosen = new ArrayList<>();
		ArrayList<Integer> cells = new ArrayList<>();
		while (chosen.size() < PUSH_FRONTS && !fronts.isEmpty()) {
			int[] f = fronts.remove( Random.Int( fronts.size() ) );
			chosen.add( f );
			cells.add( f[0] );
		}
		warn( cells );
		pending.add( () -> {
			for (int[] f : chosen) creep( f[0], f[1] );
		} );
	}

	private static int towardHero( int cell, int hero ) {
		if (cell == hero) {
			for (int i : PathFinder.NEIGHBOURS4) {
				if (isRock( Dungeon.level.map[cell - i] )) return i;
			}
			return 0;
		}
		int best = 0;
		for (int i : PathFinder.NEIGHBOURS4) {
			if (best == 0 || Dungeon.level.distance( cell + i, hero ) < Dungeon.level.distance( cell + best, hero )) {
				best = i;
			}
		}
		return best;
	}

	private void creep( int cell, int step ) {
		if (!openCell( cell )) return;
		Char ch = Actor.findChar( cell );
		if (ch != null && ch != this) {
			int next = cell + step;
			if (openCell( next ) && Actor.findChar( next ) == null && !Char.hasProp( ch, Property.IMMOVABLE )) {
				moveChar( ch, next );
			} else {
				hurt( ch, CRUSH_DMG );
				return;
			}
		}
		Level.set( cell, Terrain.WALL );
		GameScene.updateMap( cell );
		dug.remove( cell );
		CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 3 );
		evict( cell, null );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.6f );
	}

	private void warnRing() {
		while (ring <= LAST_RING) {
			final ArrayList<Integer> cells = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++) {
				if (ringOf( c ) == ring && openCell( c ) && !mine().protectedCell( c )) cells.add( c );
			}
			if (cells.isEmpty()) {
				ring++;
				continue;
			}
			warn( cells );
			pending.add( () -> {
				closeCells( cells, Terrain.WALL, RING_DMG );
				ring++;
			} );
			return;
		}
	}

	private void warnBreath( boolean fromThreshold ) {
		final int hero = Dungeon.hero.pos;
		final ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (openCell( c ) && !mine().protectedCell( c ) && Dungeon.level.distance( c, hero ) > BREATH_KEEP) {
				cells.add( c );
			}
		}
		if (fromThreshold) casting = true;
		warn( cells );
		pending.add( this::breathe );
	}

	private void breathe() {
		ArrayList<Integer> open = new ArrayList<>();
		int hero = Dungeon.hero.pos;
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (openCell( c ) && !mine().protectedCell( c ) && Dungeon.level.distance( c, hero ) > BREATH_KEEP) {
				open.add( c );
			}
		}
		closeCells( open, Terrain.WALL, RING_DMG );
		dug.clear();

		for (int t = 0; t < BREATH_TUNNELS; t++) {
			int cell = hero;
			for (int s = 0; s < BREATH_TUNNEL_STEPS; s++) {
				int next = cell + PathFinder.NEIGHBOURS4[Random.Int( 4 )];
				if (!mine().insideCarving( next ) || ringOf( next ) < ring || next == heart) continue;
				cell = next;
				if (isRock( Dungeon.level.map[cell] )) {
					Level.set( cell, Terrain.EMPTY );
					GameScene.updateMap( cell );
				}
			}
		}

		ArrayList<Integer> walls = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (Dungeon.level.map[c] == Terrain.WALL && mine().insideCarving( c ) && ringOf( c ) >= ring
					&& touchesOpen( c )) {
				walls.add( c );
			}
		}
		for (int i = 0; i < BREATH_VEINS && !walls.isEmpty(); i++) {
			int cell = walls.remove( Random.Int( walls.size() ) );
			Level.set( cell, mine().weakTerrain() );
			GameScene.updateMap( cell );
		}

		moveHeart();
		Camera.main.shake( 2, 1f );
	}

	private static boolean touchesOpen( int cell ) {
		for (int i : PathFinder.NEIGHBOURS4) {
			if (Dungeon.level.passable[cell + i]) return true;
		}
		return false;
	}

	private void moveHeart() {
		if (heartGlow != null) {
			heartGlow.on = false;
			heartGlow = null;
		}
		int hero = Dungeon.hero.pos;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			int d = Dungeon.level.distance( c, hero );
			if (d >= HEART_MIN && d <= HEART_MAX && Dungeon.level.map[c] == Terrain.WALL
					&& mine().insideCarving( c ) && ringOf( c ) >= ring && !mine().protectedCell( c )) {
				cells.add( c );
			}
		}
		if (cells.isEmpty()) {
			for (int c = 0; c < Dungeon.level.length(); c++) {
				if (Dungeon.level.map[c] == Terrain.WALL && mine().insideCarving( c ) && ringOf( c ) >= ring) {
					cells.add( c );
				}
			}
		}
		heart = cells.isEmpty() ? -1 : Random.element( cells );
		if (heart < 0) return;
		Level.set( heart, mine().weakTerrain() );
		GameScene.updateMap( heart );
		showHeart();
	}

	private void showHeart() {
		if (heart < 0 || sprite == null || sprite.parent == null) return;
		heartGlow = CellEmitter.get( heart );
		heartGlow.pour( Speck.factory( Speck.LIGHT ), 0.4f );
	}


	private void raise( Raised raised, int cell ) {
		raised.pos = cell;
		GameScene.add( raised );
		CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 4 );
		Dungeon.hero.checkVisibleMobs();
	}

	private static boolean raisedAlive( Class<? extends Raised> kind ) {
		for (Mob m : Dungeon.level.mobs) {
			if (kind.isInstance( m ) && m.isAlive()) return true;
		}
		return false;
	}

	private static void clearRaised() {
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m instanceof Raised) {
				if (m.sprite != null) CellEmitter.get( m.pos ).burst( Speck.factory( Speck.ROCK ), 4 );
				m.destroy();
				if (m.sprite != null) m.sprite.killAndErase();
			}
		}
	}


	private static Pangaion live() {
		if (!(Dungeon.level instanceof PangaionLevel)) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Pangaion && m.isAlive()) return (Pangaion) m;
		}
		return null;
	}

	public static boolean fightActive() {
		return live() != null;
	}

	public static Pickaxe faithfulPickaxe( Hero hero ) {
		if (Statistics.pangaionDone || hero.buff( AscensionChallenge.class ) == null) return null;
		for (Item item : hero.belongings) {
			if (item instanceof Pickaxe && !(item instanceof ThracianPickaxe) && ((Pickaxe) item).keptSinceReturned) {
				return (Pickaxe) item;
			}
		}
		return null;
	}

	public static void tradeForThracian( Hero hero ) {
		Pickaxe pick = faithfulPickaxe( hero );
		if (pick == null) return;
		ThracianPickaxe thracian = ThracianPickaxe.from( pick );
		pick.detachAll( hero.belongings.backpack );
		if (thracian.doPickUp( hero )) {
			GLog.i( Messages.capitalize( Messages.get( hero, "you_now_have", thracian.name() ) ) );
		} else {
			Dungeon.level.drop( thracian, hero.pos ).sprite.drop();
		}
	}

	public static boolean mayDescend( Hero hero ) {
		return !Statistics.pangaionDone && hero.belongings.getItem( ThracianPickaxe.class ) != null;
	}

	public static boolean satisfyCondition() {
		Hero hero = Dungeon.hero;
		if (hero == null || Statistics.pangaionDone || hero.buff( AscensionChallenge.class ) == null
				|| hero.belongings.getItem( ThracianPickaxe.class ) != null) {
			return false;
		}
		ThracianPickaxe thracian = new ThracianPickaxe();
		if (!thracian.collect()) Dungeon.level.drop( thracian, hero.pos ).sprite.drop();
		return true;
	}

	private void begin() {
		started = true;
		Statistics.pangaionDone = true;

		Document.unlock( Document.PANGAION_HINTS );

		Dungeon.level.seal();
		BossHealthBar.assignBoss( this );

		Dungeon.hero.interrupt();
		Camera.main.shake( 3, 1f );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		GLog.n( Messages.get( Pangaion.class, "begin" ) );
	}

	public static void endFightForGood() {
		Pangaion boss = live();
		if (boss == null) return;

		Statistics.pangaionDone = true;
		clearRaised();
		if (boss.heartGlow != null) boss.heartGlow.on = false;
		Dungeon.level.mobs.remove( boss );
		Actor.remove( boss );
		Dungeon.level.unseal();
		ThracianPickaxe.discard( Dungeon.hero );
	}

	@Override
	public void die( Object cause ) {
		Statistics.pangaionDone = true;
		pending.clear();
		casting = false;
		if (heartGlow != null) heartGlow.on = false;

		GameScene.bossSlain();
		clearRaised();
		super.die( cause );

		Dungeon.level.unseal();
		Legacy.onHiddenBossSlain( Pangaion.class );

		int drop = lastHitCell >= 0 && Dungeon.level.passable[lastHitCell] ? lastHitCell : Dungeon.hero.pos;
		Dungeon.level.drop( new PangaionHeartstone(), drop ).sprite.drop();

		//누가 볼 수 있는 적이 아니라서 경험치를 여기서 줌
		Dungeon.hero.sprite.showStatus( CharSprite.POSITIVE, Integer.toString( EXP ) );
		Dungeon.hero.earnExp( EXP, getClass() );

		GLog.p( Messages.get( this, "defeated" ) );
	}

	private static final String STARTED = "started";
	private static final String TURNS = "turns";
	private static final String DUG_CELLS = "dug_cells";
	private static final String DUG_TURNS = "dug_turns";
	private static final String RING = "ring";
	private static final String HEART = "heart";
	private static final String LAST_HIT = "last_hit";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		thresholds.storeInBundle( bundle );
		bundle.put( STARTED, started );
		bundle.put( TURNS, turns );
		int[] cells = new int[dug.size()];
		int[] dugTurns = new int[dug.size()];
		int i = 0;
		for (Map.Entry<Integer, Integer> e : dug.entrySet()) {
			cells[i] = e.getKey();
			dugTurns[i] = e.getValue();
			i++;
		}
		bundle.put( DUG_CELLS, cells );
		bundle.put( DUG_TURNS, dugTurns );
		bundle.put( RING, ring );
		bundle.put( HEART, heart );
		bundle.put( LAST_HIT, lastHitCell );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		thresholds.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
		turns = bundle.getInt( TURNS );
		int[] cells = bundle.getIntArray( DUG_CELLS );
		int[] dugTurns = bundle.getIntArray( DUG_TURNS );
		dug.clear();
		if (cells != null && dugTurns != null) {
			for (int i = 0; i < cells.length && i < dugTurns.length; i++) dug.put( cells[i], dugTurns[i] );
		}
		ring = bundle.contains( RING ) ? bundle.getInt( RING ) : PangaionLevel.MARGIN;
		heart = bundle.contains( HEART ) ? bundle.getInt( HEART ) : -1;
		lastHitCell = bundle.contains( LAST_HIT ) ? bundle.getInt( LAST_HIT ) : -1;
		if (started) BossHealthBar.assignBoss( this );
	}

	public abstract static class Raised extends Mob {

		{
			EXP = 0;
			maxLvl = -2;
			state = HUNTING;
		}

		@Override
		public void damage( int dmg, Object src ) {
			int before = HP + shielding();
			super.damage( dmg, src );
			int dealt = before - Math.max( 0, HP ) - shielding();
			Pangaion boss = live();
			if (boss != null && dealt > 0) boss.takeBlow( Math.min( dealt, before ), src, pos );
		}

		@Override
		public boolean countsForTalentStacks() {
			return false;
		}
	}

	public static class RubbleLump extends Raised {

		{
			spriteClass = PangaionRaisedSprite.RubbleLump.class;

			HP = HT = 30;
			defenseSkill = 15;
			properties.add( Property.INORGANIC );
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange( 15, 25 );
		}

		@Override
		public int attackSkill( Char target ) {
			return 38;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange( 0, 8 );
		}
	}

	public static class CrystalShard extends Raised {

		{
			spriteClass = PangaionRaisedSprite.CrystalShard.class;

			HP = HT = 30;
			defenseSkill = 15;
			properties.add( Property.INORGANIC );
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange( 15, 25 );
		}

		@Override
		public int attackSkill( Char target ) {
			return 38;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange( 0, 8 );
		}
	}

	public abstract static class Rooted extends Raised {

		{
			HP = HT = 40;
			defenseSkill = 0;
			state = PASSIVE;
			properties.add( Property.IMMOVABLE );
			properties.add( Property.INORGANIC );
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange( 0, 10 );
		}

		@Override
		protected boolean act() {
			work();
			spend( TICK );
			return true;
		}

		protected void work() {
		}
	}

	public static class VeinNode extends Rooted {

		{
			spriteClass = PangaionRaisedSprite.VeinNode.class;
		}
	}

	public static class CrystalSprout extends Rooted {

		{
			spriteClass = PangaionRaisedSprite.CrystalSprout.class;
		}

		@Override
		protected void work() {
			if (!(Dungeon.level instanceof PangaionLevel)) return;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				int c = pos + i;
				if (Dungeon.level.passable[c] && Actor.findChar( c ) == null && Dungeon.level.heaps.get( c ) == null
						&& !((PangaionLevel) Dungeon.level).protectedCell( c )) {
					cells.add( c );
				}
			}
			if (cells.isEmpty()) return;
			int cell = Random.element( cells );
			Level.set( cell, Terrain.MINE_CRYSTAL );
			GameScene.updateMap( cell );
			Dungeon.observe();
		}
	}
}

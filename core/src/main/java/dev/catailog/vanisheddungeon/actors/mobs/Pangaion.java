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
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.PangaionHeartstone;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.quest.ThracianPickaxe;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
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
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

public class Pangaion extends Mob {

	private static final int CLOSE_EVERY = 2;
	private static final int[] CLOSING = { 2, 3, 4 };
	private static final int NODE_FACTOR = 2;

	private static final int[] FLOATERS = { 2, 3, 4 };
	private static final int EMERGE_MIN = 2;
	private static final int EMERGE_MAX = 5;
	private static final int BREAK_OUT = 4;

	private final int[] ROCKS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES )
			? new int[]{ 8, 10, 12 } : new int[]{ 6, 8, 10 };
	private static final int ROCKFALL_RANGE = 2;
	private static final int ROCKFALL_PARALYSIS = 3;

	private static final int[] VEIN_LINES = { 1, 2, 3 };
	private static final int BARRIER_MIN = 1;
	private static final int BARRIER_MAX = 2;
	private static final int BARRIER_REACH = 6;

	private static final int[] WALL_DMG = { 10, 15 };
	private static final int[] ROCKFALL_DMG = { 25, 35 };
	private static final int[] CRUSH_DMG = { 30, 45 };
	private static final int[] BARRIER_DMG = { 15, 25 };

	private static final float WEAK_FACTOR = 2f;


	private static final float REVEAL_STEP = 0.06f;
	private static final float REVEAL_TIME = 1.2f;

	private final HiddenBossThresholds thresholds = new HiddenBossThresholds();

	private boolean started = false;
	private int turns = 0;
	private float sweep = 0;

	//붉게 표시되어 이후 act에 떨어지는 것. 저장 안 함. 불러온 세이브엔 떨어질 것이 없음
	private ArrayList<Coming> pending = new ArrayList<>();
	private boolean casting = false;
	private boolean acting = false;
	private boolean blowLanding = false;
	private int struckCell = -1;

	private static class Coming {
		final int due;
		final boolean cast;
		final Runnable fall;

		Coming( int due, boolean cast, Runnable fall ) {
			this.due = due;
			this.cast = cast;
			this.fall = fall;
		}
	}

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
		properties.add( Property.UNAFFECTED );
	}

	//몸이 없어 지도 맨 구석 칸에 있고, 그 둘레는 지도 밖이다
	@Override
	public boolean canBeSensed() {
		return false;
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

	//타격을 받는 동안 영웅이 캔 칸. 그 밖에는 -1
	public int struckCell() {
		return struckCell;
	}

	void takeBlow( int dmg, Object src ) {
		blowLanding = true;
		damage( dmg, src );
		blowLanding = false;
	}

	@Override
	protected int hpFloor( int dmg, Object src ) {
		int floor = HiddenBossThresholds.nextThresholdHp( HP, HT );
		return floor >= 0 && dmg < HP ? floor : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/3f : 1/2f;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!blowLanding) return;
		super.damage( HiddenBossThresholds.cappedDamage( HP, HT, dmg ), src );
		if (isAlive()) onHealthChanged();
	}

	private void onHealthChanged() {
		int before = thresholds.phase();
		final int slot = thresholds.update( HP, HT, !casting );
		if (thresholds.phase() > before) newPhase();
		if (slot < 0) return;

		//임계점을 넘긴 타격의 처리가 끝난 뒤에 패턴을 보임
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				if (isAlive() && !casting) cast( slot );
				return true;
			}
		} );
	}

	private void cast( int slot ) {
		switch (phase()) {
			case 1:
				warnRockfall( slot );
				break;
			case 2:
				warnRaise( slot );
				break;
			default:
				warnVeinLines( slot );
				break;
		}
	}

	private void newPhase() {
		pending.removeIf( c -> !c.cast );
		resetRing();
		GLog.p( GLog.MONSTER | GLog.DUNGEON, Messages.get( this, "reset" ) );
		GLog.w( Messages.get( this, phase() == 2 ? "spikes" : "quicken" ) );
	}

	private void resetRing() {
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (!mine().inRing( c ) || openCell( c )) continue;
			Level.set( c, Terrain.EMPTY );
			GameScene.updateMap( c );
			CellEmitter.get( c ).burst( Speck.factory( Speck.ROCK ), 2 );
		}
		bringHeroToCentre();
		ArrayList<Integer> outside = mine().openOutsideRing();
		final int centre = mine().centre();
		outside.sort( ( a, b ) -> Dungeon.level.distance( a, centre ) - Dungeon.level.distance( b, centre ) );
		closeCells( outside, Terrain.WALL, null, true );
		afterTerrainChange();
		Camera.main.shake( 3, 1f );
	}

	private void bringHeroToCentre() {
		Hero hero = Dungeon.hero;
		int centre = mine().centre();
		if (hero.pos == centre) return;
		int dest = Actor.findChar( centre ) == null ? centre : nearestFree( centre );
		if (dest < 0) return;
		ScrollOfTeleportation.appear( hero, dest );
		Dungeon.level.occupyCell( hero );
		Buff.detach( hero, Roots.class );
		hero.interrupt();
		Dungeon.observe();
		GameScene.updateFog();
	}

	@Override
	protected boolean act() {
		if (!started) {
			if (!mine().inRing( Dungeon.hero.pos )) {
				spend( TICK );
				return true;
			}
			begin();
		}
		turns++;
		acting = true;

		ArrayList<Coming> due = new ArrayList<>();
		for (Coming c : pending.toArray( new Coming[0] )) {
			if (c.due <= turns) {
				pending.remove( c );
				due.add( c );
			}
		}
		casting = stillCasting();
		for (Coming c : due) {
			if (isAlive()) c.fall.run();
		}
		if (!due.isEmpty()) afterTerrainChange();

		if (turns % CLOSE_EVERY == 0) warnClosing();

		acting = false;
		spend( TICK );
		return true;
	}

	private boolean stillCasting() {
		for (Coming c : pending) {
			if (c.cast) return true;
		}
		return false;
	}

	//지금 보이는 것이 떨어지는 act. 보통 다음 act지만, 영웅 턴 도중에 패턴이 뜨면
	//(타격으로 임계점을 넘김) 영웅이 움직이기 전에 다음 act가 올 수 있어 한 act 더 기다림.
	//영웅은 항상 피할 턴을 얻음
	private int dueAct() {
		return turns + (acting || cooldown() >= TICK ? 1 : 2);
	}

	private float timeUntilDue() {
		float nextAct = acting ? TICK : cooldown();
		return nextAct + (dueAct() - turns - 1) * TICK;
	}

	private void foretell( Collection<Integer> cells, boolean cast, Runnable fall ) {
		if (cast) casting = true;
		warn( cells, timeUntilDue() );
		pending.add( new Coming( dueAct(), cast, fall ) );
	}

	public static void onMined( int cell, int terrain ) {
		Pangaion boss = live();
		if (boss != null) boss.mined( cell, terrain );
	}

	private void mined( int cell, int terrain ) {
		if (!started) return;

		ThracianPickaxe pick = Dungeon.hero.belongings.getItem( ThracianPickaxe.class );
		if (pick == null) return;

		if (terrain != Terrain.WALL && terrain != mine().weakTerrain()) return;

		if (raisedAlive( Rooted.class )) {
			GLog.i( Messages.get( this, "shielded" ) );
			return;
		}
		float factor = terrain == mine().weakTerrain() ? WEAK_FACTOR : 1f;
		struckCell = cell;
		takeBlow( Math.max( 1, Math.round( pick.damageRoll( Dungeon.hero ) * factor ) ), pick );
		struckCell = -1;
	}

	private void warn( Collection<Integer> cells, float hold ) {
		if (sprite != null && sprite.parent != null) {
			for (int cell : cells) {
				GameScene.castTargetedCell( cell, hold );
			}
		}
		Dungeon.hero.interrupt();
	}

	private static boolean openCell( int cell ) {
		return Dungeon.level.passable[cell];
	}

	private static boolean touchesRock( int cell ) {
		for (int i : PathFinder.NEIGHBOURS8) {
			if (!Dungeon.level.passable[cell + i]) return true;
		}
		return false;
	}

	private static boolean touchesOpen( int cell ) {
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = cell + i;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c]) return true;
		}
		return false;
	}

	private void warnClosing() {
		int count = CLOSING[phase() - 1] * (raisedAlive( VeinNode.class ) ? NODE_FACTOR : 1);
		final int centre = mine().centre();
		final int w = Dungeon.level.width();

		ArrayList<Integer> edge = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (openCell( c ) && mine().insideCarving( c ) && touchesRock( c )
					&& !(Actor.findChar( c ) instanceof Rooted)) {
				edge.add( c );
			}
		}
		if (edge.isEmpty()) return;

		edge.sort( ( a, b ) -> {
			int byAngle = Double.compare( aheadOfSweep( a, centre, w ), aheadOfSweep( b, centre, w ) );
			if (byAngle != 0) return byAngle;
			return Dungeon.level.distance( b, centre ) - Dungeon.level.distance( a, centre );
		} );
		final ArrayList<Integer> cells = new ArrayList<>( edge.subList( 0, Math.min( count, edge.size() ) ) );
		sweep = angle( cells.get( cells.size() - 1 ), centre, w );

		final int terrain = phase() == 2 ? Terrain.MINE_CRYSTAL : Terrain.WALL;
		foretell( cells, false, () -> closeCells( cells, terrain, WALL_DMG, true ) );
	}

	private static float angle( int cell, int centre, int w ) {
		return (float) Math.atan2( cell / w - centre / w, cell % w - centre % w );
	}

	private double aheadOfSweep( int cell, int centre, int w ) {
		double d = angle( cell, centre, w ) - sweep;
		while (d <= 0.0001) d += 2 * Math.PI;
		while (d > 2 * Math.PI + 0.0001) d -= 2 * Math.PI;
		return d;
	}

	private void closeCells( List<Integer> cells, int terrain, int[] dmg, boolean oneByOne ) {
		ArrayList<Integer> closed = new ArrayList<>();
		for (int cell : cells) {
			if (!openCell( cell ) || Actor.findChar( cell ) instanceof Rooted) continue;
			Level.set( cell, terrain );
			closed.add( cell );
		}
		if (oneByOne) {
			revealOneByOne( closed );
		} else {
			for (int cell : closed) {
				GameScene.updateMap( cell );
				CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 2 );
			}
		}
		for (int cell : closed) {
			evict( cell, dmg );
		}
		if (!closed.isEmpty()) {
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			Camera.main.shake( 1, 0.3f );
		}
	}

	private void evict( int cell, int[] dmg ) {
		Char ch = Actor.findChar( cell );
		if (ch != null && ch.flying && Dungeon.level.flyable( cell )) ch = null;
		Heap heap = Dungeon.level.heaps.get( cell );
		if ((ch == null || ch == this) && heap == null) return;

		if (ch != null && ch != this) {
			ArrayList<Integer> way = Char.hasProp( ch, Property.IMMOVABLE ) ? null : wayOut( cell );
			if (way == null) {
				if (ch == Dungeon.hero) {
					GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( this, "crushed" ) );
					throwClear( ch );
					hurt( ch, CRUSH_DMG );
				} else {
					ch.die( this );
				}
			} else {
				squeezeOut( ch, way, dmg );
			}
		}

		int dest = nearestFree( cell );
		if (heap != null && dest >= 0) {
			Item item;
			while ((item = heap.pickUp()) != null) {
				Dungeon.level.drop( item, dest ).sprite.drop( cell );
			}
		}
	}

	private void throwClear( Char ch ) {
		int from = ch.pos;
		int centre = mine().centre();
		int dir = 0;
		for (int i : PathFinder.NEIGHBOURS8) {
			if (!roomFits( from + 2 * i )) continue;
			if (dir == 0 || Dungeon.level.trueDistance( from + 2 * i, centre )
					< Dungeon.level.trueDistance( from + 2 * dir, centre )) {
				dir = i;
			}
		}
		if (dir == 0) return;

		int land = from + 2 * dir;
		for (int i : PathFinder.NEIGHBOURS9) {
			int c = land + i;
			if (openCell( c )) continue;
			Level.set( c, Terrain.EMPTY );
			GameScene.updateMap( c );
			CellEmitter.get( c ).burst( Speck.factory( Speck.ROCK ), 3 );
		}
		Actor.add( new Pushing( ch, from, land ) );
		ch.pos = land;
		Dungeon.level.occupyCell( ch );
		if (ch == Dungeon.hero) Dungeon.hero.interrupt();
		Camera.main.shake( 3, 0.5f );
	}

	private static boolean roomFits( int middle ) {
		for (int i : PathFinder.NEIGHBOURS9) {
			int c = middle + i;
			if (c < 0 || c >= Dungeon.level.length() || !mine().insideCarving( c )) return false;
			if (Actor.findChar( c ) != null) return false;
		}
		return true;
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

	private static ArrayList<Integer> wayOut( int from ) {
		Level level = Dungeon.level;
		int[] came = new int[level.length()];
		Arrays.fill( came, -1 );
		came[from] = from;
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add( from );
		while (!queue.isEmpty()) {
			int cell = queue.poll();
			if (cell != from && level.passable[cell] && Actor.findChar( cell ) == null) {
				ArrayList<Integer> way = new ArrayList<>();
				for (int c = cell; c != from; c = came[c]) way.add( 0, c );
				return way;
			}
			for (int i : PathFinder.NEIGHBOURS8) {
				int next = cell + i;
				if (level.insideMap( next ) && came[next] < 0) {
					came[next] = cell;
					queue.add( next );
				}
			}
		}
		return null;
	}

	private void squeezeOut( Char ch, ArrayList<Integer> way, int[] dmg ) {
		int from = ch.pos;
		ch.pos = way.get( way.size() - 1 );
		Dungeon.level.occupyCell( ch );
		if (ch == Dungeon.hero) Dungeon.hero.interrupt();
		squeezeStep( ch, from, way, 0, dmg );
	}

	private void squeezeStep( Char ch, int at, ArrayList<Integer> way, int step, int[] dmg ) {
		if (dmg != null) hurt( ch, dmg );
		if (!ch.isAlive()) return;
		int to = way.get( step );
		Actor.add( new Pushing( ch, at, to, () -> {
			if (step + 1 < way.size()) squeezeStep( ch, to, way, step + 1, dmg );
		} ) );
	}

	private void hurt( Char ch, int[] dmg ) {
		if (!ch.isAlive() || ch instanceof Raised) return;
		ch.damage( Random.NormalIntRange( dmg[0], dmg[1] ), this );
		if (ch == Dungeon.hero && !ch.isAlive()) {
			Dungeon.fail( this );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
		}
	}

	//각 패턴이 바꾼 칸을 직접 다시 그림(일부는 하나씩 순서대로, revealOneByOne 참고).
	//여기서 지도 전체를 다시 그리면 변화가 한꺼번에 보이게 됨
	private void afterTerrainChange() {
		Dungeon.observe();
		Dungeon.hero.checkVisibleMobs();
	}

	private void revealOneByOne( List<Integer> cells ) {
		CharSprite heroSprite = Dungeon.hero.sprite;
		if (heroSprite == null || heroSprite.parent == null || cells.isEmpty()) {
			for (int cell : cells) GameScene.updateMap( cell );
			return;
		}
		float step = Math.min( REVEAL_STEP, REVEAL_TIME / cells.size() );
		for (int i = 0; i < cells.size(); i++) {
			final int cell = cells.get( i );
			heroSprite.parent.add( new Delayer( i * step ) {
				@Override
				protected void onComplete() {
					GameScene.updateMap( cell );
					CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 2 );
				}
			} );
		}
	}

	private void warnRockfall( int slot ) {
		Hero hero = Dungeon.hero;
		ArrayList<Integer> around = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (openCell( c ) && Dungeon.level.distance( c, hero.pos ) <= ROCKFALL_RANGE) {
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

		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( this, "rockfall" ) );
		foretell( cells, true, () -> rockfall( cells ) );
	}

	private void rockfall( ArrayList<Integer> cells ) {
		for (int cell : cells) {
			CellEmitter.get( cell ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 );
			Char ch = Actor.findChar( cell );
			if (ch != null && ch != this) {
				hurt( ch, ROCKFALL_DMG );
				if (ch.isAlive() && !(ch instanceof Raised)) Buff.prolong( ch, Paralysis.class, ROCKFALL_PARALYSIS );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		Camera.main.shake( 3, 0.7f );
	}

	private void warnVeinLines( int slot ) {
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		int hx = hero.pos % w;
		int hy = hero.pos / w;

		ArrayList<int[]> lines = new ArrayList<>();
		for (int vertical = 0; vertical < 2; vertical++) {
			for (int d = BARRIER_MIN; d <= BARRIER_MAX; d++) {
				lines.add( new int[]{ vertical, (vertical == 1 ? hx : hy) - d } );
				lines.add( new int[]{ vertical, (vertical == 1 ? hx : hy) + d } );
			}
		}

		final LinkedHashSet<Integer> cells = new LinkedHashSet<>();
		int raised = 0;
		while (raised < VEIN_LINES[slot] && !lines.isEmpty()) {
			int[] l = lines.remove( Random.Int( lines.size() ) );
			boolean vertical = l[0] == 1;
			boolean any = false;
			for (int b = -BARRIER_REACH; b <= BARRIER_REACH; b++) {
				int x = vertical ? l[1] : hx + b;
				int y = vertical ? hy + b : l[1];
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int cell = x + y * w;
				if (mine().insideCarving( cell ) && openCell( cell ) && cells.add( cell )) any = true;
			}
			if (any) raised++;
		}
		if (cells.isEmpty()) return;

		final boolean quartz = mine().quartz;
		GLog.w( Messages.get( this, quartz ? "barrier" : "vein_rise" ) );
		foretell( cells, true, () -> {
			closeCells( new ArrayList<>( cells ), mine().weakTerrain(), BARRIER_DMG, true );
			if (quartz) Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		} );
	}

	private void warnRaise( int slot ) {
		int hero = Dungeon.hero.pos;
		ArrayList<Integer> walls = new ArrayList<>();
		ArrayList<Integer> further = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (Dungeon.level.map[c] != Terrain.WALL || !mine().insideCarving( c ) || !touchesOpen( c )) continue;
			int d = Dungeon.level.distance( c, hero );
			if (d >= EMERGE_MIN && d <= EMERGE_MAX) walls.add( c );
			else further.add( c );
		}

		final ArrayList<Integer> cells = new ArrayList<>();
		while (cells.size() < 1 + FLOATERS[slot] && !(walls.isEmpty() && further.isEmpty())) {
			ArrayList<Integer> from = walls.isEmpty() ? further : walls;
			cells.add( from.remove( Random.Int( from.size() ) ) );
		}
		if (cells.isEmpty()) return;

		final boolean quartz = mine().quartz;
		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( this, "raise" ) );
		foretell( cells, true, () -> {
			for (int i = 0; i < cells.size(); i++) {
				Raised raised;
				if (i == 0) raised = quartz ? new CrystalSprout() : new VeinNode();
				else raised = quartz ? new CrystalShard() : new RubbleLump();
				breakOut( cells.get( i ), raised );
			}
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			Camera.main.shake( 2, 0.5f );
		} );
	}

	private void breakOut( int cell, Raised raised ) {
		if (Actor.findChar( cell ) != null) return;
		int w = Dungeon.level.width();
		int hero = Dungeon.hero.pos;
		int at = cell;
		for (int step = 0; step <= BREAK_OUT; step++) {
			if (!openCell( at )) {
				Level.set( at, Terrain.EMPTY );
				GameScene.updateMap( at );
				CellEmitter.get( at ).burst( Speck.factory( Speck.ROCK ), 4 );
			}
			int dx = Integer.signum( hero % w - at % w );
			int dy = Integer.signum( hero / w - at / w );
			int next = at + dx + dy * w;
			if (next == at || openCell( next ) || !mine().insideCarving( next )) break;
			at = next;
		}
		raise( raised, cell );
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
			if (m.trueForm() instanceof Raised) {
				if (m.sprite != null) CellEmitter.get( m.pos ).burst( Speck.factory( Speck.ROCK ), 4 );
				m.clearAway();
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

	public static boolean asleep() {
		Pangaion boss = live();
		return boss != null && !boss.started;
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
		if (pick.isEquipped( hero )) {
			boolean wasCursed = pick.cursed;
			pick.cursed = false; //저주받았어도 바꿔 줄 때는 손에서 빼야 함
			pick.doUnequip( hero, false );
			pick.cursed = wasCursed;
		}
		pick.detachAll( hero.belongings.backpack );
		if (thracian.doPickUp( hero )) {
			Item.gained( Messages.capitalize( Messages.get( hero, "you_now_have", thracian.name() ) ) , false );
		} else {
			Dungeon.level.drop( thracian, hero.pos ).sprite.drop();
		}
	}

	public static boolean mayDescend( Hero hero ) {
		return !Statistics.pangaionDone && hero.belongings.getItem( ThracianPickaxe.class ) != null;
	}

	public static void satisfyCondition( boolean quartz ) {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		Statistics.pangaionDone = false;
		PangaionLevel.forcedQuartz = quartz;
		if (hero.belongings.getItem( ThracianPickaxe.class ) != null) return;
		ThracianPickaxe thracian = ThracianPickaxe.from( new Pickaxe() );
		if (!thracian.collect()) Dungeon.level.drop( thracian, hero.pos ).sprite.drop();
	}

	private void begin() {
		started = true;
		Statistics.pangaionDone = true;

		Document.unlock( Document.PANGAION_HINTS );
		Legacy.onHiddenBossMet( Pangaion.class );

		Dungeon.level.seal();
		BossHealthBar.assignBoss( this );

		mine().buryStairs();
		resetRing();

		Dungeon.hero.interrupt();
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Pangaion.class, "begin" ) );
		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Pangaion.class, "closing" ) );
	}

	public static void endFightForGood() {
		Pangaion boss = live();
		if (boss == null) return;

		Statistics.pangaionDone = true;
		clearRaised();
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

		GameScene.bossSlain();
		clearRaised();
		super.die( cause );

		Dungeon.level.unseal();
		Legacy.onHiddenBossSlain( Pangaion.class );

		mine().openUp( Dungeon.hero.pos );
		GameScene.updateMap();
		afterTerrainChange();
		dropLoot( new PangaionHeartstone(), mine().centre() ).sprite.drop();

		//누가 볼 수 있는 적이 아니라서 경험치를 여기서 줌
		Dungeon.hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( EXP ), FloatingText.EXPERIENCE );
		Dungeon.hero.earnExp( EXP, getClass() );

		GLog.p( Messages.get( this, "defeated" ) );
	}

	private static final String STARTED = "started";
	private static final String TURNS = "turns";
	private static final String SWEEP = "sweep";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		thresholds.storeInBundle( bundle );
		bundle.put( STARTED, started );
		bundle.put( TURNS, turns );
		bundle.put( SWEEP, sweep );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		thresholds.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
		turns = bundle.getInt( TURNS );
		sweep = bundle.getFloat( SWEEP );
		if (started) BossHealthBar.assignBoss( this );
	}

	public abstract static class Raised extends Mob {

		{
			EXP = 0;
			properties.add( Property.SUMMON );
			state = HUNTING;
		}
	}

	public abstract static class Floater extends Raised {

		{
			HP = HT = 30;
			defenseSkill = 15;
			flying = true;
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

	public static class RubbleLump extends Floater {

		{
			spriteClass = PangaionRaisedSprite.RubbleLump.class;
		}
	}

	public static class CrystalShard extends Floater {

		{
			spriteClass = PangaionRaisedSprite.CrystalShard.class;
		}
	}

	public abstract static class Rooted extends Raised {

		{
			HP = HT = 40;
			defenseSkill = 0;
			state = PASSIVE;
			properties.add( Property.IMMOVABLE );
			properties.add( Property.INORGANIC );
			//아군이 되면 부술 수 없어, 솟은 것이 있는 동안 피해를 받지 않는 판가이온을 쓰러뜨릴 수 없다
			immunities.add( AllyBuff.class );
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

		private static final int GROW_EVERY = 2;

		private int growth = 0;

		{
			spriteClass = PangaionRaisedSprite.CrystalSprout.class;
		}

		@Override
		protected void work() {
			if (!(Dungeon.level instanceof PangaionLevel)) return;
			if (++growth < GROW_EVERY) return;
			growth = 0;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				int c = pos + i;
				if (Dungeon.level.passable[c] && Actor.findChar( c ) == null && Dungeon.level.heaps.get( c ) == null) {
					cells.add( c );
				}
			}
			if (cells.isEmpty()) return;
			int cell = Random.element( cells );
			Level.set( cell, Terrain.MINE_CRYSTAL );
			GameScene.updateMap( cell );
			Dungeon.observe();
		}

		private static final String GROWTH = "growth";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( GROWTH, growth );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			growth = bundle.getInt( GROWTH );
		}
	}
}

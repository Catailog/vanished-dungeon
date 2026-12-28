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

import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.AttackSource;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.SisyphusPatterns;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.effects.Wound;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.armor.glyphs.AntiMagic;
import dev.catailog.vanisheddungeon.items.SisyphusShard;
import dev.catailog.vanisheddungeon.items.potions.exotic.PotionOfCleansing;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingStone;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.SisyphusLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.SisyphusSprite;
import dev.catailog.vanisheddungeon.sprites.SisyphusStoneSprite;
import dev.catailog.vanisheddungeon.sprites.ThanatosSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntPredicate;

//바위를 밀기만 하고 영웅을 치지 않음. 시시포스와 바위는 제자리에 있고, 밀 때마다 비탈과 그 위의 모든 것이 한 줄 흘러내림
public class Sisyphus extends Mob {

	private static final int SHOVE_REACH = 4;

	private static final int[][] WIND_WAYS = { { -1, -1 }, { 0, -1 }, { 1, -1 }, { -1, 0 }, { 1, 0 }, { -1, 1 }, { 0, 1 }, { 1, 1 } };
	private static final int NO_WIND = -1;

	//패턴 연출의 실제 시간(초)
	private static final float WHEEL_TIME = 0.6f;
	private static final float DIVE_TIME = 0.5f;
	private static final float WIND_TIME = 0.3f;
	private static final float KNOCK_TIME = WIND_TIME;

	private final HiddenBossThresholds thresholds = new HiddenBossThresholds();

	private boolean started = false;

	private boolean pushing = false;
	private int pushTicks = 0;

	//싸움이 시작된 뒤 지난 게임 턴. 빨라져 한 턴에 여러 번 움직여도 한 턴에 한 번만 셈
	private int turn = 0;
	private float nextTurn = 0;

	//쓰러지면 늘려서 예약해 둔 단계를 무효로 만듦
	private int generation = 0;

	private int chainIn = 0;

	private final ArrayList<Integer> wheelRows = new ArrayList<>();
	private final ArrayList<Integer> diveCols = new ArrayList<>();
	private final ArrayList<Integer> handsCells = new ArrayList<>();
	//타나토스가 선 쪽(-1 왼쪽, 1 오른쪽, 0 없음)과 사슬을 던지기까지 남은 턴
	private int chainSide = 0;
	private int chainLeft = 0;
	private boolean chainWarned = false;
	private int windWay = NO_WIND;
	private SisyphusPatterns.WindArrow windArrow = null;

	private final LinkedHashMap<Char, Integer> moves = new LinkedHashMap<>();
	private final ArrayList<Runnable> blows = new ArrayList<>();

	private Show show = null;
	//비탈이 다 미끄러져 내려오는 때와 이 턴의 패턴 공격 연출이 다 끝나는 때(Game.timeRunning)
	private float floorDone = 0;
	//이번 차례에 비탈이 흘러내렸는지. 옮길 것이 없어도 비탈이 다 내려오기를 기다림
	private boolean flowed = false;
	private float attacksDone = 0;
	//사슬에 맞아 패턴 공격이 다 끝난 뒤 바위를 연달아 밀어야 함
	private boolean chainPulled = false;
	//이 턴의 불바퀴나 독수리가 무엇이든 밀면, 뒤의 공격은 밀린 자리를 치도록 밀림이 끝날 때까지 기다림
	private boolean knocking = false;
	//불바퀴와 저승의 손 연출 동안 그 위에 그리려고 효과 층으로 올린 나는 것의 그림
	private final ArrayList<CharSprite> lifted = new ArrayList<>();

	{
		spriteClass = SisyphusSprite.class;

		HP = HT = SisyphusRules.maxHp( stronger() );
		EXP = 60;
		defenseSkill = 15;

		state = HUNTING;

		properties.add( Property.BOSS );
		properties.add( Property.IMMOVABLE );
	}

	private static boolean stronger() {
		return Dungeon.isChallenged( Challenges.STRONGER_BOSSES );
	}

	@Override
	public int attackSkill( Char target ) {
		return 0;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 12 );
	}

	private static SisyphusLevel hill() {
		return (SisyphusLevel) Dungeon.level;
	}

	private int phase() {
		return thresholds.phase();
	}

	@Override
	protected int hpFloor( int dmg, Object src ) {
		int floor = HiddenBossThresholds.nextThresholdHp( HP, HT );
		return floor >= 0 ? floor : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/3f : 1/2f;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (src instanceof Stone) return;
		super.damage( HiddenBossThresholds.cappedDamage( HP, HT, dmg ), src );
		if (!isAlive()) return;
		int before = phase();
		int slot = thresholds.update( HP, HT, true );
		if (phase() > before) newPhase();
		if (slot >= 0) yell( Messages.get( this, "burst" ) );
	}

	//밀기를 처음부터 세어, 낙석이 떨어지기 전에 비탈이 흘러내리지 않게 함
	private void newPhase() {
		pushTicks = 0;
		chainIn = firstChain();
		String key = "phase" + phase();
		if (shown() && sprite != null) sprite.emitter().burst( Speck.factory( Speck.RUBBLE ), 10 );
		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		PixelScene.shake( 3, 0.8f );
		yell( Messages.get( this, key ) );
		GLog.w( Messages.get( this, key + "_warn" ) );
		rockfall();
	}

	private void rockfall() {
		SisyphusLevel hill = hill();
		HashSet<Integer> stoneCells = hill.stoneCells();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < hill.length(); c++) {
			if (hill.insideMap( c ) && !stoneCells.contains( c ) && c != pos) cells.add( c );
		}
		DelayedRockFall.telegraph( this, cells, SisyphusRules.ROCKFALL_CHANCE, Rockfall.class );
	}

	public static class Rockfall extends DelayedRockFall {

		@Override
		public void affectChar( Char ch ) {
			if (ch instanceof Sisyphus || ch instanceof Stone || ch instanceof Thanatos) return;
			if (!announces( ch, Paralysis.class )) tell( ch, "rockfall" );
			ch.damage( share( ch, SisyphusRules.ROCKFALL_SHARE ), this );
			if (ch.tookLastHit()) {
				Buff.prolong( ch, Paralysis.class, SisyphusRules.ROCKFALL_PARALYSIS );
			} else if (ch == Dungeon.hero && !ch.isAlive()) {
				Dungeon.fail( Sisyphus.class );
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Sisyphus.class, "rockfall_kill" ) );
			}
		}
	}

	public static class Aftershock extends DelayedRockFall {

		//바위에 붙어 있음. 시시포스가 쓰러진 뒤에도 떨어지므로 없을 수 있음
		@Override
		public Char attacker() {
			return live();
		}

		@Override
		public boolean act() {
			Stone stone = target instanceof Stone ? (Stone) target : null;
			if (stone != null) stone.shaken();
			boolean done = super.act();
			if (stone != null) stone.quake();
			return done;
		}

		@Override
		public void affectChar( Char ch ) {
			inflict( ch, share( ch, SisyphusRules.ROCKFALL_SHARE ), "rockfall", this, null );
		}
	}

	@Override
	protected boolean act() {
		Hero hero = Dungeon.hero;
		watch( hero );
		if (!started) begin();
		if (stone() == null) placeStone();
		//사슬을 던지는 연출 도중 저장되면 불러온 뒤 타나토스만 남으므로 치움
		if (chainSide == 0) hideThanatos();

		state = HUNTING;
		if (hero != null && hero.isAlive()) {
			aggro( hero );
			target = hero.pos;
		}

		boolean newTurn = Actor.now() >= nextTurn;
		if (newTurn) {
			nextTurn = (float) Math.floor( Actor.now() ) + 1;
			turn++;
		}

		if (paralysed > 0) {
			pushTicks = 0;
		} else if (rooted) {
			holdPush();
		} else {
			pushAct();
		}
		spend( TICK );

		settle();
		if (newTurn) {
			blowWind();
			rollWheel();
			dive();
			show().add( (Wait) () -> {
				if (!knocking) return 0;
				knocking = false;
				return attacksDone - Game.timeRunning;
			} );
			grab();
			throwChain();
			dropRocks();
			afterAttacks();
			then( this::foretell );
		}
		return true;
	}

	private interface Wait {
		float seconds();
	}

	//한 턴에 일어나는 일을 차례로 보임: 비탈과 바람에 밀려나는 것을 하나씩 다 보인 뒤 그 턴의 패턴 공격이 한꺼번에 옴.
	//게임 시간은 흐르지 않고, 다 보일 때까지 영웅도 움직이지 않음
	private class Show extends Actor {

		{
			actPriority = VFX_PRIO;
		}

		private final int gen = generation;
		private final ArrayList<Object> steps = new ArrayList<>();
		//단계를 실행하는 동안 그 단계가 더한 단계는 그 바로 뒤에 차례로 끼움
		private int cursor = -1;

		void add( Object step ) {
			if (cursor >= 0) steps.add( cursor++, step );
			else steps.add( step );
		}

		@Override
		protected boolean act() {
			while (!steps.isEmpty()) {
				if (gen != generation || !(Dungeon.level instanceof SisyphusLevel)) {
					steps.clear();
					break;
				}
				Object step = steps.remove( 0 );
				if (step instanceof Wait) {
					float seconds = ((Wait) step).seconds();
					if (seconds > 0 && shown()) {
						SisyphusPatterns.delay( seconds, this::next );
						return false;
					}
					continue;
				}
				cursor = 0;
				((Runnable) step).run();
				cursor = -1;
				//방금 시작한 밀려남(Pushing)이 먼저 끝까지 움직이게 함
				for (Actor a : Actor.all()) {
					if (a instanceof Pushing) return true;
				}
			}
			Actor.remove( this );
			if (show == this) show = null;
			return true;
		}
	}

	private Show show() {
		if (show == null) {
			show = new Show();
			Actor.add( show );
		}
		return show;
	}

	private void then( Runnable step ) {
		show().add( step );
	}

	private void pause( float seconds ) {
		show().add( (Wait) () -> seconds );
	}

	//패턴 공격은 모두 같은 단계에서 시작하므로 연출이 겹쳐 한꺼번에 재생됨
	private void attacking( float seconds ) {
		attacksDone = Math.max( attacksDone, Game.timeRunning + seconds );
	}

	private void afterAttacks() {
		show().add( (Wait) () -> attacksDone - Game.timeRunning );
		then( () -> {
			lowerFlyers();
			if (!chainPulled) return;
			chainPulled = false;
			chainPush( SisyphusRules.CHAIN_PUSHES );
		} );
	}

	private void dropRocks() {
		then( () -> {
			for (Rockfall rocks : buffs( Rockfall.class )) {
				if (rocks.cooldown() <= 0) rocks.act();
			}
		} );
	}

	private void begin() {
		started = true;
		Statistics.sisyphusDone = true;

		Document.unlock( Document.SISYPHUS_HINTS );
		Legacy.onHiddenBossMet( Sisyphus.class );

		Dungeon.level.seal();
		hill().sealArrival();
		BossHealthBar.assignBoss( this );

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		GLog.w( GLog.DUNGEON, Messages.get( Sisyphus.class, "arrive" ) );
		yell( Messages.get( this, "intro" ) );
		chainIn = firstChain();
		nextTurn = Actor.now();
	}

	private static int sooner( int every ) {
		return stronger() ? every - SisyphusRules.STRONG_SOONER : every;
	}

	private void startPush() {
		pushing = true;
		pushTicks = 0;
		if (sprite != null) {
			sprite.turnTo( pos, stone().pos );
			sprite.idle();
		}
	}

	private void brace() {
		if (sprite instanceof SisyphusSprite) ((SisyphusSprite) sprite).brace();
	}

	private void pushAct() {
		Stone stone = stone();
		if (stone == null) return;
		if (!pushing) {
			startPush();
			return;
		}
		if (++pushTicks < SisyphusRules.TURNS_PER_PUSH) {
			if (pushTicks == SisyphusRules.TURNS_PER_PUSH - 1) warnPush( stone );
			return;
		}
		pushTicks = 0;
		push( stone );
	}

	private void holdPush() {
		if (pushTicks != SisyphusRules.TURNS_PER_PUSH - 1) return;
		pushTicks--;
		if (sprite != null) sprite.idle();
	}

	private void push( Stone stone ) {
		flow( stone );
		if (sprite != null) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "push" ) );
		if (sprite instanceof SisyphusSprite) ((SisyphusSprite) sprite).push();
		if (stone.sprite instanceof SisyphusStoneSprite) ((SisyphusStoneSprite) stone.sprite).roll();
	}

	private boolean pushNext() {
		return pushing && paralysed <= 0 && !rooted && stone() != null && pushTicks == SisyphusRules.TURNS_PER_PUSH - 1;
	}

	private ArrayList<Integer> aboveStone( Stone stone ) {
		SisyphusLevel hill = hill();
		ArrayList<Integer> cells = new ArrayList<>();
		int row = hill.row( stone.pos ) - SisyphusLevel.STONE_REACH - 1;
		for (int d = -SisyphusLevel.STONE_REACH; d <= SisyphusLevel.STONE_REACH; d++) cells.add( hill.cell( hill.col( stone.pos ) + d, row ) );
		return cells;
	}

	private ArrayList<Integer> bottomCells() {
		SisyphusLevel hill = hill();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int col = 1; col < hill.width() - 1; col++) {
			int c = hill.cell( col, SisyphusLevel.BOTTOM_ROW );
			if (hill.free( c )) cells.add( c );
		}
		return cells;
	}

	private void warnPush( Stone stone ) {
		brace();
		if (sprite != null) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "push_ready" ) );
		for (int c : aboveStone( stone )) {
			if (hill().free( c )) GameScene.castTargetedCell( c, 1 );
		}
		for (int c : bottomCells()) GameScene.castTargetedCell( c, 1 );
		Dungeon.hero.interrupt();
	}

	//비탈을 한 줄 흘러내리고 그 위에 선 것을 모두 한 줄 옮김. 나는 것은 비탈과 상관없이 제자리에 있음.
	//맨 아랫줄에 선 것은 더 내려갈 곳이 없어 부딪히고, 내려갈 칸에 남은 것이 있어도 부딪힘
	private void flow( Stone stone ) {
		SisyphusLevel hill = hill();
		int w = hill.width();
		ArrayList<Char> movers = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch != this && !(ch instanceof Stone) && !(ch instanceof Thanatos) && !ch.flying) movers.add( ch );
		}
		movers.sort( ( a, b ) -> b.pos - a.pos );
		HashSet<Integer> stoneCells = hill.stoneCells();

		hill.flowDown();
		floorDone = Game.timeRunning + SisyphusLevel.SLIDE_TIME;
		flowed = true;

		ArrayList<Char> crushed = new ArrayList<>();
		ArrayList<Char> shoved = new ArrayList<>();
		ArrayList<Char> collided = new ArrayList<>();
		for (Char ch : movers) {
			if (hill.row( ch.pos ) >= SisyphusLevel.BOTTOM_ROW) {
				crushed.add( ch );
				continue;
			}
			int to = ch.pos + w;
			if (stoneCells.contains( to )) {
				int aside = asideFor( ch, to );
				if (aside >= 0) moves.put( ch, aside );
				shoved.add( ch );
			} else if (occupant( to ) == null) {
				moves.put( ch, to );
			} else {
				collided.add( ch );
			}
		}

		for (Char ch : crushed) blows.add( () -> crush( ch ) );
		for (Char ch : collided) blows.add( () -> collide( ch ) );
		for (Char ch : shoved) blows.add( () -> {
			Sample.INSTANCE.play( Assets.Sounds.HIT );
			strike( ch, SisyphusRules.SHOVE_MIN, SisyphusRules.SHOVE_MAX, "shove" );
		} );

		for (int col = 1; col < w - 1; col++) {
			int c = hill.cell( col, SisyphusLevel.BOTTOM_ROW );
			if (hill.heroFOV[c]) CellEmitter.get( c ).burst( Speck.factory( Speck.RUBBLE ), 2 );
		}
		Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.6f );
	}

	private int at( Char ch ) {
		Integer to = moves.get( ch );
		return to != null ? to : ch.pos;
	}

	private Char occupant( int cell ) {
		for (Char ch : Actor.chars()) {
			if (at( ch ) == cell) return ch;
		}
		return null;
	}

	private boolean open( int cell ) {
		return Dungeon.level.insideMap( cell ) && hill().free( cell ) && occupant( cell ) == null;
	}

	private void settle() {
		if (moves.isEmpty() && blows.isEmpty() && !flowed) return;
		flowed = false;
		LinkedHashMap<Char, Integer> slides = new LinkedHashMap<>( moves );
		ArrayList<Runnable> hits = new ArrayList<>( blows );
		moves.clear();
		blows.clear();
		then( () -> {
			for (Map.Entry<Char, Integer> move : slides.entrySet()) {
				Char ch = move.getKey();
				if (ch.isAlive() && move.getValue() != ch.pos) Pushing.slide( ch, move.getValue(), SisyphusLevel.SLIDE_TIME );
			}
		} );
		show().add( (Wait) () -> floorDone - Game.timeRunning );
		for (Runnable hit : hits) then( hit );
	}

	private void crush( Char ch ) {
		if (!ch.isAlive()) return;
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
		if (ch == Dungeon.hero) PixelScene.shake( 2, 0.3f );
		crashed( ch );
		hurt( ch, share( ch, SisyphusRules.BOTTOM_SHARE ), "swept", new Crush( this ) );
	}

	private void collide( Char ch ) {
		if (!ch.isAlive()) return;
		Callback hit = () -> {
			Sample.INSTANCE.play( Assets.Sounds.HIT );
			crashed( ch );
			hurt( ch, share( ch, SisyphusRules.WIND_BUMP_SHARE ), "swept", new Crush( this ) );
		};
		if (shown() && ch.sprite != null && ch.sprite.parent != null) {
			ch.sprite.parent.add( new SisyphusPatterns.Bump( ch.sprite, ch.pos, ch.pos + Dungeon.level.width(), hit ) );
			pause( SisyphusPatterns.Bump.TIME );
		} else {
			hit.call();
		}
	}

	private void crashed( Char ch ) {
		if (ch.sprite != null) ch.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "bump" ) );
	}

	private static int share( Char ch, float part ) {
		return Math.max( 1, Math.round( ch.HT * part ) );
	}

	private int asideFor( Char ch, int around ) {
		Stone stone = stone();
		return asideFor( ch, around, stone != null ? hill().col( stone.pos ) : SisyphusLevel.CENTRE_COL, SHOVE_REACH, this::open );
	}

	//바위가 지나가는 세 열 밖으로, 먼저 around와 같은 줄 옆칸, 없으면 reach 안의 가장 가까운 빈 칸
	private static int asideFor( Char ch, int around, int lane, int reach, IntPredicate open ) {
		SisyphusLevel hill = hill();
		int row = hill.row( around );
		int side = hill.col( ch.pos ) != lane ? Integer.signum( hill.col( ch.pos ) - lane ) : (Random.Int( 2 ) == 0 ? -1 : 1);
		for (int s : new int[]{ side, -side }) {
			int cell = hill.cell( lane + s * (SisyphusLevel.STONE_REACH + 1), row );
			if (open.test( cell )) return cell;
		}
		boolean[] inside = new boolean[hill.length()];
		for (int c = 0; c < inside.length; c++) inside[c] = hill.insideMap( c );
		PathFinder.buildDistanceMap( around, inside );
		int best = -1;
		for (int c = 0; c < inside.length; c++) {
			if (PathFinder.distance[c] > reach || Math.abs( hill.col( c ) - lane ) <= SisyphusLevel.STONE_REACH || !open.test( c )) continue;
			if (best < 0 || PathFinder.distance[c] < PathFinder.distance[best]) best = c;
		}
		return best;
	}

	private void endPush() {
		pushing = false;
		if (sprite != null) sprite.idle();
	}

	//다음 턴에 밀기가 먼저 와도 지금 선 줄과 열을 알림. 패턴 공격은 공중에서 와서 알린 칸이 비탈과 함께 흘러내리지 않음
	private void foretell() {
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return;
		if ((turn + 1) % sooner( SisyphusRules.WHEEL_EVERY ) == 0) foretellWheel( hero );
		if ((turn + 1 + SisyphusRules.VULTURE_OFFSET) % sooner( SisyphusRules.VULTURE_EVERY ) == 0) foretellDive( hero );
		if ((turn + 1) % SisyphusRules.WIND_EVERY == 0) foretellWind( hero );
		if (hill().row( hero.pos ) > SisyphusLevel.BOTTOM_ROW - SisyphusRules.HANDS_ROWS) foretellHands( hero );
		if (phase() >= 3) foretellChain( pushNext() );
	}

	private static boolean shown() {
		return Game.scene() instanceof GameScene && Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null;
	}

	private ArrayList<Integer> lines( int first, int min, int max ) {
		ArrayList<Integer> lines = new ArrayList<>();
		lines.add( first );
		ArrayList<Integer> others = new ArrayList<>();
		for (int l = min; l <= max; l++) {
			if (l != first) others.add( l );
		}
		Random.shuffle( others );
		for (int i = 0; i < phase() - 1 && i < others.size(); i++) lines.add( others.get( i ) );
		return lines;
	}

	private ArrayList<Integer> rowCells( int row ) {
		SisyphusLevel hill = hill();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int col = 1; col < hill.width() - 1; col++) {
			int c = hill.cell( col, row );
			if (hill.free( c )) cells.add( c );
		}
		return cells;
	}

	private static boolean hits( Char ch ) {
		return ch != null && !(ch instanceof Sisyphus) && !(ch instanceof Stone) && !(ch instanceof Thanatos);
	}

	private void sweep( Object texture, int fps, int[] cells, float time, boolean flip, SisyphusPatterns.Reach reach ) {
		if (shown()) {
			GameScene.effect( new SisyphusPatterns.Sweep( texture, fps, cells, time, flip, reach ) );
		} else {
			for (int c : cells) reach.cell( c );
		}
	}

	private ArrayList<Integer> colCells( int col ) {
		SisyphusLevel hill = hill();
		HashSet<Integer> stoneCells = hill.stoneCells();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int row = SisyphusLevel.TOP_ROW; row <= SisyphusLevel.BOTTOM_ROW; row++) {
			int c = hill.cell( col, row );
			if (!stoneCells.contains( c ) && c != pos) cells.add( c );
		}
		return cells;
	}

	private void foretellWheel( Hero hero ) {
		wheelRows.clear();
		wheelRows.addAll( lines( hill().row( hero.pos ), SisyphusLevel.TOP_ROW, SisyphusLevel.BOTTOM_ROW ) );
		for (int row : wheelRows) {
			for (int c : rowCells( row )) GameScene.targetedCell( c, 1 );
		}
		hero.interrupt();
	}

	private void rollWheel() {
		if (wheelRows.isEmpty()) return;
		ArrayList<Integer> rows = new ArrayList<>( wheelRows );
		wheelRows.clear();
		then( () -> {
			SisyphusLevel hill = hill();
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			boolean knocks = false;
			for (int row : rows) {
				boolean left = Random.Int( 2 ) == 0;
				int[] cells = new int[hill.width() - 2];
				for (int i = 0; i < cells.length; i++) cells[i] = hill.cell( left ? cells.length - i : 1 + i, row );
				knocks |= knocksAny( rowCells( row ) );
				HashSet<Char> struck = new HashSet<>();
				int step = left ? -1 : 1;
				sweep( Assets.Sprites.SISYPHUS_WHEEL, 12, cells, WHEEL_TIME, left, c -> burn( c, step, struck ) );
			}
			struckAll( WHEEL_TIME, knocks );
			liftFlyers();
		} );
	}

	//밀린 것은 지나가는 쪽 다음 칸에 서므로 한 번 지나갈 때 한 번만 맞음
	private void burn( int c, int step, HashSet<Char> struck ) {
		if (!hill().free( c )) return;
		if (hill().heroFOV[c]) CellEmitter.get( c ).burst( FlameParticle.FACTORY, 4 );
		Char ch = Actor.findChar( c );
		if (!hits( ch ) || ch.flying || !struck.add( ch )) return;
		//맞는 소리는 밀리기 전, 바퀴에 닿는 순간에 남
		if (ch == Dungeon.hero && ch.isAlive() && isAlive()) Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH );
		knock( ch, step, () -> runOver( ch ) );
	}

	private void struckAll( float time, boolean knocks ) {
		if (knocks) knocking = true;
		attacking( knocks ? time + KNOCK_TIME : time );
	}

	private static boolean knocksAny( ArrayList<Integer> cells ) {
		for (int c : cells) {
			Char ch = Actor.findChar( c );
			if (hits( ch ) && knockable( ch )) return true;
		}
		return false;
	}

	private static boolean knockable( Char ch ) {
		return !ch.flying && !ch.rooted;
	}

	//불바퀴와 독수리는 맞힌 것을 지나가는 쪽으로 한 칸 밀고, 다 밀린 뒤에 피해를 줌. 밀려 갈 칸이 막혔으면 바람처럼 부딪힘
	private void knock( Char ch, int step, Runnable blow ) {
		if (!knockable( ch )) {
			blow.run();
			return;
		}
		int to = ch.pos + step;
		if (open( to )) {
			knockTo( ch, to, blow );
			return;
		}
		Callback crash = () -> {
			Sample.INSTANCE.play( Assets.Sounds.HIT );
			crashed( ch );
			hurt( ch, share( ch, SisyphusRules.WIND_BUMP_SHARE ), "knocked", new Crush( this ) );
			blow.run();
		};
		if (shown() && ch.sprite != null && ch.sprite.parent != null) {
			ch.sprite.parent.add( new SisyphusPatterns.Bump( ch.sprite, ch.pos, to, crash ) );
		} else {
			crash.call();
		}
	}

	//패턴 연출 도중이라 차례를 기다리는 Pushing 대신 그림을 바로 옮김
	private void knockTo( Char ch, int to, Runnable blow ) {
		int from = ch.pos;
		ch.pos = to;
		Runnable arrive = () -> {
			Dungeon.level.occupyCell( ch );
			if (ch == Dungeon.hero) {
				Dungeon.hero.interrupt();
				Dungeon.observe();
				GameScene.updateFog();
			}
			blow.run();
		};
		if (shown() && ch.sprite != null && ch.sprite.parent != null) {
			ch.sprite.interruptMotion();
			Replay.push( ch.sprite, from, to, KNOCK_TIME );
			PosTweener move = new PosTweener( ch.sprite, ch.sprite.worldToCamera( to ), KNOCK_TIME );
			move.listener = tweener -> arrive.run();
			ch.sprite.parent.add( move );
			SisyphusPatterns.track( move );
		} else {
			arrive.run();
		}
	}

	private void liftFlyers() {
		if (!shown()) return;
		for (Char ch : Actor.chars()) {
			if (!ch.flying || ch.sprite == null || ch.sprite.parent == null) continue;
			GameScene.liftOverEffects( ch.sprite );
			if (!lifted.contains( ch.sprite )) lifted.add( ch.sprite );
		}
	}

	private void lowerFlyers() {
		for (CharSprite sprite : lifted) GameScene.returnToMobs( sprite );
		lifted.clear();
	}

	private void runOver( Char ch ) {
		if (!ch.isAlive() || !isAlive()) return;
		hurt( ch, armoured( ch, SisyphusRules.WHEEL_MIN, SisyphusRules.WHEEL_MAX ), "wheel", this, Burning.class );
		if (ch.tookLastHit()) Buff.affect( ch, Burning.class ).reignite( ch );
	}

	private void foretellDive( Hero hero ) {
		diveCols.clear();
		diveCols.addAll( lines( hill().col( hero.pos ), 1, hill().width() - 2 ) );
		for (int col : diveCols) {
			for (int c : colCells( col )) GameScene.targetedCell( c, 1 );
		}
		hero.interrupt();
	}

	private void dive() {
		if (diveCols.isEmpty()) return;
		ArrayList<Integer> cols = new ArrayList<>( diveCols );
		diveCols.clear();
		then( () -> {
			boolean knocks = false;
			for (int col : cols) {
				ArrayList<Integer> path = colCells( col );
				int[] cells = new int[path.size()];
				for (int i = 0; i < cells.length; i++) cells[i] = path.get( i );
				knocks |= knocksAny( path );
				HashSet<Char> struck = new HashSet<>();
				sweep( Assets.Sprites.SISYPHUS_VULTURE, 12, cells, DIVE_TIME, false, c -> claw( c, struck ) );
			}
			struckAll( DIVE_TIME, knocks );
		} );
	}

	//나는 것도 맞지만 밀리지는 않음. 밀린 것은 아래 칸에 서므로 한 번 내려올 때 한 번만 맞음
	private void claw( int c, HashSet<Char> struck ) {
		Char ch = Actor.findChar( c );
		if (!hits( ch ) || !isAlive() || !struck.add( ch )) return;
		if (shown() && hill().heroFOV[c]) Wound.hit( c );
		if (ch == Dungeon.hero) Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH );
		knock( ch, hill().width(), () -> {
			hurt( ch, armoured( ch, SisyphusRules.VULTURE_MIN, SisyphusRules.VULTURE_MAX ), "vulture", this, Bleeding.class );
			if (ch.tookLastHit()) Buff.affect( ch, Bleeding.class ).set( Math.max( 1, ch.HT * SisyphusRules.VULTURE_BLEED_SHARE ) );
		} );
	}

	private void foretellHands( Hero hero ) {
		ArrayList<Integer> around = new ArrayList<>();
		if (phase() >= 3) {
			for (int d : PathFinder.NEIGHBOURS9) around.add( d );
		} else {
			around.add( 0 );
			if (phase() == 2) for (int d : PathFinder.NEIGHBOURS4) around.add( d );
		}
		handsCells.clear();
		for (int d : around) {
			int c = hero.pos + d;
			if (hill().insideMap( c ) && hill().free( c )) handsCells.add( c );
		}
		for (int c : handsCells) GameScene.targetedCell( c, 1 );
		hero.interrupt();
	}

	private void grab() {
		if (handsCells.isEmpty()) return;
		ArrayList<Integer> cells = new ArrayList<>( handsCells );
		handsCells.clear();
		then( () -> {
			Sample.INSTANCE.play( Assets.Sounds.CURSED );
			Callback grasp = () -> {
				for (int c : cells) {
					Char ch = Actor.findChar( c );
					if (hits( ch ) && !ch.flying) hurt( ch, Random.NormalIntRange( SisyphusRules.HANDS_MIN, SisyphusRules.HANDS_MAX ), "hands", new Grasp( this ) );
				}
			};
			if (!shown()) {
				grasp.call();
				return;
			}
			//피해는 가장 늦게 솟는 손까지 다 움켜쥔 때 한 번에 줌
			float last = 0;
			for (int c : cells) {
				float wait = Random.Float( SisyphusPatterns.Hand.STAGGER );
				last = Math.max( last, wait );
				GameScene.effect( new SisyphusPatterns.Hand( c, wait, Random.Int( 2 ) == 0 ) );
			}
			SisyphusPatterns.after( last + SisyphusPatterns.Hand.GRASP, grasp );
			attacking( last + SisyphusPatterns.Hand.TIME );
			liftFlyers();
		} );
	}

	//저승의 손의 마법 피해. 마법 저항(AntiMagic 등)이 이 원천을 보고 피해를 줄임
	public static class Grasp extends AttackSource {
		public Grasp( Char attacker ) {
			super( attacker );
		}
	}

	//방어력에 깎이지 않는 물리 피해(깔림, 바람에 부딪힘). 피해 숫자에 원작의 방어 무시 아이콘이 붙음
	public static class Crush extends AttackSource {
		public Crush( Char attacker ) {
			super( attacker );
		}
	}

	private static int firstChain() {
		return sooner( SisyphusRules.CHAIN_EVERY ) - SisyphusRules.CHAIN_NOTICE;
	}

	//타나토스의 사슬: 사슬을 던지기 몇 턴 전에 타나토스가 시시포스 줄의 한쪽 벽 앞에 나타나고,
	//던지기 바로 앞 턴에 그쪽 끝에서 시시포스 옆 칸까지가 빨개짐. 밀기와 같은 턴에 오면 네 줄이 한꺼번에 흘러내리므로 한 턴 미룸
	private void foretellChain( boolean push ) {
		if (chainSide == 0) {
			if (--chainIn > 0) return;
			int side = thanatosSide();
			if (side == 0) return;
			chainSide = side;
			chainLeft = SisyphusRules.CHAIN_NOTICE;
			chainWarned = false;
			showThanatos();
			Sample.INSTANCE.play( Assets.Sounds.CHAINS );
			GLog.w( Messages.get( this, chainSide < 0 ? "thanatos_left" : "thanatos_right" ) );
			Dungeon.hero.interrupt();
			return;
		}
		placeThanatos();
		if (chainWarned || --chainLeft > 1) return;
		if (push) {
			chainLeft = 2;
			return;
		}
		chainWarned = true;
		for (int c : chainCells( chainSide )) GameScene.targetedCell( c, 1 );
		Dungeon.hero.interrupt();
	}

	private int thanatosSide() {
		int first = Random.Int( 2 ) == 0 ? -1 : 1;
		for (int side : new int[]{ first, -first }) {
			if (standable( thanatosCell( side ) )) return side;
		}
		return 0;
	}

	private boolean standable( int cell ) {
		return hill().free( cell ) && Actor.findChar( cell ) == null;
	}

	private int thanatosCell( int side ) {
		SisyphusLevel hill = hill();
		return hill.cell( side < 0 ? 1 : hill.width() - 2, hill.row( pos ) );
	}

	private void showThanatos() {
		hideThanatos();
		Thanatos thanatos = new Thanatos();
		thanatos.pos = thanatosCell( chainSide );
		GameScene.add( thanatos );
	}

	private void placeThanatos() {
		Thanatos thanatos = thanatos();
		if (thanatos == null) return;
		int cell = thanatosCell( chainSide );
		if (cell == thanatos.pos || !standable( cell )) return;
		thanatos.pos = cell;
		if (thanatos.sprite != null) thanatos.sprite.place( cell );
	}

	private static Thanatos thanatos() {
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Thanatos) return (Thanatos) m;
		}
		return null;
	}

	//쓰러뜨린 것이 아니므로 경험치나 처치 수 없이 층에서만 뺌
	private static void dismiss( Thanatos thanatos ) {
		Dungeon.level.mobs.remove( thanatos );
		Actor.remove( thanatos );
	}

	private void hideThanatos() {
		Thanatos thanatos = thanatos();
		if (thanatos == null) return;
		dismiss( thanatos );
		if (thanatos.sprite != null) thanatos.sprite.killAndErase();
	}

	private ArrayList<Integer> chainCells( int side ) {
		SisyphusLevel hill = hill();
		ArrayList<Integer> cells = new ArrayList<>();
		int col = hill.col( pos );
		int step = side < 0 ? 1 : -1;
		for (int c = thanatosCell( side ); hill.col( c ) != col; c += step) cells.add( c );
		return cells;
	}

	//누가 맞을지는 이 턴에 밀려나는 것을 다 보인 뒤에 정함
	private void throwChain() {
		if (!chainWarned) return;
		int side = chainSide;
		chainSide = 0;
		chainWarned = false;
		//던진 턴에도 foretellChain이 하나를 깎음
		chainIn = firstChain() + 1;
		then( () -> lash( side ) );
	}

	private void lash( int side ) {
		ArrayList<Integer> cells = chainCells( side );
		Char struck = this;
		//나는 것은 사슬이 그 밑을 지나감
		for (int c : cells) {
			Char ch = Actor.findChar( c );
			if (hits( ch ) && !ch.flying) {
				struck = ch;
				break;
			}
		}
		Char target = struck;
		chainPulled = struck == this;
		Sample.INSTANCE.play( Assets.Sounds.CHAINS );
		//던지는 순간 층에서 빼고, 그림만 던지는 동작을 마칠 때까지 남김
		Thanatos thanatos = thanatos();
		CharSprite thrower = thanatos == null ? null : thanatos.sprite;
		if (thanatos != null) dismiss( thanatos );
		if (!shown()) {
			if (thrower != null) thrower.killAndErase();
			chainHit( target );
			return;
		}
		if (thrower instanceof ThanatosSprite) ((ThanatosSprite) thrower).toss();
		if (thrower != null) SisyphusPatterns.track( thrower );
		int from = cells.isEmpty() ? pos : cells.get( 0 );
		float reach = SisyphusPatterns.Lash.reach( from, target.pos );
		SisyphusPatterns.Lash chain = new SisyphusPatterns.Lash( from, target.pos );
		SisyphusPatterns.after( ThanatosSprite.THROW_TIME, () -> {
			Dungeon.hero.sprite.parent.add( chain );
			Replay.effect( () -> GameScene.effectGroup( new SisyphusPatterns.Lash( from, target.pos ) ) );
		} );
		SisyphusPatterns.after( ThanatosSprite.THROW_TIME + reach, () -> chainHit( target ) );
		SisyphusPatterns.after( ThanatosSprite.THROW_TIME + reach + SisyphusPatterns.Lash.HOLD, () -> {
			chain.killAndErase();
			if (thrower != null) thrower.killAndErase();
		} );
		attacking( ThanatosSprite.THROW_TIME + reach + SisyphusPatterns.Lash.HOLD );
	}

	//막은 것에 피해 0을 주는 것은 원작처럼 머리 위에 0을 띄워 막았다는 것을 보이려는 것
	private void chainHit( Char struck ) {
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
		if (struck == this) {
			if (sprite != null) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "chain_hit" ) );
			Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		} else if (hits( struck ) && struck.isAlive()) {
			if (struck.sprite != null) struck.sprite.flash();
			struck.damage( 0, this );
		}
	}

	//한 번 민 비탈이 다 내려오고 피해까지 준 뒤에 다음 번을 밂. 다 밀면 밀기 간격을 처음부터 셈
	private void chainPush( int left ) {
		Stone stone = stone();
		if (stone == null) return;
		push( stone );
		settle();
		if (left > 1) {
			then( () -> chainPush( left - 1 ) );
		} else {
			pushTicks = 0;
		}
	}

	private void foretellWind( Hero hero ) {
		windWay = Random.Int( WIND_WAYS.length );
		showArrow();
		hero.interrupt();
	}

	//바위와 캐릭터에 가리지 않게 효과 층에 둠. 효과 층은 불러온 뒤 몹 그림을 이을 때 이미 있음
	private void showArrow() {
		clearArrow();
		windArrow = new SisyphusPatterns.WindArrow( WIND_WAYS[windWay] );
		GameScene.effect( windArrow );
	}

	private void blowWind() {
		if (windWay == NO_WIND) return;
		int[] way = WIND_WAYS[windWay];
		windWay = NO_WIND;
		then( () -> gust( way ) );
	}

	private void gust( int[] way ) {
		clearArrow();
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return;
		if (shown()) GameScene.effect( new SisyphusPatterns.Gust( hero.pos, way ) );
		if (hero.sprite != null) hero.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "wind" ) );
		if (hero.rooted) {
			pause( SisyphusPatterns.Gust.TIME );
			return;
		}
		int to = hero.pos + way[0] + way[1] * Dungeon.level.width();
		if (open( to )) {
			Pushing.slide( hero, to, WIND_TIME );
			return;
		}
		Callback bump = () -> {
			Sample.INSTANCE.play( Assets.Sounds.HIT );
			crashed( hero );
			hurt( hero, share( hero, SisyphusRules.WIND_BUMP_SHARE ), "wind", new Crush( this ) );
		};
		if (shown()) {
			hero.sprite.parent.add( new SisyphusPatterns.Bump( hero.sprite, hero.pos, to, bump ) );
			pause( SisyphusPatterns.Bump.TIME );
		} else {
			bump.call();
		}
	}

	private void clearArrow() {
		if (windArrow != null) windArrow.killAndErase();
		windArrow = null;
	}

	private void strike( Char ch, int min, int max, String cause ) {
		if (ch != null) hurt( ch, armoured( ch, min, max ), cause );
	}

	private static int armoured( Char ch, int min, int max ) {
		return Math.max( 0, Random.NormalIntRange( min, max ) - ch.drRoll() );
	}

	private void hurt( Char ch, int dmg, String cause ) {
		hurt( ch, dmg, cause, this );
	}

	private void hurt( Char ch, int dmg, String cause, Object src ) {
		hurt( ch, dmg, cause, src, null );
	}

	//쓰러진 뒤에는 이미 시작한 패턴 공격도 피해를 주지 않음
	private void hurt( Char ch, int dmg, String cause, Object src, Class<? extends Buff> follows ) {
		if (isAlive()) inflict( ch, dmg, cause, src, follows );
	}

	//뒤이어 붙일 상태가 영웅에게 새로 붙으며 알림을 내면 그 알림이 이 공격의 기록을 대신해, 한 번 맞을 때 기록은 한 줄
	private static void inflict( Char ch, int dmg, String cause, Object src, Class<? extends Buff> follows ) {
		if (!hits( ch ) || !ch.isAlive()) return;
		if (follows == null || !announces( ch, follows )) tell( ch, cause );
		wound( ch, dmg, cause, src );
	}

	private static boolean announces( Char ch, Class<? extends Buff> buff ) {
		return ch == Dungeon.hero && ch.buff( buff ) == null && !ch.isImmune( buff ) && ch.buff( PotionOfCleansing.Cleanse.class ) == null;
	}

	private static void wound( Char ch, int dmg, String cause, Object src ) {
		ch.damage( dmg, src );
		if (ch == Dungeon.hero && !ch.isAlive()) {
			Dungeon.fail( Sisyphus.class );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Sisyphus.class, cause + "_kill" ) );
		}
	}

	private static void tell( Char ch, String cause ) {
		if (ch == Dungeon.hero) {
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Sisyphus.class, cause + "_hurt" ) );
		} else if (ch.alignment == Alignment.ALLY && Dungeon.level.heroFOV[ch.pos]) {
			GLog.n( Messages.get( Sisyphus.class, cause + "_hurt_ally", Messages.capitalize( ch.name() ) ) );
		}
	}

	private void cancelPatterns() {
		generation++;
		show = null;
		chainPulled = false;
		wheelRows.clear();
		diveCols.clear();
		handsCells.clear();
		chainSide = 0;
		chainWarned = false;
		hideThanatos();
		windWay = NO_WIND;
		clearArrow();
		moves.clear();
		blows.clear();
		for (Rockfall rocks : buffs( Rockfall.class )) rocks.detach();
		SisyphusPatterns.stop();
		lowerFlyers();
		knocking = false;
		TargetedCell.dismissAll();
		if (pushing) endPush();
	}

	private void placeStone() {
		SisyphusLevel hill = hill();
		Stone stone = new Stone();
		int at = hill.clearCentreNear( pos - (SisyphusLevel.STONE_REACH + 1) * hill.width(), null );
		if (at < 0) return;
		stone.pos = at;
		GameScene.add( stone );
		hill.refreshStones();
	}

	static Stone stone() {
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Stone) return (Stone) m;
		}
		return null;
	}

	private static Sisyphus live() {
		if (!(Dungeon.level instanceof SisyphusLevel)) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Sisyphus && m.isAlive()) return (Sisyphus) m;
		}
		return null;
	}

	//쓰러진 뒤에도 낙석이 끝나 봉쇄가 풀릴 때까지는 언덕을 나갈 수 없으므로 싸움이 이어지는 것으로 봄
	public static boolean fightActive() {
		return Dungeon.level instanceof SisyphusLevel && (Dungeon.level.locked || live() != null);
	}

	public static void place( SisyphusLevel level ) {
		Sisyphus boss = new Sisyphus();
		boss.pos = level.cell( SisyphusLevel.CENTRE_COL, SisyphusLevel.SISYPHUS_ROW );
		level.mobs.add( boss );
		Stone stone = new Stone();
		stone.pos = level.cell( SisyphusLevel.CENTRE_COL, SisyphusLevel.STONE_ROW );
		level.mobs.add( stone );
	}

	public static void endFightForGood() {
		if (!fightActive()) return;

		Statistics.sisyphusDone = true;
		Sisyphus boss = live();
		if (boss != null) boss.cancelPatterns();
		Stone stone = stone();
		if (stone != null) {
			Dungeon.level.mobs.remove( stone );
			Actor.remove( stone );
		}
		if (boss != null) {
			Dungeon.level.mobs.remove( boss );
			Actor.remove( boss );
		}
		Dungeon.level.unseal();
	}

	@Override
	public void die( Object cause ) {
		Statistics.sisyphusDone = true;
		cancelPatterns();

		GameScene.bossSlain();
		int fell = pos;
		super.die( cause );
		leaveShard( fell );
	}

	private void leaveShard( int fell ) {
		Legacy.onHiddenBossSlain( Sisyphus.class );
		Heap shard = dropLoot( new SisyphusShard(), fell );
		if (shard.sprite != null) shard.sprite.drop();

		Stone stone = stone();
		if (stone != null) stone.topple( fell );
		else release( fell );

		yell( Messages.get( this, "defeated" ) );
	}

	private static void release( int at ) {
		hill().openStairs( at );
		Dungeon.level.unseal();
	}

	public enum Climb {
		NONE, SEND_BACK, MEET
	}

	private static final int FIRST_CLIMB_DEPTH = 19;
	public static final int TOP_DEPTH = 16;

	public static int firstClimbDepth() {
		return FIRST_CLIMB_DEPTH - Legacy.active( Legacy.Upgrade.SISYPHUS_CLIMB );
	}

	//기록창 글은 도착한 층의 화면이 뜬 뒤에 보여야 해서 그때까지 들고 있음
	private static String notice = null;

	public static Climb climb( Hero hero ) {
		return climb( hero.buff( AscensionChallenge.class ) != null,
				hero.belongings.getItem( ThrowingStone.class ) != null, Dungeon.depth );
	}

	static Climb climb( boolean ascending, boolean stone, int depth ) {
		if (Statistics.sisyphusDone || !ascending) return Climb.NONE;

		if (depth == TOP_DEPTH) {
			if (!stone) return Climb.NONE;
			if (Statistics.sisyphusClimb == TOP_DEPTH) return Climb.MEET;
			Statistics.sisyphusClimb = firstClimbDepth();
			notice = "sent_back";
			return Climb.SEND_BACK;
		}
		if (stone && Statistics.sisyphusClimb == depth) Statistics.sisyphusClimb = depth - 1;
		return Climb.NONE;
	}

	public static void sayNotice() {
		if (notice != null) GLog.w( Messages.get( Sisyphus.class, notice ) );
		notice = null;
	}

	public static void satisfyCondition() {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		Statistics.sisyphusDone = false;
		Statistics.sisyphusClimb = TOP_DEPTH;
		if (hero.belongings.getItem( ThrowingStone.class ) != null) return;
		ThrowingStone stone = new ThrowingStone();
		if (!stone.collect()) Dungeon.level.drop( stone, hero.pos ).sprite.drop();
	}

	private static final String STARTED = "started";
	private static final String TURN = "turn";
	private static final String CHAIN_IN = "chain_in";
	private static final String WHEEL_ROWS = "wheel_rows";
	private static final String DIVE_COLS = "dive_cols";
	private static final String HANDS_CELLS = "hands_cells";
	private static final String CHAIN_SIDE = "chain_side";
	private static final String CHAIN_LEFT = "chain_left";
	private static final String CHAIN_WARNED = "chain_warned";
	private static final String WIND_WAY = "wind_way";
	private static final String NEXT_TURN = "next_turn";

	private static int[] array( ArrayList<Integer> list ) {
		int[] out = new int[list.size()];
		for (int i = 0; i < out.length; i++) out[i] = list.get( i );
		return out;
	}

	private static void fill( ArrayList<Integer> list, Bundle bundle, String key ) {
		list.clear();
		if (!bundle.contains( key )) return;
		for (int v : bundle.getIntArray( key )) list.add( v );
	}

	@Override
	protected void fixTime( float decrement ) {
		super.fixTime( decrement );
		nextTurn -= decrement;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		thresholds.storeInBundle( bundle );
		bundle.put( STARTED, started );
		bundle.put( TURN, turn );
		bundle.put( CHAIN_IN, chainIn );
		bundle.put( WHEEL_ROWS, array( wheelRows ) );
		bundle.put( DIVE_COLS, array( diveCols ) );
		bundle.put( HANDS_CELLS, array( handsCells ) );
		bundle.put( CHAIN_SIDE, chainSide );
		bundle.put( CHAIN_LEFT, chainLeft );
		bundle.put( CHAIN_WARNED, chainWarned );
		bundle.put( WIND_WAY, windWay );
		bundle.put( NEXT_TURN, nextTurn );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		thresholds.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
		turn = bundle.getInt( TURN );
		chainIn = Math.max( 1, bundle.getInt( CHAIN_IN ) );
		fill( wheelRows, bundle, WHEEL_ROWS );
		fill( diveCols, bundle, DIVE_COLS );
		fill( handsCells, bundle, HANDS_CELLS );
		chainSide = bundle.getInt( CHAIN_SIDE );
		chainLeft = bundle.getInt( CHAIN_LEFT );
		chainWarned = bundle.getBoolean( CHAIN_WARNED );
		windWay = bundle.contains( WIND_WAY ) ? bundle.getInt( WIND_WAY ) : NO_WIND;
		nextTurn = bundle.getFloat( NEXT_TURN );
		if (started) BossHealthBar.assignBoss( this );
	}

	//불러온 뒤 장면을 만들며 그림을 이을 때, 나와 있던 바람 화살표를 다시 세움. 빨간 칸과 타나토스는 층이 저장함
	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (windWay != NO_WIND && windArrow == null) showArrow();
		if (pushing && pushTicks == SisyphusRules.TURNS_PER_PUSH - 1) ((SisyphusSprite) sprite).brace();
	}

	//사슬을 던지기 전에 시시포스 줄 끝에 서는 타나토스. 사슬은 시시포스의 차례에 던지므로 이 몹은 서 있기만 함
	public static class Thanatos extends Mob {

		{
			spriteClass = ThanatosSprite.class;

			HP = HT = 1;
			EXP = 0;
			maxLvl = -2;
			defenseSkill = 0;

			state = PASSIVE;
			alignment = Alignment.ENEMY;

			properties.add( Property.IMMOVABLE );
			properties.add( Property.SUMMON );
			properties.add( Property.UNAFFECTED );
		}

		@Override
		protected boolean act() {
			spend( TICK );
			return true;
		}

		public boolean facesLeft() {
			return Dungeon.level.width() / 2 < pos % Dungeon.level.width();
		}

		@Override
		public String description() {
			Sisyphus boss = live();
			return Messages.get( this, "desc", boss == null ? 1 : Math.max( 1, boss.chainLeft ) );
		}

		@Override
		public boolean isInvulnerable( Class effect ) {
			return true;
		}

		@Override
		public float spawningWeight() {
			return 0;
		}

		@Override
		public boolean reset() {
			return true;
		}
	}

	public static class Stone extends Mob {

		{
			spriteClass = SisyphusStoneSprite.class;

			HP = HT = 1;
			EXP = 0;
			maxLvl = -2;
			defenseSkill = 0;

			state = PASSIVE;
			alignment = Alignment.NEUTRAL;

			properties.add( Property.IMMOVABLE );
			properties.add( Property.OBJECT );
		}

		@Override
		protected boolean act() {
			throwItems();
			spend( TICK );
			if (stairs >= 0 && !landed) return land();
			//굴러떨어지는 도중 저장되어 첫 낙석을 알리기 전이면 이어서 알림
			if (landed && stairs >= 0 && buff( Aftershock.class ) == null) quake();
			return true;
		}

		//시시포스가 쓰러진 칸(계단이 나올 곳). 낙석이 다 떨어지면 -1
		private int stairs = -1;
		private boolean landed = false;
		private int shocks = 0;

		void topple( int stairs ) {
			this.stairs = stairs;
			timeToNow();
			spend( TICK );
			for (int c : path()) GameScene.targetedCell( c, 1 );
			Dungeon.hero.interrupt();
		}

		private ArrayList<Integer> path() {
			SisyphusLevel hill = hill();
			ArrayList<Integer> cells = new ArrayList<>();
			int lane = hill.col( pos );
			for (int row = hill.row( pos ) + SisyphusLevel.STONE_REACH + 1; row <= SisyphusLevel.BOTTOM_ROW; row++) {
				for (int d = -SisyphusLevel.STONE_REACH; d <= SisyphusLevel.STONE_REACH; d++) cells.add( hill.cell( lane + d, row ) );
			}
			return cells;
		}

		//바위가 박히는 순간 낙석이 시작되므로, 굴러떨어지는 그림이 끝날 때까지 다음 차례를 미룸
		private boolean land() {
			landed = true;
			SisyphusLevel hill = hill();
			ArrayList<Integer> path = path();
			int lane = hill.col( pos );
			IntPredicate open = c -> hill.insideMap( c ) && hill.free( c ) && !path.contains( c ) && Actor.findChar( c ) == null;
			for (int c : path) {
				Char ch = Actor.findChar( c );
				if (ch == null) continue;
				int aside = asideFor( ch, c, lane, hill.length(), open );
				if (aside >= 0) Pushing.slide( ch, aside, SisyphusLevel.SLIDE_TIME );
				inflict( ch, armoured( ch, SisyphusRules.SHOVE_MIN, SisyphusRules.SHOVE_MAX ), "roll", this, null );
			}

			pos = hill.cell( lane, SisyphusLevel.BOTTOM_ROW - SisyphusLevel.STONE_REACH );
			hill.refreshStones();
			for (int c : hill.footprint( pos )) {
				if (hill.plants.get( c ) == null) continue;
				hill.plants.remove( c );
				GameScene.updateMap( c );
			}
			throwItems();

			Callback crash = () -> {
				PixelScene.shake( 3, 0.8f );
				Sample.INSTANCE.play( Assets.Sounds.ROCKS );
				for (int c : hill.footprint( pos )) {
					if (hill.heroFOV[c]) CellEmitter.get( c ).burst( Speck.factory( Speck.RUBBLE ), 4 );
				}
				GLog.w( Messages.get( Sisyphus.class, "aftermath" ) );
				quake();
			};
			if (sprite instanceof SisyphusStoneSprite && sprite.parent != null) {
				((SisyphusStoneSprite) sprite).fall( pos, () -> {
					crash.call();
					next();
				} );
				return false;
			}
			if (sprite != null) sprite.place( pos );
			crash.call();
			return true;
		}

		void shaken() {
			shocks++;
			GLog.w( Messages.get( Sisyphus.class, "aftershock", shocks, SisyphusRules.AFTERSHOCKS ) );
		}

		void quake() {
			if (shocks >= SisyphusRules.AFTERSHOCKS) {
				release( stairs );
				stairs = -1;
				return;
			}
			SisyphusLevel hill = hill();
			HashSet<Integer> stoneCells = hill.stoneCells();
			ArrayList<Integer> cells = new ArrayList<>();
			for (int c = 0; c < hill.length(); c++) {
				if (hill.insideMap( c ) && !stoneCells.contains( c )) cells.add( c );
			}
			DelayedRockFall.telegraph( this, cells, SisyphusRules.AFTERSHOCK_CHANCE, Aftershock.class );
		}

		@Override
		protected void throwItems() {
			if (!(Dungeon.level instanceof SisyphusLevel)) return;
			ArrayList<Integer> covered = hill().footprint( pos );
			for (int c : covered) {
				Heap heap = Dungeon.level.heaps.get( c );
				if (heap == null || heap.type != Heap.Type.HEAP) continue;
				int dest = -1;
				for (int d = 0; d < Dungeon.level.length(); d++) {
					if (!hill().free( d )) continue;
					if (dest < 0 || Dungeon.level.trueDistance( c, d ) < Dungeon.level.trueDistance( c, dest )) dest = d;
				}
				if (dest < 0) return;
				Heap moved = Dungeon.level.drop( heap.pickUp(), dest );
				if (moved.sprite != null) moved.sprite.drop( c );
			}
		}

		//제자리에서 굴러 오르다 멈춘 회전 모습(0-7). 다시 밀려도 이 모습에서 이어 돎
		private int pose = 0;

		public int pose() {
			return pose;
		}

		public void pose( int pose ) {
			this.pose = pose;
		}

		private static final String POSE = "pose";
		private static final String STAIRS = "stairs";
		private static final String LANDED = "landed";
		private static final String SHOCKS = "shocks";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( POSE, pose );
			bundle.put( STAIRS, stairs );
			bundle.put( LANDED, landed );
			bundle.put( SHOCKS, shocks );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			pose = bundle.getInt( POSE );
			stairs = bundle.contains( STAIRS ) ? bundle.getInt( STAIRS ) : -1;
			landed = bundle.getBoolean( LANDED );
			shocks = bundle.getInt( SHOCKS );
		}

		@Override
		public boolean covers( int cell ) {
			return Dungeon.level instanceof SisyphusLevel && ((SisyphusLevel) Dungeon.level).footprint( pos ).contains( cell );
		}

		@Override
		public boolean interact( Char c ) {
			return true;
		}

		@Override
		public boolean isInvulnerable( Class effect ) {
			return true;
		}

		@Override
		public void damage( int dmg, Object src ) {
		}

		@Override
		public boolean add( Buff buff ) {
			return buff instanceof Aftershock && super.add( buff );
		}

		@Override
		public float spawningWeight() {
			return 0;
		}

		@Override
		public boolean reset() {
			return true;
		}
	}
}

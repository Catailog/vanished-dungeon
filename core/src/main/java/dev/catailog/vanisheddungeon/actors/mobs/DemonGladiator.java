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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.ChainSnare;
import dev.catailog.vanisheddungeon.actors.buffs.BossOpeningCount;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Chains;
import dev.catailog.vanisheddungeon.effects.Effects;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.Wound;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.levels.traps.ChainTrap;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.DemonGladiatorSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DemonGladiator extends Mob {

	{
		spriteClass = DemonGladiatorSprite.class;

		HP = HT = 600;
		defenseSkill = 20;
		EXP = 0;

		properties.add(Property.SEMIBOSS);
		properties.add(Property.DEMONIC);

		immunities.add(ChainSnare.class);
	}

	private static final float PHASE_2_AT = 0.67f;
	private static final float PHASE_3_AT = 0.34f;

	private static final int HOOK_RANGE = 4;
	private static final int WHIRL_RADIUS = 2;
	private static final int WHIRL_OUTER_RADIUS = 4;
	private static final int ARENA_RADIUS = 6;
	private static final float CROWD_CELL_CHANCE = 0.35f;
	private static final int TAUNT_INTERVAL = 12;
	private static final int CHARGE_MIN_RANGE = 3;
	private static final int CROSS_RANGE = 4;
	static final int CROSS_DIAGONALS = 0;
	static final int CROSS_STRAIGHTS = 1;

	private static final int FAR_DISTANCE = 4;
	private static final int CHASE_BLOWS = 3;
	private static final int FINAL_CHARGES = 3;
	private static final int CHECKER_BLOWS = 3;
	private static final int SNARES_THROWN = 5;
	private static final int MOST_SNARES = 12;
	private static final int SNARE_BREAK_RADIUS = 2;

	private static final int OPEN_AFTER_CHASE = 2;
	private static final int OPEN_AFTER_HOOK = 2;
	private static final int OPEN_AFTER_CHARGE = 2;
	private static final int OPEN_AFTER_WHIRL = 3;
	private static final int OPEN_AFTER_CROSS = 1;
	private static final int OPEN_AFTER_CHECKER = 2;

	private enum Attack { NONE, SWEEP, WIDE_SWEEP, HOOK, WHIRL, WHIRL_OUTER, CHARGE, CROSS_STRAIGHT, CROSS_DIAGONAL, CHECKER, SNARE }

	private int phase = 1;
	private boolean fightStarted = false;

	private int sweepCooldown;
	private int hookCooldown;
	private int whirlCooldown;
	private int chargeCooldown;
	private int crossCooldown;
	private int checkerCooldown;
	private int snareCooldown;
	private int crowdCooldown;
	private int tauntCooldown;

	//기술 대기에서 아직 빼지 않은 턴. 두 배로 빨리 걸으면 한 번 행동해도 반 턴만 흐른다
	private float uncounted = 1;
	//예고한 공격을 치거나 틈을 보이는 턴에는 기술 대기가 줄지 않는다
	private boolean counting = false;

	private Attack pending = Attack.NONE;
	private int pendingDelay = 0;
	private int[] pendingCells = new int[0];
	private int comboLeft = 0;
	private boolean comboLanded = false;
	private boolean pulling = false;

	private boolean raisingToCrowd = false;
	private int exposed = 0;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return exposed > 0 ? 0 : super.defenseSkill( enemy );
	}

	@Override
	public int drRoll() {
		return exposed > 0 ? 0 : super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public float speed() {
		return phase == 3 ? super.speed() * 2 : super.speed();
	}

	//한 번에 아무리 세게 맞아도 다음 페이즈 문턱에서 멈춰, 페이즈를 건너뛰지 않는다
	@Override
	protected int hpFloor( int dmg, Object src ) {
		int floor = phaseFloor( HT, phase );
		return floor >= 0 && dmg < HP ? floor : NO_HP_FLOOR;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (exposed > 0) {
			dmg *= 2;
			breakSnares();
		}
		int floor = phaseFloor( HT, phase );
		super.damage( floor < 0 ? dmg : Math.min( dmg, HP - floor ), src );
		if (!isAlive()) return;

		int next = phaseAt( HP, HT, phase );
		if (phase == 1 && next >= 2) {
			raisingToCrowd = true;
			crowdCooldown = 2;
			whirlCooldown = 3;
			snareCooldown = 6;
		}
		if (phase < 3 && next == 3) {
			tauntCooldown = TAUNT_INTERVAL;
			crossCooldown = 2;
			checkerCooldown = 6;
			BossHealthBar.bleed( true );
			GLog.w( Messages.get( this, "phase3" ) );
		}
		phase = next;
	}

	//이 페이즈에서 내려갈 수 있는 가장 낮은 체력. 마지막 페이즈는 -1
	static int phaseFloor( int ht, int phase ) {
		if (phase == 1) return (int) Math.floor( ht * PHASE_2_AT );
		if (phase == 2) return (int) Math.floor( ht * PHASE_3_AT );
		return -1;
	}

	static int phaseAt( int hp, int ht, int current ) {
		int byHealth = hp <= ht * PHASE_3_AT ? 3 : (hp <= ht * PHASE_2_AT ? 2 : 1);
		return Math.max( current, byHealth );
	}

	@Override
	protected void spend( float time ) {
		float before = cooldown();
		super.spend( time );
		if (counting) uncounted += cooldown() - before;
	}

	@Override
	protected boolean act() {
		if (pending != Attack.NONE) {
			//사슬이 날아가는 동안 화면을 다시 만들면 콜백이 오지 않아 참으로 남는다
			pulling = false;
			if (pendingDelay > 0) {
				if (--pendingDelay == 0) showMarked();
			} else {
				land();
			}
			spend( TICK );
			return !pulling;
		}

		if (exposed > 0 && --exposed == 0) Buff.detach( this, Opening.class );
		if (exposed > 0) {
			spend( TICK );
			return true;
		}

		if (!fightStarted || !Dungeon.hero.isAlive()) {
			return super.act();
		}

		//돌은 관중이 던지는 것이라 검투사가 마비되어도 날아옴
		if (paralysed > 0) {
			crowdCooldown--;
			crowdThrows();
			return super.act();
		}

		counting = true;
		int turns = (int) (uncounted + 0.001f);
		uncounted -= turns;
		sweepCooldown -= turns;
		hookCooldown -= turns;
		whirlCooldown -= turns;
		chargeCooldown -= turns;
		crossCooldown -= turns;
		checkerCooldown -= turns;
		snareCooldown -= turns;
		crowdCooldown -= turns;
		tauntCooldown -= turns;
		if (Dungeon.level.distance( pos, Dungeon.hero.pos ) >= FAR_DISTANCE) {
			hookCooldown -= turns;
			chargeCooldown -= turns;
		}

		if (raisingToCrowd) {
			raisingToCrowd = false;
			playTaunt();
			GLog.w( Messages.get( this, "phase2" ) );
			spend( TICK );
			return true;
		}

		if (phase >= 2 && crowdCooldown <= 0) {
			crowdCooldown = phase == 3 ? Random.NormalIntRange( 6, 10 ) : Random.NormalIntRange( 10, 15 );
			GLog.w( Messages.get( this, "crowd" ) );
			DelayedRockFall.telegraph( this, arenaCells(), CROWD_CELL_CHANCE, CrowdRockfall.class );
			return super.act();
		}

		if (phase == 3 && tauntCooldown <= 0) {
			tauntCooldown = TAUNT_INTERVAL;
			playTaunt();
			GLog.w( Messages.get( this, "taunt" ) );
			spend( TICK );
			return true;
		}

		if (startAttack()) {
			spend( TICK );
			return true;
		}

		return super.act();
	}

	private void cancelAttack() {
		pending = Attack.NONE;
		pendingDelay = 0;
		pendingCells = new int[0];
		comboLeft = 0;
		comboLanded = false;
	}

	private boolean crowdThrows() {
		if (phase < 2 || crowdCooldown > 0) return false;
		crowdCooldown = phase == 3 ? Random.NormalIntRange( 6, 10 ) : Random.NormalIntRange( 10, 15 );
		GLog.w( Messages.get( this, "crowd" ) );
		DelayedRockFall.telegraph( this, arenaCells(), CROWD_CELL_CHANCE, CrowdRockfall.class );
		return true;
	}

	private boolean startAttack() {
		Char hero = Dungeon.hero;
		boolean sees = Dungeon.level.heroFOV[pos];
		int distance = Dungeon.level.distance( pos, hero.pos );

		if (pinned()) return false;

		if (sees && phase == 3 && checkerCooldown <= 0) {
			checkerCooldown = Random.NormalIntRange( 16, 20 );
			startCombo( CHECKER_BLOWS );
			GLog.w( Messages.get( this, "checker" ) );
			markChecker();
			return true;
		}

		if (sees && phase == 3 && crossCooldown <= 0) {
			boolean onStraight = marked( crossCells( CROSS_STRAIGHTS ), hero.pos );
			if (onStraight || marked( crossCells( CROSS_DIAGONALS ), hero.pos )) {
				crossCooldown = Random.NormalIntRange( 14, 18 );
				startCombo( 2 );
				GLog.w( Messages.get( this, "cross" ) );
				if (onStraight) mark( Attack.CROSS_STRAIGHT, crossCells( CROSS_STRAIGHTS ) );
				else mark( Attack.CROSS_DIAGONAL, crossCells( CROSS_DIAGONALS ) );
				return true;
			}
		}

		if (sees && phase >= 2 && snareCooldown <= 0) {
			int[] cells = snareCells();
			if (cells.length > 0) {
				snareCooldown = Random.NormalIntRange( 12, 16 );
				GLog.w( Messages.get( this, "snare" ) );
				mark( Attack.SNARE, cells );
				return true;
			}
		}

		if (sees && phase >= 2 && whirlCooldown <= 0 && distance <= WHIRL_RADIUS) {
			whirlCooldown = Random.NormalIntRange( 12, 16 );
			startCombo( 2 );
			GLog.w( Messages.get( this, "whirl" ) );
			playTaunt();
			mark( Attack.WHIRL, ringCells( 1, WHIRL_RADIUS ), 1 );
			return true;
		}

		if (sees && chargeCooldown <= 0 && distance >= CHARGE_MIN_RANGE) {
			int[] path = chargePath( hero.pos );
			if (path != null) {
				chargeCooldown = Random.NormalIntRange( 14, 18 );
				startCombo( phase == 3 ? FINAL_CHARGES : 1 );
				GLog.w( Messages.get( this, "charge" ) );
				mark( Attack.CHARGE, path );
				return true;
			}
		}

		if (sees && hookCooldown <= 0 && distance >= 2 && distance <= HOOK_RANGE) {
			int[] path = hookPath( hero.pos );
			if (path != null) {
				hookCooldown = Random.NormalIntRange( 8, 12 );
				mark( Attack.HOOK, path );
				return true;
			}
		}

		if (sweepCooldown <= 0 && Dungeon.level.adjacent( pos, hero.pos )) {
			sweepCooldown = Random.NormalIntRange( 8, 12 );
			startCombo( CHASE_BLOWS );
			GLog.w( Messages.get( this, "chase" ) );
			mark( Attack.SWEEP, sweepCells( hero.pos ) );
			return true;
		}

		return false;
	}

	private void mark( Attack attack, int[] cells ) {
		mark( attack, cells, 0 );
	}

	private void mark( Attack attack, int[] cells, int delay ) {
		pending = attack;
		pendingDelay = delay;
		pendingCells = cells;
		if (delay == 0) {
			showMarked();
		} else {
			if (sprite != null) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "whirl_ready" ) );
			Dungeon.hero.interrupt();
		}
	}

	private void showMarked() {
		if (sprite != null && sprite.parent != null) {
			for (int cell : pendingCells) {
				GameScene.targetedCell( cell, 1f );
			}
		}
		Dungeon.hero.interrupt();
	}

	private static boolean marked( int[] cells, int cell ) {
		for (int c : cells) {
			if (c == cell) return true;
		}
		return false;
	}

	private boolean pinned() {
		return Dungeon.hero.paralysed > 0 || Dungeon.hero.rooted;
	}

	private void startCombo( int marks ) {
		comboLeft = marks - 1;
		comboLanded = false;
	}

	private boolean comboGoesOn() {
		return comboLeft > 0 && Dungeon.hero.isAlive() && !pinned();
	}

	private void endCombo( int open, Class<? extends Opening> kind, String missKey ) {
		comboLeft = 0;
		if (!comboLanded && Dungeon.hero.isAlive()) {
			expose( open, kind );
			GLog.p( Messages.get( this, missKey ) );
		}
	}

	private void expose( int turns, Class<? extends Opening> kind ) {
		exposed = Math.max( exposed, turns );
		for (Opening shown : buffs( Opening.class )) {
			if (!kind.isInstance( shown )) shown.detach();
		}
		Opening opening = Buff.affect( this, kind );
		opening.start( exposed );
		if (sprite != null) sprite.showStatus( CharSprite.WARNING, opening.name() );
	}

	private void land() {
		Attack attack = pending;
		int[] cells = pendingCells;
		pending = Attack.NONE;
		pendingCells = new int[0];
		Char hero = Dungeon.hero;
		boolean hit = hero.isAlive() && marked( cells, hero.pos );

		switch (attack) {
			case SWEEP:
				slash( hero, cells, hit, 20, 30 );
				if (comboGoesOn() && closeIn()) {
					comboLeft--;
					mark( Attack.SWEEP, sweepCells( hero.pos ) );
				} else {
					endCombo( OPEN_AFTER_CHASE, Exhausted.class, "chase_miss" );
				}
				break;
			case WIDE_SWEEP:
				slash( hero, cells, hit, 20, 30 );
				endCombo( OPEN_AFTER_HOOK, Staggered.class, "hook_miss" );
				break;
			case WHIRL: case WHIRL_OUTER:
				playTaunt();
				Sample.INSTANCE.play( Assets.Sounds.CHAINS );
				whirlsThrough( cells );
				if (hit) {
					comboLanded = true;
					strike( hero, 15, 20 );
					if (hero.isAlive()) throwBack( hero, pos );
				}
				if (comboGoesOn()) {
					comboLeft--;
					GLog.w( Messages.get( this, "whirl_outer" ) );
					mark( Attack.WHIRL_OUTER, ringCells( WHIRL_RADIUS + 1, WHIRL_OUTER_RADIUS ), 1 );
				} else {
					endCombo( OPEN_AFTER_WHIRL, Exhausted.class, "whirl_miss" );
				}
				break;
			case HOOK:
				sprite.attack( cells[cells.length - 1], idleAfter() );
				Sample.INSTANCE.play( Assets.Sounds.CHAINS );
				if (hit) {
					pull( hero, cells );
				} else {
					chainTo( cells[cells.length - 1] );
				}
				break;
			case CHARGE:
				charge( hero, cells );
				break;
			case CROSS_STRAIGHT: case CROSS_DIAGONAL:
				slash( hero, cells, hit, 15, 20 );
				if (comboGoesOn()) {
					comboLeft--;
					if (attack == Attack.CROSS_STRAIGHT) mark( Attack.CROSS_DIAGONAL, crossCells( CROSS_DIAGONALS ) );
					else mark( Attack.CROSS_STRAIGHT, crossCells( CROSS_STRAIGHTS ) );
				} else {
					endCombo( OPEN_AFTER_CROSS, Exhausted.class, "cross_miss" );
				}
				break;
			case CHECKER:
				slash( hero, cells, hit, 15, 20 );
				if (comboGoesOn()) {
					comboLeft--;
					markChecker();
				} else {
					endCombo( OPEN_AFTER_CHECKER, Exhausted.class, "checker_miss" );
				}
				break;
			case SNARE:
				sprite.attack( cells[0], idleAfter() );
				Sample.INSTANCE.play( Assets.Sounds.CHAINS );
				for (int cell : cells) {
					chainTo( cell );
					layChain( cell );
				}
				break;
			default:
				break;
		}
	}

	private void slash( Char hero, int[] cells, boolean hit, int minDamage, int maxDamage ) {
		sprite.attack( cells[0], idleAfter() );
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH );
		cutsThrough( cells );
		if (hit) {
			comboLanded = true;
			strike( hero, minDamage, maxDamage );
		}
	}

	private void strike( Char hero, int minDamage, int maxDamage ) {
		hero.damage( Random.NormalIntRange( minDamage, maxDamage ), this );
		if (!hero.isAlive()) {
			Dungeon.fail( this );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
		}
	}

	private boolean closeIn() {
		Char hero = Dungeon.hero;
		if (Dungeon.level.adjacent( pos, hero.pos )) return true;

		int best = -1;
		for (int dir : PathFinder.NEIGHBOURS8) {
			int cell = pos + dir;
			if (!Dungeon.level.adjacent( cell, hero.pos ) || !Dungeon.level.passable[cell] || Actor.findChar( cell ) != null) continue;
			if (best == -1 || Dungeon.level.trueDistance( cell, hero.pos ) < Dungeon.level.trueDistance( best, hero.pos )) {
				best = cell;
			}
		}
		if (best == -1) return false;

		Actor.add( new Pushing( this, pos, best ) );
		pos = best;
		Dungeon.level.occupyCell( this );
		return true;
	}

	private void cutsThrough( int[] cells ) {
		for (int cell : cells) {
			if (Dungeon.level.heroFOV[cell]) Wound.hit( cell );
		}
	}

	private void chainTo( int cell ) {
		if (sprite.parent != null) {
			sprite.parent.add( new Chains( sprite.center(), DungeonTilemap.raisedTileCenterToWorld( cell ), Effects.Type.CHAIN, null ) );
		}
	}

	private void whirlsThrough( int[] cells ) {
		cutsThrough( cells );
		for (int dir : PathFinder.CIRCLE8) {
			int furthest = -1;
			for (int step = 1; step <= WHIRL_OUTER_RADIUS; step++) {
				if (marked( cells, pos + dir * step )) furthest = pos + dir * step;
			}
			if (furthest != -1) chainTo( furthest );
		}
	}

	private void charge( Char hero, int[] path ) {
		int stop = pos;
		boolean struck = false;
		for (int cell : path) {
			Char ch = Actor.findChar( cell );
			if (ch != null) {
				struck = ch == hero;
				break;
			}
			stop = cell;
		}
		//벽에 들이받는 소리와 흔들림, 그 뒤의 무방비는 달려가는 움직임이 끝난 다음에 온다.
		//스프라이트가 없으면 Pushing이 콜백을 부르지 않으므로 바로 들이받는다
		boolean animate = stop != pos && sprite != null && sprite.parent != null;
		if (stop != pos) {
			Actor.add( new Pushing( this, pos, stop, animate && !struck ? this::crash : null ) );
			pos = stop;
			Dungeon.level.occupyCell( this );
		}
		if (struck) {
			comboLanded = true;
			comboLeft = 0;
			Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
			strike( hero, 25, 35 );
			if (hero.isAlive()) throwBack( hero, stop );
		} else if (!animate) {
			crash();
		}
	}

	private void crash() {
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		PixelScene.shake( 2, 0.4f );
		CellEmitter.get( pos ).burst( Speck.factory( Speck.ROCK ), 6 );
		int[] again = comboGoesOn() ? chargePath( Dungeon.hero.pos ) : null;
		if (again != null) {
			comboLeft--;
			mark( Attack.CHARGE, again );
		} else {
			endCombo( OPEN_AFTER_CHARGE, Stunned.class, "charge_wall" );
		}
	}

	private void throwBack( Char hero, int from ) {
		int away = hero.pos + (hero.pos - from);
		breakSnare( away );
		Ballistica trajectory = new Ballistica( hero.pos, away, Ballistica.MAGIC_BOLT );
		WandOfBlastWave.throwChar( hero, trajectory, 1, false, false, this );
	}

	private Callback idleAfter() {
		return new Callback() {
			@Override
			public void call() {
				sprite.idle();
			}
		};
	}

	private void playTaunt() {
		if (sprite instanceof DemonGladiatorSprite) {
			Extras.crowdCheer( ((DemonGladiatorSprite) sprite).taunt() );
		}
	}

	private int[] sweepCells( int toward ) {
		return sweepCells( pos, toward );
	}

	static int[] sweepCells( int from, int toward ) {
		return arc( from, toward, 1 );
	}

	static int[] wideSweepCells( int from, int toward ) {
		return arc( from, toward, 2 );
	}

	private static int[] arc( int from, int toward, int sides ) {
		int dir = toward - from;
		int i = 0;
		while (PathFinder.CIRCLE8[i] != dir) i++;
		int[] cells = new int[1 + 2 * sides];
		cells[0] = from + dir;
		for (int side = 1; side <= sides; side++) {
			cells[2 * side - 1] = from + PathFinder.CIRCLE8[(i + 8 - side) % 8];
			cells[2 * side] = from + PathFinder.CIRCLE8[(i + side) % 8];
		}
		return cells;
	}

	private int[] ringCells( int inner, int outer ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : reachable( outer )) {
			if (PathFinder.distance[cell] >= inner) cells.add( cell );
		}
		return toArray( cells );
	}

	private void markChecker() {
		int colour = checkerColour( Dungeon.hero.pos, Dungeon.level.width() );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : arenaCells()) {
			if (checkerColour( cell, Dungeon.level.width() ) == colour) cells.add( cell );
		}
		mark( Attack.CHECKER, toArray( cells ) );
	}

	static int checkerColour( int cell, int width ) {
		return (cell % width + cell / width) % 2;
	}

	private int[] snareCells() {
		int room = MOST_SNARES - chains().size();
		ArrayList<Integer> open = new ArrayList<>();
		for (int cell : arenaCells()) {
			if (Dungeon.level.distance( cell, Dungeon.hero.pos ) > 1 && Dungeon.level.traps.get( cell ) == null) {
				open.add( cell );
			}
		}
		ArrayList<Integer> cells = new ArrayList<>();
		while (cells.size() < Math.min( SNARES_THROWN, room ) && !open.isEmpty()) {
			cells.add( open.remove( Random.Int( open.size() ) ) );
		}
		return toArray( cells );
	}

	private void layChain( int cell ) {
		ScatteredTrap.scatter( new ChainTrap(), cell, ChainTrap.TURNS );
		Char ch = Actor.findChar( cell );
		if (ch != null && !ch.flying) Dungeon.level.pressCell( cell );
	}

	private static ArrayList<ChainTrap> chains() {
		ArrayList<ChainTrap> chains = new ArrayList<>();
		for (Trap trap : Dungeon.level.traps.valueList()) {
			if (trap instanceof ChainTrap) chains.add( (ChainTrap) trap );
		}
		return chains;
	}

	private void breakSnare( int cell ) {
		Trap trap = Dungeon.level.traps.get( cell );
		if (trap instanceof ChainTrap) trap.disarm();
	}

	private void breakSnares() {
		for (ChainTrap chain : chains()) {
			if (Dungeon.level.distance( pos, chain.pos ) <= SNARE_BREAK_RADIUS) chain.disarm();
		}
	}

	private int[] chargePath( int target ) {
		Ballistica line = new Ballistica( pos, target, Ballistica.STOP_SOLID );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : line.subPath( 1, line.dist )) {
			if (Dungeon.level.solid[cell]) break;
			cells.add( cell );
		}
		return cells.contains( target ) ? toArray( cells ) : null;
	}

	private int[] crossCells( int half ) {
		return crossCells( pos, half, Dungeon.level.solid );
	}

	static int[] crossCells( int from, int half, boolean[] solid ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = half; i < PathFinder.CIRCLE8.length; i += 2) {
			int cell = from;
			for (int step = 0; step < CROSS_RANGE; step++) {
				cell += PathFinder.CIRCLE8[i];
				if (solid[cell]) break;
				cells.add( cell );
			}
		}
		return toArray( cells );
	}

	private int[] hookPath( int target ) {
		Ballistica chain = new Ballistica( pos, target, Ballistica.PROJECTILE );
		if (chain.collisionPos != target || chain.dist < 2) return null;
		ArrayList<Integer> cells = new ArrayList<>( chain.subPath( 1, chain.dist ) );
		return toArray( cells );
	}

	private void pull( final Char hero, int[] path ) {
		int to = -1;
		for (int cell : path) {
			if (!Dungeon.level.solid[cell] && (Actor.findChar( cell ) == null || cell == hero.pos)) {
				to = cell;
				break;
			}
		}
		if (to == -1) {
			sprite.idle();
			return;
		}
		if (to == hero.pos) {
			sprite.idle();
			followHook( to );
			return;
		}
		yell( Messages.get( this, "hook" ) );
		final int dest = to;
		if (sprite.parent != null) {
			pulling = true;
			sprite.parent.add( new Chains( sprite.center(), hero.sprite.destinationCenter(), Effects.Type.CHAIN,
					new Callback() {
						@Override
						public void call() {
							Actor.add( new Pushing( hero, hero.pos, dest, new Callback() {
								@Override
								public void call() {
									arrive( hero, dest );
								}
							} ) );
							sprite.idle();
							pulling = false;
							next();
						}
					} ) );
		} else {
			arrive( hero, dest );
		}
	}

	private void arrive( Char hero, int cell ) {
		breakSnare( cell );
		hero.pos = cell;
		hero.sprite.place( cell );
		Dungeon.level.occupyCell( hero );
		Dungeon.hero.interrupt();
		Dungeon.observe();
		GameScene.updateFog();
		followHook( cell );
	}

	private void followHook( int cell ) {
		if (Dungeon.hero.isAlive() && !pinned() && Dungeon.level.adjacent( pos, cell )) {
			startCombo( 1 );
			mark( Attack.WIDE_SWEEP, wideSweepCells( pos, cell ) );
		}
	}

	private ArrayList<Integer> reachable( int steps ) {
		PathFinder.buildDistanceMap( pos, Dungeon.level.passable, steps );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < PathFinder.distance.length; cell++) {
			if (PathFinder.distance[cell] <= steps) cells.add( cell );
		}
		return cells;
	}

	private ArrayList<Integer> arenaCells() {
		ArrayList<Integer> cells = reachable( ARENA_RADIUS );
		cells.remove( (Integer) pos );
		return cells;
	}

	private static int[] toArray( ArrayList<Integer> cells ) {
		int[] out = new int[cells.size()];
		for (int i = 0; i < out.length; i++) out[i] = cells.get( i );
		return out;
	}

	public static class CrowdRockfall extends DelayedRockFall {

		@Override
		public void affectChar( Char ch ) {
			if (ch instanceof DemonGladiator) return;
			ch.damage( Random.NormalIntRange( 8, 14 ), this );
			if (ch.isAlive()) {
				Buff.prolong( ch, Paralysis.class, 3 );
			} else if (ch == Dungeon.hero) {
				Dungeon.fail( DemonGladiator.class );
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( DemonGladiator.class, "rockfall_kill" ) );
			}
		}
	}

	@Override
	public void notice() {
		super.notice();
		if (!fightStarted) {
			fightStarted = true;
			BossHealthBar.assignBoss( this );
			Dungeon.level.seal();
			sweepCooldown = 2;
			hookCooldown = 3;
			chargeCooldown = 4;
			yell( Messages.get( this, "notice" ) );
			GLog.w( Messages.get( this, "start" ) );
			Dungeon.hero.interrupt();
		}
	}

	@Override
	public void yell( String str ) {
		super.yell( str );
		Extras.crowdCheer();
	}

	@Override
	public void die( Object cause ) {
		GameScene.bossSlain();
		for (ChainTrap chain : chains()) chain.disarm();
		super.die( cause );
		Dungeon.level.unseal();
		GLog.p( Messages.get( this, "defeated" ) );
		yell( Messages.get( this, "defeated_yell" ) );
	}

	private static final String PHASE = "phase";
	private static final String FIGHT_STARTED = "fight_started";
	private static final String SWEEP_COOLDOWN = "sweep_cooldown";
	private static final String HOOK_COOLDOWN = "hook_cooldown";
	private static final String WHIRL_COOLDOWN = "whirl_cooldown";
	private static final String CHARGE_COOLDOWN = "charge_cooldown";
	private static final String CROSS_COOLDOWN = "cross_cooldown";
	private static final String CHECKER_COOLDOWN = "checker_cooldown";
	private static final String SNARE_COOLDOWN = "snare_cooldown";
	private static final String CROWD_COOLDOWN = "crowd_cooldown";
	private static final String TAUNT_COOLDOWN = "taunt_cooldown";
	private static final String UNCOUNTED = "uncounted";
	private static final String COUNTING = "counting";
	private static final String PENDING = "pending";
	private static final String PENDING_DELAY = "pending_delay";
	private static final String PENDING_CELLS = "pending_cells";
	private static final String COMBO_LEFT = "combo_left";
	private static final String COMBO_LANDED = "combo_landed";
	private static final String RAISING = "raising";
	private static final String EXPOSED = "exposed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( FIGHT_STARTED, fightStarted );
		bundle.put( SWEEP_COOLDOWN, sweepCooldown );
		bundle.put( HOOK_COOLDOWN, hookCooldown );
		bundle.put( WHIRL_COOLDOWN, whirlCooldown );
		bundle.put( CHARGE_COOLDOWN, chargeCooldown );
		bundle.put( CROSS_COOLDOWN, crossCooldown );
		bundle.put( CHECKER_COOLDOWN, checkerCooldown );
		bundle.put( SNARE_COOLDOWN, snareCooldown );
		bundle.put( CROWD_COOLDOWN, crowdCooldown );
		bundle.put( TAUNT_COOLDOWN, tauntCooldown );
		bundle.put( UNCOUNTED, uncounted );
		bundle.put( COUNTING, counting );
		bundle.put( PENDING, pending );
		bundle.put( PENDING_DELAY, pendingDelay );
		bundle.put( PENDING_CELLS, pendingCells );
		bundle.put( COMBO_LEFT, comboLeft );
		bundle.put( COMBO_LANDED, comboLanded );
		bundle.put( RAISING, raisingToCrowd );
		bundle.put( EXPOSED, exposed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		fightStarted = bundle.getBoolean( FIGHT_STARTED );
		sweepCooldown = bundle.getInt( SWEEP_COOLDOWN );
		hookCooldown = bundle.getInt( HOOK_COOLDOWN );
		whirlCooldown = bundle.getInt( WHIRL_COOLDOWN );
		chargeCooldown = bundle.getInt( CHARGE_COOLDOWN );
		crossCooldown = bundle.getInt( CROSS_COOLDOWN );
		checkerCooldown = bundle.getInt( CHECKER_COOLDOWN );
		snareCooldown = bundle.getInt( SNARE_COOLDOWN );
		crowdCooldown = bundle.getInt( CROWD_COOLDOWN );
		tauntCooldown = bundle.getInt( TAUNT_COOLDOWN );
		if (bundle.contains( UNCOUNTED )) {
			uncounted = bundle.getFloat( UNCOUNTED );
			counting = bundle.getBoolean( COUNTING );
		}
		pending = bundle.getEnum( PENDING, Attack.class );
		pendingDelay = bundle.getInt( PENDING_DELAY );
		pendingCells = bundle.getIntArray( PENDING_CELLS );
		comboLeft = bundle.getInt( COMBO_LEFT );
		comboLanded = bundle.getBoolean( COMBO_LANDED );
		raisingToCrowd = bundle.getBoolean( RAISING );
		exposed = bundle.getInt( EXPOSED );
		//표시 버프가 생기기 전의 세이브는 셈만 있다
		if (exposed > 0 && buffs( Opening.class ).isEmpty()) Buff.affect( this, Exhausted.class ).start( exposed );
		if (fightStarted) {
			BossHealthBar.assignBoss( this );
			if (phase == 3) BossHealthBar.bleed( true );
		}
	}

	public abstract static class Opening extends BossOpeningCount {

		@Override
		protected int left() {
			return ((DemonGladiator) target).exposed;
		}
	}

	public static class Stunned extends Opening {

		@Override
		public int icon() {
			return BuffIndicator.STUNNED;
		}
	}

	public static class Staggered extends Opening {

		@Override
		public int icon() {
			return BuffIndicator.STAGGERED;
		}
	}

	public static class Exhausted extends Opening {

		@Override
		public int icon() {
			return BuffIndicator.EXHAUSTED;
		}
	}
}

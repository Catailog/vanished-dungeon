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
import dev.catailog.vanisheddungeon.actors.buffs.BossOpeningCount;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.IasonBarrier;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.IasonSeal;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.IasonLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.IasonSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Iason extends Mob {

	public static final int KILL_FLOORS = 4;
	public static final int KILLS_PER_FLOOR = 10;

	private static final int[] PHASE_FLOORS = { 66, 33 };

	private static final int LEAP_RANGE = 10;
	private static final int LEAP_WARNING_TURNS = 2;
	private final int[] LEAP_COOLDOWN = Dungeon.isChallenged( Challenges.STRONGER_BOSSES )
			? new int[]{ 2, 4 } : new int[]{ 3, 5 };
	private static final int[] LEAP_COOLDOWN_RAGED = { 6, 8 };

	private static final int BARRIER_SHARE = 5;
	private static final int BARRIER_RECOVER_TURNS = 12;
	private final int SHOCK_LENGTH = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 7 : 5;
	private static final int SHOCK_PUSH = 2;
	private static final int SHOCK_PARALYSIS_TURNS = 3;
	private static final int[] SHOCK_COOLDOWN_RAGED = { 8, 10 };

	private static final int RAGE_STEP_PERCENT = 5;
	private static final int RAGE_DAMAGE_PERCENT = 6;
	private static final int RAGE_DAMAGE_CAP = 40;
	private static final int[] COMBO_COOLDOWN = { 6, 8 };
	private static final int COMBO_PLAIN_HITS = 2;
	private static final int COMBO_GIVE_UP_TURNS = 2;
	private static final int COMBO_FINISH_PERCENT = 150;

	private static final int ARMOUR = 8;

	private int phase = 1;
	private boolean announced = false;
	private boolean met = false;
	private int barrierRecover = 0;

	//전부 저장 안 함. 불러온 세이브엔 진행 중인 패턴이 없음
	private boolean shockPending = false;
	private int leapCooldown = Random.IntRange( LEAP_COOLDOWN[0], LEAP_COOLDOWN[1] );
	private int leapCenter = -1;
	private int leapWait = 0;
	private final ArrayList<Integer> leapCells = new ArrayList<>();
	private int shockCooldown = Random.IntRange( SHOCK_COOLDOWN_RAGED[0], SHOCK_COOLDOWN_RAGED[1] );
	private final ArrayList<Integer> shockCells = new ArrayList<>();
	private int comboCooldown = Random.IntRange( COMBO_COOLDOWN[0], COMBO_COOLDOWN[1] );
	private boolean comboActive = false;
	private int comboHits = 0;
	private int comboIdle = 0;
	private int comboTarget = -1;

	{
		spriteClass = IasonSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 750 : 500;
		EXP = 60;
		defenseSkill = 22;

		properties.add( Property.BOSS );
		properties.add( Property.DEMONIC );

		viewDistance = IasonLevel.VIEW_DISTANCE;
	}

	static boolean countsKills() {
		return Statistics.amuletObtained
				&& Dungeon.branch == 0
				&& Dungeon.depth >= 1 && Dungeon.depth <= KILL_FLOORS;
	}

	static boolean creditedToHero( Object cause ) {
		if (cause == null || cause instanceof Bomb.TrapBlast) return false;
		//아이템이라도 다른 누가 쓴 것이면 세지 않는다
		Object attacker = Char.attackerOf( cause );
		return attacker == Dungeon.hero || attacker == cause && cause instanceof Item;
	}

	public static void onEnemySlain( Object cause ) {
		if (!countsKills() || !creditedToHero( cause )) return;

		int floor = Dungeon.depth - 1;
		int count = ++Statistics.iasonKills[floor];
		if (count == killsNeeded()) {
			GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Iason.class, "kills_floor", Dungeon.depth ) );
			if (killsEnough( Statistics.iasonKills )) GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Iason.class, "kills_all" ) );
		}
	}

	public static int killsNeeded() {
		return KILLS_PER_FLOOR - Legacy.Upgrade.IASON_KILLS.value( Legacy.active( Legacy.Upgrade.IASON_KILLS ) );
	}

	public static boolean killsEnough( int[] kills ) {
		for (int i = 0; i < KILL_FLOORS; i++) {
			if (kills[i] < killsNeeded()) return false;
		}
		return true;
	}

	public static boolean conditionMet() {
		return !Statistics.iasonDone && killsEnough( Statistics.iasonKills );
	}

	public static void satisfyCondition() {
		for (int i = 0; i < KILL_FLOORS; i++) {
			Statistics.iasonKills[i] = Math.max( Statistics.iasonKills[i], KILLS_PER_FLOOR );
		}
	}

	@Override
	public int damageRoll() {
		int base = Random.NormalIntRange( 25, 35 );
		return base * (100 + rageDamagePercent( HP, HT )) / 100;
	}

	@Override
	public int attackSkill( Char target ) {
		return 38;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, Math.max( 0, ARMOUR - rageSteps( HP, HT ) ) );
	}

	int phase() {
		return phase;
	}

	static int rageSteps( int hp, int ht ) {
		int begin = PHASE_FLOORS[1] * ht / 100;
		if (hp >= begin) return 0;
		return (begin - hp) * 100 / (ht * RAGE_STEP_PERCENT);
	}

	static int rageDamagePercent( int hp, int ht ) {
		return Math.min( RAGE_DAMAGE_CAP, rageSteps( hp, ht ) * RAGE_DAMAGE_PERCENT );
	}

	//주어진 체력보다 낮은 페이즈 경계 중 가장 높은 것(체력 수치). 둘 다 아래면 -1.
	//타격이 경계를 넘어 체력을 깎지 못하므로 한 방에 페이즈를 건너뛰지 않음
	static int nextBoundaryHp( int hp, int ht ) {
		int best = -1;
		for (int percent : PHASE_FLOORS) {
			int at = percent * ht / 100;
			if (at < hp && at > best) best = at;
		}
		return best;
	}

	static int cappedDamage( int hp, int ht, int shield, int dmg ) {
		int floor = nextBoundaryHp( hp, ht );
		return floor < 0 ? dmg : Math.min( dmg, hp - floor + shield );
	}

	@Override
	protected int hpFloor( int dmg, Object src ) {
		int floor = nextBoundaryHp( HP, HT );
		return floor >= 0 ? floor : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/3f : 1/2f;
	}

	@Override
	public void damage( int dmg, Object src ) {
		int rage = rageSteps( HP, HT );
		super.damage( cappedDamage( HP, HT, shielding(), dmg ), src );
		if (!isAlive()) return;

		onHealthChanged();
		if (rageSteps( HP, HT ) > rage && sprite != null) {
			sprite.showStatus( CharSprite.WARNING, Messages.get( this, "enraged" ) );
		}
	}

	private void onHealthChanged() {
		int reached = HP * 100 <= PHASE_FLOORS[1] * HT ? 3 : HP * 100 <= PHASE_FLOORS[0] * HT ? 2 : 1;
		if (reached <= phase) return;
		phase = reached;
		cancelPatterns();

		if (phase == 2) {
			raiseBarrier();
		} else {
			Buff.detach( this, IasonBarrier.class );
			Buff.detach( this, BarrierBroken.class );
			barrierRecover = 0;
			leapCooldown = Random.IntRange( LEAP_COOLDOWN_RAGED[0], LEAP_COOLDOWN_RAGED[1] );
			GLog.w( Messages.get( this, "rage" ) );
			PixelScene.shake( 1, 0.4f );
		}
	}

	private void raiseBarrier() {
		Buff.affect( this, IasonBarrier.class ).setShield( HT / BARRIER_SHARE );
		GLog.w( Messages.get( this, "barrier_on" ) );
	}

	public void onBarrierBroken() {
		if (phase != 2) return;
		cancelPatterns();
		shockPending = true;
		barrierRecover = BARRIER_RECOVER_TURNS;
		Buff.affect( this, BarrierBroken.class ).start( BARRIER_RECOVER_TURNS );
		GLog.p( Messages.get( this, "barrier_broken" ) );
	}

	private void cancelPatterns() {
		leapCenter = -1;
		leapWait = 0;
		leapCells.clear();
		shockCells.clear();
		comboActive = false;
		comboHits = 0;
		comboIdle = 0;
		comboTarget = -1;
		shockPending = false;
	}

	@Override
	public boolean comesBackFromChasms() {
		return true;
	}

	@Override
	public void backFromChasm( float rest ) {
		cancelPatterns();
		super.backFromChasm( rest );
	}

	@Override
	protected Char chooseEnemy() {
		Char hero = Dungeon.hero;
		return hero != null && hero.isAlive() ? hero : null;
	}

	private boolean clearLineTo( Char target ) {
		return new Ballistica( pos, target.pos, Ballistica.PROJECTILE ).collisionPos == target.pos;
	}

	@Override
	protected boolean act() {
		state = HUNTING;
		if (Dungeon.hero != null) target = Dungeon.hero.pos;
		if (!announced) arrive();
		if (!met && Dungeon.level.heroFOV[pos]) meet();

		if (barrierRecover > 0 && --barrierRecover == 0) {
			Buff.detach( this, BarrierBroken.class );
			if (phase == 2) raiseBarrier();
		}
		if (paralysed > 0) {
			cancelPatterns();
			return super.act();
		}
		if (leapCooldown > 0) leapCooldown--;
		if (shockCooldown > 0) shockCooldown--;
		if (comboCooldown > 0) comboCooldown--;

		if (shockPending) {
			shockPending = false;
			markShockwave();
			return true;
		}
		if (!shockCells.isEmpty()) return releaseShockwave();
		if (leapCenter != -1) {
			if (leapWait > 0) {
				if (--leapWait == 0) warnLeap();
				spend( TICK );
				return true;
			}
			return land();
		}
		if (comboTarget != -1) return finishCombo();

		Char hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return super.act();
		int distance = Dungeon.level.distance( pos, hero.pos );

		if (comboActive && comboIdle >= COMBO_GIVE_UP_TURNS) endCombo();
		if (comboActive) {
			if (comboHits >= COMBO_PLAIN_HITS) return markCombo( hero );
			comboIdle++;
			return super.act();
		}
		if (phase == 3 && comboCooldown <= 0 && canAttack( hero )) {
			comboActive = true;
			comboHits = 0;
			comboIdle = 0;
			return super.act();
		}
		if (leapCooldown <= 0 && distance >= 2 && distance <= LEAP_RANGE && !rooted && clearLineTo( hero )) {
			return markLeap( hero );
		}
		if (phase == 3 && shockCooldown <= 0 && distance <= SHOCK_LENGTH && clearLineTo( hero )) {
			markShockwave();
			return true;
		}
		return super.act();
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		if (comboActive && enemy == Dungeon.hero) {
			comboHits++;
			comboIdle = 0;
		}
		return super.attack( enemy, dmgMulti, dmgBonus, accMulti );
	}

	private boolean markLeap( Char hero ) {
		leapCenter = hero.pos;
		leapWait = LEAP_WARNING_TURNS - 1;
		leapCells.clear();
		for (int offset : PathFinder.NEIGHBOURS9) {
			int cell = leapCenter + offset;
			if (cell < 0 || cell >= Dungeon.level.length() || Dungeon.level.solid[cell]) continue;
			leapCells.add( cell );
		}
		if (sprite != null) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "leap_ready" ) );
		Dungeon.hero.interrupt();
		spend( TICK );
		return true;
	}

	private void warnLeap() {
		if (sprite == null || sprite.parent == null) return;
		for (int cell : leapCells) GameScene.castTargetedCell( cell, 1f );
		Dungeon.hero.interrupt();
	}

	private int landingCell() {
		if (Dungeon.level.passable[leapCenter] && Actor.findChar( leapCenter ) == null) return leapCenter;
		int best = -1;
		for (int offset : PathFinder.NEIGHBOURS9) {
			int cell = leapCenter + offset;
			if (cell < 0 || cell >= Dungeon.level.length()) continue;
			if (!Dungeon.level.passable[cell] || Actor.findChar( cell ) != null) continue;
			if (best == -1 || Dungeon.level.trueDistance( pos, cell ) < Dungeon.level.trueDistance( pos, best )) {
				best = cell;
			}
		}
		return best;
	}

	private boolean land() {
		final int dest = landingCell();
		final ArrayList<Integer> cells = new ArrayList<>( leapCells );
		leapCenter = -1;
		leapCells.clear();
		leapCooldown = phase == 3
				? Random.IntRange( LEAP_COOLDOWN_RAGED[0], LEAP_COOLDOWN_RAGED[1] )
				: Random.IntRange( LEAP_COOLDOWN[0], LEAP_COOLDOWN[1] );

		if (dest == -1) {
			spend( TICK );
			return true;
		}

		sprite.visible = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[dest];
		sprite.jump( pos, dest, new Callback() {
			@Override
			public void call() {
				pos = dest;
				sprite.idle();
				Dungeon.level.occupyCell( Iason.this );
				smash( cells );
				next();
			}
		} );
		return false;
	}

	private void smash( ArrayList<Integer> cells ) {
		PixelScene.shake( 1.5f, 0.4f );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		for (int cell : cells) {
			CellEmitter.get( cell ).burst( ShadowParticle.CURSE, 4 );
			Char victim = Actor.findChar( cell );
			if (victim != null && victim != this && victim.alignment != alignment) {
				strike( victim, damageRoll(), "leap_kill" );
			}
		}
	}

	private void strike( Char victim, int damage, String killKey ) {
		int dealt = Math.max( 0, damage - victim.drRoll() );
		victim.sprite.flash();
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
		victim.damage( dealt, this );
		if (!victim.isAlive() && victim == Dungeon.hero) {
			Dungeon.fail( Iason.class );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Iason.class, killKey ) );
		}
	}

	private void markShockwave() {
		Char hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return;

		shockCells.clear();
		Ballistica line = new Ballistica( pos, hero.pos, Ballistica.WONT_STOP );
		for (int i = 1; i < line.path.size() && shockCells.size() < SHOCK_LENGTH; i++) {
			int cell = line.path.get( i );
			if (Dungeon.level.solid[cell]) break;
			shockCells.add( cell );
			if (sprite != null && sprite.parent != null) {
				GameScene.castTargetedCell( cell, 1f );
			}
		}
		Dungeon.hero.interrupt();
		spend( TICK );
		shockCooldown = Random.IntRange( SHOCK_COOLDOWN_RAGED[0], SHOCK_COOLDOWN_RAGED[1] );
	}

	private boolean releaseShockwave() {
		ArrayList<Integer> cells = new ArrayList<>( shockCells );
		shockCells.clear();
		spend( TICK );

		PixelScene.shake( 1, 0.3f );
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		for (int cell : cells) {
			CellEmitter.get( cell ).burst( ShadowParticle.CURSE, 4 );
			Char victim = Actor.findChar( cell );
			if (victim == null || victim == this || victim.alignment == alignment) continue;

			int damage = Random.NormalIntRange( 15, 25 );
			strike( victim, damage, "shockwave_kill" );
			if (victim.tookLastHit()) push( victim );
		}
		return true;
	}

	private void push( Char victim ) {
		WandOfBlastWave.throwAway( this, victim, SHOCK_PUSH, ( ch, moved ) -> {
			Buff.prolong( ch, Paralysis.class, SHOCK_PARALYSIS_TURNS );
			if (ch == Dungeon.hero && ch.buff( Paralysis.class ) != null) GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Iason.class, "collide" ) );
		} );
	}

	private void endCombo() {
		comboActive = false;
		comboHits = 0;
		comboIdle = 0;
		comboCooldown = Random.IntRange( COMBO_COOLDOWN[0], COMBO_COOLDOWN[1] );
	}

	private boolean markCombo( Char hero ) {
		comboTarget = hero.pos;
		endCombo();
		if (sprite != null && sprite.parent != null) {
			GameScene.castTargetedCell( comboTarget, 1f );
		}
		Dungeon.hero.interrupt();
		spend( TICK );
		return true;
	}

	private boolean finishCombo() {
		final int cell = comboTarget;
		comboTarget = -1;
		spend( TICK );

		if (!Dungeon.level.adjacent( pos, cell )) return true;
		sprite.attack( cell, new Callback() {
			@Override
			public void call() {
				PixelScene.shake( 1, 0.3f );
				Char victim = Actor.findChar( cell );
				if (victim != null && victim != Iason.this && victim.alignment != alignment) {
					strike( victim, damageRoll() * COMBO_FINISH_PERCENT / 100, "combo_kill" );
				}
				next();
			}
		} );
		return false;
	}

	private static Iason live() {
		if (Dungeon.level == null || !(Dungeon.level instanceof IasonLevel)) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Iason && m.isAlive()) return (Iason) m;
		}
		return null;
	}

	public static boolean fightActive() {
		return live() != null;
	}

	//전투 중이면 항상 성립해야 하는 것 전부. 저장되지 않으니
	//전투 중에 만든 세이브를 불러온 뒤에도 다시 실행
	public static void onFightEntered() {
		Iason boss = live();
		if (boss == null) return;

		Dungeon.level.seal();
		BossHealthBar.assignBoss( boss );
	}

	public static void playMusic() {
		Music.INSTANCE.play( Assets.Music.HALLS_BOSS, true );
	}

	private void arrive() {
		announced = true;
		Document.unlock( Document.IASON_HINTS );
		Legacy.onHiddenBossMet( Iason.class );

		Dungeon.hero.interrupt();
		GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Iason.class, "arrive" ) );
	}

	private void meet() {
		met = true;

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();
		PixelScene.shake( 1.5f, 0.5f );
		GLog.w( Messages.get( Iason.class, "begin" ) );
		yell( Messages.get( this, "intro" ) );
	}

	public static void endFightForGood() {
		Iason boss = live();
		if (boss == null) return;

		Statistics.iasonDone = true;
		Dungeon.level.mobs.remove( boss );
		Actor.remove( boss );
		Dungeon.level.unseal();
	}

	@Override
	public void die( Object cause ) {
		Statistics.iasonDone = true;

		GameScene.bossSlain();
		super.die( cause );

		Dungeon.level.unseal();
		Legacy.onHiddenBossSlain( Iason.class );
		dropLoot( new IasonSeal(), pos ).sprite.drop();
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.end();
			}
		} );

		GLog.p( Messages.get( this, "victory" ) );
		yell( Messages.get( this, "defeated" ) );
	}

	private static final String PHASE = "phase";
	private static final String ANNOUNCED = "announced";
	private static final String MET = "met";
	private static final String BARRIER_RECOVER = "barrier_recover";
	private static final String COOLDOWNS = "cooldowns";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( ANNOUNCED, announced );
		bundle.put( MET, met );
		bundle.put( BARRIER_RECOVER, barrierRecover );
		bundle.put( COOLDOWNS, new int[]{ leapCooldown, shockCooldown, comboCooldown } );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = Math.max( 1, bundle.getInt( PHASE ) );
		announced = bundle.getBoolean( ANNOUNCED );
		//둘을 구분하기 전의 세이브. 이미 모습을 드러냈다면 만난 것으로 침
		met = bundle.contains( MET ) ? bundle.getBoolean( MET ) : announced;
		barrierRecover = bundle.getInt( BARRIER_RECOVER );
		if (bundle.contains( COOLDOWNS )) {
			int[] left = bundle.getIntArray( COOLDOWNS );
			leapCooldown = left[0];
			shockCooldown = left[1];
			comboCooldown = left[2];
		}
		//표시 버프가 생기기 전의 세이브는 셈만 있다
		if (barrierRecover > 0) Buff.affect( this, BarrierBroken.class ).start( BARRIER_RECOVER_TURNS );
		BossHealthBar.assignBoss( this );
	}

	public static class BarrierBroken extends BossOpeningCount {

		@Override
		protected int left() {
			return ((Iason) target).barrierRecover;
		}

		@Override
		public int icon() {
			return BuffIndicator.BARRIER_BROKEN;
		}
	}
}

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
import dev.catailog.vanisheddungeon.actors.buffs.Adrenaline;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Charm;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.RatKing;
import dev.catailog.vanisheddungeon.effects.Beam;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.items.FakeKingsCrown;
import dev.catailog.vanisheddungeon.items.SmintheusCrown;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.SewerBossLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.RatSprite;
import dev.catailog.vanisheddungeon.sprites.SmintheusSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Smintheus extends Mob {

	private final int[] RAT_TURNS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES )
			? new int[]{ 6, 7, 8 } : new int[]{ 4, 5, 6 };
	private static final float[] RATSISTANCE = { 0.10f, 0.20f, 0.30f };
	private static final int BEAM_WARNING_TURNS = 1;

	private final int PHASE_TWO_BEAMS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 3 : 2;
	private static final int OATH_TURNS = 4;
	private static final int[] ADRENALINE_TURNS = { 2, 4, 6 };

	private final int[] SUBJECTS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES )
			? new int[]{ 3, 4, 5 } : new int[]{ 2, 3, 4 };
	private static final int[] BEAM_EVERY = { 8, 6, 4 };

	private final HiddenBossThresholds thresholds = new HiddenBossThresholds();

	//붉은 선이 가리키는 광선, 없으면 null. 저장 안 함. 불러온 저장에는 진행 중인 시전이 없음
	private ArrayList<Integer> beamPath = null;
	private int beamsLeft = 0;
	private int beamSlot = 0;
	private boolean beamSwears = false;
	//마비로 끊겨 풀린 뒤 예고부터 다시 쏠 광선의 수. 시전 중인 것과 달리 저장함
	private int beamsHeld = 0;
	//끊긴 시전이 예약해 둔 단계를 무효로 만듦
	private int generation = 0;

	//다음 광선까지 남은 게임 턴. 0이면 세지 않음
	private float beamCooldown = 0;
	private boolean beamDue = false;
	private int cooldownSlot = 0;

	{
		spriteClass = SmintheusSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 600 : 400;
		EXP = 60;
		defenseSkill = 25;

		properties.add( Property.BOSS );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 32;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 12 );
	}

	@Override
	public float speed() {
		return super.speed() * 2f;
	}

	int phase() {
		return thresholds.phase();
	}

	boolean thresholdSpent( int slot ) {
		return thresholds.spent( slot );
	}

	private boolean busy() {
		return beamPath != null || beamsLeft > 0 || beamsHeld > 0;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return busy() || super.isInvulnerable( effect );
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
		super.damage( HiddenBossThresholds.cappedDamage( HP, HT, dmg ), src );
		if (isAlive()) onHealthChanged( true );
	}

	void onHealthChanged( boolean mayCast ) {
		final int slot = thresholds.update( HP, HT, mayCast && !busy() );
		if (slot < 0) return;

		//기준선을 넘긴 타격의 처리가 끝난 뒤 시전 시작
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
		if (!isAlive() || busy()) return;
		switch (thresholds.phase()) {
			case 1:
				startBeams( 1, slot, false );
				break;
			case 2:
				startBeams( PHASE_TWO_BEAMS, slot, true );
				break;
			case 3:
				yell( Messages.get( this, "ratforcements" ) );
				summonSubjects( SUBJECTS[slot] );
				cooldownSlot = slot;
				beamCooldown = BEAM_EVERY[slot];
				beamDue = false;
				break;
			default:
				break;
		}
	}

	@Override
	protected boolean act() {
		Hero hero = Dungeon.hero;
		state = HUNTING;
		if (hero != null && hero.isAlive()) {
			aggro( hero );
			target = hero.pos;
		}

		if (paralysed > 0) {
			holdBeams();
		} else if (beamsHeld > 0) {
			startBeams( beamsHeld, beamSlot, beamSwears );
		}

		if (busy()) {
			spend( TICK );
			return true;
		}

		if (beamDue && paralysed <= 0) {
			beamDue = false;
			startBeams( 1, cooldownSlot, false );
			beamCooldown = BEAM_EVERY[cooldownSlot];
			spend( TICK );
			return true;
		}

		return super.act();
	}

	//한 턴에 두 번 움직이므로 행동 수가 아니라 실제로 흐른 시간으로 셈
	@Override
	protected void spend( float time ) {
		float before = cooldown();
		super.spend( time );
		if (beamCooldown <= 0) return;
		beamCooldown -= cooldown() - before;
		if (beamCooldown < 0.001f) {
			beamCooldown = 0;
			beamDue = true;
		}
	}

	private void startBeams( int beams, int slot, boolean swears ) {
		beamSlot = slot;
		beamSwears = swears;
		//마비된 채 기준선에 닿았으면 풀릴 때까지 미룸
		if (paralysed > 0) {
			beamsHeld = beams;
			return;
		}
		beamsHeld = 0;
		beamsLeft = beams - 1;
		if (phase() == 1) yell( Messages.get( this, "ratmogrify" ) );
		else if (phase() == 2) yell( Messages.get( this, "ratlomacy" ) );
		aimBeam();
	}

	private int beamsToCome() {
		return beamPath == null ? beamsHeld : beamsLeft + 1;
	}

	private void holdBeams() {
		if (beamPath == null) return;
		beamsHeld = beamsToCome();
		generation++;
		beamPath = null;
		beamsLeft = 0;
		TargetedCell.dismissAll();
	}

	//시전의 한 단계를 지금부터 정해진 게임 시간 뒤에 실행함. 단계는 그의 턴이 아니라 게임 시계로 맞추고
	//같은 시각에는 영웅의 행동 뒤에 옴. 그래서 시전이 어떻게 시작됐든
	//붉은 선이 뜬 뒤 광선이 내려가기 전에 영웅에게 반드시 한 턴이 돌아감
	private void later( float delay, Runnable step ) {
		final int gen = generation;
		Actor.addDelayed( new Actor() {
			{
				actPriority = MOB_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				if (!isAlive() || gen != generation) return true;
				if (paralysed > 0) holdBeams();
				else step.run();
				return true;
			}
		}, delay );
	}

	private void aimBeam() {
		Hero hero = Dungeon.hero;
		Ballistica line = new Ballistica( pos, hero.pos, Ballistica.STOP_SOLID );
		beamPath = new ArrayList<>( line.subPath( 1, line.dist ) );
		later( BEAM_WARNING_TURNS, this::fireBeam );

		if (sprite != null) {
			sprite.turnTo( pos, hero.pos );
			if (sprite.parent != null) {
				for (int cell : beamPath) {
					GameScene.castTargetedCell( cell, BEAM_WARNING_TURNS );
				}
			}
		}
		hero.interrupt();
	}

	private void fireBeam() {
		ArrayList<Integer> path = beamPath;
		beamPath = null;

		if (path != null && !path.isEmpty()) {
			if (sprite != null && sprite.parent != null) {
				sprite.parent.add( new Beam.HealthRay( sprite.center(),
						DungeonTilemap.raisedTileCenterToWorld( path.get( path.size() - 1 ) ) ) );
			}
			Sample.INSTANCE.play( Assets.Sounds.RAY );

			Hero hero = Dungeon.hero;
			if (hero.isAlive() && path.contains( hero.pos )) strike( hero );
		}

		if (beamsLeft > 0) {
			beamsLeft--;
			aimBeam();
		}
	}

	private void strike( Hero hero ) {
		CellEmitter.get( hero.pos ).burst( Speck.factory( Speck.WOOL ), 6 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );

		if (beamSwears && RatForm.isRat( hero )) {
			Charm oath = Buff.affect( hero, Charm.class, OATH_TURNS );
			oath.object = id();
			Buff.affect( this, Adrenaline.class, ADRENALINE_TURNS[beamSlot] );
			if (oath.attached()) GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, "oath" ) );
		} else {
			RatForm.affect( hero, RAT_TURNS[beamSlot], RATSISTANCE[beamSlot] );
			if (RatForm.isRat( hero )) GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, "turned" ) );
		}
	}

	private void summonSubjects( int count ) {
		if (sprite != null) CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 8 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );

		PathFinder.buildDistanceMap( pos, Dungeon.level.passable );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (PathFinder.distance[cell] > 0 && PathFinder.distance[cell] < Integer.MAX_VALUE
					&& Actor.findChar( cell ) == null && !Dungeon.level.solid[cell]) {
				cells.add( cell );
			}
		}
		cells.sort( ( a, b ) -> PathFinder.distance[a] - PathFinder.distance[b] );

		for (int i = 0; i < count && i < cells.size(); i++) {
			Subject subject = new Subject();
			subject.pos = cells.get( i );
			subject.state = subject.HUNTING;
			GameScene.add( subject );
			CellEmitter.get( subject.pos ).burst( Speck.factory( Speck.WOOL ), 4 );
		}
		Dungeon.hero.checkVisibleMobs();
	}

	private static Smintheus live() {
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Smintheus && m.isAlive()) return (Smintheus) m;
		}
		return null;
	}

	public static boolean fightActive() {
		return live() != null;
	}

	public static boolean satisfyCondition() {
		Hero hero = Dungeon.hero;
		if (hero == null || Statistics.smintheusDone || hero.belongings.getItem( FakeKingsCrown.class ) != null) {
			return false;
		}
		Statistics.fakeCrownStocked = true;
		FakeKingsCrown crown = new FakeKingsCrown();
		if (!crown.collect()) Dungeon.level.drop( crown, hero.pos ).sprite.drop();
		return true;
	}

	public static void begin( RatKing king ) {
		if (!(Dungeon.level instanceof SewerBossLevel) || fightActive()) return;

		Document.unlock( Document.SMINTHEUS_HINTS );
		Legacy.onHiddenBossMet( Smintheus.class );

		king.yell( Messages.get( Smintheus.class, "fake" ) );
		CellEmitter.get( king.pos ).burst( Speck.factory( Speck.WOOL ), 8 );
		king.destroy();
		Notes.remove( king.landmark() );
		if (king.sprite != null) king.sprite.killAndErase();

		Smintheus boss = new Smintheus();
		boss.pos = ((SewerBossLevel) Dungeon.level).arenaCenter( boss );
		boss.state = boss.HUNTING;
		GameScene.add( boss );
		CellEmitter.get( boss.pos ).burst( Speck.factory( Speck.WOOL ), 8 );

		((SewerBossLevel) Dungeon.level).seal();
		BossHealthBar.assignBoss( boss );

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();

		PixelScene.shake( 1.5f, 0.5f );
		GLog.w( Messages.get( Smintheus.class, "begin" ) );
	}

	public static void endFightForGood() {
		Smintheus boss = live();
		if (boss == null) return;

		Statistics.smintheusDone = true;
		clearSubjects();
		Dungeon.level.mobs.remove( boss );
		Actor.remove( boss );
		Dungeon.level.unseal();
		Buff.detach( Dungeon.hero, RatForm.class );
	}

	private static void clearSubjects() {
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m.trueForm() instanceof Subject) {
				if (m.sprite != null) CellEmitter.get( m.pos ).burst( Speck.factory( Speck.WOOL ), 4 );
				m.clearAway();
			}
		}
	}

	@Override
	public void die( Object cause ) {
		Statistics.smintheusDone = true;

		GameScene.bossSlain();
		clearSubjects();
		super.die( cause );

		Dungeon.level.unseal();
		Buff.detach( Dungeon.hero, RatForm.class );
		Legacy.onHiddenBossSlain( Smintheus.class );
		dropLoot( new SmintheusCrown(), pos ).sprite.drop();

		yell( Messages.get( this, "defeated" ) );
	}

	private static final String BEAM_COOLDOWN = "beam_cooldown";
	private static final String BEAM_DUE = "beam_due";
	private static final String COOLDOWN_SLOT = "cooldown_slot";
	private static final String BEAMS_HELD = "beams_held";
	private static final String BEAM_SLOT = "beam_slot";
	private static final String BEAM_SWEARS = "beam_swears";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		thresholds.storeInBundle( bundle );
		bundle.put( BEAM_COOLDOWN, beamCooldown );
		bundle.put( BEAM_DUE, beamDue );
		bundle.put( COOLDOWN_SLOT, cooldownSlot );
		//마비된 뒤 그의 차례가 오기 전이면 시전이 아직 끊기지 않았지만 곧 끊길 것
		bundle.put( BEAMS_HELD, paralysed > 0 ? beamsToCome() : beamsHeld );
		bundle.put( BEAM_SLOT, beamSlot );
		bundle.put( BEAM_SWEARS, beamSwears );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		thresholds.restoreFromBundle( bundle );
		beamCooldown = bundle.getFloat( BEAM_COOLDOWN );
		beamDue = bundle.getBoolean( BEAM_DUE );
		cooldownSlot = bundle.getInt( COOLDOWN_SLOT );
		beamsHeld = bundle.getInt( BEAMS_HELD );
		beamSlot = bundle.getInt( BEAM_SLOT );
		beamSwears = bundle.getBoolean( BEAM_SWEARS );
		BossHealthBar.assignBoss( this );
	}

	public static class Subject extends Mob {

		{
			spriteClass = RatSprite.class;

			HP = HT = 30;
			defenseSkill = 10;
			EXP = 0;
			properties.add( Property.SUMMON );
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange( 8, 14 );
		}

		@Override
		public int attackSkill( Char target ) {
			return 25;
		}
	}
}

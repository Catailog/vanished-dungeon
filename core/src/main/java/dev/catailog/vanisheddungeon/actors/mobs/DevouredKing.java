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
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.BossOpeningCount;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.levels.DevouredKingLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.DevouredKingSoldierSprite;
import dev.catailog.vanisheddungeon.sprites.DevouredKingSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class DevouredKing extends Mob {

	protected static final boolean hard() {
		return Dungeon.isChallenged( Challenges.STRONGER_BOSSES );
	}

	{
		spriteClass = DevouredKingSprite.class;

		HP = HT = DevouredKingRules.maxHp( hard() );
		defenseSkill = 22;
		EXP = 0;
		viewDistance = 30;
		state = HUNTING;

		properties.add( Property.BOSS );
		properties.add( Property.DEMONIC );
	}

	protected int phase = 1;
	private boolean soldiersOut = false;
	private boolean soldiersPending = false;
	private int openTurns = 0;

	protected abstract void onStage();

	protected abstract boolean fight();

	protected void onOpened() {
	}

	protected boolean withSoldiers() {
		return soldiersOut;
	}

	public boolean commands( boolean yog ) {
		return false;
	}

	protected boolean inLastPhase() {
		return phase == DevouredKingRules.PHASES;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return !inLastPhase() && super.canAttack( enemy );
	}

	protected DevouredKingLevel hall() {
		return (DevouredKingLevel) Dungeon.level;
	}

	protected static ArrayList<DevouredKingSoldier> soldiers() {
		ArrayList<DevouredKingSoldier> soldiers = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof DevouredKingSoldier && mob.isAlive() && mob.alignment == Alignment.ENEMY) {
				soldiers.add( (DevouredKingSoldier) mob );
			}
		}
		return soldiers;
	}

	//명령을 듣지 못하는 병사까지 남은 병사 모두
	protected static ArrayList<Mob> standing() {
		ArrayList<Mob> standing = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.trueForm() instanceof DevouredKingSoldier && mob.isAlive() && mob.alignment == Alignment.ENEMY) standing.add( mob );
		}
		return standing;
	}

	public void startAt( int startPhase, boolean startWithSoldiers ) {
		phase = startPhase;
		HP = startWithSoldiers ? DevouredKingRules.threshold( HT, phase ) : DevouredKingRules.threshold( HT, phase - 1 );
		if (startWithSoldiers) startSoldiers();
		else                   onStage();
	}

	private static final float EMERGE_TIME = 0.6f;

	public void emerge() {
		DevouredKingSurge.Eruption.spurt( pos );
		sprite.alpha( 0 );
		sprite.parent.add( new AlphaTweener( sprite, 1, EMERGE_TIME ) );
		PixelScene.shake( 2, EMERGE_TIME );
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 22, 34 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 36;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 12 );
	}

	@Override
	protected boolean act() {
		if (soldiersPending) callSoldiers();
		if (soldiersOut && standing().isEmpty()) endSoldiers();

		if (paralysed > 0 || !Dungeon.hero.isAlive()) return super.act();

		watch( Dungeon.hero );

		if (openTurns > 0) {
			if (--openTurns > 0) {
				spend( TICK );
				return true;
			}
			closeOpening();
		}
		return fight();
	}

	//명령을 내리면 몇 턴을 쉬므로, 마지막 차례에 본 것만 믿으면 그사이 모습을 드러낸 영웅도 못 본 것이 된다
	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		if (enemy == Dungeon.hero) watch( enemy );
		return super.surprisedBy( enemy, attacking );
	}

	protected boolean seesHero() {
		return Dungeon.hero.invisible <= 0;
	}

	protected boolean chase() {
		state = HUNTING;
		if (seesHero()) target = Dungeon.hero.pos;
		return super.act();
	}

	private int strollTo = -1;
	private boolean strolled = false;

	//끌려온 칸이 예고와 달라지지 않게, 예고하고 솟구칠 때까지는 서 있음
	protected boolean stroll( boolean still ) {
		state = HUNTING;
		watch( Dungeon.hero );
		strolled = !strolled && !still;
		if (strolled) {
			int from = pos;
			if (strollTo == pos || strollTo == -1) strollTo = strollCell();
			if (strollTo != -1 && getCloser( strollTo )) {
				spend( 1 / speed() );
				return moveSprite( from, pos );
			}
			strollTo = -1;
		}
		spend( TICK );
		return true;
	}

	private int strollCell() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (c != pos && Dungeon.level.passable[c] && Actor.findChar( c ) == null
					&& Dungeon.level.distance( c, hall().centre() ) <= DevouredKingRules.STROLL_REACH) cells.add( c );
		}
		return cells.isEmpty() ? -1 : Random.element( cells );
	}

	protected void open() {
		int turns = DevouredKingRules.openTurns( hard() );
		openTurns = turns;
		ClashingVoices opening = Buff.affect( this, ClashingVoices.class );
		opening.start( turns );
		sprite.showStatus( CharSprite.WARNING, Messages.titleCase( opening.name() ) );
		Sample.INSTANCE.play( Assets.Sounds.DEGRADE );
		onOpened();
	}

	private void closeOpening() {
		openTurns = 0;
		Buff.detach( this, ClashingVoices.class );
	}

	private void startSoldiers() {
		soldiersOut = true;
		soldiersPending = true;
		closeOpening();
		sprite.centerEmitter().start( Speck.factory( Speck.SCREAM ), 0.4f, 2 );
		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		onStage();
	}

	private void callSoldiers() {
		soldiersPending = false;
		for (int i = 0; i < DevouredKingRules.soldiers( phase, hard() ); i++) {
			callSoldier();
		}
		yell( Messages.get( DevouredKing.class, "soldiers_" + phase ) );
		GLog.w( Messages.get( DevouredKing.class, "soldiers" ) );
	}

	protected void callSoldier() {
		int cell = hall().soldierCell();
		if (cell == -1) return;
		DevouredKingSoldier soldier = new DevouredKingSoldier();
		soldier.pos = cell;
		GameScene.add( soldier, 1f );
		Dungeon.level.occupyCell( soldier );
		soldier.rise();
		if (soldier.sprite instanceof DevouredKingSoldierSprite) ((DevouredKingSoldierSprite) soldier.sprite).rise();
	}

	private void endSoldiers() {
		soldiersOut = false;
		phase++;
		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		yell( Messages.get( DevouredKing.class, "phase_" + phase ) );
		if (inLastPhase()) BossHealthBar.bleed( true );
		onStage();
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return soldiersOut || super.isInvulnerable( effect );
	}

	protected void hurtHero( int min, int max ) {
		Dungeon.hero.damage( Random.NormalIntRange( min, max ), this );
		if (!Dungeon.hero.isAlive()) {
			Dungeon.fail( this );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
		}
	}

	@Override
	protected int hpFloor( int dmg, Object src ) {
		return phase < DevouredKingRules.PHASES ? DevouredKingRules.threshold( HT, phase ) : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/3f : 1/2f;
	}

	@Override
	public void damage( int dmg, Object src ) {
		int threshold = DevouredKingRules.threshold( HT, phase );
		super.damage( dmg, src );

		if (isAlive() && !soldiersOut && phase < DevouredKingRules.PHASES && HP <= threshold) startSoldiers();
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
			yell( Messages.get( DevouredKing.class, "notice" ) );
			for (Char ch : Actor.chars()) {
				if (ch instanceof DriedRose.GhostHero) ((DriedRose.GhostHero) ch).sayBoss();
			}
		}
	}

	@Override
	public void beckon( int cell ) {
	}

	@Override
	public void die( Object cause ) {
		Buff.detach( Dungeon.hero, DevouredKingDecree.FreeWill.class );
		GameScene.bossSlain();
		Bestiary.skipCountingEncounters = true;
		for (Mob soldier : standing()) soldier.dieWithHost( null );
		Bestiary.skipCountingEncounters = false;
		Statistics.bossScores[4] += 5000;
		super.die( cause );
		Dungeon.level.unseal();
		GLog.p( Messages.get( DevouredKing.class, "slain" ) );
		yell( Messages.get( DevouredKing.class, "defeated" ) );
	}

	@Override
	public String name() {
		return Messages.get( DevouredKing.class, "name" );
	}

	@Override
	public String description() {
		return Messages.get( DevouredKing.class, "desc" );
	}

	private static final String PHASE = "phase";
	private static final String SOLDIERS_OUT = "soldiers_out";
	private static final String SOLDIERS_PENDING = "soldiers_pending";
	private static final String OPEN_TURNS = "open_turns";
	private static final String STROLL_TO = "stroll_to";
	private static final String STROLLED = "strolled";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( SOLDIERS_OUT, soldiersOut );
		bundle.put( SOLDIERS_PENDING, soldiersPending );
		bundle.put( OPEN_TURNS, openTurns );
		bundle.put( STROLL_TO, strollTo );
		bundle.put( STROLLED, strolled );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		soldiersOut = bundle.getBoolean( SOLDIERS_OUT );
		soldiersPending = bundle.getBoolean( SOLDIERS_PENDING );
		openTurns = bundle.getInt( OPEN_TURNS );
		strollTo = bundle.contains( STROLL_TO ) ? bundle.getInt( STROLL_TO ) : -1;
		strolled = bundle.getBoolean( STROLLED );
		if (openTurns <= 0) closeOpening();
		BossHealthBar.assignBoss( this );
		if (inLastPhase()) BossHealthBar.bleed( true );
	}

	public static class ClashingVoices extends BossOpeningCount {

		@Override
		public int icon() {
			return BuffIndicator.CLASHING_VOICES;
		}

		@Override
		protected int left() {
			return target instanceof DevouredKing ? ((DevouredKing) target).openTurns : 0;
		}
	}
}

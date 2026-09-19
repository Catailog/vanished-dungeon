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
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Inferno;
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Crown;
import dev.catailog.vanisheddungeon.items.ErodedCrown;
import dev.catailog.vanisheddungeon.items.ExecutionersCrown;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.KindOfWeapon;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.levels.ForgeBossLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.BlacksmithSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class RoyalBlacksmith extends Mob {

	{
		spriteClass = BlacksmithSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 450 : 300;
		EXP = 40;
		defenseSkill = 22;

		properties.add(Property.BOSS);
		properties.add(Property.FIERY);
		properties.add(Property.IMMOVABLE);
	}

	@Override
	public int damageRoll() {
		if (phase == 2) {
			int dmg = mirroredWeapon() != null ? mirroredWeapon().damageRoll(this) : Dungeon.hero.damageRoll();
			return Math.max( 1, dmg + forgeLevel + phase2ForgeLevel );
		}
		return Random.NormalIntRange( 15, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		int skill = 26;
		if (phase == 2 && Dungeon.hero.belongings.attackingWeapon() != null) {
			skill *= Dungeon.hero.belongings.attackingWeapon().accuracyFactor( this, target );
		}
		return skill;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (phase == 2 && mirroredWeapon() != null) {
			return super.canAttack( enemy ) || mirroredWeapon().canReach( this, enemy.pos );
		}
		return super.canAttack( enemy );
	}

	private KindOfWeapon mirroredWeapon() {
		return Dungeon.hero.belongings.weapon();
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 10);
	}

	private int phase = 1;

	private int forgeLevel = 0;
	private int cycleTurn = 0;

	private int phase2ForgeLevel = 0;
	private int reinforce2Cooldown = 0;
	private int reinforce2Progress = 0;

	private int hammerCount = 0;
	private int cycle3Turn = 0;
	private static final int HAMMER_CAP = 10;
	private static final int CYCLE3_LENGTH = 3;
	private static final int CYCLE4_LENGTH = 5;

	private static final int CYCLE_LENGTH = 8;

	private static final String PHASE = "phase";
	private static final String FORGE_LEVEL = "forge_level";
	private static final String CYCLE_TURN = "cycle_turn";
	private static final String PHASE2_FORGE_LEVEL = "phase2_forge_level";
	private static final String REINFORCE2_COOLDOWN = "reinforce2_cooldown";
	private static final String REINFORCE2_PROGRESS = "reinforce2_progress";
	private static final String HAMMER_COUNT = "hammer_count";
	private static final String CYCLE3_TURN = "cycle3_turn";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( PHASE, phase );
		bundle.put( FORGE_LEVEL, forgeLevel );
		bundle.put( CYCLE_TURN, cycleTurn );
		bundle.put( PHASE2_FORGE_LEVEL, phase2ForgeLevel );
		bundle.put( REINFORCE2_COOLDOWN, reinforce2Cooldown );
		bundle.put( REINFORCE2_PROGRESS, reinforce2Progress );
		bundle.put( HAMMER_COUNT, hammerCount );
		bundle.put( CYCLE3_TURN, cycle3Turn );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt( PHASE );
		forgeLevel = bundle.getInt( FORGE_LEVEL );
		cycleTurn = bundle.getInt( CYCLE_TURN );
		phase2ForgeLevel = bundle.getInt( PHASE2_FORGE_LEVEL );
		reinforce2Cooldown = bundle.getInt( REINFORCE2_COOLDOWN );
		reinforce2Progress = bundle.getInt( REINFORCE2_PROGRESS );
		hammerCount = bundle.getInt( HAMMER_COUNT );
		cycle3Turn = bundle.getInt( CYCLE3_TURN );

		if (phase != 1) properties.remove(Property.IMMOVABLE);
		if (phase == 3 || phase == 4) properties.add(Property.IMMOVABLE);
		if (phase == 3 || phase == 4) BossHealthBar.bleed(true);

		BossHealthBar.assignBoss(this);
	}

	@Override
	public boolean isAlive() {
		return super.isAlive() || (phase != 3 && phase != 4);
	}

	@Override
	public void damage(int dmg, Object src) {
		super.damage(dmg, src);

		if (phase == 1) {
			int threshold = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 100 : 50;
			if (HP <= threshold) {
				HP = threshold;
				enterPhase2();
			}
		} else if (phase == 2) {
			if (reinforce2Progress > 0 && src == Dungeon.hero) {
				reinforce2Progress = 0;
				reinforce2Cooldown = Random.NormalIntRange( 8, 12 );
				GLog.w( Messages.get(this, "reinforce2_interrupted") );
			}
			if (shielding() == 0) {
				enterPhase3();
			}
		}
	}

	@Override
	protected boolean act() {
		if (phase == 1) {
			return act1();
		} else if (phase == 2) {
			return act2();
		} else if (phase == 3) {
			return act3();
		} else if (phase == 4) {
			return act4();
		}
		return super.act();
	}

	private boolean act1() {
		cycleTurn++;

		if (cycleTurn == CYCLE_LENGTH/2) {
			ventForgeGas( pos );
		}

		if (cycleTurn > CYCLE_LENGTH - 3) {
			hammerSwing();
		}

		if (cycleTurn >= CYCLE_LENGTH) {
			cycleTurn = 0;
			forgeLevel = Math.min( forgeLevel+1, 5 );
			GLog.w( Messages.get(this, "reinforce", forgeLevel) );
			if (forgeLevel >= 5) {
				enterPhase2();
			}
		}

		spend(TICK);
		return true;
	}

	private void ventForgeGas( int cell ) {
		GLog.w( Messages.get(this, "gas_vent") );
		Sample.INSTANCE.play( Assets.Sounds.GAS );
		Blob.seed( cell, 150, Inferno.class );
	}

	private void hammerSwing() {
		CellEmitter.get( pos ).burst( Speck.factory( Speck.FORGE ), 6 );
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
		if (Dungeon.level.adjacent( pos, Dungeon.hero.pos )) {
			GLog.w( Messages.get(this, "shockwave") );
			Ballistica trajectory = new Ballistica( pos, Dungeon.hero.pos, Ballistica.MAGIC_BOLT );
			WandOfBlastWave.throwChar( Dungeon.hero, trajectory, 20, false, false, this );
		}
	}

	private boolean act2() {
		if (reinforce2Progress > 0) {
			hammerSwing2();
			reinforce2Progress++;
			if (reinforce2Progress >= 3) {
				reinforce2Progress = 0;
				phase2ForgeLevel = Math.min( phase2ForgeLevel+1, 5 );
				GLog.w( Messages.get(this, "reinforce", forgeLevel + phase2ForgeLevel) );
				reinforce2Cooldown = Random.NormalIntRange( 8, 12 );
			}
			spend(TICK);
			return true;
		}

		if (reinforce2Cooldown <= 0) {
			GLog.w( Messages.get(this, "reinforce2_start") );
			ventForgeGas( pos );
			hammerSwing2();
			reinforce2Progress = 1;
			spend(TICK);
			return true;
		}
		reinforce2Cooldown--;

		return super.act();
	}

	private void hammerSwing2() {
		CellEmitter.get( pos ).burst( Speck.factory( Speck.FORGE ), 6 );
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
	}

	private void enterPhase2() {
		phase = 2;
		properties.remove(Property.IMMOVABLE);
		reinforce2Cooldown = Random.NormalIntRange( 8, 12 );
		Buff.affect( this, ForgeBarrior.class ).setShield( HT );
		GLog.n( Messages.get(this, "phase2") );
	}

	private void enterPhase3() {
		phase = 3;
		properties.add(Property.IMMOVABLE);
		BossHealthBar.bleed(true);
		ScrollOfTeleportation.appear( this, ForgeBossLevel.anvil );
		GLog.n( Messages.get(this, "phase3") );
	}

	private boolean act3() {
		cycle3Turn++;
		if (cycle3Turn >= CYCLE3_LENGTH) {
			cycle3Turn = 0;
			hammerCount++;
			hammerStrikeAtAnvil( 2 );
			if (hammerCount >= HAMMER_CAP) {
				enterFinalForm();
			}
		}
		spend(TICK);
		return true;
	}

	private boolean act4() {
		cycle3Turn++;
		if (cycle3Turn >= CYCLE4_LENGTH) {
			cycle3Turn = 0;
			hammerStrikeAtAnvil( 3 );
		}
		spend(TICK);
		return true;
	}

	private int weaponReachBonus() {
		KindOfWeapon w = mirroredWeapon();
		return w != null ? Math.max( 0, w.reachFactor(this) - 1 ) : 0;
	}

	private void hammerStrikeAtAnvil( int knockback ) {
		CellEmitter.get( pos ).burst( Speck.factory( Speck.FORGE ), 8 );
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );

		int extraReach = weaponReachBonus() + (phase == 4 ? 1 : 0);
		if (Dungeon.level.distance( pos, Dungeon.hero.pos ) <= 2 + extraReach) {
			GLog.w( Messages.get(this, "shockwave") );
			Ballistica trajectory = new Ballistica( pos, Dungeon.hero.pos, Ballistica.MAGIC_BOLT );
			WandOfBlastWave.throwChar( Dungeon.hero, trajectory, knockback, false, false, this );
		}

		ForgeBossLevel level = (ForgeBossLevel) Dungeon.level;
		triggerForgeRockfall( this, level.arenaInteriorCells() );
		spawnForgeAdd();
	}

	private void spawnForgeAdd() {
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = pos + n;
			if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null) {
				ForgeSpawn spawn = new ForgeSpawn();
				spawn.pos = cell;
				spawn.state = spawn.HUNTING;
				GameScene.add( spawn );
				return;
			}
		}
	}

	private void enterFinalForm() {
		phase = 4;
		cycle3Turn = 0;
		GLog.n( Messages.get(this, "anvil_destroyed") );
		GLog.n( Messages.get(this, "final_form") );
	}

	//Shinobi.ShinobiRockfall과 같은 면역 방식. 대장장이가 항상 이 버프의 시전자이자 대상이라(triggerForgeRockfall 참고)
	//immunities.add()를 못 쓰고, 대신 affectChar()에서 instanceof 예외로 처리함
	private static final float ROCKFALL_CELL_CHANCE = 0.55f;

	public static void triggerForgeRockfall( Char source, List<Integer> candidates ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : candidates) {
			if (!Dungeon.level.solid[cell] && Random.Float() < ROCKFALL_CELL_CHANCE) cells.add( cell );
		}
		if (cells.isEmpty() && !candidates.isEmpty()) {
			cells.add( Random.element( candidates ) );
		}
		Buff.append( source, ForgeRockfall.class, 1f ).setRockPositions( cells );
	}

	public static class ForgeRockfall extends DelayedRockFall {

		@Override
		public void affectChar( Char ch ) {
			if (ch instanceof RoyalBlacksmith || ch instanceof ForgeSpawn) return;
			ch.damage( Random.NormalIntRange( 6, 12 ), this );
			if (!ch.isAlive() && ch == Dungeon.hero) {
				Dungeon.fail( RoyalBlacksmith.class );
				GLog.n( Messages.get( RoyalBlacksmith.class, "rockfall_kill" ) );
			}
		}
	}

	public static class ForgeBarrior extends Barrier {

		@Override
		public boolean act() {
			incShield();
			return super.act();
		}

		@Override
		public int icon() {
			return BuffIndicator.NONE;
		}
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	@Override
	public void die(Object cause) {

		GameScene.bossSlain();

		super.die( cause );

		if ((Dungeon.hero.subClass == HeroSubClass.EXECUTIONER || Dungeon.hero.subClass == HeroSubClass.ERODED)
				&& (Dungeon.hero.mastery == null || Dungeon.hero.mastery == HeroMastery.NONE)) {
			Crown crown = Dungeon.hero.subClass == HeroSubClass.EXECUTIONER ? new ExecutionersCrown() : new ErodedCrown();
			crown.resolvedMastery = ForgeOrb.Element.EMBER.mastery( crown.masteries() );
			Dungeon.level.drop(crown, pos).sprite.drop();
		}

		Badges.validateBossSlain();
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.bossScores[3] += 4000;

		Dungeon.level.unseal();
	}
}

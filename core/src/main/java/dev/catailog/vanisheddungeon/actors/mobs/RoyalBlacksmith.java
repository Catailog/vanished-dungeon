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
import dev.catailog.vanisheddungeon.items.KindOfWeapon;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.items.weapon.melee.AssassinsBlade;
import dev.catailog.vanisheddungeon.items.weapon.melee.BattleAxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Crossbow;
import dev.catailog.vanisheddungeon.items.weapon.melee.Cudgel;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dagger;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dirk;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Flail;
import dev.catailog.vanisheddungeon.items.weapon.melee.Gauntlet;
import dev.catailog.vanisheddungeon.items.weapon.melee.Glaive;
import dev.catailog.vanisheddungeon.items.weapon.melee.Gloves;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greataxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greatshield;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greatsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.HandAxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Katana;
import dev.catailog.vanisheddungeon.items.weapon.melee.Longsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Mace;
import dev.catailog.vanisheddungeon.items.weapon.melee.Quarterstaff;
import dev.catailog.vanisheddungeon.items.weapon.melee.Rapier;
import dev.catailog.vanisheddungeon.items.weapon.melee.RoundShield;
import dev.catailog.vanisheddungeon.items.weapon.melee.RunicBlade;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sai;
import dev.catailog.vanisheddungeon.items.weapon.melee.Scimitar;
import dev.catailog.vanisheddungeon.items.weapon.melee.Shortsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sickle;
import dev.catailog.vanisheddungeon.items.weapon.melee.Spear;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sword;
import dev.catailog.vanisheddungeon.items.weapon.melee.WarHammer;
import dev.catailog.vanisheddungeon.items.weapon.melee.WarScythe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Whip;
import dev.catailog.vanisheddungeon.items.weapon.melee.WornShortsword;
import dev.catailog.vanisheddungeon.levels.ForgeBossLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.BlacksmithSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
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

	private WeaponCategory category = WeaponCategory.NONE;
	private String textKey = "none";

	private boolean finalForm() {
		return phase == 4;
	}

	@Override
	public int damageRoll() {
		int base = Random.NormalIntRange( 15, 25 );
		if (phase == 2 || phase == 4) {
			base = Math.round( base * category.damageMult( finalForm() ) );
		}
		int flatBonus = forgeLevel + phase2ForgeLevel + (phase == 4 ? hammerCount : 0);
		return Math.max( 1, base + flatBonus );
	}

	@Override
	public int attackSkill( Char target ) {
		int skill = 26;
		if (phase == 2 || phase == 4) {
			skill = Math.round( skill * category.accuracyMult( this, target, finalForm() ) );
		}
		return skill;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		int reach = 1 + (phase == 2 || phase == 4 ? category.reachBonus( finalForm() ) : 0);
		if (reach > 1) {
			return super.canAttack( enemy ) || canReachAt( enemy.pos, reach );
		}
		return super.canAttack( enemy );
	}

	private boolean canReachAt( int target, int reach ) {
		if (Dungeon.level.distance( pos, target ) > reach) return false;
		boolean[] passable = BArray.not( Dungeon.level.solid, null );
		for (Char ch : Actor.chars()) {
			if (ch != this) passable[ch.pos] = false;
		}
		PathFinder.buildDistanceMap( target, passable, reach );
		return PathFinder.distance[pos] <= reach;
	}

	@Override
	public float attackDelay() {
		float speed = (phase == 2 || phase == 4) ? category.speedMult( finalForm() ) : 1f;
		return super.attackDelay() / speed;
	}

	@Override
	public int drRoll() {
		int dr = super.drRoll() + Random.NormalIntRange( 0, 10 );
		if (phase == 2 || phase == 4) {
			int defBonus = category.defenseBonus( finalForm() );
			if (defBonus > 0) dr += Random.NormalIntRange( 0, defBonus );
		}
		return dr;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if ((phase == 2 || phase == 4) && enemy == Dungeon.hero) {
			int kb = category.knockbackBonus( finalForm() );
			if (kb > 0) {
				Ballistica trajectory = new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT );
				WandOfBlastWave.throwChar( enemy, trajectory, kb, false, false, this );
			}
		}
		return damage;
	}

	private int weaponReachBonus() {
		return category.reachBonus( finalForm() );
	}

	private static WeaponCategory categoryOf( KindOfWeapon w ) {
		if (w instanceof Sword || w instanceof Longsword || w instanceof Shortsword || w instanceof WornShortsword
				|| w instanceof Greatsword || w instanceof RunicBlade || w instanceof EvilSword
				|| w instanceof AssassinsBlade || w instanceof Dagger || w instanceof Dirk) {
			return WeaponCategory.SWORD;
		}
		if (w instanceof Spear || w instanceof Glaive) return WeaponCategory.SPEAR;
		if (w instanceof Whip) return WeaponCategory.WHIP;
		if (w instanceof Scimitar) return WeaponCategory.SCIMITAR;
		if (w instanceof Gauntlet || w instanceof Gloves || w instanceof Sai) return WeaponCategory.GAUNTLET;
		if (w instanceof BattleAxe || w instanceof HandAxe || w instanceof Cudgel
				|| w instanceof Mace || w instanceof WarHammer) {
			return WeaponCategory.AXE;
		}
		if (w instanceof Sickle || w instanceof WarScythe || w instanceof Flail) return WeaponCategory.SICKLE;
		if (w instanceof Katana || w instanceof Quarterstaff || w instanceof Rapier
				|| w instanceof RoundShield || w instanceof Greatshield) {
			return WeaponCategory.GUARD;
		}
		if (w instanceof Crossbow) return WeaponCategory.CROSSBOW;
		if (w instanceof Greataxe) return WeaponCategory.GREATAXE;
		return WeaponCategory.NONE;
	}

	private static String textKeyOf( KindOfWeapon w ) {
		if (w instanceof Sword || w instanceof Longsword || w instanceof Shortsword || w instanceof WornShortsword
				|| w instanceof Greatsword || w instanceof RunicBlade || w instanceof EvilSword
				|| w instanceof AssassinsBlade || w instanceof Dagger || w instanceof Dirk) {
			return "sword";
		}
		if (w instanceof Spear) return "spear";
		if (w instanceof Glaive) return "glaive";
		if (w instanceof Whip) return "whip";
		if (w instanceof Gauntlet) return "gauntlet";
		if (w instanceof Gloves) return "gloves";
		if (w instanceof Sai) return "sai";
		if (w instanceof Scimitar) return "scimitar";
		if (w instanceof BattleAxe) return "battleaxe";
		if (w instanceof HandAxe) return "handaxe";
		if (w instanceof Cudgel) return "cudgel";
		if (w instanceof Mace) return "mace";
		if (w instanceof WarHammer) return "warhammer";
		if (w instanceof Sickle) return "sickle";
		if (w instanceof WarScythe) return "warscythe";
		if (w instanceof Flail) return "flail";
		if (w instanceof Katana) return "katana";
		if (w instanceof Quarterstaff) return "quarterstaff";
		if (w instanceof Rapier) return "rapier";
		if (w instanceof RoundShield) return "roundshield";
		if (w instanceof Greatshield) return "greatshield";
		if (w instanceof Crossbow) return "crossbow";
		if (w instanceof Greataxe) return "greataxe";
		return "none";
	}

	private enum WeaponCategory {
		SWORD, SPEAR, WHIP, SCIMITAR, GAUNTLET, AXE, SICKLE, GUARD, CROSSBOW, GREATAXE, NONE;

		float damageMult( boolean finalForm ) {
			switch (this) {
				case SWORD:
				case GREATAXE:
					return finalForm ? 1.20f : 1.10f;
				case SICKLE:
					return finalForm ? 1.30f : 1.20f;
				default:
					return 1f;
			}
		}

		float accuracyMult( Char owner, Char target, boolean finalForm ) {
			switch (this) {
				case AXE: {
					KindOfWeapon w = Dungeon.hero.belongings.weapon();
					float n = (w != null ? w.accuracyFactor( owner, target ) : 1f) - 1f;
					return 1f + (finalForm ? 2*n : n);
				}
				case SICKLE:
					return finalForm ? 0.70f : 0.80f;
				default:
					return 1f;
			}
		}

		int reachBonus( boolean finalForm ) {
			switch (this) {
				case SPEAR: return finalForm ? 2 : 1;
				case WHIP:  return finalForm ? 3 : 2;
				default:    return 0;
			}
		}

		float speedMult( boolean finalForm ) {
			switch (this) {
				case GAUNTLET: return finalForm ? 2.50f : 2.00f;
				case SCIMITAR: return finalForm ? 1.50f : 1.25f;
				default:       return 1f;
			}
		}

		int defenseBonus( boolean finalForm ) {
			return this == GUARD ? (finalForm ? 10 : 5) : 0;
		}

		int knockbackBonus( boolean finalForm ) {
			return this == CROSSBOW ? (finalForm ? 2 : 1) : 0;
		}
	}

	private int phase = 1;

	private int forgeLevel = 0;
	private int cycleTurn = 0;

	private int phase2ForgeLevel = 0;
	private int reinforce2Cooldown = 0;
	private int reinforce2Progress = 0;
	private static final int REINFORCE2_CYCLE = 8;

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
	private static final String CATEGORY = "category";
	private static final String TEXT_KEY = "text_key";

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
		bundle.put( CATEGORY, category.name() );
		bundle.put( TEXT_KEY, textKey );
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
		if (bundle.contains( CATEGORY )) category = WeaponCategory.valueOf( bundle.getString( CATEGORY ) );
		if (bundle.contains( TEXT_KEY )) textKey = bundle.getString( TEXT_KEY );

		if (phase != 1) properties.remove(Property.IMMOVABLE);
		if (phase == 3) properties.add(Property.IMMOVABLE);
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
				reinforce2Cooldown = REINFORCE2_CYCLE;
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
				reinforce2Cooldown = REINFORCE2_CYCLE;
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
		reinforce2Cooldown = REINFORCE2_CYCLE;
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
		if (cycle3Turn <= 0) {
			hammerStrikeAtAnvil( 3 );
			cycle3Turn = CYCLE4_LENGTH;
			spend(TICK);
			return true;
		}
		cycle3Turn--;
		return super.act();
	}

	private void hammerStrikeAtAnvil( int knockback ) {
		CellEmitter.get( pos ).burst( Speck.factory( Speck.FORGE ), 8 );
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );

		int reach = 2 + weaponReachBonus();
		if (Dungeon.level.distance( pos, Dungeon.hero.pos ) <= reach) {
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
				spawn.source( this );
				GameScene.add( spawn );
				return;
			}
		}
	}

	private void enterFinalForm() {
		phase = 4;
		cycle3Turn = CYCLE4_LENGTH;
		properties.remove(Property.IMMOVABLE);
		GLog.n( Messages.get(this, "anvil_destroyed") );
		if (category != WeaponCategory.NONE) {
			GLog.n( Messages.get(this, textKey + "_b") );
		}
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
			//이 시점에 무기는 이미 잠겨 있어서(KindOfWeapon.doEquip()) 여기서 분류하면 전투 내내 확정
			KindOfWeapon weapon = Dungeon.hero.belongings.weapon();
			category = categoryOf( weapon );
			textKey = textKeyOf( weapon );
			yell(Messages.get(this, "welcome"));
			String catA = Messages.get( this, textKey + "_a" );
			GLog.w( Messages.get(this, "copies", catA) );
			if (category == WeaponCategory.NONE) {
				enterPhase2();
			}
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
			crown.resolvedMastery = Dungeon.twentiethBoss.mastery( crown.masteries() );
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

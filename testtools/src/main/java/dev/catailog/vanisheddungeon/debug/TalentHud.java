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

package dev.catailog.vanisheddungeon.debug;

import dev.catailog.vanisheddungeon.actors.buffs.ArtifactRecharge;
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.buffs.DeathSentenceMark;
import dev.catailog.vanisheddungeon.actors.buffs.SoulStacks;
import dev.catailog.vanisheddungeon.actors.buffs.EnhancedRings;
import dev.catailog.vanisheddungeon.actors.buffs.FarewellStrike;
import dev.catailog.vanisheddungeon.actors.buffs.FlankingMark;
import dev.catailog.vanisheddungeon.actors.buffs.FleshShield;
import dev.catailog.vanisheddungeon.actors.buffs.SwiftCallTracker;
import dev.catailog.vanisheddungeon.actors.buffs.UnderworldTideTracker;
import dev.catailog.vanisheddungeon.actors.buffs.WanderingSoulMark;
import dev.catailog.vanisheddungeon.actors.buffs.GravekeeperCooldown;
import dev.catailog.vanisheddungeon.actors.buffs.Haste;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.buffs.LivingMealTracker;
import dev.catailog.vanisheddungeon.actors.buffs.PhysicalEmpower;
import dev.catailog.vanisheddungeon.actors.buffs.Recharging;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.buffs.ScrollEmpower;
import dev.catailog.vanisheddungeon.actors.buffs.Terror;
import dev.catailog.vanisheddungeon.actors.buffs.WandEmpower;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.actors.hero.spells.DivineSense;
import dev.catailog.vanisheddungeon.actors.hero.spells.RecallInscription;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class TalentHud {

	public enum Target { SELF, ENEMY, ALLY }

	public static class Hud {
		public final Target target;
		public final Class<? extends Buff> buff;

		Hud( Target target, Class<? extends Buff> buff ){
			this.target = target;
			this.buff = buff;
		}

		public Buff make(){
			return Reflection.newInstance( buff );
		}
	}

	private static final LinkedHashMap<Talent, ArrayList<Hud>> HUDS = new LinkedHashMap<>();

	private static void self( Talent talent, Class<? extends Buff>... buffs ){
		for (Class<? extends Buff> buff : buffs) add( talent, Target.SELF, buff );
	}

	private static void enemy( Talent talent, Class<? extends Buff>... buffs ){
		for (Class<? extends Buff> buff : buffs) add( talent, Target.ENEMY, buff );
	}

	private static void add( Talent talent, Target target, Class<? extends Buff> buff ){
		if (!HUDS.containsKey( talent )) HUDS.put( talent, new ArrayList<>() );
		HUDS.get( talent ).add( new Hud( target, buff ) );
	}

	static {
		self( Talent.PROVOKED_ANGER, Talent.ProvokedAngerTracker.class );
		self( Talent.LIQUID_WILLPOWER, Barrier.class );
		self( Talent.IMPROVISED_PROJECTILES, Talent.ImprovisedProjectileCooldown.class );
		self( Talent.RESOLVE_CHARGE, Talent.ResolveCharge.class );
		self( Talent.SEAL_CYCLE, Talent.SealCooldownTracker.class );
		self( Talent.SEAL_GROWTH, Talent.SealGrowthStacks.class );
		self( Talent.BARRIER_RESONANCE, Talent.ShieldEffectsTracker.class );
		self( Talent.SEALS_BLESSING, Talent.SealsBlessingBuff.class );
		self( Talent.LAST_BULWARK, Talent.LastBulwarkCooldown.class, Talent.LastBulwarkBarrier.class );
		self( Talent.IRON_STANDOFF, Talent.IronStandoffTracker.class );
		self( Talent.DAMAGE_CAP, Talent.ShieldEffectsTracker.class );
		self( Talent.PURIFYING_SEAL, BrokenSeal.WarriorShield.class );
		self( Talent.UNBREAKABLE_BARRIER, BrokenSeal.WarriorShield.class );
		self( Talent.SEAL_INTEGRATION, BrokenSeal.WarriorShield.class );
		self( Talent.SHARD_RECOVERY, Talent.SealCooldownTracker.class );
		enemy( Talent.SHARD_PIERCING, Bleeding.class );

		self( Talent.EMPOWERING_MEAL, WandEmpower.class );
		self( Talent.ENERGIZING_MEAL, Recharging.class );
		self( Talent.LINGERING_MAGIC, Talent.LingeringMagicTracker.class );
		self( Talent.INSCRIBED_POWER, ScrollEmpower.class );
		self( Talent.SHIELD_BATTERY, Barrier.class );

		self( Talent.MYSTICAL_MEAL, Recharging.class, ArtifactRecharge.class );
		self( Talent.INSCRIBED_STEALTH, Invisibility.class );
		self( Talent.PROTECTIVE_SHADOWS, Barrier.class );
		self( Talent.ENHANCED_RINGS, EnhancedRings.class );
		self( Talent.DARK_SPRINT, Talent.DarkSprintTracker.class );
		self( Talent.CHAIN_AMBUSH, Talent.ChainAmbushTracker.class );
		enemy( Talent.TARGET_MARK, Talent.TargetMark.class );
		self( Talent.PERFECT_CONCEALMENT, Talent.PerfectConcealmentCooldown.class );
		self( Talent.LEFT_BEHIND, Talent.LeftBehindCooldown.class );
		self( Talent.HUNTING_DARKNESS, Talent.HuntingDarknessTracker.class );
		self( Talent.INTO_SHADOW, Talent.IntoShadowTracker.class );
		self( Talent.DOMAIN_OF_NIGHT, Talent.InSmokeTracker.class );
		self( Talent.CATCH_BREATH, Talent.InSmokeTracker.class );
		self( Talent.VEILED_STEP, Talent.InSmokeTracker.class );
		self( Talent.HIDDEN_BLADE, Talent.HiddenBladeCooldown.class );
		self( Talent.REACHING_BLADE, Talent.ReachingBladeTracker.class );

		self( Talent.INVIGORATING_MEAL, Haste.class );
		enemy( Talent.LIQUID_NATURE, Roots.class );
		self( Talent.REJUVENATING_STEPS, Talent.RejuvenatingStepsCooldown.class );
		self( Talent.SEER_SHOT, Talent.SeerShotCooldown.class );
		self( Talent.FOLLOWUP_STRIKE, Talent.FollowupStrikeTracker.class );

		self( Talent.STRENGTHENING_MEAL, PhysicalEmpower.class );
		self( Talent.FOCUSED_MEAL, PhysicalEmpower.class );
		self( Talent.LIQUID_AGILITY, Talent.LiquidAgilACCTracker.class, Talent.LiquidAgilEVATracker.class );
		self( Talent.PATIENT_STRIKE, Talent.PatientStrikeTracker.class );
		self( Talent.AGGRESSIVE_BARRIER, Talent.AggressiveBarrierCooldown.class, Barrier.class );
		self( Talent.LETHAL_HASTE, Talent.LethalHasteCooldown.class );
		self( Talent.SWIFT_EQUIP, Talent.SwiftEquipCooldown.class );
		self( Talent.PRECISE_ASSAULT, Talent.PreciseAssaultTracker.class );
		self( Talent.DEADLY_FOLLOWUP, Talent.DeadlyFollowupTracker.class );

		self( Talent.SATIATED_SPELLS, Talent.SatiatedSpellsTracker.class, Barrier.class );
		self( Talent.ENLIGHTENING_MEAL, Recharging.class, ArtifactRecharge.class );
		self( Talent.SEARING_LIGHT, Talent.SearingLightCooldown.class );
		self( Talent.RECALL_INSCRIPTION, RecallInscription.UsedItemTracker.class );
		self( Talent.DIVINE_SENSE, DivineSense.DivineSenseTracker.class );

		self( Talent.WRATHFUL_MEAL, Talent.WrathfulMealTracker.class );
		self( Talent.MALICE_DISCHARGE, Talent.MaliceDischargeCooldown.class );
		enemy( Talent.MALICE_DISCHARGE, Terror.class );
		self( Talent.COUNTERFORCE, Talent.CounterforceTracker.class );
		self( Talent.CURSE_SPREAD, Talent.CursedGearTracker.class );
		self( Talent.MALICE_CHARGE, Talent.MaliceCharge.class );
		self( Talent.MALICE_ABSORPTION, Talent.CursedGearTracker.class );
		self( Talent.CURSE_RESONANCE, Talent.CursedGearTracker.class );
		self( Talent.BLADES_WILL, Talent.BladesWillCooldown.class );
		self( Talent.BLOOD_PACT, Talent.BloodPactTracker.class );
		enemy( Talent.CHAIN_OF_CONDEMNATION, Talent.ChainOfCondemnationMark.class );
		self( Talent.GRUDGE_SMOKESCREEN, Talent.GrudgeSmokescreenCooldown.class );
		self( Talent.DEBUFF_TRANSFER, Talent.DebuffTransferCooldown.class );
		enemy( Talent.DEBUFF_TRANSFER, Cripple.class, Roots.class, Weakness.class, Blindness.class );
		enemy( Talent.MALICE_EROSION, Weakness.class );
		self( Talent.ONENESS_WITH_BLADE, Talent.OnenessTracker.class );
		self( Talent.QUENCHING, Talent.QuenchingStacks.class );
		self( Talent.SOUL_HARVEST, Talent.SoulHarvestStacks.class );
		self( Talent.THRILL_OF_CARNAGE, Talent.ThrillOfCarnageTracker.class );

		self( Talent.FAREWELL_TO_DEAD, FarewellStrike.class );
		self( Talent.EPITAPH, GravekeeperCooldown.Epitaph.class );
		enemy( Talent.OBITUARY, Weakness.class );
		self( Talent.LIVING_MEAL, LivingMealTracker.class );
		self( Talent.SWIFT_CALL, SwiftCallTracker.class );
		self( Talent.SACRIFICIAL_SHIELD, Barrier.class, FleshShield.class );
		enemy( Talent.FLANKING_ATTACK, FlankingMark.class );
		self( Talent.FLANKING_ATTACK, GravekeeperCooldown.Flanking.class );
		enemy( Talent.WANDERING_SOUL, WanderingSoulMark.class );
		self( Talent.UNDERWORLD_TIDE, UnderworldTideTracker.class );
		self( Talent.STITCHED_BODY, GravekeeperCooldown.StitchedBody.class );
		enemy( Talent.HEAVY_GRIP, Cripple.class );
		self( Talent.PRICE_OF_THE_LIVING, GravekeeperCooldown.PriceOfTheLiving.class );
		self( Talent.HOOKED_HAND, GravekeeperCooldown.HookedHand.class );
		self( Talent.TIE_TO_LIFE, GravekeeperCooldown.TieToLife.class );
		enemy( Talent.DEATH_SENTENCE, DeathSentenceMark.class );
		self( Talent.DEATH_SENTENCE, GravekeeperCooldown.DeathSentence.class );
		self( Talent.SOUL_CLOAKING, SoulStacks.class );
		self( Talent.LOSING_STREAK, GamblerTalents.LosingStreak.class );
		enemy( Talent.READ_THE_TABLE, GamblerTalents.TableRead.class );

		self( Talent.BLOOD_STAKES, GamblerTalents.Wager.class );
		self( Talent.BOLD_BET, GamblerTalents.BoldBet.class );
		self( Talent.BIG_PLAY, GamblerTalents.BigPlay.class );
		self( Talent.DEPOSIT, GamblerTalents.Deposit.class );
		self( Talent.FAKE_DEATH_CERT, GamblerTalents.FakeDeathCooldown.class );
	}

	public static boolean has( Talent talent ){
		return HUDS.containsKey( talent );
	}

	public static ArrayList<Hud> of( Talent talent ){
		ArrayList<Hud> huds = HUDS.get( talent );
		return huds != null ? huds : new ArrayList<>();
	}

}

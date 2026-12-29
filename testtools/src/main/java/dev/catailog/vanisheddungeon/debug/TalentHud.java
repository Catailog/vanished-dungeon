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
import dev.catailog.vanisheddungeon.actors.buffs.FarewellStrike;
import dev.catailog.vanisheddungeon.actors.buffs.FlankingMark;
import dev.catailog.vanisheddungeon.actors.buffs.FleshShield;
import dev.catailog.vanisheddungeon.actors.buffs.SwiftCallTracker;
import dev.catailog.vanisheddungeon.actors.buffs.UnderworldTideTracker;
import dev.catailog.vanisheddungeon.actors.buffs.WanderingSoulMark;
import dev.catailog.vanisheddungeon.actors.buffs.GravekeeperCooldown;
import dev.catailog.vanisheddungeon.actors.buffs.LivingMealTracker;
import dev.catailog.vanisheddungeon.actors.buffs.Recharging;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.buffs.Terror;
import dev.catailog.vanisheddungeon.actors.buffs.Vertigo;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.HarpoonerTalents;
import dev.catailog.vanisheddungeon.actors.hero.PirateTalents;
import dev.catailog.vanisheddungeon.actors.buffs.HarpoonRopes;
import dev.catailog.vanisheddungeon.actors.hero.HexbladeTalents;
import dev.catailog.vanisheddungeon.actors.hero.RaiderTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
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

		self( Talent.MYSTICAL_MEAL, Recharging.class, ArtifactRecharge.class );
		self( Talent.PROTECTIVE_SHADOWS, Barrier.class );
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
		self( Talent.SMOKE_VEIL, Talent.SmokeVeilCooldown.class );
		self( Talent.REACHING_BLADE, Talent.ReachingBladeTracker.class );

		self( Talent.WRATHFUL_MEAL, Talent.WrathfulMealTracker.class );
		self( Talent.CURSES_PRICE, HexbladeTalents.CursesPriceCooldown.class );
		enemy( Talent.CURSES_PRICE, Vertigo.class );
		self( Talent.CURSE_SPREAD, Talent.CursedGearTracker.class );
		self( Talent.MALICE_RELEASE, HexbladeTalents.MaliceGauge.class );
		self( Talent.MALICE_ABSORPTION, Talent.CursedGearTracker.class );
		self( Talent.BLADES_WILL, Talent.BladesWillCooldown.class );
		enemy( Talent.CONDEMNATION_BRAND, HexbladeTalents.CondemnationBrand.class );
		enemy( Talent.MOUNTING_KARMA, HexbladeTalents.Karma.class );
		self( Talent.TRANSFERRED_SIN, HexbladeTalents.TransferredSinCooldown.class );
		enemy( Talent.ABSOLUTION, HexbladeTalents.Absolved.class );
		enemy( Talent.CURSED_JUDGMENT, HexbladeTalents.JudgmentMark.class );
		self( Talent.DEFERRED_JUDGMENT, HexbladeTalents.DeferredJudgment.class );
		self( Talent.QUENCHING, Talent.QuenchingStacks.class );
		self( Talent.FIENDISH_BLOOD, HexbladeTalents.FiendishBlood.class );
		self( Talent.SOUL_HARVEST, Talent.SoulHarvestStacks.class );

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
		self( Talent.WORTH_EVERY_COIN, GamblerTalents.WorthEveryCoin.class );
		self( Talent.FAKE_DEATH_CERT, GamblerTalents.FakeDeathCooldown.class );

		enemy( Talent.OPEN_WOUND, Bleeding.class );
		self( Talent.SEAWAY, PirateTalents.SeawayTracker.class );
		self( Talent.SLACK_ROPE, HarpoonRopes.class );
		self( Talent.DECK_MEAL, PirateTalents.DeckMeal.class );
		self( Talent.TAUT_ROPE, HarpoonRopes.class );
		self( Talent.NOTORIETY, RaiderTalents.Notoriety.class );
		self( Talent.STOLEN_ARMOR, RaiderTalents.StolenArmor.class );
		self( Talent.TROPHY_RACK, RaiderTalents.LootTally.class );
		enemy( Talent.STRIP_ARMOR, RaiderTalents.StrippedArmor.class );
		self( Talent.ALL_ABOARD, RaiderTalents.FlagPlanted.class );
		self( Talent.WIDE_DECK, RaiderTalents.FlagPlanted.class );
		self( Talent.COUNTING_ON_YOU, RaiderTalents.FlagPlanted.class );
	}

	public static boolean has( Talent talent ){
		return HUDS.containsKey( talent );
	}

	public static ArrayList<Hud> of( Talent talent ){
		ArrayList<Hud> huds = HUDS.get( talent );
		return huds != null ? huds : new ArrayList<>();
	}

}

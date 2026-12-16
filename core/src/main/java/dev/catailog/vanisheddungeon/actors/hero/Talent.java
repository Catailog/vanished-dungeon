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

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.ArtifactRecharge;
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.CounterBuff;
import dev.catailog.vanisheddungeon.actors.buffs.EnhancedRings;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Haste;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.buffs.LostInventory;
import dev.catailog.vanisheddungeon.actors.buffs.PhysicalEmpower;
import dev.catailog.vanisheddungeon.actors.buffs.Recharging;
import dev.catailog.vanisheddungeon.actors.buffs.RevealedArea;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.buffs.ScrollEmpower;
import dev.catailog.vanisheddungeon.actors.buffs.SoulStacks;
import dev.catailog.vanisheddungeon.actors.buffs.WandEmpower;
import dev.catailog.vanisheddungeon.actors.buffs.SwiftCallTracker;
import dev.catailog.vanisheddungeon.actors.buffs.UnderworldTideTracker;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.hero.abilities.Ratmogrify;
import dev.catailog.vanisheddungeon.actors.hero.spells.DivineSense;
import dev.catailog.vanisheddungeon.actors.hero.spells.RecallInscription;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.SpellSprite;
import dev.catailog.vanisheddungeon.effects.particles.LeafParticle;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.artifacts.CloakOfShadows;
import dev.catailog.vanisheddungeon.items.artifacts.HolyTome;
import dev.catailog.vanisheddungeon.items.artifacts.HornOfPlenty;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRecharging;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfDivination;
import dev.catailog.vanisheddungeon.items.stones.Runestone;
import dev.catailog.vanisheddungeon.items.stones.StoneOfIntuition;
import dev.catailog.vanisheddungeon.items.trinkets.ShardOfOblivion;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.SpiritBow;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Gloves;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;

public enum Talent {

	//Warrior T1
	HEARTY_MEAL(0), VETERANS_INTUITION(1), PROVOKED_ANGER(2), IRON_WILL(3),
	//Warrior T2
	IRON_STOMACH(4), LIQUID_WILLPOWER(5), RUNIC_TRANSFERENCE(6), LETHAL_MOMENTUM(7), IMPROVISED_PROJECTILES(8),
	//Warrior T3
	HOLD_FAST(9, 3), STRONGMAN(10, 3),
	//Berserker T3
	ENDLESS_RAGE(11, 3), DEATHLESS_FURY(12, 3), ENRAGED_CATALYST(13, 3),
	//Gladiator T3
	CLEAVE(14, 3), LETHAL_DEFENSE(15, 3), ENHANCED_COMBO(16, 3),
	//Heroic Leap T4
	BODY_SLAM(17, 4), IMPACT_WAVE(18, 4), DOUBLE_JUMP(19, 4),
	//Shockwave T4
	EXPANDING_WAVE(20, 4), STRIKING_WAVE(21, 4), SHOCK_FORCE(22, 4),
	//Endure T4
	SUSTAINED_RETRIBUTION(23, 4), SHRUG_IT_OFF(24, 4), EVEN_THE_ODDS(25, 4),

	//Mage T1
	EMPOWERING_MEAL(32), SCHOLARS_INTUITION(33), LINGERING_MAGIC(34), BACKUP_BARRIER(35),
	//Mage T2
	ENERGIZING_MEAL(36), INSCRIBED_POWER(37), WAND_PRESERVATION(38), ARCANE_VISION(39), SHIELD_BATTERY(40),
	//Mage T3
	DESPERATE_POWER(41, 3), ALLY_WARP(42, 3),
	//Battlemage T3
	EMPOWERED_STRIKE(43, 3), MYSTICAL_CHARGE(44, 3), EXCESS_CHARGE(45, 3),
	//Warlock T3
	SOUL_EATER(46, 3), SOUL_SIPHON(47, 3), NECROMANCERS_MINIONS(48, 3),
	//Elemental Blast T4
	BLAST_RADIUS(49, 4), ELEMENTAL_POWER(50, 4), REACTIVE_BARRIER(51, 4),
	//Wild Magic T4
	WILD_POWER(52, 4), FIRE_EVERYTHING(53, 4), CONSERVED_MAGIC(54, 4),
	//Warp Beacon T4
	TELEFRAG(55, 4), REMOTE_BEACON(56, 4), LONGRANGE_WARP(57, 4),

	CACHED_RATIONS(373), THIEFS_INTUITION(374), SUCKER_PUNCH(375), PROTECTIVE_SHADOWS(376),
	MYSTICAL_MEAL(377), INSCRIBED_STEALTH(69), WIDE_SEARCH(378), SILENT_STEPS(379), ROGUES_FORESIGHT(380),
	ENHANCED_RINGS(73, 3), LIGHT_CLOAK(74, 3),
	//Assassin T3
	ENHANCED_LETHALITY(75, 3), ASSASSINS_REACH(76, 3), BOUNTY_HUNTER(77, 3),
	//Freerunner T3
	EVASIVE_ARMOR(78, 3), PROJECTILE_MOMENTUM(79, 3), SPEEDY_STEALTH(80, 3),
	//Smoke Bomb T4
	HASTY_RETREAT(81, 4), BODY_REPLACEMENT(82, 4), SHADOW_STEP(83, 4),
	//Death Mark T4
	FEAR_THE_REAPER(84, 4), DEATHLY_DURABILITY(85, 4), DOUBLE_MARK(86, 4),
	//Shadow Clone T4
	SHADOW_BLADE(87, 4), CLONED_ARMOR(88, 4), PERFECT_COPY(89, 4),

	//Huntress T1
	NATURES_BOUNTY(96), SURVIVALISTS_INTUITION(97), FOLLOWUP_STRIKE(98), NATURES_AID(99),
	//Huntress T2
	INVIGORATING_MEAL(100), LIQUID_NATURE(101), REJUVENATING_STEPS(102), HEIGHTENED_SENSES(103), DURABLE_PROJECTILES(104),
	//Huntress T3
	POINT_BLANK(105, 3), SEER_SHOT(106, 3),
	//Sniper T3
	FARSIGHT(107, 3), SHARED_ENCHANTMENT(108, 3), SHARED_UPGRADES(109, 3),
	//Warden T3
	DURABLE_TIPS(110, 3), BARKSKIN(111, 3), SHIELDING_DEW(112, 3),
	//Spectral Blades T4
	FAN_OF_BLADES(113, 4), PROJECTING_BLADES(114, 4), SPIRIT_BLADES(115, 4),
	//Natures Power T4
	GROWING_POWER(116, 4), NATURES_WRATH(117, 4), WILD_MOMENTUM(118, 4),
	//Spirit Hawk T4
	EAGLE_EYE(119, 4), GO_FOR_THE_EYES(120, 4), SWIFT_SPIRIT(121, 4),

	//Duelist T1
	STRENGTHENING_MEAL(128), ADVENTURERS_INTUITION(129), PATIENT_STRIKE(130), AGGRESSIVE_BARRIER(131),
	//Duelist T2
	FOCUSED_MEAL(132), LIQUID_AGILITY(133), WEAPON_RECHARGING(134), LETHAL_HASTE(135), SWIFT_EQUIP(136),
	//Duelist T3
	PRECISE_ASSAULT(137, 3), DEADLY_FOLLOWUP(138, 3),
	//Champion T3
	VARIED_CHARGE(139, 3), TWIN_UPGRADES(140, 3), COMBINED_LETHALITY(141, 3),
	//Monk T3
	UNENCUMBERED_SPIRIT(142, 3), MONASTIC_VIGOR(143, 3), COMBINED_ENERGY(144, 3),
	//Challenge T4
	CLOSE_THE_GAP(145, 4), INVIGORATING_VICTORY(146, 4), ELIMINATION_MATCH(147, 4),
	//Elemental Strike T4
	ELEMENTAL_REACH(148, 4), STRIKING_FORCE(149, 4), DIRECTED_POWER(150, 4),
	//Feint T4
	FEIGNED_RETREAT(151, 4), EXPOSE_WEAKNESS(152, 4), COUNTER_ABILITY(153, 4),

	//Cleric T1
	SATIATED_SPELLS(160), HOLY_INTUITION(161), SEARING_LIGHT(162), SHIELD_OF_LIGHT(163),
	//Cleric T2
	ENLIGHTENING_MEAL(164), RECALL_INSCRIPTION(165), SUNRAY(166), DIVINE_SENSE(167), BLESS(168),
	//Cleric T3
	CLEANSE(169, 3), LIGHT_READING(170, 3),
	//Priest T3
	HOLY_LANCE(171, 3), HALLOWED_GROUND(172, 3), MNEMONIC_PRAYER(173, 3),
	//Paladin T3
	LAY_ON_HANDS(174, 3), AURA_OF_PROTECTION(175, 3), WALL_OF_LIGHT(176, 3),
	//Ascended Form T4
	DIVINE_INTERVENTION(177, 4), JUDGEMENT(178, 4), FLASH(179, 4),
	//Trinity T4
	BODY_FORM(180, 4), MIND_FORM(181, 4), SPIRIT_FORM(182, 4),
	//Power of Many T4
	BEAMING_RAY(183, 4), LIFE_LINK(184, 4), STASIS(185, 4),

	CORRUPTED_MEAL(224), OMINOUS_PREMONITION(225, 2, cursedWeapon(280)), CURSE_SPREAD(226), OMINOUS_AURA(227, 2, cursedGear(275)),
	WRATHFUL_MEAL(228), INQUISITIVE_WILL(229), MALICE_DISCHARGE(230, 2, cursedGear(273)), COUNTERFORCE(231), BLOODLETTING(232, 2, cursedGear(276)),
	BLADE_ADAPTATION(233, 3, evilSword(262)), MALICE_CHARGE(234, 3), MALICE_ABSORPTION(235, 3, cursedGear(262)), CURSE_RESONANCE(236, 3, cursedGear(274)), REFINED_MALICE(237, 3),
	CURSE_DETONATION(243, 4), CHAIN_OF_CONDEMNATION(244, 4), KARMA_TRANSFER(245, 4), GRUDGE_SMOKESCREEN(246, 4),
	DEBUFF_TRANSFER(247, 4), MALICE_EROSION(248, 4, evilSword(267)), CURSE_LIBERATION(249, 4, cursedGear(279)), FRUIT_OF_PAIN(250, 4),
	BLADES_GLUTTONY(238, 3, evilSword(263)), BLADE_TEMPERING(239, 3, evilSword(264)), BLADES_WRATH(240, 3, evilSword(266)), BLADES_WILL(241, 3, evilSword(265)), BLOOD_PACT(242, 3),
	ONENESS_WITH_BLADE(251, 4, evilSword(270)), FIENDISH_TEMPERING(252, 4, evilSword(277)), QUENCHING(253, 4, evilSword(268)), MARROW_PIERCING(254, 4),
	THIRST(255, 4), SOUL_HARVEST(256, 4), BLOOD_SCENT(257, 4, evilSword(269)), THRILL_OF_CARNAGE(258, 4),

	GEAR_ADAPTATION(288, 3), OVERFLOWING_STRENGTH(289, 3), BALANCED_ARMAMENT(290, 3), RESOLVE_CHARGE(291, 3), GEAR_RESONANCE(292, 3),
	SEAL_CYCLE(293, 3), SEAL_GROWTH(294, 3), BARRIER_RECOVERY(295, 3), BARRIER_RESONANCE(296, 3), SEALS_BLESSING(297, 3),
	WEAPON_APEX(298, 4), ENCHANTMENT_ECHO(299, 4), PIERCING_STRIKE(300, 4), WEAPON_FORGING(301, 4),
	ARMOR_APEX(302, 4), LAST_BULWARK(303, 4), IRON_STANDOFF(304, 4), RETALIATING_PLATING(305, 4),
	UNBREAKABLE_BARRIER(306, 4), DAMAGE_CAP(307, 4), PURIFYING_SEAL(308, 4), SEAL_INTEGRATION(309, 4),
	SHATTER_BLAST(310, 4), SHARD_PIERCING(311, 4), CONDENSATION(312, 4), SHARD_RECOVERY(313, 4),

	LONG_DARKNESS(352, 3), DARK_SPRINT(353, 3), NIGHT_SIGHT(354, 3), BLINDING_DARK(381, 3),
	SHARPENED_AMBUSH(355, 3), CHAIN_AMBUSH(356, 3), BLOODIED_HANDS(357, 3), TARGET_MARK(358, 3), VITAL_THROW(359, 3),
	PERFECT_CONCEALMENT(360, 4), LEFT_BEHIND(361, 4), HUNTING_DARKNESS(362, 4), INTO_SHADOW(363, 4),
	SMOKE_VEIL(382, 4), DOMAIN_OF_NIGHT(383, 4), CATCH_BREATH(384, 4), VEILED_STEP(385, 4),
	PIERCING_THRUST(364, 4), EXECUTION_STAB(365, 4), HIDDEN_BLADE(366, 4), REACHING_BLADE(367, 4),
	TWIN_THROW(368, 4), RETURN_THROW(369, 4), CAROM(370, 4),
	RAPID_THROW(371, 4),

	DEAD_FEAST(764), RELIC_READING(765), FAREWELL_TO_DEAD(766), EPITAPH(767),
	LIVING_MEAL(768), OBITUARY(769), EMBALMING(770), SEEPING_DEAD(771),
	TEMPERING_RITE(772, 3), SWIFT_CALL(773, 3), SACRIFICIAL_SHIELD(774, 3), RESTORED_POWER(775, 3),
	FLANKING_ATTACK(776, 3),
	THICKENING_BOOK(777, 3), SOUL_OFFERING(778, 3), WANDERING_SOUL(779, 3), PRICE_OF_THE_LIVING(780, 3),
	UNDERWORLD_TIDE(781, 3),
	LAYERED_GUARD(782, 4), ENDLESS_PROCESSION(783, 4), GRAVE_MARCH(784, 4), CORPSE_BOMB(785, 4),
	STITCHED_BODY(786, 4), HEAVY_GRIP(809, 4), HOOKED_HAND(788, 4), PATCHED_FLESH(789, 4),
	BECOMING_SPIRIT(790, 4), SOUL_SIGHT(791, 4), SOUL_FLAME(792, 4), TIE_TO_LIFE(793, 4),
	SOUL_LEVY(794, 4), DEATH_SENTENCE(795, 4), SOUL_PURGE(796, 4), SOUL_CLOAKING(797, 4),

	LUCKY_MEAL(416), HUNCH(417), BEGINNERS_LUCK(418), BY_A_HAIR(419),
	GAMBLERS_FEAST(420), LOSING_STREAK(421), PICK_UP_STAKES(422), READ_THE_TABLE(423),
	ROLL_THE_DICE(424, 3), BIG_PLAY(425, 3), JACKPOT(426, 3), BLOOD_STAKES(427, 3), ONE_MORE_ROUND(428, 3),
	BOLD_BET(434, 4), DOUBLE_OR_NOTHING(435, 4), FOLD(436, 4), LIFE_POLICY(437, 4),
	ROLL_TWICE(438, 4), NARROW_ESCAPE(439, 4), TWO_FOR_ONE(440, 4), LOTTERY_WIN(441, 4),
	CARD_UP_SLEEVE(429, 3), MARKED_CARDS(430, 3), SWITCHEROO(431, 3), BOTTOM_DEAL(432, 3), OMEN_CARD(433, 3),
	CREDIT(442, 4), DICE_MARKET(443, 4), DEPOSIT(444, 4), RENEGOTIATE(445, 4),
	FORGED_SEAL(446, 4), LOADED_DICE(447, 4), DOUBLE_LEDGER(448, 4), FAKE_DEATH_CERT(449, 4),

	HEROIC_ENERGY(26, 4), //icon()과 title()에 이 특성만의 처리가 있음
	RATSISTANCE(215, 4), RATLOMACY(216, 4), RATFORCEMENTS(217, 4);

	public static class ImprovisedProjectileCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return IMPROVISED_PROJECTILES.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	};
	public static class LethalMomentumTracker extends FlavourBuff{};
	public static class StrikingWaveTracker extends FlavourBuff{};
	public static class WandPreservationCounter extends CounterBuff{{revivePersists = true;}};
	public static class EmpoweredStrikeTracker extends FlavourBuff{
		//blast wave on-hit doesn't resolve instantly, so we delay detaching for it
		public boolean delayedDetach = false;
	};
	public static class ProtectiveShadowsTracker extends Buff {
		float barrierInc = 0.5f;

		@Override
		public boolean act() {
			//barrier every 2/1 turns, to a max of 3/5
			if (((Hero)target).hasTalent(Talent.PROTECTIVE_SHADOWS) && target.invisible > 0){
				Barrier barrier = Buff.affect(target, Barrier.class);
				if (barrier.shielding() < 1 + 2*((Hero)target).pointsInTalent(Talent.PROTECTIVE_SHADOWS)) {
					barrierInc += 0.5f * ((Hero) target).pointsInTalent(Talent.PROTECTIVE_SHADOWS);
				}
				if (barrierInc >= 1){
					barrierInc = 0;
					barrier.incShield(1);
				} else {
					barrier.incShield(0); //resets barrier decay
				}
			} else {
				detach();
			}
			spend( TICK );
			return true;
		}

		private static final String BARRIER_INC = "barrier_inc";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( BARRIER_INC, barrierInc);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			barrierInc = bundle.getFloat( BARRIER_INC );
		}
	}
	public static class BountyHunterTracker extends FlavourBuff{};
	public static class RejuvenatingStepsCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.35f, 0.15f); }
		public float iconFadePercent() { return GameMath.gate(0, visualcooldown() / (15 - 5*Dungeon.hero.pointsInTalent(REJUVENATING_STEPS)), 1); }
	};
	public static class RejuvenatingStepsFurrow extends CounterBuff{{revivePersists = true;}};
	public static class SeerShotCooldown extends FlavourBuff{
		public int icon() { return target.buff(RevealedArea.class) != null ? BuffIndicator.NONE : BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.7f, 0.4f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 20); }
	};
	public static class SpiritBladesTracker extends FlavourBuff{};
	public static class PatientStrikeTracker extends Buff {
		public int pos;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		@Override
		public boolean act() {
			if (pos != target.pos) {
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}
		private static final String POS = "pos";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(POS, pos);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			pos = bundle.getInt(POS);
		}
	};
	public static class AggressiveBarrierCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.35f, 0f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	};
	public static class LiquidAgilEVATracker extends FlavourBuff{
		{
			//detaches after hero acts, not after mobs act
			actPriority = HERO_PRIO+1;
		}
	};
	public static class LiquidAgilACCTracker extends FlavourBuff{
		public int uses;

		{ type = buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }

		private static final String USES = "uses";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(USES, uses);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			uses = bundle.getInt(USES);
		}
	};
	public static class LethalHasteCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.35f, 0f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 100); }
	};
	public static class SwiftEquipCooldown extends FlavourBuff{
		public boolean secondUse;
		public boolean hasSecondUse(){
			return secondUse;
		}

		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) {
			if (hasSecondUse()) icon.hardlight(0.85f, 0f, 1.0f);
			else                icon.hardlight(0.35f, 0f, 0.7f);
		}
		public float iconFadePercent() { return GameMath.gate(0, visualcooldown() / 20f, 1); }

		private static final String SECOND_USE = "second_use";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(SECOND_USE, secondUse);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			secondUse = bundle.getBoolean(SECOND_USE);
		}
	};
	public static class DeadlyFollowupTracker extends FlavourBuff{
		public int object;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		private static final String OBJECT    = "object";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(OBJECT, object);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			object = bundle.getInt(OBJECT);
		}
	}
	public static class PreciseAssaultTracker extends FlavourBuff{
		{ type = buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(1f, 1f, 0.0f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	};
	public static class VariedChargeTracker extends Buff{
		public Class weapon;

		private static final String WEAPON    = "weapon";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(WEAPON, weapon);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			weapon = bundle.getClass(WEAPON);
		}
	}
	public static class CombinedLethalityAbilityTracker extends FlavourBuff{
		public MeleeWeapon weapon;
	};
	public static class CombinedEnergyAbilityTracker extends FlavourBuff{
		public boolean monkAbilused = false;
		public boolean wepAbilUsed = false;

		private static final String MONK_ABIL_USED  = "monk_abil_used";
		private static final String WEP_ABIL_USED   = "wep_abil_used";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(MONK_ABIL_USED, monkAbilused);
			bundle.put(WEP_ABIL_USED, wepAbilUsed);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			monkAbilused = bundle.getBoolean(MONK_ABIL_USED);
			wepAbilUsed = bundle.getBoolean(WEP_ABIL_USED);
		}
	}
	public static class CounterAbilityTacker extends FlavourBuff{}
	public static class SatiatedSpellsTracker extends Buff{
		@Override
		public int icon() {
			return BuffIndicator.SPELL_FOOD;
		}
	}
	//used for metamorphed searing light
	public static class SearingLightCooldown extends FlavourBuff{
		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}
		public void tintIcon(Image icon) { icon.hardlight(0f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 20); }
	}

	int icon;
	int maxPoints;
	//겹친 아이콘의 아이콘 시트 칸 {배경, 그림, 배지}. 그림만 붉게 깜빡이고
	//배경과 배지는 가만히 있음. TalentIcon 참고. 일반 한 칸 아이콘이면 null
	int[] layers;

	// tiers 1/2/3/4 start at levels 2/7/13/21
	public static int[] tierLevelThresholds = new int[]{0, 2, 7, 13, 21, 31};

	Talent( int icon ){
		this(icon, 2);
	}

	Talent( int icon, int maxPoints ){
		this(icon, maxPoints, null);
	}

	Talent( int icon, int maxPoints, int[] layers ){
		this.icon = icon;
		this.maxPoints = maxPoints;
		this.layers = layers;
	}

	public int icon(){
		return icon( iconClass() );
	}

	public int icon( HeroClass cls ){
		if (hasAbominationForm() && GravekeeperTalents.abominationForm()){
			return abominationIcon();
		} else if (this == INQUISITIVE_WILL){
			switch (cls){
				case WARRIOR:
					return 314;
				case ROGUE:
					return 386;
				case GAMBLER:
					return 798;
				case GRAVEKEEPER:
					return 808;
				default:
					return icon;
			}
		} else if (this == HEROIC_ENERGY){
			if (Ratmogrify.useRatroicEnergy){
				return 218;
			}
			switch (cls){
				case WARRIOR: default:
					return 26;
				case MAGE:
					return 58;
				case ROGUE:
					return 90;
				case HUNTRESS:
					return 122;
				case DUELIST:
					return 154;
				case CLERIC:
					return 186;
			}
		} else {
			return icon;
		}
	}

	public static HeroClass iconClass(){
		return Dungeon.hero != null ? Dungeon.hero.heroClass : GamesInProgress.selectedClass;
	}

	public int[] layers(){
		return layers;
	}

	private static final EnumSet<Talent> BLANK_ICONS = EnumSet.noneOf( Talent.class );

	public boolean hasBlankIcon(){
		return BLANK_ICONS.contains( this );
	}

	private static final EnumMap<Talent, Integer> REVISIONS = new EnumMap<>( Talent.class );
	static {
		for (Talent talent : EnumSet.range( GEAR_ADAPTATION, SHARD_RECOVERY )){
			REVISIONS.put( talent, 2 );
		}
		for (Talent talent : new Talent[]{ GEAR_ADAPTATION, OVERFLOWING_STRENGTH,
				WEAPON_APEX, PIERCING_STRIKE, WEAPON_FORGING,
				ARMOR_APEX, LAST_BULWARK, RETALIATING_PLATING,
				SEAL_CYCLE, SEAL_GROWTH, SEALS_BLESSING,
				UNBREAKABLE_BARRIER, SEAL_INTEGRATION, CONDENSATION }){
			REVISIONS.put( talent, 3 );
		}
		for (Talent talent : new Talent[]{ BALANCED_ARMAMENT, GEAR_RESONANCE, ENCHANTMENT_ECHO, IRON_STANDOFF,
				BARRIER_RECOVERY, SHARD_PIERCING }){
			REVISIONS.put( talent, 4 );
		}
		for (Talent talent : EnumSet.range( LONG_DARKNESS, RAPID_THROW )){
			REVISIONS.put( talent, 5 );
		}
		for (Talent talent : new Talent[]{ LONG_DARKNESS, NIGHT_SIGHT, BLINDING_DARK, BLOODIED_HANDS, VITAL_THROW,
				PERFECT_CONCEALMENT, LEFT_BEHIND, HUNTING_DARKNESS, INTO_SHADOW, DOMAIN_OF_NIGHT,
				EXECUTION_STAB, REACHING_BLADE, TWIN_THROW, CAROM, RAPID_THROW }){
			REVISIONS.put( talent, 6 );
		}
		for (Talent talent : EnumSet.range( DEAD_FEAST, SOUL_CLOAKING )){
			REVISIONS.put( talent, 3 );
		}
	}

	public int revisions(){
		return REVISIONS.getOrDefault( this, 0 );
	}

	private static int noIcon(){
		return 0;
	}

	private static int[] evilSword( int badge ){
		return new int[]{260, 261, badge};
	}

	private static int[] cursedWeapon( int badge ){
		return new int[]{260, 281, badge};
	}

	private static int[] cursedGear( int badge ){
		return new int[]{260, 272, badge};
	}

	public int maxPoints(){
		return maxPoints;
	}

	public int abilityTier(){
		return maxPoints >= 4 ? 4 : maxPoints == 3 ? 3 : 1;
	}

	public String title(){
		return title(hasAbominationForm() && GravekeeperTalents.abominationForm());
	}

	public String title( boolean abomination ){
		if (this == HEROIC_ENERGY && Ratmogrify.useRatroicEnergy){
			return Messages.get(this, name() + ".rat_title");
		}
		return Messages.get(this, name() + (abomination ? ".abomination_title" : ".title"));
	}

	public final String desc(){
		return desc(hasAbominationForm() && GravekeeperTalents.abominationForm());
	}

	public final String desc( boolean abomination ){
		return GamblerTalents.withLoadedDice(this, Messages.get(this, name() + (abomination ? ".abomination_desc" : ".desc")));
	}

	//흉물을 부리게 되면(꿰어 맞춘 몸) 이름, 아이콘, 설명이 흉물용으로 바뀌는 묘지기 사역자 특성
	public boolean hasAbominationForm(){
		return this == SWIFT_CALL || this == SACRIFICIAL_SHIELD;
	}

	public int abominationIcon(){
		return this == SWIFT_CALL ? 787 : 810;
	}

	//배운 동안 늘 붙어 있어야 하는 버프. 부활하거나 금고, 투기장을 드나들면 버프가 모두 떨어지고
	//특성이 막힌 동안에는 스스로도 떨어지므로, 새로 만든 것도 여기에 적어 attachTrackers()가 다시 붙이게 함
	private static final Map<Talent, Class<? extends Buff>> TRACKERS = new EnumMap<>(Talent.class);
	static {
		TRACKERS.put(COUNTERFORCE, CounterforceTracker.class);
		TRACKERS.put(BLOOD_PACT, BloodPactTracker.class);
		TRACKERS.put(ONENESS_WITH_BLADE, OnenessTracker.class);
		TRACKERS.put(THRILL_OF_CARNAGE, ThrillOfCarnageTracker.class);
		TRACKERS.put(FRUIT_OF_PAIN, FruitOfPainTracker.class);
		TRACKERS.put(CURSE_SPREAD, CursedGearTracker.class);
		TRACKERS.put(MALICE_ABSORPTION, CursedGearTracker.class);
		TRACKERS.put(CURSE_RESONANCE, CursedGearTracker.class);
		TRACKERS.put(BARRIER_RESONANCE, ShieldEffectsTracker.class);
		TRACKERS.put(DAMAGE_CAP, ShieldEffectsTracker.class);
		TRACKERS.put(IRON_STANDOFF, IronStandoffTracker.class);
		TRACKERS.put(REACHING_BLADE, ReachingBladeTracker.class);
		TRACKERS.put(DARK_SPRINT, DarkSprintTracker.class);
		TRACKERS.put(INTO_SHADOW, IntoShadowTracker.class);
		TRACKERS.put(DOMAIN_OF_NIGHT, InSmokeTracker.class);
		TRACKERS.put(CATCH_BREATH, InSmokeTracker.class);
		TRACKERS.put(VEILED_STEP, InSmokeTracker.class);
		TRACKERS.put(SOUL_CLOAKING, SoulStacks.class);
		TRACKERS.put(SWIFT_CALL, SwiftCallTracker.class);
		TRACKERS.put(UNDERWORLD_TIDE, UnderworldTideTracker.class);
		TRACKERS.put(BIG_PLAY, GamblerTalents.BigPlay.class);
	}

	public static void attachTrackers( Hero hero ){
		for (Map.Entry<Talent, Class<? extends Buff>> tracker : TRACKERS.entrySet()){
			if (hero.hasTalent(tracker.getKey()) && hero.buff(tracker.getValue()) == null){
				Buff.affect(hero, tracker.getValue());
			}
		}
	}

	public static void onLevelEnter( Hero hero ){
		GamblerTalents.onLevelEnter(hero);
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		attachTrackers(hero);
		GravekeeperTalents.onTalentUpgraded(hero, talent);
		if (talent == VETERANS_INTUITION && hero.pointsInTalent(VETERANS_INTUITION) == 2){
			if (hero.belongings.armor() != null && !ShardOfOblivion.passiveIDDisabled())  {
				hero.belongings.armor.identify();
			}
		}
		if (talent == THIEFS_INTUITION && hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (hero.belongings.ring instanceof Ring && !ShardOfOblivion.passiveIDDisabled()) {
				hero.belongings.ring.identify();
			}
			if (hero.belongings.misc instanceof Ring && !ShardOfOblivion.passiveIDDisabled()) {
				hero.belongings.misc.identify();
			}
			for (Item item : Dungeon.hero.belongings){
				if (item instanceof Ring){
					((Ring) item).setKnown();
				}
			}
		}
		if (talent == THIEFS_INTUITION && hero.pointsInTalent(THIEFS_INTUITION) == 1){
			if (hero.belongings.ring instanceof Ring) hero.belongings.ring.setKnown();
			if (hero.belongings.misc instanceof Ring) ((Ring) hero.belongings.misc).setKnown();
		}
		if (talent == ADVENTURERS_INTUITION && hero.pointsInTalent(ADVENTURERS_INTUITION) == 2){
			if (hero.belongings.weapon() != null && !ShardOfOblivion.passiveIDDisabled()){
				hero.belongings.weapon().identify();
			}
		}

		if (talent == PROTECTIVE_SHADOWS && hero.invisible > 0){
			Buff.affect(hero, Talent.ProtectiveShadowsTracker.class);
		}

		if (talent == LIGHT_CLOAK && hero.heroClass == HeroClass.ROGUE){
			for (Item item : Dungeon.hero.belongings.backpack){
				if (item instanceof CloakOfShadows){
					if (!hero.belongings.lostInventory() || item.keptThroughLostInventory()) {
						((CloakOfShadows) item).activate(Dungeon.hero);
					}
				}
			}
		}

		if (talent == HEIGHTENED_SENSES || talent == FARSIGHT || talent == DIVINE_SENSE){
			Dungeon.observe();
		}

		if (talent == TWIN_UPGRADES || talent == DESPERATE_POWER
				|| talent == STRONGMAN || talent == DURABLE_PROJECTILES
				|| talent == BLADE_ADAPTATION
				|| talent == GEAR_ADAPTATION || talent == OVERFLOWING_STRENGTH || talent == BALANCED_ARMAMENT
				|| talent == WEAPON_APEX || talent == WEAPON_FORGING || talent == ARMOR_APEX
				|| talent == SEAL_INTEGRATION){
			Item.updateQuickslot();
		}

		if (talent == UNENCUMBERED_SPIRIT && hero.pointsInTalent(talent) == 3){
			Item toGive = new ClothArmor().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
			toGive = new Gloves().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
		}

		if (talent == LIGHT_READING && hero.heroClass == HeroClass.CLERIC){
			for (Item item : Dungeon.hero.belongings.backpack){
				if (item instanceof HolyTome){
					if (!hero.belongings.lostInventory() || item.keptThroughLostInventory()) {
						((HolyTome) item).activate(Dungeon.hero);
					}
				}
			}
		}

		//if we happen to have spirit form applied with a ring of might
		if (talent == SPIRIT_FORM){
			Dungeon.hero.updateHT(false);
		}

		if (talent == INQUISITIVE_WILL){
			Item toGive = hero.pointsInTalent(INQUISITIVE_WILL) == 1
					? new ScrollOfIdentify().identify()
					: new ScrollOfDivination().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
		}
	}

	public static class CachedRationsDropped extends CounterBuff{{revivePersists = true;}};
	public static class NatureBerriesDropped extends CounterBuff{{revivePersists = true;}};
	public static class CorruptedMealDropped extends CounterBuff{{revivePersists = true;}};

	public static class MaliceDischargeCooldown extends FlavourBuff{
		public static final float COOLDOWN = 300f;

		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return MALICE_DISCHARGE.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / COOLDOWN); }
	};

	public static float chainOfCondemnationDuration(int rank){
		return rank >= 3 ? 10f : 5f;
	}

	public static float chainOfCondemnationShare(int rank){
		switch (rank){
			case 2: case 3: return 0.1f;
			case 4:         return 0.15f;
			default:        return 0.05f;
		}
	}

	//사슬로 넘어가는 피해의 출처. 마법 피해로 치되 처치는 영웅의 것이다(Char.dealtBy)
	public static class ChainOfCondemnationDamage {}

	public static class ChainOfCondemnationTracker extends FlavourBuff{
		public int object;
	};

	//지금 사슬에 묶인 대상에 보이는 표식. 위 ChainOfCondemnationTracker와 같이 적용/갱신함.
	//겉보기용일 뿐이고 Hero.damage()는 트래커만 읽음
	public static class ChainOfCondemnationMark extends FlavourBuff{
		{ type = buffType.NEGATIVE; }

		public int icon() { return BuffIndicator.TARGETED; }
		@Override
		public int talentIcon() { return CHAIN_OF_CONDEMNATION.icon(); }
		//노란 칸에 붉은 표시인 아이콘이라 곱하기만 하면 둘이 같은 색이 되므로 마법 색을 섞음
		public float iconFadePercent() { return Math.max(0, visualcooldown() / chainOfCondemnationDuration(
				Math.max(1, Dungeon.hero.pointsInTalent(CHAIN_OF_CONDEMNATION)))); }
	};

	public static class GrudgeSmokescreenCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return GRUDGE_SMOKESCREEN.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 200); }
	};

	public static class BladesWrathExtraAttack extends Buff{
		public int object;
	};
	public static class BladesWrathReservedAttack extends Buff{
		public int object;
	};

	public static class BladesWillCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return BLADES_WILL.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 200); }
	};
	public static class BladesWillRiposte extends Buff{
		{ actPriority = VFX_PRIO; }

		public Char enemy;

		@Override
		public boolean act() {
			if (enemy != null && enemy.isAlive() && target.isAlive()){
				final Char riposteTarget = enemy;
				target.sprite.attack(riposteTarget.pos, new Callback() {
					@Override
					public void call() {
						((Hero)target).attack(riposteTarget);
						next();
					}
				});
				detach();
				return false;
			} else {
				detach();
				return true;
			}
		}
	};

	public static class QuenchingStacks extends Buff{
		{ revivePersists = true; }

		public int stacks = 0;

		public static final int MAX_STACKS = 100;

		public void add(int amt){
			stacks = Math.min(MAX_STACKS, stacks + amt);
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public int talentIcon() { return QUENCHING.icon(); }

		@Override
		public String iconTextDisplay() {
			return Integer.toString(stacks);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", stacks, MAX_STACKS,
					Messages.decimalFormat("#.#", EvilSword.quenchingBonus((Hero) target) * 100));
		}

		private static final String STACKS = "stacks";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( STACKS, stacks );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stacks = bundle.getInt( STACKS );
		}
	}

	public static class SoulHarvestStacks extends Buff{
		{ revivePersists = true; }

		public int stacks = 0;

		public static final int MAX_STACKS = 200;

		public void add(int amt){
			stacks = Math.min(MAX_STACKS, stacks + amt);
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public int talentIcon() { return SOUL_HARVEST.icon(); }

		@Override
		public String iconTextDisplay() {
			return Integer.toString(stacks);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", stacks, MAX_STACKS,
					Messages.decimalFormat("#.#", EvilSword.soulHarvestBonus((Hero) target) * 100));
		}

		private static final String STACKS = "stacks";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( STACKS, stacks );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stacks = bundle.getInt( STACKS );
		}
	}

	public static class CounterforceTracker extends Buff{
		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (!hero.hasTalent(COUNTERFORCE)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() {
			return ((Hero) target).debuffCount() > 0 ? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}
		@Override
		public int talentIcon() { return COUNTERFORCE.icon(); }

		@Override
		public String iconTextDisplay() {
			int pct = 5 * ((Hero) target).pointsInTalent(COUNTERFORCE);
			return "+" + pct + "%";
		}
	}

	public static class BloodPactTracker extends Buff{
		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (!hero.hasTalent(BLOOD_PACT)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public int talentIcon() { return BLOOD_PACT.icon(); }

		@Override
		public String iconTextDisplay() {
			int pct = bonusPercent();
			return (pct >= 0 ? "+" : "") + pct + "%";
		}

		private int bonusPercent() {
			return Math.round(EvilSword.bloodPactBonus((Hero) target) * 100);
		}

		@Override
		public String desc() {
			int pct = bonusPercent();
			return Messages.get(this, pct > 0 ? "desc" : "desc_none", pct);
		}
	}

	public static class OnenessTracker extends Buff{
		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (!hero.hasTalent(ONENESS_WITH_BLADE)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public int talentIcon() { return ONENESS_WITH_BLADE.icon(); }

		@Override
		public String iconTextDisplay() {
			int pct = bonusPercent();
			return (pct >= 0 ? "+" : "") + pct + "%";
		}

		private int bonusPercent() {
			return Math.round(EvilSword.onenessBonus((Hero) target) * 100);
		}

		@Override
		public String desc() {
			int pct = bonusPercent();
			return Messages.get(this, pct > 0 ? "desc" : "desc_none", pct);
		}
	}

	public static class ThrillOfCarnageTracker extends Buff{
		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (!hero.hasTalent(THRILL_OF_CARNAGE)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() {
			return EvilSword.thrillOfCarnageBonus((Hero) target) > 0 ? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}
		@Override
		public int talentIcon() { return THRILL_OF_CARNAGE.icon(); }

		@Override
		public String iconTextDisplay() {
			return "+" + bonusPercent() + "%";
		}

		private int bonusPercent() {
			return Math.round(EvilSword.thrillOfCarnageBonus((Hero) target) * 100);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", bonusPercent());
		}
	}

	public static class DebuffTransferCooldown extends FlavourBuff{
		public static final float COOLDOWN = 100f;

		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return DEBUFF_TRANSFER.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / COOLDOWN); }
	};

	public static class FruitOfPainTracker extends Buff{
		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (hero.hasTalent(FRUIT_OF_PAIN)){
				int debuffs = hero.debuffCount();
				if (debuffs > 0){
					int rank = hero.pointsInTalent(FRUIT_OF_PAIN);
					int gain, cap;
					switch (rank){
						case 2:  gain = Random.IntRange(0, 1); cap = 15; break;
						case 3:  gain = 1;                     cap = 15; break;
						case 4:  gain = 1;                     cap = 20; break;
						default: gain = Random.IntRange(0, 1); cap = 10; break;
					}
					Barrier b = Buff.affect(hero, Barrier.class);
					b.setShield(Math.min(b.shielding() + gain, cap));
				}
			}
			spend(TICK);
			return true;
		}
	}

	public static class MaliceCharge extends Buff{
		{ type = buffType.POSITIVE; }

		public int charge = 0;

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public int talentIcon() { return MALICE_CHARGE.icon(); }

		@Override
		public String iconTextDisplay() {
			return Integer.toString(charge);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", charge);
		}

		@Override
		public float iconFadePercent() {
			return charge / 100f;
		}

		private static final String CHARGE = "charge";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( CHARGE, charge );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			charge = bundle.getInt( CHARGE );
		}
	}

	public static class ResolveCharge extends Buff{
		{ type = buffType.POSITIVE; }

		public int charge = 0;

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public int talentIcon() { return RESOLVE_CHARGE.icon(); }

		@Override
		public String iconTextDisplay() {
			return Integer.toString(charge);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", charge);
		}

		@Override
		public float iconFadePercent() {
			return charge / 100f;
		}

		private static final String CHARGE = "charge";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( CHARGE, charge );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			charge = bundle.getInt( CHARGE );
		}
	}

	public static class SealGrowthStacks extends Buff{
		{
			revivePersists = true;
			affectsGearStats = true;
		}

		public int stacks = 0;

		public static final int MAX_STACKS_PER_RANK = 50;

		public void add(int amt){
			stacks = Math.min(MAX_STACKS_PER_RANK * ((Hero) target).pointsInTalent(SEAL_GROWTH), stacks + amt);
		}

		public int bonus(){
			return stacks / 10;
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public int talentIcon() { return SEAL_GROWTH.icon(); }
		@Override
		public boolean greyTalentIcon() { return appliedBonus() >= WarriorTalents.sealGrowthCap((Hero) target); }

		public int appliedBonus(){
			return Math.min(bonus(), WarriorTalents.sealGrowthCap((Hero) target));
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(stacks);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", stacks, MAX_STACKS_PER_RANK * ((Hero) target).pointsInTalent(SEAL_GROWTH),
					appliedBonus(), WarriorTalents.sealGrowthCap((Hero) target));
		}

		private static final String STACKS = "stacks";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( STACKS, stacks );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stacks = bundle.getInt( STACKS );
		}
	}

	public static class SealsBlessingBuff extends FlavourBuff{
		{ type = buffType.POSITIVE; }

		@Override
		public int icon() { return BuffIndicator.ARMOR; }
		@Override
		public int talentIcon() { return SEALS_BLESSING.icon(); }
		@Override
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		@Override
		public String iconTextDisplay() { return "+" + WarriorTalents.sealsBlessingArmor((Hero) target); }
		@Override
		public String desc() {
			return Messages.get(this, "desc", WarriorTalents.sealsBlessingArmor((Hero) target), dispTurns());
		}
	}

	public static class LastBulwarkCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return LAST_BULWARK.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() {
			return Math.max(0, visualcooldown() / WarriorTalents.lastBulwarkCooldown(Dungeon.hero.pointsInTalent(LAST_BULWARK)));
		}
	};

	public static class LastBulwarkBarrier extends Barrier {
		@Override
		public int talentIcon() { return LAST_BULWARK.icon(); }
	}

	public static class IronStandoffTracker extends Buff{
		@Override
		public boolean act() {
			if (!((Hero) target).hasTalent(IRON_STANDOFF)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() {
			return WarriorTalents.ironStandoffArmor((Hero) target) > 0 ? BuffIndicator.ARMOR : BuffIndicator.NONE;
		}
		@Override
		public int talentIcon() { return IRON_STANDOFF.icon(); }

		@Override
		public String iconTextDisplay() {
			int armor = WarriorTalents.ironStandoffArmor((Hero) target);
			return armor > 0 ? "+" + armor : "";
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", WarriorTalents.ironStandoffArmor((Hero) target));
		}
	}

	public static class SealCooldownTracker extends Buff{
		private BrokenSeal.WarriorShield seal(){
			return target.buff(BrokenSeal.WarriorShield.class);
		}

		private boolean visible(){
			BrokenSeal.WarriorShield seal = seal();
			return seal != null && seal.cooldownLeft() != 0;
		}

		@Override
		public boolean act() {
			if (seal() == null){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() {
			return visible() ? BuffIndicator.TIME : BuffIndicator.NONE;
		}
		@Override
		public int talentIcon() { return ClassHudIcons.SEAL_COOLDOWN; }
		@Override
		public boolean greyTalentIcon() { return true; }

		@Override
		public String iconTextDisplay() {
			return visible() ? Integer.toString(seal().cooldownLeft()) : "";
		}

		@Override
		public float iconFadePercent() {
			if (!visible()) return 0;
			int left = seal().cooldownLeft();
			return left > 0
					? Math.max(0, left / (float) WarriorTalents.sealCooldownStart(target))
					: Math.max(0, (BrokenSeal.WarriorShield.COOLDOWN_BASE + left) / (float) BrokenSeal.WarriorShield.COOLDOWN_BASE);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", visible() ? seal().cooldownLeft() : 0);
		}
	}

	public static class ShieldEffectsTracker extends Buff{
		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (!hero.hasTalent(BARRIER_RESONANCE) && !hero.hasTalent(DAMAGE_CAP)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		private int resonancePct(){
			return Math.round(WarriorTalents.barrierResonanceBonus((Hero) target) * 100);
		}

		private int capLimit(){
			return WarriorTalents.damageCapLimit((Hero) target);
		}

		@Override
		public int icon() {
			return resonancePct() > 0 || capLimit() > 0 ? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}
		@Override
		public int talentIcon() { return ClassHudIcons.SHIELD_EFFECTS; }

		@Override
		public String iconTextDisplay() {
			if (resonancePct() > 0) return "+" + resonancePct() + "%";
			return capLimit() > 0 ? Integer.toString(capLimit()) : "";
		}

		@Override
		public String desc() {
			ArrayList<String> lines = new ArrayList<>();
			if (resonancePct() > 0) lines.add(Messages.get(this, "desc_resonance", resonancePct()));
			if (capLimit() > 0)     lines.add(Messages.get(this, "desc_cap", capLimit()));
			return String.join("\n\n", lines);
		}
	}

	public static class CursedGearTracker extends Buff{
		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (!hero.hasTalent(CURSE_SPREAD) && !hero.hasTalent(MALICE_ABSORPTION) && !hero.hasTalent(CURSE_RESONANCE)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		private static String flat(float bonus){
			return "+" + (bonus == (int) bonus ? Integer.toString((int) bonus) : Float.toString(bonus));
		}

		private int resonancePct(){
			return Math.round(EvilSword.curseResonanceBonus((Hero) target) * 100);
		}

		@Override
		public int icon() {
			Hero hero = (Hero) target;
			return hero.hasTalent(CURSE_SPREAD) || hero.hasTalent(MALICE_ABSORPTION) || resonancePct() > 0
					? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}
		@Override
		public int talentIcon() { return ClassHudIcons.CURSED_GEAR; }

		@Override
		public String iconTextDisplay() {
			Hero hero = (Hero) target;
			if (hero.hasTalent(CURSE_SPREAD))      return "+" + EvilSword.curseSpreadBonus(hero);
			if (hero.hasTalent(MALICE_ABSORPTION)) return flat(EvilSword.maliceAbsorptionBonus(hero));
			return resonancePct() > 0 ? "+" + resonancePct() + "%" : "";
		}

		@Override
		public String desc() {
			Hero hero = (Hero) target;
			ArrayList<String> lines = new ArrayList<>();
			if (hero.hasTalent(CURSE_SPREAD))      lines.add(Messages.get(this, "desc_spread", "+" + EvilSword.curseSpreadBonus(hero)));
			if (hero.hasTalent(MALICE_ABSORPTION)) lines.add(Messages.get(this, "desc_absorption", flat(EvilSword.maliceAbsorptionBonus(hero))));
			if (resonancePct() > 0)                lines.add(Messages.get(this, "desc_resonance", resonancePct()));
			return String.join("\n\n", lines);
		}
	}

	//CHAIN_AMBUSH: 다음 공격이 기습으로 쳐짐. RogueTalents.chainAmbushActive() 참고.
	//그 공격을 할 때까지 유지되고, 'fresh'는 이 버프를 시작한 공격이 바로 소모하지 못하게 함
	public static class ChainAmbushTracker extends FlavourBuff{
		{ type = buffType.POSITIVE; }

		public boolean fresh = false;

		@Override
		public int icon() { return BuffIndicator.WEAPON; }
		@Override
		public int talentIcon() { return CHAIN_AMBUSH.icon(); }

		private static final String FRESH = "fresh";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( FRESH, fresh );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			fresh = bundle.getBoolean( FRESH );
		}
	}

	public static class TargetMark extends FlavourBuff{
		{ type = buffType.NEGATIVE; }

		@Override
		public int icon() { return BuffIndicator.MARK; }
		@Override
		public int talentIcon() { return TARGET_MARK.icon(); }
		@Override
		public String desc() {
			return Messages.get(this, "desc", Math.round(RogueTalents.targetMarkBonus(Dungeon.hero) * 100), dispTurns());
		}
	}

	public static class HuntingDarknessTracker extends Buff{
		{ type = buffType.POSITIVE; }

		@Override
		public int icon() { return BuffIndicator.INVISIBLE; }
		@Override
		public int talentIcon() { return HUNTING_DARKNESS.icon(); }
		@Override
		public String iconTextDisplay() { return "-" + Math.round(RogueTalents.huntingDarknessSlowing((Hero) target) * 100) + "%"; }
		@Override
		public String desc() {
			return Messages.get(this, "desc", Math.round(RogueTalents.huntingDarknessSlowing((Hero) target) * 100));
		}

		@Override
		public boolean act() {
			if (target.invisible <= 0 || !((Hero) target).hasTalent(HUNTING_DARKNESS)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}
	}

	public static class ReachingBladeTracker extends Buff{
		public int turns = 0;
		public boolean skipTick = false;

		private boolean shown(){
			return target.invisible > 0 && ((Hero) target).hasTalent(REACHING_BLADE);
		}

		@Override
		public int icon() { return shown() ? BuffIndicator.TARGETED : BuffIndicator.NONE; }
		@Override
		public int talentIcon() { return REACHING_BLADE.icon(); }
		@Override
		public boolean greyTalentIcon() { return RogueTalents.reachingBladeTurnsLeft((Hero) target) > 0; }
		@Override
		public String iconTextDisplay() {
			int left = RogueTalents.reachingBladeTurnsLeft((Hero) target);
			return left > 0 ? Integer.toString(left) : "";
		}
		@Override
		public String desc() {
			int left = RogueTalents.reachingBladeTurnsLeft((Hero) target);
			return left > 0 ? Messages.get(this, "desc", left) : Messages.get(this, "desc_active");
		}

		@Override
		public boolean act() {
			if (!((Hero) target).hasTalent(REACHING_BLADE)){
				detach();
				return true;
			}
			if (target.invisible <= 0){
				turns = 0;
				skipTick = false;
			} else if (skipTick){
				skipTick = false;
			} else {
				turns++;
			}
			spend(TICK);
			return true;
		}

		private static final String TURNS = "turns";
		private static final String SKIP_TICK = "skip_tick";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( TURNS, turns );
			bundle.put( SKIP_TICK, skipTick );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			turns = bundle.getInt( TURNS );
			skipTick = bundle.getBoolean( SKIP_TICK );
		}
	}

	public static class PerfectConcealmentCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return PERFECT_CONCEALMENT.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / RogueTalents.perfectConcealmentCooldown((Hero) target)); }
	}

	public static class LeftBehindCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return LEFT_BEHIND.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / RogueTalents.leftBehindCooldown((Hero) target)); }
	}

	public static class HiddenBladeCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return HIDDEN_BLADE.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / RogueTalents.hiddenBladeCooldown((Hero) target)); }
	}

	public static class DarkSprintTracker extends Buff{
		@Override
		public boolean act() {
			if (!((Hero) target).hasTalent(DARK_SPRINT)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() { return RogueTalents.darkSprintBonus((Hero) target) > 0f ? BuffIndicator.HASTE : BuffIndicator.NONE; }
		@Override
		public int talentIcon() { return DARK_SPRINT.icon(); }
		@Override
		public String iconTextDisplay() { return "+" + Math.round(RogueTalents.darkSprintBonus((Hero) target) * 100) + "%"; }
		@Override
		public String desc() { return Messages.get(this, "desc", Math.round(RogueTalents.darkSprintBonus((Hero) target) * 100)); }
	}

	public static class IntoShadowTracker extends Buff{
		@Override
		public boolean act() {
			if (!((Hero) target).hasTalent(INTO_SHADOW)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		private float slowing(){
			return target.invisible > 0 ? RogueTalents.intoShadowSlowing((Hero) target) : 0f;
		}

		@Override
		public int icon() { return slowing() > 0f ? BuffIndicator.SHADOWS : BuffIndicator.NONE; }
		@Override
		public int talentIcon() { return INTO_SHADOW.icon(); }
		@Override
		public String iconTextDisplay() { return slowing() >= 1f ? "" : "-" + Math.round(slowing() * 100) + "%"; }
		@Override
		public String desc() { return Messages.get(this, "desc", Math.round(slowing() * 100)); }
	}

	public static class InSmokeTracker extends Buff{
		private int turns = 0;

		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			if (!hero.hasTalent(DOMAIN_OF_NIGHT) && !hero.hasTalent(CATCH_BREATH) && !hero.hasTalent(VEILED_STEP)){
				detach();
				return true;
			}

			int interval = RogueTalents.catchBreathInterval(hero);
			if (interval > 0 && RogueTalents.inSmoke(hero)){
				turns++;
				if (turns >= interval){
					turns = 0;
					if (hero.HP < hero.HT){
						hero.HP++;
						hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, "1", FloatingText.HEALING);
					}
				}
			} else {
				turns = 0;
			}
			spend(TICK);
			return true;
		}

		private static final String TURNS = "turns";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( TURNS, turns );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			turns = bundle.getInt( TURNS );
		}

		private boolean active(){
			Hero hero = (Hero) target;
			return RogueTalents.domainOfNightBonus(hero) > 0f || RogueTalents.veiledStepChance(hero) > 0f
					|| (RogueTalents.catchBreathInterval(hero) > 0 && RogueTalents.inSmoke(hero));
		}

		@Override
		public int icon() { return active() ? BuffIndicator.SHADOWS : BuffIndicator.NONE; }
		@Override
		public int talentIcon() { return SMOKE_VEIL.icon(); }
		@Override
		public String desc() {
			Hero hero = (Hero) target;
			String desc = Messages.get(this, "desc");
			int speed = Math.round(RogueTalents.domainOfNightBonus(hero) * 100);
			int trap = Math.round(RogueTalents.veiledStepChance(hero) * 100);
			int heal = RogueTalents.catchBreathInterval(hero);
			if (heal > 0)  desc += "\n\n" + Messages.get(this, "desc_heal", heal);
			if (heal > 1 && RogueTalents.inSmoke(hero)) desc += " " + Messages.get(this, "desc_heal_left", heal - turns);
			if (speed > 0) desc += "\n\n" + Messages.get(this, "desc_speed", speed);
			if (trap > 0)  desc += "\n\n" + Messages.get(this, "desc_trap", trap);
			return desc;
		}
	}

	public static void onEnemyKilled( Hero hero, Mob mob ){
		RogueTalents.onEnemyKilled(hero, mob);
		GravekeeperTalents.onEnemyKilled(hero, mob);
		GamblerTalents.onEnemyKilled(hero, mob);
		if (hero.hasTalent(SEAL_CYCLE)){
			BrokenSeal.WarriorShield seal = hero.buff(BrokenSeal.WarriorShield.class);
			if (seal != null) seal.reduceCooldownTurns(1);
		}
		if (hero.hasTalent(SEAL_GROWTH) && mob.countsForTalentStacks()){
			Buff.affect(hero, SealGrowthStacks.class).add(mob.talentStackValue());
		}
	}

	public static void onFoodEaten( Hero hero, float foodVal, Item foodSource ){
		GravekeeperTalents.onFoodEaten(hero);
		GamblerTalents.onFoodEaten(hero);
		if (hero.hasTalent(HEARTY_MEAL)){
			//체력이 33% 아래일 때 4/6 회복 (약간 올림 처리)
			if (hero.HP/(float)hero.HT < 0.334f) {
				int healing = 2 + 2 * hero.pointsInTalent(HEARTY_MEAL);
				hero.HP = Math.min(hero.HP + healing, hero.HT);
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healing), FloatingText.HEALING);

			}
		}
		if (hero.hasTalent(IRON_STOMACH)){
			if (hero.cooldown() > 0) {
				Buff.affect(hero, WarriorFoodImmunity.class, hero.cooldown());
			}
		}
		if (hero.hasTalent(EMPOWERING_MEAL)){
			//2/3 bonus wand damage for next 3 zaps
			Buff.affect( hero, WandEmpower.class).set(1 + hero.pointsInTalent(EMPOWERING_MEAL), 3);
			ScrollOfRecharging.charge( hero );
		}
		int wandChargeTurns = 0;
		if (hero.hasTalent(ENERGIZING_MEAL)){
			//5/8 turns of recharging
			wandChargeTurns += 2 + 3*hero.pointsInTalent(ENERGIZING_MEAL);
		}
		int artifactChargeTurns = 0;
		if (hero.hasTalent(MYSTICAL_MEAL)){
			//3/5 turns of recharging
			artifactChargeTurns += 1 + 2*hero.pointsInTalent(MYSTICAL_MEAL);
		}
		if (hero.hasTalent(INVIGORATING_MEAL)){
			//effectively 1/2 turns of haste
			Buff.prolong( hero, Haste.class, 0.67f+hero.pointsInTalent(INVIGORATING_MEAL));
		}
		if (hero.hasTalent(STRENGTHENING_MEAL)){
			//3 bonus physical damage for next 2/3 attacks
			Buff.affect( hero, PhysicalEmpower.class).set(3, 1 + hero.pointsInTalent(STRENGTHENING_MEAL));
		}
		if (hero.hasTalent(WRATHFUL_MEAL)){
			Buff.affect( hero, WrathfulMealTracker.class).set(hero.pointsInTalent(WRATHFUL_MEAL));
		}
		if (hero.hasTalent(FOCUSED_MEAL)){
			if (hero.heroClass == HeroClass.DUELIST){
				//0.67/1 charge for the duelist
				Buff.affect( hero, MeleeWeapon.Charger.class ).gainCharge((hero.pointsInTalent(FOCUSED_MEAL)+1)/3f);
				ScrollOfRecharging.charge( hero );
			} else {
				// lvl/3 / lvl/2 bonus dmg on next hit for other classes
				Buff.affect( hero, PhysicalEmpower.class).set(Math.round(hero.lvl / (4f - hero.pointsInTalent(FOCUSED_MEAL))), 1);
			}
		}
		if (hero.hasTalent(SATIATED_SPELLS)){
			if (hero.heroClass == HeroClass.CLERIC) {
				Buff.affect(hero, SatiatedSpellsTracker.class);
			} else {
				//3/5 shielding, delayed up to 10 turns
				int amount = 1 + 2*hero.pointsInTalent(SATIATED_SPELLS);
				Barrier b = Buff.affect(hero, Barrier.class);
				if (b.shielding() <= amount){
					b.setShield(amount);
					b.delay(Math.max(10-b.cooldown(), 0));
				}
			}
		}
		if (hero.hasTalent(ENLIGHTENING_MEAL)){
			if (hero.heroClass == HeroClass.CLERIC) {
				HolyTome tome = hero.belongings.getItem(HolyTome.class);
				if (tome != null) {
					// 2/3 of a charge at +1, 1 full charge at +2
					tome.directCharge( (1+hero.pointsInTalent(ENLIGHTENING_MEAL))/3f );
					ScrollOfRecharging.charge(hero);
				}
			} else {
				//2/3 turns of recharging, both kinds
				wandChargeTurns += 1 + hero.pointsInTalent(ENLIGHTENING_MEAL);
				artifactChargeTurns += 1 + hero.pointsInTalent(ENLIGHTENING_MEAL);
			}
		}

		//we process these at the end as they can stack together from some talents
		if (wandChargeTurns > 0){
			Buff.prolong( hero, Recharging.class, wandChargeTurns );
			ScrollOfRecharging.charge( hero );
			SpellSprite.show(hero, SpellSprite.CHARGE);
		}
		if (artifactChargeTurns > 0){
			ArtifactRecharge buff = Buff.affect( hero, ArtifactRecharge.class);
			if (buff.left() < artifactChargeTurns){
				buff.set(artifactChargeTurns).ignoreHornOfPlenty = foodSource instanceof HornOfPlenty;
			}
			ScrollOfRecharging.charge( hero );
			SpellSprite.show(hero, SpellSprite.CHARGE, 0, 1, 1);
		}
	}

	public static class WarriorFoodImmunity extends FlavourBuff{
		{ actPriority = HERO_PRIO+1; }
	}

	public static class WrathfulMealTracker extends Buff{
		{ type = buffType.POSITIVE; }

		public int left;

		public void set(int hits){
			left = Math.max(left, hits);
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public int talentIcon() { return WRATHFUL_MEAL.icon(); }

		@Override
		public String iconTextDisplay() {
			return Integer.toString(left);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", left);
		}

		private static final String LEFT = "left";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( LEFT, left );
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			left = bundle.getInt( LEFT );
		}
	}

	public static float itemIDSpeedFactor( Hero hero, Item item ){
		float factor = 1f;

		// Affected by both Warrior(1.75x/2.5x) and Duelist(2.5x/inst.) talents
		if (item instanceof MeleeWeapon){
			factor *= 1f + 1.5f*hero.pointsInTalent(ADVENTURERS_INTUITION); //instant at +2 (see onItemEquipped)
			factor *= 1f + 0.75f*hero.pointsInTalent(VETERANS_INTUITION);
		}
		// Affected by both Warrior(2.5x/inst.) and Duelist(1.75x/2.5x) talents
		if (item instanceof Armor){
			factor *= 1f + 0.75f*hero.pointsInTalent(ADVENTURERS_INTUITION);
			factor *= 1f + 1.5f*hero.pointsInTalent(VETERANS_INTUITION);
		}
		// 3x/instant for Mage (see Wand.wandUsed())
		if (item instanceof Wand){
			factor *= 1f + 2.0f*hero.pointsInTalent(SCHOLARS_INTUITION);
		}
		// 3x/instant speed with Huntress talent (see MissileWeapon.proc)
		if (item instanceof MissileWeapon){
			factor *= 1f + 2.0f*hero.pointsInTalent(SURVIVALISTS_INTUITION);
		}
		// 2x/instant for Rogue (see onItemEqupped), also id's type on equip/on pickup
		if (item instanceof Ring){
			factor *= 1f + hero.pointsInTalent(THIEFS_INTUITION);
		}
		return factor;
	}

	public static void onPotionUsed( Hero hero, int cell, float factor ){
		if (hero.hasTalent(LIQUID_WILLPOWER)){
			// 6.5/10% of max HP
			int shieldToGive = Math.round( factor * hero.HT * (0.030f + 0.035f*hero.pointsInTalent(LIQUID_WILLPOWER)));
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);
			Buff.affect(hero, Barrier.class).setShield(shieldToGive);
		}
		if (hero.hasTalent(LIQUID_NATURE)){
			ArrayList<Integer> grassCells = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS9){
				grassCells.add(cell+i);
			}
			Random.shuffle(grassCells);
			for (int grassCell : grassCells){
				Char ch = Actor.findChar(grassCell);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY){
					//1/2 turns of roots
					Buff.affect(ch, Roots.class, factor * hero.pointsInTalent(LIQUID_NATURE));
				}
				if (Dungeon.level.map[grassCell] == Terrain.EMPTY ||
						Dungeon.level.map[grassCell] == Terrain.EMBERS ||
						Dungeon.level.map[grassCell] == Terrain.EMPTY_DECO){
					Level.set(grassCell, Terrain.GRASS);
					GameScene.updateMap(grassCell);
				}
				CellEmitter.get(grassCell).burst(LeafParticle.LEVEL_SPECIFIC, 4);
			}
			// 4/6 cells total
			int totalGrassCells = (int) (factor * (2 + 2 * hero.pointsInTalent(LIQUID_NATURE)));
			while (grassCells.size() > totalGrassCells){
				grassCells.remove(0);
			}
			for (int grassCell : grassCells){
				int t = Dungeon.level.map[grassCell];
				if ((t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS
						|| t == Terrain.GRASS || t == Terrain.FURROWED_GRASS)
						&& Dungeon.level.plants.get(grassCell) == null){
					Level.set(grassCell, Terrain.HIGH_GRASS);
					GameScene.updateMap(grassCell);
				}
			}
			Dungeon.observe();
		}
		if (hero.hasTalent(LIQUID_AGILITY)){
			Buff.prolong(hero, LiquidAgilEVATracker.class, hero.cooldown() + Math.max(0, factor-1));
			if (factor >= 0.5f){
				Buff.prolong(hero, LiquidAgilACCTracker.class, 5f).uses = Math.round(factor);
			}
		}
	}

	public static void onScrollUsed( Hero hero, int pos, float factor, Class<?extends Item> cls ){
		if (hero.hasTalent(INSCRIBED_POWER)){
			// 2/3 empowered wand zaps
			Buff.affect(hero, ScrollEmpower.class).reset((int) (factor * (1 + hero.pointsInTalent(INSCRIBED_POWER))));
		}
		if (hero.hasTalent(INSCRIBED_STEALTH)){
			// 3/5 turns of stealth
			Buff.affect(hero, Invisibility.class, factor * (1 + 2*hero.pointsInTalent(INSCRIBED_STEALTH)));
			Sample.INSTANCE.play( Assets.Sounds.MELD );
		}
		if (hero.hasTalent(RECALL_INSCRIPTION) && Scroll.class.isAssignableFrom(cls) && cls != ScrollOfUpgrade.class){
			if (hero.heroClass == HeroClass.CLERIC){
				Buff.prolong(hero, RecallInscription.UsedItemTracker.class, hero.pointsInTalent(RECALL_INSCRIPTION) == 2 ? 300 : 10).item = cls;
			} else {
				// 10/15%
				if (Random.Int(20) < 1 + hero.pointsInTalent(RECALL_INSCRIPTION)){
					Reflection.newInstance(cls).collect();
					GLog.p(Messages.get(Talent.class, RECALL_INSCRIPTION.name() + ".refunded"));
				}
			}
		}
	}

	public static void onRunestoneUsed( Hero hero, int pos, Class<?extends Item> cls ){
		if (hero.hasTalent(RECALL_INSCRIPTION) && Runestone.class.isAssignableFrom(cls)){
			if (hero.heroClass == HeroClass.CLERIC){
				Buff.prolong(hero, RecallInscription.UsedItemTracker.class, hero.pointsInTalent(RECALL_INSCRIPTION) == 2 ? 300 : 10).item = cls;
			} else {

				//don't trigger on 1st intuition use
				if (cls.equals(StoneOfIntuition.class) && hero.buff(StoneOfIntuition.IntuitionUseTracker.class) != null){
					return;
				}
				// 10/15%
				if (Random.Int(20) < 1 + hero.pointsInTalent(RECALL_INSCRIPTION)){
					Reflection.newInstance(cls).collect();
					GLog.p(Messages.get(Talent.class, RECALL_INSCRIPTION.name() + ".refunded"));
				}
			}
		}
	}

	public static void onArtifactUsed( Hero hero ){
		if (hero.hasTalent(ENHANCED_RINGS)){
			Buff.prolong(hero, EnhancedRings.class, 3f*hero.pointsInTalent(ENHANCED_RINGS));
		}

		if (Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.DIVINE_SENSE)){
			Buff.prolong(Dungeon.hero, DivineSense.DivineSenseTracker.class, Dungeon.hero.cooldown()+1);
		}

		// 10/20/30%
		if (Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.CLEANSE)
				&& Random.Int(10) < Dungeon.hero.pointsInTalent(Talent.CLEANSE)){
			boolean removed = false;
			for (Buff b : Dungeon.hero.buffs()) {
				if (b.type == Buff.buffType.NEGATIVE
						&& !(b instanceof LostInventory)) {
					b.detach();
					removed = true;
				}
			}
			if (removed && Dungeon.hero.sprite != null) {
				new Flare( 6, 32 ).color(0xFF4CD2, true).show( Dungeon.hero.sprite, 2f );
			}
		}
	}

	public static void onItemEquipped( Hero hero, Item item ){
		boolean identify = false;
		if (hero.pointsInTalent(VETERANS_INTUITION) == 2 && item instanceof Armor){
			identify = true;
		}
		if (hero.hasTalent(THIEFS_INTUITION) && item instanceof Ring){
			if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
				identify = true;
			}
			((Ring) item).setKnown();
		}
		if (hero.pointsInTalent(ADVENTURERS_INTUITION) == 2 && item instanceof Weapon){
			identify = true;
		}

		if (identify) {
			if (ShardOfOblivion.passiveIDDisabled()) {
				if (item instanceof Weapon){
					((Weapon) item).setIDReady();
				} else if (item instanceof Armor){
					((Armor) item).setIDReady();
				} else if (item instanceof Ring){
					((Ring) item).setIDReady();
				}
			} else {
				item.identify();
			}
		}
	}

	//영웅이 주운 아이템, 가방에서 같은 종류 더미에 합쳐지기 전 상태
	//합쳐진 더미는 이후 onItemCollected()로 넘어감. 주울 때마다 한 번씩 굴리는 특성은 여기서 굴림
	public static void onItemPickedUp( Hero hero, Item item ){
	}

	public static void onItemCollected( Hero hero, Item item ){
		GravekeeperTalents.onItemCollected(hero, item);
		GamblerTalents.onItemCollected(hero, item);
		//감 잡기를 배우기 전에 주운 아이템도 다시 주울 때 굴리지 않게 특성과 상관없이 표시함
		item.pickedUp = true;
		if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (item instanceof Ring) ((Ring) item).setKnown();
		}
		if (hero.hasTalent(OMINOUS_PREMONITION) && item instanceof Weapon){
			if (!item.cursed){
				item.cursedKnown = true;
			} else if (hero.pointsInTalent(OMINOUS_PREMONITION) == 2){
				item.cursedKnown = true;
				if (ShardOfOblivion.passiveIDDisabled()){
					((Weapon) item).setIDReady();
				} else {
					item.identify();
				}
			} else {
				item.cursedKnown = true;
				((Weapon) item).curseTypeHidden = true;
			}
		}
	}

	public static int onAttackProc( Hero hero, Char enemy, int dmg ){

		//퍼센트 보너스는 이미 방어력 적용 전에 합산됨 (TalentDamage)
		//여기서부터는 고정 피해와 타격이 맞았을 때 발동하는 효과
		dmg = RogueTalents.onAttackProc(hero, enemy, dmg);
		dmg = GravekeeperTalents.onAttackProc(hero, enemy, dmg);

		if (hero.hasTalent(Talent.PROVOKED_ANGER)
			&& hero.buff(ProvokedAngerTracker.class) != null){
			dmg += WarriorTalents.provokedAngerBonus(hero);
			hero.buff(ProvokedAngerTracker.class).detach();
		}

		if (hero.hasTalent(Talent.LINGERING_MAGIC)
				&& hero.buff(LingeringMagicTracker.class) != null){
			dmg += Random.IntRange(hero.pointsInTalent(Talent.LINGERING_MAGIC) , 2);
			hero.buff(LingeringMagicTracker.class).detach();
		}

		if (hero.hasTalent(Talent.SUCKER_PUNCH)
				&& enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)
				&& enemy.buff(SuckerPunchTracker.class) == null){
			dmg += Random.IntRange(hero.pointsInTalent(Talent.SUCKER_PUNCH) , 2);
			Buff.affect(enemy, SuckerPunchTracker.class);
		}

		if (hero.hasTalent(Talent.BLOODLETTING)
				&& enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)
				&& EvilSword.equippedCursedItems(hero, true) > 0){
			int heal = hero.pointsInTalent(Talent.BLOODLETTING) == 1 ? Random.IntRange(0, 1) : 1;
			if (heal > 0){
				hero.HP = Math.min(hero.HP + heal, hero.HT);
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			}
		}

		if (hero.hasTalent(Talent.CHAIN_OF_CONDEMNATION) && enemy.alignment == Char.Alignment.ENEMY){
			float duration = chainOfCondemnationDuration(hero.pointsInTalent(Talent.CHAIN_OF_CONDEMNATION));
			ChainOfCondemnationTracker chain = hero.buff(ChainOfCondemnationTracker.class);
			if (chain != null && chain.object != enemy.id()){
				Actor previous = Actor.findById(chain.object);
				if (previous instanceof Char) Buff.detach((Char) previous, ChainOfCondemnationMark.class);
			}
			Buff.prolong(hero, ChainOfCondemnationTracker.class, duration).object = enemy.id();
			Buff.prolong(enemy, ChainOfCondemnationMark.class, duration);
		}

		if (hero.hasTalent(Talent.MALICE_EROSION)
				&& enemy.alignment == Char.Alignment.ENEMY
				&& hero.belongings.attackingWeapon() instanceof EvilSword){
			int rank = hero.pointsInTalent(Talent.MALICE_EROSION);
			int lower = rank == 4 ? 1 : 0;
			int upper = Math.min(rank, 3);
			int duration = Random.IntRange(lower, upper);
			if (duration > 0){
				Buff.prolong(enemy, Weakness.class, duration);
			}
		}

		GamblerTalents.extraStrike(hero, enemy);

		if (hero.hasTalent(Talent.BLADES_WRATH)
				&& enemy.alignment == Char.Alignment.ENEMY
				&& hero.belongings.attackingWeapon() instanceof EvilSword){
			float freeChance;
			switch (hero.pointsInTalent(Talent.BLADES_WRATH)){
				case 2:
					freeChance = 0.75f;
					break;
				case 3:
					freeChance = 1f;
					break;
				default:
					freeChance = 0.5f;
					break;
			}
			if (Random.Float() < 0.10f){
				if (Random.Float() < freeChance){
					Buff.affect(hero, BladesWrathExtraAttack.class).object = enemy.id();
				} else {
					Buff.affect(hero, BladesWrathReservedAttack.class).object = enemy.id();
				}
				TalentAnnounce.show(hero, Talent.BLADES_WRATH);
			}
		}

		if (hero.hasTalent(Talent.MALICE_CHARGE)){
			//charge가 100이 되면 Hero.damageRoll()에서 굴리기 전에 소모됨
			//여기서는 다음 공격용으로 쌓기만 함
			MaliceCharge malice = Buff.affect(hero, MaliceCharge.class);
			int gain;
			switch (hero.pointsInTalent(Talent.MALICE_CHARGE)){
				case 2:  gain = 20; break;
				case 3:  gain = 25; break;
				default: gain = 10; break;
			}
			malice.charge = Math.min(100, malice.charge + gain);
		}

		if (hero.hasTalent(Talent.RESOLVE_CHARGE)){
			ResolveCharge resolve = Buff.affect(hero, ResolveCharge.class);
			int gain;
			switch (hero.pointsInTalent(Talent.RESOLVE_CHARGE)){
				case 2:  gain = 20; break;
				case 3:  gain = 25; break;
				default: gain = 17; break;
			}
			resolve.charge = Math.min(100, resolve.charge + gain);
		}

		if (hero.hasTalent(Talent.FOLLOWUP_STRIKE) && enemy.isAlive() && enemy.alignment == Char.Alignment.ENEMY) {
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon) {
				Buff.prolong(hero, FollowupStrikeTracker.class, 5f).object = enemy.id();
			} else if (hero.buff(FollowupStrikeTracker.class) != null
					&& hero.buff(FollowupStrikeTracker.class).object == enemy.id()){
				dmg += 1 + hero.pointsInTalent(FOLLOWUP_STRIKE);
				hero.buff(FollowupStrikeTracker.class).detach();
			}
		}

		if (hero.buff(Talent.SpiritBladesTracker.class) != null
				&& Random.Int(10) < 3*hero.pointsInTalent(Talent.SPIRIT_BLADES)){
			SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			if (bow != null) dmg = bow.proc( hero, enemy, dmg );
			hero.buff(Talent.SpiritBladesTracker.class).detach();
		}

		if (hero.hasTalent(PATIENT_STRIKE)){
			if (hero.buff(PatientStrikeTracker.class) != null
					&& !(hero.belongings.attackingWeapon() instanceof MissileWeapon)){
				hero.buff(PatientStrikeTracker.class).detach();
				dmg += Random.IntRange(hero.pointsInTalent(Talent.PATIENT_STRIKE), 2);
			}
		}

		if (hero.hasTalent(DEADLY_FOLLOWUP) && enemy.alignment == Char.Alignment.ENEMY
				&& hero.belongings.attackingWeapon() instanceof MissileWeapon
				&& !(hero.belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow)) {
			Buff.prolong(hero, DeadlyFollowupTracker.class, 5f).object = enemy.id();
		}

		return dmg;
	}

	public static void damageBonus( Hero hero, Char enemy, TalentDamage bonus ){
		boolean melee = TalentDamage.melee( hero );

		if (melee && hero.heroClass != HeroClass.DUELIST
				&& hero.hasTalent(WEAPON_RECHARGING)
				&& (hero.buff(Recharging.class) != null || hero.buff(ArtifactRecharge.class) != null)){
			bonus.add(0.025f + 0.025f*hero.pointsInTalent(WEAPON_RECHARGING));
		}

		if (melee && hero.hasTalent(DEADLY_FOLLOWUP) && enemy.alignment == Char.Alignment.ENEMY
				&& hero.buff(DeadlyFollowupTracker.class) != null
				&& hero.buff(DeadlyFollowupTracker.class).object == enemy.id()){
			bonus.add(0.1f*hero.pointsInTalent(DEADLY_FOLLOWUP));
		}
	}

	public static class ProvokedAngerTracker extends FlavourBuff{
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.WEAPON; }
		@Override
		public int talentIcon() { return PROVOKED_ANGER.icon(); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		public String iconTextDisplay() { return "+" + WarriorTalents.provokedAngerBonus((Hero) target); }
	}
	public static class LingeringMagicTracker extends FlavourBuff{
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.WEAPON; }
		public void tintIcon(Image icon) { icon.hardlight(1.43f, 1.43f, 0f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	}
	public static class SuckerPunchTracker extends Buff{};
	public static class FollowupStrikeTracker extends FlavourBuff{
		public int object;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.75f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		private static final String OBJECT    = "object";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(OBJECT, object);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			object = bundle.getInt(OBJECT);
		}
	};

	public static final int MAX_TALENT_TIERS = 4;

	public static void initClassTalents( Hero hero ){
		initClassTalents( hero.heroClass, hero.talents );
	}

	public static void initClassTalents( HeroClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents){
		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		ArrayList<Talent> tierTalents = new ArrayList<>();

		//tier 1
		switch (cls){
			case WARRIOR: default:
				Collections.addAll(tierTalents, HEARTY_MEAL, VETERANS_INTUITION, PROVOKED_ANGER, IRON_WILL);
				break;
			case MAGE:
				Collections.addAll(tierTalents, EMPOWERING_MEAL, SCHOLARS_INTUITION, LINGERING_MAGIC, BACKUP_BARRIER);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, CACHED_RATIONS, THIEFS_INTUITION, SUCKER_PUNCH, PROTECTIVE_SHADOWS);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, NATURES_BOUNTY, SURVIVALISTS_INTUITION, FOLLOWUP_STRIKE, NATURES_AID);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, STRENGTHENING_MEAL, ADVENTURERS_INTUITION, PATIENT_STRIKE, AGGRESSIVE_BARRIER);
				break;
			case CLERIC:
				Collections.addAll(tierTalents, SATIATED_SPELLS, HOLY_INTUITION, SEARING_LIGHT, SHIELD_OF_LIGHT);
				break;
			case HEXBLADE:
				Collections.addAll(tierTalents, CORRUPTED_MEAL, OMINOUS_PREMONITION, CURSE_SPREAD, OMINOUS_AURA);
				break;
			case GRAVEKEEPER:
				Collections.addAll(tierTalents, DEAD_FEAST, RELIC_READING, FAREWELL_TO_DEAD, EPITAPH);
				break;
			case GAMBLER:
				Collections.addAll(tierTalents, LUCKY_MEAL, HUNCH, BEGINNERS_LUCK, BY_A_HAIR);
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(0).put(talent, 0);
		}
		tierTalents.clear();

		//tier 2
		switch (cls){
			case WARRIOR: default:
				Collections.addAll(tierTalents, IRON_STOMACH, INQUISITIVE_WILL, RUNIC_TRANSFERENCE, LETHAL_MOMENTUM, IMPROVISED_PROJECTILES);
				break;
			case MAGE:
				Collections.addAll(tierTalents, ENERGIZING_MEAL, INSCRIBED_POWER, WAND_PRESERVATION, ARCANE_VISION, SHIELD_BATTERY);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, MYSTICAL_MEAL, INQUISITIVE_WILL, WIDE_SEARCH, SILENT_STEPS, ROGUES_FORESIGHT);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, INVIGORATING_MEAL, LIQUID_NATURE, REJUVENATING_STEPS, HEIGHTENED_SENSES, DURABLE_PROJECTILES);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, FOCUSED_MEAL, LIQUID_AGILITY, WEAPON_RECHARGING, LETHAL_HASTE, SWIFT_EQUIP);
				break;
			case CLERIC:
				Collections.addAll(tierTalents, ENLIGHTENING_MEAL, RECALL_INSCRIPTION, SUNRAY, DIVINE_SENSE, BLESS);
				break;
			case HEXBLADE:
				Collections.addAll(tierTalents, WRATHFUL_MEAL, INQUISITIVE_WILL, MALICE_DISCHARGE, COUNTERFORCE, BLOODLETTING);
				break;
			case GRAVEKEEPER:
				Collections.addAll(tierTalents, LIVING_MEAL, INQUISITIVE_WILL, OBITUARY, EMBALMING, SEEPING_DEAD);
				break;
			case GAMBLER:
				Collections.addAll(tierTalents, GAMBLERS_FEAST, INQUISITIVE_WILL, LOSING_STREAK, PICK_UP_STAKES, READ_THE_TABLE);
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(1).put(talent, 0);
		}
		tierTalents.clear();

		//tier 3
		switch (cls){
			case WARRIOR: default:
				break;
			case MAGE:
				Collections.addAll(tierTalents, DESPERATE_POWER, ALLY_WARP);
				break;
			case ROGUE:
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, POINT_BLANK, SEER_SHOT);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, PRECISE_ASSAULT, DEADLY_FOLLOWUP);
				break;
			case CLERIC:
				Collections.addAll(tierTalents, CLEANSE, LIGHT_READING);
				break;
			case HEXBLADE:
				break;
			case GRAVEKEEPER: case GAMBLER:
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(2).put(talent, 0);
		}
		tierTalents.clear();

		//tier4
		//TBD
	}

	public static void initSubclassTalents( Hero hero ){
		initSubclassTalents( hero.subClass, hero.talents );
	}

	public static void initSubclassTalents( HeroSubClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (cls == HeroSubClass.NONE) return;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		ArrayList<Talent> tierTalents = new ArrayList<>();

		//tier 3
		switch (cls){
			case BERSERKER: default:
				Collections.addAll(tierTalents, ENDLESS_RAGE, DEATHLESS_FURY, ENRAGED_CATALYST);
				break;
			case GLADIATOR:
				Collections.addAll(tierTalents, CLEAVE, LETHAL_DEFENSE, ENHANCED_COMBO);
				break;
			case BATTLEMAGE:
				Collections.addAll(tierTalents, EMPOWERED_STRIKE, MYSTICAL_CHARGE, EXCESS_CHARGE);
				break;
			case WARLOCK:
				Collections.addAll(tierTalents, SOUL_EATER, SOUL_SIPHON, NECROMANCERS_MINIONS);
				break;
			case ASSASSIN:
				Collections.addAll(tierTalents, ENHANCED_LETHALITY, ASSASSINS_REACH, BOUNTY_HUNTER);
				break;
			case FREERUNNER:
				Collections.addAll(tierTalents, EVASIVE_ARMOR, PROJECTILE_MOMENTUM, SPEEDY_STEALTH);
				break;
			case SNIPER:
				Collections.addAll(tierTalents, FARSIGHT, SHARED_ENCHANTMENT, SHARED_UPGRADES);
				break;
			case WARDEN:
				Collections.addAll(tierTalents, DURABLE_TIPS, BARKSKIN, SHIELDING_DEW);
				break;
			case CHAMPION:
				Collections.addAll(tierTalents, VARIED_CHARGE, TWIN_UPGRADES, COMBINED_LETHALITY);
				break;
			case MONK:
				Collections.addAll(tierTalents, UNENCUMBERED_SPIRIT, MONASTIC_VIGOR, COMBINED_ENERGY);
				break;
			case PRIEST:
				Collections.addAll(tierTalents, HOLY_LANCE, HALLOWED_GROUND, MNEMONIC_PRAYER);
				break;
			case PALADIN:
				Collections.addAll(tierTalents, LAY_ON_HANDS, AURA_OF_PROTECTION, WALL_OF_LIGHT);
				break;
			case EXECUTIONER:
				Collections.addAll(tierTalents, BLADE_ADAPTATION, MALICE_CHARGE, MALICE_ABSORPTION, CURSE_RESONANCE, REFINED_MALICE);
				break;
			case ERODED:
				Collections.addAll(tierTalents, BLADES_GLUTTONY, BLADE_TEMPERING, BLADES_WRATH, BLADES_WILL, BLOOD_PACT);
				break;
			case HIGH_KNIGHT:
				Collections.addAll(tierTalents, GEAR_ADAPTATION, OVERFLOWING_STRENGTH, BALANCED_ARMAMENT, RESOLVE_CHARGE, GEAR_RESONANCE);
				break;
			case SEAL_KNIGHT:
				Collections.addAll(tierTalents, SEAL_CYCLE, SEAL_GROWTH, BARRIER_RECOVERY, BARRIER_RESONANCE, SEALS_BLESSING);
				break;
			case NIGHTWALKER:
				Collections.addAll(tierTalents, LIGHT_CLOAK, LONG_DARKNESS, DARK_SPRINT, NIGHT_SIGHT, BLINDING_DARK);
				break;
			case CUTTHROAT:
				Collections.addAll(tierTalents, SHARPENED_AMBUSH, CHAIN_AMBUSH, BLOODIED_HANDS, TARGET_MARK, VITAL_THROW);
				break;
			case THRALLMASTER:
				Collections.addAll(tierTalents, TEMPERING_RITE, SWIFT_CALL, SACRIFICIAL_SHIELD, RESTORED_POWER,
						FLANKING_ATTACK);
				break;
			case MEDIUM:
				Collections.addAll(tierTalents, THICKENING_BOOK, SOUL_OFFERING, WANDERING_SOUL, PRICE_OF_THE_LIVING,
						UNDERWORLD_TIDE);
				break;
			case HIGH_ROLLER:
				Collections.addAll(tierTalents, ROLL_THE_DICE, BIG_PLAY, JACKPOT, BLOOD_STAKES, ONE_MORE_ROUND);
				break;
			case CARD_SHARP:
				Collections.addAll(tierTalents, CARD_UP_SLEEVE, MARKED_CARDS, SWITCHEROO, BOTTOM_DEAL, OMEN_CARD);
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(2).put(talent, 0);
		}
		tierTalents.clear();

	}

	public static void initMasteryTalents( Hero hero ){
		initMasteryTalents( hero.mastery, hero.talents );
	}

	public static void initMasteryTalents( HeroMastery mastery, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (mastery == null || mastery == HeroMastery.NONE) return;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		ArrayList<Talent> tierTalents = new ArrayList<>();

		switch (mastery){
			case CONDEMNER:
				Collections.addAll(tierTalents, CURSE_DETONATION, CHAIN_OF_CONDEMNATION, KARMA_TRANSFER, GRUDGE_SMOKESCREEN);
				break;
			case JUDGE:
				Collections.addAll(tierTalents, DEBUFF_TRANSFER, MALICE_EROSION, CURSE_LIBERATION, FRUIT_OF_PAIN);
				break;
			case FIENDISH_BLADE:
				Collections.addAll(tierTalents, ONENESS_WITH_BLADE, FIENDISH_TEMPERING, QUENCHING, MARROW_PIERCING);
				break;
			case DEVOURER_BLADE:
				Collections.addAll(tierTalents, THIRST, SOUL_HARVEST, BLOOD_SCENT, THRILL_OF_CARNAGE);
				break;
			case WEAPONMASTER:
				Collections.addAll(tierTalents, WEAPON_APEX, ENCHANTMENT_ECHO, PIERCING_STRIKE, WEAPON_FORGING);
				break;
			case FORTRESS:
				Collections.addAll(tierTalents, ARMOR_APEX, LAST_BULWARK, IRON_STANDOFF, RETALIATING_PLATING);
				break;
			case UNBROKEN_SEAL:
				Collections.addAll(tierTalents, UNBREAKABLE_BARRIER, DAMAGE_CAP, PURIFYING_SEAL, SEAL_INTEGRATION);
				break;
			case SHATTERING_SEAL:
				Collections.addAll(tierTalents, SHATTER_BLAST, SHARD_PIERCING, CONDENSATION, SHARD_RECOVERY);
				break;
			case SHADE:
				Collections.addAll(tierTalents, PERFECT_CONCEALMENT, LEFT_BEHIND, HUNTING_DARKNESS, INTO_SHADOW);
				break;
			case VEIL:
				Collections.addAll(tierTalents, SMOKE_VEIL, DOMAIN_OF_NIGHT, CATCH_BREATH, VEILED_STEP);
				break;
			case STILETTO:
				Collections.addAll(tierTalents, PIERCING_THRUST, EXECUTION_STAB, HIDDEN_BLADE, REACHING_BLADE);
				break;
			case GALE:
				Collections.addAll(tierTalents, TWIN_THROW, RETURN_THROW, CAROM, RAPID_THROW);
				break;
			case LEGION:
				Collections.addAll(tierTalents, LAYERED_GUARD, ENDLESS_PROCESSION, GRAVE_MARCH, CORPSE_BOMB);
				break;
			case ABOMINATION:
				Collections.addAll(tierTalents, STITCHED_BODY, HEAVY_GRIP, HOOKED_HAND, PATCHED_FLESH);
				break;
			case SPIRIT:
				Collections.addAll(tierTalents, BECOMING_SPIRIT, SOUL_SIGHT, SOUL_FLAME, TIE_TO_LIFE);
				break;
			case REAPER:
				Collections.addAll(tierTalents, SOUL_LEVY, DEATH_SENTENCE, SOUL_PURGE, SOUL_CLOAKING);
				break;
			case ALL_IN:
				Collections.addAll(tierTalents, BOLD_BET, DOUBLE_OR_NOTHING, FOLD, LIFE_POLICY);
				break;
			case FAVORITE:
				Collections.addAll(tierTalents, ROLL_TWICE, NARROW_ESCAPE, TWO_FOR_ONE, LOTTERY_WIN);
				break;
			case DEALER:
				Collections.addAll(tierTalents, CREDIT, DICE_MARKET, DEPOSIT, RENEGOTIATE);
				break;
			case SWINDLER:
				Collections.addAll(tierTalents, FORGED_SEAL, LOADED_DICE, DOUBLE_LEDGER, FAKE_DEATH_CERT);
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(3).put(talent, 0);
		}
		tierTalents.clear();

	}

	public static void initArmorTalents( Hero hero ){
		initArmorTalents( hero.armorAbility, hero.talents);
	}

	public static void initArmorTalents(ArmorAbility abil, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (abil == null) return;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		for (Talent t : abil.talents()){
			talents.get(3).put(t, 0);
		}
	}

	private static final String TALENT_TIER = "talents_tier_";

	public static void storeTalentsInBundle( Bundle bundle, Hero hero ){
		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			LinkedHashMap<Talent, Integer> tier = hero.talents.get(i);
			Bundle tierBundle = new Bundle();

			for (Talent talent : tier.keySet()){
				if (tier.get(talent) > 0){
					tierBundle.put(talent.name(), tier.get(talent));
				}
				if (tierBundle.contains(talent.name())){
					tier.put(talent, Math.min(tierBundle.getInt(talent.name()), talent.maxPoints()));
				}
			}
			bundle.put(TALENT_TIER+(i+1), tierBundle);
		}
	}

	private static final HashSet<String> removedTalents = new HashSet<>();
	static{
		//다른 특성으로 바뀐 묘지기 특성. 진행 중이던 판은 그 점수를 돌려받아 새 특성을 직접 고른다
		Collections.addAll(removedTalents,
				"GRAVE_STRIKE", "CHILLED_GRAVESIDE", "DECAYING_GROUND", "PROCESSION_OF_DEAD",
				"WHISPERING_DEAD", "READING_ON_THE_GRAVE", "ABSORBING_MASS");
		//전사의 glyph barrier는 철벽 대치로 대체돼서, 이 특성이 남은 세이브는 포인트만 사라짐
		removedTalents.add("GLYPH_BARRIER");
		//Gale은 특성 4개만 가져서, chained hits가 남은 세이브는 포인트만 사라짐
		removedTalents.add("CHAINED_HITS");
	}

	//이름만 바뀐 같은 특성만 둔다. 다른 특성으로 바꾼 자리는 removedTalents에 넣어, 옛 점수를 새 특성에 옮기지 않고 돌려준다
	private static final HashMap<String, String> renamedTalents = new HashMap<>();
	static{
		renamedTalents.put("RICOCHET", "CAROM");
	}

	public static void restoreTalentsFromBundle( Bundle bundle, Hero hero ){
		HashMap<String, String> originals = new HashMap<>();
		if (bundle.contains("replacements")){
			Bundle replacements = bundle.getBundle("replacements");
			for (String key : replacements.getKeys()){
				String original = renamedTalents.containsKey(key) ? renamedTalents.get(key) : key;
				originals.put(replacements.getString(key), original);
			}
		}

		if (hero.heroClass != null)     initClassTalents(hero);
		if (hero.subClass != null)      initSubclassTalents(hero);
		if (hero.armorAbility != null)  initArmorTalents(hero);
		if (hero.mastery != null && hero.mastery != HeroMastery.NONE) initMasteryTalents(hero);

		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			LinkedHashMap<Talent, Integer> tier = hero.talents.get(i);
			Bundle tierBundle = bundle.contains(TALENT_TIER+(i+1)) ? bundle.getBundle(TALENT_TIER+(i+1)) : null;

			if (tierBundle != null){
				for (String tName : tierBundle.getKeys()){
					int points = tierBundle.getInt(tName);
					if (originals.containsKey(tName)) tName = originals.get(tName);
					if (renamedTalents.containsKey(tName)) tName = renamedTalents.get(tName);
					if (!removedTalents.contains(tName)) {
						try {
							Talent talent = Talent.valueOf(tName);
							if (tier.containsKey(talent)) {
								tier.put(talent, Math.min(points, talent.maxPoints()));
							}
						} catch (Exception e) {
							VanishedDungeon.reportException(e);
						}
					}
				}
			}
		}
	}

}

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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.ArtifactRecharge;
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.CounterBuff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.SoulStacks;
import dev.catailog.vanisheddungeon.actors.buffs.SwiftCallTracker;
import dev.catailog.vanisheddungeon.actors.buffs.UnderworldTideTracker;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.SpellSprite;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.artifacts.CloakOfShadows;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.artifacts.HornOfPlenty;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.rings.RingOfForce;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRecharging;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfDivination;
import dev.catailog.vanisheddungeon.items.trinkets.ShardOfOblivion;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.IconBadge;
import dev.catailog.vanisheddungeon.ui.IconFigure;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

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
	HEARTY_MEAL(0, IconFigure.WARRIOR_DISH, IconBadge.HEAL),
	VETERANS_INTUITION(1, IconFigure.WARRIOR_GREAT_HELM, IconBadge.QUESTION),
	PROVOKED_ANGER(2, IconFigure.WARRIOR_GAUNTLET, IconBadge.CRACKED_SHIELD),
	IRON_WILL(3, IconFigure.WARRIOR_SEAL, IconBadge.BARRIER),
	//Warrior T2
	IRON_STOMACH(4, IconFigure.WARRIOR_DISH, IconBadge.GUARD),
	RUNIC_TRANSFERENCE(6, IconFigure.WARRIOR_SEAL, IconBadge.GLYPH),
	LETHAL_MOMENTUM(7, IconFigure.WARRIOR_SKULL, IconBadge.HASTE),
	IMPROVISED_PROJECTILES(8, IconFigure.WARRIOR_ROCK, IconBadge.BLIND),

	CACHED_RATIONS(373, IconFigure.ROGUE_DISH, IconBadge.RATION),
	THIEFS_INTUITION(374, IconFigure.ROGUE_RING, IconBadge.QUESTION),
	SUCKER_PUNCH(375, IconFigure.ROGUE_STILETTO, IconBadge.EXCLAMATION),
	PROTECTIVE_SHADOWS(376, IconFigure.ROGUE_CLOAK, IconBadge.BARRIER),
	MYSTICAL_MEAL(377, IconFigure.ROGUE_DISH, IconBadge.BATTERY),
	WIDE_SEARCH(378, IconFigure.ROGUE_MAGNIFIER, IconBadge.WAVE),
	SILENT_STEPS(379, IconFigure.ROGUE_FOOTPRINT, IconBadge.SLEEP),
	ROGUES_FORESIGHT(380, IconFigure.ROGUE_EYE, IconBadge.KEY),
	LIGHT_CLOAK(74, 3, IconFigure.NIGHTWALKER, IconBadge.FEATHER),

	CORRUPTED_MEAL(224, IconFigure.HEXBLADE_DISH, IconBadge.FRUIT),
	OMINOUS_PREMONITION(225, 2, IconFigure.CURSED_WEAPON, IconBadge.QUESTION),
	CURSE_SPREAD(226, IconFigure.HEXBLADE_CURSE_STAR, IconBadge.BLADE),
	OMINOUS_AURA(227, 2, IconFigure.CURSED_GEAR, IconBadge.BARRIER),
	WRATHFUL_MEAL(228, IconFigure.HEXBLADE_DISH, IconBadge.BLADE),
	INQUISITIVE_WILL(229, IconFigure.HEXBLADE_SCROLL, IconBadge.QUESTION),
	CURSES_PRICE(230, 2, IconFigure.CURSED_GEAR, IconBadge.WAVE_MAGIC),
	CURSE_GRAFT(231, 2, IconFigure.CURSED_GEAR, IconBadge.SPARKLE_MAGIC),
	BLOODLETTING(232, 2, IconFigure.EVIL_SWORD, IconBadge.HEAL),
	BLADE_ADAPTATION(233, 3, IconFigure.EXECUTIONER, IconBadge.BLADE),
	MALICE_RELEASE(234, 3, IconFigure.EXECUTIONER, IconBadge.WAVE),
	MALICE_ABSORPTION(235, 3, IconFigure.EXECUTIONER, IconBadge.RISING_BARS),
	BLADES_EYE(236, 3, IconFigure.EXECUTIONER, IconBadge.EYE),
	REFINED_MALICE(237, 3, IconFigure.EXECUTIONER, IconBadge.BARRIER),
	CURSE_DETONATION(243, 4, IconFigure.CONDEMNER, IconBadge.BLAST),
	CONDEMNATION_BRAND(244, 4, IconFigure.CONDEMNER, IconBadge.BLADE),
	MOUNTING_KARMA(245, 4, IconFigure.CONDEMNER, IconBadge.DUPLICATE),
	TRANSFERRED_SIN(246, 4, IconFigure.CONDEMNER, IconBadge.RETURN),
	ABSOLUTION(247, 4, IconFigure.JUDGE, IconBadge.SPARKLE_WHITE),
	CURSED_JUDGMENT(248, 4, IconFigure.JUDGE, IconBadge.EVASION),
	CURSE_LIBERATION(249, 4, IconFigure.JUDGE, IconBadge.UNLOCK),
	DEFERRED_JUDGMENT(250, 4, IconFigure.JUDGE, IconBadge.HOURGLASS),
	BLADES_GLUTTONY(238, 3, IconFigure.ERODED, IconBadge.CUIRASS),
	BLADE_TEMPERING(239, 3, IconFigure.ERODED, IconBadge.FLOOR),
	BLADES_WRATH(240, 3, IconFigure.ERODED, IconBadge.DUPLICATE),
	BLADES_WILL(241, 3, IconFigure.ERODED, IconBadge.EVASION),
	UNLEASHED_BLADE(242, 3, IconFigure.ERODED, IconBadge.UNLOCK),
	ONE_FLESH(251, 4, IconFigure.FIENDISH_BLADE, IconBadge.HEART),
	INESCAPABLE_BLADE(252, 4, IconFigure.FIENDISH_BLADE, IconBadge.RETURN),
	QUENCHING(253, 4, IconFigure.FIENDISH_BLADE, IconBadge.TRAP),
	FIENDISH_BLOOD(254, 4, IconFigure.FIENDISH_BLADE, IconBadge.HASTE),
	NOTHING_WASTED(255, 4, IconFigure.DEVOURER_BLADE, IconBadge.HEAL),
	SOUL_HARVEST(256, 4, IconFigure.DEVOURER_BLADE, IconBadge.RISING_BARS),
	BLOOD_SCENT(257, 4, IconFigure.DEVOURER_BLADE, IconBadge.DROP),
	DEVOURING_MAW(258, 4, IconFigure.DEVOURER_BLADE, IconBadge.CRACKED_SKULL),

	GEAR_ADAPTATION(288, 3, IconFigure.HIGH_KNIGHT, IconBadge.FEATHER),
	OVERFLOWING_STRENGTH(289, 3, IconFigure.HIGH_KNIGHT, IconBadge.BLADE),
	BALANCED_ARMAMENT(290, 3, IconFigure.HIGH_KNIGHT, IconBadge.HAMMER_GREEN),
	RESOLVE_CHARGE(291, 3, IconFigure.HIGH_KNIGHT, IconBadge.BATTERY),
	GEAR_RESONANCE(292, 3, IconFigure.HIGH_KNIGHT, IconBadge.GLYPH),
	SEAL_CYCLE(293, 3, IconFigure.SEAL_KNIGHT, IconBadge.CLOCK),
	SEAL_GROWTH(294, 3, IconFigure.SEAL_KNIGHT, IconBadge.RISING_BARS),
	BARRIER_RECOVERY(295, 3, IconFigure.SEAL_KNIGHT, IconBadge.HEAL),
	BARRIER_RESONANCE(296, 3, IconFigure.SEAL_KNIGHT, IconBadge.BLADE),
	SEALS_BLESSING(297, 3, IconFigure.SEAL_KNIGHT, IconBadge.CUIRASS),
	WEAPON_APEX(298, 4, IconFigure.WEAPONMASTER, IconBadge.FLOOR),
	ENCHANTMENT_ECHO(299, 4, IconFigure.WEAPONMASTER, IconBadge.SPARKLE_MAGIC),
	PIERCING_STRIKE(300, 4, IconFigure.WEAPONMASTER, IconBadge.WAVE),
	WEAPON_FORGING(301, 4, IconFigure.WEAPONMASTER, IconBadge.HAMMER_GREEN),
	ARMOR_APEX(302, 4, IconFigure.FORTRESS, IconBadge.FLOOR_WHITE),
	LAST_BULWARK(303, 4, IconFigure.FORTRESS, IconBadge.HEART),
	IRON_STANDOFF(304, 4, IconFigure.FORTRESS, IconBadge.CUIRASS),
	RETALIATING_PLATING(305, 4, IconFigure.FORTRESS, IconBadge.RETURN_RED),
	UNBREAKABLE_BARRIER(306, 4, IconFigure.UNBROKEN_SEAL, IconBadge.LOCK),
	DAMAGE_CAP(307, 4, IconFigure.UNBROKEN_SEAL, IconBadge.GUARD),
	PURIFYING_SEAL(308, 4, IconFigure.UNBROKEN_SEAL, IconBadge.LEAF),
	SEAL_INTEGRATION(309, 4, IconFigure.UNBROKEN_SEAL, IconBadge.BARRIER),
	SHATTER_BLAST(310, 4, IconFigure.SHATTERING_SEAL, IconBadge.BLAST),
	SHARD_PIERCING(311, 4, IconFigure.SHATTERING_SEAL, IconBadge.DROP),
	CONDENSATION(312, 4, IconFigure.SHATTERING_SEAL, IconBadge.BLADE_RED),
	SHARD_RECOVERY(313, 4, IconFigure.SHATTERING_SEAL, IconBadge.BATTERY),

	LONG_DARKNESS(352, 3, IconFigure.NIGHTWALKER, IconBadge.HOURGLASS),
	DARK_SPRINT(353, 3, IconFigure.NIGHTWALKER, IconBadge.RUNNER),
	NIGHT_SIGHT(354, 3, IconFigure.NIGHTWALKER, IconBadge.SKULL),
	BLINDING_DARK(381, 3, IconFigure.NIGHTWALKER, IconBadge.BLIND),
	SHARPENED_AMBUSH(355, 3, IconFigure.CUTTHROAT, IconBadge.BLADE),
	CHAIN_AMBUSH(356, 3, IconFigure.CUTTHROAT, IconBadge.EXCLAMATION),
	BLOODIED_HANDS(357, 3, IconFigure.CUTTHROAT, IconBadge.HEAL),
	TARGET_MARK(358, 3, IconFigure.CUTTHROAT, IconBadge.CROSSHAIR),
	VITAL_THROW(359, 3, IconFigure.CUTTHROAT, IconBadge.THROWN),
	PERFECT_CONCEALMENT(360, 4, IconFigure.SHADE, IconBadge.LOCK),
	LEFT_BEHIND(361, 4, IconFigure.SHADE, IconBadge.FIGURE),
	HUNTING_DARKNESS(362, 4, IconFigure.SHADE, IconBadge.CRACKED_SKULL),
	INTO_SHADOW(363, 4, IconFigure.SHADE, IconBadge.BATTERY),
	SMOKE_VEIL(382, 4, IconFigure.VEIL, null),
	DOMAIN_OF_NIGHT(383, 4, IconFigure.VEIL, IconBadge.RUNNER),
	CATCH_BREATH(384, 4, IconFigure.VEIL, IconBadge.HEAL),
	VEILED_STEP(385, 4, IconFigure.VEIL, IconBadge.TRAP),
	PIERCING_THRUST(364, 4, IconFigure.STILETTO, IconBadge.CRACKED_SHIELD),
	EXECUTION_STAB(365, 4, IconFigure.STILETTO, IconBadge.CRACKED_SKULL),
	HIDDEN_BLADE(366, 4, IconFigure.STILETTO, IconBadge.FIGURE),
	REACHING_BLADE(367, 4, IconFigure.STILETTO, IconBadge.REACH),
	TWIN_THROW(368, 4, IconFigure.GALE, IconBadge.DUPLICATE),
	RETURN_THROW(369, 4, IconFigure.GALE, IconBadge.RETURN),
	CAROM(370, 4, IconFigure.GALE, IconBadge.CRACKED_SKULL),
	RAPID_THROW(371, 4, IconFigure.GALE, IconBadge.HASTE),

	DEAD_FEAST(764, IconFigure.GRAVEKEEPER_DISH, IconBadge.BOOK),
	RELIC_READING(765, IconFigure.GRAVEKEEPER_CHEST, IconBadge.QUESTION),
	FAREWELL_TO_DEAD(766, IconFigure.GRAVEKEEPER_SHOVEL, IconBadge.BLADE),
	EPITAPH(767, IconFigure.GRAVEKEEPER_TOMBSTONE, IconBadge.BARRIER),
	LIVING_MEAL(768, IconFigure.GRAVEKEEPER_DISH, IconBadge.BAG),
	OBITUARY(769, IconFigure.GRAVEKEEPER_SKULL, IconBadge.SPARKLE_MAGIC),
	EMBALMING(770, IconFigure.GRAVEKEEPER_TOMBSTONE, IconBadge.HOURGLASS),
	SEEPING_DEAD(771, IconFigure.GRAVEKEEPER_TOMBSTONE, IconBadge.REACH),
	TEMPERING_RITE(772, 3, IconFigure.THRALLMASTER, IconBadge.HAMMER),
	SWIFT_CALL(773, 3, IconFigure.THRALLMASTER, IconBadge.HASTE),
	SACRIFICIAL_SHIELD(774, 3, IconFigure.THRALLMASTER, IconBadge.BARRIER),
	RESTORED_POWER(775, 3, IconFigure.THRALLMASTER, IconBadge.BOOK),
	FLANKING_ATTACK(776, 3, IconFigure.THRALLMASTER, IconBadge.BLADE),
	THICKENING_BOOK(777, 3, IconFigure.MEDIUM, IconBadge.STACK),
	SOUL_OFFERING(778, 3, IconFigure.MEDIUM, IconBadge.CLOCK),
	WANDERING_SOUL(779, 3, IconFigure.MEDIUM, IconBadge.WISP),
	PRICE_OF_THE_LIVING(780, 3, IconFigure.MEDIUM, IconBadge.TOMBSTONE),
	UNDERWORLD_TIDE(781, 3, IconFigure.MEDIUM, IconBadge.BATTERY),
	LAYERED_GUARD(782, 4, IconFigure.LEGION, IconBadge.GUARD),
	ENDLESS_PROCESSION(783, 4, IconFigure.LEGION, IconBadge.MORE_DOTS),
	GRAVE_MARCH(784, 4, IconFigure.LEGION, IconBadge.RUNNER),
	CORPSE_BOMB(785, 4, IconFigure.LEGION, IconBadge.BLAST),
	STITCHED_BODY(786, 4, IconFigure.ABOMINATION, null),
	HEAVY_GRIP(809, 4, IconFigure.ABOMINATION, IconBadge.SLOW),
	HOOKED_HAND(788, 4, IconFigure.ABOMINATION, IconBadge.HOOK),
	PATCHED_FLESH(789, 4, IconFigure.ABOMINATION, IconBadge.HEART),
	BECOMING_SPIRIT(790, 4, IconFigure.SPIRIT, IconBadge.BLADE),
	SOUL_SIGHT(791, 4, IconFigure.SPIRIT, IconBadge.EYE),
	SOUL_FLAME(792, 4, IconFigure.SPIRIT, IconBadge.WISP),
	TIE_TO_LIFE(793, 4, IconFigure.SPIRIT, IconBadge.HEART),
	SOUL_LEVY(794, 4, IconFigure.REAPER, IconBadge.BOOK),
	DEATH_SENTENCE(795, 4, IconFigure.REAPER, IconBadge.SKULL),
	SOUL_PURGE(796, 4, IconFigure.REAPER, IconBadge.WAVE_MAGIC),
	SOUL_CLOAKING(797, 4, IconFigure.REAPER, IconBadge.STACK),

	LUCKY_MEAL(416, IconFigure.GAMBLER_DISH, IconBadge.LUCK),
	HUNCH(417, IconFigure.GAMBLER_RUNE_STONE, IconBadge.QUESTION),
	BEGINNERS_LUCK(418, IconFigure.GAMBLER_CLOVER, IconBadge.BLADE),
	BY_A_HAIR(419, IconFigure.GAMBLER_CLOVER, IconBadge.EVASION),
	GAMBLERS_FEAST(420, IconFigure.GAMBLER_DISH, IconBadge.RUNE),
	LOSING_STREAK(421, IconFigure.GAMBLER_RUNE_STONE, IconBadge.RISING_BARS),
	PICK_UP_STAKES(422, IconFigure.GAMBLER_COIN, IconBadge.DUPLICATE),
	READ_THE_TABLE(423, IconFigure.GAMBLER_CRYSTAL_BALL, IconBadge.BLADE),
	ROLL_THE_DICE(424, 3, IconFigure.HIGH_ROLLER, IconBadge.RUNE),
	BIG_PLAY(425, 3, IconFigure.HIGH_ROLLER, IconBadge.BLADE),
	JACKPOT(426, 3, IconFigure.HIGH_ROLLER, IconBadge.SPARKLE),
	BLOOD_STAKES(427, 3, IconFigure.HIGH_ROLLER, IconBadge.COIN),
	ONE_MORE_ROUND(428, 3, IconFigure.HIGH_ROLLER, IconBadge.DUPLICATE_WHITE),
	BOLD_BET(434, 4, IconFigure.ALL_IN, IconBadge.EXCLAMATION),
	DOUBLE_OR_NOTHING(435, 4, IconFigure.ALL_IN, IconBadge.BLADE),
	FOLD(436, 4, IconFigure.ALL_IN, IconBadge.FIGURE),
	LIFE_POLICY(437, 4, IconFigure.ALL_IN, IconBadge.HEART),
	ROLL_TWICE(438, 4, IconFigure.FAVORITE, IconBadge.RETURN),
	NARROW_ESCAPE(439, 4, IconFigure.FAVORITE, IconBadge.HEART),
	TWO_FOR_ONE(440, 4, IconFigure.FAVORITE, IconBadge.DUPLICATE),
	LOTTERY_WIN(441, 4, IconFigure.FAVORITE, IconBadge.LUCK),
	CARD_UP_SLEEVE(429, 3, IconFigure.CARD_SHARP, IconBadge.RETURN),
	MARKED_CARDS(430, 3, IconFigure.CARD_SHARP, IconBadge.EYE),
	SWITCHEROO(431, 3, IconFigure.CARD_SHARP, IconBadge.LINK),
	BOTTOM_DEAL(432, 3, IconFigure.CARD_SHARP, IconBadge.COIN),
	OMEN_CARD(433, 3, IconFigure.CARD_SHARP, IconBadge.TRAP),
	CREDIT(442, 4, IconFigure.DEALER, IconBadge.COIN),
	DICE_MARKET(443, 4, IconFigure.DEALER, IconBadge.RUNE),
	WORTH_EVERY_COIN(444, 4, IconFigure.DEALER, IconBadge.LUCK),
	RENEGOTIATE(445, 4, IconFigure.DEALER, IconBadge.RETURN),
	FORGED_SEAL(446, 4, IconFigure.SWINDLER, IconBadge.KEY),
	LOADED_DICE(447, 4, IconFigure.SWINDLER, IconBadge.ARROW_UP),
	DOUBLE_LEDGER(448, 4, IconFigure.SWINDLER, IconBadge.HAMMER),
	FAKE_DEATH_CERT(449, 4, IconFigure.SWINDLER, IconBadge.HEART),

	DECK_MEAL(450, 2, IconFigure.PIRATE_DISH, IconBadge.HASTE),
	REEL_IN(451, 2, IconFigure.PIRATE_HOOK, IconBadge.BAG),
	SHARPENED_BARBS(452, 2, IconFigure.PIRATE_HARPOON_HEAD, IconBadge.BLADE),
	TAUT_ROPE(453, 2, IconFigure.PIRATE_ROPE, IconBadge.GUARD),
	LIME_TOPPING(454, 2, IconFigure.PIRATE_DISH, IconBadge.LEAF),
	BROADSIDE_COLLISION(455, 2, IconFigure.PIRATE_SHIP, IconBadge.BLADE),
	SEAWAY(456, 2, IconFigure.PIRATE_SHIP, IconBadge.RUNNER),
	WALL_ROPE(457, 2, IconFigure.PIRATE_ROPE, IconBadge.HOOK),
	PIERCING_HARPOON(458, 3, IconFigure.HARPOONER, IconBadge.THROWN),
	SLACK_ROPE(459, 3, IconFigure.HARPOONER, IconBadge.RUNNER),
	QUICK_REEL(460, 3, IconFigure.HARPOONER, IconBadge.HASTE),
	EBB_TIDE(461, 3, IconFigure.HARPOONER, IconBadge.EVASION),
	SPARE_ROPE(462, 3, IconFigure.HARPOONER, IconBadge.CLOCK),
	FALSE_BOTTOM(463, 3, IconFigure.RAIDER, IconBadge.COIN),
	TREASURE_MAP(464, 3, IconFigure.RAIDER, IconBadge.EYE),
	STOLEN_RATIONS(465, 3, IconFigure.RAIDER, IconBadge.RATION),
	BOARDING(466, 3, IconFigure.RAIDER, IconBadge.RUNNER),
	NOTORIETY(467, 3, IconFigure.RAIDER, IconBadge.BLADE),
	ABYSSAL_FANG(468, 4, IconFigure.ABYSS, IconBadge.BLADE),
	OPEN_WOUND(469, 4, IconFigure.ABYSS, IconBadge.DROP),
	DROWNING(470, 4, IconFigure.ABYSS, IconBadge.CROSSHAIR),
	WHALE_HUNT(471, 4, IconFigure.ABYSS, IconBadge.SKULL),
	SECOND_HARPOON(472, 4, IconFigure.HARPOON_RAIN, IconBadge.DUPLICATE),
	HARPOON_VOLLEY(473, 4, IconFigure.HARPOON_RAIN, IconBadge.WAVE),
	HARPOON_BUNDLE(474, 4, IconFigure.HARPOON_RAIN, IconBadge.MORE_DOTS),
	RETURNING_HARPOON(475, 4, IconFigure.HARPOON_RAIN, IconBadge.RETURN),
	STOLEN_ARMOR(476, 4, IconFigure.PLUNDER, IconBadge.CUIRASS),
	PRIZE_SHARE(477, 4, IconFigure.PLUNDER, IconBadge.HEAL),
	TROPHY_RACK(478, 4, IconFigure.PLUNDER, IconBadge.RISING_BARS),
	STRIP_ARMOR(479, 4, IconFigure.PLUNDER, IconBadge.CRACKED_SHIELD),
	ALL_ABOARD(480, 4, IconFigure.BLACK_FLAG, IconBadge.MORE_DOTS),
	ARM_THE_CREW(481, 4, IconFigure.BLACK_FLAG, IconBadge.BAG),
	WIDE_DECK(482, 4, IconFigure.BLACK_FLAG, IconBadge.WAVE),
	COUNTING_ON_YOU(484, 4, IconFigure.BLACK_FLAG, IconBadge.GUARD),

	HEROIC_ENERGY(218, 4),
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

	//특성 아이콘 시트의 한 줄 칸 수
	public static final int SHEET_COLUMNS = 32;

	int icon;
	int maxPoints;
	//아이콘을 이루는 그림과 배지(LayeredIcons). 시트에 그대로 그린 아이콘이면 그림이 null, 배지가 없으면 배지가 null
	final IconFigure figure;
	final IconBadge badge;

	// tiers 1/2/3/4 start at levels 2/7/13/21
	public static int[] tierLevelThresholds = new int[]{0, 2, 7, 13, 21, 31};

	Talent( int icon, int maxPoints ){
		this(icon, maxPoints, null, null);
	}

	Talent( int icon, IconFigure figure, IconBadge badge ){
		this(icon, 2, figure, badge);
	}

	Talent( int icon, int maxPoints, IconFigure figure, IconBadge badge ){
		this.icon = icon;
		this.maxPoints = maxPoints;
		this.figure = figure;
		this.badge = badge;
	}

	//직업이나 흉물에 따라 바뀌지 않는, 이 특성 자신의 칸
	public int baseIcon(){
		return icon;
	}

	public IconFigure iconFigure(){
		return figure;
	}

	public IconBadge iconBadge(){
		return badge;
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
				case PIRATE:
					return 483;
				default:
					return icon;
			}
		} else {
			return icon;
		}
	}

	public static HeroClass iconClass(){
		return Dungeon.hero != null ? Dungeon.hero.heroClass : GamesInProgress.selectedClass;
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
		return Messages.get(this, name() + (abomination ? ".abomination_title" : ".title"));
	}

	public final String desc(){
		return desc(hasAbominationForm() && GravekeeperTalents.abominationForm());
	}

	public final String desc( boolean abomination ){
		return RaiderTalents.withCount(this, GamblerTalents.withTwistOfFate(this, Messages.get(this, name() + (abomination ? ".abomination_desc" : ".desc"))));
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
		TRACKERS.put(MALICE_RELEASE, HexbladeTalents.MaliceGauge.class);
		TRACKERS.put(CURSE_SPREAD, CursedGearTracker.class);
		TRACKERS.put(MALICE_ABSORPTION, CursedGearTracker.class);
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
		TRACKERS.put(WORTH_EVERY_COIN, GamblerTalents.WorthEveryCoin.class);
		TRACKERS.put(SEAWAY, PirateTalents.SeawayTracker.class);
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
		PirateTalents.onLevelEnter(hero);
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		attachTrackers(hero);
		GravekeeperTalents.onTalentUpgraded(hero, talent);
		if (talent == VETERANS_INTUITION && hero.learnedPoints(VETERANS_INTUITION) == 2){
			if (hero.belongings.armor() != null && !ShardOfOblivion.passiveIDDisabled())  {
				hero.belongings.armor.identify();
			}
		}
		if (talent == THIEFS_INTUITION && hero.learnedPoints(THIEFS_INTUITION) == 2){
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
		if (talent == THIEFS_INTUITION && hero.learnedPoints(THIEFS_INTUITION) == 1){
			if (hero.belongings.ring instanceof Ring) hero.belongings.ring.setKnown();
			if (hero.belongings.misc instanceof Ring) ((Ring) hero.belongings.misc).setKnown();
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

		if (talent == ONE_FLESH){
			hero.updateHT(true);
		}

		//끼고 있던 저주받은 힘의 반지가 저주 없이 듣게 될 수 있다
		if (talent == CURSE_LIBERATION){
			hero.updateHT(false);
		}

		if (talent == BLADE_ADAPTATION || talent == BLADE_TEMPERING
				|| talent == GEAR_ADAPTATION || talent == OVERFLOWING_STRENGTH || talent == BALANCED_ARMAMENT
				|| talent == WEAPON_APEX || talent == WEAPON_FORGING || talent == ARMOR_APEX
				|| talent == SEAL_INTEGRATION){
			Item.updateQuickslot();
		}

		if (talent == INQUISITIVE_WILL){
			Item toGive = hero.learnedPoints(INQUISITIVE_WILL) == 1
					? new ScrollOfIdentify().identify()
					: new ScrollOfDivination().identify();
			toGive.collectOrDrop();
		}
	}

	public static class CachedRationsDropped extends CounterBuff{{revivePersists = true;}};
	public static class CorruptedMealDropped extends CounterBuff{{revivePersists = true;}};

	public static abstract class PromisedAttack extends Buff{
		public int object;

		private static final String OBJECT = "object";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(OBJECT, object);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			object = bundle.getInt(OBJECT);
		}
	}
	public static class BladesWrathExtraAttack extends PromisedAttack {};
	public static class BladesWrathReservedAttack extends PromisedAttack {
		public boolean thrown;

		private static final String THROWN = "thrown";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(THROWN, thrown);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			thrown = bundle.getBoolean(THROWN);
		}
	}

	public static class BladesWillCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return BLADES_WILL.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / HexbladeTalents.bladesWillCooldown((Hero) target)); }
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
						HexbladeTalents.swingAgain((Hero) target, riposteTarget, new Callback() {
							@Override
							public void call() {
								next();
							}
						});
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
					Messages.decimalFormat("#.##", EvilSword.quenchingBonus((Hero) target) * 100));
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

	//세이브에 남아 있을 수 있는, 지운 특성의 버프. 불러오면 다음 턴에 스스로 떨어진다(SaveAliases)
	public static class RemovedTalentTracker extends Buff{
		@Override
		public boolean act() {
			detach();
			return true;
		}
	}

	public static class ResolveCharge extends Buff{
		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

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
			return Math.max( 0, (100 - charge) / 100f );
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
			return Math.max(0, seal().cooldownLeft() / (float) WarriorTalents.sealCooldownStart(target));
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
			if (!hero.hasTalent(CURSE_SPREAD) && !hero.hasTalent(MALICE_ABSORPTION)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		private int absorptionPct(){
			return Math.round(HexbladeTalents.maliceAbsorptionBonus((Hero) target) * 100);
		}

		@Override
		public int icon() {
			Hero hero = (Hero) target;
			return hero.hasTalent(CURSE_SPREAD) || hero.hasTalent(MALICE_ABSORPTION)
					? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}
		@Override
		public int talentIcon() { return ClassHudIcons.CURSED_GEAR; }

		@Override
		public String iconTextDisplay() {
			Hero hero = (Hero) target;
			if (hero.hasTalent(CURSE_SPREAD)) return "+" + EvilSword.curseSpreadBonus(hero);
			return "+" + absorptionPct() + "%";
		}

		@Override
		public String desc() {
			Hero hero = (Hero) target;
			ArrayList<String> lines = new ArrayList<>();
			if (hero.hasTalent(CURSE_SPREAD))      lines.add(Messages.get(this, "desc_spread", "+" + EvilSword.curseSpreadBonus(hero)));
			if (hero.hasTalent(MALICE_ABSORPTION)) lines.add(Messages.get(this, "desc_absorption", absorptionPct()));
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

	public static class SmokeVeilCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return SMOKE_VEIL.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / RogueTalents.smokeVeilCooldown((Hero) target)); }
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
		public String desc() {
			return slowing() >= 1f ? Messages.get(this, "desc_stop") : Messages.get(this, "desc", Math.round(slowing() * 100));
		}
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
					if (DebtLedger.Debt.heal(hero, 1) > 0){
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
			if (speed > 0) desc += "\n\n" + Messages.get(this, "desc_speed", speed);
			if (heal > 0)  desc += "\n\n" + Messages.get(this, "desc_heal", heal);
			if (trap > 0)  desc += "\n\n" + Messages.get(this, "desc_trap", trap);
			if (heal > 1 && RogueTalents.inSmoke(hero)) desc += "\n\n" + Messages.get(this, "desc_heal_left", heal - turns);
			return desc;
		}
	}

	public static void onEnemyKilled( Hero hero, Mob mob ){
		RogueTalents.onEnemyKilled(hero, mob);
		GravekeeperTalents.onEnemyKilled(hero, mob);
		GamblerTalents.onEnemyKilled(hero, mob);
		PirateTalents.onEnemyKilled(hero, mob);
		if (hero.hasTalent(SEAL_CYCLE) && mob.countsForTalentStacks()){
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
		PirateTalents.onFoodEaten(hero);
		if (hero.hasTalent(HEARTY_MEAL)){
			//체력이 33% 아래일 때 4/6 회복 (약간 올림 처리)
			if (hero.HP/(float)hero.HT < 0.334f) {
				int healing = 2 + 2 * hero.pointsInTalent(HEARTY_MEAL);
				DebtLedger.Debt.heal(hero, healing);
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healing), FloatingText.HEALING);

			}
		}
		if (hero.hasTalent(IRON_STOMACH)){
			if (hero.cooldown() > 0) {
				Buff.affect(hero, WarriorFoodImmunity.class, hero.cooldown());
			}
		}
		int artifactChargeTurns = 0;
		if (hero.hasTalent(MYSTICAL_MEAL)){
			//3/5 turns of recharging
			artifactChargeTurns += 1 + 2*hero.pointsInTalent(MYSTICAL_MEAL);
		}
		if (hero.hasTalent(WRATHFUL_MEAL)){
			Buff.affect( hero, WrathfulMealTracker.class).set(hero.pointsInTalent(WRATHFUL_MEAL));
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

		// 1.75x/2.5x for Warrior
		if (item instanceof MeleeWeapon){
			factor *= 1f + 0.75f*hero.pointsInTalent(VETERANS_INTUITION);
		}
		// 2.5x/instant for Warrior (see onItemEquipped)
		if (item instanceof Armor){
			factor *= 1f + 1.5f*hero.pointsInTalent(VETERANS_INTUITION);
		}
		// 2x/instant for Rogue (see onItemEqupped), also id's type on equip/on pickup
		if (item instanceof Ring){
			factor *= 1f + hero.pointsInTalent(THIEFS_INTUITION);
		}
		return factor;
	}

	public static void onPotionUsed( Hero hero, int cell, float factor ){
	}

	public static void onScrollUsed( Hero hero, int pos, float factor, Class<?extends Item> cls ){
	}

	public static void onArtifactUsed( Hero hero ){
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

		if (identify) {
			ShardOfOblivion.identifyOrReady(item);
		}
	}

	//영웅이 주운 아이템, 가방에서 같은 종류 더미에 합쳐지기 전 상태
	//합쳐진 더미는 이후 onItemCollected()로 넘어감. 주울 때마다 한 번씩 판정하는 특성은 여기서 판정함
	public static void onItemPickedUp( Hero hero, Item item ){
	}

	//유품 읽기, 감 잡기가 함께 쓰는 감정 대상
	public static boolean identifiableGear( Item item ){
		return item instanceof Weapon || item instanceof Armor || item instanceof Ring
				|| item instanceof Artifact || item instanceof Wand;
	}

	public static void onItemCollected( Hero hero, Item item ){
		GravekeeperTalents.onItemCollected(hero, item);
		GamblerTalents.onItemCollected(hero, item);
		//감 잡기를 배우기 전에 주운 아이템도 다시 주울 때 판정하지 않게 특성과 상관없이 표시함
		item.pickedUp = true;
		if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (item instanceof Ring) ((Ring) item).setKnown();
		}
		if (hero.hasTalent(OMINOUS_PREMONITION) && item instanceof Weapon){
			if (!item.cursed){
				item.cursedKnown = true;
			} else if (hero.pointsInTalent(OMINOUS_PREMONITION) == 2){
				item.revealCurse();
			} else if (!item.cursedKnown){
				//이미 어떤 저주인지 아는 무기는 다시 주워도 숨기지 않는다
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

		if (hero.hasTalent(Talent.SUCKER_PUNCH)
				&& enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)
				&& enemy.buff(SuckerPunchTracker.class) == null){
			dmg += Random.IntRange(hero.pointsInTalent(Talent.SUCKER_PUNCH) , 2);
			Buff.affect(enemy, SuckerPunchTracker.class);
		}

		GamblerTalents.extraStrike(hero, enemy);

		if (hero.hasTalent(Talent.BLADES_WRATH)
				&& enemy.isFoe()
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
					BladesWrathReservedAttack reserved = Buff.affect(hero, BladesWrathReservedAttack.class);
					reserved.object = enemy.id();
					reserved.thrown = false;
				}
				TalentAnnounce.show(hero, Talent.BLADES_WRATH);
			}
		}

		if (hero.hasTalent(Talent.RESOLVE_CHARGE) && !RingOfForce.fightingUnarmed(hero)
				&& !(hero.belongings.attackingWeapon() instanceof MissileWeapon)){
			ResolveCharge resolve = Buff.affect(hero, ResolveCharge.class);
			int gain;
			switch (hero.pointsInTalent(Talent.RESOLVE_CHARGE)){
				case 2:  gain = 20; break;
				case 3:  gain = 25; break;
				default: gain = 17; break;
			}
			resolve.charge = Math.min(100, resolve.charge + gain);
		}

		return dmg;
	}

	public static class ProvokedAngerTracker extends FlavourBuff{
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.WEAPON; }
		@Override
		public int talentIcon() { return PROVOKED_ANGER.icon(); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		public String iconTextDisplay() { return "+" + WarriorTalents.provokedAngerBonus((Hero) target); }
	}
	public static class SuckerPunchTracker extends Buff{};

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
			case ROGUE:
				Collections.addAll(tierTalents, CACHED_RATIONS, THIEFS_INTUITION, SUCKER_PUNCH, PROTECTIVE_SHADOWS);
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
			case PIRATE:
				Collections.addAll(tierTalents, DECK_MEAL, REEL_IN, SHARPENED_BARBS, TAUT_ROPE);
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
			case ROGUE:
				Collections.addAll(tierTalents, MYSTICAL_MEAL, INQUISITIVE_WILL, WIDE_SEARCH, SILENT_STEPS, ROGUES_FORESIGHT);
				break;
			case HEXBLADE:
				Collections.addAll(tierTalents, WRATHFUL_MEAL, INQUISITIVE_WILL, CURSES_PRICE, CURSE_GRAFT, BLOODLETTING);
				break;
			case GRAVEKEEPER:
				Collections.addAll(tierTalents, LIVING_MEAL, INQUISITIVE_WILL, OBITUARY, EMBALMING, SEEPING_DEAD);
				break;
			case GAMBLER:
				Collections.addAll(tierTalents, GAMBLERS_FEAST, INQUISITIVE_WILL, LOSING_STREAK, PICK_UP_STAKES, READ_THE_TABLE);
				break;
			case PIRATE:
				Collections.addAll(tierTalents, LIME_TOPPING, INQUISITIVE_WILL, BROADSIDE_COLLISION, SEAWAY, WALL_ROPE);
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(1).put(talent, 0);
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
			case EXECUTIONER:
				Collections.addAll(tierTalents, BLADE_ADAPTATION, MALICE_RELEASE, MALICE_ABSORPTION, BLADES_EYE, REFINED_MALICE);
				break;
			case ERODED:
				Collections.addAll(tierTalents, BLADES_GLUTTONY, BLADE_TEMPERING, BLADES_WRATH, BLADES_WILL, UNLEASHED_BLADE);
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
			case HARPOONER:
				Collections.addAll(tierTalents, PIERCING_HARPOON, SLACK_ROPE, QUICK_REEL, EBB_TIDE, SPARE_ROPE);
				break;
			case RAIDER:
				Collections.addAll(tierTalents, FALSE_BOTTOM, TREASURE_MAP, STOLEN_RATIONS, BOARDING, NOTORIETY);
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
				Collections.addAll(tierTalents, CURSE_DETONATION, CONDEMNATION_BRAND, MOUNTING_KARMA, TRANSFERRED_SIN);
				break;
			case JUDGE:
				Collections.addAll(tierTalents, ABSOLUTION, CURSED_JUDGMENT, CURSE_LIBERATION, DEFERRED_JUDGMENT);
				break;
			case FIENDISH_BLADE:
				Collections.addAll(tierTalents, ONE_FLESH, INESCAPABLE_BLADE, QUENCHING, FIENDISH_BLOOD);
				break;
			case DEVOURER_BLADE:
				Collections.addAll(tierTalents, NOTHING_WASTED, SOUL_HARVEST, BLOOD_SCENT, DEVOURING_MAW);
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
				Collections.addAll(tierTalents, CREDIT, DICE_MARKET, WORTH_EVERY_COIN, RENEGOTIATE);
				break;
			case SWINDLER:
				Collections.addAll(tierTalents, FORGED_SEAL, LOADED_DICE, DOUBLE_LEDGER, FAKE_DEATH_CERT);
				break;
			case ABYSS:
				Collections.addAll(tierTalents, ABYSSAL_FANG, OPEN_WOUND, DROWNING, WHALE_HUNT);
				break;
			case HARPOON_RAIN:
				Collections.addAll(tierTalents, SECOND_HARPOON, HARPOON_VOLLEY, HARPOON_BUNDLE, RETURNING_HARPOON);
				break;
			case PLUNDER:
				Collections.addAll(tierTalents, STOLEN_ARMOR, PRIZE_SHARE, TROPHY_RACK, STRIP_ARMOR);
				break;
			case BLACK_FLAG:
				Collections.addAll(tierTalents, ALL_ABOARD, ARM_THE_CREW, WIDE_DECK, COUNTING_ON_YOU);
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
		//다른 특성으로 바뀐 사검사 특성. 진행 중이던 판은 그 점수를 돌려받아 새 특성을 직접 고른다.
		//옛 2티어 malice discharge는 3티어의 새 사기 방출(MALICE_RELEASE)과 이름만 같고 점수를 옮기지 않는다
		Collections.addAll(removedTalents,
				"COUNTERFORCE", "MALICE_DISCHARGE", "MALICE_CHARGE", "CURSE_RESONANCE", "BLOOD_PACT",
				"CHAIN_OF_CONDEMNATION", "KARMA_TRANSFER", "GRUDGE_SMOKESCREEN",
				"DEBUFF_TRANSFER", "MALICE_EROSION", "FRUIT_OF_PAIN",
				"ONENESS_WITH_BLADE", "FIENDISH_TEMPERING", "THIRST", "THRILL_OF_CARNAGE", "MARROW_PIERCING");
		//전사의 glyph barrier는 철벽 대치로 대체돼서, 이 특성이 남은 세이브는 포인트만 사라짐
		removedTalents.add("GLYPH_BARRIER");
		//Gale은 특성 4개만 가져서, chained hits가 남은 세이브는 포인트만 사라짐
		removedTalents.add("CHAINED_HITS");
		//고를 수 없던 원작 전사, 도적 특성과 갑옷 능력 특성. 남은 세이브는 포인트만 사라짐
		Collections.addAll(removedTalents,
				"LIQUID_WILLPOWER", "HOLD_FAST", "STRONGMAN",
				"ENDLESS_RAGE", "DEATHLESS_FURY", "ENRAGED_CATALYST",
				"CLEAVE", "LETHAL_DEFENSE", "ENHANCED_COMBO",
				"BODY_SLAM", "IMPACT_WAVE", "DOUBLE_JUMP",
				"EXPANDING_WAVE", "STRIKING_WAVE", "SHOCK_FORCE",
				"SUSTAINED_RETRIBUTION", "SHRUG_IT_OFF", "EVEN_THE_ODDS",
				"INSCRIBED_STEALTH", "ENHANCED_RINGS",
				"ENHANCED_LETHALITY", "ASSASSINS_REACH", "BOUNTY_HUNTER",
				"EVASIVE_ARMOR", "PROJECTILE_MOMENTUM", "SPEEDY_STEALTH",
				"HASTY_RETREAT", "BODY_REPLACEMENT", "SHADOW_STEP",
				"FEAR_THE_REAPER", "DEATHLY_DURABILITY", "DOUBLE_MARK",
				"SHADOW_BLADE", "CLONED_ARMOR", "PERFECT_COPY");
		//돈값으로 바뀐 운명술사 특성. 맡겨 둔 금화는 GamblerTalents.Deposit이 불러올 때 돌려준다
		removedTalents.add("DEPOSIT");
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

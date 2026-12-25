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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.armor.LeatherArmor;
import dev.catailog.vanisheddungeon.items.armor.MailArmor;
import dev.catailog.vanisheddungeon.items.armor.PlateArmor;
import dev.catailog.vanisheddungeon.items.armor.RatKingArmor;
import dev.catailog.vanisheddungeon.items.armor.ScaleArmor;
import dev.catailog.vanisheddungeon.items.artifacts.AlchemistsToolkit;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.artifacts.ChaliceOfBlood;
import dev.catailog.vanisheddungeon.items.artifacts.CloakOfShadows;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.artifacts.EtherealChains;
import dev.catailog.vanisheddungeon.items.artifacts.ExchangeBox;
import dev.catailog.vanisheddungeon.items.artifacts.GluttonStomach;
import dev.catailog.vanisheddungeon.items.artifacts.HermitBell;
import dev.catailog.vanisheddungeon.items.artifacts.HornOfPlenty;
import dev.catailog.vanisheddungeon.items.artifacts.HungryPurse;
import dev.catailog.vanisheddungeon.items.artifacts.MasterThievesArmband;
import dev.catailog.vanisheddungeon.items.artifacts.RewindConch;
import dev.catailog.vanisheddungeon.items.artifacts.SandalsOfNature;
import dev.catailog.vanisheddungeon.items.artifacts.TalismanOfForesight;
import dev.catailog.vanisheddungeon.items.artifacts.TimekeepersHourglass;
import dev.catailog.vanisheddungeon.items.artifacts.UnstableSpellbook;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.items.food.MysteryMeat;
import dev.catailog.vanisheddungeon.items.food.Pasty;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.PotionOfExperience;
import dev.catailog.vanisheddungeon.items.potions.PotionOfFrost;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHaste;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.PotionOfInvisibility;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLevitation;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLiquidFlame;
import dev.catailog.vanisheddungeon.items.potions.PotionOfMindVision;
import dev.catailog.vanisheddungeon.items.potions.PotionOfParalyticGas;
import dev.catailog.vanisheddungeon.items.potions.PotionOfPurity;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.potions.PotionOfToxicGas;
import dev.catailog.vanisheddungeon.items.potions.brews.Brew;
import dev.catailog.vanisheddungeon.items.potions.elixirs.Elixir;
import dev.catailog.vanisheddungeon.items.potions.exotic.ExoticPotion;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.rings.RingOfAccuracy;
import dev.catailog.vanisheddungeon.items.rings.RingOfArcana;
import dev.catailog.vanisheddungeon.items.rings.RingOfElements;
import dev.catailog.vanisheddungeon.items.rings.RingOfEnergy;
import dev.catailog.vanisheddungeon.items.rings.RingOfEvasion;
import dev.catailog.vanisheddungeon.items.rings.RingOfForce;
import dev.catailog.vanisheddungeon.items.rings.RingOfFuror;
import dev.catailog.vanisheddungeon.items.rings.RingOfHaste;
import dev.catailog.vanisheddungeon.items.rings.RingOfMight;
import dev.catailog.vanisheddungeon.items.rings.RingOfSharpshooting;
import dev.catailog.vanisheddungeon.items.rings.RingOfTenacity;
import dev.catailog.vanisheddungeon.items.rings.RingOfWealth;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfLullaby;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMagicMapping;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMirrorImage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRecharging;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRemoveCurse;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRetribution;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTerror;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTransmutation;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ExoticScroll;
import dev.catailog.vanisheddungeon.items.spells.Spell;
import dev.catailog.vanisheddungeon.items.stones.Runestone;
import dev.catailog.vanisheddungeon.items.stones.StoneOfAggression;
import dev.catailog.vanisheddungeon.items.stones.StoneOfAugmentation;
import dev.catailog.vanisheddungeon.items.stones.StoneOfBlast;
import dev.catailog.vanisheddungeon.items.stones.StoneOfBlink;
import dev.catailog.vanisheddungeon.items.stones.StoneOfClairvoyance;
import dev.catailog.vanisheddungeon.items.stones.StoneOfDeepSleep;
import dev.catailog.vanisheddungeon.items.stones.StoneOfDetectMagic;
import dev.catailog.vanisheddungeon.items.stones.StoneOfEnchantment;
import dev.catailog.vanisheddungeon.items.stones.StoneOfFear;
import dev.catailog.vanisheddungeon.items.stones.StoneOfFlock;
import dev.catailog.vanisheddungeon.items.stones.StoneOfIntuition;
import dev.catailog.vanisheddungeon.items.stones.StoneOfShock;
import dev.catailog.vanisheddungeon.items.trinkets.AlembicShard;
import dev.catailog.vanisheddungeon.items.trinkets.DoubleSidedAce;
import dev.catailog.vanisheddungeon.items.trinkets.EchoConch;
import dev.catailog.vanisheddungeon.items.trinkets.OldMapScrap;
import dev.catailog.vanisheddungeon.items.trinkets.ThreadOfRegret;
import dev.catailog.vanisheddungeon.items.trinkets.WatchmanLantern;
import dev.catailog.vanisheddungeon.items.trinkets.ChaoticCenser;
import dev.catailog.vanisheddungeon.items.trinkets.CrackedSpyglass;
import dev.catailog.vanisheddungeon.items.trinkets.DimensionalSundial;
import dev.catailog.vanisheddungeon.items.trinkets.ExoticCrystals;
import dev.catailog.vanisheddungeon.items.trinkets.EyeOfNewt;
import dev.catailog.vanisheddungeon.items.trinkets.FerretTuft;
import dev.catailog.vanisheddungeon.items.trinkets.MimicTooth;
import dev.catailog.vanisheddungeon.items.trinkets.MossyClump;
import dev.catailog.vanisheddungeon.items.trinkets.ParchmentScrap;
import dev.catailog.vanisheddungeon.items.trinkets.PetrifiedSeed;
import dev.catailog.vanisheddungeon.items.trinkets.RatSkull;
import dev.catailog.vanisheddungeon.items.trinkets.SaltCube;
import dev.catailog.vanisheddungeon.items.trinkets.ShardOfOblivion;
import dev.catailog.vanisheddungeon.items.trinkets.ThirteenLeafClover;
import dev.catailog.vanisheddungeon.items.trinkets.TrapMechanism;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.items.trinkets.VialOfBlood;
import dev.catailog.vanisheddungeon.items.trinkets.WondrousResin;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.items.wands.WandOfCorrosion;
import dev.catailog.vanisheddungeon.items.wands.WandOfCorruption;
import dev.catailog.vanisheddungeon.items.wands.WandOfDisintegration;
import dev.catailog.vanisheddungeon.items.wands.WandOfFireblast;
import dev.catailog.vanisheddungeon.items.wands.WandOfFrost;
import dev.catailog.vanisheddungeon.items.wands.WandOfLightning;
import dev.catailog.vanisheddungeon.items.wands.WandOfLivingEarth;
import dev.catailog.vanisheddungeon.items.wands.WandOfMagicMissile;
import dev.catailog.vanisheddungeon.items.wands.WandOfPrismaticLight;
import dev.catailog.vanisheddungeon.items.wands.WandOfRegrowth;
import dev.catailog.vanisheddungeon.items.wands.WandOfTransfusion;
import dev.catailog.vanisheddungeon.items.wands.WandOfWarding;
import dev.catailog.vanisheddungeon.items.weapon.melee.AssassinsBlade;
import dev.catailog.vanisheddungeon.items.weapon.melee.BattleAxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Billhook;
import dev.catailog.vanisheddungeon.items.weapon.melee.Crossbow;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dagger;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dirk;
import dev.catailog.vanisheddungeon.items.weapon.melee.Flail;
import dev.catailog.vanisheddungeon.items.weapon.melee.Gauntlet;
import dev.catailog.vanisheddungeon.items.weapon.melee.Glaive;
import dev.catailog.vanisheddungeon.items.weapon.melee.GreatTachi;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greataxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greatshield;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greatsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Halberd;
import dev.catailog.vanisheddungeon.items.weapon.melee.HandAxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.IronKnuckles;
import dev.catailog.vanisheddungeon.items.weapon.melee.Katana;
import dev.catailog.vanisheddungeon.items.weapon.melee.Katar;
import dev.catailog.vanisheddungeon.items.weapon.melee.KiteShield;
import dev.catailog.vanisheddungeon.items.weapon.melee.Kukri;
import dev.catailog.vanisheddungeon.items.weapon.melee.Longsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Mace;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.Quarterstaff;
import dev.catailog.vanisheddungeon.items.weapon.melee.RoundShield;
import dev.catailog.vanisheddungeon.items.weapon.melee.RunicBlade;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sai;
import dev.catailog.vanisheddungeon.items.weapon.melee.Scimitar;
import dev.catailog.vanisheddungeon.items.weapon.melee.ShadowBlade;
import dev.catailog.vanisheddungeon.items.weapon.melee.Shortsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sickle;
import dev.catailog.vanisheddungeon.items.weapon.melee.Spear;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Tonfa;
import dev.catailog.vanisheddungeon.items.weapon.melee.WarHammer;
import dev.catailog.vanisheddungeon.items.weapon.melee.WarScythe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Whip;
import dev.catailog.vanisheddungeon.items.weapon.melee.WoodenShield;
import dev.catailog.vanisheddungeon.items.weapon.melee.WornShortsword;
import dev.catailog.vanisheddungeon.items.weapon.missiles.Bolas;
import dev.catailog.vanisheddungeon.items.weapon.missiles.FishingSpear;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ForceCube;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HeavyBoomerang;
import dev.catailog.vanisheddungeon.items.weapon.missiles.Javelin;
import dev.catailog.vanisheddungeon.items.weapon.missiles.Kunai;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.OniRing;
import dev.catailog.vanisheddungeon.items.weapon.missiles.Shuriken;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingClub;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingHammer;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingKnife;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingMace;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingMorningStar;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingSickle;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingSpear;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingSpike;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingStone;
import dev.catailog.vanisheddungeon.items.weapon.missiles.Tomahawk;
import dev.catailog.vanisheddungeon.items.weapon.missiles.Trident;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.Dart;
import dev.catailog.vanisheddungeon.plants.Blindweed;
import dev.catailog.vanisheddungeon.plants.Earthroot;
import dev.catailog.vanisheddungeon.plants.Fadeleaf;
import dev.catailog.vanisheddungeon.plants.Firebloom;
import dev.catailog.vanisheddungeon.plants.Icecap;
import dev.catailog.vanisheddungeon.plants.Mageroyal;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.plants.Rotberry;
import dev.catailog.vanisheddungeon.plants.Sorrowmoss;
import dev.catailog.vanisheddungeon.plants.Starflower;
import dev.catailog.vanisheddungeon.plants.Stormvine;
import dev.catailog.vanisheddungeon.plants.Sungrass;
import dev.catailog.vanisheddungeon.plants.Swiftthistle;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class Generator {

	public enum Category {
		TRINKET ( 0, 0, Trinket.class),

		WEAPON	( 2, 2, MeleeWeapon.class),
		WEP_T1	( 0, 0, MeleeWeapon.class),
		WEP_T2	( 0, 0, MeleeWeapon.class),
		WEP_T3	( 0, 0, MeleeWeapon.class),
		WEP_T4	( 0, 0, MeleeWeapon.class),
		WEP_T5	( 0, 0, MeleeWeapon.class),
		
		ARMOR	( 2, 1, Armor.class ),
		
		MISSILE ( 1, 2, MissileWeapon.class ),
		MIS_T1  ( 0, 0, MissileWeapon.class ),
		MIS_T2  ( 0, 0, MissileWeapon.class ),
		MIS_T3  ( 0, 0, MissileWeapon.class ),
		MIS_T4  ( 0, 0, MissileWeapon.class ),
		MIS_T5  ( 0, 0, MissileWeapon.class ),
		
		WAND	( 1, 1, Wand.class ),
		RING	( 1, 0, Ring.class ),
		ARTIFACT( 0, 1, Artifact.class),
		
		FOOD	( 0, 0, Food.class ),
		
		POTION	( 8, 8, Potion.class ),
		SEED	( 1, 1, Plant.Seed.class ),
		
		SCROLL	( 8, 8, Scroll.class ),
		STONE   ( 1, 1, Runestone.class),
		
		GOLD	( 10, 10,   Gold.class );
		
		public Class<?>[] classes;

		//some item types use a deck-based system, where the probs decrement as items are picked
		// until they are all 0, and then they reset. Those generator classes should define
		// defaultProbs. If defaultProbs is null then a deck system isn't used.
		//Artifacts in particular don't reset, no duplicates!
		public float[] probs;
		public float[] defaultProbs = null;

		//some items types have two decks and swap between them
		// this enforces more consistency while still allowing for better precision
		public float[] defaultProbs2 = null;
		public boolean using2ndProbs = false;
		//but in such cases we still need a reference to the full deck in case of non-deck generation
		public float[] defaultProbsTotal = null;

		//These variables are used as a part of the deck system, to ensure that drops are consistent
		// regardless of when they occur (either as part of seeded levelgen, or random item drops)
		public Long seed = null;
		public int dropped = 0;

		//game has two decks of 35 items for overall category probs
		//one deck has a ring and extra armor, the other has an artifact and extra thrown weapon
		//Note that pure random drops only happen as part of levelgen atm, so no seed is needed here
		public float firstProb;
		public float secondProb;
		public Class<? extends Item> superClass;
		
		private Category( float firstProb, float secondProb, Class<? extends Item> superClass ) {
			this.firstProb = firstProb;
			this.secondProb = secondProb;
			this.superClass = superClass;
		}

		//some generator categories can have ordering within that category as well
		// note that sub category ordering doesn't need to always include items that belong
		// to that categories superclass, e.g. bombs are ordered within thrown weapons
		private static HashMap<Class, ArrayList<Class>> subOrderings = new HashMap<>();
		static {
			subOrderings.put(Trinket.class, new ArrayList<>(Arrays.asList(Trinket.class, TrinketCatalyst.class)));
			subOrderings.put(MissileWeapon.class, new ArrayList<>(Arrays.asList(MissileWeapon.class, Bomb.class)));
			subOrderings.put(Potion.class, new ArrayList<>(Arrays.asList(Waterskin.class, Potion.class, ExoticPotion.class, Brew.class, Elixir.class, LiquidMetal.class)));
			subOrderings.put(Scroll.class, new ArrayList<>(Arrays.asList(Scroll.class, ExoticScroll.class, Spell.class, ArcaneResin.class)));
		}

		//in case there are multiple matches, this will return the latest match
		public static int order( Item item ) {
			int catResult = -1, subResult = 0;
			for (int i=0; i < values().length; i++) {
				ArrayList<Class> subOrdering = subOrderings.get(values()[i].superClass);
				if (subOrdering != null){
					for (int j=0; j < subOrdering.size(); j++){
						if (subOrdering.get(j).isInstance(item)){
							catResult = i;
							subResult = j;
						}
					}
				} else {
					if (values()[i].superClass.isInstance(item)) {
						catResult = i;
						subResult = 0;
					}
				}
			}
			if (catResult != -1) return catResult*100 + subResult;

			//items without a category-defined order are sorted based on the spritesheet
			return Short.MAX_VALUE+item.image();
		}

		static {
			GOLD.classes = new Class<?>[]{
					Gold.class };
			GOLD.probs = new float[]{ 1 };
			
			POTION.classes = new Class<?>[]{
					PotionOfStrength.class, //2 drop every chapter, see Dungeon.posNeeded()
					PotionOfHealing.class,
					PotionOfMindVision.class,
					PotionOfFrost.class,
					PotionOfLiquidFlame.class,
					PotionOfToxicGas.class,
					PotionOfHaste.class,
					PotionOfInvisibility.class,
					PotionOfLevitation.class,
					PotionOfParalyticGas.class,
					PotionOfPurity.class,
					PotionOfExperience.class};
			POTION.defaultProbs  = new float[]{ 0, 3, 2, 1, 2, 1, 1, 1, 1, 1, 1, 1 };
			POTION.defaultProbs2 = new float[]{ 0, 3, 2, 2, 1, 2, 1, 1, 1, 1, 1, 0 };
			POTION.probs = POTION.defaultProbs.clone();
			
			SEED.classes = new Class<?>[]{
					Rotberry.Seed.class, //quest item
					Sungrass.Seed.class,
					Fadeleaf.Seed.class,
					Icecap.Seed.class,
					Firebloom.Seed.class,
					Sorrowmoss.Seed.class,
					Swiftthistle.Seed.class,
					Blindweed.Seed.class,
					Stormvine.Seed.class,
					Earthroot.Seed.class,
					Mageroyal.Seed.class,
					Starflower.Seed.class};
			SEED.defaultProbs = new float[]{ 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1 };
			SEED.probs = SEED.defaultProbs.clone();
			
			SCROLL.classes = new Class<?>[]{
					ScrollOfUpgrade.class, //3 drop every chapter, see Dungeon.souNeeded()
					ScrollOfIdentify.class,
					ScrollOfRemoveCurse.class,
					ScrollOfMirrorImage.class,
					ScrollOfRecharging.class,
					ScrollOfTeleportation.class,
					ScrollOfLullaby.class,
					ScrollOfMagicMapping.class,
					ScrollOfRage.class,
					ScrollOfRetribution.class,
					ScrollOfTerror.class,
					ScrollOfTransmutation.class
			};
			SCROLL.defaultProbs  = new float[]{ 0, 3, 2, 1, 2, 1, 1, 1, 1, 1, 1, 1 };
			SCROLL.defaultProbs2 = new float[]{ 0, 3, 2, 2, 1, 2, 1, 1, 1, 1, 1, 0 };
			SCROLL.probs = SCROLL.defaultProbs.clone();
			
			STONE.classes = new Class<?>[]{
					StoneOfEnchantment.class,   //1 is guaranteed to drop on floors 6-19
					StoneOfIntuition.class,     //1 additional stone is also dropped on floors 1-3
					StoneOfDetectMagic.class,
					StoneOfFlock.class,
					StoneOfShock.class,
					StoneOfBlink.class,
					StoneOfDeepSleep.class,
					StoneOfClairvoyance.class,
					StoneOfAggression.class,
					StoneOfBlast.class,
					StoneOfFear.class,
					StoneOfAugmentation.class  //1 is sold in each shop
			};
			STONE.defaultProbs = new float[]{ 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 0 };
			STONE.probs = STONE.defaultProbs.clone();

			WAND.classes = new Class<?>[]{
					WandOfMagicMissile.class,
					WandOfLightning.class,
					WandOfDisintegration.class,
					WandOfFireblast.class,
					WandOfCorrosion.class,
					WandOfBlastWave.class,
					WandOfLivingEarth.class,
					WandOfFrost.class,
					WandOfPrismaticLight.class,
					WandOfWarding.class,
					WandOfTransfusion.class,
					WandOfCorruption.class,
					WandOfRegrowth.class };
			WAND.defaultProbs = new float[]{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 };
			WAND.probs = WAND.defaultProbs.clone();
			
			//see generator.randomWeapon
			WEAPON.classes = new Class<?>[]{};
			WEAPON.probs = new float[]{};
			
			//1티어는 시작 무기만 둔다. 변환 주문서, 투기장 교환, 도감이 모두 이 목록을 본다
			WEP_T1.classes = new Class<?>[]{
					WornShortsword.class,
					Dagger.class
			};
			WEP_T1.defaultProbs = new float[]{ 2, 2 };
			WEP_T1.probs = WEP_T1.defaultProbs.clone();
			
			WEP_T2.classes = new Class<?>[]{
					Shortsword.class,
					HandAxe.class,
					Spear.class,
					Quarterstaff.class,
					Dirk.class,
					Sickle.class,
					Pickaxe.class,
					IronKnuckles.class,
					WoodenShield.class
			};
			WEP_T2.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 0, 2, 2 };
			WEP_T2.probs = WEP_T2.defaultProbs.clone();
			
			WEP_T3.classes = new Class<?>[]{
					Sword.class,
					Mace.class,
					Scimitar.class,
					RoundShield.class,
					Sai.class,
					Whip.class,
					Kukri.class,
					Tonfa.class,
					Billhook.class
			};
			WEP_T3.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2, 2, 2 };
			WEP_T3.probs = WEP_T3.defaultProbs.clone();
			
			WEP_T4.classes = new Class<?>[]{
					Longsword.class,
					BattleAxe.class,
					Flail.class,
					RunicBlade.class,
					AssassinsBlade.class,
					Crossbow.class,
					Katana.class,
					Katar.class,
					Glaive.class,
					KiteShield.class
			};
			WEP_T4.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 };
			WEP_T4.probs = WEP_T4.defaultProbs.clone();
			
			WEP_T5.classes = new Class<?>[]{
					Greatsword.class,
					WarHammer.class,
					Greataxe.class,
					Greatshield.class,
					Gauntlet.class,
					WarScythe.class,
					ShadowBlade.class,
					GreatTachi.class,
					Halberd.class
			};
			WEP_T5.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2, 2, 2 };
			WEP_T5.probs = WEP_T5.defaultProbs.clone();
			
			//see Generator.randomArmor
			ARMOR.classes = new Class<?>[]{
					ClothArmor.class,
					LeatherArmor.class,
					MailArmor.class,
					ScaleArmor.class,
					PlateArmor.class,
					RatKingArmor.class
			};
			ARMOR.probs = new float[]{ 1, 1, 1, 1, 1, 0 };
			
			//see Generator.randomMissile
			MISSILE.classes = new Class<?>[]{};
			MISSILE.probs = new float[]{};
			
			MIS_T1.classes = new Class<?>[]{
					ThrowingStone.class,
					ThrowingKnife.class,
					ThrowingSpike.class,
					Dart.class
			};
			MIS_T1.defaultProbs = new float[]{ 3, 3, 3, 0 };
			MIS_T1.probs = MIS_T1.defaultProbs.clone();
			
			MIS_T2.classes = new Class<?>[]{
					FishingSpear.class,
					ThrowingClub.class,
					Shuriken.class
			};
			MIS_T2.defaultProbs = new float[]{ 3, 3, 3 };
			MIS_T2.probs = MIS_T2.defaultProbs.clone();
			
			MIS_T3.classes = new Class<?>[]{
					ThrowingSpear.class,
					Kunai.class,
					Bolas.class,
					ThrowingMace.class
			};
			MIS_T3.defaultProbs = new float[]{ 3, 3, 3, 3 };
			MIS_T3.probs = MIS_T3.defaultProbs.clone();
			
			MIS_T4.classes = new Class<?>[]{
					Javelin.class,
					Tomahawk.class,
					HeavyBoomerang.class,
					ThrowingSickle.class,
					ThrowingMorningStar.class
			};
			MIS_T4.defaultProbs = new float[]{ 3, 3, 3, 3, 3 };
			MIS_T4.probs = MIS_T4.defaultProbs.clone();
			
			MIS_T5.classes = new Class<?>[]{
					Trident.class,
					ThrowingHammer.class,
					ForceCube.class,
					OniRing.class
			};
			MIS_T5.defaultProbs = new float[]{ 3, 3, 3, 3 };
			MIS_T5.probs = MIS_T5.defaultProbs.clone();
			
			FOOD.classes = new Class<?>[]{
					Food.class,
					Pasty.class,
					MysteryMeat.class };
			FOOD.defaultProbs = new float[]{ 4, 1, 0 };
			FOOD.probs = FOOD.defaultProbs.clone();
			
			RING.classes = new Class<?>[]{
					RingOfAccuracy.class,
					RingOfArcana.class,
					RingOfElements.class,
					RingOfEnergy.class,
					RingOfEvasion.class,
					RingOfForce.class,
					RingOfFuror.class,
					RingOfHaste.class,
					RingOfMight.class,
					RingOfSharpshooting.class,
					RingOfTenacity.class,
					RingOfWealth.class};
			RING.defaultProbs = new float[]{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 };
			RING.probs = RING.defaultProbs.clone();
			
			ARTIFACT.classes = new Class<?>[]{
					AlchemistsToolkit.class,
					ChaliceOfBlood.class,
					CloakOfShadows.class,
					DriedRose.class,
					EtherealChains.class,
					HornOfPlenty.class,
					MasterThievesArmband.class,
					SandalsOfNature.class,
					TalismanOfForesight.class,
					TimekeepersHourglass.class,
					UnstableSpellbook.class,
					DebtLedger.class,
					RewindConch.class,
					GluttonStomach.class,
					ExchangeBox.class,
					HungryPurse.class,
					HermitBell.class
			};
			//그림자의 망토는 시작 아이템
			ARTIFACT.defaultProbs = new float[]{ 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			ARTIFACT.probs = ARTIFACT.defaultProbs.clone();

			//Trinkets are unique like artifacts, but unlike them you can only have one at once
			//So we don't need the same enforcement of uniqueness
			TRINKET.classes = new Class<?>[]{
					RatSkull.class,
					ParchmentScrap.class,
					PetrifiedSeed.class,
					ExoticCrystals.class,
					MossyClump.class,
					DimensionalSundial.class,
					ThirteenLeafClover.class,
					TrapMechanism.class,
					MimicTooth.class,
					WondrousResin.class,
					EyeOfNewt.class,
					SaltCube.class,
					VialOfBlood.class,
					ShardOfOblivion.class,
					ChaoticCenser.class,
					FerretTuft.class,
					CrackedSpyglass.class,
					AlembicShard.class,
					OldMapScrap.class,
					EchoConch.class,
					WatchmanLantern.class,
					ThreadOfRegret.class,
					DoubleSidedAce.class
			};
			TRINKET.defaultProbs = new float[]{ 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			TRINKET.probs = TRINKET.defaultProbs.clone();

			for (Category cat : Category.values()){
				if (cat.defaultProbs2 != null){
					cat.defaultProbsTotal = new float[cat.defaultProbs.length];
					for (int i = 0; i < cat.defaultProbs.length; i++){
						cat.defaultProbsTotal[i] = cat.defaultProbs[i] + cat.defaultProbs2[i];
					}
				}
			}
		}
	}

	private static final float[][] floorSetTierProbs = new float[][] {
			{0, 75, 20,  4,  1},
			{0, 25, 50, 20,  5},
			{0,  0, 40, 50, 10},
			{0,  0, 20, 40, 40},
			{0,  0,  0, 20, 80}
	};

	//투척 무기만 1티어(투척용 돌, 칼, 대못)도 나옴. 방어구와 근접 무기는 위 표 그대로
	private static final float[][] missileTierProbs = new float[][] {
			{10, 75, 20,  4,  1},
			{10, 25, 50, 20,  5},
			{10,  0, 40, 50, 10},
			{10,  0, 20, 40, 40},
			{10,  0,  0, 20, 80}
	};

	private static boolean usingFirstDeck = false;
	private static LinkedHashMap<Category,Float> defaultCatProbs = new LinkedHashMap<>();
	private static LinkedHashMap<Category,Float> categoryProbs = new LinkedHashMap<>();

	//던전에서 나올 수 있는 장비나 장신구인지. 목록에는 있어도 확률이 0인 것이 있다
	public static boolean generates( Class<?> item ) {
		for (Category cat : new Category[]{ Category.WAND, Category.RING, Category.ARTIFACT, Category.TRINKET }) {
			if (dealt( cat, item )) return true;
		}
		for (int tier = 0; tier < wepTiers.length; tier++) {
			if (reached( floorSetTierProbs, tier ) && (dealt( wepTiers[tier], item ) || Category.ARMOR.classes[tier] == item)) return true;
			if (reached( missileTierProbs, tier ) && dealt( misTiers[tier], item )) return true;
		}
		return false;
	}

	private static boolean dealt( Category cat, Class<?> item ) {
		for (int i = 0; i < cat.classes.length; i++) if (cat.classes[i] == item) return cat.defaultProbs[i] > 0;
		return false;
	}

	private static boolean reached( float[][] tierProbs, int tier ) {
		for (float[] floorSet : tierProbs) if (floorSet[tier] > 0) return true;
		return false;
	}

	public static void fullReset() {
		usingFirstDeck = Random.Int(2) == 0;
		generalReset();
		for (Category cat : Category.values()) {
			cat.using2ndProbs =  cat.defaultProbs2 != null && Random.Int(2) == 0;
			reset(cat);
			if (cat.defaultProbs != null) {
				cat.seed = Random.Long();
				cat.dropped = 0;
			}
		}
	}

	public static void generalReset(){
		for (Category cat : Category.values()) {
			categoryProbs.put( cat, usingFirstDeck ? cat.firstProb : cat.secondProb );
			defaultCatProbs.put( cat, cat.firstProb + cat.secondProb );
		}
	}

	public static void reset(Category cat){
		if (cat.defaultProbs != null) {
			if (cat.defaultProbs2 != null){
				cat.using2ndProbs = !cat.using2ndProbs;
				cat.probs = cat.using2ndProbs ? cat.defaultProbs2.clone() : cat.defaultProbs.clone();
			} else {
				cat.probs = cat.defaultProbs.clone();
			}
		}
	}

	//reverts changes to drop chances generates by this item
	//equivalent of shuffling the card back into the deck, does not preserve order!
	public static void undoDrop(Item item){
		undoDrop(item.getClass());
	}

	public static void undoDrop(Class cls){
		for (Category cat : Category.values()){
			if (cat.superClass.isAssignableFrom(cls)){
				if (cat.defaultProbs == null) continue;
				for (int i = 0; i < cat.classes.length; i++){
					if (cls == cat.classes[i]){
						cat.probs[i]++;
					}
				}
			}
		}
	}
	
	public static Item random() {
		Category cat = Random.chances( categoryProbs );
		if (cat == null){
			usingFirstDeck = !usingFirstDeck;
			generalReset();
			cat = Random.chances( categoryProbs );
		}
		categoryProbs.put( cat, categoryProbs.get( cat ) - 1);

		if (cat == Category.SEED) {
			//We specifically use defaults for seeds here because, unlike other item categories
			// their predominant source of drops is grass, not levelgen. This way the majority
			// of seed drops still use a deck, but the few that are spawned by levelgen are consistent
			return randomUsingDefaults(cat);
		} else {
			return random(cat);
		}
	}

	public static Item randomUsingDefaults(){
		return randomUsingDefaults(Random.chances( defaultCatProbs ));
	}
	
	private static final long SPARE_RING_SALT = 9203L;

	public static Item random( Category cat ) {
		switch (cat) {
			case ARMOR:
				return randomArmor();
			case WEAPON:
				return randomWeapon();
			case MISSILE:
				return randomMissile();
			case ARTIFACT:
				Item item = randomArtifact();
				if (item != null) return item;
				//if we're out of artifacts, return a ring instead.
				//유물이 언제 바닥나는지는 진행을 따르므로, 유물이 나왔을 때(저주 굴림 한 번)와 똑같이 뽑고 반지는 따로 굴린다
				Random.Float();
				Random.pushGenerator(Dungeon.seed + SPARE_RING_SALT*cat.dropped);
				Item ring = randomUsingDefaults(Category.RING);
				Random.popGenerator();
				return ring;
			default:
				if (cat.defaultProbs != null && cat.seed != null){
					Random.pushGenerator(cat.seed);
					for (int i = 0; i < cat.dropped; i++) Random.Long();
				}

				int i = Random.chances(cat.probs);
				if (i == -1) {
					reset(cat);
					i = Random.chances(cat.probs);
				}
				if (cat.defaultProbs != null) cat.probs[i]--;
				Class<?> itemCls = cat.classes[i];

				if (cat.defaultProbs != null && cat.seed != null){
					Random.popGenerator();
					cat.dropped++;
				}

				if (ExoticPotion.regToExo.containsKey(itemCls)){
					if (Random.Float() < ExoticCrystals.consumableExoticChance()){
						itemCls = ExoticPotion.regToExo.get(itemCls);
					}
				} else if (ExoticScroll.regToExo.containsKey(itemCls)){
					if (Random.Float() < ExoticCrystals.consumableExoticChance()){
						itemCls = ExoticScroll.regToExo.get(itemCls);
					}
				}

				return ((Item) Reflection.newInstance(itemCls)).random();
		}
	}

	//overrides any deck systems and always uses default probs
	// except for artifacts, which must always use a deck
	public static Item randomUsingDefaults( Category cat ){
		if (cat == Category.WEAPON){
			return randomWeapon(true);
		} else if (cat == Category.MISSILE){
			return randomMissile(true);
		} else if (cat.defaultProbs == null || cat == Category.ARTIFACT) {
			return random(cat);
		} else if (cat.defaultProbsTotal != null){
			return ((Item) Reflection.newInstance(cat.classes[Random.chances(cat.defaultProbsTotal)])).random();
		} else {
			Class<?> itemCls = cat.classes[Random.chances(cat.defaultProbs)];

			if (ExoticPotion.regToExo.containsKey(itemCls)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					itemCls = ExoticPotion.regToExo.get(itemCls);
				}
			} else if (ExoticScroll.regToExo.containsKey(itemCls)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					itemCls = ExoticScroll.regToExo.get(itemCls);
				}
			}

			return ((Item) Reflection.newInstance(itemCls)).random();
		}
	}
	
	public static Item random( Class<? extends Item> cl ) {
		return Reflection.newInstance(cl).random();
	}

	public static Armor randomArmor(){
		return randomArmor(Dungeon.depth / 5);
	}
	
	public static Armor randomArmor(int floorSet) {

		floorSet = (int)GameMath.gate(0, floorSet, floorSetTierProbs.length-1);
		
		Armor a = (Armor)Reflection.newInstance(Category.ARMOR.classes[Random.chances(floorSetTierProbs[floorSet])]);
		a.random();
		return a;
	}

	public static final Category[] wepTiers = new Category[]{
			Category.WEP_T1,
			Category.WEP_T2,
			Category.WEP_T3,
			Category.WEP_T4,
			Category.WEP_T5
	};

	public static MeleeWeapon randomWeapon(){
		return randomWeapon(Dungeon.depth / 5);
	}

	public static MeleeWeapon randomWeapon(int floorSet) {
		return randomWeapon(floorSet, false);
	}

	public static MeleeWeapon randomWeapon(boolean useDefaults) {
		return randomWeapon(Dungeon.depth / 5, useDefaults);
	}
	
	public static MeleeWeapon randomWeapon(int floorSet, boolean useDefaults) {

		floorSet = (int)GameMath.gate(0, floorSet, floorSetTierProbs.length-1);

		MeleeWeapon w;
		if (useDefaults){
			w = (MeleeWeapon) randomUsingDefaults(wepTiers[Random.chances(floorSetTierProbs[floorSet])]);
		} else {
			w = (MeleeWeapon) random(wepTiers[Random.chances(floorSetTierProbs[floorSet])]);
		}
		return w;
	}
	
	public static final Category[] misTiers = new Category[]{
			Category.MIS_T1,
			Category.MIS_T2,
			Category.MIS_T3,
			Category.MIS_T4,
			Category.MIS_T5
	};
	
	public static MissileWeapon randomMissile(){
		return randomMissile(Dungeon.depth / 5);
	}

	public static MissileWeapon randomMissile(int floorSet) {
		return randomMissile(floorSet, false);
	}

	public static MissileWeapon randomMissile(boolean useDefaults) {
		return randomMissile(Dungeon.depth / 5, useDefaults);
	}

	public static MissileWeapon randomMissile(int floorSet, boolean useDefaults) {
		
		floorSet = (int)GameMath.gate(0, floorSet, missileTierProbs.length-1);

		MissileWeapon w;
		if (useDefaults){
			w = (MissileWeapon)randomUsingDefaults(misTiers[Random.chances(missileTierProbs[floorSet])]);
		} else {
			w = (MissileWeapon)random(misTiers[Random.chances(missileTierProbs[floorSet])]);
		}
		return w;
	}

	//enforces uniqueness of artifacts throughout a run.
	public static Artifact randomArtifact() {

		Category cat = Category.ARTIFACT;

		if (cat.defaultProbs != null && cat.seed != null){
			Random.pushGenerator(cat.seed);
			for (int i = 0; i < cat.dropped; i++) Random.Long();
		}

		int i = Random.chances( cat.probs );

		if (cat.defaultProbs != null && cat.seed != null){
			Random.popGenerator();
			cat.dropped++;
		}

		//if no artifacts are left, return null
		if (i == -1){
			return null;
		}

		cat.probs[i]--;
		return (Artifact) Reflection.newInstance((Class<? extends Artifact>) cat.classes[i]).random();

	}

	//고르기 전에 보여 줄 유물. 다시 불러도 같은 유물이 나오고, 받을 때 removeArtifact로 목록에서 뺀다
	public static Artifact previewArtifact() {
		int dropped = Category.ARTIFACT.dropped;
		Artifact artifact = randomArtifact();
		if (artifact != null) undoDrop(artifact);
		Category.ARTIFACT.dropped = dropped;
		return artifact;
	}

	public static boolean removeArtifact(Class<?extends Artifact> artifact) {
		Category cat = Category.ARTIFACT;
		for (int i = 0; i < cat.classes.length; i++){
			if (cat.classes[i].equals(artifact) && cat.probs[i] > 0) {
				cat.probs[i] = 0;
				return true;
			}
		}
		return false;
	}

	private static final String FIRST_DECK = "first_deck";
	private static final String GENERAL_PROBS = "general_probs";
	private static final String CATEGORY_PROBS = "_probs";
	private static final String CATEGORY_USING_PROBS2 = "_using_probs2";
	private static final String CATEGORY_SEED = "_seed";
	private static final String CATEGORY_DROPPED = "_dropped";

	//이 표시가 없는 세이브는 마법사 지팡이(1단계 무기 1번), 성서(유물 5번), 해골 열쇠(유물 9번)가 표에 있던 때의 것이라 그 칸을 빼고 읽는다
	private static final String TRIMMED_TABLES = "trimmed_tables";
	private static final int LEGACY_STAFF_INDEX = 1;
	private static final int LEGACY_TOME_INDEX = 5;
	private static final int LEGACY_SKELETON_KEY_INDEX = 9;

	private static float[] withoutIndex( float[] probs, int index ){
		if (probs.length <= index) return probs;
		float[] result = new float[probs.length-1];
		System.arraycopy(probs, 0, result, 0, index);
		System.arraycopy(probs, index+1, result, index, result.length-index);
		return result;
	}

	public static void storeInBundle(Bundle bundle) {
		bundle.put(FIRST_DECK, usingFirstDeck);
		bundle.put(TRIMMED_TABLES, true);

		Float[] genProbs = categoryProbs.values().toArray(new Float[0]);
		float[] storeProbs = new float[genProbs.length];
		for (int i = 0; i < storeProbs.length; i++){
			storeProbs[i] = genProbs[i];
		}
		bundle.put( GENERAL_PROBS, storeProbs);

		for (Category cat : Category.values()){
			if (cat.defaultProbs == null) continue;

			bundle.put(cat.name().toLowerCase() + CATEGORY_PROBS, cat.probs);

			if (cat.defaultProbs2 != null){
				bundle.put(cat.name().toLowerCase() + CATEGORY_USING_PROBS2, cat.using2ndProbs);
			}

			if (cat.seed != null) {
				bundle.put(cat.name().toLowerCase() + CATEGORY_SEED, cat.seed);
				bundle.put(cat.name().toLowerCase() + CATEGORY_DROPPED, cat.dropped);
			}
		}
	}

	public static void restoreFromBundle(Bundle bundle) {
		fullReset();

		usingFirstDeck = bundle.getBoolean(FIRST_DECK);
		boolean legacyTables = !bundle.getBoolean(TRIMMED_TABLES);

		if (bundle.contains(GENERAL_PROBS)){
			float[] probs = bundle.getFloatArray(GENERAL_PROBS);
			if (probs.length == Category.values().length) {
				for (int i = 0; i < probs.length; i++) {
					categoryProbs.put(Category.values()[i], probs[i]);
				}
			}
		}

		for (Category cat : Category.values()){
			if (bundle.contains(cat.name().toLowerCase() + CATEGORY_PROBS)){
				float[] probs = bundle.getFloatArray(cat.name().toLowerCase() + CATEGORY_PROBS);
				if (legacyTables && cat == Category.WEP_T1){
					probs = withoutIndex(probs, LEGACY_STAFF_INDEX);
				} else if (legacyTables && cat == Category.ARTIFACT){
					probs = withoutIndex(withoutIndex(probs, LEGACY_SKELETON_KEY_INDEX), LEGACY_TOME_INDEX);
				}
				if (cat.defaultProbs != null && probs.length == cat.defaultProbs.length){
					cat.probs = probs;
				}
				if (bundle.contains(cat.name().toLowerCase() + CATEGORY_USING_PROBS2)){
					cat.using2ndProbs = bundle.getBoolean(cat.name().toLowerCase() + CATEGORY_USING_PROBS2);
				} else {
					cat.using2ndProbs = false;
				}
				if (bundle.contains(cat.name().toLowerCase() + CATEGORY_SEED)){
					cat.seed = bundle.getLong(cat.name().toLowerCase() + CATEGORY_SEED);
					cat.dropped = bundle.getInt(cat.name().toLowerCase() + CATEGORY_DROPPED);
				}

				//세이브 이후 목록 끝에 추가된 유물은 기본 확률을 유지
				if (cat == Category.ARTIFACT && probs.length < cat.defaultProbs.length){
					System.arraycopy(probs, 0, cat.probs, 0, probs.length);
				}

			}
		}
		
	}
}

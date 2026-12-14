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

package dev.catailog.vanisheddungeon.journal;

import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfImmunity;
import dev.catailog.vanisheddungeon.items.bombs.NullifyingBomb;
import dev.catailog.vanisheddungeon.items.bombs.AppraisalBomb;
import dev.catailog.vanisheddungeon.items.bombs.ScatterBomb;
import dev.catailog.vanisheddungeon.items.bombs.BreachBomb;
import dev.catailog.vanisheddungeon.items.bombs.FlashBomb;
import dev.catailog.vanisheddungeon.items.bombs.PanicBomb;
import dev.catailog.vanisheddungeon.items.bombs.ShockBomb;
import dev.catailog.vanisheddungeon.items.bombs.SlumberBomb;
import dev.catailog.vanisheddungeon.items.bombs.ParalysisBomb;
import dev.catailog.vanisheddungeon.items.bombs.GasBomb;
import dev.catailog.vanisheddungeon.items.bombs.TrackingBomb;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfInsight;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfStealth;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfAgility;
import dev.catailog.vanisheddungeon.items.potions.brews.WardingBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.BedlamBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.DecoyBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.SluggishBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.BewilderingBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.RenewalBrew;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.Ankh;
import dev.catailog.vanisheddungeon.items.ArcaneResin;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.CinderMask;
import dev.catailog.vanisheddungeon.items.Dewdrop;
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.EnergyCrystal;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.GorgonMonocle;
import dev.catailog.vanisheddungeon.items.IasonSeal;
import dev.catailog.vanisheddungeon.items.Honeypot;
import dev.catailog.vanisheddungeon.items.KingsCrown;
import dev.catailog.vanisheddungeon.items.LiquidMetal;
import dev.catailog.vanisheddungeon.items.MoiraiSpindle;
import dev.catailog.vanisheddungeon.items.PocketWatch;
import dev.catailog.vanisheddungeon.items.PangaionHeartstone;
import dev.catailog.vanisheddungeon.items.SisyphusShard;
import dev.catailog.vanisheddungeon.items.SmintheusCrown;
import dev.catailog.vanisheddungeon.items.CoreFlameSuppressor;
import dev.catailog.vanisheddungeon.items.Stylus;
import dev.catailog.vanisheddungeon.items.TengusMask;
import dev.catailog.vanisheddungeon.items.Torch;
import dev.catailog.vanisheddungeon.items.Waterskin;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.artifacts.SecondHeart;
import dev.catailog.vanisheddungeon.items.bags.MagicalHolster;
import dev.catailog.vanisheddungeon.items.bags.PotionBandolier;
import dev.catailog.vanisheddungeon.items.bags.ScrollHolder;
import dev.catailog.vanisheddungeon.items.bags.VelvetPouch;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.bombs.Firebomb;
import dev.catailog.vanisheddungeon.items.bombs.FrostBomb;
import dev.catailog.vanisheddungeon.items.bombs.GlueBomb;
import dev.catailog.vanisheddungeon.items.bombs.HolyBomb;
import dev.catailog.vanisheddungeon.items.bombs.LiftBomb;
import dev.catailog.vanisheddungeon.items.bombs.Noisemaker;
import dev.catailog.vanisheddungeon.items.bombs.RegrowthBomb;
import dev.catailog.vanisheddungeon.items.bombs.SmokeBomb;
import dev.catailog.vanisheddungeon.items.bombs.WoollyBomb;
import dev.catailog.vanisheddungeon.items.food.Berry;
import dev.catailog.vanisheddungeon.items.food.Blandfruit;
import dev.catailog.vanisheddungeon.items.food.ChargrilledMeat;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.items.food.FrozenCarpaccio;
import dev.catailog.vanisheddungeon.items.food.MeatPie;
import dev.catailog.vanisheddungeon.items.food.MysteryMeat;
import dev.catailog.vanisheddungeon.items.food.Pasty;
import dev.catailog.vanisheddungeon.items.food.PhantomMeat;
import dev.catailog.vanisheddungeon.items.food.SmallRation;
import dev.catailog.vanisheddungeon.items.food.StewedMeat;
import dev.catailog.vanisheddungeon.items.food.SupplyRation;
import dev.catailog.vanisheddungeon.items.keys.CrystalKey;
import dev.catailog.vanisheddungeon.items.keys.GoldenKey;
import dev.catailog.vanisheddungeon.items.keys.IronKey;
import dev.catailog.vanisheddungeon.items.keys.WornKey;
import dev.catailog.vanisheddungeon.items.potions.brews.AquaBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.BlizzardBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.CausticBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.InfernalBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.ShockingBrew;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfRapidHealing;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfArcaneArmor;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfFeatherFall;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfIcyTouch;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfMight;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfToxicEssence;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfTreasureSense;
import dev.catailog.vanisheddungeon.items.potions.exotic.ExoticPotion;
import dev.catailog.vanisheddungeon.items.quest.CaptainMedal;
import dev.catailog.vanisheddungeon.items.quest.CeremonialCandle;
import dev.catailog.vanisheddungeon.items.quest.ChitinShard;
import dev.catailog.vanisheddungeon.items.quest.ForbiddenLedger;
import dev.catailog.vanisheddungeon.items.quest.WardenKeys;
import dev.catailog.vanisheddungeon.items.quest.CorpseDust;
import dev.catailog.vanisheddungeon.items.quest.DarkGold;
import dev.catailog.vanisheddungeon.items.quest.QuartzOre;
import dev.catailog.vanisheddungeon.items.quest.DwarfToken;
import dev.catailog.vanisheddungeon.items.quest.Embers;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.quest.ImpStatue;
import dev.catailog.vanisheddungeon.items.quest.VaultBeacon;
import dev.catailog.vanisheddungeon.items.quest.GooBlob;
import dev.catailog.vanisheddungeon.items.quest.MetalShard;
import dev.catailog.vanisheddungeon.items.remains.BowFragment;
import dev.catailog.vanisheddungeon.items.remains.BrokenHilt;
import dev.catailog.vanisheddungeon.items.remains.BrokenStaff;
import dev.catailog.vanisheddungeon.items.remains.CloakScrap;
import dev.catailog.vanisheddungeon.items.remains.SealShard;
import dev.catailog.vanisheddungeon.items.remains.TornPage;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ExoticScroll;
import dev.catailog.vanisheddungeon.items.spells.Alchemize;
import dev.catailog.vanisheddungeon.items.spells.BeaconOfReturning;
import dev.catailog.vanisheddungeon.items.spells.CurseInfusion;
import dev.catailog.vanisheddungeon.items.spells.MagicalInfusion;
import dev.catailog.vanisheddungeon.items.spells.PhaseShift;
import dev.catailog.vanisheddungeon.items.spells.ReclaimTrap;
import dev.catailog.vanisheddungeon.items.spells.Recycle;
import dev.catailog.vanisheddungeon.items.spells.SummonElemental;
import dev.catailog.vanisheddungeon.items.spells.TelekineticGrab;
import dev.catailog.vanisheddungeon.items.spells.WildEnergy;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.items.weapon.SpiritBow;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.TippedDart;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;

//For items, but includes a few item-like effects, such as enchantments
public enum Catalog {

	//EQUIPMENT
	MELEE_WEAPONS,
	ARMOR,
	ENCHANTMENTS,
	GLYPHS,
	THROWN_WEAPONS,
	WANDS,
	RINGS,
	ARTIFACTS,
	TRINKETS,
	MISC_EQUIPMENT,

	//CONSUMABLES
	POTIONS,
	SEEDS,
	SCROLLS,
	STONES,
	FOOD,
	EXOTIC_POTIONS,
	EXOTIC_SCROLLS,
	BOMBS,
	TIPPED_DARTS,
	BREWS_ELIXIRS,
	SPELLS,
	MISC_CONSUMABLES;

	//tracks whether an item has been collected while identified
	private final LinkedHashMap<Class<?>, Boolean> seen = new LinkedHashMap<>();
	//tracks upgrades spent for equipment, uses for consumables
	private final LinkedHashMap<Class<?>, Integer> useCount = new LinkedHashMap<>();
	
	public Collection<Class<?>> items(){
		return seen.keySet();
	}

	//should only be used when initializing
	private void addItems( Class<?>... items){
		for (Class<?> item : items){
			seen.put(item, false);
			useCount.put(item, 0);
		}
	}

	public String title(){
		return Messages.get(this, name() + ".title");
	}

	public int totalItems(){
		return seen.size();
	}

	public int totalSeen(){
		int seenTotal = 0;
		for (boolean itemSeen : seen.values()){
			if (itemSeen) seenTotal++;
		}
		return seenTotal;
	}

	static {

		MELEE_WEAPONS.addItems(Generator.Category.WEP_T1.classes);
		MELEE_WEAPONS.addItems(Generator.Category.WEP_T2.classes);
		MELEE_WEAPONS.addItems(Generator.Category.WEP_T3.classes);
		MELEE_WEAPONS.addItems(Generator.Category.WEP_T4.classes);
		MELEE_WEAPONS.addItems(Generator.Category.WEP_T5.classes);

		ARMOR.addItems(Generator.Category.ARMOR.classes);

		THROWN_WEAPONS.addItems(Generator.Category.MIS_T1.classes);
		THROWN_WEAPONS.addItems(Generator.Category.MIS_T2.classes);
		THROWN_WEAPONS.addItems(Generator.Category.MIS_T3.classes);
		THROWN_WEAPONS.addItems(Generator.Category.MIS_T4.classes);
		THROWN_WEAPONS.addItems(Generator.Category.MIS_T5.classes);

		ENCHANTMENTS.addItems(Weapon.Enchantment.common);
		ENCHANTMENTS.addItems(Weapon.Enchantment.uncommon);
		ENCHANTMENTS.addItems(Weapon.Enchantment.rare);
		ENCHANTMENTS.addItems(Weapon.Enchantment.curses);

		GLYPHS.addItems(Armor.Glyph.common);
		GLYPHS.addItems(Armor.Glyph.uncommon);
		GLYPHS.addItems(Armor.Glyph.rare);
		GLYPHS.addItems(Armor.Glyph.curses);

		WANDS.addItems(Generator.Category.WAND.classes);

		RINGS.addItems(Generator.Category.RING.classes);

		ARTIFACTS.addItems(Generator.Category.ARTIFACT.classes);
		ARTIFACTS.addItems(SecondHeart.class);

		TRINKETS.addItems(Generator.Category.TRINKET.classes);

		MISC_EQUIPMENT.addItems(BrokenSeal.class, SpiritBow.class, Waterskin.class, VelvetPouch.class,
				PotionBandolier.class, ScrollHolder.class, MagicalHolster.class, Amulet.class);



		POTIONS.addItems(Generator.Category.POTION.classes);

		SCROLLS.addItems(Generator.Category.SCROLL.classes);

		SEEDS.addItems(Generator.Category.SEED.classes);

		STONES.addItems(Generator.Category.STONE.classes);

		FOOD.addItems( Food.class, Pasty.class, MysteryMeat.class, ChargrilledMeat.class,
				StewedMeat.class, FrozenCarpaccio.class, SmallRation.class, Berry.class,
				SupplyRation.class, Blandfruit.class, PhantomMeat.class, MeatPie.class );

		EXOTIC_POTIONS.addItems(ExoticPotion.exoToReg.keySet().toArray(new Class[0]));

		EXOTIC_SCROLLS.addItems(ExoticScroll.exoToReg.keySet().toArray(new Class[0]));

		BOMBS.addItems( Bomb.class, FrostBomb.class, Firebomb.class, SmokeBomb.class, RegrowthBomb.class,
				WoollyBomb.class, Noisemaker.class, HolyBomb.class, GlueBomb.class, LiftBomb.class,
				TrackingBomb.class, GasBomb.class, ParalysisBomb.class, NullifyingBomb.class,
				AppraisalBomb.class, ScatterBomb.class, SlumberBomb.class, ShockBomb.class,
				FlashBomb.class, PanicBomb.class, BreachBomb.class);

		TIPPED_DARTS.addItems(TippedDart.types.values().toArray(new Class[0]));

		BREWS_ELIXIRS.addItems( InfernalBrew.class, BlizzardBrew.class,
				ShockingBrew.class, CausticBrew.class, AquaBrew.class,
				RenewalBrew.class, BewilderingBrew.class, SluggishBrew.class, DecoyBrew.class, BedlamBrew.class, WardingBrew.class,
				ElixirOfRapidHealing.class, ElixirOfArcaneArmor.class, ElixirOfDragonsBlood.class,
				ElixirOfIcyTouch.class, ElixirOfToxicEssence.class, ElixirOfMight.class, ElixirOfFeatherFall.class, ElixirOfTreasureSense.class,
				ElixirOfAgility.class, ElixirOfStealth.class, ElixirOfInsight.class, ElixirOfImmunity.class);

		SPELLS.addItems( WildEnergy.class, TelekineticGrab.class, PhaseShift.class,
				Alchemize.class, CurseInfusion.class, MagicalInfusion.class, Recycle.class,
				ReclaimTrap.class, SummonElemental.class, BeaconOfReturning.class);

		MISC_CONSUMABLES.addItems( Gold.class, EnergyCrystal.class, Dewdrop.class,
				IronKey.class, GoldenKey.class, CrystalKey.class, WornKey.class,
				TrinketCatalyst.class, Stylus.class, Torch.class, Honeypot.class, Ankh.class,
				CorpseDust.class, Embers.class, CeremonialCandle.class, WardenKeys.class, CaptainMedal.class, ForbiddenLedger.class, DarkGold.class, QuartzOre.class, EscapeCrystal.class, VaultBeacon.class, DwarfToken.class, ImpStatue.class,
				GooBlob.class, TengusMask.class, CinderMask.class, MetalShard.class, ChitinShard.class,
				KingsCrown.class, CoreFlameSuppressor.class, PocketWatch.class, GorgonMonocle.class, IasonSeal.class, SmintheusCrown.class, PangaionHeartstone.class, MoiraiSpindle.class, SisyphusShard.class,
				ElementalOrb.class, ForgeOrb.class,
				LiquidMetal.class, ArcaneResin.class,
				SealShard.class, BrokenStaff.class, CloakScrap.class, BowFragment.class, BrokenHilt.class, TornPage.class);

	}

	//old badges for pre-2.5
	public static LinkedHashMap<Catalog, Badges.Badge> catalogBadges = new LinkedHashMap<>();
	static {
		catalogBadges.put(MELEE_WEAPONS, Badges.Badge.ALL_WEAPONS_IDENTIFIED);
		catalogBadges.put(ARMOR, Badges.Badge.ALL_ARMOR_IDENTIFIED);
		catalogBadges.put(WANDS, Badges.Badge.ALL_WANDS_IDENTIFIED);
		catalogBadges.put(RINGS, Badges.Badge.ALL_RINGS_IDENTIFIED);
		catalogBadges.put(ARTIFACTS, Badges.Badge.ALL_ARTIFACTS_IDENTIFIED);
		catalogBadges.put(POTIONS, Badges.Badge.ALL_POTIONS_IDENTIFIED);
		catalogBadges.put(SCROLLS, Badges.Badge.ALL_SCROLLS_IDENTIFIED);
	}

	public static ArrayList<Catalog> equipmentCatalogs = new ArrayList<>();
	static {
		equipmentCatalogs.add(MELEE_WEAPONS);
		equipmentCatalogs.add(ARMOR);
		equipmentCatalogs.add(ENCHANTMENTS);
		equipmentCatalogs.add(GLYPHS);
		equipmentCatalogs.add(THROWN_WEAPONS);
		equipmentCatalogs.add(WANDS);
		equipmentCatalogs.add(RINGS);
		equipmentCatalogs.add(ARTIFACTS);
		equipmentCatalogs.add(TRINKETS);
		equipmentCatalogs.add(MISC_EQUIPMENT);
	}

	public static ArrayList<Catalog> consumableCatalogs = new ArrayList<>();
	static {
		consumableCatalogs.add(POTIONS);
		consumableCatalogs.add(SCROLLS);
		consumableCatalogs.add(SEEDS);
		consumableCatalogs.add(STONES);
		consumableCatalogs.add(FOOD);
		consumableCatalogs.add(EXOTIC_POTIONS);
		consumableCatalogs.add(EXOTIC_SCROLLS);
		consumableCatalogs.add(BOMBS);
		consumableCatalogs.add(TIPPED_DARTS);
		consumableCatalogs.add(BREWS_ELIXIRS);
		consumableCatalogs.add(SPELLS);
		consumableCatalogs.add(MISC_CONSUMABLES);
	}
	
	public static boolean isSeen(Class<?> cls){
		for (Catalog cat : values()) {
			if (cat.seen.containsKey(cls)) {
				return cat.seen.get(cls);
			}
		}
		return false;
	}
	
	public static void setSeen(Class<?> cls){
		for (Catalog cat : values()) {
			if (cat.seen.containsKey(cls) && !cat.seen.get(cls)) {
				cat.seen.put(cls, true);
				Journal.saveNeeded = true;
			}
		}
		Badges.validateCatalogBadges();
	}

	public static int useCount(Class<?> cls){
		for (Catalog cat : values()) {
			if (cat.useCount.containsKey(cls)) {
				return cat.useCount.get(cls);
			}
		}
		return 0;
	}

	public static void countUse(Class<?> cls){
		countUses(cls, 1);
	}

	public static void countUses(Class<?> cls, int uses){
		Extras.onItemUsed( cls, uses );
		for (Catalog cat : values()) {
			if (cat.useCount.containsKey(cls) && cat.useCount.get(cls) != Integer.MAX_VALUE) {
				cat.useCount.put(cls, cat.useCount.get(cls)+uses);
				if (cat.useCount.get(cls) < -1_000_000_000){ //to catch cases of overflow
					cat.useCount.put(cls, Integer.MAX_VALUE);
				}
				Journal.saveNeeded = true;
			}
		}
	}

	private static final String CATALOG_CLASSES = "catalog_classes";
	private static final String CATALOG_SEEN    = "catalog_seen";
	private static final String CATALOG_USES    = "catalog_uses";
	
	public static void store( Bundle bundle ){

		ArrayList<Class<?>> classes = new ArrayList<>();
		ArrayList<Boolean> seen = new ArrayList<>();
		ArrayList<Integer> uses = new ArrayList<>();
		
		for (Catalog cat : values()) {
			for (Class<?> item : cat.items()) {
				if (cat.seen.get(item) || cat.useCount.get(item) > 0){
					classes.add(item);
					seen.add(cat.seen.get(item));
					uses.add(cat.useCount.get(item));
				}
			}
		}

		Class<?>[] storeCls = new Class[classes.size()];
		boolean[] storeSeen = new boolean[seen.size()];
		int[] storeUses = new int[uses.size()];

		for (int i = 0; i < storeCls.length; i++){
			storeCls[i] = classes.get(i);
			storeSeen[i] = seen.get(i);
			storeUses[i] = uses.get(i);
		}
		
		bundle.put( CATALOG_CLASSES, storeCls );
		bundle.put( CATALOG_SEEN, storeSeen );
		bundle.put( CATALOG_USES, storeUses );
		
	}

	//pre-v2.5
	private static final String CATALOG_ITEMS = "catalog_items";
	
	public static void restore( Bundle bundle ){

		//old logic for pre-v2.5 catalog-specific badges
		Badges.loadGlobal();
		for (Catalog cat : values()){
			if (Badges.isUnlocked(catalogBadges.get(cat))){
				for (Class<?> item : cat.items()){
					cat.seen.put(item, true);
				}
			}
		}
		if (bundle.contains(CATALOG_ITEMS)) {
			for (Class<?> cls : Arrays.asList(bundle.getClassArray(CATALOG_ITEMS))){
				for (Catalog cat : values()) {
					if (cat.seen.containsKey(cls)) {
						cat.seen.put(cls, true);
					}
				}
			}
		}
		//end of old logic

		if (bundle.contains(CATALOG_CLASSES)){
			Class<?>[] classes = bundle.getClassArray(CATALOG_CLASSES);
			boolean[] seen = bundle.getBooleanArray(CATALOG_SEEN);
			int[] uses = bundle.getIntArray(CATALOG_USES);

			for (int i = 0; i < classes.length; i++){
				for (Catalog cat : values()) {
					if (cat.seen.containsKey(classes[i])) {
						cat.seen.put(classes[i], seen[i]);
						cat.useCount.put(classes[i], uses[i]);
					}
				}

			}
		}

	}
	
}

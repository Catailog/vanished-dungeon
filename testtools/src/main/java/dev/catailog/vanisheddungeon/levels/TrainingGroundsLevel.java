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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.debug.ArmoredDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.BreakableHeavyDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.AttackingDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.BossFragileSheep;
import dev.catailog.vanisheddungeon.actors.mobs.debug.ChampionDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.CorpseDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.CorpseKeeper;
import dev.catailog.vanisheddungeon.actors.mobs.debug.DodgeDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.EliteFragileSheep;
import dev.catailog.vanisheddungeon.actors.mobs.debug.EvenDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.HeavyDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.HexDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.LethalDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.LootDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.SparringDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.WatchDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.ExpSheep1;
import dev.catailog.vanisheddungeon.actors.mobs.debug.ExpSheep10;
import dev.catailog.vanisheddungeon.actors.mobs.debug.ExpSheep5;
import dev.catailog.vanisheddungeon.actors.mobs.debug.FragileSheep;
import dev.catailog.vanisheddungeon.actors.mobs.debug.OmenSign;
import dev.catailog.vanisheddungeon.actors.mobs.debug.HealingWell;
import dev.catailog.vanisheddungeon.actors.mobs.debug.Health25Dummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.Health50Dummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.Health75Dummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.HungerWell;
import dev.catailog.vanisheddungeon.actors.mobs.debug.MobSpawner;
import dev.catailog.vanisheddungeon.actors.mobs.debug.NormalDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.SkilledDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.SurprisedDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.TargetDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.WanderingDummy;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Shopkeeper;
import dev.catailog.vanisheddungeon.items.CinderMask;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.GorgonMonocle;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.KingsCrown;
import dev.catailog.vanisheddungeon.items.PocketWatch;
import dev.catailog.vanisheddungeon.items.CoreFlameSuppressor;
import dev.catailog.vanisheddungeon.items.TengusMask;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.EnergyCrystal;
import dev.catailog.vanisheddungeon.items.armor.PlateArmor;
import dev.catailog.vanisheddungeon.items.food.Blandfruit;
import dev.catailog.vanisheddungeon.items.food.ChargrilledMeat;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.items.food.ForbiddenFruit;
import dev.catailog.vanisheddungeon.items.food.FrozenCarpaccio;
import dev.catailog.vanisheddungeon.items.food.MeatPie;
import dev.catailog.vanisheddungeon.items.food.MysteryMeat;
import dev.catailog.vanisheddungeon.items.food.Pasty;
import dev.catailog.vanisheddungeon.items.food.PhantomMeat;
import dev.catailog.vanisheddungeon.items.food.SmallRation;
import dev.catailog.vanisheddungeon.items.food.StewedMeat;
import dev.catailog.vanisheddungeon.items.food.SupplyRation;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greatsword;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.traps.AlarmTrap;
import dev.catailog.vanisheddungeon.levels.traps.BlazingTrap;
import dev.catailog.vanisheddungeon.levels.traps.BurningTrap;
import dev.catailog.vanisheddungeon.levels.traps.ChillingTrap;
import dev.catailog.vanisheddungeon.levels.traps.ConfusionTrap;
import dev.catailog.vanisheddungeon.levels.traps.CorrosionTrap;
import dev.catailog.vanisheddungeon.levels.traps.CursingTrap;
import dev.catailog.vanisheddungeon.levels.traps.DisarmingTrap;
import dev.catailog.vanisheddungeon.levels.traps.DisintegrationTrap;
import dev.catailog.vanisheddungeon.levels.traps.DistortionTrap;
import dev.catailog.vanisheddungeon.levels.traps.ExplosiveTrap;
import dev.catailog.vanisheddungeon.levels.traps.FlashingTrap;
import dev.catailog.vanisheddungeon.levels.traps.FlockTrap;
import dev.catailog.vanisheddungeon.levels.traps.FrostTrap;
import dev.catailog.vanisheddungeon.levels.traps.GatewayTrap;
import dev.catailog.vanisheddungeon.levels.traps.GeyserTrap;
import dev.catailog.vanisheddungeon.levels.traps.GnollRockfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.GrimTrap;
import dev.catailog.vanisheddungeon.levels.traps.GrippingTrap;
import dev.catailog.vanisheddungeon.levels.traps.GuardianTrap;
import dev.catailog.vanisheddungeon.levels.traps.OozeTrap;
import dev.catailog.vanisheddungeon.levels.traps.PitfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.PoisonDartTrap;
import dev.catailog.vanisheddungeon.levels.traps.RockfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.RootingTrap;
import dev.catailog.vanisheddungeon.levels.traps.ShockingTrap;
import dev.catailog.vanisheddungeon.levels.traps.StormTrap;
import dev.catailog.vanisheddungeon.levels.traps.SummoningTrap;
import dev.catailog.vanisheddungeon.levels.traps.TeleportationTrap;
import dev.catailog.vanisheddungeon.levels.traps.TenguDartTrap;
import dev.catailog.vanisheddungeon.levels.traps.ToxicTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.levels.traps.WarpingTrap;
import dev.catailog.vanisheddungeon.levels.traps.WeakeningTrap;
import dev.catailog.vanisheddungeon.levels.traps.WornDartTrap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

public class TrainingGroundsLevel extends TestLevel {

	@SuppressWarnings("unchecked")
	private static final Class<? extends Trap>[] ALL_TRAPS = new Class[]{
			AlarmTrap.class, BlazingTrap.class, BurningTrap.class, ChillingTrap.class,
			ConfusionTrap.class, CorrosionTrap.class, CursingTrap.class, DisarmingTrap.class,
			DisintegrationTrap.class, DistortionTrap.class, ExplosiveTrap.class, FlashingTrap.class,
			FlockTrap.class, FrostTrap.class, GatewayTrap.class, GeyserTrap.class,
			GnollRockfallTrap.class, GrimTrap.class, GrippingTrap.class, GuardianTrap.class,
			OozeTrap.class, PitfallTrap.class, PoisonDartTrap.class, RockfallTrap.class,
			RootingTrap.class,
			ShockingTrap.class, StormTrap.class, SummoningTrap.class, TeleportationTrap.class,
			TenguDartTrap.class, ToxicTrap.class, WarpingTrap.class, WeakeningTrap.class,
			WornDartTrap.class
	};

	//실제 플레이에선 특정 보스에게서만 얻는 서브클래스/숙련 해금 아이템을 여기 따로 묶음.
	//아래 일반 카탈로그 덤프에 섞지 않음. TengusMask는 실제 Catalog에서도 추적되지만,
	//일반 카탈로그 패스가 이 묶음을 쪼개거나 순서를 바꾸지 못하게 아래에서 가장 먼저 추가함
	private static final Class<?>[] BOSS_ITEMS = new Class[]{
			TengusMask.class, CinderMask.class, KingsCrown.class, CoreFlameSuppressor.class,
			PocketWatch.class, GorgonMonocle.class
	};

	private static final Class<?>[][] WEAPON_GOOD_ENCHANT_GROUPS = new Class<?>[][]{
			Weapon.Enchantment.common, Weapon.Enchantment.uncommon, Weapon.Enchantment.rare
	};
	private static final Class<?>[] WEAPON_CURSE_ENCHANTS = Weapon.Enchantment.curses;

	private static final Class<?>[][] ARMOR_GOOD_GLYPH_GROUPS = new Class<?>[][]{
			Armor.Glyph.common, Armor.Glyph.uncommon, Armor.Glyph.rare
	};
	private static final Class<?>[] ARMOR_CURSE_GLYPHS = Armor.Glyph.curses;

	private static final int MOB_GRID_COL_GAP = 2;
	private static final int MOB_GRID_ROW_GAP = 2;

	private static final int WELL_ROW_TOP = 1;
	private static final int WELL_ROW_HEALING = WELL_ROW_TOP + MOB_GRID_ROW_GAP/2;
	private static final int WELL_ROW_BOTTOM = WELL_ROW_TOP + MOB_GRID_ROW_GAP;

	private static final int IDENTIFY_DUMMY_ROW = WELL_ROW_BOTTOM + MOB_GRID_ROW_GAP;

	private static final int COMBAT_ROW_TOP = IDENTIFY_DUMMY_ROW + MOB_GRID_ROW_GAP;
	private static final int COMBAT_ROW_BOTTOM = COMBAT_ROW_TOP + MOB_GRID_ROW_GAP;

	private static final int HEALTH_ROW = COMBAT_ROW_BOTTOM + MOB_GRID_ROW_GAP;

	private static final int EXP_SHEEP_ROW = HEALTH_ROW + MOB_GRID_ROW_GAP;

	private static final int SHEEP_CLUSTER_SIZE = 3;
	private static final int SHEEP_CLUSTER_COL = 20;

	private static final int TARGET_TOP = EXP_SHEEP_ROW + MOB_GRID_ROW_GAP;
	private static final int RING_COL = 3;

	private static final int GRAVE_ROW = TARGET_TOP + 4;
	private static final int GRAVE_GAP = 4;

	private static final int GRAVEYARD_TOP = GRAVE_ROW + 2;
	private static final int GRAVEYARD_HEIGHT = 4;
	private static final int GRAVE_LEFT_COL = 4;
	private static final int GRAVE_MID_COL = 12;
	private static final int GRAVE_RANGE_SPOT_COL = 15;

	private static final int YARD_TOP = GRAVE_ROW + 2 + GRAVEYARD_HEIGHT;
	private static final int YARD_HEIGHT = 7;
	private static final int POOL_LEFT = 1, POOL_RIGHT = 5;
	private static final int GRASS_LEFT = 7, GRASS_RIGHT = 10;
	private static final int WANDERER_COL = 12;
	private static final int SHOP_COL = 15;
	private static final int VAULT_LEFT = 18;

	private static final int SUPPLY_ROW = YARD_TOP + YARD_HEIGHT + 1;
	private static final int FOOD_STACK = 9;

	private static final Class<?>[] FOODS = {
			Food.class, SmallRation.class, SupplyRation.class, Pasty.class, MeatPie.class, MysteryMeat.class,
			ChargrilledMeat.class, FrozenCarpaccio.class, StewedMeat.class, PhantomMeat.class,
			Blandfruit.class, ForbiddenFruit.class
	};

	private static final int TRAPS_PER_GROUP = 3;
	private static final int GROUPS_PER_ROW = 6;
	private static final int TRAP_GRID_TOP = SUPPLY_ROW + 2;
	private static final int TRAP_GRID_LEFT = 1;

	private static final int TRAP_GRID_ROWS =
			(int)Math.ceil(ALL_TRAPS.length / (float)GROUPS_PER_ROW);
	private static final int TRAP_GRID_WIDTH =
			GROUPS_PER_ROW*(TRAPS_PER_GROUP+1) - 1;
	private static final int TRAP_GRID_HEIGHT =
			TRAP_GRID_ROWS*2 - 1;

	private static final int W = TRAP_GRID_LEFT*2 + TRAP_GRID_WIDTH;

	private static final int EXIT_ROW = TRAP_GRID_TOP + TRAP_GRID_HEIGHT + 1;
	private static final int ITEM_GRID_TOP = EXIT_ROW + 2;
	private static final int ITEM_GRID_LEFT = TRAP_GRID_LEFT;
	private static final int ITEMS_PER_ROW = W - 2*TRAP_GRID_LEFT;

	private final LinkedHashSet<Class<?>> displayItems = new LinkedHashSet<>();

	private final List<Item> identifiedGoodItems = new ArrayList<>();
	private final List<Item> identifiedCurseItems = new ArrayList<>();
	private final List<Item> unidentifiedCurseItems = new ArrayList<>();
	private final List<Item> unidentifiedGoodItems = new ArrayList<>();

	private final List<Item> cursedRings = new ArrayList<>();
	private final List<Item> cursedArtifacts = new ArrayList<>();

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	protected boolean build() {

		displayItems.addAll(Arrays.asList(BOSS_ITEMS));
		for (Catalog cat : Catalog.values()) {
			for (Class<?> item : cat.items()) {
				displayItems.add(item);
			}
		}

		buildEnchantCatalogItems();
		buildCursedRingsAndArtifacts();

		//아래 리스트는 모두 createItems()에서 새 행에서 시작하므로 부분 행을 서로 공유하지 않음.
		//전체를 올림하지 말고 각각 올림한 행 수를 합산할 것
		int itemGridRows = rowsFor(displayItems.size())
				+ rowsFor(identifiedGoodItems.size())
				+ rowsFor(identifiedCurseItems.size())
				+ rowsFor(unidentifiedCurseItems.size())
				+ rowsFor(unidentifiedGoodItems.size())
				+ rowsFor(cursedRings.size())
				+ rowsFor(cursedArtifacts.size());
		int h = ITEM_GRID_TOP + itemGridRows + 1;

		setSize(W, h);

		for (int i = 1; i < h - 1; i++) {
			for (int j = 1; j < W - 1; j++) {
				map[i * width() + j] = Terrain.EMPTY;
			}
		}

		int exit = EXIT_ROW * width() + W / 2;
		transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT,
				1, TestMode.TEST_BRANCH, LevelTransition.Type.REGULAR_ENTRANCE));
		map[exit] = Terrain.EXIT;

		int entrance = EXIT_ROW * width() + W / 2 - 2;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		map[entrance] = Terrain.ENTRANCE;

		layoutYard();
		layoutTraps();
		layoutOmenSpot();

		return true;
	}

	private int cellAt(int col, int row) {
		return row * W + col;
	}

	private void layoutYard() {
		for (int row = YARD_TOP + 1; row < YARD_TOP + YARD_HEIGHT - 1; row++) {
			for (int col = POOL_LEFT; col <= POOL_RIGHT; col++) {
				map[cellAt(col, row)] = Terrain.WATER;
			}
			for (int col = GRASS_LEFT; col <= GRASS_RIGHT; col++) {
				map[cellAt(col, row)] = row < YARD_TOP + 3 ? Terrain.GRASS : Terrain.HIGH_GRASS;
			}
		}

		map[alchemyPotCell()] = Terrain.ALCHEMY;
		map[(GRAVEYARD_TOP + 1) * W + GRAVE_RANGE_SPOT_COL] = Terrain.EMBERS;

		for (int row = YARD_TOP; row < YARD_TOP + YARD_HEIGHT; row++) {
			map[cellAt(VAULT_LEFT, row)] = Terrain.WALL;
		}
		for (int col = VAULT_LEFT; col < W - 1; col++) {
			map[cellAt(col, YARD_TOP)] = Terrain.WALL;
			map[cellAt(col, YARD_TOP + YARD_HEIGHT - 1)] = Terrain.WALL;
		}
		map[cellAt(VAULT_LEFT, YARD_TOP + YARD_HEIGHT / 2)] = Terrain.DOOR;
	}

	private int[] graveCorpseCells() {
		int row = GRAVEYARD_TOP + 1;
		int line = row * W + GRAVE_RANGE_SPOT_COL;
		return new int[]{
				row * W + GRAVE_LEFT_COL, row * W + GRAVE_MID_COL,
				line + 2, line + 4, line + 6, line + 8,
				cellAt(VAULT_LEFT + 3, YARD_TOP + 3)
		};
	}

	private void placeGraveMobs() {
		int row = (GRAVEYARD_TOP + 1) * W;
		placeMob(new NormalDummy(), row + GRAVE_LEFT_COL + 1);
		placeMob(new AttackingDummy(), row + GRAVE_LEFT_COL - 1);
	}

	private int alchemyPotCell() {
		return cellAt(SHOP_COL, YARD_TOP + YARD_HEIGHT - 2);
	}

	private int shopkeeperCell() {
		return cellAt(SHOP_COL, YARD_TOP + 1);
	}

	private int[] wareCells() {
		int row = YARD_TOP + 3;
		return new int[]{ cellAt(SHOP_COL - 1, row), cellAt(SHOP_COL, row), cellAt(SHOP_COL + 1, row) };
	}

	private int[] vaultGoldCells() {
		return new int[]{ cellAt(VAULT_LEFT + 2, YARD_TOP + 2), cellAt(W - 3, YARD_TOP + YARD_HEIGHT - 3) };
	}

	private int vaultTargetCell() {
		return cellAt(VAULT_LEFT + 1, YARD_TOP + 1);
	}

	private int wandererCell() {
		return cellAt(WANDERER_COL, YARD_TOP + YARD_HEIGHT / 2);
	}

	private static int[] ringCells() {
		int[] cells = new int[7];
		int n = 0;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				if (dy == 0 && dx >= 0) continue;
				cells[n++] = (TARGET_TOP + 1 + dy) * W + RING_COL + dx;
			}
		}
		return cells;
	}

	private static int[] targetCells() {
		int row = (TARGET_TOP + 1) * W;
		return new int[]{
				row + W/2 - 2*MOB_GRID_COL_GAP,
				row + W/2,
				row + W/2 + 2*MOB_GRID_COL_GAP
		};
	}

	private static int[] guardCells() {
		int row = (TARGET_TOP + 1) * W;
		return new int[]{ row + W - 5, row + W - 2 };
	}

	private static int[] graveCells() {
		int[] cells = new int[5];
		for (int i = 0; i < cells.length; i++) {
			cells[i] = GRAVE_ROW * W + W/2 + (i - cells.length / 2) * GRAVE_GAP;
		}
		return cells;
	}

	private static int loneCell() {
		return EXIT_ROW * W + W - 2;
	}

	private void layoutTraps() {
		for (int i = 0; i < ALL_TRAPS.length; i++) {
			int groupRow = i / GROUPS_PER_ROW;
			int groupCol = i % GROUPS_PER_ROW;
			int row = TRAP_GRID_TOP + groupRow*2;
			int col = TRAP_GRID_LEFT + groupCol*(TRAPS_PER_GROUP+1);

			for (int k = 0; k < TRAPS_PER_GROUP; k++) {
				int cell = row*width() + col + k;
				map[cell] = Terrain.TRAP;
				setTrap( Reflection.newInstance(ALL_TRAPS[i]).reveal(), cell );
			}
		}
	}

	private static final int OMEN_COL = 8;

	private static int omenSheepCell() {
		return (GRAVEYARD_TOP + 1) * W + OMEN_COL;
	}

	private void layoutOmenSpot() {
		int centre = omenSheepCell();
		int placed = 0;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				if (dx == 0 && dy == 0) continue;
				Trap trap;
				do {
					trap = Reflection.newInstance(ALL_TRAPS[placed++ % ALL_TRAPS.length]);
				} while (!trap.canBeHidden);
				int cell = centre + dy * W + dx;
				map[cell] = Terrain.SECRET_TRAP;
				setTrap(trap.hide(), cell);
			}
		}
	}

	private static int rowsFor(int itemCount) {
		return (int)Math.ceil(itemCount / (float)ITEMS_PER_ROW);
	}

	private void buildEnchantCatalogItems() {
		for (Class<?>[] group : WEAPON_GOOD_ENCHANT_GROUPS) {
			for (Class<?> enchantClass : group) {
				identifiedGoodItems.add(greatsword(enchantClass, true));
				unidentifiedGoodItems.add(greatsword(enchantClass, false));
			}
		}
		for (Class<?> enchantClass : WEAPON_CURSE_ENCHANTS) {
			identifiedCurseItems.add(greatsword(enchantClass, true));
			unidentifiedCurseItems.add(greatsword(enchantClass, false));
		}
		for (Class<?>[] group : ARMOR_GOOD_GLYPH_GROUPS) {
			for (Class<?> glyphClass : group) {
				identifiedGoodItems.add(plateArmor(glyphClass, true));
				unidentifiedGoodItems.add(plateArmor(glyphClass, false));
			}
		}
		for (Class<?> glyphClass : ARMOR_CURSE_GLYPHS) {
			identifiedCurseItems.add(plateArmor(glyphClass, true));
			unidentifiedCurseItems.add(plateArmor(glyphClass, false));
		}
	}

	private void buildCursedRingsAndArtifacts() {
		for (Class<?> cls : Generator.Category.RING.classes) {
			cursedRings.add(cursedItem(cls));
		}
		for (Class<?> cls : Catalog.ARTIFACTS.items()) {
			cursedArtifacts.add(cursedItem(cls));
		}
	}

	private Item cursedItem(Class<?> cls) {
		Item item = (Item)Reflection.newInstance(cls);
		item.cursed = true;
		item.identify(false);
		return item;
	}

	private Weapon greatsword(Class<?> enchantClass, boolean identified) {
		Weapon weapon = new Greatsword();
		Weapon.Enchantment enchantment = (Weapon.Enchantment)Reflection.newInstance(enchantClass);
		weapon.enchant(enchantment);
		weapon.cursed = enchantment.curse();
		if (identified) weapon.identify(false);
		return weapon;
	}

	private Armor plateArmor(Class<?> glyphClass, boolean identified) {
		Armor armor = new PlateArmor();
		Armor.Glyph glyph = (Armor.Glyph)Reflection.newInstance(glyphClass);
		armor.inscribe(glyph);
		armor.cursed = glyph.curse();
		if (identified) armor.identify(false);
		return armor;
	}

	private static int[] fragileSheepCells() {
		int combatRowBottom = COMBAT_ROW_BOTTOM * W;
		return new int[]{
				combatRowBottom + W/2 - 2*MOB_GRID_COL_GAP,
				combatRowBottom + W/2,
				combatRowBottom + W/2 + 2*MOB_GRID_COL_GAP
		};
	}

	private static int[] sheepClusterCells() {
		int[] cells = new int[SHEEP_CLUSTER_SIZE*SHEEP_CLUSTER_SIZE];
		for (int i = 0; i < cells.length; i++) {
			cells[i] = (COMBAT_ROW_TOP + i/SHEEP_CLUSTER_SIZE)*W + SHEEP_CLUSTER_COL + i%SHEEP_CLUSTER_SIZE;
		}
		return cells;
	}

	private static int[] expSheepCells() {
		int expSheepRow = EXP_SHEEP_ROW * W;
		return new int[]{
				expSheepRow + W/2 - 2*MOB_GRID_COL_GAP,
				expSheepRow + W/2,
				expSheepRow + W/2 + 2*MOB_GRID_COL_GAP
		};
	}

	@Override
	protected void createMobs() {
		int wellRowTop = WELL_ROW_TOP * width();
		int wellRowBottom = WELL_ROW_BOTTOM * width();

		HealingWell healingWell = new HealingWell();
		healingWell.pos = WELL_ROW_HEALING * width() + W/2;
		mobs.add(healingWell);

		HungerWell.Stage[] hungerStages = {
				HungerWell.Stage.WELL_FED, HungerWell.Stage.NORMAL,
				HungerWell.Stage.HUNGRY, HungerWell.Stage.STARVING
		};
		int[] hungerCells = {
				wellRowTop + W/2 - MOB_GRID_COL_GAP,
				wellRowTop + W/2 + MOB_GRID_COL_GAP,
				wellRowBottom + W/2 - MOB_GRID_COL_GAP,
				wellRowBottom + W/2 + MOB_GRID_COL_GAP
		};
		for (int i = 0; i < hungerStages.length; i++) {
			HungerWell well = new HungerWell(hungerStages[i]);
			well.pos = hungerCells[i];
			mobs.add(well);
		}

		int identifyRow = IDENTIFY_DUMMY_ROW * width();
		int[] identifyCells = {
				identifyRow + W/2 - 6,
				identifyRow + W/2,
				identifyRow + W/2 + 6
		};
		Mob[] dummies = {new NormalDummy(), new DodgeDummy(), new SurprisedDummy()};
		for (int i = 0; i < dummies.length; i++) {
			dummies[i].pos = identifyCells[i];
			mobs.add(dummies[i]);
		}
		placeMob(new EvenDummy(), identifyRow + 2);
		placeMob(new HexDummy(), identifyRow + W - 3);
		placeMob(new HeavyDummy(), COMBAT_ROW_TOP * width() + 2);
		placeMob(new BreakableHeavyDummy(), COMBAT_ROW_BOTTOM * width() + 2);
		placeMob(new LethalDummy(), HEALTH_ROW * width() + 2);

		int combatRowTop = COMBAT_ROW_TOP * width();
		int combatRowBottom = COMBAT_ROW_BOTTOM * width();
		int[] topCells = {
				combatRowTop + W/2 - 2*MOB_GRID_COL_GAP,
				combatRowTop + W/2,
				combatRowTop + W/2 + 2*MOB_GRID_COL_GAP
		};
		Mob[] combatTargets = {new ArmoredDummy(), new AttackingDummy(), new SkilledDummy()};
		for (int i = 0; i < combatTargets.length; i++) {
			combatTargets[i].pos = topCells[i];
			mobs.add(combatTargets[i]);
		}

		int healthRow = HEALTH_ROW * width();
		int[] healthCells = {
				healthRow + W/2 - 2*MOB_GRID_COL_GAP,
				healthRow + W/2,
				healthRow + W/2 + 2*MOB_GRID_COL_GAP
		};
		Mob[] healthDummies = {new Health25Dummy(), new Health50Dummy(), new Health75Dummy()};
		for (int i = 0; i < healthDummies.length; i++) {
			healthDummies[i].pos = healthCells[i];
			mobs.add(healthDummies[i]);
		}

		placeGraveMobs();
		placeMob(new OmenSign(), omenSheepCell());

		Shopkeeper shopkeeper = new Shopkeeper();
		shopkeeper.pos = shopkeeperCell();
		mobs.add(shopkeeper);

		List<Class<?>> kinds = new ArrayList<>();
		List<Integer> cells = new ArrayList<>();
		addSlots(kinds, cells, new Class<?>[]{FragileSheep.class, EliteFragileSheep.class, BossFragileSheep.class}, fragileSheepCells());
		addSlots(kinds, cells, new Class<?>[]{ExpSheep1.class, ExpSheep5.class, ExpSheep10.class}, expSheepCells());
		addSlots(kinds, cells, FragileSheep.class, sheepClusterCells());
		addSlots(kinds, cells, TargetDummy.class, ringCells());
		addSlots(kinds, cells, new Class<?>[]{TargetDummy.class, ChampionDummy.class, LootDummy.class}, targetCells());
		addSlots(kinds, cells, new Class<?>[]{SparringDummy.class, WatchDummy.class}, guardCells());
		addSlots(kinds, cells, CorpseDummy.class, graveCells());
		addSlots(kinds, cells, SparringDummy.class, new int[]{(GRAVEYARD_TOP + 1) * W + GRAVE_MID_COL - 2});
		addSlots(kinds, cells, WanderingDummy.class, new int[]{(GRAVEYARD_TOP + 1) * W + GRAVE_MID_COL + 1});
		addSlots(kinds, cells, new Class<?>[]{WanderingDummy.class, TargetDummy.class, TargetDummy.class},
				new int[]{wandererCell(), vaultTargetCell(), loneCell()});

		int[] slotCells = new int[cells.size()];
		for (int i = 0; i < slotCells.length; i++) slotCells[i] = cells.get(i);
		spawner = new MobSpawner(kinds.toArray(new Class<?>[0]), slotCells).populate(this);
	}

	private static void addSlots(List<Class<?>> kinds, List<Integer> cells, Class<?>[] slotKinds, int[] slotCells) {
		for (int i = 0; i < slotCells.length; i++) {
			kinds.add(slotKinds[i]);
			cells.add(slotCells[i]);
		}
	}

	private static void addSlots(List<Class<?>> kinds, List<Integer> cells, Class<?> kind, int[] slotCells) {
		Class<?>[] slotKinds = new Class<?>[slotCells.length];
		Arrays.fill(slotKinds, kind);
		addSlots(kinds, cells, slotKinds, slotCells);
	}

	private void placeMob(Mob mob, int cell) {
		mob.pos = cell;
		mobs.add(mob);
	}

	@Override
	protected void createItems() {
		List<Item> catalogItems = new ArrayList<>();
		for (Class<?> cls : displayItems) {
			Object o = Reflection.newInstance(cls);
			if (o instanceof Item) {
				Item item = (Item)o;
				//물약이나 주문서는 하나를 알면 그 종류 전체를 아는 것이라 일부러 미감정으로 둠.
				//물약과 주문서를 감정하는 효과는 미감정 종류가 있어야 동작함
				if (!(item instanceof Potion || item instanceof Scroll)) item.identify(false);
				catalogItems.add(item);
			}
		}

		int col = 1;
		for (Class<?> food : FOODS) {
			Item item = (Item) Reflection.newInstance(food);
			item.quantity(FOOD_STACK);
			drop(item, cellAt(col++, SUPPLY_ROW));
		}
		col++;
		for (int i = 0; i < 3; i++) drop(new Gold(10_000), cellAt(col++, SUPPLY_ROW));
		col++;
		for (int i = 0; i < 3; i++) drop(new EnergyCrystal(20), cellAt(col++, SUPPLY_ROW));

		Item[] wares = {new PotionOfHealing().identify(), new ScrollOfIdentify().identify(), new Food()};
		int[] wareCells = wareCells();
		for (int i = 0; i < wares.length; i++) {
			drop(wares[i], wareCells[i]).type = Heap.Type.FOR_SALE;
		}
		for (int cell : vaultGoldCells()) {
			drop(new Gold(100), cell);
		}

		int row = ITEM_GRID_TOP;
		row = placeItemRow(catalogItems, row);
		row = placeItemRow(identifiedGoodItems, row);
		row = placeItemRow(identifiedCurseItems, row);
		row = placeItemRow(unidentifiedCurseItems, row);
		row = placeItemRow(unidentifiedGoodItems, row);
		row = placeItemRow(cursedRings, row);
		placeItemRow(cursedArtifacts, row);
	}

	private int placeItemRow(List<Item> items, int row) {
		int col = ITEM_GRID_LEFT;
		for (Item item : items) {
			drop(item, row * width() + col);

			col++;
			if (col >= ITEM_GRID_LEFT + ITEMS_PER_ROW) {
				col = ITEM_GRID_LEFT;
				row++;
			}
		}
		if (col != ITEM_GRID_LEFT) row++;
		return row;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	//createMobs()에서 레벨의 적들과 함께 만들어 레벨에 보관함. 세이브를 불러와도 두 번째가 생기지 않음
	private MobSpawner spawner;
	private CorpseKeeper corpseKeeper;

	//이 레벨이 활성 레벨이 될 때마다 호출됨 (Dungeon.switchLevel 참고). 세이브 로드 직후도 포함.
	//액터를 두 번 추가해도 아무 일 없음
	@Override
	public Actor addRespawner() {
		if (corpseKeeper == null) corpseKeeper = new CorpseKeeper(graveCorpseCells());
		Actor.add(corpseKeeper);
		if (spawner != null) Actor.add(spawner);
		return spawner;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return entrance();
	}

	private static final String SPAWNER = "spawner";
	private static final String CORPSE_KEEPER = "corpse_keeper";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SPAWNER, spawner);
		bundle.put(CORPSE_KEEPER, corpseKeeper);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(SPAWNER)) {
			spawner = (MobSpawner) bundle.get(SPAWNER);
		}
		if (bundle.contains(CORPSE_KEEPER)) {
			corpseKeeper = (CorpseKeeper) bundle.get(CORPSE_KEEPER);
		}
	}

}

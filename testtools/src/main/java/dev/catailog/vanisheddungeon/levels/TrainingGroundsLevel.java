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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.debug.ArmoredDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.AttackingDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.DodgeDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.ExpSheepSpawner;
import dev.catailog.vanisheddungeon.actors.mobs.debug.FragileSheepSpawner;
import dev.catailog.vanisheddungeon.actors.mobs.debug.HealingWell;
import dev.catailog.vanisheddungeon.actors.mobs.debug.Health25Dummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.Health50Dummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.Health75Dummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.HungerWell;
import dev.catailog.vanisheddungeon.actors.mobs.debug.NormalDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.SheepClusterSpawner;
import dev.catailog.vanisheddungeon.actors.mobs.debug.SkilledDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.SurprisedDummy;
import dev.catailog.vanisheddungeon.items.CinderMask;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.GorgonMonocle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.KingsCrown;
import dev.catailog.vanisheddungeon.items.PocketWatch;
import dev.catailog.vanisheddungeon.items.RoyalHammer;
import dev.catailog.vanisheddungeon.items.TengusMask;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.PlateArmor;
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
			TengusMask.class, CinderMask.class, KingsCrown.class, RoyalHammer.class,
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

	private static final int TRAPS_PER_GROUP = 3;
	private static final int GROUPS_PER_ROW = 6;
	private static final int TRAP_GRID_TOP = EXP_SHEEP_ROW + MOB_GRID_ROW_GAP;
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
		transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT));
		map[exit] = Terrain.EXIT;

		int entrance = EXIT_ROW * width() + W / 2 - 2;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		map[entrance] = Terrain.ENTRANCE;

		layoutTraps();

		return true;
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
		for (Class<?> cls : Generator.Category.ARTIFACT.classes) {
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

	public static int[] fragileSheepCells() {
		int combatRowBottom = COMBAT_ROW_BOTTOM * W;
		return new int[]{
				combatRowBottom + W/2 - 2*MOB_GRID_COL_GAP,
				combatRowBottom + W/2,
				combatRowBottom + W/2 + 2*MOB_GRID_COL_GAP
		};
	}

	public static int[] sheepClusterCells() {
		int[] cells = new int[SHEEP_CLUSTER_SIZE*SHEEP_CLUSTER_SIZE];
		for (int i = 0; i < cells.length; i++) {
			cells[i] = (COMBAT_ROW_TOP + i/SHEEP_CLUSTER_SIZE)*W + SHEEP_CLUSTER_COL + i%SHEEP_CLUSTER_SIZE;
		}
		return cells;
	}

	public static int[] expSheepCells() {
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
	}

	@Override
	protected void createItems() {
		List<Item> catalogItems = new ArrayList<>();
		for (Class<?> cls : displayItems) {
			Object o = Reflection.newInstance(cls);
			if (o instanceof Item) {
				Item item = (Item)o;
				item.identify(false);
				catalogItems.add(item);
			}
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

	private FragileSheepSpawner fragileSheepSpawner;
	private ExpSheepSpawner expSheepSpawner;
	private SheepClusterSpawner sheepClusterSpawner;

	@Override
	public Actor addRespawner() {
		if (fragileSheepSpawner == null) {
			fragileSheepSpawner = new FragileSheepSpawner(fragileSheepCells());
			Actor.add(fragileSheepSpawner);
		}
		if (expSheepSpawner == null) {
			expSheepSpawner = new ExpSheepSpawner(expSheepCells());
			Actor.add(expSheepSpawner);
		}
		if (sheepClusterSpawner == null) {
			sheepClusterSpawner = new SheepClusterSpawner(sheepClusterCells());
			Actor.add(sheepClusterSpawner);
		}
		return fragileSheepSpawner;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return entrance();
	}

	private static final String FRAGILE_SHEEP_SPAWNER = "fragile_sheep_spawner";
	private static final String EXP_SHEEP_SPAWNER = "exp_sheep_spawner";
	private static final String SHEEP_CLUSTER_SPAWNER = "sheep_cluster_spawner";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(FRAGILE_SHEEP_SPAWNER, fragileSheepSpawner);
		bundle.put(EXP_SHEEP_SPAWNER, expSheepSpawner);
		bundle.put(SHEEP_CLUSTER_SPAWNER, sheepClusterSpawner);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(FRAGILE_SHEEP_SPAWNER)) {
			fragileSheepSpawner = (FragileSheepSpawner) bundle.get(FRAGILE_SHEEP_SPAWNER);
		}
		if (bundle.contains(EXP_SHEEP_SPAWNER)) {
			expSheepSpawner = (ExpSheepSpawner) bundle.get(EXP_SHEEP_SPAWNER);
		}
		if (bundle.contains(SHEEP_CLUSTER_SPAWNER)) {
			sheepClusterSpawner = (SheepClusterSpawner) bundle.get(SHEEP_CLUSTER_SPAWNER);
		}
	}

}

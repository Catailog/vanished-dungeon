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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.levels.CavesBossLevel;
import dev.catailog.vanisheddungeon.levels.CavesLevel;
import dev.catailog.vanisheddungeon.levels.CityBossLevel;
import dev.catailog.vanisheddungeon.levels.CityLevel;
import dev.catailog.vanisheddungeon.levels.ForgeLevel;
import dev.catailog.vanisheddungeon.levels.HallsLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.MiningLevel;
import dev.catailog.vanisheddungeon.levels.PrisonLevel;
import dev.catailog.vanisheddungeon.levels.QuartzCavesLevel;
import dev.catailog.vanisheddungeon.levels.ResidenceLevel;
import dev.catailog.vanisheddungeon.levels.SewerLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.TerrainFeaturesTilemap;
import dev.catailog.vanisheddungeon.ui.TalentIcon;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.WndInfoCell;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import dev.catailog.vanisheddungeon.windows.WndInfoMob;
import dev.catailog.vanisheddungeon.windows.WndInfoPlant;
import dev.catailog.vanisheddungeon.windows.WndInfoTalent;
import dev.catailog.vanisheddungeon.windows.WndInspectHud;
import dev.catailog.vanisheddungeon.windows.WndInfoTrap;
import dev.catailog.vanisheddungeon.windows.WndJournal;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class InspectEntries {

	public static class Entry {
		public final Supplier<Image> icon;
		public final Supplier<Window> window;

		Entry( Supplier<Image> icon, Supplier<Window> window ){
			this.icon = icon;
			this.window = window;
		}
	}

	public static class Section {
		public final String header;
		public int group = 0;
		public final ArrayList<Entry> entries = new ArrayList<>();
		public final LinkedHashMap<Integer, String> subheaders = new LinkedHashMap<>();

		Section( String header ){
			this.header = header;
		}

		void subheader( String text ){
			subheaders.put(entries.size(), text);
		}
	}

	public static class Category {
		public final String title;
		public final boolean regional;
		public final ArrayList<String> groups = new ArrayList<>();
		public final ArrayList<Section> sections = new ArrayList<>();

		Category( String title, boolean regional ){
			this.title = title;
			this.regional = regional;
		}
	}

	public static ArrayList<Category> build(){
		ArrayList<Category> categories = new ArrayList<>();
		categories.add(tiles());
		categories.add(items());
		categories.add(monsters());
		categories.add(features());
		categories.add(talents());
		categories.add(hud());
		return categories;
	}

	private static String text( String key, Object... args ){
		return Messages.get(InspectEntries.class, key, args);
	}

	private static final int[] TILES = {
			Terrain.EMPTY, Terrain.EMPTY_SP, Terrain.EMPTY_DECO, Terrain.EMBERS, Terrain.GRASS, Terrain.HIGH_GRASS,
			Terrain.FURROWED_GRASS, Terrain.WATER, Terrain.CHASM, Terrain.WALL, Terrain.WALL_DECO,
			Terrain.BOOKSHELF, Terrain.DOOR, Terrain.OPEN_DOOR, Terrain.LOCKED_DOOR, Terrain.CRYSTAL_DOOR,
			Terrain.ENTRANCE, Terrain.EXIT, Terrain.LOCKED_EXIT, Terrain.UNLOCKED_EXIT, Terrain.PEDESTAL,
			Terrain.BARRICADE, Terrain.WELL, Terrain.EMPTY_WELL, Terrain.ALCHEMY, Terrain.INACTIVE_TRAP,
			Terrain.STATUE, Terrain.STATUE_SP, Terrain.REGION_DECO, Terrain.REGION_DECO_ALT
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Level>[] REGIONS = new Class[]{
			SewerLevel.class, PrisonLevel.class, ResidenceLevel.class, CavesLevel.class, QuartzCavesLevel.class, CityLevel.class,
			HallsLevel.class, ForgeLevel.class
	};
	private static final String[] REGION_KEYS = {
			"region_sewers", "region_prison", "region_caves", "region_quartz", "region_city", "region_halls", "region_forge"
	};

	private static final int NO_VISUAL = -1;
	private static final int WATER_VISUAL = -2;

	private static Category tiles(){
		Category category = new Category(text("tab_tiles"), true);

		for (int i = 0; i < REGIONS.length; i++){
			final Level level;
			try {
				level = Reflection.newInstance(REGIONS[i]);
			} catch (Throwable t){
				t.printStackTrace();
				continue;
			}

			Section section = new Section(text(REGION_KEYS[i]));
			for (int tile : TILES){
				section.entries.add(tileEntry(level, level.tilesTex(), level.waterTex(), tile));
			}

			if (REGIONS[i] == CavesLevel.class){
				addMining(section, level);
				addCavesBoss(section);
			} else if (REGIONS[i] == CityLevel.class){
				addCityBoss(section);
			}
			category.sections.add(section);
		}
		return category;
	}

	private static Entry tileEntry( final Level level, final String tilesTex, final String waterTex, int tile ){
		final int visual = tileVisual(tile);
		final String name = level.tileName(tile);
		final String desc = level.tileDesc(tile);
		return new Entry(
				() -> tileImage(tilesTex, waterTex, visual),
				() -> new WndInfoCell(tileImage(tilesTex, waterTex, visual), name, desc));
	}

	private static int tileVisual( int tile ){
		if (tile == Terrain.WATER) return WATER_VISUAL;
		int visual = DungeonTileSheet.directVisuals.get(tile, NO_VISUAL);
		if (visual == NO_VISUAL) visual = DungeonTileSheet.directFlatVisuals.get(tile, NO_VISUAL);
		if (visual == NO_VISUAL && tile == Terrain.CHASM) visual = DungeonTileSheet.CHASM;
		return visual;
	}

	private static Image tileImage( String tilesTex, String waterTex, int visual ){
		if (visual == WATER_VISUAL){
			Image water = new Image(waterTex);
			water.frame(0, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
			return water;
		}
		return sheetImage(tilesTex, visual);
	}

	private static Image sheetImage( String texture, int index ){
		Image image = new Image(texture);
		image.frame(new TextureFilm(texture, DungeonTilemap.SIZE, DungeonTilemap.SIZE).get(index));
		return image;
	}

	private static void addMining( Section section, Level caves ){
		final Level mining;
		try {
			mining = Reflection.newInstance(MiningLevel.class);
		} catch (Throwable t){
			t.printStackTrace();
			return;
		}
		section.subheader(text("extras_mining"));
		section.entries.add(tileEntry(mining, Assets.Environment.TILES_CAVES_CRYSTAL, caves.waterTex(), Terrain.MINE_CRYSTAL));
		section.entries.add(tileEntry(mining, Assets.Environment.TILES_CAVES_GNOLL, caves.waterTex(), Terrain.MINE_BOULDER));
		section.entries.add(tileEntry(mining, caves.tilesTex(), caves.waterTex(), Terrain.WALL));
		section.entries.add(tileEntry(mining, caves.tilesTex(), caves.waterTex(), Terrain.WALL_DECO));
		section.entries.add(tileEntry(mining, caves.tilesTex(), caves.waterTex(), Terrain.BARRICADE));
	}

	private static void addCavesBoss( Section section ){
		section.subheader(text("extras_caves_boss"));
		section.entries.add(customEntry(Assets.Environment.CAVES_BOSS, 37,
				Messages.get(CavesBossLevel.class, "wires_name"), Messages.get(CavesBossLevel.class, "wires_desc")));
		section.entries.add(customEntry(Assets.Environment.CAVES_BOSS, 40,
				Messages.get(CavesBossLevel.class, "gate_name"), Messages.get(CavesBossLevel.class, "gate_desc")));
		section.entries.add(customEntry(Assets.Environment.CAVES_BOSS, 32,
				Messages.get(CavesBossLevel.class, "gate_name"), Messages.get(CavesBossLevel.class, "gate_desc_broken")));
	}

	private static void addCityBoss( Section section ){
		section.subheader(text("extras_city_boss"));
		section.entries.add(customEntry(Assets.Environment.CITY_BOSS, 14 * 8 + 2,
				Messages.get(CityBossLevel.class, "throne_name"), Messages.get(CityBossLevel.class, "throne_desc")));
		section.entries.add(customEntry(Assets.Environment.CITY_BOSS, 13 * 8 + 4,
				Messages.get(CityBossLevel.class, "summoning_name"), Messages.get(CityBossLevel.class, "summoning_desc")));
	}

	private static Entry customEntry( final String texture, final int index, final String name, final String desc ){
		return new Entry(
				() -> sheetImage(texture, index),
				() -> new WndInfoCell(sheetImage(texture, index), name, desc));
	}

	private static Category items(){
		Category category = new Category(text("tab_items"), false);
		ArrayList<Catalog> catalogs = new ArrayList<>(Catalog.equipmentCatalogs);
		catalogs.addAll(Catalog.consumableCatalogs);

		for (Catalog catalog : catalogs){
			Section section = new Section(Messages.titleCase(catalog.title()));
			for (final Class<?> cls : catalog.items()){
				if (!Item.class.isAssignableFrom(cls)) continue;
				section.entries.add(new Entry(
						() -> {
							Item item = newItem(cls);
							return new ItemSprite(item.image, item.glowing());
						},
						() -> new WndInfoItem(newItem(cls))));
			}
			if (!section.entries.isEmpty()) category.sections.add(section);
		}
		return category;
	}

	private static Item newItem( Class<?> cls ){
		Item item = (Item) Reflection.newInstance(cls);
		if (item instanceof Ring){
			((Ring) item).anonymize();
		} else if (item instanceof Potion){
			((Potion) item).anonymize();
		} else if (item instanceof Scroll){
			((Scroll) item).anonymize();
		} else {
			item.identify(false);
		}
		return item;
	}

	private static Category monsters(){
		Category category = new Category(text("tab_monsters"), false);
		for (Bestiary bestiary : Bestiary.values()){
			Section section = new Section(Messages.titleCase(bestiary.title()));
			for (final Class<?> cls : bestiary.entities()){
				if (!Mob.class.isAssignableFrom(cls)) continue;
				section.entries.add(new Entry(
						() -> WndJournal.catalogMobIcon(WndJournal.catalogMob(cls)),
						() -> new WndInfoMob(WndJournal.catalogMob(cls))));
			}
			if (!section.entries.isEmpty()) category.sections.add(section);
		}
		return category;
	}

	private static Category talents(){
		return talentCategory(text("tab_talents"), talent -> true, (talent, cls) -> new WndInfoTalent(talent, 0, null, cls));
	}

	private static Category hud(){
		return talentCategory(text("tab_hud"), TalentHud::has, WndInspectHud::new);
	}

	private static Category talentCategory( String title, Predicate<Talent> include, BiFunction<Talent, HeroClass, Window> window ){
		Category category = new Category(title, false);

		for (HeroClass cls : HeroClass.values()){
			final int group = category.groups.size();
			category.groups.add(cls.title());

			ArrayList<LinkedHashMap<Talent, Integer>> base = new ArrayList<>();
			Talent.initClassTalents(cls, base);
			for (int tier = 0; tier < base.size(); tier++){
				addTierSection(category, group, talentHeader(cls, tier, null), cls, base, tier, include, window);
			}

			for (HeroSubClass sub : cls.subClasses()){
				ArrayList<LinkedHashMap<Talent, Integer>> talents = new ArrayList<>();
				Talent.initSubclassTalents(sub, talents);
				addTierSection(category, group, talentHeader(cls, 2, sub.title()), cls, talents, 2, include, window);

				for (HeroMastery mastery : cls.masteries()){
					if (mastery.parentSubClass() != sub) continue;
					ArrayList<LinkedHashMap<Talent, Integer>> masteryTalents = new ArrayList<>();
					Talent.initMasteryTalents(mastery, masteryTalents);
					addTierSection(category, group, talentHeader(cls, 3, path(sub.title(), mastery.title())),
							cls, masteryTalents, 3, include, window);
				}
			}

			for (ArmorAbility ability : cls.armorAbilities()){
				ArrayList<LinkedHashMap<Talent, Integer>> talents = new ArrayList<>();
				Talent.initArmorTalents(ability, talents);
				addTierSection(category, group, talentHeader(cls, 3, ability.name()), cls, talents, 3, include, window);
			}
		}
		return category;
	}

	private static String talentHeader( HeroClass cls, int tier, String branch ){
		return branch == null
				? text("talent_section", cls.title(), tier + 1)
				: text("talent_section_of", cls.title(), tier + 1, branch);
	}

	private static String path( String... parts ){
		return String.join(" - ", parts);
	}

	private static void addTierSection( Category category, int group, String header, HeroClass cls,
	                                    ArrayList<LinkedHashMap<Talent, Integer>> talents, int tier,
	                                    Predicate<Talent> include, BiFunction<Talent, HeroClass, Window> window ){
		if (talents.size() <= tier || talents.get(tier).isEmpty()) return;
		Section section = new Section(header);
		section.group = group;
		for (final Talent talent : talents.get(tier).keySet()){
			if (!include.test(talent)) continue;
			section.entries.add(new Entry(
					() -> new TalentIcon(talent, cls),
					() -> window.apply(talent, cls)));
		}
		if (!section.entries.isEmpty()) category.sections.add(section);
	}

	private static Category features(){
		Category category = new Category(text("tab_features"), false);
		for (Bestiary bestiary : Bestiary.values()){
			Section section = new Section(Messages.titleCase(bestiary.title()));
			for (final Class<?> cls : bestiary.entities()){
				if (Trap.class.isAssignableFrom(cls)){
					section.entries.add(new Entry(
							() -> TerrainFeaturesTilemap.getTrapVisual((Trap) Reflection.newInstance(cls)),
							() -> {
								Trap trap = (Trap) Reflection.newInstance(cls);
								return new WndInfoTrap(TerrainFeaturesTilemap.getTrapVisual(trap), trap);
							}));
				} else if (Plant.class.isAssignableFrom(cls)){
					section.entries.add(new Entry(
							() -> TerrainFeaturesTilemap.getPlantVisual((Plant) Reflection.newInstance(cls)),
							() -> {
								Plant plant = (Plant) Reflection.newInstance(cls);
								return new WndInfoPlant(TerrainFeaturesTilemap.getPlantVisual(plant), plant);
							}));
				}
			}
			if (!section.entries.isEmpty()) category.sections.add(section);
		}
		return category;
	}
}

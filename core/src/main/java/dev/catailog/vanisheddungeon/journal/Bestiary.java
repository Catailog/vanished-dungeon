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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Abomination;
import dev.catailog.vanisheddungeon.actors.mobs.Acidic;
import dev.catailog.vanisheddungeon.actors.mobs.Albino;
import dev.catailog.vanisheddungeon.actors.mobs.Antlion;
import dev.catailog.vanisheddungeon.actors.mobs.ArmoredBrute;
import dev.catailog.vanisheddungeon.actors.mobs.ArmoredStatue;
import dev.catailog.vanisheddungeon.actors.mobs.Bandit;
import dev.catailog.vanisheddungeon.actors.mobs.Bat;
import dev.catailog.vanisheddungeon.actors.mobs.Bee;
import dev.catailog.vanisheddungeon.actors.mobs.Brute;
import dev.catailog.vanisheddungeon.actors.mobs.CausticSlime;
import dev.catailog.vanisheddungeon.actors.mobs.Crab;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalGuardian;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalMimic;
import dev.catailog.vanisheddungeon.actors.mobs.Bombardier;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalSpire;
import dev.catailog.vanisheddungeon.actors.mobs.GeodeGiant;
import dev.catailog.vanisheddungeon.actors.mobs.HornChief;
import dev.catailog.vanisheddungeon.actors.mobs.HornSoldier;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.QuartzMoth;
import dev.catailog.vanisheddungeon.actors.mobs.ShadeMiner;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalWisp;
import dev.catailog.vanisheddungeon.actors.mobs.DM100;
import dev.catailog.vanisheddungeon.actors.mobs.DriftingTome;
import dev.catailog.vanisheddungeon.actors.mobs.EmptyArmor;
import dev.catailog.vanisheddungeon.actors.mobs.HeadQuartermaster;
import dev.catailog.vanisheddungeon.actors.mobs.Quartermaster;
import dev.catailog.vanisheddungeon.actors.mobs.SpikedArmor;
import dev.catailog.vanisheddungeon.actors.mobs.Searchlight;
import dev.catailog.vanisheddungeon.actors.mobs.SpoolRat;
import dev.catailog.vanisheddungeon.actors.mobs.StrawDummy;
import dev.catailog.vanisheddungeon.actors.mobs.InvisibleCloak;
import dev.catailog.vanisheddungeon.actors.mobs.BottleCrab;
import dev.catailog.vanisheddungeon.actors.mobs.ExoticBottleCrab;
import dev.catailog.vanisheddungeon.actors.mobs.BarrelMimic;
import dev.catailog.vanisheddungeon.actors.mobs.StillGolem;
import dev.catailog.vanisheddungeon.actors.mobs.ScorchedStillGolem;
import dev.catailog.vanisheddungeon.actors.mobs.DrunkDwarf;
import dev.catailog.vanisheddungeon.actors.mobs.DM200;
import dev.catailog.vanisheddungeon.actors.mobs.DM201;
import dev.catailog.vanisheddungeon.actors.mobs.DM300;
import dev.catailog.vanisheddungeon.actors.mobs.DeadMinion;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingDecree;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingSoldier;
import dev.catailog.vanisheddungeon.actors.mobs.DemonGladiator;
import dev.catailog.vanisheddungeon.actors.mobs.DemonSpawner;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.actors.mobs.EbonyMimic;
import dev.catailog.vanisheddungeon.actors.mobs.Elemental;
import dev.catailog.vanisheddungeon.actors.mobs.Eye;
import dev.catailog.vanisheddungeon.actors.mobs.FetidRat;
import dev.catailog.vanisheddungeon.actors.mobs.Ghoul;
import dev.catailog.vanisheddungeon.actors.mobs.Gnoll;
import dev.catailog.vanisheddungeon.actors.mobs.GnollExile;
import dev.catailog.vanisheddungeon.actors.mobs.GnollGeomancer;
import dev.catailog.vanisheddungeon.actors.mobs.GnollGuard;
import dev.catailog.vanisheddungeon.actors.mobs.GnollSapper;
import dev.catailog.vanisheddungeon.actors.mobs.GnollTrickster;
import dev.catailog.vanisheddungeon.actors.mobs.GoldenMimic;
import dev.catailog.vanisheddungeon.actors.mobs.Golem;
import dev.catailog.vanisheddungeon.actors.mobs.Goo;
import dev.catailog.vanisheddungeon.actors.mobs.GreatCrab;
import dev.catailog.vanisheddungeon.actors.mobs.Guard;
import dev.catailog.vanisheddungeon.actors.mobs.HermitCrab;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Monk;
import dev.catailog.vanisheddungeon.actors.mobs.Necromancer;
import dev.catailog.vanisheddungeon.actors.mobs.PhantomPiranha;
import dev.catailog.vanisheddungeon.actors.mobs.Piranha;
import dev.catailog.vanisheddungeon.actors.mobs.Pylon;
import dev.catailog.vanisheddungeon.actors.mobs.Rat;
import dev.catailog.vanisheddungeon.actors.mobs.RipperDemon;
import dev.catailog.vanisheddungeon.actors.mobs.ArmorCaptain;
import dev.catailog.vanisheddungeon.actors.mobs.BlackFlamePriest;
import dev.catailog.vanisheddungeon.actors.mobs.BlazingMinion;
import dev.catailog.vanisheddungeon.actors.mobs.CoreEmber;
import dev.catailog.vanisheddungeon.actors.mobs.EarthenTotemist;
import dev.catailog.vanisheddungeon.actors.mobs.EmberMinion;
import dev.catailog.vanisheddungeon.actors.mobs.FlamePriest;
import dev.catailog.vanisheddungeon.actors.mobs.Gastar;
import dev.catailog.vanisheddungeon.actors.mobs.GoldenHercules;
import dev.catailog.vanisheddungeon.actors.mobs.Hercules;
import dev.catailog.vanisheddungeon.actors.mobs.LavaCrab;
import dev.catailog.vanisheddungeon.actors.mobs.MoltenFigure;
import dev.catailog.vanisheddungeon.actors.mobs.QuartzBolas;
import dev.catailog.vanisheddungeon.actors.mobs.QuartzGolem;
import dev.catailog.vanisheddungeon.actors.mobs.RotHeart;
import dev.catailog.vanisheddungeon.actors.mobs.TomeKeeper;
import dev.catailog.vanisheddungeon.actors.mobs.RotLasher;
import dev.catailog.vanisheddungeon.actors.mobs.Scorpio;
import dev.catailog.vanisheddungeon.actors.mobs.Senior;
import dev.catailog.vanisheddungeon.actors.mobs.Shaman;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.actors.mobs.Skeleton;
import dev.catailog.vanisheddungeon.actors.mobs.Slime;
import dev.catailog.vanisheddungeon.actors.mobs.SmokeSpirit;
import dev.catailog.vanisheddungeon.actors.mobs.Snake;
import dev.catailog.vanisheddungeon.actors.mobs.SpectralNecromancer;
import dev.catailog.vanisheddungeon.actors.mobs.Spinner;
import dev.catailog.vanisheddungeon.actors.mobs.Statue;
import dev.catailog.vanisheddungeon.actors.mobs.SteelLavaCrab;
import dev.catailog.vanisheddungeon.actors.mobs.Succubus;
import dev.catailog.vanisheddungeon.actors.mobs.Swarm;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.actors.mobs.Thief;
import dev.catailog.vanisheddungeon.actors.mobs.TormentedSpirit;
import dev.catailog.vanisheddungeon.actors.mobs.VolatileGastar;
import dev.catailog.vanisheddungeon.actors.mobs.Warlock;
import dev.catailog.vanisheddungeon.actors.mobs.WatersacToad;
import dev.catailog.vanisheddungeon.actors.mobs.Wraith;
import dev.catailog.vanisheddungeon.actors.mobs.YogDzewa;
import dev.catailog.vanisheddungeon.actors.mobs.YogFist;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Gemcutter;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.WardenPortrait;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Ghost;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.ArenaDoorkeeper;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.ImpShopkeeper;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.MirrorImage;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.PrismaticImage;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.RatKing;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.VaultLaser;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.VaultSentry;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultBossElemental;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultDM100;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultDM200;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultElemental;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultGhoul;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultGolem;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultShaman;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultSkeleton;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Sheep;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Shopkeeper;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Wandmaker;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.quest.CorpseDust;
import dev.catailog.vanisheddungeon.items.wands.WandOfLivingEarth;
import dev.catailog.vanisheddungeon.items.wands.WandOfRegrowth;
import dev.catailog.vanisheddungeon.items.wands.WandOfWarding;
import dev.catailog.vanisheddungeon.levels.rooms.special.SentryRoom;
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
import dev.catailog.vanisheddungeon.levels.traps.ShockingTrap;
import dev.catailog.vanisheddungeon.levels.traps.StormTrap;
import dev.catailog.vanisheddungeon.levels.traps.SummoningTrap;
import dev.catailog.vanisheddungeon.levels.traps.TeleportationTrap;
import dev.catailog.vanisheddungeon.levels.traps.TenguDartTrap;
import dev.catailog.vanisheddungeon.levels.traps.ToxicTrap;
import dev.catailog.vanisheddungeon.levels.traps.WarpingTrap;
import dev.catailog.vanisheddungeon.levels.traps.WeakeningTrap;
import dev.catailog.vanisheddungeon.levels.traps.WornDartTrap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.BlandfruitBush;
import dev.catailog.vanisheddungeon.plants.Blindweed;
import dev.catailog.vanisheddungeon.plants.Earthroot;
import dev.catailog.vanisheddungeon.plants.Fadeleaf;
import dev.catailog.vanisheddungeon.plants.Firebloom;
import dev.catailog.vanisheddungeon.plants.Icecap;
import dev.catailog.vanisheddungeon.plants.Mageroyal;
import dev.catailog.vanisheddungeon.plants.Rotberry;
import dev.catailog.vanisheddungeon.plants.Sorrowmoss;
import dev.catailog.vanisheddungeon.plants.Starflower;
import dev.catailog.vanisheddungeon.plants.Stormvine;
import dev.catailog.vanisheddungeon.plants.Sungrass;
import dev.catailog.vanisheddungeon.plants.Swiftthistle;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;

//contains all the game's various entities, mostly enemies, NPCS, and allies, but also traps and plants
public enum Bestiary {

	SEWERS( DungeonArea.SEWERS ),
	PRISON( DungeonArea.PRISON ),
	RESIDENCE( DungeonArea.RESIDENCE ),
	CAVES( DungeonArea.CAVES ),
	QUARTZ_CAVES( DungeonArea.QUARTZ_CAVES ),
	CITY( DungeonArea.CITY ),
	BREWERY( DungeonArea.BREWERY ),
	HALLS( DungeonArea.HALLS ),
	FORGE( DungeonArea.FORGE ),
	UNIVERSAL,
	HIDDEN_BOSSES,
	QUEST,
	NEUTRAL,
	ALLY,
	TRAP,
	PLANT;

	public enum Grade {
		//테두리를 두르지 않는다
		NORMAL( 0 ),
		RARE( 0xFFFFD840 ),
		BOSS( 0xFFE83830 );

		public final int color;

		Grade( int color ){
			this.color = color;
		}

		public String title(){
			return Messages.get(this, name() + ".title");
		}
	}

	private final DungeonArea dungeon;

	Bestiary(){
		this( null );
	}

	Bestiary( DungeonArea dungeon ){
		this.dungeon = dungeon;
	}

	//tracks whether an entity has been encountered
	private final LinkedHashMap<Class<?>, Boolean> seen = new LinkedHashMap<>();
	//tracks enemy kills, trap activations, plant tramples, or just sets to 1 for seen on allies
	private final LinkedHashMap<Class<?>, Integer> encounterCount = new LinkedHashMap<>();

	private final HashMap<Class<?>, Grade> grades = new HashMap<>();

	//should only be used when initializing
	private void addEntities(Class<?>... classes ){
		add(Grade.NORMAL, classes);
	}

	private void addRares(Class<?>... classes ){
		add(Grade.RARE, classes);
	}

	private void addBosses(Class<?>... classes ){
		add(Grade.BOSS, classes);
	}

	private void add(Grade grade, Class<?>... classes ){
		for (Class<?> cls : classes){
			seen.put(cls, false);
			encounterCount.put(cls, 0);
			grades.put(cls, grade);
		}
	}

	//퀘스트의 적은 보스를 따로 적지 않고 몬스터에게 묻는다
	public static Grade gradeOf( Class<?> cls, Char ch ){
		for (Bestiary cat : values()) {
			Grade grade = cat.grades.get(cls);
			if (grade != null) return grade == Grade.NORMAL && Char.isBoss(ch) ? Grade.BOSS : grade;
		}
		return Grade.NORMAL;
	}

	//지금 있는 던전의 분류. 게임 밖이거나 맞는 던전이 없으면 하수구
	public static Bestiary here(){
		if (Dungeon.hero != null && Dungeon.regionDepth() > 0){
			DungeonArea dungeon = DungeonArea.at(Dungeon.regionDepth());
			for (Bestiary cat : values()) {
				if (cat.dungeon == dungeon) return cat;
			}
		}
		return SEWERS;
	}

	public Collection<Class<?>> entities(){
		return seen.keySet();
	}

	public String title(){
		return Messages.get(this, name() + ".title");
	}

	public int totalEntities(){
		return seen.size();
	}

	public int totalSeen(){
		int seenTotal = 0;
		for (boolean entitySeen : seen.values()){
			if (entitySeen) seenTotal++;
		}
		return seenTotal;
	}

	static {

		SEWERS.addEntities(Rat.class, Snake.class, Gnoll.class, Swarm.class, Crab.class, Slime.class);
		SEWERS.addRares(Albino.class, GnollExile.class, HermitCrab.class, CausticSlime.class);
		SEWERS.addBosses(Goo.class);

		PRISON.addEntities(Skeleton.class, Thief.class, DM100.class, Guard.class, Necromancer.class);
		PRISON.addRares(Bandit.class, SpectralNecromancer.class);
		PRISON.addBosses(Tengu.class);

		RESIDENCE.addEntities(EmptyArmor.class, DriftingTome.class, SpoolRat.class, Searchlight.class, StrawDummy.class, Quartermaster.class);
		RESIDENCE.addRares(SpikedArmor.class, HeadQuartermaster.class);
		RESIDENCE.addBosses(Shinobi.class);

		CAVES.addEntities(Bat.class, Brute.class, Shaman.RedShaman.class, Shaman.BlueShaman.class, Shaman.PurpleShaman.class, Spinner.class, DM200.class);
		CAVES.addRares(ArmoredBrute.class, DM201.class);
		CAVES.addBosses(Pylon.class, DM300.class);

		QUARTZ_CAVES.addEntities(QuartzGolem.class, Gastar.class, QuartzBolas.class, EarthenTotemist.class, Hercules.class);
		QUARTZ_CAVES.addRares(VolatileGastar.class, GoldenHercules.class);
		QUARTZ_CAVES.addBosses(Antlion.class);

		CITY.addEntities(Ghoul.class, Elemental.FireElemental.class, Elemental.FrostElemental.class, Elemental.ShockElemental.class, Warlock.class, Monk.class, Golem.class);
		CITY.addRares(Elemental.ChaosElemental.class, Senior.class);
		CITY.addBosses(DwarfKing.class);

		BREWERY.addEntities(InvisibleCloak.class, BottleCrab.class, BarrelMimic.class, StillGolem.class, DrunkDwarf.class);
		BREWERY.addRares(ExoticBottleCrab.class, ScorchedStillGolem.class);
		BREWERY.addBosses(CoreEmber.class, CoreFlame.class);

		HALLS.addEntities(RipperDemon.class, DemonSpawner.class, Succubus.class, Eye.class, Scorpio.class);
		HALLS.addRares(Acidic.class);
		HALLS.addBosses(YogDzewa.Larva.class, YogFist.BurningFist.class, YogFist.SoiledFist.class, YogFist.RottingFist.class,
				YogFist.RustedFist.class, YogFist.BrightFist.class, YogFist.DarkFist.class, YogDzewa.class);

		FORGE.addEntities(LavaCrab.class, SmokeSpirit.class, MoltenFigure.class, WatersacToad.class, FlamePriest.class, EmberMinion.class);
		FORGE.addRares(SteelLavaCrab.class, BlackFlamePriest.class, BlazingMinion.class);
		FORGE.addBosses(DevouredKingSoldier.class, DevouredKingDecree.class);

		UNIVERSAL.addEntities(Wraith.class, Piranha.class, Mimic.class, GoldenMimic.class, EbonyMimic.class, Statue.class, GuardianTrap.Guardian.class, SentryRoom.Sentry.class);
		UNIVERSAL.addRares(TormentedSpirit.class, PhantomPiranha.class, CrystalMimic.class, ArmoredStatue.class);

		HIDDEN_BOSSES.addBosses(Iason.class, Smintheus.class, GorgonMerchant.class, Pangaion.class, Moirai.Clotho.class, Moirai.Lachesis.class, Moirai.Atropos.class, Sisyphus.class, Aion.class);

		QUEST.addEntities(FetidRat.class, GnollTrickster.class, GreatCrab.class,
				Elemental.NewbornFireElemental.class, RotLasher.class, RotHeart.class,
				ArmorCaptain.class, TomeKeeper.class,
				CrystalWisp.class, CrystalGuardian.class, CrystalSpire.class, GnollGuard.class, GnollSapper.class, GnollGeomancer.class,
				QuartzMoth.class, ShadeMiner.class, GeodeGiant.class, HornSoldier.class, Bombardier.class, HornChief.class,
				VaultSkeleton.class, VaultDM100.class, VaultShaman.class, VaultDM200.class, VaultSentry.class, VaultLaser.class, VaultBossElemental.class,
				DemonGladiator.class);

		NEUTRAL.addEntities(Ghost.class, RatKing.class, Shopkeeper.class, Wandmaker.class, Blacksmith.class, Gemcutter.class, WardenPortrait.class, Imp.class, ImpShopkeeper.class, ArenaDoorkeeper.class, Sheep.class, Bee.class);

		ALLY.addEntities(MirrorImage.class, PrismaticImage.class,
				DriedRose.GhostHero.class, DeadMinion.class, Abomination.class,
				WandOfWarding.Ward.class, WandOfWarding.Ward.WardSentry.class, WandOfLivingEarth.EarthGuardian.class);

		TRAP.addEntities(WornDartTrap.class, PoisonDartTrap.class, DisintegrationTrap.class, GatewayTrap.class,
				ChillingTrap.class, BurningTrap.class, ShockingTrap.class, AlarmTrap.class, GrippingTrap.class, TeleportationTrap.class, OozeTrap.class,
				FrostTrap.class, BlazingTrap.class, StormTrap.class, GuardianTrap.class, FlashingTrap.class, WarpingTrap.class,
				ConfusionTrap.class, ToxicTrap.class, CorrosionTrap.class,
				FlockTrap.class, SummoningTrap.class, WeakeningTrap.class, CursingTrap.class,
				GeyserTrap.class, ExplosiveTrap.class, RockfallTrap.class, PitfallTrap.class,
				DistortionTrap.class, DisarmingTrap.class, GrimTrap.class);

		PLANT.addEntities(Rotberry.class, Sungrass.class, Fadeleaf.class, Icecap.class,
				Firebloom.class, Sorrowmoss.class, Swiftthistle.class, Blindweed.class,
				Stormvine.class, Earthroot.class, Mageroyal.class, Starflower.class,
				BlandfruitBush.class,
				WandOfRegrowth.Dewcatcher.class, WandOfRegrowth.Seedpod.class, WandOfRegrowth.Lotus.class);

	}

	//some mobs and traps have different internal classes in some cases, so need to convert here
	private static final HashMap<Class<?>, Class<?>> classConversions = new HashMap<>();
	static {
		classConversions.put(CorpseDust.DustWraith.class,      Wraith.class);

		classConversions.put(Necromancer.NecroSkeleton.class,  Skeleton.class);

		classConversions.put(TenguDartTrap.class,              PoisonDartTrap.class);
		classConversions.put(GnollRockfallTrap.class,          RockfallTrap.class);

		classConversions.put(VaultGhoul.class,                 Ghoul.class);
		classConversions.put(VaultElemental.Fire.class,        Elemental.FireElemental.class);
		classConversions.put(VaultElemental.Frost.class,       Elemental.FrostElemental.class);
		classConversions.put(VaultElemental.Shock.class,       Elemental.ShockElemental.class);
		classConversions.put(VaultGolem.class,                 Golem.class);

		classConversions.put(DwarfKing.DKGhoul.class,          Ghoul.class);
		classConversions.put(DwarfKing.DKWarlock.class,        Warlock.class);
		classConversions.put(DwarfKing.DKMonk.class,           Monk.class);
		classConversions.put(DwarfKing.DKGolem.class,          Golem.class);

		classConversions.put(YogDzewa.YogRipper.class,         RipperDemon.class);
		classConversions.put(YogDzewa.YogEye.class,            Eye.class);
		classConversions.put(YogDzewa.YogScorpio.class,        Scorpio.class);
	}

	public static boolean isSeen(Class<?> cls){
		for (Bestiary cat : values()) {
			if (cat.seen.containsKey(cls)) {
				return cat.seen.get(cls);
			}
		}
		return false;
	}

	public static void setSeen(Class<?> cls){
		if (classConversions.containsKey(cls)){
			cls = classConversions.get(cls);
		}
		for (Bestiary cat : values()) {
			if (cat.seen.containsKey(cls) && !cat.seen.get(cls)) {
				cat.seen.put(cls, true);
				Journal.saveNeeded = true;
			}
		}
	}

	public static int encounterCount(Class<?> cls) {
		for (Bestiary cat : values()) {
			if (cat.encounterCount.containsKey(cls)) {
				return cat.encounterCount.get(cls);
			}
		}
		return 0;
	}

	//used primarily when bosses are killed and need to clean up their minions
	public static boolean skipCountingEncounters = false;

	public static void countEncounter(Class<?> cls){
		countEncounters(cls, 1);
	}

	public static void countEncounters(Class<?> cls, int encounters){
		if (skipCountingEncounters){
			return;
		}
		if (classConversions.containsKey(cls)){
			cls = classConversions.get(cls);
		}
		for (Bestiary cat : values()) {
			if (cat.encounterCount.containsKey(cls) && cat.encounterCount.get(cls) != Integer.MAX_VALUE){
				cat.encounterCount.put(cls, cat.encounterCount.get(cls)+encounters);
				if (cat.encounterCount.get(cls) < -1_000_000_000){ //to catch cases of overflow
					cat.encounterCount.put(cls, Integer.MAX_VALUE);
				}
				Journal.saveNeeded = true;
			}
		}
	}

	private static final String BESTIARY_CLASSES    = "bestiary_classes";
	private static final String BESTIARY_SEEN       = "bestiary_seen";
	private static final String BESTIARY_ENCOUNTERS = "bestiary_encounters";

	public static void store( Bundle bundle ){

		ArrayList<Class<?>> classes = new ArrayList<>();
		ArrayList<Boolean> seen = new ArrayList<>();
		ArrayList<Integer> encounters = new ArrayList<>();

		for (Bestiary cat : values()) {
			for (Class<?> entity : cat.entities()) {
				if (cat.seen.get(entity) || cat.encounterCount.get(entity) > 0){
					classes.add(entity);
					seen.add(cat.seen.get(entity));
					encounters.add(cat.encounterCount.get(entity));
				}
			}
		}

		Class<?>[] storeCls = new Class[classes.size()];
		boolean[] storeSeen = new boolean[seen.size()];
		int[] storeEncounters = new int[encounters.size()];

		for (int i = 0; i < storeCls.length; i++){
			storeCls[i] = classes.get(i);
			storeSeen[i] = seen.get(i);
			storeEncounters[i] = encounters.get(i);
		}

		bundle.put( BESTIARY_CLASSES, storeCls );
		bundle.put( BESTIARY_SEEN, storeSeen );
		bundle.put( BESTIARY_ENCOUNTERS, storeEncounters );

	}

	public static void restore( Bundle bundle ){

		if (bundle.contains(BESTIARY_CLASSES)
				&& bundle.contains(BESTIARY_SEEN)
				&& bundle.contains(BESTIARY_ENCOUNTERS)){
			Class<?>[] classes = bundle.getClassArray(BESTIARY_CLASSES);
			boolean[] seen = bundle.getBooleanArray(BESTIARY_SEEN);
			int[] encounters = bundle.getIntArray(BESTIARY_ENCOUNTERS);

			for (int i = 0; i < classes.length; i++){
				//세이브가 게임에서 이미 사라진 몹 클래스를 가리키면 classes[i]가 null
				//Reflection.forName이 이미 로그를 남겼으니 여기선 낡은 항목만 버림
				if (classes[i] == null) continue;
				for (Bestiary cat : values()){
					if (cat.seen.containsKey(classes[i])){
						cat.seen.put(classes[i], seen[i]);
						cat.encounterCount.put(classes[i], encounters[i]);
					}
				}
			}
		}

		//히든 보스를 본 적이 있는지는 유산 파일의 조우 기록이 기준
		for (Class<?> boss : HIDDEN_BOSSES.entities()){
			if (Legacy.hasMetHiddenBoss(boss)) HIDDEN_BOSSES.seen.put(boss, true);
		}

	}

}

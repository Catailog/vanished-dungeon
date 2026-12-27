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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.items.trinkets.RatSkull;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

public class MobSpawner extends Actor {
	{
		actPriority = BUFF_PRIO; //as if it were a buff.
	}

	@Override
	protected boolean act() {

		if (Dungeon.level.mobCount() < Dungeon.level.mobLimit()) {

			if (Dungeon.level.spawnMob(12)){
				spend(Dungeon.level.respawnCooldown());
			} else {
				//try again in 1 turn
				spend(TICK);
			}

		} else {
			spend(Dungeon.level.respawnCooldown());
		}

		return true;
	}

	public void resetCooldown(){
		spend(-cooldown());
		spend(Dungeon.level.respawnCooldown());
	}

	public static ArrayList<Class<? extends Mob>> getMobRotation(int depth ){
		return getMobRotation(depth, null);
	}

	public static ArrayList<Class<? extends Mob>> getMobRotation(int depth, HashMap<Class<?extends Mob>, Class<?extends Mob>> substitutes ){
		ArrayList<Class<? extends Mob>> mobs = standardMobRotation( depth );
		if (substitutes != null) {
			for (int i = 0; i < mobs.size(); i++) {
				Class<? extends Mob> sub = substitutes.get(mobs.get(i));
				if (sub != null) mobs.set(i, sub);
			}
		}
		addRareMobs(depth, mobs);
		swapMobAlts(mobs);
		Random.shuffle(mobs);
		return mobs;
	}

	public static ArrayList<Class<? extends Mob>> getFurnaceMobRotation( int depth ){
		ArrayList<Class<? extends Mob>> mobs = furnaceMobRotation( depth );
		swapMobAlts(mobs);
		Random.shuffle(mobs);
		return mobs;
	}

	private static ArrayList<Class<? extends Mob>> furnaceMobRotation( int depth ){
		switch (Math.max( 21, Math.min( 24, depth ) )){
			case 21: default:
				return new ArrayList<>(Arrays.asList(
						LavaCrab.class, LavaCrab.class,
						SmokeSpirit.class));
			case 22:
				return new ArrayList<>(Arrays.asList(
						LavaCrab.class,
						SmokeSpirit.class,
						MoltenFigure.class));
			case 23:
				return new ArrayList<>(Arrays.asList(
						LavaCrab.class,
						SmokeSpirit.class,
						MoltenFigure.class,
						WatersacToad.class));
			case 24:
				return new ArrayList<>(Arrays.asList(
						SmokeSpirit.class,
						MoltenFigure.class, MoltenFigure.class,
						WatersacToad.class, WatersacToad.class,
						FlamePriest.class));
		}
	}

	//소장 관저 몬스터. 쉬운 것부터 어려운 것 순서
	@SuppressWarnings("unchecked")
	public static final Class<? extends Mob>[] RESIDENCE_MOBS = new Class[]{
			EmptyArmor.class,
			DriftingTome.class,
			SpoolRat.class,
			Searchlight.class,
			StrawDummy.class,
			Quartermaster.class
	};

	//6층부터 9층까지 순환에 넣는 마릿수. 열 순서는 RESIDENCE_MOBS와 같음
	private static final int[][] RESIDENCE_COUNTS = {
			{3, 1, 1, 0, 0, 0},
			{2, 1, 1, 1, 1, 0},
			{1, 1, 1, 2, 2, 1},
			{1, 1, 1, 2, 2, 2}
	};

	public static ArrayList<Class<? extends Mob>> getResidenceMobRotation( int depth ){
		return countedRotation( RESIDENCE_MOBS, RESIDENCE_COUNTS, depth - 6 );
	}

	//물약 공방 몬스터. 쉬운 것부터 어려운 것 순서
	@SuppressWarnings("unchecked")
	public static final Class<? extends Mob>[] BREWERY_MOBS = new Class[]{
			InvisibleCloak.class,
			BottleCrab.class,
			BarrelMimic.class,
			StillGolem.class,
			DrunkDwarf.class
	};

	//16층부터 19층까지 순환에 넣는 마릿수. 열 순서는 BREWERY_MOBS와 같음
	private static final int[][] BREWERY_COUNTS = {
			{3, 1, 1, 0, 0},
			{1, 2, 1, 1, 0},
			{1, 1, 2, 2, 1},
			{0, 1, 2, 2, 3}
	};

	public static ArrayList<Class<? extends Mob>> getBreweryMobRotation( int depth ){
		return countedRotation( BREWERY_MOBS, BREWERY_COUNTS, depth - 16 );
	}

	//이번 판에서 그 층에 나오는 몬스터 종류. 갈래(관저, 석영 동굴, 물약 공방)는 시드로 정해진 쪽이고, 희귀 몬스터와 변종은 뺀다.
	//주술사와 정령은 색이나 원소를 가리지 않고 한 종류로 센다
	public static LinkedHashSet<Class<? extends Mob>> floorMobs( int depth ){
		ArrayList<Class<? extends Mob>> mobs;
		if (depth >= 6 && depth <= 9 && Dungeon.wardenResidence()) {
			mobs = counted( RESIDENCE_MOBS, RESIDENCE_COUNTS, depth - 6 );
		} else if (depth >= 16 && depth <= 19 && Dungeon.brewery()) {
			mobs = counted( BREWERY_MOBS, BREWERY_COUNTS, depth - 16 );
		} else {
			mobs = standardMobRotation( depth );
			if (depth >= 11 && depth <= 14 && Dungeon.quartzCaves()) {
				for (int i = 0; i < mobs.size(); i++) {
					Class<? extends Mob> sub = QUARTZ_CAVES_SUBSTITUTES.get( mobs.get( i ) );
					if (sub != null) mobs.set( i, sub );
				}
			}
		}
		LinkedHashSet<Class<? extends Mob>> kinds = new LinkedHashSet<>();
		for (Class<? extends Mob> mob : mobs) {
			if (Shaman.class.isAssignableFrom( mob )) mob = Shaman.class;
			else if (Elemental.class.isAssignableFrom( mob )) mob = Elemental.class;
			kinds.add( mob );
		}
		return kinds;
	}

	private static ArrayList<Class<? extends Mob>> counted( Class<? extends Mob>[] types, int[][] countsByFloor, int floor ){
		int[] counts = countsByFloor[Math.max( 0, Math.min( countsByFloor.length - 1, floor ) )];
		ArrayList<Class<? extends Mob>> mobs = new ArrayList<>();
		for (int i = 0; i < types.length; i++) {
			if (counts[i] > 0) mobs.add( types[i] );
		}
		return mobs;
	}

	private static ArrayList<Class<? extends Mob>> countedRotation( Class<? extends Mob>[] types, int[][] countsByFloor, int floor ){
		int[] counts = countsByFloor[Math.max( 0, Math.min( countsByFloor.length - 1, floor ) )];
		ArrayList<Class<? extends Mob>> mobs = new ArrayList<>();
		for (int i = 0; i < types.length; i++) {
			for (int n = 0; n < counts[i]; n++) {
				mobs.add( types[i] );
			}
		}
		swapMobAlts(mobs);
		Random.shuffle(mobs);
		return mobs;
	}

	//returns a rotation of standard mobs, unshuffled.
	private static ArrayList<Class<? extends Mob>> standardMobRotation( int depth ){
		switch(depth){

			// Sewers
			case 1: default:
				//3x rat, 1x snake
				return new ArrayList<>(Arrays.asList(
						Rat.class, Rat.class, Rat.class,
						Snake.class));
			case 2:
				//2x rat, 1x snake, 2x gnoll
				return new ArrayList<>(Arrays.asList(Rat.class, Rat.class,
						Snake.class,
						Gnoll.class, Gnoll.class));
			case 3:
				//1x rat, 1x snake, 3x gnoll, 1x swarm, 1x crab
				return new ArrayList<>(Arrays.asList(Rat.class,
						Snake.class,
						Gnoll.class, Gnoll.class, Gnoll.class,
						Swarm.class,
						Crab.class));
			case 4: case 5:
				//1x gnoll, 1x swarm, 2x crab, 2x slime
				return new ArrayList<>(Arrays.asList(Gnoll.class,
						Swarm.class,
						Crab.class, Crab.class,
						Slime.class, Slime.class));

			// Prison
			case 6:
				//3x skeleton, 1x thief, 1x swarm
				return new ArrayList<>(Arrays.asList(Skeleton.class, Skeleton.class, Skeleton.class,
						Thief.class,
						Swarm.class));
			case 7:
				//3x skeleton, 1x thief, 1x DM-100, 1x guard
				return new ArrayList<>(Arrays.asList(Skeleton.class, Skeleton.class, Skeleton.class,
						Thief.class,
						DM100.class,
						Guard.class));
			case 8:
				//2x skeleton, 1x thief, 2x DM-100, 2x guard, 1x necromancer
				return new ArrayList<>(Arrays.asList(Skeleton.class, Skeleton.class,
						Thief.class,
						DM100.class, DM100.class,
						Guard.class, Guard.class,
						Necromancer.class));
			case 9: case 10:
				//1x skeleton, 1x thief, 2x DM-100, 2x guard, 2x necromancer
				return new ArrayList<>(Arrays.asList(Skeleton.class,
						Thief.class,
						DM100.class, DM100.class,
						Guard.class, Guard.class,
						Necromancer.class, Necromancer.class));

			// Caves
			case 11:
				//3x bat, 1x brute, 1x shaman
				return new ArrayList<>(Arrays.asList(
						Bat.class, Bat.class, Bat.class,
						Brute.class,
						Shaman.random()));
			case 12:
				//2x bat, 2x brute, 1x shaman, 1x spinner
				return new ArrayList<>(Arrays.asList(
						Bat.class, Bat.class,
						Brute.class, Brute.class,
						Shaman.random(),
						Spinner.class));
			case 13:
				//1x bat, 2x brute, 2x shaman, 2x spinner, 1x DM-200
				return new ArrayList<>(Arrays.asList(
						Bat.class,
						Brute.class, Brute.class,
						Shaman.random(), Shaman.random(),
						Spinner.class, Spinner.class,
						DM200.class));
			case 14: case 15:
				//1x bat, 1x brute, 2x shaman, 2x spinner, 2x DM-300
				return new ArrayList<>(Arrays.asList(
						Bat.class,
						Brute.class,
						Shaman.random(), Shaman.random(),
						Spinner.class, Spinner.class,
						DM200.class, DM200.class));

			// City
			case 16:
				//3x ghoul, 1x elemental, 1x warlock
				return new ArrayList<>(Arrays.asList(
						Ghoul.class, Ghoul.class, Ghoul.class,
						Elemental.random(),
						Warlock.class));
			case 17:
				//1x ghoul, 2x elemental, 1x warlock, 1x monk
				return new ArrayList<>(Arrays.asList(
						Ghoul.class,
						Elemental.random(), Elemental.random(),
						Warlock.class,
						Monk.class));
			case 18:
				//1x ghoul, 1x elemental, 2x warlock, 2x monk, 1x golem
				return new ArrayList<>(Arrays.asList(
						Ghoul.class,
						Elemental.random(),
						Warlock.class, Warlock.class,
						Monk.class, Monk.class,
						Golem.class));
			case 19: case 20:
				//1x elemental, 2x warlock, 2x monk, 3x golem
				return new ArrayList<>(Arrays.asList(
						Elemental.random(),
						Warlock.class, Warlock.class,
						Monk.class, Monk.class,
						Golem.class, Golem.class, Golem.class));

			// Halls
			case 21:
				//2x succubus, 1x evil eye
				return new ArrayList<>(Arrays.asList(
						Succubus.class, Succubus.class,
						Eye.class));
			case 22:
				//1x succubus, 1x evil eye
				return new ArrayList<>(Arrays.asList(
						Succubus.class,
						Eye.class));
			case 23:
				//1x succubus, 2x evil eye, 1x scorpio
				return new ArrayList<>(Arrays.asList(
						Succubus.class,
						Eye.class, Eye.class,
						Scorpio.class));
			case 24: case 25: case 26:
				//1x succubus, 2x evil eye, 3x scorpio
				return new ArrayList<>(Arrays.asList(
						Succubus.class,
						Eye.class, Eye.class,
						Scorpio.class, Scorpio.class, Scorpio.class));
		}

	}

	//has a chance to add a rarely spawned mobs to the rotation
	public static void addRareMobs( int depth, ArrayList<Class<?extends Mob>> rotation ){

		switch (depth){

			// Sewers
			default:
				return;
			case 4:
				if (Random.Float() < 0.025f) rotation.add(Thief.class);
				return;

			// Prison
			case 9:
				if (Random.Float() < 0.025f) rotation.add(Bat.class);
				return;

			// Caves
			case 14:
				if (Random.Float() < 0.025f) rotation.add(Ghoul.class);
				return;

			// City
			case 19:
				if (Random.Float() < 0.025f) rotation.add(Succubus.class);
				return;
		}
	}

	//switches out regular mobs for their alt versions when appropriate
	private static void swapMobAlts(ArrayList<Class<?extends Mob>> rotation) {
		float altChance = 1 / 50f * RatSkull.exoticChanceMultiplier();
		for (int i = 0; i < rotation.size(); i++) {
			if (Random.Float() < altChance) {
				Class<? extends Mob> cl = rotation.get(i);
				Class<? extends Mob> alt = RARE_ALTS.get(cl);
				if (alt != null) {
					rotation.set(i, alt);
				}
			}
		}
	}

	public static final LinkedHashMap<Class<?extends Mob>, Class<?extends Mob>> RARE_ALTS = new LinkedHashMap<>();
	static {
		RARE_ALTS.put(Rat.class,            Albino.class);
		RARE_ALTS.put(Gnoll.class,          GnollExile.class);
		RARE_ALTS.put(Crab.class,           HermitCrab.class);
		RARE_ALTS.put(Slime.class,          CausticSlime.class);

		RARE_ALTS.put(Thief.class,          Bandit.class);
		RARE_ALTS.put(Necromancer.class,    SpectralNecromancer.class);

		RARE_ALTS.put(EmptyArmor.class,     SpikedArmor.class);
		RARE_ALTS.put(Quartermaster.class,  HeadQuartermaster.class);

		RARE_ALTS.put(Brute.class,          ArmoredBrute.class);
		RARE_ALTS.put(DM200.class,          DM201.class);

		RARE_ALTS.put(Monk.class,           Senior.class);
		//swapping to chaos elemental actually happens in Elemental.random
		RARE_ALTS.put(Elemental.class,      Elemental.ChaosElemental.class);

		RARE_ALTS.put(Scorpio.class,        Acidic.class);

		RARE_ALTS.put(LavaCrab.class,       SteelLavaCrab.class);
		RARE_ALTS.put(FlamePriest.class,    BlackFlamePriest.class);

		RARE_ALTS.put(Gastar.class,         VolatileGastar.class);
		RARE_ALTS.put(Hercules.class,       GoldenHercules.class);

		RARE_ALTS.put(BottleCrab.class,     ExoticBottleCrab.class);
		RARE_ALTS.put(StillGolem.class,     ScorchedStillGolem.class);
	}

	public static final HashMap<Class<?extends Mob>, Class<?extends Mob>> QUARTZ_CAVES_SUBSTITUTES = new HashMap<>();
	static {
		QUARTZ_CAVES_SUBSTITUTES.put(Bat.class,                 QuartzGolem.class);
		QUARTZ_CAVES_SUBSTITUTES.put(Brute.class,               Gastar.class);
		QUARTZ_CAVES_SUBSTITUTES.put(Shaman.RedShaman.class,    QuartzBolas.class);
		QUARTZ_CAVES_SUBSTITUTES.put(Shaman.BlueShaman.class,   QuartzBolas.class);
		QUARTZ_CAVES_SUBSTITUTES.put(Shaman.PurpleShaman.class, QuartzBolas.class);
		QUARTZ_CAVES_SUBSTITUTES.put(Spinner.class,             EarthenTotemist.class);
		QUARTZ_CAVES_SUBSTITUTES.put(DM200.class,               Hercules.class);
	}
}

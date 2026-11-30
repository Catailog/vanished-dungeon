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

package dev.catailog.vanisheddungeon.items.trinkets;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class OldMapScrap extends Trinket {

	{
		image = ItemSpriteSheet.OLD_MAP_SCRAP;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 10(16) -> 15(31) -> 20(51)
		return 10+5*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", Messages.decimalFormat("#.##", 100*revealChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", Messages.decimalFormat("#.##", 100*revealChance(0)));
		}
	}

	private static final float BASE_REVEAL_CHANCE = 0.4f;

	public static float revealChance( int level ){
		if (level < 0){
			return 0f;
		} else {
			return Math.min( 1f, BASE_REVEAL_CHANCE + (1f - BASE_REVEAL_CHANCE)*level/MAX_LEVEL );
		}
	}

	private final HashSet<Integer> triedFloors = new HashSet<>();

	private static final long SEED_SALT = 4703L;

	public static void onLevelEnter( Level level ){
		if (Dungeon.hero == null) return;
		OldMapScrap scrap = Dungeon.hero.belongings.getItem(OldMapScrap.class);
		if (scrap == null || !firstTimeOn(level, scrap.triedFloors)) return;

		ArrayList<ArrayList<Integer>> hiddenEntrances = level.hiddenRoomEntrances();
		if (hiddenEntrances.isEmpty()) return;

		ArrayList<Integer> entrance;
		Random.pushGenerator(floorSeed(level, SEED_SALT));
		try {
			if (Random.Float() >= procChance(revealChance(scrap.buffedLvl()))) return;
			entrance = Random.element(hiddenEntrances);
		} finally {
			Random.popGenerator();
		}

		for (int cell : entrance){
			level.discover(cell);
			level.mapped[cell] = true;
		}
		GameScene.noteOnArrival(Messages.get(OldMapScrap.class, "revealed"));
	}

	private static final String TRIED_FLOORS = "tried_floors";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		int[] floors = new int[triedFloors.size()];
		int i = 0;
		for (int floor : triedFloors) floors[i++] = floor;
		bundle.put(TRIED_FLOORS, floors);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		triedFloors.clear();
		if (bundle.contains(TRIED_FLOORS)){
			for (int floor : bundle.getIntArray(TRIED_FLOORS)) triedFloors.add(floor);
		}
	}

}

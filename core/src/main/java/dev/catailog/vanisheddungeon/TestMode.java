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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.actors.hero.Hero;

public final class TestMode {

	private TestMode(){}

	public static final boolean ENABLED = true;


	public static final boolean UNLOCK_ALL_JOURNAL = false;

	public static boolean unlockAllJournal(){
		return ENABLED && override("unlockAllJournal", UNLOCK_ALL_JOURNAL);
	}

	public static final boolean UNLOCK_ALL_DOCS = false;

	public static boolean unlockAllDocs(){
		return ENABLED && override("unlockAllDocs", UNLOCK_ALL_DOCS);
	}

	public static final boolean FORCE_LEVELGEN_FAILURE = false;

	public static boolean forceLevelGenFailure(){
		return ENABLED && override("forceLevelgenFail", FORCE_LEVELGEN_FAILURE);
	}

	public static final boolean WND_PARADE = false;

	public static boolean wndParade(){
		return ENABLED && override("wndParade", WND_PARADE);
	}

	public static final int START_DEPTH = 1;

	public static int startDepth(){
		if (pickedStartDepth != null) return pickedStartDepth;
		if (!ENABLED) return START_DEPTH;
		return Math.max(0, overrideInt("startDepth", START_DEPTH));
	}

	public static final boolean PICK_START_DEPTH = false;

	public static boolean pickStartDepth(){
		return ENABLED && override("pickStartDepth", PICK_START_DEPTH);
	}

	private static Integer pickedStartDepth = null;

	public static Integer pickedStartDepth(){
		return pickedStartDepth;
	}

	public static void pickedStartDepth( Integer depth ){
		pickedStartDepth = depth;
	}

	public static final int START_LEVEL = 1;

	public static int startLevel(){
		if (pickedStartLevel != null) return pickedStartLevel;
		if (!ENABLED) return START_LEVEL;
		return Math.max(1, Math.min(Hero.MAX_LEVEL, overrideInt("startLevel", START_LEVEL)));
	}

	public static final boolean PICK_START_LEVEL = false;

	public static boolean pickStartLevel(){
		return ENABLED && override("pickStartLevel", PICK_START_LEVEL);
	}

	private static Integer pickedStartLevel = null;

	public static Integer pickedStartLevel(){
		return pickedStartLevel;
	}

	public static void pickedStartLevel( Integer level ){
		pickedStartLevel = level;
	}

	public static final boolean GRANT_TEST_ITEMS = false;

	public static boolean grantTestItems(){
		return ENABLED && override("grantTestItems", GRANT_TEST_ITEMS);
	}

	public static final boolean UNLOCK_ALL_TALENTS = false;

	public static boolean unlockAllTalents(){
		return ENABLED && override("unlockAllTalents", UNLOCK_ALL_TALENTS);
	}

	private static boolean override(String key, boolean compiledDefault){
		String all = System.getProperty("vd.test.allFlags");
		if (all != null && !Boolean.parseBoolean(all.trim())) return false;

		String v = System.getProperty("vd.test." + key);
		return v == null ? compiledDefault : Boolean.parseBoolean(v.trim());
	}

	private static int overrideInt(String key, int compiledDefault){
		String all = System.getProperty("vd.test.allFlags");
		if (all != null && !Boolean.parseBoolean(all.trim())) return compiledDefault;

		String v = System.getProperty("vd.test." + key);
		if (v == null) return compiledDefault;
		try {
			return Integer.parseInt(v.trim());
		} catch (NumberFormatException e){
			return compiledDefault;
		}
	}
}

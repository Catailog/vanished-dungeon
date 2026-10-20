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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class WatchmanLantern extends Trinket {

	{
		image = ItemSpriteSheet.WATCHMAN_LANTERN;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 8(14) -> 10(24) -> 12(36)
		return 6+2*level();
	}

	@Override
	public String statsDesc() {
		int level = isIdentified() ? buffedLvl() : 0;
		String vision = Messages.decimalFormat("#.##", 100*(visionRangeMultiplier(level)-1f));
		String detection = Messages.decimalFormat("#.##", 100*(detectionMultiplier(level)-1f));
		return Messages.get(this, isIdentified() ? "stats_desc" : "typical_stats_desc", vision, detection);
	}

	public static float visionRangeMultiplier(){
		return visionRangeMultiplier(trinketLevel(WatchmanLantern.class));
	}

	public static float visionRangeMultiplier( int level ){
		if (level < 0){
			return 1f;
		} else {
			return 1.125f + 0.125f*level;
		}
	}

	public static float detectionMultiplier( Char noticed ){
		return noticed == Dungeon.hero ? detectionMultiplier(trinketLevel(WatchmanLantern.class)) : 1f;
	}

	public static float detectionMultiplier( int level ){
		if (level < 0){
			return 1f;
		} else {
			return 1.125f + 0.125f*level;
		}
	}

}

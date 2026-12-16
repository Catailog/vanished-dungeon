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

package dev.catailog.vanisheddungeon.items.weapon.melee;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class Crossbow extends MeleeWeapon {
	
	{
		image = ItemSpriteSheet.CROSSBOW;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1f;
		
		//check Dart.class for additional properties
		
		tier = 4;
	}

	@Override
	public int max(int lvl) {
		return  4*(tier+1) +    //20 base, down from 25
				lvl*(tier);     //+4 per level, down from +5
	}

	public int dartMin(){
		return dartMin(buffedLvl());
	}

	public int dartMin(int lvl){
		return  4 +     //4 base, up from dart base of 1
				lvl;    //+1 per level
	}

	public int dartMax(){
		return dartMax(buffedLvl());
	}

	public int dartMax(int lvl){
		return  12 +    //12 base, up from dart base of 2
				3*lvl;  //+3 per crossbow level
	}

	public String statsInfo(){
		if (isIdentified()){
			return Messages.get(this, "stats_desc", dartMin(), dartMax());
		} else {
			return Messages.get(this, "typical_stats_desc", dartMin(0), dartMax(0));
		}
	}

}

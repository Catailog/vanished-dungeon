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

package dev.catailog.vanisheddungeon.items.weapon.curses;

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class Polarized extends Weapon.Enchantment {
	
	private static ItemSprite.Glowing RED = new ItemSprite.Glowing( ItemSprite.Glowing.CURSE );
	
	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {

		//다른 저주와 달리 매 타격마다 작용(no-op 없음)해서
		//CURSE_DETONATION 기준으로는 항상 발동한 것으로 침
		justProcced = true;
		return damage;
	}

	@Override
	public int changeDamage( Weapon weapon, Char attacker, Char defender, int damage ) {
		float procChance = 1/2f * procChanceMultiplier(attacker);
		if (Random.Float() < procChance) {
			return Math.round(1.5f*damage);
		} else {
			return 0;
		}
		
	}
	
	@Override
	public boolean curse() {
		return true;
	}
	
	@Override
	public ItemSprite.Glowing glowing() {
		return RED;
	}
}

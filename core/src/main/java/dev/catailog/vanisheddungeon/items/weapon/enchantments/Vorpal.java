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

package dev.catailog.vanisheddungeon.items.weapon.enchantments;

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;

public class Vorpal extends Weapon.Enchantment {

	private static ItemSprite.Glowing RED = new ItemSprite.Glowing( 0xAA6666 );

	@Override
	protected boolean settledByDamage() {
		return true;
	}

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		if (defender.isImmune(Bleeding.class)){
			return damage;
		}

		float procChance = 1/4f * procChanceMultiplier(attacker);
		if (procRoll(procChance)) {
			float powerMulti = Math.max(1f, procChance);
			Buff.affect(defender, VorpalTracker.class, 0).powerMulti = powerMulti;
		}

		return damage;
	}

	public static class VorpalTracker extends FlavourBuff {
		public float powerMulti;
	}

	//이번 타격을 출혈로 바꾸는 표시라 두 번 걸어도 하나다
	@Override
	public int echo(Weapon weapon, Char attacker, Char defender, int damage) {
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return RED;
	}
}

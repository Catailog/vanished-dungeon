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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite.Glowing;

public class Grim extends Weapon.Enchantment {
	
	private static ItemSprite.Glowing BLACK = new ItemSprite.Glowing( 0x000000 );
	
	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {

		if (defender.isImmune(Grim.class)) {
			return damage;
		}

		int level = Math.max( 0, weapon.buffedLvl() );

		//scales from 0 - 50% based on how low hp the enemy is, plus 0-5% per level
		float maxChance = 0.5f + .05f*level;
		maxChance *= procChanceMultiplier(attacker);

		//실제 최종 피해를 알려고 버프로 로직을 미룸. Char.damage 참고.
		//방어자가 아니라 공격자에 추적하므로 다른 피해(예: 천벌)가 먼저 방어자를 처치해도 적용됨
		Buff.affect(attacker, GrimTracker.class).maxChance = maxChance;

		if (attacker.buff(GrimTracker.class) != null
				&& attacker instanceof Hero
				&& weapon.hasEnchant(Grim.class, attacker)){
			attacker.buff(GrimTracker.class).qualifiesForBadge = true;
		}

		return damage;
	}
	
	@Override
	public Glowing glowing() {
		return BLACK;
	}

	public static class GrimTracker extends Buff {

		{
			actPriority = Actor.VFX_PRIO;
		}

		public float maxChance;
		public boolean qualifiesForBadge;

		@Override
		public boolean act() {
			detach();
			return true;
		}
	};

}

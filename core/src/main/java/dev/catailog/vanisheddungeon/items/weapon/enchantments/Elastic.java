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
import dev.catailog.vanisheddungeon.actors.hero.WarriorTalents;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;

public class Elastic extends Weapon.Enchantment {
	
	private static ItemSprite.Glowing PINK = new ItemSprite.Glowing( 0xFF00FF );
	
	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage ) {
		float procChance = procChance(weapon, attacker);
		if (procRoll(procChance)) {
			knockBack(weapon, attacker, defender, Math.max(1f, procChance));
		}
		
		return damage;
	}

	private float procChance(Weapon weapon, Char attacker) {
		int level = Math.max( 0, weapon.buffedLvl() );

		// lvl 0 - 20%
		// lvl 1 - 33%
		// lvl 2 - 43%
		return (level+1f)/(level+5f) * procChanceMultiplier(attacker);
	}

	//밀려난 자리는 밀리는 움직임이 끝나야 정해지므로, 그 뒤에 한 번 더 밀친다
	@Override
	public int echo(Weapon weapon, Char attacker, Char defender, int damage) {
		float powerMulti = Math.max(1f, procChance(weapon, attacker));
		Actor.add(new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove(this);
				if (defender.isActive()) {
					knockBack(weapon, attacker, defender, powerMulti);
					WarriorTalents.announceEnchantmentEcho(attacker);
				}
				return true;
			}
		});
		return damage;
	}

	private void knockBack(Weapon weapon, Char attacker, Char defender, float powerMulti) {
		//trace a ballistica to our target (which will also extend past them
		Ballistica trajectory = new Ballistica(attacker.pos, defender.pos, Ballistica.STOP_TARGET);
		//trim it to just be the part that goes past them
		trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(trajectory.path.size()-1), Ballistica.PROJECTILE);
		//knock them back along that ballistica
		WandOfBlastWave.throwChar(defender,
				trajectory,
				Math.round(2 * powerMulti),
				!(weapon instanceof MissileWeapon),
				true,
				by( attacker ));
	}
	
	@Override
	public ItemSprite.Glowing glowing() {
		return PINK;
	}

}

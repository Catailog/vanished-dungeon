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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.effects.particles.RainbowParticle;
import dev.catailog.vanisheddungeon.items.trinkets.WondrousResin;
import dev.catailog.vanisheddungeon.items.wands.CursedWand;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class Wondrous extends Weapon.Enchantment {

	private static ItemSprite.Glowing RED = new ItemSprite.Glowing( ItemSprite.Glowing.CURSE );

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		float procChance = 1/8f * procChanceMultiplier(attacker);

		if (Random.Float() < procChance){
			justProcced = true;

			boolean positiveOnly = Random.Float() < WondrousResin.positiveCurseEffectChance();

			Ballistica aim = new Ballistica(attacker.pos, defender.pos, Ballistica.STOP_TARGET);
			defender.sprite.emitter().burst(RainbowParticle.BURST, 25);
			Actor.add(new Zap(weapon, attacker, aim, positiveOnly));
		}

		return damage;
	}

	//피해를 계산하는 도중에는 연출을 기다릴 수 없어 효과를 미뤘다가, 이 공격이 끝나고 누구도 움직이기 전에
	//저주받은 마법봉처럼 연출 뒤에 냄. 연출에서 범위를 정하는 마법봉 효과가 있어 연출을 건너뛸 수 없음
	public static class Zap extends Actor {

		{
			actPriority = VFX_PRIO;
		}

		private final Weapon weapon;
		private final Char attacker;
		private final Ballistica aim;
		private final boolean positiveOnly;

		Zap(Weapon weapon, Char attacker, Ballistica aim, boolean positiveOnly) {
			this.weapon = weapon;
			this.attacker = attacker;
			this.aim = aim;
			this.positiveOnly = positiveOnly;
		}

		@Override
		protected boolean act() {
			Actor.remove(this);
			if (!attacker.isAlive() || attacker.sprite == null || attacker.sprite.parent == null) {
				return true;
			}
			CursedWand.cursedZap(weapon, attacker, aim, positiveOnly, this::next);
			return false;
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

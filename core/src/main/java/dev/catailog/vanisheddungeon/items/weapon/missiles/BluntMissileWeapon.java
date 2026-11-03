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

package dev.catailog.vanisheddungeon.items.weapon.missiles;

import dev.catailog.vanisheddungeon.Assets;

public abstract class BluntMissileWeapon extends MissileWeapon {

	{
		hitSound = Assets.Sounds.HIT_CRUSH;

		baseUses = 12;
		sticky = false;
	}

	@Override
	public float pickupDelay() {
		return 0; //picked up instantly
	}

	// 바로 주울 수 있고 오래 쓰는 대가로 최대 피해가 표준(5 x 티어)보다 낮다
	@Override
	public int max(int lvl) {
		return  4 * tier +
				tier*lvl;
	}
}

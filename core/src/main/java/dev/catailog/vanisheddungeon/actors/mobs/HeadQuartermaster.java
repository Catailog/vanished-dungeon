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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Haste;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.sprites.QuartermasterSprite;

public class HeadQuartermaster extends Quartermaster {

	private static final float HASTE_TURNS = 5f;
	private static final float BARRIER_SHARE = 0.25f;

	{
		spriteClass = QuartermasterSprite.Head.class;

		HP = HT = 36;

		EXP = 9;
	}

	@Override
	protected void onFed( Mob ally ) {
		Buff.prolong( ally, Haste.class, HASTE_TURNS );
		Buff.affect( ally, Barrier.class ).setShield( Math.round( ally.HT * BARRIER_SHARE ) );
	}

	@Override
	public float lootChance() {
		return 1f;
	}

	@Override
	public Item createLoot() {
		return new Food();
	}

	@Override
	protected float rationChance() {
		return 0;
	}
}

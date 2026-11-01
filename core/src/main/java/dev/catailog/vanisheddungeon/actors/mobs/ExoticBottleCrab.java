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

import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.exotic.PotionOfCorrosiveGas;
import dev.catailog.vanisheddungeon.items.potions.exotic.PotionOfSnapFreeze;
import dev.catailog.vanisheddungeon.items.potions.exotic.PotionOfStormClouds;
import dev.catailog.vanisheddungeon.sprites.BottleCrabSprite;

public class ExoticBottleCrab extends BottleCrab {

	@SuppressWarnings("unchecked")
	private static final Class<? extends Potion>[] POTIONS = new Class[]{
			PotionOfSnapFreeze.class, PotionOfCorrosiveGas.class, PotionOfStormClouds.class
	};

	{
		spriteClass = BottleCrabSprite.Exotic.class;
	}

	@Override
	protected Class<? extends Potion>[] potions() {
		return POTIONS;
	}

	@Override
	public int spriteRow() {
		return BottleCrabSprite.COLORS + super.spriteRow();
	}
}

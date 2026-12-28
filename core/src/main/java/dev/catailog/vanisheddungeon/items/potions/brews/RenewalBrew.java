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

package dev.catailog.vanisheddungeon.items.potions.brews;

import dev.catailog.vanisheddungeon.actors.blobs.HealingMist;
import dev.catailog.vanisheddungeon.items.Honeypot;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class RenewalBrew extends Brew {

	{
		image = ItemSpriteSheet.BREW_RENEWAL;
		icon = ItemSpriteSheet.Icons.BREW_RENEWAL;
	}

	@Override
	public void shatter( int cell ) {
		shatterGas( cell, HealingMist.class );
	}

	@Override
	public String desc() {
		return PotionOfHealing.descFor( this, "desc" );
	}

	public static class Recipe extends dev.catailog.vanisheddungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{PotionOfHealing.class, Honeypot.ShatteredPot.class};
			inQuantity = new int[]{1, 1};

			cost = Brew.COST;

			output = RenewalBrew.class;
			outQuantity = 1;
		}

	}
}

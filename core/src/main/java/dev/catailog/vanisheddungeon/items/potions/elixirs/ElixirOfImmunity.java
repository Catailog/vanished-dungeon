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

package dev.catailog.vanisheddungeon.items.potions.elixirs;

import dev.catailog.vanisheddungeon.actors.buffs.BlobImmunity;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.potions.PotionOfPurity;
import dev.catailog.vanisheddungeon.items.potions.exotic.PotionOfCleansing;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class ElixirOfImmunity extends Elixir {

	public static final float VEIL_TURNS = 50f;

	{
		image = ItemSpriteSheet.ELIXIR_IMMUNITY;
		icon = ItemSpriteSheet.Icons.ELIXIR_IMMUNITY;
	}

	@Override
	public void apply( Hero hero ) {
		PotionOfCleansing.cleanse( hero );
		Buff.prolong( hero, BlobImmunity.class, VEIL_TURNS );
	}

	public static class Recipe extends dev.catailog.vanisheddungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{PotionOfPurity.class};
			inQuantity = new int[]{1};

			cost = Elixir.COST;

			output = ElixirOfImmunity.class;
			outQuantity = 1;
		}

	}
}

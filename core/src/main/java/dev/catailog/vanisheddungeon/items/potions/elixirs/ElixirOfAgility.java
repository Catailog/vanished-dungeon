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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHaste;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class ElixirOfAgility extends Elixir {

	{
		image = ItemSpriteSheet.ELIXIR_AGILITY;
		icon = ItemSpriteSheet.Icons.ELIXIR_AGILITY;
	}

	@Override
	public void apply( Hero hero ) {
		Buff.prolong( hero, Agility.class, Agility.DURATION );
	}

	public static class Agility extends FlavourBuff {

		public static final float DURATION = 50f;
		public static final float EVASION_MULT = 1.5f;

		{
			type = buffType.POSITIVE;
		}

		private int freeSteps = 0;

		public static void onDodge( Char defender ) {
			Agility a = defender.buff( Agility.class );
			if (a != null) a.freeSteps++;
		}

		public static boolean hasFreeStep( Char ch ) {
			Agility a = ch.buff( Agility.class );
			return a != null && a.freeSteps > 0;
		}

		public static void spendFreeStep( Char ch ) {
			Agility a = ch.buff( Agility.class );
			if (a != null && a.freeSteps > 0) a.freeSteps--;
		}

		@Override
		public int icon() {
			return BuffIndicator.HASTE;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 0f, 0.9f, 1f );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", freeSteps, dispTurns() );
		}

		private static final String FREE_STEPS = "free_steps";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( FREE_STEPS, freeSteps );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			freeSteps = bundle.getInt( FREE_STEPS );
		}
	}

	public static class Recipe extends dev.catailog.vanisheddungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{PotionOfHaste.class};
			inQuantity = new int[]{1};

			cost = Elixir.COST;

			output = ElixirOfAgility.class;
			outQuantity = 1;
		}

	}
}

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
import dev.catailog.vanisheddungeon.actors.buffs.BlobImmunity;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.potions.PotionOfPurity;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class ElixirOfImmunity extends Elixir {

	{
		image = ItemSpriteSheet.ELIXIR_IMMUNITY;
		icon = ItemSpriteSheet.Icons.ELIXIR_IMMUNITY;
	}

	@Override
	public void apply( Hero hero ) {
		Buff.prolong( hero, BlobImmunity.class, Immune.DURATION );
		Buff.prolong( hero, Immune.class, Immune.DURATION );
	}

	public static class Immune extends FlavourBuff {

		public static final float DURATION = 50f;
		public static final float HARMFUL_MULT = 0.5f;

		{
			type = buffType.POSITIVE;
		}

		//Buff.append, affect, prolong이 지속 시간을 정할 때 곱한다. 지속 시간 없이 세기로 걸리는 효과(중독, 출혈 등)는 줄지 않는다
		public static float durationFactor( Char target, Buff buff ) {
			return buff.type == buffType.NEGATIVE && target.buff( Immune.class ) != null ? HARMFUL_MULT : 1f;
		}

		@Override
		public int icon() {
			return BuffIndicator.IMMUNITY;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 1f, 0.8f, 0.3f );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns() );
		}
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

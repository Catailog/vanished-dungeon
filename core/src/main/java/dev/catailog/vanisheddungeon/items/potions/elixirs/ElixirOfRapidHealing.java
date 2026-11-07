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

import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.quest.GooBlob;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;

public class ElixirOfRapidHealing extends Elixir {

	{
		image = ItemSpriteSheet.ELIXIR_RAPID;
		icon = ItemSpriteSheet.Icons.ELIXIR_RAPID;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_DRINK ) && hero.HP >= hero.HT) {
			GLog.w( Messages.get(this, "full_health") );
			return;
		}
		super.execute( hero, action );
	}

	@Override
	public void apply( Hero hero ) {
		if (Dungeon.isChallenged(Challenges.NO_HEALING)){
			PotionOfHealing.pharmacophobiaProc(hero);
			return;
		}

		PotionOfHealing.cure( hero );

		int amount = DebtLedger.Debt.takeHealing( hero, PotionOfHealing.healAmount( hero ) );
		int healed = Math.min( amount, hero.HT - hero.HP );
		if (healed > 0) {
			hero.HP += healed;
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString(healed), FloatingText.HEALING );
		}

		int overflow = amount - healed;
		if (overflow > 0) {
			Buff.affect( hero, Barrier.class ).incShield( overflow );
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString(overflow), FloatingText.SHIELDING );
		}

		GLog.p( Messages.get(PotionOfHealing.class, "heal") );
	}

	public static class Recipe extends dev.catailog.vanisheddungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{PotionOfHealing.class, GooBlob.class};
			inQuantity = new int[]{1, 1};

			cost = Elixir.COST;

			output = ElixirOfRapidHealing.class;
			outQuantity = 1;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			Catalog.countUse(GooBlob.class);
			return super.brew(ingredients);
		}

	}
}

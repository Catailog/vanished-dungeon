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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.potions.PotionOfExperience;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.quest.ChitinShard;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.StatusPane;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ElixirOfInsight extends Elixir {

	public static final int TIERS = 4;

	{
		image = ItemSpriteSheet.ELIXIR_INSIGHT;
		icon = ItemSpriteSheet.Icons.ELIXIR_INSIGHT;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_DRINK ) && openTiers( hero ).isEmpty()) {
			GLog.w( Messages.get( this, "all_raised" ) );
			return;
		}
		super.execute( hero, action );
	}

	public static ArrayList<Integer> openTiers( Hero hero ) {
		InsightTracker tracker = hero.buff( InsightTracker.class );
		ArrayList<Integer> open = new ArrayList<>();
		for (int t = 1; t <= TIERS; t++) {
			if (tracker == null || !tracker.raised[t]) open.add( t );
		}
		return open;
	}

	@Override
	public void apply( Hero hero ) {
		ArrayList<Integer> open = openTiers( hero );
		if (open.isEmpty()) return;
		InsightTracker tracker = Buff.affect( hero, InsightTracker.class );
		//고르는 티어는 판과 이미 올린 티어 수로 정해진다
		Random.pushGenerator( Dungeon.seed + 7919L * (TIERS - open.size() + 1) );
		int tier = Random.element( open );
		Random.popGenerator();
		tracker.raised[tier] = true;
		GLog.p( Messages.get( this, "raised", tier ) );
		StatusPane.talentBlink = 10f;
		GameScene.showlevelUpStars();
	}

	public static int bonusPoints( Hero hero, int tier ) {
		InsightTracker tracker = hero.buff( InsightTracker.class );
		return tracker != null && tracker.raised[tier] ? 1 : 0;
	}

	public static class InsightTracker extends Buff {

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		private boolean[] raised = new boolean[TIERS + 1];

		private static final String RAISED = "raised";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( RAISED, raised );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			raised = bundle.getBooleanArray( RAISED );
		}
	}

	public static class Recipe extends dev.catailog.vanisheddungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{PotionOfExperience.class, ChitinShard.class};
			inQuantity = new int[]{1, 1};

			cost = Elixir.COST;

			output = ElixirOfInsight.class;
			outQuantity = 1;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			Catalog.countUse(ChitinShard.class);
			return super.brew(ingredients);
		}

	}
}

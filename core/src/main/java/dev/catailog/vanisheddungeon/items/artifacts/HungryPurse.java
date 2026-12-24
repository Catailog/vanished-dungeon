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

package dev.catailog.vanisheddungeon.items.artifacts;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class HungryPurse extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_PURSE;

		levelCap = 10;
	}

	private int goldEaten = 0;

	public int growthGoal(){
		return 200 + 50*level();
	}

	private void eat( int amount ){
		if (level() >= levelCap) return;
		goldEaten += amount;
		boolean grew = false;
		while (level() < levelCap && goldEaten >= growthGoal()) {
			goldEaten -= growthGoal();
			upgrade();
			Catalog.countUse(getClass());
			grew = true;
		}
		if (level() >= levelCap) goldEaten = 0;
		if (grew) {
			Sample.INSTANCE.play( Assets.Sounds.GOLD );
			GLog.p( Messages.get(this, "levelup") );
		}
		updateQuickslot();
	}

	public static float goldBonus( int level ){
		return 0.1f + 0.05f*level;
	}

	public static int goldAmount( Hero hero, int amount ){
		purseAppetite purse = hero.buff(purseAppetite.class);
		if (purse == null || !purse.isWorking()) return amount;
		purse.purse().eat( amount );
		return amount + Math.round(amount * goldBonus(purse.itemLevel()));
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new purseAppetite();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (isEquipped( Dungeon.hero )){
			if (cursed && !curseNullified()) {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			} else {
				desc += "\n\n" + Messages.get(this, "desc_worn", Math.round(100*goldBonus(level())));
				if (level() < levelCap) desc += " " + Messages.get(this, "desc_hint", growthGoal() - goldEaten);
			}
		}

		return desc;
	}

	private static final String GOLD_EATEN = "gold_eaten";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GOLD_EATEN, goldEaten );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		goldEaten = bundle.getInt( GOLD_EATEN );
	}

	public class purseAppetite extends ArtifactBuff {

		HungryPurse purse(){
			return HungryPurse.this;
		}

		@Override
		public boolean act() {
			if (isCursed() && Dungeon.gold > 0 && Random.Float() < procChance(0.1f)){
				Dungeon.gold--;
				updateQuickslot();
			}
			spend( TICK );
			return true;
		}
	}
}

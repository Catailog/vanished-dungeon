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

package dev.catailog.vanisheddungeon.items.trinkets;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class EchoConch extends Trinket {

	{
		image = ItemSpriteSheet.ECHO_CONCH;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 10(16) -> 15(31) -> 20(51)
		return 10+5*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", Messages.decimalFormat("#.##", 100*echoChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", Messages.decimalFormat("#.##", 100*echoChance(0)));
		}
	}

	public static float echoChance( int level ){
		if (level < 0){
			return 0f;
		} else {
			return 0.05f + 0.05f*level;
		}
	}

	//이 소라껍데기가 굴린 물약/주문서 수. 한 판의 모든 굴림이 던전 시드에서 나오게 하려는 값
	private int rolls = 0;

	private static final long SEED_SALT = 6151L;

	public static boolean echoes( Item consumable ){
		if (consumable instanceof PotionOfStrength || consumable instanceof ScrollOfUpgrade){
			return false;
		}
		if (Dungeon.hero == null) return false;
		EchoConch conch = Dungeon.hero.belongings.getItem(EchoConch.class);
		if (conch == null) return false;

		boolean echo;
		Random.pushGenerator(Dungeon.seed + SEED_SALT * (conch.rolls + 1));
		try {
			echo = Random.Float() < procChance(echoChance(conch.buffedLvl()));
		} finally {
			Random.popGenerator();
		}
		conch.rolls++;

		if (echo) GLog.p(Messages.get(EchoConch.class, "echo"));
		return echo;
	}

	private static final String ROLLS = "rolls";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ROLLS, rolls);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		rolls = bundle.getInt(ROLLS);
	}

}

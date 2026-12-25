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

package dev.catailog.vanisheddungeon.items.quest;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.PangaionLevel;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

public class ThracianPickaxe extends Pickaxe {

	{
		image = ItemSpriteSheet.THRACIAN_PICKAXE;
		staysOnFloor = true;
	}

	public static ThracianPickaxe from( Pickaxe pick ) {
		ThracianPickaxe thracian = new ThracianPickaxe();
		thracian.level( pick.trueLevel() );
		thracian.curseInfusionBonus = pick.curseInfusionBonus;
		thracian.masteryPotionBonus = pick.masteryPotionBonus;
		thracian.enchantment = pick.enchantment;
		thracian.enchantHardened = pick.enchantHardened;
		thracian.augment = pick.augment;
		thracian.cursed = pick.cursed;
		thracian.identify( false );
		return thracian;
	}


	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (Dungeon.level instanceof PangaionLevel) {
			actions.remove( AC_DROP );
			actions.remove( AC_THROW );
		}
		return actions;
	}

	public static void onLevelSwitched( Level from, Level to, Hero hero ) {
		if (hero == null || !(from instanceof PangaionLevel) || to instanceof PangaionLevel) return;
		discard( hero );
	}

	public static void discard( Hero hero ) {
		//영웅이 가진 것을 전부 훑음. 죽으면 가방부터 사라지므로 잃어버린 가방도 포함
		ArrayList<ThracianPickaxe> picks = new ArrayList<>();
		for (Item item : hero.belongings) {
			if (item instanceof ThracianPickaxe) picks.add( (ThracianPickaxe) item );
		}
		for (ThracianPickaxe pick : picks) {
			if (pick.isEquipped( hero )) {
				boolean wasCursed = pick.cursed;
				pick.cursed = false;
				pick.doUnequip( hero, false );
				pick.cursed = wasCursed;
			} else {
				pick.detachAll( hero.belongings.backpack );
			}
		}
	}
}

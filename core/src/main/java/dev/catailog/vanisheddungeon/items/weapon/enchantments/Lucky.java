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

package dev.catailog.vanisheddungeon.items.weapon.enchantments;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.WarriorTalents;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.rings.RingOfWealth;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite.Glowing;
import com.watabou.noosa.Visual;

import java.util.ArrayList;

public class Lucky extends Weapon.Enchantment {

	private static ItemSprite.Glowing GREEN = new ItemSprite.Glowing( 0x00FF00 );
	
	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		int level = Math.max( 0, weapon.buffedLvl() );

		// lvl 0 - 10%
		// lvl 1 - 12%
		// lvl 2 - 14%
		float procChance = (level+4f)/(level+40f) * procChanceMultiplier(attacker);
		if (procRoll(procChance)){

			float powerMulti = Math.max(1f, procChance);

			//default is -5: 80% common, 20% uncommon, 0% rare
			//ring level increases by 1 for each 20% above 100% proc rate
			LuckProc luck = Buff.affect(defender, LuckProc.class);
			luck.ringLevel = -10 + Math.round(5*powerMulti);
			luck.echoed = false;
		} else {
			//in rare cases where we attack many times at once (e.g. gladiator fury)
			// make sure that failed luck procs override prior succeeded ones
			if (defender.buff(LuckProc.class) != null){
				defender.buff(LuckProc.class).detach();
			}
		}
		
		return damage;

	}
	
	//이 타격에 쓰러져 전리품이 나올 때에야 두 번이 된다. 그래서 특성 이름도 그때 띄운다
	@Override
	public int echo(Weapon weapon, Char attacker, Char defender, int damage) {
		LuckProc luck = defender.buff(LuckProc.class);
		if (luck != null) luck.echoed = true;
		return damage;
	}

	public static Item genLoot(){
		//80% common, 20% uncommon, 0% rare
		return RingOfWealth.genConsumableDrop(-5);
	}

	public static void showFlare( Visual vis ){
		RingOfWealth.showFlareForBonusDrop(vis);
	}

	@Override
	public Glowing glowing() {
		return GREEN;
	}
	
	//used to keep track of whether a luck proc is incoming. see Mob.die()
	public static class LuckProc extends Buff {

		private int ringLevel = -5;
		private boolean echoed = false;
		
		@Override
		public boolean act() {
			detach();
			return true;
		}

		public ArrayList<Item> genLoot(){
			detach();
			ArrayList<Item> loot = new ArrayList<>();
			loot.add(RingOfWealth.genConsumableDrop(ringLevel));
			if (echoed) {
				loot.add(RingOfWealth.genConsumableDrop(ringLevel));
				WarriorTalents.announceEnchantmentEcho(Dungeon.hero);
			}
			return loot;
		}
	}
	
}

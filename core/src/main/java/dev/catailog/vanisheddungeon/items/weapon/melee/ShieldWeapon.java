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

package dev.catailog.vanisheddungeon.items.weapon.melee;

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;

public abstract class ShieldWeapon extends MeleeWeapon {

	// 1티어도 강화하면 최대 피해가 오르도록 강화당 상승은 최소 1
	@Override
	public int max(int lvl) {
		return  Math.round(3f*(tier+1)) +
				lvl*Math.max(1, tier-1);
	}

	@Override
	public int defenseFactor( Char owner ) {
		return DRMax();
	}

	public int DRMax(){
		return DRMax(buffedLvl());
	}

	public abstract int DRMax(int lvl);

	protected abstract int guardTurns(int lvl);

	public String statsInfo(){
		if (isIdentified()){
			return Messages.get(this, "stats_desc", DRMax(buffedLvl()));
		} else {
			return Messages.get(this, "typical_stats_desc", DRMax(0));
		}
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		RoundShield.guardAbility(hero, guardTurns(buffedLvl()), this);
	}

	@Override
	public String abilityInfo() {
		if (levelKnown){
			return Messages.get(this, "ability_desc", guardTurns(buffedLvl()));
		} else {
			return Messages.get(this, "typical_ability_desc", guardTurns(0));
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(guardTurns(level));
	}

}

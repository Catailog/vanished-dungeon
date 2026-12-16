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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class FarewellStrike extends Buff {

	{
		type = buffType.POSITIVE;
	}

	public int bonus = 0;

	//시체를 여럿 거둬도 쌓이지 않음
	public void set( int amount ) {
		bonus = Math.max( bonus, amount );
	}

	@Override
	public int icon() {
		return BuffIndicator.WEAPON;
	}

	@Override
	public int talentIcon() {
		return Talent.FAREWELL_TO_DEAD.icon();
	}

	@Override
	public String iconTextDisplay() {
		return "+" + bonus;
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", bonus );
	}

	private static final String BONUS = "bonus";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BONUS, bonus );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		bonus = bundle.getInt( BONUS );
	}
}

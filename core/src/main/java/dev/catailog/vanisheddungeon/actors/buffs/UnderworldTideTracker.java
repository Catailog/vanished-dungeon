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

import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;

//저승의 밀물로 충전량이 빨리 차는 동안에만 HUD에 뜬다
public class UnderworldTideTracker extends Buff {

	{
		type = buffType.POSITIVE;
	}

	private boolean flowing() {
		return target instanceof Hero && GravekeeperTalents.tideBonus( (Hero) target ) > 0f;
	}

	@Override
	public boolean act() {
		if (!(target instanceof Hero) || !((Hero) target).hasTalent( Talent.UNDERWORLD_TIDE )) {
			detach();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return flowing() ? BuffIndicator.RECHARGING : BuffIndicator.NONE;
	}

	@Override
	public int talentIcon() {
		return Talent.UNDERWORLD_TIDE.icon();
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", Math.round( GravekeeperTalents.tideBonus( (Hero) target ) * 100 ) );
	}
}

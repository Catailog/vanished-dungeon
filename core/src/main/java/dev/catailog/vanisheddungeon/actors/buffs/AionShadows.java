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

import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;

public class AionShadows extends Buff {

	{
		//중립 버프는 되감기로 복구되지 않음
		type = buffType.NEUTRAL;
		announced = false;
	}

	@Override
	public boolean act() {
		spend( TICK );
		if (!(target instanceof Aion) || !Aion.fightActive()) detach();
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.AFTERIMAGE;
	}

	@Override
	public buffType iconTextType() {
		return buffType.POSITIVE;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( Aion.shadowCount() );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", Aion.shadowCount(), Aion.MAX_AFTERIMAGES );
	}
}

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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;

public class IasonBarrier extends ShieldBuff {

	{
		type = buffType.POSITIVE;
		announced = false;
	}

	//맞아서 깨질 때뿐 아니라 이로운 효과를 지우는 아이템으로 사라질 때도 깨진 것으로 침. 싸움이 끝나 이아손이 치워질 때는 아님
	@Override
	public void detach() {
		Char bearer = target;
		super.detach();
		if (bearer instanceof Iason && Actor.chars().contains( bearer )) ((Iason) bearer).onBarrierBroken();
	}
}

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

package dev.catailog.vanisheddungeon.actors.mobs.npcs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.journal.Bestiary;

public abstract class NPC extends Mob {

	{
		HP = HT = 1;
		EXP = 0;

		alignment = Alignment.NEUTRAL;
		state = PASSIVE;

		//본디 적이 아니라서 아군으로 만들 것이 없다
		immunities.add( AllyBuff.class );

		//말을 걸 인물이 잠들었다 깨면 자리를 떠나 돌아다닌다
		if (holdsGround()) properties.add( Property.UNAFFECTED );
	}

	@Override
	protected boolean act() {
		if (Dungeon.level.heroFOV[pos]){
			Bestiary.setSeen(getClass());
		}

		//예전 판에서 이미 싸우거나 돌아다니던 인물도 다음 차례에 멈춘다
		if (holdsGround() && staysPut()) state = PASSIVE;

		return super.act();
	}

	@Override
	public void beckon( int cell ) {
	}

	//선 칸이 안정된 지반인지. 의뢰인과 상점 주인처럼 말을 걸 인물만 그렇고, NPC를 잇는 소환수나 장치는 아니다
	public boolean holdsGround() {
		return false;
	}

	
}
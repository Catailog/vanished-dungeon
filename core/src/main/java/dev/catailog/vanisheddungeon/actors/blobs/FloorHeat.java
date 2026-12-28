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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.messages.Messages;

//노심 화염이 뿌리는 열기. 불처럼 번지고 태우지만, 노심 화염 층에서는 몸에 불을 붙이지 않고 칸을 데운다.
//같은 칸에 진짜 불이 함께 있을 수 있다
public class FloorHeat extends Fire {

	//식는 순간에 말려, 물 한 번이 열기 한 번을 끝까지 막게 한다
	@Override
	protected void evolve() {
		super.evolve();
		if (!Dungeon.level.heats( getClass() )) return;
		for (int cell = 0; cell < cur.length; cell++) {
			if (cur[cell] > 0 && off[cell] == 0) Dungeon.level.evaporate( cell );
		}
	}

	private boolean steams( int cell ) {
		return Dungeon.level.heats( getClass() ) && Dungeon.level.water[cell];
	}

	@Override
	public int tileIcon() {
		return BuffIndicator.HEAT;
	}

	@Override
	public String tileDesc( int cell ) {
		return steams( cell ) ? Messages.get( this, "steaming_desc" ) : super.tileDesc( cell );
	}

	@Override
	public String tileName( int cell ) {
		return steams( cell ) ? Messages.get( this, "steaming_name" ) : super.tileName( cell );
	}
}

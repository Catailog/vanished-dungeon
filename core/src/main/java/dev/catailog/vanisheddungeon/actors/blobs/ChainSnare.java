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

import dev.catailog.vanisheddungeon.levels.traps.ChainTrap;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;

public class ChainSnare extends ScatteredTurns {

	@Override
	protected ScatteredTrap piece() {
		return new ChainTrap();
	}

	//시간이 지나도 남던 저장의 사슬은 값이 1임
	@Override
	protected int turnsFromOld( int value ) {
		return ChainTrap.TURNS;
	}
}

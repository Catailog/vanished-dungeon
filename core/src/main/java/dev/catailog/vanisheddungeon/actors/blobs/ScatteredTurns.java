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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;

import java.util.ArrayList;

//바닥에 깔린 것이 사라지기까지 남은 턴. 칸의 값이 남은 턴임
public abstract class ScatteredTurns extends Blob {

	{
		//영웅보다 먼저 움직여 사라진 칸의 성질이 영웅 차례에 맞음
		actPriority = HERO_PRIO + 1;
	}

	private final ArrayList<Integer> over = new ArrayList<>();

	protected abstract ScatteredTrap piece();

	private boolean mine( Trap trap ) {
		return trap instanceof ScatteredTrap && ((ScatteredTrap) trap).turns() == getClass();
	}

	//턴만 있고 깔린 것이 없는 저장에서 칸마다 깔아 둠. 옛 저장의 값은 턴이 아닐 수 있음
	public void layOut( Level level ) {
		if (cur == null) return;
		for (int cell = 0; cell < cur.length; cell++) {
			if (cur[cell] == 0 || mine( level.traps.get( cell ) )) continue;
			int turns = turnsFromOld( cur[cell] );
			volume += turns - cur[cell];
			cur[cell] = turns;
			piece().lay( level, cell );
		}
	}

	protected int turnsFromOld( int value ) {
		return value;
	}

	@Override
	protected void evolve() {
		int w = Dungeon.level.width();
		for (int i = area.left; i < area.right; i++) {
			for (int j = area.top; j < area.bottom; j++) {
				int cell = i + j * w;
				off[cell] = Math.max( 0, cur[cell] - 1 );
				volume += off[cell];
				if (cur[cell] > 0 && off[cell] == 0) over.add( cell );
			}
		}
	}

	@Override
	public boolean act() {
		boolean result = super.act();
		for (int cell : over) liftAt( cell );
		over.clear();
		return result;
	}

	@Override
	public void clear( int cell ) {
		super.clear( cell );
		liftAt( cell );
	}

	@Override
	public void fullyClear() {
		super.fullyClear();
		for (Trap trap : Dungeon.level.traps.valueList()) if (mine( trap )) trap.disarm();
	}

	private void liftAt( int cell ) {
		Trap trap = Dungeon.level.traps.get( cell );
		if (mine( trap )) trap.disarm();
	}
}

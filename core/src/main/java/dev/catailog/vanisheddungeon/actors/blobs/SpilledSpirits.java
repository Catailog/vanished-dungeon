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

import dev.catailog.vanisheddungeon.effects.LiquidPool;
import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;

import java.util.ArrayList;

//퍼지지 않고 고여 있다가, 불이 닿으면 이어진 칸으로 한 턴에 한 칸씩 번짐
public class SpilledSpirits extends Blob {

	private static final int BURN_TIME = 3;

	//물 칸에서는 씻겨 사라진다
	public static void spill( int cell, int turns ) {
		if (!Dungeon.level.water[cell]) GameScene.add( Blob.seed( cell, turns, SpilledSpirits.class ) );
	}

	@Override
	protected void evolve() {
		int width = Dungeon.level.width();
		//방금 붙인 불이 옆 칸으로 바로 옮겨붙지 않게 모두 고른 뒤 붙임
		ArrayList<Integer> caught = new ArrayList<>();

		for (int i = area.left; i < area.right; i++) {
			for (int j = area.top; j < area.bottom; j++) {
				int cell = i + j * width;
				off[cell] = 0;
				if (cur[cell] <= 0 || Dungeon.level.water[cell]) continue;

				if (ScatteredFlame.burningAt( cell )
						|| ScatteredFlame.burningAt( cell - 1 )
						|| ScatteredFlame.burningAt( cell + 1 )
						|| ScatteredFlame.burningAt( cell - width )
						|| ScatteredFlame.burningAt( cell + width )) {
					caught.add( cell );
				} else {
					off[cell] = cur[cell] - 1;
					volume += off[cell];
				}
			}
		}
		for (int cell : caught) GameScene.add( Blob.seed( cell, BURN_TIME, Fire.class ) );
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.add( LiquidPool.reagent( this ) );
	}

	@Override
	public int cellIcon() {
		return CellIcon.SPILLED;
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}

}

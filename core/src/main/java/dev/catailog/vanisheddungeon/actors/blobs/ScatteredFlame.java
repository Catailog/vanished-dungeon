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
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.custom.HotFloor;

//번지지 않고 그 칸에서만 타는 불. 약통과 약액 증기를 터뜨리는 불씨 자리
public class ScatteredFlame extends Blob {

	{
		harmful = true;
	}

	@Override
	protected void evolve() {
		int width = Dungeon.level.width();
		area.setEmpty();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			off[cell] = cur[cell] > 0 && !Freezing.coldAt( cell ) ? cur[cell] - 1 : 0;
			if (off[cell] > 0) {
				Fire.burn( cell, ScatteredFlame.class );
				volume += off[cell];
				area.union( cell % width, cell / width );
			}
		}
	}

	public static boolean burningAt( int cell ) {
		Blob flames = Dungeon.level.blobs.get( ScatteredFlame.class );
		Blob fire = Dungeon.level.blobs.get( Fire.class );
		Blob inferno = Dungeon.level.blobs.get( Inferno.class );
		return (flames != null && flames.volume > 0 && flames.cur[cell] > 0)
				|| (fire != null && fire.volume > 0 && fire.cur[cell] > 0)
				|| (inferno != null && inferno.volume > 0 && inferno.cur[cell] > 0);
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		HotFloor.pour( emitter, this, ScatteredFlame.class, 0.05f );
	}

	@Override
	public int tileIcon() {
		return BuffIndicator.FIRE;
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}
}

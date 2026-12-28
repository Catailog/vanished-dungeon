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

import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.particles.SnowParticle;
import dev.catailog.vanisheddungeon.messages.Messages;

//냉각 밸브가 뿜는 냉기. 얼리지 않고 그 안의 불과 열기만 끄고 막음
public class CoolingMist extends Blob {

	@Override
	protected void evolve() {
		Blob fire = Dungeon.level.blobs.get( Fire.class );
		Blob flames = Dungeon.level.blobs.get( ScatteredFlame.class );
		Blob heat = Dungeon.level.blobs.get( FloorHeat.class );
		int width = Dungeon.level.width();
		area.setEmpty();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;
			if (cur[cell] <= 0) continue;

			if (fire != null) fire.clear( cell );
			if (flames != null) flames.clear( cell );
			if (heat != null) heat.clear( cell );
			Char ch = Actor.findChar( cell );
			if (ch instanceof CoreFlame) {
				((CoreFlame) ch).cool();
			} else if (ch != null) {
				Buff.detach( ch, Burning.class );
			}

			if (off[cell] > 0) {
				volume += off[cell];
				area.union( cell % width, cell / width );
			}
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		GasPuffs.fill( emitter, this, GasPuffs.Gas.COOLING );
		if (!EffectLook.classic()) emitter.pour( SnowParticle.FACTORY, 0.35f );
	}

	@Override
	public int cellIcon() {
		return CellIcon.COOLING;
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}
}

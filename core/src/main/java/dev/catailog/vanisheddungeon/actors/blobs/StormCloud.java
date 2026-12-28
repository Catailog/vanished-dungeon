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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.BlobParticles;
import dev.catailog.vanisheddungeon.effects.CellParticles;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.CellIcon;

public class StormCloud extends Blob {

	{
		harmful = true;
	}
	
	@Override
	protected void evolve() {
		super.evolve();
		
		int cell;

		Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				cell = i + j*Dungeon.level.width();
				if (cur[cell] > 0) {
					Dungeon.level.setCellToWater(cell);
					if (fire != null){
						fire.clear(cell);
					}

					//fiery enemies take damage as if they are in toxic gas
					Char ch = Actor.findChar(cell);
					if (ch != null
							&& !ch.isImmune(getClass())
							&& Char.hasProp(ch, Char.Property.FIERY)){
						ch.damage(1 + Dungeon.scalingDepth()/5, this);
					}
				}
			}
		}
	}
	
	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		GasPuffs.fill( emitter, this, GasPuffs.Gas.STORM );
		BlobParticles.fill( emitter, this, CellParticles.Grain.RAIN, 0.04f );
	}
	
	@Override
	public int cellIcon() {
		return CellIcon.STORM;
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
	
}

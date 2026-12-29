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

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.BlobParticles;
import dev.catailog.vanisheddungeon.effects.CellParticles;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;

//풀려난 재앙이 깔린 칸. 퍼지지 않고 줄어들기만 하며, 해치는 것과 옮기는 것은 PandoraPlagues가 한다
public abstract class PandoraBlob extends Blob {

	{
		harmful = true;
	}

	//생김새가 같은 것의 이름과 설명을 빌림
	protected abstract Class<? extends Blob> like();

	@Override
	protected void evolve() {
		for (int cell = 0; cell < cur.length; cell++) {
			off[cell] = Math.max( 0, cur[cell] - 1 );
			volume += off[cell];
		}
	}

	public boolean covers( int cell ) {
		return volume > 0 && cur[cell] > 0;
	}

	@Override
	public String tileName() {
		return Messages.get( like(), "name" );
	}

	@Override
	public String tileDesc() {
		return Messages.get( like(), "desc" );
	}

	public static class Flame extends PandoraBlob {
		@Override
		public int tileIcon() {
			return BuffIndicator.FIRE;
		}

		@Override
		protected Class<? extends Blob> like() {
			return Fire.class;
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			BlobParticles.fill( emitter, this, CellParticles.Grain.FLAME, 0.03f );
		}
	}

	public static class Gas extends PandoraBlob {
		@Override
		public int cellIcon() {
			return CellIcon.TOXIC;
		}

		@Override
		protected Class<? extends Blob> like() {
			return ToxicGas.class;
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			GasPuffs.fill( emitter, this, GasPuffs.Gas.TOXIC );
		}
	}

	public static class Dark extends PandoraBlob {
		@Override
		public int cellIcon() {
			return CellIcon.DARKNESS;
		}

		@Override
		protected Class<? extends Blob> like() {
			return Dark.class;
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			GasPuffs.fill( emitter, this, GasPuffs.Gas.DARK );
		}

		@Override
		protected void evolve() {
			super.evolve();
			for (int cell = 0; cell < cur.length; cell++) {
				if (cur[cell] > 0 && off[cell] == 0) cellsToFlagUpdate.add( cell );
			}
			if (!cellsToFlagUpdate.isEmpty()) Dungeon.observe();
		}

		@Override
		public void onBuildFlagMaps( Level l ) {
			for (int cell = 0; cell < l.length(); cell++) onUpdateCellFlags( l, cell );
		}

		@Override
		public void onUpdateCellFlags( Level l, int cell ) {
			if (covers( cell )) l.losBlocking[cell] = true;
		}
	}
}

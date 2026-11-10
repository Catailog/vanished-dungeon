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

package dev.catailog.vanisheddungeon.items.bombs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

public class GasBomb extends Bomb {

	@Override
	protected boolean breaksObstacles() {
		return false;
	}


	public static final int GAS_PER_CELL = 40;

	{
		image = ItemSpriteSheet.GAS_BOMB;
	}

	@Override
	protected int explosionRange() {
		return 2;
	}

	protected Class<? extends Blob> gas() {
		return ToxicGas.class;
	}

	@Override
	public void explode( int cell ) {
		super.explode( cell );
		boolean[] area = effectArea( cell );
		for (int i = 0; i < area.length; i++) {
			if (area[i]) GameScene.add( Blob.seed( i, GAS_PER_CELL, gas() ) );
		}
		if (Dungeon.level.heroFOV[cell]) Sample.INSTANCE.play( Assets.Sounds.GAS );
	}

	@Override
	public int value() {
		return quantity * (20 + 30);
	}
}

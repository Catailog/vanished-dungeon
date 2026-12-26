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

package dev.catailog.vanisheddungeon.effects;

import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.Icons;

import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

public class AionPlateMarker extends Image {

	private static final int COLOR = 0x44E000;
	private static final float PULSE_SPEED = 6f;
	private static final float PULSE_SIZE = 0.25f;

	private float time = 0;

	public AionPlateMarker( int pos ) {
		super( Icons.get( Icons.TARGET ) );
		hardlight( COLOR );
		origin.set( width / 2f );
		point( DungeonTilemap.tileToWorld( pos ) );
		Replay.mark( this, () -> new AionPlateMarker( pos ) );
	}

	@Override
	public void kill() {
		Replay.unmark( this );
		super.kill();
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		scale.set( 1f + PULSE_SIZE * (float) Math.sin( time * PULSE_SPEED ) );
	}

	public void remove() {
		killAndErase();
	}
}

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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class TargetedCell extends Image {

	public int pos;

	public float time;

	private float alpha;

	private static final ArrayList<TargetedCell> held = new ArrayList<>();

	public TargetedCell( int pos, int color ) {
		this( pos, color, 0 );
	}

	public TargetedCell( int pos, int color, float holdTurns ) {
		super( Icons.get( Icons.TARGET ) );
		hardlight( color );

		origin.set( width / 2f );

		point( DungeonTilemap.tileToWorld( pos ) );

		this.pos = pos;
		this.time = holdTurns > 0 ? Actor.now() + holdTurns : 0;

		alpha = 1f;

		if (time > 0) {
			synchronized (held) { held.add( this ); }
		}
	}

	@Override
	public void update() {
		alpha -= Game.elapsed / 2f;
		if (time > 0 && time >= Actor.now()) {
			alpha = Math.max( alpha, 0.6f );
		}
		if (alpha > 0) {
			alpha( alpha );
			scale.set( alpha );
		} else {
			if (time > 0) {
				synchronized (held) { held.remove( this ); }
			}
			killAndErase();
		}
	}

	public static void fixTime( float min ) {
		synchronized (held) {
			for (TargetedCell c : held) {
				c.time -= min;
			}
		}
	}
}

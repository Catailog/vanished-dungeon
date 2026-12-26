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
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.RectF;

public class CroakRing extends MovieClip {

	public static final int FRAME_COUNT = 16;

	private final int pos;
	private boolean dismissed = false;

	public CroakRing( int pos, int phase ) {
		super( Assets.Effects.CROAK_RINGS );

		this.pos = pos;

		TextureFilm frames = new TextureFilm( texture, DungeonTilemap.SIZE, DungeonTilemap.SIZE );

		Animation widen = new Animation( 12, true );
		RectF[] rects = new RectF[FRAME_COUNT];
		for (int i = 0; i < FRAME_COUNT; i++) {
			rects[i] = frames.get( i );
		}
		widen.frames( rects );
		play( widen );

		curFrame = phase % FRAME_COUNT;
		frame( widen.frames[curFrame] );

		point( DungeonTilemap.tileToWorld( pos ) );
		Replay.mark( this, () -> new CroakRing( pos, phase ) );
	}

	@Override
	public void kill() {
		Replay.unmark( this );
		super.kill();
	}

	public void dismiss() {
		dismissed = true;
	}

	@Override
	public void update() {
		super.update();

		if (dismissed) {
			killAndErase();
			return;
		}

		visible = Dungeon.level.heroFOV[pos];
	}
}

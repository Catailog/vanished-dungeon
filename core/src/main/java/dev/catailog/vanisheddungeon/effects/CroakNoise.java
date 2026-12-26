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
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

public class CroakNoise extends MovieClip implements MovieClip.Listener {

	private static final int FRAME_COUNT = 8;

	public CroakNoise() {
		super( Assets.Effects.CROAK_NOISE );

		TextureFilm frames = new TextureFilm( texture, DungeonTilemap.SIZE, DungeonTilemap.SIZE );

		Animation burst = new Animation( 24, false );
		com.watabou.utils.RectF[] rects = new com.watabou.utils.RectF[FRAME_COUNT];
		for (int i = 0; i < FRAME_COUNT; i++) {
			rects[i] = frames.get( i );
		}
		burst.frames( rects );

		listener = this;
		play( burst );
	}

	public static void at( int cell ) {
		if (!Dungeon.level.heroFOV[cell]) return;

		Replay.effect( () -> at( cell ) );
		CroakNoise noise = new CroakNoise();
		noise.point( DungeonTilemap.tileToWorld( cell ) );
		GameScene.effect( noise );
	}

	@Override
	public void onComplete( Animation anim ) {
		killAndErase();
	}
}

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
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;

public class MoltenBurrowEffect extends MovieClip implements MovieClip.Listener {

	public MoltenBurrowEffect( boolean flipped ) {
		super( Assets.Sprites.MOLTEN_FIGURE );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		Animation burrow = new Animation( 10, false );
		burrow.frames( frames, 8, 9, 10, 11 );

		flipHorizontal = flipped;
		listener = this;
		play( burrow );
	}

	public static void at( int cell, boolean flipped ) {
		Replay.effect( () -> at( cell, flipped ) );
		MoltenBurrowEffect effect = new MoltenBurrowEffect( flipped );

		final int csize = DungeonTilemap.SIZE;
		effect.point( new PointF(
				PixelScene.align( Camera.main, ((cell % Dungeon.level.width()) + 0.5f) * csize - effect.width() * 0.5f ),
				PixelScene.align( Camera.main, ((cell / Dungeon.level.width()) + 1.0f) * csize - effect.height() ) ) );

		GameScene.effect( effect );
	}

	@Override
	public void onComplete( Animation anim ) {
		kill();
	}
}

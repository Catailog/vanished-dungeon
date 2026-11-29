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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.Assets;
import com.watabou.noosa.TextureFilm;

public abstract class PangaionRaisedSprite extends MobSprite {

	public PangaionRaisedSprite() {
		super();

		texture( sheet() );

		TextureFilm frames = new TextureFilm( texture, frameWidth(), 16 );

		idle = new Animation( 4, true );
		idle.frames( frames, 0, 0, 1, 0, 2, 0, 3, 0 );

		run = new Animation( 12, true );
		run.frames( frames, 4, 5, 6, 7 );

		attack = new Animation( 10, false );
		attack.frames( frames, 8, 9, 10 );

		die = new Animation( 12, false );
		die.frames( frames, 11, 12, 13, 14, 15 );

		play( idle );
	}

	protected abstract String sheet();

	protected int frameWidth() {
		return 16;
	}

	public static class RubbleLump extends PangaionRaisedSprite {
		private static final int FRAME_WIDTH = 24;
		private static final int BODY_LEFT   = 5;
		private static final int BODY_WIDTH  = 14;
		private static final int BODY_TOP    = 1;

		@Override
		protected String sheet() {
			return Assets.Sprites.RUBBLE_LUMP;
		}

		@Override
		protected int frameWidth() {
			return FRAME_WIDTH;
		}

		@Override
		protected float bodyLeft() {
			return BODY_LEFT;
		}

		@Override
		public float bodyY() {
			return y + BODY_TOP;
		}

		@Override
		public float bodyWidth() {
			return BODY_WIDTH;
		}
	}

	public static class CrystalShard extends PangaionRaisedSprite {
		@Override
		protected String sheet() {
			return Assets.Sprites.CRYSTAL_SHARD;
		}
	}

	public static class VeinNode extends PangaionRaisedSprite {
		@Override
		protected String sheet() {
			return Assets.Sprites.VEIN_NODE;
		}

		@Override
		protected int frameWidth() {
			return 24;
		}
	}

	public static class CrystalSprout extends PangaionRaisedSprite {
		@Override
		protected String sheet() {
			return Assets.Sprites.CRYSTAL_SPROUT;
		}

		@Override
		protected int frameWidth() {
			return 24;
		}
	}
}

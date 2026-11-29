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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.mobs.EmptyArmor;
import com.watabou.noosa.TextureFilm;

public class EmptyArmorSprite extends MobSprite {

	private static final int BODY_LEFT  = 7;
	private static final int BODY_WIDTH = 12;
	private static final int BODY_TOP   = 2;

	//패딩된 시트의 폭(512)에 프레임이 몇 칸 들어가는지. 프레임 번호는 이 칸 수로 줄을 바꿈
	private static final int FILM_COLUMNS = 19;

	private Animation reassemble;

	public EmptyArmorSprite() {
		super();

		texture( Assets.Sprites.EMPTY_ARMOR );

		TextureFilm frames = new TextureFilm( texture, 26, 19 );

		int c = texOffset();

		idle = new Animation( 3, true );
		idle.frames( frames, c, c + 1, c + 2, c + 3 );

		run = new Animation( 10, true );
		run.frames( frames, c + 4, c + 5, c + 6, c + 7 );

		attack = new Animation( 12, false );
		attack.frames( frames, c + 8, c + 9, c + 10 );

		die = new Animation( 8, false );
		die.frames( frames, c + 11, c + 12, c + 13, c + 14, c + 15 );

		reassemble = new Animation( 8, false );
		reassemble.frames( frames, c + 15, c + 14, c + 13, c + 12, c + 11, c );

		play( idle );
	}

	protected int texOffset() {
		return 0;
	}

	public void reassemble() {
		play( reassemble );
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == reassemble) {
			idle();
		}
	}

	//흩어진 조각이 남아 있는 동안 쓰러진 모습을 그대로 둠
	@Override
	protected boolean leavesBody() {
		return super.leavesBody() || EmptyArmor.Pieces.at( ch.pos );
	}

	@Override
	protected boolean bodyStays( int cell ) {
		return super.bodyStays( cell ) || EmptyArmor.Pieces.at( cell );
	}

	//다시 일어선 갑옷이 그 자리에서 조립되는 동작을 하므로 쓰러진 모습은 바로 지움
	@Override
	protected void bodyGone( int cell ) {
		if (Actor.findChar( cell ) instanceof EmptyArmor) {
			killAndErase();
		} else {
			super.bodyGone( cell );
		}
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

	@Override
	public int blood() {
		return 0xFF8a8a94;
	}

	public static class Spiked extends EmptyArmorSprite {
		@Override
		protected int texOffset() {
			return FILM_COLUMNS;
		}
	}
}

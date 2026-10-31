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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Antlion;
import com.watabou.noosa.TextureFilm;

public class AntlionSprite extends MobSprite {

	public enum Form {
		LARVA( 0, 5, new int[]{ 0, 0, 0, 1, 0, 2, 0, 3 } ),
		MOUND( 14, 5, new int[]{ 0, 1, 2, 3 } );

		final int firstFrame;
		final int idleFps;
		final int[] idleFrames;

		Form( int firstFrame, int idleFps, int[] idleFrames ) {
			this.firstFrame = firstFrame;
			this.idleFps = idleFps;
			this.idleFrames = idleFrames;
		}
	}

	private static final int FRAME_WIDTH  = 18;
	private static final int FRAME_HEIGHT = 24;

	private static final int RUN_OFFSET    = 4;
	private static final int ATTACK_OFFSET = 8;
	private static final int FIRST_DIE_FRAME = 28;

	private final TextureFilm film;
	private Form form = Form.LARVA;

	public AntlionSprite() {
		super();

		texture( Assets.Sprites.ANTLION );
		film = new TextureFilm( texture, FRAME_WIDTH, FRAME_HEIGHT );

		idle = new Animation( 1, true );
		run = new Animation( 10, true );
		attack = new Animation( 12, false );

		die = new Animation( 8, false );
		die.frames( film, FIRST_DIE_FRAME, FIRST_DIE_FRAME + 1, FIRST_DIE_FRAME + 2,
				FIRST_DIE_FRAME + 3, FIRST_DIE_FRAME + 4, FIRST_DIE_FRAME + 5 );

		fillAnimations();
		play( idle );
	}

	//공격 중에 모습이 바뀌어도 끝났을 때 onComplete가 알아보도록 Animation 객체는 그대로 두고 프레임만 바꿈
	private void fillAnimations() {
		int first = form.firstFrame;

		Object[] idleFrames = new Object[form.idleFrames.length];
		for (int i = 0; i < idleFrames.length; i++) idleFrames[i] = first + form.idleFrames[i];
		idle.delay = 1f / form.idleFps;
		idle.frames( film, idleFrames );

		run.frames( film, first + RUN_OFFSET, first + RUN_OFFSET + 1, first + RUN_OFFSET + 2, first + RUN_OFFSET + 3 );

		attack.frames( film, ATTACK_OFFSET, ATTACK_OFFSET + 1, ATTACK_OFFSET + 2 );
	}

	public void form( Form next ) {
		if (form == next) return;
		form = next;
		fillAnimations();
		if (curAnim == idle || curAnim == run) play( idle, true );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof Antlion) form( ((Antlion) ch).form() );
		//모래 봉우리가 바닥에 깔려 있어 그림자가 봉우리 밖으로 삐져나옴
		renderShadow = false;
	}

	@Override
	public int blood() {
		return 0xFFC8B48A;
	}
}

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
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingSoldier;
import com.watabou.noosa.TextureFilm;

public class DevouredKingSoldierSprite extends MobSprite {

	private static final int FRAME_WIDTH  = 32;
	private static final int FRAME_HEIGHT = 20;

	private static final int BODY_LEFT  = 11;
	private static final int BODY_WIDTH = 10;
	private static final int BODY_TOP   = 5;

	private static final int NONE = 0, STANDS = 1, STIFF = 2;

	private final Animation[] pose = new Animation[STIFF + 1];

	private final Animation rise;

	private int shown = NONE;
	private boolean rising = false;

	public DevouredKingSoldierSprite() {
		super();

		texture( Assets.Sprites.DEVOURED_KING_SOLDIER );

		TextureFilm frames = new TextureFilm( texture, FRAME_WIDTH, FRAME_HEIGHT );

		idle = new Animation( 12, true );
		idle.frames( frames, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 2, 2 );

		run = new Animation( 15, true );
		run.frames( frames, 3, 4, 5, 6, 7, 8 );

		attack = new Animation( 15, false );
		attack.frames( frames, 9, 10, 11, 12 );

		die = new Animation( 8, false );
		die.frames( frames, 20, 21, 22, 23, 24 );

		rise = new Animation( 8, false );
		rise.frames( frames, 15, 16, 17, 18, 19 );

		pose[STANDS] = new Animation( 8, false );
		pose[STANDS].frames( frames, 0 );
		pose[STIFF] = new Animation( 8, false );
		pose[STIFF].frames( frames, 13, 14 );

		play( idle );
	}

	//올라오는 동안에는 제 차례가 와도 기다린다
	public void rise() {
		rising = true;
		play( rise );
		isMoving = true;
	}

	@Override
	public void play( Animation anim ) {
		if (rising && anim != rise) {
			synchronized (this) {
				rising = false;
				isMoving = false;
				notifyAll();
			}
		}
		super.play( anim );
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == rise) idle();
	}

	private int wanted() {
		if (!(ch instanceof DevouredKingSoldier) || !ch.isAlive()) return NONE;
		DevouredKingSoldier soldier = (DevouredKingSoldier) ch;
		return soldier.isStiff() ? STIFF : soldier.standsAtOrder() ? STANDS : NONE;
	}

	@Override
	public void update() {
		super.update();
		if (isMoving || curAnim == null || !curAnim.looped && !finished) return;

		int now = wanted();
		if (now != shown) {
			shown = now;
			if (now == NONE) idle();
			else             play( pose[now] );
		} else if (now != NONE && curAnim != pose[now]) {
			play( pose[now] );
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
}

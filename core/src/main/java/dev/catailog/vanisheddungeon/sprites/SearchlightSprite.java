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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Searchlight;
import dev.catailog.vanisheddungeon.effects.Beam;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

public class SearchlightSprite extends MobSprite {

	private static final int BODY_LEFT  = 5;
	private static final int BODY_WIDTH = 13;
	private static final int BODY_TOP   = 6;

	//꽂고 선 프레임에서 렌즈 가운데가 프레임 가운데에서 떨어진 거리
	private static final float LENS_DX = 1.5f;
	private static final float LENS_DY = 0.5f;

	private Animation walkingIdle;
	private Animation plantedIdle;
	private Animation plant;
	private Animation unplant;

	public SearchlightSprite() {
		super();

		texture( Assets.Sprites.SEARCHLIGHT );

		TextureFilm frames = new TextureFilm( texture, 24, 18 );

		walkingIdle = new Animation( 4, true );
		walkingIdle.frames( frames, 0, 0, 1, 1, 0, 0 );

		run = new Animation( 10, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 10, false );
		attack.frames( frames, 6, 7, 8 );

		die = new Animation( 8, false );
		die.frames( frames, 9, 10, 11, 12, 13 );

		plant = new Animation( 8, false );
		plant.frames( frames, 0, 16, 14, 17, 15 );

		unplant = new Animation( 8, false );
		unplant.frames( frames, 15, 17, 14, 16, 0 );

		plantedIdle = new Animation( 1, true );
		plantedIdle.frames( frames, 15 );

		zap = new Animation( 8, false );
		zap.frames( frames, 15, 15 );

		idle = walkingIdle;
		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		boolean planted = ch instanceof Searchlight && ((Searchlight) ch).planted;
		idle = planted ? plantedIdle : walkingIdle;
		idle();
	}

	public void plant() {
		idle = plantedIdle;
		play( plant );
	}

	public void unplant() {
		idle = walkingIdle;
		play( unplant );
	}

	@Override
	public synchronized void zap( int cell, Callback callback ) {
		super.zap( cell, callback );

		PointF lens = center();
		lens.x += (flipHorizontal ? -LENS_DX : LENS_DX) * scale.x;
		lens.y += LENS_DY * scale.y;

		Char target = Actor.findChar( cell );
		PointF end = target != null && target.sprite != null
				? target.sprite.destinationCenter()
				: DungeonTilemap.raisedTileCenterToWorld( cell );
		parent.add( new Beam.LightRay( lens, end ) );
		Sample.INSTANCE.play( Assets.Sounds.RAY );
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == plant || anim == unplant) {
			idle();
		} else if (anim == zap) {
			idle();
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
		return 0xFFffe08a;
	}
}

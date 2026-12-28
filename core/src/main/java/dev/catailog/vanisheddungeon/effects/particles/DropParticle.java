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

package dev.catailog.vanisheddungeon.effects.particles;

import com.watabou.utils.Random;

//튀는 방울. 가운데에서 사방으로 튀어 미끄러지다 바닥에 얼룩으로 남아 사라짐
public class DropParticle extends DrawnParticle {

	//얼룩이 되는 때
	private static final float LANDING = 0.6f;
	private int big, stain;

	protected void spill( int color, float x, float y, float life ) {
		begin( DROP, x, y, life );
		//핏빛에는 앞에 불투명도가 붙어 있기도 함
		hardlight( color & 0xFFFFFF );
		big = Random.Int( 4 );
		stain = 5 + Random.Int( 3 );
		show( big );
	}

	public void splash( int color, float x, float y, float direction, float cone, float slow, float fast ) {
		spill( color, x, y, Random.Float( 0.5f, 0.9f ) );
		speed.polar( direction + Random.Float( -cone / 2, cone / 2 ), Random.Float( slow, fast ) );
	}

	@Override
	public void update() {
		super.update();
		drag( 0.03f );
		float q = age();
		show( q < LANDING ? Math.min( 4, big + (int) (q * 3) ) : stain );
		am = q < LANDING ? 1 : (1 - q) / (1 - LANDING);
	}
}

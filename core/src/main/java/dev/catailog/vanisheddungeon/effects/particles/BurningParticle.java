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

import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//피어오르는 불꽃. 무늬 셋과 네모를 섞고, 식으면서 색과 모양이 바뀐다
public class BurningParticle extends DrawnParticle {

	//불꽃 하나가 작은 만큼 한 번에 여럿을 뿌림
	protected static final int THICK = 2;

	private float sway;

	protected static float spread() {
		return Random.Float( -2, 2 );
	}

	protected void ignite( int palette, float x, float y, float rise ) {
		float share = Random.Float();
		begin( palette + (share < 0.2f ? 0 : share < 0.35f ? 1 : share < 0.5f ? 2 : 3), x, y, 0.6f );
		acc.set( 0, -rise );
		sway = Random.Float( PointF.PI2 );
		showAge();
	}

	@Override
	public void update() {
		speed.x = 8 * age() * (float) Math.cos( left * 14 + sway );
		super.update();
		showAge();
	}
}

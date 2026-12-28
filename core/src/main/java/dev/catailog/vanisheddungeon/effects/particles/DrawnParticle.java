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

import com.watabou.noosa.Game;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.Assets;

//그림으로 그린 입자. 시트의 한 줄이 한 종류이고, 가로 여덟 칸이 나이에 따라 바뀌는 모습이거나 모양의 가짓수다.
//색을 입히는 줄은 회색으로 그려져 있어 glow로 물들인다
public class DrawnParticle extends PixelParticle {

	//effects/particles.png의 줄. 불꽃은 색마다 네 줄
	public static final int FIRE = 0, GREEN = 4, BLUE = 8, RAGE = 12;
	public static final int PUFF = 16, BOLT = 17, FROST = 18, WISP = 19, DROP = 20, GOO = 21, CLOD = 22, LEAF = 23, GLINT = 24, ORB = 25,
			STREAK = 26, SOUL = 27, FUME = 28, SHARD = 29, GLUE = 30, BEAM = 31, DUST = 33, BOIL = 34, GLUE_POOL = 35,
			VAPOR = 40, RIPPLE = 41, RIPPLES = 4, CHECK = 45, STEAM = 46;

	public static final int SIZE = 16, FRAMES = 8;

	private static final int[] TWINKLE = { 0, 1, 2, 3 };

	private int row, frame = -1;

	public DrawnParticle() {
		super();
		texture( Assets.Effects.PARTICLES );
		origin.set( SIZE / 2f );
	}

	protected void begin( int row, float x, float y, float life ) {
		revive();
		this.row = row;
		frame = -1;
		scale.set( 1 );
		resetColor();
		angle = angularSpeed = 0;
		speed.set( 0 );
		acc.set( 0 );
		place( x, y );
		left = lifespan = life;
	}

	//(x, y)에 그림의 가운데를 둠
	protected void place( float x, float y ) {
		this.x = x - SIZE / 2f;
		this.y = y - SIZE / 2f;
	}

	protected void show( int frame ) {
		if (this.frame == frame) return;
		this.frame = frame;
		frame( texture.uvRect( frame * SIZE, row * SIZE, (frame + 1) * SIZE, (row + 1) * SIZE ) );
	}

	protected void row( int row ) {
		this.row = row;
		frame = -1;
	}

	//태어난 때 0, 사라질 때 1
	protected float age() {
		return Math.max( 0, Math.min( 1, 1 - left / lifespan ) );
	}

	protected void showAge() {
		show( Math.min( FRAMES - 1, (int) (age() * FRAMES) ) );
	}

	//점에서 십자로 커졌다가 도로 줄어드는 빛. most는 가장 큰 모습
	protected void twinkle( int most ) {
		float q = age();
		int size = q < 0.12f || q > 0.8f ? 0 : q > 0.3f && q < 0.5f ? 2 : 1;
		show( TWINKLE[Math.min( most, size )] );
		am = Math.min( 1, 3 * (1 - q) );
	}

	protected void glow( int color, float white ) {
		hardlight( ColorMath.interpolate( color & 0xFFFFFF, 0xFFFFFF, white ) );
	}

	//가운데에서 사방으로 튀어 나가 미끄러지다 멈춤
	protected void scatter( float slow, float fast ) {
		speed.polar( Random.Float( PointF.PI2 ), Random.Float( slow, fast ) );
	}

	//keep은 1초 뒤에 남는 빠르기의 몫
	protected void drag( float keep ) {
		speed.scale( (float) Math.pow( keep, Game.elapsed ) );
	}
}

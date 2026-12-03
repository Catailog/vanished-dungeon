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

package dev.catailog.vanisheddungeon.ui;

import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

//그림 위에 빛나는 부분만 같은 자리로 겹쳐 그리고 그 밝기를 사인으로 오르내린다.
//덮개가 불투명이라 밝기가 1보다 낮을 때는 밑그림보다 어둡게 보인다
public class GlowIcon extends Image {

	private final Image glow;
	private final float period;
	private final float low;
	private final float high;
	private float time;

	public GlowIcon( Image base, Image glow, float period, float low, float high ) {
		super( base );
		this.glow = glow;
		this.period = period;
		this.low = low;
		this.high = high;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		float t = 0.5f + 0.5f * (float) Math.sin( time * Math.PI * 2 / period );
		glow.brightness( low + (high - low) * t );
	}

	@Override
	public void draw() {
		super.draw();
		glow.x = x;
		glow.y = y;
		glow.scale.set( scale );
		glow.camera = camera();
		glow.draw();
	}
}

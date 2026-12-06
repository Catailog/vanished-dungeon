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

import com.watabou.noosa.PseudoPixel;
import com.watabou.noosa.Visual;

//제 자리 없이 월드 좌표에 곧은 선을 그리는 그림
public abstract class Strokes extends Visual {

	private final PseudoPixel brush = new PseudoPixel();

	protected Strokes() {
		super( 0, 0, 0, 0 );
	}

	//자리와 크기가 없어, 그대로 두면 (0, 0)이 화면 밖일 때 걸러짐
	@Override
	public boolean isVisible() {
		return visible && camera() != null;
	}

	protected void stroke( float x, float y, float dx, float dy, float thickness, int color, float alpha ) {
		brush.x = x;
		brush.y = y - 0.5f;
		brush.origin.set( 0, 0.5f );
		brush.angle = (float) Math.toDegrees( Math.atan2( dy, dx ) );
		brush.scale.set( (float) Math.sqrt( dx * dx + dy * dy ), thickness );
		brush.color( color );
		brush.alpha( alpha );
		brush.camera = camera();
		brush.update();
		brush.draw();
	}
}

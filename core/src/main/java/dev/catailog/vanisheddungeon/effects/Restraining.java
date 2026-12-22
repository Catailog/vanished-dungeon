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

import dev.catailog.vanisheddungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

//스프라이트 하나를 묶고 있는 그림. 스프라이트가 자기를 그리기 앞뒤에 불러 몸을 사이에 끼움
public class Restraining {

	private static final float FRAME     = 0.06f;
	private static final float FADE_TIME = 0.54f;

	private static final float LEGS = 0.3f;
	private static final float NUMB_RED = 0.59f, NUMB_GREEN = 0.41f, NUMB_BLUE = 0.71f;
	private static final int[] SHIVER = { 0, 1, 0, -1 };

	public final Restraint by;

	private final CharSprite sprite;
	private final int half, tall;
	private final PixelLayers layers = new PixelLayers();

	private float time;
	private int painted = -1;
	private int strands;
	private float x, y;
	private boolean loose = false;
	private float alpha = 1, shown;

	private Image body, legs;

	public Restraining( CharSprite sprite, Restraint by, boolean settled ) {
		this.sprite = sprite;
		this.by = by;
		half = Math.max( 3, ((int) sprite.graspWidth() - 1) / 2 );
		tall = (int) sprite.graspHeight();
		time = settled ? by.frames * FRAME : 0;
		follow();
	}

	public void follow() {
		x = sprite.graspX() + (int) sprite.graspWidth() / 2 - PixelLayers.MIDDLE;
		y = sprite.y + sprite.height() - PixelLayers.GROUND;
		shown = Math.min( 1, sprite.am );
	}

	public void strands( int strands ) {
		if (strands == this.strands) return;
		this.strands = strands;
		painted = -1;
	}

	//풀린 자리에 남아 흐려짐. 순간이동으로 풀려도 새 자리나 그때 0부터 다시 오르는 몸의 투명도를 따라가지 않음
	public void loosen() {
		loose = true;
	}

	//다 흐려졌으면 false
	public boolean update() {
		if (loose) alpha -= Game.elapsed / FADE_TIME;
		else time += Game.elapsed;
		return alpha > 0;
	}

	private int step() {
		return (int) (time / FRAME);
	}

	public void draw( boolean front ) {
		int step = step();
		if (step != painted) {
			painted = step;
			layers.clear();
			by.paint( layers, Math.min( 1, (step + 1) / (double) by.frames ), Math.max( 0, step - by.frames ), half, tall, strands );
		}
		layers.draw( front, x, y, alpha * shown, sprite.camera() );
	}

	public boolean numbsLegs() {
		return by == Restraint.NUMBNESS;
	}

	//다리만 따로 물들이고 떨어야 해서 몸을 둘로 나눠 그림
	public void drawNumb() {
		if (body == null) {
			body = new Image();
			legs = new Image();
		}
		RectF whole = sprite.frame();
		float cut = whole.bottom - Math.round( sprite.height * LEGS ) / (float) sprite.texture.height;
		part( body, new RectF( whole.left, whole.top, whole.right, cut ) );
		part( legs, new RectF( whole.left, cut, whole.right, whole.bottom ) );
		legs.y += body.height * sprite.scale.y;

		int step = step(), beat = step % 20;
		if (!loose && beat < 9) legs.x += SHIVER[beat / 2 % 4];
		float tint = 0.5f * alpha * Math.min( 1, (step + 1) / (float) by.frames );
		legs.rm *= 1 - tint;
		legs.gm *= 1 - tint;
		legs.bm *= 1 - tint;
		legs.ra = legs.ra * (1 - tint) + NUMB_RED * tint;
		legs.ga = legs.ga * (1 - tint) + NUMB_GREEN * tint;
		legs.ba = legs.ba * (1 - tint) + NUMB_BLUE * tint;

		body.draw();
		legs.draw();
	}

	private void part( Image part, RectF frame ) {
		part.copy( sprite );
		part.flipHorizontal = sprite.flipHorizontal;
		part.frame( frame );
		part.x = sprite.x;
		part.y = sprite.y;
		part.camera = sprite.camera();
	}

	public void destroy() {
		layers.destroy();
		if (body != null) {
			body.destroy();
			legs.destroy();
		}
	}
}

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
import com.watabou.noosa.Visual;
import com.watabou.utils.PointF;

public class SpriteSlide extends Visual {

	private static final float PER_CELL = 0.07f;
	private static final float MIN_TIME = 0.2f;
	private static final float MAX_TIME = 0.5f;

	private final CharSprite sprite;
	private final PointF start;
	private final PointF end;
	private final int to;
	private final float duration;
	private float time = 0f;

	public SpriteSlide( CharSprite sprite, int from, int to, int cells ) {
		super( 0, 0, 0, 0 );
		this.sprite = sprite;
		this.to = to;
		this.start = sprite.worldToCamera( from );
		this.end = sprite.worldToCamera( to );
		this.duration = Math.max( MIN_TIME, Math.min( MAX_TIME, cells * PER_CELL ) );

		if (sprite.parent != null) sprite.parent.add( this );
	}

	@Override
	public void update() {
		super.update();

		//끌려오는 동안 스스로 움직였으면 그림은 이미 새 칸으로 가고 있다
		if (sprite.ch != null && (sprite.ch.pos != to || sprite.isMoving)) {
			killAndErase();
			return;
		}

		time += Game.elapsed;
		float progress = Math.min( 1f, time / duration );
		sprite.x = start.x + (end.x - start.x) * progress;
		sprite.y = start.y + (end.y - start.y) * progress;

		if (progress >= 1f) {
			killAndErase();
			sprite.place( to );
		}
	}
}

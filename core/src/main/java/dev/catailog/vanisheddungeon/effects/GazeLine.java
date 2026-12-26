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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.PseudoPixel;
import com.watabou.utils.PointF;

//두 점을 잇는 줄. 지울 때까지 은은하게 흔들리고, 보는 이가 걷는 동안은 안 보임
public class GazeLine extends PseudoPixel {

	private static final float PULSE_SPEED = 5f;

	private final CharSprite eyes;
	private float time = 0;

	public GazeLine( CharSprite eyes, PointF from, PointF to, float thickness, int color ) {
		super( from.x, from.y, color );
		this.eyes = eyes;
		visible = !eyes.isMoving;
		origin.set( 0, 0.5f );
		float dx = to.x - from.x, dy = to.y - from.y;
		angle = (float) Math.toDegrees( Math.atan2( dy, dx ) );
		scale.set( (float) Math.sqrt( dx * dx + dy * dy ), thickness );
		Char watcher = eyes.ch;
		if (watcher != null) {
			Replay.mark( this, () -> {
				CharSprite again = ReplayStage.sprite( watcher );
				return again == null ? null : new GazeLine( again, from, to, thickness, color );
			} );
		}
	}

	@Override
	public void kill() {
		Replay.unmark( this );
		super.kill();
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		visible = !eyes.isMoving;
		alpha( 0.65f + 0.25f * (float) Math.sin( time * PULSE_SPEED ) );
	}
}

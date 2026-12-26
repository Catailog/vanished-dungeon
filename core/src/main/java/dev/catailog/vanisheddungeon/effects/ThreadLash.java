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

import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;

//물레가락에서 과녁까지 뻗었다 끝부터 사라지는 실 한 가닥
public class ThreadLash extends Strokes {

	//때리는 동작의 팔이 나갈 때까지
	private static final float DELAY = 0.15f;
	private static final float REACH_TIME = 0.14f;
	private static final float FADE_TIME = 0.16f;

	private final PointF from, to;
	private final int edge, core;
	private float time = 0;

	public ThreadLash( int from, int to, int[] colors ) {
		this.from = DungeonTilemap.raisedTileCenterToWorld( from );
		this.to = DungeonTilemap.raisedTileCenterToWorld( to );
		edge = colors[0];
		core = colors[2];
		Replay.effect( () -> GameScene.effect( new ThreadLash( from, to, colors ) ) );
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (time >= DELAY + REACH_TIME + FADE_TIME) killAndErase();
	}

	@Override
	public void draw() {
		super.draw();
		if (time < DELAY) return;
		float head = Math.min( 1, (time - DELAY) / REACH_TIME );
		float tail = Math.max( 0, (time - DELAY - REACH_TIME) / FADE_TIME );
		draw( tail, head, StringArt.THICKNESS[0], edge );
		draw( tail, head, StringArt.THICKNESS[1], core );
	}

	private void draw( float a, float b, float thickness, int color ) {
		float dx = to.x - from.x, dy = to.y - from.y;
		stroke( from.x + a * dx, from.y + a * dy, (b - a) * dx, (b - a) * dy, thickness, color, 1 );
	}
}

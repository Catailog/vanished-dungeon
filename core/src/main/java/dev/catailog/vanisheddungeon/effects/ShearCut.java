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

//가위 날 둘이 자를 폭의 두 가장자리에서 벌어져 있다가, 손잡이 쪽부터 가운데로 닫힘.
//폭 안의 나란한 줄마다 자르는 칸이 달라, 날은 막힌 줄 위에서는 끊기고 지나간 자리에는 붉은 자국이 남음
public class ShearCut extends Strokes {

	private static final float CLOSE_TIME = 0.28f;
	private static final float FADE_TIME = 0.16f;
	//닫히기 시작하는 때가 손잡이에서 끝까지 늦어지는 몫
	private static final float LAG = 0.45f;
	//손잡이가 모이는 길이(칸)와 그 끝의 벌어짐(칸)
	private static final float HANDLE = 2f;
	private static final float GRIP = 0.45f;

	private static final float EDGE = 3f, CORE = 1f;
	private static final float MARK_ALPHA = 0.45f;

	private final PointF from;
	private final PointF step;
	//옆 줄로 한 칸
	private final PointF aside;
	//[줄][손잡이에서 떨어진 칸 수]. 가운데 줄이 가운데 번호
	private final boolean[][] cut;
	private final PointF[] behind;
	private final int[] colors;
	private final int first;
	private final int longest;
	private float time = 0;

	//behind: 줄에 들지 않는, 손잡이 둘레의 칸
	public ShearCut( int from, int aimed, boolean[][] cut, int[] behind, int[] colors ) {
		this.from = DungeonTilemap.tileCenterToWorld( from );
		this.cut = cut;
		this.colors = colors;
		this.behind = new PointF[behind.length];
		for (int i = 0; i < behind.length; i++) this.behind[i] = DungeonTilemap.tileCenterToWorld( behind[i] );
		PointF to = DungeonTilemap.tileCenterToWorld( aimed );
		float dx = to.x - this.from.x, dy = to.y - this.from.y;
		float length = Math.max( Math.abs( dx ), Math.abs( dy ) ) / DungeonTilemap.SIZE;
		step = new PointF( dx / length, dy / length );
		boolean flat = Math.abs( dx ) >= Math.abs( dy );
		aside = flat ? new PointF( 0, DungeonTilemap.SIZE ) : new PointF( DungeonTilemap.SIZE, 0 );
		int near = Integer.MAX_VALUE, far = 0;
		for (boolean[] lane : cut) {
			for (int at = 0; at < lane.length; at++) {
				if (!lane[at]) continue;
				near = Math.min( near, at );
				far = Math.max( far, at );
			}
		}
		first = Math.min( near, far );
		longest = far;
		Replay.effect( () -> GameScene.effectOverFog( new ShearCut( from, aimed, cut, behind, colors ) ) );
	}

	//손잡이에서 at칸 떨어진 곳의 날이 가운데에서 떨어진 칸 수
	float opening( float at ) {
		float wait = longest == 0 ? 0 : LAG * Math.max( 0, at ) / longest;
		float closed = (time / CLOSE_TIME - wait) / (1 - LAG);
		float widest = cut.length / 2f;
		//보스의 줄부터 자를 때는 날이 몸 양옆에서 둥글게 모임
		if (first == 0) {
			float left = 1 - Math.max( 0, Math.min( 1, (at + 0.5f) / HANDLE ) );
			widest = GRIP + (widest - GRIP) * (float) Math.sqrt( 1 - left * left );
		}
		return widest * (1 - Math.max( 0, Math.min( 1, closed ) ));
	}

	//가운데에서 offset칸 떨어진 줄의 at번째 칸을 자르는지
	boolean cuts( float offset, int at ) {
		int lane = Math.round( offset ) + cut.length / 2;
		lane = Math.max( 0, Math.min( cut.length - 1, lane ) );
		//손잡이가 선 칸
		if (at == 0 && first == 0 && lane == cut.length / 2) return true;
		return cut[lane][at];
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (time >= CLOSE_TIME + FADE_TIME) killAndErase();
	}

	@Override
	public void draw() {
		super.draw();
		float fade = time <= CLOSE_TIME ? 1 : Math.max( 0, 1 - (time - CLOSE_TIME) / FADE_TIME );
		for (int lane = 0; lane < cut.length; lane++) {
			int offset = lane - cut.length / 2;
			for (int at = first; at <= longest; at++) {
				if (!cut[lane][at]) continue;
				//날이 지나간 몫만큼 짙어짐
				float passed = Math.max( 0, Math.min( 1, Math.abs( offset ) + 0.5f - opening( at ) ) );
				if (passed > 0) line( at - 0.5f, offset, at + 0.5f, offset, DungeonTilemap.SIZE * 0.5f, colors[2], MARK_ALPHA * passed * fade );
			}
		}
		float around = Math.min( 1, time / CLOSE_TIME ) * fade;
		for (PointF cell : behind) {
			stroke( cell.x - step.x / 2, cell.y - step.y / 2, step.x, step.y, DungeonTilemap.SIZE * 0.5f, colors[2], MARK_ALPHA * around );
		}
		for (int side = -1; side <= 1; side += 2) {
			for (int at = first; at <= longest; at++) {
				float near = opening( at - 0.5f ), far = opening( at + 0.5f );
				if (!cuts( side * (near + far) / 2, at )) continue;
				line( at - 0.5f, side * near, at + 0.5f, side * far, EDGE, colors[0], fade );
				line( at - 0.5f, side * near, at + 0.5f, side * far, CORE, 0xFFFFFF, fade );
			}
		}
	}

	private void line( float at, float offset, float toAt, float toOffset, float thickness, int color, float alpha ) {
		stroke( from.x + at * step.x + offset * aside.x, from.y + at * step.y + offset * aside.y,
				(toAt - at) * step.x + (toOffset - offset) * aside.x, (toAt - at) * step.y + (toOffset - offset) * aside.y, thickness, color, alpha );
	}
}

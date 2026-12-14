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

package dev.catailog.vanisheddungeon.effects.terrain;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.Lighting;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.PseudoPixel;
import com.watabou.utils.PointF;

public abstract class CellEffect extends Group {

	protected final int pos;
	protected final float left, top;
	protected float time;
	//칸 밖으로 번지는 빛의 거리. 화면 밖 칸을 건너뛸 때 이만큼 더 둘러 본다
	private float reach = TileArt.SIZE;
	private boolean onScreen;

	protected CellEffect( int pos ) {
		this.pos = pos;
		PointF p = DungeonTilemap.tileToWorld( pos );
		left = p.x;
		top = p.y;
	}

	@Override
	public void update() {
		if (visible = pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos]) {
			time += Game.elapsed;
			//화면 밖에서는 시간만 흘려, 다시 들어왔을 때 박자가 튀지 않게 한다
			onScreen = onScreen();
			if (onScreen) {
				tick( Game.elapsed );
				super.update();
			}
		}
	}

	private boolean onScreen() {
		Camera c = camera();
		if (c == null) return true;
		float m = Math.max( TileArt.SIZE, reach );
		return left + TileArt.SIZE + m > c.scroll.x && left - m < c.scroll.x + c.width
				&& top + TileArt.SIZE + m > c.scroll.y && top - TileArt.SIZE - m < c.scroll.y + c.height;
	}

	@Override
	public void draw() {
		if (!onScreen) return;
		for (int i = 0; i < length; i++) {
			Gizmo g = members.get( i );
			if (g != null && g.exists && g.isVisible()) {
				if (!(g instanceof Additive) && !(g instanceof CellEffect)) normalMode();
				g.draw();
			}
		}
	}

	protected abstract void tick( float dt );

	protected Light addLight( float radius, int color ) {
		reach = Math.max( reach, radius );
		return (Light) add( new Light( radius, color ) );
	}

	protected static float wave( float t, float period ) {
		return 0.5f - 0.5f * (float) Math.cos( 2 * Math.PI * t / period );
	}

	//0에서 1 사이. 같은 seed면 같은 흐름
	protected static float noise( int seed, float t, float hz ) {
		java.util.Random r = new java.util.Random( seed );
		float v = 0;
		for (int k = 0; k < 3; k++) {
			v += (float) Math.sin( 2 * Math.PI * hz * (k + 1) * t + r.nextFloat() * 6.28f ) / (k + 1);
		}
		return 0.5f + v / 3.6f;
	}

	//한 층의 연출을 그리는 동안에는 더하기 섞기를 필요할 때만 켜고 끈다.
	//그리는 순서는 그대로라 화면은 같고, 더하기 그림만 이어지면 한 번 켜고 끝에 한 번 끈다
	private static boolean batching, additive;

	static void beginBatch() {
		batching = true;
		additive = false;
	}

	static void endBatch() {
		if (additive) Blending.setNormalMode();
		batching = false;
		additive = false;
	}

	protected static void lightMode() {
		if (!batching) {
			Blending.setLightMode();
		} else if (!additive) {
			Blending.setLightMode();
			additive = true;
		}
	}

	protected static void normalMode() {
		if (additive) {
			Blending.setNormalMode();
			additive = false;
		}
	}

	static void afterLight() {
		if (!batching) Blending.setNormalMode();
	}

	//더하기 섞기로 그리는 그림
	interface Additive {
	}

	//덧칠하는 한 픽셀: 원래 색에 color * alpha를 더한다
	public static class Glow extends PseudoPixel implements Additive {

		public Glow( float x, float y, int color ) {
			super( x, y, color );
		}

		@Override
		public void draw() {
			lightMode();
			super.draw();
			afterLight();
		}
	}

	public static class Lit extends Lighting.Lit implements Additive {

		public Lit( SmartTexture tx ) {
			super( tx );
		}

		@Override
		protected void beginLight() {
			lightMode();
		}

		@Override
		protected void endLight() {
			afterLight();
		}
	}

	public static class Light extends Lighting.Light implements Additive {

		public Light( float radius, int color ) {
			super( radius, color );
		}

		@Override
		protected void beginLight() {
			lightMode();
		}

		@Override
		protected void endLight() {
			afterLight();
		}
	}
}

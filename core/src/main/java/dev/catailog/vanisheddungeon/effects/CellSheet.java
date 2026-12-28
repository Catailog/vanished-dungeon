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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.terrain.Beats;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.Game;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Visual;
import com.watabou.utils.RectF;

import java.nio.Buffer;
import java.nio.FloatBuffer;

//여러 칸에 깔린 연출. 칸마다 입자를 뿌리면 수백 번 그리게 되어 휴대폰에서 끊기므로,
//입자 전체의 모습을 미리 그려 둔 장면을 칸마다 붙이고 모든 칸을 한 번에 그린다
public abstract class CellSheet extends Visual {

	protected static final int FRAMES = 8;
	private static final int SIZE = DungeonTilemap.SIZE;

	private final float frameTime;
	private final SmartTexture texture;
	private final TextureFilm film;
	private FloatBuffer quads;
	private Vertexbuffer buffer;

	protected float time = 0;
	private int shown = -1;
	private int count = 0;
	private final float[] quad = new float[16];

	protected CellSheet( String sheet, float frameTime ) {
		super( 0, 0, 0, 0 );
		this.frameTime = frameTime;
		texture = TextureCache.get( sheet );
		film = new TextureFilm( texture, SIZE, SIZE );
		//칸마다 화면 밖을 가리면 버퍼를 다시 만들어야 함
		width = Dungeon.level.width() * SIZE;
		height = Dungeon.level.height() * SIZE;
	}

	protected abstract int[] cells();

	//지금 tick에 beat번째 박자의 칸이 보일 장면. 음수면 그리지 않음
	protected int frame( int tick, int beat ) {
		return -1;
	}

	//한 칸에 놓는 그림의 수
	protected int pieces() {
		return 1;
	}

	protected void put( int cell, int tick ) {
		int frame = frame( tick, beat( cell ) ), w = Dungeon.level.width();
		if (frame < 0) return;
		RectF uv = film.get( frame );
		put( uv, cell % w * SIZE, cell / w * SIZE, SIZE, (cell % w + cell / w) % 2 == 0 );
	}

	protected final void put( RectF uv, int left, int top, int size, boolean flip ) {
		Quad.fill( quad, left, left + size, top, top + size, flip ? uv.right : uv.left, flip ? uv.left : uv.right, uv.top, uv.bottom );
		quads.put( quad );
		count++;
	}

	protected final RectF pixels( int left, int top, int size ) {
		return texture.uvRect( left, top, left + size, top + size );
	}

	//이웃한 칸끼리 줄무늬가 보이지 않게 세 박자로 나눔
	protected static int beat( int cell ) {
		return Beats.scatter( cell ) % Beats.VARIANTS;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
	}

	@Override
	public void draw() {
		int tick = (int) (time / frameTime);
		if (tick != shown) build( tick );
		if (count == 0) return;
		super.draw();
		NoosaScript script = NoosaScript.get();
		texture.bind();
		script.camera( camera() );
		script.uModel.valueM4( matrix );
		script.lighting( rm, gm, bm, am, ra, ga, ba, aa );
		script.drawQuadSet( buffer, count, 0 );
	}

	private void build( int tick ) {
		shown = tick;
		count = 0;
		int[] cells = cells();
		if (cells.length == 0) return;
		if (quads == null || quads.capacity() < cells.length * pieces() * 16) {
			quads = Quad.createSet( cells.length * pieces() );
			if (buffer != null) buffer.delete();
			buffer = null;
		}
		((Buffer) quads).clear();
		for (int cell : cells) put( cell, tick );
		((Buffer) quads).flip();
		if (count == 0) return;
		if (buffer == null) buffer = new Vertexbuffer( quads );
		else buffer.updateVertices( quads );
	}

	@Override
	public void destroy() {
		super.destroy();
		if (buffer != null) buffer.delete();
		buffer = null;
	}
}

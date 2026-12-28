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

import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.RectF;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;

//예고 과녁의 층. 방 전체에 과녁이 뜨면 하나씩 그리는 비용이 커서, 색과 흐린 정도가 같은 것끼리 한 번에 그린다
public class TargetedCells extends Group {

	private static final int LEAST = 32;

	private FloatBuffer quads;
	private Vertexbuffer buffer;
	private int room = 0;
	private final float[] quad = new float[16];

	@Override
	public synchronized void draw() {
		ArrayList<TargetedCell> left = new ArrayList<>();
		for (Gizmo g : members) {
			if (g instanceof TargetedCell && g.exists && g.isVisible() && ((TargetedCell) g).texture != null) left.add( (TargetedCell) g );
		}
		if (left.isEmpty()) return;

		if (left.size() > room) {
			room = Math.max( LEAST, left.size() * 2 );
			quads = Quad.createSet( room );
			if (buffer != null) buffer.delete();
			buffer = null;
		}
		((Buffer) quads).clear();
		ArrayList<TargetedCell> firsts = new ArrayList<>();
		ArrayList<Integer> counts = new ArrayList<>();
		while (!left.isEmpty()) {
			TargetedCell first = left.get( 0 );
			int before = left.size();
			left.removeIf( cell -> {
				if (cell != first && !alike( cell, first )) return false;
				put( cell );
				return true;
			} );
			firsts.add( first );
			counts.add( before - left.size() );
		}
		int filled = quads.position();
		((Buffer) quads).clear();
		if (buffer == null) buffer = new Vertexbuffer( quads );
		else buffer.updateVertices( quads, 0, filled );

		NoosaScript script = NoosaScript.get();
		firsts.get( 0 ).texture.bind();
		script.camera( camera() );
		script.uModel.valueM4( IDENTITY );
		int offset = 0;
		for (int i = 0; i < firsts.size(); i++) {
			TargetedCell look = firsts.get( i );
			script.lighting( look.rm, look.gm, look.bm, look.am, look.ra, look.ga, look.ba, look.aa );
			script.drawQuadSet( buffer, counts.get( i ), offset );
			offset += counts.get( i );
		}
	}

	private static final float[] IDENTITY = { 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1 };

	private static boolean alike( TargetedCell a, TargetedCell b ) {
		return a.am == b.am && a.aa == b.aa && a.rm == b.rm && a.gm == b.gm && a.bm == b.bm && a.ra == b.ra && a.ga == b.ga && a.ba == b.ba;
	}

	private void put( TargetedCell cell ) {
		RectF uv = cell.frame();
		float left = cell.x + cell.origin.x * (1 - cell.scale.x), top = cell.y + cell.origin.y * (1 - cell.scale.y);
		Quad.fill( quad, left, left + cell.width * cell.scale.x, top, top + cell.height * cell.scale.y, uv.left, uv.right, uv.top, uv.bottom );
		quads.put( quad );
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (buffer != null) buffer.delete();
		buffer = null;
	}
}

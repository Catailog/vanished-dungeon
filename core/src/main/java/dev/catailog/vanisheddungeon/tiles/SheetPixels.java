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

package dev.catailog.vanisheddungeon.tiles;

import com.badlogic.gdx.graphics.Pixmap;

import java.nio.ByteBuffer;

//시트 아래에 합성한 칸을 이어 붙인 그림을 만든다. 픽셀은 RGBA8888 정수다
final class SheetPixels {

	static final int SIZE = DungeonTilemap.SIZE;

	final int width;
	final int cols;
	final int first;
	private final int[] out;
	private final int height;

	//시트를 맨 위에 두고, 그 아래로 extra칸을 더 담을 수 있는 그림
	SheetPixels( int[] sheet, int width, int sheetHeight, int extra ) {
		this.width = width;
		cols = width / SIZE;
		first = cols * (sheetHeight / SIZE);
		int rows = (first + extra + cols - 1) / cols;
		height = Integer.highestOneBit( rows * SIZE - 1 ) << 1;
		out = new int[width * height];
		System.arraycopy( sheet, 0, out, 0, sheet.length );
	}

	void put( int slot, int x, int y, int c ) {
		out[((slot / cols) * SIZE + y) * width + (slot % cols) * SIZE + x] = c;
	}

	Pixmap toPixmap() {
		Pixmap atlas = new Pixmap( width, height, Pixmap.Format.RGBA8888 );
		ByteBuffer buf = atlas.getPixels();
		for (int i = 0; i < out.length; i++) {
			buf.put( i * 4, (byte) (out[i] >>> 24) );
			buf.put( i * 4 + 1, (byte) (out[i] >>> 16) );
			buf.put( i * 4 + 2, (byte) (out[i] >>> 8) );
			buf.put( i * 4 + 3, (byte) out[i] );
		}
		return atlas;
	}

	//시트가 다른 형식이면 RGBA8888로 옮겨 읽는다
	static int[] pixels( Pixmap pixmap ) {
		Pixmap src = pixmap;
		if (pixmap.getFormat() != Pixmap.Format.RGBA8888) {
			src = new Pixmap( pixmap.getWidth(), pixmap.getHeight(), Pixmap.Format.RGBA8888 );
			src.setBlending( Pixmap.Blending.None );
			src.drawPixmap( pixmap, 0, 0 );
		}
		ByteBuffer buf = src.getPixels();
		int[] out = new int[src.getWidth() * src.getHeight()];
		for (int i = 0; i < out.length; i++) {
			out[i] = (buf.get( i * 4 ) & 0xFF) << 24 | (buf.get( i * 4 + 1 ) & 0xFF) << 16
					| (buf.get( i * 4 + 2 ) & 0xFF) << 8 | (buf.get( i * 4 + 3 ) & 0xFF);
		}
		if (src != pixmap) src.dispose();
		return out;
	}

	static int at( int[] pixels, int cols, int index, int x, int y ) {
		int width = cols * SIZE;
		int i = ((index / cols) * SIZE + y) * width + (index % cols) * SIZE + x;
		return i < pixels.length ? pixels[i] : 0;
	}

	static int over( int top, int bottom ) {
		int a = top & 0xFF;
		if (a == 0xFF) return top;
		if (a == 0) return bottom;
		int b = bottom & 0xFF;
		if (b == 0) return top;
		int out = b;
		for (int shift = 8; shift < 32; shift += 8) {
			int t = (top >>> shift) & 0xFF;
			int u = (bottom >>> shift) & 0xFF;
			out |= ((t * a + u * (0xFF - a)) / 0xFF) << shift;
		}
		return out;
	}
}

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
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;

import java.util.HashMap;

//그림 시트의 반투명 픽셀을 불투명하게 바꾼 사본. 크기가 같아 원본의 프레임 좌표를 그대로 쓴다
public class OpaqueTexture {

	private static final HashMap<Object, Pixmap> sheets = new HashMap<>();

	//텍스처 캐시가 소유하므로 캐시가 비워질 때마다 다시 만듦
	public static synchronized SmartTexture get( Object asset ) {
		Pixmap opaque = sheets.get( asset );
		if (opaque == null || !TextureCache.contains( opaque )) {
			Pixmap source = TextureCache.get( asset ).bitmap;
			opaque = new Pixmap( source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888 );
			opaque.setBlending( Pixmap.Blending.None );
			for (int y = 0; y < source.getHeight(); y++) {
				for (int x = 0; x < source.getWidth(); x++) {
					opaque.drawPixel( x, y, opaque( source.getPixel( x, y ) ) );
				}
			}
			sheets.put( asset, opaque );
		}
		return TextureCache.get( opaque );
	}

	private static int opaque( int rgba ) {
		return (rgba & 0xFF) == 0 ? 0 : rgba | 0xFF;
	}
}

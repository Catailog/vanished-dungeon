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

package dev.catailog.vanisheddungeon.ui;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;

import java.util.HashMap;

//그림 시트를 조금 어두운 회색으로 바꾼 사본. 크기가 같아 원본의 프레임 좌표를 그대로 쓴다
public class GreyTexture {

	private static final HashMap<Object, Pixmap> sheets = new HashMap<>();

	//텍스처 캐시가 소유하므로 캐시가 비워질 때마다 다시 만듦
	public static synchronized SmartTexture get( Object asset ) {
		Pixmap grey = sheets.get( asset );
		if (grey == null || !TextureCache.contains( grey )) {
			Pixmap source = TextureCache.get( LayeredIcons.sheet( asset ) ).bitmap;
			grey = new Pixmap( source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888 );
			grey.setBlending( Pixmap.Blending.None );
			for (int y = 0; y < source.getHeight(); y++) {
				for (int x = 0; x < source.getWidth(); x++) {
					int pixel = source.getPixel( x, y );
					IconFigure figure = LayeredIcons.figureAt( asset, x, y );
					grey.drawPixel( x, y, figure != null && figure.keepsColor( pixel ) ? pixel : grey( pixel ) );
				}
			}
			sheets.put( asset, grey );
		}
		return TextureCache.get( grey );
	}

	private static int grey( int rgba ) {
		int r = rgba >>> 24;
		int g = (rgba >>> 16) & 0xFF;
		int b = (rgba >>> 8) & 0xFF;
		int light = (r * 299 + g * 587 + b * 114) / 1000 * 4 / 5;
		return (light << 24) | (light << 16) | (light << 8) | (rgba & 0xFF);
	}
}

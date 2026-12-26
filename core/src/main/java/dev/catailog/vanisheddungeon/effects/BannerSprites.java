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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.glwrap.Texture;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

public class BannerSprites {

	public enum  Type {
		TITLE_PORT,
		TITLE_LAND,
		TITLE_GLOW,
		BOSS_SLAIN,
		BOSS_SLAIN_SWORD,
		GAME_OVER,
	}

	public static Image get( Type type ) {
		Image icon = new Image( Chrome.themed( Assets.Interfaces.BANNERS ) );
		switch (type) {
			case TITLE_PORT:
				icon.frame( icon.texture.uvRect( 0, 0, 128, 132 ) );
				break;
			case TITLE_LAND:
				icon.frame( icon.texture.uvRect( 129, 0, 257, 132 ) );
				break;
			case TITLE_GLOW:
				icon.frame( icon.texture.uvRect( 351, 0, 479, 132 ) );
				break;
			case BOSS_SLAIN:
				icon.frame( icon.texture.uvRect( 0, 155, 126, 179 ) );
				break;
			case BOSS_SLAIN_SWORD:
				icon.frame( icon.texture.uvRect( 130, 155, 149, 210 ) );
				break;
			case GAME_OVER:
				icon.frame( icon.texture.uvRect( 0, 180, 128, 203 ) );
				break;
		}
		return icon;
	}

	private static final int TOMB_X = 0, TOMB_Y = 216, TOMB_WIDTH = 27, TOMB_HEIGHT = 28;
	//묘비 안쪽 바닥의 바로 아래 줄
	private static final int TOMB_FLOOR = 21;

	/** 쓰러진 영웅의 모습을 흑백으로 새긴 묘비 */
	public static Image tomb( HeroClass fallen ) {
		String sheet = Chrome.themed( Assets.Interfaces.BANNERS );
		SmartTexture tomb = TextureCache.create( "tomb-" + fallen + "-" + sheet, TOMB_WIDTH, TOMB_HEIGHT );
		tomb.filter( Texture.NEAREST, Texture.NEAREST );

		Pixmap stone = tomb.bitmap;
		stone.setBlending( Pixmap.Blending.None );
		stone.drawPixmap( TextureCache.get( sheet ).bitmap, 0, 0, TOMB_X, TOMB_Y, TOMB_WIDTH, TOMB_HEIGHT );
		SmartTexture hero = TextureCache.get( fallen.spritesheet() );
		engrave( stone, hero.bitmap, HeroSprite.frame( hero, 0, 0 ) );
		tomb.bitmap( stone );
		return new Image( tomb );
	}

	private static void engrave( Pixmap stone, Pixmap from, RectF frame ) {
		int left = Math.round( frame.left * from.getWidth() ), top = Math.round( frame.top * from.getHeight() );
		int width = Math.round( frame.width() * from.getWidth() ), height = Math.round( frame.height() * from.getHeight() );

		//칸 안의 빈 자리를 빼고 가운데에 세운다
		int minX = width, maxX = -1, maxY = -1;
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if ((from.getPixel( left + x, top + y ) & 0xFF) == 0) continue;
				minX = Math.min( minX, x );
				maxX = Math.max( maxX, x );
				maxY = y;
			}
		}
		int toX = (TOMB_WIDTH - (maxX - minX + 1)) / 2 - minX;
		int toY = TOMB_FLOOR - 1 - maxY;
		for (int y = 0; y <= maxY; y++) {
			for (int x = minX; x <= maxX; x++) {
				int rgba = from.getPixel( left + x, top + y );
				if ((rgba & 0xFF) == 0) continue;
				int grey = Math.round( 0.3f * (rgba >>> 24) + 0.59f * (rgba >> 16 & 0xFF) + 0.11f * (rgba >> 8 & 0xFF) );
				stone.drawPixel( toX + x, toY + y, grey << 24 | grey << 16 | grey << 8 | 0xFF );
			}
		}
	}
}

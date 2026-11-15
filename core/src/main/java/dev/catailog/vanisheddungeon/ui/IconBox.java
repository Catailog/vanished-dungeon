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

import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;

//아이콘마다 그림 크기가 달라도 같은 칸에 놓고, 숫자는 그 칸의 오른쪽 아래에 붙인다
public class IconBox {

	public static final int SIZE = 16;

	public static void place( Image icon, BitmapText number, float left, float top ) {
		center( icon, left, top );
		corner( number, left, top );
	}

	//오른쪽 끝에서부터 칸을 나란히 놓을 때 index번째(0이 맨 오른쪽) 칸의 왼쪽 끝
	public static float fromRight( float right, int index ) {
		return right - (index + 1) * SIZE;
	}

	public static void center( Image icon, float left, float top ) {
		icon.x = left + (SIZE - icon.width()) / 2f;
		icon.y = top + (SIZE - icon.height()) / 2f;
		PixelScene.align( icon );
	}

	//픽셀 글꼴은 맨 아래 줄이 비어 있어 한 칸 내려야 숫자가 칸 모서리에 닿는다
	public static void corner( BitmapText number, float left, float top ) {
		number.x = left + SIZE - number.width();
		number.y = top + SIZE - number.height() + 1;
		PixelScene.align( number );
	}

	public static void corner( RenderedTextBlock label, float left, float top ) {
		label.setPos( left + SIZE - label.width(), top + SIZE - label.height() );
		PixelScene.align( label );
	}

	public static float left( Image icon ) {
		return icon.x + (icon.width() - SIZE) / 2f;
	}

	public static float top( Image icon ) {
		return icon.y + (icon.height() - SIZE) / 2f;
	}
}

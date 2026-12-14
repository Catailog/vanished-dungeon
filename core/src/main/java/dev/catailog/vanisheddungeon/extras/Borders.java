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

package dev.catailog.vanisheddungeon.extras;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import com.watabou.noosa.NinePatch;

//오색 훈장으로 고르는 창 테두리
public final class Borders {

	private Borders() {}

	//고를 수 있는 창 테두리 수(interfaces/borders의 번호 수)
	public static final int BORDERS = 4;

	//고른 테두리 번호(1부터). 고르지 않았거나 훈장이 없으면 0
	public static int border() {
		int border = Purchases.ownsBorders() ? ExtrasSettings.windowBorder() : 0;
		return border > 0 && border <= BORDERS ? border : 0;
	}

	//고른 테두리의 {바탕 색, 밝은 색}. 테두리를 고르지 않았으면 null. 메인 화면 단추처럼 그림 대신 색으로 그리는 곳이 쓴다
	static int[] colors() {
		switch (border()) {
			case 1: return new int[]{ 0xE8BE46, 0xFFEC96 };
			case 2: return new int[]{ 0xB0B6C4, 0xECF0F8 };
			case 3: return new int[]{ 0x28AA6E, 0x8CF0B4 };
			case 4: return new int[]{ 0xA0967E, 0xE2DAC2 };
			default: return null;
		}
	}

	//고른 테두리 색으로 칠한 그림(같은 폴더의 borders/이름_번호.png). 테두리가 0이면 원래 그림
	public static String themed( String asset, int border ) {
		if (border == 0) return asset;
		int slash = asset.lastIndexOf( '/' );
		return asset.substring( 0, slash ) + "/borders/" + asset.substring( slash + 1, asset.length() - 4 ) + "_" + border + ".png";
	}

	//테두리를 고르면 탭과 옵션 칸은 귀퉁이 장식이 들어가도록 빈 자리에 더 넓게 그려 둔 그림을 쓴다
	static NinePatch chrome( Chrome.Type type ) {
		int border = border();
		if (border == 0) return null;
		String asset = themed( Assets.Interfaces.CHROME, border );
		switch (type) {
			case SLIDER_PANEL:
				return new NinePatch( asset, 108, 0, 10, 10, 4 );
			case TAB_SELECTED:
				return new NinePatch( asset, 88, 36, 20, 13, 6, 6, 6, 6 );
			case TAB_UNSELECTED:
				return new NinePatch( asset, 108, 36, 20, 17, 6, 7, 6, 9 );
			default:
				return null;
		}
	}

	//테두리를 고르는 창과 상품 미리보기에서 쓰는, 그 테두리로 그린 창 틀
	public static NinePatch window( int border ) {
		return new NinePatch( themed( Assets.Interfaces.CHROME, border ), 0, 0, 20, 20, 6 );
	}
}

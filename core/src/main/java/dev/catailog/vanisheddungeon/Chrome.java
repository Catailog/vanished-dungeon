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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.extras.Extras;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;

public class Chrome {

	public enum  Type {
		TOAST,
		TOAST_TR,
		TOAST_TR_HEAVY,
		TOAST_WHITE,
		WINDOW,
		WINDOW_SILVER,
		RED_BUTTON,
		BUTTON_OFF,
		SLIDER_PANEL,
		ITEM_SLOT,
		ITEM_SLOT_EQUIPPED,
		ITEM_SLOT_GEAR_EMPTY,
		GREY_BUTTON,
		GREY_BUTTON_TR,
		TAG,
		GEM,
		SCROLL,
		TAB_SET,
		TAB_SELECTED,
		TAB_UNSELECTED,
		BLANK
	}
	
	public static String themed( String asset ) {
		return Extras.themed( asset );
	}

	//그림 대신 색으로 그리는 곳(메인 화면 단추 등)이 쓰는 {바탕 색, 밝은 색}. 기본 모습이면 null
	public static int[] borderColors() {
		return Extras.borderColors();
	}

	//창 오른쪽 위 닫기 단추의 X. 창 테두리 그림에 테두리 색으로 그려 두어 고른 테두리를 따라간다
	public static Image closeIcon() {
		return new Image( themed( Assets.Interfaces.CHROME ), 122, 58, 5, 5 );
	}

	public static NinePatch get( Type type ) {
		NinePatch themed = Extras.chrome( type );
		if (themed != null) return themed;
		String Asset = themed( Assets.Interfaces.CHROME );
		switch (type) {
		case WINDOW:
			return new NinePatch( Asset, 0, 0, 20, 20, 6 );
		case WINDOW_SILVER:
			return new NinePatch( Asset, 86, 0, 22, 22, 7 );
		case TOAST:
			return new NinePatch( Asset, 20, 0, 9, 9, 4 );
		case TOAST_TR:
			return new NinePatch( Asset, 20, 9, 9, 9, 4 );
		case GREY_BUTTON_TR:
			return new NinePatch( Asset, 52, 0, 9, 9, 4 );
		case TOAST_TR_HEAVY:
			return new NinePatch( Asset, 29, 9, 9, 9, 4 );
		case TOAST_WHITE:
			return new NinePatch( Asset, 29, 0, 9, 9, 4 );
		case RED_BUTTON:
			return new NinePatch( Asset, 38, 0, 6, 6, 2 );
		case BUTTON_OFF:
			return new NinePatch( Asset, 52, 15, 6, 6, 2 );
		case SLIDER_PANEL:
			return new NinePatch( Asset, 46, 0, 6, 6, 2 );
		case ITEM_SLOT:
			return new NinePatch( Asset, 46, 6, 6, 6, 2 );
		case ITEM_SLOT_EQUIPPED:
			return new NinePatch( Asset, 52, 9, 6, 6, 2 );
		case ITEM_SLOT_GEAR_EMPTY:
			return new NinePatch( Asset, 46, 12, 6, 6, 2 );
		case GREY_BUTTON:
			return new NinePatch( Asset, 38, 6, 6, 6, 2 );
		case TAG:
			return new NinePatch( Asset, 22, 18, 16, 14, 3 );
		case GEM:
			return new NinePatch( Asset, 0, 32, 32, 32, 13 );
		case SCROLL:
			return new NinePatch( Asset, 32, 32, 32, 32, 5, 14, 5, 14 );
		case TAB_SET:
			return new NinePatch( Asset, 64, 0, 20, 20, 6 );
		case TAB_SELECTED:
			return new NinePatch( Asset, 65, 22, 8, 13, 3, 7, 3, 5 );
		case TAB_UNSELECTED:
			return new NinePatch( Asset, 75, 22, 8, 13, 3, 7, 3, 5 );
		case BLANK:
			return new NinePatch( Asset, 45, 0, 1, 1, 0, 0, 0, 0 );
		default:
			return null;
		}
	}
}

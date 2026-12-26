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

import dev.catailog.vanisheddungeon.Assets;
import com.watabou.noosa.Image;

//특성, 버프, 주문 아이콘의 오른쪽 아래 배지. 순서가 층 시트의 칸 번호다
public enum IconBadge {

	BLADE, BLADE_RED, BLADE_WHITE, QUESTION, BARRIER, HEAL, HEART, BATTERY,
	DUPLICATE, DUPLICATE_WHITE, RETURN, RETURN_RED, HASTE, SLOW, RISING_BARS, STACK,
	MORE_DOTS, HOURGLASS, CLOCK, SKULL, CRACKED_SKULL, CRACKED_SHIELD, EYE, BLIND,
	GUARD, CUIRASS, FEATHER, FLOOR, FLOOR_WHITE, HAMMER, HAMMER_GREEN, SPARKLE_MAGIC,
	SPARKLE_PURE, SPARKLE_WHITE, SPARKLE, GLYPH, RUNE, WAVE, WAVE_MAGIC, WISP,
	BLAST, FLAME, DROP, EXCLAMATION, TRAP, RUNNER, FIGURE, SLEEP,
	EVASION, CROSSHAIR, THROWN, REACH, HOOK, LINK, LOCK, UNLOCK,
	KEY, LUCK, COIN, ARROW_UP, BOOK, BAG, TOMBSTONE, RATION,
	FRUIT;

	static final int COLUMNS = 16;
	//층 시트에서 배지가 차지하는 줄 수. 그 아래에 IconFigure의 그림이 있다
	static final int ROWS = 5;
	private static final int SIZE = 16;

	int left(){
		return (ordinal() % COLUMNS) * SIZE;
	}

	int top(){
		return (ordinal() / COLUMNS) * SIZE;
	}

	Image image(){
		return new Image( Assets.Interfaces.ICON_LAYERS, left(), top(), SIZE, SIZE );
	}

}

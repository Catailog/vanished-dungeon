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

import dev.catailog.vanisheddungeon.extras.Extras;

import com.watabou.noosa.Gizmo;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.function.IntConsumer;

/** 툴팁이 알려 준 설정 줄의 글자를 누를 때까지 깜박인다. 설정에 새로 생긴 항목이 깜박이는 색을 쓴다 */
public class Highlight extends Gizmo {

	private static final ArrayList<Highlight> marks = new ArrayList<>();

	private final Component row;
	private final IntConsumer color;

	private Highlight( Component row, IntConsumer color ) {
		this.row = row;
		this.color = color;
		marks.add( this );
	}

	public static void on( StyledButton row ) {
		row.add( new Highlight( row, row::textColor ) );
	}

	public static void on( OptionSlider row ) {
		row.add( new Highlight( row, row::titleColor ) );
	}

	/** 줄을 눌렀을 때 부른다 */
	static void off( Component row ) {
		for (Highlight mark : marks.toArray( new Highlight[0] )) {
			if (mark.row != row) continue;
			mark.color.accept( Window.WHITE );
			mark.killAndErase();
			mark.destroy();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		marks.remove( this );
	}

	@Override
	public void update() {
		color.accept( Extras.newSettingColor() );
	}
}

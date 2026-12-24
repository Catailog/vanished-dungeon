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
import com.watabou.input.PointerEvent;
import com.watabou.noosa.PointerArea;
import com.watabou.utils.PointF;

/** 스크롤되는 내용 위의 누름 영역. 끌어서 넘긴 것은 누른 것으로 치지 않는다 */
public abstract class TapArea extends PointerArea {

	private boolean dragged;

	public TapArea( float x, float y, float width, float height ) {
		super( x, y, width, height );
	}

	protected abstract void onTap( PointerEvent event );

	@Override
	protected void onPointerDown( PointerEvent event ) {
		dragged = false;
	}

	@Override
	protected void onDrag( PointerEvent event ) {
		if (PointF.distance( event.current, event.start ) > dragThreshold()) dragged = true;
	}

	@Override
	protected final void onClick( PointerEvent event ) {
		if (!dragged) onTap( event );
	}

	//이만큼(화면 픽셀) 움직이면 누른 것이 아니라 끄는 것
	static float dragThreshold() {
		return PixelScene.defaultZoom * 8;
	}
}

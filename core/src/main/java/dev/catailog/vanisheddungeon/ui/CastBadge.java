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

import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ui.Component;

//주문, 능력 단추 왼쪽 위의 남은 대기 턴이나 쓴 횟수. HUD 버프 숫자와 같은 자리다
public class CastBadge {

	private CastBadge() {
	}

	//보일 글이 없으면 null
	public static BitmapText add( Component button, QuickCast cast, Hero hero ) {
		String text = cast.badge( hero );
		if (text == null) return null;
		BitmapText badge = new BitmapText( text, PixelScene.pixelFont );
		badge.measure();
		button.add( badge );
		return badge;
	}

	public static void place( BitmapText badge, Component button ) {
		if (badge == null) return;
		badge.x = button.left() + 2;
		badge.y = button.top() + 2;
		PixelScene.align( badge );
	}
}

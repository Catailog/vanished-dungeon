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

package dev.catailog.vanisheddungeon.sprites;

public class DeadMinionSprite extends SkeletonSprite {

	public static final int COLOR = 0x9FE6A0;

	public DeadMinionSprite() {
		super();
		hardlight( COLOR );
	}

	//스프라이트 베이스 클래스는 연결되거나 번쩍일 때마다 색을 리셋하는데
	//그러면 해골 원래 색이 돌아옴
	@Override
	public void resetColor() {
		super.resetColor();
		hardlight( COLOR );
	}

	@Override
	protected boolean burstsBones() {
		return false;
	}
}

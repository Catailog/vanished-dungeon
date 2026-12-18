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

package dev.catailog.vanisheddungeon.scenes;

import java.util.function.Supplier;

//층을 짓거나 되살리는 코드는 화면이 없는 층 이동 중에만 도는 것으로 짜여 있다. 화면이 떠 있으면 다른 층의 칸과 몬스터가 지금 화면에 그려진다
public final class DetachedScene {

	private static final int ACTOR_WAIT_MS = 4500;

	private DetachedScene() {}

	//렌더 스레드에서만 부른다
	public static <T> T run( Supplier<T> work ) {
		GameScene shown = GameScene.scene;
		if (shown != null) shown.waitForActorThread( ACTOR_WAIT_MS, true );
		GameScene.scene = null;
		try {
			return work.get();
		} finally {
			GameScene.scene = shown;
		}
	}
}

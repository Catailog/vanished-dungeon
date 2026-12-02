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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.GameMath;

//칸에 쓰러진 것(시체, 흩어진 빈 갑옷)의 남은 턴을 몬스터 창의 버프처럼 보인다.
//캐릭터가 없어 어디에도 붙이지 않고 창에만 넘기며, 익명 클래스라 저장되지 않는다
public final class ShownTurns {

	private ShownTurns() {}

	public static Buff rising( int turns, int max ) {
		return of( BuffIndicator.RISING, "rising", turns, max );
	}

	//다시 일어서는 것(흩어진 빈 갑옷, 웅크린 수정 수호자)이 함께 쓰는 이름
	public static String risingName() {
		return Messages.get( ShownTurns.class, "rising_name" );
	}

	public static Buff vanishing( int turns, int max ) {
		return of( BuffIndicator.CORPSE, "vanishing", turns, max );
	}

	private static Buff of( final int icon, final String key, final int turns, final int max ) {
		return new Buff() {
			@Override
			public int icon() {
				return icon;
			}

			@Override
			public float iconFadePercent() {
				return max <= 0 ? 0 : GameMath.gate( 0, 1f - turns / (float) max, 1 );
			}

			@Override
			public String name() {
				return Messages.get( ShownTurns.class, key + "_name" );
			}

			@Override
			public String desc() {
				return Messages.get( ShownTurns.class, key + "_desc", Integer.toString( turns ) );
			}
		};
	}
}

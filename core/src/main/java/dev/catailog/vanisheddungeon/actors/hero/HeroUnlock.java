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

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.messages.Messages;

//영웅을 해금하는 방법 하나. 영웅마다 여러 개를 둘 수 있고, 그중 하나만 채우면 열린다
public abstract class HeroUnlock {

	//저절로 채워졌는지. 해금 창에서 직접 골라야 하는 방법은 늘 거짓이고, 고른 결과는 Legacy에 남는다
	public abstract boolean met();

	public abstract String desc();

	//오볼을 낸다
	public static class Pay extends HeroUnlock {

		public final int price;

		public Pay( int price ) {
			this.price = price;
		}

		@Override
		public boolean met() {
			return false;
		}

		@Override
		public String desc() {
			return Messages.get( HeroUnlock.class, "pay", price );
		}
	}

	//모든 게임에 걸쳐 센 수가 goal에 닿는다
	public static class Reach extends HeroUnlock {

		private final Legacy.Tally tally;
		private final int goal;

		public Reach( Legacy.Tally tally, int goal ) {
			this.tally = tally;
			this.goal = goal;
		}

		@Override
		public boolean met() {
			return Legacy.tally( tally ) >= goal;
		}

		@Override
		public String desc() {
			return Messages.get( HeroUnlock.class, tally.name(), Math.min( goal, Legacy.tally( tally ) ), goal );
		}
	}
}

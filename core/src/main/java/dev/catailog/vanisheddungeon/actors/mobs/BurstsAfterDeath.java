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

package dev.catailog.vanisheddungeon.actors.mobs;

//죽고 몇 턴 뒤에 터지는 몬스터. 죽는 순간에 여느 몬스터처럼 처치되고, 그 뒤 터지는 것은 BurstingBodies가 맡는다.
//die()를 미루거나 isAlive()를 덮어써 버티게 하지 않는다
public interface BurstsAfterDeath {

	int burstTurns();

	String burstWarning();

	//죽은 순간. 터질 칸을 예고하거나 소리를 낸다
	void onPrimed( int cell );

	void burst( int cell );
}

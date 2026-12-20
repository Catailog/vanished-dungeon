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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.messages.Messages;

public class FightZone {

	public static boolean[] cells() {
		boolean[] zone = GorgonMerchant.fightRoom();
		return zone != null ? zone : Aion.fightRoom();
	}

	public static boolean holds( Char ch ) {
		boolean[] zone = cells();
		return zone != null && zone[ch.pos];
	}

	//dest가 -1이면 층을 떠나는 경우
	public static boolean keepsIn( Char ch, int dest ) {
		boolean[] zone = cells();
		return zone != null && zone[ch.pos] && (dest == -1 || !zone[dest]);
	}

	//싸움 구역 밖으로 나가는 모든 수단(순간이동, 사슬, 물러서기, 소라 등)이 같은 글을 쓴다
	public static String leaveText() {
		return Messages.get( FightZone.class, "no_leave" );
	}
}

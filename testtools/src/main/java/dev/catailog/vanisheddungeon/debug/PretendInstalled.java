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

package dev.catailog.vanisheddungeon.debug;

import dev.catailog.vanisheddungeon.ui.changelist.ChangeLog;
import com.watabou.noosa.Game;

import java.util.List;

//새 소식 화면이 깔린 판을 옛 판으로 여기게 한다. 이번 실행 동안만이고 Game.versionCode는 그대로다
public final class PretendInstalled {

	private PretendInstalled() {}

	//가장 새 판의 바로 앞 판까지는 왼쪽 처음 값이 실제와 같아서 그 앞 판부터 흉내 낸다
	private static final int FIRST_STEP = 2;

	//0이면 흉내 내지 않는다
	private static int code = 0;

	public static int code() {
		return code != 0 ? code : Game.versionCode;
	}

	public static String name() {
		int index = index();
		return index >= 0 ? ChangeLog.label( ChangeLog.versions().get( index ) ) : null;
	}

	//한 판씩 더 옛 판으로, 가장 옛 판 다음에는 실제 판으로 돌아온다
	public static void next() {
		List<ChangeLog.Version> versions = ChangeLog.versions();
		int index = code == 0 ? versions.size() - 1 - FIRST_STEP : index() - 1;
		code = index >= 0 ? versions.get( index ).code : 0;
	}

	private static int index() {
		List<ChangeLog.Version> versions = ChangeLog.versions();
		for (int i = 0; i < versions.size(); i++) {
			if (versions.get( i ).code == code) return i;
		}
		return -1;
	}
}

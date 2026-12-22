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

package dev.catailog.vanisheddungeon.messages;

import dev.catailog.vanisheddungeon.VDSettings;

import java.util.Locale;

//업데이트로 시스템 언어가 새로 생겼는데 아직 확인하지 않았는지. 언어 탭과 그 언어의 단추를 따로 센다.
//단추는 눌렀을 때, 또는 언어 탭이 보인 설정 창을 닫았을 때 확인한 것이 된다
public final class LanguageNews {

	private LanguageNews() {}

	private static boolean tabShown;

	private static Languages system() {
		return Languages.matchLocale( Locale.getDefault() );
	}

	public static boolean tabUnseen() {
		return system().since() > VDSettings.languageTabSeen();
	}

	public static boolean unseen( Languages lang ) {
		return lang == system() && lang.since() > VDSettings.languageSeen();
	}

	public static void seeTab() {
		tabShown = true;
		if (tabUnseen()) VDSettings.languageTabSeen( system().since() );
	}

	public static void see( Languages lang ) {
		if (unseen( lang )) VDSettings.languageSeen( lang.since() );
	}

	public static void closeSettings() {
		if (tabShown) see( system() );
		tabShown = false;
	}

	//처음 깐 사람에게는 모든 언어가 처음부터 있던 것이다
	public static void firstInstall() {
		int newest = 0;
		for (Languages lang : Languages.values()) newest = Math.max( newest, lang.since() );
		VDSettings.languageTabSeen( newest );
		VDSettings.languageSeen( newest );
	}
}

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

package dev.catailog.vanisheddungeon.extras;

import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.ColorMath;
import com.watabou.utils.FileUtils;

import java.io.IOException;

//훈장을 얻고 아직 확인하지 않은 설정 줄과, 그 줄이 생긴 뒤 아직 보지 않은 화면 탭. 훈장마다 따로 세고, 베타에 열려 있던 것을 본 뒤 실제로 사면 다시 새것이 된다.
//줄은 눌렀을 때, 또는 화면 탭이 보인 설정 창을 닫았을 때 확인한 것이 된다.
//다시 설치하면 다시 새것이어야 해서, 기기 백업에 들어가는 설정 파일에 넣지 않는다
final class MedalNews {

	private MedalNews() {}

	static final String FILE = "medals_seen.dat";

	private static final String FREE = "free";
	private static final String BOUGHT = "bought";
	private static final String TAB_FREE = "tab_free";
	private static final String TAB_BOUGHT = "tab_bought";

	private static boolean loaded;
	private static int seenFree, seenBought;
	private static int tabFree, tabBought;

	//테두리를 바꿔 설정 창이 다시 만들어질 때는 닫은 것이 아니라서 남는다
	private static int rowsShown;

	private static void load() {
		if (loaded) return;
		loaded = true;
		seenFree = seenBought = tabFree = tabBought = 0;
		if (!FileUtils.fileExists( FILE )) return;
		try {
			Bundle bundle = FileUtils.bundleFromFile( FILE );
			seenFree = bundle.getInt( FREE );
			seenBought = bundle.getInt( BOUGHT );
			tabFree = bundle.getInt( TAB_FREE );
			tabBought = bundle.getInt( TAB_BOUGHT );
		} catch (IOException e) {
			Game.reportException( e );
		}
	}

	static boolean unseen( int token ) {
		load();
		return unseen( token, seenFree, seenBought );
	}

	private static boolean unseen( int token, int free, int bought ) {
		int bit = 1 << token;
		if ((bought & bit) != 0) return false;
		return (free & bit) == 0 || Purchases.purchased( token );
	}

	static boolean tabUnseen() {
		load();
		for (int token = 0; token < Purchases.TOKENS; token++) {
			if (tabUnseen( token )) return true;
		}
		return false;
	}

	private static boolean tabUnseen( int token ) {
		return Purchases.owns( token ) && unseen( token, tabFree, tabBought );
	}

	static void seeTab() {
		rowsShown |= Purchases.tokens();
		if (!tabUnseen()) return;
		for (int token = 0; token < Purchases.TOKENS; token++) {
			if (!tabUnseen( token )) continue;
			if (Purchases.purchased( token )) tabBought |= 1 << token;
			else                              tabFree |= 1 << token;
		}
		store();
	}

	static void closeSettings() {
		boolean changed = false;
		for (int token = 0; token < Purchases.TOKENS; token++) {
			if ((rowsShown & (1 << token)) != 0 && Purchases.owns( token )) changed |= markSeen( token );
		}
		rowsShown = 0;
		if (changed) store();
	}

	static void see( int token ) {
		if (markSeen( token )) store();
	}

	private static boolean markSeen( int token ) {
		if (!unseen( token )) return false;
		if (Purchases.purchased( token )) seenBought |= 1 << token;
		else                              seenFree |= 1 << token;
		return true;
	}

	private static void store() {
		Bundle bundle = new Bundle();
		bundle.put( FREE, seenFree );
		bundle.put( BOUGHT, seenBought );
		bundle.put( TAB_FREE, tabFree );
		bundle.put( TAB_BOUGHT, tabBought );
		try {
			FileUtils.bundleToFile( FILE, bundle );
		} catch (IOException e) {
			Game.reportException( e );
		}
	}

	static void flash( StyledButton row, int token ) {
		if (unseen( token )) {
			row.textColor( flashColor() );
		}
	}

	static int flashColor() {
		return ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float) Math.sin( Game.timeTotal * 5 ) / 2f );
	}

	static void press( StyledButton row, int token ) {
		see( token );
		row.textColor( 0xFFFFFF );
	}
}

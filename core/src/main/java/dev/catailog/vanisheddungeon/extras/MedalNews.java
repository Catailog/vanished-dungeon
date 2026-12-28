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

	//효과의 구버전과 신버전을 고르는 줄. 훈장이 아니라 던전 연출 훈장을 가지면 생긴다.
	//나중에 생긴 줄이라 훈장의 줄을 이미 본 사람에게도 따로 새것이다
	static final int EFFECT_LOOK = Purchases.TOKENS;
	private static final int NEWS = EFFECT_LOOK + 1;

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

	private static int medal( int news ) {
		return news == EFFECT_LOOK ? Purchases.TOKEN_EFFECTS : news;
	}

	static boolean unseen( int news ) {
		load();
		return unseen( news, seenFree, seenBought );
	}

	private static boolean unseen( int news, int free, int bought ) {
		int bit = 1 << news;
		if ((bought & bit) != 0) return false;
		return (free & bit) == 0 || Purchases.purchased( medal( news ) );
	}

	static boolean tabUnseen() {
		load();
		for (int news = 0; news < NEWS; news++) {
			if (tabUnseen( news )) return true;
		}
		return false;
	}

	private static boolean tabUnseen( int news ) {
		return Purchases.owns( medal( news ) ) && unseen( news, tabFree, tabBought );
	}

	static void seeTab() {
		for (int news = 0; news < NEWS; news++) {
			if (Purchases.owns( medal( news ) )) rowsShown |= 1 << news;
		}
		if (!tabUnseen()) return;
		for (int news = 0; news < NEWS; news++) {
			if (!tabUnseen( news )) continue;
			if (Purchases.purchased( medal( news ) )) tabBought |= 1 << news;
			else                              tabFree |= 1 << news;
		}
		store();
	}

	static void closeSettings() {
		boolean changed = false;
		for (int news = 0; news < NEWS; news++) {
			if ((rowsShown & (1 << news)) != 0 && Purchases.owns( medal( news ) )) changed |= markSeen( news );
		}
		rowsShown = 0;
		if (changed) store();
	}

	static void see( int news ) {
		if (markSeen( news )) store();
	}

	private static boolean markSeen( int news ) {
		if (!unseen( news )) return false;
		if (Purchases.purchased( medal( news ) )) seenBought |= 1 << news;
		else                              seenFree |= 1 << news;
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

	static void flash( StyledButton row, int news ) {
		if (unseen( news )) {
			row.textColor( flashColor() );
		}
	}

	static int flashColor() {
		return ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float) Math.sin( Game.timeTotal * 5 ) / 2f );
	}

	static void press( StyledButton row, int news ) {
		see( news );
		row.textColor( 0xFFFFFF );
	}
}

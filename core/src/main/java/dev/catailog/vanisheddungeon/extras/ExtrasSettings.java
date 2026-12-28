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

import com.watabou.utils.GameSettings;

//훈장과 꾸미기 설정. 게임 설정과 같은 파일에 같은 키로 저장한다
public class ExtrasSettings extends GameSettings {

	public static final String KEY_SUPPORTER_TOKENS = "supporter_tokens";

	//스토어 구매 내역을 마지막으로 불러온 결과(가진 훈장의 비트 묶음). 스토어에 연결하지 못할 때 이 값을 쓴다
	public static void supporterTokens(int value){
		put(KEY_SUPPORTER_TOKENS, value);
	}

	public static int supporterTokens(){
		return getInt(KEY_SUPPORTER_TOKENS, 0);
	}

	public static final String KEY_REVIEW_CODE = "review_code";

	//받아들인 심사용 코드의 해시. 구매 내역을 다시 불러와도 덮어쓰지 않도록 훈장과 따로 둔다
	public static void reviewCode(String hash){
		put(KEY_REVIEW_CODE, hash);
	}

	public static String reviewCode(){
		return getString(KEY_REVIEW_CODE, "");
	}

	public static final String KEY_WINDOW_BORDER = "window_border";

	//창 테두리. 0은 기본, 1부터는 오색 훈장의 테두리
	public static void windowBorder(int value){
		put(KEY_WINDOW_BORDER, value);
	}

	public static int windowBorder(){
		return getInt(KEY_WINDOW_BORDER, 0);
	}

	public static final String KEY_EFFECTS_ON = "effects_on";

	public static void cosmeticEffectsOn(boolean value){
		put(KEY_EFFECTS_ON, value);
	}

	public static boolean cosmeticEffectsOn(){
		return getBoolean(KEY_EFFECTS_ON, true);
	}

	public static final String KEY_NEW_EFFECTS = "new_effects";

	public static void newEffects(boolean value){
		put(KEY_NEW_EFFECTS, value);
	}

	public static boolean newEffects(){
		return getBoolean(KEY_NEW_EFFECTS, false);
	}

	public static final String KEY_TITLE_DUNGEON = "title_dungeon";

	//타이틀 화면 뒤에 그릴 던전의 이름. 빈 값이면 기본 배경
	public static void titleDungeon(String value){
		put(KEY_TITLE_DUNGEON, value);
	}

	public static String titleDungeon(){
		return getString(KEY_TITLE_DUNGEON, "");
	}
}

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

//한국어 문구는 끼워 넣을 이름의 받침을 모르므로 "%s을(를)"처럼 쓰고, 이름이 들어간 뒤 바로 앞 글자를 보고 한쪽을 고른다
public class KoreanParticles {

	private static final String[][] PARTICLES = {
			{"을(를)", "을", "를"}, {"이(가)", "이", "가"}, {"은(는)", "은", "는"}, {"과(와)", "과", "와"},
			{"와(과)", "과", "와"}, {"아(야)", "아", "야"}, {"(이)라", "이라", "라"}, {"(이)여", "이여", "여"}, {"(으)로", "으로", "로"}};
	private static final String RO = "(으)로";
	private static final int RIEUL = 8;
	//0부터 9까지 읽는 소리(영, 일, 이, 삼, 사, 오, 육, 칠, 팔, 구)의 받침 번호
	private static final int[] DIGIT_FINAL = {21, 8, 0, 16, 0, 0, 1, 8, 8, 0};

	public static String apply( String text ) {
		if (text.indexOf('(') < 0) return text;
		StringBuilder out = new StringBuilder( text.length() );
		int i = 0;
		scan:
		while (i < text.length()) {
			for (String[] p : PARTICLES) {
				if (!text.startsWith( p[0], i )) continue;
				int fin = finalBefore( out );
				if (fin < 0) break;
				boolean hasFinal = fin != 0 && !(p[0].equals( RO ) && fin == RIEUL);
				out.append( hasFinal ? p[1] : p[2] );
				i += p[0].length();
				continue scan;
			}
			out.append( text.charAt( i++ ) );
		}
		return out.toString();
	}

	//바로 앞 글자의 받침 번호(없으면 0). 강조 기호와 닫는 괄호는 건너뛰고, 판단할 수 없으면 -1
	private static int finalBefore( CharSequence s ) {
		for (int i = s.length() - 1; i >= 0; i--) {
			char c = s.charAt( i );
			if (c == '_' || c == '*' || c == ')' || c == ']' || c == '"' || c == '\'') continue;
			if (c >= '가' && c <= '힣') return (c - '가') % 28;
			if (c >= '0' && c <= '9') return DIGIT_FINAL[c - '0'];
			if (c == '%') return 0;
			return -1;
		}
		return -1;
	}
}

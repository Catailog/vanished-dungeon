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

//시시포스 싸움의 수치. 간격은 모두 게임 턴 수.
//부적을 들고 올라오는 영웅은 방어구가 강해 정해진 피해는 거의 깎이므로, 방해의 피해는 대부분 최대 체력의 몫으로 줌(방어력에 안 깎임)
final class SisyphusRules {

	private SisyphusRules() {}

	private static final int HP = 500;
	private static final int STRONG_HP = 750;

	static int maxHp( boolean strong ) {
		return strong ? STRONG_HP : HP;
	}

	static final int TURNS_PER_PUSH = 3;

	//바위 바로 위 칸에 선 것을 옆으로 밀어낼 때. 방어력에 깎임
	static final int SHOVE_MIN = 40;
	static final int SHOVE_MAX = 56;

	static final float BOTTOM_SHARE = 0.30f;

	//불바퀴. 피해는 방어력에 깎임
	static final int WHEEL_EVERY = 6;
	static final int WHEEL_MIN = 28;
	static final int WHEEL_MAX = 40;

	//티티오스의 독수리. 불바퀴와 이만큼 어긋나게 옴. 피해는 방어력에 깎이고, 출혈은 최대 체력 비율
	static final int VULTURE_EVERY = 6;
	static final int VULTURE_OFFSET = 3;
	static final int VULTURE_MIN = 28;
	static final int VULTURE_MAX = 40;
	static final float VULTURE_BLEED_SHARE = 0.06f;

	//저승의 손: 영웅이 맨 아래 이만큼의 줄에 있는 턴마다 영웅 칸을 가운데로 예고하고 다음 턴에 침. 마법 피해라 방어력에 깎이지 않음
	static final int HANDS_ROWS = 3;
	static final int HANDS_MIN = 20;
	static final int HANDS_MAX = 30;

	static final int WIND_EVERY = 6;
	static final float WIND_BUMP_SHARE = 0.12f;

	//페이즈가 바뀔 때 비탈 전체의 낙석. 칸마다 이 확률로 떨어짐
	static final float ROCKFALL_CHANCE = 0.4f;
	static final float ROCKFALL_SHARE = 0.20f;
	static final int ROCKFALL_PARALYSIS = 3;
	static final int AFTERSHOCKS = 5;
	static final float AFTERSHOCK_CHANCE = 0.7f;

	//타나토스의 사슬(3페이즈). 타나토스는 던지기 이만큼 전에 나타남. 막은 것은 맞기만 하고 피해는 없음
	static final int CHAIN_EVERY = 8;
	static final int CHAIN_NOTICE = 3;
	static final int CHAIN_PUSHES = 3;

	static final int STRONG_SOONER = 1;
}

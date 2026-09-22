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

package dev.catailog.vanisheddungeon.actors.mobs.debug;

import dev.catailog.vanisheddungeon.actors.Char;

//AttackingDummy와 같지만 무한 공격 기술 대신 유한한 공격 기술을 굴림.
//Hero.defenseSkill()이 이걸 특별 취급해 defenseSkillIgnoringBase()를 쓰므로
//영웅 레벨로 오른 회피 수치는 도움이 안 되고 장비/특성 회피 보너스는 그대로 적용됨.
//캐릭터 레벨과 별개로 그 보너스가 실제로 효과 있는지 눈으로 보는 용도
public class SkilledDummy extends AttackingDummy {

	private static final int ATTACK_SKILL = 20;

	@Override
	public int attackSkill(Char target) {
		return ATTACK_SKILL;
	}

}

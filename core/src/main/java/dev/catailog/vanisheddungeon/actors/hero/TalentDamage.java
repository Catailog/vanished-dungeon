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

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.FateThread;
import dev.catailog.vanisheddungeon.actors.mobs.TotemWall;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;

/**
 * 영웅 타격 한 번에 붙는 특성 피해 보너스. 특성별 퍼센트 보너스를 전부 하나의 합으로 더하고,
 * 타격에 방어력 적용 전 딱 한 번 곱함. +10% 특성 둘이면 +20%(1.2배)이고 1.1 x 1.1이 아님.
 * Char.attack()은 타격이 맞을 때마다 정확히 한 번 보너스를 물어서, 소모되는 보너스
 * (쌓인 스택, 확인한 표식)는 여기서 소모됨.
 */
public class TalentDamage {

	private float flat = 0f;
	private float bonus = 0f;
	private boolean nothing = false;

	public void addFlat( float damage ) {
		flat += damage;
	}

	public float flat() {
		return flat;
	}

	public void add( float fraction ) {
		bonus += fraction;
	}

	public void addFactor( float factor ) {
		bonus += factor - 1f;
	}

	public void nothing() {
		nothing = true;
	}

	public float bonus() {
		return bonus;
	}

	public float multiplier() {
		return nothing ? 0f : Math.max( 0f, 1f + bonus );
	}

	public static boolean melee( Hero hero ) {
		return !(hero.belongings.attackingWeapon() instanceof MissileWeapon);
	}

	public static TalentDamage of( Hero hero, Char enemy, boolean ambush ) {
		TalentDamage sum = new TalentDamage();
		if (enemy instanceof TotemWall || enemy instanceof FateThread) return sum;

		WarriorTalents.damageBonus( hero, sum );
		RogueTalents.damageBonus( hero, enemy, ambush, sum );
		EvilSword.damageBonus( hero, enemy, sum );
		HexbladeTalents.damageBonus( hero, enemy, sum );
		GamblerTalents.damageBonus( hero, enemy, sum );
		PirateTalents.damageBonus( hero, enemy, sum );
		return sum;
	}
}

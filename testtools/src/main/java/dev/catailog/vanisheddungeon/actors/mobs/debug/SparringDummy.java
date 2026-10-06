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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.sprites.BruteSprite;

//영웅의 아군이 싸울 상대 허수아비. 아군은 수동적인 적을 건드리지 않으므로 이건 항상 경계 중임.
//자리를 지키며 옆에 오는 아군을 약하게 때리고 결국 아군에게 쓰러짐. 영웅과는 싸우지 않음
public class SparringDummy extends TargetDummy {

	private static final int DAMAGE = 5;

	{
		spriteClass = BruteSprite.class;

		HP = HT = 150;

		HUNTING = new Hunting() {
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				enemySeen = enemyInFOV;
				if (enemyInFOV && canAttack( enemy )) {
					target = enemy.pos;
					return doAttack( enemy );
				}
				spend( TICK );
				return true;
			}
		};
		state = HUNTING;
	}

	@Override
	protected Char chooseEnemy() {
		Char nearest = null;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.alignment != Alignment.ALLY || !mob.isAlive() || fieldOfView == null || !fieldOfView[mob.pos]) continue;
			if (nearest == null || Dungeon.level.distance( pos, mob.pos ) < Dungeon.level.distance( pos, nearest.pos )) {
				nearest = mob;
			}
		}
		return nearest;
	}

	@Override
	protected boolean act() {
		if (state != HUNTING && paralysed <= 0) state = HUNTING;
		return super.act();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return enemy != null && enemy.alignment == Alignment.ALLY && Dungeon.level.adjacent( pos, enemy.pos );
	}

	@Override
	public int damageRoll() {
		return DAMAGE;
	}

	@Override
	public int attackSkill( Char target ) {
		return INFINITE_ACCURACY;
	}
}

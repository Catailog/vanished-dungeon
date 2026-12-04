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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.sprites.HerculesSprite;
import com.watabou.utils.Random;

public class Hercules extends Mob {

	private static final int KNOCKBACK_DISTANCE = 2;

	{
		spriteClass = HerculesSprite.class;

		HP = HT = 80;
		defenseSkill = 12;

		EXP = 9;
		maxLvl = 17;

		lootChance = 0.2f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	//동굴의 DM-200과 같은 횟수를 셈
	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow( 1/3f, Dungeon.LimitedDrops.DM200_EQUIP.count );
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.DM200_EQUIP.count++;
		//드워프 도시의 확률표를 씀
		return Random.Int( 2 ) == 0 ? Generator.randomWeapon( 4, true ) : Generator.randomArmor( 4 );
	}

	protected int knockbackDistance() {
		return KNOCKBACK_DISTANCE;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );

		if (enemy.isAlive() && damage < enemy.HP) {
			Ballistica trajectory = new Ballistica( enemy.pos, enemy.pos + ( enemy.pos - pos ), Ballistica.MAGIC_BOLT );
			WandOfBlastWave.throwChar( enemy, trajectory, knockbackDistance(), false, true, this );
		}
		return damage;
	}
}

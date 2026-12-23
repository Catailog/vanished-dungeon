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
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.sprites.QuartzBolasSprite;
import com.watabou.utils.Random;

public class QuartzBolas extends Mob {

	{
		spriteClass = QuartzBolasSprite.class;

		HP = HT = 35;
		defenseSkill = 15;

		EXP = 8;
		maxLvl = 16;

		loot = Generator.Category.MISSILE;
		lootChance = 0.2f;

		properties.add(Property.INORGANIC);
	}

	private boolean throwing = false;

	@Override
	public int damageRoll() {
		return throwing ? Random.NormalIntRange( 6, 15 ) : Random.NormalIntRange( 5, 10 );
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		throwing = enemy != null && throwsAt( enemy.pos );
		try {
			return super.attack( enemy, dmgMulti, dmgBonus, accMulti );
		} finally {
			throwing = false;
		}
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow( 1/3f, Dungeon.LimitedDrops.BOLAS_WEP.count );
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.BOLAS_WEP.count++;
		return super.createLoot();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || bolasReaches( enemy.pos );
	}

	private boolean bolasReaches( int cell ) {
		return new Ballistica( pos, cell, Ballistica.PROJECTILE ).collisionPos == cell;
	}

	//붙어 있거나 길이 막혔으면 던지지 않고 그 자리에서 친다
	public boolean throwsAt( int cell ) {
		return !Dungeon.level.adjacent( pos, cell ) && bolasReaches( cell );
	}
}

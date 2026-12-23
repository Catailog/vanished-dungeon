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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.sprites.DrunkDwarfSprite;
import dev.catailog.vanisheddungeon.sprites.TankardSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class DrunkDwarf extends Mob {

	{
		spriteClass = DrunkDwarfSprite.class;

		HP = HT = 65;
		defenseSkill = 18;

		EXP = 12;
		maxLvl = 22;

		loot = Generator.Category.POTION;
		lootChance = 0.25f;
	}

	private boolean throwing = false;

	@Override
	public int damageRoll() {
		return throwing ? Random.NormalIntRange( 13, 19 ) : Random.NormalIntRange( 18, 26 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	private boolean tankardReaches( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || tankardReaches( enemy );
	}

	@Override
	protected boolean doAttack( final Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos ) || !tankardReaches( enemy )) {
			return super.doAttack( enemy );
		}

		spend( attackDelay() );
		Invisibility.dispel( this );

		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos, () -> {
				Sample.INSTANCE.play( Assets.Sounds.MISS, 0.6f, 0.6f, 1.5f );
				TankardSprite.fromChar( sprite.parent, sprite, enemy.pos, () -> {
					hitWithTankard( enemy );
					next();
				} );
			} );
			return false;
		}
		hitWithTankard( enemy );
		return true;
	}

	private void hitWithTankard( Char enemy ) {
		if (!enemy.isAlive()) return;
		throwing = true;
		attack( enemy );
		throwing = false;
	}
}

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

import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Dread;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.buffs.Terror;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.SearchlightSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Searchlight extends Mob {

	private static final float PLANT_TIME = 1f;
	private static final float TIME_TO_BEAM = 1f;

	{
		spriteClass = SearchlightSprite.class;

		HP = HT = 20;
		defenseSkill = 8;

		EXP = 6;
		maxLvl = 13;

		loot = Generator.Category.SCROLL;
		lootChance = 0.25f;

		properties.add(Property.INORGANIC);

		HUNTING = new Hunting();
	}

	//다리를 바닥에 꽂고 서 있는지. 꽂힌 동안에는 빛줄기만 쏘고 움직이지 못함
	public boolean planted = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 6 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 11;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	@Override
	protected boolean act() {
		//쫓는 중이 아니면(헤매기, 겁먹음 등) 움직여야 하므로 먼저 다리를 뽑음
		if (planted && paralysed <= 0
				&& (state != HUNTING || buff( Terror.class ) != null || buff( Dread.class ) != null)) {
			return unplant();
		}
		return super.act();
	}

	@Override
	protected boolean getCloser( int target ) {
		return !planted && super.getCloser( target );
	}

	@Override
	protected boolean getFurther( int target ) {
		return !planted && super.getFurther( target );
	}

	private boolean plant() {
		planted = true;
		spend( PLANT_TIME );
		if (sprite instanceof SearchlightSprite) {
			((SearchlightSprite) sprite).plant();
		}
		return true;
	}

	private boolean unplant() {
		planted = false;
		spend( PLANT_TIME );
		if (sprite instanceof SearchlightSprite) {
			((SearchlightSprite) sprite).unplant();
		}
		return true;
	}

	private boolean beamReaches( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	//저항이 근접 공격과 빛줄기를 구분하게 하려고 씀
	public static class LightBeam {}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (!planted) {
			return super.doAttack( enemy );
		}

		spend( TIME_TO_BEAM );
		Invisibility.dispel( this );

		if (hit( this, enemy, true )) {
			int dmg = Random.NormalIntRange( 3, 10 );
			dmg = Math.round( dmg * AscensionChallenge.statModifier( this ) );
			enemy.damage( dmg, new LightBeam() );

			if (enemy.sprite.visible) {
				enemy.sprite.flash();
			}

			if (enemy == Dungeon.hero && !enemy.isAlive()) {
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "beam_kill" ) );
			}
		} else {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}

		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos, this::next );
			return false;
		} else {
			return true;
		}
	}

	private static final String PLANTED = "planted";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PLANTED, planted );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		planted = bundle.getBoolean( PLANTED );
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && !isCharmedBy( enemy )) {
				enemySeen = true;
				target = enemy.pos;
				boolean adjacent = Dungeon.level.adjacent( pos, enemy.pos );

				if (planted) {
					//바로 옆에서는 빛줄기를 쏘지 않고, 다리를 뽑아야 걷어찰 수 있음
					if (adjacent || !beamReaches( enemy )) {
						return unplant();
					}
					return doAttack( enemy );
				}

				if (!adjacent && beamReaches( enemy )) {
					return plant();
				}
			} else if (planted) {
				enemySeen = enemyInFOV;
				return unplant();
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}
}

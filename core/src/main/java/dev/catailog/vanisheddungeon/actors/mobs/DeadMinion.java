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
import dev.catailog.vanisheddungeon.actors.buffs.DeadWrath;
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.NPC;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.sprites.DeadMinionSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class DeadMinion extends NPC {

	public static final float LIFETIME = 150f;

	{
		spriteClass = DeadMinionSprite.class;

		alignment = Alignment.ALLY;
		state = HUNTING;

		actPriority = MOB_PRIO + 1;

		HP = HT = 12;
		defenseSkill = 4;

		properties.add( Property.UNDEAD );
		properties.add( Property.INORGANIC );

		immunities.add( AllyBuff.class );
	}

	public int level = 0;
	public int temper = 0;
	public int summonCost = 0;
	public float lifetime = LIFETIME;
	protected boolean faded = false;
	private boolean reportedGone = false;

	public void setup( BookOfTheDead book, Hero hero, int cost ) {
		level = book.level();
		temper = book.temper;
		summonCost = cost;
		lifetime = LIFETIME;
		applyStats( book );
		HP = HT;
	}

	public void refreshStats( BookOfTheDead book ) {
		float share = HP / (float)HT;
		temper = book.temper;
		applyStats( book );
		HP = Math.min( HT, Math.max( 1, Math.round( HT * share ) ) );
	}

	protected void applyStats( BookOfTheDead book ) {
		HT = 12 + 4 * level + 4 * temper;
		defenseSkill = 4 + level;
	}

	protected int minDamage() {
		return 1 + level / 2 + temper / 2;
	}

	protected int maxDamage() {
		return 4 + level + temper;
	}

	public boolean isAbomination() {
		return false;
	}

	@Override
	protected boolean act() {
		lifetime -= 1f;
		if (lifetime <= 0) {
			fade();
			return true;
		}
		return super.act();
	}

	public void fade() {
		faded = true;
		die( null );
	}

	@Override
	public void die( Object cause ) {
		//치명 피해는 여기 올 때 이미 체력이 0이라서, 살아 있다고 첫 호출이라 볼 수 없음
		//이미 한 처리는 따로 기억해 둠
		if (!reportedGone) {
			reportedGone = true;
			GravekeeperTalents.onMinionGone( this, !faded );
		}
		super.die( cause );
	}

	@Override
	public int damageRoll() {
		int damage = Random.NormalIntRange( minDamage(), maxDamage() );
		if (enemy != null) {
			damage = Math.round( damage * GravekeeperTalents.flankingBonus( enemy ) );
		}
		if (Dungeon.hero != null && Dungeon.hero.buff( DeadWrath.class ) != null) {
			damage += DeadWrath.BONUS;
		}
		return damage;
	}

	@Override
	public int attackSkill( Char target ) {
		return 8 + level;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, level / 3 );
	}

	private static final String LEVEL = "level";
	private static final String TEMPER = "temper";
	private static final String SUMMON_COST = "summon_cost";
	private static final String LIFETIME_LEFT = "lifetime";
	private static final String FADED = "faded";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVEL, level );
		bundle.put( TEMPER, temper );
		bundle.put( SUMMON_COST, summonCost );
		bundle.put( LIFETIME_LEFT, lifetime );
		bundle.put( FADED, faded );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		level = bundle.getInt( LEVEL );
		temper = bundle.getInt( TEMPER );
		summonCost = bundle.getInt( SUMMON_COST );
		lifetime = bundle.getFloat( LIFETIME_LEFT );
		faded = bundle.getBoolean( FADED );
	}
}

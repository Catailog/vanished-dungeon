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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.HasAttacker;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class WanderingSoulMark extends Buff implements HasAttacker, Buff.MagicBuff, Buff.DOTbuff {

	public static final int TURNS = 6;

	@Override
	public Char attacker() {
		return Dungeon.hero;
	}

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public int left = TURNS;

	//넋은 층에 하나뿐이라 새로 붙이면 다른 적에게 있던 것은 떨어진다
	public static void haunt( Char enemy ) {
		WanderingSoulMark mark = Buff.affect( enemy, WanderingSoulMark.class );
		if (!mark.attached()) return;
		mark.left = TURNS;
		if (Dungeon.level != null) {
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (mob != enemy) Buff.detach( mob, WanderingSoulMark.class );
			}
		}
		if (enemy.sprite != null && Dungeon.level.heroFOV[enemy.pos]) {
			enemy.sprite.emitter().burst( ShadowParticle.UP, 5 );
		}
	}

	//붙은 적이 죽기 직전에 부른다
	public static void onHostDied( Char host ) {
		WanderingSoulMark mark = host.buff( WanderingSoulMark.class );
		if (mark == null) return;
		mark.detach();
		Char next = GravekeeperTalents.nearestVisibleEnemy( host );
		if (next != null) haunt( next );
	}

	@Override
	public boolean act() {
		if (target.isAlive()) {
			int damage = GravekeeperTalents.wanderingSoulDamage();
			if (damage > 0) target.damage( damage, this );
			//이 피해로 죽었으면 onHostDied가 이미 떼고 옮겼다
			if (!target.isAlive() || target.buff( WanderingSoulMark.class ) != this) return true;
		}
		left--;
		if (left <= 0 || !target.isAlive()) {
			detach();
		} else {
			spend( TICK );
		}
		return true;
	}

	@Override
	public int totalIncomingDMG() {
		return left * GravekeeperTalents.wanderingSoulDamage();
	}

	@Override
	public int icon() {
		return BuffIndicator.MARK;
	}

	@Override
	public int talentIcon() {
		return Talent.WANDERING_SOUL.icon();
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( left );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (TURNS - left) / (float)TURNS );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", GravekeeperTalents.wanderingSoulDamage(), left );
	}

	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getInt( LEFT );
	}
}

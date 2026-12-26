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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.effects.Restraint;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class Roots extends FlavourBuff {

	public static final float DURATION = 5f;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}
	
	private Restraint by = Restraint.ROOTS;
	//몸을 지나는 운명의 실의 줄. 감긴 그림의 색을 정함
	private int strands = 0;

	//속박되었으면 참
	public static boolean prolong( Char target, Restraint by, float duration ) {
		if (!hold( target, by )) return false;
		float before = target.buff( Roots.class ).cooldown();
		prolong( target, Roots.class, duration ).takeOver( by, before );
		return true;
	}

	public static void affect( Char target, Restraint by, float duration ) {
		if (!hold( target, by )) return;
		float before = target.buff( Roots.class ).cooldown();
		affect( target, Roots.class, duration ).takeOver( by, before );
	}

	public static void strands( Char target, int lines ) {
		Roots roots = target.buff( Roots.class );
		if (roots == null || roots.strands == lines) return;
		roots.strands = lines;
		if (target.sprite != null) roots.fx( true );
	}

	public static boolean heldBy( Char target, Restraint by ) {
		Roots roots = target.buff( Roots.class );
		return roots != null && roots.by == by;
	}

	private static boolean hold( Char target, Restraint by ) {
		if (target.buff( Roots.class ) != null) return true;
		Roots roots = new Roots();
		roots.by = by;
		return roots.attachTo( target );
	}

	//여러 속박이 겹치면 더 오래 묶는 쪽의 그림을 보임
	private void takeOver( Restraint by, float before ) {
		if (by == this.by || cooldown() <= before) return;
		this.by = by;
		if (target.sprite != null) fx( true );
	}

	@Override
	public boolean attachTo( Char target ) {
		if (!target.flying && super.attachTo( target )) {
			target.rooted = true;
			return true;
		} else {
			return false;
		}
	}
	
	@Override
	public void detach() {
		target.rooted = false;
		super.detach();
	}
	
	@Override
	public void fx( boolean on ) {
		if (on) target.sprite.restrain( by, strands );
		else    target.sprite.release();
	}

	private static final String BY = "by";
	private static final String STRANDS = "strands";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BY, by );
		bundle.put( STRANDS, strands );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( BY )) by = bundle.getEnum( BY, Restraint.class );
		strands = bundle.getInt( STRANDS );
	}

	@Override
	public int icon() {
		return BuffIndicator.ROOTS;
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}
}

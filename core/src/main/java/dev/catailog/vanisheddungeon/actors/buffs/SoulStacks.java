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

import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;

//영혼 적립: 책이 가진 영혼 스택을 화면에 보여 줌.
//자기 값은 없고 책에서 읽어 오며, 버프가 없어져도 책이 값을 유지함
public class SoulStacks extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private BookOfTheDead book() {
		return target instanceof Hero ? GravekeeperTalents.book( (Hero) target ) : null;
	}

	@Override
	public boolean act() {
		if (!(target instanceof Hero) || !((Hero) target).hasTalent( Talent.SOUL_CLOAKING )) {
			detach();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return book() == null ? BuffIndicator.NONE : BuffIndicator.UPGRADE;
	}

	@Override
	public int talentIcon() {
		return Talent.SOUL_CLOAKING.icon();
	}

	@Override
	public String iconTextDisplay() {
		BookOfTheDead book = book();
		return book == null ? "0" : Integer.toString( book.cloak );
	}

	@Override
	public String desc() {
		BookOfTheDead book = book();
		if (book == null) return "";
		int step = GravekeeperTalents.cloakStep();
		int limit = GravekeeperTalents.cloakLimit();
		return Messages.get( this, "desc", book.cloak, GravekeeperTalents.cloakCapBonus( book ),
				step - book.cloak % step, limit );
	}
}

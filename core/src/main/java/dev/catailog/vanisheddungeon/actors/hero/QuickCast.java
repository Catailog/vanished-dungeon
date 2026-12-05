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

import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbility;
import dev.catailog.vanisheddungeon.actors.hero.gravekeeper.BookSpell;
import com.watabou.utils.Reflection;

public interface QuickCast {

	String name();

	String desc();

	//배경이 있는 아이콘 번호(HeroIcon). 창, 단추, 퀵슬롯에는 SPELL_ACTION_OFFSET 뒤 칸의 배경 없는 그림이 나온다
	int quickIcon();

	boolean ready( Hero hero );

	void quickCast( Hero hero );

	//저장된 클래스로 다시 찾는다. 망자의 서 주문은 하나뿐인 INSTANCE를 돌려준다
	static QuickCast find( Class<?> cls ) {
		if (cls == null) return null;
		for (BookSpell spell : BookSpell.getAllSpells()) {
			if (spell.getClass() == cls) return spell;
		}
		if (ClassAbility.class.isAssignableFrom( cls )) {
			return (QuickCast) Reflection.newInstance( cls );
		}
		return null;
	}

	static boolean same( QuickCast a, QuickCast b ) {
		return a != null && b != null && a.getClass() == b.getClass();
	}
}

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

import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbility;
import dev.catailog.vanisheddungeon.actors.hero.gravekeeper.BookSpell;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import com.watabou.utils.Reflection;

public interface QuickCast {

	String name();

	String desc();

	//배경이 있는 아이콘 번호(HeroIcon). 창, 단추, 퀵슬롯에는 SPELL_ACTION_OFFSET 뒤 칸의 배경 없는 그림이 나온다
	int quickIcon();

	boolean ready( Hero hero );

	//마법 막대처럼 칸을 골라 쓰는 것. 퀵슬롯에 두면 마지막 표적을 자동으로 겨눈다
	default boolean aims() {
		return false;
	}

	void quickCast( Hero hero );

	//지금 누르면 나가는 것. 상황에 따라 다른 주문으로 바뀌는 주문만 다시 정하고, 등록과 저장은 늘 원래 주문으로 한다
	default QuickCast current( Hero hero ) {
		return this;
	}

	//주문 창, 퀵슬롯, 빠른 주문 단추의 왼쪽 위에 보이는 글. 남은 대기 턴이나 "쓴 횟수/최대 횟수". 없으면 null
	default String badge( Hero hero ) {
		return null;
	}

	//HUD의 대기 아이콘과 같은 숫자를 보인다
	static String turnsBadge( FlavourBuff cooldown ) {
		return cooldown == null || cooldown.cooldown() <= 0 ? null : cooldown.iconTextDisplay();
	}

	static String countBadge( int used, int cap ) {
		return cap > 0 ? used + "/" + cap : null;
	}

	static String cannotText( QuickCast cast ) {
		return Messages.get( QuickCast.class, "cannot", cast.name() );
	}

	//탈바꿈의 주문서로 특성을 바꾸면 퀵슬롯에 그 주문, 능력이 남는다
	static String noTalentText( QuickCast cast, Talent talent ) {
		String title = talent.title();
		return title.equals( cast.name() )
				? Messages.get( QuickCast.class, "no_talent", title )
				: Messages.get( QuickCast.class, "no_talent_for", title, cast.name() );
	}

	//가방에 없으면 버린 것이고, 남아 있는데 못 찾았으면 배낭을 잃은 동안 맡겨진 것이다
	static String missingToolText( Hero hero, Class<? extends Item> tool, String needText ) {
		for (Item item : hero.belongings) {
			if (tool.isInstance( item )) return Messages.get( QuickSlotButton.class, "lost_item" );
		}
		return needText;
	}

	static String needToolText( QuickCast cast, String toolName ) {
		return Messages.get( QuickCast.class, "need_tool", toolName, cast.name() );
	}

	static String notReadyText( QuickCast cast, float turns ) {
		return Messages.get( QuickCast.class, "not_ready", cast.name(), Messages.decimalFormat( "#.##", turns ) );
	}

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

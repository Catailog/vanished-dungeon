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
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbilities;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbility;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class AbilityCooldown extends FlavourBuff implements LockedFloor.Held {

	private String key = "";
	private String abilityName = "";
	private float total = 1f;

	private static final int UNKNOWN_ICON = -2;
	private int abilityIcon = UNKNOWN_ICON;
	private boolean gains = false;

	public static AbilityCooldown of( Char hero, ClassAbility ability ) {
		String key = ability.getClass().getName();
		for (AbilityCooldown cd : hero.buffs( AbilityCooldown.class )) {
			if (cd.key.equals( key )) return cd;
		}
		return null;
	}

	public static void start( Char hero, ClassAbility ability, float turns ) {
		AbilityCooldown old = of( hero, ability );
		if (old != null) old.detach();
		AbilityCooldown cd = new AbilityCooldown();
		cd.key = ability.getClass().getName();
		cd.abilityName = ability.name();
		cd.abilityIcon = ability.icon();
		cd.total = turns;
		cd.gains = ability.gains();
		if (cd.attachTo( hero )) cd.spend( turns );
	}

	@Override
	public void holdTurn() {
		if (gains) spend( TICK );
	}

	@Override
	public String name() {
		return Messages.get( this, "name", abilityName );
	}

	//퀵슬롯에 올린 능력 칸이 대기가 끝나는 순간 다시 밝아지도록
	@Override
	public void detach() {
		super.detach();
		Item.updateQuickslot();
	}

	@Override
	public int icon() {
		return BuffIndicator.TIME;
	}

	@Override
	public int talentIcon() {
		if (abilityIcon == UNKNOWN_ICON && target instanceof Hero) {
			abilityIcon = -1;
			for (ClassAbility ability : ClassAbilities.of( (Hero) target )) {
				if (ability.getClass().getName().equals( key )) {
					abilityIcon = ability.icon();
					break;
				}
			}
		}
		return abilityIcon;
	}

	@Override
	public int heroIcon() {
		if (talentIcon() >= 0 || !(target instanceof Hero)) return -1;
		for (ClassAbility ability : ClassAbilities.of( (Hero) target )) {
			if (ability.getClass().getName().equals( key )) {
				//배경이 있어야 다른 버프 아이콘과 나란히 섰을 때 바닥 무늬와 섞이지 않는다
				return ability.heroIcon() < 0 || ability.heroIcon() >= HeroIcon.BLANK ? -1 : ability.heroIcon();
			}
		}
		return -1;
	}

	@Override
	public boolean greyTalentIcon() {
		return true;
	}

	@Override
	public void tintIcon( Image icon ) {
		if (talentIcon() < 0) icon.hardlight( 0.5f, 0.5f, 0.8f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, visualcooldown() / total );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", abilityName, dispTurns() );
	}

	private static final String KEY = "key";
	private static final String NAME = "ability_name";
	private static final String TOTAL = "total";
	private static final String GAINS = "gains";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KEY, key );
		bundle.put( NAME, abilityName );
		bundle.put( TOTAL, total );
		bundle.put( GAINS, gains );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		key = bundle.getString( KEY );
		abilityName = bundle.getString( NAME );
		total = bundle.getFloat( TOTAL );
		gains = bundle.getBoolean( GAINS );
	}
}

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

import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

//싸움의 조건이 풀릴 때까지 무적인 보스의 표시. 무적 자체는 보스의 isInvulnerable()이 정한다. 턴이 정해진 무적은 Invulnerability
public class Warded extends Buff {

	//Mob.untouchable()에 맞춰 저절로 붙은 것. 보스가 직접 붙인 것은 보스가 뗀다
	public boolean followsRule = false;

	private static final String FOLLOWS_RULE = "follows_rule";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FOLLOWS_RULE, followsRule );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		followsRule = bundle.getBoolean( FOLLOWS_RULE );
	}

	@Override
	public int icon() {
		return BuffIndicator.ANKH;
	}

	@Override
	public void fx( boolean on ) {
		if (on) target.sprite.add( CharSprite.State.SHIELDED );
		else target.sprite.remove( CharSprite.State.SHIELDED );
	}
}

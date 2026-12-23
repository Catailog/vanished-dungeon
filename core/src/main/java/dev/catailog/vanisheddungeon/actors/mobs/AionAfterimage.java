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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.sprites.AionAfterimageSprite;

public class AionAfterimage extends Mob {

	{
		spriteClass = AionAfterimageSprite.class;

		HP = HT = 1;
		EXP = 0;
		defenseSkill = 0;

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.INORGANIC );
	}

	//자취를 따라 한 칸 이동. Char.move는 위치만 바꾸므로 스프라이트도 따로 옮겨야 함
	void follow( int to ) {
		int from = pos;
		move( to );
		moveSprite( from, to );
	}

	void vanish() {
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	//아이온이 일으킨 피해와 가스나 불처럼 일으킨 이가 없는 피해만 영웅에게 넘어간다
	private static boolean passesOn( Object attacker ) {
		return attacker instanceof Aion || !(attacker instanceof Char);
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (src instanceof Aion) {
			if (sprite != null) sprite.flash();
			Aion.onAfterimageStruck( dmg, (Aion) src );
		} else if (!(src instanceof Item) && passesOn( attackerOf( src ) )) {
			if (sprite != null) sprite.flash();
			Hero hero = Dungeon.hero;
			hero.damage( dmg, src );
			//피해를 준 쪽은 영웅이 아니라 잔상을 맞혔다고 알기 때문에 여기서 판을 끝냄
			if (!hero.isAlive() && !(src instanceof Hero.Doom)) Dungeon.fail( src );
		}
	}

	@Override
	public boolean heroShouldInteract() {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		return false;
	}

	@Override
	protected boolean act() {
		//끝난 시전의 잔재. 세이브를 불러온 뒤 같은 때 생김
		if (!Aion.afterimagesWanted()) {
			vanish();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public boolean interruptsHero() {
		return false;
	}

	@Override
	public boolean add( Buff buff ) {
		return buff instanceof Buff.DOTbuff && super.add( buff );
	}
}

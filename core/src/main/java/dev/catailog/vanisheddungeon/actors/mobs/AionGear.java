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
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.sprites.AionGearSprite;
import dev.catailog.vanisheddungeon.sprites.CharSprite;

public class AionGear extends Mob {

	{
		spriteClass = AionGearSprite.class;

		HP = HT = 1;
		EXP = 0;
		defenseSkill = 0;

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.OBJECT );
		properties.add( Property.UNAFFECTED );
	}

	//저장 안 함. 불러온 세이브에는 진행 중인 시전이 없어서 태엽이 전부 멈춰 있음
	private boolean spinning = false;

	void spin( boolean on ) {
		spinning = on;
		if (sprite != null) ((AionGearSprite) sprite).spin( on );
	}

	//정보창에는 새 스프라이트가 뜨는데, 태엽이 돌고 있으면 이것도 돌고 있어야 함
	@Override
	public CharSprite sprite() {
		CharSprite copy = super.sprite();
		if (spinning) ((AionGearSprite) copy).spin( true );
		return copy;
	}

	void vanish() {
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero || !spinning) return true;
		((Hero) c).operateDevice( pos, this::stop );
		return false;
	}

	private void stop() {
		if (spinning) Aion.onGearStopped( this );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return !spinning || super.isInvulnerable( effect );
	}

	@Override
	public void damage( int dmg, Object src ) {
		stop();
	}

	@Override
	protected boolean act() {
		spend( TICK );
		return true;
	}

	@Override
	public boolean interruptsHero() {
		return false;
	}
}

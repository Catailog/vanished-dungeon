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

package dev.catailog.vanisheddungeon.actors.mobs.npcs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.sprites.ArenaDoorkeeperSprite;
import com.watabou.utils.Bundle;

//열린 경기장 입구 칸에 문 대신 서서 길을 막고, 말을 걸면 그 경기장에 들여보낸다
public class ArenaDoorkeeper extends NPC {

	{
		spriteClass = ArenaDoorkeeperSprite.class;

		properties.add( Property.IMMOVABLE );
	}

	public int arena = -1;

	@Override
	public boolean holdsGround() {
		return true;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, c.pos );
		if (c != Dungeon.hero || !(Dungeon.level instanceof ColosseumLevel)) return true;

		((ArenaDoorkeeperSprite) sprite).talk();
		((ColosseumLevel) Dungeon.level).talkToDoorkeeper( this );
		return true;
	}

	public void leave() {
		destroy();
		if (sprite != null) sprite.die();
	}

	private static final String ARENA = "arena";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ARENA, arena );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		arena = bundle.getInt( ARENA );
	}
}

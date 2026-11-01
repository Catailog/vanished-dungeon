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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Inferno;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.StillGolemSprite;

public class ScorchedStillGolem extends StillGolem {

	//골렘 칸에서 상하좌우 한 칸까지 한 번 퍼지고 사라지는 양. 몬스터가 뿌린 가스는 다음 턴 영웅이 움직인 뒤에
	//퍼지므로, 공격받고 바로 물러나면 닿지 않음
	private static final int GAS_VOLUME = 10;

	{
		spriteClass = StillGolemSprite.Scorched.class;

	}

	@Override
	protected void onSteamHit( Char enemy ) {
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		boolean hit = super.attack( enemy, dmgMulti, dmgBonus, accMulti );
		GameScene.add( Blob.seed( pos, GAS_VOLUME, Inferno.class ) );
		return hit;
	}
}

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

package dev.catailog.vanisheddungeon.levels.traps;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.effects.Wound;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.Bundle;

//시노비가 거합으로 지나간 자리에 흩뿌리는 마름쇠. 처음부터 보이고, 한 번 밟으면 꺼진 함정 자국 없이 사라짐
public class CaltropTrap extends Trap {

	//뿌리기 전 그 칸의 지형. 3페이즈 바닥은 일반 바닥과 숯 자국이 섞여 있음
	public int ground = Terrain.EMPTY;

	{
		dangerLevel = 1;
		color = GREY;
		shape = WAVES;

		canBeHidden = false;
		canBeSearched = false;
	}

	@Override
	public void activate() {

		Char c = Actor.findChar( pos );

		if (c != null && !c.flying && !(c instanceof Shinobi) && !(c instanceof Shinobi.Decoy)) {
			int damage = Math.max( 1, 3 + scalingDepth() / 4 - c.drRoll() / 2 );
			Buff.affect( c, Bleeding.class ).set( damage );
			Buff.prolong( c, Cripple.class, Cripple.DURATION / 2f );
			Wound.hit( c );
		} else {
			Wound.hit( pos );
		}

	}

	@Override
	public void disarm() {
		active = false;
		Dungeon.level.traps.remove( pos );
		Level.set( pos, ground );
		GameScene.updateMap( pos );
	}

	private static final String GROUND = "ground";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GROUND, ground );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( GROUND )) ground = bundle.getInt( GROUND );
	}
}

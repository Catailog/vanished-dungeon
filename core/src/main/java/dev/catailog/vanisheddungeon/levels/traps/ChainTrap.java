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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.ChainSnare;
import dev.catailog.vanisheddungeon.actors.blobs.ScatteredTurns;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.effects.Restraint;
import com.watabou.noosa.audio.Sample;

//악마 검투사가 모래 위에 깔아 두는 사슬
public class ChainTrap extends ScatteredTrap {

	public static final int TURNS = 30;
	private static final float HOLD = 2f;

	@Override
	public Class<? extends ScatteredTurns> turns() {
		return ChainSnare.class;
	}

	@Override
	protected boolean spares( Char ch ) {
		return ch.isImmune( ChainSnare.class );
	}

	@Override
	public void activate() {
		Char c = Actor.findChar( pos );
		if (c != null && !c.flying && !passes( c )) Roots.prolong( c, Restraint.CHAIN, HOLD );
		if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play( Assets.Sounds.CHAINS );
	}
}

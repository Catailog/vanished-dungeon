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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.DecoyMist;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;

public class Decoy extends MirrorImage {

	//이 미끼를 낸 병의 안개. 그 안개를 벗어나면 사라진다
	public int cloud;

	@Override
	public void duplicate( Hero hero ) {
		super.duplicate( hero );
		Buff.detach( this, MirrorInvis.class );
	}

	@Override
	protected boolean act() {
		if (!DecoyMist.holds( this )) {
			die( null );
			return true;
		}
		return super.act();
	}

	@Override
	public int damageRoll() {
		return 0;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		return 0;
	}

	private static final String CLOUD = "cloud";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CLOUD, cloud );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		cloud = bundle.getInt( CLOUD );
	}
}

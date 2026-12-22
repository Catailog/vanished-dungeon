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

package dev.catailog.vanisheddungeon.items.bombs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.levels.DeadEndLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class BreachBomb extends Bomb {

	{
		image = ItemSpriteSheet.BREACH_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	public static boolean collapses( int cell ) {
		return canBreach() && Dungeon.level.collapsible( cell );
	}

	//낭떠러지 함정과 같은 조건: 아래층으로 떨어질 수 없는 층에서는 바닥이 무너지지 않는다
	public static boolean canBreach() {
		//막다른 층은 정상 층이 아니라 아래층이 없다
		return !(Dungeon.bossLevel() || Dungeon.depth > 25 || Dungeon.branch != 0 || Dungeon.level instanceof DeadEndLevel);
	}

	@Override
	public void explode( int cell ) {
		super.explode( cell );
		Level level = Dungeon.level;
		if (!canBreach()) {
			if (level.heroFOV[cell]) GLog.i( GLog.ITEM | GLog.DUNGEON, Messages.get( this, "no_pit" ) );
			return;
		}

		boolean collapsed = false;
		boolean held = false;
		boolean heroFell = false;
		for (int i : PathFinder.NEIGHBOURS9) {
			int c = cell + i;
			if (!level.insideMap( c ) || !level.hasGround( c )) continue;
			if (level.keepsTerrain( c )) {
				held = true;
				continue;
			}
			level.collapse( c );
			collapsed = true;

			Char ch = Actor.findChar( c );
			if (ch != null && Chasm.fallsIn( ch )) {
				if (ch == Dungeon.hero) {
					heroFell = true;
				} else {
					Chasm.mobFall( (Mob) ch );
				}
			}
		}
		if (collapsed) {
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			Dungeon.observe();
		}
		if (held && level.heroFOV[cell]) GLog.i( GLog.ITEM | GLog.DUNGEON, Messages.get( this, "held_pit" ) );

		if (heroFell) Chasm.heroFall( Dungeon.hero.pos );
	}

	@Override
	public int value() {
		return quantity * (20 + 30);
	}
}

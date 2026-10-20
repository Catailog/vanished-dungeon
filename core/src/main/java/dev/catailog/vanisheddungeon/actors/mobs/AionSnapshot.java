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
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.scenes.GameScene;

class AionSnapshot {

	private final int heroPos;
	private final int heroHp;
	private final int bossPos;
	private final int bossHp;

	AionSnapshot( Char hero, Char boss ) {
		heroPos = hero.pos;
		heroHp = hero.HP;
		bossPos = boss.pos;
		bossHp = boss.HP;
	}

	private static void restore( Char ch, int pos, int hp ) {
		if (ch.pos != pos && ScrollOfTeleportation.canReach( ch, pos )) {
			ScrollOfTeleportation.appear( ch, pos );
			Dungeon.level.occupyCell( ch );
		}
		ch.HP = Math.max( 1, Math.min( ch.HT, hp ) );
	}

	void restore( Char hero, Char boss ) {
		restore( hero, heroPos, heroHp );
		restore( boss, bossPos, bossHp );
		Dungeon.observe();
		GameScene.updateFog();
	}
}

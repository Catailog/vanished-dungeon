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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Vertigo;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.mechanics.ShadowCaster;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Point;

public class FlashBomb extends Bomb {

	public static final int RADIUS = 4;
	public static final float BLIND = 10f;
	public static final float DAZE = 3f;

	{
		image = ItemSpriteSheet.FLASH_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	protected boolean[] effectArea( int cell ) {
		boolean[] lit = new boolean[Dungeon.level.length()];
		Point p = Dungeon.level.cellToPoint( cell );
		ShadowCaster.castShadow( p.x, p.y, Dungeon.level.width(), lit, Dungeon.level.losBlocking, RADIUS );
		return lit;
	}

	@Override
	public void explode( int cell ) {
		super.explode( cell );
		boolean[] lit = effectArea( cell );
		CellEmitter.center( cell ).burst( Speck.factory( Speck.LIGHT ), 12 );
		boolean heroHit = false;
		for (int i = 0; i < lit.length; i++) {
			Char ch = lit[i] ? Actor.findChar( i ) : null;
			if (ch == null || !ch.isAlive()) continue;
			Buff.prolong( ch, Blindness.class, BLIND );
			Buff.prolong( ch, Vertigo.class, DAZE );
			if (ch instanceof Mob && ((Mob) ch).state == ((Mob) ch).SLEEPING) {
				((Mob) ch).state = ((Mob) ch).WANDERING;
			}
			if (ch == Dungeon.hero) heroHit = true;
		}
		if (heroHit) {
			GameScene.flash( 0xFFFFFF );
			Dungeon.observe();
		}
	}

	@Override
	public int value() {
		return quantity * (20 + 30);
	}
}

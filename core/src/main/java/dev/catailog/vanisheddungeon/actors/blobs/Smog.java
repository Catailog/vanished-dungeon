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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;

public class Smog extends Blob {

	public static boolean hides( Char ch ) {
		if (ch == null || ch == Dungeon.hero || ch.alignment == Char.Alignment.ALLY) {
			return false;
		}
		if (Dungeon.level.distance( ch.pos, Dungeon.hero.pos ) <= 1) {
			return false;
		}
		Blob smog = Dungeon.level.blobs.get( Smog.class );
		return smog != null && smog.volume > 0 && smog.cur[ch.pos] > 0;
	}

	@Override
	public boolean act() {
		boolean result = super.act();
		//구름이 떠다녀서 아무도 안 움직여도 안에 선 대상이 바뀜
		GameScene.afterObserve();
		return result;
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.pour( Speck.factory( Speck.SMOG ), 0.1f );
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

}

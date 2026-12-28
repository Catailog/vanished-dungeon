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

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GhostMode;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;

public class Smog extends Blob {

	//연기 속에 서서 가려진 캐릭터. 바로 옆이면 가려지지 않는다
	public static boolean covers( Char ch ) {
		if (ch == null || ch == Dungeon.hero || ch.alignment == Char.Alignment.ALLY
				|| Dungeon.hero.isImmune( Smog.class ) || GhostMode.active()) {
			return false;
		}
		if (Dungeon.level.distance( ch.pos, Dungeon.hero.pos ) <= 1) {
			return false;
		}
		Blob smog = Dungeon.level.blobs.get( Smog.class );
		return smog != null && smog.volume > 0 && smog.cur[ch.pos] > 0;
	}

	//가려졌어도 심안 같은 효과로 느끼면 보인다(반투명하게 그려짐)
	public static boolean hides( Char ch ) {
		return covers( ch ) && !Dungeon.hero.sensesByMind( ch );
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
		GasPuffs.fill( emitter, this, GasPuffs.Gas.SMOG );
	}

	@Override
	public int cellIcon() {
		return CellIcon.SMOG;
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

}

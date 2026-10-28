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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.actors.mobs.ArmorCaptain;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.tweeners.PosTweener;

import java.util.ArrayList;

public class ArmorCaptainSprite extends EmptyArmorSprite {

	private static final int TINT = 0xE8B84A;

	public ArmorCaptainSprite() {
		super();
		hardlight( TINT );
	}

	@Override
	public void resetColor() {
		super.resetColor();
		hardlight( TINT );
	}

	private static final float PIECE_FLIGHT = 0.25f;

	private int scatterOrigin;
	private ArrayList<Integer> scatterCells;

	public void scatterAfterDying( int origin, ArrayList<Integer> cells ) {
		scatterOrigin = origin;
		scatterCells = cells;
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == die && scatterCells != null) {
			for (int cell : scatterCells) {
				if (!ArmorCaptain.Pieces.at( cell )) continue;
				MobSprite piece = GameScene.addCorpseBody( ArmorCaptainSprite.class, cell );
				if (piece != null) {
					piece.place( scatterOrigin );
					piece.parent.add( new PosTweener( piece, piece.worldToCamera( cell ), PIECE_FLIGHT ) );
				}
			}
			scatterCells = null;
		}
		super.onComplete( anim );
	}

	@Override
	protected boolean leavesBody() {
		return false;
	}

	@Override
	protected boolean bodyStays( int cell ) {
		return ArmorCaptain.Pieces.at( cell );
	}
}

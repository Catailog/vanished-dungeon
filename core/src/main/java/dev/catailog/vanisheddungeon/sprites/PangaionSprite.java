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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;

public class PangaionSprite extends MobSprite {

	public PangaionSprite() {
		super();

		texture( Assets.Sprites.PANGAION );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 1, true );
		idle.frames( frames, 0 );

		run = idle.clone();
		attack = idle.clone();
		die = idle.clone();

		play( idle );
	}

	//본체는 보이지 않는 구석에 있어, 피해와 "무적" 글은 캔 칸에 띄운다
	@Override
	public void showStatusWithIcon( int color, String text, int icon, Object... args ) {
		int cell = ch instanceof Pangaion ? ((Pangaion) ch).struckCell() : -1;
		if (cell == -1) {
			super.showStatusWithIcon( color, text, icon, args );
			return;
		}
		if (!Dungeon.level.heroFOV[cell]) return;
		if (args.length > 0) text = Messages.format( text, args );
		PointF at = DungeonTilemap.tileCenterToWorld( cell );
		FloatingText.show( at.x, at.y - DungeonTilemap.SIZE / 2f, cell, text, color, icon, true );
	}
}

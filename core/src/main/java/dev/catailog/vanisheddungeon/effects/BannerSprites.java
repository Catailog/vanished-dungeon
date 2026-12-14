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

package dev.catailog.vanisheddungeon.effects;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import com.watabou.noosa.Image;

public class BannerSprites {

	public enum  Type {
		TITLE_PORT,
		TITLE_LAND,
		TITLE_GLOW,
		BOSS_SLAIN,
		BOSS_SLAIN_SWORD,
		GAME_OVER,
		GAME_OVER_TOMB,
	}

	public static Image get( Type type ) {
		Image icon = new Image( Chrome.themed( Assets.Interfaces.BANNERS ) );
		switch (type) {
			case TITLE_PORT:
				icon.frame( icon.texture.uvRect( 0, 0, 128, 132 ) );
				break;
			case TITLE_LAND:
				icon.frame( icon.texture.uvRect( 129, 0, 257, 132 ) );
				break;
			case TITLE_GLOW:
				icon.frame( icon.texture.uvRect( 351, 0, 479, 132 ) );
				break;
			case BOSS_SLAIN:
				icon.frame( icon.texture.uvRect( 0, 155, 126, 179 ) );
				break;
			case BOSS_SLAIN_SWORD:
				icon.frame( icon.texture.uvRect( 130, 155, 149, 210 ) );
				break;
			case GAME_OVER:
				icon.frame( icon.texture.uvRect( 0, 180, 128, 203 ) );
				break;
			case GAME_OVER_TOMB:
				icon.frame( icon.texture.uvRect( 152, 155, 177, 182 ) );
				break;
		}
		return icon;
	}
}

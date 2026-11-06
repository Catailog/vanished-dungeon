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

package dev.catailog.vanisheddungeon.items.potions.brews;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Ward;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import dev.catailog.vanisheddungeon.items.potions.PotionOfPurity;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class WardingBrew extends Brew {

	public static final int WARD_RADIUS = 2;

	{
		image = ItemSpriteSheet.BREW_WARDING;
		icon = ItemSpriteSheet.Icons.BREW_WARDING;
	}

	@Override
	public void shatter( int cell ) {
		splash( cell );
		if (Dungeon.level.heroFOV[cell]) Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		boolean[] area = Bomb.reach( cell, BArray.not( Dungeon.level.solid, null ), WARD_RADIUS );
		for (int i = 0; i < area.length; i++) {
			if (area[i]) GameScene.add( Blob.seed( i, Ward.WARD_TURNS, Ward.class ) );
		}
	}

	public static class Recipe extends dev.catailog.vanisheddungeon.items.Recipe.SimpleRecipe {

		{
			inputs =  new Class[]{PotionOfPurity.class};
			inQuantity = new int[]{1};

			cost = Brew.COST;

			output = WardingBrew.class;
			outQuantity = 1;
		}

	}
}

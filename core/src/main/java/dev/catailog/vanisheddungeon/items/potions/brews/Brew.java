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
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public abstract class Brew extends Potion {
	
	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions( hero );
		actions.remove( AC_DRINK );
		return actions;
	}

	@Override
	public String defaultAction() {
		return AC_THROW;
	}
	
	@Override
	public void doThrow(Hero hero) {
		GameScene.selectCell(thrower);
	}
	
	@Override
	public abstract void shatter( int cell );

	public static final int GAS_PER_CELL = 120;
	public static final int COST = 8;

	protected void shatterGas( int cell, Class<? extends Blob> gas ) {
		splash( cell );
		if (Dungeon.level.heroFOV[cell]) {
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
			Sample.INSTANCE.play( Assets.Sounds.GAS );
		}

		for (Map.Entry<Integer, Integer> seed : gasSeeds( cell ).entrySet()){
			GameScene.add( Blob.seed( seed.getKey(), seed.getValue(), gas ) );
		}
	}

	//벽이라 가스를 못 놓은 칸의 몫은 가운데 칸에 더한다
	protected static LinkedHashMap<Integer, Integer> gasSeeds( int cell ) {
		LinkedHashMap<Integer, Integer> seeds = new LinkedHashMap<>();
		int centerVolume = GAS_PER_CELL;
		for (int i : PathFinder.NEIGHBOURS8){
			if (!Dungeon.level.solid[cell+i]){
				seeds.put( cell+i, GAS_PER_CELL );
			} else {
				centerVolume += GAS_PER_CELL;
			}
		}
		seeds.put( cell, centerVolume );
		return seeds;
	}
	
	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public int value() {
		return quantity * 60;
	}

	@Override
	public int energyVal() {
		return quantity * 12;
	}

}

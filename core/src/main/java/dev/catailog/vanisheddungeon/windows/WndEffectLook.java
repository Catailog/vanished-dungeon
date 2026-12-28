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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSpeck;
import dev.catailog.vanisheddungeon.extras.ExtrasSettings;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.TitleDungeonMap;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import dev.catailog.vanisheddungeon.ui.LevelView;

import java.util.ArrayList;
import java.util.Arrays;

//효과의 구버전과 신버전 가운데 하나를 고르는 창. 두 모습의 독가스를 나란히 보여 준다
public class WndEffectLook extends WndThumbPicker {

	private static final DungeonArea AREA = DungeonArea.SEWERS;
	private static final float CLASSIC_INTERVAL = 0.4f;

	public WndEffectLook( Runnable onChange ) {
		super( onChange );

		ArrayList<LookEntry> entries = new ArrayList<>();
		entries.add( new LookEntry( false ) );
		entries.add( new LookEntry( true ) );

		layoutGrid( Messages.get( this, "title" ), entries, null );
	}

	public static String name( boolean modern ) {
		return Messages.get( WndEffectLook.class, modern ? "new" : "old" );
	}

	//작은 지도 전체에 깔린 독가스
	public static Blob toxicGas( Level level ) {
		Blob gas = new ToxicGas();
		gas.cur = new int[level.length()];
		Arrays.fill( gas.cur, 1 );
		gas.volume = gas.cur.length;
		return gas;
	}

	private class LookEntry extends Entry {

		private final boolean modern;

		LookEntry( boolean modern ) {
			super( true, modern == ExtrasSettings.newEffects() );
			this.modern = modern;

			Level level = TitleDungeonMap.small( AREA.levelClass, AREA.depth, TitleDungeonMap.THUMB_COLS, TitleDungeonMap.THUMB_ROWS,
					floor -> Painter.fill( floor, 1, 1, TitleDungeonMap.THUMB_COLS, TitleDungeonMap.THUMB_ROWS, Terrain.EMPTY ) );
			LevelView map = map( level, AREA.depth );
			Blob gas = toxicGas( level );
			if (modern) {
				map.air().add( GasPuffs.sample( gas, level, GasPuffs.Gas.TOXIC ) );
			} else {
				BlobEmitter emitter = new BlobEmitter( gas );
				map.air().add( emitter );
				emitter.pour( ClassicSpeck.factory( ClassicSpeck.TOXIC ), CLASSIC_INTERVAL );
			}

			label( WndEffectLook.name( modern ) );
		}

		@Override
		protected void select() {
			ExtrasSettings.newEffects( modern );
		}
	}
}

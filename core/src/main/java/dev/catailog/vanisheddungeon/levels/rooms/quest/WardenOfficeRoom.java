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

package dev.catailog.vanisheddungeon.levels.rooms.quest;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.EmptyArmor;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLiquidFlame;
import dev.catailog.vanisheddungeon.items.quest.WardenKeys;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class WardenOfficeRoom extends SpecialRoom {

	private static final long GOLD_SALT = 7207L;

	@Override
	public int minWidth() { return 8; }
	public int maxWidth() { return 9; }
	public int minHeight() { return 8; }
	public int maxHeight() { return 9; }

	public void paint( Level level ) {

		Door entrance = entrance();
		entrance.set( Door.Type.BARRICADE );
		level.addItemToSpawn( new PotionOfLiquidFlame() );

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Painter.fill( level, left + 1, top + 1, width() - 2, 1, Terrain.BOOKSHELF );
		Painter.drawInside( level, this, entrance, 1, Terrain.EMPTY_SP );

		int deskCell = level.pointToCell( center() );
		Painter.set( level, deskCell, Terrain.PEDESTAL );
		level.drop( new WardenKeys(), deskCell );

		int guards = 1 + Random.Int( 2 );
		for (int i = 0; i < guards; i++) {
			EmptyArmor armor = new EmptyArmor();
			armor.pos = freeCell( level );
			level.mobs.add( armor );
		}

		ArrayList<Item> items = new ArrayList<>();
		items.add( new Gold() );
		if (Random.Float() <= 0.6f) items.add( Generator.random() );
		for (Item item : items) {
			level.drop( item, freeCell( level ) );
		}
	}

	//양을 층의 난수에서 뽑으면 뒤에 정하는 것이 모두 밀려 같은 시드의 층이 달라진다
	private static Item gold() {
		Random.pushGenerator( Dungeon.seedCurDepth() + GOLD_SALT );
			Item gold = new Gold().random();
		Random.popGenerator();
		return gold;
	}

	private int freeCell( Level level ) {
		int cell;
		do {
			cell = level.pointToCell( random( 2 ) );
		} while (level.map[cell] != Terrain.EMPTY_SP || level.findMob( cell ) != null || level.heaps.get( cell ) != null);
		return cell;
	}

	@Override
	public boolean keepsTerrain(){
		return true;
	}

}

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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;

public class GamblerDie extends Item {

	{
		image = ItemSpriteSheet.DIE;
		stackable = false;
		bones = false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		ClassTool tool = hero.belongings.getItem( ClassTool.class );
		if (tool == null) {
			GLog.w( Messages.get( this, "no_tool" ) );
			return false;
		}
		//가방에 들어가지 않고 바로 운명의 룬에 붙으므로 도감 등록을 여기서 한다
		Catalog.setSeen( getClass() );
		Statistics.itemTypesDiscovered.add( getClass() );
		tool.level( tool.level() + 1 );
		GLog.p( Messages.get( this, "rolled", tool.level() ) );
		hero.spendAndNext( pickupDelay() );
		updateQuickslot();
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return new PotionOfHealing().value();
	}
}

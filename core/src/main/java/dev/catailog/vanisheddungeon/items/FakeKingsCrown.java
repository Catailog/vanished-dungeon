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

import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.ImpShopkeeper;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.levels.ImpShopLevel;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ImpShopRoom;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class FakeKingsCrown extends Item {

	//Imp의 가격은 20층에서 아이템 가치의 5배(Shopkeeper.sellPrice() 참고)라서
	//왕관이 2500 금화가 됨
	private static final int VALUE = 100;
	private static final int IMP_MARKUP = 25;

	{
		image = ItemSpriteSheet.FAKE_KINGS_CROWN;

		unique = true;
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
		return VALUE - Legacy.Upgrade.SMINTHEUS_PRICE.value( Legacy.active( Legacy.Upgrade.SMINTHEUS_PRICE ) ) / IMP_MARKUP;
	}

	public static void stockImpShop() {
		if (Statistics.fakeCrownStocked || !(Dungeon.level instanceof ImpShopLevel)) return;
		ImpShopRoom shop = ((ImpShopLevel) Dungeon.level).impShop();
		if (shop == null) return;

		boolean impThere = false;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof ImpShopkeeper) {
				impThere = true;
				break;
			}
		}
		if (!impThere) return;

		if (shop.putUpForSale( Dungeon.level, new FakeKingsCrown() )) {
			Statistics.fakeCrownStocked = true;
		}
	}
}

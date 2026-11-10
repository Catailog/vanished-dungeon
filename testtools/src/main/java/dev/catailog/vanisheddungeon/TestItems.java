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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.CinderMask;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.KingsCrown;
import dev.catailog.vanisheddungeon.items.CoreFlameSuppressor;
import dev.catailog.vanisheddungeon.items.TengusMask;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.bags.MagicalHolster;
import dev.catailog.vanisheddungeon.items.bags.PotionBandolier;
import dev.catailog.vanisheddungeon.items.bags.ScrollHolder;
import dev.catailog.vanisheddungeon.items.armor.PlateArmor;
import dev.catailog.vanisheddungeon.items.bags.VelvetPouch;
import dev.catailog.vanisheddungeon.items.potions.brews.AquaBrew;
import dev.catailog.vanisheddungeon.items.rings.RingOfAccuracy;
import dev.catailog.vanisheddungeon.items.weapon.melee.debug.TenThousandBlade;
import com.watabou.utils.Reflection;

public final class TestItems {

	private TestItems(){}

	private static final int STACK = 99;

	public static void grant( Hero hero ) {
		Bag pack = hero.belongings.backpack;

		addBag( hero, new VelvetPouch() );
		addBag( hero, new ScrollHolder() );
		addBag( hero, new PotionBandolier() );
		addBag( hero, new MagicalHolster() );

		stackEach( pack, Generator.Category.POTION.classes );
		stackEach( pack, Generator.Category.SCROLL.classes );
		stackEach( pack, Generator.Category.SEED.classes );
		stackEach( pack, Generator.Category.STONE.classes );
		stackEach( pack, new Class<?>[]{ AquaBrew.class } );

		//최고 티어 무기와 갑옷, 둘 다 +99. ARMOR.classes는 일반 티어 1-5가 먼저 나오고
		//그다음 직업 전용 가보 갑옷 여섯 개(드롭 확률 0%, Generator.java 참고)가 옴.
		//배열 마지막이 아니라 PlateArmor가 일반 티어 5 갑옷
		Generator.Category[] wepTiers = Generator.wepTiers;
		singleGear( pack, wepTiers[wepTiers.length - 1].classes[0], 99 );

		singleGear( pack, PlateArmor.class, 99 );

		for (Class<?> wand : Generator.Category.WAND.classes) {
			singleGear( pack, wand, 0 );
		}

		singleGear( pack, RingOfAccuracy.class, 99 );

		singleGear( pack, TenThousandBlade.class, 0 );

		grantPromotionItems( hero );

		for (Generator.Category tier : Generator.misTiers) {
			Item m = make( tier.classes[0] );
			if (m != null) {
				m.quantity( STACK );
				m.collect( pack );
			}
		}
	}

	private static final Class<?>[] PROMOTION_ITEMS = {
			TengusMask.class, CinderMask.class, KingsCrown.class, CoreFlameSuppressor.class
	};

	public static void grantPromotionItems( Hero hero ) {
		for (Class<?> cls : PROMOTION_ITEMS) {
			if (hero.belongings.getItem( cls.asSubclass( Item.class ) ) == null) {
				singleGear( hero.belongings.backpack, cls, 0 );
			}
		}
	}

	private static void addBag( Hero hero, Bag bag ) {
		if (hero.belongings.getItem( bag.getClass() ) == null) {
			bag.collect( hero.belongings.backpack );
		}
	}

	private static void stackEach( Bag pack, Class<?>[] classes ) {
		for (Class<?> cls : classes) {
			Item item = make( cls );
			if (item != null) {
				item.quantity( STACK );
				item.collect( pack );
			}
		}
	}

	private static void singleGear( Bag pack, Class<?> cls, int level ) {
		Item item = make( cls );
		if (item != null) {
			if (level > 0) item.level( level );
			item.identify( false );
			item.collect( pack );
		}
	}

	private static Item make( Class<?> cls ) {
		Object o = Reflection.newInstance( cls );
		return o instanceof Item ? (Item) o : null;
	}
}

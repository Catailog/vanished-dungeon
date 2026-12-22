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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class ForgeOrb extends Item {

	public enum Element {
		EMBER, RIME;

		public boolean isAlternateBoss() {
			return (this == EMBER) == fireIsAlternateBoss;
		}

		public HeroMastery mastery( HeroMastery[] masteries ) {
			boolean firstSlot = (this == EMBER) == fireIsFirstMastery;
			return masteries[ firstSlot ? 0 : 1 ];
		}

		public String bossName() {
			return Messages.get( isAlternateBoss() ? CoreFlame.class : DwarfKing.class, "name" );
		}

		private String awakening( HeroMastery[] masteries ) {
			return Messages.titleCase( mastery( masteries ).title() );
		}

		public int glowColor() {
			return this == EMBER ? 0xFF6600 : 0x66CCFF;
		}
	}

	private static boolean fireIsAlternateBoss = true;

	private static boolean fireIsFirstMastery = true;

	public static void initForRun() {
		fireIsAlternateBoss = Random.Int( 2 ) == 0;
		fireIsFirstMastery = Random.Int( 2 ) == 0;
	}

	private static final String FIRE_IS_ALTERNATE_BOSS = "fire_is_blacksmith";
	private static final String FIRE_FIRST_MASTERY = "fire_first_mastery";

	public static void storeMappingInBundle( Bundle bundle ) {
		bundle.put( FIRE_IS_ALTERNATE_BOSS, fireIsAlternateBoss );
		bundle.put( FIRE_FIRST_MASTERY, fireIsFirstMastery );
	}

	public static void restoreMappingFromBundle( Bundle bundle ) {
		fireIsAlternateBoss = !bundle.contains( FIRE_IS_ALTERNATE_BOSS ) || bundle.getBoolean( FIRE_IS_ALTERNATE_BOSS );
		fireIsFirstMastery = !bundle.contains( FIRE_FIRST_MASTERY ) || bundle.getBoolean( FIRE_FIRST_MASTERY );
	}

	public Element element = null;

	{
		image = ItemSpriteSheet.FORGE_ORB;

		stackable = false;
		unique = true;
	}

	private int imageFor( Element e ) {
		if (e == Element.EMBER) return ItemSpriteSheet.FORGE_ORB_EMBER;
		if (e == Element.RIME)  return ItemSpriteSheet.FORGE_ORB_RIME;
		return ItemSpriteSheet.FORGE_ORB;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public void resolveSeeded() {
		element = dormantElement();
	}

	public static Element dormantElement() {
		return Element.EMBER.isAlternateBoss() == Dungeon.brewery() ? Element.EMBER : Element.RIME;
	}

	public void resolve( Element e ) {
		element = e;
		image = imageFor( e );
		updateQuickslot();
	}

	private String key() {
		return element == null ? "" : element.name().toLowerCase() + "_";
	}

	@Override
	public String name() {
		return Messages.get( this, key() + "name" );
	}

	@Override
	public String info() {
		HeroMastery[] masteries = Dungeon.hero == null ? null : Crown.masteriesFor( Crown.settledSubClass( Dungeon.hero ) );
		if (element != null) {
			if (masteries == null) return Messages.get( this, key() + "desc_unsettled", element.bossName() );
			return Messages.get( this, key() + "desc", element.bossName(), element.awakening( masteries ) );
		}
		String desc = Messages.get( this, "desc" );
		//메인 화면의 일지에서는 영웅 없이 열림
		if (Dungeon.hero == null) return desc + "\n\n" + Messages.get( this, "pairing_any" );
		if (masteries == null) return desc;
		return desc + "\n\n" + Messages.get( this, "pairing",
				Element.EMBER.bossName(), Element.EMBER.awakening( masteries ),
				Element.RIME.bossName(), Element.RIME.awakening( masteries ) );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return element == null ? null : new ItemSprite.Glowing( element.glowColor() );
	}

	private static final String ELEMENT = "element";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (element != null) bundle.put( ELEMENT, element.name() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( ELEMENT )) {
			element = Element.valueOf( bundle.getString( ELEMENT ) );
			image = imageFor( element );
		}
	}
}

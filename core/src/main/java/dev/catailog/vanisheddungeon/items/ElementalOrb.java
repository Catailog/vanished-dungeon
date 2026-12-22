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
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class ElementalOrb extends Item {

	public enum Element {
		EMBER, RIME;

		private HeroSubClass subClass( HeroClass cls ) {
			boolean firstSlot = (this == EMBER) == emberIsFirstSubclass;
			return cls.subClasses()[ firstSlot ? 0 : 1 ];
		}

		public boolean isShinobi() {
			return (this == EMBER) == emberIsShinobi;
		}

		//이 원소로 만나는 보스의 가면이 주는 각성. 각성은 원소가 아니라 보스에 묶여 있다
		public HeroSubClass bossSubClass( HeroClass cls ) {
			return maskSubClass( isShinobi(), cls );
		}

		public String bossName() {
			return Messages.get( isShinobi() ? Shinobi.class : Tengu.class, "name" );
		}

		private String awakening() {
			return Messages.titleCase( bossSubClass( Dungeon.hero.heroClass ).title() );
		}

		public int glowColor() {
			return this == EMBER ? 0xFF6600 : 0x66CCFF;
		}
	}

	//시노비의 가면은 EMBER 자리, 텐구의 가면은 RIME 자리의 각성을 준다
	public static HeroSubClass maskSubClass( boolean shinobi, HeroClass cls ) {
		return (shinobi ? Element.EMBER : Element.RIME).subClass( cls );
	}

	private static boolean emberIsFirstSubclass = true;

	private static boolean emberIsShinobi = true;

	//관저의 짝은 시노비, 감옥의 짝은 텐구
	public static Element dungeonBossElement() {
		return Element.EMBER.isShinobi() == Dungeon.wardenResidence() ? Element.EMBER : Element.RIME;
	}

	public static void initForRun() {
		emberIsFirstSubclass = Random.Int( 2 ) == 0;
		emberIsShinobi = Random.Int( 2 ) == 0;
	}

	private static final String EMBER_FIRST_SUBCLASS = "ember_first_subclass";
	private static final String EMBER_IS_SHINOBI = "ember_is_shinobi";

	public static void storeMappingInBundle( Bundle bundle ) {
		bundle.put( EMBER_FIRST_SUBCLASS, emberIsFirstSubclass );
		bundle.put( EMBER_IS_SHINOBI, emberIsShinobi );
	}

	public static void restoreMappingFromBundle( Bundle bundle ) {
		emberIsFirstSubclass = !bundle.contains( EMBER_FIRST_SUBCLASS ) || bundle.getBoolean( EMBER_FIRST_SUBCLASS );
		emberIsShinobi = !bundle.contains( EMBER_IS_SHINOBI ) || bundle.getBoolean( EMBER_IS_SHINOBI );
	}

	public Element element = null;

	{
		image = ItemSpriteSheet.ELEMENTAL_ORB;

		stackable = false;
		unique = true;
	}

	private int imageFor( Element e ) {
		if (e == Element.EMBER) return ItemSpriteSheet.ELEMENTAL_ORB_EMBER;
		if (e == Element.RIME)  return ItemSpriteSheet.ELEMENTAL_ORB_RIME;
		return ItemSpriteSheet.ELEMENTAL_ORB;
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
		element = dungeonBossElement();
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
		if (element == null) return Messages.get( this, "desc" ) + "\n\n" + pairing();
		return Messages.get( this, key() + "desc", element.bossName(), element.awakening() );
	}

	private String pairing() {
		//메인 화면의 일지에서는 영웅 없이 열림
		if (Dungeon.hero == null) return Messages.get( this, "pairing_any" );
		return Messages.get( this, "pairing",
				Element.EMBER.bossName(), Element.EMBER.awakening(),
				Element.RIME.bossName(), Element.RIME.awakening() );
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

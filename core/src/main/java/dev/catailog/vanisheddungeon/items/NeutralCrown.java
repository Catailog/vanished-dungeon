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
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;

public class NeutralCrown extends Item {

	{
		stackable = false;
		image = ItemSpriteSheet.CROWN;

		unique = true;
	}

	public ForgeOrb.Element element;

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public static void resolve( Hero hero, HeroSubClass way ) {
		if (way != HeroSubClass.EXECUTIONER && way != HeroSubClass.ERODED) return;

		NeutralCrown neutral = hero.belongings.getItem( NeutralCrown.class );
		if (neutral == null) return;

		Crown resolved = way == HeroSubClass.EXECUTIONER ? new ExecutionersCrown() : new ErodedCrown();
		resolved.resolvedMastery = neutral.element.mastery( resolved.masteries() );

		neutral.detachAll( hero.belongings.backpack );
		if (!resolved.collect( hero.belongings.backpack )) {
			Dungeon.level.drop( resolved, hero.pos ).sprite.drop();
		}
		GLog.p( Messages.get( NeutralCrown.class, "resolved" ) );
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (hero.subClass == HeroSubClass.EXECUTIONER || hero.subClass == HeroSubClass.ERODED) {
			Crown resolved = hero.subClass == HeroSubClass.EXECUTIONER ? new ExecutionersCrown() : new ErodedCrown();
			resolved.resolvedMastery = element.mastery( resolved.masteries() );
			GLog.p( Messages.get( this, "resolved" ) );
			return resolved.doPickUp( hero, pos );
		}
		return super.doPickUp( hero, pos );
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
			element = ForgeOrb.Element.valueOf( bundle.getString( ELEMENT ) );
		}
	}
}

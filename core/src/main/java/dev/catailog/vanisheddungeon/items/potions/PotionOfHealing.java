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

package dev.catailog.vanisheddungeon.items.potions;

import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Healing;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;

public class PotionOfHealing extends Potion {

	{
		icon = ItemSpriteSheet.Icons.POTION_HEALING;

		bones = true;
	}
	
	@Override
	public void apply( Hero hero ) {
		identify();
		cure( hero );
		heal( hero );
	}

	public static void heal( Char ch ){
		if (blocked( ch )) return;
		Healing healing = Buff.affect(ch, Healing.class);
		healing.setHeal(healAmount(ch), 0.25f, 0, true);
		if (ch == Dungeon.hero){
			GLog.p( GLog.ITEM | GLog.HERO, Messages.get(PotionOfHealing.class, "heal") );
		}
	}

	//의약공포증 도전에서 영웅은 치유 물약으로 회복하지 못한다
	public static boolean blocked( Char ch ) {
		return ch == Dungeon.hero && Dungeon.isChallenged( Challenges.NO_HEALING );
	}

	//starts out healing 30 hp, equalizes with hero health total at level 11
	public static int healAmount( Char ch ){
		return (int) (0.8f * ch.HT + 14);
	}

	public static String descFor( Object item, String key ) {
		return Messages.get( item, Challenges.textKey( Challenges.NO_HEALING, key, "_allergy" ) );
	}

	@Override
	public String desc() {
		return isKnown() ? descFor( this, "desc" ) : super.desc();
	}
	
	public static void cure( Char ch ) {
		for (Buff b : ch.buffs()) {
			if (b.curedByHealing) b.detach();
		}
	}

	@Override
	public int value() {
		return isKnown() ? 30 * quantity : super.value();
	}
}

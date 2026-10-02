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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

class AionSnapshot {

	private static class BuffRecord {
		final Class<? extends Buff> buffClass;
		final Bundle data;

		BuffRecord( Class<? extends Buff> buffClass, Bundle data ) {
			this.buffClass = buffClass;
			this.data = data;
		}
	}

	private static final String TIME = "time";

	private final int heroHp;
	private final int bossHp;
	private final ArrayList<BuffRecord> heroBuffs;
	private final ArrayList<BuffRecord> bossBuffs;

	AionSnapshot( Char hero, Char boss ) {
		heroHp = hero.HP;
		bossHp = boss.HP;
		heroBuffs = capture( hero );
		bossBuffs = capture( boss );
	}

	private static boolean rewindable( Buff buff ) {
		return buff.type != Buff.buffType.NEUTRAL;
	}

	private static ArrayList<BuffRecord> capture( Char ch ) {
		ArrayList<BuffRecord> records = new ArrayList<>();
		for (Buff buff : ch.buffs()) {
			if (!rewindable( buff )) continue;
			Bundle data = new Bundle();
			buff.storeInBundle( data );
			data.put( TIME, buff.cooldown() );
			records.add( new BuffRecord( buff.getClass(), data ) );
		}
		return records;
	}

	private static void restore( Char ch, int hp, ArrayList<BuffRecord> records ) {
		for (Buff buff : ch.buffs()) {
			if (rewindable( buff )) buff.detach();
		}
		for (BuffRecord record : records) {
			Buff buff = Reflection.newInstance( record.buffClass );
			if (buff == null) continue;
			buff.restoreFromBundle( record.data );
			buff.attachTo( ch );
		}
		ch.HP = Math.max( 1, Math.min( ch.HT, hp ) );
	}

	void restore( Char hero, Char boss ) {
		restore( hero, heroHp, heroBuffs );
		restore( boss, bossHp, bossBuffs );
		BuffIndicator.refreshHero();
	}
}

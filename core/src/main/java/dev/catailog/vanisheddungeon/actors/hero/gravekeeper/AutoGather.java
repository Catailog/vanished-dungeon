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

package dev.catailog.vanisheddungeon.actors.hero.gravekeeper;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class AutoGather extends BookSpell {

	public static final AutoGather INSTANCE = new AutoGather();

	@Override
	public int icon() {
		return HeroIcon.AUTO_GATHER;
	}

	@Override
	public int usageCost( Hero hero ) {
		return 0;
	}

	@Override
	public void onCast( BookOfTheDead book, Hero hero ) {
		book.autoGather = !book.autoGather;
		if (book.autoGather) GravekeeperTalents.autoGather( hero );
		Sample.INSTANCE.play( Assets.Sounds.READ );
		GLog.i( Messages.get( this, book.autoGather ? "turned_on" : "turned_off" ) );
	}
}

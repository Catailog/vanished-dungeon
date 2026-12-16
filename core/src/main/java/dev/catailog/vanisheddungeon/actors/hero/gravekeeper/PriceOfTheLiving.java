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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.blobs.Corpse;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.GravekeeperCooldown;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class PriceOfTheLiving extends BookSpell {

	public static final PriceOfTheLiving INSTANCE = new PriceOfTheLiving();

	@Override
	public int icon() {
		return HeroIcon.PRICE_OF_THE_LIVING;
	}

	@Override
	public int usageCost( Hero hero ) {
		return 0;
	}

	@Override
	public String cannotText( Hero hero ) {
		String why = unlearnedText( hero, Talent.PRICE_OF_THE_LIVING );
		return why != null ? why : notReadyText( hero, GravekeeperCooldown.PriceOfTheLiving.class );
	}

	@Override
	public String badge( Hero hero ) {
		return cooldownBadge( hero, GravekeeperCooldown.PriceOfTheLiving.class );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", (int)GravekeeperTalents.priceCooldown() ) + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	public void onCast( BookOfTheDead book, Hero hero ) {
		int made = 0;
		for (int offset : PathFinder.NEIGHBOURS4) {
			int cell = hero.pos + offset;
			if (Dungeon.level.passable[cell] && !Dungeon.level.solid[cell] && Actor.findChar( cell ) == null) {
				if (Corpse.spawn( cell, true )) made++;
			}
		}

		if (made == 0) {
			GLog.w( Messages.get( this, "no_room" ) );
			return;
		}

		float cooldown = GravekeeperTalents.priceCooldown();
		Buff.affect( hero, GravekeeperCooldown.PriceOfTheLiving.class, cooldown ).total = cooldown;

		Sample.INSTANCE.play( Assets.Sounds.BONES );
		hero.sprite.operate( hero.pos );

		onSpellCast( book, hero );
	}
}

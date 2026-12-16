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
import dev.catailog.vanisheddungeon.actors.buffs.GravekeeperCooldown;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.DeadMinion;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class StitchedBody extends BookSpell {

	public static final StitchedBody INSTANCE = new StitchedBody();

	@Override
	public int icon() {
		return HeroIcon.STITCHED_BODY;
	}

	@Override
	public int usageCost( Hero hero ) {
		return GravekeeperTalents.STITCH_COST;
	}

	@Override
	public String cannotText( Hero hero ) {
		String why = unlearnedText( hero, Talent.STITCHED_BODY );
		if (why != null) return why;
		if (GravekeeperTalents.abomination() != null) return Messages.get( this, "already" );
		return notReadyText( hero, GravekeeperCooldown.StitchedBody.class );
	}

	@Override
	public String badge( Hero hero ) {
		return cooldownBadge( hero, GravekeeperCooldown.StitchedBody.class );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", (int) GravekeeperTalents.stitchCooldown() ) + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	public void onCast( BookOfTheDead book, Hero hero ) {
		DeadMinion minion = GravekeeperTalents.summon( hero, book, true, usageCost( hero ) );
		if (minion == null) {
			GLog.w( Messages.get( SummonDead.class, "no_room" ) );
			return;
		}

		Sample.INSTANCE.play( Assets.Sounds.READ );
		hero.sprite.operate( hero.pos );

		onSpellCast( book, hero );
		hero.spendAndNext( 1f );
	}
}

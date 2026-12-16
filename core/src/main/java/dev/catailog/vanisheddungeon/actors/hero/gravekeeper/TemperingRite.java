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
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.DeadMinion;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public class TemperingRite extends BookSpell {

	public static final TemperingRite INSTANCE = new TemperingRite();

	@Override
	public int icon() {
		return HeroIcon.TEMPERING_RITE;
	}

	@Override
	public int usageCost( Hero hero ) {
		return GravekeeperTalents.TEMPER_COST;
	}

	@Override
	public String cannotText( Hero hero ) {
		BookOfTheDead book = GravekeeperTalents.book( hero );
		String why = unlearnedText( hero, Talent.TEMPERING_RITE );
		return why != null || book == null ? why : limitText( book.temper, GravekeeperTalents.temperCap() );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc" ) + "\n\n" + detailText( Dungeon.hero );
	}

	@Override
	protected int stackCap( Hero hero ) {
		return hero != null && hero.hasTalent( Talent.TEMPERING_RITE ) ? GravekeeperTalents.temperCap() : 0;
	}

	@Override
	protected int stacksUsed( Hero hero ) {
		BookOfTheDead book = GravekeeperTalents.book( hero );
		return book == null ? 0 : book.temper;
	}

	@Override
	public void onCast( BookOfTheDead book, Hero hero ) {
		book.temper++;
		for (DeadMinion minion : GravekeeperTalents.minions()) {
			minion.refreshStats( book );
			minion.sprite.emitter().burst( ShadowParticle.UP, 4 );
		}

		Sample.INSTANCE.play( Assets.Sounds.READ );
		hero.sprite.operate( hero.pos );

		onSpellCast( book, hero );
	}
}

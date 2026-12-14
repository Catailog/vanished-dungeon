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
import dev.catailog.vanisheddungeon.actors.mobs.Abomination;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public class AbsorbingMass extends BookSpell {

	public static final AbsorbingMass INSTANCE = new AbsorbingMass();

	@Override
	public int icon() {
		return HeroIcon.ABSORBING_MASS;
	}

	@Override
	public int usageCost( Hero hero ) {
		return GravekeeperTalents.ABSORB_COST;
	}

	@Override
	public String cannotText( Hero hero ) {
		Abomination abomination = GravekeeperTalents.abomination();
		String why = unlearnedText( hero, Talent.ABSORBING_MASS );
		if (why != null) return why;
		if (abomination == null) return Messages.get( HookedHand.class, "no_abomination" );
		return abomination.HP < abomination.HT ? null : Messages.get( this, "full" );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", GravekeeperTalents.absorbAmount() ) + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	public void onCast( BookOfTheDead book, Hero hero ) {
		Abomination abomination = GravekeeperTalents.abomination();
		if (abomination == null) return;

		int heal = Math.min( GravekeeperTalents.absorbAmount(), abomination.HT - abomination.HP );
		abomination.HP += heal;
		abomination.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		abomination.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 4 );

		Sample.INSTANCE.play( Assets.Sounds.READ );

		onSpellCast( book, hero );
	}
}

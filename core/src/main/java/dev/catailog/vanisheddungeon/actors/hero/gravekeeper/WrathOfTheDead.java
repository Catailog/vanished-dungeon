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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.DeadWrath;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public class WrathOfTheDead extends BookSpell {

	public static final WrathOfTheDead INSTANCE = new WrathOfTheDead();

	@Override
	public int icon() {
		return HeroIcon.WRATH_OF_THE_DEAD;
	}

	@Override
	public int usageCost( Hero hero ) {
		return GravekeeperTalents.WRATH_COST;
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", DeadWrath.BONUS, (int)DeadWrath.DURATION ) + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	public void onCast( BookOfTheDead book, Hero hero ) {
		Buff.prolong( hero, DeadWrath.class, DeadWrath.DURATION );
		Item.updateQuickslot();

		Sample.INSTANCE.play( Assets.Sounds.READ );
		hero.sprite.emitter().burst( ShadowParticle.UP, 5 );

		onSpellCast( book, hero );
	}
}

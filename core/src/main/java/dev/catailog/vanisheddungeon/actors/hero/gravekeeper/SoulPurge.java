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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.HasAttacker;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class SoulPurge extends BookSpell implements HasAttacker {

	@Override
	public Char attacker() {
		return Dungeon.hero;
	}

	public static final SoulPurge INSTANCE = new SoulPurge();

	@Override
	public int icon() {
		return HeroIcon.SOUL_PURGE;
	}

	@Override
	public int usageCost( Hero hero ) {
		BookOfTheDead book = GravekeeperTalents.book( hero );
		return book == null ? GravekeeperTalents.PURGE_MIN_USAGE : book.usage();
	}

	@Override
	public int usageNeeded( Hero hero ) {
		return GravekeeperTalents.PURGE_MIN_USAGE;
	}

	@Override
	public String cannotText( Hero hero ) {
		return unlearnedText( hero, Talent.SOUL_PURGE );
	}

	@Override
	protected String costText( Hero hero ) {
		return Messages.get( this, "usage_all", GravekeeperTalents.PURGE_MIN_USAGE );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", GravekeeperTalents.purgeDamagePerUsage() ) + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	public void onCast( BookOfTheDead book, Hero hero ) {
		int usage = book.usage();
		int damage = usage * GravekeeperTalents.purgeDamagePerUsage();

		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		new Flare( 8, 48 ).color( 0x7A4CB0, true ).show( hero.sprite, 2f );

		ArrayList<Char> targets = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch.alignment == Char.Alignment.ENEMY && ch.isAlive() && Dungeon.level.heroFOV[ch.pos]) {
				targets.add( ch );
			}
		}

		//피해가 들어가기 전에 지불, 처치로 이번 턴에 전투가 끝날 수 있어서
		onSpellCast( book, hero );

		for (Char ch : targets) {
			if (ch.isAlive()) {
				ch.damage( damage, this );
			}
		}

		hero.sprite.operate( hero.pos );
		hero.spendAndNext( 1f );
	}
}

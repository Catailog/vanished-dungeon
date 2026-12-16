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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.GravekeeperCooldown;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;

public abstract class BookSpell implements QuickCast {

	public abstract void onCast( BookOfTheDead book, Hero hero );

	@Override
	public int quickIcon() {
		return icon();
	}

	@Override
	public boolean ready( Hero hero ) {
		BookOfTheDead book = hero.belongings.getItem( BookOfTheDead.class );
		return book != null && book.canCast( hero, this );
	}

	@Override
	public void quickCast( Hero hero ) {
		tryCast( hero.belongings.getItem( BookOfTheDead.class ), hero );
	}

	public void tryCast( BookOfTheDead book, Hero hero ) {
		String why = book == null
				? QuickCast.missingToolText( hero, BookOfTheDead.class, Messages.get( BookOfTheDead.class, "not_worn", name() ) )
				: book.cannotText( hero, this );
		if (why != null) {
			GLog.w( why );
		} else {
			onCast( book, hero );
		}
	}

	public int usageCost( Hero hero ) {
		return 1;
	}

	public int usageNeeded( Hero hero ) {
		return usageCost( hero );
	}

	public final boolean canCast( Hero hero ) {
		return cannotText( hero ) == null;
	}

	public String cannotText( Hero hero ) {
		return null;
	}

	protected final String unlearnedText( Hero hero, Talent talent ) {
		return hero.hasTalent( talent ) ? null : QuickCast.noTalentText( this, talent );
	}

	protected static String cooldownBadge( Hero hero, Class<? extends GravekeeperCooldown> type ) {
		GravekeeperCooldown cooldown = hero == null ? null : hero.buff( type );
		return cooldown == null ? null : QuickCast.turnsBadge( cooldown );
	}

	protected final String notReadyText( Hero hero, Class<? extends GravekeeperCooldown> type ) {
		GravekeeperCooldown cooldown = hero.buff( type );
		return cooldown == null ? null : QuickCast.notReadyText( this, cooldown.visualcooldown() );
	}

	protected final String limitText( int used, int cap ) {
		return used < cap ? null : Messages.get( BookSpell.class, "limit", name(), cap );
	}

	public String name() {
		return Messages.get( this, "name" );
	}

	protected String costText( Hero hero ) {
		int cost = usageCost( hero );
		return cost <= 0
				? Messages.get( BookSpell.class, "usage_free" )
				: Messages.get( BookSpell.class, "usage_cost", cost );
	}

	public String shortDesc() {
		return Messages.get( this, "short_desc" ) + "\n\n" + costText( Dungeon.hero );
	}

	public String desc() {
		return Messages.get( this, "desc" ) + "\n\n" + detailText( Dungeon.hero );
	}

	//횟수에 상한이 있는 주문은 지금 랭크의 상한과 쓴 횟수를 돌려준다. 상한이 없으면 0
	protected int stackCap( Hero hero ) {
		return 0;
	}

	protected int stacksUsed( Hero hero ) {
		return 0;
	}

	@Override
	public String badge( Hero hero ) {
		int cap = stackCap( hero );
		return cap > 0 ? QuickCast.countBadge( stacksUsed( hero ), cap ) : null;
	}

	//설명 끝의 "횟수: 1/5"와 충전 소모량 줄
	protected String detailText( Hero hero ) {
		int cap = stackCap( hero );
		String cost = costText( hero );
		return cap > 0 ? Messages.get( this, "count", stacksUsed( hero ), cap ) + "\n" + cost : cost;
	}

	public int icon() {
		return HeroIcon.NONE;
	}

	public void onSpellCast( BookOfTheDead book, Hero hero ) {
		Invisibility.dispel();
		book.spendUsage( usageCost( hero ) );
		Talent.onArtifactUsed( hero );
	}

	public static ArrayList<BookSpell> getSpellList( Hero hero ) {
		ArrayList<BookSpell> spells = new ArrayList<>();
		for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++) {
			spells.addAll( getSpellList( hero, tier ) );
		}
		return spells;
	}

	public static ArrayList<BookSpell> getSpellList( Hero hero, int tier ) {
		ArrayList<BookSpell> spells = new ArrayList<>();

		switch (tier) {
			case 1:
				spells.add( SummonDead.INSTANCE );
				spells.add( WrathOfTheDead.INSTANCE );
				spells.add( ShroudOfTheDead.INSTANCE );
				spells.add( GatherTheDead.INSTANCE );
				spells.add( AutoGather.INSTANCE );
				break;
			case 3:
				if (hero.hasTalent( Talent.TEMPERING_RITE )) spells.add( TemperingRite.INSTANCE );
				if (hero.hasTalent( Talent.SOUL_OFFERING )) spells.add( SoulOffering.INSTANCE );
				if (hero.hasTalent( Talent.WANDERING_SOUL )) spells.add( WanderingSoul.INSTANCE );
				if (hero.hasTalent( Talent.PRICE_OF_THE_LIVING )) spells.add( PriceOfTheLiving.INSTANCE );
				break;
			case 4:
				if (hero.hasTalent( Talent.STITCHED_BODY )) spells.add( StitchedBody.INSTANCE );
				if (hero.hasTalent( Talent.STITCHED_BODY )) spells.add( DirectAbomination.INSTANCE );
				if (hero.hasTalent( Talent.HOOKED_HAND )) spells.add( HookedHand.INSTANCE );
				if (hero.hasTalent( Talent.PATCHED_FLESH )) spells.add( PatchedFlesh.INSTANCE );
				if (hero.hasTalent( Talent.BECOMING_SPIRIT )) spells.add( BecomingSpirit.INSTANCE );
				if (hero.hasTalent( Talent.DEATH_SENTENCE )) spells.add( DeathSentence.INSTANCE );
				if (hero.hasTalent( Talent.SOUL_PURGE )) spells.add( SoulPurge.INSTANCE );
				break;
		}

		return spells;
	}

	public static ArrayList<BookSpell> getAllSpells() {
		ArrayList<BookSpell> spells = new ArrayList<>();
		spells.add( SummonDead.INSTANCE );
		spells.add( WrathOfTheDead.INSTANCE );
		spells.add( ShroudOfTheDead.INSTANCE );
		spells.add( GatherTheDead.INSTANCE );
		spells.add( AutoGather.INSTANCE );
		spells.add( TemperingRite.INSTANCE );
		spells.add( SoulOffering.INSTANCE );
		spells.add( WanderingSoul.INSTANCE );
		spells.add( PriceOfTheLiving.INSTANCE );
		spells.add( StitchedBody.INSTANCE );
		spells.add( DirectAbomination.INSTANCE );
		spells.add( HookedHand.INSTANCE );
		spells.add( PatchedFlesh.INSTANCE );
		spells.add( BecomingSpirit.INSTANCE );
		spells.add( DeathSentence.INSTANCE );
		spells.add( SoulPurge.INSTANCE );
		return spells;
	}
}

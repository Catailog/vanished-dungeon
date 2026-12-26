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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.Drag;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.GravekeeperCooldown;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Abomination;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.Effects;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

public class HookedHand extends TargetedBookSpell {

	public static final HookedHand INSTANCE = new HookedHand();

	@Override
	public int icon() {
		return HeroIcon.HOOKED_HAND;
	}

	@Override
	public int usageCost( Hero hero ) {
		return GravekeeperTalents.HOOK_COST;
	}

	@Override
	public String cannotText( Hero hero ) {
		String why = unlearnedText( hero, Talent.HOOKED_HAND );
		if (why == null && GravekeeperTalents.abomination() == null) why = Messages.get( this, "no_abomination" );
		return why != null ? why : notReadyText( hero, GravekeeperCooldown.HookedHand.class );
	}

	@Override
	public String badge( Hero hero ) {
		return cooldownBadge( hero, GravekeeperCooldown.HookedHand.class );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", (int)GravekeeperTalents.hookCooldown() ) + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	protected void onTargetSelected( BookOfTheDead book, Hero hero, Integer target ) {
		if (target == null) return;

		Abomination abomination = GravekeeperTalents.abomination();
		if (abomination == null) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "no_abomination" ) );
			return;
		}

		final Char enemy = Actor.findChar( target );
		if (enemy == null || !enemy.isFoe() || !Dungeon.level.heroFOV[target]
				|| Char.isBoss( enemy )
				|| Char.hasProp( enemy, Char.Property.IMMOVABLE )) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "no_target" ) );
			return;
		}
		if (enemy.rooted) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "rooted" ) );
			return;
		}

		if (Dungeon.level.adjacent( enemy.pos, abomination.pos )) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "adjacent" ) );
			return;
		}

		int best = -1;
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = abomination.pos + offset;
			if (Dungeon.level.passable[cell] && !Dungeon.level.solid[cell] && Actor.findChar( cell ) == null
					&& (!Char.hasProp( enemy, Char.Property.LARGE ) || Dungeon.level.openSpace[cell])) {
				if (best == -1 || Dungeon.level.distance( cell, enemy.pos ) < Dungeon.level.distance( best, enemy.pos )) {
					best = cell;
				}
			}
		}
		if (best == -1) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "no_room" ) );
			return;
		}

		//이 주문은 턴을 안 쓰므로, 끌림이 끝나면 영웅이 다시 행동을 고름
		if (Drag.shown( abomination, enemy )) hero.busy();
		Drag.chain( hero, abomination, enemy, best, Effects.Type.CHAIN, new Callback() {
			@Override
			public void call() {
				if (enemy instanceof Mob) {
					((Mob) enemy).aggro( abomination );
				}
				abomination.turnTo( enemy );
			}
		} );
		float cooldown = GravekeeperTalents.hookCooldown();
		Buff.affect( hero, GravekeeperCooldown.HookedHand.class, cooldown ).total = cooldown;

		onSpellCast( book, hero );
	}
}

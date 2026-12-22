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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.GravekeeperCooldown;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Abomination;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.Chains;
import dev.catailog.vanisheddungeon.effects.Effects;
import dev.catailog.vanisheddungeon.effects.SpriteSlide;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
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
		if (enemy == null || enemy.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[target]
				|| Char.hasProp( enemy, Char.Property.BOSS ) || Char.hasProp( enemy, Char.Property.MINIBOSS )
				|| Char.hasProp( enemy, Char.Property.IMMOVABLE )) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "no_target" ) );
			return;
		}

		if (Dungeon.level.adjacent( enemy.pos, abomination.pos )) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "adjacent" ) );
			return;
		}

		int best = -1;
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = abomination.pos + offset;
			if (Dungeon.level.passable[cell] && !Dungeon.level.solid[cell] && Actor.findChar( cell ) == null) {
				if (best == -1 || Dungeon.level.distance( cell, enemy.pos ) < Dungeon.level.distance( best, enemy.pos )) {
					best = cell;
				}
			}
		}
		if (best == -1) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "no_room" ) );
			return;
		}

		final int destination = best;
		final int origin = enemy.pos;
		//갈고리를 던지는 순간 적은 이미 끌려온 자리에 있음
		//이 주문은 턴을 안 써서 턴으로 돌아가는 것으론 끌림을 그릴 수 없음 (밀기 효과는 다음 턴에야 움직임)
		//그래서 사슬이 적에게 날아가는 걸 그리고, 사슬이 닿으면 적 그림을 도중에 끌어옴
		final int cells = Dungeon.level.distance( origin, destination );
		enemy.pos = destination;
		Dungeon.level.occupyCell( enemy );
		if (abomination.sprite != null && enemy.sprite != null && (abomination.sprite.visible || enemy.sprite.visible)) {
			abomination.sprite.parent.add( new Chains( abomination.sprite.center(), enemy.sprite.destinationCenter(),
					Effects.Type.CHAIN, new Callback() {
				@Override
				public void call() {
					new SpriteSlide( enemy.sprite, origin, destination, cells );
				}
			} ) );
		} else if (enemy.sprite != null) {
			enemy.sprite.place( destination );
		}
		if (enemy instanceof Mob) {
			((Mob) enemy).aggro( abomination );
		}
		abomination.aggro( enemy );
		float cooldown = GravekeeperTalents.hookCooldown();
		Buff.affect( hero, GravekeeperCooldown.HookedHand.class, cooldown ).total = cooldown;
		Sample.INSTANCE.play( Assets.Sounds.CHAINS );

		onSpellCast( book, hero );
	}
}

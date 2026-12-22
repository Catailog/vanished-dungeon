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
import dev.catailog.vanisheddungeon.actors.buffs.WanderingSoulMark;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class WanderingSoul extends TargetedBookSpell {

	public static final WanderingSoul INSTANCE = new WanderingSoul();

	@Override
	public int icon() {
		return HeroIcon.WANDERING_SOUL;
	}

	@Override
	public int usageCost( Hero hero ) {
		return GravekeeperTalents.WANDERING_SOUL_COST;
	}

	@Override
	public String cannotText( Hero hero ) {
		return unlearnedText( hero, Talent.WANDERING_SOUL );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", WanderingSoulMark.TURNS, GravekeeperTalents.wanderingSoulDamage() )
				+ "\n\n" + costText( Dungeon.hero );
	}

	@Override
	protected void onTargetSelected( BookOfTheDead book, Hero hero, Integer target ) {
		if (target == null) return;

		Char enemy = Actor.findChar( target );
		if (enemy == null || enemy.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[target]) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "no_target" ) );
			return;
		}

		WanderingSoulMark.haunt( enemy );
		if (enemy instanceof Mob) {
			((Mob) enemy).aggro( hero );
		}
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		hero.sprite.zap( enemy.pos );

		onSpellCast( book, hero );
		hero.next();
	}
}

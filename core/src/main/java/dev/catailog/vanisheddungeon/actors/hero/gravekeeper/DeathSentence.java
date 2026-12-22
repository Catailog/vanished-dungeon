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
import dev.catailog.vanisheddungeon.actors.buffs.DeathSentenceMark;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class DeathSentence extends TargetedBookSpell {

	public static final DeathSentence INSTANCE = new DeathSentence();

	@Override
	public int icon() {
		return HeroIcon.DEATH_SENTENCE;
	}

	@Override
	public int usageCost( Hero hero ) {
		return GravekeeperTalents.SENTENCE_COST;
	}

	@Override
	public String cannotText( Hero hero ) {
		String why = unlearnedText( hero, Talent.DEATH_SENTENCE );
		return why != null ? why : notReadyText( hero, GravekeeperCooldown.DeathSentence.class );
	}

	@Override
	public String badge( Hero hero ) {
		return cooldownBadge( hero, GravekeeperCooldown.DeathSentence.class );
	}

	@Override
	public String desc() {
		float share = GravekeeperTalents.sentenceFraction() * 100f;
		String percent = share == (int) share ? Integer.toString( (int) share ) : Float.toString( share );
		return Messages.get( this, "desc", DeathSentenceMark.TURNS, percent, (int)GravekeeperTalents.sentenceCooldown() ) + "\n\n" + costText( Dungeon.hero );
	}

	public static int damageTo( Char enemy ) {
		float damage = enemy.HT * GravekeeperTalents.sentenceFraction();
		if (enemy.properties().contains( Char.Property.BOSS ) || enemy.properties().contains( Char.Property.MINIBOSS )) {
			damage *= GravekeeperTalents.SENTENCE_BOSS_SHARE;
		}
		return Math.max( 1, Math.round( damage ) );
	}

	@Override
	protected void onTargetSelected( BookOfTheDead book, Hero hero, Integer target ) {
		if (target == null) return;

		Char enemy = Actor.findChar( target );
		if (enemy == null || enemy.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[target]) {
			GLog.w( GLog.MONSTER | GLog.HERO, Messages.get( this, "no_target" ) );
			return;
		}

		DeathSentenceMark mark = Buff.affect( enemy, DeathSentenceMark.class );
		mark.left = DeathSentenceMark.TURNS;
		mark.damage = damageTo( enemy );
		if (enemy instanceof Mob) {
			((Mob) enemy).aggro( hero );
		}

		float cooldown = GravekeeperTalents.sentenceCooldown();
		Buff.affect( hero, GravekeeperCooldown.DeathSentence.class, cooldown ).total = cooldown;
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		hero.sprite.zap( enemy.pos );

		onSpellCast( book, hero );
		hero.next();
	}
}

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
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public class ShroudOfTheDead extends BookSpell {

	public static final ShroudOfTheDead INSTANCE = new ShroudOfTheDead();

	public static final int SHIELD = 5;

	@Override
	public int icon() {
		return HeroIcon.SHROUD_OF_THE_DEAD;
	}

	@Override
	public int usageCost( Hero hero ) {
		return GravekeeperTalents.SHROUD_COST;
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", SHIELD ) + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	public void onCast( BookOfTheDead book, Hero hero ) {
		shroud( hero );
		onSpellCast( book, hero );
	}

	//묘비명이 충전량을 소모하지 않고 부를 때도 같은 방어막을 두른다
	public static void shroud( Hero hero ) {
		Barrier barrier = Buff.affect( hero, Barrier.class );
		if (barrier.shielding() < SHIELD) {
			barrier.setShield( SHIELD );
		}
		hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( SHIELD ), FloatingText.SHIELDING );

		Sample.INSTANCE.play( Assets.Sounds.READ );
		hero.sprite.emitter().burst( ShadowParticle.UP, 5 );
	}
}

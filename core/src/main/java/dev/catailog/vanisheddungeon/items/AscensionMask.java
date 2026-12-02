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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Preparation;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

import java.util.ArrayList;

public abstract class AscensionMask extends Item {

	protected static final String AC_WEAR = "WEAR";

	{
		stackable = false;
		image = ItemSpriteSheet.MASK;

		defaultAction = AC_WEAR;

		unique = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_WEAR );
		return actions;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		Badges.validateMastery();
		return super.doPickUp( hero, pos );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public abstract HeroSubClass subClassFor( Hero hero );

	@Override
	public String desc() {
		//메인 화면의 일지에서는 영웅 없이 열림
		String wear = Dungeon.hero == null
				? Messages.get(this, "wear_any")
				: Messages.get(this, "wear", Messages.titleCase(subClassFor(Dungeon.hero).title()));
		return Messages.get(this, "desc") + " " + wear;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_WEAR )) {
			curUser = hero;

			if (hero.subClass != HeroSubClass.NONE) {
				GLog.w( Messages.get(this, "already_chosen") );
			} else {
				ascend( hero, subClassFor( hero ) );
			}
		}
	}

	protected void ascend( Hero hero, HeroSubClass way ) {

		detach( hero.belongings.backpack );
		Catalog.countUse( getClass() );

		hero.spend( Actor.TICK );
		hero.busy();

		hero.subClass = way;
		Talent.initSubclassTalents( hero );

		if (way == HeroSubClass.ASSASSIN && hero.invisible > 0) {
			Buff.affect( hero, Preparation.class );
		}

		hero.sprite.operate( hero.pos );
		Sample.INSTANCE.play( Assets.Sounds.MASTERY );

		Emitter e = hero.sprite.centerEmitter();
		e.pos( e.x - 2, e.y - 6, 4, 4 );
		e.start( Speck.factory( Speck.MASK ), 0.05f, 20 );
		GLog.p( Messages.get( this, "used" ) );
	}
}

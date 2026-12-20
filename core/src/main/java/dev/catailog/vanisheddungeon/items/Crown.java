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
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

import java.util.ArrayList;

public abstract class Crown extends Item {

	protected static final String AC_WEAR = "WEAR";

	{
		stackable = false;
		image = ItemSpriteSheet.CROWN;

		defaultAction = AC_WEAR;

		unique = true;
	}

	public static HeroMastery[] masteriesFor( HeroSubClass subClass ) {
		ArrayList<HeroMastery> pair = new ArrayList<>();
		for (HeroMastery mastery : HeroMastery.values()) {
			if (mastery.parentSubClass() == subClass) pair.add( mastery );
		}
		return pair.isEmpty() ? null : pair.toArray( new HeroMastery[0] );
	}

	public static HeroSubClass settledSubClass( Hero hero ) {
		if (hero.subClass != HeroSubClass.NONE) return hero.subClass;
		if (Dungeon.tenthBoss == null || hero.heroClass.subClasses().length < 2) return HeroSubClass.NONE;
		return Dungeon.tenthBoss.bossSubClass( hero.heroClass );
	}

	protected abstract boolean fromAlternateBoss();

	private HeroMastery grantedMastery( HeroMastery[] masteries ) {
		ForgeOrb.Element element = ForgeOrb.Element.EMBER.isAlternateBoss() == fromAlternateBoss()
				? ForgeOrb.Element.EMBER : ForgeOrb.Element.RIME;
		return element.mastery( masteries );
	}

	@Override
	public String desc() {
		if (Dungeon.hero != null) {
			HeroSubClass subClass = settledSubClass( Dungeon.hero );
			HeroMastery[] masteries = masteriesFor( subClass );
			if (masteries != null) {
				return Messages.get(this, "desc", Messages.titleCase( grantedMastery( masteries ).title() ));
			}
		}
		return Messages.get(this, "desc_unsettled");
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_WEAR );
		return actions;
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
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

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_WEAR )) {

			curUser = hero;

			HeroMastery[] masteries = masteriesFor( hero.subClass );
			if (masteries == null){
				GLog.w( Messages.get(this, "wrong_subclass") );
			} else if (hero.mastery != null && hero.mastery != HeroMastery.NONE){
				GLog.w( Messages.get(this, "already_chosen") );
			} else {
				choose( grantedMastery( masteries ) );
			}

		}
	}

	public void choose( HeroMastery way ) {

		detach( curUser.belongings.backpack );
		Catalog.countUse( getClass() );

		curUser.spend( Actor.TICK );
		curUser.busy();

		curUser.mastery = way;
		Talent.initMasteryTalents(curUser);
		if (way == HeroMastery.FIENDISH_BLADE) {
			Catalog.setSeen( EvilSword.Fiendish.class );
		}

		curUser.sprite.operate( curUser.pos );
		Sample.INSTANCE.play( Assets.Sounds.MASTERY );

		Emitter e = curUser.sprite.centerEmitter();
		e.pos(e.x-2, e.y-6, 4, 4);
		e.start(Speck.factory(Speck.MASK), 0.05f, 20);
		GLog.p( Messages.get(this, "used"));

	}
}

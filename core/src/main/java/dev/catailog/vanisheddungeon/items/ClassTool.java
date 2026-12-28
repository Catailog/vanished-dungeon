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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbilities;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbility;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndClassAbilities;

import java.util.ArrayList;

public class ClassTool extends Item {

	public static final String AC_USE = "USE";

	{
		image = ItemSpriteSheet.TOOL_DICE;
		defaultAction = AC_USE;
		stackable = false;
		unique = true;
		indestructible = true;
		bones = false;
		cursedKnown = true;
	}

	//운명술사만 가지는 운명의 룬이다. 도감처럼 게임 밖에서 보여도 같은 이름과 설명이 나와야 한다
	@Override
	public String name() {
		return Messages.get( this, "name_gambler" ) + (level() > 0 ? " +" + level() : "");
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc_gambler" );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_USE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (!action.equals( AC_USE ) || RatForm.blocksItems( hero )) return;

		final ArrayList<ClassAbility> abilities = ClassAbilities.of( hero );
		if (abilities.isEmpty()) {
			GLog.w( Messages.get( this, "empty" ) );
			return;
		}
		GameScene.show( new WndClassAbilities( this, hero, abilities, false ) );
	}

	public static void useAbility( ClassAbility chosen, Hero user ) {
		ClassAbility ability = chosen.current( user );
		if (RatForm.blocksItems( user )) {
			return;
		} else if (!ability.unlocked( user )) {
			GLog.w( ability.talent() == null ? QuickCast.cannotText( ability ) : QuickCast.noTalentText( ability, ability.talent() ) );
		} else if (!ability.hasTool( user )) {
			GLog.w( ability.missingToolText( user ) );
		} else if (ability.remaining( user ) > 0f) {
			GLog.w( QuickCast.notReadyText( ability, ability.remaining( user ) ) );
		} else if (!ability.extraCan( user )) {
			String why = ability.cannotText( user );
			GLog.w( why != null ? why : QuickCast.cannotText( ability ) );
		} else {
			ability.use( user );
		}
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
	public int value() {
		return 0;
	}
}

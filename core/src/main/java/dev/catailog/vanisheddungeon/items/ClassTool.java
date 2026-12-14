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

import com.watabou.noosa.Image;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbilities;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbility;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndClassAbilities;
import dev.catailog.vanisheddungeon.windows.WndOptions;

import java.util.ArrayList;

public class ClassTool extends Item {

	public static final String AC_USE = "USE";

	{
		image = ItemSpriteSheet.ARTIFACT_TOOLKIT;
		defaultAction = AC_USE;
		stackable = false;
		unique = true;
		indestructible = true;
		bones = false;
		cursedKnown = true;
	}

	private String suffix() {
		HeroClass cls = Dungeon.hero == null ? null : Dungeon.hero.heroClass;
		return cls == null ? "none" : cls.name().toLowerCase();
	}

	@Override
	public int image() {
		Hero hero = Dungeon.hero;
		if (hero == null) return ItemSpriteSheet.ARTIFACT_TOOLKIT;
		switch (hero.heroClass) {
			case GAMBLER:
				return ItemSpriteSheet.TOOL_DICE;
			default:
				return ItemSpriteSheet.ARTIFACT_TOOLKIT;
		}
	}

	@Override
	public String name() {
		return Messages.get( this, "name_" + suffix() ) + (level() > 0 ? " +" + level() : "");
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc_" + suffix() );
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
			GLog.i( Messages.get( this, "empty" ) );
			return;
		}
		String[] options = new String[abilities.size()];
		for (int i = 0; i < options.length; i++) {
			ClassAbility ability = abilities.get( i );
			float wait = ability.remaining( hero );
			options[i] = Messages.titleCase( ability.name() ) + (wait > 0f ? Messages.get( this, "waiting", Math.round( wait ) ) : "");
		}
		final Hero user = hero;
		if (WndClassAbilities.fits( abilities )) {
			GameScene.show( new WndClassAbilities( this, hero, abilities, false ) );
			return;
		}
		GameScene.show( new WndOptions( new ItemSprite( this ), Messages.titleCase( name() ),
				Messages.get( this, "choose" ), options ) {
			@Override
			protected void onSelect( int index ) {
				useAbility( abilities.get( index ), user );
			}

			@Override
			protected boolean hasInfo( int index ) {
				return true;
			}

			@Override
			protected void onInfo( int index ) {
				GameScene.show( abilityInfoWindow( ClassTool.this, abilities.get( index ) ) );
			}
		} );
	}

	public static void useAbility( ClassAbility ability, Hero user ) {
		if (RatForm.blocksItems( user )) {
			return;
		} else if (!ability.unlocked( user )) {
			GLog.w( QuickCast.noTalentText( ability, ability.talent() ) );
		} else if (user.belongings.getItem( ClassTool.class ) == null) {
			GLog.w( QuickCast.missingToolText( user, ClassTool.class,
					QuickCast.needToolText( ability, Messages.get( ClassTool.class, "name_" + user.heroClass.name().toLowerCase() ) ) ) );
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

	//능력 아이콘이 없는 능력은 직업 도구 그림으로 보인다
	public static Window abilityInfoWindow( ClassTool tool, ClassAbility ability ) {
		Image icon = ability.heroIcon() >= 0 ? new HeroIcon( ability ) : new ItemSprite( tool );
		return new WndTitledMessage( icon, Messages.titleCase( ability.name() ), ability.desc() );
	}
}

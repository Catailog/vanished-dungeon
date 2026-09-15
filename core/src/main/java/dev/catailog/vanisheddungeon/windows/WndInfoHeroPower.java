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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.hero.abilities.Ratmogrify;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TalentButton;
import dev.catailog.vanisheddungeon.ui.TalentsPane;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.LinkedHashMap;

class WndInfoHeroPower extends WndTitledMessage {

	private final RenderedTextBlock desc;
	private final TalentsPane.TalentTierPane talentPane;

	WndInfoHeroPower( Image heroIcon, String title, String descText,
	                  LinkedHashMap<Talent, Integer> talents, int tier, boolean ratroicEnergy ) {
		super( new IconTitle( heroIcon, title ), null, false );

		Ratmogrify.useRatroicEnergy = ratroicEnergy;

		desc = PixelScene.renderTextBlock( descText, 6 );
		addToBody( desc );

		talentPane = new TalentsPane.TalentTierPane( talents, tier, TalentButton.Mode.INFO );
		talentPane.title.text( Messages.titleCase( Messages.get( WndHeroInfo.class, "talents" ) ) );
		addToBody( talentPane );

		layoutWindow();
	}

	@Override
	protected float layoutBody( int width ) {
		desc.maxWidth( width );
		desc.setPos( 0, 0 );
		talentPane.setRect( 0, desc.bottom() + 5, width, talentPane.height() );
		return talentPane.bottom();
	}

	protected static LinkedHashMap<Talent, Integer> armorTier( ArmorAbility ability ) {
		ArrayList<LinkedHashMap<Talent, Integer>> list = new ArrayList<>();
		Talent.initArmorTalents( ability, list );
		return list.get( 3 );
	}

	protected static LinkedHashMap<Talent, Integer> subclassTier( HeroClass cls, HeroSubClass subCls ) {
		ArrayList<LinkedHashMap<Talent, Integer>> list = new ArrayList<>();
		Talent.initClassTalents( cls, list );
		Talent.initSubclassTalents( subCls, list );
		return list.get( 2 );
	}

	protected static LinkedHashMap<Talent, Integer> masteryTier( HeroMastery mastery ) {
		ArrayList<LinkedHashMap<Talent, Integer>> list = new ArrayList<>();
		Talent.initMasteryTalents( mastery, list );
		return list.get( 3 );
	}
}

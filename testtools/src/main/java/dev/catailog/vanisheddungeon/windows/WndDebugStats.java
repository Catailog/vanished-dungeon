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

import com.watabou.noosa.Image;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.WellFed;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfExperience;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;

import java.util.ArrayList;
import java.util.function.IntConsumer;

public class WndDebugStats extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	private static final int MAX_VALUE = 999999;

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndDebugStats() {
		super();

		Hero hero = Dungeon.hero;

		addNumber( "hp", Icons.get( Icons.WELL_HEALTH ), hero.HP, hero.HP + "/" + hero.HT, 5,
				value -> hero.HP = clamp( value, 1, hero.HT ) );
		addNumber( "max_hp", Icons.get( Icons.PLUS ), hero.HT, null, 5,
				value -> setMaxHP( hero, clamp( value, 1, MAX_VALUE ) ) );
		addNumber( "level", Icons.get( Icons.TALENT ), hero.lvl, null, 2,
				value -> setLevel( hero, clamp( value, 1, Hero.MAX_LEVEL ) ) );
		addNumber( "exp", Icons.get( Icons.HERO_STATS ), hero.exp, hero.exp + "/" + hero.maxExp(), 6,
				value -> hero.exp = clamp( value, 0, hero.maxExp() - 1 ) );
		addNumber( "str", new ItemSprite( ItemSpriteSheet.GREATAXE ), hero.STR, null, 3,
				value -> setStrength( hero, clamp( value, 1, 99 ) ) );
		addNumber( "gold", Icons.get( Icons.GOLD ), Dungeon.gold, null, 6,
				value -> Dungeon.gold = clamp( value, 0, MAX_VALUE ) );
		addNumber( "energy", Icons.get( Icons.ENERGY_SML ), Dungeon.energy, null, 6,
				value -> Dungeon.energy = clamp( value, 0, MAX_VALUE ) );
		addNumber( "obols", Icons.get( Icons.OBOL_SML ), Legacy.obols(), null, 6,
				value -> Legacy.setObols( clamp( value, 0, MAX_VALUE ) ) );

		Hunger hungerBuff = hero.buff( Hunger.class );
		int hungerNow = hungerBuff != null ? hungerBuff.hunger() : 0;
		addNumber( "hunger", new ItemSprite( ItemSpriteSheet.RATION ), hungerNow, hungerNow + "/" + (int)Hunger.STARVING, 3,
				value -> setHunger( hero, clamp( value, 0, (int)Hunger.STARVING ) ) );

		addAction( "full_heal", Icons.get( Icons.WELL_HEALTH ), () -> hero.HP = hero.HT );
		addAction( "full_belly", new ItemSprite( ItemSpriteSheet.PASTY ), () -> setHunger( hero, 0 ) );

		for (RedButton b : buttons) addToBody( b );

		layoutWindow();
	}

	private void addNumber( String key, Image icon, int current, String shown, int maxLength, IntConsumer apply ) {
		String name = Messages.get( WndDebugStats.class, key );
		RedButton button = new RedButton( name + ": " + (shown != null ? shown : Integer.toString( current )) ) {
			@Override
			protected void onClick() {
				hide();
				GameScene.show( new WndTextInput(
						name,
						Messages.get( WndDebugStats.class, key + "_desc" ),
						Integer.toString( current ),
						maxLength,
						false,
						Messages.get( WndDebugStats.class, "go" ),
						Messages.get( WndDebugStats.class, "cancel" ) ) {
					@Override
					public void onSelect( boolean positive, String text ) {
						if (positive) {
							applyInput( text, apply );
						}
						GameScene.show( new WndDebugStats() );
					}
				} );
			}
		};
		button.icon( icon );
		buttons.add( button );
	}

	private void addAction( String key, Image icon, Runnable action ) {
		RedButton button = new RedButton( Messages.get( WndDebugStats.class, key ) ) {
			@Override
			protected void onClick() {
				action.run();
				hide();
				GameScene.show( new WndDebugStats() );
			}
		};
		button.icon( icon );
		buttons.add( button );
	}

	private static void applyInput( String text, IntConsumer apply ) {
		int value;
		try {
			value = Integer.parseInt( text.trim() );
		} catch (NumberFormatException e) {
			return;
		}
		apply.accept( value );
	}

	private static int clamp( int value, int min, int max ) {
		return Math.max( min, Math.min( max, value ) );
	}

	//HTBoost가 Hero.updateHT의 유일한 영구 항이라서 차이를 이 값이 가짐
	private static void setMaxHP( Hero hero, int target ) {
		hero.HTBoost += target - hero.HT;
		hero.updateHT( false );
		hero.HT = target;
		hero.HP = Math.min( hero.HP, hero.HT );
	}

	private static void setLevel( Hero hero, int target ) {
		if (target > hero.lvl) {
			while (hero.lvl < target) {
				hero.exp = hero.maxExp();
				hero.earnExp( 0, PotionOfExperience.class );
			}
		} else if (target < hero.lvl) {
			hero.lvl = target;
			hero.exp = 0;
			hero.updateHT( false );
		}
		Item.updateQuickslot();
	}

	private static void setStrength( Hero hero, int target ) {
		hero.STR = target;
		Item.updateQuickslot();
	}

	private static void setHunger( Hero hero, int target ) {
		WellFed wellFed = hero.buff( WellFed.class );
		if (wellFed != null) wellFed.detach();

		Hunger hunger = Buff.affect( hero, Hunger.class );
		hunger.affectHunger( hunger.hunger() - target, true );
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		float y = 0;
		for (int i = 0; i < buttons.size(); i++) {
			if (i > 0) y += GAP;
			buttons.get( i ).setRect( 0, y, width, BTN_HEIGHT );
			y += BTN_HEIGHT;
		}
		return y;
	}
}

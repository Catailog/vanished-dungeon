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

import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.seedscan.Want;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.Dropdown;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;

import java.util.List;

//시드 찾기에서 고르려는 아이템 하나에 조건을 건다. 추가나 확인을 눌러야 적용된다
public class WndSeedWant extends Window {

	private static final int WIDTH = 120;
	private static final int GAP = 2;
	private static final int ROW_HEIGHT = 16;

	private static Want last, lastBefore;

	private final Class<?> type;
	//고치는 중이면 이미 고른 것, 새로 고르는 중이면 null
	private final Want before;
	private Want want;

	//PixelScene.restoreWindows에서 씀
	public WndSeedWant() {
		this( last, lastBefore );
	}

	public WndSeedWant( Want from ) {
		this( from, null );
	}

	public static WndSeedWant edit( Want chosen ) {
		return new WndSeedWant( chosen, chosen );
	}

	private WndSeedWant( Want from, Want before ) {
		super();
		this.before = before;
		want = from;
		type = from.type;
		int w = WndScaffold.clampWidth( WIDTH, PixelScene.uiCamera.width, chrome.marginHor() );

		Want plain = new Want( type );
		IconTitle title = new IconTitle( plain.sprite(), plain.title() );
		title.setRect( 0, 0, w - closeInset(), 0 );
		add( title );
		float bottom = title.bottom() + 2 * GAP;

		int highest = Want.highestLevel( type );
		if (highest > 0) {
			String[] levels = new String[highest + 1];
			levels[0] = Messages.get( this, "any" );
			for (int i = 1; i <= highest; i++) levels[i] = i == highest ? "+" + i : Messages.get( this, "at_least", i );
			bottom = addDropdown( "level", levels, want.level, w, bottom, index ->
					want = new Want( type, index, want.magic, want.uncursed ) );
		}

		List<Class<?>> magics = Want.magics( type );
		if (!magics.isEmpty()) {
			String[] names = new String[magics.size() + 1];
			names[0] = Messages.get( this, "any" );
			for (int i = 0; i < magics.size(); i++) names[i + 1] = Want.magicName( magics.get( i ) );
			bottom = addDropdown( Weapon.class.isAssignableFrom( type ) ? "enchantment" : "glyph", names, magics.indexOf( want.magic ) + 1, w, bottom, index ->
					want = new Want( type, want.level, index == 0 ? null : magics.get( index - 1 ), want.uncursed ) );
		}

		//장신구는 저주받지 않는다
		if (!Trinket.class.isAssignableFrom( type )) {
			CheckBox uncursed = new CheckBox( Messages.get( this, "uncursed" ) ) {
				@Override
				protected void onClick() {
					super.onClick();
					want = new Want( type, want.level, want.magic, checked() );
				}
			};
			uncursed.checked( want.uncursed );
			uncursed.setRect( 0, bottom + GAP, w, ROW_HEIGHT );
			add( uncursed );
			bottom = uncursed.bottom();
		}

		float half = (w - GAP) / 2f, top = bottom + 2 * GAP;
		if (before == null) {
			addButton( "add", 0, top, half, () -> WndSeedSearch.add( want ) );
			addButton( "cancel", half + GAP, top, half, () -> {} );
		} else {
			addButton( "delete", 0, top, half, () -> WndSeedSearch.remove( before ) );
			addButton( "confirm", half + GAP, top, half, () -> WndSeedSearch.replace( before, want ) );
		}
		resize( w, (int) top + ROW_HEIGHT );
	}

	private void addButton( String key, float x, float y, float w, Runnable action ) {
		RedButton button = new RedButton( Messages.get( this, key ) ) {
			@Override
			protected void onClick() {
				action.run();
				hide();
			}
		};
		button.setRect( x, y, w, ROW_HEIGHT );
		add( button );
	}

	private interface Choice {
		void made( int index );
	}

	private float addDropdown( String label, String[] options, int selected, int w, float top, Choice choice ) {
		RenderedTextBlock text = PixelScene.renderTextBlock( Messages.get( this, label ), 6 );
		text.setPos( 0, top );
		PixelScene.align( text );
		add( text );
		Dropdown dropdown = new Dropdown( options, selected ) {
			@Override
			protected void onChange( int index ) {
				choice.made( index );
			}
		};
		dropdown.setRect( 0, text.bottom() + GAP, w, ROW_HEIGHT );
		add( dropdown );
		return dropdown.bottom() + GAP;
	}

	@Override
	public Class<? extends Window> reopenedAs() {
		last = want;
		lastBefore = before;
		return super.reopenedAs();
	}
}

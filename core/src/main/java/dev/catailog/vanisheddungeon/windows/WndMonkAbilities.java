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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.MonkEnergy;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RedButton;

public class WndMonkAbilities extends WndScaffold {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 180;

	private static final int MARGIN  = 2;

	private final MonkEnergy energyBuff;

	private RedButton[] moveButtons;

	public WndMonkAbilities( MonkEnergy energyBuff ){
		super();

		this.energyBuff = energyBuff;

		header( new TextTitle( Messages.titleCase( Messages.get( this, "title" ) ) ) );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	}

	@Override
	protected float layoutBody( int width ) {
		if (moveButtons == null) {
			MonkEnergy.MonkAbility[] abilities = MonkEnergy.MonkAbility.abilities;
			moveButtons = new RedButton[abilities.length];
			for (int i = 0; i < abilities.length; i++) {
				final MonkEnergy.MonkAbility abil = abilities[i];
				String text = "_" + Messages.titleCase( abil.name() ) + " " + Messages.get( this, "energycost", abil.energyCost() ) + ":_ " + abil.desc();
				RedButton moveBtn = new RedButton( text, 6 ){
					@Override
					protected void onClick() {
						super.onClick();
						hide();
						if (abil.targetingPrompt() != null) {
							abilityBeingUsed = abil;
							GameScene.selectCell( listener );
						} else {
							abil.doAbility( Dungeon.hero, null );
						}
					}
				};
				moveBtn.leftJustify = true;
				moveBtn.multiline = true;
				moveBtn.enable( abil.usable( energyBuff ) );
				addToBody( moveBtn );
				moveButtons[i] = moveBtn;
			}
		}

		float pos = 0;
		for (RedButton moveBtn : moveButtons) {
			moveBtn.setSize( width, moveBtn.reqHeight() );
			moveBtn.setRect( 0, pos, width, moveBtn.reqHeight() );
			pos = moveBtn.bottom() + MARGIN;
		}
		return pos - MARGIN;
	}

	MonkEnergy.MonkAbility abilityBeingUsed;

	private CellSelector.Listener listener = new CellSelector.Listener() {

		@Override
		public void onSelect(Integer cell) {
			abilityBeingUsed.doAbility(Dungeon.hero, cell);
		}

		@Override
		public String prompt() {
			return abilityBeingUsed.targetingPrompt();
		}
	};

}

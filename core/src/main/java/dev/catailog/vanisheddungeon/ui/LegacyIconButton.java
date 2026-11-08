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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.HeroSelectScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.windows.WndLegacy;

public class LegacyIconButton extends IconButton {

	public static final int WIDTH = 18;
	public static final int HEIGHT = 20;

	private static final int OFF_COLOR = 0xFF8888;

	private RenderedTextBlock offLabel;
	private boolean shownOff;

	public LegacyIconButton() {
		super( Icons.get( Icons.OBOL ) );

		offLabel = PixelScene.renderTextBlock( Messages.get( LegacyButton.class, "off" ), 6 );
		offLabel.hardlight( OFF_COLOR );
		add( offLabel );
		showState();
	}

	//유산 창에서 켜고 끈 결과가 창을 닫자마자 보이게 매 프레임 확인
	@Override
	public void update() {
		super.update();
		if (shownOff == Legacy.isEnabled()) showState();
	}

	private void showState() {
		shownOff = !Legacy.isEnabled();
		offLabel.visible = shownOff;
		if (shownOff) {
			icon.brightness( 0.45f );
		} else {
			icon.resetColor();
		}
	}

	@Override
	protected void onPointerUp() {
		super.onPointerUp();
		showState();
	}

	@Override
	protected void layout() {
		super.layout();
		//부모 생성자가 아이콘을 넣으며 offLabel을 만들기 전에 한 번 부름
		if (offLabel == null) return;
		offLabel.setPos( x + width - offLabel.width(), y + height - offLabel.height() );
		PixelScene.align( offLabel );
	}

	@Override
	protected void onClick() {
		super.onClick();
		ShatteredPixelDungeon.scene().addToFront( new WndLegacy() );
	}

	@Override
	protected String hoverText() {
		return Legacy.isEnabled() ? Messages.get( HeroSelectScene.class, "legacy" )
				: Messages.get( HeroSelectScene.class, "legacy_off" );
	}
}

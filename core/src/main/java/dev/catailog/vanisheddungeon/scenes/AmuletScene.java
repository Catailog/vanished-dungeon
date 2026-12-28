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

package dev.catailog.vanisheddungeon.scenes;

import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

public class AmuletScene extends PixelScene {

	private static final int WIDTH			= 120;
	private static final int BTN_HEIGHT		= 20;
	private static final float LARGE_GAP	= 8;

	private Image amulet;

	{
		inGameScene = true;
	}

	StyledButton btnConfirm = null;

	@Override
	public void create() {
		super.create();

		RenderedTextBlock text = renderTextBlock( Messages.get(this, "text"), 8 );
		text.maxWidth( PixelScene.landscape() ? 2*WIDTH-4 : WIDTH);

		amulet = new Image( Assets.Sprites.AMULET );
		add( amulet );

		btnConfirm = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "confirm")) {
			@Override
			protected void onClick() {
				onBackPressed();
				btnConfirm.enable(false);
			}
		};
		btnConfirm.setSize( WIDTH, BTN_HEIGHT );
		add( btnConfirm );

		RectF insets = getCommonInsets();
		int w = (int) (Camera.main.width - insets.left + insets.right);
		int h = (int) (Camera.main.height - insets.top + insets.bottom);

		float height = amulet.height + LARGE_GAP + text.height() + LARGE_GAP + btnConfirm.height();

		amulet.x = insets.left + (w - amulet.width) / 2;
		amulet.y = insets.top + (h - height) / 2;
		align(amulet);

		text.setPos(insets.left + (w - text.width()) / 2, amulet.y + amulet.height + LARGE_GAP);
		align(text);
		add(text);

		btnConfirm.setPos( insets.left + (w - btnConfirm.width()) / 2, text.top() + text.height() + LARGE_GAP );

		new Flare( 8, 48 ).color( 0xFFDDBB, true ).show( amulet, 0 ).angularSpeed = +30;

		fadeIn();
	}

	@Override
	protected void onBackPressed() {
		if (btnConfirm.isActive()) {
			InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
			Game.switchScene(InterlevelScene.class);
		}
	}
	
	private float timer = 0;
	
	@Override
	public void update() {
		super.update();
		
		if ((timer -= Game.elapsed) < 0) {
			timer = Random.Float( 0.5f, 5f );
			
			add( EffectLook.speck( this, amulet.x + 10.5f, amulet.y + 5.5f, Speck.DISCOVER ) );
		}
	}
}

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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TitleButton;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.SkinnedBlock;

public class WndStory extends WndScaffold {

	private static final int WIDTH_P = 125;
	private static final int WIDTH_L = 180;

	private static final int RUNE_WIDTH = 8;
	private static final int RUNE_HEIGHT = 10;
	private static final int BAND_INSET = 2;

	private final SkinnedBlock runesTop;
	private final SkinnedBlock runesBottom;

	private IconTitle ttl;
	private final RenderedTextBlock tf;

	private float appearDelay;
	private float disappearDelay;

	public WndStory( String text ) {
		this( null, null, text );
	}

	public WndStory( Image icon, String title, String text ) {
		super( Chrome.get( Chrome.Type.SCROLL ) );

		runesTop = new SkinnedBlock( RUNE_WIDTH, RUNE_HEIGHT, Assets.Interfaces.RUNE_BAND );
		add( runesTop );
		runesBottom = new SkinnedBlock( RUNE_WIDTH, RUNE_HEIGHT, Assets.Interfaces.RUNE_BAND );
		add( runesBottom );

		if (icon != null && title != null) {
			ttl = new IconTitle( icon, title );
			ttl.tfLabel.hardlight( TitleButton.COLOR_LIT );
			header( ttl );
		}

		tf = PixelScene.renderTextBlock( text, 6 );
		addToBody( tf );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	}

	@Override
	protected float layoutBody( int width ) {
		tf.maxWidth( width );
		tf.setPos( 0, 0 );
		return tf.height();
	}

	@Override
	public void resize( int w, int h ) {
		super.resize( w, h );

		int room = w + chrome.marginHor() - 2*BAND_INSET;
		int bandWidth = room / RUNE_WIDTH * RUNE_WIDTH;
		float left = -chrome.marginLeft() + (chrome.marginHor() + w - bandWidth) / 2f;

		runesTop.size( bandWidth, RUNE_HEIGHT );
		runesTop.x = left;
		runesTop.y = -chrome.marginTop() + BAND_INSET;
		PixelScene.align( runesTop );

		runesBottom.size( bandWidth, RUNE_HEIGHT );
		runesBottom.x = left;
		runesBottom.y = h + chrome.marginBottom() - BAND_INSET - RUNE_HEIGHT;
		PixelScene.align( runesBottom );
	}

	public WndStory setDelays( float appearDelay, float disappearDelay ) {
		this.appearDelay = appearDelay;
		if (appearDelay > 0) {
			setStoryVisible( false );
		}
		this.disappearDelay = disappearDelay;
		return this;
	}

	private void setStoryVisible( boolean v ) {
		dim.visible = shadow.visible = chrome.visible = runesTop.visible = runesBottom.visible = tf.visible = v;
		if (ttl != null) ttl.visible = v;
	}

	@Override
	public void onBackPressed() {
		if (canClose()) {
			super.onBackPressed();
		}
	}

	@Override
	protected boolean canClose() {
		return appearDelay <= 0 && disappearDelay <= 0;
	}

	@Override
	public void update() {
		super.update();

		if (appearDelay > 0) {
			appearDelay -= Game.elapsed;
			if (appearDelay <= 0) {
				setStoryVisible( true );
			}
		} else if (disappearDelay > 0) {
			disappearDelay -= Game.elapsed;
		}
	}
}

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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

public class WndStory extends WndScaffold {

	private static final int WIDTH_P = 125;
	private static final int WIDTH_L = 180;

	private IconTitle ttl;
	private final RenderedTextBlock tf;

	private float appearDelay;
	private float disappearDelay;

	public WndStory( String text ) {
		this( null, null, text );
	}

	public WndStory( Image icon, String title, String text ) {
		super( Chrome.get( Chrome.Type.SCROLL ) );

		if (icon != null && title != null) {
			ttl = new IconTitle( icon, title );
			ttl.tfLabel.invert();
			header( ttl );
		}

		tf = PixelScene.renderTextBlock( text, 6 );
		tf.invert();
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

	public WndStory setDelays( float appearDelay, float disappearDelay ) {
		this.appearDelay = appearDelay;
		if (appearDelay > 0) {
			setStoryVisible( false );
		}
		this.disappearDelay = disappearDelay;
		return this;
	}

	private void setStoryVisible( boolean v ) {
		shadow.visible = chrome.visible = tf.visible = v;
		if (ttl != null) ttl.visible = v;
	}

	@Override
	public void onBackPressed() {
		if (appearDelay <= 0 && disappearDelay <= 0) {
			super.onBackPressed();
		}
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

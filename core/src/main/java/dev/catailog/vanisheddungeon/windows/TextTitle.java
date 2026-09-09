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

import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.ui.Component;

class TextTitle extends Component {

	static final int FONT_SIZE  = 9;
	static final int MIN_HEIGHT = 16;

	private final RenderedTextBlock text;

	TextTitle( String label ) {
		super();
		text = PixelScene.renderTextBlock( FONT_SIZE );
		text.text( label );
		text.hardlight( Window.TITLE_COLOR );
		text.setHightlighting( false );
		add( text );
	}

	@Override
	protected void layout() {
		text.maxWidth( (int) width );
		text.setPos( x, MIN_HEIGHT > text.height() ? y + (MIN_HEIGHT - text.height()) / 2f : y );
		PixelScene.align( text );
		height = Math.max( MIN_HEIGHT, text.height() );
	}
}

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

import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.scenes.SupporterScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

public class WndVictoryCongrats extends WndScaffold {

	private final RenderedTextBlock intro;
	private final Image chalImg;
	private final RenderedTextBlock chalTxt;
	private final Image seedImg;
	private final RenderedTextBlock seedTxt;
	private final Image dailyImg;
	private final RenderedTextBlock dailyTxt;
	private final RenderedTextBlock finalTxt;

	public WndVictoryCongrats() {
		super();

		header( new IconTitle( new ItemSprite( ItemSpriteSheet.AMULET ), Messages.get( WndVictoryCongrats.class, "title" ) ) );

		intro = PixelScene.renderTextBlock( Messages.get( this, "start_text" ), 6 );
		addToBody( intro );

		chalImg = Icons.CHALLENGE_COLOR.get();
		addToBody( chalImg );
		chalTxt = PixelScene.renderTextBlock( Messages.get( this, "challenges" ), 6 );
		addToBody( chalTxt );

		seedImg = new ItemSprite( ItemSpriteSheet.SEED_SUNGRASS );
		addToBody( seedImg );
		seedTxt = PixelScene.renderTextBlock( Messages.get( this, "custom_seeds" ), 6 );
		addToBody( seedTxt );

		dailyImg = Icons.CALENDAR.get();
		dailyImg.hardlight( 0.5f, 1f, 2f );
		addToBody( dailyImg );
		dailyTxt = PixelScene.renderTextBlock( Messages.get( this, "dailies" ), 6 );
		addToBody( dailyTxt );

		finalTxt = PixelScene.renderTextBlock(
				Messages.get( this, "thank_you" ) + " " + Messages.get( this, "support_prompt" ), 6 );
		addToBody( finalTxt );

		final RedButton btnSupport = new RedButton( Messages.get( this, "support" ) ) {
			@Override
			protected void onClick() {
				VanishedDungeon.switchScene( SupporterScene.class );
			}
		};
		btnSupport.icon( Icons.SUPPORT.get() );

		final RedButton btnClose = new RedButton( Messages.get( this, "close" ) ) {
			@Override
			protected void onClick() {
				hide();
			}
		};
		btnClose.icon( Icons.EXIT.get() );

		Component foot = new Component() {
			@Override
			protected void layout() {
				btnSupport.setRect( this.x, this.y, this.width / 2, 18 );
				btnClose.setRect( this.x + this.width / 2 + 1, this.y, this.width / 2 - 1, 18 );
				height = 18;
			}
		};
		foot.add( btnSupport );
		foot.add( btnClose );
		footer( foot );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? 180 : 120;
	}

	@Override
	protected float layoutBody( int width ) {
		intro.maxWidth( width );
		intro.setPos( 0, 0 );

		float h = intro.bottom() + 6;
		h = iconRow( width, chalImg, chalTxt, h );
		h = iconRow( width, seedImg, seedTxt, h );
		h = iconRow( width, dailyImg, dailyTxt, h );

		finalTxt.maxWidth( width );
		finalTxt.setPos( 0, h );
		return finalTxt.bottom() + 4;
	}

	private float iconRow( int width, Image img, RenderedTextBlock txt, float y ) {
		img.y = y;
		img.x = (16 - img.width()) / 2f;
		PixelScene.align( img );

		txt.maxWidth( width - 16 );
		txt.setPos( 16, y );

		if (txt.height() > img.height()) {
			img.y = y + (txt.height() - img.height()) / 2f;
			PixelScene.align( img );
		}

		return y + Math.max( img.height(), txt.height() ) + 6;
	}

	@Override
	public void onBackPressed() {
		//do nothing
	}

	@Override
	protected boolean hasCloseButton() {
		return false;
	}
}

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

import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.effects.BadgeBanner;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

public class WndBadge extends WndScaffold {

	private static final int WIDTH  = 125;
	private static final int MARGIN = 4;

	private final Image icon;
	private final RenderedTextBlock title;
	private final RenderedTextBlock info;
	private final int badgeImage;
	private final boolean unlocked;

	public WndBadge( Badges.Badge badge, boolean unlocked ) {
		super();
		this.unlocked = unlocked;
		this.badgeImage = badge.image;

		icon = BadgeBanner.image( badge.image );
		icon.scale.set( 2 );
		if (!unlocked) icon.brightness( 0.4f );
		addToBody( icon );

		title = PixelScene.renderTextBlock( badge.title(), 9 );
		title.align( RenderedTextBlock.CENTER_ALIGN );
		title.hardlight( unlocked ? TITLE_COLOR : 0x888822 );
		addToBody( title );

		String desc = badge.desc();
		String unlock = Badges.showCompletionProgress( badge );
		if (unlock != null) desc += unlock;

		info = PixelScene.renderTextBlock( desc, 6 );
		info.align( RenderedTextBlock.CENTER_ALIGN );
		if (!unlocked) {
			info.hardlight( 0x888888 );
			info.setHightlighting( true, 0x888822 );
		}
		addToBody( info );

		layoutWindow();

		if (unlocked) BadgeBanner.highlight( icon, badgeImage );

		PointerArea blocker = new PointerArea( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				onBackPressed();
			}
		};
		blocker.camera = PixelScene.uiCamera;
		add( blocker );
	}

	@Override
	protected int fixedWidth() {
		return WIDTH;
	}

	@Override
	protected float layoutBody( int width ) {
		icon.x = (width - icon.width()) / 2f;
		icon.y = 0;
		PixelScene.align( icon );

		title.maxWidth( width );
		title.setPos( (width - title.width()) / 2f, icon.y + icon.height() + MARGIN );
		PixelScene.align( title );

		info.maxWidth( width );
		info.setPos( (width - info.width()) / 2f, title.bottom() + MARGIN );
		PixelScene.align( info );

		return info.bottom();
	}
}

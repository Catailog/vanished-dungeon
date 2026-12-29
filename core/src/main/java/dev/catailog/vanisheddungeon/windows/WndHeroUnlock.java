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

import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroUnlock;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.ObolAmount;
import dev.catailog.vanisheddungeon.ui.ObolButton;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;

//잠긴 영웅을 고르면 뜨는 창. 해금하는 방법을 모두 적고, 오볼로 열 수 있으면 값을 적은 단추를 둔다
public class WndHeroUnlock extends WndScaffold {

	private static final int BTN_HEIGHT    = 20;
	private static final int BTN_GAP       = 2;
	private static final int PARAGRAPH_GAP = 6;

	private final ObolAmount balance;
	private final RenderedTextBlock text;

	public WndHeroUnlock( final HeroClass hero, final Runnable onBought ) {
		super();

		header( new IconTitle( Icons.get( hero ), Messages.titleCase( hero.heroName() ) ) );

		balance = new ObolAmount( Legacy.obols(), 6 );
		addToBody( balance );

		text = PixelScene.renderTextBlock( hero.shortDesc() + "\n\n" + ways( hero ), 6 );
		addToBody( text );

		RedButton info = new RedButton( Messages.get( this, "info" ) ) {
			@Override
			protected void onClick() {
				VanishedDungeon.scene().addToFront( new WndHeroInfo( hero ) );
			}
		};
		if (hero.obolPrice() == 0) {
			footer( new ButtonRow( BTN_HEIGHT, BTN_GAP, info ), BTN_HEIGHT );
			layoutWindow();
			return;
		}
		ObolButton buy = new ObolButton( hero.obolPrice() ) {
			@Override
			protected void onClick() {
				if (Legacy.buyHero( hero )) {
					hide();
					onBought.run();
				}
			}
		};
		buy.enable( hero.obolPrice() <= Legacy.obols() );
		footer( new ButtonRow( BTN_HEIGHT, BTN_GAP, info, buy ), BTN_HEIGHT );

		layoutWindow();
	}

	private static String ways( HeroClass hero ) {
		HeroUnlock[] ways = hero.unlocks();
		StringBuilder text = new StringBuilder( Messages.get( WndHeroUnlock.class, ways.length > 1 ? "any_of" : "one" ) );
		for (HeroUnlock way : ways) text.append( "\n- " ).append( way.desc() );
		return text.toString();
	}

	@Override
	protected float layoutBody( int width ) {
		balance.setPos( 0, 0 );
		text.maxWidth( width );
		text.setPos( 0, balance.bottom() + PARAGRAPH_GAP );
		return text.bottom();
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}
}

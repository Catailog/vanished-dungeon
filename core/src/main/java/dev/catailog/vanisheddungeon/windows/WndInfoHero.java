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

import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.ui.RedButton;
import com.watabou.noosa.Image;

public class WndInfoHero extends WndTitledMessage {

	public WndInfoHero( Hero hero, Image icon, CellNotes notes ) {
		super( new IconTitle( icon, Messages.titleCase( hero.name() ) ), desc( hero ), notes, false );

		RedButton btnInfo = new RedButton( Messages.get( WndInfoHero.class, "hero_info" ) ) {
			@Override
			protected void onClick() {
				hide();
				GameScene.show( new WndHero() );
			}
		};
		footer( new ButtonRow( 16, 2, btnInfo ), 16 );

		layoutWindow();
	}

	//변장 중이면 보이는 직업의 이름과 생김새를 쓴다
	private static String desc( Hero hero ) {
		HeroClass shown = HeroSprite.look( hero );
		String className = shown == hero.heroClass ? hero.className() : shown.title();
		String look = shown.look();
		return look == null ? className : className + "\n\n" + look;
	}
}

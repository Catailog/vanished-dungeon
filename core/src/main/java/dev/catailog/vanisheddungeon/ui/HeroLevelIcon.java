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

import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

public class HeroLevelIcon extends Component {

	private final Image icon;
	private final BitmapText level;

	public HeroLevelIcon( HeroClass heroClass, HeroSubClass subClass, HeroMastery mastery, int lvl, int color ) {
		icon = new Image( Icons.get( heroClass, subClass, mastery ) );
		if (heroClass == HeroClass.ROGUE && subClass == HeroSubClass.NONE) {
			//cloak of shadows needs to be brightened a bit
			icon.brightness( 2f );
		}
		add( icon );

		level = new BitmapText( PixelScene.pixelFont );
		if (lvl != 0) {
			level.text( Integer.toString( lvl ) );
			level.measure();
			level.hardlight( color );
			add( level );
		}

		width = height = IconBox.SIZE;
	}

	@Override
	protected void layout() {
		IconBox.place( icon, level, x, y );
	}
}

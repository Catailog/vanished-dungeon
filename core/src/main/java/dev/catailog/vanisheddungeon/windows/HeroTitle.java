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

import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.scenes.RankingsScene;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.ui.HeroLevelIcon;
import dev.catailog.vanisheddungeon.ui.IconBox;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.Locale;

public class HeroTitle extends Component {

	private static final int GAP = 2;
	private static final int TEXT_GAP = 3;

	private final Image avatar;
	private final HeroLevelIcon classLevel;
	private final RenderedTextBlock name;
	private RenderedTextBlock className;

	private HeroTitle( Image avatar, HeroClass cls, HeroSubClass subClass, HeroMastery mastery,
	                   int level, int levelColor, String className ) {
		this.avatar = avatar;
		add( avatar );

		classLevel = new HeroLevelIcon( cls, subClass, mastery, level, levelColor );
		add( classLevel );

		name = PixelScene.renderTextBlock( cls.heroName().toUpperCase( Locale.ENGLISH ), 9 );
		name.hardlight( Window.TITLE_COLOR );
		add( name );

		this.className = PixelScene.renderTextBlock( Messages.titleCase( className ), 6 );
		this.className.hardlight( 0xCCCCCC );
		add( this.className );
	}

	//아이콘을 기록의 직업으로 그리므로 변장한 이름이 아니라 영웅 자신의 직업 이름을 쓴다.
	//영웅 자료를 읽지 못한 기록은 hero가 null이다
	public static HeroTitle of( Rankings.Record rec, Hero hero ) {
		return new HeroTitle( HeroSprite.avatar( rec.heroClass, rec.armorTier ), rec.heroClass, rec.subClass(), rec.mastery(), rec.herolevel,
				RankingsScene.Record.textColor( rec.win, 0 ),
				hero != null ? hero.className() : rec.heroClass.title() );
	}

	//변장 중이면 모습과 맞게 변장한 직업으로 보인다
	public static HeroTitle of( Hero hero ) {
		HeroClass look = HeroSprite.look( hero );
		boolean disguised = look != hero.heroClass;
		return new HeroTitle( HeroSprite.avatar( hero ), look,
				disguised ? HeroSubClass.NONE : hero.subClass, disguised ? HeroMastery.NONE : hero.mastery, hero.lvl,
				RankingsScene.Record.textColor( false, 0 ),
				disguised ? look.title() : hero.className() );
	}

	@Override
	protected void layout() {
		IconBox.center( avatar, x, y );
		classLevel.setPos( x + IconBox.SIZE + GAP, y );

		float left = classLevel.right() + GAP;
		int maxWidth = (int)(x + width - left);
		name.maxWidth( maxWidth );
		float textHeight = name.height();
		if (className != null) {
			className.maxWidth( maxWidth );
			textHeight += TEXT_GAP + className.height();
		}
		height = Math.max( IconBox.SIZE, textHeight );

		name.setPos( left, y + (height - textHeight) / 2f );
		PixelScene.align( name );
		if (className != null) {
			className.setPos( left, name.bottom() + TEXT_GAP );
			PixelScene.align( className );
		}
	}
}

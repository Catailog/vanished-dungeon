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

import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.debug.TalentHud;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.BuffIcon;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TalentIcon;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndInspectHud extends WndScaffold {

	private final RenderedTextBlock talentText;
	private final ArrayList<Row> rows = new ArrayList<>();

	public WndInspectHud( Talent talent ) {
		this( talent, Talent.iconClass() );
	}

	public WndInspectHud( Talent talent, HeroClass cls ) {
		super();
		header( new IconTitle( new TalentIcon( talent, cls ), Messages.titleCase( talent.title() ) ) );

		talentText = PixelScene.renderTextBlock( talent.desc( false ), 6 );
		addToBody( talentText );

		for (TalentHud.Hud hud : TalentHud.of( talent )) {
			Row row = new Row( hud );
			rows.add( row );
			addToBody( row );
		}

		layoutWindow();
	}

	@Override
	protected float layoutBody( int width ) {
		talentText.maxWidth( width );
		talentText.setPos( 0, 0 );
		float y = talentText.height() + GAP * 2;
		for (Row row : rows) {
			row.setRect( 0, y, width, 0 );
			y += row.height() + GAP * 2;
		}
		return y - GAP * 2;
	}

	private static class Row extends Component {

		private final BuffIcon large;
		private final BuffIcon small;
		private final RenderedTextBlock text;

		Row( TalentHud.Hud hud ) {
			super();

			Buff buff = hud.make();
			int icon = iconOf( buff );

			large = new BuffIcon( icon, true );
			small = new BuffIcon( icon, false );
			tint( buff, large );
			tint( buff, small );
			add( large );
			add( small );

			text = PixelScene.renderTextBlock( label( hud, buff ), 6 );
			add( text );
		}

		private static int iconOf( Buff buff ) {
			try {
				return buff.icon();
			} catch (Throwable t) {
				return dev.catailog.vanisheddungeon.ui.BuffIndicator.UPGRADE;
			}
		}

		private static void tint( Buff buff, BuffIcon icon ) {
			try {
				buff.tintIcon( icon );
			} catch (Throwable ignored) {
			}
		}

		private static String label( TalentHud.Hud hud, Buff buff ) {
			String target = Messages.get( WndInspectHud.class, "target_" + hud.target.name().toLowerCase() );
			String name;
			String desc;
			try {
				name = buff.name();
			} catch (Throwable t) {
				name = hud.buff.getSimpleName();
			}
			try {
				desc = buff.desc();
			} catch (Throwable t) {
				desc = "";
			}
			return Messages.get( WndInspectHud.class, "row", target, name ) + ( desc.isEmpty() ? "" : "\n" + desc );
		}

		@Override
		protected void layout() {
			large.x = x;
			large.y = y;
			small.x = large.x + large.width() + 2;
			small.y = y + ( large.height() - small.height() ) / 2f;

			float textX = small.x + small.width() + 3;
			text.maxWidth( (int) ( width - ( textX - x ) ) );
			text.setPos( textX, y );

			height = Math.max( large.height(), text.height() );
		}
	}

}

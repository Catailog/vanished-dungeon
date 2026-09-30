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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.TalentIcon;
import com.watabou.utils.Callback;

public class WndInfoTalent extends WndTitledMessage {

	public WndInfoTalent( Talent talent, int points, final TalentButtonCallback buttonCallback ) {
		this( talent, points, buttonCallback, Talent.iconClass() );
	}

	public WndInfoTalent( Talent talent, int points, final TalentButtonCallback buttonCallback, HeroClass cls ) {
		super( titleFor( talent, points, cls ), talent.desc( metaDesc( talent, buttonCallback ) ), buttonCallback == null );

		if (buttonCallback != null) {
			RedButton button = new RedButton( buttonCallback.prompt() ) {
				@Override
				protected void onClick() {
					super.onClick();
					hide();
					buttonCallback.call();
				}
			};
			button.icon( Icons.get( Icons.TALENT ) );
			footer( button, 18 );
			layoutWindow();
		}
	}

	private static IconTitle titleFor( Talent talent, int points, HeroClass cls ) {
		String title = Messages.titleCase( talent.title() );
		if (points > 0) {
			title += " +" + points;
		}
		return new IconTitle( new TalentIcon( talent, cls ), title );
	}

	private static boolean metaDesc( Talent talent, TalentButtonCallback buttonCallback ) {
		return (buttonCallback != null && buttonCallback.metamorphDesc())
				|| (Dungeon.hero != null && Dungeon.hero.metamorphedTalents.containsValue( talent ));
	}

	public static abstract class TalentButtonCallback implements Callback {

		public abstract String prompt();

		public boolean metamorphDesc(){
			return false;
		}

	}

}

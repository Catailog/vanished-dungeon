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
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.TalentIcon;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;

public class WndInfoTalent extends WndTitledMessage {

	private static final int BUTTON_HEIGHT = 18;
	private static final int BUTTON_GAP = 2;

	public WndInfoTalent( Talent talent, int points, final TalentButtonCallback buttonCallback ) {
		this( talent, points, buttonCallback, Talent.iconClass() );
	}

	public WndInfoTalent( Talent talent, int points, final TalentButtonCallback buttonCallback, HeroClass cls ) {
		this( talent, points, buttonCallback, cls, talent.hasAbominationForm() && GravekeeperTalents.abominationForm() );
	}

	//흉물용 모습이 있는 특성은 흉물을 부리기 전에 두 모습을 단추로 바꿔 볼 수 있다
	private WndInfoTalent( final Talent talent, final int points, final TalentButtonCallback buttonCallback,
						   final HeroClass cls, final boolean abomination ) {
		super( titleFor( talent, points, cls, abomination ), talent.desc( abomination ),
				buttonCallback == null && !canToggle( talent ) );

		RedButton toggle = null;
		if (canToggle( talent )) {
			toggle = new RedButton( Messages.get( WndInfoTalent.class, abomination ? "show_minion" : "show_abomination" ) ) {
				@Override
				protected void onClick() {
					super.onClick();
					hide();
					Window other = new WndInfoTalent( talent, points, buttonCallback, cls, !abomination );
					if (VanishedDungeon.scene() instanceof GameScene) {
						GameScene.show( other );
					} else {
						VanishedDungeon.scene().addToFront( other );
					}
				}
			};
		}

		RedButton upgrade = null;
		if (buttonCallback != null) {
			upgrade = new RedButton( buttonCallback.prompt() ) {
				@Override
				protected void onClick() {
					super.onClick();
					hide();
					buttonCallback.call();
				}
			};
			upgrade.icon( Icons.get( Icons.TALENT ) );
		}

		if (toggle != null || upgrade != null) {
			final RedButton top = toggle != null ? toggle : upgrade;
			final RedButton bottom = toggle != null ? upgrade : null;
			Component buttons = new Component() {
				@Override
				protected void layout() {
					top.setRect( x, y, width, BUTTON_HEIGHT );
					if (bottom != null) bottom.setRect( x, y + BUTTON_HEIGHT + BUTTON_GAP, width, BUTTON_HEIGHT );
				}
			};
			buttons.add( top );
			if (bottom != null) buttons.add( bottom );
			footer( buttons, bottom != null ? 2 * BUTTON_HEIGHT + BUTTON_GAP : BUTTON_HEIGHT );
			layoutWindow();
		}
	}

	private static boolean canToggle( Talent talent ) {
		return talent.hasAbominationForm() && !GravekeeperTalents.abominationForm();
	}

	private static IconTitle titleFor( Talent talent, int points, HeroClass cls, boolean abomination ) {
		String title = Messages.titleCase( talent.title( abomination ) );
		if (points > 0) {
			title += " +" + points;
		}
		TalentIcon icon = abomination ? new TalentIcon( talent.abominationIcon() ) : new TalentIcon( talent, cls );
		return new IconTitle( icon, title );
	}

	public static abstract class TalentButtonCallback implements Callback {

		public abstract String prompt();

	}

}

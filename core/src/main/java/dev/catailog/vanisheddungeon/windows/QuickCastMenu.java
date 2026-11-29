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
import dev.catailog.vanisheddungeon.actors.buffs.QuickSpell;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.items.QuickCastSlot;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.ui.RightClickMenu;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

public class QuickCastMenu {

	private QuickCastMenu() {
	}

	private static String quickSpellText( Hero hero, QuickCast cast ) {
		return Messages.get( QuickCastMenu.class, QuickSpell.isSet( hero, cast ) ? "quick_spell_clear" : "quick_spell_set" );
	}


	public static void register( final Window owner, final QuickCast cast ) {
		final Hero hero = Dungeon.hero;
		GameScene.show( new WndOptions( new HeroIcon( cast.quickIcon() ), Messages.titleCase( cast.name() ),
				Messages.get( QuickCastMenu.class, "prompt" ), quickSpellText( hero, cast ), Messages.get( QuickCastMenu.class, "quickslot_set" ) ) {
			@Override
			protected void onSelect( int index ) {
				owner.hide();
				if (index == 0) QuickSpell.toggle( hero, cast );
				else chooseSlot( cast );
			}
		} );
	}

	private static void chooseSlot( final QuickCast cast ) {
		QuickSlotButton.chooseSlot( Messages.get( QuickCastMenu.class, "choose_slot" ), new QuickSlotButton.SlotChooser() {
			@Override
			public void onSlot( int slot ) {
				QuickCastSlot.put( cast, slot );
			}
		} );
	}

	public static void menu( Component button, final Window owner, final QuickCast cast, final Runnable use, final Runnable info ) {
		final Hero hero = Dungeon.hero;
		RightClickMenu menu = new RightClickMenu( new HeroIcon( cast.quickIcon() ), Messages.titleCase( cast.name() ),
				Messages.get( QuickCastMenu.class, "use" ), Messages.get( QuickCastMenu.class, "info" ),
				quickSpellText( hero, cast ), Messages.get( QuickCastMenu.class, "quickslot_set" ) ) {
			@Override
			public void onSelect( int index ) {
				switch (index) {
					case 0:
						use.run();
						break;
					case 1:
						info.run();
						break;
					case 2:
						owner.hide();
						QuickSpell.toggle( hero, cast );
						break;
					case 3:
						owner.hide();
						chooseSlot( cast );
						break;
				}
			}
		};
		button.parent.addToFront( menu );
		menu.camera = button.camera();
		PointF mousePos = PointerEvent.currentHoverPos();
		mousePos = menu.camera.screenToCamera( (int)mousePos.x, (int)mousePos.y );
		menu.setPos( mousePos.x - 3, mousePos.y - 3 );
	}
}

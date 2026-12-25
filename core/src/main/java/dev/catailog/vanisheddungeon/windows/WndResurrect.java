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

import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Ankh;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.ui.RedButton;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

public class WndResurrect extends WndScaffold {

	private static final int BTN_HEIGHT	= 20;
	private static final float BTN_GAP  = 10;

	private static final int BTN_SIZE	= 36;

	public static Object instance;

	private final ItemButton btnItem1;
	private final ItemButton btnItem2;

	//화면을 돌리면 창이 새로 만들어지므로, 고른 것은 창이 아니라 여기에 둔다
	private static Hero chooser;
	private static Item kept1;
	private static Item kept2;
	private static boolean choosingFirst;

	RedButton btnContinue;

	//배낭 속 앙크가 되살릴 때는 그 앙크, 유산 부활일 때는 null
	private final Ankh ankh;

	//마검은 저주로 손에서 떨어지지 않으므로 첫 칸에 고정하고 바꿀 수 없다
	private static boolean swordLocked() {
		return Dungeon.hero.belongings.weapon() instanceof EvilSword;
	}

	public WndResurrect( final Ankh ankh ) {
		this( ankh, new ItemSprite( ankh.image(), null ), "title", "message" );
	}

	public static WndResurrect forLegacy() {
		return new WndResurrect( null, Icons.get( Icons.OBOL ), "legacy_title", "legacy_message" );
	}

	private WndResurrect( final Ankh ankh, Image icon, String titleKey, String messageKey ) {

		super();

		instance = this;
		this.ankh = ankh;
		if (chooser != Dungeon.hero) {
			chooser = Dungeon.hero;
			kept1 = chooser.belongings.weapon();
			kept2 = chooser.belongings.armor();
		}

		header( new IconTitle( icon, Messages.titleCase(Messages.get(this, titleKey)) ) );
		textBody( Messages.get(this, messageKey) );

		btnItem1 = new ItemButton() {
			@Override
			protected void onClick() {
				if (swordLocked()) {
					GameScene.show( swordLockedWindow( Dungeon.hero.belongings.weapon() ) );
					return;
				}
				choosingFirst = true;
				GameScene.selectItem( itemSelector );
			}
		};

		btnItem2 = new ItemButton() {
			@Override
			protected void onClick() {
				choosingFirst = false;
				GameScene.selectItem( itemSelector );
			}
		};
		showKept();

		btnContinue = new RedButton( Messages.get(this, "confirm") ) {
			@Override
			protected void onClick() {
				if (kept1 == null || kept2 == null){
					GameScene.show(new WndOptions(Icons.WARNING.get(),
							Messages.get(WndResurrect.class, "warn_title"),
							Messages.get(WndResurrect.class, "warn_body"),
							Messages.get(WndResurrect.class, "warn_yes"),
							Messages.get(WndResurrect.class, "warn_no")){
						@Override
						protected void onSelect(int index) {
							if (index == 0){
								resurrect();
							}
						}
					});
				} else {
					resurrect();
				}
			}
		};

		final CenteredRow items = new CenteredRow( BTN_SIZE, (int) BTN_GAP, btnItem1, btnItem2 );
		Component itemsAndConfirm = new Component() {
			@Override
			protected void layout() {
				items.setRect( x, y, width, BTN_SIZE );
				btnContinue.setRect( x, items.bottom() + BTN_GAP, width, BTN_HEIGHT );
				height = btnContinue.bottom() - y;
			}
		};
		itemsAndConfirm.add( items );
		itemsAndConfirm.add( btnContinue );
		footer( itemsAndConfirm );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	private void resurrect(){
		hide();

		if (ankh != null) {
			Statistics.ankhsUsed++;
			Catalog.countUse(Ankh.class);
			ankh.detach(Dungeon.hero.belongings.backpack);
		} else {
			Statistics.legacyRevivePending = false;
		}

		//지난번에 지켰던 것은 이번에 고르지 않았으면 잃는다
		for (Item item : Dungeon.hero.belongings) item.keptThoughLostInvent = false;
		if (kept1 != null) kept1.keptThoughLostInvent = true;
		if (kept2 != null) kept2.keptThoughLostInvent = true;
		chooser = null;
		kept1 = kept2 = null;

		InterlevelScene.mode = InterlevelScene.Mode.RESURRECT;
		Game.switchScene( InterlevelScene.class );
	}

	private void showKept() {
		if (kept1 == null) btnItem1.clear();
		else               btnItem1.item( kept1 );
		if (kept2 == null) btnItem2.clear();
		else               btnItem2.item( kept2 );
	}

	private static final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(WndResurrect.class, "prompt");
		}

		@Override
		public boolean itemSelectable(Item item) {
			//cannot select ankhs or bags or equippable items that aren't equipped
			return !(item instanceof Ankh || item instanceof Bag) && !(swordLocked() && item == kept1);
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null || !(instance instanceof WndResurrect)) return;

			if (choosingFirst) {
				kept1 = item;
				if (kept2 == item) kept2 = null;
			} else {
				kept2 = item;
				if (kept1 == item) kept1 = null;
			}
			((WndResurrect) instance).showKept();
		}
	};
	
	@Override
	public void destroy() {
		super.destroy();
		instance = null;
	}
	
	@Override
	public void onBackPressed() {
	}

	@Override
	protected boolean hasCloseButton() {
		return false;
	}

	public static Window swordLockedWindow( Item sword ) {
		return new WndTitledMessage( new ItemSprite( sword ), Messages.get( WndResurrect.class, "sword_locked_title" ),
				Messages.get( WndResurrect.class, "sword_locked" ) );
	}
}

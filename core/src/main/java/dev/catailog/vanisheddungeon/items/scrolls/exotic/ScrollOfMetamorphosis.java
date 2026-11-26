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

package dev.catailog.vanisheddungeon.items.scrolls.exotic;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.SecondHeart;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.scrolls.InventoryScroll;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTransmutation;
import dev.catailog.vanisheddungeon.items.weapon.melee.MagesStaff;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.CenteredRow;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndScaffold;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ScrollOfMetamorphosis extends ExoticScroll {

	public static final int CHOICES = 2;

	{
		icon = ItemSpriteSheet.Icons.SCROLL_METAMORPH;

		talentFactor = 2f;
	}

	protected static boolean identifiedByUse = false;

	@Override
	public void doRead() {
		if (!isKnown()) {
			identify();
			curItem = detach(curUser.belongings.backpack);
			identifiedByUse = true;
		} else {
			identifiedByUse = false;
		}
		GameScene.selectItem(itemSelector);
	}

	public static boolean usableOn( Item item ){
		return ScrollOfTransmutation.canTransmute(item)
				&& !(item instanceof Potion) && !(item instanceof Scroll) && !(item instanceof MagesStaff);
	}

	//아이템이 될 수 있는 것들. 이 층에선 게임을 몇 번 다시 불러와도 같아서 다시 읽어도 리롤 불가
	public static ArrayList<Item> options( Item item ){
		ArrayList<Item> options = new ArrayList<>();
		Random.pushGenerator(Dungeon.seedCurDepth() + item.getClass().getName().hashCode());
			for (int tries = 0; tries < 50 && options.size() < CHOICES; tries++){
				Item option = ScrollOfTransmutation.changeItem(item);
				if (option == null) break;
				boolean repeated = false;
				for (Item other : options){
					if (other.getClass() == option.getClass()) repeated = true;
				}
				if (repeated) discard(option);
				else          options.add(option);
			}
		Random.popGenerator();
		return options;
	}

	public static void discard( Item option ){
		Generator.undoDrop(option);
		if (option instanceof SecondHeart) Dungeon.LimitedDrops.SECOND_HEART.count = 0;
	}

	private void confirmCancelation() {
		GameScene.show( new WndOptions(new ItemSprite(this),
				Messages.titleCase(name()),
				Messages.get(InventoryScroll.class, "warning"),
				Messages.get(InventoryScroll.class, "yes"),
				Messages.get(InventoryScroll.class, "no") ) {
			@Override
			protected void onSelect( int index ) {
				switch (index) {
					case 0:
						curUser.spendAndNext( TIME_TO_READ );
						identifiedByUse = false;
						break;
					case 1:
						GameScene.selectItem(itemSelector);
						break;
				}
			}
			public void onBackPressed() {}

			@Override
			protected boolean hasCloseButton() {
				return false;
			}
		} );
	}

	protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(ScrollOfMetamorphosis.class, "inv_title");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return null;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return usableOn(item);
		}

		@Override
		public void onSelect( Item item ) {
			if (!(curItem instanceof ScrollOfMetamorphosis)){
				return;
			}

			if (item != null) {
				if (!identifiedByUse) {
					curItem.detach(curUser.belongings.backpack);
				}
				identifiedByUse = false;

				ArrayList<Item> options = options(item);
				((ScrollOfMetamorphosis) curItem).readAnimation();
				Sample.INSTANCE.play(Assets.Sounds.READ);
				if (options.isEmpty()){
					GLog.n(Messages.get(ScrollOfTransmutation.class, "nothing"));
				} else {
					GameScene.show(new WndChoose(curItem, item, options));
				}

			} else if (identifiedByUse && !((ScrollOfMetamorphosis) curItem).anonymous) {
				((ScrollOfMetamorphosis) curItem).confirmCancelation();

			} else if (((ScrollOfMetamorphosis) curItem).anonymous) {
				curUser.spendAndNext(TIME_TO_READ);
			}
		}
	};

	public static class WndChoose extends WndScaffold {

		private static final int BTN_SIZE = 32;
		private static final int BTN_GAP = 5;

		private final Item item;
		private final ArrayList<Item> options;

		public WndChoose( Item scroll, Item item, ArrayList<Item> options ){
			super();

			this.item = item;
			this.options = options;

			IconTitle title = new IconTitle(scroll);
			title.color(TITLE_COLOR);
			header(title);

			textBody(Messages.get(ScrollOfMetamorphosis.class, "choose_desc"));

			ItemButton[] buttons = new ItemButton[options.size()];
			for (int i = 0; i < buttons.length; i++){
				buttons[i] = new ItemButton(){
					@Override
					protected void onClick() {
						GameScene.show(new OptionWindow(item()));
					}
				};
				buttons[i].item(options.get(i));
			}
			footer(new CenteredRow(BTN_SIZE, BTN_GAP, buttons), BTN_SIZE);

			layoutWindow();
		}

		@Override
		protected int fixedWidth() {
			return WIDTH_MIN;
		}

		@Override
		public void onBackPressed() {}

		@Override
		protected boolean hasCloseButton() {
			return false;
		}

		private void choose( Item option ){
			hide();
			for (Item other : options){
				if (other != option) discard(other);
			}
			ScrollOfTransmutation.finishChange(item, option);
		}

		private class OptionWindow extends WndInfoItem {

			public OptionWindow( Item option ) {
				super(option, false);
				confirmCancelFooter(() -> choose(option));
				layoutWindow();
			}
		}
	}
}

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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.artifacts.SecondHeart;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.scrolls.InventoryScroll;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTransmutation;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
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
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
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
			Buff.affect(curUser, Choice.class).scroll = (ScrollOfMetamorphosis) curItem;
		} else {
			identifiedByUse = false;
		}
		GameScene.selectItem(itemSelector);
	}

	public static boolean usableOn( Item item ){
		return ScrollOfTransmutation.canTransmute(item)
				&& !(item instanceof Potion) && !(item instanceof Scroll);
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
		//유물과 장신구만 덱에서 뽑는다. 덱을 쓰지 않은 것까지 돌려놓으면 그 종류가 던전에 더 나온다
		if (option instanceof Artifact || option instanceof Trinket) Generator.undoDrop(option);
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
					Buff.detach(curUser, Choice.class);
					GLog.w(Messages.get(ScrollOfTransmutation.class, "nothing"));
				} else {
					Buff.affect(curUser, Choice.class).set((ScrollOfMetamorphosis) curItem, item, options);
					GameScene.show(new WndChoose(curItem, item, options));
				}

			} else if (identifiedByUse && !((ScrollOfMetamorphosis) curItem).anonymous) {
				((ScrollOfMetamorphosis) curItem).confirmCancelation();

			} else if (((ScrollOfMetamorphosis) curItem).anonymous) {
				curUser.spendAndNext(TIME_TO_READ);
			}
		}
	};

	//메아리가 울리면 아이템을 고르는 창이 다시 열리므로, 아이템을 바꾼 뒤에 불러야 그 창에 바뀐 아이템이 나온다
	private static void finishReading( Item scroll ){
		((ScrollOfMetamorphosis) scroll).readAnimation();
		Sample.INSTANCE.play(Assets.Sounds.READ);
	}

	//고르기 전에 주문서는 이미 가방에서 빠졌다. 고르는 동안 게임이 꺼지면, 후보를 뽑은 뒤에는 같은 후보로 이어서 고르고 뽑기 전에는 주문서를 돌려받는다
	public static class Choice extends Buff {

		private ScrollOfMetamorphosis scroll;
		private Item item;
		private ArrayList<Item> options = new ArrayList<>();

		private int savedPlace;
		private Class<?> savedClass;

		void set( ScrollOfMetamorphosis scroll, Item item, ArrayList<Item> options ){
			this.scroll = scroll;
			this.item = item;
			this.options = options;
		}

		//이어 한 뒤 다시 열 창. 후보를 뽑기 전이었거나 바꿀 아이템을 찾지 못하면 null
		public WndChoose window(){
			if (options.isEmpty()){
				detach();
				scroll.collect();
				return null;
			}
			if (item == null) item = itemAt(savedPlace);
			if (item == null || item.getClass() != savedClass){
				detach();
				return null;
			}
			curUser = Dungeon.hero;
			curItem = scroll;
			return new WndChoose(scroll, item, options);
		}

		private static int placeOf( Item item ){
			int place = 0;
			for (Item held : Dungeon.hero.belongings){
				if (held == item) return place;
				place++;
			}
			return -1;
		}

		private static Item itemAt( int place ){
			for (Item held : Dungeon.hero.belongings){
				if (place-- == 0) return held;
			}
			return null;
		}

		private static final String SCROLL = "scroll";
		private static final String ANONYMOUS = "anonymous";
		private static final String ECHO = "echo";
		private static final String TALENT_CHANCE = "talent_chance";
		private static final String PLACE = "place";
		private static final String ITEM_CLASS = "item_class";
		private static final String OPTIONS = "options";

		@Override
		public void storeInBundle( Bundle bundle ){
			super.storeInBundle(bundle);
			//불러온 뒤 창을 열기 전에 다시 저장하면 바꿀 아이템을 아직 찾지 않았다
			bundle.put(PLACE, item == null ? savedPlace : placeOf(item));
			bundle.put(ITEM_CLASS, item == null ? savedClass : item.getClass());
			bundle.put(OPTIONS, options);
			bundle.put(SCROLL, scroll);
			bundle.put(ANONYMOUS, scroll.anonymous);
			bundle.put(ECHO, scroll.echo);
			bundle.put(TALENT_CHANCE, scroll.talentChance);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ){
			super.restoreFromBundle(bundle);
			savedPlace = bundle.getInt(PLACE);
			savedClass = bundle.getClass(ITEM_CLASS);
			for (Bundlable option : bundle.getCollection(OPTIONS)) options.add((Item) option);
			scroll = (ScrollOfMetamorphosis) bundle.get(SCROLL);
			if (bundle.getBoolean(ANONYMOUS)) scroll.anonymize();
			scroll.echo = bundle.getBoolean(ECHO);
			scroll.talentChance = bundle.getFloat(TALENT_CHANCE);
		}
	}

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
			Buff.detach(Dungeon.hero, Choice.class);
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

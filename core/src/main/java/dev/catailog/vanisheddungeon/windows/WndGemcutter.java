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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.GlyphTarget;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Crystal;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.ui.RedButton;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class WndGemcutter extends WndBlacksmith {

	public WndGemcutter( Blacksmith cutter, Hero hero ) {
		super( cutter, hero );
	}

	@Override
	protected ArrayList<RedButton> rewardButtons() {
		ArrayList<RedButton> buttons = new ArrayList<>();
		buttons.add(pickaxeButton());
		buttons.add(resonanceButton());
		buttons.add(recastButton());
		buttons.add(upgradeButton());
		buttons.add(smithButton());
		buttons.add(cashOutButton());
		return buttons;
	}

	private static int resonanceCost(){
		return 500 + 1000*Blacksmith.Quest.resonances;
	}

	private static int recastCost(){
		return 500 + 1000*Blacksmith.Quest.recasts;
	}

	private static void pushSeed( int salt ){
		Random.pushGenerator( Dungeon.seedCurDepth() + 7919L*salt );
	}

	private RedButton resonanceButton(){
		RedButton resonance = new RedButton(Messages.get(this, "resonance", resonanceCost()), 6){
			@Override
			protected void onClick() {
				GameScene.selectItem(new ResonanceSelector());
			}
		};
		resonance.enable(Blacksmith.Quest.favor >= resonanceCost());
		return resonance;
	}

	private RedButton recastButton(){
		RedButton recast = new RedButton(Messages.get(this, "recast", recastCost()), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndRecast(troll, WndGemcutter.this));
			}
		};
		recast.enable(Blacksmith.Quest.favor >= recastCost());
		return recast;
	}

	private class ResonanceSelector extends WndBag.ItemSelector {

		@Override
		public String textPrompt() {
			return Messages.get(WndGemcutter.class, "resonance_prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return (item instanceof Weapon || item instanceof Armor || GlyphTarget.sealSelectable(item))
					&& item.isIdentified() && !item.cursed;
		}

		@Override
		public void onSelect(Item item) {
			if (item instanceof Weapon){
				offerEnchantments((Weapon) item);
			} else if (item != null){
				GlyphTarget.chooseFor(item, this::offerGlyphs, null);
			}
		}

		private void offerEnchantments(Weapon weapon) {
			Class<? extends Weapon.Enchantment> current = weapon.enchantment != null ? weapon.enchantment.getClass() : null;
			Weapon.Enchantment[] offers = new Weapon.Enchantment[2];
			pushSeed(2*Blacksmith.Quest.resonances + 1);
			offers[0] = Weapon.Enchantment.random(current);
			offers[1] = Weapon.Enchantment.random(current, offers[0].getClass());
			Random.popGenerator();

			Crystal.describeFor(weapon, offers);

			String[] names = new String[2];
			for (int i = 0; i < 2; i++) names[i] = offers[i].name(weapon.trueName());
			offer(names, offers[0].desc(), offers[1].desc(), index -> weapon.enchant(offers[index]));
		}

		private void offerGlyphs(GlyphTarget target) {
			Class<? extends Armor.Glyph> current = target.current() != null ? target.current().getClass() : null;
			Armor.Glyph[] offers = new Armor.Glyph[2];
			pushSeed(2*Blacksmith.Quest.resonances + 1);
			offers[0] = target.roll(current);
			offers[1] = target.roll(current, offers[0].getClass());
			Random.popGenerator();

			String[] names = new String[2];
			for (int i = 0; i < 2; i++) names[i] = offers[i].name(target.item().trueName());
			offer(names, offers[0].desc(), offers[1].desc(), index -> target.inscribe(offers[index]));
		}

		private void offer(String[] names, String desc1, String desc2, Resonance resonance) {
			GameScene.show(new WndOptions(
					troll.sprite(),
					Messages.titleCase( troll.name() ),
					Messages.get(WndGemcutter.class, "resonance_choose", names[0], desc1, names[1], desc2),
					Messages.titleCase(names[0]),
					Messages.titleCase(names[1])
			){
				@Override
				protected void onSelect(int index) {
					resonance.take(index);

					Blacksmith.Quest.favor -= resonanceCost();
					Blacksmith.Quest.resonances++;

					WndGemcutter.this.hide();

					Sample.INSTANCE.play(Assets.Sounds.EVOKE);
					Item.evoke( Dungeon.hero );
					Item.updateQuickslot();

					removeLandmarkIfDone();
				}
			});
		}
	}

	private interface Resonance {
		void take( int index );
	}

	public static class WndRecast extends WndScaffold {

		private static final int BTN_SIZE	= 32;
		private static final float BTN_GAP	= 5;

		//화면을 돌리면 창이 새로 만들어지므로, 고른 것은 창이 아니라 여기에 둔다
		private static WndRecast current;
		private static Blacksmith smith;
		private static Item first;
		private static Item second;
		private static boolean choosingFirst;

		private final ItemButton btnItem1;
		private final ItemButton btnItem2;
		private final RedButton btnRecast;

		//PixelScene.restoreWindows에서 씀. 뒤에 있던 세공사 창은 돌아오지 않는다
		public WndRecast() {
			this( smith, null, first, second );
		}

		public WndRecast( Blacksmith cutter, WndGemcutter wndParent ) {
			this( cutter, wndParent, null, null );
		}

		private WndRecast( Blacksmith cutter, final WndGemcutter wndParent, Item item1, Item item2 ) {
			super();

			current = this;
			smith = cutter;
			first = item1;
			second = item2;

			header( new IconTitle( cutter.sprite(), Messages.titleCase( cutter.name() ) ) );
			textBody( Messages.get(WndGemcutter.class, "recast_message") );

			btnItem1 = new ItemButton() {
				@Override
				protected void onClick() {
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

			btnRecast = new RedButton( Messages.get(WndGemcutter.class, "recast_confirm") ) {
				@Override
				protected void onClick() {
					hide();
					GameScene.show(new WndRecastChoice(cutter, wndParent, (Ring) first, (Ring) second));
				}
			};
			showChosen();

			final CenteredRow items = new CenteredRow( BTN_SIZE, (int) BTN_GAP, btnItem1, btnItem2 );
			Component itemsAndConfirm = new Component() {
				@Override
				protected void layout() {
					items.setRect( x, y, width, BTN_SIZE );
					btnRecast.setRect( x, items.bottom() + BTN_GAP, width, 20 );
					height = btnRecast.bottom() - y;
				}
			};
			itemsAndConfirm.add( items );
			itemsAndConfirm.add( btnRecast );
			footer( itemsAndConfirm );

			layoutWindow();
		}

		@Override
		protected int fixedWidth() {
			return WIDTH_MIN;
		}

		private void showChosen() {
			btnItem1.item( first );
			btnItem2.item( second );
			btnRecast.enable( first != null && second != null && first != second );
		}

		private static final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

			@Override
			public String textPrompt() {
				return Messages.get(WndGemcutter.class, "recast_prompt");
			}

			@Override
			public Class<?extends Bag> preferredBag(){
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable(Item item) {
				return item instanceof Ring && item.isIdentified() && !item.cursed;
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null) return;
				if (choosingFirst) first = item;
				else               second = item;
				current.showChosen();
			}
		};
	}

	private static class WndRecastChoice extends WndScaffold {

		private static final int BTN_SIZE	= 28;
		private static final int BTN_GAP	= 4;

		private final Item[] choices = new Item[2];

		public WndRecastChoice( Blacksmith cutter, WndGemcutter wndParent, Ring first, Ring second ) {
			super();

			header( new IconTitle( cutter.sprite(), Messages.titleCase( cutter.name() ) ) );
			textBody( Messages.get(WndGemcutter.class, "recast_choose") );

			pushSeed(2*Blacksmith.Quest.recasts + 2);
			choices[0] = newRing(first.getClass(), second.getClass());
			choices[0].level(Math.max(first.trueLevel(), second.trueLevel()));
			Artifact artifact = Generator.randomArtifact();
			if (artifact != null){
				choices[1] = artifact;
			} else {
				choices[1] = newRing(first.getClass(), second.getClass(), choices[0].getClass());
				choices[1].level(choices[0].trueLevel());
			}
			Random.popGenerator();

			for (Item i : choices){
				i.cursed = false;
			}

			ItemButton[] buttons = new ItemButton[2];
			for (int i = 0; i < 2; i++){
				final Item choice = choices[i];
				buttons[i] = new ItemButton(){
					@Override
					protected void onClick() {
						GameScene.show(new TakeWindow(choice, first, second, wndParent));
					}
				};
				buttons[i].item(choice);
			}
			footer( new CenteredRow(BTN_SIZE, BTN_GAP, buttons) );

			layoutWindow();
		}

		@Override
		protected int fixedWidth() {
			return WIDTH_MIN;
		}

		@Override
		public void hide() {
			super.hide();
			if (!taken){
				for (Item i : choices){
					if (i instanceof Artifact) Generator.undoDrop(i);
				}
			}
		}

		private boolean taken = false;

		private static Ring newRing( Class... toAvoid ){
			Ring ring;
			boolean avoided;
			do {
				ring = (Ring) Generator.randomUsingDefaults(Generator.Category.RING);
				avoided = false;
				for (Class c : toAvoid){
					if (ring.getClass() == c) avoided = true;
				}
			} while (avoided);
			return ring;
		}

		private class TakeWindow extends WndInfoItem {

			public TakeWindow( Item choice, Ring first, Ring second, WndGemcutter wndParent ) {
				super(choice, false);
				confirmCancelFooter( () -> {
					for (Ring melted : new Ring[]{first, second}){
						if (melted.isEquipped(Dungeon.hero)){
							((EquipableItem) melted).doUnequip(Dungeon.hero, false);
						}
						melted.detach(Dungeon.hero.belongings.backpack);
					}

					for (Item other : choices){
						if (other != choice && other instanceof Artifact){
							Generator.undoDrop(other);
						}
					}
					taken = true;

					Blacksmith.Quest.favor -= recastCost();
					Blacksmith.Quest.recasts++;

					choice.identify(false);
					Sample.INSTANCE.play(Assets.Sounds.EVOKE);
					Item.evoke( Dungeon.hero );
					if (choice.doPickUp( Dungeon.hero )) {
						Item.gained( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", choice.name())) , false );
					} else {
						Dungeon.level.drop( choice, Dungeon.hero.pos ).sprite.drop();
					}

					WndRecastChoice.this.hide();
					wndParent.hide();

					removeLandmarkIfDone();
				} );
				layoutWindow();
			}
		}
	}

	public static class WndCraft extends WndSmith {

		public WndCraft( Blacksmith cutter ){
			super( cutter );
		}
	}
}

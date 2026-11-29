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
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndBlacksmith extends WndScaffold {

	private static final int WIDTH_L = 180;

	private static final int GAP  = 2;

	protected final Blacksmith troll;
	private final Hero hero;

	private RenderedTextBlock message;
	private RedButton[] questButtons;

	public WndBlacksmith( Blacksmith troll, Hero hero ) {
		super();

		this.troll = troll;
		this.hero = hero;

		header( new IconTitle( troll.sprite(), Messages.titleCase( troll.name() ) ) );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		if (message == null) {
			message = PixelScene.renderTextBlock( Messages.get(this, "prompt", Blacksmith.Quest.favor), 6 );
			addToBody( message );
		}
		message.maxWidth( width );
		message.setPos( 0, 0 );

		if (questButtons == null) {
			questButtons = rewardButtons().toArray(new RedButton[0]);
			for (RedButton b : questButtons) {
				addToBody( b );
			}
		}

		float pos = message.bottom() + 3*GAP;
		for (RedButton b : questButtons){
			b.leftJustify = true;
			b.multiline = true;
			b.setSize(width, b.reqHeight());
			b.setRect(0, pos, width, b.reqHeight());
			b.enable(b.active); //화면에도 반영되게
			pos = b.bottom() + GAP;
		}

		return pos;
	}

	protected ArrayList<RedButton> rewardButtons(){
		ArrayList<RedButton> buttons = new ArrayList<>();
		buttons.add(pickaxeButton());
		buttons.add(reforgeButton());
		buttons.add(hardenButton());
		buttons.add(upgradeButton());
		buttons.add(smithButton());
		buttons.add(cashOutButton());
		return buttons;
	}

	protected static void removeLandmarkIfDone(){
		if (!Blacksmith.Quest.rewardsAvailable()){
			Notes.remove( Blacksmith.Quest.landmark() );
		}
	}

	protected RedButton pickaxeButton(){
		int pickaxeCost = Blacksmith.Quest.freePickaxe ? 0 : 250;
		RedButton pickaxe = new RedButton(Messages.get(this, "pickaxe", pickaxeCost), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.this, "pickaxe_verify") + (pickaxeCost == 0 ? "\n\n" + Messages.get(WndBlacksmith.this, "pickaxe_free") : ""),
						Messages.get(WndBlacksmith.this, "pickaxe_yes"),
						Messages.get(WndBlacksmith.this, "pickaxe_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							if (Blacksmith.Quest.pickaxe instanceof Pickaxe) {
								((Pickaxe) Blacksmith.Quest.pickaxe).keptSinceReturned = pickaxeCost == 0
									&& Dungeon.hero.buff(AscensionChallenge.class) == null;
							}
							if (Blacksmith.Quest.pickaxe.doPickUp( Dungeon.hero )) {
								Item.gained( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", Blacksmith.Quest.pickaxe.name()) ), false );
							} else {
								Dungeon.level.drop( Blacksmith.Quest.pickaxe, Dungeon.hero.pos ).sprite.drop();
							}
							Blacksmith.Quest.favor -= pickaxeCost;
							Blacksmith.Quest.pickaxe = null;
							WndBlacksmith.this.hide();

							removeLandmarkIfDone();
						}
					}
				});
			}
		};
		pickaxe.enable(Blacksmith.Quest.pickaxe != null && Blacksmith.Quest.favor >= pickaxeCost);
		return pickaxe;
	}

	protected RedButton reforgeButton(){
		int reforgecost = 500 + 1000*Blacksmith.Quest.reforges;
		RedButton reforge = new RedButton(Messages.get(this, "reforge", reforgecost), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndReforge(troll, WndBlacksmith.this));
			}
		};
		reforge.enable(Blacksmith.Quest.favor >= reforgecost);
		return reforge;
	}

	protected RedButton hardenButton(){
		int hardenCost = 500 + 1000*Blacksmith.Quest.hardens;
		RedButton harden = new RedButton(Messages.get(this, "harden", hardenCost), 6){
			@Override
			protected void onClick() {
				GameScene.selectItem(new HardenSelector());
			}
		};
		harden.enable(Blacksmith.Quest.favor >= hardenCost);
		return harden;
	}

	protected RedButton upgradeButton(){
		int upgradeCost = 1000 + 1000*Blacksmith.Quest.upgrades;
		RedButton upgrade = new RedButton(Messages.get(this, "upgrade", upgradeCost), 6){
			@Override
			protected void onClick() {
				GameScene.selectItem(new UpgradeSelector());
			}
		};
		upgrade.enable(Blacksmith.Quest.favor >= upgradeCost);
		return upgrade;
	}

	protected RedButton smithButton(){
		RedButton smith = new RedButton(Messages.get(this, "smith", 2000), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.this, "smith_verify"),
						Messages.get(WndBlacksmith.this, "smith_yes"),
						Messages.get(WndBlacksmith.this, "smith_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							Blacksmith.Quest.favor -= 2000;
							Blacksmith.Quest.smiths++;
							WndBlacksmith.this.hide();
							GameScene.show(troll.smithWindow());
						}
					}
				});
			}
		};
		smith.enable(Blacksmith.Quest.favor >= 2000);
		return smith;
	}

	protected RedButton cashOutButton(){
		RedButton cashOut = new RedButton(Messages.get(this, "cashout"), 6){
			@Override
			protected void onClick() {
				GameScene.show(new WndOptions(
						troll.sprite(),
						Messages.titleCase( troll.name() ),
						Messages.get(WndBlacksmith.this, "cashout_verify", Blacksmith.Quest.favor),
						Messages.get(WndBlacksmith.this, "cashout_yes"),
						Messages.get(WndBlacksmith.this, "cashout_no")
				){
					@Override
					protected void onSelect(int index) {
						if (index == 0){
							new Gold(Blacksmith.Quest.favor).doPickUp(Dungeon.hero, Dungeon.hero.pos);
							Blacksmith.Quest.favor = 0;
							WndBlacksmith.this.hide();
						}
					}
				});
			}
		};
		cashOut.enable(Blacksmith.Quest.favor > 0);
		return cashOut;
	}

	protected static class WndReforge extends WndScaffold {

		private static final int BTN_SIZE	= 32;
		private static final float BTN_GAP	= 5;

		private ItemButton btnPressed;

		private ItemButton btnItem1;
		private ItemButton btnItem2;
		private RedButton btnReforge;

		public WndReforge( Blacksmith troll, final Window wndParent ) {
			super();

			header( new IconTitle( troll.sprite(), Messages.titleCase( troll.name() ) ) );
			textBody( Messages.get(this, "message") );

			btnItem1 = new ItemButton() {
				@Override
				protected void onClick() {
					btnPressed = btnItem1;
					GameScene.selectItem( itemSelector );
				}
			};

			btnItem2 = new ItemButton() {
				@Override
				protected void onClick() {
					btnPressed = btnItem2;
					GameScene.selectItem( itemSelector );
				}
			};

			btnReforge = new RedButton( Messages.get(this, "reforge") ) {
				@Override
				protected void onClick() {

					Item first, second;
					if (btnItem1.item().trueLevel() >= btnItem2.item().trueLevel()) {
						first = btnItem1.item();
						second = btnItem2.item();
					} else {
						first = btnItem2.item();
						second = btnItem1.item();
					}

					Sample.INSTANCE.play( Assets.Sounds.EVOKE );
					ScrollOfUpgrade.upgrade( Dungeon.hero );
					Item.evoke( Dungeon.hero );

					if (second.isEquipped( Dungeon.hero )) {
						((EquipableItem)second).doUnequip( Dungeon.hero, false );
					}
					second.detachAll( Dungeon.hero.belongings.backpack );

					if (second instanceof Armor){
						BrokenSeal seal = ((Armor) second).checkSeal();
						if (seal != null){
							Dungeon.level.drop( seal, Dungeon.hero.pos );
						}
					} else if (second instanceof MissileWeapon){
						Buff.affect(Dungeon.hero, MissileWeapon.UpgradedSetTracker.class)
								.levelThresholds.put(((MissileWeapon) second).setID, Integer.MAX_VALUE);
					}

					//preserves enchant/glyphs if present
					if (first instanceof Weapon && ((Weapon) first).hasGoodEnchant()){
						((Weapon) first).upgrade(true);
					} else if (first instanceof Armor && ((Armor) first).hasGoodGlyph()){
						((Armor) first).upgrade(true);
					} else {
						first.upgrade();
					}
					Badges.validateItemLevelAquired( first );
					Item.updateQuickslot();

					Blacksmith.Quest.favor -= 500 + 1000*Blacksmith.Quest.reforges;
					Blacksmith.Quest.reforges++;

					removeLandmarkIfDone();

					hide();
					if (wndParent != null){
						wndParent.hide();
					}
				}
			};
			btnReforge.enable( false );

			final CenteredRow items = new CenteredRow( BTN_SIZE, (int) BTN_GAP, btnItem1, btnItem2 );
			Component itemsAndConfirm = new Component() {
				@Override
				protected void layout() {
					items.setRect( x, y, width, BTN_SIZE );
					btnReforge.setRect( x, items.bottom() + BTN_GAP, width, 20 );
					height = btnReforge.bottom() - y;
				}
			};
			itemsAndConfirm.add( items );
			itemsAndConfirm.add( btnReforge );
			footer( itemsAndConfirm );

			layoutWindow();
		}

		@Override
		protected int fixedWidth() {
			return WIDTH_MIN;
		}

		protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

			@Override
			public String textPrompt() {
				return Messages.get(WndReforge.class, "prompt");
			}

			@Override
			public Class<?extends Bag> preferredBag(){
				return Belongings.Backpack.class;
			}

			@Override
			public boolean itemSelectable(Item item) {
				return item.isIdentified() && !item.cursed && item.isUpgradable();
			}

			@Override
			public void onSelect( Item item ) {
				if (item != null && btnPressed.parent != null) {
					btnPressed.item(item);

					Item item1 = btnItem1.item();
					Item item2 = btnItem2.item();

					//need 2 items
					if (item1 == null || item2 == null) {
						btnReforge.enable(false);

					//both of the same type
					} else if (item1.getClass() != item2.getClass()) {
						btnReforge.enable(false);

					//and not the literal same item
					} else if (item1 == item2) {
						btnReforge.enable(false);

					} else {
						btnReforge.enable(true);
					}
				}
			}
		};

	}

	private class HardenSelector extends WndBag.ItemSelector {

		@Override
		public String textPrompt() {
			return Messages.get(this, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item.isUpgradable()
					&& item.isIdentified() && !item.cursed
					&& ((item instanceof Weapon && !((Weapon) item).enchantHardened)
					|| (item instanceof Armor && !((Armor) item).glyphHardened));
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				if (item instanceof Weapon){
					((Weapon) item).enchantHardened = true;
				} else if (item instanceof Armor){
					((Armor) item).glyphHardened = true;
				}

				Blacksmith.Quest.favor -= 500 + 1000*Blacksmith.Quest.hardens;
				Blacksmith.Quest.hardens++;

				WndBlacksmith.this.hide();

				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				Item.evoke( Dungeon.hero );

				removeLandmarkIfDone();
			}
		}
	}

	private class UpgradeSelector extends WndBag.ItemSelector {

		@Override
		public String textPrompt() {
			return Messages.get(this, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item.isUpgradable()
					&& item.isIdentified()
					&& !item.cursed
					&& item.level() < 2;
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				item.upgrade();
				int upgradeCost = 1000 + 1000*Blacksmith.Quest.upgrades;
				Blacksmith.Quest.favor -= upgradeCost;
				Blacksmith.Quest.upgrades++;

				WndBlacksmith.this.hide();

				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				ScrollOfUpgrade.upgrade( Dungeon.hero );
				Item.evoke( Dungeon.hero );

				Badges.validateItemLevelAquired( item );

				removeLandmarkIfDone();

				Catalog.countUse(item.getClass());
			}
		}
	}

	public static class WndSmith extends WndScaffold {

		private static final int BTN_SIZE	= 28;
		private static final int BTN_GAP	= 4;

		private RenderedTextBlock message;
		private ItemButton[] buttons;
		private CenteredRow buttonRow;

		public WndSmith( Blacksmith troll ){
			super();

			header( new IconTitle( troll.sprite(), Messages.titleCase( troll.name() ) ) );

			if (Blacksmith.Quest.smithRewards == null || Blacksmith.Quest.smithRewards.isEmpty()){
				Blacksmith.Quest.generateRewards(false);
			}

			layoutWindow();
		}

		@Override
		protected int fixedWidth() {
			return WIDTH_MIN;
		}

		@Override
		protected float layoutBody( int width ) {
			if (message == null) {
				message = PixelScene.renderTextBlock( Messages.get(this, "prompt"), 6 );
				addToBody( message );
			}
			message.maxWidth(width);
			message.setPos(0, 0);

			if (buttonRow == null) {
				buttons = new ItemButton[Blacksmith.Quest.smithRewards.size()];
				int i = 0;
				for (Item item : Blacksmith.Quest.smithRewards){
					ItemButton btnReward = new ItemButton(){
						@Override
						protected void onClick() {
							GameScene.show(new RewardWindow(item()));
						}
					};
					btnReward.item( item );
					buttons[i++] = btnReward;
				}
				buttonRow = new CenteredRow(BTN_SIZE, BTN_GAP, buttons);
				addToBody( buttonRow );
			}

			buttonRow.setRect(0, message.bottom() + BTN_GAP, width, 0);

			return buttonRow.bottom();
		}

		@Override
		public void onBackPressed() {
			//do nothing
		}

		@Override
		protected boolean hasCloseButton() {
			return false;
		}

		private class RewardWindow extends WndInfoItem {

			public RewardWindow( Item item ) {
				super(item, false);
				confirmCancelFooter( () -> {
					if (item instanceof Weapon && Blacksmith.Quest.smithEnchant != null){
						((Weapon) item).enchant(Blacksmith.Quest.smithEnchant);
					} else if (item instanceof Armor && Blacksmith.Quest.smithGlyph != null){
						((Armor) item).inscribe(Blacksmith.Quest.smithGlyph);
					}

					item.identify(false);
					Sample.INSTANCE.play(Assets.Sounds.EVOKE);
					Item.evoke( Dungeon.hero );
					if (item.doPickUp( Dungeon.hero )) {
						Item.gained( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", item.name())) , false );
					} else {
						Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
					}
					WndSmith.this.hide();
					Blacksmith.Quest.smithRewards = null;

					removeLandmarkIfDone();
				} );
				layoutWindow();
			}
		}

	}

}

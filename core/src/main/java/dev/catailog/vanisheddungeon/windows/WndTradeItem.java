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

import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Shopkeeper;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.MasterThievesArmband;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.CurrencyIndicator;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;

public class WndTradeItem extends WndInfoItem {

	private static final float GAP		= 2;

	private WndBag owner;

	private boolean selling = false;

	private Item sellItem;
	private Shopkeeper sellShop;

	private RenderedTextBlock warn;
	private RedButton[] sellButtons;

	private Heap buyHeap;
	private RedButton btnBuy;
	private RedButton btnSteal;

	//selling
	public WndTradeItem( final Item item, WndBag owner ) {

		super(item, false);

		selling = true;

		this.owner = owner;
		this.sellItem = item;

		for (Char ch : Actor.chars()){
			if (ch instanceof Shopkeeper){
				sellShop = (Shopkeeper) ch;
				break;
			}
		}

		layoutWindow();
	}

	//buying
	public WndTradeItem( final Heap heap ) {

		super(heap, false);

		selling = false;
		CurrencyIndicator.showGold = true;

		this.buyHeap = heap;

		layoutWindow();
	}

	@Override
	protected float layoutBody( int width ) {
		float pos = super.layoutBody(width);

		if (selling) {
			final Item item = sellItem;
			final Shopkeeper finalShop = sellShop;

			if (sellButtons == null) {
				if (item.quantity() == 1 || (item instanceof MissileWeapon && item.isUpgradable())) {

					if (item instanceof MissileWeapon && ((MissileWeapon) item).extraThrownLeft){
						warn = PixelScene.renderTextBlock(Messages.get(WndUpgrade.class, "thrown_dust"), 6);
						warn.hardlight(CharSprite.WARNING);
						addToBody(warn);
					}

					RedButton btnSell = new RedButton( Messages.get(this, "sell", Shopkeeper.payout( item )) ) {
						@Override
						protected void onClick() {
							sell( item, finalShop);
							hide();
						}
					};
					btnSell.icon(new ItemSprite(ItemSpriteSheet.GOLD));
					addToBody( btnSell );
					sellButtons = new RedButton[]{ btnSell };

				} else {

					int priceAll= item.value();
					RedButton btnSell1 = new RedButton( Messages.get(this, "sell_1", Shopkeeper.payout( priceAll / item.quantity() )) ) {
						@Override
						protected void onClick() {
							sellOne( item, finalShop );
							hide();
						}
					};
					btnSell1.icon(new ItemSprite(ItemSpriteSheet.GOLD));
					addToBody( btnSell1 );
					RedButton btnSellAll = new RedButton( Messages.get(this, "sell_all", Shopkeeper.payout( priceAll ) ) ) {
						@Override
						protected void onClick() {
							sell( item, finalShop );
							hide();
						}
					};
					btnSellAll.icon(new ItemSprite(ItemSpriteSheet.GOLD));
					addToBody( btnSellAll );
					sellButtons = new RedButton[]{ btnSell1, btnSellAll };

				}
			}

			if (warn != null) {
				warn.maxWidth(width);
				warn.setPos(0, pos + GAP);
				pos = warn.bottom();
			}
			for (RedButton b : sellButtons) {
				b.multiline = true;
				b.setSize(width, 100);
				b.setRect(0, pos + GAP, width, b.reqHeight());
				pos = b.bottom();
			}

		} else {
			final Heap heap = buyHeap;
			final Item item = heap.peek();

			if (btnBuy == null) {
				final int price = Shopkeeper.sellPrice( item );

				btnBuy = new RedButton( Messages.get(this, "buy", price) ) {
					@Override
					protected void onClick() {
						hide();
						buy( heap );
					}
				};
				btnBuy.icon(new ItemSprite(ItemSpriteSheet.GOLD));
				btnBuy.enable( GamblerTalents.canAfford( Dungeon.hero, price ) );
				addToBody( btnBuy );

				final MasterThievesArmband.Thievery thievery = Dungeon.hero.buff(MasterThievesArmband.Thievery.class);
				if (thievery != null && thievery.isWorking() && thievery.chargesToUse(item) > 0) {
					final float chance = thievery.stealChance(item);
					final int chargesToUse = thievery.chargesToUse(item);
					btnSteal = new RedButton(Messages.get(this, "steal", Math.min(100, (int) (chance * 100)), chargesToUse), 6) {
						@Override
						protected void onClick() {
							if (chance >= 1){
								thievery.steal(item);
								Hero hero = Dungeon.hero;
								Item pickedUp = heap.pickUp();
								hide();

								if (!pickedUp.doPickUp(hero)) {
									Dungeon.level.drop(pickedUp, heap.pos).sprite.drop();
								}
							} else {
								GameScene.show(new WndOptions(new ItemSprite(ItemSpriteSheet.ARTIFACT_ARMBAND),
										Messages.titleCase(Messages.get(MasterThievesArmband.class, "name")),
										Messages.get(WndTradeItem.class, "steal_warn"),
										Messages.get(WndTradeItem.class, "steal_warn_yes"),
										Messages.get(WndTradeItem.class, "steal_warn_no")){
									@Override
									protected void onSelect(int index) {
										super.onSelect(index);
										if (index == 0){
											if (thievery.steal(item)) {
												Hero hero = Dungeon.hero;
												Item pickedUp = heap.pickUp();
												WndTradeItem.this.hide();

												if (!pickedUp.doPickUp(hero)) {
													Dungeon.level.drop(pickedUp, heap.pos).sprite.drop();
												}
											} else {
												for (Mob mob : Dungeon.level.mobs) {
													if (mob instanceof Shopkeeper) {
														mob.yell(Messages.get(mob, "thief"));
														((Shopkeeper) mob).flee();
														break;
													}
												}
												WndTradeItem.this.hide();
											}
										}
									}
								});
							}
						}
					};
					addToBody( btnSteal );
				}
			}

			btnBuy.multiline = true;
			btnBuy.setSize(width, 100);
			btnBuy.setRect( 0, pos + GAP, width, btnBuy.reqHeight() );
			pos = btnBuy.bottom();

			if (btnSteal != null) {
				btnSteal.multiline = true;
				btnSteal.setSize(width, 100);
				btnSteal.setRect(0, pos + 1, width, btnSteal.reqHeight());
				pos = btnSteal.bottom();
			}
		}

		return pos;
	}

	@Override
	public void destroy() {
		super.destroy();
		CurrencyIndicator.showGold = false;
	}

	@Override
	public void hide() {
		
		super.hide();
		
		if (owner != null) {
			owner.hide();
		}
		if (selling) Shopkeeper.sell();
	}

	public static void sell( Item item ) {
		sell(item, null);
	}

	public static void sell( Item item, Shopkeeper shop ) {
		
		Hero hero = Dungeon.hero;
		
		if (item.isEquipped( hero ) && !((EquipableItem)item).doUnequip( hero, false )) {
			return;
		}
		item.detachAll( hero.belongings.backpack );

		if (item instanceof MissileWeapon && item.isUpgradable()){
			MissileWeapon.UpgradedSetTracker.useUp(hero, (MissileWeapon) item);
		}

		//selling items in the sell interface doesn't spend time
		hero.spend(-hero.cooldown());

		pay( hero, item );

		if (shop != null){
			shop.buybackItems.add(item);
			while (shop.buybackItems.size() > Shopkeeper.MAX_BUYBACK_HISTORY){
				shop.buybackItems.remove(0);
			}
		}
	}

	private static void pay( Hero hero, Item item ) {
		int price = Shopkeeper.payout( item );
		int unsold = item.quantity() - item.boughtBack();
		new Gold( price ).receive( hero, price * unsold / item.quantity() );
	}

	public static void sellOne( Item item ) {
		sellOne( item, null );
	}

	public static void sellOne( Item item, Shopkeeper shop ) {
		
		if (item.quantity() <= 1) {
			sell( item, shop );
		} else {
			
			Hero hero = Dungeon.hero;
			
			item = item.detach( hero.belongings.backpack );

			//selling items in the sell interface doesn't spend time
			hero.spend(-hero.cooldown());

			pay( hero, item );

			if (shop != null){
				shop.buybackItems.add(item);
				while (shop.buybackItems.size() > Shopkeeper.MAX_BUYBACK_HISTORY){
					shop.buybackItems.remove(0);
				}
			}
		}
	}
	
	private void buy( Heap heap ) {
		
		Item item = heap.pickUp();
		if (item == null) return;
		
		int price = Shopkeeper.sellPrice( item );
		Dungeon.gold -= price;
		Catalog.countUses(Gold.class, price);
		GamblerTalents.onPurchase( Dungeon.hero, price );
		
		if (!item.doPickUp( Dungeon.hero )) {
			Dungeon.level.drop( item, heap.pos ).sprite.drop();
		}
	}
}

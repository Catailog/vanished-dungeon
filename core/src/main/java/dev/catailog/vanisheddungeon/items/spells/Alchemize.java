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

package dev.catailog.vanisheddungeon.items.spells;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Shopkeeper;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.stones.Runestone;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndEnergizeItem;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndTradeItem;
import dev.catailog.vanisheddungeon.windows.WndUpgrade;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Alchemize extends Spell {
	
	{
		image = ItemSpriteSheet.ALCHEMIZE;

		talentChance = 1/(float)Recipe.OUT_QUANTITY;
	}

	private static WndBag parentWnd;
	
	@Override
	protected void onCast(Hero hero) {
		parentWnd = GameScene.selectItem( itemSelector );
	}
	
	@Override
	public int value() {
		//lower value, as it's very cheap to make (and also sold at shops)
		return (int)(20 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	@Override
	public int energyVal() {
		return (int)(4 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	public static class Recipe extends dev.catailog.vanisheddungeon.items.Recipe {

		private static final int OUT_QUANTITY = 8;

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			if (ingredients.size() != 2) return false;

			if (ingredients.get(0) instanceof Plant.Seed && ingredients.get(1) instanceof Runestone){
				return true;
			}

			if (ingredients.get(0) instanceof Runestone && ingredients.get(1) instanceof Plant.Seed){
				return true;
			}

			return false;
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return 2;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			ingredients.get(0).quantity(ingredients.get(0).quantity()-1);
			ingredients.get(1).quantity(ingredients.get(1).quantity()-1);
			return sampleOutput(null);
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			return new Alchemize().quantity(OUT_QUANTITY);
		}
	}

	private static WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(Alchemize.class, "prompt");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return !(item instanceof Alchemize)
					&& (Shopkeeper.canSell(item) || item.energyVal() > 0);
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null) {
				if (parentWnd != null) {
					parentWnd = GameScene.selectItem(itemSelector);
				}
				GameScene.show( new WndAlchemizeItem( item, parentWnd ) );
			}
		}
	};


	public static class WndAlchemizeItem extends WndInfoItem {

		private static final float GAP		= 2;

		private final Item item;
		private WndBag owner;

		private RenderedTextBlock warn;
		private ArrayList<RedButton> buttons;

		public WndAlchemizeItem(Item item, WndBag owner) {
			super(item, false);

			this.item = item;
			this.owner = owner;

			layoutWindow();
		}

		@Override
		protected float layoutBody( int width ) {
			float pos = super.layoutBody(width);

			if (buttons == null) {
				buttons = new ArrayList<>();

				if (Shopkeeper.canSell(item)) {
					if (item.quantity() == 1 || (item instanceof MissileWeapon && item.isUpgradable())) {

						if (item instanceof MissileWeapon && ((MissileWeapon) item).extraThrownLeft){
							warn = PixelScene.renderTextBlock(Messages.get(WndUpgrade.class, "thrown_dust"), 6);
							warn.hardlight(CharSprite.WARNING);
							addToBody(warn);
						}

						RedButton btnSell = new RedButton(Messages.get(this, "sell", item.value())) {
							@Override
							protected void onClick() {
								WndTradeItem.sell(item);
								hide();
								consumeAlchemize();
							}
						};
						btnSell.icon(new ItemSprite(ItemSpriteSheet.GOLD));
						addToBody(btnSell);
						buttons.add(btnSell);

					} else {

						int priceAll = item.value();
						RedButton btnSell1 = new RedButton(Messages.get(this, "sell_1", priceAll / item.quantity())) {
							@Override
							protected void onClick() {
								WndTradeItem.sellOne(item);
								hide();
								consumeAlchemize();
							}
						};
						btnSell1.icon(new ItemSprite(ItemSpriteSheet.GOLD));
						addToBody(btnSell1);
						buttons.add(btnSell1);

						RedButton btnSellAll = new RedButton(Messages.get(this, "sell_all", priceAll)) {
							@Override
							protected void onClick() {
								WndTradeItem.sell(item);
								hide();
								consumeAlchemize();
							}
						};
						btnSellAll.icon(new ItemSprite(ItemSpriteSheet.GOLD));
						addToBody(btnSellAll);
						buttons.add(btnSellAll);

					}
				}

				if (item.energyVal() > 0) {
					if (item.quantity() == 1) {

						RedButton btnEnergize = new RedButton(Messages.get(WndEnergizeItem.class, "energize", WndEnergizeItem.energyGained(item))) {
							@Override
							protected void onClick() {
								if (item instanceof Trinket){
									GameScene.show(new WndOptions(new ItemSprite(item), Messages.titleCase(item.name()),
											Messages.get(WndEnergizeItem.class, "trinket_warn", WndEnergizeItem.energyGained(item)),
											Messages.get(WndEnergizeItem.class, "trinket_yes"),
											Messages.get(WndEnergizeItem.class, "trinket_no")){

										@Override
										protected void onSelect(int index) {
											if (index == 0) {
												WndEnergizeItem.energizeAll(item);
												consumeAlchemize();
											}
										}

										@Override
										public void hide() {
											super.hide();
											WndAlchemizeItem.this.hide();
										}
									});
								} else {
									WndEnergizeItem.energizeAll(item);
									hide();
									consumeAlchemize();
								}
							}
						};
						btnEnergize.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
						addToBody(btnEnergize);
						buttons.add(btnEnergize);

					} else {

						RedButton btnEnergize1 = new RedButton(Messages.get(WndEnergizeItem.class, "energize_1", WndEnergizeItem.energyGainedForOne(item))) {
							@Override
							protected void onClick() {
								WndEnergizeItem.energizeOne(item);
								hide();
								consumeAlchemize();
							}
						};
						btnEnergize1.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
						addToBody(btnEnergize1);
						buttons.add(btnEnergize1);

						RedButton btnEnergizeAll = new RedButton(Messages.get(WndEnergizeItem.class, "energize_all", WndEnergizeItem.energyGained(item))) {
							@Override
							protected void onClick() {
								WndEnergizeItem.energizeAll(item);
								hide();
								consumeAlchemize();
							}
						};
						btnEnergizeAll.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
						addToBody(btnEnergizeAll);
						buttons.add(btnEnergizeAll);

					}
				}
			}

			if (warn != null) {
				warn.maxWidth(width);
				warn.setPos(0, pos + GAP);
				pos = warn.bottom();
			}

			for (RedButton b : buttons) {
				b.multiline = true;
				b.setSize(width, 100);
				b.setRect(0, pos + GAP, width, b.reqHeight());
				pos = b.bottom();
			}

			return pos;
		}

		private void consumeAlchemize(){
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			if (curItem.quantity() <= 1){
				curItem.detachAll(Dungeon.hero.belongings.backpack);
				if (owner != null) {
					owner.hide();
				}
			} else {
				curItem.detach(Dungeon.hero.belongings.backpack);
				if (owner != null){
					owner.hide();
				}
				GameScene.selectItem(itemSelector);
			}
			Catalog.countUse(curItem.getClass());
			if (curItem instanceof Alchemize && Random.Float() < ((Alchemize)curItem).talentChance){
				Talent.onScrollUsed(curUser, curUser.pos, ((Alchemize) curItem).talentFactor, curItem.getClass());
			}
		}

	}
}

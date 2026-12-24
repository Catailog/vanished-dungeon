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
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.EnergyCrystal;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.trinkets.AlembicShard;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.AlchemyScene;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndEnergizeItem extends WndInfoItem {

	private static final int BTN_HEIGHT	= 18;

	private WndBag owner;

	public WndEnergizeItem(Item item, WndBag owner) {
		super(item, false);

		this.owner = owner;

		final ArrayList<RedButton> btns = new ArrayList<>();

		if (item.quantity() == 1) {

			RedButton btnEnergize = new RedButton( Messages.get(this, "energize", energyGained(item)) ) {
				@Override
				protected void onClick() {
					if (item instanceof Trinket){
						Game.scene().addToFront(new WndOptions(new ItemSprite(item), Messages.titleCase(item.name()),
								Messages.get(WndEnergizeItem.class, "trinket_warn", energyGained(item)),
								Messages.get(WndEnergizeItem.class, "trinket_yes"),
								Messages.get(WndEnergizeItem.class, "trinket_no")){

							@Override
							protected void onSelect(int index) {
								if (index == 0) {
									energizeAll(item);
								}
								openItemSelector();
							}

							@Override
							public void hide() {
								super.hide();
								WndEnergizeItem.this.hide();
							}
						});
					} else {
						energizeAll(item);
						hide();
					}
				}
			};
			btnEnergize.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
			btns.add( btnEnergize );

		} else {

			RedButton btnEnergize1 = new RedButton( Messages.get(this, "energize_1", energyGainedForOne(item)) ) {
				@Override
				protected void onClick() {
					energizeOne( item );
					hide();
				}
			};
			btnEnergize1.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
			btns.add( btnEnergize1 );
			RedButton btnEnergizeAll = new RedButton( Messages.get(this, "energize_all", energyGained(item) ) ) {
				@Override
				protected void onClick() {
					energizeAll( item );
					hide();
				}
			};
			btnEnergizeAll.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
			btns.add( btnEnergizeAll );

		}

		footer( new ButtonColumn( BTN_HEIGHT, 1, btns.toArray( new Component[0] ) ) );
		layoutWindow();
		StyledButton.fitText( btns.toArray( new StyledButton[0] ) );
	}

	@Override
	public void hide() {

		super.hide();

		if (owner != null) {
			owner.hide();
			openItemSelector();
		}
	}

	public static void energizeAll(Item item ) {

		if (item.isEquipped( Dungeon.hero ) && !((EquipableItem)item).doUnequip( Dungeon.hero, false )) {
			return;
		}
		item.detachAll( Dungeon.hero.belongings.backpack );
		energize(item);
	}

	public static int energyGained( Item item ) {
		//가방에서 빠진 뒤에 에너지가 되므로 증류기 파편은 자신에게 효과가 없다
		if (item == Dungeon.hero.belongings.getItem( AlembicShard.class )) return item.energyVal();
		int total = item.energyVal();
		int one = total / item.quantity();
		//하나씩 바꾸든 한꺼번에 바꾸든 얻는 에너지가 같게, 하나마다 반올림한다
		int oneByOne = item.quantity() * AlembicShard.energize( one );
		if (one * item.quantity() == total) return oneByOne;
		//여러 개를 묶어 에너지를 매기는 아이템은 하나의 값에서 버려지는 몫이 있어, 묶음 전체에도 곱해 본다
		return Math.max( oneByOne, AlembicShard.energize( total ) );
	}

	public static int energyGainedForOne( Item item ) {
		return AlembicShard.energize( item.energyVal() / item.quantity() );
	}

	public static void energizeOne( Item item ) {

		if (item.quantity() <= 1) {
			energizeAll( item );
		} else {
			energize(item.detach( Dungeon.hero.belongings.backpack ));
		}
	}

	private static void energize(Item item){
		Hero hero = Dungeon.hero;

		if (VanishedDungeon.scene() instanceof AlchemyScene){

			Dungeon.energy += energyGained(item);
			((AlchemyScene) VanishedDungeon.scene()).createEnergy();
			if (!item.isIdentified()){
				((AlchemyScene) VanishedDungeon.scene()).showIdentify(item);
			}

		} else {

			//아이템 에너지화는 시간을 쓰지 않음
			hero.spend(-hero.cooldown());
			new EnergyCrystal(energyGained(item)).doPickUp(hero);
			item.identify();
			GLog.i( GLog.ITEM, Messages.capitalize( Messages.get( WndEnergizeItem.class, "energized", item.name() ) ) );

		}
	}

	public static WndBag openItemSelector(){
		if (VanishedDungeon.scene() instanceof GameScene) {
			return GameScene.selectItem( selector );
		} else {
			WndBag window = WndBag.getBag( selector );
			VanishedDungeon.scene().addToFront(window);
			return window;
		}
	}

	public static WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(WndEnergizeItem.class, "prompt");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item.energyVal() > 0;
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				WndBag parentWnd = openItemSelector();
				if (VanishedDungeon.scene() instanceof GameScene) {
					GameScene.show(new WndEnergizeItem(item, parentWnd));
				} else {
					VanishedDungeon.scene().addToFront(new WndEnergizeItem(item, parentWnd));
				}
			}
		}
	};

}

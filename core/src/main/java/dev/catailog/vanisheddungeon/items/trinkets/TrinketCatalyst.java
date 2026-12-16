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

package dev.catailog.vanisheddungeon.items.trinkets;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.AlchemyScene;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.windows.CenteredRow;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import dev.catailog.vanisheddungeon.windows.WndScaffold;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

public class TrinketCatalyst extends Item {

	{
		image = ItemSpriteSheet.TRINKET_CATA;

		unique = true;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		if (super.doPickUp(hero, pos)){
			if (!Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_ALCHEMY)){
				GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_ALCHEMY);
			}
			return true;
		} else {
			return false;
		}
	}

	private ArrayList<Trinket> rolledTrinkets = new ArrayList<>();

	private int rerollsLeft = 0;

	public boolean hasRolledTrinkets(){
		return !rolledTrinkets.isEmpty();
	}

	//후보 수는 처음 뽑을 때의 유산으로 정하고, 이후로는 저장된 후보 수를 그대로 씀
	private void rollTrinkets(){
		if (!rolledTrinkets.isEmpty()) return;

		rerollsLeft = Legacy.Upgrade.TRINKET_REROLL.value( Legacy.active( Legacy.Upgrade.TRINKET_REROLL ) );
		int choices = BASE_CHOICES + Legacy.Upgrade.TRINKET_CHOICE.value( Legacy.active( Legacy.Upgrade.TRINKET_CHOICE ) );
		while (rolledTrinkets.size() < choices){
			rolledTrinkets.add((Trinket) Generator.random(Generator.Category.TRINKET));
		}
	}

	private static final int BASE_CHOICES = 4;

	private void reroll(){
		rerollsLeft--;
		ArrayList<Trinket> fresh = new ArrayList<>();
		while (fresh.size() < rolledTrinkets.size()){
			fresh.add((Trinket) Generator.random(Generator.Category.TRINKET));
		}
		rolledTrinkets = fresh;
	}

	private static final String ROLLED_TRINKETS = "rolled_trinkets";
	private static final String REROLLS_LEFT    = "rerolls_left";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (!rolledTrinkets.isEmpty()){
			bundle.put(ROLLED_TRINKETS, rolledTrinkets);
		}
		bundle.put(REROLLS_LEFT, rerollsLeft);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		rolledTrinkets.clear();
		if (bundle.contains(ROLLED_TRINKETS)){
			rolledTrinkets.addAll((Collection<Trinket>) ((Collection<?>)bundle.getCollection( ROLLED_TRINKETS )));
		}
		rerollsLeft = bundle.getInt(REROLLS_LEFT);
	}

	public static class Recipe extends dev.catailog.vanisheddungeon.items.Recipe {

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			return ingredients.size() == 1 && ingredients.get(0) instanceof TrinketCatalyst;
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return 6;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			//we silently re-add the catalyst so that we can clear it when a trinket is selected
			//this way player isn't totally screwed if they quit the game while selecting
			TrinketCatalyst newCata = (TrinketCatalyst) ingredients.get(0).duplicate();
			newCata.collect();

			ingredients.get(0).quantity(0);

			VanishedDungeon.scene().addToFront(new WndTrinket(newCata));
			try {
				Dungeon.saveAll(); //do a save here as pausing alch scene doesn't otherwise save
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
			return null;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			return new Trinket.PlaceHolder();
		}
	}

	public static class RandomTrinket extends Item {

		{
			image = ItemSpriteSheet.SOMETHING;
		}

	}

	public static class WndTrinket extends WndScaffold {

		private static final int BTN_SIZE	= 24;
		private static final int BTN_GAP	= 4;

		private static final int REROLL_HEIGHT	= 16;

		private ItemButton[] buttons;

		public WndTrinket( final TrinketCatalyst cata ){

			header( new IconTitle( new ItemSprite(cata), Messages.titleCase(Messages.get(TrinketCatalyst.class, "window_title")) ) );
			textBody( Messages.get(TrinketCatalyst.class, "window_text") );

			cata.rollTrinkets();

			buttons = new ItemButton[cata.rolledTrinkets.size()];
			for (int i = 0; i < buttons.length; i++){
				ItemButton btnReward = new ItemButton() {
					@Override
					protected void onClick() {
						VanishedDungeon.scene().addToFront(new RewardWindow(item()));
					}
				};
				btnReward.item(cata.rolledTrinkets.get(i));
				buttons[i] = btnReward;
			}

			CenteredRow choices = new CenteredRow( BTN_SIZE, BTN_GAP, buttons );
			if (cata.rerollsLeft > 0){
				RedButton btnReroll = new RedButton( Messages.get(TrinketCatalyst.class, "reroll", cata.rerollsLeft) ){
					@Override
					protected void onClick() {
						cata.reroll();
						WndTrinket.this.hide();
						VanishedDungeon.scene().addToFront(new WndTrinket(cata));
						//바로 저장해서 종료해도 옛 선택지나 쓴 리롤이 되살아나지 않게 함
						try {
							Dungeon.saveAll();
						} catch (IOException e) {
							VanishedDungeon.reportException(e);
						}
					}
				};
				footer( new Component(){
					{
						add(choices);
						add(btnReroll);
					}

					@Override
					protected void layout() {
						choices.setRect(x, y, width, 0);
						btnReroll.setRect(x, choices.bottom() + BTN_GAP, width, REROLL_HEIGHT);
						height = btnReroll.bottom() - y;
					}
				} );
			} else {
				footer( choices );
			}

			layoutWindow();
		}

		@Override
		protected int fixedWidth() {
			int row = buttons.length * BTN_SIZE + (buttons.length - 1) * BTN_GAP;
			return Math.max( WIDTH_MIN, row + 2 * BODY_PAD );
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
					WndTrinket.this.hide();

					Item result = item;
					if (result instanceof RandomTrinket){
						result = Generator.random(Generator.Category.TRINKET);
					}

					TrinketCatalyst cata = Dungeon.hero.belongings.getItem(TrinketCatalyst.class);

					if (cata != null) {
						cata.detach(Dungeon.hero.belongings.backpack);
						Catalog.countUse(cata.getClass());
						result.identify();
						if (VanishedDungeon.scene() instanceof AlchemyScene) {
							((AlchemyScene) VanishedDungeon.scene()).craftItem(null, result);
						} else {
							Sample.INSTANCE.play( Assets.Sounds.PUFF );

							if (result.doPickUp(Dungeon.hero)){
								Item.gained( Messages.capitalize(Messages.get(Hero.class, "you_now_have", item.name())) , true );
							} else {
								Dungeon.level.drop(result, Dungeon.hero.pos);
							}

							Statistics.itemsCrafted++;
							Badges.validateItemsCrafted();
							Extras.onItemCrafted(result);

							try {
								Dungeon.saveAll();
							} catch (IOException e) {
								VanishedDungeon.reportException(e);
							}
						}
					}
				} );
				layoutWindow();
			}
		}

	}
}

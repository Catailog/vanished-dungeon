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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.artifacts.CloakOfShadows;
import dev.catailog.vanisheddungeon.items.artifacts.HolyTome;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.InventorySlot;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class WndQuickBag extends WndScaffold {

	private static Item bag;

	private static final int BTN_WIDTH = 16;

	//이 인스턴스가 열린 대상 가방. 위의 static Item 필드 대신 Bag 타입으로 둠
	//layoutBody()가 생성자 밖에서 이걸 캡처하는데 quickUseItem은 Bag에만 선언돼 있어서
	private final Bag thisBag;

	private ArrayList<Item> items;

	public WndQuickBag(Bag bag){
		super( Chrome.get(Chrome.Type.TOAST_TR) );

		if( WndBag.INSTANCE != null ){
			WndBag.INSTANCE.hide();
		}
		WndBag.INSTANCE = this;

		WndQuickBag.bag = bag;
		thisBag = bag;

		items = new ArrayList<>();
		for (Item i : bag == null ? Dungeon.hero.belongings : bag){
			if (i.defaultAction() == null){
				continue;
			}
			if (i instanceof Bag) {
				continue;
			}
			if (i instanceof Artifact
					&& !i.isEquipped(Dungeon.hero)
					&& (!(i instanceof CloakOfShadows) || !Dungeon.hero.hasTalent(Talent.LIGHT_CLOAK))
					&& (!(i instanceof HolyTome) || !Dungeon.hero.hasTalent(Talent.LIGHT_READING))){
				continue;
			}
			items.add(i);
		}
		Collections.sort(items, quickBagComparator);

		header( new TitleRow() );

		layoutWindow();

		int bottom = GameScene.uiCamera.height;

		offset(0, (int) (bottom/2 - 30 - height/2));

	}

	//빠른 가방은 바깥을 누르면 닫히는 작은 팝업이다
	@Override
	protected boolean hasCloseButton() {
		return false;
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? 240 : WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {

		int btnHeight = 20;

		int perRow = Math.max(1, (width+1) / (BTN_WIDTH+1));
		int rows = (int) Math.ceil(items.size() / (float) perRow);

		int targetHeight = (int) PixelScene.uiCamera.height - 100;
		int expectedHeight = rows * btnHeight + (rows-1);
		while (expectedHeight > targetHeight && btnHeight > 16){
			btnHeight--;
			expectedHeight -= rows;
		}

		float bottom = 0;
		int placed = 0;

		for (int row = 0; row < rows; row++){
			int rowCount = Math.min(perRow, items.size() - placed);
			int rowWidth = rowCount*BTN_WIDTH + (rowCount-1);
			int left = (width - rowWidth) / 2;
			int top = row * (btnHeight+1);

			for (int c = 0; c < rowCount; c++){
				Item i = items.get(placed++);
				InventorySlot slot = new InventorySlot(i){
					@Override
					protected void onClick() {
						if (Dungeon.hero == null || !Dungeon.hero.isAlive() || !Dungeon.hero.belongings.contains(item)){
							Game.scene().addToFront(new WndUseItem(WndQuickBag.this, item));
							return;
						}

						hide();
						item.execute(Dungeon.hero);
						if (item.usesTargeting && thisBag != null){
							int idx = Dungeon.quickslot.getSlot(WndQuickBag.bag);
							if (idx != -1){
								QuickSlotButton.useTargeting(idx);
								thisBag.quickUseItem = item;
							}
						}
					}

					@Override
					protected boolean onLongClick() {
						Game.scene().addToFront(new WndUseItem(WndQuickBag.this, item));
						return true;
					}

					@Override
					protected String hoverText() {
						return null; //no tooltips here
					}
				};
				slot.showExtraInfo(false);
				slot.setRect(left, top, BTN_WIDTH, btnHeight);
				addToBody(slot);

				if (bottom < slot.bottom()) bottom = slot.bottom();

				left += BTN_WIDTH+1;
			}
		}

		return bottom;
	}

	public static final Comparator<Item> quickBagComparator = new Comparator<Item>() {
		@Override
		public int compare( Item lhs, Item rhs ) {
			if (lhs.isEquipped(Dungeon.hero) && !rhs.isEquipped(Dungeon.hero)){
				return -1;
			} else if (!lhs.isEquipped(Dungeon.hero) && rhs.isEquipped(Dungeon.hero)){
				return 1;
			} else {
				return Generator.Category.order(lhs) - Generator.Category.order(rhs);
			}
		}
	};

	@Override
	public void hide() {
		super.hide();
		if (WndBag.INSTANCE == this){
			WndBag.INSTANCE = null;
		}
	}

	private class TitleRow extends Component {

		private RenderedTextBlock txtTitle;

		@Override
		protected void createChildren() {
			txtTitle = PixelScene.renderTextBlock( Messages.titleCase(Messages.get(WndQuickBag.this, "title")), 8 );
			txtTitle.hardlight( TITLE_COLOR );
			add(txtTitle);
		}

		@Override
		protected void layout() {
			txtTitle.maxWidth((int)width);
			txtTitle.setPos(
					x + (width - txtTitle.width())/2f,
					y + (10 - txtTitle.height())/2f - 1);
			height = 10;
		}
	}

}

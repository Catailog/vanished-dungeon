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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.windows.WndBag;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;

public class InventorySlot extends ItemSlot {

	private static final int GEAR_SILHOUETTE = 0x325C6E;

	private NinePatch bg;
	private Chrome.Type cell = Chrome.Type.ITEM_SLOT;

	public InventorySlot( Item item ) {

		super( item );
	}

	@Override
	protected void createChildren() {
		bg = Chrome.get( Chrome.Type.ITEM_SLOT );
		add( bg );

		super.createChildren();
	}

	@Override
	protected void layout() {
		bg.size(width, height);
		bg.x = x;
		bg.y = y;

		super.layout();
	}

	@Override
	public void alpha(float value) {
		super.alpha(value);
		bg.alpha(value);
	}

	private void showCell( Chrome.Type type ) {
		if (type != cell) {
			cell = type;
			NinePatch next = Chrome.get( type );
			next.visible = bg.visible;
			next.alpha( bg.alpha() );
			remove( bg );
			bg.destroy();
			bg = next;
			addToBack( bg );
			if (width > 0 && height > 0) {
				bg.size( width, height );
				bg.x = x;
				bg.y = y;
			}
		}
		bg.resetColor();
	}

	@Override
	public void item( Item item ) {

		//실루엣 색이 다음 아이템에 남지 않게 먼저 지움
		if (sprite != null) sprite.resetColor();

		super.item( item );

		bg.visible = !(item instanceof Gold || item instanceof Bag);

		if (item != null) {

			boolean equipped = item.isEquipped(Dungeon.hero) ||
					item == Dungeon.hero.belongings.weapon ||
					item == Dungeon.hero.belongings.armor ||
					item == Dungeon.hero.belongings.artifact ||
					item == Dungeon.hero.belongings.misc ||
					item == Dungeon.hero.belongings.ring ||
					item == Dungeon.hero.belongings.secondWep;

			if (item instanceof WndBag.Placeholder) {
				showCell( Chrome.Type.ITEM_SLOT_GEAR_EMPTY );
				sprite.tint( GEAR_SILHOUETTE, 1f );
			} else {
				showCell( equipped ? Chrome.Type.ITEM_SLOT_EQUIPPED : Chrome.Type.ITEM_SLOT );
			}
			if (item.cursed && item.cursedKnown) {
				bg.ra = +0.3f;
				bg.ga = -0.15f;
				bg.ba = -0.15f;
			} else if (!item.isIdentified()) {
				if ((item instanceof EquipableItem || item instanceof Wand) && item.cursedKnown){
					bg.ba = +0.3f;
					bg.ra = -0.1f;
				} else {
					bg.ra = +0.35f;
					bg.ba = +0.35f;
				}
			}

			if (item.name() == null) {
				enable( false );
			} else if (Dungeon.hero.belongings.lostInventory()
					&& !item.keptThroughLostInventory()){
				enable(false);
			}
		} else {
			showCell( Chrome.Type.ITEM_SLOT );
		}
	}

	public Item item(){
		return item;
	}

	@Override
	public void enable( boolean value ) {
		super.enable( value );
		if (item instanceof WndBag.Placeholder) sprite.alpha( 1f );
	}

	@Override
	protected void onPointerDown() {
		bg.brightness( 1.5f );
		Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
	}

	protected void onPointerUp() {
		bg.brightness( 1.0f );
	}

}

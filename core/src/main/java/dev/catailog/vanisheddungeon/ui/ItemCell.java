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
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;

//아이템 하나를 그림과 종류 표시, 개수로 보여 주는 칸
public class ItemCell extends ScrollingGridPane.GridItem {

	private final BitmapText level;
	private BitmapText count;

	public ItemCell( ItemSprite sprite, Item item, int quantity ) {
		super( sprite );
		Image kind = kind( item );
		if (kind != null) addSecondIcon( kind );
		level = level( item );
		if (level != null) add( level );
		if (quantity > 1) {
			count = new BitmapText( String.valueOf( quantity ), PixelScene.pixelFont );
			count.measure();
			add( count );
		}
	}

	//반지, 물약, 주문서의 효과를 나타내는 작은 그림. 없으면 null
	public static Image kind( Item item ) {
		if (item.icon == -1) return null;
		Image kind = new Image( Assets.Sprites.ITEM_ICONS );
		kind.frame( ItemSpriteSheet.Icons.film.get( item.icon ) );
		return kind;
	}

	//왼쪽 위에 적을 강화 수치. 강화되지 않았으면 null
	public static BitmapText level( Item item ) {
		int value = item.trueLevel();
		if (value == 0) return null;
		BitmapText level = new BitmapText( Messages.format( ItemSlot.TXT_LEVEL, value ), PixelScene.pixelFont );
		level.hardlight( value > 0 ? ItemSlot.UPGRADED : ItemSlot.DEGRADED );
		level.measure();
		return level;
	}

	@Override
	protected void layout() {
		super.layout();
		//칸을 만드는 중에 불리면 아직 없다
		if (level != null) {
			level.x = x;
			level.y = y;
			PixelScene.align( level );
		}
		if (count != null) {
			count.x = x + width() - count.width();
			count.y = y + height() - count.baseLine() - 1;
			PixelScene.align( count );
		}
	}

	protected void onClick() {
	}

	@Override
	public final boolean onClick( float x, float y ) {
		if (!inside( x, y )) return false;
		onClick();
		return true;
	}
}

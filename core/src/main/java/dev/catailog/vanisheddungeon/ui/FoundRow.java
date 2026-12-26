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

import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.seedscan.Found;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;

import java.util.List;

//시드에서 나온 아이템 한 줄: 그림, 이름과 짧은 글, 오른쪽에 그것이 있는 곳의 그림
public class FoundRow extends ScrollingGridPane.Row {

	private static final int ICON = 16;
	//종류 표시가 그림을 가리지 않게 오른쪽으로 더 둔 폭
	private static final int KIND_ROOM = 4;
	private static final int GAP = 2;
	private static final int DIM = 0xAAAAAA;
	private static final int WARNING = 0xFF6666;

	private final ItemSprite icon;
	private final Image kind;
	private final BitmapText level;
	private final RenderedTextBlock name;
	private final RenderedTextBlock note;
	private final List<Image> where;

	public FoundRow( Found one, String note, float width ) {
		where = one.whereIcons();
		int room = (int) width - ICON - KIND_ROOM - 3 * GAP - where.size() * (ICON + 1);

		icon = one.sprite();
		add( icon );
		kind = ItemCell.kind( one.item );
		if (kind != null) add( kind );
		level = ItemCell.level( one.item );
		if (level != null) add( level );
		name = PixelScene.renderTextBlock( Messages.titleCase( one.title() ), 6 );
		name.maxWidth( room );
		add( name );
		this.note = PixelScene.renderTextBlock( note, 6 );
		this.note.hardlight( DIM );
		this.note.setHightlighting( true, WARNING );
		this.note.maxWidth( room );
		add( this.note );
		for (Image image : where) add( image );
		height = Math.max( ICON, textHeight() ) + GAP;
	}

	public void highlight() {
		name.hardlight( Window.TITLE_COLOR );
	}

	private float textHeight() {
		return note.text().isEmpty() ? name.height() : name.height() + GAP + note.height();
	}

	@Override
	protected void layout() {
		super.layout();
		center( icon, x + GAP );
		if (kind != null) {
			kind.x = x + GAP + ICON + KIND_ROOM - kind.width();
			kind.y = y + (height() - ICON) / 2f;
			PixelScene.align( kind );
		}
		if (level != null) {
			level.x = x;
			level.y = y + (height() - ICON) / 2f;
			PixelScene.align( level );
		}
		float textTop = y + (height() - textHeight()) / 2f;
		name.setPos( x + ICON + KIND_ROOM + 2 * GAP, textTop );
		PixelScene.align( name );
		note.setPos( name.left(), name.bottom() + GAP );
		PixelScene.align( note );
		float left = x + width() - where.size() * (ICON + 1);
		for (Image image : where) {
			center( image, left );
			left += ICON + 1;
		}
	}

	private void center( Image image, float left ) {
		image.x = left + (ICON - image.width()) / 2f;
		image.y = y + (height() - image.height()) / 2f;
		PixelScene.align( image );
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

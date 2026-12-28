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

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.BuffIcon;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import java.util.ArrayList;

//조사 창 설명 밑에 덧붙이는, 칸에 깔린 가스와 불의 이름과 설명. 이름 앞에 작은 버프 그림을 둔다
public class CellNotes extends Component {

	private static final int GAP = 2;
	private static final int BETWEEN = 6;

	private static class Note {
		Image icon;
		RenderedTextBlock name, desc;
	}

	private final ArrayList<Note> notes = new ArrayList<>();

	void add( Blob blob, int cell ) {
		Image icon = null;
		if (blob.cellIcon() != CellIcon.NONE) {
			icon = new CellIcon( blob.cellIcon() );
		} else if (blob.tileIcon() != BuffIndicator.NONE) {
			icon = new BuffIcon( blob.tileIcon(), false );
		}
		add( icon, blob.tileName( cell ), blob.tileDesc( cell ) );
	}

	void add( Image icon, String name, String desc ) {
		Note note = new Note();
		note.icon = icon;
		if (icon != null) add( icon );
		note.name = PixelScene.renderTextBlock( "_" + Messages.titleCase( name ) + "_", 6 );
		add( note.name );
		note.desc = PixelScene.renderTextBlock( desc, 6 );
		add( note.desc );
		notes.add( note );
	}

	public boolean isEmpty() {
		return notes.isEmpty();
	}

	public int count() {
		return notes.size();
	}

	public int icons() {
		int count = 0;
		for (Note note : notes) if (note.icon != null) count++;
		return count;
	}

	@Override
	protected void layout() {
		float top = y;
		for (Note note : notes) {
			if (note != notes.get( 0 )) top += BETWEEN;
			float left = x;
			if (note.icon != null) left += note.icon.width() + GAP;
			note.name.maxWidth( (int) (x + width - left) );
			float row = note.name.height();
			if (note.icon != null) {
				row = Math.max( row, note.icon.height() );
				note.icon.x = x;
				note.icon.y = top + (row - note.icon.height()) / 2;
				PixelScene.align( note.icon );
			}
			note.name.setPos( left, top + (row - note.name.height()) / 2 );
			PixelScene.align( note.name );
			top += row + GAP;
			note.desc.maxWidth( (int) width );
			note.desc.setPos( x, top );
			top = note.desc.bottom();
		}
		height = top - y;
	}
}

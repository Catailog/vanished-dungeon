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

import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;

import java.util.ArrayList;
import java.util.function.Function;

//cellFor가 null을 돌려준 유산은 빼고, 빈 묶음은 보이지 않음
public class LegacyGroups extends Component {

	private static final int CELL_GAP   = 4;
	private static final int ROW_GAP    = 6;
	private static final int HEADER_GAP = 3;
	private static final int SEPARATOR  = 0xFF222222;

	private final ArrayList<Group> groups = new ArrayList<>();

	private static class Group {
		final ColorBlock line = new ColorBlock( 1, 1, SEPARATOR );
		final RenderedTextBlock title;
		final ArrayList<LegacyButton> cells = new ArrayList<>();
		final Legacy.Category category;

		Group( Legacy.Category category ) {
			this.category = category;
			title = PixelScene.renderTextBlock( "_" + Messages.titleCase( category.title() ) + "_", 7 );
		}
	}

	public LegacyGroups( Function<Legacy.Upgrade, LegacyButton> cellFor ) {
		for (Legacy.Category category : Legacy.Category.values()) {
			Group group = new Group( category );
			for (Legacy.Upgrade upgrade : Legacy.Upgrade.values()) {
				if (upgrade.category != category) continue;
				LegacyButton cell = cellFor.apply( upgrade );
				if (cell != null) group.cells.add( cell );
			}
			if (group.cells.isEmpty()) continue;

			add( group.line );
			add( group.title );
			for (LegacyButton cell : group.cells) add( cell );
			groups.add( group );
		}
	}

	//유산이 아닌 칸(단서 쪽지)을 그 묶음 끝에 붙인다
	public void addCell( Legacy.Category category, LegacyButton cell ) {
		for (Group group : groups) {
			if (group.category == category) {
				group.cells.add( cell );
				add( cell );
				return;
			}
		}
	}

	public boolean isEmpty() {
		return groups.isEmpty();
	}

	@Override
	protected void layout() {
		int columns = Math.max( 1, (int) ((width + CELL_GAP) / (LegacyButton.WIDTH + CELL_GAP)) );
		float left = x + (width - (columns * LegacyButton.WIDTH + (columns - 1) * CELL_GAP)) / 2f;

		float pos = y;
		for (int g = 0; g < groups.size(); g++) {
			Group group = groups.get( g );
			if (g > 0) pos += ROW_GAP;

			group.line.size( width, 1 );
			group.line.x = x;
			group.line.y = pos;
			pos += 1 + HEADER_GAP;

			group.title.maxWidth( (int) width );
			group.title.setPos( x, pos );
			PixelScene.align( group.title );
			pos = group.title.bottom() + HEADER_GAP;

			float rowHeight = 0;
			for (int i = 0; i < group.cells.size(); i++) {
				LegacyButton cell = group.cells.get( i );
				int column = i % columns;
				if (column == 0 && i > 0) {
					pos += rowHeight + ROW_GAP;
					rowHeight = 0;
				}
				cell.setRect( left + column * (LegacyButton.WIDTH + CELL_GAP), pos, LegacyButton.WIDTH, 0 );
				rowHeight = Math.max( rowHeight, cell.height() );
			}
			pos += rowHeight;
		}
		height = pos - y;
	}
}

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

import dev.catailog.vanisheddungeon.debug.InspectEntries;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.ScrollingGridPane;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;

public class WndInspectCatalog extends WndTabbed {

	public interface Picker {
		void pick( int category, int section, int position );
	}

	public static final int WIDTH_P     = WndScaffold.WIDTH_MIN;
	public static final int HEIGHT_P    = 180;

	public static final int WIDTH_L     = 216;
	public static final int HEIGHT_L    = 130;

	private static final SparseArray<Float> scrolls = new SparseArray<>();

	private static final SparseArray<Integer> groups = new SparseArray<>();

	public static void rememberGroup( int category, int group ) {
		groups.put(category, group);
	}

	private final ArrayList<GridTab> gridTabs = new ArrayList<>();

	public WndInspectCatalog( ArrayList<InspectEntries.Category> categories, int selectedTab, Picker picker ) {

		int width = clampWidth(PixelScene.landscape() ? WIDTH_L : WIDTH_P);

		resize(width, PixelScene.landscape() ? HEIGHT_L : HEIGHT_P);
		int height = this.height;

		//각 pane은 첫 레이아웃 전에 창에 추가함. 안의 격자가 부모를 거쳐 카메라를 찾기 때문
		for (int i = 0; i < categories.size(); i++) {
			GridTab tab = new GridTab(categories.get(i), i, picker);
			addTab(categories.get(i).title, tab);
			tab.setRect(0, 0, width, height);
			tab.updateList();
			gridTabs.add(tab);
		}

		layoutTabs();

		select(Math.max(0, Math.min(selectedTab, categories.size() - 1)));
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		for (GridTab tab : gridTabs) tab.layout();
	}

	private static class GridTab extends Component {

		private final InspectEntries.Category category;
		private final int categoryIndex;
		private final Picker picker;

		private ScrollingGridPane grid;
		private GroupTabStrip strip;

		GridTab( InspectEntries.Category category, int categoryIndex, Picker picker ) {
			super();
			this.category = category;
			this.categoryIndex = categoryIndex;
			this.picker = picker;

			if (!category.groups.isEmpty()) {
				strip = new GroupTabStrip(category.groups.toArray(new String[0]), group(), index -> {
					groups.put(categoryIndex, index);
					updateList();
				});
				add(strip);
			}
		}

		private int group() {
			return Math.max(0, Math.min(groups.get(categoryIndex, 0), category.groups.size() - 1));
		}

		private int scrollKey() {
			return strip == null ? categoryIndex : 1000 + categoryIndex * 100 + group();
		}

		@Override
		protected void createChildren() {
			grid = new ScrollingGridPane();
			add(grid);
		}

		@Override
		protected void layout() {
			super.layout();
			float top = y;
			if (strip != null) {
				strip.setRect(x, y, width, GroupTabStrip.HEIGHT);
				top += GroupTabStrip.HEIGHT + 2;
			}
			grid.setRect(x, top, width, height - (top - y));
		}

		void updateList() {
			grid.clear();

			for (int s = 0; s < category.sections.size(); s++) {
				final int sectionIndex = s;
				InspectEntries.Section section = category.sections.get(s);
				if (strip != null && section.group != group()) continue;

				String header = "_" + section.header + "_ (" + section.entries.size() + ")";
				if (strip != null) grid.addRowHeader(header);
				else grid.addHeader(header);

				for (int p = 0; p < section.entries.size(); p++) {
					final int position = p;

					String subheader = section.subheaders.get(position);
					if (subheader != null) grid.addHeader(subheader);

					Image icon;
					try {
						icon = section.entries.get(position).icon.get();
					} catch (Throwable t) {
						t.printStackTrace();
						continue;
					}
					if (icon == null) continue;

					grid.addItem(new ScrollingGridPane.GridItem(icon) {
						@Override
						public boolean onClick(float x, float y) {
							if (inside(x, y)) {
								picker.pick(categoryIndex, sectionIndex, position);
								return true;
							}
							return false;
						}
					});
				}
			}

			layout();
			grid.scrollTo(0, scrolls.get(scrollKey(), 0f));
		}

		@Override
		public void update() {
			super.update();
			scrolls.put(scrollKey(), grid.content().camera.scroll.y);
		}
	}
}

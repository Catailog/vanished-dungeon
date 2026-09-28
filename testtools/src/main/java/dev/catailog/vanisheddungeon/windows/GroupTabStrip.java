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

import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollPane;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class GroupTabStrip extends ScrollPane {

	public interface Picker {
		void pick( int index );
	}

	public static final int HEIGHT = 15;

	private static final int PADDING = 5;
	private static final int GAP = 1;
	private static final int SELECTED_BG = 0xFF7b8073;
	private static final int IDLE_BG = 0x9953564D;

	private final ArrayList<Tab> tabs = new ArrayList<>();
	private final Picker picker;

	private int selected;
	private boolean scrollToSelected = true;

	public GroupTabStrip( String[] labels, int selected, Picker picker ) {
		super(new Component());
		this.picker = picker;
		this.selected = selected;

		for (int i = 0; i < labels.length; i++) {
			Tab tab = new Tab(labels[i]);
			tab.select(i == selected);
			content.add(tab);
			tabs.add(tab);
		}
	}

	public void select( int index ) {
		selected = index;
		for (int i = 0; i < tabs.size(); i++) tabs.get(i).select(i == index);
		scrollToSelected = true;
		layout();
	}

	@Override
	public void onClick( float x, float y ) {
		for (int i = 0; i < tabs.size(); i++) {
			if (tabs.get(i).inside(x, y)) {
				if (i != selected) {
					select(i);
					picker.pick(i);
				}
				return;
			}
		}
	}

	@Override
	protected void layout() {
		float left = 0;
		for (Tab tab : tabs) {
			float w = tab.labelWidth() + 2 * PADDING;
			tab.setRect(left, 0, w, HEIGHT);
			left += w + GAP;
		}
		content.setSize(Math.max(left - GAP, width), HEIGHT);
		super.layout();

		if (scrollToSelected && selected >= 0 && selected < tabs.size()) {
			scrollToSelected = false;
			Tab tab = tabs.get(selected);
			scrollTo(tab.left() + tab.width() / 2 - width / 2, 0);
		}
	}

	private static class Tab extends Component {

		private ColorBlock bg;
		private RenderedTextBlock text;

		Tab( String label ) {
			super();
			text.text(label);
		}

		float labelWidth() {
			return text.width();
		}

		void select( boolean on ) {
			bg.color(on ? SELECTED_BG : IDLE_BG);
			if (on) text.hardlight(Window.TITLE_COLOR);
			else text.resetColor();
		}

		@Override
		protected void createChildren() {
			bg = new ColorBlock(1, 1, IDLE_BG);
			add(bg);
			text = PixelScene.renderTextBlock(7);
			add(text);
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;
			bg.size(width, height);
			text.setPos(x + (width - text.width()) / 2f, y + (height - text.height()) / 2f);
			PixelScene.align(text);
		}
	}
}

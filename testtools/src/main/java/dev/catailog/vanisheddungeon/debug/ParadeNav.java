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

package dev.catailog.vanisheddungeon.debug;

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.PointerArea;

public class ParadeNav extends Window {

	private static final int TITLE_HEIGHT = 9;

	private final RedButton[] buttons;
	private final RenderedTextBlock title;

	public ParadeNav( String[] labels, final Runnable[] actions, int perRow, int buttonWidth ){
		this(false, labels, actions, perRow, buttonWidth);
	}

	public ParadeNav( boolean titled, String[] labels, final Runnable[] actions, int perRow, int buttonWidth ){
		super(0, 0, Chrome.get(Chrome.Type.TOAST));
		remove(dim);
		blocker.blockLevel = PointerArea.NEVER_BLOCK;

		final int bh = 15;
		final int width = Math.min(perRow, labels.length) * (buttonWidth + 1) - 1;
		final int top = titled ? TITLE_HEIGHT : 0;

		if (titled){
			title = PixelScene.renderTextBlock(6);
			title.maxWidth(width);
			title.setPos(0, 0);
			add(title);
		} else {
			title = null;
		}

		buttons = new RedButton[labels.length];
		for (int i = 0; i < labels.length; i++){
			final Runnable action = actions[i];
			buttons[i] = new RedButton(labels[i], 6){
				@Override
				protected void onClick(){ action.run(); }
			};
			buttons[i].setRect((i % perRow) * (buttonWidth + 1), top + (i / perRow) * (bh + 1), buttonWidth, bh);
			add(buttons[i]);
		}

		int rows = (labels.length + perRow - 1) / perRow;
		resize(width, top + rows * (bh + 1) - 1);
	}

	public void setTitle( String text ){
		if (title != null){
			title.text(text);
			title.setPos(0, 0);
		}
	}

	public void setLabel( int index, String text ){
		buttons[index].text(text);
	}

	@Override
	public void onBackPressed(){
	}

	public void toFront(){
		Camera.remove(camera);
		Camera.add(camera);
		camera.x = Math.round(4 * camera.zoom);
		camera.y = Math.round(4 * camera.zoom);
		for (RedButton b : buttons) b.givePointerPriority();
	}
}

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

import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.Highlight;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;

import java.util.function.Consumer;

public class WndAutoPickUp extends Window {

	private static final int WIDTH      = WndScaffold.WIDTH_MIN;
	private static final int BTN_HEIGHT = 16;
	private static final int INFO_WIDTH = 16;
	private static final int GAP        = 1;

	private final String highlighted;
	private float pos;

	public WndAutoPickUp() {
		this(null);
	}

	public WndAutoPickUp( String highlighted ) {
		super();
		this.highlighted = highlighted;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2f, GAP);
		PixelScene.align(title);
		add(title);
		pos = title.bottom() + 2*GAP;

		//설명 버튼은 그 종류에만 붙는 조건이 있을 때만 둔다. 모두에 걸리는 조건은 설정 창의 자동 줍기 설명에 있다
		addToggle("thrown", VDSettings.pickUpThrown(), VDSettings::pickUpThrown, true);
		addToggle("dew",    VDSettings.pickUpDew(),    VDSettings::pickUpDew,    true);
		addToggle("gold",   VDSettings.pickUpGold(),   VDSettings::pickUpGold,   false);
		addToggle("seeds",  VDSettings.pickUpSeeds(),  VDSettings::pickUpSeeds,  false);
		addToggle("stones", VDSettings.pickUpStones(), VDSettings::pickUpStones, false);

		resize(WIDTH, (int)pos);
	}

	private void addToggle( String key, boolean value, Consumer<Boolean> setter, boolean info ) {
		CheckBox box = new CheckBox(Messages.get(this, key)){
			@Override
			protected void onClick() {
				super.onClick();
				setter.accept(checked());
			}
		};
		box.checked(value);
		box.setRect(0, pos + GAP, info ? WIDTH - INFO_WIDTH : WIDTH, BTN_HEIGHT);
		add(box);
		if (key.equals(highlighted)) Highlight.on(box);
		pos = box.bottom();
		if (!info) return;

		IconButton infoBtn = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				super.onClick();
				VanishedDungeon.scene().addToFront(new WndTitledMessage(Icons.get(Icons.INFO),
						Messages.get(WndAutoPickUp.this, key), Messages.get(WndAutoPickUp.this, key + "_desc")));
			}
		};
		infoBtn.setRect(box.right(), box.top(), INFO_WIDTH, BTN_HEIGHT);
		add(infoBtn);
	}
}

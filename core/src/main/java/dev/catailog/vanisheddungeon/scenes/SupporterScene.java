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

package dev.catailog.vanisheddungeon.scenes;

import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.ExitButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.TitleButton;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndSupport;
import com.watabou.noosa.Camera;
import com.watabou.utils.RectF;

public class SupporterScene extends PixelScene {

	protected static final int BTN_HEIGHT = 22;
	protected static final int GAP = 4;
	protected static final int TITLE_HEIGHT = 20;

	private static final String SUPPORT_PAGE = "https://litt.ly/catailog";
	private static final String SPD_PAGE = "https://www.patreon.com/ShatteredPixel";

	protected IconTitle title;

	@Override
	public void create() {
		super.create();

		uiCamera.visible = false;

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		int elementWidth = PixelScene.landscape() ? 202 : 120;

		TitleBackground BG = new TitleBackground(w, h);
		add(BG);

		w -= insets.right + insets.left;
		h -= insets.top + insets.bottom;

		ExitButton btnExit = new ExitButton();
		btnExit.setPos(insets.left + w - btnExit.width(), insets.top);
		add(btnExit);

		title = new IconTitle(Icons.get(Icons.SUPPORT), Messages.get(TitleScene.class, "support"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (TITLE_HEIGHT - title.height()) / 2f
		);
		align(title);
		add(title);

		layoutContent(insets, w, h, elementWidth);
	}

	protected void layoutContent( RectF insets, float w, float h, float width ) {
		layoutLinks(insets.left, insets.top + TITLE_HEIGHT, w, h - TITLE_HEIGHT, width);
	}

	protected void layoutLinks( float left, float top, float w, float h, float width ) {
		TitleButton btnVD = new TitleButton(Messages.get(this, "btn_vd"), Icons.get(Icons.VD)) {
			@Override
			protected void onClick() {
				SupporterScene.this.add(new WndSupport(Icons.get(Icons.VD),
						Messages.get(SupporterScene.class, "btn_vd"),
						Messages.get(SupporterScene.class, "vd_msg"),
						new String[]{ Messages.get(SupporterScene.class, "vd_link") },
						new String[]{ SUPPORT_PAGE }));
			}
		};

		TitleButton btnSPD = new TitleButton(Messages.get(this, "btn_spd"), Icons.get(Icons.SHPX)) {
			@Override
			protected void onClick() {
				SupporterScene.this.add(new WndSupport(Icons.get(Icons.SHPX),
						Messages.get(SupporterScene.class, "btn_spd"),
						Messages.get(SupporterScene.class, "spd_msg"),
						new String[]{ Messages.get(SupporterScene.class, "vd_link") },
						new String[]{ SPD_PAGE }));
			}
		};

		TitleButton[] btns = { btnVD, btnSPD };
		placeButtons(btns, left + (w - width) / 2f, top + (h - buttonsHeight(btns)) / 2f, width);
	}

	protected static float buttonsHeight( TitleButton[] btns ) {
		return btns.length * BTN_HEIGHT + (btns.length - 1) * GAP;
	}

	protected void placeButtons( TitleButton[] btns, float left, float top, float width ) {
		float widestText = 0;
		for (TitleButton b : btns) {
			widestText = Math.max(widestText, b.textWidth());
		}
		for (TitleButton b : btns) {
			b.setSize(width, BTN_HEIGHT);
			b.setPos(left, top);
			b.centerContent(widestText);
			align(b);
			add(b);
			top = b.bottom() + GAP;
		}
	}

	@Override
	protected void onBackPressed() {
		VanishedDungeon.switchNoFade( TitleScene.class );
	}
}

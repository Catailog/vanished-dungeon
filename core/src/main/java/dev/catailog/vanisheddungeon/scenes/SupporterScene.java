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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.ExitButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndSupport;
import com.watabou.noosa.Camera;
import com.watabou.utils.RectF;

public class SupporterScene extends PixelScene {

	private static final int BTN_HEIGHT = 22;
	private static final int GAP = 4;

	private static final String PATREON = "https://www.patreon.com/ShatteredPixel"
			+ "?utm_source=shatteredpd&utm_medium=supporter_page&utm_campaign=ingame_link";
	private static final String SUPPORT_PAGE = "https://litt.ly/catailog";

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

		IconTitle title = new IconTitle(Icons.get(Icons.GOLD), Messages.get(this, "title"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);

		StyledButton btnVD = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "btn_vd")) {
			@Override
			protected void onClick() {
				super.onClick();
				SupporterScene.this.add(new WndSupport(Icons.get(Icons.VD),
						Messages.get(SupporterScene.class, "btn_vd"),
						Messages.get(SupporterScene.class, "vd_msg"),
						new String[]{ Messages.get(SupporterScene.class, "vd_link") },
						new String[]{ SUPPORT_PAGE }));
			}
		};
		btnVD.icon(Icons.get(Icons.VD));

		StyledButton btnSPD = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "btn_spd")) {
			@Override
			protected void onClick() {
				super.onClick();
				SupporterScene.this.add(new WndSupport(Icons.get(Icons.SHPX),
						Messages.get(SupporterScene.class, "btn_spd"),
						Messages.get(SupporterScene.class, "spd_msg"),
						new String[]{ Messages.get(SupporterScene.class, "spd_link") },
						new String[]{ PATREON }));
			}
		};
		btnSPD.icon(Icons.get(Icons.SHPX));

		StyledButton[] btns = { btnVD, btnSPD };
		float totalH = btns.length * BTN_HEIGHT + (btns.length - 1) * GAP;
		float top = insets.top + 20 + (h - 20 - totalH) / 2f;
		float left = insets.left + (w - elementWidth) / 2f;
		for (StyledButton b : btns) {
			b.textColor(Window.TITLE_COLOR);
			b.setSize(elementWidth, BTN_HEIGHT);
			b.setPos(left, top);
			align(b);
			add(b);
			top = b.bottom() + GAP;
		}
	}

	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade( TitleScene.class );
	}
}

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
import dev.catailog.vanisheddungeon.ui.ScrollPane;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.ui.Component;

import java.util.function.IntToDoubleFunction;

public class WndScaffold extends Window {

	public static final int SCREEN_MARGIN = 20;

	protected static final int GAP        = 2;
	protected static final int WIDTH_MIN  = 120;
	protected static final int WIDTH_MAX  = 220;
	protected static final int WIDTH_STEP = 20;

	private Component header;
	private Component footer;
	private final Component bodyContent = new Component();
	private ScrollPane body;

	protected WndScaffold() {
		super();
	}

	protected final void header(Component c) {
		header = c;
	}

	protected final void footer(Component c) {
		footer = c;
	}

	protected final Component bodyContent() {
		return bodyContent;
	}

	protected final void addToBody(Gizmo g) {
		bodyContent.add(g);
	}

	protected float layoutBody(int width) {
		return bodyContent.height();
	}

	protected float targetBodyHeight() {
		return PixelScene.MIN_HEIGHT_L - 10;
	}

	protected final void layoutWindow() {

		int width = chooseWidth(
				PixelScene.landscape(),
				WIDTH_MIN, WIDTH_MAX, WIDTH_STEP,
				targetBodyHeight(),
				this::layoutBody);

		float bodyH = layoutBody(width);
		bodyContent.setSize(width, bodyH);

		float headerH = 0;
		if (header != null) {
			add(header);
			header.setRect(0, 0, width, 0);
			headerH = header.height() + 2 * GAP;
		}

		float footerH = 0;
		if (footer != null) {
			add(footer);
			footer.setSize(width, 0);
			footerH = footer.height() + 2 * GAP;
		}

		body = new ScrollPane(bodyContent);
		add(body);

		float naturalH = headerH + bodyH + footerH;
		int h = clampHeight(naturalH, PixelScene.uiCamera.height, SCREEN_MARGIN);
		resize(width, h);

		float bodyBottom = h - footerH;
		body.setRect(0, headerH, width, bodyViewport(h, headerH, footerH));

		if (footer != null) {
			footer.setRect(0, bodyBottom + GAP, width, footer.height());
			bringToFront(footer);
		}
		if (header != null) {
			bringToFront(header);
		}
	}


	static int clampHeight(float naturalH, float screenH, int margin) {
		return (int) Math.min(naturalH, screenH - margin);
	}

	static float bodyViewport(float windowH, float headerH, float footerH) {
		return Math.max(0, windowH - headerH - footerH);
	}

	static int chooseWidth(boolean landscape, int minW, int maxW, int step,
	                       float targetH, IntToDoubleFunction bodyHeightAt) {
		int w = minW;
		if (landscape) {
			while (w < maxW && bodyHeightAt.applyAsDouble(w) > targetH) {
				w += step;
			}
		}
		return Math.min(w, maxW);
	}
}

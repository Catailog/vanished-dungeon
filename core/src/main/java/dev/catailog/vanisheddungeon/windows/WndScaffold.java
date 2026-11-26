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
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

import java.util.function.IntToDoubleFunction;

public class WndScaffold extends Window {

	public static final int SCREEN_MARGIN = 40;

	protected static final int GAP        = 2;
	public static final int WIDTH_MIN  = 120;
	public static final int WIDTH_MAX  = 220;
	protected static final int WIDTH_STEP = 20;

	public static final int BODY_PAD = 3;

	private Component header;
	private Component footer;
	private int footerFixedHeight = -1;
	private ScrollPane body;

	private final PaddedBody bodyContent = new PaddedBody();

	protected WndScaffold() {
		super();
	}

	protected WndScaffold( NinePatch chrome ) {
		super( 0, 0, chrome );
	}

	protected final void header(Component c) {
		header = c;
	}

	protected final void footer(Component c) {
		footer = c;
		footerFixedHeight = -1;
	}

	protected final void footer(Component c, int height) {
		footer = c;
		footerFixedHeight = height;
	}

	protected final Component bodyContent() {
		return bodyContent;
	}

	protected final void addToBody(Gizmo g) {
		bodyContent.add(g);
	}

	protected final RenderedTextBlock textBody(String text) {
		soleText = PixelScene.renderTextBlock(text, 6);
		if (!useHighlighting()) soleText.setHightlighting(false);
		addToBody(soleText);
		return soleText;
	}

	private RenderedTextBlock soleText;

	protected boolean useHighlighting() {
		return true;
	}

	protected float layoutBody(int width) {
		if (soleText != null) {
			soleText.maxWidth(width);
			soleText.setPos(0, 0);
			return soleText.height();
		}
		return bodyContent.height();
	}

	protected float targetBodyHeight() {
		return PixelScene.MIN_HEIGHT_L - 10;
	}

	protected int fixedWidth() {
		return -1;
	}

	protected final void layoutWindow() {

		int w = fixedWidth() > 0 ? fixedWidth() : chooseWidth(
				PixelScene.landscape(),
				WIDTH_MIN, WIDTH_MAX, WIDTH_STEP,
				targetBodyHeight(),
				ww -> layoutBody(ww - 2 * BODY_PAD));

		//Window는 크롬 테두리를 내용 너비 바깥 양쪽에 그림(Window 생성자 참고)
		//이걸 무시한 fixedWidth() 오버라이드는 화면이 실제로 줄 수 있는 것보다 더 요구해서
		//테두리가 양쪽으로 삐져나감. 테두리가 항상 화면 안에 있게 클램프.
		w = clampWidth(w, PixelScene.uiCamera.width, chrome.marginLeft() + chrome.marginRight());

		float bodyNat = layoutBody(w - 2 * BODY_PAD);
		bodyContent.setSize(w, bodyNat + 2 * BODY_PAD);

		if (header != null) add(header);
		if (footer != null) add(footer);

		body = new PaddedScroll(bodyContent);
		add(body);

		placeContents(w, bodyContent.height());
	}

	protected final void bodyReflow() {
		if (body != null) body.setPos(body.left(), body.top());
	}

	protected final void scrollBodyToBottom() {
		if (body != null) body.scrollTo(0, bodyContent.height());
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		bodyReflow();
	}

	protected int headerRightInset() {
		return 0;
	}

	private void placeContents(int w, float bodyH) {

		float headerH = Math.max( 0, closeRow() - BODY_PAD );
		if (header != null) {
			header.setRect(0, 0, w - headerRightInset() - closeInset(), 0);
			headerH = header.height() + 2 * GAP;
		}

		float footerH = 0;
		if (footer != null) {
			if (footerFixedHeight >= 0) {
				footer.setSize(w, footerFixedHeight);
			} else {
				footer.setSize(w, 0);
			}
			footerH = footer.height() + 2 * GAP;
		}

		float naturalH = headerH + bodyH + footerH;
		int h = clampHeight(naturalH, PixelScene.uiCamera.height, SCREEN_MARGIN);
		resize(w, h);

		boolean clamped = h < (int) Math.ceil(naturalH);
		float viewportH = clamped ? bodyViewport(h, headerH, footerH) : bodyH;
		body.setRect(0, headerH, w, viewportH);

		if (footer != null) {
			footer.setRect(0, h - footerH + GAP, w, footer.height());
			bringToFront(footer);
		}
		if (header != null) {
			bringToFront(header);
		}
	}

	static int clampHeight(float naturalH, float screenH, int margin) {
		return (int) Math.min(Math.ceil(naturalH), screenH - margin);
	}

	static int clampWidth(int width, float screenW, int chromeMargin) {
		return (int) Math.min(width, screenW - chromeMargin);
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

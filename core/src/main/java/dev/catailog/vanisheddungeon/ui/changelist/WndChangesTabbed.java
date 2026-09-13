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

package dev.catailog.vanisheddungeon.ui.changelist;

import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.PaddedBody;
import dev.catailog.vanisheddungeon.windows.PaddedScroll;
import dev.catailog.vanisheddungeon.windows.WndScaffold;
import dev.catailog.vanisheddungeon.windows.WndTabbed;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

import java.util.ArrayList;

public class WndChangesTabbed extends WndTabbed {

	protected static final int GAP	= 2;

	private ArrayList<RenderedTextBlock> texts = new ArrayList<>();

	public WndChangesTabbed(Image icon, String title, String... messages ) {

		super();

		int width = WndScaffold.WIDTH_MIN;

		PointerArea blocker = new PointerArea( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				onBackPressed();
			}
		};
		blocker.camera = PixelScene.uiCamera;
		add(blocker);

		IconTitle titlebar = new IconTitle( icon, title );
		titlebar.setRect( 0, 0, width, 0 );
		add(titlebar);

		//WndScaffold.BODY_PAD만큼 들인 너비 기준 자연 높이. WndScaffold의 chooseWidth()가
		//layoutBody(ww - 2*BODY_PAD)로 재는 것과 같은 기준
		//안 그러면 패딩 든 텍스트에 필요한 너비보다 좁게 고르게 됨
		RenderedTextBlock largest = null;
		for (int i = 0; i < messages.length; i++){
			RenderedTextBlock text = PixelScene.renderTextBlock( 6 );
			text.text( messages[i], width - 2*WndScaffold.BODY_PAD );
			texts.add(text);

			if (largest == null || text.height() > largest.height()){
				largest = text;
			}
		}

		while (PixelScene.landscape()
				&& largest.bottom() > (PixelScene.MIN_HEIGHT_L - 20)
				&& width < WndScaffold.WIDTH_MAX){
			width += 20;
			titlebar.setRect(0, 0, width, 0);

			largest = null;
			for (RenderedTextBlock text : texts){
				text.maxWidth(width - 2*WndScaffold.BODY_PAD);
				if (largest == null || text.height() > largest.height()){
					largest = text;
				}
			}
		}

		bringToFront(titlebar);

		width = clampWidth(width);
		titlebar.setRect(0, 0, width, 0);

		//각 페이지는 자기 PaddedScroll/PaddedBody 안에서 스크롤. WndScaffold 본문과 같은 조합
		//그냥 ScrollPane은 가장자리 패딩도 클릭 통과도 없음
		//addTab()은 아래 setRect()가 layout()을 일으키기 전에 pane을 add()해야 해서 두 패스로 만듦
		int w = width;
		ArrayList<PaddedScroll> panes = new ArrayList<>();
		float tallestPage = 0;
		for (RenderedTextBlock text : texts){
			text.maxWidth(w - 2*WndScaffold.BODY_PAD);
			text.setPos(0, 0);

			PaddedBody body = new PaddedBody();
			body.add(text);
			body.setSize(w, text.height() + 2*WndScaffold.BODY_PAD);
			if (body.height() > tallestPage) tallestPage = body.height();

			PaddedScroll pane = new PaddedScroll(body);
			panes.add(pane);
			addTab(new LabeledTab(numToNumeral(panes.size())), pane);
		}

		float topOffset = titlebar.bottom() + 2*GAP;
		int windowHeight = clampHeight(topOffset + tallestPage);
		float viewportH = windowHeight - topOffset;

		//resize()를 먼저 호출. 창 카메라 크기/위치를 잡는 게 이거고, 아래 setRect()가 부르는
		//ScrollPane.layout()이 그 카메라로 좌표를 변환함
		//순서가 반대면 모든 pane이 리사이즈 전(틀린) 카메라로 화면 위치를 계산함
		resize( width, windowHeight );

		for (PaddedScroll pane : panes){
			pane.setRect(0, topOffset, width, viewportH);
		}

		layoutTabs();
		select(0);

	}

	private String numToNumeral(int num){
		switch (num){
			case 1: return "I";
			case 2: return "II";
			case 3: return "III";
			case 4: return "IV";
			case 5: return "V";
			case 6: return "VI";
			case 7: return "VII";
			case 8: return "VIII";
			case 9: return "IX";
			case 10: return "X";
			default: return Integer.toString(num);
		}
	}
}

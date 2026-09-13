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

import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.ScrollingListPane;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndDocument extends WndScaffold {

	private static final int ITEM_HEIGHT = 18;

	private final Document doc;

	//ListTitle/ListItem은 일반 Component라 스캐폴드 본문에 바로 배치해도 안전
	//ScrollingListPane은 쓰지 않음. 살아 있는 ScrollPane이라 아이템을 추가하는 즉시
	//layout()에 확정된 카메라가 필요한데, 스캐폴드 본문(자기 카메라 있음)을 재는 중엔 아직 없음
	//ScrollPane 안에 ScrollPane을 넣으면 NPE가 남
	//클릭 가능한 행마다 ScrollingListPane의 내장 클릭 처리 대신 자기 PointerArea를 줌
	//Button 자체와 같은 패턴이고, 카메라는 클릭 시점에야 조회하므로 그땐 연결이 다 끝나 있음
	private ArrayList<Component> rows;
	private ArrayList<PointerArea> hotspots;

	public WndDocument(Document doc){
		super();
		this.doc = doc;

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {

		if (rows == null) {
			rows = new ArrayList<>();
			hotspots = new ArrayList<>();

			ScrollingListPane.ListTitle title = new ScrollingListPane.ListTitle(Messages.titleCase(doc.title()));
			addToBody(title);
			rows.add(title);
			hotspots.add(null);

			for (final String page : doc.pageNames()){
				final boolean found = doc.isPageFound(page);
				final ScrollingListPane.ListItem item = new ScrollingListPane.ListItem(
						doc.pageSprite(),
						null,
						found ? Messages.titleCase(doc.pageTitle(page)) : Messages.titleCase(Messages.get( this, "missing" ))
				);
				if (!found){
					item.hardlight(0x999999);
					item.hardlightIcon(0x999999);
				} else if (!doc.isPageRead(page)){
					item.hardlight(Window.TITLE_COLOR);
				}
				addToBody(item);
				rows.add(item);

				if (found) {
					PointerArea hotspot = new PointerArea(0, 0, 0, 0){
						@Override
						protected void onClick(PointerEvent event) {
							ShatteredPixelDungeon.scene().addToFront( new WndStory(
									doc.pageSprite(page),
									doc.pageTitle(page),
									doc.pageBody(page) ));
							doc.readPage(page);
							item.hardlight(Window.WHITE);
						}
					};
					addToBody(hotspot);
					hotspots.add(hotspot);
				} else {
					hotspots.add(null);
				}
			}
		}

		float pos = 0;
		for (int i = 0; i < rows.size(); i++){
			rows.get(i).setRect(0, pos, width, ITEM_HEIGHT);
			PointerArea hotspot = hotspots.get(i);
			if (hotspot != null){
				hotspot.x = 0;
				hotspot.y = pos;
				hotspot.width = width;
				hotspot.height = ITEM_HEIGHT;
			}
			pos += ITEM_HEIGHT;
		}

		return pos;
	}

}

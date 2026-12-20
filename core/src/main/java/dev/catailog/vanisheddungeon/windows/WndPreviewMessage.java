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
import dev.catailog.vanisheddungeon.ui.SettingPreview;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

//제목 아래에 움직이는 장면을 둔 도움말 창
public class WndPreviewMessage extends WndTitledMessage {

	public WndPreviewMessage( Image icon, String title, String message, SettingPreview preview ) {
		super( new Header( new IconTitle( icon, title ), preview ), message, false );
		layoutWindow();
	}

	//장면은 자기 카메라로 그려 창 본문의 스크롤 영역에 넣으면 잘리지 않으므로 스크롤하지 않는 제목 쪽에 둔다
	private static class Header extends Component {

		private static final int GAP = 3;

		private final IconTitle title;
		private final ColorBlock edge;
		private final SettingPreview preview;

		Header( IconTitle title, SettingPreview preview ) {
			this.title = title;
			add( title );
			edge = new ColorBlock( SettingPreview.WIDTH + 2, SettingPreview.HEIGHT + 2, 0xFF000000 );
			add( edge );
			this.preview = preview;
			add( preview );
		}

		@Override
		protected void layout() {
			title.setRect( x, y, width, 0 );
			edge.x = x + (width - edge.width()) / 2f;
			edge.y = title.bottom() + GAP;
			PixelScene.align( edge );
			preview.setRect( edge.x + 1, edge.y + 1, SettingPreview.WIDTH, SettingPreview.HEIGHT );
			height = edge.y + edge.height() - y;
		}
	}
}

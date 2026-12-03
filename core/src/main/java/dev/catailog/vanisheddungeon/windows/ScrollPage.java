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

import dev.catailog.vanisheddungeon.ui.ScrollPane;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.ui.Component;

//제목(위)과 단추(아래)는 그대로 두고 그 사이 본문만 스크롤하는 한 장.
//제목은 add로 놓고, 본문은 본문 맨 위를 0으로 잡아 addToBody로 놓는다
public class ScrollPage extends Component {

	//글자 테두리가 잘리지 않게 본문 칸을 창 가장자리 쪽으로 이만큼 넓힌다
	private static final int PAD = WndScaffold.BODY_PAD;

	private final PaddedBody body;
	private final ScrollPane pane;

	private float bodyTop;
	private float bodyHeight;
	private Component footer;
	private float footerHeight;

	public ScrollPage() {
		body = new PaddedBody();
		pane = new PaddedScroll( body );
		add( pane );
	}

	//스스로 스크롤하는 본문
	public ScrollPage( ScrollPane own ) {
		body = null;
		pane = own;
		add( pane );
	}

	public final void addToBody( Gizmo g ) {
		body.add( g );
	}

	public final float bodyTop() {
		return bodyTop;
	}

	public final void bodyTop( float top ) {
		bodyTop = top;
	}

	public final void bodyHeight( float height ) {
		bodyHeight = height;
	}

	public final void footer( Component c, float height ) {
		footer = c;
		footerHeight = height;
		add( c );
	}

	public float naturalHeight( float width ) {
		if (body == null) {
			pane.setRect( 0, bodyTop, width, 0 );
			bodyHeight = pane.content().height();
		}
		return total( bodyTop, bodyHeight, footerHeight );
	}

	//나눠 더한 소수 오차. 이만큼 모자란 것은 다 들어가는 것으로 봐야 막대가 생기거나 창이 한 칸 커지지 않는다
	private static final float ROUNDING = 0.01f;

	static float total( float bodyTop, float bodyHeight, float footerHeight ) {
		return Math.round( (bodyTop + bodyHeight + footerHeight) * 100 ) / 100f;
	}

	@Override
	protected void layout() {
		float shown = viewport( bodyHeight, height, bodyTop, footerHeight );
		if (body == null) {
			pane.setRect( x, y + bodyTop, width, shown );
		} else {
			float bodyFull = PAD + bodyHeight + (footer == null ? PAD : 0);
			body.setSize( width + 2 * PAD, bodyFull );
			//넘치는 본문은 아래 탭 테두리를 덮지 않게 창 안에서 자른다
			pane.setRect( x - PAD, y + bodyTop - PAD, width + 2 * PAD, shown < bodyHeight ? PAD + shown : bodyFull );
		}
		if (footer != null) {
			footer.setRect( x, y + height - footerHeight, width, footerHeight );
		}
	}

	static float viewport( float bodyHeight, float pageHeight, float bodyTop, float footerHeight ) {
		float room = WndScaffold.bodyViewport( pageHeight, bodyTop, footerHeight );
		return room >= bodyHeight - ROUNDING ? bodyHeight : room;
	}
}

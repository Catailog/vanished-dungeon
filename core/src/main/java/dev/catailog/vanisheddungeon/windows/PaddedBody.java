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

import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;

public class PaddedBody extends Component {

	private int bodyShift = 0;

	@Override
	protected void layout() {
		if (bodyShift != WndScaffold.BODY_PAD) {
			float d = WndScaffold.BODY_PAD - bodyShift;
			for (Gizmo g : members) {
				if (g instanceof Component) {
					Component c = (Component) g;
					c.setPos(c.left() + d, c.top() + d);
				} else if (g instanceof Visual) {
					Visual v = (Visual) g;
					v.x += d;
					v.y += d;
				}
			}
			bodyShift = WndScaffold.BODY_PAD;
		}
	}

	//내용을 통째로 다시 만드는 경우(페이지 전환 등) 자식이 각자 로컬 (0,0) 기준 위치로 다시 add됨
	//그래서 이미 적용했다고 건너뛰지 말고 다음 layout()에서 밀기를 다시 해야 함
	@Override
	public synchronized void clear() {
		super.clear();
		bodyShift = 0;
	}
}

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

package dev.catailog.vanisheddungeon.extras;

import dev.catailog.vanisheddungeon.effects.terrain.Beats;
import dev.catailog.vanisheddungeon.effects.terrain.Bubbles;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.Iterator;

//새 소식 연금솥 줄 아이콘: 게임의 솥과 같은 박자와 모양으로 물 위에 거품이 오른다(악마의 전당과 용광로가 아니면 솥에 김은 없다)
public class ChangeIconFx extends Image {

	private final Image icon;
	private final ArrayList<int[]> surface = new ArrayList<>();
	private final Beats.Track beats = Bubbles.BEATS.track();
	private final ArrayList<Image> bubbles = new ArrayList<>();

	public ChangeIconFx( Image icon ){
		super();
		this.icon = icon;
		width = icon.width;
		height = icon.height;
		findSurface();
	}

	//게임의 솥은 그림에 뚫린 칸으로 비치는 물에서 거품이 오른다. 위에서 본 솥 아이콘에서는 초록 물 픽셀이 그 자리다
	private void findSurface(){
		if (icon.texture == null || icon.texture.bitmap == null) return;
		Pixmap pm = icon.texture.bitmap;
		RectF f = icon.frame();
		int x0 = Math.round( f.left * pm.getWidth() ), y0 = Math.round( f.top * pm.getHeight() );
		for (int y = 0; y < (int) icon.height; y++){
			for (int x = 0; x < (int) icon.width; x++){
				int c = pm.getPixel( x0 + x, y0 + y );
				int r = c >>> 24, g = (c >>> 16) & 0xFF, b = (c >>> 8) & 0xFF, a = c & 0xFF;
				if (a > 0 && g > r + 15 && g > b + 15) surface.add( new int[]{ x, y } );
			}
		}
	}

	@Override
	public void update() {
		super.update();
		icon.x = x;
		icon.y = y;
		icon.scale.set( scale );
		icon.update();

		beats.advance( Game.elapsed );
		for (int e; (e = beats.poll()) >= 0; ){
			if (surface.isEmpty()) continue;
			int[] p = surface.get( beats.index( e, 0, surface.size() ) );
			Bubbles.Bubble bubble = new Bubbles.Bubble();
			bubble.reset( x + p[0] * scale.x, y + p[1] * scale.y );
			bubbles.add( bubble );
		}

		for (Iterator<Image> it = bubbles.iterator(); it.hasNext(); ){
			Image b = it.next();
			b.update();
			if (!b.alive) it.remove();
		}
	}

	@Override
	public void draw() {
		super.draw();
		icon.camera = camera();
		icon.draw();
		for (Image b : bubbles){
			b.camera = camera();
			b.draw();
		}
	}
}

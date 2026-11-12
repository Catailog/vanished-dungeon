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

package dev.catailog.vanisheddungeon.levels.rooms.standard;

import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import com.watabou.utils.Point;

//doesn't look much like a bridge, but can easily use it internally
public class RegionDecoBridgeRoom extends StandardBridgeRoom {

	//can be large because the line breaks the space up
	public float[] sizeCatProbs(){
		return new float[]{2, 1, 0};
	}

	@Override
	public int minWidth() {
		return stairRole() == StairRole.NONE ? super.minWidth() : Math.max(super.minWidth(), 8);
	}

	@Override
	public int minHeight() {
		return stairRole() == StairRole.NONE ? super.minHeight() : Math.max(super.minHeight(), 8);
	}

	//계단은 가르는 줄 양쪽에 서고 줄 위의 다리에는 서지 않는다
	@Override
	protected boolean stairZone( Level level, Point p ) {
		return !spaceRect.inside( p );
	}

	protected int maxBridgeWidth( int roomDimension ) {
		return 1;
	}

	protected int spaceTile(){
		return Terrain.REGION_DECO_ALT;
	}

	@Override
	protected int bridgeTile() {
		return Terrain.EMPTY_SP;
	}

	@Override
	public boolean canMerge(Level l, Room other, Point p, int mergeTerrain) {
		int cell = l.pointToCell(pointInside(p, 1));
		return super.canMerge(l, other, p, mergeTerrain) && l.map[cell] != Terrain.CHASM;
	}

	//장애물이 위아래로 붙어 겹쳐 보이지 않게 다리에서 한 칸씩 걸러 낭떠러지로 바꾼다
	@Override
	public void paint(Level level) {
		super.paint(level);

		for (int x = spaceRect.left; x < spaceRect.right; x++){
			for (int y = spaceRect.top; y < spaceRect.bottom; y++){
				int dist = Math.max(distance(x, bridgeRect.left, bridgeRect.right), distance(y, bridgeRect.top, bridgeRect.bottom));
				if (dist > 0 && dist % 2 == 0) Painter.set(level, x, y, Terrain.CHASM);
			}
		}
	}

	//a에서 [from, to) 구간까지의 칸 수
	private static int distance(int a, int from, int to){
		if (a < from) return from - a;
		if (a >= to) return a - to + 1;
		return 0;
	}
}

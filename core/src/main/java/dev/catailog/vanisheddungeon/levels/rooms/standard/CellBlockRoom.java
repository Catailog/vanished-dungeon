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
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class CellBlockRoom extends StandardRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 3, 1};
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );
		Painter.fill( level, this, 3, Terrain.WALL );

		Rect internal = new EmptyRoom();
		internal.set(left+3, top+3, right-3, bottom-3);

		int rows = (internal.width() - 1)/3;
		int cols = (internal.height() - 1)/3;

		if (internal.height() == 11) cols--;
		if (internal.width() == 11) rows--;

		int w = (internal.width() - 2 - (rows-1))/rows;
		int h = (internal.height() - 2 - (cols-1))/cols;

		int Wspacing = (rows * w + (rows+1)) == internal.width() ? 1 : 2;
		int Hspacing = (cols * h + (cols+1)) == internal.height() ? 1 : 2;

		Boolean topBottomDoors = rows > cols || (rows == cols && Random.Int(2) == 0);

		if (rows == 1 || cols == 1){
			topBottomDoors = !topBottomDoors;
		}

		if (rows == 1 && cols == 1){
			topBottomDoors = null;
		}

		ArrayList<Point> weights = new ArrayList<>();

		for (int x = 0; x < rows; x++){
			for (int y = 0; y < cols; y++){
				//no center room
				if (rows == 3 && cols == 3 && x == 1 && y == 1) continue;

				int left = internal.left + 1 + (x * (w + Wspacing));
				int top = internal.top + 1 + (y * (h + Hspacing));

				Painter.fill(level, left, top, w, h, Terrain.EMPTY_SP);

				Point door = null;
				if (topBottomDoors == null) {
					switch (Random.Int(4)){
						case 0: door = new Point(internal.left, internal.top + internal.height()/2); break;
						case 1: door = new Point(internal.left + internal.width()/2, internal.top); break;
						case 2: door = new Point(internal.right, internal.top + internal.height()/2); break;
						case 3: door = new Point(internal.left + internal.width()/2, internal.bottom); break;
					}
				} else if (topBottomDoors){
					if (y == 0){
						door = new Point(left + w/2, top-1);
					} else if (y == cols-1){
						door = new Point(left + w/2-1, top+h);
					} else if (x == 0) {
						door = new Point(left-1, top+h/2-1);
					} else if (x == rows-1){
						door = new Point(left+w, top+h/2);
					}
				} else {
					if (x == 0){
						door = new Point(left-1, top+h/2-1);
					} else if (x == rows-1){
						door = new Point(left+w, top+h/2);
					} else if (y == 0) {
						door = new Point(left + w/2, top-1);
					} else if (y == cols-1){
						door = new Point(left + w/2-1, top+h);
					}
				}

				Point weight = null;
				if (door != null){
					Painter.set(level, door, Terrain.DOOR);
					weight = weightSpot(internal, left, top, w, h, door);
					weights.add(weight);
				}
			}
		}

		if (!weights.isEmpty()){
			int rack = Random.Int(weights.size());
			for (int i = 0; i < weights.size(); i++){
				Painter.set(level, weights.get(i), i == rack ? Terrain.STATUE_SP : Terrain.STATUE);
			}
		}

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}
	}

	//문이 난 벽의 반대쪽 줄에서 문과 먼 구석. 문이 가운데면 감방 구역 바깥쪽 구석
	private static Point weightSpot( Rect internal, int left, int top, int w, int h, Point door ){
		int right = left + w - 1;
		int bottom = top + h - 1;
		if (door.y < top || door.y > bottom){
			int y = door.y < top ? bottom : top;
			return new Point(farther(left, right, door.x, internal.left + internal.right), y);
		} else {
			int x = door.x < left ? right : left;
			return new Point(x, farther(top, bottom, door.y, internal.top + internal.bottom));
		}
	}

	//같은 거리면 감방 구역 가운데에서 먼 쪽. edgeSum은 감방 구역 양 끝 좌표의 합이다
	private static int farther( int a, int b, int from, int edgeSum ){
		int da = Math.abs(a - from), db = Math.abs(b - from);
		if (da != db) return da > db ? a : b;
		return Math.abs(2*b - edgeSum) > Math.abs(2*a - edgeSum) ? b : a;
	}
}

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
		return new float[]{0, 1, 0};
	}

	@Override
	public int maxWidth() {
		return Math.min( super.maxWidth(), MAX_SIZE );
	}

	@Override
	public int maxHeight() {
		return Math.min( super.maxHeight(), MAX_SIZE );
	}

	private static final int MAX_SIZE = 12;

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
		cells = new ArrayList<>();
		cellWeights = new ArrayList<>();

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
				cells.add(new Rect(left, top, left + w - 1, top + h - 1));
				cellWeights.add(weight);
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

	//감방마다 양 끝을 포함하는 칸과 그 감방의 장애물(없으면 null)
	private ArrayList<Rect> cells;
	private ArrayList<Point> cellWeights;

	//계단은 늘 감방 안의 잘 보이는 칸에 서고, 그 감방의 장애물은 없앤다. 감방 문 옆이어도 되지만 문 바로 위는 문이 가린다.
	//모든 감방의 그런 칸 가운데에서 던전 시드로 고른다
	@Override
	public int stairCell( Level level ) {
		Stairs.Terrains map = Stairs.of( level );
		int w = level.width();
		ArrayList<Integer> spots = new ArrayList<>();
		ArrayList<Integer> spotWeights = new ArrayList<>();
		for (int i = 0; i < cells.size(); i++) {
			Rect cell = cells.get( i );
			int weight = cellWeights.get( i ) == null ? -1 : level.pointToCell( cellWeights.get( i ) );
			Stairs.Terrains cleared = ( x, y ) -> x + y * w == weight ? Terrain.EMPTY_SP : map.at( x, y );
			for (int y = cell.top; y <= cell.bottom; y++) {
				for (int x = cell.left; x <= cell.right; x++) {
					int c = x + y * w;
					if (Stairs.allowed( cleared, x, y, stairDoorSpots() ) && level.map[c + w] != Terrain.DOOR
							&& level.findMob( c ) == null) {
						spots.add( c );
						spotWeights.add( weight );
					}
				}
			}
		}
		if (spots.isEmpty()) return -1;
		int pick = Random.Int( spots.size() );
		if (spotWeights.get( pick ) != -1) Painter.set( level, spotWeights.get( pick ), Terrain.EMPTY_SP );
		return spots.get( pick );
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

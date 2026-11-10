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

public class SegmentedRoom extends StandardRoom {

	@Override
	public int minWidth() {
		return Math.max(super.minWidth(), 7);
	}
	
	@Override
	public int minHeight() {
		return Math.max(super.minHeight(), 7);
	}
	
	@Override
	public float[] sizeCatProbs() {
		return new float[]{9, 3, 1};
	}

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.EMPTY );
		
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
			//set door areas to be empty to help with create walls logic
			Painter.set(level, door, Terrain.EMPTY);
		}
		
		segments = new ArrayList<>();
		createWalls( level, new Rect(left+1, top+1, right-1, bottom-1));
		placeWeaponStand( level );
	}

	//더 나누지 않은 칸들. 좌표는 양 끝을 포함한다
	private ArrayList<Rect> segments;

	//바깥 문이 없고 칸막이 틈이 한쪽에만 난 막다른 칸 하나를 골라, 틈에서 가장 먼 구석에 무기 받침대를 둔다
	private void placeWeaponStand( Level level ){
		ArrayList<Rect> deadEnds = new ArrayList<>();
		ArrayList<ArrayList<Point>> deadEndGaps = new ArrayList<>();
		for (Rect s : segments){
			ArrayList<Point> gaps = new ArrayList<>();
			boolean door = false;
			int sides = 0;
			for (int side = 0; side < 4; side++){
				boolean open = false;
				int len = side < 2 ? s.width()+1 : s.height()+1;
				for (int i = 0; i < len; i++){
					Point p;
					switch (side){
						case 0: p = new Point(s.left + i, s.top - 1); break;
						case 1: p = new Point(s.left + i, s.bottom + 1); break;
						case 2: p = new Point(s.left - 1, s.top + i); break;
						default: p = new Point(s.right + 1, s.top + i); break;
					}
					if (level.map[level.pointToCell(p)] == Terrain.WALL) continue;
					if (!inside(p)) door = true;
					gaps.add(p);
					open = true;
				}
				if (open) sides++;
			}
			if (!door && sides == 1){
				deadEnds.add(s);
				deadEndGaps.add(gaps);
			}
		}
		if (deadEnds.isEmpty()) return;

		int pick = Random.Int(deadEnds.size());
		Rect s = deadEnds.get(pick);
		ArrayList<Point> gaps = deadEndGaps.get(pick);

		Point[] corners = {
				new Point(s.left, s.top), new Point(s.right, s.top),
				new Point(s.left, s.bottom), new Point(s.right, s.bottom)
		};
		ArrayList<Point> farthest = new ArrayList<>();
		int best = -1;
		for (Point c : corners){
			int dist = Integer.MAX_VALUE;
			for (Point g : gaps){
				dist = Math.min(dist, Math.abs(c.x - g.x) + Math.abs(c.y - g.y));
			}
			if (dist > best){
				best = dist;
				farthest.clear();
			}
			if (dist == best) farthest.add(c);
		}
		//틈 바로 앞이면 들어오는 길을 막는다
		if (best <= 1) return;

		Painter.set(level, Random.element(farthest), Terrain.REGION_DECO);
	}

	private void createWalls( Level level, Rect area ){
		if (Math.max(area.width()+1, area.height()+1) < 5
				|| Math.min(area.width()+1, area.height()+1) < 3){
			segments.add(area);
			return;
		}

		boolean split = false;
		int tries = 10;
		
		//splitting top/bottom
		if (area.width() > area.height() || (area.width() == area.height() && Random.Int(2) == 0)){
			
			do{
				int splitX = Random.IntRange(area.left+2, area.right-2);
				
				if (level.map[splitX + level.width()*(area.top-1)] == Terrain.WALL
						&& level.map[splitX + level.width()*(area.bottom+1)] == Terrain.WALL){
					tries = 0;
					split = true;
					
					Painter.drawLine(level, new Point(splitX, area.top), new Point(splitX, area.bottom), Terrain.WALL);
					
					int spaceTop = Random.IntRange(area.top, area.bottom-1);
					Painter.set(level, splitX, spaceTop, Terrain.EMPTY);
					Painter.set(level, splitX, spaceTop+1, Terrain.EMPTY);
					
					createWalls(level, new Rect(area.left, area.top, splitX-1, area.bottom));
					createWalls(level, new Rect(splitX+1, area.top, area.right, area.bottom));
				}
				
			} while (--tries > 0);
			
		//splitting left/right
		} else {
			
			do{
				int splitY = Random.IntRange(area.top+2, area.bottom-2);
				
				if (level.map[area.left-1 + level.width()*splitY] == Terrain.WALL
						&& level.map[area.right+1 + level.width()*splitY] == Terrain.WALL){
					tries = 0;
					split = true;
					
					Painter.drawLine(level, new Point(area.left, splitY), new Point(area.right, splitY), Terrain.WALL);
					
					int spaceLeft = Random.IntRange(area.left, area.right-1);
					Painter.set(level, spaceLeft, splitY, Terrain.EMPTY);
					Painter.set(level, spaceLeft+1, splitY, Terrain.EMPTY);
					
					createWalls(level, new Rect(area.left, area.top, area.right, splitY-1));
					createWalls(level, new Rect(area.left, splitY+1, area.right, area.bottom));
				}
				
			} while (--tries > 0);
		
		}

		if (!split) segments.add(area);
	}
}

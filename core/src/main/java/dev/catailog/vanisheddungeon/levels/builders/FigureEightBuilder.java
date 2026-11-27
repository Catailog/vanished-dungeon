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

package dev.catailog.vanisheddungeon.levels.builders;

import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.connection.ConnectionRoom;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class FigureEightBuilder extends RegularBuilder {
	
	//These methods allow for the adjusting of the shape of the loop
	//by default the loop is a perfect circle, but it can be adjusted
	
	//increasing the exponent will increase the the curvature, making the loop more oval shaped.
	private int curveExponent = 0;
	
	//This is a percentage (range 0-1) of the intensity of the curve function
	// 0 makes for a perfect linear curve (circle)
	// 1 means the curve is completely determined by the curve exponent
	private float curveIntensity = 1;
	
	//Adjusts the starting point along the loop.
	// a common example, setting to 0.25 will make for a short fat oval instead of a long one.
	private float curveOffset = 0;
	
	public FigureEightBuilder setLoopShape(int exponent, float intensity, float offset){
		this.curveExponent = Math.abs(exponent);
		curveIntensity = intensity % 1f;
		curveOffset = offset % 0.5f;
		return this;
	}
	
	private float targetAngle( float percentAlong ){
		percentAlong += curveOffset;
		return 360f * (float)(
				curveIntensity * curveEquation(percentAlong)
						+ (1-curveIntensity)*(percentAlong)
						- curveOffset);
	}
	
	private double curveEquation( double x ){
		return Math.pow(4, 2*curveExponent)
				*(Math.pow((x % 0.5f )-0.25, 2*curveExponent + 1))
				+ 0.25 + 0.5*Math.floor(2*x);
	}
	
	private Room landmarkRoom;
	
	public FigureEightBuilder setLandmarkRoom(Room room){
		landmarkRoom = room;
		return this;
	}
	
	private boolean hubLandmark = false;

	private static Room largestLandmark( ArrayList<Room> candidates, boolean needOpen ){
		Room best = null;
		for (Room r : candidates){
			if ( r.maxConnections(Room.ALL) >= 4 && (!needOpen || allFacesOpen(r)) &&
					(best == null || best.minWidth()*best.minHeight() < r.minWidth()*r.minHeight())){
				best = r;
			}
		}
		return best;
	}

	ArrayList<Room> firstLoop, secondLoop;
	PointF firstLoopCenter, secondLoopCenter;
	
	@Override
	public ArrayList<Room> build(ArrayList<Room> rooms) {
		setupRooms(rooms);
		
		if (landmarkRoom == null && !hubLandmark){
			//prefer large and giant standard rooms over others
			//두 고리가 네 방향으로 드나드는 방이라 벽면이 모두 열린 방을 고른다. 고리에 없으면 갈래 방에서 데려오고,
			//그런 방이 아예 없으면 통로 방을 하나 만들어 쓴다. 고른 방은 다시 짓는 동안에도 그대로 쓰인다
			landmarkRoom = largestLandmark(mainPathRooms, true);
			boolean fromPath = landmarkRoom != null;
			if (landmarkRoom == null) landmarkRoom = largestLandmark(multiConnections, true);
			if (landmarkRoom == null) hubLandmark = true;
			//add another room to the path to compensate
			if (fromPath && !multiConnections.isEmpty()){
				mainPathRooms.add(multiConnections.remove(0));
			}
		}
		if (hubLandmark){
			landmarkRoom = ConnectionRoom.createRoom();
			rooms.add(landmarkRoom);
		}
		mainPathRooms.remove(landmarkRoom);
		multiConnections.remove(landmarkRoom);
		
		float startAngle = Random.Float(0, 360);

		int roomsOnFirstLoop = mainPathRooms.size()/2;
		if (mainPathRooms.size() % 2 == 1) roomsOnFirstLoop += Random.Int(2);

		ArrayList<Room> roomsToLoop = (ArrayList<Room>) mainPathRooms.clone();

		ArrayList<Room> firstLoopTemp = new ArrayList<>();
		firstLoopTemp.add(landmarkRoom);
		for (int i = 0; i < roomsOnFirstLoop; i++){
			firstLoopTemp.add(roomsToLoop.remove(0));
		}
		firstLoopTemp.add((firstLoopTemp.size()+1)/2, entrance);

		float[] pathTunnels = pathTunnelChances.clone();

		firstLoop = new ArrayList<>();
		for (Room r : firstLoopTemp){
			firstLoop.add(r);

			int tunnels = Random.chances(pathTunnels);
			if (tunnels == -1){
				pathTunnels = pathTunnelChances.clone();
				tunnels = Random.chances(pathTunnels);
			}
			pathTunnels[tunnels]--;

			for (int j = 0; j < tunnels; j++){
				firstLoop.add(ConnectionRoom.createRoom());
			}
		}
		ArrayList<Room> secondLoopTemp = new ArrayList<>();
		secondLoopTemp.add(landmarkRoom);
		secondLoopTemp.addAll(roomsToLoop);
		if (exit != null) secondLoopTemp.add((secondLoopTemp.size()+1)/2, exit);

		secondLoop = new ArrayList<>();
		for (Room r : secondLoopTemp){
			secondLoop.add(r);

			int tunnels = Random.chances(pathTunnels);
			if (tunnels == -1){
				pathTunnels = pathTunnelChances.clone();
				tunnels = Random.chances(pathTunnels);
			}
			pathTunnels[tunnels]--;

			for (int j = 0; j < tunnels; j++){
				secondLoop.add(ConnectionRoom.createRoom());
			}
		}
		
		float[] firstAngles = new float[firstLoop.size()+1];
		for (int i = 1; i <= firstLoop.size(); i++){
			firstAngles[i] = stretched( startAngle + targetAngle( i / (float)firstLoop.size()) );
		}
		float[] secondAngles = new float[secondLoop.size()+1];
		for (int i = 1; i <= secondLoop.size(); i++){
			secondAngles[i] = stretched( startAngle + 180f + targetAngle( i / (float)secondLoop.size()) );
		}
		ArrayList<ArrayList<Room>> loops = new ArrayList<>();
		loops.add(firstLoop);
		loops.add(secondLoop);
		ArrayList<float[]> loopAngles = new ArrayList<>();
		loopAngles.add(firstAngles);
		loopAngles.add(secondAngles);
		fitLoopFaces(loops, loopAngles);

		landmarkRoom.setSize();
		landmarkRoom.setPos(0, 0);
		
		Room prev = landmarkRoom;
		float targetAngle;
		ArrayList<Room> tunnels = new ArrayList<>();
		for (int i = 1; i < firstLoop.size(); i++){
			Room r = firstLoop.get(i);
			targetAngle = firstAngles[i];
			if (placeLoopStep(rooms, tunnels, prev, r, targetAngle)) {
				prev = r;
				if (!rooms.contains(prev))
					rooms.add(prev);
			} else {
				//FIXME this is lazy, there are ways to do this without relying on chance
				return null;
			}
		}
		firstLoop.addAll(tunnels);
		tunnels.clear();

		if (!closeLoop(rooms, firstLoop, prev, landmarkRoom)){
			return null;
		}
		
		prev = landmarkRoom;
		for (int i = 1; i < secondLoop.size(); i++){
			Room r = secondLoop.get(i);
			targetAngle = secondAngles[i];
			if (placeLoopStep(rooms, tunnels, prev, r, targetAngle)) {
				prev = r;
				if (!rooms.contains(prev))
					rooms.add(prev);
			} else {
				//FIXME this is lazy, there are ways to do this without relying on chance
				return null;
			}
		}
		secondLoop.addAll(tunnels);

		if (!closeLoop(rooms, secondLoop, prev, landmarkRoom)){
			return null;
		}
		
		if (shop != null) {
			float angle;
			int tries = 10;
			do {
				angle = placeRoom(rooms, entrance, shop, Random.Float(360f));
				tries--;
			} while (angle == -1 && tries >= 0);
			if (angle == -1) return null;
		}
		
		firstLoopCenter = new PointF();
		for (Room r : firstLoop){
			firstLoopCenter.x += (r.left + r.right)/2f;
			firstLoopCenter.y += (r.top + r.bottom)/2f;
		}
		firstLoopCenter.x /= firstLoop.size();
		firstLoopCenter.y /= firstLoop.size();
		
		secondLoopCenter = new PointF();
		for (Room r : secondLoop){
			secondLoopCenter.x += (r.left + r.right)/2f;
			secondLoopCenter.y += (r.top + r.bottom)/2f;
		}
		secondLoopCenter.x /= secondLoop.size();
		secondLoopCenter.y /= secondLoop.size();
		
		ArrayList<Room> branchable = new ArrayList<>(firstLoop);
		branchable.addAll(secondLoop);
		branchable.remove(landmarkRoom); //remove once so it isn't present twice
		
		ArrayList<Room> roomsToBranch = new ArrayList<>();
		roomsToBranch.addAll(multiConnections);
		roomsToBranch.addAll(singleConnections);
		weightRooms(branchable);
		if (!createBranches(rooms, branchable, roomsToBranch, branchTunnelChances)){
			return null;
		}
		
		findNeighbours(rooms);
		
		for (Room r : rooms){
			for (Room n : r.neigbours){
				if (!n.connected.containsKey(r)
						&& Random.Float() < extraConnectionChance){
					r.connect(n);
				}
			}
		}
		
		return rooms;
	}
	
	@Override
	protected float randomBranchAngle( Room r ) {
		PointF center;
		if (firstLoop.contains(r)){
			center = firstLoopCenter;
		} else {
			center = secondLoopCenter;
		}
		if (center == null)
			return super.randomBranchAngle( r );
		else {
			//generate four angles randomly and return the one which points closer to the center
			float toCenter = angleBetweenPoints( new PointF((r.left + r.right)/2f, (r.top + r.bottom)/2f), center);
			if (toCenter < 0) toCenter += 360f;
			
			float currAngle = Random.Float(360f);
			for( int i = 0; i < 4; i ++){
				float newAngle = Random.Float(360f);
				if (Math.abs(toCenter - newAngle) < Math.abs(toCenter - currAngle)){
					currAngle = newAngle;
				}
			}
			return currAngle;
		}
	}
	
}

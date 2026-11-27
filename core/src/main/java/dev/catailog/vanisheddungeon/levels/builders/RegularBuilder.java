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
import dev.catailog.vanisheddungeon.levels.rooms.connection.MazeConnectionRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.ShopRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.LinkedHashSet;

//Introduces the concept of a main path, and branches
// with tunnels padding rooms placed in them
public abstract class RegularBuilder extends Builder {
	
	// *** Parameter values for level building logic ***
	// note that implementations do not have to use al of these variables
	
	protected float pathVariance = 45f;
	
	public RegularBuilder setPathVariance( float var ){
		pathVariance = var;
		return this;
	}
	
	//path length is the percentage of pathable rooms that are on the main path
	protected float pathLength = 0.25f;
	//The chance weights for extra rooms to be added to the path
	protected float[] pathLenJitterChances = new float[]{0, 0, 0, 1};
	//default is 25% of multi connection rooms, plus 3
	
	public RegularBuilder setPathLength( float len, float[] jitter ){
		pathLength = len;
		pathLenJitterChances = jitter;
		return this;
	}
	
	protected float[] pathTunnelChances = new float[]{2, 2, 1};
	protected float[] branchTunnelChances = new float[]{1, 1, 0};
	
	public RegularBuilder setTunnelLength( float[] path, float[] branch){
		pathTunnelChances = path;
		branchTunnelChances = branch;
		return this;
	}

	//each adjacency is processed twice, so this gives a ~50% chance to connect two adjacent rooms
	protected float extraConnectionChance = 0.30f;
	
	public RegularBuilder setExtraConnectionChance( float chance ){
		extraConnectionChance = chance;
		return this;
	}

	//갈래 방을 놓아 보는 횟수. 둘 이상이면 층의 테두리를 가장 덜 넓히는 자리를 고른다
	protected int branchPlacements = 1;

	public RegularBuilder setBranchPlacements( int placements ){
		branchPlacements = placements;
		return this;
	}

	//고리를 세로로 늘이는 배수. 고리의 방을 놓는 방향에서 가로 성분을 이만큼 줄인다
	protected float loopStretch = 1f;

	public RegularBuilder setLoopStretch( float stretch ){
		loopStretch = stretch;
		return this;
	}

	//각도는 0이 위쪽, 90이 오른쪽이다
	protected float stretched( float angle ){
		if (loopStretch == 1f) return angle;
		double a = Math.toRadians(angle);
		float result = (float)Math.toDegrees(Math.atan2(Math.sin(a) / loopStretch, Math.cos(a)));
		return result < 0 ? result + 360f : result;
	}
	
	// *** Room Setup ***
	
	protected Room entrance = null;
	protected Room exit = null;
	protected Room shop = null;

	protected ArrayList<Room> mainPathRooms = new ArrayList<>();

	protected ArrayList<Room> multiConnections = new ArrayList<>();
	protected ArrayList<Room> singleConnections = new ArrayList<>();
	
	protected void setupRooms(ArrayList<Room> rooms){
		for(Room r : rooms){
			r.setEmpty();
		}
		
		entrance = exit = shop = null;
		mainPathRooms.clear();
		singleConnections.clear();
		multiConnections.clear();
		for (Room r : rooms){
			if (r.isEntrance()){
				entrance = r;
			} else if (r.isExit()) {
				exit = r;
			} else if (r instanceof ShopRoom && r.maxConnections(Room.ALL) == 1){
				shop = r;
			} else if (r.maxConnections(Room.ALL) > 1){
				multiConnections.add(r);
			} else if (r.maxConnections(Room.ALL) == 1){
				singleConnections.add(r);
			}
		}

		//this weights larger rooms to be much more likely to appear in the main loop, by placing them earlier in the multiconnections list
		weightRooms(multiConnections);
		Random.shuffle(multiConnections);
		multiConnections = new ArrayList<>(new LinkedHashSet<>(multiConnections));
		//shuffle one more time to ensure that the actual ordering of the path doesn't put big rooms early
		Random.shuffle(multiConnections);

		int roomsOnMainPath = (int)(multiConnections.size()*pathLength) + Random.chances(pathLenJitterChances);

		while (roomsOnMainPath > 0 && !multiConnections.isEmpty()){
			Room r = multiConnections.remove(0);
			if (r instanceof StandardRoom){
				roomsOnMainPath -= ((StandardRoom) r).sizeFactor();
			} else {
				roomsOnMainPath--;
			}
			mainPathRooms.add(r);
		}
	}
	
	// *** Loop Placement ***

	//고리의 방은 앞 방에서 들어오는 벽면과 다음 방으로 나가는 벽면에 문 자리가 있어야 한다.
	//angles.get(l)[i]는 loops.get(l)의 i번째 방을 놓을 각도이고, 마지막 칸은 고리를 닫는 각도다.
	//벽면이 닫힌 방은 두 벽면이 맞는 자리 가운데 원래 자리에서 가장 가까운 곳으로 옮기고, 맞는 자리가 없으면 갈래로 보낸다.
	//빈 자리는 벽면이 모두 열린 갈래 방, 없으면 그 자리에 벽면이 맞는 갈래 방, 그것도 없으면 통로 방으로 채운다.
	//벽면이 모두 열린 방은 남은 자리를 원래 순서대로 채운다
	protected void fitLoopFaces( ArrayList<ArrayList<Room>> loops, ArrayList<float[]> angles ){
		ArrayList<int[]> slots = new ArrayList<>();
		ArrayList<Room> slotRooms = new ArrayList<>();
		for (int l = 0; l < loops.size(); l++){
			ArrayList<Room> loop = loops.get(l);
			for (int i = 1; i < loop.size(); i++){
				Room r = loop.get(i);
				if (mainPathRooms.contains(r) && !r.isEntrance() && !r.isExit()){
					slots.add(new int[]{l, i});
					slotRooms.add(r);
				}
			}
		}

		ArrayList<Room> constrained = new ArrayList<>();
		ArrayList<Room> open = new ArrayList<>();
		for (Room r : slotRooms){
			(allFacesOpen(r) ? open : constrained).add(r);
		}
		if (constrained.isEmpty()) return;

		int[] fitCount = new int[slotRooms.size()];
		for (Room r : constrained){
			for (int[] s : slots){
				if (fitsSlot(r, s, angles)) fitCount[slotRooms.indexOf(r)]++;
			}
		}
		//맞는 자리가 적은 방부터 자리를 고른다
		constrained.sort((a, b) -> Integer.compare(fitCount[slotRooms.indexOf(a)], fitCount[slotRooms.indexOf(b)]));

		Room[] assigned = new Room[slots.size()];
		ArrayList<Room> misfits = new ArrayList<>();
		for (Room r : constrained){
			int home = slotRooms.indexOf(r);
			int best = -1;
			for (int s = 0; s < slots.size(); s++){
				if (assigned[s] == null && fitsSlot(r, slots.get(s), angles)
						&& (best == -1 || Math.abs(s - home) < Math.abs(best - home))){
					best = s;
				}
			}
			if (best == -1) misfits.add(r);
			else            assigned[best] = r;
		}

		for (Room r : misfits){
			Room swap = null;
			for (Room c : multiConnections){
				if (allFacesOpen(c) && !slotRooms.contains(c)){
					swap = c;
					break;
				}
			}
			if (swap != null){
				open.add(swap);
			} else {
				for (Room c : multiConnections){
					if (slotRooms.contains(c)) continue;
					for (int s = 0; s < slots.size() && swap == null; s++){
						if (assigned[s] == null && fitsSlot(c, slots.get(s), angles)){
							assigned[s] = swap = c;
						}
					}
					if (swap != null) break;
				}
			}
			multiConnections.add(r);
			if (swap != null){
				multiConnections.remove(swap);
				mainPathRooms.set(mainPathRooms.indexOf(r), swap);
			} else {
				mainPathRooms.remove(r);
				open.add(ConnectionRoom.createRoom());
			}
		}

		int next = 0;
		for (int s = 0; s < slots.size(); s++){
			if (assigned[s] == null) assigned[s] = open.get(next++);
			int[] slot = slots.get(s);
			loops.get(slot[0]).set(slot[1], assigned[s]);
		}
	}

	private static final float[] LOOP_ANGLE_TRIES = {0, 20, -20, 40, -40};

	//고리의 다음 방은 정한 각도에 자리가 없으면 조금씩 비튼 각도로 다시 놓아 본다
	protected static float placeLoopRoom( ArrayList<Room> collision, Room prev, Room next, float angle ){
		for (float turn : LOOP_ANGLE_TRIES){
			float result = placeRoom(collision, prev, next, angle + turn);
			if (result != -1) return result;
		}
		return -1;
	}

	//고리의 다음 방이 그 자리에 들어가지 않으면 통로 방을 하나 끼워 한 칸 너머에 놓아 본다. 끼운 통로 방은 tunnels에 담는다
	protected static boolean placeLoopStep( ArrayList<Room> rooms, ArrayList<Room> tunnels, Room prev, Room next, float angle ){
		if (placeLoopRoom(rooms, prev, next, angle) != -1) return true;
		if (next instanceof ConnectionRoom) return false;

		next.setEmpty();
		ConnectionRoom c = ConnectionRoom.createRoom();
		if (placeLoopRoom(rooms, prev, c, angle) == -1) return false;
		rooms.add(c);
		tunnels.add(c);
		return placeLoopRoom(rooms, c, next, angle) != -1;
	}

	//고리 끝 방 prev를 고리 첫 방 start에 이을 때까지 start를 향해 통로 방을 놓는다. 통로 방은 먼저 start의 문 자리에
	//붙여 보고 prev와도 맞닿으면 그대로 둔다. start 쪽 문 자리가 적으면 prev에서 뻗기만 해서는 문 자리에 닿기 어렵다
	protected static boolean closeLoop( ArrayList<Room> rooms, ArrayList<Room> loop, Room prev, Room start ){
		while (!prev.connect(start)){
			ConnectionRoom c = ConnectionRoom.createRoom();
			if (placeLoopRoom(rooms, start, c, angleBetweenRooms(start, prev)) != -1 && c.connect(prev)){
				loop.add(c);
				rooms.add(c);
				return true;
			}
			c.clearConnections();
			c.setEmpty();
			if (placeLoopRoom(rooms, prev, c, angleBetweenRooms(prev, start)) == -1){
				return false;
			}
			loop.add(c);
			rooms.add(c);
			prev = c;
		}
		return true;
	}

	private static boolean fitsSlot( Room r, int[] slot, ArrayList<float[]> angles ){
		float[] a = angles.get(slot[0]);
		return r.hasDoorSpot(opposite(sideOfAngle(a[slot[1]])))
				&& r.hasDoorSpot(sideOfAngle(a[slot[1] + 1]));
	}

	// *** Branch Placement ***
	
	protected void weightRooms(ArrayList<Room> rooms){
		for (Room r : rooms.toArray(new Room[0])){
			if (r instanceof StandardRoom){
				for (int i = 1; i < ((StandardRoom) r).connectionWeight(); i++)
					rooms.add(r);
			}
		}
	}
	
	//places the rooms in roomsToBranch into branches from rooms in branchable.
	//note that the three arrays should be separate, they may contain the same rooms however
	protected boolean createBranches(ArrayList<Room> rooms, ArrayList<Room> branchable,
	                                     ArrayList<Room> roomsToBranch, float[] connChances){
		
		int i = 0;
		float angle;
		int tries;
		Room curr;
		ArrayList<Room> connectingRoomsThisBranch = new ArrayList<>();
		int failedBranchAttempts = 0;
		float[] connectionChances = connChances.clone();
		while (i < roomsToBranch.size()){

			if (failedBranchAttempts > 100){
				return false;
			}
			
			Room r = roomsToBranch.get(i);
			
			connectingRoomsThisBranch.clear();
			
			do {
				curr = Random.element(branchable);
			} while( r instanceof SecretRoom && curr instanceof ConnectionRoom);
			
			int connectingRooms = Random.chances(connectionChances);
			if (connectingRooms == -1){
				connectionChances = connChances.clone();
				connectingRooms = Random.chances(connectionChances);
			}
			connectionChances[connectingRooms]--;

			//터널 없이 바로 붙일 때는 맞닿을 벽면에 둘 다 문 자리가 있는 방에서만 뻗는다
			if (connectingRooms == 0 && !canJoin(curr, r)){
				ArrayList<Room> joinable = new ArrayList<>();
				for (Room b : branchable){
					if (canJoin(b, r) && !(r instanceof SecretRoom && b instanceof ConnectionRoom)) joinable.add(b);
				}
				if (joinable.isEmpty()){
					failedBranchAttempts++;
					continue;
				}
				curr = Random.element(joinable);
			}
			
			for (int j = 0; j < connectingRooms; j++){
				ConnectionRoom t = r instanceof SecretRoom ? new MazeConnectionRoom() : ConnectionRoom.createRoom();
				tries = 3;
				
				do {
					angle = placeRoom(rooms, curr, t, randomBranchAngle(curr));
					tries--;
				} while (angle == -1 && tries > 0);
				
				if (angle == -1) {
					t.clearConnections();
					for (Room c : connectingRoomsThisBranch){
						c.clearConnections();
						rooms.remove(c);
					}
					connectingRoomsThisBranch.clear();
					break;
				} else {
					connectingRoomsThisBranch.add(t);
					rooms.add(t);
				}
				
				curr = t;
			}
			
			if (connectingRoomsThisBranch.size() != connectingRooms){
				failedBranchAttempts++;
				continue;
			}
			
			tries = 10;
			
			do {
				angle = placeRoom(rooms, curr, r, randomBranchAngle(curr));
				tries--;
			} while (angle == -1 && tries > 0);
			
			if (angle != -1 && branchPlacements > 1){
				placeCompactly(rooms, curr, r);
			}

			if (angle == -1){
				r.clearConnections();
				//실패한 자리가 남으면 다음 시도의 통로 방이 들어갈 공간을 막는다
				r.setEmpty();
				for (Room t : connectingRoomsThisBranch){
					t.clearConnections();
					rooms.remove(t);
				}
				connectingRoomsThisBranch.clear();
				failedBranchAttempts++;
				continue;
			}
			
			for (int j = 0; j <connectingRoomsThisBranch.size(); j++){
				if (Random.Int(3) <= 1) branchable.add(connectingRoomsThisBranch.get(j));
			}
			if (r.maxConnections(Room.ALL) > 1 && Random.Int(3) == 0) {
				if (r instanceof StandardRoom){
					for (int j = 0; j < ((StandardRoom) r).connectionWeight(); j++){
						branchable.add(r);
					}
				} else {
					branchable.add(r);
				}
			}
			
			i++;
		}

		return true;
	}
	
	private void placeCompactly( ArrayList<Room> rooms, Room prev, Room r ){
		Rect bounds = null;
		for (Room o : rooms){
			if (o == r || o.isEmpty()) continue;
			bounds = bounds == null ? new Rect(o) : bounds.union(o);
		}
		if (bounds == null) return;

		Rect best = new Rect(r);
		int bestGrowth = growth(bounds, r);
		for (int i = 1; i < branchPlacements; i++){
			r.clearConnections();
			if (placeRoom(rooms, prev, r, randomBranchAngle(prev)) != -1){
				int g = growth(bounds, r);
				if (g < bestGrowth){
					bestGrowth = g;
					best = new Rect(r);
				}
			}
		}
		r.clearConnections();
		r.set(best);
		r.connect(prev);
	}

	private static int growth( Rect bounds, Rect r ){
		return bounds.union(r).square() - bounds.square();
	}

	protected float randomBranchAngle( Room r ){
		return Random.Float(360f);
	}
	
}

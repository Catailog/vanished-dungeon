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

package dev.catailog.vanisheddungeon.mechanics;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;

import java.util.ArrayList;
import java.util.List;

public class Ballistica {

	//note that the path is the FULL path of the projectile, including tiles after collision.
	//make sure to generate a subPath for the common case of going source to collision.
	public ArrayList<Integer> path = new ArrayList<>();
	public Integer sourcePos = null;
	public Integer collisionPos = null;
	public Integer collisionProperties = null;
	public Integer dist = 0;

	//parameters to specify the colliding cell
	public static final int STOP_TARGET = 1;    //ballistica will stop at the target cell
	public static final int STOP_CHARS = 2;     //ballistica will stop on first char hit
	public static final int STOP_SOLID = 4;     //ballistica will stop on solid terrain
	public static final int IGNORE_SOFT_SOLID = 8; //ballistica will ignore soft solid terrain, such as doors and webs
	//여러 칸짜리 출구나 입구는 날아가는 것에게 벽이지만, 밀려 날아가는 캐릭터는 그 칸에 들어가 층을 옮긴다
	public static final int PASS_TRANSITIONS = 16;
	//투사체는 겨누지 않은 지하의 캐릭터를 지나가지만, 몸으로 움직이는 캐릭터는 그 칸에 겹쳐 설 수 없어 멈춘다
	public static final int STOP_UNDERGROUND = 32;

	public static final int PROJECTILE =  	STOP_TARGET	| STOP_CHARS	| STOP_SOLID;

	public static final int MAGIC_BOLT =    STOP_CHARS  | STOP_SOLID;

	public static final int WONT_STOP =     0;


	private final int targetPos;
	private boolean stoppedAtTransition = false;
	private boolean passedUnderground = false;

	public Ballistica( int from, int to, int params ){
		sourcePos = from;
		targetPos = to;
		collisionProperties = params;
		build(from, to,
				(params & STOP_TARGET) > 0,
				(params & STOP_CHARS) > 0,
				(params & STOP_SOLID) > 0,
				(params & IGNORE_SOFT_SOLID) > 0,
				(params & PASS_TRANSITIONS) > 0);

		if (collisionPos != null) {
			dist = path.indexOf(collisionPos);
		} else if (!path.isEmpty()) {
			collisionPos = path.get(dist = path.size() - 1);
		} else {
			path.add(from);
			collisionPos = from;
			dist = 0;
		}
	}

	//같은 길을 밀려 날아가는 캐릭터가 갈 길. 여러 칸짜리 출구나 입구 앞에서 멈췄으면 그 칸까지 잇고,
	//지하의 캐릭터를 지나갔으면 거기서 멈춘다
	public Ballistica forThrownChar(){
		if (!stoppedAtTransition && !passedUnderground) return this;
		return new Ballistica( sourcePos, targetPos, collisionProperties | PASS_TRANSITIONS | STOP_UNDERGROUND );
	}

	//이 길로 날아가는 것이 그 칸에서 맞히는 캐릭터
	public Char charHitAt( int cell ){
		Char ch = Actor.findChar( cell );
		if (ch == null || cell == targetPos || (collisionProperties & STOP_UNDERGROUND) > 0) return ch;
		return ch.elevation() == Char.Elevation.UNDERGROUND ? null : ch;
	}

	private void build( int from, int to, boolean stopTarget, boolean stopChars, boolean stopTerrain, boolean ignoreSoftSolid, boolean passTransitions ) {
		int w = Dungeon.level.width();

		int x0 = from % w;
		int x1 = to % w;
		int y0 = from / w;
		int y1 = to / w;

		int dx = x1 - x0;
		int dy = y1 - y0;

		int stepX = dx > 0 ? +1 : -1;
		int stepY = dy > 0 ? +1 : -1;

		dx = Math.abs( dx );
		dy = Math.abs( dy );

		int stepA;
		int stepB;
		int dA;
		int dB;

		if (dx > dy) {

			stepA = stepX;
			stepB = stepY * w;
			dA = dx;
			dB = dy;

		} else {

			stepA = stepY * w;
			stepB = stepX;
			dA = dy;
			dB = dx;

		}

		int cell = from;

		int err = dA / 2;
		while (Dungeon.level.insideMap(cell)) {

			//if we're in solid terrain, and there's no char there, collide with the previous cell.
			// we don't use solid here because we don't want to stop short of closed doors.
			if (collisionPos == null
					&& stopTerrain
					&& cell != sourcePos
					&& Actor.findChar(cell) == null) {
				if (!Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell]) {
					collide(path.get(path.size() - 1));
				} else if (!passTransitions && Dungeon.level.wallToBolts( cell )) {
					collide(path.get(path.size() - 1));
					stoppedAtTransition = true;
				}
			}

			path.add(cell);

			if (collisionPos == null && stopTerrain && cell != sourcePos && Dungeon.level.solid[cell]) {
				if (ignoreSoftSolid && (Dungeon.level.passable[cell] || Dungeon.level.avoid[cell])) {
					//do nothing
				} else {
					collide(cell);
				}
			}
			if (collisionPos == null && cell != sourcePos && stopChars && Actor.findChar( cell ) != null) {
				if (charHitAt( cell ) != null) {
					collide(cell);
				} else {
					passedUnderground = true;
				}
			}
			if (collisionPos == null && cell == to && stopTarget){
				collide(cell);
			}

			cell += stepA;

			err += dB;
			if (err >= dA) {
				err = err - dA;
				cell = cell + stepB;
			}
		}
	}

	//we only want to record the first position collision occurs at.
	private void collide(int cell){
		if (collisionPos == null) {
			collisionPos = cell;
		}
	}

	//returns a segment of the path from start to end, inclusive.
	//if there is an error, returns an empty arraylist instead.
	public List<Integer> subPath(int start, int end){
		try {
			end = Math.min( end, path.size()-1);
			return path.subList(start, end+1);
		} catch (Exception e){
			VanishedDungeon.reportException(e);
			return new ArrayList<>();
		}
	}
}

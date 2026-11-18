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

import dev.catailog.vanisheddungeon.levels.Terrain;
import com.watabou.utils.Point;

import java.util.ArrayList;

//왼쪽 문에서 아래 문까지 계단처럼 꺾여 내려가는 2칸 갱도의 한 줄에 풀(도화선)이 끊김 없이 깔리고,
//꺾일 때마다 폭약 상자가 도화선에 붙어 있어 불이 나면 도화선을 따라 상자가 차례로 터진다
public class FuseTunnelRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 11, 13 ), Axis.range( 8, 10 ) );

	private static final int START_ROW = 2;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, RIGHT, BOTTOM );
	}

	//첫 가로 구간은 4-5칸, 마지막 내림은 2-3칸, 그 사이 꺾임마다 아래로 1-3칸, 오른쪽으로 2-3칸
	@Override
	protected void build( Plan p ) {
		int endX = p.w - 3, endY = p.h - 2;
		for (int first : new int[]{ 4, 5 }) {
			for (int lastDrop : new int[]{ 2, 3 }) {
				int across = endX - 1 - first, down = endY - lastDrop - START_ROW;
				int steps = Math.max( (across + 2) / 3, (down + 2) / 3 );
				if (steps >= 1 && 2 * steps <= across && steps <= down) {
					draw( p, first, lastDrop, steps, across, down );
					return;
				}
			}
		}
		throw new IllegalStateException( "no fuse for " + p.w + "x" + p.h );
	}

	private static void draw( Plan p, int first, int lastDrop, int steps, int across, int down ) {
		ArrayList<Point> fuse = new ArrayList<>();
		ArrayList<Point> crates = new ArrayList<>();
		int x = 1, y = START_ROW;
		//도화선 아래(가로 구간)나 오른쪽(세로 구간)이 바닥 한 줄이다
		p.fill( x, y + 1, x + first, y + 1, '.' );
		for (int i = 0; i <= first; i++) fuse.add( new Point( x + i, y ) );
		x += first;
		crates.add( new Point( x - 1, y + 1 ) );
		for (int s = 0; s < steps; s++) {
			int drop = down / steps + (s < down % steps ? 1 : 0);
			int run = across / steps + (s < across % steps ? 1 : 0);
			p.fill( x + 1, y, x + 1, y + drop, '.' );
			for (int j = 1; j <= drop; j++) fuse.add( new Point( x, y + j ) );
			y += drop;
			crates.add( new Point( x, y + 1 ) );
			p.fill( x, y + 1, x + run, y + 1, '.' );
			for (int i = 1; i <= run; i++) fuse.add( new Point( x + i, y ) );
			x += run;
			crates.add( new Point( x, y - 1 ) );
		}
		int lastTurn = y;
		p.fill( x + 1, y, x + 1, y + lastDrop, '.' ).fill( x - 2, y + lastDrop, x - 1, y + lastDrop, '.' );
		for (int j = 1; j <= lastDrop; j++) fuse.add( new Point( x, y + j ) );
		//마지막 내림 왼쪽 벽의 상자는 꺾임 상자보다 먼저 세운다(옆에 붙는 꺾임 상자를 빼려고)
		crates.add( 1, new Point( x - 1, lastTurn + 1 ) );
		for (Point f : fuse) p.set( f.x, f.y, '^' );

		//입구 빗: 첫 가로 구간 위에 상자와 바닥이 번갈아 서고, 바닥 위가 문 자리다
		for (int i = 0; i < first; i++) {
			p.set( 1 + i, START_ROW - 1, i % 2 == 0 ? 'S' : '.' );
			if (i % 2 == 1) p.set( 1 + i, 0, '+' );
		}
		//상자는 도화선에 상하좌우로 붙고, 상자끼리는 상하좌우로 붙지 않는다
		for (Point c : crates) {
			if (c.x <= 0 || c.y <= 0 || c.x >= p.w - 1 || c.y >= p.h - 1) continue;
			char here = p.at( c.x, c.y );
			if (here != '#' && here != '.') continue;
			if (p.at( c.x - 1, c.y ) == 'S' || p.at( c.x + 1, c.y ) == 'S' || p.at( c.x, c.y - 1 ) == 'S' || p.at( c.x, c.y + 1 ) == 'S') continue;
			p.set( c.x, c.y, 'S' );
		}

		p.set( 0, START_ROW, '+' ).set( 0, START_ROW + 1, '+' );
		for (int yy = lastTurn; yy <= p.h - 2; yy++) {
			if (p.at( p.w - 2, yy ) == '.' || p.at( p.w - 2, yy ) == '^') p.set( p.w - 1, yy, '+' );
		}
		for (int xx = 1; xx < p.w - 1; xx++) {
			if (p.at( xx, p.h - 2 ) == '.' || p.at( xx, p.h - 2 ) == '^') p.set( xx, p.h - 1, '+' );
		}
	}

	//목에는 쥐 석상만 둔다. 폭약 상자는 도화선에 붙은 자리에만 둔다
	@Override
	public boolean neckObstacle( int terrain ) {
		return terrain == Terrain.STATUE_SP;
	}

	//계단은 상자와 대각선으로도 닿지 않는 바닥부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return (near( map, x, y, 'S' ) ? 1000 : 0) + super.stairOrderAt( map, x, y );
	}
}

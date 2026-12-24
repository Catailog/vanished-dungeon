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

package dev.catailog.vanisheddungeon.tiles;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.GameMath;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.TreeMap;

//캐릭터 층. 장애물의 아랫부분은 이 층보다 먼저, 윗부분은 벽 층과 함께 나중에 그려져서,
//장애물 앞에 있거나 그 위에 떠 있는 캐릭터는 두 부분 사이에 낀다.
//그런 캐릭터와 겹치는 윗부분만 벽 층에서 빼내 여기서 앞뒤 순서대로 그려, 장애물이 통째로 앞이나 뒤에 있게 한다
public class StandingLayer extends Group {

	private static final int SIZE = DungeonTilemap.SIZE;

	private final Tilemap raised;
	private final List<Tilemap> tops;

	//tops는 장애물 윗부분을 그리는 타일맵들. 층이 바뀌며 더해지는 덧그림도 따라가려고 목록을 그대로 쓴다
	public StandingLayer( Tilemap raised, List<Tilemap> tops ) {
		this.raised = raised;
		this.tops = tops;
	}

	@Override
	public synchronized void draw() {
		TreeMap<Integer, ArrayList<Image>> lifted = lift();
		if (lifted.isEmpty()) {
			super.draw();
			return;
		}
		HashSet<Gizmo> drawn = new HashSet<>();
		int width = Dungeon.level.width();
		for (int cell : lifted.keySet()) {
			for (int i = 0; i < length; i++) {
				Gizmo g = members.get( i );
				if (!shown( g ) || drawn.contains( g )) continue;
				CharSprite sprite = (CharSprite) g;
				if (row( sprite ) <= cell / width && covers( sprite, cell )) {
					sprite.draw();
					drawn.add( sprite );
				}
			}
			for (Image part : lifted.get( cell )) {
				part.camera = camera();
				part.draw();
				part.destroy();
			}
		}
		for (int i = 0; i < length; i++) {
			Gizmo g = members.get( i );
			if (g != null && g.exists && g.isVisible() && !drawn.contains( g )) g.draw();
		}
	}

	//빼낸 칸(윗부분이 그려지는 칸)마다 그 칸에 그릴 그림. 칸 번호 순이라 위쪽 줄부터 나온다
	private TreeMap<Integer, ArrayList<Image>> lift() {
		HashSet<Integer> cells = new HashSet<>();
		Level level = Dungeon.level;
		if (level != null) {
			for (int i = 0; i < length; i++) {
				if (shown( members.get( i ) )) collect( level, (CharSprite) members.get( i ), cells );
			}
		}

		TreeMap<Integer, ArrayList<Image>> lifted = new TreeMap<>();
		for (Tilemap map : tops) take( map, cells, lifted );
		//윗부분이 있는 칸에 풀이 있으면 풀은 그 장애물보다 뒤에 있다
		HashSet<Integer> grass = new HashSet<>();
		for (int cell : lifted.keySet()) {
			Image image = raised.image( cell % level.width(), cell / level.width() );
			if (image == null) continue;
			grass.add( cell );
			image.point( DungeonTilemap.tileToWorld( cell ) );
			lifted.get( cell ).add( 0, image );
		}
		raised.liftCells( grass );
		return lifted;
	}

	private static void take( Tilemap map, HashSet<Integer> cells, TreeMap<Integer, ArrayList<Image>> lifted ) {
		if (!map.exists || !map.visible) return;
		HashSet<Integer> own = new HashSet<>();
		int left = Math.round( map.x / SIZE ), top = Math.round( map.y / SIZE );
		int columns = Math.round( map.width / SIZE );
		for (int cell : cells) {
			int x = cell % Dungeon.level.width() - left, y = cell / Dungeon.level.width() - top;
			Image image = map.image( x, y );
			if (image == null) continue;
			own.add( x + y * columns );
			image.alpha( map.alpha() );
			image.point( DungeonTilemap.tileToWorld( cell ) );
			ArrayList<Image> here = lifted.get( cell );
			if (here == null) lifted.put( cell, here = new ArrayList<>( 2 ) );
			here.add( image );
		}
		map.liftCells( own );
	}

	private static void collect( Level level, CharSprite sprite, HashSet<Integer> cells ) {
		collect( level, sprite.x, sprite.y, sprite.width(), row( sprite ), cells );
	}

	public static void collect( Level level, float spriteX, float spriteY, float spriteWidth, int spriteRow, HashSet<Integer> cells ) {
		int width = level.width();
		int row = (int) GameMath.gate( 0, spriteRow, level.height() - 1 );
		int left = Math.max( 0, (int) (spriteX / SIZE) );
		int right = Math.min( width - 1, (int) Math.ceil( (spriteX + spriteWidth) / SIZE ) - 1 );
		for (int y = Math.max( 0, (int) (spriteY / SIZE) ); y < row; y++) {
			for (int x = left; x <= right; x++) {
				int cell = x + y * width;
				if (standsInOnePiece( level.map[cell + width] )) cells.add( cell );
			}
		}
	}

	//풀과 문은 그 칸에 선 캐릭터를 앞에서 덮는 것이 맞아 뺀다
	public static boolean standsInOnePiece( int terrain ) {
		return Level.obstacle( terrain ) || terrain == Terrain.MINE_CRYSTAL || terrain == Terrain.MINE_BOULDER
				|| terrain == Terrain.ALCHEMY;
	}

	//발이 닿은 줄. 아래로 움직일 때는 이미 도착할 칸의 줄로 친다
	private static int row( CharSprite sprite ) {
		int foot = (int) Math.ceil( (sprite.y + sprite.height() + sprite.cellRaise()) / SIZE ) - 1;
		return sprite.ch == null ? foot : Math.max( foot, sprite.ch.pos / Dungeon.level.width() );
	}

	private static boolean covers( CharSprite sprite, int cell ) {
		int x = cell % Dungeon.level.width() * SIZE, y = cell / Dungeon.level.width() * SIZE;
		return sprite.x < x + SIZE && sprite.x + sprite.width() > x && sprite.y < y + SIZE && sprite.y + sprite.height() > y;
	}

	private static boolean shown( Gizmo g ) {
		return g instanceof CharSprite && g.exists && g.isVisible();
	}
}

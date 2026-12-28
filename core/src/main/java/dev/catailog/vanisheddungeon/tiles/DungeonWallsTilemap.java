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

import java.util.HashSet;

public class DungeonWallsTilemap extends DungeonTilemap {

	public static HashSet<Integer> skipCells = new HashSet<>();

	//입자와 가스가 벽과 문의 뒤, 장애물의 앞에 오도록 둘로 나눠 그릴 때 맡는 몫
	public enum Part { ALL, OBSTACLE_TOPS, WALLS }

	private Part part = Part.ALL;

	public DungeonWallsTilemap( Part part ){
		super(Dungeon.level.tilesTex());
		this.part = part;
		skipCells.clear();
		map( Dungeon.level.map, Dungeon.level.width() );
	}

	private static boolean obstacleTop( int[] map, int mapWidth, int pos ){
		return pos + mapWidth < map.length && !DungeonTileSheet.wallStitcheable( map[pos + mapWidth] )
				&& !DungeonTileSheet.doorTile( map[pos + mapWidth] );
	}

	public DungeonWallsTilemap(){
		super(Dungeon.level.tilesTex());
		skipCells.clear();
		map( Dungeon.level.map, Dungeon.level.width() );
	}

	@Override
	protected int getTileVisual(int pos, int tile, boolean flat){
		if (flat || part != Part.ALL && (part == Part.OBSTACLE_TOPS) != obstacleTop( map, mapWidth, pos )) return -1;
		return visual( map, mapWidth, pos );
	}

	//조사 창 그림도 이것으로 만들므로 게임에서 그리는 것과 달라지면 안 된다
	static int visual( int[] map, int mapWidth, int pos ){
		if (CustomTilemap.drawsWallsAt( pos % mapWidth, pos / mapWidth )) return -1;
		return sheetVisual( map, mapWidth, pos );
	}

	//덧그림이 다른 지역 시트로 벽 층을 대신 그릴 때도 이 칸 번호를 쓴다
	public static int sheetVisual( int[] map, int mapWidth, int pos ){

		int tile = map[pos];
		int size = map.length;

		if (DungeonTileSheet.wallStitcheable(tile)) {
			if (pos + mapWidth < size && !DungeonTileSheet.wallStitcheable(map[pos + mapWidth])){

				if (map[pos + mapWidth] == Terrain.DOOR){
					return DungeonTileSheet.DOOR_SIDEWAYS;
				} else if (map[pos + mapWidth] == Terrain.LOCKED_DOOR) {
					return DungeonTileSheet.DOOR_SIDEWAYS_LOCKED;
				} else if (map[pos + mapWidth] == Terrain.HERO_LKD_DR){
					return DungeonTileSheet.DOOR_SIDEWAYS_LOCKED;
				} else if (map[pos + mapWidth] == Terrain.CRYSTAL_DOOR){
					return DungeonTileSheet.DOOR_SIDEWAYS_CRYSTAL;
				} else if (map[pos + mapWidth] == Terrain.OPEN_DOOR){
					return DungeonTileSheet.NULL_TILE;
				}

			} else {
				return DungeonTileSheet.stitchInternalWallTile(
						tile,
						(pos+1) % mapWidth != 0 ?                           map[pos + 1] : -1,
						(pos+1) % mapWidth != 0 && pos + mapWidth < size ?  map[pos + 1 + mapWidth] : -1,
						pos + mapWidth < size ?                             map[pos + mapWidth] : -1,
						pos % mapWidth != 0 && pos + mapWidth < size ?      map[pos - 1 + mapWidth] : -1,
						pos % mapWidth != 0 ?                               map[pos - 1] : -1
				);
			}

		}

		if (skipCells.contains(pos)){
			return -1;
		}

		//구 층 철창 문 위에는 벽 그늘을 얹지 않는다. 그늘이 철창 윗부분을 덮는다
		if (map[pos] == Terrain.LOCKED_EXIT || map[pos] == Terrain.UNLOCKED_EXIT){
			return -1;
		} else if (pos + mapWidth < size && DungeonTileSheet.wallStitcheable(map[pos+mapWidth])) {

			if (Dungeon.level != null && !Dungeon.level.drawsWallLip( pos + mapWidth )) return -1;

			return DungeonTileSheet.stitchWallOverhangTile(
					tile,
					(pos+1) % mapWidth != 0 ?   map[pos + 1 + mapWidth] : -1,
												map[pos + mapWidth],
					pos % mapWidth != 0 ?       map[pos - 1 + mapWidth] : -1
			);

		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.DOOR ) {
			return DungeonTileSheet.DOOR_OVERHANG;
		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.LOCKED_DOOR ) {
			return DungeonTileSheet.DOOR_OVERHANG;
		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.HERO_LKD_DR ) {
			return DungeonTileSheet.DOOR_OVERHANG;
		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.OPEN_DOOR ) {
			return DungeonTileSheet.DOOR_OVERHANG_OPEN;
		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.CRYSTAL_DOOR ) {
			return DungeonTileSheet.DOOR_OVERHANG_CRYSTAL;
		} else if (pos + mapWidth < size){
			return overhangVisual( pos + mapWidth, map[pos + mapWidth] );
		}

		return -1;
	}

	//그 칸의 지형이 바로 위 칸으로 올라가 그리는 그림. 없으면 -1
	public static int overhangVisual( int pos, int tile ){
		//덧그림이 원작 그림으로 대신 그리는 장애물은 윗부분도 덧그림이 그린다
		if (Level.obstacle( tile ) && CustomTilemap.hidesObstacleAt( pos % Dungeon.level.width(), pos / Dungeon.level.width() )) return -1;
		switch (tile){
			case Terrain.STATUE:
				int statue = Dungeon.level.obstacleVariant( pos );
				//양초는 낮아 위 칸으로 올라가지 않는다
				if (Level.candles( statue )) return -1;
				return statue == Level.RAT_KING_STATUE
						? DungeonTileSheet.RAT_KING_STATUE_OVERHANG : DungeonTileSheet.STATUE_OVERHANG;
			case Terrain.STATUE_SP:
				return DungeonTileSheet.STATUE_SP_OVERHANG;
			case Terrain.REGION_DECO:
				return DungeonTileSheet.REGION_DECO_OVERHANG;
			case Terrain.REGION_DECO_ALT:
				int variant = Dungeon.level.obstacleVariant( pos );
				return variant != Level.NO_VARIANT ? DungeonTileSheet.ALT_VARIANT_OVERHANG + variant
						: DungeonTileSheet.REGION_DECO_ALT_OVERHANG;
			case Terrain.MINE_CRYSTAL:
				return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.MINE_CRYSTAL_OVERHANG_BLUE, pos);
			case Terrain.MINE_BOULDER:
				return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.MINE_BOULDER_OVERHANG, pos);
			case Terrain.ALCHEMY:
				return DungeonTileSheet.ALCHEMY_POT_OVERHANG;
			case Terrain.BARRICADE:
				return DungeonTileSheet.BARRICADE_OVERHANG;
			case Terrain.HIGH_GRASS:
				return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.HIGH_GRASS_OVERHANG, pos);
			case Terrain.FURROWED_GRASS:
				return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.FURROWED_OVERHANG, pos);
			default:
				return -1;
		}
	}

	@Override
	public boolean overlapsPoint( float x, float y ) {
		return true;
	}

	@Override
	public boolean overlapsScreenPoint( int x, int y ) {
		return true;
	}
	
}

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
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;

public class DungeonTerrainTilemap extends DungeonTilemap {

	static DungeonTerrainTilemap instance;

	private final TerrainAtlas terrain;
	private final WaterShores shores;

	public DungeonTerrainTilemap(){
		this( TerrainAtlas.of( Dungeon.level ) );
	}

	private DungeonTerrainTilemap( TerrainAtlas terrain ){
		super( terrain.atlas );
		this.terrain = terrain;
		shores = terrain.shores;

		map( Dungeon.level.map, Dungeon.level.width() );

		instance = this;
	}

	//지형 층이 그리는 그림. 층의 타일 시트 아래에 물가 그림과 설치물 그림이 이어 붙어 있다
	public static SmartTexture sheet() {
		if (instance != null && instance.terrain.key.equals( TerrainAtlas.key( Dungeon.level ) )
				&& TextureCache.contains( instance.terrain.atlas )) {
			return instance.texture;
		}
		return TextureCache.get( Dungeon.level.tilesTex() );
	}

	//밑 바닥이 기록된 장애물, 풀, 불씨 칸은 바닥(장애물 밑이 물이면 물)만 그리고, 그 위는 장식 층이 그린다.
	//설치물은 그 바닥 위에 얹은 칸으로 그린다
	@Override
	protected int getTileVisual(int pos, int tile, boolean flat) {
		if (!flat && tile == map[pos]) {
			int beneath = Dungeon.level.drawnBeneath( pos );
			if (beneath != Level.NO_FLOOR) {
				int floor = wholeVisual( pos, beneath, false );
				if (!Level.fixture( tile )) return floor;
				int fixture = terrain.fixtures.visual( tile, floor );
				if (fixture != -1) return fixture;
			}
		}
		return wholeVisual( pos, tile, flat );
	}

	//바닥과 나누지 않은 그 지형의 그림
	public static int wholeVisual( int pos, int tile ) {
		return instance.wholeVisual( pos, tile, false );
	}

	private int wholeVisual(int pos, int tile, boolean flat) {
		int visual = DungeonTileSheet.directVisuals.get(tile, -1);
		if (visual != -1) {
			if (visual == DungeonTileSheet.FLOOR_DECO && Dungeon.level.allowsMining()) {
				for (int i : PathFinder.NEIGHBOURS4) {
					if (map[pos + i] == Terrain.MINE_BOULDER) {
						visual = DungeonTileSheet.MINE_FLOOR_DECO_HEAVY;
						break;
					}
				}
			}
			return DungeonTileSheet.getVisualWithAlts(visual, pos);
		}

		if (tile == Terrain.WATER) {
			return shoreVisual( pos, DungeonTileSheet.stitchWaterTile(
					ground(pos + PathFinder.CIRCLE4[0]),
					ground(pos + PathFinder.CIRCLE4[1]),
					ground(pos + PathFinder.CIRCLE4[2]),
					ground(pos + PathFinder.CIRCLE4[3])
			) );

		} else if (tile == Terrain.CHASM) {
			int chasm = DungeonTileSheet.stitchChasmTile(
					pos > mapWidth ?                        ground(pos - mapWidth) : -1,
					pos > mapWidth && pos % mapWidth != 0 ? ground(pos - mapWidth - 1) : -1,
					pos > mapWidth && (pos+1) % mapWidth != 0 ? ground(pos - mapWidth + 1) : -1);
			//떨어지는 물 옆의 땅은 위 물 칸 물가의 땅이 이어진 것이다
			if (chasm != DungeonTileSheet.CHASM_WATER && pos > mapWidth && ground(pos - mapWidth) == Terrain.WATER) {
				chasm = shores.fall( chasm, DungeonTileSheet.stitchChasmTile( Dungeon.level.floorAt( pos - mapWidth ) ) );
			}
			return chasm;
		}

		if (!flat) {
			if ((DungeonTileSheet.doorTile(tile))) {
				return DungeonTileSheet.getRaisedDoorTile(tile, map[pos - mapWidth]);
			} else if (DungeonTileSheet.wallStitcheable(tile)){
				return DungeonTileSheet.getRaisedWallTile(
						tile,
						pos,
						(pos+1) % mapWidth != 0 ?   map[pos + 1] : -1,
						pos + mapWidth < size ?     map[pos + mapWidth] : -1,
						pos % mapWidth != 0 ?       map[pos - 1] : -1
						);
			} else if (Level.obstacle( tile )) {
				return obstacleVisual( pos, tile );
			} else if (tile == Terrain.MINE_CRYSTAL) {
				return DungeonTileSheet.getVisualWithAlts(
						DungeonTileSheet.RAISED_MINE_CRYSTAL_BLUE_1,
						pos);
			} else if (tile == Terrain.MINE_BOULDER) {
				return DungeonTileSheet.getVisualWithAlts(
						DungeonTileSheet.RAISED_MINE_BOULDER,
						pos);
			} else if (tile == Terrain.ALCHEMY) {
				return DungeonTileSheet.RAISED_ALCHEMY_POT;
			} else if (tile == Terrain.HIGH_GRASS) {
				return DungeonTileSheet.getVisualWithAlts(
						DungeonTileSheet.RAISED_HIGH_GRASS,
						pos);
			} else if (tile == Terrain.FURROWED_GRASS) {
				return DungeonTileSheet.getVisualWithAlts(
						DungeonTileSheet.RAISED_FURROWED_GRASS,
						pos);
			} else {
				return DungeonTileSheet.NULL_TILE;
			}
		} else {
			int variant = Dungeon.level.obstacleVariant( pos );
			if (tile == Terrain.REGION_DECO_ALT && variant != Level.NO_VARIANT) {
				return DungeonTileSheet.FLAT_ALT_VARIANTS[variant];
			}
			return DungeonTileSheet.getVisualWithAlts(
					DungeonTileSheet.directFlatVisuals.get(tile),
					pos);
		}

	}

	//물가의 땅은 그 물 칸 밑 바닥 그림이다
	private int shoreVisual( int pos, int shore ) {
		return shores.visual( shore, wholeVisual( pos, Dungeon.level.floorAt( pos ), false ) );
	}

	//물가와 낭떠러지 가장자리를 이을 때는 장애물 대신 그 밑을 본다
	private int ground( int pos ) {
		int beneath = Dungeon.level.drawnBeneath( pos );
		return beneath != Level.NO_FLOOR ? beneath : map[pos];
	}

	//바닥이 함께 그려진 장애물 그림(타일 시트의 높은 장애물 칸)
	public static int obstacleVisual( int pos, int tile ) {
		int variant = Dungeon.level.obstacleVariant( pos );
		if (tile == Terrain.REGION_DECO_ALT && variant != Level.NO_VARIANT) {
			return DungeonTileSheet.RAISED_ALT_VARIANT + variant;
		}
		switch (tile) {
			case Terrain.STATUE:    return DungeonTileSheet.RAISED_STATUE;
			case Terrain.STATUE_SP: return DungeonTileSheet.RAISED_STATUE_SP;
			case Terrain.REGION_DECO_ALT: return DungeonTileSheet.RAISED_REGION_DECO_ALT;
			case Terrain.BARRICADE: return DungeonTileSheet.RAISED_BARRICADE;
			default:                return DungeonTileSheet.RAISED_REGION_DECO;
		}
	}

	public static Image tile(int pos, int tile ) {
		Image img = new Image( instance.texture );
		img.frame( instance.tileset.get( instance.getTileVisual( pos, tile, true ) ) );
		return img;
	}

	@Override
	protected boolean needsRender(int pos) {
		return super.needsRender(pos) && data[pos] != DungeonTileSheet.WATER;
	}
}

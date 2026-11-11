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
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;

import java.util.HashMap;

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

	private static final HashMap<String, Pixmap> examineIcons = new HashMap<>();

	//조사 창 그림: 위 칸으로 올라가는 지형, 밑 바닥이 따로 있는 지형, 물은 게임에서 그리는 그대로 겹쳐 만든다.
	//물 층은 모든 칸 밑에 깔려 바닥 그림이 빈 곳(물가, 연금솥 수면)으로 비친다.
	//위 칸 그림은 그림이 있는 줄부터만 붙여 위가 비지 않게 한다. 해당하지 않으면 null
	public static Image examineIcon( int pos, int tile ) {
		boolean water = tile == Terrain.WATER;
		int over = DungeonWallsTilemap.overhangVisual( pos, tile );
		int beneath = water ? Terrain.WATER : Dungeon.level.drawnBeneath( pos );
		if (over == -1 && beneath == Level.NO_FLOOR) return null;

		int lower = beneath == Level.NO_FLOOR ? instance.wholeVisual( pos, tile, false )
				: instance.getTileVisual( pos, tile, false );
		int feature = beneath == Level.NO_FLOOR || water ? -1 : TerrainFeaturesTilemap.terrainVisual( pos, tile );
		return composedIcon( pos, over, lower, feature );
	}

	//조사 창에서 장애물이 없어지면 드러날 것을 보여 줄 그림. 밟힌 풀과 불씨는 그 칸 바닥 위에 얹는다
	public static Image floorIcon( int pos, int beneath ) {
		if (beneath == Terrain.WATER) {
			return composedIcon( pos, -1, instance.wholeVisual( pos, Terrain.WATER, false ), -1 );
		} else if (beneath == Terrain.GRASS || beneath == Terrain.EMBERS) {
			return composedIcon( pos, -1, instance.wholeVisual( pos, Dungeon.level.floorAt( pos ), false ),
					TerrainFeaturesTilemap.terrainVisual( pos, beneath ) );
		}
		return tile( pos, beneath );
	}

	private static Image composedIcon( int pos, int over, int lower, int feature ) {
		Object tilesTex = instance.terrain.atlas;
		Object featuresTex = FeatureAtlas.of( Dungeon.level ).atlas;
		Object waterTex = Evaporation.isRealWater( pos ) ? Dungeon.level.realWaterTex() : Dungeon.level.waterTex();
		int top = over == -1 ? SIZE : firstOpaqueRow( TextureCache.get( tilesTex ), over );

		String key = tilesTex + "/" + featuresTex + "/" + waterTex + "/" + over + "/" + lower + "/" + feature;
		Pixmap icon = examineIcons.get( key );
		if (icon == null || !TextureCache.contains( icon )) {
			int lowerY = SIZE - top;
			icon = new Pixmap( SIZE, SIZE + lowerY, Pixmap.Format.RGBA8888 );
			if (over != -1) copyCell( icon, tilesTex, over, top, 0 );
			icon.drawPixmap( TextureCache.get( waterTex ).bitmap, 0, lowerY, 0, 0, SIZE, SIZE );
			copyCell( icon, tilesTex, lower, 0, lowerY );
			if (feature != -1) copyCell( icon, featuresTex, feature, 0, lowerY );
			examineIcons.put( key, icon );
		}
		return new Image( TextureCache.get( icon ) );
	}

	private static void copyCell( Pixmap into, Object texture, int index, int fromRow, int y ) {
		if (index < 0) return;
		Pixmap sheet = TextureCache.get( texture ).bitmap;
		int cols = sheet.getWidth() / SIZE;
		into.drawPixmap( sheet, 0, y, (index % cols) * SIZE, (index / cols) * SIZE + fromRow, SIZE, SIZE - fromRow );
	}

	private static int firstOpaqueRow( SmartTexture texture, int index ) {
		int cols = texture.width / SIZE;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if ((texture.getPixel( (index % cols) * SIZE + x, (index / cols) * SIZE + y ) >>> 24) != 0) return y;
			}
		}
		return SIZE;
	}

	@Override
	protected boolean needsRender(int pos) {
		return super.needsRender(pos) && data[pos] != DungeonTileSheet.WATER;
	}
}

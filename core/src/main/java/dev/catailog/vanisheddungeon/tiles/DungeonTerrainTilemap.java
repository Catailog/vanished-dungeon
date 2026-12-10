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
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class DungeonTerrainTilemap extends DungeonTilemap {

	static DungeonTerrainTilemap instance;

	private final TerrainAtlas terrain;
	private final WaterShores shores;
	private int shoreGeneration;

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

	@Override
	public synchronized void updateMap() {
		shoreGeneration = shores.generation();
		super.updateMap();
	}

	@Override
	public void draw() {
		if (shores.generation() != shoreGeneration) updateMap();
		shores.upload();
		super.draw();
	}

	//다른 층을 그리는 화면은 자기 타일맵을 그리는 동안만 바꿔 끼웠다가 되돌린다
	public static DungeonTerrainTilemap current() {
		return instance;
	}

	public static void use( DungeonTerrainTilemap tiles ) {
		instance = tiles;
	}

	//지형 층이 그리는 그림. 층의 타일 시트 아래에 물가 그림과 설치물 그림이 이어 붙어 있다
	public static SmartTexture sheet() {
		if (instance != null && instance.terrain.key.equals( TerrainAtlas.key( Dungeon.level ) )
				&& TextureCache.contains( instance.terrain.atlas )) {
			return instance.texture;
		}
		return TextureCache.get( Dungeon.level.tilesTex() );
	}

	//장애물, 풀, 불씨 칸은 바닥(장애물 밑이 물이면 물)만 그리고, 그 위는 장식 층이 그린다.
	//설치물 칸도 바닥만 그리고 설치물은 설치물 층이 그린다. 덧그림 밑의 설치물만 바닥 위에 얹은 칸으로 여기서 그린다
	@Override
	protected int getTileVisual(int pos, int tile, boolean flat) {
		if (!flat && tile == map[pos] && Level.fixture( tile ) && CustomTilemap.replacesFixture( pos % mapWidth, pos / mapWidth )) {
			return wholeVisual( pos, Dungeon.level.floorAt( pos ), false );
		}
		if (!flat && tile == map[pos]) {
			int beneath = Dungeon.level.drawnBeneath( pos );
			if (beneath != Level.NO_FLOOR) {
				int floor = wholeVisual( pos, beneath, false );
				if (!Level.fixture( tile )) return floor;
				boolean apart = FixturesTilemap.drawn( pos, tile );
				int fixture = apart ? terrain.fixtures.ground( tile, floor ) : terrain.fixtures.visual( tile, floor );
				//층이 따로 쓰는 바닥 위의 설치물 밑 바닥은 그때그때 그린다
				if (fixture == -1 && apart && terrain.fixtures.drawn( tile )) {
					fixture = shores.over( FixtureCells.wholeVisual( tile ), floor );
				}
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
		return paged( pos, sheetVisual( pos, tile, flat ) );
	}

	private int sheetVisual(int pos, int tile, boolean flat) {
		if (tile == Terrain.CUSTOM_DECO_WTR || tile == Terrain.CUSTOM_DECO) {
			int ground = CustomTilemap.groundAt( pos % mapWidth, pos / mapWidth );
			if (ground >= 0) {
				//기록된 바닥을 까는 칸은 막힌 물 칸뿐이다(막힌 칸의 floorAt은 그 칸 자신이라 다시 여기로 온다)
				boolean recorded = !CustomGrounds.ownGround( ground ) && tile == Terrain.CUSTOM_DECO_WTR;
				return terrain.grounds.visual( ground, recorded ? wholeVisual( pos, Dungeon.level.floorAt( pos ), false ) : -1 );
			}
		}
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
			int floor = DungeonTileSheet.getVisualWithAlts(visual, pos);
			return WaterShores.isLand( floor ) ? Dungeon.level.floorVisual( pos, floor ) : floor;
		}

		if (tile == Terrain.WATER) {
			return shoreVisual( pos, DungeonTileSheet.WATER + shoreBits( pos ) );

		} else if (tile == Terrain.CHASM) {
			int chasm = DungeonTileSheet.stitchChasmTile(
					pos > mapWidth ?                        ground(pos - mapWidth) : -1,
					pos > mapWidth && pos % mapWidth != 0 ? ground(pos - mapWidth - 1) : -1,
					pos > mapWidth && (pos+1) % mapWidth != 0 ? ground(pos - mapWidth + 1) : -1);
			//떨어지는 물 옆의 땅은 위 물 칸 물가의 땅이 이어진 것이다
			if (chasm != DungeonTileSheet.CHASM_WATER && pos > mapWidth && ground(pos - mapWidth) == Terrain.WATER) {
				chasm = shores.fall( chasm, DungeonTileSheet.stitchChasmTile( Dungeon.level.floorAt( pos - mapWidth ) ) );
			}
			DrawnLiquid falling = DrawnLiquid.fallingAt( pos );
			if (falling == DrawnLiquid.NONE) return chasm;
			boolean left = pos % mapWidth != 0 && otherFall( falling, pos - 1 );
			boolean right = (pos+1) % mapWidth != 0 && otherFall( falling, pos + 1 );
			boolean coolant = falling == DrawnLiquid.COOLANT;
			if (!left && !right) return coolant ? DungeonTileSheet.CHASM_COOLANT : chasm;
			return shores.fallBeside( coolant, left, right, DungeonTileSheet.stitchChasmTile( Dungeon.level.floorAt( pos - mapWidth ) ) );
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
		return shores.visual( DrawnLiquid.at( pos ) == DrawnLiquid.COOLANT, shore,
				wholeVisual( pos, Dungeon.level.floorAt( pos ), false ) );
	}

	//물가와 낭떠러지 가장자리를 이을 때는 장애물 대신 그 밑을 본다
	//지도 밖은 벽으로 친다. 맨 윗줄에 물이 드는 출구 칸(15층)이 있다
	private static int ground( int pos ) {
		if (pos < 0 || pos >= Dungeon.level.length()) return Terrain.WALL;
		int beneath = Dungeon.level.drawnBeneath( pos );
		return beneath != Level.NO_FLOOR ? beneath : Dungeon.level.map[pos];
	}

	private static boolean otherFall( DrawnLiquid falling, int beside ) {
		DrawnLiquid other = DrawnLiquid.fallingAt( beside );
		return other != DrawnLiquid.NONE && other != falling;
	}

	//물 칸에서 땅이 닿은 쪽(위 1, 오른쪽 2, 아래 4, 왼쪽 8).
	//냉각수와 쇳물 찌꺼기는 서로 닿은 쪽에도 저마다 물가를 그려 두 액체가 섞여 보이지 않는다
	public static int shoreBits( int pos ) {
		int[] near = new int[4];
		for (int i = 0; i < 4; i++) near[i] = beside( pos, i );
		int bits = DungeonTileSheet.stitchWaterTile( ground( near[0] ), ground( near[1] ), ground( near[2] ), ground( near[3] ) )
				- DungeonTileSheet.WATER;
		for (int i = 0; i < 4; i++) {
			if (DrawnLiquid.differ( pos, near[i] )) bits |= 1 << i;
		}
		return bits;
	}

	//CIRCLE4 방향의 옆 칸. 지도 왼쪽과 오른쪽 끝에서 다른 줄로 넘어가면 지도 밖(-1)이다
	private static int beside( int pos, int side ) {
		int column = pos % Dungeon.level.width();
		if (side == 1 && column == Dungeon.level.width() - 1 || side == 3 && column == 0) return -1;
		return pos + PathFinder.CIRCLE4[side];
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

	private static final HashMap<String, Pixmap> examineIcons = new HashMap<>();

	//조사 창 그림: 위 칸으로 올라가는 지형, 밑 바닥이 따로 있는 지형, 물, 벽과 문은 게임에서 그리는 그대로 겹쳐 만든다.
	//물 층은 모든 칸 밑에 깔려 바닥 그림이 빈 곳(물가, 연금솥 수면)으로 비친다.
	//위 칸 그림은 그림이 있는 줄부터만 붙여 위가 비지 않게 한다. carpets는 그 칸의 카펫 층 그림이다. 해당하지 않으면 null
	public static Image examineIcon( int pos, int tile, ArrayList<Image> carpets ) {
		Image wall = wallIcon( pos, tile );
		if (wall != null) return wall;
		boolean water = tile == Terrain.WATER;
		int over = DungeonWallsTilemap.overhangVisual( pos, tile );
		int beneath = water ? Terrain.WATER : Dungeon.level.drawnBeneath( pos );
		if (over == -1 && beneath == Level.NO_FLOOR) return null;

		int lower = beneath == Level.NO_FLOOR ? instance.wholeVisual( pos, tile, false )
				: instance.getTileVisual( pos, tile, false );
		int[] features = beneath == Level.NO_FLOOR || water ? NO_FEATURES : TerrainFeaturesTilemap.terrainVisuals( pos, tile );
		ArrayList<Image> between = new ArrayList<>( carpets );
		Image fixture = beneath == Level.NO_FLOOR ? null : FixturesTilemap.image( pos );
		if (fixture != null) between.add( fixture );
		return composedIcon( pos, firstOpaqueRow( over ), features, between, new int[]{ -1, over }, new int[]{ lower, -1 } );
	}

	public static Image wallIcon( int pos, int tile ) {
		if (!DungeonTileSheet.wallStitcheable( tile ) && !DungeonTileSheet.doorTile( tile )) return null;
		if (DungeonTileSheet.wallStitcheable( tile )) return icon( screenWall( pos ) );
		Image icon = icon( door( pos, tile ) );
		//옆으로 선 문 칸 아래쪽은 아래 벽 윗면의 검은 줄이라 잘라 낸다
		if (!faceShown( pos )) {
			icon.frame( 0, 0, SIZE, (int)icon.height - blackRowsBelow( DungeonTileSheet.WALL_OVERHANG ) );
		}
		return icon;
	}

	//문은 벽 층이 그 칸과 위 칸에 그리는 것까지 합친다. 벽 층이 아래 칸 때문에 그리는 것은 뺀다.
	//위가 벽인 문은 문짝 윗부분이 그 벽 앞면에 얹히므로 그 벽 칸을 함께 그리고, 아니면 위 칸에서 그림이 있는 줄부터 붙인다
	private static String door( int pos, int tile ) {
		int width = instance.mapWidth;
		int upper = wallsVisual( pos );
		if (faceShown( pos )) upper = -1;
		int[] own = { instance.getTileVisual( pos, tile, false ), upper };
		CellArt ownArt = new CellArt( pos, true, !faceShown( pos ) );
		if (pos < width) return composed( pos, 0, NO_FEATURES, NOTHING, new CellArt[]{ ownArt }, own );

		int above = pos - width;
		if (DungeonTileSheet.wallStitcheable( instance.map[above] )) {
			int[] aboveWall = { instance.getTileVisual( above, instance.map[above], false ), wallsVisual( above ) };
			return composed( pos, 0, NO_FEATURES, NOTHING, new CellArt[]{ new CellArt( above, true, true ), ownArt }, aboveWall, own );
		}
		int over = wallsVisual( above );
		CellArt overArt = new CellArt( above, false, true );
		int top = Math.min( firstOpaqueRow( over ), overArt.firstOpaqueRow() );
		return composed( pos, top, NO_FEATURES, NOTHING, new CellArt[]{ overArt, ownArt }, new int[]{ -1, over }, own );
	}

	//덧그림이 칸 하나에 그리는 그림(밑에서부터). under는 지형 층 위(바닥 층 덧그림, 장식 층 위 덧그림), over는 벽 층 위(벽 층 덧그림)
	//벽 층 덧그림은 칸에 그려지는 것 중 맨 위라, 벽이 아닌 칸에서도 조사 창 맨 윗줄 그림(icon, 아래끝이 그 칸)에 겹친다.
	//아래 칸이 벽이나 문이면 그 칸의 벽 층 덧그림은 아래 벽의 처마라, 보통 벽 층처럼 이 칸 그림에 넣지 않는다
	public static Image withWallArt( int pos, Image icon ) {
		int below = pos + instance.mapWidth;
		if (below < instance.size && (DungeonTileSheet.wallStitcheable( instance.map[below] ) || DungeonTileSheet.doorTile( instance.map[below] ))) return icon;
		CellArt art = new CellArt( pos, false, true );
		if (art.over.isEmpty() || (int)icon.width != SIZE) return icon;
		RectF f = icon.frame();
		StringBuilder key = new StringBuilder( "wallArt/" ).append( icon.texture ).append( ":" ).append( f.left ).append( "," ).append( f.top )
				.append( "," ).append( f.bottom );
		art.appendTo( key );
		Pixmap composed = examineIcons.get( key.toString() );
		if (composed == null || !TextureCache.contains( composed )) {
			int height = (int)icon.height;
			Pixmap src = icon.texture.bitmap;
			composed = new Pixmap( SIZE, height, Pixmap.Format.RGBA8888 );
			composed.drawPixmap( src, 0, 0, Math.round( f.left * src.getWidth() ), Math.round( f.top * src.getHeight() ), SIZE, height );
			for (Image b : art.over) copyImage( composed, b, height - SIZE );
			examineIcons.put( key.toString(), composed );
		}
		return icon( key.toString() );
	}

	//덧그림이 대신 그리는 장애물(석상, 왕좌 등)은 윗부분을 위 칸의 벽 층 덧그림이 그린다. 위 칸이 벽이면 그 덧그림은 그 벽 것이다
	public static Image withTopArt( int pos, Image icon ) {
		int above = pos - instance.mapWidth;
		int tile = instance.map[pos];
		boolean custom = tile == Terrain.CUSTOM_DECO
				|| Level.obstacle( tile ) && CustomTilemap.hidesObstacleAt( pos % instance.mapWidth, pos / instance.mapWidth );
		if (!custom || above < 0 || (int)icon.width != SIZE || (int)icon.height != SIZE
				|| DungeonTileSheet.wallStitcheable( instance.map[above] ) || DungeonTileSheet.doorTile( instance.map[above] )) return icon;
		CellArt art = new CellArt( above, false, true );
		int top = art.firstOpaqueRow();
		if (top >= SIZE) return icon;
		RectF f = icon.frame();
		StringBuilder key = new StringBuilder( "topArt/" ).append( icon.texture ).append( ":" ).append( f.left ).append( "," ).append( f.top );
		art.appendTo( key );
		Pixmap composed = examineIcons.get( key.toString() );
		if (composed == null || !TextureCache.contains( composed )) {
			Pixmap src = icon.texture.bitmap;
			composed = new Pixmap( SIZE, 2 * SIZE - top, Pixmap.Format.RGBA8888 );
			composed.drawPixmap( src, 0, SIZE - top, Math.round( f.left * src.getWidth() ), Math.round( f.top * src.getHeight() ), SIZE, SIZE );
			for (Image b : art.over) copyImage( composed, b, top, 0 );
			examineIcons.put( key.toString(), composed );
		}
		return icon( key.toString() );
	}

	private static final class CellArt {
		final ArrayList<Image> under = new ArrayList<>();
		final ArrayList<Image> over = new ArrayList<>();

		CellArt( int pos, boolean withUnder, boolean withOver ) {
			this( pos, withUnder, withOver, false );
		}

		//withOver가 아니어도 wallFaces면 벽 자신의 앞면인 벽 층 덧그림(CustomTilemap.wallFace)은 넣는다
		CellArt( int pos, boolean withUnder, boolean withOver, boolean wallFaces ) {
			int x = pos % instance.mapWidth, y = pos / instance.mapWidth;
			if (withUnder) {
				CustomTilemap.addDrawn( Dungeon.level.customTiles, x, y, under );
				CustomTilemap.addDrawn( Dungeon.level.customTerrain, x, y, under );
			}
			if (withOver || wallFaces) CustomTilemap.addDrawn( Dungeon.level.customWalls, x, y, over, !withOver );
		}

		boolean empty() {
			return under.isEmpty() && over.isEmpty();
		}

		int firstOpaqueRow() {
			int first = SIZE;
			for (Image image : under) first = Math.min( first, firstDrawnRow( image ) );
			for (Image image : over) first = Math.min( first, firstDrawnRow( image ) );
			return first;
		}

		void appendTo( StringBuilder key ) {
			key.append( "/art" );
			appendImages( key, under );
			key.append( "|" );
			appendImages( key, over );
		}
	}

	private static int firstDrawnRow( Image image ) {
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (alphaAt( image, x, y ) != 0) return y;
			}
		}
		return SIZE;
	}

	private static int wallsVisual( int pos ) {
		return DungeonWallsTilemap.visual( instance.map, instance.mapWidth, pos );
	}

	private static boolean faceShown( int pos ) {
		int below = pos + instance.mapWidth;
		return !DungeonTileSheet.wallStitcheable( below < instance.size ? instance.map[below] : -1 );
	}

	//시트마다 안쪽 벽 윗면을 000000이나 030000으로 칠했다. 테두리와 장식은 이보다 훨씬 밝다
	private static final int BLACK_TOP = 8;

	private static boolean black( int rgba ) {
		return (rgba & 0xFF) != 0 && Math.max( rgba >>> 24, Math.max( (rgba >>> 16) & 0xFF, (rgba >>> 8) & 0xFF ) ) <= BLACK_TOP;
	}

	private static int blackRowsBelow( int index ) {
		Pixmap sheet = TextureCache.get( instance.terrain.atlas ).bitmap;
		int cols = sheet.getWidth() / SIZE;
		int rows = 0;
		for (int y = SIZE - 1; y >= 0; y--, rows++) {
			for (int x = 0; x < SIZE; x++) {
				if (!black( sheet.getPixel( (index % cols) * SIZE + x, (index / cols) * SIZE + y ) )) return rows;
			}
		}
		return rows;
	}

	//조사 창의 밑 층 그림. 그 칸에 실제로 그려지는 그대로 물 층, 지형 층의 바닥, 카펫 층(carpets)을 겹치고,
	//밟힌 풀과 불씨는 그 위에 얹는다
	public static Image floorIcon( int pos, int beneath, ArrayList<Image> carpets ) {
		if (beneath == Terrain.WATER) {
			return composedIcon( pos, 0, NO_FEATURES, carpets, new int[]{ instance.wholeVisual( pos, Terrain.WATER, false ), -1 } );
		} else if (beneath == Terrain.GRASS || beneath == Terrain.EMBERS) {
			return composedIcon( pos, 0, TerrainFeaturesTilemap.terrainVisuals( pos, beneath ), carpets,
					new int[]{ instance.wholeVisual( pos, Dungeon.level.floorAt( pos ), false ), -1 } );
		}
		return composedIcon( pos, 0, NO_FEATURES, carpets, new int[]{ instance.wholeVisual( pos, beneath, false ), -1 } );
	}

	//조사 창의 덧그림 줄 그림: 지형 층이 그 칸에 그리는 것 위에 카펫 층과 덧그림(above, 밑에서부터)을 겹친다
	public static Image coveredIcon( int pos, ArrayList<Image> above ) {
		int tile = instance.map[pos];
		return composedIcon( pos, 0, NO_FEATURES, above, new int[]{ instance.getTileVisual( pos, tile, false ), -1 } );
	}

	private static Image composedIcon( int pos, int top, int[] features, ArrayList<Image> between, int[]... cells ) {
		return icon( composed( pos, top, features, between, cells ) );
	}

	private static Image composedIcon( int pos, int top, int[] features, int[]... cells ) {
		return icon( composed( pos, top, features, NOTHING, cells ) );
	}

	public static final int[] NO_FEATURES = {};

	private static final ArrayList<Image> NOTHING = new ArrayList<>();

	private static Image icon( String key ) {
		return new Image( TextureCache.get( examineIcons.get( key ) ) );
	}

	private static String composed( int pos, int top, int[] features, int[]... cells ) {
		return composed( pos, top, features, NOTHING, cells );
	}

	//cells는 위 칸부터 차례로 지형 층과 벽 층이 그 칸에 그리는 그림이고, 마지막이 조사한 칸이다.
	//빈 위 칸은 빼고, 남은 맨 위 칸이 처음 받은 칸이면 top 줄부터 붙인다. 물과 장식 층은 조사한 칸에만 깐다.
	//between은 게임이 지형 층과 장식 층 사이에 그리는 카펫 층과 덧그림이다(밑에서부터)
	private static String composed( int pos, int top, int[] features, ArrayList<Image> between, int[]... cells ) {
		return composed( pos, top, features, between, null, cells );
	}

	//art가 있으면 칸마다(cells와 같은 차례) 지형 층 칸 위와 벽 층 칸 위에 덧그림을 겹친다
	private static String composed( int pos, int top, int[] features, ArrayList<Image> between, CellArt[] art, int[]... cells ) {
		int first = 0;
		while (first < cells.length - 1 && cells[first][0] < 0 && cells[first][1] < 0 && (art == null || art[first].empty())) first++;
		if (first > 0) top = 0;

		Object tilesTex = instance.terrain.atlas;
		Object featuresTex = Dungeon.level.featuresTex();
		Object waterTex = DrawnLiquid.textureAt( pos );
		boolean under = Dungeon.level.showsUnderWater( pos );
		int underFloor = under ? instance.wholeVisual( pos, Dungeon.level.floorAt( pos ), false ) : -1;
		ArrayList<Image> underArt = under ? submerged( pos ) : NOTHING;

		StringBuilder key = new StringBuilder( tilesTex + "/" + featuresTex + "/" + waterTex + "/" + top + "/" + Arrays.toString( features ) );
		for (int i = first; i < cells.length; i++) key.append( "/" ).append( cells[i][0] ).append( "," ).append( cells[i][1] );
		appendImages( key, between );
		if (art != null) for (int i = first; i < cells.length; i++) art[i].appendTo( key );
		if (under) {
			key.append( "/under:" ).append( Dungeon.level.liquidOpacity( pos ) ).append( "," ).append( underFloor );
			appendImages( key, underArt );
		}
		Pixmap icon = examineIcons.get( key.toString() );
		if (icon == null || !TextureCache.contains( icon )) {
			int lowerY = (cells.length - 1 - first) * SIZE - top;
			icon = new Pixmap( SIZE, SIZE + lowerY, Pixmap.Format.RGBA8888 );
			for (int i = first, y = -top; i < cells.length - 1; i++, y += SIZE) {
				int fromRow = Math.max( 0, -y );
				copyCell( icon, tilesTex, cells[i][0], fromRow, y + fromRow );
				if (art != null) for (Image b : art[i].under) copyImage( icon, b, fromRow, y + fromRow );
				copyCell( icon, tilesTex, cells[i][1], fromRow, y + fromRow );
				if (art != null) for (Image b : art[i].over) copyImage( icon, b, fromRow, y + fromRow );
			}
			int[] own = cells[cells.length - 1];
			CellArt ownArt = art != null ? art[cells.length - 1] : new CellArt( pos, false, false );
			drawCell( icon, pos, 0, lowerY, own[0], ownArt.under, between, features, own[1], ownArt.over );
			examineIcons.put( key.toString(), icon );
		}
		return key.toString();
	}

	//한 칸에 게임이 그리는 층을 게임 순서대로: 물 층(물 밑 층 포함), 지형 층(lower), 덧그림(under), 카펫과 설치물(between),
	//장식 층(features), 벽 층(upper), 벽 층 덧그림(over). 그 칸의 fromRow 줄부터 그림의 y 줄에 그린다
	private static void drawCell( Pixmap icon, int pos, int fromRow, int y, int lower, ArrayList<Image> under, ArrayList<Image> between,
	                              int[] features, int upper, ArrayList<Image> over ) {
		Object tilesTex = instance.terrain.atlas;
		Object waterTex = DrawnLiquid.textureAt( pos );
		icon.drawPixmap( TextureCache.get( waterTex ).bitmap, 0, y, 0, fromRow, SIZE, SIZE - fromRow );
		if (Dungeon.level.showsUnderWater( pos )) {
			copyCell( icon, tilesTex, instance.wholeVisual( pos, Dungeon.level.floorAt( pos ), false ), fromRow, y );
			for (Image b : submerged( pos )) copyImage( icon, b, fromRow, y );
			icon.drawPixmap( veil( waterTex, Dungeon.level.liquidOpacity( pos ) ), 0, y, 0, fromRow, SIZE, SIZE - fromRow );
		}
		copyCell( icon, tilesTex, lower, fromRow, y );
		for (Image b : under) copyImage( icon, b, fromRow, y );
		for (Image b : between) copyImage( icon, b, fromRow, y );
		for (int feature : features) copyCell( icon, Dungeon.level.featuresTex(), feature, fromRow, y );
		copyCell( icon, tilesTex, upper, fromRow, y );
		for (Image b : over) copyImage( icon, b, fromRow, y );
	}

	//벽 칸의 조사 창 그림은 화면의 그 칸과 위 칸 처마 높이(아래쪽 줄)를 잘라 낸 그대로다. 두 칸 모두 게임이 그리는 층을 다 겹친다.
	//벽 층이 아래 칸 때문에 그 벽 칸에 그리는 것(문틀, 장애물 윗부분)만 뺀다. 둘레가 다 벽이면 화면처럼 검정이다
	private static String screenWall( int pos ) {
		int width = instance.mapWidth;
		ScreenCell own = new ScreenCell( pos, true );
		ScreenCell above = pos < width ? null : new ScreenCell( pos - width, false );
		int fromRow = firstOpaqueRow( DungeonTileSheet.WALL_OVERHANG );
		StringBuilder key = new StringBuilder( "wall/" ).append( instance.terrain.atlas ).append( "/" ).append( Dungeon.level.featuresTex() )
				.append( "/" ).append( fromRow );
		if (above != null) above.appendTo( key );
		own.appendTo( key );
		Pixmap icon = examineIcons.get( key.toString() );
		if (icon == null || !TextureCache.contains( icon )) {
			int eave = above == null ? 0 : SIZE - fromRow;
			icon = new Pixmap( SIZE, SIZE + eave, Pixmap.Format.RGBA8888 );
			if (above != null) above.draw( icon, fromRow, 0 );
			own.draw( icon, 0, eave );
			examineIcons.put( key.toString(), icon );
		}
		return key.toString();
	}

	//화면이 한 칸에 그리는 것(물체 빼고). ownWall이면 조사한 벽 칸이라 벽 층이 아래 칸 때문에 그리는 것을 뺀다
	private static final class ScreenCell {
		final int pos;
		final int lower;
		final int upper;
		final int[] features;
		final ArrayList<Image> between = new ArrayList<>();
		final CellArt art;

		ScreenCell( int pos, boolean ownWall ) {
			this.pos = pos;
			int tile = instance.map[pos];
			int walls = wallsVisual( pos );
			if (DungeonTileSheet.wallStitcheable( tile ) || DungeonTileSheet.doorTile( tile )) {
				lower = instance.getTileVisual( pos, tile, false );
				features = NO_FEATURES;
				boolean ownFace = ownWall && faceShown( pos );
				upper = ownFace ? -1 : walls;
				art = new CellArt( pos, true, !ownFace, ownFace );
			} else {
				upper = walls;
				boolean water = tile == Terrain.WATER;
				int beneath = water ? Terrain.WATER : Dungeon.level.drawnBeneath( pos );
				lower = beneath == Level.NO_FLOOR ? instance.wholeVisual( pos, tile, false ) : instance.getTileVisual( pos, tile, false );
				features = beneath == Level.NO_FLOOR || water ? NO_FEATURES : TerrainFeaturesTilemap.terrainVisuals( pos, tile );
				between.addAll( CarpetLayer.images( pos ) );
				Image fixture = beneath == Level.NO_FLOOR ? null : FixturesTilemap.image( pos );
				if (fixture != null) between.add( fixture );
				art = new CellArt( pos, true, true );
			}
		}

		void appendTo( StringBuilder key ) {
			key.append( "/cell:" ).append( DrawnLiquid.textureAt( pos ) )
					.append( "," ).append( lower ).append( "," ).append( upper ).append( "," ).append( Arrays.toString( features ) );
			appendImages( key, between );
			art.appendTo( key );
			if (Dungeon.level.showsUnderWater( pos )) {
				key.append( "/under:" ).append( Dungeon.level.liquidOpacity( pos ) ).append( "," )
						.append( instance.wholeVisual( pos, Dungeon.level.floorAt( pos ), false ) );
				appendImages( key, submerged( pos ) );
			}
		}

		void draw( Pixmap icon, int fromRow, int y ) {
			drawCell( icon, pos, fromRow, y, lower, art.under, between, features, upper, art.over );
		}
	}

	private static void appendImages( StringBuilder key, ArrayList<Image> images ) {
		for (Image b : images) {
			RectF f = b.frame();
			key.append( "/" ).append( b.texture ).append( ":" ).append( f.left ).append( "," ).append( f.top ).append( "," ).append( b.alpha() );
		}
	}

	private static ArrayList<Image> submerged( int pos ) {
		int x = pos % instance.mapWidth, y = pos / instance.mapWidth;
		ArrayList<Image> images = CustomTilemap.submergedImagesAt( x, y, false );
		images.addAll( CarpetLayer.submergedImages( pos ) );
		images.addAll( CustomTilemap.submergedImagesAt( x, y, true ) );
		return images;
	}

	private static final HashMap<String, Pixmap> veils = new HashMap<>();

	private static Pixmap veil( Object waterTex, float opacity ) {
		String key = waterTex + "/" + opacity;
		Pixmap veil = veils.get( key );
		if (veil == null) {
			Pixmap water = TextureCache.get( waterTex ).bitmap;
			veil = new Pixmap( SIZE, SIZE, Pixmap.Format.RGBA8888 );
			for (int y = 0; y < SIZE; y++) {
				for (int x = 0; x < SIZE; x++) {
					int c = water.getPixel( x, y );
					veil.drawPixel( x, y, (c & 0xFFFFFF00) | Math.round( (c & 0xFF) * opacity ) );
				}
			}
			veils.put( key, veil );
		}
		return veil;
	}

	private static void copyCell( Pixmap into, Object texture, int index, int fromRow, int y ) {
		if (index < 0) return;
		Pixmap sheet = TextureCache.get( texture ).bitmap;
		int cols = sheet.getWidth() / SIZE;
		into.drawPixmap( sheet, 0, y, (index % cols) * SIZE, (index / cols) * SIZE + fromRow, SIZE, SIZE - fromRow );
	}

	//설치물 칸에 지형 층이 바닥 위에 설치물을 얹어 그렸고, 그 그림에 바닥이 남아 보이는지
	public static boolean fixtureShowsFloor( int pos ) {
		int tile = instance.map[pos];
		int beneath = Dungeon.level.drawnBeneath( pos );
		if (!Level.fixture( tile ) || beneath == Level.NO_FLOOR) return false;
		FixtureCells fixtures = instance.terrain.fixtures;
		return fixtures.visual( tile, instance.wholeVisual( pos, beneath, false ) ) != -1 && fixtures.showsLand( tile );
	}

	private static void copyImage( Pixmap into, Image image, int y ) {
		copyImage( into, image, 0, y );
	}

	private static void copyImage( Pixmap into, Image image, int fromRow, int y ) {
		RectF f = image.frame();
		SmartTexture tex = image.texture;
		int left = Math.round( f.left * tex.width ), top = Math.round( f.top * tex.height ) + fromRow;
		int rows = SIZE - fromRow;
		if (image.alpha() >= 1) {
			into.drawPixmap( tex.bitmap, 0, y, left, top, SIZE, rows );
			return;
		}
		Pixmap faded = new Pixmap( SIZE, rows, Pixmap.Format.RGBA8888 );
		faded.setBlending( Pixmap.Blending.None );
		for (int py = 0; py < rows; py++) {
			for (int px = 0; px < SIZE; px++) {
				int c = tex.bitmap.getPixel( left + px, top + py );
				faded.drawPixel( px, py, (c & 0xFFFFFF00) | Math.round( (c & 0xFF) * image.alpha() ) );
			}
		}
		into.drawPixmap( faded, 0, y );
		faded.dispose();
	}

	//지형 층이 그 칸에 그리는 바닥(lower 그림의 불투명 픽셀. 물가 그림이면 땅 부분) 중 위에 겹친 장식 층 칸(feature)과
	//카펫, 덧그림(above)이 불투명하게 덮지 않은 픽셀이 하나라도 있는지. 한 픽셀이라도 남으면 바닥이 보이는 것이다.
	//반투명하게 덮인 픽셀도 바닥이 비치므로 보이는 것으로 친다
	public static boolean floorShows( int pos, int lower, int[] features, ArrayList<Image> above ) {
		Pixmap tiles = TextureCache.get( instance.terrain.atlas ).bitmap;
		Pixmap featuresSheet = TextureCache.get( Dungeon.level.featuresTex() ).bitmap;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (!opaque( tiles, lower, x, y ) || opaque( featuresSheet, features, x, y )) continue;
				boolean covered = false;
				for (Image image : above) {
					if (alphaAt( image, x, y ) == 0xFF) {
						covered = true;
						break;
					}
				}
				if (!covered) return true;
			}
		}
		return false;
	}

	public static boolean showsThrough( ArrayList<Image> own, ArrayList<Image> above ) {
		return showsThrough( own, NO_FEATURES, above );
	}

	//own 그림들(카펫, 무늬, 덧그림)의 픽셀 중 위에 그려지는 장식 층 그림 feature와 above 그림들이 불투명하게 덮지 않은 것이 하나라도 있는지
	public static boolean showsThrough( ArrayList<Image> own, int[] features, ArrayList<Image> above ) {
		Pixmap featuresSheet = TextureCache.get( Dungeon.level.featuresTex() ).bitmap;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (opaque( featuresSheet, features, x, y )) continue;
				boolean drawn = false;
				for (Image image : own) {
					if (alphaAt( image, x, y ) != 0) {
						drawn = true;
						break;
					}
				}
				if (!drawn) continue;
				boolean covered = false;
				for (Image image : above) {
					if (alphaAt( image, x, y ) == 0xFF) {
						covered = true;
						break;
					}
				}
				if (!covered) return true;
			}
		}
		return false;
	}

	public static boolean featuresShow( int[] features, ArrayList<Image> above ) {
		Pixmap featuresSheet = TextureCache.get( Dungeon.level.featuresTex() ).bitmap;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (!drawn( featuresSheet, features, x, y )) continue;
				boolean covered = false;
				for (Image image : above) {
					if (alphaAt( image, x, y ) == 0xFF) {
						covered = true;
						break;
					}
				}
				if (!covered) return true;
			}
		}
		return false;
	}

	private static boolean drawn( Pixmap sheet, int[] indexes, int x, int y ) {
		int cols = sheet.getWidth() / SIZE;
		for (int index : indexes) {
			if (index >= 0 && (sheet.getPixel( (index % cols) * SIZE + x, (index / cols) * SIZE + y ) & 0xFF) != 0) return true;
		}
		return false;
	}

	private static int alphaAt( Image image, int x, int y ) {
		RectF f = image.frame();
		SmartTexture tex = image.texture;
		return tex.bitmap.getPixel( Math.round( f.left * tex.width ) + x, Math.round( f.top * tex.height ) + y ) & 0xFF;
	}

	//물 칸에서 지형 층 그림(물가, 물통 밑 바닥)이 비워 둔 물 자리 중 덧그림(above)이 불투명하게 덮지 않은 픽셀이 있는지
	public static boolean waterShows( int pos, ArrayList<Image> above ) {
		Pixmap tiles = TextureCache.get( instance.terrain.atlas ).bitmap;
		int lower = instance.wholeVisual( pos, instance.map[pos], false );
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (opaque( tiles, lower, x, y )) continue;
				boolean covered = false;
				for (Image image : above) {
					if (alphaAt( image, x, y ) == 0xFF) {
						covered = true;
						break;
					}
				}
				if (!covered) return true;
			}
		}
		return false;
	}

	public static boolean floorShows( int pos, int lower ) {
		return floorShows( pos, lower, NO_FEATURES, NOTHING );
	}

	private static boolean opaque( Pixmap sheet, int[] indexes, int x, int y ) {
		for (int index : indexes) {
			if (opaque( sheet, index, x, y )) return true;
		}
		return false;
	}

	private static boolean opaque( Pixmap sheet, int index, int x, int y ) {
		if (index < 0) return false;
		int cols = sheet.getWidth() / SIZE;
		return (sheet.getPixel( (index % cols) * SIZE + x, (index / cols) * SIZE + y ) & 0xFF) == 0xFF;
	}

	private static int firstOpaqueRow( int index ) {
		if (index < 0) return SIZE;
		SmartTexture texture = TextureCache.get( instance.terrain.atlas );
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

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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.plants.Plant;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.tweeners.ScaleTweener;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;
import com.watabou.utils.SparseArray;

//장식 층. 셋으로 나뉘어 아래부터 풀과 불씨, 함정과 식물, 장애물 차례로 그린다(Layers).
//함정과 식물은 한 칸에 하나뿐이라 한 층이다. 장애물 밑의 밟힌 풀과 불씨, 식물이 자라는 풀은 풀 층이 그린다
public class TerrainFeaturesTilemap extends DungeonTilemap {

	public enum Layer { GROUND, TRAPS_AND_PLANTS, OBSTACLES }

	private static TerrainFeaturesTilemap instance;

	private final Layer layer;
	private SparseArray<Plant> plants;
	private SparseArray<Trap> traps;

	//던전마다 장식 시트 파일이 따로라, 풀과 장애물, 설치물, 불씨 칸은 어느 시트에서나 같은 자리다
	private static final int HIGH_GRASS = 128, FURROWED_GRASS = 130, GRASS = 132, BARRICADE = 134, ALCHEMY = 135,
			STATUE = 136, REGION_DECO = 137, REGION_DECO_ALT = 138, STATUE_SP = 139;
	//설치물 층이 그리는 설치물(FixturesTilemap)과 밑 바닥과 나눠 그리는 바리케이드. 함정 줄 옆의 빈 열이다.
	//바리케이드와 연금솥은 위의 칸과 따로 둔다: 그 칸들은 통째로 그린 타일 위에 벽 그림자를 피해 덧그리는 칸이라
	//그림자가 덮어야 할 밑동을 뺐고, 시트에 따라 타일 시트 그림과 같은 픽셀만 남아 있다
	private static final int FIXTURE_ENTRANCE = 9, FIXTURE_EXIT = 10, FIXTURE_WELL = 11, FIXTURE_EMPTY_WELL = 12,
			FIXTURE_ENTRANCE_SP = 13, BARRICADE_WHOLE = 14, FIXTURE_ALCHEMY = 15;
	private static final int FIXTURE_PEDESTAL = 26;
	//지역 장식 대체 칸의 변형 그림이 놓인 칸(장식 시트 8번 줄의 빈 열)
	private static final int ALT_VARIANT = 140;
	//쥐 대왕 방의 석상(Level.RAT_KING_STATUE). 변형 그림 칸 바로 뒤다
	private static final int RAT_KING_STATUE = ALT_VARIANT + Level.RAT_KING_STATUE;
	//바닥에 세운 양초 무리(Level.CANDLES_PATH부터 일곱 모양). 켜진 것 일곱 다음에 꺼진 것 일곱
	private static final int CANDLES_LIT = 144, CANDLES_OUT = CANDLES_LIT + Level.CANDLE_KINDS;
	//바닥과 나눠 그리는 불씨(장식 시트 14번 줄)
	private static final int SEPARATE_EMBERS = 224;

	private static final float TRAP_FADE_TIME = 0.3f;

	public TerrainFeaturesTilemap( Layer layer, SparseArray<Plant> plants, SparseArray<Trap> traps ) {
		super(Dungeon.level != null ? Dungeon.level.featuresTex() : Assets.Environment.TERRAIN_FEATURES_SEWERS);

		this.layer = layer;
		this.plants = plants;
		this.traps = traps;

		if (Dungeon.level != null) {
			map(Dungeon.level.map, Dungeon.level.width());
		}

		instance = this;
	}

	public static class Layers extends Group {

		private final TerrainFeaturesTilemap[] layers = new TerrainFeaturesTilemap[Layer.values().length];

		public Layers( SparseArray<Plant> plants, SparseArray<Trap> traps ) {
			for (Layer l : Layer.values()) {
				layers[l.ordinal()] = new TerrainFeaturesTilemap( l, plants, traps );
				add( layers[l.ordinal()] );
			}
		}

		public TerrainFeaturesTilemap layer( Layer l ) {
			return layers[l.ordinal()];
		}

		public void map( int[] data, int cols ) {
			for (TerrainFeaturesTilemap l : layers) l.map( data, cols );
		}

		public void updateMap() {
			for (TerrainFeaturesTilemap l : layers) l.updateMap();
		}

		public void updateMapCell( int cell ) {
			for (TerrainFeaturesTilemap l : layers) l.updateMapCell( cell );
		}

		public void growPlant( int pos ) {
			layer( Layer.TRAPS_AND_PLANTS ).growPlant( pos );
		}

		public void fadeTrap( Trap trap ) {
			layer( Layer.TRAPS_AND_PLANTS ).fadeTrap( trap );
		}

		public void brightness( float value ) {
			for (TerrainFeaturesTilemap l : layers) l.brightness( value );
		}
	}

	//다른 층을 그리는 화면은 자기 타일맵을 그리는 동안만 바꿔 끼웠다가 되돌린다
	public static TerrainFeaturesTilemap current() {
		return instance;
	}

	public static void use( TerrainFeaturesTilemap features ) {
		instance = features;
	}

	protected int getTileVisual(int pos, int tile, boolean flat){
		switch (layer) {
			case GROUND:    return groundVisual( pos, tile );
			case TRAPS_AND_PLANTS:
				int trap = Dungeon.level.drownedTrap( pos ) != null ? -1 : trapVisual( traps.get( pos ) );
				return trap != -1 ? trap : plantVisual( plants.get( pos ) );
			default:        return obstacleVisual( pos, tile );
		}
	}

	static int trapVisual( Trap trap ){
		if (trap instanceof ScatteredTrap && !((ScatteredTrap) trap).drawn()) trap = ((ScatteredTrap) trap).beneath();
		if (trap == null || !trap.visible) return -1;
		return (trap.active ? trap.color : Trap.BLACK) + (trap.shape * 16);
	}

	private static int plantVisual( Plant plant ){
		return plant == null ? -1 : plant.image + 7*16;
	}

	private static int groundVisual( int pos, int tile ){
		if (grassOrEmbers( tile )) return ownVisual( pos, tile );
		if (!Level.obstacle( tile ) || Dungeon.level.drawnBeneath( pos ) == Level.NO_FLOOR) return -1;
		int middle = Dungeon.level.middleUnder( pos );
		return middle == Terrain.GRASS || middle == Terrain.EMBERS ? ownVisual( pos, middle ) : -1;
	}

	private static boolean grassOrEmbers( int tile ){
		return tile == Terrain.GRASS || tile == Terrain.HIGH_GRASS || tile == Terrain.FURROWED_GRASS || tile == Terrain.EMBERS;
	}

	private static int obstacleVisual( int pos, int tile ){
		if (grassOrEmbers( tile )) return -1;
		if (!Level.obstacle( tile )) return ownVisual( pos, tile );
		//장애물은 밑 바닥과 나눠 그리는 칸에서만 이 층이 그린다. 나누지 않는 층은 타일 시트의 세운 그림 하나로 그린다.
		//바리케이드만은 그때도 벽 그림자 위에 덧그림 칸을 그린다. 어느 시트에서나 타일 시트 그림과 같은 픽셀이다
		if (Dungeon.level.drawnBeneath( pos ) == Level.NO_FLOOR) {
			return tile == Terrain.BARRICADE ? BARRICADE : -1;
		}
		if (CustomTilemap.hidesObstacleAt( pos % Dungeon.level.width(), pos / Dungeon.level.width() )) return -1;
		return ownVisual( pos, tile );
	}

	//함정과 식물을 뺀, 지형만의 장식 시트 칸들(풀 층, 장애물 층 차례). 없는 층은 -1
	public static int[] terrainVisuals( int pos, int tile ){
		return new int[]{ groundVisual( pos, tile ), obstacleVisual( pos, tile ) };
	}

	private static int ownVisual( int pos, int tile ){
		if (tile == Terrain.HIGH_GRASS){
			if (DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.RAISED_HIGH_GRASS, pos) == DungeonTileSheet.RAISED_HIGH_GRASS_ALT){
				return HIGH_GRASS + 1;
			} else {
				return HIGH_GRASS;
			}
		} else if (tile == Terrain.FURROWED_GRASS){
			if (DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.RAISED_FURROWED_GRASS, pos) == DungeonTileSheet.RAISED_FURROWED_ALT){
				return FURROWED_GRASS + 1;
			} else {
				return FURROWED_GRASS;
			}
		} else if (tile == Terrain.GRASS) {
			if (DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.GRASS, pos) == DungeonTileSheet.GRASS_ALT){
				return GRASS + 1;
			} else {
				return GRASS;
			}
		} else if (tile == Terrain.BARRICADE) {
			return BARRICADE_WHOLE;

		} else if (tile == Terrain.ALCHEMY) {
			return ALCHEMY;

		} else if (tile == Terrain.STATUE) {
			int variant = Dungeon.level.obstacleVariant( pos );
			if (Level.candles( variant )) {
				return (Dungeon.level.candlesLit() ? CANDLES_LIT : CANDLES_OUT) + variant - Level.CANDLES_PATH;
			}
			return variant == Level.RAT_KING_STATUE ? RAT_KING_STATUE : STATUE;
		} else if (tile == Terrain.STATUE_SP) {
			return STATUE_SP;

		} else if (tile == Terrain.REGION_DECO) {
			return REGION_DECO;

		} else if (tile == Terrain.REGION_DECO_ALT) {
			int variant = Dungeon.level.obstacleVariant( pos );
			return variant != Level.NO_VARIANT ? ALT_VARIANT + variant : REGION_DECO_ALT;

		} else if (tile == Terrain.EMBERS) {
			if (Dungeon.level.drawsFloorApart( Terrain.EMBERS )) {
				return separateEmbers( embersAlt( pos ) );
			}
			return 208 + embersAlt( pos );
		} else if (tile == Terrain.MINE_CRYSTAL){
			int vis = DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.RAISED_MINE_CRYSTAL_BLUE_1, pos);
			if (vis == DungeonTileSheet.RAISED_MINE_CRYSTAL_RED_2){
				return 210 + 5;
			} else if (vis == DungeonTileSheet.RAISED_MINE_CRYSTAL_RED_1){
				return 210 + 4;
			} else if (vis == DungeonTileSheet.RAISED_MINE_CRYSTAL_GREEN_2){
				return 210 + 3;
			} else if (vis == DungeonTileSheet.RAISED_MINE_CRYSTAL_GREEN_1){
				return 210 + 2;
			} else if (vis == DungeonTileSheet.RAISED_MINE_CRYSTAL_BLUE_2){
				return 210 + 1;
			} else {
				return 210 + 0;
			}
		} else if (tile == Terrain.MINE_BOULDER){
			int vis = DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.RAISED_MINE_BOULDER, pos);
			if (vis == DungeonTileSheet.RAISED_MINE_BOULDER_ALT_2){
				return 216 + 2;
			} else if (vis == DungeonTileSheet.RAISED_MINE_BOULDER_ALT){
				return 216 + 1;
			} else {
				return 216;
			}
		}

		return -1;
	}

	public static int fixtureVisual( int terrain ){
		int visual;
		switch (terrain) {
			case Terrain.ENTRANCE:      visual = FIXTURE_ENTRANCE; break;
			case Terrain.ENTRANCE_SP:   visual = FIXTURE_ENTRANCE_SP; break;
			case Terrain.EXIT:          visual = FIXTURE_EXIT; break;
			case Terrain.WELL:          visual = FIXTURE_WELL; break;
			case Terrain.EMPTY_WELL:    visual = FIXTURE_EMPTY_WELL; break;
			case Terrain.ALCHEMY:       visual = FIXTURE_ALCHEMY; break;
			case Terrain.PEDESTAL:      visual = FIXTURE_PEDESTAL; break;
			default:                    return -1;
		}
		return visual;
	}

	//바닥과 나눠 그리는 불씨는 그을음까지 담은 칸을 쓴다. 원작 칸(208)은 불티만 있다
	private static int separateEmbers( int alt ){
		return SEPARATE_EMBERS + alt;
	}

	private static int embersAlt( int pos ){
		return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.EMBERS, pos) == DungeonTileSheet.EMBERS_ALT ? 1 : 0;
	}

	public static Image getTrapVisual( Trap trap ){
		if (instance == null) instance = new TerrainFeaturesTilemap(Layer.TRAPS_AND_PLANTS, null, null);

		RectF uv = instance.tileset.get((trap.active ? trap.color : Trap.BLACK) + (trap.shape * 16));
		if (uv == null) return null;

		Image img = new Image( instance.texture );
		img.frame(uv);
		return img;
	}

	public static Image getPlantVisual( Plant plant ){
		if (instance == null) instance = new TerrainFeaturesTilemap(Layer.TRAPS_AND_PLANTS, null, null);

		RectF uv = instance.tileset.get(plant.image + 7*16);
		if (uv == null) return null;

		Image img = new Image( instance.texture );
		img.frame(uv);
		return img;
	}

	//칸에서 걷기 전에 불러야 함. 걷힌 함정은 꺼진 색으로 그려짐
	public void fadeTrap( Trap trap ){
		RectF uv = tileset.get( trapVisual( trap ) );
		if (uv == null) return;
		final Image fading = new Image( texture );
		fading.frame( uv );
		fading.point( DungeonTilemap.tileToWorld( trap.pos ) );

		parent.add( fading );

		parent.add( new AlphaTweener( fading, 0, TRAP_FADE_TIME ) {
			@Override
			protected void onComplete() {
				fading.killAndErase();
				killAndErase();
			}
		} );
	}

	public void growPlant( final int pos ){
		RectF uv = tileset.get( getTileVisual( pos, map[pos], false ) );
		if (uv == null) return;
		final Image plant = new Image( texture );
		plant.frame( uv );
		
		plant.origin.set( 8, 12 );
		plant.scale.set( 0 );
		plant.point( DungeonTilemap.tileToWorld( pos ) );

		parent.add( plant );

		parent.add( new ScaleTweener( plant, new PointF(1, 1), 0.2f ) {
			protected void onComplete() {
				plant.killAndErase();
				killAndErase();
				updateMapCell(pos);
			}
		} );
	}

}

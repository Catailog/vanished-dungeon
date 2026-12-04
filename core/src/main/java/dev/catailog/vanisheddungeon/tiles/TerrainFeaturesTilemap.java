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
import com.watabou.noosa.Image;
import com.watabou.noosa.tweeners.ScaleTweener;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;
import com.watabou.utils.SparseArray;

public class TerrainFeaturesTilemap extends DungeonTilemap {

	private static TerrainFeaturesTilemap instance;

	private SparseArray<Plant> plants;
	private SparseArray<Trap> traps;

	//던전마다 장식 시트 파일이 따로라, 풀과 장애물, 설치물, 불씨 칸은 어느 시트에서나 같은 자리다
	private static final int HIGH_GRASS = 128, FURROWED_GRASS = 130, GRASS = 132, BARRICADE = 134, ALCHEMY = 135,
			STATUE = 136, REGION_DECO = 137, REGION_DECO_ALT = 138, STATUE_SP = 139;
	//바닥 위에 얹어 지형 층이 그리는 설치물(FixtureCells)과 밑 바닥과 나눠 그리는 바리케이드. 함정 줄 옆의 빈 열이다.
	//바리케이드와 연금솥은 위의 칸과 따로 둔다: 그 칸들은 통째로 그린 타일 위에 벽 그림자를 피해 덧그리는 칸이라
	//그림자가 덮어야 할 밑동을 뺐고, 시트에 따라 타일 시트 그림과 같은 픽셀만 남아 있다
	private static final int FIXTURE_ENTRANCE = 9, FIXTURE_EXIT = 10, FIXTURE_WELL = 11, FIXTURE_EMPTY_WELL = 12,
			FIXTURE_ENTRANCE_SP = 13, BARRICADE_WHOLE = 14, FIXTURE_ALCHEMY = 15;
	//지역 장식 대체 칸의 변형 그림이 놓인 칸(장식 시트 8번 줄의 빈 열)
	private static final int ALT_VARIANT = 140;
	//바닥과 나눠 그리는 불씨(장식 시트 14번 줄)
	private static final int SEPARATE_EMBERS = 224;

	public TerrainFeaturesTilemap(SparseArray<Plant> plants, SparseArray<Trap> traps) {
		super(Dungeon.level != null ? FeatureAtlas.of(Dungeon.level).atlas : Assets.Environment.TERRAIN_FEATURES_SEWERS);

		this.plants = plants;
		this.traps = traps;

		if (Dungeon.level != null) {
			map(Dungeon.level.map, Dungeon.level.width());
		}

		instance = this;
	}

	//다른 층을 그리는 화면은 자기 타일맵을 그리는 동안만 바꿔 끼웠다가 되돌린다
	public static TerrainFeaturesTilemap current() {
		return instance;
	}

	public static void use( TerrainFeaturesTilemap features ) {
		instance = features;
	}

	protected int getTileVisual(int pos, int tile, boolean flat){
		Trap trap = traps.get(pos);
		if (trap instanceof ScatteredTrap && !((ScatteredTrap) trap).drawn()) trap = ((ScatteredTrap) trap).beneath();
		if (trap != null){
			if (!trap.visible)
				return -1;
			else
				return (trap.active ? trap.color : Trap.BLACK) + (trap.shape * 16);
		}

		if (plants.get(pos) != null){
			return plants.get(pos).image + 7*16;
		}

		return terrainVisual( pos, tile );
	}

	//함정과 식물을 뺀, 지형만의 장식 시트 칸
	public static int terrainVisual( int pos, int tile ){
		if (!Level.obstacle( tile )) return ownVisual( pos, tile );
		//장애물은 밑 바닥과 나눠 그리는 칸에서만 이 층이 그린다. 나누지 않는 층은 타일 시트의 세운 그림 하나로 그린다.
		//바리케이드만은 그때도 벽 그림자 위에 덧그림 칸을 그린다. 어느 시트에서나 타일 시트 그림과 같은 픽셀이다
		if (Dungeon.level.drawnBeneath( pos ) == Level.NO_FLOOR) {
			return tile == Terrain.BARRICADE ? BARRICADE : -1;
		}
		int middle = Dungeon.level.middleUnder( pos );
		boolean grassOrEmbers = middle == Terrain.GRASS || middle == Terrain.EMBERS;
		if (CustomTilemap.hidesObstacleAt( pos % Dungeon.level.width(), pos / Dungeon.level.width() )) {
			return grassOrEmbers ? ownVisual( pos, middle ) : -1;
		}
		int visual = ownVisual( pos, tile );
		if (grassOrEmbers) {
			visual = FeatureAtlas.of( Dungeon.level ).visual( visual, ownVisual( pos, middle ) );
		}
		return visual;
	}

	//장애물 밑에 깔릴 수 있는 가운데 층 그림(밟힌 풀, 불씨)과 장애물 그림
	static int[] middleVisuals(){
		return new int[]{ GRASS, GRASS + 1, separateEmbers( 0 ), separateEmbers( 1 ) };
	}

	static int[] obstacleVisuals(){
		return new int[]{ STATUE, REGION_DECO, REGION_DECO_ALT, STATUE_SP,
				BARRICADE_WHOLE, ALT_VARIANT, ALT_VARIANT + 1, ALT_VARIANT + 2 };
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
			return STATUE;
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
		if (instance == null) instance = new TerrainFeaturesTilemap(null, null);

		RectF uv = instance.tileset.get((trap.active ? trap.color : Trap.BLACK) + (trap.shape * 16));
		if (uv == null) return null;

		Image img = new Image( instance.texture );
		img.frame(uv);
		return img;
	}

	public static Image getPlantVisual( Plant plant ){
		if (instance == null) instance = new TerrainFeaturesTilemap(null, null);

		RectF uv = instance.tileset.get(plant.image + 7*16);
		if (uv == null) return null;

		Image img = new Image( instance.texture );
		img.frame(uv);
		return img;
	}

	public static Image tile(int pos, int tile ) {
		RectF uv = instance.tileset.get( instance.getTileVisual( pos, tile, true ) );
		if (uv == null) return null;
		
		Image img = new Image( instance.texture );
		img.frame(uv);
		return img;
	}

	public void growPlant( final int pos ){
		final Image plant = tile( pos, map[pos] );
		if (plant == null) return;
		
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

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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.tiles.CarpetLayer;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.FixturesTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonWallsTilemap;
import dev.catailog.vanisheddungeon.tiles.RaisedTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.TerrainFeaturesTilemap;
import dev.catailog.vanisheddungeon.tiles.UnderwaterLayer;
import dev.catailog.vanisheddungeon.tiles.WallOcclusionTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.Visual;
import com.watabou.utils.PathFinder;

//게임 화면 밖에서 층 하나를 게임과 같은 타일맵 층으로 자기 카메라에 그린다.
//타일맵과 연출은 Dungeon.level, depth, branch, 타일 변형 표, 타일맵 인스턴스를 바로 읽으므로 만들고 움직이고 그리는 동안만
//그 값들을 이 층의 것으로 바꿨다가 되돌린다. 게임 중에 열어도 게임 화면의 층은 그대로다
public class LevelView extends Group {

	private final Level level;
	private final int depth;

	private byte[] variance;
	private DungeonTerrainTilemap tiles;
	private TerrainFeaturesTilemap.Layers features;
	private DungeonTilemap walls;
	private Group things;
	private Group air;
	private SkinnedBlock water;
	private SkinnedBlock veil;
	private float waterOfs;

	private Level outerLevel;
	private int outerDepth;
	private int outerBranch;
	private byte[] outerVariance;
	private DungeonTerrainTilemap outerTiles;
	private TerrainFeaturesTilemap outerFeatures;

	//카메라는 이 그림이 맡아 없앤다
	public LevelView( Level level, int depth, long varianceSeed, boolean effects, Camera view ) {
		this.level = level;
		this.depth = depth;
		camera = view;
		Camera.add( view );

		enter();
		try {
			PathFinder.setMapSize( level.width(), level.height() );
			build( varianceSeed, effects );
		} finally {
			leave();
			if (outerLevel != null) PathFinder.setMapSize( outerLevel.width(), outerLevel.height() );
		}
	}

	private void build( long varianceSeed, boolean effects ) {
		DungeonTileSheet.setupVariance( level.length(), varianceSeed );
		level.arrangeVariance( DungeonTileSheet.tileVariance );
		variance = DungeonTileSheet.tileVariance;

		water = new SkinnedBlock( level.width() * DungeonTilemap.SIZE, level.height() * DungeonTilemap.SIZE, level.waterTex() ) {
			@Override
			protected NoosaScript script() {
				return NoosaScriptNoLighting.get();
			}

			@Override
			public void draw() {
				Blending.disable();
				super.draw();
				Blending.enable();
			}
		};
		water.autoAdjust = true;
		add( water );

		//진짜 물을 따로 까는 층(쇳물 찌꺼기)은 이 그림에 진짜 물 층이 없어 물 밑도 그리지 않는다
		tiles = new DungeonTerrainTilemap();
		UnderwaterLayer underwater = null;
		if (level.commonLiquidOpacity() < 1 && level.realWaterTex() == null) {
			underwater = new UnderwaterLayer();
			add( underwater );
			veil = UnderwaterLayer.veil( level );
			add( veil );
		}
		add( tiles );
		Group customTiles = new Group();
		add( customTiles );
		add( new CarpetLayer() );
		Group customOverCarpets = new Group();
		add( customOverCarpets );
		add( new FixturesTilemap() );
		add( new WallOcclusionTilemap() );
		features = new TerrainFeaturesTilemap.Layers( level.plants, level.traps );
		add( features );
		Group customTerrain = new Group();
		add( customTerrain );

		if (effects) add( Extras.terrainLayer( false ) );
		add( level.addVisuals() );
		things = new Group();
		add( things );

		add( new RaisedTerrainTilemap() );
		air = new Group();
		add( air );
		walls = new DungeonWallsTilemap();
		add( walls );
		Group customWalls = new Group();
		add( customWalls );

		if (effects) add( Extras.terrainLayer( true ) );
		add( level.addWallVisuals() );
		add( level.addVisualsOverWalls() );

		//게임 화면처럼 앞의 타일맵을 모두 만든 뒤에 만든다
		for (CustomTilemap visual : level.customTiles) {
			if (visual.inCarpetLayer()) continue;
			(visual.overCarpets() ? customOverCarpets : customTiles).add( visual.create() );
			if (underwater != null) underwater.addArt( visual );
		}
		for (CustomTilemap visual : level.customTerrain) customTerrain.add( visual.create() );
		for (CustomTilemap visual : level.customWalls) customWalls.add( visual.create() );
	}

	//벽과 솟은 지형에 가려지는, 바닥에 놓인 것들의 자리
	public Group things() {
		return things;
	}

	//솟은 지형보다 앞이고 아래쪽 벽에는 가려지는, 바닥에서 나오는 입자와 가스의 자리
	public Group air() {
		return air;
	}

	//지금까지 넣은 것 위에 아래쪽 벽을 한 번 더 그린다. 벽의 턱은 바로 위 칸에 그려지므로 두 줄이고,
	//그 위까지 그리면 높은 풀의 끝이 다시 나온다
	public void wallsInFront() {
		enter();
		try {
			PathFinder.setMapSize( level.width(), level.height() );
			add( new DungeonWallsTilemap() {
				@Override
				protected int getTileVisual( int pos, int tile, boolean flat ) {
					return pos >= size - 2 * mapWidth ? super.getTileVisual( pos, tile, flat ) : -1;
				}
			} );
		} finally {
			leave();
			if (outerLevel != null) PathFinder.setMapSize( outerLevel.width(), outerLevel.height() );
		}
	}

	//이 층을 읽는 것을 만들어 넣을 때. 턴 스레드가 쉬는 동안 부른다
	public void dress( Runnable work ) {
		enter();
		try {
			work.run();
		} finally {
			leave();
		}
	}

	//지형이 바뀐 칸을 다시 그린다. 이 그림 안의 것이 움직이는 동안(이 층이 Dungeon.level인 동안) 부른다
	public void refresh( int cell ) {
		PathFinder.setMapSize( level.width(), level.height() );
		try {
			for (Gizmo g : members) {
				if (g instanceof Tilemap) ((Tilemap) g).updateMapCell( cell );
				else if (g instanceof TerrainFeaturesTilemap.Layers) ((TerrainFeaturesTilemap.Layers) g).updateMapCell( cell );
			}
		} finally {
			if (outerLevel != null) PathFinder.setMapSize( outerLevel.width(), outerLevel.height() );
		}
	}

	public float waterOffset() {
		return waterOfs;
	}

	public void waterOffset( float offset ) {
		waterOfs = offset;
		water.offsetTo( 0, offset );
		if (veil != null) veil.offsetTo( 0, offset );
	}

	//타일맵과 물만 밝힌다. 층이 더한 연출 묶음은 그대로다
	public void brightness( float value ) {
		for (Gizmo g : members) {
			if (g instanceof Visual) ((Visual) g).brightness( value );
			else if (g instanceof UnderwaterLayer) ((UnderwaterLayer) g).brightness( value );
			else if (g instanceof TerrainFeaturesTilemap.Layers) ((TerrainFeaturesTilemap.Layers) g).brightness( value );
		}
	}

	public void resetColor() {
		brightness( 1f );
	}

	private void enter() {
		outerLevel = Dungeon.level;
		outerDepth = Dungeon.depth;
		outerBranch = Dungeon.branch;
		outerVariance = DungeonTileSheet.tileVariance;
		outerTiles = DungeonTerrainTilemap.current();
		outerFeatures = TerrainFeaturesTilemap.current();

		Dungeon.level = level;
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		if (variance != null) DungeonTileSheet.tileVariance = variance;
		if (tiles != null) DungeonTerrainTilemap.use( tiles );
		if (features != null) TerrainFeaturesTilemap.use( features.layer( TerrainFeaturesTilemap.Layer.GROUND ) );
		Extras.terrainSource( tiles, walls );
	}

	private void leave() {
		Extras.terrainSource( null, null );
		Dungeon.level = outerLevel;
		Dungeon.depth = outerDepth;
		Dungeon.branch = outerBranch;
		DungeonTileSheet.tileVariance = outerVariance;
		DungeonTerrainTilemap.use( outerTiles );
		TerrainFeaturesTilemap.use( outerFeatures );
	}

	//판의 턴 스레드가 행동을 처리하는 중이면 Dungeon.level을 바꾸지 않고 이 프레임은 움직이지도 그리지도 않는다
	@Override
	public void update() {
		if (!Actor.tryHoldTurns()) return;
		enter();
		try {
			waterOfs -= 5 * Game.elapsed;
			water.offsetTo( 0, waterOfs );
			waterOfs = water.offsetY();
			if (veil != null) veil.offsetTo( 0, waterOfs );
			super.update();
		} finally {
			leave();
			Actor.releaseTurns();
		}
	}

	@Override
	public void draw() {
		if (!Actor.tryHoldTurns()) return;
		enter();
		try {
			super.draw();
		} finally {
			leave();
			Actor.releaseTurns();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		Camera.remove( camera );
	}
}

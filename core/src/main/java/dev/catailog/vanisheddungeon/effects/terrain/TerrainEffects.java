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

package dev.catailog.vanisheddungeon.effects.terrain;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.TerrainAtlas;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeMap;

//무엇을 붙일지는 지형 종류가 아니라 그 칸에 실제로 그려진 타일 그림으로 정한다(변형 그림, 위 칸이 벽이라 올라간 그림이 안 그려지는 경우 등).
//그림은 이웃 칸에 따라서도 바뀌므로 지형이 바뀌면 이웃 칸도 다시 정한다
public class TerrainEffects extends Group {

	public enum Layer {
		//바닥과 벽 앞면: 몹보다 아래
		FLOOR,
		//장애물: 위 칸으로 올라간 그림과 함께 몹보다 위
		RAISED,
		//가스가 벽 뒤, 장애물 앞에 올 때는 둘로 나눠 그린다
		RAISED_OBSTACLES, RAISED_WALLS
	}

	private interface Rule {
		CellEffect make( int pos, int lower, int upper );
	}

	private final Layer layer;
	private int[] seen;
	private CellEffect[] cells;
	//칸마다 연출을 정할 때 본 그림. 이웃 지형이 바뀌어도 이 칸 그림이 그대로면 연출을 새로 만들지 않아 박자가 이어진다
	private long[] drawn;

	//게임 화면이 아닌 곳(타이틀 배경)은 자기가 그린 타일맵을 넘긴다. 넘긴 동안만 그 타일맵의 그림을 읽는다
	private static DungeonTilemap tilesSource, wallsSource;

	public static void readFrom( DungeonTilemap tiles, DungeonTilemap walls ) {
		tilesSource = tiles;
		wallsSource = walls;
	}

	private static int drawnTerrain( int pos ) {
		return tilesSource != null ? tilesSource.visualAt( pos ) : GameScene.terrainVisual( pos );
	}

	private static int drawnWall( int pos ) {
		return wallsSource != null ? wallsSource.visualAt( pos ) : GameScene.wallVisual( pos );
	}

	public TerrainEffects( Layer layer ) {
		this.layer = layer;
	}

	//장애물, 풀, 불씨 칸은 바닥만 그려지지만, 연출은 그 지형 그림의 픽셀을 본다
	public static int terrainVisual( int pos ) {
		int tile = Dungeon.level.map[pos];
		if (Level.onFloor( tile ) && !Level.fixture( tile ) && Dungeon.level.drawnBeneath( pos ) != Level.NO_FLOOR) {
			return DungeonTerrainTilemap.wholeVisual( pos, tile );
		}
		return drawnTerrain( pos );
	}

	//칸 안 좌표의 실제로 그려진 픽셀. y가 음수면 위 칸에 올라간 그림
	public static int pixelAt( int pos, int x, int y ) {
		if (y >= 0) return TileArt.argb( terrainVisual( pos ), x, y );
		int above = pos - Dungeon.level.width();
		return above >= 0 ? TileArt.argb( drawnWall( above ), x, y + TileArt.SIZE ) : 0;
	}

	@Override
	public void update() {
		Baked.usedBy( this );
		try {
			Level level = Dungeon.level;
			int w = level.width();
			if (seen == null || seen.length != level.length()) {
				seen = level.map.clone();
				cells = new CellEffect[level.length()];
				drawn = new long[level.length()];
				java.util.Arrays.fill( drawn, -1 );
				for (int i = 0; i < seen.length; i++) rebuild( i );
			}
			for (int i = 0; i < seen.length; i++) {
				if (level.map[i] != seen[i]) {
					seen[i] = level.map[i];
					for (int c : new int[]{i, i - w, i + w, i - 1, i + 1}) {
						if (c >= 0 && c < seen.length) rebuild( c );
					}
				}
			}
			super.update();
		} finally {
			Baked.usedBy( null );
		}
	}

	@Override
	public void draw() {
		CellEffect.beginBatch();
		try {
			super.draw();
		} finally {
			CellEffect.endBatch();
		}
	}

	//연출이 읽는 그림: 이 칸을 덮은 벽, 이 칸, 위 칸에 올라간 그림, 위 칸 바닥(관중석이 비친 자리를 채울 때 읽음)
	private static long drawnAt( int pos ) {
		int above = pos - Dungeon.level.width();
		long lower = terrainVisual( pos ) & 0xFFFFL;
		long upper = (above >= 0 ? drawnWall( above ) : -1) & 0xFFFFL;
		long behind = (above >= 0 ? terrainVisual( above ) : -1) & 0xFFFFL;
		long over = drawnWall( pos ) & 0xFFFFL;
		return (over << 48) | (lower << 32) | (upper << 16) | behind;
	}

	private void rebuild( int pos ) {
		long now = drawnAt( pos );
		if (drawn[pos] == now) return;
		drawn[pos] = now;
		if (cells[pos] != null) {
			cells[pos].killAndErase();
			cells[pos].destroy();
		}
		cells[pos] = make( pos );
		if (cells[pos] != null) add( cells[pos] );
	}

	private CellEffect make( int pos ) {
		CellEffect w = layer == Layer.RAISED_OBSTACLES ? null : workshop( pos );
		if (w != null) return w;
		boolean wall = DungeonTileSheet.wallStitcheable( Dungeon.level.map[pos] );
		if (layer == Layer.RAISED_OBSTACLES && wall || layer == Layer.RAISED_WALLS && !wall) return null;
		if (layer == Layer.FLOOR) {
			CellEffect c = customCandles( pos );
			if (c != null) return c;
		}
		HashMap<String, ArrayList<Rule>> rules = layer == Layer.FLOOR ? FLOOR : RAISED;
		CellEffect borrowed = borrowedArt( pos, rules );
		if (borrowed != null) return borrowed;
		int lower = terrainVisual( pos );
		if (lower < 0) return null;
		int above = pos - Dungeon.level.width();
		int upper = above >= 0 ? drawnWall( above ) : -1;
		TileArt.cover = layer == Layer.FLOOR ? overlayCover( pos ) : wallCover( pos );
		try {
			CellEffect e = apply( rules.get( Dungeon.level.tilesTex() ), pos, lower, upper );
			return e != null ? e : apply( layer == Layer.FLOOR ? FLOOR_ALL : RAISED_ALL, pos, lower, upper );
		} finally {
			TileArt.cover = null;
		}
	}

	//다른 지역 타일 시트의 칸을 그대로 그린 바닥 덧그림(20층 윗길의 전당)은 그 시트의 규칙과 픽셀로 본다.
	//덧그림이 덮은 층 시트의 그림은 화면에 없으므로, 여기서 연출이 나오면 그 칸은 층 시트로 보지 않는다
	private static CellEffect borrowedArt( int pos, HashMap<String, ArrayList<Rule>> rules ) {
		CustomTilemap[] tiles = Dungeon.level.customTiles.toArray( new CustomTilemap[0] );
		for (int i = tiles.length - 1; i >= 0; i--) {
			CustomTilemap t = tiles[i];
			Object sheet = t.texture();
			int art = t.tileAt( pos );
			if (art < 0 || !rules.containsKey( sheet )) continue;
			TileArt.sheet = TextureCache.get( sheet );
			try {
				return apply( rules.get( sheet ), pos, art, -1 );
			} finally {
				TileArt.sheet = null;
			}
		}
		return null;
	}

	//솟은 연출은 벽보다 위에 그려진다. 아래 칸의 벽이나 솟은 지형이 이 칸으로 올라와 덮은 픽셀
	private static int[] wallCover( int pos ) {
		int wall = drawnWall( pos );
		if (wall < 0) return null;
		int[] cover = new int[TileArt.SIZE * TileArt.SIZE];
		for (int i = 0; i < cover.length; i++) cover[i] = TileArt.argb( wall, i % TileArt.SIZE, i / TileArt.SIZE );
		return cover;
	}

	//바닥 연출 층보다 밑에 그려진 덧그림이 이 칸에 그린 픽셀(ARGB). 덧그림이 없으면 null
	private static int[] overlayCover( int pos ) {
		int w = Dungeon.level.width();
		ArrayList<Image> drawn = new ArrayList<>();
		CustomTilemap.addDrawn( Dungeon.level.customTiles, pos % w, pos / w, drawn );
		CustomTilemap.addDrawn( Dungeon.level.customTerrain, pos % w, pos / w, drawn );
		int[] cover = null;
		for (Image img : drawn) {
			if (img.alpha() < 1) continue;
			RectF f = img.frame();
			SmartTexture tx = img.texture;
			int left = Math.round( f.left * tx.width ), top = Math.round( f.top * tx.height );
			for (int y = 0; y < TileArt.SIZE; y++) {
				for (int x = 0; x < TileArt.SIZE; x++) {
					int c = tx.getPixel( left + x, top + y );
					if (!TileArt.opaque( c )) continue;
					if (cover == null) cover = new int[TileArt.SIZE * TileArt.SIZE];
					cover[x + y * TileArt.SIZE] = c;
				}
			}
		}
		return cover;
	}

	private static CellEffect apply( ArrayList<Rule> rules, int pos, int lower, int upper ) {
		if (rules == null) return null;
		for (Rule r : rules) {
			CellEffect e = r.make( pos, lower, upper );
			if (e != null) return e;
		}
		return null;
	}

	private static final HashMap<String, ArrayList<Rule>> FLOOR = new HashMap<>();
	private static final HashMap<String, ArrayList<Rule>> RAISED = new HashMap<>();
	private static final ArrayList<Rule> FLOOR_ALL = new ArrayList<>();
	private static final ArrayList<Rule> RAISED_ALL = new ArrayList<>();

	private static void floor( Rule rule, String... tilesets ) {
		for (String t : tilesets) {
			if (!FLOOR.containsKey( t )) FLOOR.put( t, new ArrayList<>() );
			FLOOR.get( t ).add( rule );
		}
	}

	private static void raised( Rule rule, String... tilesets ) {
		for (String t : tilesets) {
			if (!RAISED.containsKey( t )) RAISED.put( t, new ArrayList<>() );
			RAISED.get( t ).add( rule );
		}
	}

	private static boolean is( int visual, int... any ) {
		for (int v : any) if (v == visual) return true;
		return false;
	}

	//벽 앞면은 양옆이 열렸는지에 따라 네 칸 중 하나
	private static boolean isWall( int visual, int first ) {
		return visual >= first && visual < first + 4;
	}

	private static boolean wallDeco( int visual ) {
		return isWall( visual, DungeonTileSheet.RAISED_WALL_DECO ) || isWall( visual, DungeonTileSheet.RAISED_WALL_DECO_ALT );
	}

	private static boolean bookshelf( int visual ) {
		return isWall( visual, DungeonTileSheet.RAISED_WALL_BOOKSHELF ) || isWall( visual, DungeonTileSheet.RAISED_WALL_BOOKSHELF_ALT );
	}

	private static boolean mineCrystal( int visual ) {
		return visual >= DungeonTileSheet.RAISED_MINE_CRYSTAL_BLUE_1 && visual <= DungeonTileSheet.RAISED_MINE_CRYSTAL_RED_2;
	}

	private static final TileArt.Pick RED = ( r, g, b ) -> r >= 140 && g <= 90 && r > b + 50;
	private static final TileArt.Pick ORANGE = ( r, g, b ) -> r >= 200 && g >= 90 && g <= 200 && b <= 120;
	private static final TileArt.Pick LILAC = ( r, g, b ) -> b >= 150 && r >= 130 && b >= g;
	private static final TileArt.Pick BLUE = ( r, g, b ) -> b >= 180 && b > r + 40;
	private static final TileArt.Pick BRIGHT = ( r, g, b ) -> Math.max( r, Math.max( g, b ) ) >= 170
			&& Math.max( r, Math.max( g, b ) ) - Math.min( r, Math.min( g, b ) ) >= 60;
	private static final TileArt.Pick GREEN = ( r, g, b ) -> g > r + 15 && g > b + 15;

	private static final String[] QUARTZ = {
			Assets.Environment.TILES_QUARTZ_CAVES, Assets.Environment.TILES_QUARTZ_CAVES_RAIL,
			Assets.Environment.TILES_QUARTZ_CAVES_LANTERN, Assets.Environment.TILES_QUARTZ_CAVES_ANTLION,
			Assets.Environment.TILES_PANGAION_QUARTZ_CAVES};

	private static Glints glints( int pos, ArrayList<TileArt.Px> pts, float interval, float strength ) {
		return pts.isEmpty() ? null : new Glints( pos, pts, interval, strength );
	}

	//밑 바닥이 기록된 솥은 타일 시트의 솥 칸이 아니라 그 바닥 위에 솥을 얹은 지형 층 칸으로 그려진다
	private static boolean potVisual( int visual ) {
		return TerrainAtlas.of( Dungeon.level ).fixtures.shows( Terrain.ALCHEMY, visual );
	}

	//솥 수면(그림에 뚫린 칸)에서 거품이 오른다. steams면 김도 오른다
	private static CellEffect alchemyPot( int pos, int lower, boolean steams ) {
		ArrayList<TileArt.Px> surface = TileArt.holes( lower );
		if (surface.isEmpty()) return null;
		Together all = new Together( pos );
		all.add( new Bubbles( pos, surface ) );
		if (steams) all.add( new Steam( pos, 4, 0, 12, 6 ) );
		return all;
	}

	//칸 하나에 연출 여럿을 함께 붙인다. 각 연출이 자기 시간과 보이는지를 따로 다룬다
	private static class Together extends CellEffect {

		Together( int pos ) {
			super( pos );
		}

		@Override
		protected void tick( float dt ) {
		}
	}

	private static Pulse pulse( int pos, ArrayList<TileArt.Px> pts, Pulse.Spec spec ) {
		return pts.isEmpty() ? null : new Pulse( pos, pts, spec );
	}

	private static final Pulse.Spec MOLTEN_VEIN = new Pulse.Spec( 0xFF9646, 4.5f ).range( 0, 0.6f ).gain( 0.8f ).light( 8, 0, 0.35f );

	private static Pulse.Spec cracks( int color, float lo, float period ) {
		return new Pulse.Spec( color, period ).spread( 0.2f ).range( lo, 0.6f ).gain( 0.8f ).light( 6, 0, 0.35f );
	}

	static {
		FLOOR_ALL.add( ( pos, lower, upper ) -> is( lower, DungeonTileSheet.EMBERS, DungeonTileSheet.EMBERS_ALT ) ? Embers.at( pos, lower ) : null );
		RAISED_ALL.add( ( pos, lower, upper ) -> potVisual( lower ) ? alchemyPot( pos, lower, false ) : null );
		//악마의 전당과 용광로는 물(온천수, 쇳물 찌꺼기)이 뜨거워 연금솥에서도 김이 오른다
		raised( ( pos, lower, upper ) -> potVisual( lower ) ? alchemyPot( pos, lower, true ) : null,
				Assets.Environment.TILES_HALLS, Assets.Environment.TILES_FORGE );

		floor( ( pos, lower, upper ) -> is( lower, DungeonTileSheet.FLOOR_DECO, DungeonTileSheet.FLOOR_DECO_ALT )
				? pulse( pos, TileArt.pick( lower, -1, RED ), cracks( 0xFF4628, 0.1f, 2.4f ) ) : null,
				Assets.Environment.TILES_HALLS );
		floor( ( pos, lower, upper ) -> lower == DungeonTileSheet.PEDESTAL || wallDeco( lower )
				? shine( pos, TileArt.pick( lower, -1, GlassShine::isColourful ) ) : null,
				Assets.Environment.TILES_HALLS );

		floor( ( pos, lower, upper ) -> lower == DungeonTileSheet.PEDESTAL
				? pulse( pos, TileArt.pick( lower, -1, ORANGE ), cracks( 0xFF8C3C, 0.15f, 2f ) ) : null,
				Assets.Environment.TILES_FORGE );
		floor( ( pos, lower, upper ) -> wallDeco( lower )
				? pulse( pos, TileArt.pick( lower, -1, ( r, g, b ) -> r >= 150 && r > b + 70 && g < r - 30 ), MOLTEN_VEIN ) : null,
				Assets.Environment.TILES_FORGE );
		//삼켜진 제왕 홀의 용암이 흘러내린 벽(장식 벽의 다른 그림)은 쇳물 광맥처럼 틈이 맥동한다.
		//왕관 문장 벽은 금 문장의 붉은 보석이 함께 빛나지 않게 뺀다
		floor( ( pos, lower, upper ) -> isWall( lower, DungeonTileSheet.RAISED_WALL_DECO_ALT )
				? pulse( pos, TileArt.pick( lower, -1, ( r, g, b ) -> r >= 60 && r >= 3 * g && r >= 3 * b ), MOLTEN_VEIN ) : null,
				Assets.Environment.TILES_DEVOURED_KING );

		floor( ( pos, lower, upper ) -> {
			if (lower != DungeonTileSheet.PEDESTAL) return null;
			ArrayList<TileArt.Px> front = new ArrayList<>();
			for (TileArt.Px p : TileArt.pick( lower, -1, LILAC )) if (p.y >= 10) front.add( p );
			return glints( pos, front, 1f, 1 );
		}, QUARTZ );
		raised( ( pos, lower, upper ) -> bookshelf( lower )
				? glints( pos, TileArt.pick( lower, upper, LILAC ), 3f, 0.55f ) : null, QUARTZ );
		raised( ( pos, lower, upper ) -> {
			if (lower != DungeonTileSheet.RAISED_STATUE_SP) return null;
			ArrayList<TileArt.Px> pts = TileArt.pick( lower, upper, ( r, g, b ) -> r >= 220 && g >= 180 && b <= 160 );
			return pts.isEmpty() ? null : LampLight.lamp( pos, pts );
		}, Assets.Environment.TILES_QUARTZ_CAVES, Assets.Environment.TILES_QUARTZ_CAVES_ANTLION, Assets.Environment.TILES_PANGAION_QUARTZ_CAVES );

		//광산 결정: 결정이 빽빽한 퀘스트 맵에서도 과하지 않게 결정마다 평균 4초에 한 번
		raised( ( pos, lower, upper ) -> mineCrystal( lower ) ? glints( pos, TileArt.pick( lower, upper, BLUE ), 4f, 1 ) : null,
				Assets.Environment.TILES_CAVES_CRYSTAL, Assets.Environment.TILES_PANGAION_CAVES );
		raised( ( pos, lower, upper ) -> mineCrystal( lower ) ? glints( pos, TileArt.pick( lower, upper, LILAC ), 4f, 1 ) : null,
				Assets.Environment.TILES_PANGAION_QUARTZ_CAVES );

		raised( ( pos, lower, upper ) -> {
			if (lower != DungeonTileSheet.RAISED_REGION_DECO_ALT) return null;
			ArrayList<TileArt.Px> flame = TileArt.pick( lower, upper, ( r, g, b ) -> {
				int rgb = (r << 16) | (g << 8) | b;
				return rgb == Candles.TIP || rgb == Candles.CORE;
			} );
			return flame.isEmpty() ? null : new Candles( pos, flame, true );
		}, Assets.Environment.TILES_RESIDENCE, Assets.Environment.TILES_RESIDENCE_SHINOBI );
		raised( ( pos, lower, upper ) -> {
			if (lower != DungeonTileSheet.RAISED_STATUE) return null;
			ArrayList<TileArt.Px> window = new ArrayList<>();
			for (TileArt.Px p : TileArt.pick( lower, -1, ( r, g, b ) -> r == 46 && g == 44 && b == 46 )) {
				if (p.y < 6) window.add( p );
			}
			return window.isEmpty() ? null : LampLight.window( pos, window );
		}, Assets.Environment.TILES_RESIDENCE_SHINOBI );

		raised( ( pos, lower, upper ) -> lower == DungeonTileSheet.RAISED_STATUE_SP
				? fire( pos, lower, 3, 8, 12, 11, new int[]{0x6E3422, 0xC4541C, 0xFAA83C, 0x462218}, 10, 3, new int[]{7, 8}, 11 ) : null,
				Assets.Environment.TILES_BREWERY, Assets.Environment.TILES_CORE_FLAME );

		raised( ( pos, lower, upper ) -> lower == DungeonTileSheet.RAISED_STATUE
				? fire( pos, lower, 5, 4, 12, 10, new int[]{0x141418, 0xF6A83C, 0xFFE28C, 0xD66022, 0x963218}, 9, 4, new int[]{8}, 23 ) : null,
				Assets.Environment.TILES_ALCHEMY );
		raised( ( pos, lower, upper ) -> {
			if (lower != DungeonTileSheet.RAISED_REGION_DECO_ALT) return null;
			ArrayList<TileArt.Px> liquid = TileArt.pick( lower, upper, GREEN );
			return liquid.isEmpty() ? null : new FlaskLiquid( pos, liquid );
		}, Assets.Environment.TILES_ALCHEMY );
		raised( ( pos, lower, upper ) -> {
			if (!bookshelf( lower )) return null;
			ArrayList<TileArt.Px> vials = TileArt.pick( lower, upper, BRIGHT );
			return glints( pos, vials, 4f / Math.max( 4, vials.size() * 0.1f ), 1 );
		}, Assets.Environment.TILES_ALCHEMY );

		raised( ( pos, lower, upper ) -> lower == DungeonTileSheet.RAISED_REGION_DECO_ALT
				? new FlameLight( pos, 8, -4, 8, 0x33EE55 ) : null, Assets.Environment.TILES_CITY );

		raised( ( pos, lower, upper ) -> lower == DungeonTileSheet.RAISED_REGION_DECO
				? new CrowdDemons( pos, lower, upper, upper == DungeonTileSheet.REGION_DECO_OVERHANG ) : null,
				Assets.Environment.TILES_COLOSSEUM );
	}

	//악마의 전당 전용 그림의 초 칸(요그 층 가운데, 마지막 층, 악마 생성기 방)
	private static boolean candleTile( int tile ) {
		return tile == 27 || (tile >= 42 && tile <= 47);
	}

	private static CellEffect customCandles( int pos ) {
		for (CustomTilemap t : Dungeon.level.customTiles) {
			if (!Assets.Environment.HALLS_SP.equals( t.texture() )) continue;
			int tile = t.tileAt( pos );
			if (!candleTile( tile )) continue;
			//그림에 이미 불꽃이 그려져 있어, 맨 위 불꽃 픽셀 바로 아래를 밑동으로 넘긴다.
			//평소에는 맨 위 불꽃 자리를 덧칠하고, 커질 때는 한 칸 위로 솟고, 작아질 때는 그림의 불꽃만 남는다
			TreeMap<Integer, Integer> tops = new TreeMap<>();
			for (TileArt.Px p : TileArt.pick( t.texture(), tile, ( r, g, b ) -> r >= 240 && g >= 200 )) {
				Integer y = tops.get( p.x );
				tops.put( p.x, y == null ? p.y : Math.min( y, p.y ) );
			}
			if (tops.isEmpty()) return null;
			ArrayList<TileArt.Px> wicks = new ArrayList<>();
			for (int x : tops.keySet()) wicks.add( new TileArt.Px( x, tops.get( x ) + 1, 0 ) );
			return new CustomCandles( pos, wicks, t, tile );
		}
		return null;
	}

	//퀘스트 공방(대장간, 세공 공방) 그림의 칸: 화덕이나 숫돌 몸통, 그 위에 걸린 덮개, 오른쪽 상자 둘
	private static final int WORKSHOP_BODY = 7, WORKSHOP_TOP = 3, CRATE_LEFT = 16, CRATE_RIGHT = 17;

	//공방 몸통과 상자는 지형 위 그림(customTiles), 덮개는 벽 위 그림(customWalls)이라 그 층에서 찾는다
	private CellEffect workshop( int pos ) {
		for (CustomTilemap t : layer == Layer.FLOOR ? Dungeon.level.customTiles : Dungeon.level.customWalls) {
			Object tx = t.texture();
			boolean smithy = Assets.Environment.CAVES_QUEST.equals( tx );
			if (!smithy && !Assets.Environment.QUARTZ_QUEST.equals( tx )) continue;
			int tile = t.tileAt( pos );
			CellEffect e = smithy ? smithy( pos, tx, tile ) : gemWorkshop( pos, tx, tile );
			if (e != null) return e;
		}
		return null;
	}

	//화덕 몸통의 불구덩이 창은 이아손 층 화덕처럼 그 안에서 불이 일렁이고, 덮개의 숯 구멍은 아래 칸까지 이어진다
	private static CellEffect smithy( int pos, Object tx, int tile ) {
		TileArt.Pick coal = ( r, g, b ) -> r >= 180 && b <= 120;
		if (tile == WORKSHOP_BODY) {
			ArrayList<TileArt.Px> pit = new ArrayList<>();
			for (TileArt.Px p : TileArt.pick( tx, tile, ( r, g, b ) -> true )) {
				if (p.x >= 4 && p.x < 12 && p.y >= 5 && p.y < 9) pit.add( p );
			}
			return pit.isEmpty() ? null : new PixelFire( pos, pit, 8, 4, new int[]{7, 8}, 29 );
		}
		if (tile == WORKSHOP_TOP) {
			ArrayList<TileArt.Px> vents = TileArt.pick( tx, tile, coal );
			for (TileArt.Px p : TileArt.pick( tx, WORKSHOP_BODY, coal )) {
				if (p.y < 3) vents.add( new TileArt.Px( p.x, p.y + TileArt.SIZE, p.argb ) );
			}
			return vents.isEmpty() ? null : new CoalVents( pos, vents );
		}
		return null;
	}

	//숫돌은 돌지 않고 왼쪽 위 밝은 면만 반짝인다(몸통과 덮개 두 칸을 합쳐 평균 3초에 한 번). 오른쪽 끝 축 핀은 뺀다
	private static CellEffect gemWorkshop( int pos, Object tx, int tile ) {
		if (tile == WORKSHOP_BODY || tile == WORKSHOP_TOP) {
			ArrayList<TileArt.Px> face = new ArrayList<>();
			for (TileArt.Px p : TileArt.pick( tx, tile, ( r, g, b ) -> r + g + b >= 540 )) {
				if (p.x < TileArt.SIZE - 1 && (tile == WORKSHOP_TOP || p.y < 5)) face.add( p );
			}
			return glints( pos, face, 6, 1 );
		}
		if (tile == CRATE_LEFT || tile == CRATE_RIGHT) {
			return glints( pos, TileArt.pick( tx, tile, ( r, g, b ) -> Math.min( r, Math.min( g, b ) ) >= 200 ), 2, 1 );
		}
		return null;
	}

	//출구가 열리거나 부적을 얻어 꺼진 초 그림으로 바뀌면 불꽃도 숨긴다
	private static class CustomCandles extends Candles {

		private final CustomTilemap map;
		private final int tile;

		CustomCandles( int pos, ArrayList<TileArt.Px> wicks, CustomTilemap map, int tile ) {
			super( pos, wicks );
			this.map = map;
			this.tile = tile;
		}

		@Override
		public void update() {
			if (map.tileAt( pos ) != tile) {
				visible = false;
				return;
			}
			super.update();
		}
	}

	private static GlassShine shine( int pos, ArrayList<TileArt.Px> glass ) {
		return glass.isEmpty() ? null : new GlassShine( pos, glass );
	}

	//칸 그림의 (x0, y0)-(x1, y1) 상자 안에서 불구덩이 색인 픽셀에 불을 그린다
	private static PixelFire fire( int pos, int lower, int x0, int y0, int x1, int y1, int[] pit,
								   int baseY, int maxHeight, int[] core, int seed ) {
		ArrayList<TileArt.Px> area = new ArrayList<>();
		for (TileArt.Px p : TileArt.pick( lower, -1, ( r, g, b ) -> {
			int rgb = (r << 16) | (g << 8) | b;
			for (int c : pit) if (c == rgb) return true;
			return false;
		} )) {
			if (p.x >= x0 && p.x < x1 && p.y >= y0 && p.y < y1) area.add( p );
		}
		return area.isEmpty() ? null : new PixelFire( pos, area, baseY, maxHeight, core, seed );
	}
}

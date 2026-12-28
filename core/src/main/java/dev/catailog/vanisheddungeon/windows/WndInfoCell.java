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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.items.bombs.BreachBomb;
import dev.catailog.vanisheddungeon.levels.CavesBossLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.tiles.CarpetLayer;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.CustomGrounds;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.TerrainFeaturesTilemap;
import dev.catailog.vanisheddungeon.ui.BuffIcon;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashMap;

public class WndInfoCell extends WndTitledMessage {

	private final Traits traits;

	public WndInfoCell( int cell ) {
		this( cell, shown( cell ) );
	}

	private WndInfoCell( int cell, ArrayList<Shown> shown ) {
		super( new IconTitle( shown.get( 0 ).image, shown.get( 0 ).name ), desc( cell, shown ), notes( cell, shown ), false );
		Traits found = new Traits( cell );
		traits = found.count() > 0 ? found : null;
		if (traits != null) addToBody( traits );
		layoutWindow();
	}

	@Override
	protected float layoutBody( int width ) {
		float y = super.layoutBody( width );
		if (traits != null) {
			//제목 줄과 같은 왼쪽 끝에 맞춘다
			traits.setRect( -BODY_PAD, y + 2 * GAP, width + BODY_PAD, Traits.SIZE );
			return traits.bottom();
		}
		return y;
	}

	//둘레 8칸이 모두 벽인 벽은 화면에 검게만 그려져, 투시나 수색으로 지도에 드러나도 보여 줄 것이 없다
	public static boolean examinable( int cell ) {
		Level level = Dungeon.level;
		//발견 불가 칸은 시야 가림이 늘 검게 칠한다
		if (!level.discoverable[cell]) return false;
		if (!DungeonTileSheet.wallStitcheable( level.map[cell] )) return true;
		int w = level.width(), x = cell % w, y = cell / w;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				int nx = x + dx, ny = y + dy;
				if (nx < 0 || ny < 0 || nx >= w || ny >= level.height()) continue;
				if (!DungeonTileSheet.wallStitcheable( level.map[nx + ny * w] )) return true;
			}
		}
		return false;
	}

	public WndInfoCell( Image image, String name, String desc ) {
		this( image, name, desc, null, null );
	}

	//turns: 칸에 쓰러진 것이 사라지거나 다시 일어서기까지 남은 턴. 있으면 제목 줄을 몬스터 창처럼 보인다
	public WndInfoCell( Image image, String name, String desc, CellNotes notes, Buff turns ) {
		super( turns == null ? new IconTitle( image, name ) : new WndInfoMob.MobTitle( image, name, turns ), desc, notes, false );
		traits = null;
		layoutWindow();
	}

	private static class Shown {
		final Image image;
		final String name;
		final String desc;
		//맨 위가 아닐 때 그 설명을 소제목과 함께 덧붙이는 층인지. 지형과 바닥(특수 바닥 포함)은 덧붙이지 않는다
		final boolean named;
		//그림이 칸 그림이 아니라 여러 칸에 걸친 물건 전체 그림(CustomTilemap.whole)인지
		final boolean whole;
		//CustomTilemap.floorIcon
		int icon = CellIcon.NONE;

		Shown icon( CustomTilemap from, int tileX, int tileY ) {
			icon = from.floorIcon( tileX, tileY );
			return this;
		}

		Shown( Image image, String name, String desc ) {
			this( image, name, desc, false );
		}

		Shown( Image image, String name, String desc, boolean named ) {
			this( image, name, desc, named, false );
		}

		Shown( Image image, String name, String desc, boolean named, boolean whole ) {
			this.image = image;
			this.name = name;
			this.desc = desc;
			this.named = named;
			this.whole = whole;
		}
	}

	private static ArrayList<Shown> shown( int cell ) {
		ArrayList<Shown> shown = layers( cell );
		int tile = Dungeon.level.map[cell];
		if (shown.isEmpty() || shown.get( 0 ).whole || DungeonTileSheet.wallStitcheable( tile ) || DungeonTileSheet.doorTile( tile )) return shown;
		//벽과 문 그림(DungeonTerrainTilemap.wallIcon)은 벽 층 덧그림을 이미 겹쳤다
		Shown top = shown.get( 0 );
		Image image = DungeonTerrainTilemap.withTopArt( cell, DungeonTerrainTilemap.withWallArt( cell, top.image ) );
		Shown drawn = new Shown( image, top.name, top.desc, top.named );
		drawn.icon = top.icon;
		shown.set( 0, drawn );
		return shown;
	}

	//칸 그림에서 보이는 것을 위에서부터 준다: 덧그림, 지형, 지형 밑 층, 카펫, 바닥 무늬, 바닥. 맨 앞이 조사 창 제목이 된다.
	//화면에 한 픽셀이라도 보이는 것만 줄을 낸다: 위에 그려지는 그림들이 불투명하게 다 덮은 것은 뺀다.
	//덧그림 밑에 가려진 설치물(계단)은 그려지지 않으므로 그 밑 바닥으로 친다. 이름이 없는 덧그림은 그 칸 지형의 그림으로 친다.
	//줄마다 그림은 그 줄과 그 밑에 실제로 그려지는 것을 게임이 그리는 순서대로 겹친 것이다
	private static ArrayList<Shown> layers( int cell ) {
		Level level = Dungeon.level;
		int x = cell % level.width();
		int y = cell / level.width();
		ArrayList<Image> carpets = CarpetLayer.images( cell );
		ArrayList<CustomTilemap> marks = CustomTilemap.marksAt( x, y );
		marks.removeIf( mark -> cover( markImage( mark, x, y ) ) == COVERS_NONE );
		//바닥 바로 위에 그려지는 것: 바닥 무늬, 그 위에 카펫 층(밑에서부터)
		ArrayList<Image> onFloor = new ArrayList<>();
		for (int i = marks.size() - 1; i >= 0; i--) onFloor.add( markImage( marks.get( i ), x, y ) );
		ArrayList<Image> underCarpets = new ArrayList<>( onFloor );
		onFloor.addAll( carpets );
		ArrayList<CustomTilemap> customs = CustomTilemap.allAt( x, y );
		//카펫 층은 카펫 위에 놓인 것이 아닌 바닥 층 덧그림보다 위에 그려진다
		//계단 같은 설치물 칸은 카펫에 덮여도 제목이 그 설치물이라 카펫을 덧그림 밑에 둔다.
		//물 칸은 물이 카펫과 바닥 덧그림을 잘라 내고 보이므로 물이 제목이다
		int carpetAt = carpets.isEmpty() || Level.fixture( level.map[cell] ) || waterCell( level.map[cell] ) ? -1 : carpetsOver( customs );
		ArrayList<Shown> shown = new ArrayList<>();
		boolean terrainShown = false;
		boolean featuresLine = false;
		//지금까지 본 덧그림 그림들. 그 밑의 줄은 이것들을 뚫고 보이는 픽셀이 있어야 한다
		ArrayList<Image> above = new ArrayList<>();
		//장식 층(장애물, 풀)은 customTerrain 아래, customTiles 위에 그려진다. 칸을 다 덮는 customTiles 위에 선 장애물도 줄을 낸다
		int[] features = TerrainFeaturesTilemap.terrainVisuals( cell, level.map[cell] );
		boolean featuresPending = features[0] >= 0 || features[1] >= 0;
		for (int i = 0; i < customs.size(); i++) {
			CustomTilemap custom = customs.get( i );
			int tx = x - custom.tileX;
			int ty = y - custom.tileY;
			Image image = custom.image( tx, ty );
			int cover = cover( image );
			if (cover == COVERS_NONE) continue;
			if (level.map[cell] == Terrain.WATER && custom.allowWater( tx, ty )) continue;
			boolean underFeatures = !level.customTerrain.contains( custom );
			if (underFeatures && featuresPending) {
				featuresPending = false;
				if (DungeonTerrainTilemap.featuresShow( features, above )) {
					shown.add( new Shown( terrainImage( cell, drawnUpTo( onFloor, underCarpets, carpetAt, customs, i, x, y ) ), level.cellName( cell ), level.cellDesc( cell ) ) );
					terrainShown = true;
					featuresLine = true;
				}
			}
			if (i == carpetAt) {
				if (DungeonTerrainTilemap.showsThrough( carpets, features, above )) {
					Carpet layer = Carpet.top( level, cell );
					ArrayList<Image> drawn = drawnUpTo( onFloor, underCarpets, carpetAt, customs, i, x, y );
					drawn.addAll( carpets );
					shown.add( new Shown( DungeonTerrainTilemap.coveredIcon( cell, drawn ),
							layer.name( x - layer.tileX, y - layer.tileY ), layer.desc( x - layer.tileX, y - layer.tileY ), true ).icon( layer, x - layer.tileX, y - layer.tileY ) );
				}
				above.addAll( carpets );
				onFloor = underCarpets;
			}
			boolean visible = DungeonTerrainTilemap.showsThrough( one( image ), underFeatures ? features : DungeonTerrainTilemap.NO_FEATURES, above );
			above.add( image );
			if (visible) {
				Image whole = custom.whole( tx, ty );
				Image wall = whole != null || i > 0 ? null : DungeonTerrainTilemap.wallIcon( cell, level.map[cell] );
				Image icon = whole != null ? whole : wall != null ? wall : DungeonTerrainTilemap.coveredIcon( cell, drawnUpTo( onFloor, underCarpets, carpetAt, customs, i, x, y ) );
				String name = custom.name( tx, ty );
				if (name != null) {
					String desc = custom.desc( tx, ty );
					shown.add( new Shown( icon, name, desc != null ? desc : level.cellDesc( cell ), !custom.namesFloor( tx, ty ), whole != null ).icon( custom, tx, ty ) );
				} else if (shown.isEmpty()) {
					shown.add( new Shown( icon, level.cellName( cell ), level.cellDesc( cell ), false, whole != null ) );
					terrainShown = true;
				} else if (featuresLine && underFeatures && level.floorAt( cell ) != Level.NO_FLOOR) {
					//이름 없는 바닥 덧그림은 기록된 바닥 위에 다음 지역 그림을 덧그린 것이라 그 바닥 이름이다
					int floor = level.floorAt( cell );
					shown.add( new Shown( icon, level.tileName( floor ), level.tileDesc( floor ) ) );
					featuresLine = false;
				}
			}
			if (cover == COVERS_ALL) return shown;
		}
		ArrayList<Image> overFloor = new ArrayList<>( onFloor );
		overFloor.addAll( above );

		//카펫 층과 바닥 무늬는 지형 층 바로 위, 장식 층(장애물, 풀) 아래에 그려지므로 그 줄은 바닥 줄 바로 위에 온다
		int top = level.map[cell];
		int floor = level.floorAt( cell );
		boolean carpet = CarpetLayer.drawn( cell ) && carpetAt < 0;
		if (carpetAt >= 0) carpets = NO_IMAGES;
		boolean covered = carpet || !marks.isEmpty();
		boolean fixtureHidden = Level.fixture( top ) && !above.isEmpty() && CustomTilemap.coversFixture( x, y );
		boolean water = waterCell( top );
		if (fixtureHidden || !Level.onFloor( top ) && !water) {
			//바닥에 물든 무늬는 바닥을 덮지 않으므로 제목을 바닥에 두고 그 밑에 덧붙인다
			ArrayList<CustomTilemap> stains = new ArrayList<>( marks );
			stains.removeIf( mark -> !mark.stainsFloor() );
			ArrayList<CustomTilemap> covering = new ArrayList<>( marks );
			covering.removeAll( stains );
			boolean coveredHere = carpet || !covering.isEmpty();
			shown.addAll( coverLines( cell, floor, carpet, carpets, covering, DungeonTerrainTilemap.NO_FEATURES, above ) );
			int lower = DungeonTerrainTilemap.wholeVisual( cell, fixtureHidden ? floor : top );
			if (!overFloor.isEmpty() && !DungeonTerrainTilemap.floorShows( cell, lower, DungeonTerrainTilemap.NO_FEATURES, overFloor )) return shown;
			if (fixtureHidden) {
				shown.add( new Shown( DungeonTerrainTilemap.floorIcon( cell, floor, NO_IMAGES ), level.tileName( floor ), level.tileDesc( floor ) ) );
			} else if (ownGround( cell )) {
				shown.add( floorLine( cell, floor, NO_IMAGES ) );
			} else if (!terrainShown || coveredHere) {
				CustomTilemap wallArt = CustomTilemap.namedWallArtAt( x, y );
				String name = wallArt == null ? level.cellName( cell ) : wallArt.name( x - wallArt.tileX, y - wallArt.tileY );
				String desc = wallArt == null ? null : wallArt.desc( x - wallArt.tileX, y - wallArt.tileY );
				if (desc == null) desc = level.cellDesc( cell );
				shown.add( new Shown( terrainImage( cell, coveredHere ? NO_IMAGES : onFloor ), name, desc ) );
			}
			shown.addAll( coverLines( cell, floor, false, carpets, stains, DungeonTerrainTilemap.NO_FEATURES, above ) );
			return shown;
		}

		//물통 안의 물은 물통 설명에 담는다
		boolean basinWater = top == Terrain.CUSTOM_DECO_WTR;
		if (!terrainShown && !basinWater && (!water || DungeonTerrainTilemap.waterShows( cell, above ))) {
			shown.add( new Shown( terrainImage( cell, onFloor ), level.cellName( cell ), level.cellDesc( cell ) ) );
		}
		int[] beneath = layersBeneath( cell, overFloor );
		boolean floorShown = beneath.length > 0 && beneath[beneath.length - 1] == floor;
		for (int i = 0; i < beneath.length - (covered && floorShown ? 1 : 0); i++) {
			int terrain = beneath[i];
			shown.add( terrain == floor ? floorLine( cell, floor, onFloor )
					: new Shown( DungeonTerrainTilemap.floorIcon( cell, terrain, onFloor ), level.tileName( terrain ), level.tileDesc( terrain ) ) );
		}
		if (covered) {
			shown.addAll( coverLines( cell, water ? Terrain.WATER : floor, carpet, carpets, marks,
					TerrainFeaturesTilemap.terrainVisuals( cell, top ), above ) );
			if (floorShown) {
				shown.add( floorLine( cell, floor, NO_IMAGES ) );
			}
		}
		return shown;
	}

	//덧그림이 그 밑에 기록된 바닥 대신 정해 둔 바닥(공방 판)을 까는 칸인지
	private static boolean ownGround( int cell ) {
		int ground = CustomTilemap.groundAt( cell % Dungeon.level.width(), cell / Dungeon.level.width() );
		return ground >= 0 && CustomGrounds.ownGround( ground );
	}

	private static Shown floorLine( int cell, int floor, ArrayList<Image> carpets ) {
		Level level = Dungeon.level;
		if (ownGround( cell )) {
			int ground = CustomTilemap.groundAt( cell % level.width(), cell / level.width() );
			return new Shown( DungeonTerrainTilemap.floorIcon( cell, level.map[cell], carpets ), CustomGrounds.name( ground ), CustomGrounds.desc( ground ) );
		}
		return new Shown( DungeonTerrainTilemap.floorIcon( cell, floor, carpets ), level.tileName( floor ), level.tileDesc( floor ) );
	}

	//막힌 물 칸(공방 물통)도 지형 층이 물 위에 바닥을 깐 칸이라 물 칸처럼 본다
	private static boolean waterCell( int terrain ) {
		return terrain == Terrain.WATER || terrain == Terrain.CUSTOM_DECO_WTR;
	}

	private static ArrayList<Image> one( Image image ) {
		ArrayList<Image> list = new ArrayList<>();
		list.add( image );
		return list;
	}

	private static Image markImage( CustomTilemap mark, int x, int y ) {
		return mark.floorMark( x - mark.tileX, y - mark.tileY );
	}

	//바닥 바로 위에 깔린 것의 줄을 위에서부터: 카펫, 바닥 무늬. 위의 카펫과 무늬, 장식 층 그림(features), 덧그림(above)에
	//다 가려진 것은 뺀다. 줄마다 그림은 바닥부터 그 줄까지 겹친 것이다
	private static ArrayList<Shown> coverLines( int cell, int lower, boolean carpet, ArrayList<Image> carpets,
	                                            ArrayList<CustomTilemap> marks, int[] features, ArrayList<Image> above ) {
		int x = cell % Dungeon.level.width();
		int y = cell / Dungeon.level.width();
		ArrayList<Shown> lines = new ArrayList<>();
		ArrayList<Image> over = new ArrayList<>( above );
		ArrayList<Image> allMarks = new ArrayList<>();
		for (int j = marks.size() - 1; j >= 0; j--) allMarks.add( markImage( marks.get( j ), x, y ) );
		if (carpet && DungeonTerrainTilemap.showsThrough( carpets, features, over )) {
			Carpet layer = Carpet.top( Dungeon.level, cell );
			ArrayList<Image> drawn = new ArrayList<>( allMarks );
			drawn.addAll( carpets );
			lines.add( new Shown( DungeonTerrainTilemap.floorIcon( cell, lower, drawn ),
					layer.name( x - layer.tileX, y - layer.tileY ), layer.desc( x - layer.tileX, y - layer.tileY ), true ).icon( layer, x - layer.tileX, y - layer.tileY ) );
		}
		if (carpet) over.addAll( carpets );
		for (int i = 0; i < marks.size(); i++) {
			CustomTilemap mark = marks.get( i );
			Image image = markImage( mark, x, y );
			boolean visible = DungeonTerrainTilemap.showsThrough( one( image ), features, over );
			over.add( image );
			if (!visible) continue;
			ArrayList<Image> drawn = new ArrayList<>();
			for (int j = marks.size() - 1; j >= i; j--) drawn.add( markImage( marks.get( j ), x, y ) );
			lines.add( new Shown( DungeonTerrainTilemap.floorIcon( cell, lower, drawn ),
					mark.name( x - mark.tileX, y - mark.tileY ), mark.desc( x - mark.tileX, y - mark.tileY ), true ).icon( mark, x - mark.tileX, y - mark.tileY ) );
		}
		return lines;
	}

	private static final ArrayList<Image> NO_IMAGES = new ArrayList<>();

	//덧그림 줄 그림에 겹칠 것(밑에서부터): 바닥 무늬, 카펫 층, 그 덧그림까지의 덧그림
	private static ArrayList<Image> drawnUpTo( ArrayList<Image> onFloor, ArrayList<Image> underCarpets, int carpetAt,
	                                           ArrayList<CustomTilemap> customs, int upTo, int x, int y ) {
		ArrayList<Image> drawn = new ArrayList<>( carpetAt < 0 ? onFloor : underCarpets );
		for (int i = customs.size() - 1; i >= upTo; i--) {
			if (i == carpetAt - 1) drawn.addAll( onFloor.subList( underCarpets.size(), onFloor.size() ) );
			CustomTilemap custom = customs.get( i );
			drawn.add( custom.image( x - custom.tileX, y - custom.tileY ) );
		}
		return drawn;
	}

	private static int carpetsOver( ArrayList<CustomTilemap> customs ) {
		for (int i = 0; i < customs.size(); i++) {
			CustomTilemap custom = customs.get( i );
			if (Dungeon.level.customTiles.contains( custom ) && !custom.overCarpets() && !custom.inCarpetLayer()) return i;
		}
		return -1;
	}

	private static final int COVERS_NONE = 0, COVERS_PART = 1, COVERS_ALL = 2;
	private static final HashMap<String, Integer> covers = new HashMap<>();

	//덧그림 칸 그림이 칸을 얼마나 덮는지. 불투명하지 않은 픽셀로는 밑이 비친다
	private static int cover( Image image ) {
		RectF f = image.frame();
		SmartTexture tex = image.texture;
		int left = Math.round( f.left * tex.width );
		int top = Math.round( f.top * tex.height );
		int right = Math.round( f.right * tex.width );
		int bottom = Math.round( f.bottom * tex.height );
		String key = tex + "/" + left + "," + top + "," + right + "," + bottom;
		Integer cached = covers.get( key );
		if (cached != null) return cached;
		boolean any = false, all = true;
		for (int py = top; py < bottom; py++) {
			for (int px = left; px < right; px++) {
				int alpha = tex.getPixel( px, py ) >>> 24;
				if (alpha != 0) any = true;
				if (alpha != 0xFF) all = false;
			}
		}
		int cover = all ? COVERS_ALL : any ? COVERS_PART : COVERS_NONE;
		covers.put( key, cover );
		return cover;
	}

	//바닥은 물, 카펫, 장애물과 풀이 한 픽셀도 빠짐없이 덮으면 보이지 않으므로 뺀다
	private static int[] layersBeneath( int cell, ArrayList<Image> carpets ) {
		Level level = Dungeon.level;
		int terrain = level.map[cell];
		int floor = level.floorAt( cell );
		if (Level.fixture( terrain )) {
			return DungeonTerrainTilemap.fixtureShowsFloor( cell ) ? new int[]{ floor } : new int[0];
		}
		if (waterCell( terrain )) {
			int shore = DungeonTerrainTilemap.wholeVisual( cell, terrain );
			return DungeonTerrainTilemap.floorShows( cell, shore, DungeonTerrainTilemap.NO_FEATURES, carpets ) ? new int[]{ floor } : new int[0];
		}
		int lower = level.drawnBeneath( cell );
		if (lower == Level.NO_FLOOR) return new int[0];
		boolean floorShown = DungeonTerrainTilemap.floorShows( cell, DungeonTerrainTilemap.wholeVisual( cell, lower ),
				TerrainFeaturesTilemap.terrainVisuals( cell, terrain ), carpets );
		int middle = level.middleUnder( cell );
		if (middle == Level.NO_FLOOR) return floorShown ? new int[]{ floor } : new int[0];
		return floorShown ? new int[]{ middle, floor } : new int[]{ middle };
	}

	public static Image cellImage( int cell ){
		return shown( cell ).get( 0 ).image;
	}

	private static final HashMap<String, Pixmap> onCellIcons = new HashMap<>();

	//칸 그림 위에 물체를 게임이 그리는 자리(가로 가운데, 아래끝이 칸 아래끝에서 raise만큼 위)에 얹고 빈 여백을 잘라 낸 그림.
	//물체에 입힌 색(hardlight 등)은 셰이더가 아니라 픽셀에 직접 곱해 넣는다
	public static Image onCell( int cell, Image object, float raise ) {
		return onCell( cell, object, raise, null, 0 );
	}

	//frames가 있으면 그 차례대로 움직인다. 여백은 모든 장에서 빈 곳만 똑같이 잘라 그림이 떨리지 않게 한다
	public static Image onCell( int cell, Image object, float raise, RectF[] frames, float delay ) {
		if (frames == null || frames.length == 0) frames = new RectF[]{ object.frame() };
		ArrayList<RectF> distinct = new ArrayList<>();
		int[] order = new int[frames.length];
		for (int i = 0; i < frames.length; i++) {
			if (!distinct.contains( frames[i] )) distinct.add( frames[i] );
			order[i] = distinct.indexOf( frames[i] );
		}
		Image ground = cellImage( cell );
		StringBuilder key = new StringBuilder( frameKey( ground, ground.frame() ) );
		for (RectF frame : distinct) key.append( "|" ).append( frameKey( object, frame ) );
		key.append( "|" + raise + "|" + object.flipHorizontal
				+ "|" + object.rm + "," + object.gm + "," + object.bm + "," + object.am
				+ "," + object.ra + "," + object.ga + "," + object.ba + "," + object.aa );
		Pixmap strip = onCellIcons.get( key.toString() );
		if (strip == null || !TextureCache.contains( strip )) {
			ArrayList<Pixmap> drawn = new ArrayList<>();
			for (RectF frame : distinct) drawn.add( composeOnCell( ground, object, frame, raise ) );
			strip = cropTogether( drawn );
			onCellIcons.put( key.toString(), strip );
		}
		SmartTexture texture = TextureCache.get( strip );
		if (distinct.size() == 1) return new Image( texture );
		TextureFilm film = new TextureFilm( texture, strip.getWidth() / distinct.size(), strip.getHeight() );
		RectF[] played = new RectF[order.length];
		for (int i = 0; i < order.length; i++) played[i] = film.get( order[i] );
		MovieClip.Animation standing = new MovieClip.Animation( 1, true ).frames( played );
		standing.delay = delay;
		MovieClip clip = new MovieClip( texture );
		clip.play( standing );
		return clip;
	}

	private static String frameKey( Image image, RectF f ) {
		return image.texture + ":" + f.left + "," + f.top + "," + f.right + "," + f.bottom;
	}

	private static Pixmap composeOnCell( Image ground, Image object, RectF of, float raise ) {
		int size = DungeonTilemap.SIZE;
		int gw = (int) ground.width, gh = (int) ground.height;
		int ow = (int) object.width, oh = (int) object.height;
		//칸 왼쪽 위를 0으로 둔 좌표. 칸 그림은 그 칸이 맨 아래에 오고 위 칸으로 올라간 부분이 위에 붙어 있다
		int gy = size - gh;
		int ox = Math.floorDiv( size - ow, 2 );
		int oy = size - oh - Math.round( raise );
		int left = Math.min( 0, ox ), top = Math.min( gy, oy );
		int right = Math.max( gw, ox + ow ), bottom = Math.max( size, oy + oh );

		Pixmap canvas = new Pixmap( right - left, bottom - top, Pixmap.Format.RGBA8888 );
		RectF gf = ground.frame();
		Pixmap gp = ground.texture.bitmap;
		canvas.drawPixmap( gp, -left, gy - top, Math.round( gf.left * gp.getWidth() ), Math.round( gf.top * gp.getHeight() ), gw, gh );

		Pixmap tinted = new Pixmap( ow, oh, Pixmap.Format.RGBA8888 );
		tinted.setBlending( Pixmap.Blending.None );
		Pixmap op = object.texture.bitmap;
		int fx = Math.round( of.left * op.getWidth() ), fy = Math.round( of.top * op.getHeight() );
		for (int y = 0; y < oh; y++) {
			for (int x = 0; x < ow; x++) {
				int c = op.getPixel( fx + x, fy + y );
				int r = channel( c >>> 24, object.rm, object.ra );
				int g = channel( (c >>> 16) & 0xFF, object.gm, object.ga );
				int b = channel( (c >>> 8) & 0xFF, object.bm, object.ba );
				int a = channel( c & 0xFF, object.am, object.aa );
				tinted.drawPixel( object.flipHorizontal ? ow - 1 - x : x, y, (r << 24) | (g << 16) | (b << 8) | a );
			}
		}
		canvas.drawPixmap( tinted, ox - left, oy - top );
		tinted.dispose();
		return canvas;
	}

	//크기가 같은 그림들을 옆으로 잇는다
	private static Pixmap cropTogether( ArrayList<Pixmap> drawn ) {
		int width = drawn.get( 0 ).getWidth(), height = drawn.get( 0 ).getHeight();
		int x0 = width, y0 = height, x1 = -1, y1 = -1;
		for (Pixmap one : drawn) {
			for (int y = 0; y < height; y++) {
				for (int x = 0; x < width; x++) {
					if ((one.getPixel( x, y ) & 0xFF) == 0) continue;
					x0 = Math.min( x0, x ); y0 = Math.min( y0, y );
					x1 = Math.max( x1, x ); y1 = Math.max( y1, y );
				}
			}
		}
		if (x1 < 0) {
			x0 = y0 = 0;
			x1 = width - 1; y1 = height - 1;
		}
		int w = x1 - x0 + 1, h = y1 - y0 + 1;
		Pixmap strip = new Pixmap( w * drawn.size(), h, Pixmap.Format.RGBA8888 );
		strip.setBlending( Pixmap.Blending.None );
		for (int i = 0; i < drawn.size(); i++) {
			strip.drawPixmap( drawn.get( i ), i * w, 0, x0, y0, w, h );
			drawn.get( i ).dispose();
		}
		return strip;
	}

	private static int channel( int value, float mul, float add ) {
		return Math.max( 0, Math.min( 255, Math.round( value * mul + add * 255 ) ) );
	}

	public static String cellName( int cell ){
		return shown( cell ).get( 0 ).name;
	}

	private static Image terrainImage( int cell, ArrayList<Image> carpets ){
		int tile = Dungeon.level.map[cell];
		if (Dungeon.level.water[cell]) {
			tile = Terrain.WATER;
		} else if (Dungeon.level.pit[cell]) {
			tile = Terrain.CHASM;
		}

		Image composed = DungeonTerrainTilemap.examineIcon( cell, Dungeon.level.map[cell], carpets );
		if (composed != null) return composed;

		if (tile == Terrain.WATER) {
			Image water = new Image(Evaporation.isRealWater(cell) ? Dungeon.level.realWaterTex() : Dungeon.level.waterTex());
			water.frame(0, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
			return water;
		} else {
			return DungeonTerrainTilemap.floorIcon(cell, tile, carpets);
		}
	}

	private static String desc( int cell, ArrayList<Shown> shown ) {
		String text = shown.get( 0 ).desc.trim();
		return text.isEmpty() && notes( cell, shown ).isEmpty() ? Messages.get(WndInfoCell.class, "nothing") : text;
	}

	//제목 밑에 깔린 이름 있는 층, 그 다음에 칸 위의 가스와 불
	private static CellNotes notes( int cell, ArrayList<Shown> shown ) {
		CellNotes notes = new CellNotes();
		for (int i = 1; i < shown.size(); i++) {
			Shown s = shown.get( i );
			if (s.named) notes.add( floorMark( s.icon ), s.name, s.desc );
		}
		addNotes( notes, cell );
		return notes;
	}

	private static Image floorMark( int icon ) {
		return icon == CellIcon.NONE ? null : new CellIcon( icon );
	}

	public static CellNotes notes( int cell ) {
		CellNotes notes = new CellNotes();
		addNotes( notes, cell );
		return notes;
	}

	private static void addNotes( CellNotes notes, int cell ) {
		if (Dungeon.level instanceof CavesBossLevel && ((CavesBossLevel) Dungeon.level).drownedWire( cell )) {
			notes.add( new CellIcon( CellIcon.WIRE ), Messages.get( CavesBossLevel.class, "wires_name" ), Messages.get( CavesBossLevel.class, "wires_drowned_desc" ) );
		}
		for (Blob blob : Dungeon.level.blobs.values()) {
			if (shownOn( blob, cell ) && blob.tileDesc( cell ) != null) {
				notes.add( blob, cell );
			}
		}
	}

	private static boolean shownOn( Blob blob, int cell ) {
		return (Dungeon.level.heroFOV[cell] || blob.alwaysVisible)
				&& blob.volume > 0 && blob.cur[cell] > 0;
	}

	private static class TraitButton extends IconButton {

		private BitmapText mark;

		TraitButton( Image icon, boolean maybe ) {
			super( icon );
			if (!maybe) return;
			mark = new BitmapText( "?", PixelScene.pixelFont );
			mark.measure();
			add( mark );
		}

		@Override
		protected void layout() {
			super.layout();
			if (mark == null) return;
			mark.x = x + width - mark.width();
			mark.y = y;
			PixelScene.align( mark );
		}
	}

	//지형이 게임에서 어떻게 동작하는지 버프 아이콘처럼 보여 준다. 누르면 설명이 뜬다
	private static class Traits extends Component {

		private static final int SIZE = 16;
		//interfaces/terrain_traits.png의 칸 순서
		private static final int BURNS = 0, INDESTRUCTIBLE = 1, HOLDS = 2, WATER = 3, EXPLODES = 4, SPREADS_FIRE = 5, GAS = 6, DROSS = 7, SPILLS_WATER = 8,
				BREAKS = 9, NONFLAMMABLE = 10;

		private static boolean door( int terrain ) {
			return terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR || terrain == Terrain.LOCKED_DOOR
					|| terrain == Terrain.HERO_LKD_DR || terrain == Terrain.CRYSTAL_DOOR;
		}

		private static Image traitIcon( int index ) {
			Image img = new Image( Assets.Interfaces.TERRAIN_TRAITS );
			img.frame( index * SIZE, 0, SIZE, SIZE );
			return img;
		}

		private final ArrayList<IconButton> buttons = new ArrayList<>();

		Traits( int cell ) {
			super();
			Level level = Dungeon.level;
			int terrain = level.map[cell];
			boolean floorLike = level.passable[cell] && !level.pit[cell];
			boolean obstacle = Level.obstacle( terrain ) || level.fixedObstacle( cell );
			//문도 장애물처럼 부서지는지, 타는지 보인다. 숨은 문은 벽으로 보여야 하므로 뺀다
			boolean solidThing = obstacle || door( terrain );
			if (level.flamable[cell])    add( BURNS, "burns", level.burnNote( terrain ) );
			else if (solidThing)         add( NONFLAMMABLE, "nonflammable", null );
			boolean breakable = level.breakable( cell );
			//폭발은 부서지는 장애물이 아니어도 타는 장애물(나무 장애물, 나무 문)을 태워 없앤다
			if (solidThing && (breakable || level.flamable[cell])) add( BREAKS, "breaks", breakable ? level.breakNote( terrain ) : null );
			else if (solidThing)                                    add( INDESTRUCTIBLE, "indestructible", null );
			if (breakable) {
				int effects = level.breakEffects( level.map[cell] );
				addBreak( effects, Level.BREAK_EXPLODES, EXPLODES, "explodes" );
				addBreak( effects, Level.BREAK_FIRE, SPREADS_FIRE, "spreads_fire" );
				addBreak( effects, Level.BREAK_GAS, GAS, "gas" );
				addBreak( effects, Level.BREAK_DROSS, DROSS, "dross" );
				addBreak( effects, Level.BREAK_WATER, SPILLS_WATER, "spills_water" );
			}
			//우물은 길찾기가 피해 가는 칸이라 passable이 아니지만 직접 올라서는 땅이다. 열린 문은 땅이 아니라 뺀다
			//막힌 장애물도 그 밑 바닥의 상태를 보인다. 매다는 장애물 밑은 낭떠러지라 땅이 아니다
			boolean standsOnGround = obstacle && (Terrain.flags[level.floorBeneath( cell )] & Terrain.PIT) == 0;
			boolean ground = (floorLike || standsOnGround || terrain == Terrain.WELL) && terrain != Terrain.OPEN_DOOR;
			if (ground && !BreachBomb.collapses( cell )) add( HOLDS, "holds", null );
			if (level.quenchesFire( cell )) add( WATER, "water", null );
		}

		private void addBreak( int effects, int effect, int buffIcon, String key ) {
			if ((effects & effect) != 0) add( buffIcon, key, null );
			else if ((effects & Level.maybe( effect )) != 0) add( buffIcon, key, "_maybe_desc", null, true );
		}

		private void add( int buffIcon, String key, String note ) {
			add( buffIcon, key, "_desc", note, false );
		}

		private void add( int buffIcon, String key, String descSuffix, String note, boolean maybe ) {
			String title = Messages.get( WndInfoCell.class, "trait_" + key );
			String desc = Messages.get( WndInfoCell.class, "trait_" + key + descSuffix ) + (note == null ? "" : "\n\n" + note);
			IconButton b = new TraitButton( traitIcon( buffIcon ), maybe ) {
				@Override
				protected void onClick() {
					GameScene.show( new WndTitledMessage( traitIcon( buffIcon ), title, desc ) );
				}
			};
			buttons.add( b );
			add( b );
		}

		int count() {
			return buttons.size();
		}

		@Override
		protected void layout() {
			for (int i = 0; i < buttons.size(); i++) {
				buttons.get( i ).setRect( x + i * (SIZE + 2), y, SIZE, SIZE );
			}
			height = SIZE;
		}
	}
}

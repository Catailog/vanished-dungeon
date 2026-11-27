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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.items.bombs.BreachBomb;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.BuffIcon;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.tiles.CarpetLayer;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.CustomGrounds;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.TerrainFeaturesTilemap;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashMap;

public class WndInfoCell extends WndTitledMessage {

	private final Traits traits;
	private final TurnsLeft turns;

	public WndInfoCell( int cell ) {
		this( cell, shown( cell ) );
	}

	private WndInfoCell( int cell, ArrayList<Shown> shown ) {
		super( new IconTitle( shown.get( 0 ).image, shown.get( 0 ).name ), mergedDesc( cell, shown ), false );
		Traits found = new Traits( cell );
		traits = found.count() > 0 ? found : null;
		turns = null;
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
		if (turns == null) return y;
		turns.setRect( 0, y, width, 0 );
		return turns.bottom();
	}

	public WndInfoCell( Image image, String name, String desc ) {
		this( image, name, desc, -1 );
	}

	//turnsLeft: 칸에 쓰러진 것이 다시 일어서기까지 남은 턴. 버프 줄처럼 설명 밑에 한 줄로 보인다. 없으면 -1
	public WndInfoCell( Image image, String name, String desc, int turnsLeft ) {
		super( new IconTitle( image, name ), desc, false );
		traits = null;
		turns = turnsLeft < 0 ? null : new TurnsLeft( turnsLeft );
		if (turns != null) addToBody( turns );
		layoutWindow();
	}

	private static class TurnsLeft extends Component {

		private final ColorBlock sep = new ColorBlock( 1, 1, 0xFF000000 );
		private final Image icon = new BuffIcon( BuffIndicator.TIME, true );
		private final RenderedTextBlock text;

		TurnsLeft( int turns ) {
			super();
			text = PixelScene.renderTextBlock( Messages.get( WndInfoCell.class, turns == 1 ? "reassemble_one" : "reassemble", turns ), 8 );
			add( sep );
			add( icon );
			add( text );
		}

		@Override
		protected void layout() {
			float y = this.y + 2 * GAP;
			sep.size( width, 1 );
			sep.x = x;
			sep.y = y;
			y += 1 + 2 * GAP;
			icon.x = x;
			icon.y = y;
			text.maxWidth( (int) (width - icon.width() - GAP) );
			text.setPos( x + icon.width() + GAP, y + (icon.height() - text.height()) / 2 );
			PixelScene.align( text );
			height = icon.y + icon.height() - this.y;
		}
	}

	private static class Shown {
		final Image image;
		final String name;
		final String desc;
		//맨 위가 아닐 때 그 설명을 소제목과 함께 덧붙이는 층인지. 지형과 바닥(특수 바닥 포함)은 덧붙이지 않는다
		final boolean named;

		Shown( Image image, String name, String desc ) {
			this( image, name, desc, false );
		}

		Shown( Image image, String name, String desc, boolean named ) {
			this.image = image;
			this.name = name;
			this.desc = desc;
			this.named = named;
		}
	}

	//칸 그림에서 보이는 것을 위에서부터 준다: 덧그림, 지형, 지형 밑 층, 바닥 무늬, 카펫, 바닥. 맨 앞이 조사 창 제목이 된다.
	//화면에 한 픽셀이라도 보이는 것만 줄을 낸다: 위에 그려지는 그림들이 불투명하게 다 덮은 것은 뺀다.
	//덧그림 밑에 가려진 설치물(계단)은 그려지지 않으므로 그 밑 바닥으로 친다. 이름이 없는 덧그림은 그 칸 지형의 그림으로 친다.
	//줄마다 그림은 그 줄과 그 밑에 실제로 그려지는 것을 게임이 그리는 순서대로 겹친 것이다
	private static ArrayList<Shown> shown( int cell ) {
		Level level = Dungeon.level;
		int x = cell % level.width();
		int y = cell / level.width();
		ArrayList<Image> carpets = CarpetLayer.images( cell );
		ArrayList<CustomTilemap> marks = CustomTilemap.marksAt( x, y );
		marks.removeIf( mark -> cover( markImage( mark, x, y ) ) == COVERS_NONE );
		//바닥 바로 위에 그려지는 것: 카펫 층, 그 위에 바닥 무늬(밑에서부터)
		ArrayList<Image> onFloor = new ArrayList<>( carpets );
		for (int i = marks.size() - 1; i >= 0; i--) onFloor.add( markImage( marks.get( i ), x, y ) );
		ArrayList<CustomTilemap> customs = CustomTilemap.allAt( x, y );
		ArrayList<Shown> shown = new ArrayList<>();
		boolean terrainShown = false;
		//지금까지 본 덧그림 그림들. 그 밑의 줄은 이것들을 뚫고 보이는 픽셀이 있어야 한다
		ArrayList<Image> above = new ArrayList<>();
		for (int i = 0; i < customs.size(); i++) {
			CustomTilemap custom = customs.get( i );
			int tx = x - custom.tileX;
			int ty = y - custom.tileY;
			Image image = custom.image( tx, ty );
			int cover = cover( image );
			if (cover == COVERS_NONE) continue;
			boolean visible = DungeonTerrainTilemap.showsThrough( one( image ), above );
			above.add( image );
			if (visible) {
				Image icon = DungeonTerrainTilemap.coveredIcon( cell, drawnUpTo( onFloor, customs, i, x, y ) );
				String name = custom.name( tx, ty );
				if (name != null) {
					String desc = custom.desc( tx, ty );
					shown.add( new Shown( icon, name, desc != null ? desc : level.cellDesc( cell ), !custom.namesFloor( tx, ty ) ) );
				} else if (shown.isEmpty()) {
					shown.add( new Shown( icon, level.cellName( cell ), level.cellDesc( cell ) ) );
					terrainShown = true;
				}
			}
			if (cover == COVERS_ALL) return shown;
		}
		ArrayList<Image> overFloor = new ArrayList<>( onFloor );
		overFloor.addAll( above );

		//카펫 층과 바닥 무늬는 지형 층 바로 위, 장식 층(장애물, 풀) 아래에 그려지므로 그 줄은 바닥 줄 바로 위에 온다
		int top = level.map[cell];
		int floor = level.floorAt( cell );
		boolean carpet = CarpetLayer.drawn( cell );
		boolean covered = carpet || !marks.isEmpty();
		boolean fixtureHidden = Level.fixture( top ) && !above.isEmpty() && CustomTilemap.coversFixture( x, y );
		boolean water = waterCell( top );
		if (fixtureHidden || !Level.onFloor( top ) && !water) {
			shown.addAll( coverLines( cell, floor, carpet, carpets, marks, -1, above ) );
			int lower = DungeonTerrainTilemap.wholeVisual( cell, fixtureHidden ? floor : top );
			if (!overFloor.isEmpty() && !DungeonTerrainTilemap.floorShows( cell, lower, -1, overFloor )) return shown;
			if (fixtureHidden) {
				shown.add( new Shown( DungeonTerrainTilemap.floorIcon( cell, floor, NO_IMAGES ), level.tileName( floor ), level.tileDesc( floor ) ) );
			} else if (ownGround( cell )) {
				shown.add( floorLine( cell, floor, NO_IMAGES ) );
			} else if (!terrainShown || covered) {
				shown.add( new Shown( terrainImage( cell, covered ? NO_IMAGES : onFloor ), level.cellName( cell ), level.cellDesc( cell ) ) );
			}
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
					TerrainFeaturesTilemap.terrainVisual( cell, top ), above ) );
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

	//바닥 바로 위에 깔린 것의 줄을 위에서부터: 바닥 무늬, 카펫. 위의 무늬, 장식 층 그림(feature), 덧그림(above)에 다 가려진 것은 뺀다.
	//줄마다 그림은 바닥부터 그 줄까지 겹친 것이다
	private static ArrayList<Shown> coverLines( int cell, int lower, boolean carpet, ArrayList<Image> carpets,
	                                            ArrayList<CustomTilemap> marks, int feature, ArrayList<Image> above ) {
		int x = cell % Dungeon.level.width();
		int y = cell / Dungeon.level.width();
		ArrayList<Shown> lines = new ArrayList<>();
		ArrayList<Image> over = new ArrayList<>( above );
		for (int i = 0; i < marks.size(); i++) {
			CustomTilemap mark = marks.get( i );
			Image image = markImage( mark, x, y );
			boolean visible = DungeonTerrainTilemap.showsThrough( one( image ), feature, over );
			over.add( image );
			if (!visible) continue;
			ArrayList<Image> drawn = new ArrayList<>( carpets );
			for (int j = marks.size() - 1; j >= i; j--) drawn.add( markImage( marks.get( j ), x, y ) );
			lines.add( new Shown( DungeonTerrainTilemap.floorIcon( cell, lower, drawn ),
					mark.name( x - mark.tileX, y - mark.tileY ), mark.desc( x - mark.tileX, y - mark.tileY ), true ) );
		}
		if (carpet && DungeonTerrainTilemap.showsThrough( carpets, feature, over )) {
			Carpet layer = Carpet.top( Dungeon.level, cell );
			lines.add( new Shown( DungeonTerrainTilemap.floorIcon( cell, lower, carpets ),
					layer.name( x - layer.tileX, y - layer.tileY ), layer.desc( x - layer.tileX, y - layer.tileY ), true ) );
		}
		return lines;
	}

	private static final ArrayList<Image> NO_IMAGES = new ArrayList<>();

	//덧그림 줄 그림에 겹칠 것: 카펫 층 전부와, 그 덧그림까지의 덧그림(밑에서부터)
	private static ArrayList<Image> drawnUpTo( ArrayList<Image> carpets, ArrayList<CustomTilemap> customs, int upTo, int x, int y ) {
		ArrayList<Image> drawn = new ArrayList<>( carpets );
		for (int i = customs.size() - 1; i >= upTo; i--) {
			CustomTilemap custom = customs.get( i );
			drawn.add( custom.image( x - custom.tileX, y - custom.tileY ) );
		}
		return drawn;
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
			return DungeonTerrainTilemap.floorShows( cell, shore, -1, carpets ) ? new int[]{ floor } : new int[0];
		}
		int lower = level.drawnBeneath( cell );
		if (lower == Level.NO_FLOOR) return new int[0];
		boolean floorShown = DungeonTerrainTilemap.floorShows( cell, DungeonTerrainTilemap.wholeVisual( cell, lower ),
				TerrainFeaturesTilemap.terrainVisual( cell, terrain ), carpets );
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
		Image ground = cellImage( cell );
		String key = imageKey( ground ) + "|" + imageKey( object ) + "|" + raise + "|" + object.flipHorizontal
				+ "|" + object.rm + "," + object.gm + "," + object.bm + "," + object.am
				+ "," + object.ra + "," + object.ga + "," + object.ba + "," + object.aa;
		Pixmap icon = onCellIcons.get( key );
		if (icon == null || !TextureCache.contains( icon )) {
			icon = composeOnCell( ground, object, raise );
			onCellIcons.put( key, icon );
		}
		return new Image( TextureCache.get( icon ) );
	}

	private static String imageKey( Image image ) {
		RectF f = image.frame();
		return image.texture + ":" + f.left + "," + f.top + "," + f.right + "," + f.bottom;
	}

	private static Pixmap composeOnCell( Image ground, Image object, float raise ) {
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
		RectF of = object.frame();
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

		int x0 = canvas.getWidth(), y0 = canvas.getHeight(), x1 = -1, y1 = -1;
		for (int y = 0; y < canvas.getHeight(); y++) {
			for (int x = 0; x < canvas.getWidth(); x++) {
				if ((canvas.getPixel( x, y ) & 0xFF) == 0) continue;
				x0 = Math.min( x0, x ); y0 = Math.min( y0, y );
				x1 = Math.max( x1, x ); y1 = Math.max( y1, y );
			}
		}
		if (x1 < 0) return canvas;
		Pixmap cropped = new Pixmap( x1 - x0 + 1, y1 - y0 + 1, Pixmap.Format.RGBA8888 );
		cropped.setBlending( Pixmap.Blending.None );
		cropped.drawPixmap( canvas, 0, 0, x0, y0, cropped.getWidth(), cropped.getHeight() );
		canvas.dispose();
		return cropped;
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

	private static String mergedDesc( int cell, ArrayList<Shown> shown ) {
		StringBuilder desc = new StringBuilder( shown.get( 0 ).desc );
		for (int i = 1; i < shown.size(); i++) {
			Shown s = shown.get( i );
			if (s.named) desc.append( section( s.name, s.desc ) );
		}
		desc.append( blobsText( cell ) );
		String text = desc.toString().trim();
		return text.isEmpty() ? Messages.get(WndInfoCell.class, "nothing") : text;
	}

	private static String section( String name, String desc ) {
		return "\n\n_" + Messages.titleCase( name ) + "_\n" + desc;
	}

	//칸에 깔린 가스와 불의 설명. 앞에 빈 줄이 붙어 있어 다른 설명 끝에 그대로 이어 붙인다
	public static String blobsText( int cell ) {
		StringBuilder text = new StringBuilder();
		for (Blob blob : Dungeon.level.blobs.values()) {
			if (shownOn( blob, cell ) && blob.tileDesc() != null) {
				text.append( section( blob.tileName(), blob.tileDesc() ) );
			}
		}
		return text.toString();
	}

	private static boolean shownOn( Blob blob, int cell ) {
		return (Dungeon.level.heroFOV[cell] || blob.alwaysVisible)
				&& blob.volume > 0 && blob.cur[cell] > 0;
	}

	//지형이 게임에서 어떻게 동작하는지 버프 아이콘처럼 보여 준다. 누르면 설명이 뜬다
	private static class Traits extends Component {

		private static final int SIZE = 16;
		//interfaces/terrain_traits.png의 칸 순서
		private static final int BURNS = 0, BREAKS = 1, HOLDS = 2, WATER = 3, EXPLODES = 4, SPREADS_FIRE = 5, GAS = 6, LAVA = 7, SPILLS_WATER = 8;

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
			if (level.flamable[cell])    add( BURNS, "burns", level.burnNote( terrain ) );
			//폭발은 부서지는 장애물이 아니어도 타는 지형(풀, 책장, 문, 나무 장애물)을 태워 없앤다
			boolean breakable = level.breakable( cell );
			if (breakable || level.flamable[cell]) add( BREAKS, "breaks", level.breakNote( terrain ) );
			if (breakable) {
				int effects = level.breakEffects( terrain );
				if ((effects & Level.BREAK_EXPLODES) != 0) add( EXPLODES, "explodes", null );
				if ((effects & Level.BREAK_FIRE) != 0)     add( SPREADS_FIRE, "spreads_fire", null );
				if ((effects & Level.BREAK_GAS) != 0)      add( GAS, "gas", null );
				if ((effects & Level.BREAK_LAVA) != 0)     add( LAVA, "lava", null );
				if ((effects & Level.BREAK_WATER) != 0)    add( SPILLS_WATER, "spills_water", null );
			}
			//우물은 길찾기가 피해 가는 칸이라 passable이 아니지만 직접 올라서는 땅이다. 열린 문은 땅이 아니라 뺀다
			boolean ground = (floorLike || terrain == Terrain.WELL) && terrain != Terrain.OPEN_DOOR;
			if (ground && !BreachBomb.collapses( cell )) add( HOLDS, "holds", null );
			if (level.quenchesFire( cell )) add( WATER, "water", null );
		}

		private void add( int buffIcon, String key, String note ) {
			String title = Messages.get( WndInfoCell.class, "trait_" + key );
			String desc = Messages.get( WndInfoCell.class, "trait_" + key + "_desc" ) + (note == null ? "" : "\n\n" + note);
			IconButton b = new IconButton( traitIcon( buffIcon ) ) {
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

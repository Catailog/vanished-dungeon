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

package dev.catailog.vanisheddungeon.ui.changelist;

import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.EffectIcon;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.WndLegacy;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Reflection;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

//판마다 바뀐 것. 홈페이지에서 받아 기기에 저장해 두고, 받지 못할 때는 저장해 둔 것을 쓴다
public class ChangeLog {

	private static final String ONLINE = "https://vanished-dungeon.catailog.dev/changes.json";
	private static final int TIMEOUT_MS = 10000;

	private static final String CHANGES_FILE = "changes.dat";
	private static final String TEXT = "text";

	public enum Kind {
		BUFF( CharSprite.POSITIVE, Icons.TALENT ),
		NERF( CharSprite.NEGATIVE, Icons.WARNING ),
		TWEAK( Window.TITLE_COLOR, Icons.INFO ),
		NEW( CharSprite.ENERGY, Icons.PLUS ),
		FIX( CharSprite.WARNING, Icons.BUG );

		public final int color;
		//내역의 아이콘 이름을 이 판이 모를 때 대신 쓰는 아이콘
		public final Icons icon;

		Kind( int color, Icons icon ){
			this.color = color;
			this.icon = icon;
		}

		//줄 제목 앞에 붙는 갈래 이름. 내역 파일의 제목에는 적지 않는다
		public String tag(){
			return Messages.get( ChangeLog.class, name().toLowerCase( Locale.ENGLISH ) );
		}

		private static Kind named( String name ){
			for (Kind k : values()){
				if (k.name().equalsIgnoreCase( name )) return k;
			}
			return TWEAK;
		}
	}

	public static class Change {

		public final Kind kind;
		private final JsonValue data;

		private Change( JsonValue data ){
			this.kind = Kind.named( data.getString( "kind", "" ) );
			this.data = data;
		}

		public Image icon(){
			Image image;
			try {
				image = image( data.get( "icon" ) );
			} catch (Exception e) {
				image = null;
			}
			if (image == null) image = Icons.get( kind.icon );
			String effect = data.getString( "fx", null );
			return effect != null ? IconEffects.decorate( image, effect ) : image;
		}

		//줄을 눌러 뜨는 창의 제목 아이콘. 목록 단추는 16x16 한 칸만 보이므로, 두 칸 높이 물건은 내역의 window에
		//위 칸부터 칸마다 겹쳐 그릴 그림들을 적어 창에서는 전체를 그린다
		public Image windowIcon(){
			JsonValue window = data.get( "window" );
			if (window != null){
				try {
					Image image = stackedCells( window );
					if (image != null) return image;
				} catch (Exception e) {
					//그림을 못 찾으면 목록과 같은 아이콘을 쓴다
				}
			}
			return icon();
		}

		public String title(){
			return text( "title" );
		}

		public String desc(){
			return text( "desc" );
		}

		//숨겨진 보스에 관한 줄이 가리키는 보스. 이름은 actors.mobs 아래의 클래스 이름이고, 모르는 이름은 건너뛴다
		public List<Class<? extends Mob>> spoiler(){
			List<Class<? extends Mob>> bosses = new ArrayList<>();
			JsonValue list = data.get( "spoiler" );
			if (list == null) return bosses;
			String pack = Mob.class.getName().substring( 0, Mob.class.getName().lastIndexOf( '.' ) + 1 );
			for (JsonValue name : list){
				try {
					Class<?> cls = Reflection.forNameUnhandled( pack + name.asString() );
					if (Mob.class.isAssignableFrom( cls )) bosses.add( cls.asSubclass( Mob.class ) );
				} catch (Exception e) {
					//홈페이지 파일이 이 판에 없는 보스를 가리키면 그 보스만 빼고 보여 준다
				}
			}
			return bosses;
		}

		private String text( String field ){
			JsonValue lang = data.get( Messages.lang().code() );
			if (lang == null || !lang.has( field )) lang = data.get( "en" );
			return lang == null ? "" : lang.getString( field, "" );
		}
	}

	public static class Version {

		public final String name;
		public final int code;
		public final String date;
		public final List<Change> changes;

		private Version( String name, int code, String date, List<Change> changes ){
			this.name = name;
			this.code = code;
			this.date = date;
			this.changes = Collections.unmodifiableList( changes );
		}
	}

	private static List<Version> versions;
	//versions를 읽어 낸 글. 저장해 둔 것이 없으면 빈 글
	private static String text;
	private static boolean fetched = false;

	//오래된 판부터. code는 그 판의 버전 코드. 받은 적이 없으면 비어 있고, 새로 받으면 다른 목록으로 바뀐다
	public static List<Version> versions(){
		if (versions == null) load();
		return versions;
	}

	private static void load(){
		versions = Collections.emptyList();
		text = "";
		if (!FileUtils.fileExists( CHANGES_FILE )) return;
		try {
			String stored = FileUtils.bundleFromFile( CHANGES_FILE ).getString( TEXT );
			versions = read( stored );
			text = stored;
		} catch (Exception e) {
			//깨진 파일은 없는 것으로 치고, 다음에 받은 것으로 덮어쓴다
		}
	}

	//읽을 수 있는 내역이면 지금 것과 통째로 바꾸고 저장한다. 홈페이지에서 지운 줄과 판도 함께 사라진다
	static boolean receive( String received ){
		List<Version> online;
		try {
			online = read( received );
		} catch (Exception e) {
			return false;
		}
		if (online.isEmpty()) return false;

		versions();
		if (received.equals( text )) return true;
		versions = online;
		text = received;

		Bundle bundle = new Bundle();
		bundle.put( TEXT, received );
		try {
			FileUtils.bundleToFile( CHANGES_FILE, bundle );
		} catch (IOException e) {
			Game.reportException( e );
		}
		return true;
	}

	private static List<Version> read( String json ){
		List<Version> result = new ArrayList<>();
		for (JsonValue v : new JsonReader().parse( json ).get( "versions" )){
			List<Change> changes = new ArrayList<>();
			JsonValue list = v.get( "changes" );
			if (list != null){
				for (JsonValue c : list) changes.add( new Change( c ) );
			}
			result.add( new Version( v.getString( "name" ), v.getInt( "code" ), v.getString( "date", "" ), changes ) );
		}
		result.sort( Comparator.comparingInt( v -> v.code ) );
		return Collections.unmodifiableList( result );
	}

	//done(읽을 수 있는 내역을 받았는지)은 화면을 그리는 스레드에서 불린다. 한 번 받으면 게임을 끌 때까지 다시 받지 않는다
	public static void fetch( Consumer<Boolean> done ){
		if (fetched){
			done.accept( true );
			return;
		}

		Net.HttpRequest get = new Net.HttpRequest( Net.HttpMethods.GET );
		get.setUrl( ONLINE );
		get.setTimeOut( TIMEOUT_MS );

		Gdx.net.sendHttpRequest( get, new Net.HttpResponseListener() {
			@Override
			public void handleHttpResponse( Net.HttpResponse response ) {
				String received = null;
				try {
					if (response.getStatus().getStatusCode() == 200){
						received = response.getResultAsString();
					}
				} catch (Exception e) {
					received = null;
				}
				finish( received, done );
			}

			@Override
			public void failed( Throwable t ) {
				finish( null, done );
			}

			@Override
			public void cancelled() {
				finish( null, done );
			}
		});
	}

	private static void finish( String received, Consumer<Boolean> done ){
		Game.runOnRenderThread( () -> {
			boolean ok = received != null && receive( received );
			if (ok) fetched = true;
			done.accept( ok );
		});
	}

	private static final int TILE = DungeonTilemap.SIZE;

	private static final HashMap<String, Pixmap> stackedCells = new HashMap<>();

	//홈페이지의 내역은 이 판에 없는 시트나, 이 판보다 나중에 늘어난 시트의 칸을 가리킬 수 있다
	private static boolean hasCell( String sheet, int col, int row ){
		if (sheet.isEmpty() || !Gdx.files.internal( sheet ).exists()) return false;
		SmartTexture texture = TextureCache.get( sheet );
		return col >= 0 && row >= 0 && (col + 1) * TILE <= texture.width && (row + 1) * TILE <= texture.height;
	}

	//적힌 칸이 없거나 이 판에 없는 칸이 하나라도 있으면 null
	private static Image stackedCells( JsonValue rows ){
		if (rows.size == 0) return null;
		for (JsonValue row : rows){
			for (JsonValue layer : row){
				if (!hasCell( layer.getString( "name", "" ), layer.getInt( "col" ), layer.getInt( "row" ) )) return null;
			}
		}
		String key = rows.toJson( JsonWriter.OutputType.minimal );
		Pixmap stacked = stackedCells.get( key );
		if (stacked == null || !TextureCache.contains( stacked )){
			stacked = new Pixmap( TILE, rows.size * TILE, Pixmap.Format.RGBA8888 );
			int r = 0;
			for (JsonValue row : rows){
				for (JsonValue layer : row){
					Pixmap src = TextureCache.get( layer.getString( "name" ) ).bitmap;
					stacked.drawPixmap( src, 0, r * TILE, layer.getInt( "col" ) * TILE, layer.getInt( "row" ) * TILE, TILE, TILE );
				}
				r++;
			}
			stackedCells.put( key, stacked );
		}
		Image image = new Image( TextureCache.get( stacked ) );
		CharSprite.cropToDrawn( image );
		return image;
	}

	//던전의 물처럼 물 그림이 위로 천천히 흐르는 한 칸. 빠르기는 GameScene의 물과 같다
	private static class FlowingWater extends SkinnedBlock {

		private static final float FLOW = 5f;

		FlowingWater( String texture ){
			super( TILE, TILE, texture );
			autoAdjust = true;
		}

		@Override
		public void update() {
			super.update();
			offset( 0, -FLOW * Game.elapsed );
		}
	}

	//아이콘 종류와 이름으로 그림을 만든다. 모르는 종류나 이름이면 null
	private static Image image( JsonValue icon ) throws Exception {
		if (icon == null) return null;
		String name = icon.getString( "name", "" );
		switch (icon.getString( "type", "" ).toLowerCase( Locale.ENGLISH )){
			case "item":
				return new ItemSprite( ItemSpriteSheet.class.getField( name ).getInt( null ) );
			case "mob":
				String pack = CharSprite.class.getName().substring( 0, CharSprite.class.getName().lastIndexOf( '.' ) + 1 );
				Class<?> cls = Reflection.forNameUnhandled( pack + name );
				if (!CharSprite.class.isAssignableFrom( cls )) return null;
				return ((CharSprite) Reflection.newInstanceUnhandled( cls )).smallIcon();
			case "hero":
				return HeroSprite.idleIcon( HeroClass.valueOf( name ), HeroSprite.DEFAULT_TIER );
			case "icon":
				return Icons.get( Icons.valueOf( name ) );
			case "note":
				return WndLegacy.hintIcon();
			case "tile":
				int col = icon.getInt( "col", 0 ), row = icon.getInt( "row", 0 );
				if (!hasCell( name, col, row )) return null;
				Image tile = new Image( name, col * TILE, row * TILE, TILE, TILE );
				CharSprite.cropToDrawn( tile );
				return tile;
			case "effect":
				return new EffectIcon( EffectIcon.Style.valueOf( name.toUpperCase( Locale.ENGLISH ) ) );
			case "cells":
				return stackedCells( icon.get( "cells" ) );
			case "water":
				if (!Gdx.files.internal( name ).exists()) return null;
				return new FlowingWater( name );
			default:
				return null;
		}
	}

	//드롭다운과 판 머리줄에 보이는 판 이름. 타이틀 화면 오른쪽 아래의 버전 이름과 같은 꼴
	public static String label( Version v ){
		return v.name;
	}

	//한 번에 보여 주는 두 판의 순번 차이 한도. 판이 많아도 목록을 한꺼번에 만들어 느려지지 않게 한다
	public static final int MAX_SPAN = 10;

	//두 판의 순번(오래된 판이 0)이 한도보다 멀면 방금 고르지 않은 쪽을 한도만큼 떨어진 자리로 옮긴 짝, 아니면 null.
	//왼쪽이 더 새 판인 잘못 고른 짝은 보여 줄 판이 없으니 옮기지 않는다
	public static int[] clampSpan( int since, int until, boolean movedSince ){
		if (until - since <= MAX_SPAN) return null;
		return movedSince ? new int[]{ since, since + MAX_SPAN } : new int[]{ until - MAX_SPAN, until };
	}

	//왼쪽에 처음 놓을 판의 순번. 기준 판은 마지막으로 본 새 소식의 판, 본 적이 없으면 깔린 판
	public static int defaultSince( List<Version> versions, int baseCode ){
		return defaultSince( codes( versions ), baseCode );
	}

	//기준 판 뒤로 나온 판이 한도보다 많아 왼쪽을 한도까지 당겨 놓았으면 그 판 수, 아니면 0
	public static int skipped( List<Version> versions, int baseCode ){
		return skipped( codes( versions ), baseCode );
	}

	static int skipped( int[] codes, int baseCode ){
		int unclamped = unclampedSince( codes, baseCode );
		return unclamped < defaultSince( codes, baseCode ) ? codes.length - 1 - unclamped : 0;
	}

	public static int unclampedSince( List<Version> versions, int baseCode ){
		return unclampedSince( codes( versions ), baseCode );
	}

	private static int[] codes( List<Version> versions ){
		int[] codes = new int[versions.size()];
		for (int i = 0; i < codes.length; i++) codes[i] = versions.get( i ).code;
		return codes;
	}

	//가장 새 판의 바로 앞 판과 기준 판 가운데 더 옛 판. 기준 판이 오래됐으면 그 뒤로 나온 판이 다 보인다
	static int unclampedSince( int[] codes, int baseCode ){
		int since = Math.max( 0, codes.length - 2 );
		while (since > 0 && codes[since] > baseCode) since--;
		return since;
	}

	static int defaultSince( int[] codes, int baseCode ){
		return Math.max( unclampedSince( codes, baseCode ), codes.length - 1 - MAX_SPAN );
	}
}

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

package dev.catailog.vanisheddungeon.scenes;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.LevelView;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import com.watabou.gltextures.TextureCache;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

//부적으로 탈출할 때 이번 판이 지나온 던전을 가장 깊은 곳부터 한 화면씩 빠르게 거슬러 오른다.
//가장 얕은 던전까지 지나 화면이 어두워지면 지상 장면으로 넘어간다
public class EscapeClimbScene extends PixelScene {

	private static final float FADE_IN = 0.3f;
	private static final float HOLD = 0.35f;
	private static final float CLIMB = 2.6f;
	private static final float DARK = 0.3f;

	//던전마다 거슬러 오르는 시간의 비율. 위로 갈수록 빨라진다
	private static final float ACCELERATION = 0.3f;
	//던전 한가운데를 지날 때 잠깐 느려지는 정도. 0이면 고른 속도, 1이면 매번 멈췄다 간다
	private static final float LINGER = 0.55f;
	//지도가 화면 띠보다 이만큼 느리게 흘러 깊이감이 난다
	private static final float PARALLAX = 0.35f;

	private static final int REGION_FLOORS = 5;
	//마지막 지역은 요그 층 아래 부적 층까지 함께 센다
	private static final int LAST_REGION_FIRST = 21;

	{
		inGameScene = true;
	}

	private static class Stop {
		final DungeonArea dungeon;
		final Level level;
		final int depth;
		final int first, last;

		Stop( DungeonArea dungeon, Level level, int depth, int first, int last ) {
			this.dungeon = dungeon;
			this.level = level;
			this.depth = depth;
			this.first = first;
			this.last = last;
		}
	}

	//이번 판이 지나온 던전을 얕은 곳부터. 지역마다 가장 깊이 내려간 일반 층을 저장된 그대로 읽어,
	//그 층을 지은 클래스로 어느 던전이었는지 정한다
	private static ArrayList<Stop> route() {
		ArrayList<Stop> stops = new ArrayList<>();
		int deepest = Statistics.deepestFloor;
		for (int first = 1; first <= deepest && first <= LAST_REGION_FIRST; first += REGION_FLOORS) {
			int last = first == LAST_REGION_FIRST ? deepest : Math.min( first + REGION_FLOORS - 1, deepest );
			//보스 층은 던전 지도가 아니라서 그 앞 층까지만 본다
			for (int depth = Math.min( last, first + REGION_FLOORS - 2 ); depth >= first; depth--) {
				Level level = visitedLevel( depth );
				DungeonArea dungeon = DungeonArea.of( level );
				if (dungeon != null) {
					stops.add( new Stop( dungeon, level, depth, first, last ) );
					break;
				}
			}
		}
		return stops;
	}

	private static Level visitedLevel( int depth ) {
		if (Dungeon.depth == depth && Dungeon.branch == 0) return Dungeon.level;
		if (!Dungeon.levelHasBeenGenerated( depth, 0 )) return null;

		//층을 되살리는 코드가 지금 깊이와 지도 크기를 읽고 바꾸므로 그동안만 그 층의 것으로 둔다
		int outerDepth = Dungeon.depth;
		int outerBranch = Dungeon.branch;
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		try {
			return Dungeon.readLevel( GamesInProgress.curSlot, depth, 0 );
		} catch (IOException | RuntimeException e) {
			VanishedDungeon.reportException( e );
			return null;
		} finally {
			Dungeon.depth = outerDepth;
			Dungeon.branch = outerBranch;
			if (Dungeon.level != null) PathFinder.setMapSize( Dungeon.level.width(), Dungeon.level.height() );
		}
	}

	private class Band {
		final LevelView view;
		final Camera camera;
		final float scrollX;
		final float baseY, minY, maxY;
		final RenderedTextBlock title, titleShadow, floors, floorsShadow;

		Band( Stop stop, int zoom ) {
			Level level = stop.level;
			//층의 지형 연출은 영웅 시야 안에서만 움직이므로 지도 전체를 보이는 칸으로 둔다
			Arrays.fill( level.heroFOV, true );

			int w = (int) Math.ceil( Game.width / (float) zoom );
			int h = (int) Math.ceil( Game.height / (float) zoom );
			camera = new Camera( (Game.width - w * zoom) / 2, 0, w, h, zoom );
			view = new LevelView( level, stop.depth, Dungeon.seedForDepth( stop.depth, 0 ), Extras.dungeonEffects(), camera );

			//올라가는 계단을 화면 가운데에 둔다. 맨 바깥 한 줄은 방 바깥의 검은 띠라 그 안쪽만 담는다
			int s = DungeonTilemap.SIZE;
			int entrance = level.entrance();
			float cx = (entrance % level.width() + 0.5f) * s;
			float cy = (entrance / level.width() + 0.5f) * s;
			scrollX = clamp( cx - w / 2f, s, (level.width() - 1) * s - w );
			minY = s;
			maxY = (level.height() - 1) * s - h;
			baseY = clamp( cy - h / 2f, minY, maxY );

			title = text( stop.dungeon.title(), 12 );
			titleShadow = shadow( stop.dungeon.title(), 12 );
			String range = stop.first == stop.last
					? Messages.get( EscapeClimbScene.class, "floor", stop.first )
					: Messages.get( EscapeClimbScene.class, "floors", stop.first, stop.last );
			floors = text( range, 7 );
			floorsShadow = shadow( range, 7 );
		}

		private RenderedTextBlock text( String text, int size ) {
			return renderTextBlock( text, size );
		}

		private RenderedTextBlock shadow( String text, int size ) {
			RenderedTextBlock block = renderTextBlock( text, size );
			block.hardlight( 0x000000 );
			return block;
		}

		//top: 이 띠 윗변의 화면 픽셀 위치
		void place( float top ) {
			float screenH = Game.height;
			view.visible = top < screenH && top + screenH > 0;
			camera.y = Math.round( top );
			float y = clamp( baseY + PARALLAX * top / camera.zoom, minY, maxY );
			//화면 픽셀 단위로 맞춰야 움직이는 동안 타일 경계가 떨리지 않는다
			camera.scroll.set( Math.round( scrollX * camera.zoom ) / camera.zoom, Math.round( y * camera.zoom ) / camera.zoom );

			float closeness = 1f - Math.min( 1f, Math.abs( top ) / screenH );
			view.brightness( 0.55f + 0.45f * closeness );

			float textAlpha = GameMath.gate( 0f, 1f - Math.abs( top ) / (0.6f * screenH), 1f );
			textAlpha *= textAlpha;
			float zoom = Camera.main.zoom;
			float gap = 2;
			float blockH = title.height() + gap + floors.height();
			float ty = (top + screenH / 2f) / zoom - blockH / 2f;
			float uiW = Camera.main.width;
			title.setPos( align( (uiW - title.width()) / 2f ), align( ty ) );
			floors.setPos( align( (uiW - floors.width()) / 2f ), align( ty + title.height() + gap ) );
			titleShadow.setPos( title.left() + 1, title.top() + 1 );
			floorsShadow.setPos( floors.left() + 1, floors.top() + 1 );
			for (RenderedTextBlock block : new RenderedTextBlock[]{ title, titleShadow, floors, floorsShadow }) {
				block.visible = textAlpha > 0;
				block.alpha( textAlpha );
			}
		}
	}

	private static float clamp( float value, float min, float max ) {
		return max < min ? (min + max) / 2f : GameMath.gate( min, value, max );
	}

	private final ArrayList<Band> bands = new ArrayList<>();
	private final ArrayList<Image> seams = new ArrayList<>();
	private final ArrayList<ColorBlock> streaks = new ArrayList<>();
	private Group streakLayer;
	private ColorBlock black, fadeIn;

	private float time;
	//이때부터 화면이 검어진다. 누르면 앞당겨진다
	private float darkAt = HOLD + CLIMB;
	private float lastPosition;
	private float streakDebt;
	private boolean done;

	private static final float SEAM_HEIGHT = 0.22f;

	@Override
	public void create() {
		super.create();

		int zoom = Math.round( Camera.main.zoom );
		float uiW = Camera.main.width;
		float uiH = Camera.main.height;

		add( new ColorBlock( uiW, uiH, 0xFF000000 ) );

		//가장 깊은 던전이 맨 아래, 0번이다
		ArrayList<Stop> stops = route();
		for (int i = stops.size() - 1; i >= 0; i--) {
			bands.add( new Band( stops.get( i ), zoom ) );
		}
		for (Band band : bands) add( band.view );

		//던전 사이, 그리고 가장 얕은 던전 위의 어두운 바위층
		for (int i = 0; i < bands.size(); i++) {
			Image seam = verticalGradient( uiW, uiH * SEAM_HEIGHT, 0x00000000, 0xB0000000, 0xFF000000, 0xFF000000, 0xB0000000, 0x00000000 );
			seams.add( seam );
			add( seam );
		}

		streakLayer = new Group();
		add( streakLayer );

		for (Band band : bands) {
			add( band.titleShadow );
			add( band.floorsShadow );
			add( band.title );
			add( band.floors );
		}

		black = new ColorBlock( uiW, uiH, 0xFF000000 );
		black.alpha( 0 );
		add( black );
		fadeIn = new ColorBlock( uiW, uiH, 0xFF000000 );
		add( fadeIn );

		PointerArea skip = new PointerArea( 0, 0, uiW, uiH ) {
			@Override
			protected void onClick( PointerEvent event ) {
				skip();
			}
		};
		add( skip );

		place( 0 );
	}

	//위에서 아래로 colors 순서대로 칠한 띠
	private static Image verticalGradient( float width, float height, int... colors ) {
		Image image = new Image( TextureCache.createGradient( colors ) );
		image.angle = 90;
		image.origin.set( 0, 0 );
		image.scale.set( height / colors.length, width );
		return image;
	}

	private float climbWeight( int step ) {
		return 1f / (1f + ACCELERATION * step);
	}

	//0이면 가장 깊은 던전이 화면을 채우고, 한 칸 오를 때마다 1씩 는다. 던전 수와 같아지면 가장 얕은 던전도 화면 아래로 빠진다
	private float position( float t ) {
		int steps = bands.size();
		if (t <= HOLD || steps == 0) return t <= HOLD ? 0 : steps;
		t -= HOLD;
		float total = 0;
		for (int k = 0; k < steps; k++) total += climbWeight( k );
		for (int k = 0; k < steps; k++) {
			float d = CLIMB * climbWeight( k ) / total;
			if (t < d) {
				float u = t / d;
				return k + (1f - LINGER) * u + LINGER * u * u * (3 - 2 * u);
			}
			t -= d;
		}
		return steps;
	}

	private void place( float p ) {
		float screenH = Game.height;
		float zoom = Camera.main.zoom;
		float uiW = Camera.main.width;
		float uiH = Camera.main.height;

		for (int i = 0; i < bands.size(); i++) {
			bands.get( i ).place( (p - i) * screenH );
		}
		for (int i = 0; i < seams.size(); i++) {
			Image seam = seams.get( i );
			float boundary = (p - i) * screenH / zoom;
			seam.x = uiW;
			seam.y = boundary - uiH * SEAM_HEIGHT / 2f;
			seam.visible = seam.y < uiH && seam.y + uiH * SEAM_HEIGHT > 0;
		}
	}

	private void streaks( float speed ) {
		float zoom = Camera.main.zoom;
		float uiW = Camera.main.width;
		float uiH = Camera.main.height;
		float uiSpeed = speed / zoom;

		streakDebt += uiSpeed * Game.elapsed * 0.08f;
		while (streakDebt >= 1f) {
			streakDebt -= 1f;
			ColorBlock streak = new ColorBlock( 1, Random.Float( 4, 10 ) + uiSpeed * 0.02f, 0xFFFFFFFF );
			streak.x = Random.Int( (int) uiW );
			streak.y = Random.Float( -streak.height(), uiH );
			streak.alpha( Random.Float( 0.12f, 0.3f ) );
			streak.speed.y = uiSpeed * Random.Float( 0.7f, 1.4f );
			streaks.add( streak );
			streakLayer.add( streak );
		}
		for (int i = streaks.size() - 1; i >= 0; i--) {
			ColorBlock streak = streaks.get( i );
			if (streak.y > uiH) {
				streaks.remove( i );
				streak.killAndErase();
				streak.destroy();
			}
		}
	}

	@Override
	public void update() {
		super.update();
		if (done) return;

		time += Game.elapsed;
		float p = position( time );
		float speed = Game.elapsed > 0 ? (p - lastPosition) * Game.height / Game.elapsed : 0;
		lastPosition = p;
		place( p );
		streaks( speed );

		fadeIn.alpha( GameMath.gate( 0f, 1f - time / FADE_IN, 1f ) );
		float dark = (time - darkAt) / DARK;
		black.alpha( GameMath.gate( 0f, dark, 1f ) );
		if (dark >= 1f) {
			done = true;
			EscapeSequence.climbDone();
		}
	}

	private void skip() {
		darkAt = Math.min( darkAt, time );
	}

	@Override
	protected void onBackPressed() {
		skip();
	}
}

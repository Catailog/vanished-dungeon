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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.function.Supplier;

//이 사각형 안에 층 하나를 게임의 타일맵으로 그리고, 사각형보다 넓으면 천천히 왕복해 훑는다.
//지도는 자기 카메라에 그리므로 그 카메라를 이 사각형이 놓인 카메라 안의 화면 자리에 매번 맞춘다
public class LevelPan extends Component {

	private final Supplier<Level> source;
	private Level level;
	private boolean sourced;
	private final int depth;
	private final long varianceSeed;
	private final boolean effects;
	private final float mapPixelsPerUiPixel;
	private final float panSpeed;

	private LevelView map;
	private float minX, rangeX, minY, rangeY;
	private float periodX, periodY;
	private float time;

	//mapPixelsPerUiPixel: 화면 한 픽셀에 지도 몇 픽셀쯤 담을지. 지도 픽셀이 화면 픽셀의 정수배가 되게 반올림한다.
	//panSpeed: 지도 픽셀 기준 초당 움직임
	public LevelPan( Level level, int depth, long varianceSeed, boolean effects, float mapPixelsPerUiPixel, float panSpeed ) {
		this( () -> level, depth, varianceSeed, effects, mapPixelsPerUiPixel, panSpeed );
	}

	//층을 짓는 동안에도 Dungeon.level을 바꾸므로, 지도를 그릴 때처럼 판의 턴 스레드가 쉬는 때에 짓는다
	protected LevelPan( Supplier<Level> source, int depth, long varianceSeed, boolean effects, float mapPixelsPerUiPixel, float panSpeed ) {
		super();
		this.source = source;
		this.depth = depth;
		this.varianceSeed = varianceSeed;
		this.effects = effects;
		this.mapPixelsPerUiPixel = mapPixelsPerUiPixel;
		this.panSpeed = panSpeed;
	}

	//카메라 배율은 놓인 카메라를 알아야 정해지므로 처음 움직일 때 짓는다
	private void build() {
		Camera outer = camera();
		int zoom = Math.max( 1, Math.round( outer.zoom / mapPixelsPerUiPixel ) );
		Camera view = new Camera( 0, 0,
				(int) Math.ceil( width * outer.zoom / zoom ), (int) Math.ceil( height * outer.zoom / zoom ), zoom );
		map = new LevelView( level, depth, varianceSeed, effects, view );
		add( map );

		//맨 바깥 한 줄은 방 바깥의 검은 띠라 그 안쪽만 훑는다
		int s = DungeonTilemap.SIZE;
		minX = s;
		minY = s;
		rangeX = panSpeed > 0 ? Math.max( 0, (level.width() - 2) * s - view.width ) : 0;
		rangeY = panSpeed > 0 ? Math.max( 0, (level.height() - 2) * s - view.height ) : 0;
		//가로와 세로 왕복 주기를 다르게 해서 같은 길을 되풀이하지 않게 한다
		periodX = rangeX > 0 ? Math.max( 20f, 2 * rangeX / panSpeed ) : 20f;
		periodY = rangeY > 0 ? Math.max( 15f, 2 * rangeY / panSpeed ) : 15f;
		time = Random.Float( periodX * periodY );
		pan();
		place();
		built( map );
	}

	//지도를 지은 직후. 지도 위에 더 그릴 것은 map에 넣으면 지도 카메라에 함께 그려진다
	protected void built( LevelView map ) {}

	private void pan() {
		Camera view = map.camera;
		float x = minX + rangeX * (0.5f - 0.5f * (float) Math.cos( 2 * Math.PI * time / periodX ));
		float y = minY + rangeY * (0.5f - 0.5f * (float) Math.cos( 2 * Math.PI * time / periodY ));
		//화면 픽셀 단위로 맞춰야 움직이는 동안 타일 경계가 떨리지 않는다
		view.scroll.set( Math.round( x * view.zoom ) / view.zoom, Math.round( y * view.zoom ) / view.zoom );
	}

	private void place() {
		Camera outer = camera();
		map.camera.x = (int) (outer.x + (x - outer.scroll.x) * outer.zoom);
		map.camera.y = (int) (outer.y + (y - outer.scroll.y) * outer.zoom);
	}

	@Override
	public void update() {
		if (map == null && width > 0 && height > 0 && camera() != null && Actor.tryHoldTurns()) {
			try {
				if (!sourced) {
					sourced = true;
					level = source.get();
				}
				if (level != null) build();
			} finally {
				Actor.releaseTurns();
			}
		}
		if (map != null) {
			time += Game.elapsed;
			pan();
			place();
		}
		super.update();
	}

	@Override
	public void draw() {
		if (map != null) place();
		super.draw();
	}

	public void brightness( float value ) {
		if (map != null) map.brightness( value );
	}
}

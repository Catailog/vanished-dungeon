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

import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.TitleDungeonMap;
import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

//타이틀 화면 뒤에 던전 한 곳을 게임의 타일맵과 지형 연출 그대로 그리고 천천히 훑는다
public class TitleDungeonBackground extends Group {

	private static final float DIM = 0.45f;
	//지도 픽셀 기준 초당 움직임
	private static final float PAN_SPEED = 4f;

	private final Camera view;
	private final LevelView map;

	private float minX, rangeX, minY, rangeY;
	private float periodX, periodY;
	private float time;

	//타이틀 화면은 설정 창을 닫을 때마다 새로 만들어지므로 지도와 훑던 자리를 앱이 켜져 있는 동안 이어 간다.
	//앱을 새로 켜거나 던전을 바꿨을 때만 새로 짓는다
	private static DungeonArea lastDungeon;
	private static Level lastLevel;
	private static long lastVarianceSeed;
	private static float lastTime;
	private static float lastWaterOfs;

	//지도를 지을 수 없으면 null
	public static TitleDungeonBackground create( DungeonArea dungeon, int width, int height ) {
		boolean resume = dungeon == lastDungeon;
		if (!resume) {
			//꾸미기라 시드 없이 짓는다
			Level level = TitleDungeonMap.create( dungeon.levelClass, dungeon.depth );
			if (level == null) return null;
			lastDungeon = dungeon;
			lastLevel = level;
			lastVarianceSeed = Random.Long();
		}
		return new TitleDungeonBackground( dungeon, lastLevel, resume, width, height );
	}

	private TitleDungeonBackground( DungeonArea dungeon, Level level, boolean resume, int width, int height ) {
		//맨 바깥 한 줄은 방 바깥의 검은 띠라 그 안쪽만 화면에 담는다
		int s = DungeonTilemap.SIZE;
		float areaX = s, areaY = s;
		float areaW = (level.width() - 2) * s;
		float areaH = (level.height() - 2) * s;

		//화면 픽셀이 지도 픽셀의 정수배가 되게 하고, 게임에서 보는 것보다 작게 그리지 않는다
		int zoom = (int) Math.max( Math.round( Camera.main.zoom ),
				Math.max( Math.ceil( Game.width / areaW ), Math.ceil( Game.height / areaH ) ) );
		view = Camera.createFullscreen( zoom );

		map = new LevelView( level, dungeon.depth, lastVarianceSeed, Purchases.cosmeticEffects(), view );
		add( map );

		minX = areaX;
		rangeX = Math.max( 0, areaW - view.width );
		minY = areaY;
		rangeY = Math.max( 0, areaH - view.height );
		//가로와 세로 왕복 주기를 다르게 해서 같은 길을 되풀이하지 않게 한다
		periodX = Math.max( 30f, 2 * rangeX / PAN_SPEED );
		periodY = Math.max( 23f, 2 * rangeY / PAN_SPEED );
		if (!resume) {
			lastTime = Random.Float( periodX * periodY );
			lastWaterOfs = 0;
		}
		time = lastTime;
		map.waterOffset( lastWaterOfs );
		pan();

		ColorBlock dim = new ColorBlock( width, height, 0xFF000000 );
		dim.am = DIM;
		add( dim );

		Image darkness = new Image( TextureCache.createGradient( 0x00000000, 0x22000000, 0x44000000, 0x88000000 ) );
		darkness.angle = 90;
		darkness.x = width;
		darkness.scale.x = height / 4f;
		darkness.scale.y = width;
		add( darkness );
	}

	private void pan() {
		float x = minX + rangeX * (0.5f - 0.5f * (float) Math.cos( 2 * Math.PI * time / periodX ));
		float y = minY + rangeY * (0.5f - 0.5f * (float) Math.cos( 2 * Math.PI * time / periodY ));
		//화면 픽셀 단위로 맞춰야 움직이는 동안 타일 경계가 떨리지 않는다
		view.scroll.set( Math.round( x * view.zoom ) / view.zoom, Math.round( y * view.zoom ) / view.zoom );
	}

	@Override
	public void update() {
		time += Game.elapsed;
		pan();
		super.update();
		lastTime = time;
		lastWaterOfs = map.waterOffset();
	}
}

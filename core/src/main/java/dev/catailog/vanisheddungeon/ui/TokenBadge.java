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

import dev.catailog.vanisheddungeon.levels.CavesLevel;
import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.utils.Random;

//훈장의 움직이는 아이콘. interfaces/supporter_badges.png는 줄이 훈장 번호, 칸이 프레임인 16x16 그림이다.
//별빛 훈장 위에는 동굴 광맥과 같은 반짝임 입자를 띄우고, 오색 훈장은 칠보 창을 두른 테에 창 테두리 네 색이 대각선으로 흐르며,
//원정 훈장은 가운데 구멍 뒤에 던전 한 층을 게임의 타일맵으로 그려 천천히 훑는다
public class TokenBadge extends Image {

	private static final String SHEET = "interfaces/supporter_badges.png";
	public static final int SIZE = 16;

	//훈장마다 시트 그 줄의 프레임 수. 오색 훈장은 한 프레임에 대각선으로 1픽셀 흘러 32프레임이 한 바퀴다
	private static final int[] FRAMES = { 1, 32, 1 };
	private static final float FRAME_TIME = 0.1f;

	//원정 훈장 그림에서 뚫린 자리(반투명 안쪽 테두리 포함). 이 사각형 밖은 그림이 덮는다
	private static final int HOLE_X = 4;
	private static final int HOLE_Y = 6;
	private static final int HOLE_W = 8;
	private static final int HOLE_H = 7;

	//아이콘 한 픽셀에 지도 몇 픽셀쯤 담을지와 지도 픽셀 기준 초당 움직임
	private static final float HOLE_MAP_PIXELS = 4f;
	private static final float HOLE_PAN_SPEED = 8f;

	//반짝임 사이 간격(초)
	private static final float SPARKLE_DELAY_MIN = 0.2f;
	private static final float SPARKLE_DELAY_MAX = 0.7f;
	//반짝임이 뜨는 자리: 그림 안 좌표로 몸체 타원의 가운데와 반지름, 그 안쪽 비율
	private static final float BODY_CX = 8f;
	private static final float BODY_CY = 9.5f;
	private static final float BODY_RX = 6f;
	private static final float BODY_RY = 5.5f;
	private static final float SPARKLE_AREA = 0.8f;

	private final int token;
	private int frame;
	private float frameTime;

	private boolean holeTried;
	private LevelPan hole;

	private Sparkles sparkles;
	private float sparkleDelay;
	private float lastX, lastY;

	public TokenBadge( int token ) {
		super( SHEET );
		this.token = token;
		showFrame();
		if (token == Purchases.TOKEN_EFFECTS) sparkles = new Sparkles();
	}

	private void showFrame() {
		frame( frame * SIZE, token * SIZE, SIZE, SIZE );
	}

	@Override
	public void update() {
		super.update();

		if (FRAMES[token] > 1) {
			frameTime += Game.elapsed;
			while (frameTime >= FRAME_TIME) {
				frameTime -= FRAME_TIME;
				frame = (frame + 1) % FRAMES[token];
				showFrame();
			}
		}

		if (sparkles != null) updateSparkles();

		if (token == Purchases.TOKEN_TITLE && !holeTried && camera() != null) {
			holeTried = true;
			hole = TokenPreview.titlePan( HOLE_MAP_PIXELS, HOLE_PAN_SPEED );
		}
		if (hole != null) {
			placeHole();
			hole.update();
		}
	}

	private void updateSparkles() {
		//입자는 화면 좌표에 남으므로 아이콘이 움직이면 같이 옮긴다
		if (x != lastX || y != lastY) {
			sparkles.shift( x - lastX, y - lastY );
			lastX = x;
			lastY = y;
		}
		if ((sparkleDelay -= Game.elapsed) <= 0) {
			sparkleDelay = Random.Float( SPARKLE_DELAY_MIN, SPARKLE_DELAY_MAX );
			float px, py;
			do {
				px = BODY_CX + Random.Float( -BODY_RX, BODY_RX );
				py = BODY_CY + Random.Float( -BODY_RY, BODY_RY );
			} while (sq( (px - BODY_CX) / BODY_RX ) + sq( (py - BODY_CY) / BODY_RY ) > SPARKLE_AREA);
			((CavesLevel.Sparkle) sparkles.recycle( CavesLevel.Sparkle.class )).reset( x + px * scale.x, y + py * scale.y );
		}
		sparkles.update();
	}

	private static float sq( float v ) {
		return v * v;
	}

	private static class Sparkles extends Group {
		void shift( float dx, float dy ) {
			for (Gizmo g : members) {
				if (g instanceof Visual) {
					((Visual) g).x += dx;
					((Visual) g).y += dy;
				}
			}
		}
	}

	//놓인 카메라를 따라 그리도록 지도에도 이 그림의 카메라를 준다
	private void placeHole() {
		hole.camera = camera();
		hole.setRect( x + HOLE_X * scale.x, y + HOLE_Y * scale.y, HOLE_W * scale.x, HOLE_H * scale.y );
	}

	@Override
	public void draw() {
		if (hole != null) {
			placeHole();
			hole.draw();
		}
		super.draw();
		if (sparkles != null) {
			sparkles.camera = camera();
			sparkles.draw();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (hole != null) {
			hole.destroy();
			hole = null;
		}
		if (sparkles != null) sparkles.destroy();
	}
}

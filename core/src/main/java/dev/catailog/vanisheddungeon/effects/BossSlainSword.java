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

package dev.catailog.vanisheddungeon.effects;

import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Banner;

//보스 처치 배너가 서서히 나타난 뒤 그 위에 떨어져 글자 뒤에 꽂히는 검.
//배너 뒤에 그려지도록 배너보다 먼저 씬에 추가해야 함
public class BossSlainSword extends Image {

	private static final int SEAM_X    = 59;
	private static final int TIP_BELOW = 8;

	private static final float DELAY  = 0.35f;
	private static final float FALL   = 0.12f;
	private static final float DROP   = 48f;

	private static final float HIT_STOP = 0.06f;

	//그다음 배너와 검이 아래로 걷어차인 질량 1짜리 스프링을 탐. 가장 깊을 때 6픽셀쯤 내려갔다가
	//원래 높이를 살짝 지나 튀어 오르고 안정됨. 장력과 마찰은 react-spring의 stiff 프리셋
	private static final float TENSION  = 210f;
	private static final float FRICTION = 20f;
	private static final float KICK     = 188f;

	private static final float DECAY       = FRICTION / 2f;
	private static final float FREQ        = (float)Math.sqrt( TENSION - DECAY * DECAY );
	//이만큼 지나면 흔들림이 반 픽셀 미만이라 버림
	private static final float SPRING_TIME = (float)Math.log( 2 * KICK / FREQ ) / DECAY;

	private final Banner banner;
	private float time = 0;
	private float bannerY = Float.NaN;
	private boolean landed = false;

	public BossSlainSword( Banner banner ) {
		super( BannerSprites.get( BannerSprites.Type.BOSS_SLAIN_SWORD ) );
		this.banner = banner;
		camera = banner.camera;
		visible = false;
	}

	@Override
	public void update() {
		super.update();

		if (banner.parent == null) {
			killAndErase();
			return;
		}

		//배너는 만들어진 뒤 씬이 위치를 잡으므로 원래 높이는 첫 프레임에 읽음
		if (Float.isNaN( bannerY )) bannerY = banner.y;

		time += Game.elapsed;

		float fall = time - DELAY;
		if (fall < 0) return;
		visible = true;

		float offset = 0;
		if (fall < FALL) {
			float p = fall / FALL;
			offset = -DROP * (1 - p * p);
		} else if (!landed) {
			landed = true;
			impact();
		}

		banner.y = PixelScene.align( camera, bannerY + (landed ? spring( fall - FALL - HIT_STOP ) : 0) );

		x = PixelScene.align( camera, banner.x + SEAM_X - width / 2f );
		y = PixelScene.align( camera, banner.y + banner.height + TIP_BELOW - height + offset );

		alpha( banner.alpha() );
	}

	private static float spring( float t ) {
		if (t <= 0 || t >= SPRING_TIME) return 0;
		return KICK / FREQ * (float)Math.exp( -DECAY * t ) * (float)Math.sin( FREQ * t );
	}

	private void impact() {
		PixelScene.shake( 1.5f, 0.2f );
		Sample.INSTANCE.play( Assets.Sounds.BOSS );
	}
}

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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Banner;

//Game Over 배너가 서서히 나타난 뒤 그 앞에 떨어지는 묘비. 무거운 추처럼 튕기지 않고
//화면만 짧게 흔들림. 배너 앞에 그려지도록 배너보다 나중에 씬에 추가해야 함
public class GameOverTomb extends Image {

	private static final int SEAM_X     = 65;
	private static final int BASE_BELOW = 6;

	private static final float FALL = 0.22f;
	private static final float DROP = 72f;
	private static final float SHAKE = 0.25f;

	private final Banner banner;
	private final float delay;
	private float time = 0;
	private boolean landed = false;

	public GameOverTomb( Banner banner, float delay ) {
		super( BannerSprites.tomb( Dungeon.hero.heroClass ) );
		this.banner = banner;
		this.delay = delay;
		camera = banner.camera;
		visible = false;
	}

	/** 떨어지는 모습 없이 처음부터 놓여 있게 한다 */
	public GameOverTomb laid() {
		time = delay + FALL + SHAKE;
		landed = true;
		return this;
	}

	/** 떨어져서 화면의 흔들림까지 멎었는지. 배너가 먼저 사라지면 더 기다릴 것이 없다 */
	public boolean settled() {
		return parent == null || time >= delay + FALL + SHAKE;
	}

	@Override
	public void update() {
		super.update();

		if (banner.parent == null) {
			killAndErase();
			return;
		}

		time += Game.elapsed;

		float fall = time - delay;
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

		x = PixelScene.align( camera, banner.x + SEAM_X - width / 2f );
		y = PixelScene.align( camera, banner.y + banner.height + BASE_BELOW - height + offset );
	}

	private void impact() {
		PixelScene.shake( 2f, SHAKE );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
	}
}

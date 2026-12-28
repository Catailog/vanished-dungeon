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

import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.Char;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

//적을 즉사시키는 처형에 쓰는 아가리. 위턱과 아래턱의 이빨이 크게 벌어졌다가 콱 다물고 살짝 튕긴 뒤 사라진다.
//꾸미기 효과가 없으면 다문 모습만 떴다가 사라진다.
//그림은 위 8줄이 위턱, 아래 8줄이 아래턱이고, 벌어진 폭이 0이면 두 턱의 이빨이 맞물린다
public class MawBite extends Group {

	private static final float OPEN_TIME   = 0.14f;
	private static final float SNAP_TIME   = 0.05f;
	private static final float BOUNCE_TIME = 0.04f;
	private static final float HOLD_TIME   = 0.15f;
	private static final float FADE_TIME   = 0.25f;

	private static final float START_GAP = 3f;
	private static final float WIDE_GAP  = 9f;

	private final Image upper;
	private final Image lower;
	private final PointF center;
	private float time;

	private MawBite( PointF center ) {
		this.center = center;
		upper = new Image( Assets.Effects.MAW );
		upper.frame( upper.texture.uvRect( 0, 0, 15, 8 ) );
		lower = new Image( Assets.Effects.MAW );
		lower.frame( lower.texture.uvRect( 0, 8, 15, 16 ) );
		add( upper );
		add( lower );
		boolean moving = Extras.dungeonEffects() || EffectLook.moving();
		time = moving ? 0 : OPEN_TIME + SNAP_TIME + BOUNCE_TIME;
		place( moving ? START_GAP : 0 );
	}

	private void place( float gap ) {
		upper.x = lower.x = center.x - upper.width / 2f;
		upper.y = center.y - upper.height - gap;
		lower.y = center.y + gap;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		float t = time;
		if (t < OPEN_TIME) {
			float p = t / OPEN_TIME;
			place( START_GAP + (WIDE_GAP - START_GAP) * (1 - (1 - p) * (1 - p)) );
			return;
		}
		t -= OPEN_TIME;
		if (t < SNAP_TIME) {
			float p = t / SNAP_TIME;
			place( WIDE_GAP * (1 - p * p) );
			return;
		}
		t -= SNAP_TIME;
		if (t < BOUNCE_TIME) {
			place( -1f );
			return;
		}
		t -= BOUNCE_TIME;
		if (t < HOLD_TIME) {
			place( 0f );
			return;
		}
		t -= HOLD_TIME;
		if (t < FADE_TIME) {
			place( 0f );
			upper.alpha( 1f - t / FADE_TIME );
			lower.alpha( 1f - t / FADE_TIME );
			return;
		}
		killAndErase();
	}

	public static void bite( Char ch ) {
		if (ch.sprite == null || ch.sprite.parent == null) return;
		PointF at = ch.sprite.center();
		Replay.effect( () -> GameScene.effectGroup( new MawBite( at ) ) );
		MawBite bite = new MawBite( at );
		ch.sprite.parent.add( bite );
		ch.sprite.parent.bringToFront( bite );
	}
}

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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

//몬스터가 던지는, 빙글빙글 돌며 날아가는 그림 한 장
public abstract class SpinningMissileSprite extends Image implements Tweener.Listener {

	private static final float SPEED = 200f;

	private static final float SPIN = 720f;

	private Callback callback;

	protected SpinningMissileSprite( String asset ) {
		super( asset );
		originToCenter();
	}

	protected static <T extends SpinningMissileSprite> T launch( Class<T> type, Group group, Visual sprite, int to, Callback callback ) {
		T missile = type.cast( group.recycle( type ) );
		if (Actor.findChar( to ) != null) {
			missile.reset( sprite.center(), Actor.findChar( to ).sprite.destinationCenter(), callback );
		} else {
			missile.reset( sprite.center(), DungeonTilemap.raisedTileCenterToWorld( to ), callback );
		}
		return missile;
	}

	//초당 날아가는 픽셀 수
	protected float speed() {
		return SPEED;
	}

	public void reset( PointF from, PointF to, Callback listener ) {
		revive();

		callback = listener;

		PointF start = from.clone(), end = to.clone();
		Class<? extends SpinningMissileSprite> type = getClass();
		Replay.effect( () -> GameScene.spinning( type, start, end ) );

		originToCenter();

		from.x -= width() / 2;
		to.x -= width() / 2;
		from.y -= height() / 2;
		to.y -= height() / 2;

		point( from );

		PointF d = PointF.diff( to, from );

		angle = 0;
		angularSpeed = d.x >= 0 ? SPIN : -SPIN;

		PosTweener tweener = new PosTweener( this, to, d.length() / speed() );
		tweener.listener = this;
		parent.add( tweener );
	}

	@Override
	public void onComplete( Tweener tweener ) {
		kill();
		if (callback != null) {
			callback.call();
		}
	}
}

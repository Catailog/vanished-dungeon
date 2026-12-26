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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.actors.blobs.Corpse;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.tweeners.ScaleTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class MobSprite extends CharSprite {

	private static final float FADE_TIME	= 3f;
	private static final float FALL_TIME	= 1f;

	private int corpseCell = -1;

	public static boolean bodyVisible( int cell ) {
		return Dungeon.level.heroFOV[cell];
	}

	//바닥에 쓰러져 남은 몸. 서 있는 캐릭터는 늘 이 위에 그린다(GameScene.sortMobSprites)
	public boolean lying() {
		return corpseCell != -1;
	}

	public MobSprite lieOn( int cell ) {
		corpseCell = cell;
		place( cell );
		lieDead();
		return this;
	}

	@Override
	public void update() {
		sleeping = ch != null && ch.isAlive() && ((Mob)ch).state == ((Mob)ch).SLEEPING;
		super.update();

		if (ch == null && corpseCell != -1 && Dungeon.level != null) {
			visible = bodyVisible( corpseCell );
		}

		if (corpseCell != -1 && (Dungeon.level == null || !bodyStays( corpseCell ))) {
			int cell = corpseCell;
			corpseCell = -1;
			bodyGone( cell );
		}
	}

	@Override
	public void onComplete( Animation anim ) {

		super.onComplete( anim );

		if (anim == die && parent != null) {
			if (leavesBody()) {
				corpseCell = ch.pos;
				GameScene.sortMobSprites();
			} else {
				fadeOut();
			}
		}
	}

	//죽는 동작이 끝난 뒤 쓰러진 몸을 그 칸에 남길지
	protected boolean leavesBody() {
		return ch instanceof Mob && ((Mob) ch).leftCorpse && Corpse.hasAt( ch.pos );
	}

	protected boolean bodyStays( int cell ) {
		return Corpse.hasAt( cell );
	}

	protected void bodyGone( int cell ) {
		fadeOut();
	}

	protected void fadeOut() {
		if (parent == null) return;
		parent.add( new AlphaTweener( this, 0, FADE_TIME ) {
			@Override
			protected void onComplete() {
				MobSprite.this.killAndErase();
			}
		} );
	}
	
	public void fall() {
		Replay.fall( this );
		if (health != null){
			health.killAndErase();
		}
		tumble( new Callback() {
			@Override
			public void call() {
				killAndErase();
			}
		} );
	}

	//떨어지는 동작 뒤에도 사라지지 않고 본래 모습을 되찾는다
	public void fallAway( final Callback then ) {
		final PointF oldScale = scale;
		final PointF oldOrigin = new PointF( origin );
		if (health != null){
			health.target( null );
		}
		tumble( new Callback() {
			@Override
			public void call() {
				scale = oldScale;
				origin.set( oldOrigin );
				angularSpeed = 0;
				angle = 0;
				am = 1;
				idle();
				if (ch == null) return;
				place( ch.pos );
				if (health != null) health.target( ch );
				then.call();
			}
		} );
	}

	private void tumble( final Callback done ) {
		
		origin.set( width / 2, height - DungeonTilemap.SIZE / 2 );
		angularSpeed = Random.Int( 2 ) == 0 ? -720 : 720;
		am = 1;

		hideEmo();

		if (parent != null) parent.add( new ScaleTweener( this, new PointF( 0, 0 ), FALL_TIME ) {
			@Override
			protected void onComplete() {
				done.call();
				parent.erase( this );
			}
			@Override
			protected void updateValues( float progress ) {
				super.updateValues( progress );
				y += 12 * Game.elapsed;
				am = 1 - progress;
			}
		} );
	}
}

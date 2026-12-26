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

import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.particles.EarthParticle;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.ArrayList;

//시시포스의 언덕 패턴 공격 연출. 모두 공중에서 오는 공격이라 흘러내리는 비탈과 상관없이 화면의 칸에 머묾
public class SisyphusPatterns {

	private static final int FRAME = 16;

	private static TextureFilm film( Image image ) {
		return new TextureFilm( image.texture, FRAME, FRAME );
	}

	private static PointF centre( int cell ) {
		return DungeonTilemap.tileCenterToWorld( cell );
	}

	//패턴은 턴 스레드에서, 맞은 것이 밀리는 연출은 그리는 스레드에서 시작함
	private static final ArrayList<Gizmo> running = new ArrayList<>();

	public static void track( Gizmo gizmo ) {
		synchronized (running) {
			running.removeIf( g -> !g.alive );
			running.add( gizmo );
		}
	}

	public static void stop() {
		ArrayList<Gizmo> stopping;
		synchronized (running) {
			stopping = new ArrayList<>( running );
			running.clear();
		}
		for (Gizmo g : stopping) {
			if (g instanceof Bump) ((Bump) g).reset();
			g.killAndErase();
		}
	}

	public static void after( float seconds, Callback done ) {
		track( delay( seconds, done ) );
	}

	//쓰러져도 멈추지 않음. 한 턴의 일을 차례로 보이는 쪽은 기다림이 끝나야 그 차례를 마칠 수 있음
	public static Gizmo delay( float seconds, Callback done ) {
		Gizmo timer = new Gizmo() {
			private float left = seconds;

			@Override
			public void update() {
				super.update();
				if ((left -= Game.elapsed) <= 0) {
					killAndErase();
					done.call();
				}
			}
		};
		Game.scene().add( timer );
		return timer;
	}

	public interface Reach {
		void cell( int cell );
	}

	public static class Sweep extends MovieClip {

		private final int[] cells;
		private final float time;
		private final Reach reach;
		private float passed = 0;
		private int reached = 0;

		public Sweep( Object texture, int fps, int[] cells, float time, boolean flip, Reach reach ) {
			super( texture );
			this.cells = cells;
			this.time = time;
			this.reach = reach;
			flipHorizontal = flip;
			Animation loop = new Animation( fps, true );
			loop.frames( film( this ), 0, 1, 2, 3 );
			play( loop );
			place( 0 );
			track( this );
			Replay.effect( () -> GameScene.effect( new Sweep( texture, fps, cells, time, flip, cell -> {} ) ) );
		}

		private void place( float progress ) {
			PointF a = centre( cells[0] ), b = centre( cells[cells.length - 1] );
			x = a.x + (b.x - a.x) * progress - width() / 2;
			y = a.y + (b.y - a.y) * progress - height() / 2;
		}

		@Override
		public void update() {
			super.update();
			passed += Game.elapsed;
			float progress = Math.min( 1, passed / time );
			place( progress );
			while (alive && reached < cells.length && progress * (cells.length - 1) >= reached) reach.cell( cells[reached++] );
			if (progress >= 1) killAndErase();
		}
	}

	public static class Hand extends MovieClip {

		private static final int FPS = 12;
		public static final float GRASP = 4f / FPS;
		public static final float TIME = 8f / FPS;
		//여러 칸의 손이 한꺼번에 똑같이 움직이지 않게 솟는 때를 이만큼 안에서 칸마다 어긋나게 함
		public static final float STAGGER = 0.1f;

		private final int cell;
		private final Animation reach;
		private float wait;

		public Hand( int cell, float wait, boolean flip ) {
			super( Assets.Sprites.SISYPHUS_HANDS );
			this.cell = cell;
			this.wait = wait;
			flipHorizontal = flip;
			reach = new Animation( FPS, false );
			reach.frames( film( this ), 0, 1, 2, 3, 4, 4, 5, 6 );
			listener = anim -> killAndErase();
			frame( reach.frames[0] );
			visible = false;
			point( DungeonTilemap.tileToWorld( cell ) );
			track( this );
			Replay.effect( () -> GameScene.effect( new Hand( cell, wait, flip ) ) );
		}

		@Override
		public void update() {
			if (!visible && (wait -= Game.elapsed) <= 0) {
				visible = true;
				play( reach );
				CellEmitter.floor( cell ).burst( EarthParticle.SMALL, 4 );
			}
			super.update();
		}
	}

	public static class Lash extends Group {

		//원작 감옥 경비병의 사슬(Chains)과 같은 빠르기: 초당 320픽셀에 0.2초를 더함
		private static final float SPEED = 320f;
		private static final float DELAY = 0.2f;
		public static final float HOLD = 0.25f;

		private final PointF from;
		private final float length;
		private final int dir;
		private final float time;
		private final Image head;
		private float passed = 0;
		private int laid = 0;

		public static float reach( int from, int to ) {
			return Math.abs( to - from ) * DungeonTilemap.SIZE / SPEED + DELAY;
		}

		public Lash( int from, int to ) {
			this.from = DungeonTilemap.tileToWorld( from );
			PointF end = DungeonTilemap.tileToWorld( to );
			length = Math.abs( end.x - this.from.x );
			dir = end.x < this.from.x ? -1 : 1;
			time = reach( from, to );
			head = piece( 1 );
			head.point( this.from );
			add( head );
			track( this );
		}

		private Image piece( int frame ) {
			Image piece = new Image( Assets.Sprites.SISYPHUS_CHAIN );
			piece.flipHorizontal = dir < 0;
			piece.frame( film( piece ).get( frame ) );
			return piece;
		}

		@Override
		public void update() {
			super.update();
			passed += Game.elapsed;
			float reached = length * Math.min( 1, passed / time );
			while (laid * DungeonTilemap.SIZE < reached) {
				Image link = piece( 0 );
				link.point( new PointF( from.x + dir * laid * DungeonTilemap.SIZE, from.y ) );
				addToBack( link );
				laid++;
			}
			head.x = from.x + dir * reached;
			if (passed >= time + HOLD) killAndErase();
		}
	}

	private static float angle( int[] way ) {
		return (float) Math.toDegrees( Math.atan2( way[1], way[0] ) );
	}

	//그림은 오른쪽으로 부는 모습이라 바람 방향으로 돌려 씀
	public static class Gust extends MovieClip {

		public static final float TIME = 3 / 12f;

		public Gust( int cell, int[] way ) {
			super( Assets.Sprites.SISYPHUS_WIND );
			Animation blow = new Animation( 12, false );
			blow.frames( film( this ), 1, 2, 3 );
			listener = anim -> killAndErase();
			origin.set( width() / 2, height() / 2 );
			angle = angle( way );
			point( DungeonTilemap.tileToWorld( cell ) );
			play( blow );
			track( this );
			Replay.effect( () -> GameScene.effect( new Gust( cell, way ) ) );
		}
	}

	public static class WindArrow extends Image {

		public WindArrow( int[] way ) {
			super( Assets.Sprites.SISYPHUS_WIND );
			frame( film( this ).get( 0 ) );
			origin.set( width() / 2, height() / 2 );
			angle = angle( way );
			Replay.mark( this, () -> new WindArrow( way ) );
		}

		@Override
		public void kill() {
			Replay.unmark( this );
			super.kill();
		}

		@Override
		public void update() {
			super.update();
			CharSprite hero = Dungeon.hero == null ? null : Dungeon.hero.sprite;
			if (hero == null) return;
			x = hero.x + (hero.width() - width()) / 2;
			y = hero.y - height() + 2;
		}
	}

	public static class Bump extends Tweener {

		public static final float TIME = 0.3f;

		private final CharSprite sprite;
		private final PointF start, end;
		private final Callback hit;
		private boolean struck = false;

		public Bump( CharSprite sprite, int from, int to, Callback hit ) {
			super( sprite, TIME );
			this.sprite = sprite;
			start = sprite.worldToCamera( from );
			end = sprite.worldToCamera( to );
			this.hit = hit;
			track( this );
			if (sprite.ch != null) Replay.on( sprite.ch, c -> c.sprite.parent.add( new Bump( c.sprite, from, to, () -> {} ) ) );
		}

		void reset() {
			sprite.point( start );
		}

		@Override
		protected void updateValues( float progress ) {
			float out = (progress < 0.5f ? progress : 1 - progress);
			sprite.x = start.x + (end.x - start.x) * out;
			sprite.y = start.y + (end.y - start.y) * out;
			if (progress >= 0.5f) strike();
		}

		private void strike() {
			if (struck) return;
			struck = true;
			hit.call();
		}

		@Override
		protected void onComplete() {
			reset();
			strike();
			super.onComplete();
		}
	}
}

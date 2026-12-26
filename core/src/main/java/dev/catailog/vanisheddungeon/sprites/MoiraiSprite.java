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

import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.FateLight;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.tweeners.Tweener;

import java.util.ArrayDeque;
import java.util.ArrayList;

public class MoiraiSprite extends MobSprite {

	private static final int FRAME_WIDTH = 36;
	private static final int FRAME_HEIGHT = 18;
	//시트 한 줄의 칸 수. 줄마다 자매 하나
	private static final int ROW = 28;
	private static final int BODY_LEFT = 12;
	private static final int BODY_WIDTH = 12;
	private static final int BODY_TOP = 3;
	//라케시스는 관이 한 줄 더 높음
	private static final int CROWN_TOP = 2;

	private static final float FADE_TIME = 1.5f;
	private static final float APPEAR_TIME = 1f;
	//빛 알갱이가 흘러나오는 시간과 수
	private static final float LIGHT_INTERVAL = 0.02f;
	private static final int LIGHTS = 30;
	//비석이 없을 때 알갱이가 모여드는 둘레

	private final TextureFilm frames;
	private Animation cast;
	private Animation hold;
	//치는 동작이 끝나면 이어서 할 시전
	private boolean castNext = false;
	private AlphaTweener appearing = null;
	private int bodyTop = BODY_TOP;

	public MoiraiSprite() {
		super();

		texture( Assets.Sprites.MOIRAI );
		frames = new TextureFilm( texture, FRAME_WIDTH, FRAME_HEIGHT );
		dress( Moirai.Sister.CLOTHO );
	}

	public void dress( Moirai.Sister sister ) {
		int c = sister.ordinal() * ROW;
		bodyTop = sister == Moirai.Sister.LACHESIS ? CROWN_TOP : BODY_TOP;

		idle = new Animation( 2, true );
		idle.frames( frames, c, c, c, c + 1 );

		run = new Animation( 12, true );
		run.frames( frames, c + 2, c + 3, c + 4, c + 5 );

		attack = new Animation( 15, false );
		attack.frames( frames, c + 6, c + 7, c + 8, c + 8, c + 9, c );

		cast = new Animation( 10, false );
		cast.frames( frames, c + 10, c + 11, c + 12, c + 13 );

		hold = new Animation( 4, true );
		hold.frames( frames, c + 12, c + 13 );

		die = falling( frames, sister );

		play( idle );
	}

	private static Animation falling( TextureFilm frames, Moirai.Sister sister ) {
		int c = sister.ordinal() * ROW;
		Animation fall = new Animation( 8, false );
		fall.frames( frames, c + 14, c + 15, c + 16, c + 17, c + 18 );
		return fall;
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof Moirai) {
			dress( ((Moirai) ch).sister() );
			idle();
			if (!((Moirai) ch).started()) alpha( 0 );
		}
	}

	private boolean striking() {
		return curAnim == attack && !finished;
	}

	@Override
	public void idle() {
		if (striking()) return;
		if (castNext) {
			cast();
			return;
		}
		Moirai boss = ch instanceof Moirai ? (Moirai) ch : null;
		if (boss != null && boss.casting()) {
			if (curAnim != cast) play( hold );
		} else {
			super.idle();
		}
	}

	//제비마다, 노려볼 때마다 처음부터 다시 함
	public void cast() {
		castNext = striking();
		if (!castNext) play( cast, true );
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == cast) play( hold );
	}

	//이어 걸을 칸. 걷기는 액터 스레드에서 시작하고 그림 스레드에서 이어짐
	private final ArrayDeque<Integer> way = new ArrayDeque<>();
	private int walked = -1;

	//여러 칸을 이어 걸음. move가 parent에 더하므로 그림을 잠근 채 부르지 않음
	public void walk( int from, ArrayList<Integer> cells ) {
		//남은 길도 지우므로 먼저
		interruptMotion();
		if (parent == null) return;
		synchronized (way) {
			way.addAll( cells );
		}
		step( from );
	}

	private void step( int from ) {
		int to;
		synchronized (way) {
			if (way.isEmpty()) return;
			to = walked = way.poll();
		}
		move( from, to );
	}

	@Override
	public void onComplete( Tweener tweener ) {
		super.onComplete( tweener );
		if (!isMoving) step( walked );
	}

	@Override
	public void interruptMotion() {
		synchronized (way) {
			way.clear();
		}
		super.interruptMotion();
	}

	public void appear( int stele, int color, boolean seen ) {
		if (appearing != null) appearing.killAndErase();
		appearing = null;
		if (!seen || parent == null) {
			alpha( 1 );
			return;
		}
		alpha( 0 );
		parent.add( appearing = new AlphaTweener( this, 1, APPEAR_TIME ) );

		CellEmitter.get( stele ).start( FateLight.factory( center(), color ), LIGHT_INTERVAL, LIGHTS );
	}

	public void change( Moirai.Sister gone, int from, Moirai.Sister next, int to ) {
		if (Dungeon.level.heroFOV[from]) GameScene.effect( new Fallen( gone, x, y, flipHorizontal ) );
		castNext = false;
		dress( next );
		interruptMotion();
		place( to );
		idle();
	}

	@Override
	protected float bodyLeft() {
		return BODY_LEFT;
	}

	@Override
	public float bodyY() {
		return y + bodyTop;
	}

	@Override
	public float bodyWidth() {
		return BODY_WIDTH;
	}

	//쓰러지는 동작을 마친 뒤 흐려짐
	private static class Fallen extends MovieClip implements MovieClip.Listener {

		Fallen( Moirai.Sister sister, float x, float y, boolean flip ) {
			super( Assets.Sprites.MOIRAI );
			this.x = x;
			this.y = y;
			flipHorizontal = flip;
			listener = this;
			play( falling( new TextureFilm( texture, FRAME_WIDTH, FRAME_HEIGHT ), sister ) );
			Replay.effect( () -> GameScene.effect( new Fallen( sister, x, y, flip ) ) );
		}

		@Override
		public void onComplete( Animation anim ) {
			if (parent == null) return;
			parent.add( new AlphaTweener( this, 0, FADE_TIME ) {
				@Override
				protected void onComplete() {
					Fallen.this.killAndErase();
				}
			} );
		}
	}
}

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

import com.watabou.input.KeyEvent;
import com.watabou.input.ScrollEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;
import com.watabou.utils.Signal;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.particles.ShaftParticle;
import dev.catailog.vanisheddungeon.scenes.EscapeSequence;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

//부적으로 탈출할 때 부적이 영웅 머리 위로 떠올라 빛을 내는 동안 화면이 어두워진다.
//부적은 어두워지는 화면 위에 그려 빛만 남고, 끝내 화면이 다 검어지면 다음 단계로 간다. 그동안 입력은 모두 막는다
public class EscapeLight extends Gizmo {

	private static final float APPEAR_END = 0.4f;
	private static final float RISE_AT    = 0.3f;
	private static final float RISE_END   = 1.7f;
	private static final float DIM_AT     = 0.4f;
	private static final float DIM_END    = 1.7f;
	private static final float BLACK_AT   = 1.9f;
	private static final float BLACK_END  = 2.5f;
	private static final float NEXT_AT    = 2.7f;

	//머리 위에 나타난 부적이 더 떠오르는 높이(월드 픽셀)
	private static final float RISE = 20f;
	//부적 빛 밖이 어두워지는 정도. 끝의 암전 전에 둘레가 조금 보이게 남긴다
	private static final float DIM = 0.8f;

	private static final Emitter.Factory RISING_LIGHT = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			Speck s = (Speck)emitter.recycle( Speck.class );
			s.reset( index, x, y, Speck.LIGHT );
			s.speed.set( 0, -Random.Float( 12, 28 ) );
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};

	private final CharSprite hero;

	private final ItemSprite amulet;
	private final Flare flare;
	private final Emitter specks;
	private final Emitter shafts;

	private final ColorBlock dim;
	private final ColorBlock black;

	private final Signal.Listener<KeyEvent> keyBlocker = event -> true;
	private final Signal.Listener<ScrollEvent> scrollBlocker = event -> true;

	private float time = 0;
	private boolean rising = false;
	private boolean done = false;

	public static void play() {
		Dungeon.hero.busy();
		Game.scene().add( new EscapeLight( Dungeon.hero.sprite ) );
	}

	private EscapeLight( CharSprite hero ) {
		this.hero = hero;
		Camera cam = PixelScene.uiCamera;

		//화면 전체(상태 창과 도구 막대까지)를 덮는 어둠, 그 위에 월드 카메라로 그리는 부적, 맨 위에 암전과 입력 막이
		Group dimLayer = new Group();
		dimLayer.camera = cam;
		dim = new ColorBlock( cam.width, cam.height, 0xFF000000 );
		dim.alpha( 0 );
		dimLayer.add( dim );
		Game.scene().add( dimLayer );

		Group lightLayer = new Group();
		lightLayer.camera = Camera.main;
		Game.scene().add( lightLayer );

		amulet = new ItemSprite( ItemSpriteSheet.AMULET, new ItemSprite.Glowing( 0xFFFFFF, 0.6f ) );
		amulet.alpha( 0 );
		lightLayer.add( amulet );
		placeAmulet( 0 );

		flare = new Flare( 8, 24 ).color( 0xFFFFFF, true ).show( amulet, 0 );
		flare.scale.set( 0 );

		specks = new Emitter();
		specks.pos( amulet );
		specks.pour( RISING_LIGHT, 0.04f );
		lightLayer.addToBack( specks );
		shafts = new Emitter();
		shafts.pos( amulet );
		shafts.pour( ShaftParticle.FACTORY, 0.12f );
		lightLayer.addToBack( shafts );

		Group cover = new Group();
		cover.camera = cam;
		black = new ColorBlock( cam.width, cam.height, 0xFF000000 );
		black.alpha( 0 );
		cover.add( black );
		cover.add( new PointerArea( 0, 0, cam.width, cam.height ) );
		Game.scene().add( cover );

		KeyEvent.addKeyListener( keyBlocker );
		ScrollEvent.addScrollListener( scrollBlocker );

		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
	}

	private static float progress( float time, float from, float to ) {
		return GameMath.gate( 0, (time - from) / (to - from), 1 );
	}

	private static float smooth( float x ) {
		return x * x * (3 - 2 * x);
	}

	private void placeAmulet( float lift ) {
		amulet.x = hero.x + (hero.width() - amulet.width()) / 2f;
		amulet.y = hero.y - amulet.height() + 2 - lift;
	}

	@Override
	public void update() {
		super.update();
		if (done) return;

		time += Game.elapsed;

		float appear = progress( time, 0, APPEAR_END );
		float rise = smooth( progress( time, RISE_AT, RISE_END ) );

		if (!rising && time >= RISE_AT) {
			rising = true;
			Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
		}

		placeAmulet( 4 * appear + RISE * rise );
		amulet.alpha( appear );

		flare.point( amulet.center() );
		flare.scale.set( appear * (1 + 1.5f * rise) );
		flare.alpha( appear );

		dim.alpha( DIM * smooth( progress( time, DIM_AT, DIM_END ) ) );
		black.alpha( progress( time, BLACK_AT, BLACK_END ) );
		if (time >= BLACK_AT) {
			specks.on = false;
			shafts.on = false;
		}

		if (time >= NEXT_AT) {
			done = true;
			EscapeSequence.lightDone();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		KeyEvent.removeKeyListener( keyBlocker );
		ScrollEvent.removeScrollListener( scrollBlocker );
	}
}

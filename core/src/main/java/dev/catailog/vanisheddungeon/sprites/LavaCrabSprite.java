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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.actors.mobs.LavaCrab;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class LavaCrabSprite extends MobSprite {

	private Animation submerged;
	private Animation landIdle;
	private Animation emerge;
	private Animation dive;
	private Animation landDie;
	private Animation submergedDie;

	private boolean landed = false;

	public LavaCrabSprite() {
		this( Assets.Sprites.LAVA_CRAB );
	}

	protected LavaCrabSprite( String asset ) {
		super();

		renderShadow = false;

		texture( asset );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		submerged = new Animation( 4, true );
		submerged.frames( frames, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 );

		emerge = new Animation( 8, false );
		emerge.frames( frames, 2, 3, 4, 5 );

		dive = new Animation( 8, false );
		dive.frames( frames, 5, 4, 3, 2 );

		landIdle = new Animation( 2, true );
		landIdle.frames( frames, 6, 6, 6, 7 );

		run = new Animation( 8, true );
		run.frames( frames, 8, 9, 10, 9 );

		attack = new Animation( 12, false );
		attack.frames( frames, 11, 12, 13 );

		landDie = new Animation( 10, false );
		landDie.frames( frames, 14, 15, 16, 17 );

		submergedDie = new Animation( 10, false );
		submergedDie.frames( frames, 0, 0, 0 );

		die = landDie;

		idle = submerged;

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		showLanded( ch instanceof LavaCrab && ((LavaCrab) ch).emerged );
	}

	//올라오기 전(false)/후(true) 모습 표시. 정보 창은 링크 없이 스프라이트를
	//따로 만들기 때문에 이 값으로도 모습을 지정함
	public void showLanded( boolean landed ) {
		this.landed = landed;
		renderShadow = landed;
		idle = landed ? landIdle : submerged;
		idle();
	}

	public void emerge() {
		if (landed) {
			return;
		}
		landed = true;
		idle = landIdle;
		play( emerge );
	}

	public void dive( Callback callback ) {
		landed = false;
		renderShadow = false;
		idle = submerged;
		animCallback = callback;
		play( dive );
	}

	@Override
	public void update() {
		super.update();
		if (!landed && ch != null && ch.isAlive() && Dungeon.level != null && !Evaporation.isMoltenDross(ch.pos)) {
			emerge();
		}
	}

	@Override
	public void die() {
		die = (landed || !Evaporation.isMoltenDross(ch.pos)) ? landDie : submergedDie;
		super.die();
	}

	private static final float SWIM_INTERVAL = 0.05f;

	@Override
	public void move( int from, int to ) {
		if (landed) {
			super.move( from, to );
			return;
		}

		turnTo( from, to );
		play( submerged );

		curFrame = Random.Int( submerged.frames.length );
		frame( submerged.frames[curFrame] );

		motion = new PosTweener( this, worldToCamera( to ), SWIM_INTERVAL );
		motion.listener = this;
		parent.add( motion );

		isMoving = true;

		if (visible && Dungeon.level.water[from]) {
			GameScene.ripple( from );
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == emerge) {
			renderShadow = true;
			idle();
		} else if (anim == dive) {
			idle();
		}
	}

	//피 튀김 없음. 빨강이 용암 줄기로 보임
	@Override
	public void bloodBurstA( PointF from, int damage ) {
	}

	@Override
	public int blood() {
		return 0xFFc60c09;
	}
}

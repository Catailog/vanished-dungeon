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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.items.Item;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;

//진짜 시노비와 허수아비가 공유. 둘이 똑같이 보여야 함.
//shinobi.png는 14x15 프레임. 0 대기, 1-6 공격, 7-11 죽음, 12-17 연기.
//연기는 앞 3프레임만 재생(vanish() 참고). 나머지는 흐려지며 몸이
//다시 보이는데 터진 허수아비는 그러면 안 됨
public class ShinobiSprite extends ShurikenThrowerSprite {

	private static final float SMOKE_FADE_TIME = 0.3f;

	private static final float SHIMMER_SPEED = 10f;

	private final Animation smoke;

	private boolean shimmer = false;
	private boolean vanishing = false;

	public ShinobiSprite() {
		super();

		texture( Assets.Sprites.SHINOBI );

		TextureFilm frames = new TextureFilm( texture, 14, 15 );

		idle = new Animation( 1, true );
		idle.frames( frames, 0 );

		//걷지 않음. 시노비와 허수아비 모두 IMMOVABLE이고 시노비는 place()로만
		//위치를 옮기므로 run 프레임 없음. CharSprite.move()가 무조건 재생하니 null은 안 됨
		run = idle.clone();

		attack = new Animation( 15, false );
		attack.frames( frames, 1, 2, 3, 4, 5, 6 );

		zap = attack.clone();

		die = new Animation( 8, false );
		die.frames( frames, 7, 8, 9, 10, 11 );

		smoke = new Animation( 12, false );
		smoke.frames( frames, 12, 13, 14 );

		play( idle );
	}

	@Override
	public void linkVisuals( Char ch ) {
		super.linkVisuals( ch );
		if (ch instanceof Shinobi) ((Shinobi) ch).restoreWarning( this );
	}

	public void vanish() {
		vanishing = true;
		play( smoke );
	}

	public void shimmer( boolean on ) {
		shimmer = on;
		if (!on && !vanishing) alpha( 1f );
	}

	@Override
	public void update() {
		super.update();
		if (shimmer && !vanishing) {
			alpha( 0.6f + 0.3f * (float) Math.sin( Game.timeTotal * SHIMMER_SPEED ) );
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );

		if (anim == smoke && parent != null) {
			parent.add( new AlphaTweener( this, 0, SMOKE_FADE_TIME ) {
				@Override
				protected void onComplete() {
					ShinobiSprite.this.killAndErase();
				}
			} );
		}
	}

	public static class Kunai extends Item {
		{
			image = ItemSpriteSheet.KUNAI;
		}
	}
}

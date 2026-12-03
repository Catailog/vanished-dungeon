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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.effects.Speck;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

//원작 입자(Speck)가 떠오르는 아이콘. 밑그림이 없으면 허공에만 뜬다(새 소식의 연출 줄처럼 대상이 그림 하나로 안 잡힐 때)
public class EffectIcon extends Image {

	private static final int SIZE = 16;

	public enum Style {
		//노란 빛이 제자리에서 돌며 커졌다 사라진다
		SPARKLE( Speck.YELLOW_LIGHT, 1.2f, 0, 1f, new float[][]{ {4, 5}, {11, 4}, {7, 11}, {12, 11} } ),
		//타이틀 랭킹 트로피: 잔 왼쪽 위 흰 반사광에서 작은 흰 빛이 가끔 반짝인다
		TROPHY( Speck.LIGHT, 3f, 0, 0.6f, new float[][]{ {5.5f, 3.5f} } );

		private final int speck;
		private final float period;
		private final float rise;
		//원작 입자 크기에 곱한다
		private final float size;
		//아이콘 칸 안에서 입자가 나는 자리. 자리마다 한 주기 안에서 같은 간격으로 엇갈려 난다
		private final float[][] spots;

		Style( int speck, float period, float rise, float size, float[][] spots ){
			this.speck = speck;
			this.period = period;
			this.rise = rise;
			this.size = size;
			this.spots = spots;
		}
	}

	private final Style style;
	private final Speck[] specks;
	private float time;

	public EffectIcon( Style style ){
		this( null, style );
	}

	public EffectIcon( Image base, Style style ){
		super();
		this.style = style;
		if (base != null) {
			copy( base );
		} else {
			width = height = SIZE;
		}
		specks = new Speck[style.spots.length];
		for (int i = 0; i < specks.length; i++){
			specks[i] = new Speck();
			specks[i].kill();
		}
	}

	@Override
	public void update() {
		super.update();
		float before = time;
		time += Game.elapsed;
		for (int i = 0; i < specks.length; i++){
			float phase = style.period * i / specks.length;
			if (Math.floor( (before - phase) / style.period ) != Math.floor( (time - phase) / style.period )){
				specks[i].reset( i, x + style.spots[i][0] * scale.x, y + style.spots[i][1] * scale.y, style.speck );
				specks[i].speed.set( 0, style.rise );
			}
			if (specks[i].alive) {
				specks[i].update();
				specks[i].scale.scale( style.size );
			}
		}
	}

	@Override
	public void draw() {
		super.draw();
		for (Speck s : specks){
			if (s.alive && s.visible){
				s.camera = camera();
				s.draw();
			}
		}
	}
}

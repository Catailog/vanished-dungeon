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

import com.watabou.noosa.Image;
import dev.catailog.vanisheddungeon.Assets;

//유닛 위에 잠깐 나타나는 표시의 움직이는 그림. 그림 한 줄이 표시 하나이고, 꾸미기 효과가 있을 때만 쓴다
public enum MarkStrip {

	WOUND( 0, 40, 20, 9, 0, 0 ),
	IDENTIFY( 21, 36, 18, 30, 0.2f, 0.3f, 1 / 30f ),
	//오른쪽 끝으로 숨어드는 동안 옅어짐
	LENS( 40, 36, 18, 30, -0.25f, 0.25f, 1 / 30f ),

	FOOD( 59 ),
	MAP( 84 ),
	CHARGE( 109 ),
	BERSERK( 134 ),
	ANKH( 159 ),
	HASTE( 184 ),
	VISION( 209 ),
	PURITY( 234 ),
	MIND_VISION( 259 );

	//시트에서 그림 사이를 띄운 간격. 붙어 있으면 크기가 바뀔 때 옆 그림의 끝이 실처럼 새어 보인다
	private static final int GAP = 1;

	private final int top, width, height, count;
	//마지막 그림이 머무는 시간과 옅어지는 시간
	private final float hold, fade;
	private final float frameTime;

	//머리 위에 떠오르는 그림
	MarkStrip( int top ) {
		this( top, 24, 24, 33, 0, 0.3f, 1 / 30f );
	}

	MarkStrip( int top, int width, int height, int count, float hold, float fade ) {
		this( top, width, height, count, hold, fade, 0.05f );
	}

	MarkStrip( int top, int width, int height, int count, float hold, float fade, float frameTime ) {
		this.top = top;
		this.width = width;
		this.height = height;
		this.count = count;
		this.hold = hold;
		this.fade = fade;
		this.frameTime = frameTime;
	}

	public static boolean moving() {
		return EffectLook.moving();
	}

	//모두 그려지기까지 걸리는 시간
	public float drawing() {
		return count * frameTime;
	}

	public void start( Image image ) {
		image.texture( Assets.Effects.UNIT_MARKS );
		image.resetColor();
		image.scale.set( 1 );
		show( image, 0 );
		image.origin.set( width / 2f, height / 2f );
	}

	//나타난 지 age초일 때의 모습. 다 사라졌으면 거짓
	public boolean show( Image image, float age ) {
		int frame = Math.min( count - 1, (int) (age / frameTime) );
		image.frame( image.texture.uvRectBySize( frame * (width + GAP), top, width, height ) );
		float over = age - drawing() - hold;
		if (over < 0) return true;
		if (over >= fade) return false;
		image.alpha( 1 - over / fade );
		return true;
	}
}

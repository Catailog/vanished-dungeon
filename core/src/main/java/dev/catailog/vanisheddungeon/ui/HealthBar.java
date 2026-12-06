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

import dev.catailog.vanisheddungeon.actors.Char;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

public class HealthBar extends Component {

	private static final int COLOR_BG	= 0xFFCC0000;
	private static final int COLOR_HP	= 0xFF00EE00;
	private static final int COLOR_SHLD = 0xFFFFFFFF;
	private static final int COLOR_SEAL = 0xFFFFC832;
	private static final int COLOR_DOT	= 0x66000000;

	private static final int HEIGHT	= 2;

	private ColorBlock Bg;
	private ColorBlock Shld;
	private ColorBlock Seal;
	private ColorBlock Hp;
	private ColorBlock Dot;

	private float health;
	private float shield;
	private float sealShield;
	private float incomingDOT;

	@Override
	protected void createChildren() {
		Bg = new ColorBlock( 1, 1, COLOR_BG );
		add( Bg );

		Shld = new ColorBlock( 1, 1, COLOR_SHLD );
		add( Shld );

		Seal = new ColorBlock( 1, 1, COLOR_SEAL );
		add( Seal );

		Hp = new ColorBlock( 1, 1, COLOR_HP );
		add( Hp );

		Dot = new ColorBlock( 1, 1, COLOR_DOT );
		add( Dot );

		height = HEIGHT;
	}

	@Override
	protected void layout() {

		Bg.x = Seal.x = Shld.x = Hp.x = Dot.x = x;
		Bg.y = Seal.y = Shld.y = Hp.y = Dot.y = y;

		Bg.size( width, height );

		//logic here rounds up to the nearest pixel
		float pixelWidth = width;
		if (camera() != null) pixelWidth *= camera().zoom;
		Shld.size( width * (float)Math.ceil(shield * pixelWidth)/pixelWidth, height );
		Seal.size( width * (float)Math.ceil((health + sealShield) * pixelWidth)/pixelWidth, height );
		Hp.size( width * (float)Math.ceil(health * pixelWidth)/pixelWidth, height );

		Dot.size( width * (float)Math.ceil(incomingDOT * pixelWidth)/pixelWidth, height );
		Dot.scale.x = Math.min(Dot.scale.x, Shld.scale.x);
		Dot.x += Shld.width() - Dot.width();
	}

	public void level( float value ) {
		level( value, 0f, 0f );
	}

	public void level( float health, float shield, float DOT ){
		level( health, shield, 0f, DOT );
	}

	//sealShield는 보호막 중 용의 인장 몫(다른 보호막에 더한 값이 아니라 전체 양 중 일부)
	public void level( float health, float shield, float sealShield, float DOT ){
		this.health = health;
		this.shield = shield;
		this.sealShield = sealShield;
		this.incomingDOT = DOT;
		layout();
	}

	public void level(Char c){
		float health = c.barHP();
		float shield = c.shielding();
		float incomingDot = c.incomingDOT();
		float max = Math.max(health+shield, c.barHT());

		level(health/max, (health+shield)/max, c.sealShielding()/max, incomingDot/max);
	}
}

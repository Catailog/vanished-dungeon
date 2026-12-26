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

import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.SnowParticle;
import dev.catailog.vanisheddungeon.items.Item;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

public class Shattering extends Enchanting {

	private final boolean ember;

	private Shattering( Item item, boolean ember ) {
		super( item );
		this.ember = ember;
	}

	@Override
	protected void onFadeOut() {
		Splash.at( center(), color, 10 );
		Sample.INSTANCE.play( Assets.Sounds.SHATTER );

		Emitter emitter = new Emitter();
		parent.add( emitter );
		if (ember) {
			emitter.pos( x, y, width(), height() );
			emitter.burst( FlameParticle.FACTORY, 10 );
		} else {
			//눈발이 영웅 발밑까지 내려앉아 바닥으로 스며드는 것처럼 보이게 영웅 키만큼 넓힌다
			emitter.pos( x, y, width(), target.sprite.y + target.sprite.height() - y );
			emitter.burst( SnowParticle.FACTORY, 16 );
		}
	}

	public static void show( Char ch, Item item, boolean ember ) {
		Replay.on( ch, c -> show( c, item, ember ) );
		show( ch, new Shattering( item, ember ) );
	}
}

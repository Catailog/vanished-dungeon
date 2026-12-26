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

package dev.catailog.vanisheddungeon.levels.traps;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.levels.SisyphusLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;

//시시포스의 언덕 비탈을 타고 흘러내리는 물웅덩이. 밟으면 두 칸 아래로 미끄러짐
public class LethePuddle extends ScatteredTrap {

	public static final int SLIDE = 2;

	private static final int COLOR = 0x6fa8a4;

	{
		color = TEAL;
		shape = WAVES;
	}

	@Override
	protected boolean spares( Char ch ) {
		return ch instanceof Sisyphus || ch instanceof Sisyphus.Stone || ch instanceof Sisyphus.Thanatos;
	}

	@Override
	public void activate() {
		Char ch = Actor.findChar( pos );
		boolean slips = ch != null && !ch.flying && !spares( ch ) && !Char.hasProp( ch, Char.Property.IMMOVABLE );
		//밀려 오다 밟았으면 그 움직임을 다 보인 뒤에 물이 튀고 미끄러짐. 같이 움직이면 두 움직임이 겹쳐 한 번에 보임
		if (slips && ch.sprite != null && ch.sprite.parent != null && Pushing.pushingExistsForChar( ch )) {
			int at = pos;
			Actor.add( new Actor() {
				{
					actPriority = VFX_PRIO + 5;
				}

				@Override
				protected boolean act() {
					Actor.remove( this );
					if (ch.isAlive() && ch.pos == at) {
						splash( at );
						slide( ch );
					}
					return true;
				}
			} );
			return;
		}
		splash( pos );
		if (slips) slide( ch );
	}

	private static void splash( int cell ) {
		if (!Dungeon.level.heroFOV[cell]) return;
		Splash.at( cell, COLOR, 8 );
		Sample.INSTANCE.play( Assets.Sounds.WATER );
	}

	private static void slide( Char ch ) {
		if (ch.rooted) return;
		int w = Dungeon.level.width();
		int dest = ch.pos;
		for (int i = 0; i < SLIDE; i++) {
			int next = dest + w;
			if (next >= Dungeon.level.length() || !Dungeon.level.passable[next] || Actor.findChar( next ) != null) break;
			dest = next;
		}
		if (dest == ch.pos) return;
		if (ch.sprite != null) ch.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( LethePuddle.class, "slip" ) );
		Pushing.slide( ch, dest, SisyphusLevel.SLIDE_TIME * (dest - ch.pos) / w );
	}
}

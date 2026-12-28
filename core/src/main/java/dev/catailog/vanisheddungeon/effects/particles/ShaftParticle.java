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

package dev.catailog.vanisheddungeon.effects.particles;

import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.Dungeon;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.Assets;

//비스듬히 드는 빛줄기. 더해 그림
public class ShaftParticle extends PixelParticle {

	private static final int WIDTH = 16, HEIGHT = 32, KINDS = 4;

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((ShaftParticle) emitter.recycle( ShaftParticle.class )).reset( x, y );
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};

	//넓은 곳에 드물게 듦. 칸마다 때를 어긋나게 해 한꺼번에 켜지고 꺼지지 않음
	public static final Emitter.Factory SPARSE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			if (Random.Int( 24 ) == 0) FACTORY.emit( emitter, index, x, y );
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};

	public ShaftParticle() {
		super();
		texture( Assets.Effects.PARTICLES );
		origin.set( 0 );
	}

	public void reset( float x, float y ) {
		revive();
		int kind = Random.Int( KINDS ), top = DrawnParticle.BEAM * DrawnParticle.SIZE;
		frame( texture.uvRect( kind * WIDTH, top, (kind + 1) * WIDTH, top + HEIGHT ) );
		this.x = x - WIDTH / 2f;
		this.y = belowWallTop( x, y - HEIGHT + 6 );
		speed.set( Random.Float( -1.5f, 1.5f ), 0 );
		left = lifespan = Random.Float( 1.4f, 2.2f );
		am = 0;
	}

	//벽 안쪽까지 올라간 빛은 안개에 반듯하게 잘려 보이므로 벽 앞면에서 시작하게 내린다
	private static float belowWallTop( float x, float top ) {
		int w = Dungeon.level.width(), row = (int) Math.floor( top / DungeonTilemap.SIZE );
		int cell = (int) (x / DungeonTilemap.SIZE) + row * w;
		if (row < 0 || !Dungeon.level.insideMap( cell + w )) return top;
		boolean inside = DungeonTileSheet.wallStitcheable( Dungeon.level.map[cell] ) && DungeonTileSheet.wallStitcheable( Dungeon.level.map[cell + w] );
		return inside ? (row + 1) * DungeonTilemap.SIZE : top;
	}

	@Override
	public void update() {
		super.update();
		am = 0.75f * (float) Math.sin( Math.PI * Math.max( 0, left / lifespan ) );
	}
}

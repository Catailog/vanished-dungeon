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

import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;

//물주머니 두꺼비가 뱉은 냉각수 덩이. 포물선으로 날아가며 방울을 흘린다
public class CoolantBlob extends Image {

	private static final int SIZE = 12, FRAMES = 4, COLOR = 0xFF49C0BE;
	private static final float FRAME_TIME = 0.07f, SPEED = 170f, SHORTEST = 0.3f, HEIGHT = 16f, SWELL = 0.35f, DRIP = 0.06f;

	private final PointF from, to;
	private final float duration;
	private final Callback landed;
	private float time = 0, dripIn = DRIP;

	private CoolantBlob( PointF from, PointF to, Callback landed ) {
		super( Assets.Effects.COOLANT_BLOB );
		this.from = from;
		this.to = to;
		this.landed = landed;
		duration = Math.max( SHORTEST, PointF.distance( from, to ) / SPEED );
		origin.set( SIZE / 2f );
		place();
	}

	public static void fly( PointF from, int cell, Callback landed ) {
		PointF to = DungeonTilemap.tileCenterToWorld( cell );
		Replay.effect( () -> GameScene.effect( new CoolantBlob( from, to, null ) ) );
		GameScene.effect( new CoolantBlob( from, to, landed ) );
	}

	private void place() {
		float p = Math.min( 1, time / duration ), arc = (float) Math.sin( Math.PI * p );
		frame( (int) (time / FRAME_TIME) % FRAMES * SIZE, 0, SIZE, SIZE );
		scale.set( 0.7f + 0.3f * p + SWELL * arc );
		point( new PointF( from.x + (to.x - from.x) * p - SIZE / 2f, from.y + (to.y - from.y) * p - HEIGHT * arc - SIZE / 2f ) );
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (time >= duration) {
			killAndErase();
			if (landed != null) landed.call();
			return;
		}
		place();
		dripIn -= Game.elapsed;
		if (dripIn <= 0) {
			dripIn = DRIP;
			Splash.at( center().offset( Random.Float( -2, 2 ), 2 ), COLOR, 1 );
		}
	}
}

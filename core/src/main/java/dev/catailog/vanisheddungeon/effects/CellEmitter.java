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

import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class CellEmitter {

	private static final float STEAM_SPREAD = 0.12f;

	//게임 씬이 없으면 효과를 보일 곳이 없어서, 아무도 안 그리는 emitter에 재생하게 됨
	private static Emitter orDetached( Emitter emitter ) {
		return emitter != null ? emitter : new Emitter();
	}

	public static Emitter floor( int cell ) {

		PointF p = DungeonTilemap.tileToWorld( cell );

		Emitter emitter = orDetached( GameScene.floorEmitter() );
		emitter.pos( p.x, p.y, DungeonTilemap.SIZE, DungeonTilemap.SIZE );

		return emitter;
	}

	public static Emitter get( int cell ) {
		
		PointF p = DungeonTilemap.tileToWorld( cell );
		
		Emitter emitter = orDetached( GameScene.emitterAt( cell ) );
		emitter.pos( p.x, p.y, DungeonTilemap.SIZE, DungeonTilemap.SIZE );
		
		return emitter;
	}
	
	//모두 함께 피어오르되 칸마다 아주 조금씩 어긋남
	public static void steam( int cell, int quantity ) {
		if (EffectLook.classic()) get( cell ).burst( Speck.factory( Speck.STEAM ), quantity );
		else get( cell ).startDelayed( Speck.factory( Speck.STEAM ), STEAM_SPREAD / quantity, quantity, Random.Float( STEAM_SPREAD ) );
	}

	public static Emitter center( int cell ) {
		
		PointF p = DungeonTilemap.tileToWorld( cell );
		
		Emitter emitter = orDetached( GameScene.emitterAt( cell ) );
		emitter.pos( p.x + DungeonTilemap.SIZE / 2, p.y + DungeonTilemap.SIZE / 2 );
		
		return emitter;
	}
	
	public static Emitter bottom( int cell ) {
		
		PointF p = DungeonTilemap.tileToWorld( cell );
		
		Emitter emitter = orDetached( GameScene.emitterAt( cell ) );
		emitter.pos( p.x, p.y + DungeonTilemap.SIZE, DungeonTilemap.SIZE, 0 );
		
		return emitter;
	}

	//소리가 퍼지는 고리. 벽보다 아래에 그려야 벽 안쪽의 검은 자리로 삐져나오지 않는다
	public static void scream( int cell, float interval, int quantity ) {
		Emitter.Factory ring = Speck.factory( Speck.SCREAM );
		if (EffectLook.classic()) {
			center( cell ).start( ring, interval, quantity );
			return;
		}
		PointF p = DungeonTilemap.tileCenterToWorld( cell );
		Emitter emitter = orDetached( GameScene.floorEmitter() );
		emitter.pos( p.x, p.y );
		emitter.start( ring, interval, quantity );
	}
}

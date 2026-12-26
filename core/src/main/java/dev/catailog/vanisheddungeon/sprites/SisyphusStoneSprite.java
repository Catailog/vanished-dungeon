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

import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.levels.SisyphusLevel;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

//바위 하나가 가운데 칸과 사방 한 칸(3x3)을 덮는 한 장짜리 그림.
//시트 윗줄은 회전 모습 0-7(굴러 내려가는 순서)
public class SisyphusStoneSprite extends MobSprite {

	private static final int FRAME_SIZE = DungeonTilemap.SIZE * (2 * SisyphusLevel.STONE_REACH + 1);

	public static final int POSES = 8;
	private static final int ROLL_FPS = 12;
	private static final float ROLL_TIME = 0.15f;
	private static final float FALL_TIME = 0.6f;

	private final Animation climb;
	private final Animation[] still = new Animation[POSES];

	public SisyphusStoneSprite() {
		super();

		texture( Assets.Sprites.SISYPHUS_STONE );
		TextureFilm frames = new TextureFilm( texture, FRAME_SIZE, FRAME_SIZE );

		run = rollAnimation( frames, false );
		climb = rollAnimation( frames, true );

		for (int k = 0; k < POSES; k++) {
			still[k] = new Animation( 1, false );
			still[k].frames( frames, k );
		}

		idle = still[0];
		attack = still[0].clone();
		die = still[0].clone();

		play( idle );
	}

	//올라갈 때는 모습 순서를 거꾸로 돌림.
	//칸 번호는 Integer[]로 넘김: int[]는 frames(film, Object...)에 칸 하나로 넘어가 빈 칸이 됨
	private static Animation rollAnimation( TextureFilm frames, boolean up ) {
		Integer[] order = new Integer[POSES];
		for (int i = 0; i < POSES; i++) order[i] = up ? POSES - 1 - i : i;
		Animation roll = new Animation( ROLL_FPS, true );
		roll.frames( frames, (Object[]) order );
		return roll;
	}

	private static int poseOf( boolean up, int frame ) {
		return up ? POSES - 1 - frame : frame;
	}

	private Sisyphus.Stone stone() {
		return ch instanceof Sisyphus.Stone ? (Sisyphus.Stone) ch : null;
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		idle();
	}

	@Override
	public void idle() {
		Sisyphus.Stone stone = stone();
		if (stone == null) {
			super.idle();
			return;
		}
		if (curAnim == run || curAnim == climb) stone.pose( poseOf( curAnim == climb, curFrame ) );
		play( still[stone.pose()] );
	}

	private float rolling = 0;

	public void roll() {
		Sisyphus.Stone stone = stone();
		int pose = stone != null ? stone.pose() : 0;
		play( climb, true );
		curFrame = poseOf( true, pose );
		frame( climb.frames[curFrame] );
		rolling = ROLL_TIME;
	}

	@Override
	public void update() {
		super.update();
		if (rolling > 0 && (rolling -= Game.elapsed) <= 0) idle();
	}

	public void fall( int to, Callback landed ) {
		if (ch != null) Replay.push( this, ch.pos, to, FALL_TIME );
		play( run, true );
		PosTweener drop = new PosTweener( this, worldToCamera( to ), FALL_TIME );
		drop.listener = tweener -> {
			idle();
			landed.call();
		};
		parent.add( drop );
	}

	//몹 칸이 바위의 가운데라 그림은 그 칸을 가운데로 3x3을 덮음(다른 몹처럼 칸 아래에 붙이지 않음)
	@Override
	public PointF worldToCamera( int cell ) {
		return topLeft( cell );
	}

	public static PointF topLeft( int centre ) {
		int width = Dungeon.level.width();
		float offset = SisyphusLevel.STONE_REACH * DungeonTilemap.SIZE;
		return new PointF(
				PixelScene.align( Camera.main, (centre % width) * DungeonTilemap.SIZE - offset ),
				PixelScene.align( Camera.main, (centre / width) * DungeonTilemap.SIZE - offset ) );
	}

	@Override
	public int blood() {
		return 0xFF6E6660;
	}
}

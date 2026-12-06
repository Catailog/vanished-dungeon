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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.FateThread;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.effects.StringArt;
import dev.catailog.vanisheddungeon.levels.MoiraiLevel;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.windows.WndInfoCell;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;

import java.util.ArrayList;

//놓인 실은 FateStrings가 줄째로 그리므로 여기서는 그리지 않음.
//조사 창처럼 화면에 놓이지 않은 그림은 그 칸에 남은 줄을 같은 굵기와 색의 곧은 선으로 그림
public class FateThreadSprite extends MobSprite {

	private static final int SIZE = DungeonTilemap.SIZE;

	private int[][] lines = null;
	private int cell = -1;
	private StringArt art;

	public FateThreadSprite() {
		super();

		texture( blank() );
		idle = new Animation( 1, true );
		idle.frames( new TextureFilm( texture, SIZE, SIZE ), 0 );
		run = idle.clone();
		attack = idle.clone();
		die = idle.clone();
		play( idle );
		art = strung( 0 );
	}

	//제목 줄이 자리를 잴 때만 쓰는 칸 크기의 그림. 그리지 않음
	private static SmartTexture blank() {
		String key = "fate thread cell";
		if (!TextureCache.contains( key )) {
			Pixmap pixels = TextureCache.create( key, SIZE, SIZE ).bitmap;
			pixels.setColor( 0xFFFFFFFF );
			pixels.fill();
		}
		return TextureCache.get( key );
	}

	//thread의 칸에 남은 줄
	public void picture( FateThread thread ) {
		if (!(Dungeon.level instanceof MoiraiLevel) || !Dungeon.level.mobs.contains( thread )) return;
		cell = thread.pos;
		lines = new int[FateThread.LINES][];
		for (int i = 0; i < FateThread.LINES; i++) {
			int stele = MoiraiLevel.stele( i ), aim = thread.aim( i );
			if ((thread.lines() >> i & 1) == 0 || aim == stele) continue;
			lines[i] = new int[]{ stele, aim };
		}
		art.destroy();
		art = strung( 0 );
	}

	//above: 칸 위로 더 올라간 픽셀 수. 그림 왼쪽 위가 0
	private StringArt strung( int above ) {
		StringArt strung = new StringArt( 0, 0, SIZE, SIZE + above );
		if (lines == null) {
			//싸움 밖: 세 자매의 줄이 가운데에서 만남
			strung.line( 0, -SIZE, SIZE / 2f, 2 * SIZE, SIZE / 2f );
			strung.line( 1, -SIZE, -SIZE, 2 * SIZE, 2 * SIZE );
			strung.line( 2, -SIZE, 2 * SIZE, 2 * SIZE, -SIZE );
			return strung;
		}
		PointF corner = DungeonTilemap.tileToWorld( cell );
		for (int i = 0; i < lines.length; i++) {
			if (lines[i] == null) continue;
			ArrayList<Integer> cells = Moirai.line( lines[i][0], lines[i][1] );
			PointF[] first = StringArt.share( lines[i][0], lines[i][1], cells.get( 0 ) );
			PointF[] last = StringArt.share( lines[i][0], lines[i][1], cells.get( cells.size() - 1 ) );
			strung.line( i, first[0].x - corner.x, first[0].y - corner.y + above, last[1].x - corner.x, last[1].y - corner.y + above );
		}
		return strung;
	}

	@Override
	public Image onCell( int cell ) {
		return new OnGround( WndInfoCell.cellImage( cell ) );
	}

	@Override
	public void draw() {
		if (ch == null) art.draw( this );
	}

	@Override
	public void destroy() {
		super.destroy();
		art.destroy();
	}

	@Override
	public int blood() {
		return 0xFFF0C040;
	}

	//바닥 그림 위에, 그 그림의 네모를 가장자리까지 지나는 줄
	private class OnGround extends Image {

		private final StringArt over;

		OnGround( Image ground ) {
			super( ground );
			over = strung( (int) ground.height - SIZE );
		}

		@Override
		public void draw() {
			super.draw();
			over.draw( this );
		}

		@Override
		public void destroy() {
			super.destroy();
			over.destroy();
		}
	}
}

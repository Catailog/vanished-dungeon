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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.utils.PointF;

import java.util.ArrayList;

//운명의 실의 굵기와 색, 그리고 그림 한 장의 네모 안으로 잘라 그린 곧은 줄. 화면의 실과 조사 창의 실이 같은 값을 씀
public class StringArt {

	//테두리, 심
	public static final float[] THICKNESS = { 3f, 1f };
	private static final int CLOTHO_CORE = 0xFFF0A8;

	public static int color( int line, int layer ) {
		int[] colors = Moirai.Sister.values()[line].colors;
		if (layer == 0) return colors[0];
		return line == Moirai.Sister.CLOTHO.ordinal() ? CLOTHO_CORE : colors[2];
	}

	//stele에서 aim으로 가는 곧은 줄에서 cell이 맡은 토막의 두 끝. 칸은 긴 축으로 한 칸에 하나씩이라 토막이 빈틈없이 이어짐
	public static PointF[] share( int stele, int aim, int cell ) {
		int width = Dungeon.level.width();
		int dx = aim % width - stele % width, dy = aim / width - stele / width;
		int length = Math.max( Math.abs( dx ), Math.abs( dy ) );
		if (length == 0) return null;
		int at = Math.abs( dx ) > Math.abs( dy ) ? Math.abs( cell % width - stele % width ) : Math.abs( cell / width - stele / width );
		PointF from = DungeonTilemap.tileCenterToWorld( stele );
		float stepX = DungeonTilemap.SIZE * dx / (float) length, stepY = DungeonTilemap.SIZE * dy / (float) length;
		float start = Math.max( 0, at - 0.5f ), end = at + 0.5f;
		return new PointF[]{ new PointF( from.x + start * stepX, from.y + start * stepY ), new PointF( from.x + end * stepX, from.y + end * stepY ) };
	}

	private final ArrayList<Patch> patches = new ArrayList<>();
	private final float left, top, right, bottom;

	//좌표는 모두 그림 왼쪽 위를 0으로 둔 픽셀
	public StringArt( float left, float top, float right, float bottom ) {
		this.left = left;
		this.top = top;
		this.right = right;
		this.bottom = bottom;
	}

	public void line( int line, float fromX, float fromY, float toX, float toY ) {
		float dx = toX - fromX, dy = toY - fromY, length = (float) Math.hypot( dx, dy );
		if (length == 0) return;
		for (int layer = 0; layer < THICKNESS.length; layer++) {
			float nx = -dy / length * THICKNESS[layer] / 2, ny = dx / length * THICKNESS[layer] / 2;
			ArrayList<PointF> shape = new ArrayList<>();
			shape.add( new PointF( fromX + nx, fromY + ny ) );
			shape.add( new PointF( toX + nx, toY + ny ) );
			shape.add( new PointF( toX - nx, toY - ny ) );
			shape.add( new PointF( fromX - nx, fromY - ny ) );
			for (int side = 0; side < 4; side++) shape = cut( shape, side );
			for (int i = 1; i + 1 < shape.size(); i += 2) {
				patches.add( new Patch( color( line, layer ), shape.get( 0 ), shape.get( i ), shape.get( i + 1 ), shape.get( Math.min( i + 2, shape.size() - 1 ) ) ) );
			}
		}
	}

	//네모의 한 변 바깥을 잘라 냄
	private ArrayList<PointF> cut( ArrayList<PointF> shape, int side ) {
		ArrayList<PointF> kept = new ArrayList<>();
		for (int i = 0; i < shape.size(); i++) {
			PointF a = shape.get( i ), b = shape.get( (i + 1) % shape.size() );
			float ina = inside( a, side ), inb = inside( b, side );
			if (ina >= 0) kept.add( a );
			if (ina < 0 != inb < 0) {
				float t = ina / (ina - inb);
				kept.add( new PointF( a.x + t * (b.x - a.x), a.y + t * (b.y - a.y) ) );
			}
		}
		return kept;
	}

	private float inside( PointF p, int side ) {
		switch (side) {
			case 0:		return p.x - left;
			case 1:		return right - p.x;
			case 2:		return p.y - top;
			default:	return bottom - p.y;
		}
	}

	//owner 그림의 자리와 배율에 맞춰 그림
	public void draw( Visual owner ) {
		for (Patch patch : patches) {
			patch.x = owner.x;
			patch.y = owner.y;
			patch.scale.set( owner.scale );
			patch.camera = owner.camera();
			patch.alpha( owner.am );
			patch.draw();
		}
	}

	public void destroy() {
		for (Patch patch : patches) patch.destroy();
		patches.clear();
	}

	//네 꼭짓점을 마음대로 둔 단색 조각
	private static class Patch extends Image {

		Patch( int color, PointF... corners ) {
			super( TextureCache.createSolid( 0xFFFFFFFF ) );
			for (int i = 0; i < corners.length; i++) {
				vertices[4 * i] = corners[i].x;
				vertices[4 * i + 1] = corners[i].y;
			}
			dirty = true;
			hardlight( color );
		}
	}
}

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

import dev.catailog.vanisheddungeon.actors.mobs.FateThread;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import com.watabou.utils.ColorMath;

import java.util.Random;

import static dev.catailog.vanisheddungeon.effects.PixelLayers.GROUND;
import static dev.catailog.vanisheddungeon.effects.PixelLayers.MIDDLE;
import static dev.catailog.vanisheddungeon.effects.PixelLayers.column;
import static dev.catailog.vanisheddungeon.effects.PixelLayers.ink;
import static dev.catailog.vanisheddungeon.effects.PixelLayers.round;
import static dev.catailog.vanisheddungeon.effects.PixelLayers.row;
import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.lang.Math.sin;

//속박된 몸에 감기는 그림. 이름이 세이브에 들어감
public enum Restraint {

	ROOTS( 18 ) {
		private final int[] thick = inks( 0xB98A52, 0x86592F, 0x4A2F1B ), thin = inks( 0xA0743F, 0x6F4826, 0x3B2516 );
		private final int[] leaf = inks( 0x7FBF4A, 0x4A8A33, 0x2F5F28 ), dirt = inks( 0x6F5A40, 0x8A7352, 0x4A2F1B );

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			double top = tall * 0.5, squeeze = k % 24 >= 12 && k % 24 <= 14 ? 0.5 : 0;
			root( l, t, 0, 2.5, -1.45, half + 0.4 - squeeze, top, thick );
			root( l, t, 0.18, 0.5, 0.9, half + 0.4 - squeeze, top * 0.5, thin );
			root( l, t, 0.32, 1.75, 0.75, half + 0.4 - squeeze, top * 0.2, thick );
			if (t < 1) kickUp( l, half + 3, t * 1.4, dirt );
			if (t > 0.85) {
				leaf( l, -1, half + 1, top * 0.55 + 1, t );
				leaf( l, 1, half + 1, top * 0.8 + 1, t );
			}
		}

		private void root( PixelLayers l, double t, double delay, double from, double turns, double radius, double top, int[] tones ) {
			double end = ease( (t - delay) / (1 - delay) );
			if (end <= 0) return;
			boolean[][] filled = new boolean[2][PixelLayers.SIZE * PixelLayers.SIZE];
			for (int i = 0; i <= 260 && i / 260.0 <= end; i++) {
				double u = i / 260.0, angle = from + 2 * PI * turns * u, r = radius + 2.4 * (1 - smooth( u / 0.22 ));
				double depth = r * 0.62 * sin( angle );
				int x = round( column( r * cos( angle ) ) ), y = round( row( top * u, depth ) );
				for (int j = 0; j < (u > end - 0.13 ? 1 : 2); j++) {
					if (x >= 0 && x < PixelLayers.SIZE && y - j >= 0 && y - j < PixelLayers.SIZE) filled[depth >= 0 ? 1 : 0][(y - j) * PixelLayers.SIZE + x] = true;
				}
			}
			for (int side = 0; side < 2; side++) {
				for (int cell = 0; cell < filled[side].length; cell++) {
					if (!filled[side][cell]) continue;
					boolean up = cell >= PixelLayers.SIZE && filled[side][cell - PixelLayers.SIZE];
					boolean down = cell + PixelLayers.SIZE < filled[side].length && filled[side][cell + PixelLayers.SIZE];
					int tone = up == down ? 1 : up ? 2 : 0;
					if (side == 0) tone = tone == 0 ? 1 : 2;
					l.put( cell % PixelLayers.SIZE, cell / PixelLayers.SIZE, tones[tone], side == 1 );
				}
			}
			double r = radius + 2.4, depth = r * 0.62 * sin( from );
			for (int d = -1; d <= 2; d++) l.put( column( r * cos( from ) ) + d, row( 0, depth ) + 1, thin[2], depth >= 0 );
		}

		private void leaf( PixelLayers l, int side, int x, double height, double t ) {
			l.put( column( side * x ), row( height, 0 ), leaf[1], true );
			if (t < 1) return;
			l.put( column( side * (x + 1) ), row( height, 0 ) - 1, leaf[0], true );
			l.put( column( side * (x + 1) ), row( height, 0 ), leaf[2], true );
		}
	},

	WEB( 11 ) {
		private final int[] tones = inks( 0xF2F2F6, 0xC4C6D2, 0x8B8FA3 );
		private static final int STRANDS = 8;

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			int sway = k % 20 == 9 || k % 20 == 10 ? 1 : 0;
			double[][] ends = new double[STRANDS][];
			for (int i = 0; i < STRANDS; i++) {
				double angle = 2 * PI * (i + 0.5) / STRANDS, z = sin( angle );
				ends[i] = new double[]{
						column( (half + 5) * cos( angle ) ), row( 0, (half + 4) * 0.7 * z ),
						column( (half - 0.5) * cos( angle ) * 0.9 ), row( tall * (i % 2 == 1 ? 0.46 : 0.32), 1.5 * z ), z };
				double reach = ease( (t - i % 4 * 0.07) / 0.45 );
				if (reach <= 0) continue;
				line( l, ends[i][0], ends[i][1], ends[i][2], ends[i][3], reach, sway * 0.8, tones[z > 0 ? 1 : 2], z >= 0 );
				l.put( ends[i][0], ends[i][1], tones[0], z >= 0 );
			}
			ring( l, ends, 0.34, t - 0.42, sway, tones[0] );
			ring( l, ends, 0.74, t - 0.62, sway, tones[1] );
		}

		private void ring( PixelLayers l, double[][] ends, double at, double t, int sway, int ink ) {
			for (int i = 0; i < STRANDS; i++) {
				double reach = unit( (t - i * 0.02) / 0.16 );
				if (reach <= 0) continue;
				double[] a = ends[i], b = ends[(i + 1) % STRANDS];
				double z = a[4] + b[4];
				line( l, a[0] + (a[2] - a[0]) * at, a[1] + (a[3] - a[1]) * at, b[0] + (b[2] - b[0]) * at, b[1] + (b[3] - b[1]) * at,
						reach, 1 + sway * 0.5, z > 0.01 ? ink : tones[2], z >= 0 );
			}
		}
	},

	GLUE( 16 ) {
		private final int[] tones = inks( 0xFFFBD8, 0xFFF68C, 0xEECE2E, 0xB28A0E );

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			double spread = smooth( t / 0.5 ), rx = (half + 4.5) * spread, ry = 4.2 * spread;
			if (rx < 1) return;
			for (int x = -half - 6; x <= half + 6; x++) {
				for (int y = -5; y <= 5; y++) {
					if (!inPool( x, y, rx, ry, k )) continue;
					int tone = !inPool( x, y - 1, rx, ry, k ) ? 1 : inPool( x, y + 1, rx, ry, k ) ? 2 : 3;
					l.put( column( x ), GROUND - 1 + y, tones[tone], y >= 0 );
				}
			}
			double climb = ease( (t - 0.3) / 0.7 );
			if (climb > 0) {
				for (int x = -half; x <= half; x++) {
					int foot = foot( x, half ), top = foot - height( x, k, half, tall, climb );
					for (int y = top; y <= foot; y++) {
						boolean beside = x < half && y <= foot( x + 1, half ) && y >= foot( x + 1, half ) - height( x + 1, k, half, tall, climb );
						l.put( column( x ), y, tones[y == top ? 1 : beside ? 2 : 3], true );
					}
				}
				strand( l, -1, 0.42 * climb, true, k, half, tall );
				strand( l, 1, 0.5 * climb, true, k, half, tall );
				strand( l, -1, 0.3 * climb, false, k, half, tall );
			}
			if (t >= 1) bubble( l, k, half );
		}

		private boolean inPool( int x, int y, double rx, double ry, int k ) {
			if (y < -5 || y > 5) return false;
			double edge = 1 + 0.09 * sin( x * 1.7 + 1 ) + 0.05 * sin( k * 0.22 + x * 0.8 );
			return x / rx * (x / rx) + y / max( ry, 0.5 ) * (y / max( ry, 0.5 )) <= edge;
		}

		private int foot( int x, int half ) {
			return GROUND + 1 - round( 2.2 * x * x / (half * half) );
		}

		private int height( int x, int k, int half, int tall, double climb ) {
			double peak = 2.2 + 1.6 * sin( x * 1.15 + 0.7 ) + 1.1 * sin( x * 2.3 + k * 0.12 ) + Math.abs( x ) / (double) half * 0.16 * tall;
			return round( max( 0.8, peak ) * climb );
		}

		private void strand( PixelLayers l, int side, double height, boolean front, int k, int half, int tall ) {
			int z = front ? 1 : -1;
			line( l, column( side * (half + 2.5) ), row( 0, z * 2 ), column( side * (half - 1.5) ), row( tall * height, z ),
					1, 1.4 + 0.5 * sin( k * 0.2 ), tones[front ? 1 : 3], front );
		}

		private void bubble( PixelLayers l, int k, int half ) {
			int age = k % 22, x = MIDDLE + (k / 22 % 2 == 1 ? half - 1 : 2 - half), y = GROUND + 1;
			if (age < 10) {
				l.put( x, y, tones[0], true );
				if (age > 4) {
					l.put( x + 1, y, tones[1], true );
					l.put( x, y - 1, tones[1], true );
					l.put( x + 1, y - 1, tones[0], true );
				}
			} else if (age < 14) {
				double alpha = (14 - age) / 4.0;
				l.put( x - 1, y - 1, tones[1], true, alpha );
				l.put( x + 2, y - 1, tones[1], true, alpha );
				l.put( x, y - 2, tones[1], true, alpha );
			}
		}
	},

	CHAIN( 10 ) {
		private final int[] tones = inks( 0xD3D6E0, 0x9296A8, 0x5C6074, 0x2F3146 ), sand = inks( 0xCCA66E, 0xA47F51 );

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			double height = tall * 0.36 + (t >= 1 && (k % 20 == 1 || k % 20 == 2) ? 1 : 0);
			double r = half + 1.4 + 2.5 * (1 - smooth( (t - 0.6) / 0.25 ));
			for (int side = -1; side <= 1; side += 2) stake( l, side, unit( t / 0.25 ), r, height, half );
			double wrap = unit( (t - 0.2) / 0.38 ) * 1.6;
			int edge = round( r ), across = edge * 2 + 1;
			for (int i = 0; i < round( across * unit( wrap ) ); i++) link( l, i, edge - i, r, height, false );
			for (int i = 0; i < round( across * unit( wrap - 0.6 ) ); i++) link( l, i, i - edge, r, height, true );
			if (t > 0.02 && t < 0.5) kickUp( l, half + 7, t * 2, sand );
		}

		private void stake( PixelLayers l, int side, double reach, double r, double height, int half ) {
			int x0 = MIDDLE + side * (half + 7), y0 = GROUND, x1 = MIDDLE + side * round( r ), y1 = round( row( height, 0 ) );
			int steps = max( Math.abs( x0 - x1 ), Math.abs( y0 - y1 ) );
			for (int i = 0; i <= steps && i <= reach * steps; i++) {
				int x = round( x0 + (x1 - x0) * i / (double) steps ), y = round( y0 + (y1 - y0) * i / (double) steps );
				l.put( x, y, tones[i % 3 == 0 ? 1 : 0], true );
				l.put( x, y + 1, tones[i % 3 == 0 ? 3 : 2], true );
			}
			for (int d = -1; d <= 1; d++) {
				l.put( x0 + d, y0, tones[1], true );
				l.put( x0 + d, y0 + 1, tones[3], true );
			}
			l.put( x0, y0 - 1, tones[0], true );
		}

		//세 칸 높이의 고리와 가는 이음이 다섯 칸마다 되풀이됨
		private void link( PixelLayers l, int i, int x, double r, double height, boolean front ) {
			double along = x / (r + 0.3);
			int y = round( row( height, (front ? 1 : -1) * r * 0.55 * Math.sqrt( max( 0, 1 - along * along ) ) ) );
			int dim = front ? 0 : 1, part = i % 5;
			if (part == 1 || part == 2) {
				l.put( column( x ), y - 1, tones[dim], front );
				l.put( column( x ), y, tones[3], front );
				l.put( column( x ), y + 1, tones[2 + dim], front );
			} else if (part == 4) {
				l.put( column( x ), y, tones[dim], front );
				l.put( column( x ), y + 1, tones[3], front );
			} else {
				l.put( column( x ), y, tones[1 + dim], front );
			}
		}
	},

	THREAD( 13 ) {
		//줄마다 앞, 뒤, 그늘, 반짝임. 화면에 걸린 실과 같은 색
		private final int[][] tones = new int[FateThread.LINES][];

		{
			for (int line = 0; line < tones.length; line++) {
				int core = StringArt.color( line, 1 ), edge = StringArt.color( line, 0 );
				int back = line == Moirai.Sister.CLOTHO.ordinal() ? Moirai.Sister.CLOTHO.colors[2] : ColorMath.interpolate( core, edge, 0.5f );
				tones[line] = inks( core, back, edge, 0xFFFFFF );
			}
		}

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			paint( l, t, k, half, tall, 0 );
		}

		//앞을 지나는 바퀴마다 한 줄씩 나눠 맡음. 줄이 셋이면 앞쪽 바퀴도 셋이 되게 더 감음
		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall, int strands ) {
			double wrap = unit( (t - 0.28) / 0.5 ), r = half + 0.3 + 2.5 * (1 - smooth( (t - 0.55) / 0.35 )), shine = k % 26 / 18.0;
			if (wrap <= 0) return;
			if (strands == 0) strands = 1 << Moirai.Sister.CLOTHO.ordinal();
			int count = Integer.bitCount( strands );
			int[] order = new int[count];
			for (int line = 0, at = 0; line < tones.length; line++) if ((strands >> line & 1) != 0) order[at++] = line;
			double halfTurns = count > 2 ? 7 : 5, height = count > 2 ? 0.55 : 0.4;
			for (int pass = 0; pass < 2; pass++) {
				for (int i = 0; i <= 500 && i / 500.0 <= wrap; i++) {
					double u = i / 500.0, angle = PI + halfTurns * PI * u, z = r * 0.62 * 0.7 * sin( angle );
					int[] tone = tones[order[min( count - 1, (int) (halfTurns * u / 2) )]];
					int x = round( column( r * cos( angle ) ) ), y = round( row( tall * (0.12 + height * u), z ) );
					if (pass == 1) l.put( x, y, tone[t >= 1 && Math.abs( u - shine ) < 0.035 ? 3 : z >= 0 ? 0 : 1], z >= 0 );
					else if (!l.filled( x, y + 1, true )) l.put( x, y + 1, tone[2], z >= 0 );
				}
			}
		}
	},

	ICE( 9 ) {
		private final int[] tones = inks( 0xF4FCFF, 0xB2D6FF, 0x6FA8E0, 0x3B6AA8 );

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			shard( l, t, -half - 3, 0.38, -1, false, tall );
			shard( l, t - 0.1, half + 2, 0.46, 1, false, tall );
			shard( l, t - 0.2, 0, 0.5, 0, false, tall );
			shard( l, t - 0.05, -half - 1, 0.5, -1, true, tall );
			shard( l, t - 0.2, half, 0.34, 1, true, tall );
			shard( l, t - 0.3, Math.floorDiv( -half, 2 ), 0.26, 0, true, tall );
			shard( l, t - 0.15, half / 2, 0.3, 0, true, tall );
			shard( l, t - 0.35, half + 4, 0.2, 1, true, tall );
			shard( l, t - 0.35, -half - 4, 0.2, -1, true, tall );
			int age = k % 24;
			if (t < 1 || age >= 6) return;
			boolean right = k / 24 % 2 == 1;
			double x = column( right ? half : -half - 1 ), y = row( tall * (right ? 0.34 : 0.5) * 0.7, 3 );
			l.put( x, y, tones[0], true );
			if (age < 2 || age == 5) return;
			l.put( x + 1, y, tones[0], true );
			l.put( x - 1, y, tones[0], true );
			l.put( x, y + 1, tones[0], true );
			l.put( x, y - 1, tones[0], true );
		}

		private void shard( PixelLayers l, double t, int at, double size, int lean, boolean front, int tall ) {
			double grown = unit( t / 0.45 );
			if (grown < 1) grown += 0.22 * sin( PI * grown );
			int height = round( tall * size * grown ), wide = size > 0.33 ? 2 : 1;
			for (int j = 0; j < height; j++) {
				double up = j / (double) height, middle = column( at ) + lean * up * 2, w = wide * (1 - up);
				int left = round( middle - w ), right = round( middle + w );
				for (int x = left; x <= right; x++) {
					int tone = x < middle - 0.3 ? 1 : x < right || left == right ? 2 : 3;
					if (j == height - 1) tone = 0;
					if (j == 0) tone = 3;
					l.put( x, round( row( 0, front ? 3 : -3 ) ) - j, tones[tone], front );
				}
			}
		}
	},

	NUMBNESS( 6 ) {
		private final int[] spark = inks( 0xFFF27A, 0xE0B83A );
		private final int mote = ink( 0xB48AD8 );
		private final int[][][] bolts = {
				{ { 0, 0 }, { 1, -1 }, { 0, -2 }, { 1, -3 } },
				{ { 0, 0 }, { 1, 0 }, { 1, -1 }, { 2, -2 } },
				{ { 0, 0 }, { 0, -1 }, { 1, -2 }, { 0, -3 } } };
		private final int[] heights = { 1, 3, 4, 0 };

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			if (t < 0.3) return;
			for (int i = 0; i < heights.length; i++) {
				int age = (k + i * 5) % 20, side = i % 2 == 0 ? -1 : 1;
				if (age >= 7) continue;
				int[][] bolt = bolts[(k / 3 + i) % 3];
				for (int j = 0; j < bolt.length; j++) {
					l.put( column( side * (half + 2 + bolt[j][0]) ), row( heights[i], 0 ) + bolt[j][1], spark[j % 2], true, unit( (7 - age) / 3.0 ) );
				}
			}
			for (int i = 0; i < 3; i++) {
				int age = (k + i * 9) % 27;
				if (age < 16) l.put( column( 1 - half + i * (half - 1) + age / 4 % 2 ), row( age / 2, 0 ), mote, true, unit( (16 - age) / 6.0 ) );
			}
		}
	},

	CROWN( 9 ) {
		private final int[] tones = inks( 0xFFFBD0, 0xFFE04A, 0xD89A18, 0x7E4E10 );
		private final int gem = ink( 0xD02030 );

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			double fall = unit( t / 0.55 ), base = (tall + 5) * (1 - fall * fall) + (t > 0.55 && t < 0.75 ? 2 : 1);
			double r = half + 1.2 + 3.5 * (1 - smooth( (t - 0.45) / 0.25 ));
			for (int i = 0; i < 240; i++) {
				double angle = 2 * PI * i / 240, z = sin( angle );
				if (cos( angle ) < -1e-9) continue;
				boolean front = z >= 0;
				int x = round( r * cos( angle ) ), y = round( row( base, r * 0.62 * z ) );
				double toPoint = Math.abs( i % 24 / 24.0 - 0.5 );
				int point = toPoint < 0.14 ? 2 : toPoint < 0.3 ? 1 : 0;
				for (int j = 0; j < 3 + point; j++) {
					int tone = j == 0 ? 3 : j == 1 ? 2 : j == 4 ? 0 : 1;
					if (!front) tone = min( 3, tone + 1 );
					l.put( column( x ), y - j, tones[tone], front );
					l.put( column( -x ), y - j, tones[tone], front );
				}
			}
			for (double angle : new double[]{ PI * 0.5, PI * 0.2, PI * 0.8 }) {
				l.put( column( r * cos( angle ) ), round( row( base, r * 0.62 * sin( angle ) ) ) - 1, gem, true );
			}
			if (t >= 0.55 && t < 0.85) {
				double out = (t - 0.55) / 0.3;
				for (int side = -1; side <= 1; side += 2) {
					for (int d = 0; d < 3; d++) l.put( column( side * (half + 4 + out * 5 + d) ), GROUND + 1 + d % 2, tones[1], true, unit( 1.1 - out ) );
				}
			}
			int age = k % 30;
			if (t < 1 || age >= 12) return;
			double angle = PI * (1 - age / 11.0);
			for (int j = 1; j <= 2; j++) l.put( column( r * cos( angle ) ), round( row( base, r * 0.62 * sin( angle ) ) ) - j, tones[0], true );
		}
	},

	HANDS( 9 ) {
		private final int[] tones = inks( 0xDCA4FF, 0x9A55D6, 0x663A9E, 0x4A2A73, 0x2C1448 );
		private static final String SHADES = "cbaed";
		private final String[] grip = { ".eeeeee..", "ebbbccce.", "eabeeeeee", "eabbbbccc", "eaabeeeee", ".eabbbcce", "..eaaeee.", "..eabe...", "..eabe...", ".eaabe...", ".eaabbe..", "eaaabbe.." };
		private final String[] open = { "..c.c..c.", ".eb.b.ebe", ".ebebebe.", ".eabbbbe.", ".eaabbbe.", "..eaabe..", "..eabe...", "..eabe...", "..eabe...", ".eaabe...", ".eaabbe..", "eaaabbe.." };

		@Override
		void paint( PixelLayers l, double t, int k, int half, int tall ) {
			hand( l, t, -1, 0.72, k, half, tall );
			hand( l, t - 0.18, 1, 0.55, k + 11, half, tall );
		}

		private void hand( PixelLayers l, double t, int side, double size, int k, int half, int tall ) {
			double risen = ease( t / 0.5 );
			if (risen <= 0) return;
			int x = MIDDLE + side * (half + 1), y = GROUND + 1, wide = round( 4 * unit( risen * 3 ) );
			for (int d = -wide; d <= wide; d++) {
				l.put( x + d, y + 1, tones[4], true );
				if (Math.abs( d ) == wide) continue;
				l.put( x + d, y, tones[4], false );
				l.put( x + d, y + 2, tones[4], true );
			}
			boolean gripping = t > 0.55;
			String[] art = gripping ? grip : open;
			int squeeze = gripping && k % 24 >= 5 && k % 24 <= 7 ? 1 : 0;
			int height = round( max( 8, min( art.length, round( tall * size ) ) ) * risen );
			for (int j = 0; j < height; j++) {
				for (int i = 0; i < art[j].length(); i++) {
					int tone = SHADES.indexOf( art[j].charAt( i ) );
					if (tone >= 0) l.put( x - side * (i - 3 + (j < 7 ? squeeze : 0)), y - height + 1 + j, tones[tone], true );
				}
			}
		}
	};

	//다 묶일 때까지의 장면 수
	public final int frames;

	Restraint( int frames ) {
		this.frames = frames;
	}

	//t는 묶인 정도(0-1), k는 다 묶인 뒤 지난 장면 수, half는 몸 폭의 절반
	abstract void paint( PixelLayers l, double t, int k, int half, int tall );

	//strands는 몸을 지나는 운명의 실의 줄
	void paint( PixelLayers l, double t, int k, int half, int tall, int strands ) {
		paint( l, t, k, half, tall );
	}

	private static int[] inks( int... rgb ) {
		int[] inks = new int[rgb.length];
		for (int i = 0; i < rgb.length; i++) inks[i] = ink( rgb[i] );
		return inks;
	}

	static double unit( double v ) {
		return max( 0, min( 1, v ) );
	}

	static double ease( double v ) {
		return 1 - Math.pow( 1 - unit( v ), 2.2 );
	}

	static double smooth( double v ) {
		v = unit( v );
		return v * v * (3 - 2 * v);
	}

	static void line( PixelLayers l, double x0, double y0, double x1, double y1, double reach, double sag, int ink, boolean front ) {
		for (int i = 0; i <= 60 && i / 60.0 <= reach; i++) {
			double u = i / 60.0;
			l.put( x0 + (x1 - x0) * u, y0 + (y1 - y0) * u + sag * sin( PI * u ), ink, front );
		}
	}

	//장면마다 같은 조각이 이어서 날도록 씨앗을 고정함
	static void kickUp( PixelLayers l, int x, double t, int[] inks ) {
		Random random = new Random( 3 );
		for (int i = 0; i < 8; i++) {
			double vx = random.nextDouble() * 10 - 5, vy = 4 + random.nextDouble() * 5;
			int ink = inks[random.nextInt( inks.length )];
			double y = vy * t - 11 * t * t;
			if (y >= 0 && t > 0 && t < 1) l.put( column( (i < 4 ? -x : x) + vx * t ), GROUND - y, ink, true, unit( (0.85 - t) / 0.4 ) );
		}
	}
}

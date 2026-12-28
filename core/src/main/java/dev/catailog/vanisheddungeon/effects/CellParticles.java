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

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Texture;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.Game;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.Visual;
import com.watabou.utils.ColorMath;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.terrain.Beats;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Arrays;

//여러 칸에 뿌리는 입자. 하나씩 그리면 수백 번 그리게 되어 휴대폰에서 끊기므로,
//입자가 날아가는 길을 세 가지만 미리 정해 칸마다 하나를 고르고 모든 칸의 입자를 한 번에 그린다
public abstract class CellParticles extends Visual {

	public enum Grain {
		FLAME( 0.6f, 2, -80 ),
		SPARK( 0.35f, 2, 0 ),
		//곧 감전될 칸. 줄기는 옆 칸까지 뻗어 어느 칸인지 헷갈리므로 빛점만 씀
		CHARGE( 0.35f, 2, 0 ),
		SHADOW( 1f, 2, 0 ),
		//지옥불. 불꽃과 모양은 같고 더 붉음
		HELLFIRE( 0.6f, 2, -80 ),
		RAIN( 0.3f, 1, 0 ),
		SNOW( 0.7f, 1, 0 );

		final float life;
		private final float size;
		private final float fall;

		Grain( float life, float size, float fall ) {
			this.life = life;
			this.size = size;
			this.fall = fall;
		}

		private boolean electric() {
			return this == SPARK || this == CHARGE;
		}

		private boolean fiery() {
			return this == FLAME || this == HELLFIRE;
		}

		//불꽃에 섞이는 불티와 연기까지 모두 사라지는 데 걸리는 시간
		final float last() {
			return fiery() ? Math.max( life, EXTRA_LIFE ) : life;
		}

		private float speedX( java.util.Random r ) {
			if (this == SHADOW) return -4 + 8 * r.nextFloat();
			return 0;
		}

		private float speedY( java.util.Random r ) {
			if (this == SHADOW) return -18 - 10 * r.nextFloat();
			return 0;
		}
	}

	private static final int GRAIN = 0, EMBER = 1, SMOKE = 2, DROP = 3, SPIKE = 4, LINE = 5, DOT = 6, STREAK = 7, SPLASH = 8, FLAKE = 9, GUST = 10, WISP = 12, BLOT = 13, KINDS = 16;
	//전기만 줄을 달리 쓴다. 앞의 것은 저마다 길이와 방향이 다른 가닥, 나머지는 빛점
	private static final int BOLTS = 12, BOLT_FRAMES = 6;
	//불꽃 한 무리에 섞이는 모양의 몫. 나머지는 네모
	private static final int[] FLAME_SHAPES = { DROP, SPIKE, LINE, DOT };
	private static final float[] FLAME_SHARES = { 0.2f, 0.15f, 0.15f, 0.2f };
	//불꽃은 입자가 작은 만큼 더 많이 뿌린다
	private static final float FLAME_DENSITY = 1.5f;
	//번갯불은 큰 만큼 덜 뿌린다
	private static final float SPARK_DENSITY = 0.5f;
	//식어 가며 바뀌는 무늬. 숫자가 클수록 먼저 식은 색
	private static final String[][] DROPS = { { ".1.", "101", "101" }, { ".1", "01", "11" }, { "1", "1" } };
	private static final String[][] SPIKES = { { ".1.", "101" }, { ".1", "11" }, { "1" } };
	//비와 눈의 무늬. 숫자는 옅은 정도
	private static final String[] STREAKS = { "2..", ".1.", ".0.", "..0" };
	private static final String[][] SPLASHES = { { "0.0" }, { "0..0" }, { "2..2" } };
	private static final String[] GUSTS = { "21..", "..00" };
	//번개 가닥은 사는 동안 모양을 바꾸며 번쩍이고, 검은 기운은 꼬리를 흔들며 오름. 0은 짙은 색, 1은 옅은 색
	//전기는 SparkParticle과 같은 모습. 흰 가닥과 푸른 가닥이 엇갈리는 줄기와 푸른 테를 두른 빛점
	private static final String[][] bolts = bolts();
	private static final String[][] BLOTS = { { "..00.", ".0110", "01110", "01110", ".000." }, { ".0.", "010", ".0." }, { ".00.", "0110", "0110", ".00." }, { ".0.", "010", ".0." } };
	private static final String[][] WISPS = { { "..1.", ".1..", ".00.", "..0." }, { ".1..", "..1.", ".00.", ".0.." }, { ".1..", ".0..", "..0." } };
	private static final int[] SPARK_COLORS = { 0x4099FF, 0xEBFAFF }, WISP_COLORS = { 0x180822, 0x702C96 };
	private static final float[] FAINT = { 0.95f, 0.75f, 0.5f };
	private static final int RAIN_COLOR = 0xBEE8FF, SNOW_COLOR = 0xFFFFFF;
	//빗줄기가 바닥에 닿는 때와 떨어지는 거리
	private static final float LANDING = 0.75f;
	private static final int FALL = 15, SLANT = 4;
	//눈발이 옆으로 날아가는 거리의 절반
	private static final int DRIFT = 6;
	private static final float EXTRA_LIFE = 1.2f;
	private static final int EMBERS = 3, SMOKES = 2;
	private static final int[] FLAME_COLORS = { 0xFFE696, 0xFFCB50, 0xFAA028, 0xF0741A, 0xDC4C16 };
	private static final float[] FLAME_TIMES = { 0, 0.3f, 0.6f, 0.85f, 1 };
	private static final int[] HELLFIRE_COLORS = { 0xFFE278, 0xFF9628, 0xF44A12, 0xDC280C, 0xB9160A };
	private static final int[] EMBER_COLORS = { 0xFFFABE, 0xFFCD46, 0xF57D19, 0xBE280F, 0x460A0A };
	private static final float[] EMBER_TIMES = { 0, 0.22f, 0.5f, 0.8f, 1 };

	//식어 가며 바뀌는 색
	private static int cooling( int[] colors, float[] times, float age ) {
		age = Math.min( age, 1 );
		int i = 1;
		while (i < times.length - 1 && age > times[i]) i++;
		return ColorMath.interpolate( colors[i - 1], colors[i], (age - times[i - 1]) / (times[i] - times[i - 1]) );
	}

	//무늬 없이 한 색인 종류면 null
	private String[] pattern( int kind, float p ) {
		if (grain.electric()) return kind < BOLTS ? bolts[kind * BOLT_FRAMES + (int) (p * (BOLT_FRAMES - 0.01f))] : BLOTS[(int) (p * 5.99f) % BLOTS.length];
		if (kind == STREAK) return STREAKS;
		if (kind == GUST) return GUSTS;
		if (kind == WISP) return WISPS[(int) (p * 5.99f) % WISPS.length];
		if (kind != DROP && kind != SPIKE && kind != SPLASH) return null;
		return (kind == DROP ? DROPS : kind == SPIKE ? SPIKES : SPLASHES)[stage( p )];
	}

	//SparkParticle의 줄기처럼 가운데를 옆으로 밀며 거듭 나눠 꺾은 흰 가닥과 푸른 가닥. 장면마다 다시 꺾인다
	private static String[][] bolts() {
		String[][] all = new String[BOLTS * BOLT_FRAMES][];
		java.util.Random r = Beats.seeded( "CellParticles bolts", 0 );
		for (int i = 0; i < BOLTS; i++) {
			double way = Math.PI * i / BOLTS;
			float reach = 3.5f + 4 * r.nextFloat(), dx = reach * (float) Math.cos( way ), dy = reach * (float) Math.sin( way );
			for (int f = 0; f < BOLT_FRAMES; f++) {
				char[][] dots = new char[16][16];
				for (char[] row : dots) Arrays.fill( row, '.' );
				strand( dots, '0', 8 - dx, 8 - dy, 8 + dx, 8 + dy, 0.34f, r );
				strand( dots, '1', 8 - dx, 8 - dy, 8 + dx, 8 + dy, 0.26f, r );
				all[i * BOLT_FRAMES + f] = new String[16];
				for (int y = 0; y < 16; y++) all[i * BOLT_FRAMES + f][y] = new String( dots[y] );
			}
		}
		return all;
	}

	private static void strand( char[][] dots, char mark, float x1, float y1, float x2, float y2, float bend, java.util.Random r ) {
		if (Math.hypot( x2 - x1, y2 - y1 ) > 3) {
			float off = bend * (2 * r.nextFloat() - 1);
			float x = (x1 + x2) / 2 - (y2 - y1) * off, y = (y1 + y2) / 2 + (x2 - x1) * off;
			strand( dots, mark, x1, y1, x, y, bend, r );
			strand( dots, mark, x, y, x2, y2, bend, r );
			return;
		}
		int steps = Math.max( 1, Math.round( Math.max( Math.abs( x2 - x1 ), Math.abs( y2 - y1 ) ) ) );
		for (int s = 0; s <= steps; s++) {
			int x = Math.round( x1 + (x2 - x1) * s / steps ), y = Math.round( y1 + (y2 - y1) * s / steps );
			if (x >= 0 && y >= 0 && x < 16 && y < 16) dots[y][x] = mark;
		}
	}

	private int[] hot() {
		return grain == Grain.HELLFIRE ? HELLFIRE_COLORS : FLAME_COLORS;
	}

	//나타나고 사라질 때 옅어짐
	private static float swell( float p ) {
		return Math.min( 1, 4 * Math.min( p, 1 - p ) );
	}

	private static int stage( float p ) {
		return p > 0.6f ? 0 : p > 0.25f ? 1 : 2;
	}

	private int color( int kind, float p ) {
		if (kind == EMBER) return cooling( EMBER_COLORS, EMBER_TIMES, 0.2f + 0.7f * (1 - p) ) << 8 | (p > 0.1f ? 0xFF : 0);
		if (kind == SMOKE) return 0x282628 << 8 | (p < 0.85f ? Math.round( 0.35f * p * 255 ) : 0);
		if (grain.fiery()) return cooling( hot(), FLAME_TIMES, 1 - p ) << 8 | 0xFF;
		if (grain == Grain.SNOW) return SNOW_COLOR << 8 | Math.round( 255 * swell( p ) );
		return SPARK_COLORS[1] << 8 | 0xFF;
	}

	//무늬에서 (x, y) 점의 색. 무늬가 없는 것은 칸 전체가 한 색
	private int color( int kind, float p, int x, int y ) {
		String[] rows = pattern( kind, p );
		if (rows == null) return color( kind, p );
		if (y >= rows.length || x >= rows[y].length() || rows[y].charAt( x ) == '.') return 0;
		if (grain.electric()) {
			boolean core = rows[y].charAt( x ) == '1';
			return SPARK_COLORS[core ? 1 : 0] << 8 | Math.round( 255 * Math.min( 1, 2 * p ) * (core ? 1 : kind < BOLTS ? 0.8f : 0.55f) );
		}
		if (kind == STREAK || kind == SPLASH) return RAIN_COLOR << 8 | Math.round( 255 * FAINT[rows[y].charAt( x ) - '0'] );
		if (kind == GUST) return SNOW_COLOR << 8 | Math.round( 255 * FAINT[rows[y].charAt( x ) - '0'] * swell( p ) );
		if (kind == WISP) return WISP_COLORS[rows[y].charAt( x ) - '0'] << 8 | Math.round( 255 * swell( p ) );
		return cooling( hot(), FLAME_TIMES, 0.85f * (1 - p) + 0.25f * (rows[y].charAt( x ) - '0') ) << 8 | 0xFF;
	}

	private static final int SHADES = 32;
	//색 그림에서 한 색이 차지하는 칸의 크기
	private final int box;
	private static final int SIZE = DungeonTilemap.SIZE;
	//인덱스가 모자라지 않게 막는 한도
	private static final int MOST = 16000;

	protected final Grain grain;
	private final SmartTexture colors;
	//박자마다 입자의 { 태어나는 때, 자리, 속도, 종류, 남보다 일찍 식는 만큼 }
	private final float[][][] paths = new float[Beats.VARIANTS][][];
	private final float loop;
	private final boolean endless;
	//칸마다 뿌리기 시작한 때와 그친 때. 남은 입자가 사라지기 전에 다시 뿌리면 앞의 것도 끝까지 보인다
	private final float[] from, until, lastFrom, lastUntil;
	protected float time = 0;

	private FloatBuffer quads;
	private Vertexbuffer buffer;

	//한 칸에 count개를 spread초에 걸쳐 뿌림. endless면 그칠 때까지 되풀이함
	protected CellParticles( Grain grain, int count, float spread, boolean endless ) {
		super( 0, 0, 0, 0 );
		this.grain = grain;
		this.endless = endless;
		box = grain.electric() ? 16 : 8;
		loop = Math.max( spread, grain.last() ) * (endless ? 1 : 2);
		if (grain.fiery()) count = Math.round( count * FLAME_DENSITY );
		if (grain == Grain.SPARK) count = Math.round( count * SPARK_DENSITY );
		int rounds = endless ? Math.round( loop / EXTRA_LIFE ) : 1;
		int embers = grain.fiery() ? EMBERS * rounds : 0;
		int smokes = grain.fiery() ? SMOKES * rounds : 0;
		for (int v = 0; v < paths.length; v++) {
			java.util.Random r = Beats.seeded( "CellParticles " + grain, v );
			paths[v] = new float[count + embers + smokes][];
			for (int i = 0; i < count; i++) {
				paths[v][i] = new float[]{ spread * i / count, r.nextFloat() * SIZE, r.nextFloat() * SIZE, grain.speedX( r ), grain.speedY( r ), GRAIN, 0 };
				if (grain.fiery()) dress( paths[v][i], r );
				if (grain == Grain.SPARK) paths[v][i][5] = i % 3 == 0 ? r.nextInt( BOLTS ) : BLOT;
				if (grain == Grain.CHARGE) paths[v][i][5] = BLOT;
				if (grain == Grain.SHADOW) paths[v][i][5] = WISP;
				if (grain == Grain.RAIN) paths[v][i][5] = STREAK;
				if (grain == Grain.SNOW) {
					paths[v][i][3] = DRIFT * 2 / grain.life;
					paths[v][i][4] = 5 + 5 * r.nextFloat();
					if (i % 3 != 0) paths[v][i][5] = i % 3 == 1 ? GUST : FLAKE;
				}
			}
			for (int i = 0; i < embers; i++) {
				paths[v][count + i] = new float[]{ spread * i / embers, r.nextFloat() * SIZE, r.nextFloat() * SIZE, 0, -22, EMBER, 0 };
			}
			for (int i = 0; i < smokes; i++) {
				paths[v][count + embers + i] = new float[]{ spread * i / smokes, r.nextFloat() * SIZE, r.nextFloat() * SIZE - 14, 3, -14, SMOKE, 0 };
			}
		}
		from = new float[Dungeon.level.length()];
		until = new float[Dungeon.level.length()];
		lastFrom = new float[Dungeon.level.length()];
		lastUntil = new float[Dungeon.level.length()];
		Arrays.fill( until, Float.NEGATIVE_INFINITY );
		Arrays.fill( lastUntil, Float.NEGATIVE_INFINITY );
		colors = colors();
		//칸마다 화면 밖을 가리지 않음
		width = Dungeon.level.width() * SIZE;
		height = Dungeon.level.height() * SIZE;
	}

	private static void dress( float[] path, java.util.Random r ) {
		float share = r.nextFloat();
		for (int i = 0; i < FLAME_SHAPES.length; i++) {
			share -= FLAME_SHARES[i];
			if (share < 0) {
				path[5] = FLAME_SHAPES[i];
				break;
			}
		}
		if (path[5] != DROP && path[5] != SPIKE) path[6] = (r.nextFloat() - 0.5f) * 0.2f;
	}

	private SmartTexture colors() {
		String key = "CellParticles " + grain;
		if (TextureCache.contains( key )) return TextureCache.get( key );
		SmartTexture texture = TextureCache.create( key, SHADES * box, KINDS * box );
		texture.filter( Texture.NEAREST, Texture.NEAREST );
		texture.bitmap.setBlending( Pixmap.Blending.None );
		for (int kind = 0; kind < KINDS; kind++) {
			for (int i = 0; i < SHADES * box * box; i++) {
				int shade = i / (box * box), x = i % box, y = i / box % box;
				texture.bitmap.drawPixel( shade * box + x, kind * box + y, color( kind, (shade + 0.5f) / SHADES, x, y ) );
			}
		}
		texture.bitmap( texture.bitmap );
		return texture;
	}

	protected void pour( int cell, boolean on ) {
		boolean was = until[cell] == Float.POSITIVE_INFINITY;
		if (on && !was) {
			lastFrom[cell] = from[cell];
			lastUntil[cell] = until[cell];
			from[cell] = time;
			until[cell] = Float.POSITIVE_INFINITY;
		} else if (!on && was) {
			until[cell] = time;
		}
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
	}

	@Override
	public void draw() {
		if (Dungeon.level == null || Dungeon.level.length() != until.length) return;
		int count = build();
		if (count == 0) return;
		super.draw();
		NoosaScript script = NoosaScript.get();
		colors.bind();
		script.camera( camera() );
		script.uModel.valueM4( matrix );
		script.lighting( rm, gm, bm, am, ra, ga, ba, aa );
		script.drawQuadSet( buffer, count, 0 );
	}

	private int build() {
		int cells = 0;
		for (float end : until) if (end + grain.last() > time) cells++;
		if (cells == 0) return 0;
		int most = Math.min( MOST, cells * paths[0].length );
		if (quads == null || quads.capacity() < most * 16) {
			quads = Quad.createSet( most );
			if (buffer != null) buffer.delete();
			buffer = null;
		}
		((Buffer) quads).clear();
		float[] quad = new float[16];
		int w = Dungeon.level.width(), count = 0;
		for (int cell = 0; cell < until.length; cell++) {
			if (until[cell] + grain.last() <= time) continue;
			int mix = Beats.scatter( cell );
			boolean flip = (mix / Beats.VARIANTS) % 2 == 0;
			//되풀이하는 것은 칸마다 다른 때에서 시작
			float shift = endless ? loop * (mix % 11) / 11 : 0;
			for (float[] path : paths[mix % Beats.VARIANTS]) {
				float age = ((time + shift - path[0]) % loop + loop) % loop;
				float born = time - age;
				int kind = (int) path[5];
				boolean extra = kind == EMBER || kind == SMOKE;
				float life = extra ? EXTRA_LIFE : grain.life;
				boolean poured = born >= from[cell] && born < until[cell] || born >= lastFrom[cell] && born < lastUntil[cell];
				if (age >= life || !poured || count == most) continue;
				float p = 1 - age / life;
				if (grain == Grain.RAIN || grain == Grain.SNOW) {
					put( quad, weather( kind, p ), p, cell % w * SIZE + (path[1] + mix / 7) % SIZE + path[3] * age, cell / w * SIZE + (path[2] + mix / 5) % SIZE + path[4] * age );
					count++;
					continue;
				}
				float side = (path[1] + mix / 7) % SIZE + path[3] * age;
				float x = cell % w * SIZE + (flip ? SIZE - side : side) + 0.5f;
				float y = cell / w * SIZE + (path[2] + mix / 5) % SIZE + (path[4] + (extra ? 0 : grain.fall) * age / 2) * age + 0.5f;
				int step = (int) (Math.max( 0, Math.min( 1, p - path[6] ) ) * (SHADES - 1));
				float shade = (step + 0.5f) / SHADES, row = (kind + 0.5f) / KINDS;
				//픽셀에 맞춰야 던전 그림과 어울림
				String[] rows = pattern( kind, (step + 0.5f) / SHADES );
				boolean patterned = rows != null;
				int wide = patterned ? rows[0].length()
						: kind == SMOKE ? 2 + Math.round( 2 * (1 - p) )
						: kind == GRAIN ? Math.max( 1, Math.round( grain.size * p ) ) : 1;
				int tall = patterned ? rows.length : kind == LINE ? 3 - stage( p ) : wide;
				float sway = kind == EMBER ? 3 * (float) Math.sin( age * 6 + path[1] )
						: kind == SMOKE || !grain.fiery() ? 0 : 1.2f * (1 - p) * (float) Math.sin( age * 14 + path[1] );
				int left = Math.round( x + sway - wide / 2f ), top = Math.round( y - tall / 2f );
				if (patterned) {
					float u = (float) step / SHADES, v = (float) kind / KINDS;
					Quad.fill( quad, left, left + wide, top, top + tall,
							u, u + (float) wide / (SHADES * box), v, v + (float) tall / (KINDS * box) );
				} else {
					Quad.fill( quad, left, left + wide, top, top + tall, shade, shade, row, row );
				}
				quads.put( quad );
				count++;
			}
		}
		((Buffer) quads).flip();
		if (count == 0) return 0;
		if (buffer == null) buffer = new Vertexbuffer( quads );
		else buffer.updateVertices( quads );
		return count;
	}

	private static int weather( int kind, float p ) {
		return kind == STREAK && 1 - p >= LANDING ? SPLASH : kind;
	}

	//(x, y)는 비가 떨어질 자리, 눈이 지나는 자리. 바람이 한쪽으로 불어 칸마다 뒤집지 않음
	private void put( float[] quad, int kind, float p, float x, float y ) {
		if (kind == STREAK) {
			float left = 1 - (1 - p) / LANDING;
			x -= left * SLANT + 2;
			y -= left * FALL + 3;
		} else if (kind == SPLASH) {
			//바닥에 닿은 뒤의 시간만으로 다시 셈
			p /= 1 - LANDING;
			x -= p > 0.6f ? 1 : 2;
			y -= p > 0.6f ? 0 : 1;
		} else {
			x -= DRIFT;
		}
		int step = (int) (Math.max( 0, Math.min( 1, p ) ) * (SHADES - 1));
		String[] rows = pattern( kind, (step + 0.5f) / SHADES );
		int wide = rows == null ? kind == FLAKE ? 2 : 1 : rows[0].length(), tall = rows == null ? wide : rows.length;
		int left = Math.round( x ), top = Math.round( y );
		float u = (float) step / SHADES, v = (float) kind / KINDS;
		Quad.fill( quad, left, left + wide, top, top + tall, u, u + (float) wide / (SHADES * box), v, v + (float) tall / (KINDS * box) );
		quads.put( quad );
	}

	@Override
	public void destroy() {
		super.destroy();
		if (buffer != null) buffer.delete();
		buffer = null;
	}
}

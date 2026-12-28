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
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PointF;
import java.util.Arrays;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.terrain.Beats;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.tiles.DrawnLiquid;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.TerrainFeaturesTilemap;

//물 칸의 한 변에서 낭떠러지로 떨어지는 폭포. 물색마다 움직이는 그림을 세 박자로 한 번만 만들어 두고 한 변을 한 번에 그린다
public class Waterfall extends Image {

	private static final int SIZE = DungeonTilemap.SIZE;
	private static final int FRAMES = 40;
	private static final float LOOP = 2f;
	//한 장면의 크기. 물보라가 옆 칸(MARGIN)과 물이 넘어가는 턱 너머(LIP)까지 번지게 넓힌다
	private static final int MARGIN = 3, LIP = 9, FALL = 22, WIDE = MARGIN + SIZE + LIP, TALL = LIP + FALL;
	//낭떠러지가 보이도록 물줄기가 다 옅어지는 깊이
	private static final float GONE = 17;
	//앞에서 본 것(깊은 것, 바로 아래에 바닥이 있는 것), 옆에서 본 것(아래로 이어지는 것, 깊은 것, 바로 아래에 바닥이 있는 것), 뒤에서 본 것(물줄기는 안 보이고 물보라만 올라온다)
	private static final int FRONT = 0, FRONT_SHORT = 1, SIDE_ON = 2, SIDE = 3, SIDE_SHORT = 4, BACK = 5, KINDS = 6;
	//뒤에서 본 것의 한 장면에서 물이 넘어가는 턱의 높이와 턱 앞의 물까지 번지는 폭
	private static final int EDGE = 16, NEAR = 4;

	private final int pos, into;
	private final int variant;
	private final float shift;
	private String water;
	private float time;
	//into와 그 아래 칸에 매달린 장애물의 그림. 장면마다 새로 만들지 않는다
	private final Image[] hung = new Image[2];
	private final int[] hungVisual = { -1, -1 };

	public Waterfall( int pos, int into ) {
		this.pos = pos;
		this.into = into;
		variant = Beats.scatter( pos ) % Beats.VARIANTS;
		//위아래로 이어진 옆 폭포는 박자가 같아야 물줄기가 끊기지 않는다
		shift = LOOP * (Beats.scatter( side() ? pos % Dungeon.level.width() : pos ) % 7) / 7;
		PointF p = DungeonTilemap.tileToWorld( into );
		x = p.x;
		y = p.y;
		if (side()) flipHorizontal = into == pos + 1;
		show();
	}

	private boolean side() {
		return Math.abs( into - pos ) == 1;
	}

	private boolean back() {
		return into == pos - Dungeon.level.width();
	}

	private static boolean falls( int cell ) {
		return cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.opensToChasm( cell );
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		show();
	}

	@Override
	public void draw() {
		super.draw();
		if (back()) return;
		//낭떠러지 위에 매달린 장애물은 물줄기 앞에 있다
		hanging( 0, into );
		if (height > LIP + SIZE) hanging( 1, into + Dungeon.level.width() );
	}

	private void hanging( int which, int cell ) {
		TerrainFeaturesTilemap obstacles = TerrainFeaturesTilemap.current();
		int visual = obstacles == null || !Level.obstacle( Dungeon.level.map[cell] ) ? -1 : obstacles.visualAt( cell );
		if (visual != hungVisual[which]) {
			hungVisual[which] = visual;
			if (hung[which] != null) hung[which].destroy();
			hung[which] = visual == -1 ? null : obstacles.image( cell % Dungeon.level.width(), cell / Dungeon.level.width() );
			if (hung[which] != null) hung[which].point( DungeonTilemap.tileToWorld( cell ) );
		}
		if (hung[which] == null) return;
		hung[which].camera = camera();
		hung[which].draw();
	}

	@Override
	public void destroy() {
		super.destroy();
		for (Image image : hung) if (image != null) image.destroy();
	}

	private void show() {
		Level level = Dungeon.level;
		String now = DrawnLiquid.tex( pos );
		if (!now.equals( water )) texture( sheet( water = now ) );
		int w = level.width();
		boolean deep = falls( into + w );
		int kind = back() ? BACK : !side() ? deep ? FRONT : FRONT_SHORT
				: !deep ? SIDE_SHORT : level.wet( pos + w ) ? SIDE_ON : SIDE;
		int left = 0, right = SIZE, top = 0, bottom = kind == BACK ? EDGE + NEAR : LIP + depth( kind );
		if (side()) {
			right += LIP;
			//턱의 물보라가 위 칸의 벽이나 바닥을 덮지 않는다
			if (!falls( into - w ) || !level.wet( pos - w )) top = LIP;
		} else {
			if (falls( into - 1 ) && level.wet( pos - 1 )) left = -MARGIN;
			if (falls( into + 1 ) && level.wet( pos + 1 )) right += MARGIN;
		}
		int frame = (int) ((time + shift) / LOOP * FRAMES) % FRAMES;
		int u = frame * WIDE + MARGIN, v = (kind * Beats.VARIANTS + variant) * TALL;
		frame( u + left, v + top, right - left, bottom - top );
		PointF p = DungeonTilemap.tileToWorld( into );
		x = p.x + (flipHorizontal ? SIZE - right : left);
		y = kind == BACK ? p.y + SIZE - EDGE : p.y - LIP + top;
	}

	public static int waterColor( String tex ) {
		SmartTexture art = TextureCache.get( tex );
		int r = 0, g = 0, b = 0, count = 0;
		for (int x = 0; x < art.width; x += 2) {
			for (int y = 0; y < art.height; y += 2) {
				int c = art.getPixel( x, y );
				if (c >>> 24 == 0) continue;
				r += c >> 16 & 0xFF;
				g += c >> 8 & 0xFF;
				b += c & 0xFF;
				count++;
			}
		}
		return count == 0 ? 0xFFFFFF : r / count << 16 | g / count << 8 | b / count;
	}

	private static SmartTexture sheet( String water ) {
		String key = "Waterfall " + water;
		if (TextureCache.contains( key )) return TextureCache.get( key );
		int base = waterColor( water );
		int[] tones = { ColorMath.interpolate( base, 0xFFFFFF, 0.05f ), ColorMath.interpolate( base, 0xFFFFFF, 0.2f ), ColorMath.interpolate( base, 0xFFFFFF, 0.42f ) };
		SmartTexture texture = TextureCache.create( key, FRAMES * WIDE, KINDS * Beats.VARIANTS * TALL );
		texture.filter( Texture.NEAREST, Texture.NEAREST );
		texture.bitmap.setBlending( Pixmap.Blending.None );
		for (int kind = 0; kind < KINDS; kind++) {
			for (int v = 0; v < Beats.VARIANTS; v++) {
				//옆 폭포의 물줄기는 위아래 칸과 이어지므로 모두 같고 물보라만 다르다
				int[][] threads = threads( kind, side( kind ) ? 0 : v );
				float[][] beads = spray( kind, v, "drops", 8 ), puffs = spray( kind, v, "puffs", 14 );
				for (int f = 0; f < FRAMES; f++) {
					float[][] alpha = new float[WIDE][TALL];
					int[][] color = new int[WIDE][TALL];
					if (kind != BACK) fall( kind, threads, f, tones, color, alpha );
					mist( kind, puffs, f, ColorMath.interpolate( tones[2], 0xFFFFFF, 0.25f ), color, alpha );
					drops( kind, beads, f, ColorMath.interpolate( tones[2], 0xFFFFFF, 0.5f ), color, alpha );
					int left = f * WIDE, top = (kind * Beats.VARIANTS + v) * TALL;
					for (int x = 0; x < WIDE; x++) {
						for (int y = 0; y < TALL; y++) {
							texture.bitmap.drawPixel( left + x, top + y, color[x][y] << 8 | Math.round( 255 * alpha[x][y] ) );
						}
					}
				}
			}
		}
		texture.bitmap( texture.bitmap );
		return texture;
	}

	private static boolean side( int kind ) {
		return kind >= SIDE_ON && kind <= SIDE_SHORT;
	}

	private static int depth( int kind ) {
		return kind == FRONT || kind == SIDE ? FALL : SIZE;
	}

	//세로줄마다 위에서 아래로 되풀이되는 밝기. 1에서 3은 어두운 물에서 흰 물
	private static int[][] threads( int kind, int variant ) {
		int[][] all = new int[SIZE][SIZE];
		java.util.Random r = Beats.seeded( "Waterfall threads " + side( kind ), variant );
		for (int x = 0; x < SIZE; x++) {
			Arrays.fill( all[x], 1 );
			for (int k = 0; k < 2; k++) {
				int from = r.nextInt( SIZE ), length = 3 + r.nextInt( 6 ), tone = 2 + r.nextInt( 2 );
				for (int i = 0; i < length; i++) all[x][(from + i) % SIZE] = i == 0 || i == length - 1 ? Math.max( 1, tone - 1 ) : tone;
			}
		}
		return all;
	}

	private static void fall( int kind, int[][] threads, int f, int[] tones, int[][] color, float[][] alpha ) {
		int depth = depth( kind );
		//한 바퀴에 무늬가 정수 번 지나가야 처음과 끝이 이어진다
		float moved = 4f * SIZE * f / FRAMES;
		for (int x = 0; x < SIZE; x++) {
			float thin = 1;
			if (side( kind )) {
				int away = SIZE - 1 - x;
				if (away > 4) continue;
				thin = 1 - 0.2f * away;
			}
			for (int y = 0; y < depth; y++) {
				//떨어질수록 빨라져 줄기가 길게 늘어짐
				float along = side( kind ) ? y : 5.6f * (float) Math.sqrt( y + 4 );
				int tone = threads[x][Math.floorMod( (int) Math.floor( along - moved ), SIZE )];
				float fade = kind == SIDE_ON ? 1 : Math.max( 0, 1 - y / GONE );
				color[x + MARGIN][y + LIP] = tones[tone - 1];
				alpha[x + MARGIN][y + LIP] = fade * thin * (tone == 1 ? 0.6f : tone == 2 ? 0.75f : 0.85f);
			}
		}
	}

	//{ 태어나는 때, x, y, 옆으로 가는 속도, 크기 }. 물이 낭떠러지로 넘어가는 턱에서 인다
	private static float[][] spray( int kind, int variant, String name, int count ) {
		java.util.Random r = Beats.seeded( "Waterfall " + name + side( kind ), variant );
		boolean puff = name.equals( "puffs" );
		float[][] all = new float[count][];
		for (int i = 0; i < count; i++) {
			float along = (i * 5 % count + r.nextFloat()) / count, off = r.nextFloat() * 3 - 1;
			float x = side( kind ) ? MARGIN + SIZE + off - 1 : MARGIN + SIZE * along;
			float y = kind == BACK ? EDGE + off + 1 : LIP + (side( kind ) ? SIZE * along + 2 : off);
			float way = side( kind ) ? puff ? -1 : r.nextInt( 3 ) == 0 ? 1 : -1 : r.nextBoolean() ? 1 : -1;
			all[i] = new float[]{ LOOP * (i + r.nextFloat() * 0.8f) / count, x, y, way * (puff ? 1 + 2 * r.nextFloat() : 5 + 8 * r.nextFloat()), 2 + 1.4f * r.nextFloat() };
		}
		return all;
	}

	private static void mist( int kind, float[][] puffs, int f, int tone, int[][] color, float[][] alpha ) {
		float life = 1.1f;
		for (float[] p : puffs) {
			float age = (LOOP * f / FRAMES - p[0] + LOOP) % LOOP;
			if (age >= life) continue;
			float q = age / life, size = p[4] * (0.6f + 0.6f * q), cx = p[1] + p[3] * age, cy = p[2] - (kind == BACK ? 6 : 3) * age;
			float strong = 0.5f * (float) Math.sin( Math.PI * q );
			for (int x = Math.max( 0, (int) (cx - size) ); x < Math.min( WIDE, cx + size ); x++) {
				for (int y = Math.max( 0, (int) (cy - size) ); y < Math.min( TALL, cy + size ); y++) {
					double far = Math.hypot( x + 0.5 - cx, y + 0.5 - cy );
					if (far < size) over( color, alpha, x, y, tone, far < size - 1.2f ? strong : strong * 0.55f );
				}
			}
		}
	}

	private static void drops( int kind, float[][] drops, int f, int tone, int[][] color, float[][] alpha ) {
		float life = 0.5f;
		for (float[] p : drops) {
			float age = (LOOP * f / FRAMES - p[0] + LOOP) % LOOP;
			if (age >= life) continue;
			int x = Math.round( p[1] + p[3] * age ), y = Math.round( p[2] - (kind == BACK ? 46 : 30) * age + (kind == BACK ? 92 : 62) * age * age );
			if (x >= 0 && y >= 0 && x < WIDE && y < TALL) over( color, alpha, x, y, tone, 0.95f * Math.min( 1, 3 * (1 - age / life) ) );
		}
	}

	private static void over( int[][] color, float[][] alpha, int x, int y, int tone, float strong ) {
		float sum = strong + alpha[x][y] * (1 - strong);
		if (sum <= 0) return;
		color[x][y] = alpha[x][y] == 0 ? tone : ColorMath.interpolate( color[x][y], tone, strong / sum );
		alpha[x][y] = sum;
	}
}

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

import dev.catailog.vanisheddungeon.effects.classic.ClassicSpeck;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Texture;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.Visual;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;

import java.nio.ByteBuffer;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;

//공중에 떠도는 가스 뭉치. 입자를 하나씩 그리면 수백 번 그리게 되어 휴대폰에서 끊기므로,
//뭉치마다의 자리와 모양을 칸과 시간에서 바로 셈해 화면에 보이는 것을 한 번에 그린다
public class GasPuffs extends Visual {

	public enum Gas {
		TOXIC( ClassicSpeck.TOXIC, 0.4f, false, 1, 0x50FF60 ),
		PARALYTIC( ClassicSpeck.PARALYSIS, 0.4f, false, 1, 0xFFF030 ),
		CORROSIVE( ClassicSpeck.CORROSION, 0.4f, false, 1, 0xFF8618 ),
		STENCH( ClassicSpeck.STENCH, 0.4f, false, 1.2f, 0x005A00 ),
		SMOKE( ClassicSpeck.SMOKE, 0.1f, false, 1.6f, 0x1C1C20 ),
		//속의 적이 비쳐 보여야 함
		SMOG( ClassicSpeck.SMOG, 0.1f, false, 0.7f, 0xA0A0A0 ),
		VERTIGO( ClassicSpeck.CONFUSION, 0.4f, true, 1, 0x5FA8FF, 0x8C6BFF, 0xD070FF, 0xFF78C8, 0xFF9696, 0xF0E080, 0x8CF0A0, 0x60E6E0 ),
		BEWILDER( ClassicSpeck.BEWILDER, 0.4f, false, 1.1f, 0x8A48D8 ),
		COOLING( ClassicSpeck.COOLING, 0.3f, false, 1.1f, 0x9FE4F4 ),
		SLUGGISH( ClassicSpeck.SLUGGISH, 0.6f, false, 1.2f, 0xA08458 ),
		//광란 가스는 현기증 가스의 한 종류지만 무엇인지 바로 알아보도록 붉은 색만 쓴다
		BEDLAM( ClassicSpeck.BEDLAM, 0.4f, true, 1, 0xFF3848, 0xD01848, 0xFF6A6A, 0xE8309A ),
		MIRAGE( ClassicSpeck.MIRAGE, 0.4f, false, 1.1f, 0x5C94F0, 0x2C5CC0 ),
		HEALING( ClassicSpeck.MIST, 0.4f, true, 0.6f, 0xFFB0D0 ),
		STORM( ClassicSpeck.STORM, 0.4f, false, 1, 0x709CB0 ),
		BLIZZARD( ClassicSpeck.BLIZZARD, 0.4f, true, 0.9f, 0xDCEEFF ),
		INFERNO( ClassicSpeck.INFERNO, 0.4f, true, 1.1f, 0xE03A10 ),
		DARK( ClassicSpeck.SMOKE, 0.1f, false, 1.7f, 0x170D26 );

		//예전 모습의 입자, 뿌리는 간격, 더해 그리는지
		private final int speck;
		private final float interval;
		private final boolean light;
		private final float strength;
		//여럿이면 뭉치마다 하나씩 고름
		private final int[] colors;

		Gas( int speck, float interval, boolean light, float strength, int... colors ) {
			this.speck = speck;
			this.interval = interval;
			this.light = light;
			this.strength = strength;
			this.colors = colors;
		}
	}

	private static final int SIZE = DungeonTilemap.SIZE;
	//시트의 가로는 나이, 세로는 모양의 가짓수. 텍스처에는 짙기 단계마다 한 벌씩 만들어 둔다
	private static final int CELL = 16, AGES = 8, SHAPES = 4, ALPHAS = 12;
	private static final int EDGE = 160;
	private static final float DENSEST = 0.38f;
	//한 칸에 떠 있는 뭉치의 수. 2와 3으로 나뉘어야 겹친 가스가 고르게 나눠 맡음
	private static final int SLOTS = 6;
	private static final float SHORTEST = 2, LONGEST = 3.2f, FADE_TIME = 0.5f;
	//바닥이 아니라 공중에 있어 보이게 띄우는 높이와 사는 동안 오르는 거리
	private static final float RAISED = 5, RISE = 5, SWAY = 2.5f;
	private static final float TURN = 0.6f;
	//감속 안개는 눈에 띄게 느리게 흐른다
	private static final float HEAVY = 2.5f;
	private static final float FRAME_TIME = 1 / 30f;
	//인덱스가 모자라지 않게 막는 한도
	private static final int MOST = 16000;

	//화면에 있는 가스들. 겹친 칸을 나눠 맡으려면 서로를 알아야 함
	private static final ArrayList<GasPuffs> SHOWN = new ArrayList<>();

	private final Blob blob;
	private final Gas gas;
	private final boolean alone;
	private final SmartTexture texture;
	//뭉치마다 짙어진 정도
	private final float[] filled;
	private final float[] quad = new float[16];

	private FloatBuffer quads;
	private Vertexbuffer buffer;
	private int count;
	//색마다 버퍼에서 시작하는 곳. 색이 바뀔 때마다 한 번씩 그린다
	private final int[] starts;
	private float time = 0, built = -1;
	private float updatedAt;

	public static void fill( BlobEmitter emitter, Blob blob, Gas gas ) {
		fill( emitter, blob, gas, gas.interval );
	}

	public static void fill( BlobEmitter emitter, Blob blob, Gas gas, float classicInterval ) {
		if (EffectLook.classic()) emitter.pour( ClassicSpeck.factory( gas.speck, gas.light ), classicInterval );
		//타이틀의 설정에서 여는 미리보기에는 층이 없다
		else if (Dungeon.level != null) emitter.add( new GasPuffs( blob, gas ) );
	}

	//작은 지도에 따로 보여 주는 가스. 뒤에서 멈춰 있는 판의 가스와 칸을 나눠 맡지 않는다
	public static Visual sample( Blob blob, Level level, Gas gas ) {
		return new GasPuffs( blob, gas, level, true );
	}

	private GasPuffs( Blob blob, Gas gas ) {
		this( blob, gas, Dungeon.level, false );
	}

	private GasPuffs( Blob blob, Gas gas, Level level, boolean alone ) {
		super( 0, 0, 0, 0 );
		this.blob = blob;
		this.gas = gas;
		this.alone = alone;
		texture = texture();
		starts = new int[gas.colors.length + 1];
		filled = new float[level.length() * SLOTS];
		//화면 밖의 칸은 버퍼를 만들 때 거름
		width = level.width() * SIZE;
		height = level.height() * SIZE;
	}

	private static SmartTexture texture() {
		String key = "GasPuffs";
		if (TextureCache.contains( key )) return TextureCache.get( key );
		return texture( key, TextureCache.get( Assets.Effects.GAS_PUFFS ).bitmap );
	}

	private static SmartTexture texture( String key, Pixmap sheet ) {
		int w = AGES * SHAPES * CELL;
		//밝기와 짙기만 있으면 되므로 네 배로 큰 RGBA를 쓰지 않음
		SmartTexture texture = TextureCache.create( key, w, ALPHAS * CELL, Pixmap.Format.LuminanceAlpha );
		texture.filter( Texture.NEAREST, Texture.NEAREST );
		ByteBuffer pixels = texture.bitmap.getPixels();
		texture.bitmap.setBlending( Pixmap.Blending.None );
		texture.bitmap.setColor( 0 );
		texture.bitmap.fill();
		for (int y = 0; y < SHAPES * CELL; y++) {
			for (int x = 0; x < AGES * CELL; x++) {
				int pixel = sheet.getPixel( x, y );
				if ((pixel & 0xFF) == 0) continue;
				int shade = pixel >>> 24;
				boolean edge = shade < EDGE;
				for (int a = 0; a < ALPHAS; a++) {
					int at = ((a * CELL + y % CELL) * w + y / CELL * AGES * CELL + x) * 2;
					pixels.put( at, (byte) (edge ? 230 : shade) );
					pixels.put( at + 1, (byte) Math.round( 255 * DENSEST * (edge ? 0.5f : 1) * (a + 1) / ALPHAS ) );
				}
			}
		}
		texture.bitmap( texture.bitmap );
		return texture;
	}

	private boolean covers( int cell ) {
		return blob.volume > 0 && blob.cur[cell] > 0 && (Dungeon.level.heroFOV[cell] || blob.alwaysVisible);
	}

	//사라진 가스는 더 갱신되지 않아 마지막 모습이 남아 있음
	private boolean present() {
		return filled.length == Dungeon.level.length() * SLOTS && Game.timeRunning - updatedAt < 0.5f;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		//다 사라진 채 저장된 것은 불러오면 칸이 없음
		if (blob.cur == null || Dungeon.level.length() * SLOTS != filled.length || blob.cur.length * SLOTS != filled.length) return;
		updatedAt = Game.timeRunning;
		if (!alone && !SHOWN.contains( this )) SHOWN.add( this );
		if (!alone) for (int i = SHOWN.size() - 1; i >= 0; i--) if (!SHOWN.get( i ).present()) SHOWN.remove( i );
		float step = Game.elapsed / FADE_TIME;
		for (int cell = 0; cell < blob.cur.length; cell++) {
			boolean covered = covers( cell );
			int sharing = 1, index = 0;
			//겹친 가스는 뭉치를 번갈아 나눠 맡음. 모두 그리면 색이 섞여 무엇이 겹쳤는지 알 수 없음
			if (covered && !alone && SHOWN.size() > 1) {
				sharing = 0;
				for (int i = 0; i < SHOWN.size(); i++) {
					GasPuffs other = SHOWN.get( i );
					if (other == this) index = sharing;
					if (other.covers( cell )) sharing++;
				}
			}
			for (int i = cell * SLOTS; i < (cell + 1) * SLOTS; i++) {
				if (covered && (i + cell) % sharing == index) filled[i] = Math.min( 1, filled[i] + step );
				else if (filled[i] > 0) filled[i] = Math.max( 0, filled[i] - step );
			}
		}
	}

	@Override
	public void draw() {
		if (Dungeon.level == null || Dungeon.level.length() * SLOTS != filled.length) return;
		if (built < 0 || time - built >= FRAME_TIME) build();
		if (count == 0) return;
		super.draw();
		NoosaScript script = NoosaScript.get();
		texture.bind();
		script.camera( camera() );
		script.uModel.valueM4( matrix );
		for (int i = 0; i < gas.colors.length; i++) {
			if (starts[i + 1] == starts[i]) continue;
			int color = gas.colors[i];
			script.lighting( (color >> 16 & 0xFF) / 255f * rm, (color >> 8 & 0xFF) / 255f * gm, (color & 0xFF) / 255f * bm, gas.strength * am, ra, ga, ba, aa );
			script.drawQuadSet( buffer, starts[i + 1] - starts[i], starts[i] );
		}
	}

	private void build() {
		built = time;
		count = 0;
		Camera camera = camera();
		int w = Dungeon.level.width(), h = Dungeon.level.height();
		int left = Math.max( 0, (int) (camera.scroll.x / SIZE) - 1 ), right = Math.min( w - 1, (int) ((camera.scroll.x + camera.width) / SIZE) + 1 );
		int top = Math.max( 0, (int) (camera.scroll.y / SIZE) - 1 ), bottom = Math.min( h - 1, (int) ((camera.scroll.y + camera.height) / SIZE) + 2 );
		int seen = 0;
		for (int y = top; y <= bottom; y++) for (int x = left; x <= right; x++) for (int s = 0; s < SLOTS; s++) if (filled[(x + y * w) * SLOTS + s] > 0) seen++;
		if (seen == 0) return;
		seen = Math.min( seen, MOST );
		if (quads == null || quads.capacity() < seen * 16) {
			quads = Quad.createSet( seen );
			if (buffer != null) buffer.delete();
			buffer = null;
		}
		((Buffer) quads).clear();
		for (int color = 0; color < gas.colors.length; color++) {
			starts[color] = count;
			for (int y = top; y <= bottom; y++) {
				for (int x = left; x <= right; x++) {
					for (int s = 0; s < SLOTS; s++) {
						int slot = (x + y * w) * SLOTS + s;
						if (filled[slot] > 0 && count < seen) put( slot, x * SIZE, y * SIZE, color );
					}
				}
			}
		}
		starts[gas.colors.length] = count;
		((Buffer) quads).flip();
		if (buffer == null) buffer = new Vertexbuffer( quads );
		else buffer.updateVertices( quads );
	}

	//0에서 1. 같은 뭉치의 같은 차례에는 늘 같은 값
	private static float roll( int slot, int round, int what ) {
		int n = slot * 0x9E3779B1 ^ round * 0x85EBCA77 ^ what * 0xC2B2AE3D;
		n = (n ^ n >>> 15) * 0x2C1B3C6D;
		n = (n ^ n >>> 12) * 0x297A2D39;
		return ((n ^ n >>> 15) >>> 8) / (float) (1 << 24);
	}

	private void put( int slot, int left, int top, int color ) {
		float life = SHORTEST + (LONGEST - SHORTEST) * roll( slot, 0, 1 );
		if (gas == Gas.SLUGGISH) life *= HEAVY;
		float lived = time / life + roll( slot, 0, 2 ) + slot % SLOTS / (float) SLOTS;
		int round = (int) lived;
		if (gas.colors.length > 1 && (int) (gas.colors.length * roll( slot, round, 10 )) != color) return;
		float age = lived - round;
		float alpha = filled[slot] * Math.min( 1, Math.min( age / 0.25f, (1 - age) / 0.45f ) );
		int dense = Math.round( alpha * ALPHAS ) - 1;
		if (dense < 0) return;

		//칸을 여섯 자리로 나눠 하나씩 두어 구멍이 뚫리지 않게 함
		float turned = 2 * (float) Math.PI * roll( slot, round, 3 );
		float x = left + SIZE * (slot % SLOTS % 3 + roll( slot, round, 4 )) / 3 + SWAY * (float) Math.sin( turned + age * 3 );
		float y = top + SIZE * (slot % SLOTS % 2 + roll( slot, round, 5 )) / 2 - RAISED - RISE * age;
		float half = CELL / 2f * (0.75f + 0.3f * roll( slot, round, 6 ) + 0.35f * age);
		//위가 밝은 그림이라 한 바퀴 다 돌리지 않음
		float angle = TURN * (roll( slot, round, 7 ) * 2 - 1) + TURN * (roll( slot, round, 8 ) * 2 - 1) * age;
		float cos = half * (float) Math.cos( angle ), sin = half * (float) Math.sin( angle );
		int column = (int) (SHAPES * roll( slot, round, 9 )) * AGES + (int) (age * AGES);
		float u = 1f / (AGES * SHAPES), v = 1f / ALPHAS;
		corner( 0, x - cos + sin, y - sin - cos, column * u, dense * v );
		corner( 4, x + cos + sin, y + sin - cos, (column + 1) * u, dense * v );
		corner( 8, x + cos - sin, y + sin + cos, (column + 1) * u, (dense + 1) * v );
		corner( 12, x - cos - sin, y - sin + cos, column * u, (dense + 1) * v );
		quads.put( quad );
		count++;
	}

	private void corner( int at, float x, float y, float u, float v ) {
		quad[at] = x;
		quad[at + 1] = y;
		quad[at + 2] = u;
		quad[at + 3] = v;
	}

	@Override
	public void destroy() {
		super.destroy();
		SHOWN.remove( this );
		if (buffer != null) buffer.delete();
		buffer = null;
	}
}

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

package dev.catailog.vanisheddungeon.tiles.custom;

import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.CellParticles;
import dev.catailog.vanisheddungeon.effects.BlobParticles;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.FloorHeat;
import dev.catailog.vanisheddungeon.actors.blobs.ScatteredFlame;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

import java.util.Arrays;

//데워진 바닥 칸은 불꽃 입자 대신 바닥 타일 위에 얹은 틈새 불빛으로 보인다
public class HotFloor extends CustomTilemap {

	//칸마다 밝기가 다르지만 밝기를 몇 단계로 끊어 단계마다 타일맵 하나로 그린다. 켜진 칸 수와 상관없이 몇 번만 그린다
	private static final int STEPS = 6;
	private static final float FADE_IN = 0.35f;
	private static final float FADE_OUT = 0.7f;
	private static final float PULSE_PERIOD = 1.6f;
	private static final float PULSE_LOW = 0.6f;
	//물 밑에서 비치는 불빛의 세기
	private static final float UNDER_WATER = 0.7f;
	//전체 폭발의 불 고리가 퍼지는 빠르기(초당 칸 수)와, 고리가 지나는 칸이 더 밝게 타는 시간
	private static final float RING_SPEED = 14f;
	private static final float RING_TIME = 0.2f;

	private static final int LAYOUTS = 3;
	private static final int WOOD = 0;
	private static final int STONE = 1;

	{
		texture = Assets.Environment.HOT_FLOOR_CORE_FLAME;
	}

	private float[] glow;
	private int[] shown;
	//고리가 닿는 시각. 그 전에는 불이 붙어 있어도 켜지지 않는다
	private float[] ringAt;
	//밝기 단계별 타일맵. 마지막은 고리가 지나는 칸이다
	private Tilemap[] maps;

	public static HotFloor on( Level level ) {
		for (CustomTilemap t : level.customTerrain) {
			if (t instanceof HotFloor) return (HotFloor) t;
		}
		return null;
	}

	public static void cover( Level level ) {
		if (on( level ) != null) return;
		HotFloor floor = new HotFloor();
		floor.setRect( 0, 0, level.width(), level.height() );
		level.customTerrain.add( floor );
	}

	//데워진 칸으로 보이는 불은 바닥 칸에서 입자를 띄우지 않는다
	public static void pour( BlobEmitter emitter, Blob blob, Class<? extends Blob> fire, float interval ) {
		if (on( Dungeon.level ) != null && Dungeon.level.heats( fire )) emitter.pour( FLAMES, interval );
		else BlobParticles.fill( emitter, blob, CellParticles.Grain.FLAME, interval );
	}

	public static boolean shows( Class<? extends Blob> fire, int cell ) {
		return on( Dungeon.level ) != null && Dungeon.level.heats( fire ) && covers( cell );
	}

	public static boolean onWood( int cell ) {
		return covers( cell ) && kind( Dungeon.level.map[cell] ) == WOOD;
	}

	//불 고리가 centre에서 퍼져, 가까운 칸부터 차례로 켜진다
	public static void ring( Level level, int centre ) {
		HotFloor floor = on( level );
		if (floor == null) return;
		if (floor.ringAt == null || floor.ringAt.length != level.length()) floor.ringAt = new float[level.length()];
		int w = level.width();
		float now = Game.timeRunning;
		for (int cell = 0; cell < level.length(); cell++) {
			int dx = cell % w - centre % w;
			int dy = cell / w - centre / w;
			floor.ringAt[cell] = now + (float) Math.sqrt( dx * dx + dy * dy ) / RING_SPEED;
		}
	}

	//그림 시트의 바닥 벌. 문, 물, 장식처럼 바닥이 아닌 칸은 -1이고 원래 불꽃 입자를 띄운다
	private static int kind( int terrain ) {
		switch (terrain) {
			case Terrain.EMPTY: case Terrain.EMPTY_DECO: case Terrain.EMBERS: case Terrain.SECRET_TRAP:
			case Terrain.GRASS: case Terrain.HIGH_GRASS: case Terrain.FURROWED_GRASS:
				return WOOD;
			case Terrain.EMPTY_SP:
				return STONE;
			default:
				return -1;
		}
	}

	private static boolean covers( int cell ) {
		return cell >= 0 && cell < Dungeon.level.length() && kind( Dungeon.level.map[cell] ) >= 0;
	}

	//나무 배치 0, 1, 2는 그 칸에 깔린 보통 바닥 그림(FLOOR, FLOOR_ALT_1, FLOOR_ALT_2)의 널빤지 이음매를 따른다. 돌 바닥은 칸마다 고정된 배치
	private static int tile( int kind, int cell ) {
		int layout;
		if (kind == STONE) {
			int h = cell * 0x9E3779B1;
			layout = ((h ^ (h >>> 15)) & 0x7FFFFFFF) % LAYOUTS;
		} else {
			int visual = DungeonTileSheet.getVisualWithAlts( DungeonTileSheet.FLOOR, cell );
			layout = visual == DungeonTileSheet.FLOOR_ALT_1 ? 1 : visual == DungeonTileSheet.FLOOR_ALT_2 ? 2 : 0;
		}
		return kind * LAYOUTS + layout;
	}

	private static Blob heated( Class<? extends Blob> type ) {
		if (!Dungeon.level.heats( type )) return null;
		Blob b = Dungeon.level.blobs.get( type );
		return b != null && b.volume > 0 ? b : null;
	}

	private static boolean burning( Blob b, int cell ) {
		return b != null && b.cur[cell] > 0;
	}

	private class Layer extends Tilemap {

		Layer() {
			super( HotFloor.this.texture, new TextureFilm( HotFloor.this.texture, SIZE, SIZE ) );
			int[] empty = new int[tileW * tileH];
			Arrays.fill( empty, -1 );
			map( empty, tileW );
		}

		@Override
		protected NoosaScript script() {
			return NoosaScript.get();
		}

		void set( int cell, int tile ) {
			data[cell] = tile;
			updateMapCell( cell );
		}
	}

	@Override
	public Tilemap create() {
		if (vis != null && vis.alive) vis.killAndErase();
		int length = tileW * tileH;
		glow = new float[length];
		shown = new int[length];
		Arrays.fill( shown, -1 );
		if (ringAt == null || ringAt.length != length) ringAt = new float[length];
		maps = new Tilemap[STEPS + 1];
		for (int i = 0; i < STEPS; i++) maps[i] = new Layer();
		maps[STEPS] = vis = new Layer() {
			{
				ra = 0.35f;
				ga = 0.25f;
				ba = 0.1f;
			}

			@Override
			public void update() {
				super.update();
				refresh();
			}

			//어두운 단계부터 그리고 고리 칸을 맨 위에
			@Override
			public void draw() {
				for (int i = 0; i < STEPS; i++) {
					Tilemap m = maps[i];
					m.camera = camera();
					m.x = x;
					m.y = y;
					m.draw();
				}
				super.draw();
			}

			@Override
			public void destroy() {
				super.destroy();
				for (int i = 0; i < STEPS; i++) maps[i].destroy();
			}
		};
		vis.x = tileX * SIZE;
		vis.y = tileY * SIZE;
		return vis;
	}

	private void refresh() {
		float now = Game.timeRunning;
		float dt = Game.elapsed;
		float pulse = PULSE_LOW + (1 - PULSE_LOW) * (0.5f + 0.5f * (float) Math.cos( 2 * Math.PI * now / PULSE_PERIOD ));
		for (int i = 0; i < STEPS; i++) maps[i].alpha( pulse * (i + 1) / STEPS );

		Blob fire = heated( FloorHeat.class );
		Blob flames = heated( ScatteredFlame.class );
		for (int cell = 0; cell < glow.length; cell++) {
			int kind = kind( Dungeon.level.dryTerrain( cell ) );
			boolean on = kind >= 0 && Dungeon.level.heroFOV[cell] && (burning( fire, cell ) || burning( flames, cell ))
					&& now >= ringAt[cell];
			boolean front = on && now < ringAt[cell] + RING_TIME;
			if (front) {
				glow[cell] = 1;
			} else if (on) {
				glow[cell] = Math.min( 1, glow[cell] + dt / FADE_IN );
			} else {
				glow[cell] = Math.max( 0, glow[cell] - dt / FADE_OUT );
			}

			if (kind < 0) glow[cell] = 0;
			float seen = Dungeon.level.water[cell] ? glow[cell] * UNDER_WATER : glow[cell];
			int step = front ? STEPS : seen <= 0 ? -1 : Math.min( STEPS, (int) Math.ceil( seen * STEPS ) ) - 1;
			if (step == shown[cell]) continue;
			if (shown[cell] >= 0) ((Layer) maps[shown[cell]]).set( cell, -1 );
			if (step >= 0) ((Layer) maps[step]).set( cell, tile( kind, cell ) );
			shown[cell] = step;
		}
	}

	private static final Emitter.Factory STEAM = Speck.factory( Speck.STEAM );
	//김은 불꽃보다 오래 남아 그만큼 드물게 띄운다
	private static final int STEAM_THINNING = 6;

	//덮인 칸은 입자를 띄우지 않고, 물 칸은 김을, 그 밖의 칸은 원래 불꽃 입자를 띄운다
	public static final Emitter.Factory FLAMES = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			int cell = (int) (x / SIZE) + (int) (y / SIZE) * Dungeon.level.width();
			if (cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.water[cell]) {
				if (Random.Int( STEAM_THINNING ) == 0) EffectLook.of( STEAM ).emit( emitter, index, x, y );
				return;
			}
			if (!covers( cell )) EffectLook.of( FlameParticle.FACTORY ).emit( emitter, index, x, y );
		}

		@Override
		public boolean lightMode() {
			return EffectLook.of( FlameParticle.FACTORY ).lightMode();
		}
	};

	@Override
	public Image image( int tileX, int tileY ) {
		return null;
	}
}

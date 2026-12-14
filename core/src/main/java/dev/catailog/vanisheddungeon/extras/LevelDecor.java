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

package dev.catailog.vanisheddungeon.extras;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.particles.WindParticle;
import dev.catailog.vanisheddungeon.effects.terrain.Beats;
import dev.catailog.vanisheddungeon.levels.AntlionBossLevel;
import dev.catailog.vanisheddungeon.levels.CavesLevel;
import dev.catailog.vanisheddungeon.levels.DevouredKingLevel;
import dev.catailog.vanisheddungeon.levels.ForgeLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.PangaionLevel;
import dev.catailog.vanisheddungeon.levels.QuartzMiningLevel;
import dev.catailog.vanisheddungeon.levels.ResidenceLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.tiles.DrawnLiquid;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.HashMap;

//층마다 이 모드가 더한 던전 연출
final class LevelDecor {

	private LevelDecor() {}

	//새로 생긴 물(용광로의 쇳물 찌꺼기)에 김을 바로 붙이려고 칸마다 붙인 김을 기억한다
	private static final HashMap<Integer, Gizmo> streams = new HashMap<>();

	static void decorate( Level level, Group visuals ) {
		for (int i = 0; i < level.length(); i++) {
			if (level.map[i] == Terrain.STATUE && Level.candles( level.obstacleVariant( i ) )) {
				visuals.add( new CandleGlow( i, level.obstacleVariant( i ) - Level.CANDLES_PATH ) );
			}
		}
		if (hotWater( level )) {
			streams.clear();
			for (int i = 0; i < level.length(); i++) {
				if (level.map[i] == Terrain.WATER) {
					streams.put( i, visuals.add( new Stream( i ) ) );
				}
			}
		} else if (level instanceof ResidenceLevel) {
			for (int i = 0; i < level.length(); i++) {
				if (level.map[i] == Terrain.REGION_DECO_ALT) {
					visuals.add( new WindParticle.Wind( i ) );
				}
			}
		} else if (level instanceof AntlionBossLevel) {
			CavesLevel.addCavesVisuals( level, visuals );
		}
	}

	static void decorateWalls( Level level, Group walls ) {
		if (level instanceof ForgeLevel) {
			for (int i = 0; i < level.length(); i++) {
				for (int k = 0; k < GLOWING.length; k++) {
					if (level.map[i] == GLOWING[k]) {
						walls.add( new ForgeGlow( i, k ) );
					}
				}
			}
		} else if (level instanceof DevouredKingLevel) {
			//25층 홀의 식은 용암 바위는 용광로와 같은 그림이다. 석상과 기둥은 그림이 달라 빛을 두지 않는다
			for (int i = 0; i < level.length(); i++) {
				if (level.map[i] == Terrain.REGION_DECO_ALT) {
					walls.add( new ForgeGlow( i, LAVA_ROCK ) );
				}
			}
		} else if (level instanceof QuartzMiningLevel) {
			if (QuartzMiningLevel.lanternMine()) {
				for (int i = 0; i < level.length(); i++) {
					if (level.map[i] == Terrain.STATUE_SP) {
						walls.add( new LanternLight( (QuartzMiningLevel) level, i ) );
					}
				}
			}
		} else if (level instanceof PangaionLevel) {
			CavesLevel.addCavesVisuals( level, walls, true );
		}
	}

	static void refreshVisuals( Level level, Group visuals, int cell ) {
		if (!hotWater( level ) || level.map[cell] != Terrain.WATER) return;
		Gizmo stream = streams.get( cell );
		if (stream == null || stream.parent != visuals) {
			streams.put( cell, visuals.add( new Stream( cell ) ) );
		}
	}

	//forge_glow.png의 열 순서. 장애물마다 달아오른 픽셀(불씨, 화구, 용암 틈)만 남긴 16x32 그림이고,
	//위 칸으로 올라간 부분까지 덮음
	private static final int[] GLOWING = {Terrain.STATUE, Terrain.STATUE_SP, Terrain.REGION_DECO_ALT};
	private static final int LAVA_ROCK = 2;

	//김이 오르는 물: 전당의 온천수와 용광로의 쇳물 찌꺼기. 25층 삼켜진 제왕 홀의 차가운 용암에서는 오르지 않는다
	private static boolean hotWater( Level level ) {
		String water = level.waterTex();
		return Assets.Environment.WATER_HOT_SPRING.equals( water ) || Assets.Environment.WATER_FORGE.equals( water );
	}

	//장애물의 빛나는 픽셀만 남긴 그림을 더하기 섞기로 덧칠해 천천히 맥동시킨다. 주기는 칸마다 셋 중 하나
	private static class Glow extends Image {

		private final int pos;
		private final int terrain;
		private final float low, high;
		private final float period;
		private float time;

		//rows: 그림이 위 칸까지 몇 칸 높이인지. low, high: 맥동하는 알파의 아래와 위
		Glow( String sheet, int column, int rows, int pos, float period, float low, float high ) {
			super( sheet, column * DungeonTilemap.SIZE, 0, DungeonTilemap.SIZE, rows * DungeonTilemap.SIZE );
			this.pos = pos;
			this.terrain = Dungeon.level.map[pos];
			this.low = low;
			this.high = high;
			this.period = period + Beats.spread( Beats.pick() );
			time = Random.Float( this.period );
			PointF p = DungeonTilemap.tileToWorld( pos );
			x = p.x;
			y = p.y - (rows - 1) * DungeonTilemap.SIZE;
		}

		protected boolean lit() {
			return true;
		}

		@Override
		public void update() {
			if (Dungeon.level.map[pos] != terrain) {
				killAndErase();
				return;
			}
			visible = pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos] && lit();
			super.update();

			time += Game.elapsed;
			alpha( low + (high - low) * (0.5f - 0.5f * (float) Math.cos( 2 * Math.PI * time / period )) );
		}

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	}

	//위 칸으로 올라간 장애물 그림보다 위에 그려지도록 벽 위 효과에 둠
	private static class ForgeGlow extends Glow {

		ForgeGlow( int pos, int column ) {
			super( "environment/forge_glow.png", column, 2, pos, 4f, 0, 0.6f );
		}
	}

	//바닥에 세운 양초 무리(Level.CANDLES_PATH부터 일곱 모양 순서의 열). 장식 시트의 켜진 양초 그림의 불꽃과 그 둘레 빛이다.
	//반투명 없이 어두운 색일수록 옅게 더해진다
	private static class CandleGlow extends Glow {

		CandleGlow( int pos, int column ) {
			super( "environment/candle_glow.png", column, 1, pos, 3f, 0.45f, 0.75f );
		}

		@Override
		protected boolean lit() {
			return Dungeon.level.candlesLit();
		}
	}

	private static final float GLOW_RADIUS = 18;
	private static final float GLOW_BRIGHTNESS = 0.35f;
	private static final int GLOW_COLOR = 0xFFCC77;

	//켜진 렌즈는 공개 코드(QuartzMiningLevel)가 그리고, 여기서는 그 둘레의 빛 번짐만 더한다
	private static class LanternLight extends Group {

		private final QuartzMiningLevel level;
		private final int cell;
		private final Halo glow;
		private float time = Random.Float(10);

		LanternLight( QuartzMiningLevel level, int cell ){
			this.level = level;
			this.cell = cell;

			glow = new Halo( GLOW_RADIUS, GLOW_COLOR, GLOW_BRIGHTNESS ){
				@Override
				public void draw() {
					Blending.setLightMode();
					super.draw();
					Blending.setNormalMode();
				}
			};
			PointF centre = DungeonTilemap.tileCenterToWorld( cell - level.width() );
			glow.point( centre.x, centre.y + 2 );
			add( glow );
		}

		@Override
		public void update() {
			super.update();
			glow.visible = level.lanternLit(cell) && (Dungeon.level.heroFOV[cell] || Dungeon.level.heroFOV[cell - level.width()]);
			if (glow.visible){
				time += Game.elapsed;
				glow.alpha( GLOW_BRIGHTNESS * (0.85f + 0.15f * (float)Math.sin(time * 7)) );
			}
		}
	}

	private static class Stream extends Group {

		private static final Beats BEATS = Beats.of( "hot spring steam", 6f, 18f, 0, 2 );

		private final int pos;
		private final Beats.Track beats = BEATS.track();

		public Stream( int pos ) {
			super();

			this.pos = pos;
		}

		@Override
		public void update() {

			if (!Dungeon.level.water[pos]){
				killAndErase();
				return;
			}

			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {

				super.update();

				beats.advance( Game.elapsed );
				for (int e; (e = beats.poll()) >= 0; ) {
					//냉각수가 덮은 동안만 쉰다. 쇳물 찌꺼기가 다시 덮으면 이어서 오른다
					if (DrawnLiquid.at( pos ) == DrawnLiquid.COOLANT) continue;
					PointF p = DungeonTilemap.tileToWorld( pos );
					((Speck)recycle( Speck.class )).reset( 0,
						p.x + beats.value( e, 0 ) * DungeonTilemap.SIZE,
						p.y + beats.value( e, 1 ) * DungeonTilemap.SIZE, Speck.STEAM );
				}
			}
		}
	}
}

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

import dev.catailog.vanisheddungeon.effects.particles.DrawnParticle;
import dev.catailog.vanisheddungeon.Assets;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

public class Speck extends Image {

	public static final int HEALING     = 0;
	public static final int STAR        = 1;
	public static final int LIGHT       = 2;
	public static final int QUESTION    = 3;
	public static final int UP          = 4;
	public static final int SCREAM      = 5;
	public static final int BONE        = 6;
	public static final int WOOL        = 7;
	public static final int ROCK        = 8;
	public static final int NOTE        = 9;
	public static final int CHANGE      = 10;
	public static final int HEART       = 11;
	public static final int BUBBLE      = 12;
	public static final int STEAM       = 13;
	public static final int COIN        = 14;
	
	public static final int DISCOVER    = 101;
	public static final int EVOKE       = 102;
	public static final int RATTLE      = 105;
	public static final int JET         = 106;
	public static final int TOXIC       = 107;
	public static final int CORROSION   = 108;
	public static final int PARALYSIS   = 109;
	public static final int DUST        = 110;
	public static final int STENCH      = 111;
	public static final int FORGE       = 112;
	public static final int CONFUSION   = 113;
	public static final int RED_LIGHT   = 114;
	public static final int SMOKE       = 116;
	public static final int STORM       = 117;
	public static final int INFERNO     = 118;
	public static final int BLIZZARD    = 119;
	public static final int YELLOW_LIGHT= 120;
	public static final int BLUE_LIGHT  = 121;
	public static final int SMOG        = 122;
	public static final int COOLANT     = 123;
	//직업의 길을 고를 때 피어나는 빛
	public static final int GLEAM       = 124;
	public static final int RED_GLEAM   = 125;
	public static final int BLUE_GLEAM  = 126;
	//부서지거나 땅에서 튀는 돌조각. ROCK은 위에서 떨어지는 바위
	public static final int RUBBLE      = 127;
	//SMOKE보다 검은 구름
	public static final int GLOOM       = 128;
	
	private static final int SIZE = 7;
	//바위가 떨어지는 때와 먼지가 이는 때
	private static final float ROCK_FALL = 0.2f, ROCK_DUST = 0.35f, ROCK_HEIGHT = 16;
	
	private int type;
	private float lifespan;
	private float left;
	
	private static TextureFilm film;
	
	private static SparseArray<Emitter.Factory> factories = new SparseArray<>();
	
	public Speck() {
		super();
		
		texture( sheet = Assets.Effects.SPECKS );
		if (film == null) {
			film = new TextureFilm( texture, SIZE, SIZE );
		}
		
		origin.set( SIZE / 2f );
	}

	//speck_frames.png의 줄 순서. 고함과 냉각수는 그 아래에 큰 칸으로 있음
	private static final int[] ROWS = { STAR, EVOKE, QUESTION, UP, BONE, WOOL, ROCK, NOTE, HEART, BUBBLE, FORGE, GLEAM };
	//줄마다 골라 쓸 모양의 수. 0은 여덟 장면이 차례로 이어지는 줄
	private static final int[] SHAPES = { 1, 3, 1, 1, 4, 3, 3, 2, 2, 1, 0, 3 };
	private static final int CELL = 16, FRAMES = 8, BIG = 48, BIG_IN_ROW = 4, BIG_ROWS = 2;
	//ROCK 줄에서 돌조각 셋이 시작하는 칸과 BUBBLE 줄의 터진 모양
	private static final int CHIPS = 3, POPPED = 1;
	//부서지는 순간의 먼지는 이미 이만큼 퍼져 있음
	private static final int BLOWN = 3;
	//강화의 화살표는 맨 아래 두 줄에 스물네 장면
	private static final int UP_ROW = 24, UP_IN_ROW = 12, UP_FRAMES = 24;

	private String sheet;
	private int row, cell, shown;
	//입자마다 다른 크기와 흔들림
	private float size, phase;
	private boolean landed, dust;

	private void dress( int type ) {
		row = -1;
		for (int i = 0; i < ROWS.length; i++) if (ROWS[i] == look( type )) row = i;
		cell = CELL;
		String wanted = Assets.Effects.SPECK_FRAMES;
		if (type == SCREAM || type == COOLANT) {
			cell = BIG;
			row = (ROWS.length * CELL + BIG - 1) / BIG + (type == COOLANT ? BIG_ROWS : 0);
		} else if (type == UP) {
			row = UP_ROW;
		} else if (type == HEALING || type == CHANGE || type == COIN || look( type ) == LIGHT) {
			wanted = Assets.Effects.SPECKS;
		} else if (row < 0) {
			//나머지는 모두 뭉게구름
			wanted = Assets.Effects.PARTICLES;
			row = DrawnParticle.PUFF;
		}
		if (!wanted.equals( sheet )) texture( sheet = wanted );
		shown = -1;
		if (Assets.Effects.SPECKS.equals( sheet )) {
			frame( film.get( look( type ) ) );
			origin.set( SIZE / 2f );
		} else {
			origin.set( cell / 2f );
			boolean pick = cell == CELL && Assets.Effects.SPECK_FRAMES.equals( sheet ) && row < SHAPES.length && SHAPES[row] > 1;
			show( (type == RUBBLE ? CHIPS : 0) + (pick ? Random.Int( SHAPES[row] ) : 0) );
		}
	}

	//결이 비스듬하고 속이 빈 김. 돌려서 겹치면 저마다 다른 모양이 됨
	private void vapor() {
		texture( sheet = Assets.Effects.PARTICLES );
		row = DrawnParticle.VAPOR;
		shown = -1;
		show( Random.Int( FRAMES ) );
		angle = Random.Float( 360 );
	}

	private void spin( float fastest ) {
		angle = Random.Float( 360 );
		angularSpeed = Random.Float( -fastest, fastest );
	}

	//시작과 끝을 잘라 내듯 나타났다 사라지지 않게 함
	private static float fade( float p, float in, float out ) {
		return Math.min( 1, Math.min( p / in, (1 - p) / out ) );
	}

	private void scatter( float slow, float fast ) {
		speed.polar( Random.Float( PointF.PI2 ), Random.Float( slow, fast ) );
	}

	private void glimmer( float seconds ) {
		angle = Random.Float( 360 );
		angularSpeed = 90;
		lifespan = seconds;
	}

	private void twinkle() {
		scatter( 0, 8 );
		spin( 120 );
		size = Random.Float( 0.7f, 1.2f );
		lifespan = Random.Float( 0.7f, 1.1f );
	}

	private void cloud( int color ) {
		hardlight( color );
		scatter( 0, 8 );
		lifespan = Random.Float( 1f, 2f );
	}

	private static int look( int type ) {
		switch (type) {
		case RED_LIGHT:
		case YELLOW_LIGHT:
		case BLUE_LIGHT:
		case DISCOVER:
			return LIGHT;
		case RED_GLEAM:
		case BLUE_GLEAM:
			return GLEAM;
		case RATTLE:
			return BONE;
		case RUBBLE:
			return ROCK;
		default:
			return type;
		}
	}

	private static int still( int type ) {
		switch (type) {
		case DISCOVER:
		case RED_LIGHT:
		case YELLOW_LIGHT:
		case BLUE_LIGHT:
		case GLEAM:
		case RED_GLEAM:
		case BLUE_GLEAM:
			return LIGHT;
		case EVOKE:
		case FORGE:
			return STAR;
		case RATTLE:
			return BONE;
		case RUBBLE:
			return ROCK;
		case COOLANT:
			return SCREAM;
		default:
			return type <= COIN ? type : STEAM;
		}
	}

	private void show( int frame ) {
		if (frame == shown) return;
		shown = frame;
		int x = frame, y = row;
		if (cell > CELL) {
			x = frame % BIG_IN_ROW;
			y = row + frame / BIG_IN_ROW;
		} else if (row == UP_ROW) {
			x = frame % UP_IN_ROW;
			y = row + frame / UP_IN_ROW;
		}
		frame( texture.uvRect( x * cell, y * cell, (x + 1) * cell, (y + 1) * cell ) );
	}

	//움직이지 않는 그림. 화면의 버튼과 배지에 쓰이는 7x7 그림을 그대로 씀
	public Speck image( int type ){
		reset(0, 0, 0, type);

		left = lifespan = Float.POSITIVE_INFINITY;
		this.type = -1;

		texture( sheet = Assets.Effects.SPECKS );
		frame( film.get( still( type ) ) );
		origin.set( SIZE / 2f );

		resetColor();
		scale.set( 1 );
		speed.set( 0 );
		acc.set( 0 );
		angle = 0;
		angularSpeed = 0;

		return this;
	}
	
	public void reset( int index, float x, float y, int type ) {
		revive();
		
		this.type = type;
		dress( type );
		
		this.x = x - origin.x;
		this.y = y - origin.y;
		
		resetColor();
		scale.set( 1 );
		speed.set( 0 );
		acc.set( 0 );
		angle = 0;
		angularSpeed = 0;
		size = 1;
		landed = false;
		phase = Random.Float( PointF.PI2 );
		
		switch (type) {
			
		case HEALING:
			speed.set( 0, -20 );
			lifespan = 1f;
			break;
			
		case STAR:
			scatter( 40, 130 );
			spin( 360 );
			size = Random.Float( 0.6f, 1.2f );
			lifespan = Random.Float( 0.7f, 1.1f );
			break;

		case FORGE:
			//망치가 닿은 자리를 크게 벗어나지 않음
			scatter( 15, 45 );
			angle = PointF.angle( new PointF(), speed ) / PointF.G2R;
			lifespan = Random.Float( 0.45f, 0.7f );
			break;

		case EVOKE:
			scatter( 20, 60 );
			acc.set( 0, -24 );
			spin( 180 );
			size = Random.Float( 0.7f, 1.3f );
			lifespan = Random.Float( 0.7f, 1.1f );
			break;

		case RED_LIGHT:
			hardlight( 0xCC0000 );
			glimmer( 1 );
			break;

		case LIGHT:
			glimmer( 1 );
			break;

		case YELLOW_LIGHT:
			hardlight( 0xDDDD00 );
			glimmer( 1 );
			break;

		case BLUE_LIGHT:
			hardlight( 0x00CCFF );
			glimmer( 1 );
			break;

		case RED_GLEAM:
			hardlight( 0xFF3C3C );
			twinkle();
			break;

		case BLUE_GLEAM:
			hardlight( 0x46D2FF );
			twinkle();
			break;

		case GLEAM:
			twinkle();
			break;
			
		case DISCOVER:
			glimmer( 0.5f );
			break;
			
		case QUESTION:
			speed.set( 0, -12 );
			angle = Random.Float( -15, 15 );
			size = Random.Float( 0.9f, 1.3f );
			lifespan = 0.9f;
			break;
			
		case UP:
			lifespan = 1f;
			break;
			
		case SCREAM:
			lifespan = 0.55f;
			angle = Random.Int( 4 ) * 90;
			break;
			
		case BONE:
			lifespan = Random.Float( 0.5f, 0.8f );
			scatter( 50, 140 );
			spin( 540 );
			size = Random.Float( 0.8f, 1.1f );
			break;
			
		case RATTLE:
			lifespan = 0.5f;
			speed.set( 0, -100 );
			acc.set( 0, -2 * speed.y / lifespan );
			spin( 540 );
			break;
			
		case WOOL:
			lifespan = Random.Float( 0.35f, 0.55f );
			speed.set( 0, -Random.Float( 60, 100 ) );
			angle = Random.Int( 4 ) * 90;
			size = Random.Float( 0.7f, 1.1f );
			break;
			
		case ROCK:
			//점점 빨라지며 떨어져 제자리에 닿음
			speed.set( 0, ROCK_HEIGHT / ROCK_FALL );
			spin( 360 );
			size = Random.Float( 0.6f, 1.2f );
			lifespan = ROCK_FALL + ROCK_DUST;
			this.y -= ROCK_HEIGHT;
			break;

		case RUBBLE:
			//셋에 둘은 먼지
			dust = index % 3 != 0;
			if (dust) {
				texture( sheet = Assets.Effects.PARTICLES );
				row = DrawnParticle.PUFF;
				shown = -1;
				show( BLOWN );
				hardlight( 0xA09C88 );
				scatter( 8, 30 );
				size = Random.Float( 0.9f, 1.3f );
				//부서진 것의 몸이 있던 높이에서 읾
				this.y -= 3;
				lifespan = Random.Float( 0.5f, 0.75f );
			} else {
				scatter( 35, 95 );
				spin( 420 );
				size = Random.Float( 0.7f, 1.4f );
				lifespan = Random.Float( 0.4f, 0.6f );
			}
			break;
			
		case NOTE:
			speed.polar( -PointF.PI / 2 + Random.Float( -0.6f, 0.6f ), Random.Float( 22, 34 ) );
			size = Random.Float( 0.9f, 1.2f );
			lifespan = Random.Float( 0.9f, 1.2f );
			break;
			
		case CHANGE:
			angle = Random.Float( 360 );
			speed.polar( (angle - 90) * PointF.G2R, Random.Float( 4, 12 ) );
			lifespan = 1.5f;
			break;
			
		case HEART:
			speed.set( Random.Float( -12, 12 ), Random.Float( -38, -24 ) );
			size = Random.Float( 0.8f, 1.2f );
			lifespan = Random.Float( 0.8f, 1.1f );
			break;
			
		case BUBBLE:
			speed.set( 0, -Random.Float( 9, 16 ) );
			angle = Random.Int( 4 ) * 90;
			size = Random.Float( 0.5f, 1 );
			lifespan = Random.Float( 0.8f, 1.5f );
			break;
			
		case STEAM:
			vapor();
			row = DrawnParticle.STEAM;
			shown = -1;
			show( Random.Int( FRAMES ) );
			speed.set( 0, -Random.Float( 10, 15 ) );
			angularSpeed = Random.Float( -60, 60 );
			size = Random.Float( 0.8f, 1.1f );
			lifespan = Random.Float( 0.9f, 1.1f );
			break;
			
		//떠 있는 것의 발밑으로 뿜어져 나갔다가 되밀려 오르는 김
		case JET:
			vapor();
			speed.y = 32;
			acc.y = -64;
			angularSpeed = Random.Float( 90, 240 );
			size = Random.Float( 0.8f, 1.1f );
			lifespan = 0.5f;
			break;
			
		case TOXIC:
			cloud( 0x50EB60 );
			break;

		case CORROSION:
			cloud( 0xD8843A );
			break;
			
		case PARALYSIS:
			cloud( 0xF5E65A );
			break;

		case STENCH:
			cloud( 0x4E7A3C );
			break;

		case CONFUSION:
			cloud( 0xC08CF0 );
			break;
			
		case STORM:
			cloud( 0x8AD8D8 );
			break;
			
		case INFERNO:
			cloud( 0xEE7722 );
			break;
			
		case BLIZZARD:
			cloud( 0xFFFFFF );
			break;
			
		case SMOKE:
			cloud( 0x2E2C31 );
			break;

		case GLOOM:
			cloud( 0x140B21 );
			break;

		case SMOG:
			cloud( 0x8C8C8C );
			break;

		//burst의 순서대로 고리가 뒤따라 번짐
		case COOLANT:
			lifespan = 0.55f;
			angle = Random.Int( 4 ) * 90;
			break;

		case DUST:
			hardlight( 0xD8CE82 );
			scatter( 24, 60 );
			lifespan = 0.6f;
			break;

		case COIN:
			speed.polar( -PointF.PI * Random.Float( 0.3f, 0.7f ), Random.Float( 48, 96 ) );
			acc.y = 256;
			lifespan = -speed.y / acc.y * 2;
			break;
		}
		
		left = lifespan;
		//첫 update 전에 한 번 그려지는 일이 있으므로, 시작 모습(대개 투명)으로 맞춰 두지 않으면 한 프레임 하얗게 번쩍인다
		animate( 0 );
	}
	
	@Override
	public void update() {
		super.update();
		
		left -= Game.elapsed;
		if (left <= 0) {
			
			kill();
			
		} else {
			
			animate( 1 - left / lifespan );
		}
	}

	private void animate( float p ) {
		if (Float.isInfinite( lifespan )) return;
		float time = p * lifespan;
		int byAge = Math.min( FRAMES - 1, (int) (p * FRAMES) );
		switch (type) {
			
		case HEALING:
			am = p < 0.5f ? 1 : 2 - p * 2;
			break;
			
		case LIGHT:
		case RED_LIGHT:
		case YELLOW_LIGHT:
		case BLUE_LIGHT:
			scale.set( p < 0.2f ? p * 5 : (1 - p) * 1.25f );
			am = scale.x;
			break;

		case GLEAM:
		case RED_GLEAM:
		case BLUE_GLEAM:
			scale.set( size * (0.35f + 0.65f * (float) Math.sin( Math.PI * p )) );
			am = fade( p, 0.2f, 0.6f );
			break;

		case DISCOVER:
			am = 1 - p;
			scale.set( (p < 0.5f ? p : 1 - p) * 2 );
			break;
			
		case CHANGE:
			am = (float) Math.sqrt( (p < 0.5f ? p : 1 - p) * 2 );
			scale.y = (1 + p) * 0.5f;
			scale.x = scale.y * (float) Math.cos( left * 15 );
			break;
			
		case STAR:
			drag();
			scale.set( size * (1 - 0.6f * p) );
			am = 0.95f * fade( p, 0.1f, 0.6f );
			break;
			
		case EVOKE:
			drag();
			scale.set( size * (0.35f + 0.65f * (float) Math.sin( Math.PI * p )) );
			am = 0.9f * fade( p, 0.3f, 0.5f );
			break;
			
		case BONE:
			drag();
		case RATTLE:
			scale.set( size );
			am = fade( p, 0.05f, 0.45f );
			break;
			
		case COIN:
			scale.x = (float) Math.cos( left * 5 );
			rm = gm = bm = (Math.abs( scale.x ) + 1) * 0.5f;
			am = p < 0.9f ? 1 : (1 - p) * 10;
			break;
			
		//바닥에 닿으면 먼지로 바뀜
		case ROCK:
			if (time < ROCK_FALL) {
				scale.set( size );
				am = Math.min( 1, 5 * time / ROCK_FALL );
			} else {
				float settled = (time - ROCK_FALL) / ROCK_DUST;
				if (!landed) {
					landed = true;
					angularSpeed = 0;
					texture( sheet = Assets.Effects.PARTICLES );
					row = DrawnParticle.PUFF;
					shown = -1;
					angle = 0;
					hardlight( 0x8A8878 );
					scatter( 4, 14 );
				}
				show( Math.min( FRAMES - 1, (int) (settled * FRAMES) ) );
				scale.set( 0.5f + 0.4f * settled );
				am = 0.55f * (1 - settled);
			}
			break;
			
		case RUBBLE:
			drag();
			if (dust) {
				show( Math.max( BLOWN, byAge ) );
				scale.set( size * (0.8f + 0.5f * p) );
				am = 0.7f * Math.min( 1, 1.6f * (1 - p) );
			} else {
				scale.set( size );
				am = Math.min( 1, 3 * (1 - p) );
			}
			break;
			
		case WOOL:
			scale.set( size * (1 - 0.6f * p) );
			am = 0.85f * fade( p, 0.1f, 0.5f );
			break;
			
		case QUESTION:
			scale.set( size * Math.min( 1, 0.3f + 4 * p ) );
			am = fade( p, 0.15f, 0.45f );
			break;
			
		case NOTE:
		case HEART:
			angle = 18 * (float) Math.sin( phase + time * 6 );
			scale.set( size * (0.5f + 0.5f * Math.min( 1, p * 4 )) * (type == HEART ? 1 + 0.1f * (float) Math.sin( phase + time * 14 ) : 1) );
			am = 0.95f * fade( p, 0.15f, 0.55f );
			break;
			
		case UP:
			show( Math.min( UP_FRAMES - 1, (int) (p * UP_FRAMES) ) );
			break;
			
		case BUBBLE:
			speed.x = 6 * (float) Math.sin( phase + time * 5 );
			if (p > 0.9f) show( POPPED );
			scale.set( size * (p > 0.9f ? 1.15f : 0.4f + 0.6f * p) );
			am = 0.85f * fade( p, 0.15f, 0.08f );
			break;
			
		case FORGE:
		case DUST:
			drag();
			show( byAge );
			break;
			
		case SCREAM:
			show( byAge );
			scale.set( 1 + p );
			am = 0.95f * fade( p, 0.05f, 0.5f );
			break;
			
		case COOLANT:
			show( Math.min( FRAMES - 1, (int) (p * FRAMES) ) );
			am = 0.9f * fade( p, 0, 0.35f );
			break;
			
		case STEAM:
			am = (float) Math.sqrt( (p < 0.5f ? p : 1 - p) * 0.14f );
			scale.set( size * (0.7f + 0.6f * p) );
			break;

		case JET:
			am = 1.8f * (p < 0.5f ? p : 1 - p);
			scale.set( size * (0.3f + 0.7f * p) );
			break;
			
		//뭉게구름
		default:
			show( byAge );
			am = 0.75f * Math.min( 1, 3 * (1 - p) );
			//연기 유령의 연기는 속의 적이 비쳐 보이게 옅게 그린다
			if (type == SMOG) am *= 0.6f;
			break;
		}
	}
	
	private void drag() {
		speed.scale( (float) Math.pow( 0.06f, Game.elapsed ) );
	}

	public static Emitter.Factory factory( final int type ) {
		return factory( type, false );
	}

	public static Emitter.Factory factory( final int type, final boolean lightMode ) {

		Emitter.Factory factory = factories.get( type );

		if (factory == null) {
			factory = new Source( type, lightMode );
			factories.put( type, factory );
		}

		return factory;
	}

	static class Source extends Emitter.Factory {

		final int type;
		private final boolean lightMode;

		private Source( int type, boolean lightMode ) {
			this.type = type;
			this.lightMode = lightMode;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((Speck) emitter.recycle( Speck.class )).reset( index, x, y, type );
		}

		@Override
		public boolean lightMode() {
			return lightMode;
		}
	}
}

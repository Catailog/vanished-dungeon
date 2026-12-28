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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.effects.particles.CorrosionParticle;
import dev.catailog.vanisheddungeon.effects.particles.ElmoParticle;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.LeafParticle;
import dev.catailog.vanisheddungeon.effects.particles.PoisonParticle;
import dev.catailog.vanisheddungeon.effects.particles.RainbowParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Visual;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.ColorMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class MagicMissile extends Emitter {

	public static final float SPEED	= 200f;
	
	private Callback callback;
	
	private PointF to;
	
	private float sx;
	private float sy;
	private float time;

	//missile types
	public static final int MAGIC_MISSILE   = 0;
	public static final int FROST           = 1;
	public static final int FIRE            = 2;
	public static final int CORROSION       = 3;
	public static final int FOLIAGE         = 4;
	public static final int FORCE           = 5;
	public static final int BEACON          = 6;
	public static final int SHADOW          = 7;
	public static final int RAINBOW         = 8;
	public static final int EARTH           = 9;
	public static final int WARD            = 10;
	public static final int SHAMAN_RED      = 11;
	public static final int SHAMAN_BLUE     = 12;
	public static final int SHAMAN_PURPLE   = 13;
	public static final int ELMO            = 14;
	public static final int POISON          = 15;
	public static final int SHAMAN_ELMO     = 17;

	public static final int FIRE_CONE       = 102;
	public static final int FOLIAGE_CONE    = 104;
	public static final int RAINBOW_CONE    = 108;

	//SPECK + 원하는 Speck 상수로 지정. 예: MagicMissile.SPECK + Speck.TOXIC
	public static final int SPECK           = 1000;
	
	public void reset( int type, int from, int to, Callback callback ) {
		reset( type,
				DungeonTilemap.raisedTileCenterToWorld( from ),
				DungeonTilemap.raisedTileCenterToWorld( to ),
				callback );
	}

	public void reset( int type, Visual from, Visual to, Callback callback ) {
		reset( type,
				from.center(),
				to.center(),
				callback);
	}

	public void reset( int type, Visual from, int to, Callback callback ) {
		reset( type,
				from.center(),
				DungeonTilemap.raisedTileCenterToWorld( to ),
				callback);
	}

	public void reset( int type, PointF from, PointF to, Callback callback ) {
		Replay.effect( () -> GameScene.bolt( type, from, to ) );
		this.callback = callback;
		
		this.to = to;
		
		x = from.x;
		y = from.y;
		width = 0;
		height = 0;
		
		PointF d = PointF.diff( to, from );
		PointF speed = new PointF( d ).normalize().scale( SPEED );
		sx = speed.x;
		sy = speed.y;
		time = d.length() / SPEED;

		//for now all specks share the same size and volume, this can easily be customized later if needed
		if (type >= SPECK){
			size( 10 );
			pour( Speck.factory(type-SPECK), 0.02f);
			revive();
			return;
		}

		switch(type){
			case MAGIC_MISSILE: default:
				size( 4 );
				pour( WhiteParticle.FACTORY, 0.01f );
				break;
			case FROST:
				pour( MagicParticle.FACTORY, 0.01f );
				break;
			case FIRE:
				size( 4 );
				pour( FlameParticle.FACTORY, 0.01f );
				break;
			case CORROSION:
				size( 3 );
				pour( CorrosionParticle.MISSILE, 0.01f );
				break;
			case FOLIAGE:
				size( 4 );
				pour( LeafParticle.GENERAL, 0.01f );
				break;
			case FORCE:
				pour( SlowParticle.FACTORY, 0.01f );
				break;
			case BEACON:
				pour( ForceParticle.FACTORY, 0.01f );
				break;
			case SHADOW:
				size( 4 );
				pour( ShadowParticle.MISSILE, 0.01f );
				break;
			case RAINBOW:
				size( 4 );
				pour( RainbowParticle.BURST, 0.01f );
				break;
			case EARTH:
				size( 4 );
				pour( EarthParticle.FACTORY, 0.01f );
				break;
			case WARD:
				size( 4 );
				pour( WardParticle.FACTORY, 0.01f );
				break;
			case SHAMAN_RED:
				size( 2 );
				pour( ShamanParticle.RED, 0.01f );
				break;
			case SHAMAN_BLUE:
				size( 2 );
				pour( ShamanParticle.BLUE, 0.01f );
				break;
			case SHAMAN_PURPLE:
				size( 2 );
				pour( ShamanParticle.PURPLE, 0.01f );
				break;
			case SHAMAN_ELMO:
				size( 2 );
				pour( ShamanParticle.ELMO, 0.01f );
				break;
			case ELMO:
				size( 5 );
				pour( ElmoParticle.FACTORY, 0.01f );
				break;
			case POISON:
				size( 3 );
				pour( PoisonParticle.MISSILE, 0.01f );
				break;

			case FIRE_CONE:
				size( 10 );
				pour( FlameParticle.FACTORY, 0.03f );
				break;
			case FOLIAGE_CONE:
				size( 10 );
				pour( LeafParticle.GENERAL, 0.03f );
				break;
			case RAINBOW_CONE:
				size( 10 );
				pour( RainbowParticle.BURST, 0.03f );
				break;
		}

		revive();
	}
	
	public void size( float size ) {
		x -= size / 2;
		y -= size / 2;
		width = height = size;
	}
	
	public void setSpeed( float newSpeed ){
		PointF d = PointF.diff( to, new PointF(x, y) );
		PointF speed = new PointF( d ).normalize().scale( newSpeed );
		sx = speed.x;
		sy = speed.y;
		time = d.length() / newSpeed;
	}

	//convenience method for the common case of a bolt going from a character to a tile or enemy
	public static MagicMissile boltFromChar(Group group, int type, Visual sprite, int to, Callback callback){
		MagicMissile missile = ((MagicMissile)group.recycle( MagicMissile.class ));
		if (Actor.findChar(to) != null){
			missile.reset(type, sprite.center(), Actor.findChar(to).sprite.destinationCenter(), callback);
		} else {
			missile.reset(type, sprite, to, callback);
		}
		return missile;
	}

	@Override
	protected boolean isFrozen() {
		return false; //cannot be frozen
	}

	@Override
	public void update() {
		super.update();
		if (on) {
			float d = Game.elapsed;
			x += sx * d;
			y += sy * d;
			if ((time -= d) <= 0) {
				on = false;
				if (callback != null ) callback.call();
			}
		}
	}
	
	public static class MagicParticle extends DrawnParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((MagicParticle) emitter.recycle( MagicParticle.class )).reset( x, y );
			}
		};

		public static final Emitter.Factory ATTRACTING = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((MagicParticle) emitter.recycle( MagicParticle.class )).resetAttract( x, y );
			}
		};

		public void reset( float x, float y ) {
			begin( GLINT, x, y, 0.5f );
			glow( 0x88CCFF, 0.2f );
			scatter( 0, 12 );
			twinkle( 2 );
		}

		public void resetAttract( float x, float y ) {
			reset( x, y );
			scatter( 16, 32 );
			place( x - speed.x * lifespan, y - speed.y * lifespan );
		}

		@Override
		public void update() {
			super.update();
			twinkle( 2 );
		}
	}
	
	public static class EarthParticle extends DrawnParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((EarthParticle) emitter.recycle( EarthParticle.class )).reset( x, y );
			}
		};

		public static final Emitter.Factory BURST = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((EarthParticle) emitter.recycle( EarthParticle.class )).resetBurst( x, y );
			}
		};

		public static final Emitter.Factory ATTRACT = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((EarthParticle) emitter.recycle( EarthParticle.class )).resetAttract( x, y );
			}
		};

		private static final int DUST_COLOR = 0xA88458;

		private boolean slides, dust;

		private void clod( float x, float y ) {
			begin( CLOD, x, y, 0.5f );
			slides = true;
			dust = false;
			show( Random.Int( FRAMES ) );
		}

		//흙덩이가 구르며 떨어져 나가고 그 사이로 흙먼지가 남음
		public void reset( float x, float y ) {
			if (Random.Int( 3 ) == 0) {
				begin( PUFF, x, y, 0.6f );
				slides = dust = true;
				hardlight( DUST_COLOR );
				scatter( 0, 10 );
				scale.set( Random.Float( 0.4f, 0.7f ) );
				show( 0 );
			} else {
				clod( x, y );
				scatter( 8, 40 );
				scale.set( Random.Float( 0.7f, 1.4f ) );
				angle = Random.Float( 360 );
				angularSpeed = Random.Float( -540, 540 );
			}
		}

		public void resetBurst( float x, float y ) {
			clod( x, y );
			scatter( 40, 70 );
		}

		public void resetAttract( float x, float y ) {
			clod( x, y );
			slides = false;
			scatter( 24, 32 );
			place( x - speed.x * lifespan, y - speed.y * lifespan );
		}

		@Override
		public void update() {
			super.update();
			if (slides) drag( 0.05f );
			if (dust) showAge();
			am = dust ? 0.55f * (1 - age()) : Math.min( 1, 4 * (1 - age()) );
		}
	}
	
	public static class ShamanParticle extends DrawnParticle {

		public static final Emitter.Factory RED = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((ShamanParticle) emitter.recycle( ShamanParticle.class )).reset( x, y, 0xFF4D4D );
			}
		};

		public static final Emitter.Factory BLUE = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((ShamanParticle) emitter.recycle( ShamanParticle.class )).reset( x, y, 0x6699FF );
			}
		};

		public static final Emitter.Factory PURPLE = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((ShamanParticle) emitter.recycle( ShamanParticle.class )).reset( x, y, 0xBB33FF );
			}
		};

		public static final Emitter.Factory ELMO = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((ShamanParticle) emitter.recycle( ShamanParticle.class )).reset( x, y, 0x44EE80 );
			}
		};

		private int color;

		//흙빛에서 제 색으로 물듦
		public void reset( float x, float y, int color ) {
			begin( GLINT, x, y, 0.6f );
			this.color = color;
			scatter( 0, 12 );
			update();
		}

		@Override
		public void update() {
			super.update();
			glow( ColorMath.interpolate( 0xB07828, color, Math.min( 1, 2 * age() ) ), 0.15f );
			twinkle( 2 );
		}
	}
	
	public static class WhiteParticle extends DrawnParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((WhiteParticle) emitter.recycle( WhiteParticle.class )).reset( x, y );
			}
		};

		//맞은 자리의 번쩍임 하나와 사방으로 튀는 빛 조각
		public static final Emitter.Factory HIT = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((WhiteParticle) emitter.recycle( WhiteParticle.class )).resetHit( x, y, index == 0 );
			}
		};

		private static final int[] SHRINKING = { 3, 3, 2, 2, 1, 1, 0, 0 };

		private boolean hit;

		public void reset( float x, float y ) {
			begin( GLINT, x, y, Random.Float( 0.3f, 0.6f ) );
			hit = false;
			scatter( 4, 26 );
			angle = Random.Float( 90 );
			angularSpeed = Random.Float( -240, 240 );
			twinkle( 2 );
		}

		private void resetHit( float x, float y, boolean flash ) {
			begin( GLINT, x, y, flash ? 0.25f : Random.Float( 0.4f, 0.65f ) );
			hit = true;
			if (flash) scale.set( 2.2f );
			else {
				scatter( 50, 95 );
				scale.set( Random.Float( 0.8f, 1.3f ) );
			}
			show( SHRINKING[0] );
		}

		@Override
		public void update() {
			super.update();
			drag( 0.1f );
			if (!hit) twinkle( 2 );
			else {
				show( SHRINKING[Math.min( FRAMES - 1, (int) (age() * FRAMES) )] );
				am = Math.min( 1, 3 * (1 - age()) );
			}
		}
	}

	public static class SlowParticle extends DrawnParticle {

		private static final int COLOR = 0xD6D0C4;

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((SlowParticle) emitter.recycle( SlowParticle.class )).reset( x, y );
			}
		};

		//밀려난 공기. 화살을 따라가면 상대에게 무언가 걸어 주는 것처럼 보이므로 지나간 자리에 남김
		public void reset( float x, float y ) {
			begin( PUFF, x, y, Random.Float( 0.25f, 0.45f ) );
			hardlight( COLOR );
			scatter( 0, 16 );
			angle = Random.Int( 4 ) * 90;
			scale.set( Random.Float( 0.35f, 0.65f ) );
			update();
		}

		@Override
		public void update() {
			super.update();
			showAge();
			am = 0.5f * (1 - age());
		}
	}

	public static class ForceParticle extends DrawnParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((ForceParticle) emitter.recycle( ForceParticle.class )).reset( index, x, y );
			}
		};

		//여덟 방향에서 가운데로 모임
		public void reset( int index, float x, float y ) {
			begin( STREAK, x, y, 0.5f );
			hardlight( 0xEBF0FF );
			speed.polar( PointF.PI2 / 8 * index, 24 );
			angle = 45 * index;
			place( x - speed.x * lifespan, y - speed.y * lifespan );
			update();
		}

		@Override
		public void update() {
			super.update();
			showAge();
			am = Math.min( 1, 2 * age() );
		}
	}

	public static class WardParticle extends DrawnParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((WardParticle) emitter.recycle( WardParticle.class )).reset( x, y );
			}
			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public static final Emitter.Factory UP = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((WardParticle) emitter.recycle( WardParticle.class )).resetUp( x, y );
			}
		};

		//지나간 줄을 따라 이어지는 빛 덩이. 흩어지지 않고 제자리에서 작아짐
		public void reset( float x, float y ) {
			begin( ORB, x, y, 0.5f );
			scatter( 0, 3 );
			update();
		}

		public void resetUp( float x, float y ) {
			reset( x, y );
			angularSpeed = 0;
			speed.set( Random.Float( -4, +4 ), -Random.Float( 26, 36 ) );
		}

		@Override
		public void update() {
			super.update();
			showAge();
			am = 0.55f * Math.min( 1, 2.5f * (1 - age()) );
		}
	}
}

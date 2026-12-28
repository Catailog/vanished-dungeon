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

import dev.catailog.vanisheddungeon.effects.classic.ClassicFlowParticle;
import dev.catailog.vanisheddungeon.effects.particles.FlowParticle;
import com.watabou.noosa.Image;
import com.watabou.noosa.Group;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.levels.CityLevel;
import dev.catailog.vanisheddungeon.levels.SewerLevel;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.GooSprite;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.effects.particles.BloodParticle;
import dev.catailog.vanisheddungeon.effects.particles.ChallengeParticle;
import dev.catailog.vanisheddungeon.effects.particles.CorrosionParticle;
import dev.catailog.vanisheddungeon.effects.particles.EarthParticle;
import dev.catailog.vanisheddungeon.effects.particles.ElmoParticle;
import dev.catailog.vanisheddungeon.effects.particles.EnergyParticle;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.LeafParticle;
import dev.catailog.vanisheddungeon.effects.particles.PitfallParticle;
import dev.catailog.vanisheddungeon.effects.particles.PoisonParticle;
import dev.catailog.vanisheddungeon.effects.particles.PurpleParticle;
import dev.catailog.vanisheddungeon.effects.particles.RainbowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SacrificialParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SmokeParticle;
import dev.catailog.vanisheddungeon.effects.particles.SnowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SoulParticle;
import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import dev.catailog.vanisheddungeon.effects.particles.WindParticle;
import dev.catailog.vanisheddungeon.effects.particles.WoolParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShaftParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicBlastParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicBloodParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicChallengeParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicCorrosionParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicEarthParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicElmoParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicEnergyParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicFlameParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicLeafParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicPitfallParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicPoisonParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicPurpleParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicRainbowParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSacrificialParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicShadowParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSmokeParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSnowParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSoulParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSparkParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicWindParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicWoolParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicShaftParticle;
import dev.catailog.vanisheddungeon.effects.classic.ClassicMagicParticles;
import dev.catailog.vanisheddungeon.effects.classic.ClassicLevelParticles;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSpeck;
import java.util.IdentityHashMap;

//예전 모습의 효과로 바꿔 보여 줄지. 입자는 뿌리는 순간 아래 표로 바꾸므로 부르는 쪽은 새 모습만 알면 된다.
//입자가 아니거나 뿌리는 방식까지 달라진 것만 부르는 쪽에서 classic()을 본다
public final class EffectLook {

	private EffectLook() {}

	private static boolean classic = false;
	private static boolean picked = false;
	private static IdentityHashMap<Emitter.Factory, Emitter.Style> styles;

	public static boolean classic() {
		return classic;
	}

	//화면을 새로 만들 때마다 설정을 다시 읽음. 화면 중간에 바뀌면 두 모습이 섞임
	public static void refresh() {
		picked = false;
		show( Extras.classicEffects() );
	}

	//효과를 견주어 보는 층에서 고른 모습. 던전 연출을 켜 두지 않았어도 고른 그대로 보인다
	public static void pick( boolean old ) {
		picked = true;
		show( old );
	}

	//꾸미기 효과를 켰을 때만 움직이는 그림에서 씀
	public static boolean moving() {
		return !classic && (picked || Extras.dungeonEffects());
	}

	public static void show( boolean old ) {
		classic = old;
		Emitter.styler = old ? EffectLook::style : null;
	}

	//칸을 가려 뿌리느라 emit을 직접 부르는 곳에서 씀. 이렇게 부르면 표를 거치지 않음
	public static Emitter.Factory of( Emitter.Factory factory ) {
		Emitter.Style style = classic ? style( factory ) : null;
		return style == null ? factory : style.factory;
	}

	private static synchronized Emitter.Style style( Emitter.Factory factory ) {
		if (styles == null) fill();
		Emitter.Style style = styles.get( factory );
		if (style == null && factory instanceof Speck.Source) {
			style = speck( (Speck.Source) factory );
			if (style != null) styles.put( factory, style );
		}
		return style;
	}

	private static Emitter.Style speck( Speck.Source source ) {
		switch (source.type) {
			//예전에는 없던 것
			case Speck.COOLANT: case Speck.GLEAM: case Speck.RED_GLEAM: case Speck.BLUE_GLEAM:
				return null;
			case Speck.GLOOM:
				return new Emitter.Style( ClassicSpeck.factory( ClassicSpeck.SMOKE ) );
			case Speck.RUBBLE:
				return new Emitter.Style( ClassicSpeck.factory( ClassicSpeck.ROCK ) );
			default:
				return new Emitter.Style( ClassicSpeck.factory( source.type, source.lightMode() ) );
		}
	}

	private static void swap( Emitter.Factory modern, Emitter.Factory classic ) {
		styles.put( modern, new Emitter.Style( classic ) );
	}

	private static void fill() {
		styles = new IdentityHashMap<>();
		swap( BlastParticle.FACTORY, ClassicBlastParticle.FACTORY );
		swap( BloodParticle.FACTORY, ClassicBloodParticle.FACTORY );
		swap( BloodParticle.BURST, ClassicBloodParticle.BURST );
		swap( ChallengeParticle.FACTORY, ClassicChallengeParticle.FACTORY );
		swap( CorrosionParticle.MISSILE, ClassicCorrosionParticle.MISSILE );
		swap( CorrosionParticle.SPLASH, ClassicCorrosionParticle.SPLASH );
		swap( EarthParticle.FACTORY, ClassicEarthParticle.FACTORY );
		swap( EarthParticle.SMALL, ClassicEarthParticle.SMALL );
		swap( EarthParticle.FALLING, ClassicEarthParticle.FALLING );
		swap( ElmoParticle.FACTORY, ClassicElmoParticle.FACTORY );
		swap( EnergyParticle.FACTORY, ClassicEnergyParticle.FACTORY );
		swap( FlameParticle.FACTORY, ClassicFlameParticle.FACTORY );
		swap( LeafParticle.GENERAL, ClassicLeafParticle.GENERAL );
		swap( LeafParticle.LEVEL_SPECIFIC, ClassicLeafParticle.LEVEL_SPECIFIC );
		swap( PitfallParticle.FACTORY4, ClassicPitfallParticle.FACTORY4 );
		swap( PitfallParticle.FACTORY8, ClassicPitfallParticle.FACTORY8 );
		swap( PoisonParticle.MISSILE, ClassicPoisonParticle.MISSILE );
		swap( PoisonParticle.SPLASH, ClassicPoisonParticle.SPLASH );
		swap( PurpleParticle.BURST, ClassicPurpleParticle.BURST );
		swap( RainbowParticle.BURST, ClassicRainbowParticle.BURST );
		swap( SacrificialParticle.FACTORY, ClassicSacrificialParticle.FACTORY );
		swap( ShadowParticle.MISSILE, ClassicShadowParticle.MISSILE );
		swap( ShadowParticle.UP, ClassicShadowParticle.UP );
		swap( SmokeParticle.FACTORY, ClassicSmokeParticle.FACTORY );
		swap( SmokeParticle.SPEW, ClassicSmokeParticle.SPEW );
		swap( SnowParticle.FACTORY, ClassicSnowParticle.FACTORY );
		swap( SoulParticle.FACTORY, ClassicSoulParticle.FACTORY );
		swap( SoulParticle.WARDEN, ClassicSoulParticle.WARDEN );
		swap( SparkParticle.FACTORY, ClassicSparkParticle.FACTORY );
		swap( SparkParticle.STATIC, ClassicSparkParticle.STATIC );
		swap( FlowParticle.FACTORY, ClassicFlowParticle.FACTORY );
		swap( WindParticle.FACTORY, ClassicWindParticle.FACTORY );
		swap( WoolParticle.FACTORY, ClassicWoolParticle.FACTORY );
		swap( MagicMissile.MagicParticle.FACTORY, ClassicMagicParticles.MagicParticle.FACTORY );
		swap( MagicMissile.MagicParticle.ATTRACTING, ClassicMagicParticles.MagicParticle.ATTRACTING );
		swap( MagicMissile.EarthParticle.FACTORY, ClassicMagicParticles.EarthParticle.FACTORY );
		swap( MagicMissile.EarthParticle.BURST, ClassicMagicParticles.EarthParticle.BURST );
		swap( MagicMissile.EarthParticle.ATTRACT, ClassicMagicParticles.EarthParticle.ATTRACT );
		swap( MagicMissile.ShamanParticle.RED, ClassicMagicParticles.ShamanParticle.RED );
		swap( MagicMissile.ShamanParticle.BLUE, ClassicMagicParticles.ShamanParticle.BLUE );
		swap( MagicMissile.ShamanParticle.PURPLE, ClassicMagicParticles.ShamanParticle.PURPLE );
		swap( MagicMissile.ShamanParticle.ELMO, ClassicMagicParticles.ShamanParticle.ELMO );
		swap( MagicMissile.WhiteParticle.FACTORY, ClassicMagicParticles.WhiteParticle.FACTORY );
		swap( MagicMissile.SlowParticle.FACTORY, ClassicMagicParticles.SlowParticle.FACTORY );
		swap( MagicMissile.ForceParticle.FACTORY, ClassicMagicParticles.ForceParticle.FACTORY );
		swap( MagicMissile.WardParticle.FACTORY, ClassicMagicParticles.WardParticle.FACTORY );
		swap( MagicMissile.WardParticle.UP, ClassicMagicParticles.WardParticle.UP );
		swap( GooSprite.GooParticle.FACTORY, ClassicLevelParticles.GooParticle.FACTORY );
		swap( CityLevel.GreenFlame.factory, ClassicLevelParticles.GREEN_FLAME );
		swap( CityLevel.Smoke.factory, ClassicLevelParticles.CHIMNEY );
		swap( SewerLevel.Sink.factory, ClassicLevelParticles.DRAIN );

		styles.put( GooSprite.BoilParticle.FACTORY, new Emitter.Style( ClassicLevelParticles.GooParticle.FACTORY ) {
			@Override
			protected float interval( float interval, int quantity ) {
				return interval == 0.04f ? 0.03f : 0.04f;
			}
		} );
		styles.put( EarthParticle.GRIT, new Emitter.Style( ClassicSpeck.factory( ClassicSpeck.ROCK ) ) {
			@Override
			protected int quantity( float interval, int quantity ) {
				return quantity - 2;
			}
		} );
		styles.put( MagicMissile.WhiteParticle.HIT, new Emitter.Style( Splash.fountain( 0xFFFFFFFF ) ) {
			@Override
			protected int quantity( float interval, int quantity ) {
				return quantity - 6;
			}
		} );
		styles.put( ShadowParticle.CURSE, new Emitter.Style( CURSE ) );
		styles.put( ShaftParticle.FACTORY, new Emitter.Style( ClassicShaftParticle.FACTORY ) {
			@Override
			protected float interval( float interval, int quantity ) {
				return interval == 0.4f ? 0.2f : interval == 0.5f ? 0.3f : interval / 3;
			}

			@Override
			protected int quantity( float interval, int quantity ) {
				return interval == 0.4f ? quantity + 1 : interval == 0.5f ? quantity * 2 : quantity * 3;
			}
		} );
		styles.put( ShaftParticle.SPARSE, new Emitter.Style( ClassicShaftParticle.FACTORY ) {
			@Override
			protected float interval( float interval, int quantity ) {
				return 0.9f;
			}
		} );
	}

	//새 모습은 몸 한가운데에서 퍼지지만 예전에는 몸 전체에서 나왔음
	private static final Emitter.Factory CURSE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			if (emitter.width == 0) {
				x += Random.Float( -6, 6 );
				y += Random.Float( -7, 7 );
			}
			ClassicShadowParticle.CURSE.emit( emitter, index, x, y );
		}

		@Override
		public boolean lightMode() {
			return ClassicShadowParticle.CURSE.lightMode();
		}
	};

	//길을 고를 때 머리 위에 뿌려지던 별
	static void ascend( CharSprite hero, boolean crown ) {
		Emitter e = crown ? hero.emitter() : hero.centerEmitter();
		if (e == null) return;
		if (crown) {
			e.burst( ClassicSpeck.factory( ClassicSpeck.CROWN ), 12 );
			return;
		}
		e.pos( e.x - 2, e.y - 6, 4, 4 );
		e.start( ClassicSpeck.factory( ClassicSpeck.MASK ), 0.05f, 20 );
	}

	//한 알씩 직접 뿌리는 곳에서 씀
	public static Image speck( Group group, float x, float y, int type ) {
		if (classic) {
			ClassicSpeck old = (ClassicSpeck) group.recycle( ClassicSpeck.class );
			old.reset( 0, x, y, type );
			return old;
		}
		Speck speck = (Speck) group.recycle( Speck.class );
		speck.reset( 0, x, y, type );
		return speck;
	}
}

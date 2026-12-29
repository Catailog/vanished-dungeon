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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSparkParticle;
import dev.catailog.vanisheddungeon.effects.particles.FlowParticle;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Visual;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.BedlamGas;
import dev.catailog.vanisheddungeon.actors.blobs.CoolingMist;
import dev.catailog.vanisheddungeon.actors.blobs.DecoyMist;
import dev.catailog.vanisheddungeon.actors.blobs.GooWarn;
import dev.catailog.vanisheddungeon.actors.blobs.PandoraBlob;
import dev.catailog.vanisheddungeon.actors.blobs.ScatteredFlame;
import dev.catailog.vanisheddungeon.actors.blobs.SlowGas;
import dev.catailog.vanisheddungeon.actors.blobs.VaultFlameTraps;
import dev.catailog.vanisheddungeon.actors.blobs.Ward;
import dev.catailog.vanisheddungeon.actors.buffs.PandoraPlagues.Plague;
import dev.catailog.vanisheddungeon.actors.mobs.PandoraBox;
import dev.catailog.vanisheddungeon.actors.mobs.Pylon;
import dev.catailog.vanisheddungeon.actors.mobs.SpectralNecromancer;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.PirateFlag;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.PirateSailor;
import dev.catailog.vanisheddungeon.effects.CoolantBlob;
import dev.catailog.vanisheddungeon.effects.HarpoonRope;
import dev.catailog.vanisheddungeon.effects.Identification;
import dev.catailog.vanisheddungeon.effects.Lightning;
import dev.catailog.vanisheddungeon.effects.MawBite;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Surprise;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.levels.rooms.special.MagicalFireRoom;
import dev.catailog.vanisheddungeon.sprites.PandoraBoxSprite;
import dev.catailog.vanisheddungeon.actors.blobs.BewilderGas;
import dev.catailog.vanisheddungeon.actors.blobs.Blizzard;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.ConfusionGas;
import dev.catailog.vanisheddungeon.actors.blobs.CorrosiveGas;
import dev.catailog.vanisheddungeon.actors.blobs.Electricity;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.actors.blobs.Foliage;
import dev.catailog.vanisheddungeon.actors.blobs.Freezing;
import dev.catailog.vanisheddungeon.actors.blobs.Glue;
import dev.catailog.vanisheddungeon.actors.blobs.HealingMist;
import dev.catailog.vanisheddungeon.actors.blobs.Inferno;
import dev.catailog.vanisheddungeon.actors.blobs.ParalyticGas;
import dev.catailog.vanisheddungeon.actors.blobs.Regrowth;
import dev.catailog.vanisheddungeon.actors.blobs.SacrificialFire;
import dev.catailog.vanisheddungeon.actors.blobs.Smog;
import dev.catailog.vanisheddungeon.actors.blobs.SmokeScreen;
import dev.catailog.vanisheddungeon.actors.blobs.SpilledSpirits;
import dev.catailog.vanisheddungeon.actors.blobs.StenchGas;
import dev.catailog.vanisheddungeon.actors.blobs.StormCloud;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.blobs.WaterOfAwareness;
import dev.catailog.vanisheddungeon.actors.blobs.WaterOfHealth;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.mobs.Antlion;
import dev.catailog.vanisheddungeon.actors.mobs.Bat;
import dev.catailog.vanisheddungeon.actors.mobs.Brute;
import dev.catailog.vanisheddungeon.actors.mobs.Crab;
import dev.catailog.vanisheddungeon.actors.mobs.DM100;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.Elemental;
import dev.catailog.vanisheddungeon.actors.mobs.Eye;
import dev.catailog.vanisheddungeon.actors.mobs.FetidRat;
import dev.catailog.vanisheddungeon.actors.mobs.Gnoll;
import dev.catailog.vanisheddungeon.actors.mobs.Golem;
import dev.catailog.vanisheddungeon.actors.mobs.Goo;
import dev.catailog.vanisheddungeon.actors.mobs.Guard;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Monk;
import dev.catailog.vanisheddungeon.actors.mobs.Necromancer;
import dev.catailog.vanisheddungeon.actors.mobs.Rat;
import dev.catailog.vanisheddungeon.actors.mobs.Shaman;
import dev.catailog.vanisheddungeon.actors.mobs.Skeleton;
import dev.catailog.vanisheddungeon.actors.mobs.Snake;
import dev.catailog.vanisheddungeon.actors.mobs.Spinner;
import dev.catailog.vanisheddungeon.actors.mobs.Succubus;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.actors.mobs.Thief;
import dev.catailog.vanisheddungeon.actors.mobs.Warlock;
import dev.catailog.vanisheddungeon.actors.mobs.WatersacToad;
import dev.catailog.vanisheddungeon.actors.mobs.Wraith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.effects.AreaBurst;
import dev.catailog.vanisheddungeon.effects.AscendSign;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.CellParticles;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.MagicMissile;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.SpellSprite;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.effects.Wound;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.effects.particles.BloodParticle;
import dev.catailog.vanisheddungeon.effects.particles.ChallengeParticle;
import dev.catailog.vanisheddungeon.effects.particles.CorrosionParticle;
import dev.catailog.vanisheddungeon.effects.particles.EarthParticle;
import dev.catailog.vanisheddungeon.effects.particles.ElmoParticle;
import dev.catailog.vanisheddungeon.effects.particles.EnergyParticle;
import dev.catailog.vanisheddungeon.effects.particles.FateLight;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.LeafParticle;
import dev.catailog.vanisheddungeon.effects.particles.PitfallParticle;
import dev.catailog.vanisheddungeon.effects.particles.PoisonParticle;
import dev.catailog.vanisheddungeon.effects.particles.PurpleParticle;
import dev.catailog.vanisheddungeon.effects.particles.RainbowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SacrificialParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShaftParticle;
import dev.catailog.vanisheddungeon.effects.particles.SmokeParticle;
import dev.catailog.vanisheddungeon.effects.particles.SnowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SoulParticle;
import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import dev.catailog.vanisheddungeon.effects.particles.WindParticle;
import dev.catailog.vanisheddungeon.effects.particles.WoolParticle;
import dev.catailog.vanisheddungeon.items.CinderMask;
import dev.catailog.vanisheddungeon.items.CoreFlameSuppressor;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.KingsCrown;
import dev.catailog.vanisheddungeon.items.TengusMask;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.GooSprite;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;

import java.util.ArrayList;
import java.util.List;

/** 입자 테스트 층의 자리들. 자리마다 게임에서 쓰는 개수와 간격 그대로 효과를 되풀이한다. */
public class EffectStation {

	public enum Prop { NONE, HERO, WALL, WATER, WELL, CHASM, FALLS, FALLS_SIDE, FALLS_BACK, ALTAR }

	enum Pace {
		//한 번 터지고 끝나는 것, 이어지는 것, 서로 겨누고 쏘는 것, 여러 가지를 차례로 보여 주는 것
		BRIEF( 2.5f ), STEADY( 6 ), AIMED( 5 ), LONG( 13 );

		final float period;

		Pace( float period ) {
			this.period = period;
		}
	}

	interface Act {
		void play( Stage stage );
	}

	interface Spot {
		void at( int x, int y );
	}

	public static final List<List<EffectStation>> ROWS = new ArrayList<>();

	public final String key;
	public final Prop prop;
	public final Class<? extends Mob> mob;
	final Pace pace;
	final Act act;

	private EffectStation( String key, Pace pace, Prop prop, Class<? extends Mob> mob, Act act ) {
		this.key = key;
		this.pace = pace;
		this.prop = prop;
		this.mob = mob;
		this.act = act;
	}

	//그림이 아니라 진짜 영웅 위에 나오는 것. 옆자리와 겹치지 않게 바로 앞에 섰을 때만 보여 준다
	boolean onHero() {
		return key.equals( "ascend" ) || key.equals( "marks" );
	}

	private static void add( int row, String key, Pace pace, Prop prop, Act act ) {
		row( row ).add( new EffectStation( key, pace, prop, null, act ) );
	}

	private static void add( int row, String key, Pace pace, Class<? extends Mob> mob, Act act ) {
		row( row ).add( new EffectStation( key, pace, Prop.NONE, mob, act ) );
	}

	private static List<EffectStation> row( int row ) {
		while (ROWS.size() <= row) ROWS.add( new ArrayList<>() );
		return ROWS.get( row );
	}

	static {
		add( 0, "fire", Pace.STEADY, Prop.NONE, s -> { s.blob( Fire.class, 1, 4 ); } );
		add( 0, "burning", Pace.STEADY, Gnoll.class, s -> { s.body().pour( FlameParticle.FACTORY, 0.06f ); } );
		add( 0, "freezing", Pace.STEADY, Prop.NONE, s -> { s.blob( Freezing.class, 1, 4 ); } );
		add( 0, "chilled", Pace.STEADY, Crab.class, s -> { s.body().pour( SnowParticle.FACTORY, 0.1f ); } );
		add( 0, "grass", Pace.STEADY, Prop.NONE, s -> { for (int i = -2; i <= 2; i++) { int x = i; s.after( 0.4f * (i + 2), () -> s.area( x, 0 ).burst( LeafParticle.LEVEL_SPECIFIC, 4 ) ); } } );
		add( 0, "plant", Pace.BRIEF, Prop.NONE, s -> { s.area( 0, 0 ).burst( LeafParticle.GENERAL, 6 ); } );
		add( 0, "regrowth", Pace.AIMED, Prop.NONE, s -> { s.bolt( MagicMissile.FOLIAGE_CONE, () -> s.blob( Regrowth.class, 1, 4 ) ); } );
		add( 0, "foliage", Pace.STEADY, Prop.NONE, s -> { s.blob( Foliage.class, 1, 1 ); } );
		add( 0, "blood", Pace.BRIEF, Crab.class, s -> { Splash.at( s.point( 0 ), 0, 1.6f, 0xFFBB0000, 8 ); } );
		add( 0, "sink", Pace.STEADY, Prop.WALL, s -> { s.layer().add( new SewerLevel.Sink( s.wall() ) ); } );
		add( 0, "goo", Pace.STEADY, Goo.class, s -> { s.body().pour( GooSprite.GooParticle.FACTORY, 0.04f ); s.after( 2.5f, () -> s.area( 2, 0 ).pour( GooSprite.BoilParticle.FACTORY, 0.09f ) ); } );
		add( 0, "stench", Pace.STEADY, FetidRat.class, s -> { s.body().pour( Speck.factory( Speck.STENCH ), 0.7f ); } );
		add( 0, "missile", Pace.AIMED, Snake.class, s -> { s.bolt( MagicMissile.MAGIC_MISSILE, () -> s.center( 0, 0 ).burst( MagicMissile.WhiteParticle.HIT, 11 ) ); } );
		add( 0, "ripple", Pace.BRIEF, Prop.WATER, s -> { for (int i = -1; i <= 1; i++) { int x = i; s.after( 0.4f * (i + 1), () -> GameScene.ripple( s.cell( x, 0 ) ) ); } } );
		add( 0, "steam", Pace.BRIEF, Prop.WATER, s -> { s.cells( 1, ( x, y ) -> CellEmitter.steam( s.cell( x, y ), 4 ) ); } );
		add( 0, "toxic", Pace.STEADY, Rat.class, s -> { s.blob( ToxicGas.class, 2, 30 ); } );
		add( 0, "paralytic", Pace.STEADY, Crab.class, s -> { s.blob( ParalyticGas.class, 2, 30 ); } );
		add( 0, "star", Pace.BRIEF, Mimic.class, s -> { s.area( 0, 0 ).burst( Speck.factory( Speck.STAR ), 10 ); } );
		add( 0, "healing", Pace.AIMED, Prop.WELL, s -> { s.blob( WaterOfHealth.class, 0, 1 ); s.after( 2.5f, () -> { s.hero().start( Speck.factory( Speck.HEALING ), 0.4f, 4 ); s.area( -3, 0 ).start( ShaftParticle.FACTORY, 0.4f, 2 ); } ); } );
		add( 0, "question", Pace.STEADY, Prop.WELL, s -> { s.blob( WaterOfAwareness.class, 0, 1 ); } );
		add( 0, "up", Pace.BRIEF, Prop.HERO, s -> { s.body().start( Speck.factory( Speck.UP ), 0.2f, 3 ); } );
		add( 0, "discover", Pace.BRIEF, Prop.WALL, s -> { s.area( 0, -2 ).start( Speck.factory( Speck.DISCOVER ), 0.025f, 20 ); } );
		add( 0, "coin", Pace.BRIEF, Prop.NONE, s -> { s.center( 0, 0 ).burst( Speck.factory( Speck.COIN ), 5 ); } );
		add( 0, "note", Pace.BRIEF, Gnoll.class, s -> { s.heart().start( Speck.factory( Speck.NOTE ), 0.3f, 5 ); } );
		add( 0, "light", Pace.BRIEF, Prop.HERO, s -> { s.body().start( Speck.factory( Speck.LIGHT ), 0.2f, 3 ); } );
		add( 1, "lightning", Pace.STEADY, DM100.class, s -> { s.center( 0, 0 ).burst( SparkParticle.FACTORY, 3 ); s.after( 1, () -> s.center( 0, 0 ).burst( SparkParticle.FACTORY, 20 ) ); } );
		add( 1, "electricity", Pace.STEADY, Prop.NONE, s -> { s.blob( Electricity.class, 1, 4 ); } );
		add( 1, "static", Pace.STEADY, Elemental.ShockElemental.class, s -> { s.body().pour( SparkParticle.STATIC, 0.06f ); } );
		add( 1, "wind", Pace.STEADY, Prop.CHASM, s -> { s.cells( 1, ( x, y ) -> s.layer().add( new WindParticle.Wind( s.cell( x, y ) ) ) ); } );
		add( 1, "flow", Pace.STEADY, Prop.FALLS, s -> { for (int x = -1; x <= 1; x++) s.layer().add( new FlowParticle.Flow( s.cell( x, -1 ), s.cell( x, 0 ) ) ); } );
		add( 1, "pitfall", Pace.STEADY, Prop.NONE, s -> { s.cells( 1, ( x, y ) -> s.area( x, y ).burst( PitfallParticle.FACTORY4, 8 ) ); s.after( 1.5f, () -> s.cells( 1, ( x, y ) -> s.area( x, y ).burst( PitfallParticle.FACTORY8, 12 ) ) ); } );
		add( 1, "bomb", Pace.BRIEF, Thief.class, s -> { s.center( 0, 0 ).burst( BlastParticle.FACTORY, 30 ); s.cells( 1, ( x, y ) -> s.area( x, y ).burst( SmokeParticle.FACTORY, 4 ) ); } );
		add( 1, "fuse", Pace.STEADY, Tengu.class, s -> { s.center( 1, 0 ).pour( SmokeParticle.SPEW, 0.05f ); } );
		add( 1, "smoke", Pace.STEADY, Thief.class, s -> { s.blob( SmokeScreen.class, 2, 20 ); } );
		add( 1, "glue", Pace.STEADY, Guard.class, s -> { s.blob( Glue.class, 1, 4 ); } );
		add( 1, "disintegration", Pace.BRIEF, Skeleton.class, s -> { for (int i = -2; i <= 2; i++) s.center( i, 0 ).burst( PurpleParticle.BURST, 2 ); } );
		add( 1, "curse", Pace.BRIEF, Prop.HERO, s -> { s.heart().burst( ShadowParticle.CURSE, 10 ); } );
		add( 1, "uncurse", Pace.BRIEF, Prop.HERO, s -> { s.body().start( ShadowParticle.UP, 0.05f, 10 ); } );
		add( 1, "sacrifice", Pace.STEADY, Prop.ALTAR, s -> { s.blob( SacrificialFire.class, 0, 6 ); s.after( 2.5f, () -> s.area( 0, 0 ).burst( SacrificialParticle.FACTORY, 20 ) ); } );
		add( 1, "corrosion", Pace.AIMED, Guard.class, s -> { s.bolt( MagicMissile.CORROSION, () -> { s.area( 0, 0 ).burst( CorrosionParticle.SPLASH, 6 ); s.blob( CorrosiveGas.class, 1, 20 ); } ); } );
		add( 1, "vertigo", Pace.STEADY, Guard.class, s -> { s.blob( ConfusionGas.class, 2, 30 ); } );
		add( 1, "bone", Pace.BRIEF, Skeleton.class, s -> { s.center( 0, 0 ).burst( Speck.factory( Speck.BONE ), 6 ); } );
		add( 1, "rattle", Pace.STEADY, Necromancer.class, s -> { s.area( 2, 0 ).pour( Speck.factory( Speck.RATTLE ), 0.2f ); } );
		add( 1, "wool", Pace.BRIEF, Prop.NONE, s -> { s.area( 0, 0 ).burst( Speck.factory( Speck.WOOL ), 6 ); s.area( 2, 0 ).burst( WoolParticle.FACTORY, 5 ); } );
		add( 1, "change", Pace.BRIEF, Prop.HERO, s -> { s.body().start( Speck.factory( Speck.CHANGE ), 0.2f, 10 ); } );
		add( 1, "soul", Pace.STEADY, Wraith.class, s -> { s.center( 0, 0 ).burst( SoulParticle.FACTORY, 6 ); s.area( 2, 0 ).pour( SoulParticle.WARDEN, 0.3f ); } );
		add( 2, "earthroot", Pace.BRIEF, Prop.HERO, s -> { s.bottom( 0, 0 ).start( EarthParticle.FACTORY, 0.05f, 8 ); } );
		add( 2, "livingearth", Pace.AIMED, Bat.class, s -> { s.bolt( MagicMissile.EARTH, () -> { s.heart().burst( MagicMissile.EarthParticle.BURST, 6 ); s.hero().burst( MagicMissile.EarthParticle.ATTRACT, 9 ); } ); } );
		add( 2, "shield", Pace.STEADY, Gnoll.class, s -> { s.body().pour( EarthParticle.SMALL, 0.15f ); } );
		add( 2, "burrow", Pace.BRIEF, Antlion.class, s -> { s.area( 0, 0 ).burst( EarthParticle.GRIT, 7 ); } );
		add( 2, "rockfall", Pace.STEADY, Brute.class, s -> { s.cells( 1, ( x, y ) -> s.area( x, y ).pour( EarthParticle.FALLING, 0.1f ) ); s.after( 1.5f, () -> s.cells( 1, ( x, y ) -> s.area( x, y ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 ) ) ); } );
		add( 2, "rubble", Pace.BRIEF, Prop.NONE, s -> { s.area( 0, 0 ).burst( Speck.factory( Speck.RUBBLE ), 6 ); } );
		add( 2, "dust", Pace.BRIEF, Prop.NONE, s -> { s.area( 0, 0 ).burst( Speck.factory( Speck.DUST ), 6 ); } );
		add( 2, "poison", Pace.AIMED, Spinner.class, s -> { s.bolt( MagicMissile.POISON, () -> s.center( 0, 0 ).burst( PoisonParticle.SPLASH, 5 ) ); } );
		add( 2, "vein", Pace.STEADY, Prop.WALL, s -> { PointF p = DungeonTilemap.tileToWorld( s.wall() ); for (int i = 0; i < 16; i++) s.after( 0.5f * i, () -> CavesLevel.sparkle( s.layer(), p.x + Random.Float( 16 ), p.y + Random.Float( 16 ) ) ); } );
		add( 2, "levitate", Pace.STEADY, Prop.HERO, s -> { s.body().pour( Speck.factory( Speck.JET ), EffectLook.classic() ? 0.02f : 0.03f ); } );
		add( 2, "blastwave", Pace.AIMED, Brute.class, s -> { s.bolt( MagicMissile.FORCE, () -> WandOfBlastWave.BlastWave.blast( s.cell( 0, 0 ) ) ); } );
		add( 2, "shamanred", Pace.AIMED, Shaman.RedShaman.class, s -> { s.shot( MagicMissile.SHAMAN_RED ); } );
		add( 2, "shamanblue", Pace.AIMED, Shaman.BlueShaman.class, s -> { s.shot( MagicMissile.SHAMAN_BLUE ); } );
		add( 2, "shamanpurple", Pace.AIMED, Shaman.PurpleShaman.class, s -> { s.shot( MagicMissile.SHAMAN_PURPLE ); } );
		add( 2, "forge", Pace.BRIEF, Blacksmith.class, s -> { s.center( 0, 0 ).burst( Speck.factory( Speck.FORGE ), 3 ); } );
		add( 2, "evoke", Pace.BRIEF, Prop.HERO, s -> { s.body().burst( Speck.factory( Speck.EVOKE ), 5 ); } );
		add( 2, "valve", Pace.STEADY, Prop.NONE, s -> { s.area( 0, 0 ).pour( Speck.factory( Speck.SMOKE ), 0.3f ); } );
		add( 2, "coolant", Pace.BRIEF, WatersacToad.class, s -> { s.center( 2, 0 ).burst( Speck.factory( Speck.COOLANT ), 1 ); } );
		add( 3, "elmo", Pace.AIMED, Golem.class, s -> { s.area( 0, 0 ).burst( ElmoParticle.FACTORY, 6 ); s.after( 1.5f, () -> s.bolt( MagicMissile.SHAMAN_ELMO, () -> {} ) ); } );
		add( 3, "magic", Pace.AIMED, Elemental.FrostElemental.class, s -> { s.body().pour( MagicMissile.MagicParticle.FACTORY, 0.06f ); s.after( 1, () -> s.shot( MagicMissile.FROST ) ); } );
		add( 3, "shadow", Pace.AIMED, Warlock.class, s -> { s.shot( MagicMissile.SHADOW ); } );
		add( 3, "energy", Pace.BRIEF, Prop.HERO, s -> { s.heart().burst( EnergyParticle.FACTORY, 15 ); } );
		add( 3, "rainbow", Pace.BRIEF, Monk.class, s -> { for (int i = -2; i <= 2; i++) s.center( i, 0 ).burst( RainbowParticle.BURST, 2 ); s.heart().burst( RainbowParticle.BURST, 13 ); } );
		add( 3, "transfusion", Pace.BRIEF, Monk.class, s -> { for (int i = -2; i <= 2; i++) s.center( i, 0 ).burst( BloodParticle.BURST, 1 ); } );
		add( 3, "bleed", Pace.STEADY, Prop.NONE, s -> { s.area( 0, 0 ).pour( BloodParticle.FACTORY, 0.3f ); } );
		add( 3, "ward", Pace.AIMED, Prop.NONE, s -> { s.bolt( MagicMissile.WARD, () -> s.area( 0, 0 ).burst( MagicMissile.WardParticle.UP, 10 ) ); } );
		add( 3, "beacon", Pace.AIMED, Monk.class, s -> { s.bolt( MagicMissile.BEACON, () -> {} ); } );
		add( 3, "challenge", Pace.STEADY, Prop.HERO, s -> { s.cells( 1, ( x, y ) -> s.area( x, y ).pour( ChallengeParticle.FACTORY, 0.05f ) ); } );
		add( 3, "white", Pace.BRIEF, Prop.NONE, s -> { s.center( 0, 0 ).burst( MagicMissile.WhiteParticle.FACTORY, 10 ); } );
		add( 3, "chimney", Pace.STEADY, Prop.WALL, s -> { s.layer().add( new CityLevel.Smoke( s.wall() ) ); } );
		add( 3, "greenflame", Pace.STEADY, Prop.NONE, s -> { s.center( 0, 0 ).pour( CityLevel.GreenFlame.factory, 0.1f ); } );
		add( 3, "scream", Pace.BRIEF, DwarfKing.class, s -> { CellEmitter.scream( s.cell( 0, 0 ), 0.4f, 2 ); } );
		add( 3, "bubble", Pace.BRIEF, Prop.NONE, s -> { s.cells( 1, ( x, y ) -> s.area( x, y ).start( Speck.factory( Speck.BUBBLE ), 0.25f, 20 ) ); } );
		add( 3, "bewilder", Pace.STEADY, Monk.class, s -> { s.blob( BewilderGas.class, 2, 30 ); } );
		add( 3, "ascend", Pace.LONG, Prop.NONE, s -> { s.ascend(); } );
		add( 3, "marks", Pace.LONG, Prop.NONE, s -> { for (int i = 0; i < 9; i++) { int mark = i; s.after( 1.5f * i, () -> SpellSprite.show( Dungeon.hero, mark ) ); } } );
		add( 4, "heart", Pace.BRIEF, Succubus.class, s -> { s.heart().start( Speck.factory( Speck.HEART ), 0.2f, 5 ); } );
		add( 4, "eye", Pace.STEADY, Eye.class, s -> { s.heart().pour( MagicMissile.MagicParticle.ATTRACTING, 0.05f ); } );
		add( 4, "storm", Pace.STEADY, Crab.class, s -> { s.blob( StormCloud.class, 2, 30 ); } );
		add( 4, "blizzard", Pace.STEADY, Guard.class, s -> { s.blob( Blizzard.class, 2, 30 ); } );
		add( 4, "inferno", Pace.STEADY, Brute.class, s -> { s.blob( Inferno.class, 2, 30 ); } );
		add( 4, "lights", Pace.STEADY, Prop.HERO, s -> { s.body().start( Speck.factory( Speck.YELLOW_LIGHT ), 0.1f, 8 ); s.after( 1.5f, () -> s.body().start( Speck.factory( Speck.BLUE_LIGHT ), 0.1f, 8 ) ); s.after( 3, () -> s.body().start( Speck.factory( Speck.RED_LIGHT ), 0.1f, 8 ) ); } );
		add( 4, "spirits", Pace.STEADY, Prop.NONE, s -> { s.blob( SpilledSpirits.class, 1, 4 ); } );
		add( 4, "mist", Pace.STEADY, Prop.NONE, s -> { s.blob( HealingMist.class, 1, 4 ); } );
		add( 4, "stenchgas", Pace.STEADY, Rat.class, s -> { s.blob( StenchGas.class, 2, 30 ); } );
		add( 4, "smog", Pace.STEADY, Guard.class, s -> { s.blob( Smog.class, 2, 30 ); } );
		add( 4, "burstflame", Pace.BRIEF, Prop.NONE, s -> { AreaBurst.show( s.square( 1 ), CellParticles.Grain.FLAME ); } );
		add( 4, "burstspark", Pace.BRIEF, Prop.NONE, s -> { AreaBurst.show( s.square( 1 ), CellParticles.Grain.SPARK ); } );
		add( 4, "burstshadow", Pace.BRIEF, Prop.NONE, s -> { AreaBurst.show( s.square( 1 ), CellParticles.Grain.SHADOW ); } );
		add( 4, "fate", Pace.BRIEF, Prop.NONE, s -> { s.area( -2, 0 ).start( FateLight.factory( DungeonTilemap.tileCenterToWorld( s.cell( 2, 0 ) ), 0xFFD070 ), 0.05f, 20 ); } );
		add( 4, "wound", Pace.BRIEF, Succubus.class, s -> { Wound.hit( s.cell( 0, 0 ) ); } );
		add( 4, "moods", Pace.LONG, Succubus.class, s -> { s.moods(); } );
		add( 5, "bolt", Pace.AIMED, DM100.class, s -> { s.layer().add( new Lightning( s.point( 0 ), s.point( Stage.SHOOTER ), null ) ); s.hero().burst( SparkParticle.FACTORY, 3 ); } );
		add( 5, "shocker", Pace.LONG, Prop.NONE, s -> { for (int i = 0; i < 4; i++) { boolean plus = i % 2 == 0; s.after( 3 * i, () -> s.charge( Tengu.ShockerAbility.ShockerBlob.class, plus ) ); } } );
		add( 5, "pylon", Pace.STEADY, Pylon.class, s -> { s.drawnToPylon(); } );
		add( 5, "tengufire", Pace.STEADY, Tengu.class, s -> { s.blob( Tengu.FireAbility.FireBlob.class, 1, 4 ); } );
		add( 5, "wideblast", Pace.STEADY, Tengu.class, s -> { s.wideBlast(); } );
		add( 5, "breach", Pace.BRIEF, Prop.NONE, s -> { s.center( 0, 0 ).burst( BlastParticle.FACTORY, 30 ); s.cells( 1, ( x, y ) -> { s.area( x, y ).burst( SmokeParticle.FACTORY, 4 ); s.area( x, y ).burst( Speck.factory( Speck.DUST ), 6 ); } ); } );
		add( 5, "pitone", Pace.STEADY, Prop.NONE, s -> { s.area( 0, 0 ).burst( PitfallParticle.FACTORY4, 8 ); s.after( 1.5f, () -> s.area( 0, 0 ).burst( PitfallParticle.FACTORY8, 12 ) ); } );
		add( 5, "alarm", Pace.BRIEF, Prop.WALL, s -> { CellEmitter.scream( s.cell( 0, 0 ), 0.3f, 3 ); } );
		add( 5, "torch", Pace.STEADY, Prop.WALL, s -> { s.layer().add( new PrisonLevel.Torch( s.wall() ) ); } );
		add( 5, "gather", Pace.STEADY, SpectralNecromancer.class, s -> { s.area( 2, 0 ).pour( EffectLook.classic() ? ShadowParticle.MISSILE : ShadowParticle.GATHER, EffectLook.classic() ? 0.1f : 0.08f ); } );
		add( 5, "purify", Pace.STEADY, Prop.HERO, s -> { s.blob( Ward.class, 1, 4 ); } );
		add( 5, "slow", Pace.STEADY, Guard.class, s -> { s.blob( SlowGas.class, 2, 30 ); } );
		add( 5, "bedlam", Pace.STEADY, Thief.class, s -> { s.blob( BedlamGas.class, 2, 30 ); } );
		add( 5, "decoy", Pace.STEADY, Prop.NONE, s -> { s.blob( DecoyMist.class, 2, 30 ); } );
		add( 5, "target", Pace.STEADY, Prop.NONE, s -> { s.target( TargetedCell.DANGER ); } );
		add( 5, "check", Pace.BRIEF, Prop.NONE, s -> { s.cells( 1, ( x, y ) -> GameScene.checkedCell( s.cell( x, y ), s.cell( -2, 0 ) ) ); } );
		add( 5, "surprise", Pace.BRIEF, Guard.class, s -> { Surprise.hit( s.cell( 0, 0 ) ); } );
		add( 5, "bite", Pace.BRIEF, Thief.class, s -> { MawBite.bite( s.actor() ); } );
		add( 5, "identify", Pace.BRIEF, Prop.HERO, s -> { s.layer().add( new Identification( DungeonTilemap.tileCenterToWorld( s.cell( 0, 0 ) ).offset( 0, -16 ) ) ); } );
		add( 6, "sidefall", Pace.STEADY, Prop.FALLS_SIDE, s -> { for (int y = -1; y <= 1; y++) s.layer().add( new FlowParticle.Flow( s.cell( 1, y ), s.cell( 0, y ) ) ); } );
		add( 6, "backfall", Pace.STEADY, Prop.FALLS_BACK, s -> { for (int x = -1; x <= 1; x++) s.layer().add( new FlowParticle.Flow( s.cell( x, 1 ), s.cell( x, 0 ) ) ); } );
		add( 6, "coolantfly", Pace.AIMED, WatersacToad.class, s -> { CoolantBlob.fly( s.point( 0 ), s.cell( Stage.SHOOTER, 0 ), () -> s.center( Stage.SHOOTER, 0 ).burst( Speck.factory( Speck.COOLANT ), 1 ) ); } );
		add( 6, "goowarn", Pace.STEADY, Goo.class, s -> { s.blob( GooWarn.class, 2, 4 ); } );
		add( 6, "cooling", Pace.STEADY, Elemental.FireElemental.class, s -> { s.blob( CoolingMist.class, 2, 30 ); } );
		add( 6, "scattered", Pace.STEADY, Prop.NONE, s -> { s.blob( ScatteredFlame.class, 1, 4 ); } );
		add( 6, "eternal", Pace.STEADY, Prop.NONE, s -> { s.blob( MagicalFireRoom.EternalFire.class, 0, 1 ); } );
		add( 6, "vaultflame", Pace.STEADY, Prop.NONE, s -> { s.blob( VaultFlameTraps.class, 1, 1 ); s.after( 2.5f, () -> s.cells( 1, ( x, y ) -> s.area( x, y ).start( ElmoParticle.FACTORY, 0.02f, 10 ) ) ); } );
		add( 6, "rope", Pace.STEADY, Gnoll.class, s -> { s.rope(); } );
		add( 6, "slide", Pace.BRIEF, Skeleton.class, s -> { s.slide(); } );
		add( 6, "flag", Pace.BRIEF, PirateFlag.class, s -> { s.area( 0, 0 ).burst( Speck.factory( Speck.DUST ), 5 ); } );
		add( 6, "sailor", Pace.BRIEF, PirateSailor.class, s -> { s.area( 0, 0 ).burst( Speck.factory( Speck.WOOL ), 4 ); } );
		add( 6, "boxflame", Pace.STEADY, PandoraBox.class, s -> { s.box( Plague.FLAME ); } );
		add( 6, "boxgas", Pace.STEADY, PandoraBox.class, s -> { s.box( Plague.GAS ); } );
		add( 6, "boxbolt", Pace.STEADY, PandoraBox.class, s -> { s.box( Plague.BOLT ); } );
		add( 6, "boxdark", Pace.STEADY, PandoraBox.class, s -> { s.box( Plague.DARK ); } );
		add( 6, "boxshades", Pace.STEADY, PandoraBox.class, s -> { s.box( Plague.SHADES ); } );
		add( 6, "boxhope", Pace.STEADY, PandoraBox.class, s -> { s.box( Plague.HOPE ); } );
		add( 6, "pandoraflame", Pace.STEADY, Prop.NONE, s -> { s.blob( PandoraBlob.Flame.class, 1, 4 ); } );
		add( 6, "pandoragas", Pace.STEADY, Prop.NONE, s -> { s.blob( PandoraBlob.Gas.class, 2, 30 ); } );
		add( 6, "pandoradark", Pace.STEADY, Prop.NONE, s -> { s.blob( PandoraBlob.Dark.class, 2, 30 ); } );
	}

	/** 자리 하나가 효과를 그리는 곳. 몬스터는 그림일 뿐이고 효과는 아무에게도 닿지 않는다. */
	public static class Stage extends Group {

		private static class Later {
			float left;
			Runnable run;
		}

		private static final int SHOOTER = -3;
		private static final float SLIDE_TIME = 0.25f;

		private final EffectStation station;
		private final int center;
		private final Visual body, shooter;
		private Group effects;
		private ArrayList<Later> laters = new ArrayList<>();
		private float left;
		//무대 밖에 붙은 효과를 거두는 일
		private final ArrayList<Runnable> endings = new ArrayList<>();
		private BlobEmitter floor;

		public Stage( EffectStation station, int center, Visual body, Visual shooter ) {
			this.station = station;
			this.center = center;
			this.body = body;
			this.shooter = shooter;
		}

		public void restart() {
			stop();
			left = station.pace.period;
			effects = new Group();
			add( effects );
			station.act.play( this );
		}

		public void stop() {
			laters.clear();
			end();
			floor = null;
			if (effects != null) effects.killAndErase();
			if (effects != null) effects.destroy();
			effects = null;
			if (body instanceof CharSprite) {
				((CharSprite) body).ch = null;
				((CharSprite) body).hideSleep();
				((CharSprite) body).hideAlert();
				((CharSprite) body).hideInvestigate();
				((CharSprite) body).hideLost();
			}
		}

		boolean onHero() {
			return station.onHero();
		}

		boolean playing() {
			return effects != null;
		}

		@Override
		public void update() {
			super.update();
			if (effects == null) return;
			for (Later l : laters.toArray( new Later[0] )) {
				if ((l.left -= Game.elapsed) > 0) continue;
				laters.remove( l );
				l.run.run();
			}
			if ((left -= Game.elapsed) <= 0) restart();
		}

		void after( float seconds, Runnable run ) {
			Later l = new Later();
			l.left = seconds;
			l.run = run;
			laters.add( l );
		}

		Group layer() {
			return effects;
		}

		int cell( int x, int y ) {
			return center + x + y * Dungeon.level.width();
		}

		int wall() {
			return cell( 0, -2 );
		}

		int[] square( int r ) {
			int[] cells = new int[(2 * r + 1) * (2 * r + 1)];
			int[] n = { 0 };
			cells( r, ( x, y ) -> cells[n[0]++] = cell( x, y ) );
			return cells;
		}

		void cells( int r, Spot spot ) {
			for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x++) spot.at( x, y );
		}

		private Emitter emitter() {
			Emitter e = new Emitter();
			effects.add( e );
			return e;
		}

		Emitter area( int x, int y ) {
			PointF p = DungeonTilemap.tileToWorld( cell( x, y ) );
			Emitter e = emitter();
			e.pos( p.x, p.y, DungeonTilemap.SIZE, DungeonTilemap.SIZE );
			return e;
		}

		Emitter center( int x, int y ) {
			Emitter e = emitter();
			e.pos( DungeonTilemap.tileCenterToWorld( cell( x, y ) ) );
			return e;
		}

		Emitter bottom( int x, int y ) {
			PointF p = DungeonTilemap.tileToWorld( cell( x, y ) );
			Emitter e = emitter();
			e.pos( p.x, p.y + DungeonTilemap.SIZE, DungeonTilemap.SIZE, 0 );
			return e;
		}

		Emitter body() {
			return on( body );
		}

		Emitter heart() {
			Emitter e = emitter();
			e.pos( body.center() );
			return e;
		}

		//마법을 쏘는 쪽에 선 영웅 그림. 없으면 그 자리
		Emitter hero() {
			return shooter == null ? area( SHOOTER, 0 ) : on( shooter );
		}

		private Emitter on( Visual visual ) {
			Emitter e = emitter();
			e.pos( visual );
			return e;
		}

		PointF point( int x ) {
			return DungeonTilemap.raisedTileCenterToWorld( cell( x, 0 ) );
		}

		//영웅 쪽에서 몬스터 쪽으로
		void bolt( int type, Runnable hit ) {
			fly( type, point( SHOOTER ), point( 0 ), hit );
		}

		//몬스터가 영웅 쪽으로 쏨
		void shot( int type ) {
			fly( type, point( 0 ), point( SHOOTER ), () -> {} );
		}

		private void fly( int type, PointF from, PointF to, Runnable hit ) {
			Group now = effects;
			MagicMissile missile = new MagicMissile();
			effects.add( missile );
			missile.reset( type, from, to, () -> {
				if (effects == now) after( 0, hit );
			} );
		}

		//층에 넣지 않은 구름이라 턴이 지나도 퍼지거나 해치지 않는다
		void blob( Class<? extends Blob> type, int r, int each ) {
			Blob blob = Reflection.newInstance( type );
			blob.cur = new int[Dungeon.level.length()];
			cells( r, ( x, y ) -> {
				//구름 가장자리는 옅다
				int amount = Math.max( 1, each / (1 + Math.max( Math.abs( x ), Math.abs( y ) )) );
				if (Math.abs( y ) > 1) return;
				blob.cur[cell( x, y )] = amount;
				blob.volume += amount;
			} );
			effects.add( new BlobEmitter( blob ) );
		}

		//효과가 겨누는 몬스터. 층에는 넣지 않는다
		Mob actor() {
			Mob mob = Reflection.newInstance( station.mob );
			mob.pos = center;
			mob.sprite = (CharSprite) body;
			return mob;
		}

		//십자와 엑스자로 번갈아 감전시키는 무늬
		void charge( Class<? extends Blob> type, boolean plus ) {
			if (floor != null) floor.killAndErase();
			Blob blob = Reflection.newInstance( type );
			blob.cur = new int[Dungeon.level.length()];
			cells( 2, ( x, y ) -> {
				boolean on = plus ? x == 0 || y == 0 : Math.abs( x ) == Math.abs( y );
				if (!on || Math.abs( y ) > 1) return;
				blob.cur[cell( x, y )] = 1;
				blob.volume++;
			} );
			floor = new BlobEmitter( blob );
			effects.add( floor );
		}

		//싸움터의 전기는 살아 있는 전력 기둥을 층에서 찾아 그쪽으로 끌려가므로 그림만 세운 곳에서는 나오지 않는다
		void drawnToPylon() {
			Emitter.Factory drawn = new Emitter.Factory() {
				@Override
				public void emit( Emitter emitter, int index, float x, float y ) {
					if (EffectLook.classic()) ((ClassicSparkParticle) emitter.recycle( ClassicSparkParticle.class )).resetAttracting( x, y, (CharSprite) body );
					else ((SparkParticle) emitter.recycle( SparkParticle.class )).resetAttracting( x, y, (CharSprite) body );
				}

				@Override
				public boolean lightMode() {
					return true;
				}
			};
			cells( 2, ( x, y ) -> {
				if ((x != 0 || y != 0) && Math.abs( y ) <= 1) area( x, y ).pour( drawn, 0.08f );
			} );
		}

		//텐구의 폭탄이 5x5를 덮는 폭발
		void wideBlast() {
			area( 1, 0 ).pour( SmokeParticle.SPEW, 0.05f );
			after( 2.5f, () -> {
				if (EffectLook.classic()) {
					cells( 2, ( x, y ) -> area( x, y ).burst( BlastParticle.FACTORY, 2 ) );
					return;
				}
				boolean[] reach = new boolean[Dungeon.level.length()];
				for (int c : square( 2 )) reach[c] = !Dungeon.level.solid[c];
				PointF p = DungeonTilemap.tileToWorld( cell( -2, -2 ) );
				Emitter e = emitter();
				e.pos( p.x, p.y, 5 * DungeonTilemap.SIZE, 5 * DungeonTilemap.SIZE );
				e.burst( BlastParticle.wide( reach ), 150 );
			} );
		}

		void target( int color ) {
			int[] cells = square( 1 );
			for (int c : cells) GameScene.castTargetedCell( c, 1, color );
			endings.add( () -> {
				synchronized (TargetedCell.cells) {
					for (int c : cells) {
						TargetedCell mark = TargetedCell.cells.get( c );
						if (mark != null) mark.time = -1;
					}
				}
			} );
			after( 4, this::end );
		}

		//진짜 영웅에게서 이어지는 밧줄
		void rope() {
			if (Dungeon.hero.sprite == null || Dungeon.hero.sprite.parent == null) return;
			HarpoonRope rope = HarpoonRope.show( Dungeon.hero, actor(), center );
			endings.add( rope::kill );
		}

		void slide() {
			//그림의 자리를 화면 배율에 맞추므로 화면이 있어야 한다
			if (Camera.main == null) return;
			CharSprite other = new Rat().sprite();
			other.place( cell( 1, 0 ) );
			effects.add( other );
			after( 0.8f, () -> {
				new Pushing.Glide( (CharSprite) body, cell( 0, 0 ), cell( 1, 0 ), SLIDE_TIME, null );
				new Pushing.Glide( other, cell( 1, 0 ), cell( 0, 0 ), SLIDE_TIME, null );
			} );
			endings.add( () -> ((CharSprite) body).place( center ) );
		}

		//열 수 있게 되어 새어 나오다가, 뚜껑이 날아가며 빛을 뿜는다
		void box( Plague plague ) {
			if (!(body instanceof PandoraBoxSprite)) return;
			PandoraBoxSprite box = (PandoraBoxSprite) body;
			box.dress( plague, false, false, false );
			after( 0.6f, () -> box.dress( plague, false, true, false ) );
			after( 2.4f, () -> { box.dress( plague, true, false, true ); box.burstOpen(); } );
			endings.add( () -> box.dress( plague, false, false, false ) );
		}

		private void end() {
			for (Runnable ending : endings) ending.run();
			endings.clear();
		}

		void ascend() {
			HeroSubClass[] ways = Dungeon.hero.heroClass.subClasses();
			Item[] items = { new TengusMask(), new CinderMask(), new KingsCrown(), new CoreFlameSuppressor() };
			AscendSign.Wear[] wears = { AscendSign.Wear.HAT, AscendSign.Wear.MASK, AscendSign.Wear.CROWN, AscendSign.Wear.CHEST };
			for (int i = 0; i < items.length; i++) {
				int n = i;
				after( 3 * i, () -> AscendSign.show( Dungeon.hero.sprite, items[n], wears[n], ways[n % ways.length] ) );
			}
		}

		void moods() {
			CharSprite sprite = (CharSprite) body;
			//잠 표시는 몬스터가 자고 있을 때만 스프라이트가 띄운다
			Mob mob = Reflection.newInstance( station.mob );
			mob.state = mob.SLEEPING;
			sprite.ch = mob;
			after( 3, () -> { sprite.ch = null; sprite.hideSleep(); sprite.showAlert(); } );
			after( 5.5f, () -> { sprite.hideAlert(); sprite.showInvestigate(); } );
			after( 8, () -> { sprite.hideInvestigate(); sprite.showLost(); } );
		}
	}

	static Visual heroPicture( int cell ) {
		return stand( HeroSprite.avatar( Dungeon.hero.heroClass, 1 ), cell );
	}

	static Visual stand( Visual picture, int cell ) {
		PointF p = DungeonTilemap.tileToWorld( cell );
		picture.x = p.x + (DungeonTilemap.SIZE - picture.width()) / 2;
		picture.y = p.y + DungeonTilemap.SIZE - picture.height() - DungeonTilemap.SIZE * 6 / 16f;
		return picture;
	}
}

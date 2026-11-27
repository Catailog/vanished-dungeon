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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.LostInventory;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.effects.FountainWater;
import dev.catailog.vanisheddungeon.effects.RuneGlow;
import dev.catailog.vanisheddungeon.effects.particles.ElmoParticle;
import dev.catailog.vanisheddungeon.items.EnergyCrystal;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.CityPainter;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.special.ForgeAltarRoom;
import dev.catailog.vanisheddungeon.levels.traps.BlazingTrap;
import dev.catailog.vanisheddungeon.levels.traps.CorrosionTrap;
import dev.catailog.vanisheddungeon.levels.traps.CursingTrap;
import dev.catailog.vanisheddungeon.levels.traps.DisarmingTrap;
import dev.catailog.vanisheddungeon.levels.traps.DisintegrationTrap;
import dev.catailog.vanisheddungeon.levels.traps.DistortionTrap;
import dev.catailog.vanisheddungeon.levels.traps.FlashingTrap;
import dev.catailog.vanisheddungeon.levels.traps.FrostTrap;
import dev.catailog.vanisheddungeon.levels.traps.GatewayTrap;
import dev.catailog.vanisheddungeon.levels.traps.GeyserTrap;
import dev.catailog.vanisheddungeon.levels.traps.GuardianTrap;
import dev.catailog.vanisheddungeon.levels.traps.PitfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.RockfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.StormTrap;
import dev.catailog.vanisheddungeon.levels.traps.SummoningTrap;
import dev.catailog.vanisheddungeon.levels.traps.WarpingTrap;
import dev.catailog.vanisheddungeon.levels.traps.WeakeningTrap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ImpSprite;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class CityLevel extends RegularLevel {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
	}

	public static final String[] CITY_TRACK_LIST
			= new String[]{Assets.Music.CITY_1, Assets.Music.CITY_2, Assets.Music.CITY_2,
			Assets.Music.CITY_1, Assets.Music.CITY_3, Assets.Music.CITY_3};
	public static final float[] CITY_TRACK_CHANCES = new float[]{1f, 1f, 0.5f, 0.25f, 1f, 0.5f};

	@Override
	public void playLevelMusic() {
		if (Statistics.amuletObtained){
			Music.INSTANCE.play(Assets.Music.CITY_TENSE, true);
		} else {
			Music.INSTANCE.playTracks(CITY_TRACK_LIST, CITY_TRACK_CHANCES, false);
		}
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		if (forceMax) return 6;
		//5 to 6, average 5.75
		return 5+Random.chances(new float[]{1, 3});
	}

	@Override
	protected float standardAreaPerSlot() {
		return 45.7f;
	}

	@Override
	protected float loopStretch() {
		return 0.98f;
	}

	@Override
	protected float extraConnectionChance() {
		return 1f;
	}

	@Override
	protected int branchPlacements() {
		return 30;
	}

	@Override
	protected float loopCurve() {
		return 0f;
	}

	@Override
	protected float turnChance() {
		return 0.95f;
	}

	@Override
	protected float[] pathTunnelChances() {
		return new float[]{8, 6, 2};
	}

	@Override
	protected float[] branchTunnelChances() {
		return new float[]{5, 3, 0};
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		if (forceMax) return 3;
		//2 to 3, average 2.1
		return 2 + Random.chances(new float[]{9, 1});
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	protected Painter painter() {
		return new CityPainter()
				.setWater(feeling == Feeling.WATER ? 0.90f : 0.30f, 4)
				.setGrass(feeling == Feeling.GRASS ? 0.80f : 0.20f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{
				FrostTrap.class, StormTrap.class, CorrosionTrap.class, BlazingTrap.class, DisintegrationTrap.class,
				RockfallTrap.class, FlashingTrap.class, GuardianTrap.class, WeakeningTrap.class,
				DisarmingTrap.class, SummoningTrap.class, WarpingTrap.class, CursingTrap.class, PitfallTrap.class, DistortionTrap.class, GatewayTrap.class, GeyserTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{
				4, 4, 4, 4, 4,
				2, 2, 2, 2,
				1, 1, 1, 1, 1, 1, 1, 1 };
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (transition.type == LevelTransition.Type.BRANCH_EXIT) {
			if (Imp.Quest.colosseumOpen()) {
				Game.runOnRenderThread( () -> GameScene.show( new WndOptions( new ImpSprite(),
						Messages.titleCase( Messages.get( Imp.class, "name" ) ),
						Messages.get( Imp.class, "colosseum_enter" ),
						Messages.get( Imp.class, "colosseum_yes" ),
						Messages.get( Imp.class, "colosseum_no" ) ) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) {
							ColosseumLevel.prepareHero( hero );
							ColosseumLevel.travelIn();
						}
					}
				} ) );
			} else if (Imp.Quest.vaultOpen()
					&& hero.buff(AscensionChallenge.class) == null
					&& hero.buff(LostInventory.class) == null) {
				Game.runOnRenderThread( () -> GameScene.show( new WndOptions( new ImpSprite(),
						Messages.titleCase( Messages.get( Imp.class, "name" ) ),
						Messages.get( Imp.class, "enter_text" ),
						Messages.get( Imp.class, "enter_yes" ),
						Messages.get( Imp.class, "enter_no" ) ) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) {
							enterVault( hero, transition );
						}
					}
				} ) );
			}
			return false;
		}
		//오브를 써서 보스가 정해진 뒤에는 오브 없이도 다시 내려갈 수 있다
		if (Dungeon.depth == 19
				&& transition.type == LevelTransition.Type.REGULAR_EXIT
				&& Dungeon.twentiethBoss == null
				&& hero.belongings.getItem(ForgeOrb.class) == null) {
			GLog.w(Messages.get(ForgeOrb.class, "descent_blocked"));
			return false;
		}
		return super.activateTransition(hero, transition);
	}

	private void enterVault( Hero hero, LevelTransition transition ) {
		hero.live(); //clears all non-persist buffs, resets hunger/regen
		hero.HP = hero.HT; //full heal

		EscapeCrystal crystal = hero.belongings.getItem(EscapeCrystal.class);
		if (crystal == null) {
			crystal = new EscapeCrystal();
		} else {
			crystal.detachAll(hero.belongings.backpack);
		}
		if (crystal.storedItems == null){
			crystal.storeHeroBelongings(hero);
		}
		crystal.collect();
		hero.belongings.armor = new ClothArmor();
		hero.belongings.armor.identify();
		hero.updateHT( false );
		super.activateTransition(hero, transition);
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = Imp.Quest.spawn(super.initRooms());
		if (Dungeon.depth == 19) {
			rooms.add(new ForgeAltarRoom());
		}
		return rooms;
	}
	
	@Override
	public Group addVisuals() {
		super.addVisuals();
		if (hasCityEffects()) addCityVisuals( this, visuals );
		return visuals;
	}

	public static void addCityVisuals( Level level, Group group ) {
		for (int i=0; i < level.length(); i++) {
			if (level.map[i] == Terrain.WALL_DECO) {
				group.add( new Smoke( i ) );
			}
		}
	}

	@Override
	public Group addWallVisuals() {
		super.addWallVisuals();
		if (hasCityEffects()) addCityWallVisuals( this, wallVisuals );
		return wallVisuals;
	}

	//도시 시트의 분수대는 깨지면 물이 쏟아진다
	@Override
	public int breakEffects( int terrain ) {
		return terrain == Terrain.REGION_DECO && cityArt() ? BREAK_WATER : super.breakEffects( terrain );
	}

	@Override
	public void shatter( int cell ) {
		int terrain = map[cell];
		super.shatter( cell );
		if (!cityArt()) return;
		if (terrain == Terrain.REGION_DECO) {
			spill( cell );
		} else if (terrain == Terrain.STATUE_SP) {
			dropFromRuneStone( cell );
		}
	}

	//기본 확률표의 주문서에는 강화의 주문서가 없다(강화는 층마다 정해진 수만 나온다)
	private void dropFromRuneStone( int cell ) {
		dropSeeded( cell, roll -> roll < RUNE_STONE_SCROLL_CHANCE ? Generator.randomUsingDefaults( Generator.Category.SCROLL )
				: roll < RUNE_STONE_SCROLL_CHANCE + RUNE_STONE_ENERGY_CHANCE ? new EnergyCrystal( RUNE_STONE_ENERGY ) : null );
	}

	private static final int RUNE_STONE_ENERGY = 3;
	private static final float RUNE_STONE_ENERGY_CHANCE = 0.05f;
	private static final float RUNE_STONE_SCROLL_CHANCE = 0.01f;

	private boolean cityArt() {
		return Assets.Environment.TILES_CITY.equals( tilesTex() );
	}

	protected boolean hasCityEffects() {
		return true;
	}

	//룬 비석(특수 석상)과 분수대(지역 장식)는 도시 타일 시트의 그림이라 다른 시트를 쓰는 층에는 붙이지 않는다
	public static void addCityWallVisuals( Level level, Group group ) {
		boolean cityArt = Assets.Environment.TILES_CITY.equals( level.tilesTex() );
		for (int i=0; i < level.length(); i++) {
			if (level.map[i] == Terrain.REGION_DECO_ALT) {
				group.add( new GreenFlame( i ) );
			} else if (cityArt && level.map[i] == Terrain.REGION_DECO) {
				group.add( new FountainWater( i ) );
			} else if (cityArt && level.map[i] == Terrain.STATUE_SP) {
				group.add( new RuneGlow( i ) );
			}
		}
	}

	public static class GreenFlame extends Emitter {

		private int pos;

		public static final Emitter.Factory factory = new Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				GreenFlameParticle p = (GreenFlameParticle)emitter.recycle( GreenFlameParticle.class );
				p.reset( x, y );
			}
			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public GreenFlame( int pos ) {
			super();

			this.pos = pos;

			PointF p = DungeonTilemap.raisedTileCenterToWorld( pos );
			pos( p.x - 2, p.y - 5, 4, 4 );

			pour( factory, 0.1f );
		}

		@Override
		public void update() {
			if (Dungeon.level.map[pos] != Terrain.REGION_DECO_ALT) {
				killAndErase();
				return;
			}
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}

	}

	public static class GreenFlameParticle extends ElmoParticle {

		public GreenFlameParticle(){
			super();
			acc.set( 0, -40 );
		}

	}

	
	public static class Smoke extends Emitter {
		
		private int pos;

		public static final Emitter.Factory factory = new Factory() {
			
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				SmokeParticle p = (SmokeParticle)emitter.recycle( SmokeParticle.class );
				p.reset( x, y );
			}
		};
		
		public Smoke( int pos ) {
			super();
			
			this.pos = pos;
			
			PointF p = DungeonTilemap.tileCenterToWorld( pos );
			pos( p.x - 6, p.y - 4, 12, 12 );
			
			pour( factory, 0.2f );
		}
		
		@Override
		public void update() {
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}
	
	public static final class SmokeParticle extends PixelParticle {
		
		public SmokeParticle() {
			super();
			
			color( 0x000000 );
			speed.set( Random.Float( -2, 4 ), -Random.Float( 3, 6 ) );
		}
		
		public void reset( float x, float y ) {
			revive();
			
			this.x = x;
			this.y = y;
			
			left = lifespan = 2f;
		}
		
		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = p > 0.8f ? 1 - p : p * 0.25f;
			size( 6 - p * 3 );
		}
	}
}
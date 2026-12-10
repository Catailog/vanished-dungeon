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
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.LostInventory;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.effects.FountainWater;
import dev.catailog.vanisheddungeon.effects.particles.ElmoParticle;
import dev.catailog.vanisheddungeon.items.EnergyCrystal;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.CityPainter;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.special.ForgeAltarRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RuneCarvingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RuneGraveyardRoom;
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
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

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
				Imp.offerColosseum( hero );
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
		if (transition.type == LevelTransition.Type.REGULAR_EXIT && Dungeon.bossDescentBlocked()) {
			GLog.w(Dungeon.bossDescentBlockedMessage());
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
		boolean stored = crystal.storedItems == null;
		if (stored){
			crystal.storeHeroBelongings(hero);
		}
		crystal.collect();
		hero.belongings.armor = new ClothArmor();
		hero.belongings.armor.identify();
		//금고 안에서 다시 들어오면 가방이 이미 금고에서 받은 것이라 또 주지 않는다
		if (stored && TestMode.grantTestItems()) {
			TestMode.grantItems( hero );
		}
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

	//룬 각인실은 크기가 어떻든 답이 있음
	@Override
	protected Room missingRoom( ArrayList<Room> placed ) {
		if (!fateFloor()) return null;
		for (Room r : placed) {
			if (r instanceof RuneCarvingRoom) return null;
			if (r instanceof RuneGraveyardRoom && answerable( ((RuneGraveyardRoom) r).mapPlaced() )) return null;
		}
		RuneCarvingRoom carving = new RuneCarvingRoom();
		carving.mirror( Random.Int( 2 ) == 0, Random.Int( 2 ) == 0 );
		return carving;
	}

	private static boolean answerable( String[] map ) {
		ArrayList<Integer> steles = new ArrayList<>(), centres = new ArrayList<>();
		int w = map[0].length();
		for (int cell = 0; cell < w * map.length; cell++) {
			char c = map[cell / w].charAt( cell % w );
			if (c == 'P') steles.add( cell );
			else if (c == '.' || c == 's' || c == ',') centres.add( cell );
		}
		return steles.size() >= FateSteles.MIN_STELES && !new FateSteles( steles, centres, w ).candidates().isEmpty();
	}

	private static final long FATE_SEED = 0x4D4F4952L;

	//특별한 방의 비석 칸 전부. 고른 방이 없는 층(다른 층, 이 기능 전에 지은 층)은 빈 배열
	private int[] fateSteles = new int[0];
	//남길 비석 셋. 순서는 맡은 자매의 순서
	private int[] fateKept = new int[0];
	private boolean fateBroken = false;
	private boolean meetingFate = false;

	private static boolean fateFloor() {
		return Dungeon.branch == 0 && Dungeon.depth == FateSteles.floor();
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		fateSteles = new int[0];
		fateKept = new int[0];
		if (fateFloor()) {
			//층의 나머지 생성이 흔들리지 않게 따로 굴림
			Random.pushGenerator( Dungeon.seedCurDepth() + FATE_SEED );
				chooseFate();
			Random.popGenerator();
		}
		return true;
	}

	private void chooseFate() {
		ArrayList<List<Integer>> steles = new ArrayList<>();
		ArrayList<FateSteles> puzzles = new ArrayList<>();
		for (Room r : rooms) {
			if (!(r instanceof RuneCarvingRoom || r instanceof RuneGraveyardRoom)) continue;
			List<Integer> found = new ArrayList<>(), centres = new ArrayList<>();
			for (int cell = 0; cell < length(); cell++) {
				if (!r.inside( cellToPoint( cell ) )) continue;
				if (runeStele( cell )) found.add( cell );
				else if (bombRests( cell )) centres.add( cell );
			}
			if (found.size() < FateSteles.MIN_STELES) continue;
			FateSteles puzzle = new FateSteles( found, centres, width() );
			if (puzzle.candidates().isEmpty()) continue;
			steles.add( found );
			puzzles.add( puzzle );
		}
		if (puzzles.isEmpty()) return;

		int pick = Random.Int( puzzles.size() );
		fateSteles = new int[steles.get( pick ).size()];
		for (int i = 0; i < fateSteles.length; i++) fateSteles[i] = steles.get( pick ).get( i );
		fateKept = puzzles.get( pick ).choose();
		Random.shuffle( fateKept );
	}

	//함정 위에도 폭탄은 놓임
	private boolean bombRests( int cell ) {
		int flags = Terrain.flags[map[cell]];
		return (flags & (Terrain.PASSABLE | Terrain.AVOID)) != 0 && (flags & (Terrain.PIT | Terrain.SOLID)) == 0;
	}

	public int[] fateKept() {
		return fateKept.clone();
	}

	public int[] fateSteles() {
		return fateSteles.clone();
	}

	private static int indexOf( int[] cells, int cell ) {
		for (int i = 0; i < cells.length; i++) {
			if (cells[i] == cell) return i;
		}
		return -1;
	}

	private boolean fateAwake() {
		return fateKept.length > 0 && !fateBroken && !Statistics.moiraiDone
				&& Dungeon.hero != null && Dungeon.hero.buff( AscensionChallenge.class ) != null;
	}

	private Moirai.Sister fateAt( int cell ) {
		int i = fateAwake() ? indexOf( fateKept, cell ) : -1;
		return i < 0 ? null : Moirai.Sister.values()[i];
	}

	@Override
	public int[] runeColors( int cell ) {
		Moirai.Sister sister = fateAt( cell );
		return sister != null ? sister.colors : super.runeColors( cell );
	}

	@Override
	public String cellDesc( int cell ) {
		Moirai.Sister sister = runeStele( cell ) ? fateAt( cell ) : null;
		return sister != null ? Messages.get( CityLevel.class, "fate_stele_" + sister.key() ) : super.cellDesc( cell );
	}

	@Override
	protected void terrainChanged( int cell, int before ) {
		super.terrainChanged( cell, before );
		if (before != Terrain.STATUE_SP || indexOf( fateSteles, cell ) < 0) return;
		if (indexOf( fateKept, cell ) >= 0) {
			if (fateAwake()) GLog.w( Messages.get( CityLevel.class, "fate_broken" ) );
			fateBroken = true;
		} else if (!blastsRunning()) {
			meetFateSoon();
		}
	}

	//폭발이 이어지는 동안에는 남길 비석이 마저 깨질 수 있어 다 끝난 뒤 봄
	@Override
	protected void blastsSettled() {
		super.blastsSettled();
		meetFateSoon();
	}

	//방 안 칸(벽과 문 칸은 빼고)
	private boolean inFateRoom( int cell ) {
		return fateKept.length > 0 && room( cell ) != null && room( cell ) == room( fateKept[0] );
	}

	private boolean fateFulfilled() {
		if (!fateAwake() || !inFateRoom( Dungeon.hero.pos )) return false;
		for (int cell : fateSteles) {
			if (runeStele( cell ) != (indexOf( fateKept, cell ) >= 0)) return false;
		}
		return true;
	}

	//폭발은 지형을 바꾼 뒤에 피해를 주므로, 영웅이 그 폭발에 쓰러지는지까지 보고 옮김
	private void meetFateSoon() {
		if (meetingFate || Dungeon.level != this || !fateFulfilled()) return;
		meetingFate = true;
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				meetingFate = false;
				if (Dungeon.level == CityLevel.this && fateFulfilled() && Dungeon.hero.isAlive()) meetFate();
				return true;
			}
		} );
	}

	private void meetFate() {
		int[] runes = new int[fateKept.length];
		for (int i = 0; i < runes.length; i++) runes[i] = runeAt( fateKept[i] );
		MoiraiLevel.enter( runes, besideFateRoom() );
	}

	//부적을 얻기 전에 이미 다 깨 두었거나, 마지막 것을 방 밖에서 깼거나, 마지막 폭발에 쓰러졌다 살아난 영웅은 그 방에 들어서면 만남
	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch == Dungeon.hero) meetFateSoon();
	}

	private int besideFateRoom() {
		Room r = room( fateKept[0] );
		for (int cell = 0; cell < length(); cell++) {
			if (!passable[cell] || r.inside( cellToPoint( cell ) )) continue;
			for (int i : PathFinder.NEIGHBOURS4) {
				int door = cell + i;
				boolean onWall = cellToPoint( door ).x == r.left || cellToPoint( door ).x == r.right
						|| cellToPoint( door ).y == r.top || cellToPoint( door ).y == r.bottom;
				if (onWall && passable[door] && r.inside( cellToPoint( door + i ) )) return cell;
			}
		}
		return Dungeon.hero.pos;
	}

	public boolean fulfilFate() {
		if (fateKept.length == 0 || fateBroken) return false;
		for (int cell : fateSteles) {
			if (indexOf( fateKept, cell ) < 0 && runeStele( cell )) shatter( cell );
		}
		return true;
	}

	private static final String FATE_STELES = "fate_steles";
	private static final String FATE_KEPT = "fate_kept";
	private static final String FATE_BROKEN = "fate_broken";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FATE_STELES, fateSteles );
		bundle.put( FATE_KEPT, fateKept );
		bundle.put( FATE_BROKEN, fateBroken );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( FATE_KEPT )) {
			fateSteles = bundle.getIntArray( FATE_STELES );
			fateKept = bundle.getIntArray( FATE_KEPT );
			fateBroken = bundle.getBoolean( FATE_BROKEN );
		}
	}
	
	@Override
	public Group addVisuals() {
		super.addVisuals();
		if (hasCityEffects()) addCityVisuals( this, visuals );
		return visuals;
	}

	public static void addCityVisuals( Level level, Group group ) {
		for (int i=0; i < level.length(); i++) {
			if (level.map[i] == Terrain.WALL_DECO && level.cityArt( i )) {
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

	//도시 시트의 분수대는 깨지면 물이 쏟아진다. 다른 시트를 쓰는 양조장은 따로 정한다
	@Override
	public int breakEffects( int terrain ) {
		return terrain == Terrain.REGION_DECO ? BREAK_WATER : super.breakEffects( terrain );
	}

	@Override
	public void shatter( int cell ) {
		int terrain = map[cell];
		boolean spills = terrain == Terrain.REGION_DECO && spillsWater( cell );
		super.shatter( cell );
		if (!cityArt( cell )) return;
		if (spills) {
			spill( cell );
		} else if (terrain == Terrain.STATUE_SP) {
			dropFromRuneStone( cell );
		}
	}

	//부서진 분수대에서 물이 쏟아지는지. 분수대 지형을 다른 그림으로 그리는 칸은 쏟아지지 않는다
	protected boolean spillsWater( int cell ) {
		return true;
	}

	@Override
	public int breakEffectsAt( int cell ) {
		int effects = super.breakEffectsAt( cell );
		return map[cell] == Terrain.REGION_DECO && !spillsWater( cell ) ? effects & ~BREAK_WATER : effects;
	}

	//기본 확률표의 주문서에는 강화의 주문서가 없다(강화는 층마다 정해진 수만 나온다)
	private void dropFromRuneStone( int cell ) {
		dropSeeded( cell, roll -> roll < RUNE_STONE_SCROLL_CHANCE ? Generator.randomUsingDefaults( Generator.Category.SCROLL )
				: roll < RUNE_STONE_SCROLL_CHANCE + RUNE_STONE_ENERGY_CHANCE ? new EnergyCrystal( RUNE_STONE_ENERGY ) : null );
	}

	private static final int RUNE_STONE_ENERGY = 3;
	private static final float RUNE_STONE_ENERGY_CHANCE = 0.05f;
	private static final float RUNE_STONE_SCROLL_CHANCE = 0.01f;

	protected boolean hasCityEffects() {
		return true;
	}

	//도시 타일 시트의 그림에 맞춘 연출이라 다른 시트로 그리는 칸(20층 위쪽 길 등)에는 붙이지 않는다
	public static void addCityWallVisuals( Level level, Group group ) {
		for (int i=0; i < level.length(); i++) {
			if (!level.cityArt( i )) continue;
			if (level.map[i] == Terrain.REGION_DECO_ALT) {
				group.add( new GreenFlame( i ) );
			} else if (level.map[i] == Terrain.REGION_DECO) {
				group.add( new FountainWater( i ) );
			} else if (level.runeStele( i )) {
				level.showRune( i );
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
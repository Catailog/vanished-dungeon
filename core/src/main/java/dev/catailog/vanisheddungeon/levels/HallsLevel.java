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
import dev.catailog.vanisheddungeon.items.Torch;
import dev.catailog.vanisheddungeon.levels.painters.HallsPainter;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.special.DemonSpawnerRoom;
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
import dev.catailog.vanisheddungeon.levels.traps.GrimTrap;
import dev.catailog.vanisheddungeon.levels.traps.GuardianTrap;
import dev.catailog.vanisheddungeon.levels.traps.PitfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.RockfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.StormTrap;
import dev.catailog.vanisheddungeon.levels.traps.SummoningTrap;
import dev.catailog.vanisheddungeon.levels.traps.WarpingTrap;
import dev.catailog.vanisheddungeon.levels.traps.WeakeningTrap;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HallsLevel extends RegularLevel {

	{
		
		viewDistance = Math.min( 26 - Dungeon.regionDepth(), viewDistance );
		
		color1 = 0x8c2f00;
		color2 = 0x994c00;
	}

	public static final String[] HALLS_TRACK_LIST
			= new String[]{Assets.Music.HALLS_1, Assets.Music.HALLS_2, Assets.Music.HALLS_2,
			Assets.Music.HALLS_1, Assets.Music.HALLS_3, Assets.Music.HALLS_3};
	public static final float[] HALLS_TRACK_CHANCES = new float[]{1f, 1f, 0.5f, 0.25f, 1f, 0.5f};


	@Override
	public void playLevelMusic() {
		if (Statistics.amuletObtained){
			Music.INSTANCE.play(Assets.Music.HALLS_TENSE, true);
		} else {
			Music.INSTANCE.playTracks(HALLS_TRACK_LIST, HALLS_TRACK_CHANCES, false);
		}
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = super.initRooms();

		rooms.add(new DemonSpawnerRoom());

		return rooms;
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		if (forceMax) return 7;
		//5 to 7, average 6
		return 5+Random.chances(new float[]{1, 2, 1});
	}

	@Override
	protected float standardAreaPerSlot() {
		return 44.5f;
	}

	@Override
	protected float loopStretch() {
		return 1.1f;
	}

	@Override
	protected float extraConnectionChance() {
		return 0.55f;
	}

	@Override
	protected int branchPlacements() {
		return 8;
	}

	@Override
	protected float loopCurve() {
		return 0.5f;
	}

	@Override
	protected float turnChance() {
		return 0.8f;
	}

	@Override
	protected float[] pathTunnelChances() {
		return new float[]{5, 5, 2};
	}

	@Override
	protected float[] branchTunnelChances() {
		return new float[]{4, 3, 0};
	}
	
	@Override
	protected int specialRooms(boolean forceMax) {
		if (forceMax) return 3;
		//2 to 3, average 2.17
		return 2 + Random.chances(new float[]{5, 1});
	}
	
	@Override
	protected Painter painter() {
		return new HallsPainter()
				.setWater(feeling == Feeling.WATER ? 0.70f : 0.15f, 6)
				.setGrass(feeling == Feeling.GRASS ? 0.65f : 0.10f, 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}
	
	@Override
	public void create() {
		addItemToSpawn( new Torch() );
		addItemToSpawn( new Torch() );
		super.create();
	}
	
	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_HALLS;
	}
	
	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HOT_SPRING;
	}
	
	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{
				FrostTrap.class, StormTrap.class, CorrosionTrap.class, BlazingTrap.class, DisintegrationTrap.class,
				RockfallTrap.class, FlashingTrap.class, GuardianTrap.class, WeakeningTrap.class,
				DisarmingTrap.class, SummoningTrap.class, WarpingTrap.class, CursingTrap.class, GrimTrap.class, PitfallTrap.class, DistortionTrap.class, GatewayTrap.class, GeyserTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{
				4, 4, 4, 4, 4,
				2, 2, 2, 2,
				1, 1, 1, 1, 1, 1, 1, 1, 1 };
	}
	
	@Override
	protected int regionDecoAltFloor() {
		return Terrain.EMPTY;
	}
}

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

import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.MobSpawner;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.rooms.standard.AgingCellarRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BarrelStoreRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BottleStoreRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BottleWashRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CooperageRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.HopLoftRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StillHouseRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.WortBoilingRoom;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;

import java.util.ArrayList;

public class BreweryLevel extends CityLevel {

	public static final Class<? extends StandardRoom>[] BREWERY_ROOMS = StandardRoom.withCommonRooms(
			BarrelStoreRoom.class, BottleStoreRoom.class, HopLoftRoom.class, StillHouseRoom.class,
			BottleWashRoom.class, WortBoilingRoom.class, CooperageRoom.class, AgingCellarRoom.class );

	private static final float[] BREWERY_CHANCES = {4, 4, 4, 6, 5, 5, 5, 6, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};

	@Override
	protected Document regionLore() {
		return Document.BREWERY_DISTILLER;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE) {
			switch (Sisyphus.climb( hero )) {
				case SEND_BACK:
					return super.activateTransition( hero, new LevelTransition( this, transition.cell(),
							LevelTransition.Type.REGULAR_ENTRANCE, Sisyphus.firstClimbDepth(), 0,
							LevelTransition.Type.REGULAR_EXIT ) );
				case MEET:
					SisyphusLevel.forgetOldHill();
					return super.activateTransition( hero, new LevelTransition( this, transition.cell(),
							LevelTransition.Type.REGULAR_ENTRANCE, Dungeon.depth, SisyphusLevel.BRANCH,
							LevelTransition.Type.BRANCH_ENTRANCE ) );
				default:
					break;
			}
		}
		return super.activateTransition( hero, transition );
	}

	{
		color1 = 0x528c32;
		color2 = 0x7eb642;
	}

	@Override
	protected float standardAreaPerSlot() {
		return 45.2f;
	}

	@Override
	protected float loopStretch() {
		return 1.08f;
	}

	@Override
	protected float extraConnectionChance() {
		return 1f;
	}

	@Override
	protected int branchPlacements() {
		return 32;
	}

	@Override
	protected float loopCurve() {
		return 0f;
	}

	@Override
	protected float turnChance() {
		return 0.7f;
	}

	@Override
	protected float[] pathTunnelChances() {
		return new float[]{5, 2, 1};
	}

	@Override
	protected float[] branchTunnelChances() {
		return new float[]{5, 2, 0};
	}

	@Override
	protected StandardRoom createStandardRoom() {
		return StandardRoom.createRoom( BREWERY_ROOMS, BREWERY_CHANCES );
	}

	@Override
	public Class<? extends StandardRoom>[] standardRoomClasses() {
		return BREWERY_ROOMS;
	}

	@Override
	protected StandardRoom createStairRoom() {
		return StandardRoom.createStairRoom( BREWERY_ROOMS, BREWERY_CHANCES );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_BREWERY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_BREWERY;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_BREWERY;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_BREWERY;
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		//양탄자와 그 위의 계단, 석상, 받침대 그림은 도시 바닥에 맞춘 것이라, 이 층에서는 걷어 내고 바닥 시트의 그림을 보임
		customTiles.removeIf( tile -> tile instanceof Carpet );
		return true;
	}

	@Override
	protected ArrayList<Class<? extends Mob>> mobRotation() {
		return MobSpawner.getBreweryMobRotation( Dungeon.depth );
	}

	@Override
	public boolean regionDecoAltHangsOverChasm() {
		return true;
	}

	@Override
	protected boolean hasCityEffects() {
		return false;
	}

	//약통 더미 한 칸에는 통이 셋 있고, 그중 약액이 가득 찬 통의 수(0-3)를 칸마다 시드로 정한다.
	//0개 40%, 1개 30%, 2개 20%, 3개 10%
	private static final float[] FULL_BARRELS = {4, 3, 2, 1};

	@Override
	protected boolean flamableTerrain( int terrain ) {
		return terrain == Terrain.REGION_DECO || super.flamableTerrain( terrain );
	}

	@Override
	public void destroy( int pos ) {
		boolean barrel = map[pos] == Terrain.REGION_DECO;
		super.destroy( pos );
		if (barrel) burstBarrel( pos );
	}

	//약통 더미는 가득 찬 통 수에 따라 불만 붙거나 폭발까지 한다
	@Override
	public int breakEffects( int terrain ) {
		switch (terrain) {
			case Terrain.STATUE_SP: return BREAK_FIRE;
			case Terrain.REGION_DECO: return maybe( BREAK_FIRE | BREAK_EXPLODES );
			default: return 0;
		}
	}

	@Override
	public void shatter( int cell ) {
		int terrain = map[cell];
		super.shatter( cell );
		if (terrain == Terrain.STATUE_SP) {
			fireAround( cell );
		} else if (terrain == Terrain.REGION_DECO) {
			burstBarrel( cell );
		}
	}

	//타거나 부서질 때 가득 찬 통이 터진다. 1개: 그 칸과 상하좌우에 불, 2개: 주변 3x3에 불, 3개: 폭발과 주변 3x3에 불.
	//다시 해도 같은 칸은 같은 결과가 나온다
	private void burstBarrel( int cell ) {
		Random.pushGenerator( Dungeon.seedCurDepth() + cell );
		int full = Random.chances( FULL_BARRELS );
		Random.popGenerator();
		switch (full) {
			case 1:
				fireAt( cell, new int[]{0, -1, 1, -width(), width()} );
				break;
			case 2:
				fireAround( cell );
				break;
			case 3:
				explodeInFlames( cell );
				break;
		}
	}

	@Override
	protected int regionDecoAltFloor() {
		return Terrain.CHASM;
	}
}

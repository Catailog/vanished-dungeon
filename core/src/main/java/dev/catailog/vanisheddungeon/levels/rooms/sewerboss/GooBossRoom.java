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

package dev.catailog.vanisheddungeon.levels.rooms.sewerboss;

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.OpaqueTexture;
import com.watabou.noosa.Image;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public abstract class GooBossRoom extends StandardRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 1, 0};
	}

	@Override
	public boolean canMerge(Level l, Room other, Point p, int mergeTerrain) {
		return false;
	}

	public static GooBossRoom randomGooRoom(){
		switch (Random.Int(4)){
			case 0: default:
				return new DiamondGooRoom();
			case 1:
				return new WalledGooRoom();
			case 2:
				return new ThinPillarsGooRoom();
			case 3:
				return new ThickPillarsGooRoom();
		}
	}
	
	protected void setupGooNest( Level level ){
		GooNest nest = new GooNest();
		nest.setRect(left + width()/2 - 2, top + height()/2 - 2, 4 + width()%2, 4 + height()%2);
		
		level.customTiles.add(nest);
	}
	
	//바닥에 밴 얼룩이라 물이 들어오고 마르는 것을 막지 않는다. 물 칸에서는 물 밑에 그려진다
	public static class GooNest extends CustomTilemap {

		{
			texture = Assets.Environment.SEWER_BOSS;
		}

		@Override
		public boolean stainsFloor() {
			return true;
		}

		@Override
		protected boolean hidesOverChasm() {
			return true;
		}

		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return true;
		}

		//얼룩도 바닥 그림이라 그림이 있는 칸에는 풀, 불씨, 식물이 생기지 않는다
		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			return artTiles( level )[tileX + tileY * tileW] >= 0;
		}

		//얼룩이 반투명이라 물 밑에서는 비치는 물에 묻혀 거의 안 보이므로 물 밑 판에서만 불투명하게 그린다
		@Override
		protected Object submergedTexture() {
			return OpaqueTexture.get( texture );
		}
		
		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			for (int x = 0; x < tileW; x++){
				for (int y = 0; y < tileH; y++){
					
					//corners
					if ((x == 0 || x == tileW-1) && (y == 0 || y == tileH-1)){
						data[x + tileW*y] = -1;
					
					//adjacent to corners
					} else if ((x == 1 && y == 0) || (x == 0 && y == 1)){
						data[x + tileW*y] = 0;
						
					} else if ((x == tileW-2 && y == 0) || (x == tileW-1 && y == 1)){
						data[x + tileW*y] = 1;
						
					} else if ((x == 1 && y == tileH-1) || (x == 0 && y == tileH-2)){
						data[x + tileW*y] = 2;
					
					} else if ((x == tileW-2 && y == tileH-1) || (x == tileW-1 && y == tileH-2)) {
						data[x + tileW*y] = 3;
					
					//sides
					} else if (x == 0){
						data[x + tileW*y] = 4;
					
					} else if (y == 0){
						data[x + tileW*y] = 5;
					
					} else if (x == tileW-1){
						data[x + tileW*y] = 6;
					
					} else if (y == tileH-1){
						data[x + tileW*y] = 7;
					
					//inside
					} else {
						data[x + tileW*y] = 8;
					}
					
				}
			}
			return data;
		}
		
		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}

		@Override
		public Image floorMark( int tileX, int tileY ) {
			return super.image( tileX, tileY );
		}

		@Override
		public int floorIcon( int tileX, int tileY ) {
			return CellIcon.NEST;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get( this, "name" );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get( this, "desc" );
		}
	}
}

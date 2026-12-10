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

package dev.catailog.vanisheddungeon.levels.rooms.secret;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.RatKing;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.sewerboss.SewerBossEntranceRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class RatKingRoom extends SecretRoom {

	public static void onLevelEnter( Level level ){
		if (Legacy.active( Legacy.Upgrade.RAT_KING_ROOM ) == 0 || !(level instanceof RegularLevel)) return;
		Room room = ((RegularLevel) level).room( RatKingRoom.class );
		if (room == null) return;

		boolean revealed = false;
		for (Door door : room.connected.values()){
			int cell = level.pointToCell(door);
			if (level.map[cell] == Terrain.SECRET_DOOR){
				level.discover(cell);
				level.mapped[cell] = true;
				revealed = true;
			}
		}
		if (revealed) GameScene.noteOnArrival( Messages.get(RatKingRoom.class, "revealed") );
	}

	@Override
	public boolean canConnect(Room r) {
		//never connects at the entrance
		return !(r instanceof SewerBossEntranceRoom) && super.canConnect(r);
	}

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceTrap(Point p) {
		return false;
	}

	//조각상 배치가 일정하도록 안쪽 크기를 5x5(벽 제외)로 고정
	@Override
	public int minWidth() { return 7; }
	public int maxWidth() { return 7; }
	public int minHeight() { return 7; }
	public int maxHeight() { return 7; }

	public void paint(Level level ) {

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );
		Painter.fill( level, this, 2, Terrain.EMPTY_SP );

		Door entrance = entrance();
		entrance.set( Door.Type.HIDDEN );
		int door = level.pointToCell(entrance);

		int center = level.pointToCell(center());
		int w = level.width();

		int[] statuePositions = new int[]{
				center - 2 - 2*w,
				center - 2*w,
				center + 2 - 2*w,
				center + 2,
				center + 2 + 2*w,
				center + 2*w,
				center - 2 + 2*w,
				center -2,
		};

		for (int cell : statuePositions){
			if (level.distance(door, cell) >= 2) {
				Painter.set(level, cell, Terrain.STATUE);
				level.fixVariant(cell, Level.RAT_KING_STATUE);
			}
		}

		Carpet c = new Carpet();
		c.setRect(left+2, top+2, width()-4, height()-4);
		level.customTiles.add(c);

		RatKingRoomDeco deco = new RatKingRoomDeco();
		deco.setRect(left+1, top+1, width()-2, height()-2);
		level.customTiles.add(deco);

		RatKing king = new RatKing();
		king.pos = center;
		level.mobs.add( king );

		for (Point p : getPoints()){
			int cell = level.pointToCell(p);
			if (cell != center && (level.map[cell] == Terrain.EMPTY || level.map[cell] == Terrain.EMPTY_SP)){
				level.drop( new Gold( Random.IntRange( 5, 20 ) ), cell );
			}
		}
	}

	//베개와, 석상이 CUSTOM_DECO 칸인 예전 세이브의 석상 조사 문구. customTiles에 있어서 평소의 image()/name()/desc() 칸 조회에 같이 잡힘
	public static class RatKingRoomDeco extends CustomTilemap {

		{
			texture = Assets.Environment.RAT_KING_ROOM;
		}

		//장식은 받침대처럼 물도 들지 않는다
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return artTiles( Dungeon.level )[tileX + tileY * tileW] < 0;
		}

		@Override
		public boolean overCarpets() {
			return true;
		}

		@Override
		protected boolean hidesOverChasm() {
			return true;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			int i = 0;
			for (int y = 0; y < tileH; y++){
				int cell = tileX + (tileY+y)*level.width();
				for (int x = 0; x < tileW; x++){
					if (x == 2 && y == 2){
						//center, pillow
						data[i] = 3;
					} else if (level.map[cell] == Terrain.CUSTOM_DECO){
						//statue
						data[i] = 0;
					} else {
						data[i] = -1;
					}
					cell++;
					i++;
				}
			}
			return data;
		}

		@Override
		public Image image(int tileX, int tileY) {
			int cell = this.tileX+tileX + (this.tileY + tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
				Image img = new Image(texture);
				img.frame(64, 0, 16, 16);
				return img;
			} else {
				return super.image(tileX, tileY);
			}
		}

		@Override
		public String name(int tileX, int tileY) {
			int cell = this.tileX+tileX + (this.tileY + tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
				return Messages.get(this, "statue_name");
			} else if (tileX == 2 && tileY == 2){
				return Messages.get(this, "pillow_name");
			} else {
				return super.name(tileX, tileY);
			}
		}

		@Override
		public String desc(int tileX, int tileY) {
			int cell = this.tileX+tileX + (this.tileY + tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
				return Messages.get(this, "statue_desc");
			} else if (tileX == 2 && tileY == 2){
				return Messages.get(this, "pillow_desc");
			} else {
				return super.desc(tileX, tileY);
			}
		}
	}

	//석상이 CUSTOM_DECO 칸인 예전 세이브의 방만 이 두 덧그림으로 석상을 그린다
	public static class RatKingStatues extends CustomTilemap {

		{
			texture = Assets.Environment.RAT_KING_ROOM;
		}

		@Override
		public boolean overCarpets() {
			return true;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			int i = 0;
			for (int y = 0; y < tileH; y++){
				int cell = tileX + (tileY+y)*Dungeon.level.width();
				for (int x = 0; x < tileW; x++){
					if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
						//statue
						data[i] = 1;
					} else {
						data[i] = -1;
					}
					cell++;
					i++;
				}
			}
			v.map( data, tileW );
			return v;
		}

	}

	public static class StatueOverhang extends CustomTilemap {

		{
			texture = Assets.Environment.RAT_KING_ROOM;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			int i = 0;
			for (int y = 0; y < tileH; y++){
				int cell = tileX + (tileY+y)*Dungeon.level.width();
				for (int x = 0; x < tileW; x++){
					if (Dungeon.level.map[cell + Dungeon.level.width()] == Terrain.CUSTOM_DECO){
						//statue overhang
						data[i] = 2;
					} else {
						data[i] = -1;
					}
					cell++;
					i++;
				}
			}
			v.map( data, tileW );
			return v;
		}

	}
}

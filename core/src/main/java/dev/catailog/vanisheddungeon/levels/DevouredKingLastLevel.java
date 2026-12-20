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
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.ListIterator;

public class DevouredKingLastLevel extends LastLevel {

	private static final String SHEET = Assets.Environment.DEVOURED_KING_26;
	private static final String EDGE  = Assets.Environment.DEVOURED_KING_26_EDGE;

	{
		color1 = ForgeLevel.LEAF_COLOR1;
		color2 = ForgeLevel.LEAF_COLOR2;
	}

	@Override
	protected Class<?> textClass() {
		return ForgeLevel.class;
	}

	//26층의 액체는 용광로처럼 쇳물 찌꺼기다. 25층 홀 고리는 차가운 용암이라 물가와 액체 그림이 다르다
	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_DEVOURED_KING_26;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_FORGE;
	}

	@Override
	public boolean hasMoltenDross() {
		return true;
	}

	@Override
	public boolean quenchesFire( int cell ) {
		return Evaporation.isRealWater( cell );
	}

	@Override
	public String cellName( int cell ) {
		return Evaporation.isRealWater( cell ) ? Messages.get( ForgeLevel.class, "coolant_name" ) : super.cellName( cell );
	}

	@Override
	public String cellDesc( int cell ) {
		return Evaporation.isRealWater( cell ) ? Messages.get( ForgeLevel.class, "coolant_desc" ) : super.cellDesc( cell );
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_DEVOURED_KING;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_FORGE;
	}

	//배기구가 없는 층이고, 꾸민 바닥에는 촛불이 놓인다
	@Override
	public String tileName( int tile ) {
		return bare( tile ) ? Messages.get( DevouredKingLevel.class, "floor_name" ) : super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		return bare( tile ) ? Messages.get( DevouredKingLevel.class, "floor_desc" ) : super.tileDesc( tile );
	}

	private static boolean bare( int tile ) {
		return tile == Terrain.EMPTY || tile == Terrain.EMPTY_DECO;
	}

	@Override
	protected EdgeVisuals edgeVisuals() {
		return new Edge();
	}

	@Override
	protected EdgeWalls edgeWalls() {
		return new EdgeFront();
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		for (ListIterator<CustomTilemap> it = customTiles.listIterator(); it.hasNext(); ) {
			CustomTilemap old = it.next();
			if (old instanceof CustomFloor) it.set( inPlace( new Floor(), old ) );
			if (old instanceof CenterPieceVisuals) {
				it.set( inPlace( new Building(), old ) );
				CustomTilemap cover = new BuildingCover();
				cover.setRect( old.tileX + LEFT, old.tileY, WIDE, WIDE );
				it.add( cover );
				//벽이 두 줄이면 첫 줄이 안쪽 벽으로 쳐져 안개에 가린다
				for (int x = LEFT; x < LEFT + WIDE; x++) {
					if (x != MIDDLE) map[old.tileX + x + (old.tileY + 1) * width()] = Terrain.CUSTOM_DECO;
				}
			}
		}
		for (ListIterator<CustomTilemap> it = customWalls.listIterator(); it.hasNext(); ) {
			CustomTilemap old = it.next();
			if (old instanceof CenterPieceWalls) it.set( inPlace( new BuildingWalls(), old ) );
		}
		placeGate();
		map[throneCell()] = Terrain.CUSTOM_DECO;
		wallInLava();
		openStairs();
		return true;
	}

	//입구 구역은 25층 출구처럼 열린 왕의 문 안 3x2칸(올라가는 철계단 그림)이다. 밟는 칸은 가운데 열의 두 칸뿐이고 양옆은 문 벽이다.
	//처음 서는 칸은 아랫줄 가운데(윗줄은 상인방 어둠에 가린다)
	private void openStairs() {
		for (CustomTilemap t : customTiles) {
			if (!(t instanceof Building)) continue;
			int left = t.tileX + MIDDLE - 1, top = t.tileY;
			for (int y = top; y <= top + 2; y++) {
				for (int x = left; x <= left + 2; x++) {
					int terrain = y == top + 2 ? Terrain.EMPTY
							: x == left + 1 ? Terrain.ENTRANCE
							: y == top ? Terrain.WALL : Terrain.CUSTOM_DECO;
					map[x + y * width()] = terrain;
				}
			}
			LevelTransition entrance = getTransition( LevelTransition.Type.REGULAR_ENTRANCE );
			entrance.set( left, top, left + 2, top + 1 );
			entrance.centerCell = left + 1 + (top + 1) * width();
		}
	}

	private void wallInLava() {
		for (CustomTilemap t : customTiles) {
			if (!(t instanceof Building)) continue;
			for (int i = 0; i < PARTS.length(); i++) {
				if (PARTS.charAt( i ) != 'L') continue;
				map[t.tileX + LEFT + i % WIDE + (t.tileY + i / WIDE) * width()] = Terrain.CUSTOM_DECO;
			}
		}
	}

	private int throneCell() {
		for (CustomTilemap t : customTiles) {
			if (t instanceof Building) return t.tileX + LEFT + THRONE_X + (t.tileY + THRONE_Y) * width();
		}
		return -1;
	}

	private static final int THRONE_X = 4, THRONE_Y = 4;

	@Override
	public boolean fixedObstacle( int cell ) {
		return cell == throneCell();
	}

	private void placeGate() {
		for (CustomTilemap t : new ArrayList<>( customTiles )) {
			if (t instanceof Building) {
				DevouredKingLevel.placeGate( this, t.tileX + LEFT + DevouredKingLevel.GATE_LEFT - 1, t.tileY - 1, new EntranceGate(), new EntranceGateTop() );
			}
		}
	}

	public static class EntranceGate extends DevouredKingLevel.KingsGate {

		@Override
		protected int panel() {
			return ENTRANCE;
		}
	}

	public static class EntranceGateTop extends EntranceGate {

		@Override
		protected boolean topOnly() {
			return true;
		}
	}

	//건물 맨 윗줄과 그 위 줄은 층 끝까지 처음부터 본 것으로 둔다. 건물 양옆으로 뻗은 벽 윗면이 두 줄에 걸쳐 있어
	//한 줄만 본 것이면 윗면이 반만 보인다.
	//그 아랫줄 벽은 안쪽 벽처럼 시야를 막는다
	@Override
	void applyFlags() {
		super.applyFlags();
		int top = entrance() - width();
		int row = top - top % width();
		for (int x = 0; x < width(); x++) visited[row + x] = visited[row - width() + x] = true;
		for (int dx = -(WIDE / 2); dx <= WIDE / 2; dx++) {
			if (dx != 0) losBlocking[top + dx + width()] = true;
		}
	}

	//건물 양옆으로 뻗은 벽 윗면 줄(건물 맨 윗줄의 건물 밖 칸). 아래도 벽이라 그냥 두면 안쪽 벽으로 친다
	@Override
	public boolean ledgeWall( int cell ) {
		int top = entrance() - width();
		if (cell / width() != top / width()) return false;
		return Math.abs( cell % width() - top % width() ) > WIDE / 2;
	}

	//25층 철계단을 다 올라와 계단 윗줄 가운데에 선다. 층에 들어와 입구 구역 안에 선 것으로는 다시 올라가지 않는다
	@Override
	public int arrivalCell( LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.REGULAR_ENTRANCE) return super.arrivalCell( transition );
		return transition.cell() - width();
	}

	private static CustomTilemap inPlace( CustomTilemap tiles, CustomTilemap old ) {
		tiles.setRect( old.tileX, old.tileY, old.tileW, old.tileH );
		return tiles;
	}

	//건물 9x9칸이 시트 64번부터 있고, 층에서는 열여섯 칸 폭의 4열부터 선다
	private static final int FIRST  = 64;
	private static final int LEFT   = 4;
	private static final int WIDE   = 9;
	private static final int MIDDLE = LEFT + WIDE / 2;

	private static final int FLOOR = 19;
	//건물 앞면 위로 더 걸치는 칸: 통로 바닥(가운데 맨 윗줄과 그 위 칸), 벽 층의 건물 위 칸 아홉
	private static final int PASSAGE_FLOOR = 154;
	private static final int PASSAGE_FLOOR_ABOVE = 155;
	private static final int ABOVE = 145;
	private static final int COVER = 152;
	private static final int COVER_END = 8;

	private static final String PARTS =
			"###GUG###" +
			"###GUG###" +
			"LLPPPPPLL" +
			"LLPPPPPLL" +
			"LLPPTPPLL" +
			"LLPPPPPLL" +
			"LLSSSSSLL" +
			"LLSSSSSLL" +
			"LL.....LL";

	public static class Floor extends CustomFloor {

		{
			texture = SHEET;
		}

		//맨 아랫줄 가운데는 건물 통로 어둠 밑의 바닥이다
		@Override
		protected int[] artTiles( Level level ) {
			int[] data = super.artTiles( level );
			data[(tileH - 1) * tileW + tileW / 2] = PASSAGE_FLOOR_ABOVE;
			return data;
		}

		//초 그림은 악마의 전당 마지막 층의 것과 칸 번호까지 같다
		private String candleText( int tileX, int tileY, String suffix ) {
			int tile = tileAt( this.tileX + tileX + (this.tileY + tileY) * Dungeon.level.width() );
			if (tile <= FLOOR || tile == PASSAGE_FLOOR_ABOVE) return null;
			return Messages.get( "tiles.custom.halls_special." + tile + suffix );
		}

		@Override
		public String name( int tileX, int tileY ) {
			return candleText( tileX, tileY, "_name" );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return candleText( tileX, tileY, "_desc" );
		}
	}

	public static class Edge extends EdgeVisuals {

		{
			texture = EDGE;
		}

		private static final int[] TOP = new int[]{
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1,  0,  1,  2, -1, -1, -1, -1,
				-1, -1, -1, -1,  3,  4,  5, -1, -1, -1, -1,
				-1, -1,  6, -1,  7,  8,  9, -1, 10, -1, -1,
				-1, -1, 11, -1, -1, -1, -1, -1, 12, -1, -1,
				-1,  6, -1, -1, -1, -1, -1, -1, -1, 10, -1,
				-1, 13, -1, -1, -1, -1, -1, -1, -1, 14, -1,
				-1,  6, -1, -1, -1, -1, -1, -1, -1, 10, -1,
				-1, 13, -1, -1, -1, -1, -1, -1, -1, 14, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, 15, -1, -1, -1, -1, -1, 16, -1, -1,
				-1, -1, -1, 17, -1, -1, -1, 18, -1, -1, -1,
				-1, -1, -1, 13, -1, -1, -1, 14, -1, -1, -1,
				-1, -1, -1,  6, -1, -1, -1, 10, -1, -1, -1,
		};

		private static final int[] BOTTOM = new int[]{
				-1, -1, -1, 13, -1, -1, -1, 14, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		};

		@Override
		protected int[] tiles() {
			return tiles( TOP, BOTTOM );
		}

		private static final int[] COLOSSUS = { -1, -2, 1, 0 };
		private static final int[] SOLDIER = { 0, -1, 0, 0 };

		@Override
		protected int[] bigReach() {
			return COLOSSUS;
		}

		@Override
		protected int[] northReach() {
			return SOLDIER;
		}

		@Override
		protected int[] sideReach() {
			return SOLDIER;
		}

		@Override
		protected String part( int tile ) {
			boolean colossus = tile <= 5 || tile >= 7 && tile <= 9;
			return colossus ? "colossus" : "soldier_statue";
		}

		@Override
		protected String text( String key ) {
			return Messages.get( DevouredKingLastLevel.class, key );
		}

		private static final int[] COLOSSUS_TILES = { 0, 1, 2, 3, 4, 5, 7, 8, 9 };
		private static final int[] LEFT_SOLDIER   = { 6, 13 };
		private static final int[] RIGHT_SOLDIER  = { 10, 14 };

		@Override
		protected Image whole( String part, boolean left ) {
			if (part.equals( "colossus" )) return join( COLOSSUS_TILES, 3 );
			return join( left ? LEFT_SOLDIER : RIGHT_SOLDIER, 1 );
		}
	}

	public static class EdgeFront extends EdgeWalls {

		{
			texture = EDGE;
		}

		@Override
		protected void fill( int[] data ) {
			set( data, 5, 14, 6 );
			set( data, 11, 14, 10 );
		}
	}

	public static class BuildingCover extends CustomTilemap {

		{
			texture = SHEET;
		}

		@Override
		protected int[] artTiles( Level level ) {
			return DevouredKingLevel.coverTiles( tileW, tileH, COVER, COVER_END );
		}

		//왕좌와 굳은 용암은 바닥에 놓인 물건이라 그 칸에는 물도 풀도 들지 않는다
		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			return artTiles( level )[tileX + tileY * tileW] >= 0;
		}

		private static char coverPart( int tileX, int tileY ) {
			return DevouredKingLevel.throne( tileX, tileY ) ? 'T' : PARTS.charAt( tileX + tileY * WIDE );
		}

		@Override
		public String name( int tileX, int tileY ) {
			return DevouredKingLevel.partText( coverPart( tileX, tileY ), true, true );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return DevouredKingLevel.partText( coverPart( tileX, tileY ), true, false );
		}

		@Override
		public Image whole( int tileX, int tileY ) {
			if (!DevouredKingLevel.throne( tileX, tileY )) return null;
			return join( DevouredKingLevel.throneTiles( COVER ), DevouredKingLevel.THRONE_W );
		}
	}

	public static class Building extends CenterPieceVisuals {

		{
			texture = SHEET;
		}

		//요그제바 층 가운데 방 대신 이 건물을 그리므로, 그림이 덮는 칸과 물이 드는 칸도 이 그림으로 정한다
		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW * tileH];
			Arrays.fill( data, 0, tileW, -1 );
			data[MIDDLE] = PASSAGE_FLOOR;
			//문짝 윗줄은 벽 층이 영웅 위에 그린다. 조사 창이 이 층에서 문을 찾도록 같은 불투명 칸을 밑에도 깐다
			for (int x = 0; x < WIDE; x++) {
				if (PARTS.charAt( x ) == 'G') data[LEFT + x] = FIRST + x;
			}
			for (int y = 1; y < WIDE; y++) {
				for (int x = 0; x < WIDE; x++) data[y * tileW + LEFT + x] = FIRST + y * WIDE + x;
			}
			return data;
		}

		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			return artTiles( level )[tileX + tileY * tileW] >= 0;
		}

		//계단은 높이가 다른 곳으로 보여 물이 들지 않는다(다 올라온 철판 단은 든다)
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			int x = tileX - LEFT;
			return x < 0 || x >= WIDE || tileY >= WIDE || PARTS.charAt( x + tileY * WIDE ) != 'S';
		}

		private String partText( int tileX, int tileY, boolean name ) {
			int x = tileX - LEFT;
			if (x < 0 || x >= WIDE || tileY >= WIDE) return Messages.get( "tiles.custom.halls_special.0" + (name ? "_name" : "_desc") );
			return DevouredKingLevel.partText( PARTS.charAt( x + tileY * WIDE ), true, name );
		}

		@Override
		public String name( int tileX, int tileY ) {
			return partText( tileX, tileY, true );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return partText( tileX, tileY, false );
		}

		//위에 왕좌나 용암이 겹친 칸에서 이 그림의 글을 덧붙이지 않는다
		@Override
		public boolean namesFloor( int tileX, int tileY ) {
			return true;
		}

		@Override
		public Image whole( int tileX, int tileY ) {
			int x = tileX - LEFT;
			if (x < 0 || x >= WIDE || tileY >= WIDE || PARTS.charAt( x + tileY * WIDE ) != 'G') return null;
			int[][] tiles = gateTiles();
			return join( DevouredKingLevel.GATE_W + 2, SIZE - DevouredKingLevel.GATE_PILLAR,
					new Object[]{ SHEET, Assets.Environment.DEVOURED_KING_GATE, SHEET },
					new int[][]{ tiles[0], DevouredKingLevel.KingsGate.tiles( DevouredKingLevel.KingsGate.ENTRANCE ), tiles[1] } );
		}

		//바닥(문 윗줄은 벽 층이 그리는 칸), 그 위에 문, 맨 위에 통로의 어둠
		private static int[][] gateTiles() {
			int cols = DevouredKingLevel.GATE_W + 2;
			int[] floor = new int[cols * DevouredKingLevel.GATE_ART_H];
			int[] above = new int[floor.length];
			Arrays.fill( above, -1 );
			for (int i = 0; i < floor.length; i++) {
				int x = DevouredKingLevel.GATE_LEFT - 1 + i % cols, y = i / cols;
				boolean middle = LEFT + x == MIDDLE;
				if (y == 0)      floor[i] = middle ? PASSAGE_FLOOR_ABOVE : ABOVE + x;
				else if (y == 1) floor[i] = middle ? PASSAGE_FLOOR : FIRST + x;
				else             floor[i] = FIRST + (y - 1) * WIDE + x;
				if (middle) above[i] = y == 0 ? ABOVE + x : y == 1 ? BuildingWalls.PASSAGE : BuildingWalls.PASSAGE_END;
			}
			return new int[][]{ floor, above };
		}
	}

	public static class BuildingWalls extends CenterPieceWalls {

		{
			texture = SHEET;
		}

		private static final int[] TOP = { 4, 4, 4, 4, 4, 4, 4, 240, 7, 241, 4, 4, 4, 4, 4, 4 };
		//건물 맨 윗줄 양옆: 낭떠러지 둘레 벽 테두리가 건물 위 테두리와 이어지는 돌
		private static final int EDGE_JOIN = 156;
		private static final int PASSAGE = 15;
		private static final int PASSAGE_END = 23;

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW * tileH];
			Arrays.fill( data, -1 );
			System.arraycopy( TOP, 0, data, 0, tileW );
			for (int x = 0; x < WIDE; x++) data[LEFT + x] = ABOVE + x;
			data[2 * tileW + MIDDLE] = PASSAGE_END;
			for (int x = 0; x < tileW; x++) {
				boolean building = x >= LEFT && x < LEFT + WIDE;
				data[tileW + x] = x == MIDDLE ? PASSAGE : building ? FIRST + x - LEFT : EDGE_JOIN;
			}
			v.map( data, tileW );
			return v;
		}

		//건물 맨 윗줄의 벽 칸은 이 그림이 지형 층의 벽 앞면을 덮는다(가운데 통로와 문 칸은 따로 그린다)
		@Override
		public boolean wallFace( int tileX, int tileY ) {
			if (tileY != 1 || tileX == MIDDLE) return false;
			return tileX < LEFT || tileX >= LEFT + WIDE || PARTS.charAt( tileX - LEFT ) == '#';
		}
	}
}

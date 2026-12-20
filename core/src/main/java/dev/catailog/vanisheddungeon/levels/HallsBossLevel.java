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
import dev.catailog.vanisheddungeon.Bones;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.YogDzewa;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HallsBossLevel extends Level {

	{
		color1 = 0x8c2f00;
		color2 = 0x994c00;

		viewDistance = Math.min(4, viewDistance);
	}

	private static final int WIDTH = 32;
	private static final int HEIGHT = 32;

	private static final int ROOM_LEFT		= WIDTH / 2 - 4;
	private static final int ROOM_RIGHT		= WIDTH / 2 + 4;
	private static final int ROOM_TOP		= 8;
	private static final int ROOM_BOTTOM	= ROOM_TOP + 8;

	@Override
	protected Class<?> textClass() {
		return HallsLevel.class;
	}

	@Override
	public void playLevelMusic() {
		if (locked && BossHealthBar.isAssigned()){
			if (BossHealthBar.isBleeding()){
				Music.INSTANCE.play(Assets.Music.HALLS_BOSS_FINALE, true);
			} else {
				Music.INSTANCE.play(Assets.Music.HALLS_BOSS, true);
			}
		//if exit isn't unlocked
		} else if (map[exit()] != Terrain.EXIT || Statistics.amuletObtained){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(HallsLevel.HALLS_TRACK_LIST, HallsLevel.HALLS_TRACK_CHANCES, false);
		}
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
	protected boolean build() {

		setSize(WIDTH, HEIGHT);

		for (int i = 0; i < 5; i++) {

			int top;
			int bottom;

			if (i == 0 || i == 4){
				top = Random.IntRange(ROOM_TOP-1, ROOM_TOP+3);
				bottom = Random.IntRange(ROOM_BOTTOM+2, ROOM_BOTTOM+6);
			} else if (i == 1 || i == 3){
				top = Random.IntRange(ROOM_TOP-5, ROOM_TOP-1);
				bottom = Random.IntRange(ROOM_BOTTOM+6, ROOM_BOTTOM+10);
			} else {
				top = Random.IntRange(ROOM_TOP-6, ROOM_TOP-3);
				bottom = Random.IntRange(ROOM_BOTTOM+8, ROOM_BOTTOM+12);
			}

			Painter.fill(this, 4 + i * 5, top, 5, bottom - top + 1, Terrain.EMPTY);

			if (i == 2) {
				int entrance = (6 + i * 5) + (bottom - 1) * width();
				transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
			}

		}

		int exitCell = width/2 + ((ROOM_TOP+1) * width);
		int bossPos = exitCell + width*3;

		boolean[] patch = Patch.generate(width, height, 0.20f, 0, true);
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && patch[i]) {
				map[i] = distance(i, bossPos)+Random.Int(5) >= 10 ? Terrain.REGION_DECO : Terrain.STATUE;
			}
		}

		map[entrance()] = Terrain.ENTRANCE;

		Painter.fill(this, ROOM_LEFT-1, ROOM_TOP-1, 11, 11, Terrain.EMPTY );

		patch = Patch.generate(width, height, 0.30f, 3, true);
		for (int i = 0; i < length(); i++) {
			if ((map[i] == Terrain.EMPTY || map[i] == Terrain.STATUE || map[i] == Terrain.REGION_DECO) && patch[i]) {
				map[i] = Terrain.WATER;
			}
		}

		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int(4) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}

		Painter.fill(this, ROOM_LEFT, ROOM_TOP, 9, 9, Terrain.EMPTY_SP );

		Painter.fill(this, ROOM_LEFT, ROOM_TOP, 9, 2, Terrain.WALL_DECO );
		Painter.fill(this, ROOM_LEFT, ROOM_BOTTOM-1, 2, 2, Terrain.WALL_DECO );
		Painter.fill(this, ROOM_RIGHT-1, ROOM_BOTTOM-1, 2, 2, Terrain.WALL_DECO );

		Painter.fill(this, ROOM_LEFT+3, ROOM_TOP+2, 3, 4, Terrain.EMPTY );
		for (int cell : CENTER_CANDLES) {
			Painter.set( this, cell, Terrain.STATUE );
			fixVariant( cell, CANDLES_PATH );
		}

		LevelTransition exit = new LevelTransition(this, exitCell, LevelTransition.Type.REGULAR_EXIT);
		exit.top--;
		exit.left--;
		exit.right++;
		transitions.add(exit);

		CustomTilemap vis = new CenterPieceVisuals();
		vis.pos(ROOM_LEFT, ROOM_TOP+1);
		customTiles.add(vis);

		vis = new CenterPieceWalls();
		vis.pos(ROOM_LEFT, ROOM_TOP);
		customWalls.add(vis);

		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.REGION_DECO && Random.Int(2) == 0) {
				map[i] = Terrain.REGION_DECO_ALT;
			}
		}

		//basic version of building flag maps for the pathfinder test
		for (int i = 0; i < length; i++){
			passable[i]	= ( Terrain.flags[map[i]] & Terrain.PASSABLE) != 0;
		}

		//ensures a path to the exit exists
		return (PathFinder.getStep(entrance(), exit(), passable) != -1);
	}

	@Override
	protected void createMobs() {
	}

	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = randomRespawnCell(null);
				} while (pos == entrance());
				for (Item i : bonesItems) {
					drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = entrance() + i;
			if (passable[cell]
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				candidates.add(cell);
			}
		}

		if (candidates.isEmpty()){
			return -1;
		} else {
			return Random.element(candidates);
		}
	}

	@Override
	public void occupyCell( Char ch ) {
		if (map[entrance()] == Terrain.ENTRANCE && map[exit()] != Terrain.EXIT
				&& ch == Dungeon.hero && Dungeon.level.distance(ch.pos, entrance()) >= 2) {
			seal();
		}

		super.occupyCell( ch );
	}

	@Override
	public void seal() {
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = true;
		int entrance = entrance();
		set( entrance, Terrain.EMPTY_SP );
		GameScene.updateMap( entrance );
		CellEmitter.get( entrance ).start( FlameParticle.FACTORY, 0.1f, 10 );

		Dungeon.observe();

		YogDzewa boss = new YogDzewa();
		boss.pos = exit() + width*3;

		//push any char that is already here away
		if (Actor.findChar(boss.pos) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				if (Actor.findChar(boss.pos + i) == null){
					candidates.add(boss.pos + i);
				}
			}
			Char ch = Actor.findChar(boss.pos);
			if (!candidates.isEmpty()){
				ch.pos = Random.element(candidates);
			} else {
				ch.pos = boss.pos+2*width;
			}
			Actor.add(new Pushing(ch, boss.pos, ch.pos));
		}

		GameScene.add( boss );
	}

	@Override
	public void unseal() {
		super.unseal();
		set( entrance(), Terrain.ENTRANCE );
		GameScene.updateMap( entrance() );

		set( exit(), Terrain.EXIT );
		GameScene.updateMap( exit() );

		CellEmitter.get(exit()-1).burst(ShadowParticle.UP, 25);
		CellEmitter.get(exit()).burst(ShadowParticle.UP, 100);
		CellEmitter.get(exit()+1).burst(ShadowParticle.UP, 25);
		for (int cell : CENTER_CANDLES) GameScene.updateMap( cell );
		for( CustomTilemap t : customTiles){
			if (t instanceof CenterPieceVisuals){
				((CenterPieceVisuals) t).updateState();
			}
		}
		for( CustomTilemap t : customWalls){
			if (t instanceof CenterPieceWalls){
				((CenterPieceWalls) t).updateState();
			}
		}

		Dungeon.observe();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.play(Assets.Music.THEME_FINALE, true);
					}
				});
			}
		});
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		for (Mob m : mobs){
			if (m instanceof YogDzewa){
				((YogDzewa) m).updateVisibility(this);
			}
		}
	}

	@Override
	public Group addVisuals () {
		super.addVisuals();
		return visuals;
	}

	private static final int[] CENTER_CANDLES = { ROOM_LEFT+3 + (ROOM_TOP+2)*WIDTH, ROOM_LEFT+5 + (ROOM_TOP+2)*WIDTH };

	//장애물을 지도에 바로 칠해 밑 바닥 기록이 없는 칸도 뼈 무더기는 맨바닥 위에 선다
	@Override
	protected int regionDecoAltFloor() {
		return Terrain.EMPTY;
	}

	@Override
	public boolean candlesLit() {
		return map[exit()] != Terrain.EXIT;
	}

	//가운데 방 9x8칸 그림(맨 윗줄은 기둥). 원작 그림 그대로이고, 원작이 흙 위 양초(27)를 그리던 두 칸은 흙(19) 위에 양초 장애물이 선다.
	//흙은 다른 타일 시트에 같은 칸이 없어 이 그림이 그린다. 26층 가운데 방도 같은 그림이다
	//장애물(양초 포함)은 모두 부서진다. 왕좌와 문은 장애물 지형이 아니라 부서지지 않는다
	@Override
	protected boolean breaksDespiteBoss( int cell ) {
		return true;
	}

	public static final int CENTER_W = 9, CENTER_H = 8;
	public static final int[] CENTER_PIECE = new int[]{
			 8,  9, 10, 11, 11, 11, 12, 13, 14,
			16, 17, 18, 19, 19, 19, 20, 21, 22,
			24, 25, 26, 19, 19, 19, 28, 29, 30,
			24, 25, 26, 19, 19, 19, 28, 29, 30,
			24, 25, 26, 19, 19, 19, 28, 29, 30,
			24, 25, 34, 35, 35, 35, 34, 29, 30,
			40, 41, 36, 36, 36, 36, 36, 40, 41,
			48, 49, 36, 36, 36, 36, 36, 48, 49
	};
	public static final int CENTER_DIRT = 19;
	public static final int CENTER_OPEN = CENTER_DIRT;

	//가운데 방 맨 윗줄의 흙 칸은 출구와 그 양옆 벽 위에 그려진다. 벽인 칸은 그림의 바닥 글 대신 흙빛 벽의 글이 나온다
	private static final int CENTER_TOP_DIRT = 11;

	public static boolean dirtOverWall( CustomTilemap art, int tileX, int tileY ) {
		int cell = art.tileX + tileX + (art.tileY + tileY) * Dungeon.level.width();
		return art.tileAt( cell ) == CENTER_TOP_DIRT && Dungeon.level.solid[cell];
	}

	public static String dirtWallText( String suffix ) {
		return Messages.get( "tiles.custom.halls_special.dirt_wall_" + suffix );
	}

	//가운데 방 그림이 덮어 풀, 불씨, 식물이 생기지 않는 칸. 흙 칸은 예외로 자라고, 맨 윗줄 기둥 칸은 그림이 바닥을 덮지 않는다
	public static boolean centerCovers( int tileX, int tileY ) {
		return tileY > 0 && CENTER_PIECE[tileX + tileY * CENTER_W] != CENTER_DIRT;
	}

	//가운데 방의 계단: 아래 두 줄의 층계와, 양옆 두 열의 층층이 엇갈린 벽돌과 아치 문 안쪽(1-5행).
	//높이가 다른 곳으로 보여 물이 들지 않는다(다 올라온 평평한 칸은 든다)
	private static final int CENTER_STAIRS = 36;
	private static final int SIDE_STAIRS_W = 2;

	public static boolean centerStairs( int tileX, int tileY ) {
		boolean side = (tileX < SIDE_STAIRS_W || tileX >= CENTER_W - SIDE_STAIRS_W) && tileY >= 1 && tileY <= 5;
		return side || CENTER_PIECE[tileX + tileY * CENTER_W] == CENTER_STAIRS;
	}

	public static class CenterPieceVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;

			tileW = CENTER_W;
			tileH = CENTER_H;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = CENTER_PIECE.clone();
			if (level.map[level.exit()] == Terrain.EXIT) data[CENTER_W / 2] = CENTER_OPEN;
			return data;
		}

		private void updateState(){
			if (vis != null) vis.map( artTiles( Dungeon.level ), tileW );
		}

		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			return centerCovers( tileX, tileY );
		}

		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return !centerStairs( tileX, tileY );
		}

		@Override
		public String name( int tileX, int tileY ) {
			return dirtOverWall( this, tileX, tileY ) ? dirtWallText( "name" ) : super.name( tileX, tileY );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return dirtOverWall( this, tileX, tileY ) ? dirtWallText( "desc" ) : super.desc( tileX, tileY );
		}
	}

	public static class CenterPieceWalls extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;

			tileW = 9;
			tileH = 9;
		}

		private static final int[] map = new int[]{
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				32, 33, -1, -1, -1, -1, -1, 32, 33,
				40, 41, -1, -1, -1, -1, -1, 40, 41,
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			updateState();
			return v;
		}

		private void updateState(){
			if (vis != null){
				int[] data = map.clone();
				if (Dungeon.level.map[Dungeon.level.exit()] == Terrain.EXIT) {
					data[3] = 1;
					data[4] = 0;
					data[5] = 2;
					data[13] = 23;
				}
				vis.map(data, tileW);
			}
		}

	}
}

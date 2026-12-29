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

import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.Visual;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Reflection;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.ActionIndicator;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 게임의 입자와 표시를 걸어가며 보는 층. 지역마다 복도 하나이고, 복도는 끝에서 번갈아 이어져 한 길이 된다.
 * 오른쪽 아래 단추가 새 모습과 원작 모습을 바꾼다.
 */
public class EffectGalleryLevel extends TestLevel {

	public static final int DEPTH = RoomGallery.LOWEST_DEPTH - 1;

	private static final int STATION = 9;
	private static final int WALLS = 2, FLOOR = 5, BAND = WALLS + FLOOR;
	private static final int STAGE_ROW = WALLS + 1;
	//영웅이 이만큼 가까이 있는 자리만 움직인다
	private static final int NEAR = 9;

	private static final String[] SHEETS = {
			Assets.Environment.TILES_SEWERS, Assets.Environment.TILES_PRISON, Assets.Environment.TILES_CAVES,
			Assets.Environment.TILES_CITY, Assets.Environment.TILES_HALLS };
	//줄마다 깔리는 지역
	private static final int[] REGIONS = { 0, 1, 2, 3, 4, 1, 3 };

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex() {
		return SHEETS[0];
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	private static int widest() {
		int most = 0;
		for (List<EffectStation> row : EffectStation.ROWS) most = Math.max( most, row.size() );
		return most;
	}

	public int center( int row, int index ) {
		return (row * BAND + STAGE_ROW) * width() + 1 + STATION / 2 + index * STATION;
	}

	@Override
	protected boolean build() {
		int rows = EffectStation.ROWS.size();
		setSize( widest() * STATION + 2, rows * BAND + 1 );
		Arrays.fill( map, Terrain.WALL );

		for (int row = 0; row < rows; row++) {
			int top = row * BAND + WALLS;
			for (int y = top; y < top + FLOOR; y++) for (int x = 1; x < width() - 1; x++) map[x + y * width()] = Terrain.EMPTY;
			if (row > 0) {
				int gap = row % 2 == 1 ? width() - 2 : 1;
				for (int y = top - WALLS; y < top; y++) map[gap + y * width()] = Terrain.EMPTY;
			}
			for (int i = 0; i < EffectStation.ROWS.get( row ).size(); i++) lay( EffectStation.ROWS.get( row ).get( i ).prop, center( row, i ) );
			if (row > 0) {
				RegionLook look = new RegionLook();
				look.region = REGIONS[row];
				look.setRect( 0, top - WALLS, width(), BAND );
				customTiles.add( look );
			}
		}

		int exit = 1 + (BAND - 1) * width();
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT,
				DEPTH + 1, 0, LevelTransition.Type.REGULAR_EXIT ) );
		map[exit] = Terrain.EXIT;
		return true;
	}

	private void lay( EffectStation.Prop prop, int c ) {
		switch (prop) {
			case WALL:  map[c - 2 * width()] = Terrain.WALL_DECO; break;
			case WELL:  map[c] = Terrain.EMPTY_WELL; break;
			case ALTAR: map[c] = Terrain.PEDESTAL; break;
			case WATER: case CHASM:
				for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++)
					map[c + x + y * width()] = prop == EffectStation.Prop.WATER ? Terrain.WATER : Terrain.CHASM;
				break;
			case FALLS:
				for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++)
					map[c + x + y * width()] = y < 0 ? Terrain.WATER : Terrain.CHASM;
				break;
			case FALLS_SIDE:
				for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++)
					map[c + x + y * width()] = x > 0 ? Terrain.WATER : Terrain.CHASM;
				break;
			case FALLS_BACK:
				for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++)
					map[c + x + y * width()] = y > 0 ? Terrain.WATER : Terrain.CHASM;
				break;
			default:
		}
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
	}

	private Show show;
	private boolean decorating;

	//바람과 떨어지는 물은 자리가 직접 되풀이한다. 층이 붙인 것은 모습을 바꿔도 그대로라 겹친다
	@Override
	public boolean opensToChasm( int cell ) {
		return !decorating && super.opensToChasm( cell );
	}

	@Override
	public Group addVisuals() {
		decorating = true;
		super.addVisuals();
		decorating = false;
		show = new Show( this );
		visuals.add( show );
		return visuals;
	}

	private Group label( String key, int center ) {
		Group group = new Group();
		PointF p = DungeonTilemap.tileToWorld( center - STAGE_ROW * width() );
		float middle = p.x + DungeonTilemap.SIZE / 2f;
		float y = p.y + 4;
		for (String part : new String[]{ "name", "where" }) {
			RenderedTextBlock text = PixelScene.renderTextBlock( Messages.get( EffectGalleryLevel.class, key + "_" + part ), part.equals( "name" ) ? 9 : 6 );
			if (part.equals( "where" )) text.hardlight( 0xCCCCCC );
			text.setPos( PixelScene.align( Camera.main, middle - text.width() / 2 ), PixelScene.align( Camera.main, y ) );
			group.add( text );
			y = text.bottom() + 2;
		}
		return group;
	}

	/** 지역의 바닥과 벽 그림. */
	public static class RegionLook extends CustomTilemap {

		private static final String REGION = "region";

		private int region;

		@Override
		public com.watabou.noosa.Tilemap create() {
			texture = SHEETS[region];
			return super.create();
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] art = new int[tileW * tileH];
			for (int i = 0; i < art.length; i++) {
				int cell = tileX + i % tileW + (tileY + i / tileW) * level.width();
				boolean face = cell + level.width() < level.length() && level.map[cell + level.width()] != Terrain.WALL;
				switch (level.map[cell]) {
					case Terrain.EMPTY:     art[i] = DungeonTileSheet.FLOOR; break;
					case Terrain.WALL:      art[i] = face ? DungeonTileSheet.RAISED_WALL : -1; break;
					case Terrain.WALL_DECO: art[i] = DungeonTileSheet.RAISED_WALL_DECO; break;
					default:                art[i] = -1;
				}
			}
			return art;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( REGION, region );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			region = bundle.getInt( REGION );
		}
	}

	//고른 모습. 화면이 새로 만들어지면 설정대로 돌아가므로 이 층에서는 다시 맞춘다
	private static Boolean picked;

	/** 영웅 가까이에 있는 자리만 되풀이한다. */
	static class Show extends Group {

		private final EffectGalleryLevel level;
		final ArrayList<EffectStation.Stage> stages = new ArrayList<>();
		private final ArrayList<Integer> cells = new ArrayList<>();
		private final ArrayList<Group> labels = new ArrayList<>();
		private final Group front = new Group();
		private boolean started;

		Show( EffectGalleryLevel level ) {
			this.level = level;
		}

		private void start() {
			started = true;
			if (picked != null) EffectLook.pick( picked );
			for (int row = 0; row < EffectStation.ROWS.size(); row++) {
				for (int i = 0; i < EffectStation.ROWS.get( row ).size(); i++) stage( EffectStation.ROWS.get( row ).get( i ), level.center( row, i ) );
			}
			//효과는 몬스터와 영웅 앞에 그려진다
			GameScene.effectGroup( front );
		}

		private void stage( EffectStation station, int cell ) {
			Visual body = null, shooter = null;
			if (station.mob != null) {
				CharSprite sprite = Reflection.newInstance( station.mob ).sprite();
				sprite.place( cell );
				sprite.flipHorizontal = true;
				body = sprite;
			} else if (station.prop == EffectStation.Prop.HERO) {
				body = EffectStation.heroPicture( cell );
			}
			if (station.pace == EffectStation.Pace.AIMED) shooter = EffectStation.heroPicture( cell - 3 );
			for (Visual v : new Visual[]{ body, shooter }) if (v != null) add( v );
			EffectStation.Stage stage = new EffectStation.Stage( station, cell, body, shooter );
			stages.add( stage );
			cells.add( cell );
			front.add( stage );
			Group label = level.label( station.key, cell );
			labels.add( label );
			//안개가 덮는 벽 윗면에 걸리므로 안개 앞에 그린다
			GameScene.effectOverFog( label );
		}

		void restart() {
			for (EffectStation.Stage stage : stages) if (stage.playing()) stage.restart();
		}

		@Override
		public void update() {
			if (!started) start();
			super.update();
			if (ActionIndicator.action == null) ActionIndicator.setAction( SWAP );
			int w = level.width();
			for (int i = 0; i < stages.size(); i++) {
				int cell = cells.get( i ), hero = Dungeon.hero.pos;
				boolean near = cell / w / BAND == hero / w / BAND && Math.abs( cell % w - hero % w ) <= (stages.get( i ).onHero() ? STATION / 2 : NEAR);
				labels.get( i ).visible = cell / w / BAND == hero / w / BAND && Math.abs( cell % w - hero % w ) <= NEAR;
				if (near && !stages.get( i ).playing()) stages.get( i ).restart();
				else if (!near && stages.get( i ).playing()) stages.get( i ).stop();
			}
		}

		@Override
		public synchronized void destroy() {
			super.destroy();
			if (ActionIndicator.action == SWAP) ActionIndicator.clearAction();
		}
	}

	private static final ActionIndicator.Action SWAP = new ActionIndicator.Action() {

		@Override
		public String actionName() {
			return Messages.get( EffectGalleryLevel.class, "swap" );
		}

		@Override
		public Visual primaryVisual() {
			return Icons.get( Icons.MAGNIFY );
		}

		@Override
		public int indicatorColor() {
			return EffectLook.classic() ? 0x666666 : 0xAA7722;
		}

		@Override
		public void doAction() {
			picked = !EffectLook.classic();
			EffectLook.pick( picked );
			GLog.i( Messages.get( EffectGalleryLevel.class, picked ? "classic" : "modern" ) );
			ActionIndicator.refresh();
			if (Dungeon.level instanceof EffectGalleryLevel) ((EffectGalleryLevel) Dungeon.level).show.restart();
		}
	};
}

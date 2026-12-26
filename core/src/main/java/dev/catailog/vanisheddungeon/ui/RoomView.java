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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.FogOfWar;
import dev.catailog.vanisheddungeon.tiles.WallBlockingTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

//층의 한 자리를 게임 화면과 같은 모습으로 오려 보여 준다. 폭에 맞춰 배율을 정하고 높이는 그 자리의 모양을 따른다
public class RoomView extends Component {

	private static final float TRIM = 0.15f;

	private final Level level;
	private final int depth;
	private final long variance;
	private final Rect area;
	private final int marked;
	private final float maxHeight;

	private LevelView map;

	//marked: 표시할 칸. 없으면 -1
	public RoomView( Level level, int depth, long variance, Rect area, int marked, float maxHeight ) {
		super();
		this.level = level;
		this.depth = depth;
		this.variance = variance;
		this.area = area;
		this.marked = marked;
		this.maxHeight = maxHeight;
	}

	//카메라 배율은 이것이 놓일 화면의 배율에서 정해지므로 outer를 먼저 받는다
	public void fit( float width, Camera outer ) {
		int size = DungeonTilemap.SIZE;
		float roomW = area.width() * size, roomH = area.height() * size;
		//조금 모자라면 가장자리의 벽을 잘라서라도 크게 보여 준다
		int zoom = (int) GameMath.gate( 1, Math.min( width * outer.zoom / roomW, maxHeight * outer.zoom / roomH ) + TRIM, outer.zoom );
		int seenW = (int) Math.min( roomW, width * outer.zoom / zoom ), seenH = (int) Math.min( roomH, maxHeight * outer.zoom / zoom );
		setSize( seenW * zoom / outer.zoom, seenH * zoom / outer.zoom );

		if (map != null) return;
		Camera view = new Camera( 0, 0, seenW, seenH, zoom );
		map = new LevelView( level, depth, variance, false, view );
		int focus = marked >= 0 ? marked : (area.left + area.right) / 2 + (area.top + area.bottom) / 2 * level.width();
		view.scroll.set(
				GameMath.gate( area.left * size, (focus % level.width() + 0.5f) * size - seenW / 2f, area.right * size - seenW ),
				GameMath.gate( area.top * size, (focus / level.width() + 0.5f) * size - seenH / 2f, area.bottom * size - seenH ) );
		map.dress( this::furnish );
		add( map );
	}

	private void furnish() {
		for (Heap heap : level.heaps.valueList()) {
			if (!shown( heap.pos )) continue;
			heap.seen = true;
			ItemSprite sprite = new ItemSprite();
			sprite.link( heap );
			map.things().add( sprite );
		}
		List<Mob> mobs = new ArrayList<>( level.mobs );
		mobs.sort( Comparator.comparingInt( mob -> mob.pos ) );
		for (Mob mob : mobs) {
			if (!shown( mob.pos )) continue;
			//판에 이어 붙이면 상태 효과까지 게임 화면에 그리려 하므로 모습만 세워 둔다
			CharSprite sprite = mob.sprite();
			sprite.linkVisuals( mob );
			sprite.point( sprite.worldToCamera( mob.pos ) );
			map.things().add( sprite );
		}
		map.add( new WallBlockingTilemap() );
		Group gases = new Group();
		map.add( gases );
		for (Blob blob : level.blobs.values()) gases.add( new BlobEmitter( blob ) );
		map.add( new FogOfWar( level.width(), level.height() ) );
		if (marked >= 0) map.add( new Marker( marked ) );
	}

	private boolean shown( int cell ) {
		return cell >= 0 && Dungeon.level.heroFOV[cell];
	}

	private void place() {
		Camera outer = camera();
		map.camera.x = (int) (outer.x + (x - outer.scroll.x) * outer.zoom);
		map.camera.y = (int) (outer.y + (y - outer.scroll.y) * outer.zoom);
	}

	@Override
	public void update() {
		if (map != null) place();
		super.update();
	}

	@Override
	public void draw() {
		if (map != null) place();
		super.draw();
	}

	private static class Marker extends Image {

		private float time;

		Marker( int cell ) {
			super( Icons.get( Icons.TARGET ) );
			origin.set( width / 2f, height / 2f );
			point( DungeonTilemap.tileToWorld( cell ) );
			hardlight( Window.TITLE_COLOR );
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			alpha( 0.7f + 0.3f * (float) Math.cos( time * 4 ) );
		}
	}
}

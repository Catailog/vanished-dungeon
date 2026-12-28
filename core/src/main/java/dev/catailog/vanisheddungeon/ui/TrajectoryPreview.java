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
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

import java.util.ArrayList;

//던지기, 마법 막대, 주문처럼 날아가는 것을 쓸 때 그 길을 먼저 보여 준다.
//미리보기를 켜 두면 칸을 눌러도 쏘지 않고 길만 그리며, 안내 글 줄의 쏘기 단추가 그 길 그대로 쏜다
public class TrajectoryPreview extends Component {

	private static final int BTN_WIDTH = 18;
	private static final int GAP = 2;
	//점은 2픽셀이고 바닥 무늬에 묻히지 않게 4픽셀 검은 테를 두른다. 끝은 예고에 쓰는 과녁 그림
	private static final int REACHED = 0xFFFFE07A;
	private static final int UNKNOWN = 0x70A0A0A0;
	private static final int REACHED_RIM = 0x99000000;
	private static final int FADED_RIM = 0x4C000000;
	private static final int AIM = 0xFFCC33;
	private static final int HIT_AIM = 0xFF4433;
	private static final int UNKNOWN_AIM = 0xAAAAAA;
	//모르는 칸에 들어섰는데 누른 칸이 그 앞에 없을 때 곧게 이어 그리는 칸 수
	private static final int UNKNOWN_CELLS = 6;

	private static int previewCell = -1;
	//퀵슬롯이 대상 고르기를 열며 정한 자동 조준 칸. 없으면 -1
	private static int autoCell = -1;
	//대상을 고를 때마다 꺼진 채로 시작한다. 설정의 "궤적 미리보기 항상 켜기"면 켜진 채로 시작한다
	private static boolean on = false;
	private static TrajectoryPreview current;
	private static final ArrayList<Visual> markers = new ArrayList<>();

	private final CellSelector.Listener listener;
	//눈 단추를 닫기 단추 옆에 둔다. 닫기 대신 잘못 눌러도 쏘지 않게 쏘기 단추는 그보다 왼쪽
	private IconButton fire, eye;

	public TrajectoryPreview( CellSelector.Listener listener ) {
		super();
		this.listener = listener;
		current = this;
		autoCell = -1;
		on = VDSettings.trajectoryPreview();
		fire = new IconButton( Icons.get( Icons.FIRE ) ) {
			@Override
			protected void onClick() {
				fire();
			}

			@Override
			protected String hoverText() {
				return TrajectoryPreview.this.listener.fireLabel();
			}
		};
		add( fire );
		eye = new IconButton() {
			@Override
			protected void onClick() {
				on = !on;
				if (!on) clearPreview();
				else if (previewCell < 0 && autoCell >= 0) intercept( TrajectoryPreview.this.listener, autoCell );
				refresh();
				if (on && !VDSettings.trajectoryPreview()) CoachMark.showOnce( eye, "preview_always" );
			}

			@Override
			protected String hoverText() {
				return Messages.get( TrajectoryPreview.class, on ? "off" : "preview" );
			}
		};
		add( eye );
		width = BTN_WIDTH * 2 + GAP;
		height = BTN_WIDTH;
		refresh();
	}

	//대상을 고르는 중이고 미리보기가 켜져 있는지
	public static boolean showing() {
		return current != null && on;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (current == this) current = null;
	}

	public static boolean supports( CellSelector.Listener listener ) {
		return listener != null && listener.fireLabel() != null;
	}

	//미리보기가 켜져 있으면 고른 칸을 쏘지 않고 길만 그린다. 그렸으면 true.
	//이미 그린 칸을 다시 고르면(같은 칸을 또 누르거나, 같은 퀵슬롯을 한 번 더 눌러 같은 대상을 겨누면) 그대로 쏜다
	public static boolean intercept( CellSelector.Listener listener, int cell ) {
		if (!on || !supports( listener )) return false;
		if (cell == previewCell) {
			clearPreview();
			return false;
		}
		if (cell == Dungeon.hero.pos) {
			showOwnCell( cell, listener.usesOwnCell() );
		} else {
			Ballistica path = asSeen( listener.trajectory( cell ), cell );
			show( path, cell, path == null ? 0 : listener.trajectoryReach( path ), path == null ? -1 : listener.trajectoryWall( path, cell ), listener.usesOwnCell() );
		}
		previewCell = cell;
		GameScene.refreshTrajectoryBar();
		return true;
	}

	//영웅이 못 보는 캐릭터에서 길이 멈추면 그 자리가 드러나므로, 미리보기는 보이는 캐릭터에서만 멈춘다
	private static Ballistica asSeen( Ballistica path, int target ) {
		if (path == null || (path.collisionProperties & Ballistica.STOP_CHARS) == 0) return path;
		Ballistica open = new Ballistica( path.sourcePos, target, path.collisionProperties & ~Ballistica.STOP_CHARS );
		for (int i = 1; i < open.dist; i++) {
			Char ch = open.charHitAt( open.path.get( i ) );
			if (ch != null && ch.visibleToHero() && !ch.stealthedFromHero()) {
				open.collisionPos = open.path.get( i );
				open.dist = i;
				break;
			}
		}
		return open;
	}

	private static final int K_REACHED = 0, K_UNKNOWN = 1;

	//길이 영웅 칸에서 멈추면 날아가는 길 없이 발밑만 표시하고, 그 자리에 쓰는 것이면 발밑이 끝 칸이다
	private static void showOwnCell( int cell, boolean lands ) {
		clearMarkers();
		mark( cell, K_REACHED );
		if (lands) endMark( cell, K_REACHED );
	}

	private static void show( Ballistica path, int target, int reach, int wall, boolean landsOwnCell ) {
		clearMarkers();
		if (path == null) return;
		int stop = Math.min( path.dist, reach );
		//꽂힐 벽을 모르면 벽이 거기 있음을 드러내지 않는다
		if (wall != -1 && !known( wall )) wall = -1;
		if (stop == 0 && wall != -1) {
			mark( path.sourcePos, K_REACHED );
			endMark( wall, K_REACHED );
			return;
		}
		//바로 앞 칸에 막혀 제자리에서 멈춘다. 막은 칸을 모르면 아래에서 모르는 칸처럼 곧게 이어 멈춤을 드러내지 않는다
		if (stop == 0 && (path.path.size() < 2 || known( path.path.get( 1 ) ))) {
			showOwnCell( path.sourcePos, landsOwnCell );
			return;
		}
		if (Dungeon.level.insideMap( path.sourcePos )) mark( path.sourcePos, K_REACHED );
		int targetIdx = path.path.indexOf( target );
		for (int i = 1; i < path.path.size(); i++) {
			int cell = path.path.get( i );
			if (!Dungeon.level.insideMap( cell )) break;
			if (!known( cell )) {
				//모르는 칸에서는 벽이나 적을 보지 않고 누른 칸까지 곧게 잇기만 한다. 어디서 멈출지는 드러내지 않는다
				int end = targetIdx >= i ? targetIdx : Math.min( path.path.size() - 1, i + UNKNOWN_CELLS );
				//사거리는 아는 것이라 모르는 칸에서도 사거리 끝에서 끊는다
				boolean cut = end > reach;
				end = Math.min( end, reach );
				int last = -1;
				for (int j = i; j <= end; j++) {
					int c = path.path.get( j );
					if (!Dungeon.level.insideMap( c )) break;
					mark( c, K_UNKNOWN );
					last = c;
				}
				if (cut && last >= 0) endMark( last, K_UNKNOWN );
				else if (targetIdx >= i) endMark( target, K_UNKNOWN );
				break;
			}
			//멈추는 칸(사거리가 있으면 사거리 끝) 뒤로는 닿지 않으므로 그리지 않는다
			mark( cell, K_REACHED );
			if (i == stop) {
				endMark( wall != -1 ? wall : cell, K_REACHED );
				break;
			}
		}
	}

	private static boolean known( int cell ) {
		return Dungeon.level.heroFOV[cell] || Dungeon.level.visited[cell] || Dungeon.level.mapped[cell];
	}

	private static void add( Visual v ) {
		markers.add( v );
		GameScene.effectOverFog( v );
	}

	private static void mark( int cell, int kind ) {
		for (ColorBlock b : dot( cell, kind == K_REACHED )) add( b );
	}

	//칸 가운데의 점 하나: 테와 그 안의 점
	public static ColorBlock[] dot( int cell, boolean reached ) {
		PointF c = DungeonTilemap.tileCenterToWorld( cell );
		ColorBlock rim = new ColorBlock( 4, 4, reached ? REACHED_RIM : FADED_RIM );
		rim.x = c.x - 2;
		rim.y = c.y - 2;
		ColorBlock core = new ColorBlock( 2, 2, reached ? REACHED : UNKNOWN );
		core.x = c.x - 1;
		core.y = c.y - 1;
		return new ColorBlock[]{ rim, core };
	}

	//길이 캐릭터에 닿아 멈출 때 그 캐릭터 그림 가운데에 겹치는 과녁
	public static Image hitAim( Visual sprite ) {
		Image aim = Icons.get( Icons.TARGET );
		aim.point( sprite.center( aim ) );
		aim.hardlight( HIT_AIM );
		return aim;
	}

	private static void endMark( int cell, int kind ) {
		Image aim;
		Char ch = kind == K_REACHED ? Actor.findChar( cell ) : null;
		if (ch == Dungeon.hero) ch = null;
		if (ch != null && ch.sprite != null && ch.visibleToHero() && !ch.stealthedFromHero()) {
			//자동 조준 과녁과 같은 자리(캐릭터 그림 가운데)에 겹친다
			aim = hitAim( ch.sprite );
		} else {
			aim = Icons.get( Icons.TARGET );
			aim.point( DungeonTilemap.tileToWorld( cell ) );
			aim.hardlight( kind == K_REACHED ? AIM : UNKNOWN_AIM );
		}
		aim.alpha( kind == K_REACHED ? 1f : 0.55f );
		add( aim );
	}

	private static void clearMarkers() {
		for (Visual dot : markers) dot.killAndErase();
		markers.clear();
	}

	public static void clearPreview() {
		clearMarkers();
		previewCell = -1;
	}

	//미리보기가 켜져 있으면 자동 조준 칸까지의 길을 처음부터 그려 둔다
	public static void aim( int cell ) {
		autoCell = cell;
		if (on && current != null && supports( current.listener ) && previewCell != cell) intercept( current.listener, cell );
	}

	//미리보기에서 자동 조준 대상이 아닌 칸을 눌러 두었는지
	public static boolean picked() {
		return showing() && previewCell >= 0 && previewCell != autoCell;
	}

	//같은 퀵슬롯을 한 번 더 누르면 원작처럼 미리보기 없이 바로 쏜다. 미리보기에서 눌러 둔 칸이 있으면 자동 조준 대신 그 칸으로 쏜다
	public static void fireAgain( int auto ) {
		int cell = picked() ? previewCell : auto;
		clearMarkers();
		previewCell = cell;
		GameScene.handleCell( cell );
	}

	private void fire() {
		if (previewCell < 0) return;
		int cell = previewCell;
		clearPreview();
		listener.onSelect( cell );
		GameScene.ready();
	}

	public void refresh() {
		eye.icon( Icons.get( on ? Icons.EYE_OPEN : Icons.EYE_CLOSED ) );
		fire.enable( on && previewCell >= 0 );
		layout();
	}

	@Override
	protected void layout() {
		if (eye == null) return;
		fire.setRect( x, y, BTN_WIDTH, height );
		eye.setRect( x + BTN_WIDTH + GAP, y, BTN_WIDTH, height );
	}
}

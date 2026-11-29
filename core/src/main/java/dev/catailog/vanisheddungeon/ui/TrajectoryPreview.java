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
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

import java.util.ArrayList;

//던지기, 마법 막대, 주문처럼 날아가는 것을 쓸 때 그 길을 먼저 보여 준다.
//미리보기를 켜 두면 칸을 눌러도 쏘지 않고 길만 그리며, 단추 줄의 쏘기 단추가 그 길 그대로 쏜다
public class TrajectoryPreview extends Component {

	private static final int BTN_HEIGHT = 18;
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
	//대상을 고를 때마다 꺼진 채로 시작한다. 설정의 "궤적 미리보기 항상 켜기"면 켜진 채로 시작한다
	private static boolean on = false;
	private static TrajectoryPreview current;
	private static final ArrayList<Visual> markers = new ArrayList<>();

	private final CellSelector.Listener listener;
	private RedButton toggle, fire, off;

	public TrajectoryPreview( CellSelector.Listener listener ) {
		super();
		this.listener = listener;
		current = this;
		on = VDSettings.trajectoryPreview();
		toggle = new RedButton( Messages.get( this, "preview" ), 8 ) {
			@Override
			protected void onClick() {
				on = true;
				refresh();
			}
		};
		add( toggle );
		fire = new RedButton( listener.fireLabel(), 8 ) {
			@Override
			protected void onClick() {
				fire();
			}
		};
		add( fire );
		off = new RedButton( Messages.get( this, "off" ), 8 ) {
			@Override
			protected void onClick() {
				on = false;
				clearPreview();
				refresh();
			}
		};
		add( off );
		width = Math.max( toggle.reqWidth(), fire.reqWidth() + off.reqWidth() + GAP ) + 8;
		height = BTN_HEIGHT;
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
			showOwnCell( cell );
		} else {
			Ballistica path = asSeen( listener.trajectory( cell ), cell );
			show( path, cell, path == null ? 0 : listener.trajectoryReach( path ) );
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
			Char ch = Actor.findChar( open.path.get( i ) );
			if (ch != null && ch.visibleToHero() && !ch.stealthedFromHero()) {
				open.collisionPos = open.path.get( i );
				open.dist = i;
				break;
			}
		}
		return open;
	}

	private static final int K_REACHED = 0, K_UNKNOWN = 1;

	//자기 칸을 고르면 그 자리에 떨어뜨리는 것이라 날아가는 길 없이 발밑만 표시한다
	private static void showOwnCell( int cell ) {
		clearMarkers();
		mark( cell, K_REACHED );
		endMark( cell, K_REACHED );
	}

	private static void show( Ballistica path, int target, int reach ) {
		clearMarkers();
		if (path == null) return;
		int stop = Math.min( path.dist, reach );
		if (Dungeon.level.insideMap( path.sourcePos )) mark( path.sourcePos, K_REACHED );
		int targetIdx = path.path.indexOf( target );
		for (int i = 1; i < path.path.size(); i++) {
			int cell = path.path.get( i );
			if (!Dungeon.level.insideMap( cell )) break;
			if (!known( cell )) {
				//모르는 칸에서는 벽이나 적을 보지 않고 누른 칸까지 곧게 잇기만 한다. 어디서 멈출지는 드러내지 않는다
				if (i > stop) break;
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
				endMark( cell, K_REACHED );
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

	private static void block( float x, float y, float w, float h, int argb ) {
		ColorBlock b = new ColorBlock( w, h, argb );
		b.x = x;
		b.y = y;
		add( b );
	}

	private static void mark( int cell, int kind ) {
		PointF c = DungeonTilemap.tileCenterToWorld( cell );
		block( c.x - 2, c.y - 2, 4, 4, kind == K_REACHED ? REACHED_RIM : FADED_RIM );
		block( c.x - 1, c.y - 1, 2, 2, kind == K_REACHED ? REACHED : UNKNOWN );
	}

	private static void endMark( int cell, int kind ) {
		Image aim = Icons.get( Icons.TARGET );
		Char ch = kind == K_REACHED ? Actor.findChar( cell ) : null;
		if (ch == Dungeon.hero) ch = null;
		if (ch != null && ch.sprite != null && ch.visibleToHero() && !ch.stealthedFromHero()) {
			//자동 조준 과녁과 같은 자리(캐릭터 그림 가운데)에 겹친다
			aim.point( ch.sprite.center( aim ) );
			aim.hardlight( HIT_AIM );
		} else {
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

	private void fire() {
		if (previewCell < 0) return;
		int cell = previewCell;
		clearPreview();
		listener.onSelect( cell );
		GameScene.ready();
	}

	public void refresh() {
		toggle.visible = toggle.active = !on;
		fire.visible = off.visible = off.active = on;
		fire.active = on && previewCell >= 0;
		fire.alpha( fire.active ? 1f : 0.4f );
		layout();
	}

	@Override
	protected void layout() {
		if (toggle == null) return;
		float tw = toggle.reqWidth() + 8;
		toggle.setRect( x + (width - tw) / 2f, y, tw, BTN_HEIGHT );
		float fw = fire.reqWidth() + 8, ow = off.reqWidth() + 8;
		float start = x + (width - fw - ow - GAP) / 2f;
		fire.setRect( start, y, fw, BTN_HEIGHT );
		off.setRect( start + fw + GAP, y, ow, BTN_HEIGHT );
		PixelScene.align( toggle );
		PixelScene.align( fire );
		PixelScene.align( off );
	}
}

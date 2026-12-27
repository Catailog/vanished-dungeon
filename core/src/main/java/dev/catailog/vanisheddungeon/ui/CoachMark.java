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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.windows.WndSettings;

import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

import java.util.ArrayList;

/** 눈에 띄지 않는 조작을 처음 한 번만 알려 주는 말풍선. 말풍선을 누르면 사라지고, 그 밖의 곳을 누르는 것은 막지 않는다. */
public class CoachMark extends Component {

	private static final int BACK = 0xFF2B2620;
	private static final int EDGE = 0xFFFFFF44;
	private static final int MARGIN = 5;
	private static final int TAIL = 4;
	private static final int MAX_WIDTH = 110;
	private static final int GO_HEIGHT = 13;
	private static final int GO_GAP = 3;

	private static final ArrayList<CoachMark> marks = new ArrayList<>();

	private final ColorBlock[] edges = { new ColorBlock( 1, 1, EDGE ), new ColorBlock( 1, 1, EDGE ) };
	private final ColorBlock[] backs = { new ColorBlock( 1, 1, BACK ), new ColorBlock( 1, 1, BACK ) };
	private final ColorBlock[] tailEdges = new ColorBlock[TAIL + 1];
	private final ColorBlock[] tailBacks = new ColorBlock[TAIL];
	private final RenderedTextBlock text;
	private final PointerArea bubble;
	//알려 준 설정으로 바로 가는 단추. 갈 곳이 있는 말풍선에만 있다
	private final StyledButton go;

	private final Gizmo target;
	private final String id;
	private final boolean preferAbove;
	private PointF targetTopLeft, targetBottomRight;

	/** target을 아래에서 가리키고, 아래에 자리가 없으면 위에서 가리킨다. 이미 누른 것이거나 다른 말풍선이 보이면 아무것도 하지 않는다 */
	public static void showOnce( Component target, String id ) {
		showOnce( target, id, id );
	}

	public static void showOnce( Component target, String id, String message ) {
		if (canShow( id )) show( new CoachMark( Messages.get( CoachMark.class, message ), target, id ) );
	}

	/** 캐릭터의 머리 위에 띄우고, 위에 자리가 없으면 아래에 띄운다. 캐릭터가 움직이면 따라간다 */
	public static void showOver( CharSprite target, String id ) {
		if (canShow( id )) show( new CoachMark( Messages.get( CoachMark.class, id ), target, id, true ) );
	}

	private static Runnable destination( String id ) {
		switch (id) {
			case "auto_pickup":
				return WndSettings::showDewPickUp;
			case "preview_always":
				return WndSettings::showTrajectory;
			case "quickslot_pages":
				return WndSettings::showQuickslotPages;
			default:
				return null;
		}
	}

	private static boolean canShow( String id ) {
		if (VDSettings.coachMarkSeen( id ) || !(Game.scene() instanceof PixelScene) || showing()) return false;
		for (CoachMark mark : marks) {
			if (mark.id.equals( id )) return false;
		}
		return true;
	}

	private static void show( CoachMark mark ) {
		mark.camera = PixelScene.uiCamera;
		((PixelScene) Game.scene()).addToFront( mark );
		marks.add( mark );
		mark.follow();
	}

	/** 창에 가려 잠시 숨은 것은 치지 않는다 */
	public static boolean showing() {
		boolean any = false;
		for (CoachMark mark : marks.toArray( new CoachMark[0] )) {
			if (mark.parent != Game.scene() || !mark.attached()) mark.dismiss();
			else any |= mark.fits();
		}
		return any;
	}

	private CoachMark( String message, Component target, String id ) {
		this( message, target, id, false );
	}

	private CoachMark( String message, Gizmo target, String id, boolean preferAbove ) {
		super();
		this.target = target;
		this.id = id;
		this.preferAbove = preferAbove;

		bubble = new PointerArea( 0, 0, 0, 0 ) {
			@Override
			protected void onClick( PointerEvent event ) {
				read();
			}
		};
		add( bubble );
		for (ColorBlock block : edges) add( block );
		for (int i = 0; i < tailEdges.length; i++) add( tailEdges[i] = new ColorBlock( 1, 1, EDGE ) );
		for (ColorBlock block : backs) add( block );
		for (int i = 0; i < tailBacks.length; i++) add( tailBacks[i] = new ColorBlock( 1, 1, BACK ) );
		text = PixelScene.renderTextBlock( message, 6 );
		add( text );

		Runnable destination = destination( id );
		if (destination == null) {
			go = null;
			return;
		}
		go = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( CoachMark.class, "go" ), 6 ) {
			@Override
			protected void onClick() {
				read();
				destination.run();
			}
		};
		add( go );
	}

	private void read() {
		VDSettings.coachMarkSeen( id, true );
		dismiss();
	}

	private void dismiss() {
		marks.remove( this );
		killAndErase();
		destroy();
	}

	private boolean attached() {
		return target.isIn( parent );
	}

	private RectF bounds() {
		if (target instanceof Visual) {
			Visual v = (Visual) target;
			return new RectF( v.x, v.y, v.x + v.width(), v.y + v.height() );
		}
		Component c = (Component) target;
		return new RectF( c.left(), c.top(), c.right(), c.bottom() );
	}

	//가리키는 것이 화면에 없거나 다른 창에 덮여 있으면 숨는다
	private boolean fits() {
		Window window = null;
		for (Gizmo g = target; g != null && g != parent; g = g.parent) {
			if (g instanceof Window) window = (Window) g;
		}
		if (!target.isVisible() || window != ((PixelScene) Game.scene()).topWindow()) return false;
		Camera from = target.camera();
		RectF at = bounds();
		float x = (at.left + at.right) / 2 - from.scroll.x, y = (at.top + at.bottom) / 2 - from.scroll.y;
		return x >= 0 && x <= from.width && y >= 0 && y <= from.height;
	}

	@Override
	public synchronized void update() {
		super.update();
		if (!attached()) dismiss();
		else follow();
	}

	//목록이 밀리거나 단추가 옮겨지면 따라간다. 창과 목록은 저마다 다른 카메라로 그려진다
	private void follow() {
		visible = bubble.active = fits();
		if (go != null) go.visible = go.active = visible;
		if (!visible) {
			bubble.reset();
			return;
		}
		Camera from = target.camera();
		RectF at = bounds();
		Point topLeft = from.cameraToScreen( at.left, at.top );
		Point bottomRight = from.cameraToScreen( at.right, at.bottom );
		PointF upper = PixelScene.uiCamera.screenToCamera( topLeft.x, topLeft.y );
		PointF lower = PixelScene.uiCamera.screenToCamera( bottomRight.x, bottomRight.y );
		if (targetTopLeft != null && PointF.distance( targetTopLeft, upper ) < 0.01f && PointF.distance( targetBottomRight, lower ) < 0.01f) return;
		targetTopLeft = upper;
		targetBottomRight = lower;
		place();
	}

	private static void place( ColorBlock block, float x, float y, float width, float height ) {
		block.x = x;
		block.y = y;
		block.size( width, height );
	}

	//모서리 한 칸을 비워 둥글게 보이게 한다
	private static void round( ColorBlock[] blocks, float x, float y, float width, float height ) {
		place( blocks[0], x + 1, y, width - 2, height );
		place( blocks[1], x, y + 1, width, height - 2 );
	}

	private void place() {
		int screenWidth = PixelScene.uiCamera.width, screenHeight = PixelScene.uiCamera.height;
		float tipX = (targetTopLeft.x + targetBottomRight.x) / 2;

		text.maxWidth( Math.min( MAX_WIDTH, screenWidth - 2 * MARGIN ) );
		float w = (float) Math.ceil( text.width() ) + 2 * MARGIN;
		float h = (float) Math.ceil( text.height() ) + 2 * MARGIN + (go == null ? 0 : GO_GAP + GO_HEIGHT);
		float left = Math.round( Math.max( 0, Math.min( tipX - w / 2, screenWidth - w ) ) );
		boolean above = preferAbove ? targetTopLeft.y - TAIL - h >= 0 : targetBottomRight.y + TAIL + h > screenHeight;
		float top = above ? Math.round( targetTopLeft.y ) - TAIL - h : Math.round( targetBottomRight.y ) + TAIL;

		round( edges, left, top, w, h );
		round( backs, left + 1, top + 1, w - 2, h - 2 );
		float tip = Math.round( tipX );
		for (int i = 0; i < tailEdges.length; i++) place( tailEdges[i], tip - i, above ? top + h + TAIL - 1 - i : top - TAIL + i, 2 * i + 1, 1 );
		for (int i = 0; i < tailBacks.length; i++) place( tailBacks[i], tip - i, above ? top + h + TAIL - 2 - i : top - TAIL + 1 + i, 2 * i + 1, 1 );
		text.setPos( left + MARGIN, top + MARGIN );
		PixelScene.align( text );
		if (go != null) go.setRect( left + MARGIN, top + h - MARGIN - GO_HEIGHT, w - 2 * MARGIN, GO_HEIGHT );

		bubble.x = left;
		bubble.y = top;
		bubble.width = w;
		bubble.height = h;
	}
}

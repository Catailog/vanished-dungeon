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

import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.input.ScrollEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.ScrollArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Signal;

public class ScrollPane extends Component {

	protected static final int THUMB_COLOR		= 0xFF7b8073;
	protected static final float THUMB_ALPHA	= 0.5f;

	protected PointerController controller;
	protected Signal.Listener<KeyEvent> keyListener;
	protected Component content;
	protected ColorBlock thumb;

	private float keyScroll = 0;

	protected boolean horizontal = false;

	public ScrollPane( Component content ) {
		super();

		this.content = content;
		addToBack( content );

		width = content.width();
		height = content.height();

		content.camera = new Camera( 0, 0, 1, 1, PixelScene.defaultZoom );
		Camera.add( content.camera );

		KeyEvent.addKeyListener(keyListener = new Signal.Listener<KeyEvent>() {
			@Override
			public boolean onSignal(KeyEvent keyEvent) {
				//탭 창에서는 가려진 탭의 스크롤이 글쇠를 먼저 받는다
				if (!isVisible()) {
					keyScroll = 0;
					return false;
				}
				GameAction action = KeyBindings.getActionForKey(keyEvent);
				if (action == VDAction.ZOOM_IN){
					if (keyEvent.pressed){
						keyScroll += 1;
					} else {
						keyScroll -= 1;
					}
					keyScroll = GameMath.gate(-1f, keyScroll, +1f);
					return true;
				} else if (action == VDAction.ZOOM_OUT){
					if (keyEvent.pressed){
						keyScroll -= 1;
					} else {
						keyScroll += 1;
					}
					keyScroll = GameMath.gate(-1f, keyScroll, +1f);
					return true;
				}
				return false;
			}
		});
	}

	@Override
	public void destroy() {
		super.destroy();
		Camera.remove( content.camera );
		KeyEvent.removeKeyListener(keyListener);
	}

	public void scrollTo( float x, float y ) {
		Camera c = content.camera;
		c.scroll.set( x, y );
		if (c.scroll.x + width > content.width()) {
			c.scroll.x = content.width() - width;
		}
		if (c.scroll.x < 0) {
			c.scroll.x = 0;
		}
		if (c.scroll.y + height > content.height()) {
			c.scroll.y = content.height() - height;
		}
		if (c.scroll.y < 0) {
			c.scroll.y = 0;
		}
		placeThumb();
	}

	private void placeThumb() {
		Camera c = content.camera;
		if (horizontal) {
			thumb.x = x + width * c.scroll.x / content.width();
		} else {
			thumb.y = y + height * c.scroll.y / content.height();
		}
	}

	@Override
	public synchronized void update() {
		super.update();
		if (keyScroll != 0){
			float amount = keyScroll * 150 * Game.realElapsed;
			if (horizontal) {
				scrollTo(content.camera.scroll.x + amount, content.camera.scroll.y);
			} else {
				scrollTo(content.camera.scroll.x, content.camera.scroll.y + amount);
			}
		}
		controller.glide();
	}

	@Override
	protected void createChildren() {
		controller = new PointerController();
		add( controller );

		thumb = new ColorBlock( 1, 1, THUMB_COLOR );
		thumb.am = THUMB_ALPHA;
		add( thumb );
	}

	@Override
	protected void layout() {

		content.setPos( 0, 0 );
		controller.x = x;
		controller.y = y;
		controller.width = width;
		controller.height = height;

		Point p = camera().cameraToScreen( x, y );
		Camera cs = content.camera;
		cs.x = p.x;
		cs.y = p.y;
		cs.resize( (int)width, (int)height );

		thumb.visible = horizontal ? width < content.width() : height < content.height();
		if (thumb.visible) {
			if (horizontal) {
				thumb.scale.set( width * width / content.width(), 2 );
				thumb.y = bottom() - thumb.height();
			} else {
				thumb.scale.set( 2, height * height / content.height() );
				thumb.x = right() - thumb.width();
			}
			placeThumb();
		}
	}

	public Component content() {
		return content;
	}

	public void onClick( float x, float y ) {
	}

	public class PointerController extends ScrollArea {

		//드래그를 놓은 뒤 미끄러지는 관성. 속도는 화면 픽셀/초
		private static final float GLIDE_FADE    = 0.3f;  //속도가 1/e로 줄어드는 초
		private static final float GLIDE_STOP    = 20f;   //이보다 느려지면 멈춤
		private static final float GLIDE_MAX     = 5000f;
		//손을 떼기 직전 이만큼(초) 멈춰 있었으면 던진 게 아니라 놓은 것으로 봄
		private static final float RELEASE_PAUSE = 0.08f;

		private float dragThreshold;

		private final PointF velocity = new PointF();
		//속도를 재는 기준점. 한 프레임에 이벤트가 여러 번 오면 시간이 흐를 때까지 그대로 둠
		private final PointF samplePos = new PointF();
		private float lastMoveTime;

		public PointerController() {
			super( 0, 0, 0, 0 );
			dragThreshold = TapArea.dragThreshold();
		}

		//PointerArea는 막기 수준과 상관없이 마우스 올림을 처리됨으로 표시한다. 내용보다 나중에 만들어져
		//신호를 먼저 받는 NEVER_BLOCK 스크롤 영역이 그러면 내용 속 단추가 툴팁을 띄우지 못하므로 그냥 넘긴다
		@Override
		public boolean onSignal( PointerEvent event ) {
			if (event != null && event.type == PointerEvent.Type.HOVER && blockLevel == NEVER_BLOCK) {
				return false;
			}
			return super.onSignal( event );
		}

		@Override
		protected void onScroll(ScrollEvent event) {
			velocity.set( 0, 0 );
			PointF newPt = new PointF(lastPos);
			if (horizontal) {
				newPt.x -= event.amount * content.camera.zoom * 10;
			} else {
				newPt.y -= event.amount * content.camera.zoom * 10;
			}
			scroll(newPt);
			dragging = false;
		}

		@Override
		protected void onPointerDown( PointerEvent event ) {
			velocity.set( 0, 0 );
		}

		@Override
		protected void onPointerUp( PointerEvent event ) {
			if (event == curEvent && dragging) {
				dragging = false;
				thumb.am = THUMB_ALPHA;
				curEvent = null; //cancel here so onClick is skipped

				if (Game.timeTotal - lastMoveTime > RELEASE_PAUSE) {
					velocity.set( 0, 0 );
				} else {
					velocity.x = GameMath.gate( -GLIDE_MAX, velocity.x, GLIDE_MAX );
					velocity.y = GameMath.gate( -GLIDE_MAX, velocity.y, GLIDE_MAX );
				}
			}
		}

		private void glide() {
			if (dragging || (velocity.x == 0 && velocity.y == 0)) return;

			float dt = Game.realElapsed;
			PointF before = new PointF( content.camera.scroll );
			scroll( new PointF( lastPos.x + velocity.x * dt, lastPos.y + velocity.y * dt ) );

			velocity.scale( (float) Math.exp( -dt / GLIDE_FADE ) );
			if (content.camera.scroll.equals( before ) || velocity.length() < GLIDE_STOP) velocity.set( 0, 0 );
		}

		@Override
		protected void onClick(PointerEvent event) {
			PointF p = content.camera.screenToCamera((int) event.current.x, (int) event.current.y);
			ScrollPane.this.onClick(p.x, p.y);
		}

		private boolean dragging = false;
		private PointF lastPos = new PointF();

		@Override
		protected void onDrag( PointerEvent event ) {
			if (dragging) {

				//순간 값이 튀지 않게 이전 속도와 반씩 섞음
				float dt = Game.timeTotal - lastMoveTime;
				if (dt > 0) {
					float vx = (event.current.x - samplePos.x) / dt;
					float vy = (event.current.y - samplePos.y) / dt;
					velocity.set( (velocity.x + vx) / 2f, (velocity.y + vy) / 2f );
					samplePos.set( event.current );
					lastMoveTime = Game.timeTotal;
				}
				scroll(event.current);

			} else if (PointF.distance( event.current, event.start ) > dragThreshold) {

				dragging = true;
				lastPos.set( event.current );
				samplePos.set( event.current );
				velocity.set( 0, 0 );
				lastMoveTime = Game.timeTotal;
				thumb.am = 1;

				//스크롤로 바뀐 누름은 처음 눌린 버튼의 클릭이 아님
				if (content.width() > width || content.height() > height) {
					Button.cancelPress();
				}

			}
		}
		
		private void scroll( PointF current ){
			
			Camera c = content.camera;
			
			c.shift( PointF.diff( lastPos, current ).invScale( c.zoom ) );
			if (c.scroll.x + width > content.width()) {
				c.scroll.x = content.width() - width;
			}
			if (c.scroll.x < 0) {
				c.scroll.x = 0;
			}
			if (c.scroll.y + height > content.height()) {
				c.scroll.y = content.height() - height;
			}
			if (c.scroll.y < 0) {
				c.scroll.y = 0;
			}
			
			placeThumb();
			
			lastPos.set( current );
			
		}
		
	}
}

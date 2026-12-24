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
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.effects.ShadowBox;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

public class Window extends Group implements Signal.Listener<KeyEvent> {

	protected int width;
	protected int height;

	protected int xOffset;
	protected int yOffset;
	
	private static final float DIM_ALPHA = 0.5f;

	protected PointerArea blocker;
	protected ColorBlock dim;
	protected ShadowBox shadow;
	protected NinePatch chrome;

	public static final int CLOSE_SIZE = 5;
	//제목이 닫기 단추 앞에서 줄을 바꾸도록 내용 오른쪽에서 비워 두는 폭
	public static final int CLOSE_INSET = CLOSE_SIZE + 3;
	private static final int CLOSE_TOP = 3;

	//긴 창이 화면 끝이나 노치에 붙지 않게 위아래로 비우는 폭.
	//더 넓히면 스크롤하지 않는 영웅 창(높이 120)이 가장 낮은 가로 화면(160)에 다 들어가지 않는다
	public static final int EDGE_GAP = 4;

	private IconButton closeBtn;

	public static final int WHITE = 0xFFFFFF;
	public static final int TITLE_COLOR = 0xFFFF44;
	public static final int SHPX_COLOR = 0x33BB33;
	
	public Window() {
		this( 0, 0, Chrome.get( Chrome.Type.WINDOW ) );
	}
	
	public Window( int width, int height ) {
		this( width, height, Chrome.get( Chrome.Type.WINDOW ) );
	}

	public Window( int width, int height, NinePatch chrome ) {
		super();
		
		blocker = new PointerArea( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				//창 안을 끌다가 밖에서 뗀 것은 바깥을 누른 것이 아니다
				if (Window.this.parent != null
						&& !Window.this.chrome.overlapsScreenPoint( (int) event.start.x, (int) event.start.y )
						&& !Window.this.chrome.overlapsScreenPoint( (int) event.current.x, (int) event.current.y )) {
					
					onBackPressed();
				}
			}
		};
		blocker.camera = PixelScene.uiCamera;
		add( blocker );

		Camera screen = PixelScene.uiCamera.visible ? PixelScene.uiCamera : Camera.main;
		dim = new ColorBlock( screen.width, screen.height, 0xFF000000 );
		dim.am = DIM_ALPHA;
		dim.camera = screen;
		add( dim );
		
		this.chrome = chrome;

		this.width = width;
		this.height = height;

		shadow = new ShadowBox();
		shadow.am = 0.5f;
		shadow.camera = PixelScene.uiCamera.visible ?
				PixelScene.uiCamera : Camera.main;
		add( shadow );

		chrome.x = -chrome.marginLeft();
		chrome.y = -chrome.marginTop();
		chrome.size(
			width - chrome.x + chrome.marginRight(),
			height - chrome.y + chrome.marginBottom() );
		add( chrome );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);
		
		camera = new Camera( 0, 0,
			(int)chrome.width,
			(int)chrome.height,
			PixelScene.defaultZoom );
		camera.x = (int)(insets.left + (screenW - camera.width * camera.zoom) / 2);
		camera.y = (int)(insets.top + (screenH - camera.height * camera.zoom) / 2);
		camera.y -= yOffset * camera.zoom;
		camera.scroll.set( chrome.x, chrome.y );
		Camera.add( camera );

		shadow.boxRect(
				camera.x / camera.zoom,
				camera.y / camera.zoom,
				chrome.width(), chrome.height );

		KeyEvent.addKeyListener( this );
	}
	
	public void resize( int w, int h ) {
		this.width = w;
		this.height = h;
		
		chrome.size(
			width + chrome.marginHor(),
			height + chrome.marginVer() );
		
		camera.resize( (int)chrome.width, (int)chrome.height );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);

		camera.x = (int)(screenW - camera.screenWidth()) / 2;
		camera.x += insets.left;
		camera.x += xOffset * camera.zoom;

		camera.y = (int)(screenH - camera.screenHeight()) / 2;
		camera.y += insets.top;
		camera.y = clearOfInsets( camera.y, camera.screenHeight() );
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	//위아래 여백과 노치를 뺀 화면에 다 보이는 가장 큰 내용 높이
	protected int maxHeight() {
		return maxOuterHeight() - chrome.marginVer();
	}

	//테두리와 탭까지 더한 창 전체의 상한
	protected static int maxOuterHeight() {
		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_ALL);
		return maxOuterHeight( Game.height, insets.top, insets.bottom, PixelScene.defaultZoom );
	}

	static int maxOuterHeight( float screenH, float insetTop, float insetBottom, float zoom ) {
		return (int) Math.floor( (screenH - insetTop - insetBottom) / zoom ) - 2 * EDGE_GAP;
	}

	//가운데에 둔 창이 노치에 걸리면 걸리지 않을 만큼만 옮긴 위쪽 픽셀 위치
	protected static int clearOfInsets( int top, float screenHeight ) {
		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_ALL);
		return clearOfInsets( top, screenHeight, Game.height, insets.top, insets.bottom, PixelScene.defaultZoom );
	}

	static int clearOfInsets( int top, float screenHeight, float screenH, float insetTop, float insetBottom, float zoom ) {
		float min = insetTop + EDGE_GAP * zoom;
		float max = screenH - insetBottom - EDGE_GAP * zoom - screenHeight;
		//남는 자리가 없는 창은 옮겨도 반대쪽이 잘린다
		return max < min ? top : (int) GameMath.gate( min, top, max );
	}

	protected final int clampHeight( float naturalH ) {
		return (int) Math.min( Math.ceil( naturalH ), maxHeight() );
	}

	public Point getOffset(){
		return new Point(xOffset, yOffset);
	}

	public final void offset( Point offset ){
		offset(offset.x, offset.y);
	}

	//windows with scroll panes will likely need to override this and refresh them when offset changes
	public void offset( int xOffset, int yOffset ){
		camera.x -= this.xOffset * camera.zoom;
		this.xOffset = xOffset;
		camera.x += xOffset * camera.zoom;

		camera.y -= this.yOffset * camera.zoom;
		this.yOffset = yOffset;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	//ensures the window, with offset, does not go beyond a given margin
	public void boundOffsetWithMargin( int margin ){
		float x = camera.x / camera.zoom;
		float y = camera.y / camera.zoom;

		Camera sceneCam = PixelScene.uiCamera.visible ? PixelScene.uiCamera : Camera.main;

		int newXOfs = xOffset;
		if (newXOfs != 0) {
			if (x < margin) {
				newXOfs += margin - x;
			} else if (x + camera.width > sceneCam.width - margin) {
				newXOfs += (sceneCam.width - margin) - (x + camera.width);
			}
		}

		int newYOfs = yOffset;
		if (newYOfs != 0) {
			if (y < margin) {
				newYOfs += margin - y;
			} else if (y + camera.height > sceneCam.height - margin) {
				newYOfs += (sceneCam.height - margin) - (y + camera.height);
			}
		}

		offset(newXOfs, newYOfs);
	}
	
	public void hide() {
		if (parent != null) {
			parent.erase(this);
		}
		destroy();
	}
	
	@Override
	public void destroy() {
		super.destroy();
		
		Camera.remove( camera );
		KeyEvent.removeKeyListener( this );
	}

	@Override
	public boolean onSignal( KeyEvent event ) {
		if (event.pressed) {
			if (KeyBindings.getActionForKey( event ) == VDAction.BACK
				|| KeyBindings.getActionForKey( event ) == VDAction.WAIT){
				onBackPressed();
			}
		}
		
		return true;
	}
	
	public void onBackPressed() {
		hide();
	}

	//닫기 단추를 두는 창인지. 답을 고르기 전에는 닫을 수 없게 막아 둔 창은 false
	protected boolean hasCloseButton() {
		return true;
	}

	//지금 닫을 수 있는지. 잠깐 닫기를 막는 창은 그동안 단추를 숨긴다
	protected boolean canClose() {
		return true;
	}

	//화면을 다시 만들 때 대신 열 창. 인자 없는 공개 생성자가 있어야 다시 열린다
	public Class<? extends Window> reopenedAs() {
		return getClass();
	}

	public int closeInset() {
		return hasCloseButton() ? CLOSE_INSET : 0;
	}

	//제목 줄이 없는 창에서 내용을 닫기 단추 아래로 내릴 높이
	public int closeRow() {
		return hasCloseButton() ? CLOSE_TOP + CLOSE_SIZE + 1 : 0;
	}

	//창마다 생성자에서 정하는 값을 보고 만들도록, 처음 그리기 전에 붙이고 늘 맨 위에 둔다
	@Override
	public void update() {
		super.update();
		//길게 누르기는 단추의 update 안에서 터지므로, 그때 창을 닫으면 여기서는 이미 destroy된 뒤다
		if (members == null) return;

		if (closeBtn == null) {
			if (!hasCloseButton()) return;
			closeBtn = new IconButton( Chrome.closeIcon() ) {
				@Override
				protected void onClick() {
					onBackPressed();
				}
			};
			add( closeBtn );
		}

		closeBtn.visible = closeBtn.active = canClose();
		if (closeBtn.left() != width - CLOSE_SIZE) {
			closeBtn.setRect( width - CLOSE_SIZE, CLOSE_TOP, CLOSE_SIZE, CLOSE_SIZE );
		}
		if (members.get( members.size() - 1 ) != closeBtn) {
			bringToFront( closeBtn );
		}
	}

}

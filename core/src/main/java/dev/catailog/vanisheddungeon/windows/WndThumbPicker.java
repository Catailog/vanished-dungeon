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

package dev.catailog.vanisheddungeon.windows;

import com.watabou.noosa.Camera;
import dev.catailog.vanisheddungeon.ui.LevelView;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.Button;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

import java.util.ArrayList;

//작은 그림과 이름을 격자로 늘어놓고 하나를 고르는 창. 고른 칸은 노란 테두리와 노란 이름으로 보인다
public abstract class WndThumbPicker extends Window {

	protected static final int THUMB_W = 3 * DungeonTilemap.SIZE;
	protected static final int THUMB_H = 2 * DungeonTilemap.SIZE;
	private static final int GAP = 4;
	private static final int MAX_COLS = 5;
	//작은 그림의 벽과 바닥 변형이 열 때마다 바뀌지 않게 정해 둔다
	private static final long THUMB_VARIANCE_SEED = 0;

	protected final Runnable onChange;

	protected WndThumbPicker( Runnable onChange ) {
		super();
		this.onChange = onChange;
	}

	//hint가 null이면 아래 안내 글을 넣지 않는다
	protected void layoutGrid( String titleText, ArrayList<? extends Entry> entries, String hintText ) {
		int maxWidth = (int) PixelScene.uiCamera.width - chrome.marginHor() - 8;
		int cols = Math.max( 2, Math.min( Math.min( MAX_COLS, entries.size() ), (maxWidth + GAP) / (THUMB_W + GAP) ) );
		int rows = (entries.size() + cols - 1) / cols;
		int width = cols * THUMB_W + (cols - 1) * GAP;

		RenderedTextBlock title = PixelScene.renderTextBlock( titleText, 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (width - title.width()) / 2f, 2 );
		PixelScene.align( title );

		ScrollPage page = new ScrollPage();
		add( page );
		page.add( title );
		page.bodyTop( title.bottom() + 5 );

		//긴 이름은 두 줄로 접히므로 줄마다 그 줄의 가장 긴 이름만큼 띄운다
		float top = 0;
		for (int row = 0; row < rows; row++) {
			float labelH = 0;
			for (int i = row * cols; i < Math.min( entries.size(), (row + 1) * cols ); i++) {
				labelH = Math.max( labelH, entries.get( i ).labelHeight() );
			}
			for (int i = row * cols; i < Math.min( entries.size(), (row + 1) * cols ); i++) {
				Entry e = entries.get( i );
				page.addToBody( e );
				e.setRect( (i % cols) * (THUMB_W + GAP), top, THUMB_W, THUMB_H + 2 + labelH );
			}
			top += THUMB_H + 2 + labelH + GAP;
		}

		float bottom = top - GAP;
		if (hintText != null) {
			RenderedTextBlock hint = PixelScene.renderTextBlock( hintText, 6 );
			hint.hardlight( 0xAAAAAA );
			hint.maxWidth( width );
			hint.setPos( 0, top + 1 );
			PixelScene.align( hint );
			page.addToBody( hint );
			bottom = hint.bottom();
		}

		page.bodyHeight( bottom );
		resize( width, clampHeight( (int) page.naturalHeight( width ) + 2 ) );
		page.setRect( 0, 0, width, height );
	}

	//하위 클래스는 생성자에서 part로 작은 그림을 쌓은 뒤 label을 부른다
	protected abstract class Entry extends Button {

		private final boolean open;
		private final boolean selected;

		private final ColorBlock frame;
		//작은 그림 조각과 그 조각의 칸 안 위치
		protected final ArrayList<Visual> parts = new ArrayList<>();
		private final ArrayList<PointF> offsets = new ArrayList<>();
		private RenderedTextBlock label;
		private LevelView map;

		protected Entry( boolean open, boolean selected ) {
			super();
			this.open = open;
			this.selected = selected;

			frame = new ColorBlock( THUMB_W + 2, THUMB_H + 2, 0xFF000000 | TITLE_COLOR );
			frame.visible = selected;
			add( frame );
		}

		protected void part( Visual img, float x, float y ) {
			parts.add( img );
			offsets.add( new PointF( x, y ) );
			add( img );
		}

		//둘레 한 칸을 뺀 지도를 작은 그림으로 쓴다
		protected LevelView map( Level level, int depth ) {
			Camera view = new Camera( 0, 0, THUMB_W, THUMB_H, WndThumbPicker.this.camera.zoom );
			view.scroll.set( DungeonTilemap.SIZE, DungeonTilemap.SIZE );
			map = new LevelView( level, depth, THUMB_VARIANCE_SEED, false, view );
			add( map );
			return map;
		}

		//지도는 카메라가 따로라 스크롤하는 칸의 자리에 맞추고, 칸 밖으로 나간 줄은 직접 자른다
		private void placeMap() {
			Camera page = camera();
			float hidden = Math.max( 0, page.scroll.y - y );
			float shown = Math.min( THUMB_H, page.scroll.y + page.height - y ) - hidden;
			map.visible = shown >= 1;
			if (!map.visible) return;
			map.camera.resize( THUMB_W, (int) shown );
			map.camera.scroll.y = DungeonTilemap.SIZE + hidden;
			map.camera.x = (int) (page.x + (x - page.scroll.x) * page.zoom);
			map.camera.y = (int) (page.y + (y + hidden - page.scroll.y) * page.zoom);
		}

		@Override
		public void update() {
			if (map != null) placeMap();
			super.update();
		}

		protected void label( String name ) {
			label = PixelScene.renderTextBlock( name, 6 );
			label.maxWidth( THUMB_W + GAP - 2 );
			label.align( RenderedTextBlock.CENTER_ALIGN );
			label.hardlight( !open ? 0x777777 : selected ? TITLE_COLOR : 0xFFFFFF );
			add( label );
		}

		float labelHeight() {
			return label.height();
		}

		@Override
		protected void layout() {
			super.layout();
			frame.x = x - 1;
			frame.y = y - 1;
			for (int i = 0; i < parts.size(); i++) {
				parts.get( i ).x = x + offsets.get( i ).x;
				parts.get( i ).y = y + offsets.get( i ).y;
			}
			label.setPos( x + (THUMB_W - label.width()) / 2f, y + THUMB_H + 2 );
			PixelScene.align( label );
			if (map != null) placeMap();
		}

		@Override
		protected void onPointerDown() {
			if (!open) return;
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
			for (Visual img : parts) img.brightness( 1.4f );
			if (map != null) map.brightness( 1.4f );
		}

		@Override
		protected void onPointerUp() {
			if (!open) return;
			for (Visual img : parts) img.resetColor();
			if (map != null) map.resetColor();
		}

		@Override
		protected void onClick() {
			if (!open) return;
			WndThumbPicker.this.hide();
			if (selected) return;
			select();
			if (onChange != null) onChange.run();
		}

		//설정에 이 칸을 저장한다
		protected abstract void select();
	}
}

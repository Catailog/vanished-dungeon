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
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.windows.PaddedScroll;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

//입력 칸처럼 파인 상자. 누르면 바로 아래에 고를 것 목록이 펼쳐진다
public abstract class Dropdown extends Button {

	private static final int ROW_HEIGHT = 12;
	private static final int MAX_ROWS = 8;
	private static final int PAD = 3;

	private String[] options;
	//펼친 목록에서 마지막 것을 맨 위에 늘어놓는다. 오래된 것부터 담긴 판 목록에서 최신 판이 위로 오게 한다
	private boolean lastFirst = false;
	private int selected;

	private NinePatch box;
	private MarqueeText text;
	private Image arrow;
	private OptionList shown;

	public Dropdown( String[] options, int selected ){
		super();
		options( options, selected );
	}

	//고를 것이 바뀌면 펼친 목록도 새 것으로 다시 펼친다. 고를 것이 없으면 selected는 0이다
	public void options( String[] options, int selected ){
		boolean reopen = shown != null && options != this.options;
		this.options = options;
		this.selected = selected;
		text.text( options.length > 0 ? options[selected] : "" );
		layout();
		if (reopen){
			shown.hide();
			open();
		}
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		box = Chrome.get( Chrome.Type.ITEM_SLOT );
		add( box );

		text = new MarqueeText( 7 );
		add( text );

		//상자 글자 높이에 맞는 작은 꺾쇠(나침반 화살, 7x5)를 그대로 쓴다. 위를 가리키는 그림이라 돌린다.
		//flipVertical은 그림 칸을 정한 뒤에 바꾸면 반영되지 않는다
		arrow = Icons.get( Icons.COMPASS );
		arrow.origin.set( arrow.width() / 2f, arrow.height() / 2f );
		arrow.angle = 180;
		add( arrow );
	}

	@Override
	protected void layout() {
		super.layout();

		box.x = x;
		box.y = y;
		box.size( width, height );

		arrow.x = x + width - PAD - arrow.width();
		arrow.y = y + (height - arrow.height()) / 2f;
		PixelScene.align( arrow );

		text.setRect( x + PAD, y + (height - text.height()) / 2f, arrow.x - x - 2 * PAD, text.height() );
		PixelScene.align( text );
	}

	public int selected(){
		return selected;
	}

	public String[] options(){
		return options;
	}

	public void lastFirst( boolean value ){
		lastFirst = value;
	}

	private int rowOf( int index ){
		return lastFirst ? options.length - 1 - index : index;
	}

	@Override
	protected void onClick() {
		open();
	}

	public void open(){
		if (options.length == 0) return;
		shown = new OptionList();
		VanishedDungeon.scene().addToFront( shown );
	}

	public boolean isOpen(){
		return shown != null;
	}

	protected abstract void onChange( int index );

	private void select( int index ){
		selected = index;
		text.text( options[index] );
		layout();
		onChange( index );
	}

	private class OptionList extends Window {

		private final ScrollPane list;

		OptionList(){
			super( 0, 0, Chrome.get( Chrome.Type.TOAST_TR ) );
			dim.visible = false;

			int w = (int) Dropdown.this.width;
			int rows = Math.min( options.length, MAX_ROWS );

			Component content = new Component();
			for (int i = 0; i < options.length; i++){
				Option row = new Option( i );
				row.setRect( 0, rowOf( i ) * ROW_HEIGHT, w, ROW_HEIGHT );
				content.add( row );
			}
			content.setSize( w, options.length * ROW_HEIGHT );

			list = new PaddedScroll( content );
			add( list );

			resize( w, rows * ROW_HEIGHT );
			list.setRect( 0, 0, w, rows * ROW_HEIGHT );
			placeUnderBox();

			int first = Math.max( 0, Math.min( rowOf( selected ) - rows / 2, options.length - rows ) );
			list.scrollTo( 0, first * ROW_HEIGHT );
		}

		//창은 가운데에 놓이므로, 목록의 왼쪽 위가 상자 바로 아래에 오도록 옮긴다. 아래에 자리가 없으면 상자 위로 펼친다
		private void placeUnderBox(){
			Camera box = Dropdown.this.camera();
			float zoom = camera.zoom;
			float left = box.x + (Dropdown.this.left() - box.scroll.x) * box.zoom;
			float below = box.y + (Dropdown.this.bottom() - box.scroll.y) * box.zoom;
			float above = box.y + (Dropdown.this.top() - box.scroll.y) * box.zoom;

			float top = below;
			if (below + height * zoom > Game.height) top = above - height * zoom;

			float camX = left - chrome.marginLeft() * zoom;
			float camY = top - chrome.marginTop() * zoom;
			offset( Math.round( (camX - camera.x) / zoom ), Math.round( (camY - camera.y) / zoom ) );
		}

		@Override
		public void offset( int xOffset, int yOffset ) {
			super.offset( xOffset, yOffset );
			if (list != null) list.setPos( list.left(), list.top() );
		}

		@Override
		protected boolean hasCloseButton() {
			return false;
		}

		@Override
		public void hide() {
			super.hide();
			if (shown == this) shown = null;
		}

		private class Option extends Button {

			private final int index;
			private ColorBlock highlight;
			private MarqueeText label;

			Option( int index ){
				super();
				this.index = index;
				if (index == selected){
					highlight = new ColorBlock( 1, 1, 0xFF000000 | TitleButton.COLOR_LIT );
					highlight.am = 0.3f;
					addToBack( highlight );
				}
				label = new MarqueeText( 7 );
				label.text( options[index] );
				if (index == selected) label.hardlight( Window.TITLE_COLOR );
				add( label );
			}

			@Override
			protected void layout() {
				super.layout();
				if (highlight != null){
					highlight.x = x;
					highlight.y = y;
					highlight.size( width, height );
				}
				label.setRect( x + PAD, y + (height - label.height()) / 2f, width - 2 * PAD, label.height() );
				PixelScene.align( label );
			}

			@Override
			protected void onClick() {
				hide();
				select( index );
			}
		}
	}
}

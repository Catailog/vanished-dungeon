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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Button;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

import java.util.ArrayList;

public class WndTabbed extends Window {

	protected ArrayList<Tab> tabs = new ArrayList<>();
	protected Tab selected;

	private final ArrayList<Component> contents = new ArrayList<>();

	private Signal.Listener<KeyEvent> tabListener;
	
	public WndTabbed() {
		super( 0, 0, Chrome.get( Chrome.Type.TAB_SET ) );

		KeyEvent.addKeyListener(tabListener = new Signal.Listener<KeyEvent>() {
			@Override
			public boolean onSignal(KeyEvent keyEvent) {

				if (!keyEvent.pressed && KeyBindings.getActionForKey(keyEvent) == VDAction.CYCLE){
					int idx = tabs.indexOf(selected);
					idx++;
					if (idx >= tabs.size()) idx = 0;
					tabs.get(idx).onClick();

					return true;
				}

				return false;
			}
		});
	}

	@Override
	public void destroy() {
		super.destroy();
		KeyEvent.removeKeyListener(tabListener);
	}

	protected Tab add(Tab tab ) {

		tab.setPos( tabs.size() == 0 ?
			-chrome.marginLeft() :
			tabs.get( tabs.size() - 1 ).right(), height );
		tab.select( tab.selected );
		super.add( tab );

		tabs.add( tab );

		return tab;
	}

	protected final Component addTab(Image icon, Component content){
		return addTab(new IconTab(icon), content);
	}

	/** @see #addTab(Image, Component) */
	protected final Component addTab(String label, Component content){
		return addTab(new LabeledTab(label), content);
	}

	protected final Component addTab(Tab tab, Component content){
		add(content);
		tab.contentPane = content;
		add(tab);
		contents.add(content);
		return content;
	}

	protected final int clampWidth(int width){
		return WndScaffold.clampWidth(width, PixelScene.uiCamera.width, chrome.marginLeft() + chrome.marginRight());
	}

	@Override
	protected int maxHeight() {
		return maxOuterHeight() - chrome.marginTop() - tabHeight();
	}

	protected final void layoutTabbed(int width){
		layoutTabbed(width, 0);
	}

	protected final void layoutTabbed(int width, int selectIndex){
		float h = 0;
		for (Component c : contents) {
			h = Math.max(h, c instanceof ScrollPage ? ((ScrollPage) c).naturalHeight(width) : c.height());
		}
		resize(clampWidth(width), (int) Math.ceil(h));
		for (int i = 0; i < contents.size(); i++) {
			Component c = contents.get(i);
			if (c instanceof ScrollPage) {
				c.setRect(0, 0, width, height);
			} else if (c.height() > height) {
				contents.set(i, scrolled(c, width));
			}
		}
		layoutTabs();
		select(selectIndex);
	}

	private Component scrolled(Component content, int width){
		remove(content);
		//탭을 고르고 감출 때 바뀌는 것은 바깥 스크롤뿐이라, resize()가 감춰 둔 안쪽 내용은 여기서 다시 켠다
		content.visible = content.active = true;
		PaddedScroll scroll = new PaddedScroll(content);
		add(scroll);
		scroll.setRect(0, 0, width, height);
		for (Tab tab : tabs) {
			if (tab.contentPane == content) {
				tab.contentPane = scroll;
				//창을 처음 열 때 select()는 고른 탭만 켜고 나머지는 건드리지 않는다
				scroll.visible = scroll.active = tab.selected;
			}
		}
		return scroll;
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		for (Gizmo g : members) {
			if (g instanceof ScrollPage) ((ScrollPage) g).setPos(((ScrollPage) g).left(), ((ScrollPage) g).top());
		}
	}

	public void select( int index ) {
		select( tabs.get( index ) );
	}
	
	public void select( Tab tab ) {
		if (tab != selected) {
			for (Tab t : tabs) {
				if (t == selected) {
					t.select( false );
				} else if (t == tab) {
					t.select( true );
				}
			}
			
			selected = tab;
		}
	}
	
	@Override
	public void resize( int w, int h ) {
		h = clampHeight( h );

		// -> super.resize(...)
		this.width = w;
		this.height = h;
		
		chrome.size(
			width + chrome.marginHor(),
			height + chrome.marginVer() );
		
		camera.resize( (int)chrome.width, chrome.marginTop() + height + tabHeight() );
		camera.x = (int)(Game.width - camera.screenWidth()) / 2;
		camera.y = (int)(Game.height - camera.screenHeight()) / 2;
		camera.y = clearOfInsets( camera.y, camera.screenHeight() );
		camera.y += yOffset * camera.zoom;

		shadow.boxRect(
				camera.x / camera.zoom,
				camera.y / camera.zoom,
				chrome.width(), chrome.height );
		// <- super.resize(...)
		
		for (Tab tab : tabs) {
			remove( tab );
		}
		
		ArrayList<Tab> tabs = new ArrayList<>(this.tabs);
		this.tabs.clear();
		
		for (Tab tab : tabs) {
			add( tab );
		}
	}

	public void layoutTabs(){
		int fullWidth = width+chrome.marginHor();
		int numTabs = tabs.size();

		for (int i = 0; i < numTabs; i++){
			Tab tab = tabs.get(i);
			int left = (fullWidth+1)*i/numTabs;
			int right = (fullWidth+1)*(i+1)/numTabs - 1;
			tab.setSize(right-left, tabHeight());
			tab.setPos(left - chrome.marginLeft(), height);
			PixelScene.align(tab);
		}
	}
	
	protected int tabHeight() {
		return 25;
	}
	
	protected void onClick( Tab tab ) {
		select( tab );
	}
	
	private static final int JOIN_COLOR = 0xFF34383A;

	protected class Tab extends Button {

		protected final int CUT = 6;

		protected boolean selected;

		protected NinePatch bg;

		private ColorBlock joinLeft;
		private ColorBlock joinRight;

		protected Component contentPane;

		@Override
		protected void createChildren() {
			super.createChildren();

			joinLeft = new ColorBlock( 1, 1, JOIN_COLOR );
			add( joinLeft );
			joinRight = new ColorBlock( 1, 1, JOIN_COLOR );
			add( joinRight );
		}

		@Override
		protected void layout() {
			super.layout();

			if (bg != null) {
				bg.x = x;
				bg.y = y;
				bg.size( width, height );
			}

			float lineY = y + chrome.marginBottom() - 2;
			joinLeft.x = x;
			joinLeft.y = lineY;
			joinLeft.visible = selected && x > -chrome.marginLeft();
			joinRight.x = x + width - 1;
			joinRight.y = lineY;
			joinRight.visible = selected && x + width < WndTabbed.this.width + chrome.marginRight();
		}

		protected void select( boolean value ) {

			selected = value;

			if (contentPane != null) {
				contentPane.visible = contentPane.active = value;
			}

			if (bg != null) {
				remove( bg );
			}

			bg = Chrome.get( selected ?
				Chrome.Type.TAB_SELECTED :
				Chrome.Type.TAB_UNSELECTED );
			addToBack( bg );

			layout();
		}
		
		@Override
		protected void onClick() {
			if (!selected) {
				Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
				WndTabbed.this.onClick(this);
			}
		}
	}
	
	protected class LabeledTab extends Tab {
		
		private RenderedTextBlock btLabel;
		
		public LabeledTab( String label ) {
			
			super();
			
			btLabel.text( label );
		}
		
		@Override
		protected void createChildren() {
			super.createChildren();
			
			btLabel = PixelScene.renderTextBlock( 9 );
			add( btLabel );
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			btLabel.setPos(
					x + (width - btLabel.width()) / 2,
					y + (height - btLabel.height()) / 2 + (selected ? 2 : 0)
			);
			PixelScene.align(btLabel);
		}
		
		@Override
		protected void select( boolean value ) {
			super.select( value );
			btLabel.alpha( selected ? 1.0f : 0.6f );
		}
	}
	
	protected class IconTab extends Tab {
		
		protected Image icon;
		private RectF defaultFrame;
		
		public IconTab( Image icon ){
			super();
			
			this.icon.copy(icon);
			this.defaultFrame = icon.frame();
		}
		
		@Override
		protected void createChildren() {
			super.createChildren();
			
			icon = new Image();
			add( icon );
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			icon.frame(defaultFrame);
			icon.x = x + (width - icon.width) / 2;
			icon.y = y + (height - icon.height) / 2 + 2;
			if (!selected) {
				icon.y -= 2;
				//if some of the icon is going into the window, cut it off
				if (icon.y < y + CUT) {
					RectF frame = icon.frame();
					frame.top += (y + CUT - icon.y) / icon.texture.height;
					icon.frame( frame );
					icon.y = y + CUT;
				}
			}
			PixelScene.align(icon);
		}
		
		@Override
		protected void select( boolean value ) {
			super.select( value );
			icon.am = selected ? 1.0f : 0.6f;
		}
	}

}

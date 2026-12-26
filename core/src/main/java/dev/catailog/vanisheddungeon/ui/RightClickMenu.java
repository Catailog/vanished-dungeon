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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

import java.util.ArrayList;

import javax.swing.Icon;

public class RightClickMenu extends Component {

	private NinePatch bg;
	private PointerArea blocker;

	private Image icon;
	private RenderedTextBlock titleText;
	private ColorBlock separator;

	private Button topRightButton;

	private RedButton[] buttons;

	private Item item;
	private Gizmo opener;

	private boolean windowsOnInvPane = false;

	public RightClickMenu(Item item){
		ArrayList<String> actions = item.actions(Dungeon.hero);
		if (actions.remove(item.defaultAction())) {
			actions.add(0, item.defaultAction());
		}
		String[] options = actions.toArray(new String[0]);
		this.item = item;
		setup(new ItemSprite(item), Messages.titleCase(item.name()), options);
	}

	public RightClickMenu(Image icon, String title, String... options){
		setup(icon, title, options);
	}

	private void setup(Image icon, String title, String... options){
		bg = Chrome.get(Chrome.Type.TOAST_TR_HEAVY);
		add(bg);

		this.icon = icon;
		add(icon);

		titleText = PixelScene.renderTextBlock(title, 6);
		titleText.maxWidth(50);
		titleText.hardlight(Window.TITLE_COLOR);
		add(titleText);

		separator = new ColorBlock(1, 1, 0xFF000000);
		add(separator);

		blocker = new PointerArea(0, 0, 0, 0){
			@Override
			public boolean onSignal(PointerEvent event) {
				boolean hit = event != null && target.overlapsScreenPoint( (int)event.current.x, (int)event.current.y );
				if (event != null && event.type == PointerEvent.Type.HOVER && !hit){
					close();
				} else if (hit){
					return true;
				}
				return false;
			}
		};
		blocker.target = bg;
		add(blocker);

		if (item != null && Dungeon.hero.belongings.contains(item)){
			topRightButton = new ItemJournalButton(item, null){
				@Override
				protected void onClick() {
					close();
					GameScene.centerNextWndOnInvPane();
					super.onClick();
				}
			};
			topRightButton.setSize(16, 16);
			add(topRightButton);
		}

		buttons = new RedButton[options.length];
		for (int i = 0; i < options.length; i++){
			int finalI = i;
			buttons[i] = new RedButton(options[finalI], 6){
				@Override
				protected void onClick() {
					super.onClick();
					if (windowsOnInvPane) GameScene.centerNextWndOnInvPane();
					if (item != null){
						if (item.useAndAim(Dungeon.hero, options[finalI])){
							InventoryPane.useTargeting();
						}
					}
					onSelect(finalI);
					close();
				}
			};
			if (item != null){
				if (options[i].equals(item.defaultAction())) {
					buttons[i].textColor(Window.TITLE_COLOR);
				}
				buttons[i].text(item.actionName(options[i], Dungeon.hero));
			}
			add(buttons[i]);
		}

	}

	//가방 패널에서 연 메뉴가 띄우는 창도 패널 위에 뜬다
	public void openWindowsOnInvPane(){
		windowsOnInvPane = true;
	}

	public void onSelect(int index){}

	//창과 스크롤 영역의 카메라는 그 크기로 잘리므로, 어디서 열든 화면 맨 위 층에 띄운다
	public void openAtPointer( Gizmo opener ){
		this.opener = opener;
		camera = PixelScene.uiCamera;
		Game.scene().addToFront(this);
		PointF pointer = PointerEvent.currentHoverPos();
		pointer = camera.screenToCamera((int)pointer.x, (int)pointer.y);
		setPos(pointer.x-3, pointer.y-3);
	}

	private void close(){
		killAndErase();
		destroy();
	}

	@Override
	public synchronized void update() {
		super.update();
		//연 창이 닫히면 메뉴만 화면에 남지 않게 한다
		if (opener != null && (!opener.isIn(Game.scene()) || !opener.isVisible())) close();
	}

	@Override
	protected void layout() {
		super.layout();

		float topHeight = Math.max(icon.height(), titleText.height());
		if (topRightButton != null){
			topHeight = Math.max(topHeight, topRightButton.height());
		}

		height = 0;
		height += bg.marginVer();
		height += topHeight;
		height += 2;
		height += 13*buttons.length;

		width = icon.width() + 2 + titleText.width()+bg.marginVer();
		if (topRightButton != null){
			width += 2 + topRightButton.width();
		}
		for (RedButton button : buttons){
			if (width < button.reqWidth()+bg.marginHor()){
				width = button.reqWidth()+bg.marginHor();
			}
		}

		if (x + width > (camera.width + camera.scroll.x)){
			x -= (x + width - (camera.width + camera.scroll.x));
		}
		if (y + height > (camera.height + camera.scroll.y)){
			y -= (y + height - (camera.height + camera.scroll.y));
		}
		x = Math.max(x, camera.scroll.x);
		y = Math.max(y, camera.scroll.y);

		bg.x = x;
		bg.y = y;

		icon.x = x+bg.marginLeft();
		icon.y = y+bg.marginTop() + (topHeight - icon.height())/2;

		titleText.setPos(icon.x+icon.width()+2, y+bg.marginTop() + (topHeight - titleText.height())/2);

		if (topRightButton != null){
			topRightButton.setPos(titleText.right() + 2, y+bg.marginTop() + (topHeight - topRightButton.height())/2);
		}

		separator.x = x+bg.marginLeft();
		separator.y = y+bg.marginTop()+topHeight+1;
		separator.size(width - bg.marginHor(), 1);

		float top = separator.y + 2;
		for (RedButton button : buttons){
			button.setRect(x + bg.marginLeft(), top, width-bg.marginHor(), 12);
			top = button.bottom()+1;
		}

		bg.size(width, height);

	}
}

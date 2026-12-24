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

import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TapArea;
import com.watabou.input.ControllerHandler;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class WndKeyBindings extends WndScaffold {

	private static final int WIDTH = WIDTH_MIN;

	private static final int BTN_HEIGHT = 16;

	private ArrayList<BindingItem> listItems = new ArrayList<>();
	private ArrayList<TapArea> hotspots = new ArrayList<>();

	private static LinkedHashMap<Integer, GameAction> changedBindings;

	private static boolean controller = false;

	//PixelScene.restoreWindows에서 씀. 없으면 화면을 돌렸을 때 저장하지 않은 변경이 사라진다
	public WndKeyBindings() {
		this(controller, changedBindings);
	}

	public WndKeyBindings(Boolean controller) {
		this(controller, controller ? KeyBindings.getAllControllerBindings() : KeyBindings.getAllBindings());
	}

	private WndKeyBindings(boolean controller, LinkedHashMap<Integer, GameAction> changed) {
		super();

		WndKeyBindings.controller = controller;
		changedBindings = changed;

		header( new HeaderRow() );

		RedButton btnDefaults = new RedButton(Messages.get(this, "default"), 9){
			@Override
			protected void onClick() {
				changedBindings = controller ? VDAction.getControllerDefaults() : VDAction.getDefaults();
				for (BindingItem i : listItems) i.showChangedBindings();
			}
		};

		RedButton btnConfirm = new RedButton(Messages.get(this, "confirm"), 9){
			@Override
			protected void onClick() {
				if (controller) KeyBindings.setAllControllerBindings(changedBindings);
				else            KeyBindings.setAllBindings(changedBindings);
				VDAction.saveBindings();
				hide();
			}
		};

		RedButton btnCancel = new RedButton(Messages.get(this, "cancel"), 9){
			@Override
			protected void onClick() {
				hide(); //close and don't save
			}
		};

		footer( new ButtonColumn( BTN_HEIGHT, 1, btnDefaults, new ButtonRow( BTN_HEIGHT, 1, btnConfirm, btnCancel ) ), 2*BTN_HEIGHT + 1 );

		layoutWindow();
	}

	private RenderedTextBlock controllerInfo;
	private ColorBlock controllerSep;

	@Override
	protected float layoutBody( int width ) {

		int y = 0;

		if (controller){
			//한 번만 만듦. chooseWidth()가 너비를 찾는 동안 layoutBody()가 후보 너비마다 다시 돌므로
			//그때마다 add()하면 중복됨
			if (controllerInfo == null) {
				controllerInfo = PixelScene.renderTextBlock(Messages.get(this, "controller_info"), 6);
				controllerInfo.hardlight(TITLE_COLOR);
				addToBody(controllerInfo);

				controllerSep = new ColorBlock(1, 1, 0xFF222222);
				addToBody(controllerSep);
			}

			controllerInfo.maxWidth(width);
			controllerInfo.setPos(0, 2);
			y = (int)controllerInfo.bottom()+3;

			controllerSep.size(width, 1);
			controllerSep.y = y;
		}

		if (listItems.isEmpty()) {
			LinkedHashMap<Integer, GameAction> defaults = controller ? VDAction.getControllerDefaults() : VDAction.getDefaults();

			ArrayList<GameAction> actionList = GameAction.allActions();
			for (GameAction action : actionList.toArray(new GameAction[0])) {
				if (action.code() < 1) {
					actionList.remove(action);
				} else if ((action == GameAction.LEFT_CLICK
						|| action == GameAction.RIGHT_CLICK
						|| action == GameAction.MIDDLE_CLICK) && !controller) {
					actionList.remove(action);
				} else if (!defaults.containsValue(action)){
							actionList.remove(action);
							actionList.add(action);
				}
			}

			for (GameAction action : actionList){
				final BindingItem item = new BindingItem(action);
				item.setSize(width, 0);
				item.showChangedBindings();
				addToBody(item);
				listItems.add(item);

				TapArea hotspot = new TapArea(0, 0, 0, 0){
					@Override
					protected void onTap(PointerEvent event) {
						PointF p = camera().screenToCamera((int)event.current.x, (int)event.current.y);
						item.onClick(p.x, p.y);
					}
				};
				addToBody(hotspot);
				hotspots.add(hotspot);
			}
		}

		for (int i = 0; i < listItems.size(); i++){
			BindingItem item = listItems.get(i);
			item.setRect(0, y, width, 0);

			TapArea hotspot = hotspots.get(i);
			hotspot.x = 0;
			hotspot.y = y;
			hotspot.width = width;
			hotspot.height = item.height();

			y += item.height();
		}

		return y;
	}

	@Override
	public void onBackPressed() {
		//do nothing, avoids accidental back presses which would lose progress.
	}

	@Override
	protected boolean hasCloseButton() {
		return false;
	}

	private class HeaderRow extends Component {

		private RenderedTextBlock ttlAction, ttlKey1, ttlKey2, ttlKey3;
		private ColorBlock ttlSep1, ttlSep2, ttlSep3, ttlSep4;

		@Override
		protected void createChildren() {
			ttlAction = PixelScene.renderTextBlock(Messages.get(WndKeyBindings.this, "ttl_action"), 9);
			add(ttlAction);

			ttlSep1 = new ColorBlock(1, BTN_HEIGHT, 0xFF222222);
			add(ttlSep1);

			ttlKey1 = PixelScene.renderTextBlock(Messages.get(WndKeyBindings.this, "ttl_key1"), 6);
			ttlKey1.align(RenderedTextBlock.CENTER_ALIGN);
			add(ttlKey1);

			ttlSep2 = new ColorBlock(1, BTN_HEIGHT, 0xFF222222);
			add(ttlSep2);

			ttlKey2 = PixelScene.renderTextBlock(Messages.get(WndKeyBindings.this, "ttl_key2"), 6);
			ttlKey2.align(RenderedTextBlock.CENTER_ALIGN);
			add(ttlKey2);

			ttlSep3 = new ColorBlock(1, BTN_HEIGHT, 0xFF222222);
			add(ttlSep3);

			ttlKey3 = PixelScene.renderTextBlock(Messages.get(WndKeyBindings.this, "ttl_key3"), 6);
			ttlKey3.align(RenderedTextBlock.CENTER_ALIGN);
			add(ttlKey3);

			ttlSep4 = new ColorBlock(1, 1, 0xFF222222);
			add(ttlSep4);
		}

		@Override
		protected void layout() {
			//본문 행은 양쪽으로 BODY_PAD만큼 들어가 있음(WndScaffold.bodyContent)
			//헤더는 그렇지 않아서 열을 같은 inset 범위 기준으로 계산해야 아래 행의 키 이름 열과 맞음
			float innerX = x + BODY_PAD;
			float innerW = width - 2*BODY_PAD;
			float col1 = innerW/5f, col2 = 5*innerW/10f, col3 = 7*innerW/10f, col4 = 9*innerW/10f;

			ttlAction.setPos( innerX + col1 - ttlAction.width()/2, y + (BTN_HEIGHT - ttlAction.height())/2);

			ttlSep1.size(1, BTN_HEIGHT);
			ttlSep1.x = innerX + 0.4f*innerW - 1;
			ttlSep1.y = y;

			ttlKey1.maxWidth((int)(innerW/5));
			ttlKey1.setPos(innerX + col2 - ttlKey1.width()/2, y + (BTN_HEIGHT - ttlKey1.height())/2);

			ttlSep2.size(1, BTN_HEIGHT);
			ttlSep2.x = innerX + 0.6f*innerW - 1;
			ttlSep2.y = y;

			ttlKey2.maxWidth((int)(innerW/5));
			ttlKey2.setPos(innerX + col3 - ttlKey2.width()/2, y + (BTN_HEIGHT - ttlKey2.height())/2);

			ttlSep3.size(1, BTN_HEIGHT);
			ttlSep3.x = innerX + 0.8f*innerW - 1;
			ttlSep3.y = y;

			ttlKey3.maxWidth((int)(innerW/5));
			ttlKey3.setPos(innerX + col4 - ttlKey3.width()/2, y + (BTN_HEIGHT - ttlKey3.height())/2);

			ttlSep4.size(width, 1);
			ttlSep4.x = x;
			ttlSep4.y = y + BTN_HEIGHT;

			height = BTN_HEIGHT + 1;
		}
	}

	private class BindingItem extends Component {

		private static final int MIN_HEIGHT = 13;
		private static final int VPAD = 2;

		private static final int CHANGED = TITLE_COLOR;
		private static final int DEFAULT = 0xFFFFFF;
		private static final int UNBOUND = 0x888888;
		private static final int UNBOUND_CHANGED = 0x888822;

		private GameAction gameAction;
		private int key1;
		private int key2;
		private int key3;

		private int origKey1;
		private int origKey2;
		private int origKey3;

		private RenderedTextBlock actionName;
		private RenderedTextBlock key1Name;
		private RenderedTextBlock key2Name;
		private RenderedTextBlock key3Name;

		private String key1Raw, key2Raw, key3Raw;

		private ColorBlock sep1;
		private ColorBlock sep2;
		private ColorBlock sep3;
		private ColorBlock sep4;

		public BindingItem( GameAction action ){
			gameAction = action;

			actionName = PixelScene.renderTextBlock(Messages.get(WndKeyBindings.class, action.name()), 6 );
			actionName.setHightlighting(false);
			add(actionName);

			ArrayList<Integer> keys;
			if (controller){
				keys = KeyBindings.getControllerKeysForAction(action);
			} else {
				keys = KeyBindings.getKeyboardKeysForAction(action);
			}
			origKey1 = key1 = keys.isEmpty() ? 0 : keys.remove(0);
			origKey2 = key2 = keys.isEmpty() ? 0 : keys.remove(0);
			origKey3 = key3 = keys.isEmpty() ? 0 : keys.remove(0);

			key1Raw = KeyBindings.getKeyName(key1);
			key1Name = PixelScene.renderTextBlock( key1Raw, 6 );
			if (key1 == 0) key1Name.hardlight(UNBOUND);
			add(key1Name);

			key2Raw = KeyBindings.getKeyName(key2);
			key2Name = PixelScene.renderTextBlock( key2Raw, 6 );
			if (key2 == 0) key2Name.hardlight(UNBOUND);
			add(key2Name);

			key3Raw = KeyBindings.getKeyName(key3);
			key3Name = PixelScene.renderTextBlock( key3Raw, 6 );
			if (key3 == 0) key3Name.hardlight(UNBOUND);
			add(key3Name);

			sep1 = new ColorBlock(1, 1, 0xFF222222);
			add(sep1);

			sep2 = new ColorBlock(1, 1, 0xFF222222);
			add(sep2);

			sep3 = new ColorBlock(1, 1, 0xFF222222);
			add(sep3);

			sep4 = new ColorBlock(1, 1, 0xFF222222);
			add(sep4);
		}

		private void showChangedBindings(){
			int first = 0;
			int second = 0;
			int third = 0;
			for (int k : changedBindings.keySet()){
				if (changedBindings.get(k) == gameAction){
					if (first == 0)         first = k;
					else if (second == 0)   second = k;
					else                    third = k;
				}
			}
			updateBindings(first, second, third);
		}

		public void updateBindings(int first, int second, int third){
			if (second == 0 && third != 0){
				second = third;
				third = 0;
			}
			if (first == 0 && second != 0){
				first = second;
				second = 0;
			}

			key1 = first;
			key2 = second;
			key3 = third;

			key1Raw = KeyBindings.getKeyName(key1);
			if (key1 != origKey1) key1Name.hardlight( key1 == 0 ? UNBOUND_CHANGED : CHANGED);
			else                  key1Name.hardlight( key1 == 0 ? UNBOUND : DEFAULT);

			key2Raw = KeyBindings.getKeyName(key2);
			if (key2 != origKey2) key2Name.hardlight( key2 == 0 ? UNBOUND_CHANGED : CHANGED);
			else                  key2Name.hardlight( key2 == 0 ? UNBOUND : DEFAULT);

			key3Raw = KeyBindings.getKeyName(key3);
			if (key3 != origKey3) key3Name.hardlight( key3 == 0 ? UNBOUND_CHANGED : CHANGED);
			else                  key3Name.hardlight( key3 == 0 ? UNBOUND : DEFAULT);

			layout();
		}

		//RenderedTextBlock은 라틴 텍스트를 공백에서만 줄바꿈함(CJK는 이미 글자마다 줄바꿈)
		//그래도 열에 혼자 안 들어가는 단어 하나는 강제로 쪼개지 않고 한 줄에 그대로 둠
		//예: "Numpad 7"의 "Numpad"는 "7"과 갈라지지만 "Numpad"만으로도 넘침
		//평범하게 시도한 뒤 width()를 다시 확인하면 그 경우까지 잡힘(raw에 공백이 있는지로 짐작하지 않음)
		//평범한 버전이 정말로 안 들어갈 때만 자간 벌린 버전으로 대체함. 글자마다 한 단어라 줄바꿈이 됨
		//짧거나 보통인 키 이름은 건드리지 않음
		private void fitKeyName(RenderedTextBlock txt, String raw, int maxW){
			txt.text(raw, maxW);
			if (txt.width() > maxW && raw.length() > 1){
				StringBuilder sb = new StringBuilder();
				for (int i = 0; i < raw.length(); i++){
					if (i > 0) sb.append(' ');
					sb.append(raw.charAt(i));
				}
				txt.text(sb.toString(), maxW);
			}
		}

		@Override
		protected void layout() {
			super.layout();

			actionName.maxWidth((int) (2*width/5));
			int keyColW = (int) (width/5) - 2;
			fitKeyName(key1Name, key1Raw, keyColW);
			fitKeyName(key2Name, key2Raw, keyColW);
			fitKeyName(key3Name, key3Raw, keyColW);

			float tallest = Math.max(actionName.height(),
					Math.max(key1Name.height(), Math.max(key2Name.height(), key3Name.height())));
			height = Math.max(MIN_HEIGHT, tallest + VPAD);

			actionName.setPos( x, y + (height() - actionName.height())/2);
			key1Name.setPos(x + 2*width()/5 + 1, y + 0.5f + (height() - key1Name.height())/2f);
			key2Name.setPos(x + 3*width()/5 + 1, y + 0.5f + (height() - key2Name.height())/2f);
			key3Name.setPos(x + 4*width()/5 + 1, y + 0.5f + (height() - key3Name.height())/2f);

			sep1.size(width, 1);
			sep1.x = x;
			sep1.y = bottom();

			sep2.size(1, height);
			sep2.x = key1Name.left()-2;
			sep2.y = y;

			sep3.size(1, height);
			sep3.x = key2Name.left()-2;
			sep3.y = y;

			sep4.size(1, height);
			sep4.x = key3Name.left()-2;
			sep4.y = y;
		}

		private boolean onClick( float x, float y ){
			if (inside(x, y)){
				//assigning third key
				if (x >= this.x + 4*width()/5 - 1 && key2 != 0) {
					VanishedDungeon.scene().addToFront( new WndChangeBinding(gameAction, this, 3, key3, key1, key2));

				//assigning second key
				} else if (x >= this.x + 3*width()/5 - 1 && key1 != 0) {
					VanishedDungeon.scene().addToFront( new WndChangeBinding(gameAction, this, 2, key2, key1, key3));

				//assigning first key
				} else if (x >= this.x + 2*width()/5){
					VanishedDungeon.scene().addToFront( new WndChangeBinding(gameAction, this, 1, key1, key2, key3));

				}
				return true;

			} else {
				return false;
			}
		}

	}

	private class WndChangeBinding extends WndScaffold {

		private int curKeyCode;
		private int otherBoundKey1;
		private int otherBoundKey2;
		private int changedKeyCode = -1;

		private BindingItem changedAction;
		private RenderedTextBlock desc;
		private RenderedTextBlock curBind;
		private RenderedTextBlock changedKey;
		private RenderedTextBlock warnErr;

		private RedButton btnUnbind;
		private RedButton btnConfirm;
		private RedButton btnCancel;

		private float bodyWidth;

		public WndChangeBinding(final GameAction action, final BindingItem listItem, final int keyAssigning, int curKeyCode, int otherBoundKey1, int otherBoundKey2 ){
			super();

			this.curKeyCode = curKeyCode;
			this.otherBoundKey1 = otherBoundKey1;
			this.otherBoundKey2 = otherBoundKey2;

			String descKey = "";
			if (keyAssigning == 1) descKey = "desc_first";
			else if (keyAssigning == 2) descKey = "desc_second";
			else if (keyAssigning == 3) descKey = "desc_third";
			desc = PixelScene.renderTextBlock( Messages.get(this, descKey,
						Messages.get(WndKeyBindings.class, action.name()),
						KeyBindings.getKeyName(curKeyCode)), 6 );

			curBind = PixelScene.renderTextBlock(Messages.get(this, "desc_current", KeyBindings.getKeyName(curKeyCode)), 6);

			changedKey = PixelScene.renderTextBlock(6);

			warnErr = PixelScene.renderTextBlock(6);

			btnUnbind = new RedButton(Messages.get(this, "unbind"), 9){
				@Override
				protected void onClick() {
					if (action == GameAction.LEFT_CLICK && listItem.key2 == 0 && listItem.key3 == 0){
						VanishedDungeon.scene().addToFront(cantUnbindWindow());
					} else {
						onSignal(new KeyEvent(0, true));
					}
				}
			};

			btnConfirm = new RedButton(Messages.get(this, "confirm"), 9){
				@Override
				protected void onClick() {
					if (changedKeyCode != -1){

						changedBindings.remove(changedKeyCode);
						changedBindings.remove(listItem.key1);
						changedBindings.remove(listItem.key2);
						changedBindings.remove(listItem.key3);

						if (keyAssigning == 1){
							if (changedKeyCode != 0) changedBindings.put(changedKeyCode, action);
							if (listItem.key2 != 0) changedBindings.put(listItem.key2, action);
							if (listItem.key3 != 0) changedBindings.put(listItem.key3, action);
							listItem.updateBindings(changedKeyCode, listItem.key2, listItem.key3);
						} else if (keyAssigning == 2) {
							if (listItem.key1 != 0) changedBindings.put(listItem.key1, action);
							if (changedKeyCode != 0) changedBindings.put(changedKeyCode, action);
							if (listItem.key3 != 0) changedBindings.put(listItem.key3, action);
							listItem.updateBindings(listItem.key1, changedKeyCode, listItem.key3);
						} else {
							if (listItem.key1 != 0) changedBindings.put(listItem.key1, action);
							if (listItem.key2 != 0) changedBindings.put(listItem.key2, action);
							if (changedKeyCode != 0) changedBindings.put(changedKeyCode, action);
							listItem.updateBindings(listItem.key1, listItem.key2, changedKeyCode);
						}

						if (changedAction != null){
							if (changedAction.key1 == changedKeyCode){
								changedAction.updateBindings(0, changedAction.key2, changedAction.key3);
							} else if (changedAction.key2 == changedKeyCode){
								changedAction.updateBindings(changedAction.key1, 0, changedAction.key3);
							} else if (changedAction.key3 == changedKeyCode){
								changedAction.updateBindings(changedAction.key1, changedAction.key2, 0);
							}
						}
					}

					hide();
				}
			};
			btnConfirm.enable(false);

			btnCancel = new RedButton(Messages.get(this, "cancel"), 9){
				@Override
				protected void onClick() {
					hide();
				}
			};

			footer( new ButtonColumn( BTN_HEIGHT, 1, btnUnbind, new ButtonRow( BTN_HEIGHT, 1, btnConfirm, btnCancel ) ), 2*BTN_HEIGHT + 1 );

			layoutWindow();

			KeyBindings.bindingKey = true;

		}

		@Override
		protected int fixedWidth() {
			return WIDTH;
		}

		@Override
		protected float layoutBody( int width ) {
			bodyWidth = width;

			desc.maxWidth(width);
			desc.setPos(0, 0);
			addToBody(desc);

			curBind.maxWidth(width);
			curBind.setPos((width - curBind.width())/2, desc.bottom()+6);
			addToBody(curBind);

			changedKey.maxWidth(width);
			changedKey.setPos(0, curBind.bottom()+2);
			addToBody(changedKey);

			warnErr.maxWidth(width);
			warnErr.setPos(0, changedKey.bottom() + 10);
			addToBody(warnErr);

			return warnErr.bottom();
		}

		@Override
		public boolean onSignal(KeyEvent event) {
			//ignore left clicks if we are pressing a button
			if (KeyBindings.getActionForKey(event) == GameAction.LEFT_CLICK){
				PointF hoverPos = camera().screenToCamera((int)PointerEvent.currentHoverPos().x, (int)PointerEvent.currentHoverPos().y);
				if (btnUnbind.inside(hoverPos.x, hoverPos.y)) return true;
				if (btnConfirm.inside(hoverPos.x, hoverPos.y)) return true;
				if (btnCancel.inside(hoverPos.x, hoverPos.y)) return true;
			}

			//ignore controller buttons on key bindings, and vice-versa
			if (controller && !ControllerHandler.icControllerKey(event.code)){
				return true;
			} else if (!controller && !KeyEvent.isKeyboardKey(event.code)){
				return true;
			}

			if (event.pressed){
				changedKey.text(Messages.get(this, "changed_bind", KeyBindings.getKeyName(event.code)));
				changedKey.setPos((bodyWidth - changedKey.width())/2, changedKey.top());

				changedKeyCode = event.code;
				changedAction = null;

				if (event.code != 0 && (event.code == curKeyCode || event.code == otherBoundKey1 || event.code == otherBoundKey2)){
					warnErr.text(Messages.get(this, "error"));
					warnErr.hardlight(CharSprite.NEGATIVE);
					btnConfirm.enable(false);

				} else if (event.code != 0 && changedBindings.get(changedKeyCode) != null){
					for (BindingItem i : listItems) {
						if (i.gameAction == changedBindings.get(changedKeyCode)) {
							changedAction = i;
							break;
						}
					}
					warnErr.text(Messages.get(this, "warning", Messages.get(WndKeyBindings.class, changedBindings.get(changedKeyCode).name() )));
					warnErr.hardlight(CharSprite.WARNING);
					btnConfirm.enable(true);

				} else {
					warnErr.text(" ");
					btnConfirm.enable(true);
				}
			}

			return true;
		}

		@Override
		public void destroy() {
			super.destroy();
			KeyBindings.bindingKey = false;
		}

	}

	public static Window cantUnbindWindow() {
		return new WndTitledMessage( Icons.get( controller ? Icons.CONTROLLER : Icons.KEYBOARD ),
				Messages.get( WndChangeBinding.class, "cant_unbind_title" ), Messages.get( WndChangeBinding.class, "cant_unbind" ) );
	}
}

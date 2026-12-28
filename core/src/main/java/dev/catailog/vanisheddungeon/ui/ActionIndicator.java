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

import com.watabou.noosa.Image;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;

public class ActionIndicator extends Tag {

	Visual primaryVis;
	Visual secondVis;

	public static Action action;
	public static ActionIndicator instance;

	//대상을 고르는 동작을 누른 뒤 자동으로 겨눈 채 다시 누르기를 기다리는지. 퀵슬롯과 같은 방식이다
	private static Item aiming = null;
	private Image crossB, crossM;

	public ActionIndicator() {
		super( 0 );

		aiming = null;
		crossB = Icons.TARGET.get();
		crossB.visible = false;
		add( crossB );
		crossM = Icons.TARGET.get();

		instance = this;

		setSize( SIZE, SIZE );
		visible = false;
	}
	
	@Override
	public GameAction keyAction() {
		return VDAction.TAG_ACTION;
	}
	
	@Override
	public void destroy() {
		super.destroy();
		instance = null;
	}
	
	@Override
	protected synchronized void layout() {
		super.layout();
		
		if (primaryVis != null){
			if (!flipped)   primaryVis.x = x + (SIZE - primaryVis.width()) / 2f + 1;
			else            primaryVis.x = x + width - (SIZE + primaryVis.width()) / 2f - 1;
			primaryVis.y = y + (height - primaryVis.height()) / 2f;
			PixelScene.align(primaryVis);
			crossB.point( primaryVis.center( crossB ) );
			PixelScene.align( crossB );
			//"100/100"처럼 단추보다 긴 글은 화면 끝에서 잘리므로 단추 안에 들어가게 줄인다
			if (secondVis instanceof BitmapText && secondVis.width() > width - 2){
				float room = width - 2;
				secondVis.scale.set( secondVis.width() * 0.8f <= room ? 0.8f : 0.5f );
			}
			if (secondVis != null && action != null && action.secondaryAtTopLeft()){
				secondVis.x = Math.max( x + 1, Math.min( primaryVis.x, x + width - 1 - secondVis.width() ) );
				secondVis.y = primaryVis.y;
				PixelScene.align(secondVis);
			} else if (secondVis != null){
				if (secondVis.width() > 16) secondVis.x = primaryVis.center().x - secondVis.width()/2f;
				else                        secondVis.x = primaryVis.center().x + 8 - secondVis.width();
				if (secondVis instanceof BitmapText){
					//need a special case here for text unfortunately
					secondVis.y = primaryVis.center().y + 8 - ((BitmapText) secondVis).baseLine();
				} else {
					secondVis.y = primaryVis.center().y + 8 - secondVis.height();
				}
				secondVis.x = Math.max( x + 1, Math.min( secondVis.x, x + width - 1 - secondVis.width() ) );
				PixelScene.align(secondVis);
			}
		}
	}
	
	private boolean needsRefresh = false;
	
	@Override
	public void update() {
		super.update();
		if (aiming != null && QuickSlotButton.lastTarget != null && QuickSlotButton.lastTarget.sprite != null) {
			crossM.point( QuickSlotButton.lastTarget.sprite.center( crossM ) );
			crossM.visible = !TrajectoryPreview.picked();
		}

		synchronized (ActionIndicator.class) {
			if (!visible && action != null) {
				visible = true;
				needsRefresh = true;
				flash();
			} else {
				visible = action != null;
			}
			if (action != null && action.secondaryStale()) needsRefresh = true;

			if (needsRefresh) {
				if (primaryVis != null) {
					primaryVis.destroy();
					primaryVis.killAndErase();
					primaryVis = null;
				}
				if (secondVis != null) {
					secondVis.destroy();
					secondVis.killAndErase();
					secondVis = null;
				}
				if (action != null) {
					primaryVis = action.primaryVisual();
					add(primaryVis);

					secondVis = action.secondaryVisual();
					if (secondVis != null) {
						add(secondVis);
					}
					bringToFront( crossB );

					int color = action.indicatorColor();
					bg.visible = color != Action.NO_BACKGROUND;
					if (bg.visible) setColor(color);
				}

				layout();
				needsRefresh = false;
			}

			if (!Dungeon.hero.ready) {
				if (primaryVis != null) primaryVis.alpha(0.5f);
				if (secondVis != null) secondVis.alpha(0.5f);
			} else if (action != null && action.dimmed()) {
				if (primaryVis != null) primaryVis.alpha(0.3f);
				if (secondVis != null) secondVis.alpha(0.3f);
			} else {
				if (primaryVis != null) primaryVis.alpha(1f);
				if (secondVis != null) secondVis.alpha(1f);
			}
		}

	}

	@Override
	protected void onClick() {
		super.onClick();
		if (action == null || !Dungeon.hero.ready) return;
		if (aiming != null) {
			TrajectoryPreview.fireAgain( QuickSlotButton.aimCell( aiming ) );
			return;
		}
		Item aimed = action.aimItem();
		if (aimed != null && GameScene.cancel()) return;
		action.doAction();
		if (aimed != null && GameScene.awaitingCell()) startAiming( aimed );
	}

	private void startAiming( Item item ) {
		if (!QuickSlotButton.targetInSight()) return;
		aiming = item;
		CharSprite sprite = QuickSlotButton.lastTarget.sprite;
		if (sprite.parent != null) {
			sprite.parent.addToFront( crossM );
			crossM.point( sprite.center( crossM ) );
		}
		bringToFront( crossB );
		crossB.visible = true;
		TrajectoryPreview.aim( QuickSlotButton.aimCell( item ) );
	}

	public static boolean aiming() {
		return aiming != null;
	}

	static void stopAiming() {
		if (aiming == null) return;
		aiming = null;
		if (instance == null) return;
		instance.crossB.visible = false;
		instance.crossM.remove();
	}

	@Override
	protected String hoverText() {
		String text = (action == null ? null : action.actionName());
		if (text != null){
			return Messages.titleCase(text);
		} else {
			return null;
		}
	}

	public static void setAction(Action action){
		synchronized (ActionIndicator.class) {
			ActionIndicator.action = action;
			refresh();
		}
	}

	public static void clearAction(){
		clearAction(null);
	}

	public static void clearAction(Action action){
		synchronized (ActionIndicator.class) {
			if (action == null || ActionIndicator.action == action) {
				ActionIndicator.action = null;
			}
		}
	}

	public static void refresh(){
		synchronized (ActionIndicator.class) {
			if (instance != null) {
				instance.needsRefresh = true;
			}
		}
	}

	public interface Action {

		String actionName();

		default int actionIcon(){
			return HeroIcon.NONE;
		}

		//usually just a static icon, unless overridden
		default Visual primaryVisual(){
			return new HeroIcon(this);
		}

		//a smaller visual on the bottom-right, usually a tiny icon or bitmap text
		default Visual secondaryVisual(){
			return null; //no second visual by default
		}

		//빠른 주문은 남은 대기 턴이나 쓴 횟수를 HUD 버프 숫자처럼 왼쪽 위에 둔다
		default boolean secondaryAtTopLeft(){
			return false;
		}

		//턴을 쓰지 않는 주문은 턴이 지나기 전에 숫자가 바뀌므로 단추가 매 프레임 묻는다
		default boolean secondaryStale(){
			return false;
		}

		//지금 쓸 수 없는 빠른 주문은 퀵슬롯 칸처럼 흐리게 보이고 눌리기는 한다
		default boolean dimmed(){
			return false;
		}

		//indicatorColor가 이 값이면 단추에 배경을 깔지 않고 아이콘만 띄운다
		int NO_BACKGROUND = -1;

		//누르면 대상을 고르는 동작이면 그 대상을 자동으로 겨눌 때 쓸 아이템. 아니면 null
		default Item aimItem(){
			return null;
		}

		int indicatorColor();

		void doAction();

	}

}

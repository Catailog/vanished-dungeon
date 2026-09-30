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

package dev.catailog.vanisheddungeon.debug;

import dev.catailog.vanisheddungeon.SPDAction;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.WndInspectCatalog;
import dev.catailog.vanisheddungeon.windows.WndMessage;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Group;
import com.watabou.utils.Signal;

import java.util.ArrayList;

public class InspectParade extends Group {

	private static int lastCategory = 0;

	private final ArrayList<InspectEntries.Category> categories = InspectEntries.build();

	private int category = lastCategory;
	private int section = 0;
	private int position = 0;

	private Window catalog;
	private Window current;
	private ParadeNav nav;

	private boolean picked = false;
	private int pickedCategory, pickedSection, pickedPosition;

	private final Signal.Listener<KeyEvent> keys = this::onKey;

	public InspectParade(){
		KeyEvent.addKeyListener(keys);
		openCatalog();
	}

	@Override
	public void destroy(){
		KeyEvent.removeKeyListener(keys);
		super.destroy();
	}

	//창도 키를 듣고 가장 새 리스너가 먼저 들으므로,
	//창을 보일 때마다 퍼레이드를 그 앞에 다시 놓음
	private void raiseKeys(){
		KeyEvent.removeKeyListener(keys);
		KeyEvent.addKeyListener(keys);
	}

	private boolean onKey( KeyEvent event ){
		if (!event.pressed || nav == null || nav.parent == null) return false;

		GameAction action = KeyBindings.getActionForKey(event);
		if (action == SPDAction.BACK || action == SPDAction.WAIT){
			//버튼 바가 방문 첫 조사 창보다 새로워서 이 키들을 삼킴. 그래서 퍼레이드가 어떤 창이든
			//닫는 키로 조사 창을 직접 닫음. 그러면 update()가 창이 사라진 걸 보고 카탈로그로 돌아감.
			if (current == null || current.parent == null) return false;
			current.onBackPressed();
			return true;
		}
		if (action == SPDAction.W){
			stepTile(-1);
		} else if (action == SPDAction.E){
			stepTile(1);
		} else if (category().regional && action == SPDAction.N){
			stepDungeon(-1);
		} else if (category().regional && action == SPDAction.S){
			stepDungeon(1);
		} else {
			return false;
		}
		return true;
	}

	@Override
	public void update(){
		super.update();

		if (picked){
			picked = false;
			closeCatalog();
			category = lastCategory = pickedCategory;
			section = pickedSection;
			position = pickedPosition;
			showCurrent(1);
		} else if (catalog != null && catalog.parent == null){
			finish();
		} else if (current != null && current.parent == null){
			current = null;
			openCatalog();
		}
	}

	private InspectEntries.Category category(){
		return categories.get(category);
	}

	private InspectEntries.Section section(){
		return category().sections.get(section);
	}

	private void openCatalog(){
		closeEntry();
		catalog = new WndInspectCatalog(categories, category, (c, s, p) -> {
			pickedCategory = c;
			pickedSection = s;
			pickedPosition = p;
			picked = true;
		});
		show(catalog);
		raiseKeys();
	}

	private void closeCatalog(){
		if (catalog != null){
			Window old = catalog;
			catalog = null;
			if (old.parent != null) old.hide();
		}
	}

	private void closeEntry(){
		if (current != null){
			Window old = current;
			current = null;
			if (old.parent != null) old.hide();
		}
		if (nav != null){
			ParadeNav old = nav;
			nav = null;
			if (old.parent != null) old.hide();
		}
	}

	private void finish(){
		closeEntry();
		closeCatalog();
		killAndErase();
	}

	private void stepTile( int dir ){
		if (category().sections.isEmpty()){
			openCatalog();
			return;
		}
		int total = 0;
		for (InspectEntries.Section s : category().sections) total += s.entries.size();

		for (int tries = 0; tries < total; tries++){
			position += dir;
			if (category().regional){
				int size = section().entries.size();
				position = ((position % size) + size) % size;
			} else if (position >= section().entries.size()){
				section = (section + 1) % category().sections.size();
				position = 0;
			} else if (position < 0){
				section = (section + category().sections.size() - 1) % category().sections.size();
				position = section().entries.size() - 1;
			}
			if (tryShow()) return;
		}
		openCatalog();
	}

	private void stepDungeon( int dir ){
		int count = category().sections.size();
		section = ((section + dir) % count + count) % count;
		tryShow();
	}

	private void showCurrent( int dir ){
		if (!tryShow()) stepTile(dir);
	}

	private boolean tryShow(){
		if (current != null && current.parent != null){
			current.hide();
		}
		current = null;

		try {
			Window w;
			if (position < section().entries.size()){
				w = section().entries.get(position).window.get();
			} else {
				w = new WndMessage(Messages.get(this, "missing", section().header));
			}
			show(w);
			current = w;
		} catch (Throwable t){
			t.printStackTrace();
			current = null;
			return false;
		}
		showNav();
		return true;
	}

	private void showNav(){
		if (nav == null || nav.parent == null){
			if (category().regional){
				nav = new ParadeNav(true,
						new String[]{Messages.get(this, "prev_tile"), Messages.get(this, "next_tile"), Messages.get(this, "close"),
								Messages.get(this, "prev_dungeon"), Messages.get(this, "next_dungeon")},
						new Runnable[]{() -> stepTile(-1), () -> stepTile(1), this::openCatalog,
								() -> stepDungeon(-1), () -> stepDungeon(1)},
						3, 40);
			} else {
				nav = new ParadeNav(true,
						new String[]{Messages.get(this, "prev"), Messages.get(this, "next"), Messages.get(this, "close")},
						new Runnable[]{() -> stepTile(-1), () -> stepTile(1), this::openCatalog},
						3, 40);
			}
			ShatteredPixelDungeon.scene().add(nav);
		}
		nav.setTitle(section().header);
		WndInspectCatalog.rememberGroup(category, section().group);
		nav.toFront();
		raiseKeys();
	}

	private static void show( Window w ){
		if (ShatteredPixelDungeon.scene() instanceof GameScene){
			GameScene.show(w);
		} else {
			ShatteredPixelDungeon.scene().addToFront(w);
		}
	}
}

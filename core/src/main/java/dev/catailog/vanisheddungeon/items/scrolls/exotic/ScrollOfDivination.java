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

package dev.catailog.vanisheddungeon.items.scrolls.exotic;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.effects.Identification;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.CustomNoteButton;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.ButtonRow;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import dev.catailog.vanisheddungeon.windows.WndScaffold;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;

public class ScrollOfDivination extends ExoticScroll {

	public static final int IDENTIFY_COUNT = 4;

	{
		icon = ItemSpriteSheet.Icons.SCROLL_DIVINATE;
	}

	public static ArrayList<Item> unknownTypes(){
		ArrayList<Item> result = new ArrayList<>();
		for (Class<? extends Potion> cls : Potion.getUnknown()) result.add(Reflection.newInstance(cls));
		for (Class<? extends Scroll> cls : Scroll.getUnknown()) result.add(Reflection.newInstance(cls));
		for (Class<? extends Ring> cls : Ring.getUnknown()) result.add(Reflection.newInstance(cls));
		Collections.sort(result, CustomNoteButton.itemVisualcomparator);
		return result;
	}

	@Override
	public void doRead() {

		detach(curUser.belongings.backpack);
		curUser.sprite.parent.add( new Identification( curUser.sprite.center().offset( 0, -16 ) ) );
		
		Sample.INSTANCE.play( Assets.Sounds.READ );
		
		ArrayList<Class<? extends Potion>> potions = new ArrayList<>(Potion.getUnknown());
		ArrayList<Class<? extends Scroll>> scrolls = new ArrayList<>(Scroll.getUnknown());
		ArrayList<Class<? extends Ring>> rings = new ArrayList<>(Ring.getUnknown());
		
		int total = potions.size() + scrolls.size() + rings.size();
		
		ArrayList<Item> IDed = new ArrayList<>();
		int left = IDENTIFY_COUNT;
		
		float[] baseProbs = new float[]{3, 3, 3};
		float[] probs = baseProbs.clone();
		
		while (left > 0 && total > 0) {
			switch (Random.chances(probs)) {
				default:
					probs = baseProbs.clone();
					continue;
				case 0:
					if (potions.isEmpty()) {
						probs[0] = 0;
						continue;
					}
					probs[0]--;
					Potion p = Reflection.newInstance(Random.element(potions));
					p.identify();
					IDed.add(p);
					potions.remove(p.getClass());
					break;
				case 1:
					if (scrolls.isEmpty()) {
						probs[1] = 0;
						continue;
					}
					probs[1]--;
					Scroll s = Reflection.newInstance(Random.element(scrolls));
					s.identify();
					IDed.add(s);
					scrolls.remove(s.getClass());
					break;
				case 2:
					if (rings.isEmpty()) {
						probs[2] = 0;
						continue;
					}
					probs[2]--;
					Ring r = Reflection.newInstance(Random.element(rings));
					r.setKnown();
					IDed.add(r);
					rings.remove(r.getClass());
					break;
			}
			left --;
			total --;
		}

		if (left == IDENTIFY_COUNT){
			GLog.w( Messages.get(this, "nothing_left") );
		} else {
			GameScene.show(new WndDivination(IDed));
		}

		readAnimation();
		identify();
	}
	
	public static class WndDivination extends WndScaffold {

		private static ArrayList<Item> IDed;
		private IconTitle[] rows;

		//PixelScene.restoreWindows에서 씀
		public WndDivination(){
			this(IDed);
		}

		private WndDivination(ArrayList<Item> IDed ){
			super();
			WndDivination.IDed = IDed;

			header( new IconTitle(new ItemSprite(new ScrollOfDivination()),
					Messages.titleCase(Messages.get(ScrollOfDivination.class, "name"))) );
			textBody( Messages.get(this, "desc") );

			layoutWindow();
		}

		@Override
		protected int fixedWidth() {
			return WIDTH_MIN;
		}

		@Override
		protected float layoutBody( int width ) {
			float pos = super.layoutBody(width);

			if (rows == null) {
				rows = new IconTitle[IDed.size()];
				int i = 0;
				for (Item item : IDed){
					IconTitle row = new IconTitle(item);
					addToBody(row);
					rows[i++] = row;
				}
			}

			pos += 10;
			for (IconTitle row : rows){
				row.setRect(0, pos, width, 0);
				pos = row.bottom() + 2;
			}

			return pos;
		}

	}

	public static class WndCraftWarning extends WndTitledMessage {

		private final ArrayList<Item> unknown;
		private ItemButton[] buttons;

		public WndCraftWarning( ArrayList<Item> unknown, Runnable onCraft ){
			super(new IconTitle(new ItemSprite(new ScrollOfDivination()),
							Messages.titleCase(Messages.get(ScrollOfDivination.class, "name"))),
					unknown.isEmpty()
							? Messages.get(WndCraftWarning.class, "none_left")
							: Messages.get(WndCraftWarning.class, "few_left", unknown.size()),
					false);
			this.unknown = unknown;

			RedButton btnCraft = new RedButton(Messages.get(WndCraftWarning.class, "craft")){
				@Override
				protected void onClick() {
					hide();
					onCraft.run();
				}
			};
			RedButton btnCancel = new RedButton(Messages.get(WndCraftWarning.class, "cancel")){
				@Override
				protected void onClick() {
					hide();
				}
			};
			footer(new ButtonRow(16, 2, btnCraft, btnCancel), 16);

			layoutWindow();
		}

		@Override
		protected float layoutBody( int width ) {
			float pos = super.layoutBody(width);
			if (unknown.isEmpty()) return pos;

			if (buttons == null) {
				buttons = new ItemButton[unknown.size()];
				int i = 0;
				for (Item item : unknown){
					ItemButton btn = new ItemButton(){
						@Override
						protected void onClick() {
							VanishedDungeon.scene().addToFront(new WndInfoItem(item));
						}
					};
					btn.item(item);
					addToBody(btn);
					buttons[i++] = btn;
				}
			}

			return ItemButton.layoutGrid(buttons, width, pos + 4);
		}
	}
}

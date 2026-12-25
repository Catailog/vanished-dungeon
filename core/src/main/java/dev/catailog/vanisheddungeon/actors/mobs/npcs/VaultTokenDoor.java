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

package dev.catailog.vanisheddungeon.actors.mobs.npcs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.quest.DwarfToken;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMagicMapping;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.VaultTokenDoorSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class VaultTokenDoor extends NPC {

	{
		spriteClass = VaultTokenDoorSprite.class;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.OBJECT);
		properties.add( Property.UNAFFECTED );
	}

	@Override
	protected void throwItems() {
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null) {
			Dungeon.level.drop( heap.pickUp(), pos+Dungeon.level.width() ).sprite.drop( pos );
		}
	}

	@Override
	public boolean interact(Char c) {
		if (c instanceof Hero){
			Hero h = (Hero) c;

			Item tokens = h.belongings.getItem(DwarfToken.class);

			String descText = description();
			if (tokens == null){
				descText += "\n\n" + Messages.get(this, "no_tokens");
			} else if (tokens.quantity() < 10){
				descText += "\n\n" + Messages.get(this, "too_few_tokens");
			} else {
				descText += "\n\n" + Messages.get(this, "enough_tokens");
			}

			String finalDescText = descText;

			VanishedDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (tokens != null && tokens.quantity() >= 10) {
						GameScene.show(new WndOptions(sprite(),
								Messages.titleCase(name()),
								finalDescText,
								Messages.get(VaultTokenDoor.class, "open"),
								Messages.get(VaultTokenDoor.class, "not_yet")) {
							@Override
							protected void onSelect(int index) {
								super.onSelect(index);
								if (index == 0){
									c.sprite.operate(pos);
									Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
									Sample.INSTANCE.playDelayed(Assets.Sounds.UNLOCK, 0.25f);
									GLog.p(GLog.ITEM | GLog.DUNGEON, Messages.get(VaultTokenDoor.class, "unlocked"));
									VaultTokenDoor.this.destroy();
									Level.set(pos, Terrain.DOOR);
									GameScene.updateMap(pos);
									ScrollOfMagicMapping.discover(pos);
									sprite.killAndErase();
									tokens.detachAll(h.belongings.backpack);
								}
							}
						});
					} else {
						GameScene.show(new WndTitledMessage(sprite(),
								Messages.titleCase(name()),
								finalDescText));
					}
				}

			});
		}

		return false;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}
}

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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Ghost;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.FetidRatSprite;
import dev.catailog.vanisheddungeon.sprites.GnollTricksterSprite;
import dev.catailog.vanisheddungeon.sprites.GreatCrabSprite;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Image;

public class WndSadGhost extends WndScaffold {

	private static final int BTN_SIZE	= 32;
	private static final int BTN_GAP	= 5;

	Ghost ghost;

	public WndSadGhost( final Ghost ghost, final int type ) {

		super();

		this.ghost = ghost;

		Image icon;
		String title, body;
		switch (type){
			case 1:default:
				icon = new FetidRatSprite();
				title = Messages.get(this, "rat_title");
				body = Messages.get(this, "rat")+"\n\n"+Messages.get(this, "give_item");
				break;
			case 2:
				icon = new GnollTricksterSprite();
				title = Messages.get(this, "gnoll_title");
				body = Messages.get(this, "gnoll")+"\n\n"+Messages.get(this, "give_item");
				break;
			case 3:
				icon = new GreatCrabSprite();
				title = Messages.get(this, "crab_title");
				body = Messages.get(this, "crab")+"\n\n"+Messages.get(this, "give_item");
				break;

		}

		header( new IconTitle( icon, title ) );
		textBody( body );

		ItemButton btnWeapon = new ItemButton(){
			@Override
			protected void onClick() {
				GameScene.show(new RewardWindow(item()));
			}
		};
		btnWeapon.item( Ghost.Quest.weapon );

		ItemButton btnArmor = new ItemButton(){
			@Override
			protected void onClick() {
				GameScene.show(new RewardWindow(item()));
			}
		};
		btnArmor.item( Ghost.Quest.armor );

		footer( new CenteredRow( BTN_SIZE, BTN_GAP, btnWeapon, btnArmor ), BTN_SIZE );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}
	
	private void selectReward( Item reward ) {
		
		hide();
		
		if (reward == null) return;

		if (reward instanceof Weapon && Ghost.Quest.enchant != null){
			((Weapon) reward).enchant(Ghost.Quest.enchant);
		} else if (reward instanceof Armor && Ghost.Quest.glyph != null){
			((Armor) reward).inscribe(Ghost.Quest.glyph);
		}
		
		reward.identify(false);
		if (reward.doPickUp( Dungeon.hero )) {
			GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", reward.name())) );
		} else {
			Dungeon.level.drop( reward, ghost.pos ).sprite.drop();
		}
		
		ghost.yell( Messages.get(this, "farewell") );
		ghost.die( null );
		
		Ghost.Quest.complete();
	}

	private class RewardWindow extends WndInfoItem {

		public RewardWindow( Item item ) {
			super(item, false);
			confirmCancelFooter( () -> WndSadGhost.this.selectReward( item ) );
			layoutWindow();
		}
	}
}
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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.RaiderTalents;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.PirateSailor;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ClassArmor;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.sprites.PirateSailorSprite;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.audio.Sample;

//선원마다 이름 아래에 무기와 갑옷 칸이 나란히 있다. 누르면 줄 것을 고른다
public class WndPirateCrew extends Window {

	private static final int WIDTH = 120;
	private static final int COLUMNS = 3;
	private static final int GAP = 2;
	private static final int SLOT = 17;

	private final Hero hero = Dungeon.hero;

	public WndPirateCrew() {
		IconTitle title = new IconTitle( new PirateSailorSprite(), Messages.get( this, "title" ) );
		title.setRect( 0, 0, WIDTH, 0 );
		add( title );

		RenderedTextBlock info = PixelScene.renderTextBlock( Messages.get( this, "info" ), 6 );
		info.maxWidth( WIDTH );
		info.setPos( 0, title.bottom() + GAP );
		add( info );

		int crew = RaiderTalents.crewSize( hero );
		int pair = 2 * SLOT + 1;
		float between = (WIDTH - COLUMNS * pair) / (COLUMNS - 1f);
		float top = info.bottom() + 2 * GAP;
		float bottom = top;
		for (int i = 0; i < crew; i++) {
			if (i % COLUMNS == 0 && i > 0) top = bottom + 2 * GAP;
			float left = i % COLUMNS * (pair + between);
			RenderedTextBlock name = PixelScene.renderTextBlock( Messages.get( PirateSailor.class, "numbered", i + 1 ), 6 );
			name.setPos( left + (pair - name.width()) / 2f, top );
			PixelScene.align( name );
			add( name );
			slot( i, false, left, name.bottom() + GAP );
			slot( i, true, left + SLOT + 1, name.bottom() + GAP );
			bottom = name.bottom() + GAP + SLOT;
		}
		resize( WIDTH, (int) Math.ceil( bottom ) );
	}

	private void slot( int sailor, boolean armor, float x, float y ) {
		RaiderTalents.CrewGear gear = RaiderTalents.CrewGear.of( hero );
		Item held = gear == null ? null : armor ? gear.armor( sailor ) : gear.weapon( sailor );
		ItemButton button = new ItemButton() {
			@Override
			protected void onClick() {
				choose( sailor, armor );
			}

			@Override
			protected boolean onLongClick() {
				if (held == null) return false;
				GameScene.show( new WndInfoItem( held ) );
				return true;
			}
		};
		button.item( held != null ? held : new WndBag.Placeholder( armor ? ItemSpriteSheet.ARMOR_HOLDER : ItemSpriteSheet.WEAPON_HOLDER ) );
		//힘 요구량은 선원에게 뜻이 없음
		button.slot().showExtraInfo( false );
		button.setRect( x, y, SLOT, SLOT );
		add( button );
	}

	public static boolean givable( Hero hero, Item item, boolean armor ) {
		return (armor ? item instanceof Armor && !(item instanceof ClassArmor) : item instanceof MeleeWeapon)
				&& !item.unique && !item.isEquipped( hero );
	}

	private void choose( int sailor, boolean armor ) {
		GameScene.selectItem( new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get( WndPirateCrew.class, armor ? "choose_armor" : "choose_weapon" );
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return givable( hero, item, armor );
			}

			@Override
			public void onSelect( Item item ) {
				if (item != null) confirm( sailor, item );
			}
		} );
	}

	private void confirm( int sailor, Item item ) {
		GameScene.show( new WndOptions( new ItemSprite( item ), Messages.titleCase( item.name() ),
				Messages.get( this, "confirm", sailor + 1 ), Messages.get( this, "yes" ), Messages.get( this, "no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index != 0) return;
				give( hero, sailor, item );
				Sample.INSTANCE.play( Assets.Sounds.EVOKE );
				WndPirateCrew.this.hide();
				GameScene.show( new WndPirateCrew() );
			}
		} );
	}

	public static void give( Hero hero, int sailor, Item item ) {
		Item given = item.detach( hero.belongings.backpack );
		if (given != null) Buff.affect( hero, RaiderTalents.CrewGear.class ).give( sailor, given );
	}
}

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
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.items.KingsCrown;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;

public class WndChooseAbility extends WndScaffold {

	private static final int WIDTH		= WIDTH_MIN;
	private static final float GAP		= 2;

	private final KingsCrown crown;
	private final Armor armor;
	private final Hero hero;

	public WndChooseAbility(final KingsCrown crown, final Armor armor, final Hero hero){
		super();

		this.crown = crown;
		this.armor = armor;
		this.hero = hero;

		//crown can be null if hero is choosing from armor
		header( new IconTitle( new ItemSprite( crown == null ? armor.image() : crown.image(), null ),
				Messages.titleCase( crown == null ? armor.name() : crown.name() ) ) );

		layoutWindow();

		if (crown != null) {
			IconButton random = new IconButton(Icons.SHUFFLE.get()){
				@Override
				protected void onClick() {
					super.onClick();
					GameScene.show(new WndOptions(Icons.SHUFFLE.get(),
							Messages.get(WndChooseAbility.class, "random_title"),
							Messages.get(WndChooseAbility.class, "random_sure"),
							Messages.get(WndChooseAbility.class, "yes"),
							Messages.get(WndChooseAbility.class, "no")){
						@Override
						protected void onSelect(int index) {
							super.onSelect(index);
							if (index == 0){
								WndChooseAbility.this.hide();
								ArmorAbility abil = Random.oneOf(hero.heroClass.armorAbilities());
								crown.upgradeArmor(hero, armor, abil);
								GameScene.show(new WndInfoArmorAbility(hero.heroClass, abil));
							}
						}
					});
				}

				@Override
				public void update() {
					if (Statistics.qualifiedForRandomVictoryBadge){
						icon.tint(1, 1, 1, (float)Math.abs(Math.cos(1.5f*Math.PI* Game.timeTotal)/2f));
					}
					super.update();
				}

				@Override
				protected String hoverText() {
					return Messages.get(WndChooseAbility.class, "random_title");
				}
			};
			random.setRect(width-16, 0, 16, 16);
			add(random);
		}
	}

	@Override
	protected int fixedWidth() {
		return WIDTH;
	}

	@Override
	protected int headerRightInset() {
		return crown != null ? 16 : 0;
	}

	@Override
	protected float layoutBody( int width ) {
		RenderedTextBlock body = PixelScene.renderTextBlock( 6 );
		if (crown != null) {
			body.text(Messages.get(this, "message"), width);
		} else {
			body.text(Messages.get(this, "message_no_crown"), width);
		}
		body.setPos( 0, 0 );
		addToBody( body );

		float pos = body.bottom() + 3*GAP;
		for (ArmorAbility ability : hero.heroClass.armorAbilities()) {

			RedButton abilityButton = new RedButton(ability.shortDesc(), 6){
				@Override
				protected void onClick() {
					GameScene.show(new WndOptions( new HeroIcon( ability ),
							Messages.titleCase(ability.name()),
							Messages.get(WndChooseAbility.this, "are_you_sure"),
							Messages.get(WndChooseAbility.this, "yes"),
							Messages.get(WndChooseAbility.this, "no")){

						@Override
						protected void onSelect(int index) {
							hide();
							if (index == 0 && WndChooseAbility.this.parent != null){
								WndChooseAbility.this.hide();
								if (crown != null) {
									crown.upgradeArmor(hero, armor, ability);
								} else {
									new KingsCrown().upgradeArmor(hero, null, ability);
								}
								Statistics.qualifiedForRandomVictoryBadge = false;
							}
						}
					});
				}
			};
			abilityButton.leftJustify = true;
			abilityButton.multiline = true;
			abilityButton.setSize(width-20, abilityButton.reqHeight()+2);
			abilityButton.setRect(0, pos, width-20, abilityButton.reqHeight()+2);
			addToBody( abilityButton );

			IconButton abilityInfo = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					GameScene.show(new WndInfoArmorAbility(Dungeon.hero.heroClass, ability));
				}
			};
			abilityInfo.setRect(width-20, abilityButton.top() + (abilityButton.height()-20)/2, 20, 20);
			addToBody( abilityInfo );

			pos = abilityButton.bottom() + GAP;
		}

		RedButton cancelButton = new RedButton(Messages.get(this, "cancel")){
			@Override
			protected void onClick() {
				hide();
			}
		};
		cancelButton.setRect(0, pos, width, 18);
		addToBody( cancelButton );
		pos = cancelButton.bottom() + GAP;

		return pos;
	}

}

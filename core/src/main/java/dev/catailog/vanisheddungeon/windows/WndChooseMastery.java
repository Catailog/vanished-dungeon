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

import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.items.Crown;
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

public class WndChooseMastery extends WndScaffold {

	private static final int WIDTH		= 130;
	private static final float GAP		= 2;

	private final Crown crown;
	private final Hero hero;

	public WndChooseMastery(final Crown crown, final Hero hero ) {
		super();

		this.crown = crown;
		this.hero = hero;

		header( new IconTitle( new ItemSprite( crown.image(), null ), crown.name() ) );

		layoutWindow();

		IconButton random = new IconButton(Icons.SHUFFLE.get()){
			@Override
			protected void onClick() {
				super.onClick();
				GameScene.show(new WndOptions(Icons.SHUFFLE.get(),
						Messages.get(WndChooseMastery.class, "random_title"),
						Messages.get(WndChooseMastery.class, "random_sure"),
						Messages.get(WndChooseMastery.class, "yes"),
						Messages.get(WndChooseMastery.class, "no")){
					@Override
					protected void onSelect(int index) {
						super.onSelect(index);
						if (index == 0){
							WndChooseMastery.this.hide();
							HeroMastery way = Random.oneOf(crown.masteries());
							crown.choose(way);
							GameScene.show(new WndInfoMastery(way));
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
				return Messages.get(WndChooseMastery.class, "random_title");
			}
		};
		random.setRect(width-16, 0, 16, 16);
		add(random);
	}

	@Override
	protected int fixedWidth() {
		return WIDTH;
	}

	@Override
	protected int headerRightInset() {
		return 16;
	}

	@Override
	protected float layoutBody( int width ) {
		RenderedTextBlock message = PixelScene.renderTextBlock( 6 );
		message.text( Messages.get(this, "message"), width );
		message.setPos( 0, 0 );
		addToBody( message );

		float pos = message.bottom() + 3*GAP;

		for (HeroMastery way : crown.masteries()){
			RedButton btnWay = new RedButton( way.shortDesc(), 6 ) {
				@Override
				protected void onClick() {
					GameScene.show(new WndOptions(new HeroIcon(way),
							Messages.titleCase(way.title()),
							Messages.get(WndChooseMastery.this, "are_you_sure"),
							Messages.get(WndChooseMastery.this, "yes"),
							Messages.get(WndChooseMastery.this, "no")){
						@Override
						protected void onSelect(int index) {
							hide();
							if (index == 0 && WndChooseMastery.this.parent != null){
								WndChooseMastery.this.hide();
								crown.choose( way );
								Statistics.qualifiedForRandomVictoryBadge = false;
							}
						}
					});
				}
			};
			btnWay.leftJustify = true;
			btnWay.multiline = true;
			btnWay.setSize(width-20, btnWay.reqHeight()+2);
			btnWay.setRect( 0, pos, width-20, btnWay.reqHeight()+2);
			addToBody( btnWay );

			IconButton wayInfo = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					GameScene.show(new WndInfoMastery(way));
				}
			};
			wayInfo.setRect(width-20, btnWay.top() + (btnWay.height()-20)/2, 20, 20);
			addToBody( wayInfo );

			pos = btnWay.bottom() + GAP;
		}

		RedButton btnCancel = new RedButton( Messages.get(this, "cancel") ) {
			@Override
			protected void onClick() {
				hide();
			}
		};
		btnCancel.setRect( 0, pos, width, 18 );
		addToBody( btnCancel );
		pos = btnCancel.bottom();

		return pos;
	}

}

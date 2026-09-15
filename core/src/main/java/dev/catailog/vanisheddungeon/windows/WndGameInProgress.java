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
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.scenes.StartScene;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.ui.ActionIndicator;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.ui.Component;

import java.util.Locale;

public class WndGameInProgress extends WndScaffold {

	private final int slot;
	private final GamesInProgress.Info info;
	private final int gap;

	public WndGameInProgress( final int slot ) {
		super();
		this.slot = slot;
		this.info = GamesInProgress.check( slot );
		this.gap = info.challenges > 0 ? 4 : 6;

		IconTitle title = new IconTitle();
		title.icon( HeroSprite.avatar( info.heroClass, info.armorTier ) );
		title.label( Messages.get( WndGameInProgress.class, "title", info.level, className( info ) ).toUpperCase( Locale.ENGLISH ) );
		title.color( TITLE_COLOR );
		header( title );

		final RedButton cont = new RedButton( Messages.get( WndGameInProgress.class, "continue" ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				GamesInProgress.curSlot = slot;
				Dungeon.hero = null;
				Dungeon.daily = Dungeon.dailyReplay = false;
				ActionIndicator.clearAction();
				InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
				ShatteredPixelDungeon.switchScene( InterlevelScene.class );
			}
		};
		cont.icon( Icons.get( Icons.ENTER ) );

		final RedButton erase = new RedButton( Messages.get( WndGameInProgress.class, "erase" ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				ShatteredPixelDungeon.scene().add( new WndOptions( Icons.get( Icons.WARNING ),
						Messages.get( WndGameInProgress.class, "erase_warn_title" ),
						Messages.get( WndGameInProgress.class, "erase_warn_body" ),
						Messages.get( WndGameInProgress.class, "erase_warn_yes" ),
						Messages.get( WndGameInProgress.class, "erase_warn_no" ) ) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) {
							Dungeon.deleteGame( slot, true );
							ShatteredPixelDungeon.switchNoFade( StartScene.class );
						}
					}
				} );
			}
		};
		erase.icon( Icons.get( Icons.CLOSE ) );

		Component foot = new Component() {
			@Override
			protected void layout() {
				cont.setRect( this.x, this.y, this.width / 2 - 1, 20 );
				erase.setRect( this.x + this.width / 2 + 1, this.y, this.width / 2 - 1, 20 );
				height = 20;
			}
		};
		foot.add( cont );
		foot.add( erase );
		footer( foot );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		Group body = bodyContent();
		float pos = 0;

		if (info.challenges > 0) {
			RedButton btnChallenges = new RedButton( Messages.get( WndGameInProgress.class, "challenges" ) ) {
				@Override
				protected void onClick() {
					Game.scene().add( new WndChallenges( info.challenges, false ) );
				}
			};
			btnChallenges.icon( Icons.get( Icons.CHALLENGE_COLOR ) );
			float btnW = btnChallenges.reqWidth() + 2;
			btnChallenges.setRect( (width - btnW) / 2, pos, btnW, 18 );
			body.add( btnChallenges );
			pos = btnChallenges.bottom() + gap;
		}

		pos += gap;

		int strBonus = info.strBonus;
		if (strBonus > 0)      pos = statSlot( body, width, Messages.get( this, "str" ), info.str + " + " + strBonus, pos );
		else if (strBonus < 0) pos = statSlot( body, width, Messages.get( this, "str" ), info.str + " - " + -strBonus, pos );
		else                   pos = statSlot( body, width, Messages.get( this, "str" ), info.str, pos );

		if (info.shld > 0) pos = statSlot( body, width, Messages.get( this, "health" ), info.hp + "+" + info.shld + "/" + info.ht, pos );
		else               pos = statSlot( body, width, Messages.get( this, "health" ), info.hp + "/" + info.ht, pos );

		pos = statSlot( body, width, Messages.get( this, "exp" ), info.exp + "/" + Hero.maxExp( info.level ), pos );

		pos += gap;
		pos = statSlot( body, width, Messages.get( this, "gold" ), info.goldCollected, pos );
		pos = statSlot( body, width, Messages.get( this, "depth" ), info.maxDepth, pos );

		if (info.daily) {
			pos = statSlot( body, width, Messages.get( this, info.dailyReplay ? "replay_for" : "daily_for" ),
					"_" + info.customSeed + "_", pos );
		} else if (!info.customSeed.isEmpty()) {
			pos = statSlot( body, width, Messages.get( this, "custom_seed" ), "_" + info.customSeed + "_", pos );
		} else {
			pos = statSlot( body, width, Messages.get( this, "dungeon_seed" ), DungeonSeed.convertToCode( info.seed ), pos );
		}

		return pos;
	}

	private float statSlot( Group parent, int width, String label, String value, float pos ) {

		int size = 8;
		RenderedTextBlock txt;
		do {
			txt = PixelScene.renderTextBlock( label, size );
			size--;
		} while (txt.width() >= width * 0.55f);
		txt.setPos( 0, pos + (6 - txt.height()) / 2 );
		PixelScene.align( txt );
		parent.add( txt );

		size = 8;
		do {
			txt = PixelScene.renderTextBlock( value, size );
			size--;
		} while (txt.width() >= width * 0.45f);
		txt.setPos( width * 0.55f, pos + (6 - txt.height()) / 2 );
		PixelScene.align( txt );
		parent.add( txt );

		return pos + gap + txt.height();
	}

	private float statSlot( Group parent, int width, String label, int value, float pos ) {
		return statSlot( parent, width, label, Integer.toString( value ), pos );
	}

	private static String className( GamesInProgress.Info info ) {
		if (info.mastery != null && info.mastery != HeroMastery.NONE) return info.mastery.title();
		return info.subClass != HeroSubClass.NONE ? info.subClass.title() : info.heroClass.title();
	}
}

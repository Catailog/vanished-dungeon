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
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Group;

import java.text.NumberFormat;

public class WndScoreBreakdown extends WndScaffold {

	private static final int WIDTH = 115;
	private static final int GAP   = 4;

	public WndScoreBreakdown() {
		super();
		header( new IconTitle( Icons.get( Icons.INFO ), Messages.get( WndScoreBreakdown.class, "title" ) ) );
		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return WIDTH;
	}

	@Override
	protected float layoutBody( int width ) {
		Group body = bodyContent();
		float pos = 0;

		NumberFormat num = NumberFormat.getInstance( Messages.locale() );
		if (Dungeon.initialVersion > ShatteredPixelDungeon.v1_2_3) {
			pos = statSlot( body, width, Messages.get( this, "progress_title" ),
					num.format( Statistics.progressScore ), pos, Statistics.progressScore >= 50_000 );
			pos = addInfo( body, width, Messages.get( this, "progress_desc" ), pos );
			pos = statSlot( body, width, Messages.get( this, "treasure_title" ),
					num.format( Statistics.treasureScore ), pos, Statistics.treasureScore >= 20_000 );
			pos = addInfo( body, width, Messages.get( this, "treasure_desc" ), pos );
			pos = statSlot( body, width, Messages.get( this, "explore_title" ),
					num.format( Statistics.exploreScore ), pos, Statistics.exploreScore >= 20_000 );
			pos = addInfo( body, width, Messages.get( this, "explore_desc" ), pos );
			pos = statSlot( body, width, Messages.get( this, "bosses_title" ),
					num.format( Statistics.totalBossScore ), pos, Statistics.totalBossScore >= 15_000 );
			pos = addInfo( body, width, Messages.get( this, "bosses_desc" ), pos );
			pos = statSlot( body, width, Messages.get( this, "quests_title" ),
					num.format( Statistics.totalQuestScore ), pos, Statistics.totalQuestScore >= 10_000 );
			pos = addInfo( body, width, Messages.get( this, "quests_desc" ), pos );
		} else {
			pos = statSlot( body, width, Messages.get( this, "progress_title" ),
					num.format( Statistics.progressScore ), pos, Statistics.progressScore >= 78_000 );
			pos = addInfo( body, width, Messages.get( this, "progress_desc" ), pos );
			pos = statSlot( body, width, Messages.get( this, "treasure_title" ),
					num.format( Statistics.treasureScore ), pos, Statistics.treasureScore >= 30_000 );
			pos = addInfo( body, width, Messages.get( this, "treasure_desc_old" ), pos );
		}

		if (Statistics.winMultiplier > 1) {
			pos = statSlot( body, width, Messages.get( this, "win_multiplier" ),
					Messages.decimalFormat( "#.##", Statistics.winMultiplier ) + "x", pos, false );
		}
		if (Statistics.chalMultiplier > 1) {
			pos = statSlot( body, width, Messages.get( this, "challenge_multiplier" ),
					Messages.decimalFormat( "#.##", Statistics.chalMultiplier ) + "x", pos, false );
		}
		pos = statSlot( body, width, Messages.get( this, "total" ), num.format( Statistics.totalScore ), pos, false );

		if (Dungeon.initialVersion <= ShatteredPixelDungeon.v1_2_3) {
			pos = addInfo( body, width, Messages.get( this, "old_score_desc" ), pos );
		}

		return pos;
	}

	private float statSlot( Group parent, int width, String label, String value, float pos, boolean highlight ) {

		RenderedTextBlock txt = PixelScene.renderTextBlock( label, 7 );
		if (highlight) txt.hardlight( TITLE_COLOR );
		txt.setPos( 0, pos );
		parent.add( txt );

		RenderedTextBlock val = PixelScene.renderTextBlock( value, 7 );
		if (highlight) val.hardlight( TITLE_COLOR );
		val.setPos( width * 0.7f, pos );
		PixelScene.align( val );
		parent.add( val );

		return pos + GAP + val.height();
	}

	private float addInfo( Group parent, int width, String info, float pos ) {

		RenderedTextBlock txt = PixelScene.renderTextBlock( info, 5 );
		txt.maxWidth( width );
		txt.hardlight( 0x999999 );
		txt.setPos( 0, pos - 2 );
		parent.add( txt );

		return pos - 2 + GAP + txt.height();
	}
}

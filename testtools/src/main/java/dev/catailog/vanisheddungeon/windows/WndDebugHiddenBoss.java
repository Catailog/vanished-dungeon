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
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Pandora;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.debug.HiddenBossMeeting;
import dev.catailog.vanisheddungeon.levels.PandoraLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.Button;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;

import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.function.IntConsumer;

public class WndDebugHiddenBoss extends WndScaffold {

	private static final int CELL_HEIGHT = 38;
	private static final int PICTURE     = 22;
	private static final int PHASES      = 3;

	private enum Entry {
		IASON( Iason.class, HiddenBossMeeting.Boss.IASON ),
		SMINTHEUS( Smintheus.class, HiddenBossMeeting.Boss.SMINTHEUS ),
		GORGON( GorgonMerchant.class, HiddenBossMeeting.Boss.GORGON ),
		PANGAION_CAVES( Pangaion.class, HiddenBossMeeting.Boss.PANGAION_CAVES ),
		PANGAION_QUARTZ( Pangaion.class, HiddenBossMeeting.Boss.PANGAION_QUARTZ ),
		MOIRAI( Moirai.Clotho.class, HiddenBossMeeting.Boss.MOIRAI ),
		SISYPHUS( Sisyphus.class, HiddenBossMeeting.Boss.SISYPHUS ),
		AION( Aion.class, HiddenBossMeeting.Boss.AION ),
		PANDORA( Pandora.class, PandoraLevel::enter );

		final Class<? extends Mob> mob;
		//정식으로 만나는 자리로 간다. 없으면 고른 페이즈부터 싸우는 층으로 바로 간다
		final HiddenBossMeeting.Boss meeting;
		final IntConsumer fromPhase;

		Entry( Class<? extends Mob> mob, HiddenBossMeeting.Boss meeting ) {
			this.mob = mob;
			this.meeting = meeting;
			this.fromPhase = null;
		}

		Entry( Class<? extends Mob> mob, IntConsumer fromPhase ) {
			this.mob = mob;
			this.meeting = null;
			this.fromPhase = fromPhase;
		}

		String label() {
			return Messages.get( WndDebugHiddenBoss.class, name().toLowerCase() );
		}

		void enter() {
			if (this == AION)         pickLastFloor();
			else if (meeting != null) HiddenBossMeeting.go( meeting );
			else                      pickPhase( this );
		}
	}

	private final ArrayList<Cell> cells = new ArrayList<>();

	public WndDebugHiddenBoss() {
		super();

		header( new TextTitle( Messages.get( WndDebug.class, "hidden_boss" ) ) );

		for (Entry entry : Entry.values()) {
			Cell cell = new Cell( entry );
			cells.add( cell );
			addToBody( cell );
		}

		layoutWindow();
	}

	private static void pickLastFloor() {
		GameScene.show( new WndOptions(
				Entry.AION.label(),
				Messages.get( WndDebugHiddenBoss.class, "aion_floor" ),
				Messages.get( WndDebugHiddenBoss.class, "aion_after_yog" ),
				Messages.get( WndDebugHiddenBoss.class, "aion_after_king" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 1) HiddenBossMeeting.goAionBelowKing();
				else            HiddenBossMeeting.go( HiddenBossMeeting.Boss.AION );
			}
		} );
	}

	private static void pickPhase( Entry entry ) {
		String[] phases = new String[PHASES];
		for (int i = 0; i < PHASES; i++) phases[i] = Messages.get( WndDebugHiddenBoss.class, "phase", i + 1 );
		GameScene.show( new WndOptions( entry.label(), Messages.get( WndDebugHiddenBoss.class, "from" ), phases ) {
			@Override
			protected void onSelect( int index ) {
				WndDebugQuest.releaseLock();
				entry.fromPhase.accept( index + 1 );
			}
		} );
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_MAX : WIDTH_MIN + WIDTH_STEP;
	}

	@Override
	protected float layoutBody( int width ) {
		int columns = PixelScene.landscape() ? 6 : 4;
		float cellWidth = (width - (columns - 1) * GAP) / (float) columns;
		for (int i = 0; i < cells.size(); i++) {
			cells.get( i ).setRect( (i % columns) * (cellWidth + GAP), (i / columns) * (CELL_HEIGHT + GAP), cellWidth, CELL_HEIGHT );
		}
		int rows = (cells.size() + columns - 1) / columns;
		return rows * (CELL_HEIGHT + GAP) - GAP;
	}

	private class Cell extends Button {

		private final Entry entry;
		private final ColorBlock bg;
		private final Image picture;
		private final RenderedTextBlock name;

		Cell( Entry entry ) {
			super();
			this.entry = entry;

			bg = new ColorBlock( 1, 1, 0x9953564D );
			add( bg );

			CharSprite sprite = Reflection.newInstance( entry.mob ).sprite();
			sprite.idle();
			picture = new Image( sprite );
			picture.scale.set( Math.min( 1f, PICTURE / Math.max( picture.width, picture.height ) ) );
			add( picture );

			name = PixelScene.renderTextBlock( entry.label(), 5 );
			name.align( RenderedTextBlock.CENTER_ALIGN );
			add( name );
		}

		@Override
		protected void layout() {
			super.layout();
			//부모 생성자가 내용물을 만들기 전에 한 번 부름
			if (name == null) return;

			bg.x = x;
			bg.y = y;
			bg.size( width, height );

			picture.x = x + (width - picture.width()) / 2f;
			picture.y = y + 1 + (PICTURE - picture.height()) / 2f;
			PixelScene.align( picture );

			name.maxWidth( (int) width - 2 );
			float nameTop = y + 1 + PICTURE;
			name.setPos( x + (width - name.width()) / 2f, nameTop + (y + height - nameTop - name.height()) / 2f );
			PixelScene.align( name );
		}

		@Override
		protected void onPointerDown() {
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			bg.resetColor();
		}

		@Override
		protected void onClick() {
			hide();
			entry.enter();
		}
	}
}

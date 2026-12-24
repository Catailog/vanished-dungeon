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
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.BuffIcon;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollPane;
import dev.catailog.vanisheddungeon.ui.StatusPane;
import dev.catailog.vanisheddungeon.ui.TalentButton;
import dev.catailog.vanisheddungeon.ui.TalentsPane;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndHero extends WndTabbed {
	
	private static final int WIDTH		= WndScaffold.WIDTH_MIN;
	private static final int HEIGHT		= 120;
	
	private StatsTab stats;
	private TalentsTab talents;
	private BuffsTab buffs;
	private WndHeroInfo.SubclassInfoTab subclasses;
	private WndHeroInfo.ArmorAbilityInfoTab abilities;

	public static int lastIdx = 0;
	private static float talentsScrollY = 0;

	public WndHero() {
		
		super();

		//StatsTab은 순수 Group이라(setRect/setSize 대신 initialize()로 통째로 다시 만듦)
		//특성/버프 탭(둘 다 Component)처럼 addTab()을 못 씀. 아래의 수동 add()+IconTab 연결을 그대로 씀
		//탭 순서는 lastIdx와 맞게 stats/talents/buffs/subclasses/abilities로 유지해야 함
		resize( clampWidth(WIDTH), HEIGHT );

		stats = new StatsTab();
		add( stats );
		add( new IconTab( Icons.get(Icons.HERO_STATS) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) {
					lastIdx = 0;
					if (!stats.visible) {
						stats.initialize();
					}
				}
				stats.visible = stats.active = selected;
			}
		} );

		//TalentsPane/ScrollPane은 layout() 중에 부모 체인으로 자기 카메라를 찾음
		//addTab()이 setRect()/setupList()의 layout() 전에 pane을 창에 add()해서 체인을 연결해야 함
		//후에 하면 안 됨
		talents = new TalentsTab();
		addTab( new IconTab( Icons.get(Icons.TALENT) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) lastIdx = 1;
				if (selected) StatusPane.talentBlink = 0;
			}
		}, talents );
		talents.setRect(0, 0, WIDTH, HEIGHT);

		buffs = new BuffsTab();
		addTab( new IconTab( Icons.get(Icons.BUFFS) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) lastIdx = 2;
			}
		}, buffs );
		buffs.setRect(0, closeRow(), WIDTH, HEIGHT - closeRow());
		buffs.setupList();

		subclasses = new WndHeroInfo.SubclassInfoTab( Dungeon.hero.heroClass );
		addTab( new IconTab( Icons.get(Icons.SUBCLASS) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) lastIdx = 3;
			}
		}, subclasses );
		subclasses.setRect(0, 0, WIDTH, height);

		abilities = new WndHeroInfo.ArmorAbilityInfoTab( Dungeon.hero.heroClass );
		addTab( new IconTab( Icons.get(Icons.MASTERY) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) lastIdx = 4;
			}
		}, abilities );
		abilities.setRect(0, 0, WIDTH, height);

		layoutTabs();

		talents.setRect(0, 0, WIDTH, HEIGHT);
		talents.pane.scrollTo(0, talentsScrollY);
		talents.layout();

		select( lastIdx );
	}

	@Override
	public void hide() {
		talentsScrollY = talents.pane.content().camera.scroll.y;
		super.hide();
	}

	@Override
	public boolean onSignal(KeyEvent event) {
		if (event.pressed && KeyBindings.getActionForKey( event ) == VDAction.HERO_INFO) {
			onBackPressed();
			return true;
		} else {
			return super.onSignal(event);
		}
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		talents.layout();
		buffs.layout();
	}

	private class StatsTab extends Group {
		
		private static final int GAP = 6;
		
		private float pos;
		
		public StatsTab() {
			initialize();
		}

		public void initialize(){

			for (Gizmo g : members){
				if (g != null) g.destroy();
			}
			clear();
			
			Hero hero = Dungeon.hero;

			HeroTitle title = HeroTitle.of( hero );
			title.setRect( 0, 0, WIDTH-16-closeInset(), 0 );
			add(title);

			IconButton infoButton = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					if (VanishedDungeon.scene() instanceof GameScene){
						GameScene.show(new WndHeroInfo(hero.heroClass));
					} else {
						VanishedDungeon.scene().addToFront(new WndHeroInfo(hero.heroClass));
					}
				}

				@Override
				protected String hoverText() {
					return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
				}

			};
			infoButton.setRect(title.right(), (title.height() - 16) / 2f, 16, 16);
			add(infoButton);

			pos = title.bottom() + 2*GAP;

			int strBonus = hero.STR() - hero.STR;
			if (strBonus > 0)           statSlot( Messages.get(this, "str"), hero.STR + " + " + strBonus );
			else if (strBonus < 0)      statSlot( Messages.get(this, "str"), hero.STR + " - " + -strBonus );
			else                        statSlot( Messages.get(this, "str"), hero.STR() );
			if (hero.shielding() > 0)   statSlot( Messages.get(this, "health"), hero.HP + "+" + hero.shielding() + "/" + hero.HT );
			else                        statSlot( Messages.get(this, "health"), (hero.HP) + "/" + hero.HT );
			statSlot( Messages.get(this, "exp"), hero.exp + "/" + hero.maxExp() );

			pos += GAP;

			statSlot( Messages.get(this, "gold"), Statistics.goldCollected );
			statSlot( Messages.get(this, "depth"), Statistics.deepestFloor );
			if (Dungeon.daily){
				if (!Dungeon.dailyReplay) {
					statSlot(Messages.get(this, "daily_for"), "_" + Dungeon.customSeedText + "_");
				} else {
					statSlot(Messages.get(this, "replay_for"), "_" + Dungeon.customSeedText + "_");
				}
			} else if (!Dungeon.customSeedText.isEmpty()){
				statSlot( Messages.get(this, "custom_seed"), "_" + Dungeon.customSeedText + "_" );
			} else {
				statSlot( Messages.get(this, "dungeon_seed"), DungeonSeed.convertToCode(Dungeon.seed) );
			}

			float legacyRow = pos;
			statSlot( Messages.get(this, "legacy"), Messages.get(this, Legacy.runEnabled() ? "legacy_on" : "legacy_off"),
					WIDTH * 0.45f - LEGACY_BUTTON_SIZE );
			IconButton legacyInfo = new IconButton(Icons.get(Icons.OBOL)){
				@Override
				protected void onClick() {
					super.onClick();
					WndLegacyRun.show(new WndLegacyRun());
				}

				@Override
				protected String hoverText() {
					return Messages.titleCase(Messages.get(WndLegacyRun.class, "title"));
				}
			};
			legacyInfo.setRect(WIDTH - LEGACY_BUTTON_SIZE, legacyRow + (6 - LEGACY_BUTTON_SIZE) / 2f, LEGACY_BUTTON_SIZE, LEGACY_BUTTON_SIZE);
			add(legacyInfo);

			pos += GAP;
		}

		private static final int LEGACY_BUTTON_SIZE = 16;

		private void statSlot( String label, String value ) {
			statSlot( label, value, WIDTH * 0.45f );
		}

		private void statSlot( String label, String value, float valueRoom ) {

			int size = 8;
			RenderedTextBlock txt;
			do {
				txt = PixelScene.renderTextBlock( label, size );
				size--;
			} while (txt.width() >= WIDTH * 0.55f);
			txt.setPos(0, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			add( txt );

			size = 8;
			do {
				txt = PixelScene.renderTextBlock( value, size );
				size--;
			} while (txt.width() >= WIDTH * 0.45f);
			txt.setPos(WIDTH * 0.55f, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			add( txt );
			
			pos += GAP + txt.height();
		}
		
		private void statSlot( String label, int value ) {
			statSlot( label, Integer.toString( value ) );
		}
		
		public float height() {
			return pos;
		}
	}

	public class TalentsTab extends Component {

		TalentsPane pane;

		@Override
		protected void createChildren() {
			super.createChildren();
			pane = new TalentsPane(TalentButton.Mode.UPGRADE);
			pane.topRightInset = closeInset();
			add(pane);
		}

		@Override
		protected void layout() {
			super.layout();
			pane.setRect(x, y, width, height);
		}

	}
	
	private class BuffsTab extends Component {
		
		private static final int GAP = 2;
		
		private float pos;
		private ScrollPane buffList;
		private ArrayList<BuffSlot> slots = new ArrayList<>();

		@Override
		protected void createChildren() {

			super.createChildren();

			buffList = new PaddedScroll( new PaddedBody() ){
				@Override
				public void onClick( float x, float y ) {
					int size = slots.size();
					for (int i=0; i < size; i++) {
						if (slots.get( i ).onClick( x, y )) {
							break;
						}
					}
				}
			};
			add(buffList);
		}

		@Override
		protected void layout() {
			super.layout();
			buffList.setRect(0, 0, width, height);
		}

		private void setupList() {
			Component content = buffList.content();
			int slotWidth = WIDTH - 2*WndScaffold.BODY_PAD;
			for (Buff buff : Dungeon.hero.buffs()) {
				if (buff.icon() != BuffIndicator.NONE) {
					BuffSlot slot = new BuffSlot(buff);
					slot.setRect(0, pos, slotWidth, slot.icon.height());
					content.add(slot);
					slots.add(slot);
					pos += GAP + slot.height();
				}
			}
			content.setSize(buffList.width(), pos + 2*WndScaffold.BODY_PAD);
			buffList.setSize(buffList.width(), buffList.height());
		}

		private class BuffSlot extends Component {

			private Buff buff;

			Image icon;
			RenderedTextBlock txt;

			public BuffSlot( Buff buff ){
				super();
				this.buff = buff;

				icon = new BuffIcon(buff, true);
				icon.y = this.y;
				add( icon );

				txt = PixelScene.renderTextBlock( Messages.titleCase(buff.name()), 8 );
				txt.setPos(
						icon.width + GAP,
						this.y + (icon.height - txt.height()) / 2
				);
				PixelScene.align(txt);
				add( txt );

			}

			@Override
			protected void layout() {
				super.layout();
				icon.y = this.y;
				txt.maxWidth((int)(width - icon.width()));
				txt.setPos(
						icon.width + GAP,
						this.y + (icon.height - txt.height()) / 2
				);
				PixelScene.align(txt);
			}
			
			protected boolean onClick ( float x, float y ) {
				if (inside( x, y )) {
					GameScene.show(new WndInfoBuff(buff));
					return true;
				} else {
					return false;
				}
			}
		}
	}
}

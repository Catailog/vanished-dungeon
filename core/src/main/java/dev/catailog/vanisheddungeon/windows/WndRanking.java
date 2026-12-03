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
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.QuickSlot;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.HiddenBossTrophy;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.Button;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.ItemSlot;
import dev.catailog.vanisheddungeon.ui.ObolAmount;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TalentButton;
import dev.catailog.vanisheddungeon.ui.TalentsPane;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class WndRanking extends WndTabbed {
	
	private static final int WIDTH			= 115;
	private static final int HEIGHT			= 144;
	
	private static final int SLOTS_TOP			= 120;
	private static final int SLOT_HEIGHT		= 23;
	private static final int MIN_SLOT_HEIGHT	= 21;

	private static WndRanking INSTANCE;
	
	private String gameID;
	private Rankings.Record record;
	
	public WndRanking( final Rankings.Record rec ) {
		
		super();
		resize( clampWidth(WIDTH), HEIGHT );

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;

		this.gameID = rec.gameID;
		this.record = rec;

		try {
			Badges.loadGlobal();
			Rankings.INSTANCE.loadGameData( rec );
			createControls();
		} catch ( Exception e ) {
			Game.reportException( new RuntimeException("Rankings Display Failed!",e));
			Dungeon.hero = null;
			createControls();
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		if (INSTANCE == this){
			INSTANCE = null;
		}
	}
	
	private void createControls() {

		if (Dungeon.hero != null) {
			Icons[] icons =
					{Icons.HERO_STATS, Icons.TALENT, Icons.BACKPACK_LRG, Icons.CHALLENGE_COLOR};
			ScrollPage challenges = Dungeon.challenges != 0 || !slainHiddenBosses().isEmpty() ? new ChallengesTab() : null;
			Component[] pages =
					{new StatsTab(), new TalentsTab(), new ItemsTab(), challenges};

			float h = HEIGHT;
			for (Component page : pages) {
				if (page instanceof ScrollPage) h = Math.max(h, ((ScrollPage) page).naturalHeight(WIDTH));
			}
			resize(width, (int)Math.ceil(h));

			for (int i = 0; i < pages.length; i++) {

				if (pages[i] == null) {
					break;
				}

				addTab(Icons.get(icons[i]), pages[i]);
				pages[i].setRect(0, 0, WIDTH, height);
			}

			layoutTabs();

			select(0);
		} else {
			StatsTab page = new StatsTab();
			add(page);
			page.setRect(0, 0, WIDTH, height);
		}
	}

	private class StatsTab extends ScrollPage {

		private int GAP	= 4;
		
		public StatsTab() {
			super();
			
			String heroClass = record.heroClass.name();
			if (Dungeon.hero != null){
				heroClass = Dungeon.hero.name();
			}
			
			IconTitle title = new IconTitle();
			title.icon( HeroSprite.avatar( record.heroClass, record.armorTier ) );
			title.label( Messages.get(this, "title", record.herolevel, heroClass ).toUpperCase( Locale.ENGLISH ) );
			title.color(Window.TITLE_COLOR);
			title.setRect( 0, 0, WIDTH - closeInset(), 0 );
			add( title );

			if (Dungeon.hero != null && Dungeon.seed != -1){
				GAP--;
			}
			
			bodyTop(title.bottom() + 1);
			float pos = 0;

			RenderedTextBlock date = PixelScene.renderTextBlock(record.date, 7);
			date.hardlight(0xCCCCCC);
			date.setPos(0, pos);
			addToBody(date);

			RenderedTextBlock version = PixelScene.renderTextBlock(record.version, 7);
			version.hardlight(0xCCCCCC);
			version.setPos(WIDTH-version.width(), pos);
			addToBody(version);

			pos = date.bottom()+5;

			NumberFormat num = NumberFormat.getInstance(Messages.locale());

			if (Dungeon.hero == null){
				pos = statSlot( Messages.get(this, "score"), num.format( record.score ), pos );
				pos += GAP;

				Image errorIcon = Icons.WARNING.get();
				errorIcon.y = pos;
				addToBody(errorIcon);

				RenderedTextBlock errorText = PixelScene.renderTextBlock(Messages.get(WndRanking.class, "error"), 6);
				errorText.maxWidth((int)(WIDTH-errorIcon.width()-GAP));
				errorText.setPos(errorIcon.width()+GAP, pos + (errorIcon.height()-errorText.height())/2);
				addToBody(errorText);
				pos = Math.max(errorIcon.y + errorIcon.height(), errorText.bottom());

			} else {

				pos = obolSlot(Messages.get(this, "score"), Legacy.runObols(), false, pos);
				for (Legacy.Reward reward : Legacy.Reward.values()) {
					Integer amount = Statistics.obolRewards.get(reward);
					if (amount != null && amount > 0) {
						pos = obolSlot(reward.title(), amount, true, pos);
					}
				}

				pos += GAP;

				int strBonus = Dungeon.hero.STR() - Dungeon.hero.STR;
				if (strBonus > 0)
					pos = statSlot(Messages.get(this, "str"), Dungeon.hero.STR + " + " + strBonus, pos);
				else if (strBonus < 0)
					pos = statSlot(Messages.get(this, "str"), Dungeon.hero.STR + " - " + -strBonus, pos);
				else
					pos = statSlot(Messages.get(this, "str"), Integer.toString(Dungeon.hero.STR), pos);
				pos = statSlot(Messages.get(this, "duration"), num.format((int) Statistics.duration), pos);
				if (Statistics.highestAscent == 0) {
					pos = statSlot(Messages.get(this, "depth"), num.format(Statistics.deepestFloor), pos);
				} else {
					pos = statSlot(Messages.get(this, "ascent"), num.format(Statistics.highestAscent), pos);
				}
				if (Dungeon.seed != -1) {
					if (Dungeon.daily) {
						if (Dungeon.dailyReplay) {
							pos = statSlot(Messages.get(this, "replay_for"), "_" + Dungeon.customSeedText + "_", pos);
						} else {
							pos = statSlot(Messages.get(this, "daily_for"), "_" + Dungeon.customSeedText + "_", pos);
						}
					} else if (!Dungeon.customSeedText.isEmpty()) {
						pos = statSlot(Messages.get(this, "custom_seed"), "_" + Dungeon.customSeedText + "_", pos);
					} else {
						pos = statSlot(Messages.get(this, "seed"), DungeonSeed.convertToCode(Dungeon.seed), pos);
					}
				} else {
					pos += GAP + 5;
				}

				pos += GAP;

				pos = statSlot(Messages.get(this, "enemies"), num.format(Statistics.enemiesSlain), pos);
				pos = statSlot(Messages.get(this, "gold"), num.format(Statistics.goldCollected), pos);
				pos = statSlot(Messages.get(this, "food"), num.format(Statistics.foodEaten), pos);
				pos = statSlot(Messages.get(this, "alchemy"), num.format(Statistics.itemsCrafted), pos);
			}

			bodyHeight(pos);

			if (Dungeon.hero != null && Dungeon.seed != -1 && !Dungeon.daily &&
					(DeviceCompat.isDebug() || Badges.isUnlocked(Badges.Badge.VICTORY))){
				final Image icon = Icons.get(Icons.SEED);
				RedButton btnSeed = new RedButton(Messages.get(this, "copy_seed")){
					@Override
					protected void onClick() {
						super.onClick();
						VanishedDungeon.scene().addToFront(new WndOptions(new Image(icon),
								Messages.get(WndRanking.StatsTab.this, "copy_seed"),
								Messages.get(WndRanking.StatsTab.this, "copy_seed_desc"),
								Messages.get(WndRanking.StatsTab.this, "copy_seed_copy"),
								Messages.get(WndRanking.StatsTab.this, "copy_seed_cancel")){
							@Override
							protected void onSelect(int index) {
								super.onSelect(index);
								if (index == 0){
									VDSettings.customSeed(DungeonSeed.convertToCode(Dungeon.seed));
									icon.hardlight(1f, 1.5f, 0.67f);
								}
							}
						});
					}
				};
				if (DungeonSeed.convertFromText(VDSettings.customSeed()) == Dungeon.seed){
					icon.hardlight(1f, 1.5f, 0.67f);
				}
				btnSeed.icon(icon);
				footer(btnSeed, 16);
			}

		}
		
		private float statSlot( String label, String value, float pos ) {

			int size = 7;
			RenderedTextBlock txt;
			do {
				txt = PixelScene.renderTextBlock( label, size );
				size--;
			} while (txt.width() >= WIDTH * 0.55f);
			txt.setPos(0, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			addToBody( txt );

			size = 7;
			do {
				txt = PixelScene.renderTextBlock( value, size );
				size--;
			} while (txt.width() >= WIDTH * 0.45f);
			txt.setPos(WIDTH * 0.55f, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			addToBody( txt );
			
			return pos + GAP + txt.height();
		}

		private float obolSlot( String label, int obols, boolean part, float pos ) {

			int indent = part ? 4 : 0;
			int color = part ? 0xCCCCCC : 0xFFFFFF;

			int size = part ? 6 : 7;
			RenderedTextBlock txt;
			do {
				txt = PixelScene.renderTextBlock( label, size );
				size--;
			} while (txt.width() >= WIDTH * 0.55f - indent);
			txt.hardlight(color);
			txt.setPos(indent, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			addToBody( txt );

			ObolAmount val = new ObolAmount( obols, part ? 6 : 7 );
			val.hardlight(color);
			val.setPos(WIDTH * 0.55f, txt.top() + (txt.height() - val.height())/2);
			PixelScene.align(val);
			addToBody( val );

			return pos + (part ? GAP - 1 : GAP) + Math.max( txt.height(), val.height() );
		}
	}

	private class TalentsTab extends Component {

		private final TalentsPane pane;

		public TalentsTab(){
			super();

			int tiers = 1;
			if (Dungeon.hero.lvl >= 6) tiers++;
			if (Dungeon.hero.lvl >= 12 && Dungeon.hero.subClass != HeroSubClass.NONE) tiers++;
			if (Dungeon.hero.lvl >= 20 && (Dungeon.hero.armorAbility != null
					|| (Dungeon.hero.mastery != null && Dungeon.hero.mastery != HeroMastery.NONE))) tiers++;
			while (Dungeon.hero.talents.size() > tiers){
				Dungeon.hero.talents.remove(Dungeon.hero.talents.size()-1);
			}

			pane = new TalentsPane(TalentButton.Mode.INFO);
			add(pane);
		}

		@Override
		protected void layout() {
			pane.setPos(x, y);
			pane.setSize(width, height);
			pane.setPos(x, y);
		}

	}

	//휴대폰 가로에서 한두 칸 모자라 스크롤이 생기지 않게 빠른 칸을 낮춘다
	static int quickslotHeight( int maxHeight ) {
		return (int) GameMath.gate( MIN_SLOT_HEIGHT, maxHeight - SLOTS_TOP, SLOT_HEIGHT );
	}

	private class ItemsTab extends ScrollPage {

		private final int slotHeight = quickslotHeight( maxHeight() );

		private float pos;
		
		public ItemsTab() {
			super();
			
			Belongings stuff = Dungeon.hero.belongings;
			if (stuff.weapon != null) {
				addItem( stuff.weapon );
			}
			if (stuff.armor != null) {
				addItem( stuff.armor );
			}
			if (stuff.artifact != null) {
				addItem( stuff.artifact );
			}
			if (stuff.misc != null) {
				addItem( stuff.misc );
			}
			if (stuff.ring != null) {
				addItem( stuff.ring );
			}

			bodyHeight( Math.max( pos - 1, SLOTS_TOP + slotHeight ) );
			pos = 0;

			int slotsActive = 0;
			for (int i = 0; i < QuickSlot.SIZE; i++){
				if (Dungeon.quickslot.isNonePlaceholder(i)){
					slotsActive++;
				}
			}

			Trinket trinket = stuff.getItem(Trinket.class);
			if (trinket != null){
				slotsActive++;
			}

			float slotWidth = Math.min(28, ((WIDTH - slotsActive + 1) / (float)slotsActive));

			for (int i = -1; i < QuickSlot.SIZE; i++){
				Item item = null;
				if (i == -1){
					item = trinket;
				} else if (Dungeon.quickslot.isNonePlaceholder(i)) {
					item = Dungeon.quickslot.getItem(i);
				}
				if (item != null){
					QuickSlotButton slot = new QuickSlotButton(item);

					slot.setRect( pos, SLOTS_TOP, slotWidth, slotHeight );
					PixelScene.align(slot);

					addToBody(slot);

					pos += slotWidth + 1;

				}
			}
		}
		
		private void addItem( Item item ) {
			ItemButton slot = new ItemButton( item );
			slot.setRect( 0, pos, WndRanking.this.width - closeInset(), ItemButton.HEIGHT );
			addToBody( slot );
			
			pos += slot.height() + 1;
		}
	}
	
	private class ChallengesTab extends ScrollPage {

		public ChallengesTab(){
			super();

			//도전 목록은 제목 없이 맨 위부터 시작해 닫기 단추 아래로 내린다. 숨은 보스만 있으면 그 제목 줄에 단추가 함께 놓인다
			if (Dungeon.challenges != 0) bodyTop(closeRow());
			float pos = 0;

			if (Dungeon.challenges != 0) {
				for (int i=0; i < Challenges.NAME_IDS.length; i++) {

					final int index = i;

					CheckBox cb = new CheckBox( Messages.titleCase(Messages.get(Challenges.class, Challenges.NAME_IDS[i])) );
					cb.checked( (Dungeon.challenges & Challenges.MASKS[i]) != 0 );
					cb.active = false;

					if (i > 0) {
						pos += 1;
					}
					cb.setRect( 0, pos, WIDTH-16, 15 );

					addToBody( cb );

					IconButton info = new IconButton(Icons.get(Icons.INFO)){
						@Override
						protected void onClick() {
							super.onClick();
							VanishedDungeon.scene().add( WndChallenges.infoWindow(index) );
						}
					};
					info.setRect(cb.right(), pos, 16, 15);
					addToBody(info);

					pos = cb.bottom();
				}
			}

			ArrayList<Class<?>> bosses = slainHiddenBosses();
			if (!bosses.isEmpty()) {
				if (pos > 0) pos += 4;

				RenderedTextBlock header = PixelScene.renderTextBlock(Legacy.Reward.HIDDEN_BOSSES.title(), 7);
				header.hardlight(Window.TITLE_COLOR);
				header.setPos(0, pos);
				PixelScene.align(header);
				if (Dungeon.challenges != 0) {
					addToBody(header);
					pos = header.bottom() + 2;
				} else {
					add(header);
					bodyTop(header.bottom() + 2);
				}

				float left = 0;
				for (Class<?> boss : bosses) {
					final HiddenBossTrophy trophy = HiddenBossTrophy.of(boss);
					final String bossName = Messages.titleCase(Messages.get(boss, "name"));
					IconButton btn = new IconButton(new ItemSprite(trophy)) {
						@Override
						protected void onClick() {
							super.onClick();
							VanishedDungeon.scene().addToFront(new WndTitledMessage(new ItemSprite(trophy), bossName, trophy.name()));
						}

						@Override
						protected String hoverText() {
							return bossName;
						}
					};
					if (left + 16 > WIDTH) {
						left = 0;
						pos += 17;
					}
					btn.setRect(left, pos, 16, 16);
					addToBody(btn);
					left += 17;
				}
				pos += 16;
			}

			bodyHeight(pos);
		}

	}

	private static ArrayList<Class<?>> slainHiddenBosses() {
		ArrayList<Class<?>> bosses = new ArrayList<>();
		for (String id : Statistics.hiddenBossesSlain) {
			Class<?> boss = HiddenBossTrophy.bossNamed(id);
			if (boss != null && HiddenBossTrophy.of(boss) != null) bosses.add(boss);
		}
		return bosses;
	}

	private class ItemButton extends Button {
		
		public static final int HEIGHT	= 23;
		
		private Item item;
		
		private ItemSlot slot;
		private ColorBlock bg;
		private RenderedTextBlock name;
		
		public ItemButton( Item item ) {
			
			super();

			this.item = item;
			
			slot.item( item );
			if (item.cursed && item.cursedKnown) {
				bg.ra = +0.3f;
				bg.ga = -0.15f;
				bg.ba = -0.15f;
			} else if (!item.isIdentified()) {
				if ((item instanceof EquipableItem || item instanceof Wand) && item.cursedKnown){
					bg.ba = +0.3f;
					bg.ra = -0.1f;
				} else {
					bg.ra = +0.35f;
					bg.ba = +0.35f;
				}
			}
		}
		
		@Override
		protected void createChildren() {
			
			bg = new ColorBlock( 28, HEIGHT, 0x9953564D );
			add( bg );
			
			slot = new ItemSlot();
			add( slot );
			
			name = PixelScene.renderTextBlock( 7 );
			add( name );
			
			super.createChildren();
		}
		
		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;
			
			slot.setRect( x, y, 28, HEIGHT );
			PixelScene.align(slot);
			
			name.maxWidth((int)(width - slot.width() - 2));
			name.text(Messages.titleCase(item.name()));
			name.setPos(
					slot.right()+2,
					y + (height - name.height()) / 2
			);
			PixelScene.align(name);
			
			super.layout();
		}
		
		@Override
		protected void onPointerDown() {
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
		}
		
		protected void onPointerUp() {
			bg.brightness( 1.0f );
		}
		
		@Override
		protected void onClick() {
			Game.scene().add( new WndInfoItem( item ) );
		}
	}

	private class QuickSlotButton extends ItemSlot{

		private Item item;
		private ColorBlock bg;

		QuickSlotButton(Item item){
			super(item);
			this.item = item;

			if (item.cursed && item.cursedKnown) {
				bg.ra = +0.2f;
				bg.ga = -0.1f;
			} else if (!item.isIdentified()) {
				bg.ra = 0.1f;
				bg.ba = 0.1f;
			}
		}

		@Override
		protected void createChildren() {
			bg = new ColorBlock( 1, 1, 0x9953564D );
			add( bg );

			super.createChildren();
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;

			bg.size( width(), height() );

			super.layout();
		}

		@Override
		protected void onPointerDown() {
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
		}

		protected void onPointerUp() {
			bg.brightness( 1.0f );
		}

		@Override
		protected void onClick() {
			Game.scene().add(new WndInfoItem(item));
		}
	}
}

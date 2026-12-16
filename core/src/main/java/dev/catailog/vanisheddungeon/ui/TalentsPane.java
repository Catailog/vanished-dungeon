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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.abilities.Ratmogrify;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.Crown;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class TalentsPane extends ScrollPane {

	ArrayList<TalentTierPane> panes = new ArrayList<>();
	//창의 닫기 단추가 맨 위 단계 줄 오른쪽 끝에 오므로, 그 줄의 무작위 단추를 그만큼 왼쪽에 둔다
	public int topRightInset = 0;
	ArrayList<ColorBlock> separators = new ArrayList<>();

	ColorBlock sep;
	ColorBlock blocker;
	RenderedTextBlock blockText;

	public TalentsPane( TalentButton.Mode mode ) {
		this( mode, Dungeon.hero.talents );
	}

	public TalentsPane( TalentButton.Mode mode, ArrayList<LinkedHashMap<Talent, Integer>> talents ) {
		super(new Component());

		Ratmogrify.useRatroicEnergy = Dungeon.hero != null && Dungeon.hero.armorAbility instanceof Ratmogrify;

		String lockedMsg = null;

		if (mode == TalentButton.Mode.INFO){
			StringBuilder msg = new StringBuilder();
			for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++){
				if (tier <= talents.size() && !talents.get(tier-1).isEmpty()){
					addTierPane(talents.get(tier-1), tier, mode);
				} else if (tier > 1){
					if (msg.length() > 0) msg.append("\n\n");
					msg.append(Messages.get(this, "unlock_tier" + tier));
				}
			}
			if (msg.length() > 0) lockedMsg = msg.toString();
		} else {
			int tiersAvailable = 1;

			if (TestMode.unlockAllTalents()){
				tiersAvailable = Talent.MAX_TALENT_TIERS;
			} else {
				while (tiersAvailable < Talent.MAX_TALENT_TIERS
						&& Dungeon.hero.lvl+1 >= Talent.tierLevelThresholds[tiersAvailable+1]){
					tiersAvailable++;
				}
				if (tiersAvailable > 2 && Dungeon.hero.subClass == HeroSubClass.NONE){
					tiersAvailable = 2;
				} else if (tiersAvailable > 3 && Dungeon.hero.armorAbility == null
						&& (Dungeon.hero.mastery == null || Dungeon.hero.mastery == HeroMastery.NONE)){
					tiersAvailable = 3;
				}
			}

			tiersAvailable = Math.min(tiersAvailable, talents.size());

			StringBuilder msg = new StringBuilder();
			for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++){
				if (tier <= tiersAvailable && tier <= talents.size() && !talents.get(tier-1).isEmpty()){
					addTierPane(talents.get(tier-1), tier, mode);
				} else if (tier > 1){
					if (msg.length() > 0) msg.append("\n\n");
					msg.append(Messages.get(this, "unlock_tier" + tier));
					if (tier == 3 && Dungeon.hero != null){
						msg.append(" ").append(Messages.get(this, "unlock_tier3_mapping",
								Messages.titleCase(bossName( ElementalOrb.Element.EMBER )),
								Messages.titleCase(ElementalOrb.Element.EMBER.bossSubClass(Dungeon.hero.heroClass).title()),
								Messages.titleCase(bossName( ElementalOrb.Element.RIME )),
								Messages.titleCase(ElementalOrb.Element.RIME.bossSubClass(Dungeon.hero.heroClass).title())));
						}
						HeroMastery[] masteries = tier == 4 && Dungeon.hero != null
								? Crown.masteriesFor(Dungeon.hero.subClass) : null;
						if (masteries != null){
							msg.append(" ").append(Messages.get(this, "unlock_tier4_mapping",
									Messages.titleCase(bossName( ForgeOrb.Element.EMBER )),
									Messages.titleCase(ForgeOrb.Element.EMBER.mastery(masteries).title()),
									Messages.titleCase(bossName( ForgeOrb.Element.RIME )),
									Messages.titleCase(ForgeOrb.Element.RIME.mastery(masteries).title())));
					}
				}
			}
			if (msg.length() > 0) lockedMsg = msg.toString();
		}

		sep = new ColorBlock(0, 1, 0xFF000000);
		content.add(sep);

		blocker = new ColorBlock(0, 0, 0xFF222222);
		content.add(blocker);

		if (lockedMsg != null){
			blockText = PixelScene.renderTextBlock(lockedMsg, 6);
			content.add(blockText);
		} else {
			blockText = null;
		}

		for (int i = panes.size()-1; i >= 0; i--){
			content.bringToFront(panes.get(i));
		}
	}

	private static String bossName( ForgeOrb.Element e ){
		return Messages.get( e.isAlternateBoss() ? CoreFlame.class : DwarfKing.class, "name" );
	}

	private static String bossName( ElementalOrb.Element e ){
		return Messages.get( e.isShinobi() ? Shinobi.class : Tengu.class, "name" );
	}

	private void addTierPane(LinkedHashMap<Talent, Integer> tierTalents, int tier, TalentButton.Mode mode){
		TalentTierPane pane = new TalentTierPane(tierTalents, tier, mode);
		panes.add(pane);
		content.add(pane);

		ColorBlock sepEntry = new ColorBlock(0, 1, 0xFF000000);
		separators.add(sepEntry);
		content.add(sepEntry);
	}

	@Override
	protected void layout() {
		super.layout();

		float top = 0;
		for (int i = 0; i < panes.size(); i++){
			top += 2;
			panes.get(i).rightInset = i == 0 ? topRightInset : 0;
			panes.get(i).setRect(x, top, width, 0);
			top = panes.get(i).bottom();

			separators.get(i).x = 0;
			separators.get(i).y = top + 2;
			separators.get(i).size(width, 1);

			top += 3;

		}

		float bottom;
		if (blockText != null) {
			//감싼 텍스트의 실제 높이를 먼저 잼. unlock_tierN 메시지가 여러 개 이어질 수 있어서
			//고정 최소 높이로는 잘림
			blockText.maxWidth((int) width);
			blockText.align(RenderedTextBlock.CENTER_ALIGN);

			bottom = Math.max(height, top + blockText.height() + 20);

			blocker.x = 0;
			blocker.y = top;
			blocker.size(width, bottom - top);

			blockText.setPos((width - blockText.width()) / 2f, blocker.y + (bottom - blocker.y - blockText.height()) / 2);
		} else {
			bottom = Math.max(height, top);

			blocker.visible = false;
		}

		content.setSize(width, bottom);
	}

	//찍은 특성이 다른 티어 특성의 그림을 바꿀 수 있으므로 같은 창의 모든 특성 그림을 다시 그린다
	private static void refreshIcons( Component from ){
		Group top = from;
		while (top.parent != null && !(top instanceof TalentsPane)) top = top.parent;
		if (!(top instanceof TalentsPane)) return;
		for (TalentTierPane pane : ((TalentsPane) top).panes){
			if (pane.buttons == null) continue;
			for (TalentButton button : pane.buttons) button.refreshIcon();
		}
	}

	public static class TalentTierPane extends Component {

		private int tier;

		public RenderedTextBlock title;
		ArrayList<TalentButton> buttons;

		ArrayList<Image> stars = new ArrayList<>();
		IconButton random;
		int rightInset;

		public TalentTierPane(LinkedHashMap<Talent, Integer> talents, int tier, TalentButton.Mode mode){
			super();

			this.tier = tier;

			title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(TalentsPane.class, "tier", tier)), 9);
			title.hardlight(Window.TITLE_COLOR);
			add(title);

			if (mode == TalentButton.Mode.UPGRADE) {
				setupStars();
				if (Dungeon.hero.talentPointsAvailable(tier) > 0){

					random = new IconButton(Icons.SHUFFLE.get()){
						@Override
						protected void onClick() {
							super.onClick();
							GameScene.show(new WndOptions(
									Icons.SHUFFLE.get(),
									Messages.get(TalentsPane.class, "random_title"),
									Messages.get(TalentsPane.class, "random_sure"),
									Messages.get(TalentsPane.class, "random_yes"),
									Messages.get(TalentsPane.class, "random_one"),
									Messages.get(TalentsPane.class, "random_no")) {
								@Override
								protected void onSelect(int index) {
									super.onSelect(index);
									//safety check to ensure previous UI is still there
									if (TalentTierPane.this.parent == null){
										return;
									}
									if (index == 0 || index == 1){
										while (Dungeon.hero.talentPointsAvailable(tier) > 0){
											TalentButton button = Random.element(buttons);
											if (Dungeon.hero.pointsInTalent(button.talent) < button.talent.maxPoints()){
												button.upgradeTalent();
												if (index == 1){
													break;
												}
											}
										};
										setupStars();
										TalentTierPane.this.layout();
									}
								}
							});
						};

						@Override
						public void update() {
							if (Dungeon.hero.lvl >= 3 && Statistics.qualifiedForRandomVictoryBadge){
								icon.tint(1, 1, 1, (float)Math.abs(Math.cos(1.5f*Math.PI*Game.timeTotal)/2f));
							}
							super.update();
						}
					};
					add(random);
				}
			}

			buttons = new ArrayList<>();
			for (Talent talent : talents.keySet()){
				TalentButton btn = new TalentButton(tier, talent, talents.get(talent), mode){
					@Override
					public void upgradeTalent() {
						super.upgradeTalent();
						if (parent != null) {
							setupStars();
							TalentTierPane.this.layout();
							refreshIcons( TalentTierPane.this );
						}
					}
				};
				buttons.add(btn);
				add(btn);
			}

		}

		private void setupStars(){
			if (!stars.isEmpty()){
				for (Image im : stars){
					im.killAndErase();
				}
				stars.clear();
			}

			int totStars = Talent.tierLevelThresholds[tier+1] - Talent.tierLevelThresholds[tier] + Dungeon.hero.bonusTalentPoints(tier);
			int openStars = Dungeon.hero.talentPointsAvailable(tier);
			int usedStars = Dungeon.hero.talentPointsSpent(tier);
			for (int i = 0; i < totStars; i++){
				Image im = new Speck().image(Speck.STAR);
				stars.add(im);
				add(im);
				if (i >= openStars && i < (openStars + usedStars)){
					im.tint(0.75f, 0.75f, 0.75f, 0.9f);
				} else if (i >= (openStars + usedStars)){
					//아직 못 받은 별. 원작은 검게 칠했지만 창 바탕이 어두워 검정이면 보이지 않는다
					im.tint(0.3f, 0.3f, 0.3f, 0.9f);
				}
			}

			if (random != null && openStars == 0){
				random.killAndErase();
				random.destroy();
				random = null;
			}
		}

		@Override
		protected void layout() {
			super.layout();

			int regStars = Talent.tierLevelThresholds[tier+1] - Talent.tierLevelThresholds[tier];

			float titleWidth = title.width();
			titleWidth += 2 + Math.min(stars.size(), regStars)*6;
			title.setPos(x + (width - titleWidth)/2f, y);

			float left = title.right() + 2;

			float starTop = title.top();
			if (regStars < stars.size()) starTop -= 2;

			for (Image star : stars){
				star.x = left;
				star.y = starTop;
				PixelScene.align(star);
				left += 6;
				regStars--;
				if (regStars == 0){
					starTop += 6;
					left = title.right() + 2;
				}
			}

			if (random != null){
				random.setRect(width - rightInset - 16, y-2, 16, 14);
			}

			float gap = (width - buttons.size()*TalentButton.WIDTH)/(buttons.size()+1);
			left = x + gap;
			for (TalentButton btn : buttons){
				btn.setPos(left, title.bottom() + 4);
				PixelScene.align(btn);
				left += btn.width() + gap;
			}

			height = buttons.get(0).bottom() - y;

		}

	}
}

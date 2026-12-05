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

import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TalentButton;
import dev.catailog.vanisheddungeon.ui.TalentsPane;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class WndHeroInfo extends WndTabbed {

	private static final int WIDTH = WndScaffold.WIDTH_MIN;
	private static int MIN_HEIGHT = 125;
	private static int MARGIN = 2;

	public WndHeroInfo( HeroClass cl ){

		//TalentsPane은 layout() 중에 부모 체인으로 카메라를 찾으므로 addTab()이 layoutTabbed()보다 먼저여야 함
		addTab(Icons.get(cl), new HeroInfoTab(cl));
		addTab(Icons.get(Icons.TALENT), new TalentInfoTab(cl));

		if (Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_2) || DeviceCompat.isDebug()) {
			addTab(new ItemSprite(ItemSpriteSheet.MASK, null), new SubclassInfoTab(cl));
		}

		addTab(armorAbilityTabIcon(), new ArmorAbilityInfoTab(cl));

		layoutTabbed(WIDTH);

	}

	static Image armorAbilityTabIcon(){
		return new ItemSprite(ItemSpriteSheet.CROWN, null);
	}

	//제목을 위에 둔 탭 한 장. 내용이 짧아도 창이 MIN_HEIGHT보다 작아지지 않는다
	static class InfoTab extends ScrollPage {

		InfoTab(String titleText){
			super();
			title(titleText);
		}

		InfoTab(String titleText, TalentsPane own){
			super(own);
			title(titleText);
		}

		private void title(String text){
			RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(text), 9);
			title.hardlight(TITLE_COLOR);
			title.setPos((WIDTH-title.width())/2, MARGIN);
			add(title);
			bodyTop(title.bottom()+4*MARGIN);
		}

		@Override
		public float naturalHeight(float width) {
			return Math.max(MIN_HEIGHT, super.naturalHeight(width));
		}
	}

	private static class HeroInfoTab extends InfoTab {

		public HeroInfoTab(HeroClass cls){
			super(cls.title());

			String[] desc_entries = cls.desc().split("\n\n");

			Image[] icons;
			switch (cls){
				case WARRIOR: default:
					icons = new Image[]{ Icons.get(cls),
							new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case MAGE:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.MAGES_STAFF),
							new ItemSprite(ItemSpriteSheet.WAND_MAGIC_MISSILE),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case ROGUE:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.ARTIFACT_CLOAK),
							new ItemSprite(ItemSpriteSheet.THROWING_KNIFE),
							Icons.get(Icons.STAIRS),
							new ItemSprite(ItemSpriteSheet.DAGGER),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case HUNTRESS:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.SPIRIT_BOW),
							Icons.GRASS.get(),
							new ItemSprite(ItemSpriteSheet.GLOVES),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case DUELIST:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.RAPIER),
							new ItemSprite(ItemSpriteSheet.WAR_HAMMER),
							new ItemSprite(ItemSpriteSheet.THROWING_SPIKE),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case CLERIC:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.ARTIFACT_TOME),
							Icons.TALENT.get(),
							new ItemSprite(ItemSpriteSheet.CUDGEL),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case HEXBLADE:
					icons = new Image[]{ Icons.get(cls),
							new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case GRAVEKEEPER: case GAMBLER:
					icons = new Image[]{ Icons.get(cls),
							new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
			}

			float pos = 0;
			for (int i = 0; i < desc_entries.length; i++){
				RenderedTextBlock info = PixelScene.renderTextBlock(desc_entries[i], 6);
				info.maxWidth(WIDTH - 20);
				info.setPos(20, pos);
				addToBody(info);

				icons[i].x = (20-icons[i].width())/2;
				icons[i].y = info.top() + (info.height() - icons[i].height())/2;
				PixelScene.align(icons[i]);
				addToBody(icons[i]);

				pos = info.bottom() + 4*MARGIN;
			}
			bodyHeight(pos - 4*MARGIN);
		}
	}

	private static class TalentInfoTab extends InfoTab {

		public TalentInfoTab( HeroClass cls ){
			super(Messages.get(WndHeroInfo.class, "talents"), talents(cls));

			RenderedTextBlock message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "talents_msg"), 6);
			message.maxWidth(WIDTH);
			message.setPos(0, bodyTop());
			add(message);
			bodyTop(message.bottom() + 3*MARGIN);
		}

		private static TalentsPane talents( HeroClass cls ){
			ArrayList<LinkedHashMap<Talent, Integer>> talents = new ArrayList<>();
			Talent.initClassTalents(cls, talents);
			talents.get(2).clear(); //we show T3 talents with subclasses
			return new TalentsPane(TalentButton.Mode.INFO, talents);
		}
	}

	private static class SubclassInfoTab extends InfoTab {

		public SubclassInfoTab( HeroClass cls ){
			super(Messages.get(WndHeroInfo.class, "subclasses"));

			RenderedTextBlock message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "subclasses_msg"), 6);
			message.maxWidth(WIDTH);
			message.setPos(0, 0);
			addToBody(message);

			float pos = message.bottom()+4*MARGIN;

			for (HeroSubClass subClass : cls.subClasses()){
				RenderedTextBlock desc = PixelScene.renderTextBlock(subClass.shortDesc(), 6);
				desc.maxWidth(WIDTH - 20);
				desc.setPos(0, pos);
				addToBody(desc);

				IconButton info = new IconButton( Icons.get(Icons.INFO) ){
					@Override
					protected void onClick() {
						Game.scene().addToFront(new WndInfoSubclass(cls, subClass));
					}
				};
				info.setRect(WIDTH-20, desc.top() + (desc.height()-20)/2, 20, 20);
				addToBody(info);

				pos = desc.bottom() + 4*MARGIN;
			}
			bodyHeight(pos - 4*MARGIN);
		}
	}

	//던전 안 영웅 창(WndHero)도 이 탭을 그대로 쓴다
	static class ArmorAbilityInfoTab extends InfoTab {

		public ArmorAbilityInfoTab(HeroClass cls){
			super(Messages.get(WndHeroInfo.class, showMasteries(cls) ? "masteries" : "abilities"));

			boolean showMasteries = showMasteries(cls);
			ArmorAbility[] abilities = cls.armorAbilities();
			HeroMastery[] masteries = cls.masteries();

			RenderedTextBlock message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class,
					showMasteries ? "masteries_msg" : "abilities_msg"), 6);
			message.maxWidth(WIDTH);
			message.setPos(0, 0);
			addToBody(message);

			float pos = message.bottom()+4*MARGIN;
			int count = showMasteries ? masteries.length : abilities.length;

			HeroSubClass lastParent = null;
			for (int i = 0; i < count; i++){
				int finalI = i;
				RenderedTextBlock desc;
				IconButton info;
				if (showMasteries) {
					HeroSubClass parent = masteries[i].parentSubClass();
					if (parent != lastParent){
						RenderedTextBlock groupTitle = PixelScene.renderTextBlock(Messages.titleCase(parent.title()), 7);
						groupTitle.hardlight(TITLE_COLOR);
						groupTitle.setPos(0, pos);
						addToBody(groupTitle);
						pos = groupTitle.bottom() + 2*MARGIN;
						lastParent = parent;
					}
					desc = PixelScene.renderTextBlock(masteries[i].shortDesc(), 6);
					info = new IconButton( Icons.get(Icons.INFO) ){
						@Override
						protected void onClick() {
							Game.scene().addToFront(new WndInfoMastery(masteries[finalI]));
						}
					};
				} else {
					desc = PixelScene.renderTextBlock(abilities[i].shortDesc(), 6);
					info = new IconButton( Icons.get(Icons.INFO) ){
						@Override
						protected void onClick() {
							Game.scene().addToFront(new WndInfoArmorAbility(cls, abilities[finalI]));
						}
					};
				}
				desc.maxWidth(WIDTH - 20);
				desc.setPos(0, pos);
				addToBody(desc);

				info.setRect(WIDTH-20, desc.top() + (desc.height()-20)/2, 20, 20);
				addToBody(info);

				pos = desc.bottom() + 4*MARGIN;
			}
			bodyHeight(pos - 4*MARGIN);
		}

		private static boolean showMasteries(HeroClass cls){
			return cls.armorAbilities().length == 0 && cls.masteries().length > 0;
		}
	}

}

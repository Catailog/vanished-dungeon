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

import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.TalentButton;
import dev.catailog.vanisheddungeon.ui.TalentsPane;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.function.Supplier;

public class WndHeroInfo extends WndTabbed {

	private static final int WIDTH = WndScaffold.WIDTH_MIN;
	private static int MIN_HEIGHT = 125;
	private static int MARGIN = 2;
	private static final int STAGE_COLUMN = 20;

	public WndHeroInfo( HeroClass cl ){

		//TalentsPane은 layout() 중에 부모 체인으로 카메라를 찾으므로 addTab()이 layoutTabbed()보다 먼저여야 함
		addTab(Icons.get(cl), new HeroInfoTab(cl));
		addTab(Icons.get(Icons.TALENT), new TalentInfoTab(cl));

		addTab(Icons.get(Icons.SUBCLASS), new SubclassInfoTab(cl));

		addTab(Icons.get(Icons.MASTERY), new ArmorAbilityInfoTab(cl));

		layoutTabbed(WIDTH);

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

		//각성이나 초월 한 줄: 왼쪽 그림, 설명, 오른쪽 정보 단추. 다음 줄의 위치를 돌려준다
		float addStage(float pos, Image icon, String text, Supplier<Window> info){
			RenderedTextBlock desc = PixelScene.renderTextBlock(text, 6);
			desc.maxWidth(WIDTH - 2*STAGE_COLUMN);
			desc.setPos(STAGE_COLUMN, pos);
			addToBody(desc);

			icon.x = (STAGE_COLUMN - 2 - icon.width())/2;
			icon.y = desc.top() + (desc.height() - icon.height())/2;
			PixelScene.align(icon);
			addToBody(icon);

			IconButton button = new IconButton( Icons.get(Icons.INFO) ){
				@Override
				protected void onClick() {
					Game.scene().addToFront(info.get());
				}
			};
			button.setRect(WIDTH - STAGE_COLUMN, desc.top() + (desc.height() - STAGE_COLUMN)/2, STAGE_COLUMN, STAGE_COLUMN);
			addToBody(button);

			return desc.bottom() + 4*MARGIN;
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
				case ROGUE:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.ARTIFACT_CLOAK),
							new ItemSprite(ItemSpriteSheet.THROWING_KNIFE),
							Icons.get(Icons.STAIRS),
							new ItemSprite(ItemSpriteSheet.DAGGER),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case HEXBLADE:
					icons = new Image[]{ Icons.get(cls),
							new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case GRAVEKEEPER: case GAMBLER: case PIRATE:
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

	//던전 안 영웅 창(WndHero)도 이 탭을 그대로 쓴다
	static class SubclassInfoTab extends InfoTab {

		public SubclassInfoTab( HeroClass cls ){
			super(Messages.get(WndHeroInfo.class, "subclasses"));

			RenderedTextBlock message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "subclasses_msg"), 6);
			message.maxWidth(WIDTH);
			message.setPos(0, 0);
			addToBody(message);

			float pos = message.bottom()+4*MARGIN;

			for (HeroSubClass subClass : cls.subClasses()){
				pos = addStage(pos, new HeroIcon(subClass), subClass.shortDesc(), () -> new WndInfoSubclass(cls, subClass));
			}
			bodyHeight(pos - 4*MARGIN);
		}
	}

	//던전 안 영웅 창(WndHero)도 이 탭을 그대로 쓴다
	static class ArmorAbilityInfoTab extends InfoTab {

		public ArmorAbilityInfoTab(HeroClass cls){
			super(Messages.get(WndHeroInfo.class, "masteries"));

			HeroMastery[] masteries = cls.masteries();

			RenderedTextBlock message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "masteries_msg"), 6);
			message.maxWidth(WIDTH);
			message.setPos(0, 0);
			addToBody(message);

			float pos = message.bottom()+4*MARGIN;

			HeroSubClass lastParent = null;
			for (HeroMastery mastery : masteries){
				HeroSubClass parent = mastery.parentSubClass();
				if (parent != lastParent){
					RenderedTextBlock groupTitle = PixelScene.renderTextBlock(Messages.titleCase(parent.title()), 7);
					groupTitle.hardlight(TITLE_COLOR);
					groupTitle.setPos(0, pos);
					addToBody(groupTitle);
					pos = groupTitle.bottom() + 2*MARGIN;
					lastParent = parent;
				}
				pos = addStage(pos, new HeroIcon(mastery), mastery.shortDesc(), () -> new WndInfoMastery(mastery));
			}
			bodyHeight(pos - 4*MARGIN);
		}
	}

}

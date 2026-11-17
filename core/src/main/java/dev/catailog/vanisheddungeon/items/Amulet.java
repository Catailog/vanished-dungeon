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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.buffs.AionVigil;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.AmuletScene;
import dev.catailog.vanisheddungeon.scenes.EscapeSequence;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.RankingsScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.Game;

import java.io.IOException;
import java.util.ArrayList;

public class Amulet extends Item {
	
	private static final String AC_END = "END";
	
	{
		image = ItemSpriteSheet.AMULET;
		
		unique = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (!Dungeon.level.locked){
			actions.add(AC_END);
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals(AC_END)) {
			promptEscape();
		}
	}

	//부적을 쓸 때와 부적을 들고 1층 위 계단을 오를 때 같은 확인 창을 띄운다
	public static void promptEscape() {
		GameScene.show( new WndOptions( new ItemSprite(ItemSpriteSheet.AMULET),
				Messages.get(Amulet.class, "escape_title"),
				Messages.get(Amulet.class, "escape_desc"),
				Messages.get(Amulet.class, "escape_yes"),
				Messages.get(Amulet.class, "escape_no")){
			@Override
			protected void onSelect(int index) {
				if (index == 0){
					EscapeSequence.start();
				}
			}
		} );
	}

	//순위표가 만들어질 때 이번 판 기록을 읽으므로 기록은 장면을 만들기 전에 남긴다
	public static void escape() {
		Game.switchScene( RankingsScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
				Badges.validateHappyEnd();
				Dungeon.win( Amulet.class );
				Dungeon.deleteGame( GamesInProgress.curSlot, true );
				Badges.saveGlobal();
			}

			@Override
			public void afterCreate() {

			}
		} );
	}
	
	@Override
	public boolean doPickUp(Hero hero, int pos) {
		if (super.doPickUp( hero, pos )) {

			boolean firstPickUp = !Statistics.amuletObtained;
			beginAscension(hero);

			if (firstPickUp) {
				hero.spend(-hero.cooldown());

				//delay with an actor here so pickup behaviour can fully process.
				Actor.add(new Actor(){

					{
						actPriority = VFX_PRIO;
					}

					@Override
					protected boolean act() {
						Actor.remove(this);
						showAmuletScene();
						return false;
					}
				});
			}

			return true;
		} else {
			return false;
		}
	}

	//줍지 않고 부적을 얻은 상태만 만들 때도 쓰므로 엔딩 선택 화면은 doPickUp에서 띄움
	public static void beginAscension(Hero hero) {
		if (hero.buff(AscensionChallenge.class) == null) {
			Buff.affect(hero, AscensionChallenge.class);
			Statistics.highestAscent = 25;
		}

		if (!Statistics.amuletObtained) {
			Statistics.amuletObtained = true;
			Buff.affect(hero, AionVigil.class);
		}
	}

	private void showAmuletScene() {
		Game.switchScene( AmuletScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {

			}

			@Override
			public void afterCreate() {
				Badges.validateVictory();
				Badges.validateChampion(Challenges.activeChallenges());
				try {
					Dungeon.saveAll();
					Badges.saveGlobal();
				} catch (IOException e) {
					VanishedDungeon.reportException(e);
				}
			}
		});
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (Dungeon.hero == null || Dungeon.hero.buff(AscensionChallenge.class) == null){
			desc += "\n\n" + Messages.get(this, "desc_origins");
		} else {
			desc += "\n\n" + Messages.get(this, "desc_ascent");
		}
		desc += "\n\n" + Messages.get(this, "desc_escape");
		desc += "\n\n" + Legacy.rewardRules(Legacy.active(Legacy.Upgrade.BOSS_BONUS));

		return desc;
	}
}

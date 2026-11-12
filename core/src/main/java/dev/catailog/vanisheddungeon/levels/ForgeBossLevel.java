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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.ForgeAnvil;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.RoyalBlacksmith;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Point;

import java.util.ArrayList;

public class ForgeBossLevel extends ArenaHallBossLevel {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
	}

	public static final int anvil;

	public static final int anvilGuardPos;

	static {
		Point c = ARENA.center();
		anvil = c.x + c.y * WIDTH;
		anvilGuardPos = anvil + WIDTH;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	protected Class<?> textClass() {
		return CityLevel.class;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	//입장 확인창이 이미 열려 있거나 렌더 스레드에서 만들어지는 중일 때 다시 띄우지 않게 막음
	//저장 안 함. 로드 후 확인창이 하나 더 뜨는 건 무해하지만, 확인창 도중 저장해서 영원히 막히면 곤란함
	private boolean entryPromptShown = false;

	@Override
	public void occupyCell( Char ch ) {
		if (ch == Dungeon.hero && !fightTriggered && !entryPromptShown && insideArena( ch.pos )) {
			entryPromptShown = true;
			final int returnCell = pointToCell( ENTRY_DOOR );
			//occupyCell은 액터 스레드에서 돌지만(Char.move -> Hero.move) 창을 만들면 텍스트를 측정하고 그건 렌더 스레드가 필요함
			//여기서 직접 만들면 영웅이 문을 지나는 순간 "Text measured from the actor thread!"로 크래시
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					GameScene.show( new WndOptions(
							Icons.get( Icons.WARNING ),
							Messages.get( ForgeBossLevel.class, "title" ),
							Messages.get( ForgeBossLevel.class, "weapon_warning" ),
							Messages.get( ForgeBossLevel.class, "enter_yes" ),
							Messages.get( ForgeBossLevel.class, "enter_no" ) ){
						@Override
						protected void onSelect( int index ) {
							entryPromptShown = false;
							if (index == 0) {
								startFight();
							} else {
								ScrollOfTeleportation.appear( Dungeon.hero, returnCell );
							}
						}
					} );
				}
			} );
		}
		super.occupyCell( ch );
	}

	private void startFight() {
		closeArena();

		ForgeAnvil forgeAnvil = new ForgeAnvil();
		forgeAnvil.pos = anvil;
		GameScene.add( forgeAnvil );

		RoyalBlacksmith boss = new RoyalBlacksmith();
		boss.state = boss.HUNTING;
		boss.pos = anvilGuardPos;
		GameScene.add( boss );
		forgeAnvil.source( boss );
		boss.notice();

		//이 메서드 전체가 확인창 버튼 클릭에서 돌아서 액터 스레드의 일반 턴 주기 밖임
		//Hero.visibleEnemies()는 원래 턴마다 한 번만 갱신되는 캐시라
		//이걸 안 하면 영웅이 실제로 다시 움직일 때까지 위험 표시가 비어 있음
		Dungeon.hero.checkVisibleMobs();

		playBossMusic();
	}

	//모루는 자체 사망이 없음(체력은 겉보기용, ForgeAnvil.damage() 확인)
	//전투가 끝났을 때(unseal())와 보스가 최종 형태에 들어선 순간 둘 다 씀
	//후자는 모루가 영영 사라짐(RoyalBlacksmith.enterFinalForm())
	//DwarfKing.die()가 남은 소환물을 치우는 것과 같은 방식
	public void destroyAnvil() {
		Bestiary.skipCountingEncounters = true;
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
			if (m instanceof ForgeAnvil) {
				m.die( null );
			}
		}
		Bestiary.skipCountingEncounters = false;
	}

	@Override
	public void unseal() {
		super.unseal();
		destroyAnvil();
	}
}

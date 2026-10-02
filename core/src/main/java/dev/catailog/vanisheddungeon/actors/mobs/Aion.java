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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Light;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.items.PocketWatch;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.levels.LastLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.AionSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class Aion extends Mob {

	private static final int FIGHT_VIEW_DISTANCE = 12;
	private static final float RETURN_DELAY = 3f;

	{
		spriteClass = AionSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 600 : 400;
		EXP = 60;
		defenseSkill = 25;

		properties.add( Property.BOSS );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 32;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 12 );
	}

	private static Aion live() {
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Aion && m.isAlive()) return (Aion) m;
		}
		return null;
	}

	public static boolean fightActive() {
		return live() != null;
	}

	public static boolean[] fightRoom() {
		Aion boss = live();
		if (boss == null || !(Dungeon.level instanceof LastLevel)) return null;
		return ((LastLevel) Dungeon.level).arenaZone();
	}

	public static void begin() {
		if (!(Dungeon.level instanceof LastLevel) || fightActive()) return;

		LastLevel level = (LastLevel) Dungeon.level;
		if (!level.hasArena()) return;

		level.revealArena();

		Aion boss = new Aion();
		boss.pos = LastLevel.ARENA_CENTER;
		boss.state = boss.HUNTING;
		GameScene.add( boss );

		sendHero( LastLevel.ARENA_HERO_START );

		//시야 거리를 먼저 설정. 영웅이 도착하면서 둘러보는데, 안 하면 다음 걸음까지 마지막 층의 평소 몇 칸만 보임
		onFightEntered();
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				playMusic();
			}
		} );

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();

		Camera.main.shake( 3, 0.5f );
		GLog.n( Messages.get( Aion.class, "begin" ) );
		boss.yell( Messages.get( boss, "intro" ) );
	}

	//싸움이 화면에 있는 동안 항상 참이어야 하는 설정 모음
	//저장되지 않아서 싸움 중 세이브를 불러온 뒤에도 다시 실행함
	public static void onFightEntered() {
		Aion boss = live();
		if (boss == null) return;

		Dungeon.level.seal();
		BossHealthBar.assignBoss( boss );
		Dungeon.hero.viewDistance = Math.max( Dungeon.hero.viewDistance, FIGHT_VIEW_DISTANCE );
	}

	public static void endFightForGood() {
		Aion boss = live();
		if (boss == null) return;

		Statistics.aionDone = true;
		Dungeon.level.mobs.remove( boss );
		Actor.remove( boss );
		Dungeon.level.unseal();
	}

	public static void playMusic() {
		Music.INSTANCE.play( Assets.Music.HALLS_BOSS, true );
	}

	private static void restoreHeroView() {
		Light light = Dungeon.hero.buff( Light.class );
		Dungeon.hero.viewDistance = light == null
				? Dungeon.level.viewDistance
				: Math.max( Light.DISTANCE, Dungeon.level.viewDistance );
	}

	//순간이동 주문서와 같은 동작인데, 도착지까지 걸어갈 수 있는지 검사는 뺌
	//아레나는 어디와도 이어지지 않아서
	private static void sendHero( int cell ) {
		ScrollOfTeleportation.appear( Dungeon.hero, cell );
		Dungeon.level.occupyCell( Dungeon.hero );
		Buff.detach( Dungeon.hero, Roots.class );
		Dungeon.observe();
		GameScene.updateFog();
	}

	@Override
	public void die( Object cause ) {
		Statistics.aionDone = true;

		GameScene.bossSlain();
		super.die( cause );

		Dungeon.level.unseal();

		Actor.addDelayed( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				returnHero();
				return true;
			}
		}, RETURN_DELAY );

		GLog.p( Messages.get( this, "victory" ) );
		yell( Messages.get( this, "defeated" ) );
	}

	private static void returnHero() {
		sendHero( LastLevel.AMULET_POS );
		Dungeon.level.drop( new PocketWatch(), LastLevel.AMULET_POS ).sprite.drop();
		restoreHeroView();
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.end();
			}
		} );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		BossHealthBar.assignBoss( this );
	}
}

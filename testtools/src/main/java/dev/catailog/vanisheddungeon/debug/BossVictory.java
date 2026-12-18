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

package dev.catailog.vanisheddungeon.debug;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Antlion;
import dev.catailog.vanisheddungeon.actors.mobs.DM300;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.HornChief;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Pylon;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.actors.mobs.YogDzewa;
import dev.catailog.vanisheddungeon.actors.mobs.YogFist;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.levels.PrisonBossLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

//보스를 그냥 지우지 않고, 마지막 일격 직전의 상태로 맞춘 뒤 보스의 처치 함수를 불러
//전리품, 층 봉쇄 풀림, 출구, 점수와 배지가 실제로 이긴 것과 같게 한다
public final class BossVictory {

	private BossVictory() {}

	//체력이 0이 되어도 마지막 단계 전에는 살아 있는 것으로 치는 보스가 있어, 마지막 단계로 넘긴 뒤 쓰러뜨린다.
	//먼저 맞는 것을 쓰므로 요그제바가 그 주먹보다 앞에 온다
	private static final Map<Class<? extends Mob>, Consumer<Mob>> FINISHERS = new LinkedHashMap<>();
	static {
		FINISHERS.put( YogDzewa.class, BossVictory::finishYog );
		FINISHERS.put( DM300.class, BossVictory::finishDM300 );
		FINISHERS.put( Antlion.class, boss -> {
			if ((int) get( boss, Antlion.class, "phase" ) < 3) invoke( boss, Antlion.class, "enterPhase", 3 );
			slay( boss );
		} );
		FINISHERS.put( DwarfKing.class, boss -> {
			set( boss, DwarfKing.class, "phase", 3 );
			slay( boss );
		} );
		FINISHERS.put( HornChief.class, boss -> {
			set( boss, HornChief.class, "inFinalBracket", true );
			slay( boss );
		} );
		FINISHERS.put( GorgonMerchant.class, BossVictory::finishGorgon );
		FINISHERS.put( Moirai.class, BossVictory::finishMoirai );
	}

	//싸우는 중인 보스가 없으면 거짓
	public static boolean winNow() {
		if (!Dungeon.level.locked) return refuse();

		if (Dungeon.level instanceof PrisonBossLevel) {
			finishTengu( (PrisonBossLevel) Dungeon.level );
			return won( Messages.get( Tengu.class, "name" ) );
		}

		//스민테우스와 싸울 때처럼 같은 층에 싸우지 않는 보스가 함께 있을 수 있어, 체력바에 걸린 보스가 먼저다
		Mob boss = BossHealthBar.boss();
		if (boss == null || !isBoss( boss )) boss = anyBoss();
		if (boss == null) return refuse();

		String name = boss.name();
		finisher( boss ).accept( boss );
		return won( name );
	}

	private static Consumer<Mob> finisher( Mob boss ) {
		for (Map.Entry<Class<? extends Mob>, Consumer<Mob>> finisher : FINISHERS.entrySet()) {
			if (finisher.getKey().isInstance( boss )) return finisher.getValue();
		}
		return BossVictory::slay;
	}

	private static Mob anyBoss() {
		for (Class<? extends Mob> kind : FINISHERS.keySet()) {
			Mob boss = find( kind );
			if (boss != null) return boss;
		}
		return find( Mob.class );
	}

	private static boolean refuse() {
		GLog.w( Messages.get( BossVictory.class, "no_fight" ) );
		return false;
	}

	private static boolean won( String name ) {
		GLog.p( Messages.get( BossVictory.class, "won", Messages.titleCase( name ) ) );
		return true;
	}

	private static Mob find( Class<? extends Mob> kind ) {
		for (Mob m : Dungeon.level.mobs) {
			if (kind.isInstance( m ) && isBoss( m )) return m;
		}
		return null;
	}

	private static boolean isBoss( Mob m ) {
		return m.properties().contains( Char.Property.BOSS ) && !m.properties().contains( Char.Property.BOSS_MINION );
	}

	private static void slay( Mob boss ) {
		boss.HP = 0;
		boss.die( Dungeon.hero );
	}

	//층의 진행 함수가 감옥 안 첫 싸움, 함정 미로, 마지막 싸움, 승리를 차례로 바꾸고, 마지막 단계에서 텐구를 쓰러뜨린다
	private static void finishTengu( PrisonBossLevel prison ) {
		for (int step = 0; step < PrisonBossLevel.State.values().length && prison.state() != PrisonBossLevel.State.WON; step++) {
			if (prison.state() == PrisonBossLevel.State.FIGHT_ARENA) {
				for (Mob m : prison.mobs) {
					if (m instanceof Tengu) m.HP = 0;
				}
			}
			prison.progress();
		}
	}

	//마지막 주먹이 쓰러지면 요그제바가 마지막 단계로 넘어간다
	private static void finishYog( Mob yog ) {
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m instanceof YogFist) slay( m );
		}
		set( yog, YogDzewa.class, "phase", 5 );
		slay( yog );
	}

	//켤 기둥을 다 켜고 부숴야 쓰러질 수 있다. 기둥을 켜야 생기는 기둥 에너지를 층의 봉쇄 풀기가 지우므로 건너뛰지 않는다
	private static void finishDM300( Mob boss ) {
		DM300 dm = (DM300) boss;
		for (int pylon = 0; pylon <= dm.totalPylonsToActivate(); pylon++) {
			if (!dm.isSupercharged()) {
				if (dm.pylonsActivated >= dm.totalPylonsToActivate()) break;
				dm.supercharge();
			}
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (m instanceof Pylon && m.alignment == Char.Alignment.ENEMY) slay( m );
			}
		}
		slay( dm );
	}

	//상인은 맞지 않고, 이어진 석상이 모두 쓰러지면 쓰러진다
	private static void finishGorgon( Mob boss ) {
		GorgonMerchant gorgon = (GorgonMerchant) boss;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m instanceof GorgonMerchant.LinkedStatue && ((GorgonMerchant.LinkedStatue) m).linkedTo( gorgon )) slay( m );
		}
		if (Dungeon.level.mobs.contains( gorgon )) slay( gorgon );
	}

	//체력 구간마다 다음 자매로 바뀌므로, 구간 끝까지 깎기를 거듭해 마지막 자매를 쓰러뜨린다
	private static void finishMoirai( Mob boss ) {
		for (int hit = 0; hit < MOIRAI_HITS && boss.isAlive(); hit++) {
			boss.damage( boss.HP, Dungeon.hero );
		}
		if (boss.isAlive()) slay( boss );
	}

	private static final int MOIRAI_HITS = 50;

	//마지막 단계는 보스 안에서만 바뀌어 밖에서 고를 길이 없다
	private static Object get( Object owner, Class<?> type, String name ) {
		try {
			return field( type, name ).get( owner );
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException( e );
		}
	}

	private static void set( Object owner, Class<?> type, String name, Object value ) {
		try {
			field( type, name ).set( owner, value );
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException( e );
		}
	}

	private static Field field( Class<?> type, String name ) throws NoSuchFieldException {
		Field f = type.getDeclaredField( name );
		f.setAccessible( true );
		return f;
	}

	private static void invoke( Object owner, Class<?> type, String name, int arg ) {
		try {
			Method m = type.getDeclaredMethod( name, int.class );
			m.setAccessible( true );
			m.invoke( owner, arg );
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException( e );
		}
	}
}

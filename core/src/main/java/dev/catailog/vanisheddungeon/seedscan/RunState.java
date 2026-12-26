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

package dev.catailog.vanisheddungeon.seedscan;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Ghost;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Wandmaker;
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.quest.CeremonialCandle;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.SparseArray;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

//판 하나를 이루는 정적 값들을 만들 때의 모습으로 되돌린다. 저장 파일을 거치지 않아 열린 판이 없을 때도 쓸 수 있다.
//일지, 배지, 유산처럼 판을 넘어 남는 기록은 넣지 않는다. 빌려 쓰는 사이 다른 스레드가 늘린 기록을 지우게 된다
final class RunState {

	private static final Class<?>[] HOLDERS = {
			Dungeon.class, Dungeon.LimitedDrops.class, Statistics.class, Actor.class, Notes.class,
			Generator.class, Generator.Category.class, Scroll.class, Potion.class, Ring.class,
			SpecialRoom.class, SecretRoom.class, ElementalOrb.class, ForgeOrb.class, EscapeCrystal.class,
			Ghost.Quest.class, Wandmaker.Quest.class, Blacksmith.Quest.class, Imp.Quest.class,
			CeremonialCandle.class, PathFinder.class
	};

	private interface Step {
		void run() throws IllegalAccessException;
	}

	private final List<Step> steps = new ArrayList<>();
	private final Bundle legacy = new Bundle();

	RunState() {
		Legacy.storeRun( legacy );
		try {
			for (Class<?> holder : HOLDERS) {
				keep( holder, null );
				if (holder.isEnum()) {
					for (Object constant : holder.getEnumConstants()) keep( holder, constant );
				}
			}
		} catch (IllegalAccessException e) {
			throw new IllegalStateException( e );
		}
	}

	void restore() {
		try {
			for (Step step : steps) step.run();
		} catch (IllegalAccessException e) {
			throw new IllegalStateException( e );
		}
		Legacy.restoreRun( legacy );
	}

	//owner가 null이면 정적 값, 아니면 그 enum 상수의 값
	private void keep( Class<?> holder, Object owner ) throws IllegalAccessException {
		for (Field field : holder.getDeclaredFields()) {
			if (field.isSynthetic() || Modifier.isStatic( field.getModifiers() ) != (owner == null)) continue;
			field.setAccessible( true );
			Object value = field.get( owner );
			if (!Modifier.isFinal( field.getModifiers() )) steps.add( () -> field.set( owner, value ) );
			keepContents( value );
		}
	}

	//비우거나 고쳐 쓰는 목록은 같은 객체에 내용을 되돌린다
	@SuppressWarnings("unchecked")
	private void keepContents( Object value ) {
		if (value instanceof Collection) {
			Collection<Object> all = (Collection<Object>) value;
			List<Object> copy = new ArrayList<>( all );
			steps.add( () -> {
				if (new ArrayList<>( all ).equals( copy )) return;
				all.clear();
				all.addAll( copy );
			} );
		} else if (value instanceof Map) {
			Map<Object, Object> all = (Map<Object, Object>) value;
			List<Object[]> copy = new ArrayList<>();
			for (Map.Entry<Object, Object> entry : all.entrySet()) copy.add( new Object[]{ entry.getKey(), entry.getValue() } );
			steps.add( () -> {
				all.clear();
				for (Object[] entry : copy) all.put( entry[0], entry[1] );
			} );
			for (Object[] entry : copy) keepContents( entry[1] );
		} else if (value instanceof SparseArray) {
			SparseArray<Object> all = (SparseArray<Object>) value;
			int[] keys = all.keyArray();
			Object[] copy = new Object[keys.length];
			for (int i = 0; i < keys.length; i++) copy[i] = all.get( keys[i] );
			steps.add( () -> {
				all.clear();
				for (int i = 0; i < keys.length; i++) all.put( keys[i], copy[i] );
			} );
		} else if (value != null && value.getClass().isArray()) {
			int length = java.lang.reflect.Array.getLength( value );
			Object copy = java.lang.reflect.Array.newInstance( value.getClass().getComponentType(), length );
			System.arraycopy( value, 0, copy, 0, length );
			steps.add( () -> System.arraycopy( copy, 0, value, 0, length ) );
			if (value instanceof Object[]) {
				for (Object inner : (Object[]) value) keepContents( inner );
			}
		}
	}
}

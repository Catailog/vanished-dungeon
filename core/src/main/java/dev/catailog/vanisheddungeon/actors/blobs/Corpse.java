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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.actors.buffs.ShownTurns;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.particles.SoulParticle;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.CellTurns;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.SkeletonSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import com.watabou.utils.PathFinder;

//몬스터가 묘지기에게 남기는 잔해. 퍼지지 않음. 칸의 값은 가장 오래 남는 시체의
//남은 턴 수. 시체는 칸에 쌓이고 각자 남은 시간이 있으며, 한 번에 하나씩 모음.
//그 위에 서서 자신을 탭하면 망자의 서에 모음.
public class Corpse extends Blob implements CellTurns.Source {

	public static final int BASE_TURNS = 3;

	private static class Body {
		int turns;
		Class<? extends CharSprite> look;

		Body( int turns, Class<? extends CharSprite> look ) {
			this.turns = turns;
			this.look = look;
		}
	}

	private final HashMap<Integer, ArrayList<Body>> stacks = new HashMap<>();

	public int lookCell = -1;

	private void refresh( int cell ) {
		ArrayList<Body> bodies = stacks.get( cell );
		int top = 0;
		if (bodies != null) {
			for (Body body : bodies) top = Math.max( top, body.turns );
		}
		if (cur == null) return;
		volume += top - cur[cell];
		cur[cell] = top;
		if (bodies != null && bodies.isEmpty()) stacks.remove( cell );
	}

	//칸의 시체들. 몸 없이 값만 있으면 시체가 쌓이기 전 세이브에서 온 것
	private ArrayList<Body> bodiesOn( int cell ) {
		ArrayList<Body> bodies = stacks.get( cell );
		if (bodies == null) {
			bodies = new ArrayList<>();
			if (cur != null && cur[cell] > 0) bodies.add( new Body( cur[cell], null ) );
			stacks.put( cell, bodies );
		}
		return bodies;
	}

	public static int maxTurns() {
		return BASE_TURNS + GravekeeperTalents.embalmingTurns();
	}

	@Override
	public int turnsAt( int cell ) {
		if (cur == null || cur[cell] <= 0) return 0;
		ArrayList<Body> bodies = stacks.get( cell );
		if (bodies == null || bodies.isEmpty()) return cur[cell];
		int soonest = bodies.get( 0 ).turns;
		for (Body body : bodies) soonest = Math.min( soonest, body.turns );
		return soonest;
	}

	public Buff turnsBuff( int cell ) {
		int turns = turnsAt( cell );
		return turns > 0 ? ShownTurns.vanishing( turns, maxTurns() ) : null;
	}

	public static int countAt( int cell ) {
		Corpse corpse = at( cell );
		return corpse == null ? 0 : corpse.bodiesOn( cell ).size();
	}

	public Image look() {
		ArrayList<Body> bodies = bodiesOn( lookCell );
		Class<? extends CharSprite> sprite = bodies.isEmpty() ? null : bodies.get( bodies.size() - 1 ).look;
		if (sprite != null) {
			try {
				return Reflection.newInstance( sprite ).lieDead();
			} catch (RuntimeException e) {
			}
		}
		return new ItemSprite( ItemSpriteSheet.BONES );
	}

	private static final String BODY_CELLS = "body_cells";
	private static final String BODY_TURNS = "body_turns";
	private static final String BODY_LOOKS = "body_looks";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		int count = 0;
		for (ArrayList<Body> bodies : stacks.values()) count += bodies.size();
		int[] cells = new int[count];
		int[] turns = new int[count];
		String[] looks = new String[count];
		int i = 0;
		for (Map.Entry<Integer, ArrayList<Body>> stack : stacks.entrySet()) {
			for (Body body : stack.getValue()) {
				cells[i] = stack.getKey();
				turns[i] = body.turns;
				looks[i++] = body.look == null ? "" : body.look.getName();
			}
		}
		bundle.put( BODY_CELLS, cells );
		bundle.put( BODY_TURNS, turns );
		bundle.put( BODY_LOOKS, looks );
	}

	@SuppressWarnings("unchecked")
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (!bundle.contains( BODY_CELLS )) return;
		int[] cells = bundle.getIntArray( BODY_CELLS );
		int[] turns = bundle.getIntArray( BODY_TURNS );
		String[] looks = bundle.getStringArray( BODY_LOOKS );
		for (int i = 0; i < cells.length && i < turns.length && i < looks.length; i++) {
			Class<?> look = looks[i].isEmpty() ? null : Reflection.forName( looks[i] );
			ArrayList<Body> bodies = stacks.get( cells[i] );
			if (bodies == null) stacks.put( cells[i], bodies = new ArrayList<>() );
			bodies.add( new Body( turns[i], (Class<? extends CharSprite>) look ) );
		}
	}

	{
		//그릴 칸은 아래 팩토리가 정하므로 속삭이는 망자가 벽 너머 시체도 보여 줄 수 있음
		alwaysVisible = true;
	}

	@Override
	protected void evolve() {
		int width = Dungeon.level.width();
		for (int i = area.top - 1; i <= area.bottom; i++) {
			for (int j = area.left - 1; j <= area.right; j++) {
				int cell = j + i * width;
				if (Dungeon.level.insideMap( cell )) {
					int value = 0;
					if (cur[cell] > 0) {
						ArrayList<Body> bodies = bodiesOn( cell );
						for (Iterator<Body> it = bodies.iterator(); it.hasNext(); ) {
							Body body = it.next();
							if (--body.turns <= 0) it.remove();
							else value = Math.max( value, body.turns );
						}
						if (bodies.isEmpty()) stacks.remove( cell );
					}
					off[cell] = value;
					volume += value;
				}
			}
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		final Emitter.Factory souls = SoulParticle.FACTORY;
		emitter.pour( new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				int cell = (int)(x / DungeonTilemap.SIZE) + (int)(y / DungeonTilemap.SIZE) * Dungeon.level.width();
				if (cell < 0 || cell >= Dungeon.level.length()) return;
				if (Dungeon.level.heroFOV[cell] || GravekeeperTalents.whispered( cell )) {
					souls.emit( emitter, index, x, y );
				}
			}

			@Override
			public boolean lightMode() {
				return souls.lightMode();
			}
		}, 0.4f );
	}

	public String name() {
		return Messages.get(this, "name");
	}

	public String desc() {
		return Messages.get(this, "desc");
	}

	public static Corpse at( int cell ) {
		for (Class<? extends Blob> type : new Class[]{ Corpse.class, ConjuredCorpse.class }) {
			Blob blob = Dungeon.level.blobs.get( type );
			if (blob != null && blob.volume > 0 && blob.cur != null && blob.cur[cell] > 0) {
				return (Corpse) blob;
			}
		}
		return null;
	}

	public static boolean hasAt( int cell ) {
		return volumeAt( cell, Corpse.class ) > 0 || volumeAt( cell, ConjuredCorpse.class ) > 0;
	}

	public static boolean nearCorpse( int cell ) {
		for (int offset : PathFinder.NEIGHBOURS9) {
			int c = cell + offset;
			if (c >= 0 && c < Dungeon.level.length() && hasAt( c )) {
				return true;
			}
		}
		return false;
	}

	public static boolean spawn( int cell, boolean conjured ) {
		return spawn( cell, conjured, null );
	}

	public static boolean spawn( int cell, boolean conjured, Class<? extends CharSprite> look ) {
		if (cell < 0 || cell >= Dungeon.level.length() || Dungeon.level.solid[cell]) return false;
		int turns = maxTurns();
		//시체보다 먼저 동작하는 액터의 턴에 만들면 (영웅의 타격) 영웅이 보기도 전에 한 턴이 깎임.
		//그만큼 더해서 영웅 턴 기준으로 똑같이 유지되게 함
		if (Actor.processing() && Actor.curActorPriority() > BLOB_PRIO) turns++;
		Class<? extends Blob> type = conjured ? ConjuredCorpse.class : Corpse.class;
		//게임에 추가해야 이 층에서도 바로 그려지고 사라짐. 층을 다시 불러올 때만이 아님
		//묘지기가 만든 시체는 해골의 몸이라 다른 데서는 보이지 않음
		if (conjured && look == null) {
			look = SkeletonSprite.class;
			GameScene.addCorpseBody( SkeletonSprite.class, cell );
		}
		Corpse corpse = (Corpse) Blob.seed( cell, 0, type );
		corpse.bodiesOn( cell ).add( new Body( turns, look ) );
		corpse.refresh( cell );
		GameScene.add( corpse );
		return true;
	}

	public static Class<? extends Blob> take( int cell ) {
		for (Class<? extends Blob> type : new Class[]{ Corpse.class, ConjuredCorpse.class }) {
			Blob blob = Dungeon.level.blobs.get( type );
			if (blob != null && blob.volume > 0 && blob.cur != null && blob.cur[cell] > 0) {
				Corpse corpse = (Corpse) blob;
				ArrayList<Body> bodies = corpse.bodiesOn( cell );
				Body oldest = bodies.get( 0 );
				for (Body body : bodies) {
					if (body.turns < oldest.turns) oldest = body;
				}
				bodies.remove( oldest );
				corpse.refresh( cell );
				return type;
			}
		}
		return null;
	}
}

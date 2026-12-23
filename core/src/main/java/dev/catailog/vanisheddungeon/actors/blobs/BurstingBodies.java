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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.mobs.BurstsAfterDeath;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.BurstingSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

//이미 죽었지만 곧 터질 몸. 층의 몬스터가 아니라서 칸을 막지 않고 표적도 되지 않는다. 칸의 값은 그 칸의 몸 수
public class BurstingBodies extends Blob {

	//몸마다 죽은 때가 달라 저마다 제 시각에 터진다
	public static class Body extends Actor {

		{
			actPriority = MOB_PRIO;
		}

		private Mob mob;
		private int cell;

		private void lieFor( int turns ) {
			postpone( turns );
		}

		@Override
		protected boolean act() {
			BurstingBodies all = (BurstingBodies) Dungeon.level.blobs.get( BurstingBodies.class );
			if (all != null) all.drop( this );
			if (mob.sprite instanceof BurstingSprite) ((BurstingSprite) mob.sprite).burst();
			((BurstsAfterDeath) mob).burst( cell );
			return true;
		}

		private static final String MOB  = "mob";
		private static final String CELL = "cell";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( MOB, mob );
			bundle.put( CELL, cell );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			mob = (Mob) bundle.get( MOB );
			cell = bundle.getInt( CELL );
		}
	}

	//턴 스레드가 바꾸는 동안에도 칸을 조사하는 화면이 읽는다
	private final List<Body> bodies = new CopyOnWriteArrayList<>();

	public static void leave( Mob mob, int turns ) {
		BurstingBodies all = Blob.seed( mob.pos, 1, BurstingBodies.class );
		GameScene.add( all );

		Body body = new Body();
		body.mob = mob;
		body.cell = mob.pos;
		all.bodies.add( body );
		Actor.add( body );
		body.lieFor( turns );

		((BurstsAfterDeath) mob).onPrimed( mob.pos );
		if (Dungeon.level.heroFOV[mob.pos]) {
			GLog.w( ((BurstsAfterDeath) mob).burstWarning() );
			Dungeon.hero.interrupt();
		}
	}

	private void drop( Body body ) {
		Actor.remove( body );
		if (bodies.remove( body ) && cur != null && cur[body.cell] > 0) {
			cur[body.cell]--;
			volume--;
		}
	}

	@Override
	public boolean act() {
		spend( TICK );
		return true;
	}

	@Override
	protected void onAdd() {
		for (Body body : bodies) Actor.add( body );
	}

	@Override
	protected void onRemove() {
		for (Body body : bodies) Actor.remove( body );
	}

	@Override
	public void clear( int cell ) {
		for (Body body : bodies) {
			if (body.cell == cell) drop( body );
		}
	}

	@Override
	public void fullyClear() {
		for (Body body : bodies) drop( body );
		super.fullyClear();
	}

	@Override
	public void moved( int from, int to ) {
		for (Body body : bodies) {
			if (body.cell == from) body.cell = to;
		}
	}

	@Override
	public ArrayList<Lying> lyingAll( int cell ) {
		ArrayList<Lying> all = new ArrayList<>();
		for (Body body : bodies) {
			if (body.cell == cell) all.add( lying( body.mob ) );
		}
		return all;
	}

	private static Lying lying( Mob mob ) {
		return new Lying() {
			@Override
			public String name() {
				return mob.name();
			}

			@Override
			public String desc() {
				return mob.description();
			}

			@Override
			public Image look() {
				return mob.sprite();
			}
		};
	}

	//화면을 새로 만들면 몬스터 목록에 없는 몸은 여기서 다시 그린다
	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		for (Body body : bodies) GameScene.addBurstingBody( body.mob, body.cell );
	}

	private static final String BODIES = "bodies";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BODIES, bodies );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		bodies.clear();
		for (Bundlable body : bundle.getCollection( BODIES )) {
			if (body instanceof Body && ((Body) body).mob instanceof BurstsAfterDeath) bodies.add( (Body) body );
		}
	}
}

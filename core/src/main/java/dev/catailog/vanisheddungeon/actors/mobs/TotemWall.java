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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Corrosion;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.TotemWallSprite;
import com.watabou.utils.PathFinder;

public class TotemWall extends Mob {

	{
		spriteClass = TotemWallSprite.class;

		HP = HT = 1;
		defenseSkill = 0;

		EXP = 0;

		alignment = Alignment.ENEMY;
		state = PASSIVE;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.INORGANIC );
	}

	public static class Life extends FlavourBuff {

		@Override
		public boolean act() {
			Char wall = target;
			detach();
			if (wall instanceof TotemWall && wall.isAlive()) {
				((TotemWall) wall).crumble();
			}
			return true;
		}
	}

	public static TotemWall raise( int cell, float lifetime ) {
		TotemWall wall = new TotemWall();
		wall.pos = cell;
		GameScene.add( wall );
		Buff.prolong( wall, Life.class, lifetime );

		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.get( cell ).burst( Speck.factory( Speck.DUST ), 5 );
		}

		//몬스터가 걸어 들어온 것처럼 칸을 차지함. 풀은 밟히고, 함정은 터지고,
		//문은 열리고(벽이 사라져도 열린 채), 식물은 발동함
		Dungeon.level.occupyCell( wall );
		return wall;
	}

	@Override
	protected boolean act() {
		if (fireNearby()) {
			crumble();
			return true;
		}

		spend( TICK );
		return true;
	}

	private boolean fireNearby() {
		Blob fire = Dungeon.level.blobs.get( Fire.class );
		if (fire == null || fire.volume <= 0) return false;

		for (int offset : PathFinder.NEIGHBOURS9) {
			int cell = pos + offset;
			if (cell >= 0 && cell < Dungeon.level.length() && fire.cur[cell] > 0) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		return false;
	}

	@Override
	public boolean showsHealthBar() {
		return false;
	}

	@Override
	public boolean isFoe() {
		return false;
	}

	@Override
	public boolean add( Buff buff ) {
		return (buff instanceof Life || buff instanceof Corrosion) && super.add( buff );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (dmg >= 0 && isAlive()) {
			crumble();
		}
	}

	private void crumble() {
		die( null );
	}

	@Override
	public void die( Object cause ) {
		destroy();
		if (sprite != null) {
			sprite.die();
		}
	}

	@Override
	public float spawningWeight() {
		return 0;
	}
}

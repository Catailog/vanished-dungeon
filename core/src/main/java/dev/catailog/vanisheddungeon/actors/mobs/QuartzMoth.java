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
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.MagicMissile;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.QuartzMiningLevel;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.QuartzMothSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

public class QuartzMoth extends CrystalWisp {

	{
		baseSpeed = 2f;

		WANDERING = new Wandering();

		properties.remove( Property.INORGANIC );
		properties.add( Property.INSECT );
	}

	private static final float DAZZLED_SPEED = 0.5f;
	private static final float DAZZLED_AIM = 0.5f;

	public QuartzMoth(){
		super();
		spriteClass = QuartzMothSprite.class;
	}

	private boolean dazzled(){
		return Dungeon.level instanceof QuartzMiningLevel && ((QuartzMiningLevel) Dungeon.level).isLit( pos );
	}

	@Override
	public float speed() {
		return dazzled() ? super.speed() * DAZZLED_SPEED : super.speed();
	}

	@Override
	public int attackSkill( Char target ) {
		return dazzled() ? Math.round( super.attackSkill( target ) * DAZZLED_AIM ) : super.attackSkill( target );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return Dungeon.level.adjacent( pos, enemy.pos );
	}

	@Override
	public void die( Object cause ) {
		int from = pos;
		super.die( cause );
		if (Dungeon.level instanceof QuartzMiningLevel && sprite != null && sprite.parent != null){
			sprite.parent.add( new Flare( from ) );
		}
	}

	public static class Flare extends Gizmo {

		private static final float CELLS_PER_SECOND = MagicMissile.SPEED / DungeonTilemap.SIZE;

		private final int fromX, fromY;
		private final int[] reached = new int[8];
		private float time = 0;

		public Flare( int from ){
			fromX = from % Dungeon.level.width();
			fromY = from / Dungeon.level.width();
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			int reach = (int) (time * CELLS_PER_SECOND);
			Level level = Dungeon.level;
			boolean going = false;
			for (int d = 0; d < 8; d++){
				int dx = BEAM_X[d], dy = BEAM_Y[d];
				while (reached[d] >= 0 && reached[d] < reach){
					int x = fromX + dx * (reached[d] + 1);
					int y = fromY + dy * (reached[d] + 1);
					if (x < 0 || y < 0 || x >= level.width() || y >= level.height()){
						reached[d] = -1;
						break;
					}
					int cell = x + y * level.width();
					boolean open = light( level, cell );
					GameScene.updateFog( cell, open ? 2 : 1 );
					CellEmitter.center( cell ).burst( Speck.factory( Speck.LIGHT ), 2 );
					reached[d] = open ? reached[d] + 1 : -1;
				}
				if (reached[d] >= 0) going = true;
			}
			if (!going) killAndErase();
		}

		//빛줄기가 멈추는 벽 칸은 그 칸만 드러내 벽 너머를 비추지 않는다
		static boolean light( Level level, int cell ){
			if (level.solid[cell]){
				map( level, cell );
				return false;
			}
			int x = cell % level.width(), y = cell / level.width();
			for (int ny = Math.max( 0, y - 1 ); ny <= Math.min( level.height() - 1, y + 1 ); ny++){
				for (int nx = Math.max( 0, x - 1 ); nx <= Math.min( level.width() - 1, x + 1 ); nx++){
					map( level, nx + ny * level.width() );
				}
			}
			return true;
		}

		private static void map( Level level, int cell ){
			if (level.discoverable[cell]) level.mapped[cell] = true;
		}
	}

	private static final int[] BEAM_X = {-1, 0, 1, 1, 1, 0, -1, -1};
	private static final int[] BEAM_Y = {-1, -1, -1, 0, 1, 1, 1, 0};

	protected class Wandering extends Mob.Wandering {

		@Override
		protected int randomDestination() {
			if (Dungeon.level instanceof QuartzMiningLevel){
				int lantern = ((QuartzMiningLevel) Dungeon.level).randomLitLantern();
				if (lantern != -1) return lantern;
			}
			return super.randomDestination();
		}
	}
}

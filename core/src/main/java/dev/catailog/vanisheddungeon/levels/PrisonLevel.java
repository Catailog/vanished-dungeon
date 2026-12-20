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
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.WindParticle;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

public class PrisonLevel extends PrisonGroundsLevel {

	{
		color1 = 0x67933d;
		color2 = 0x7a924c;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_PRISON;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		addPrisonVisuals(this, visuals);
		return visuals;
	}

	public static void addPrisonVisuals(Level level, Group group){
		for (int i=0; i < level.length(); i++) {
			if (level.map[i] == Terrain.WALL_DECO) {
				group.add( new Torch( i ) );
			}
			//alt deco is a chasm visual in the prison
			if (level.map[i] == Terrain.REGION_DECO_ALT) {
				group.add( new WindParticle.Wind( i ) );
			}
		}
	}

	//쇠공은 폭발에도 버틴다
	@Override
	protected boolean breakableTerrain( int terrain ) {
		return terrain != Terrain.STATUE && super.breakableTerrain( terrain );
	}

	@Override
	protected boolean flamableTerrain( int terrain ) {
		return terrain == Terrain.STATUE_SP || super.flamableTerrain( terrain );
	}

	@Override
	public void shatter( int cell ) {
		boolean weaponRack = map[cell] == Terrain.REGION_DECO;
		super.shatter( cell );
		if (weaponRack) dropSeeded( cell, PrisonLevel::weaponRackLoot );
	}

	private static final float WEAPON_RACK_DROP = 0.05f;

	static Item weaponRackLoot( float roll ) {
		return roll < WEAPON_RACK_DROP ? Generator.randomUsingDefaults( Generator.Category.WEAPON ) : null;
	}

	public static class Torch extends Emitter {

		private int pos;

		public Torch( int pos ) {
			super();

			this.pos = pos;

			PointF p = DungeonTilemap.tileCenterToWorld( pos );
			pos( p.x - 1, p.y + 2, 2, 0 );

			pour( FlameParticle.FACTORY, 0.15f );

			add( new Halo( 12, 0xFFFFCC, 0.4f ).point( p.x, p.y + 1 ) );
		}

		@Override
		public void update() {
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}
}

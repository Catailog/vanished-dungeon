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

package dev.catailog.vanisheddungeon.items.bombs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Electricity;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.Recharging;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Lightning;
import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ShockBomb extends Bomb {

	public static final float PARALYSIS = 2f;
	public static final float RECHARGE_TURNS = 10f;
	//물 위에 선 대상에게서 전기가 건너뛰는 거리. 번개 마법 막대와 같다
	public static final int WATER_ARC = 2;

	{
		image = ItemSpriteSheet.SHOCK_BOMB;
	}

	@Override
	protected int explosionRange() {
		return 2;
	}

	@Override
	public void explode( int cell ) {
		super.explode( cell );

		ArrayList<Char> struck = new ArrayList<>();
		boolean[] area = effectArea( cell );
		for (int i = 0; i < area.length; i++) {
			Char ch = area[i] ? Actor.findChar( i ) : null;
			if (ch != null) struck.add( ch );
		}
		for (int k = 0; k < struck.size(); k++) {
			Char from = struck.get( k );
			if (!Dungeon.level.water[from.pos] || from.flying) continue;
			for (Char ch : Actor.chars()) {
				if (!struck.contains( ch ) && Dungeon.level.water[ch.pos] && !ch.flying
						&& Dungeon.level.distance( from.pos, ch.pos ) <= WATER_ARC) {
					struck.add( ch );
				}
			}
		}

		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		for (Char ch : struck) {
			if (!ch.isAlive()) continue;
			int damage = Math.round( Random.NormalIntRange( 4 + Dungeon.scalingDepth(), 12 + 3 * Dungeon.scalingDepth() ) / 4f );
			ch.damage( damage, new Electricity() );
			if (ch.isAlive()) Buff.prolong( ch, Paralysis.class, PARALYSIS );
			if (ch == Dungeon.hero && ch.isAlive()) Buff.prolong( ch, Recharging.class, RECHARGE_TURNS );
			if (ch.sprite != null) arcs.add( new Lightning.Arc( DungeonTilemap.tileCenterToWorld( cell ), ch.sprite.center() ) );

			if (ch == Dungeon.hero && !ch.isAlive()) {
				Badges.validateDeathFromFriendlyMagic();
				GLog.n( Messages.get( this, "ondeath" ) );
				Dungeon.fail( this );
			}
		}

		CellEmitter.center( cell ).burst( SparkParticle.FACTORY, 20 );
		if (!arcs.isEmpty()) Dungeon.hero.sprite.parent.addToFront( new Lightning( arcs, null ) );
		Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
	}

	@Override
	public int value() {
		return quantity * (20 + 30);
	}
}

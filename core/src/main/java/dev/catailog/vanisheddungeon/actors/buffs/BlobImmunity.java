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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.actors.blobs.BedlamGas;
import dev.catailog.vanisheddungeon.actors.blobs.Blizzard;
import dev.catailog.vanisheddungeon.actors.blobs.ConfusionGas;
import dev.catailog.vanisheddungeon.actors.blobs.CorrosiveGas;
import dev.catailog.vanisheddungeon.actors.blobs.Electricity;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.actors.blobs.Freezing;
import dev.catailog.vanisheddungeon.actors.blobs.Inferno;
import dev.catailog.vanisheddungeon.actors.blobs.ParalyticGas;
import dev.catailog.vanisheddungeon.actors.blobs.Regrowth;
import dev.catailog.vanisheddungeon.actors.blobs.SlowGas;
import dev.catailog.vanisheddungeon.actors.blobs.Smog;
import dev.catailog.vanisheddungeon.actors.blobs.SmokeScreen;
import dev.catailog.vanisheddungeon.actors.blobs.StenchGas;
import dev.catailog.vanisheddungeon.actors.blobs.StormCloud;
import dev.catailog.vanisheddungeon.actors.blobs.VaultFlameTraps;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.blobs.Glue;
import dev.catailog.vanisheddungeon.actors.blobs.Web;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.levels.rooms.special.MagicalFireRoom;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;

public class BlobImmunity extends FlavourBuff {
	
	{
		type = buffType.POSITIVE;
	}
	
	public static final float DURATION	= 20f;
	
	@Override
	public int icon() {
		return BuffIndicator.IMMUNITY;
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	{
		//all harmful blobs
		immunities.add( Blizzard.class );
		immunities.add( ConfusionGas.class );
		immunities.add( CorrosiveGas.class );
		immunities.add( Electricity.class );
		immunities.add( Fire.class );
		immunities.add( MagicalFireRoom.EternalFire.class );
		immunities.add( Freezing.class );
		immunities.add( Inferno.class );
		immunities.add( ParalyticGas.class );
		immunities.add( Regrowth.class );
		immunities.add( SmokeScreen.class );
		immunities.add( StenchGas.class );
		immunities.add( StormCloud.class );
		immunities.add( ToxicGas.class );
		immunities.add( Web.class );
		immunities.add( Glue.class );
		immunities.add( SlowGas.class );
		//바닥의 가스를 지울 때는 정확히 이 클래스를 찾으므로 혼란 가스의 하위 클래스여도 적어야 한다
		immunities.add( BedlamGas.class );
		immunities.add( Smog.class );

		immunities.add(Tengu.FireAbility.FireBlob.class);

		immunities.add(VaultFlameTraps.class);
	}

}

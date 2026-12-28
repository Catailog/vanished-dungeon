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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.keys.WornKey;
import com.watabou.utils.Bundle;

//저장 파일에는 클래스 전체 이름이 들어간다. 출시한 뒤 클래스 이름을 바꾸거나 다른 패키지로 옮기면
//옛 이름을 여기 남겨야 이전 버전의 세이브에서 그 물건이 사라지지 않는다
public class SaveAliases {

	public static void register() {
		//pre-v3.3.0
		Bundle.addAlias( WornKey.class, "dev.catailog.vanisheddungeon.items.keys.SkeletonKey" );

		//다른 특성으로 바뀐 사검사 특성의 버프. 불러오면 스스로 떨어진다
		for (String removed : new String[]{
				"CounterforceTracker", "MaliceDischargeCooldown", "ChainOfCondemnationTracker", "ChainOfCondemnationMark",
				"GrudgeSmokescreenCooldown", "BloodPactTracker", "OnenessTracker", "ThrillOfCarnageTracker",
				"DebuffTransferCooldown", "FruitOfPainTracker", "MaliceCharge" }) {
			Bundle.addAlias( Talent.RemovedTalentTracker.class, "dev.catailog.vanisheddungeon.actors.hero.Talent$" + removed );
		}
		//면역의 영약이 따로 걸던 버프
		Bundle.addAlias( Talent.RemovedTalentTracker.class, "dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfImmunity$Immune" );
		//영웅에게 붙어 퍼지던 물주머니 두꺼비의 울음
		Bundle.addAlias( Talent.RemovedTalentTracker.class, "dev.catailog.vanisheddungeon.actors.mobs.WatersacToad$CroakWave" );
	}

}

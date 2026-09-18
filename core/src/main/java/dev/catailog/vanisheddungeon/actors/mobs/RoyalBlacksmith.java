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

import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.items.Crown;
import dev.catailog.vanisheddungeon.items.ErodedCrown;
import dev.catailog.vanisheddungeon.items.ExecutionersCrown;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.BlacksmithSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class RoyalBlacksmith extends Mob {

	{
		spriteClass = BlacksmithSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 450 : 300;
		EXP = 40;
		defenseSkill = 22;

		properties.add(Property.BOSS);
		properties.add(Property.FIERY);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 10);
	}

	private int phase = 1;

	private static final String PHASE = "phase";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( PHASE, phase );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt( PHASE );

		BossHealthBar.assignBoss(this);
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			yell(Messages.get(this, "notice"));
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	@Override
	public void die(Object cause) {

		GameScene.bossSlain();

		super.die( cause );

		if ((Dungeon.hero.subClass == HeroSubClass.EXECUTIONER || Dungeon.hero.subClass == HeroSubClass.ERODED)
				&& (Dungeon.hero.mastery == null || Dungeon.hero.mastery == HeroMastery.NONE)) {
			Crown crown = Dungeon.hero.subClass == HeroSubClass.EXECUTIONER ? new ExecutionersCrown() : new ErodedCrown();
			crown.resolvedMastery = ForgeOrb.Element.EMBER.mastery( crown.masteries() );
			Dungeon.level.drop(crown, pos).sprite.drop();
		}

		Badges.validateBossSlain();
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.bossScores[3] += 4000;

		Dungeon.level.unseal();
	}
}

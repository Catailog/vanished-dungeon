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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.AttackSource;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Adrenaline;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.effects.Beam;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.levels.features.Door;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.NecromancerSprite;
import dev.catailog.vanisheddungeon.sprites.SkeletonSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Necromancer extends Mob {
	
	{
		spriteClass = NecromancerSprite.class;
		
		HP = HT = 40;
		defenseSkill = 14;
		
		EXP = 7;
		maxLvl = 14;
		
		loot = PotionOfHealing.class;
		lootChance = 0.2f; //see lootChance()
		
		properties.add(Property.UNDEAD);
		
		HUNTING = new Hunting();
	}
	
	public boolean summoning = false;
	public int summoningPos = -1;
	
	protected boolean firstSummon = true;
	
	private NecroSkeleton mySkeleton;
	private int storedSkeletonID = -1;

	@Override
	public void forgetForetold() {
		summoning = false;
	}

	@Override
	protected boolean act() {
		if (summoning && state != HUNTING){
			forgetForetold();
			if (sprite instanceof NecromancerSprite) ((NecromancerSprite) sprite).cancelSummoning();
		}
		return super.act();
	}

	@Override
	public void aggro(Char ch) {
		super.aggro(ch);
		if (mySkeleton != null && mySkeleton.isAlive()
				&& Dungeon.level.mobs.contains(mySkeleton)
				&& mySkeleton.alignment == alignment){
			mySkeleton.aggro(ch);
		}
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}
	
	@Override
	public float lootChance() {
		return super.lootChance() * ((6f - Dungeon.LimitedDrops.NECRO_HP.count) / 6f);
	}
	
	@Override
	public Item createLoot(){
		Dungeon.LimitedDrops.NECRO_HP.count++;
		return super.createLoot();
	}
	
	@Override
	public void die(Object cause) {
		if (storedSkeletonID != -1){
			Actor ch = Actor.findById(storedSkeletonID);
			storedSkeletonID = -1;
			if (ch instanceof NecroSkeleton){
				mySkeleton = (NecroSkeleton) ch;
			}
		}
		
		if (mySkeleton != null && mySkeleton.isAlive() && mySkeleton.alignment == alignment){
			mySkeleton.dieWithHost(null);
		}
		
		super.die(cause);
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return false;
	}

	private static final String SUMMONING = "summoning";
	private static final String FIRST_SUMMON = "first_summon";
	private static final String SUMMONING_POS = "summoning_pos";
	private static final String MY_SKELETON = "my_skeleton";
	
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( SUMMONING, summoning );
		bundle.put( FIRST_SUMMON, firstSummon );
		if (summoning){
			bundle.put( SUMMONING_POS, summoningPos);
		}
		if (mySkeleton != null){
			bundle.put( MY_SKELETON, mySkeleton.id() );
		} else if (storedSkeletonID != -1){
			bundle.put( MY_SKELETON, storedSkeletonID );
		}
	}
	
	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		summoning = bundle.getBoolean( SUMMONING );
		if (bundle.contains(FIRST_SUMMON)) firstSummon = bundle.getBoolean(FIRST_SUMMON);
		if (summoning){
			summoningPos = bundle.getInt( SUMMONING_POS );
		}
		if (bundle.contains( MY_SKELETON )){
			storedSkeletonID = bundle.getInt( MY_SKELETON );
		}
	}
	
	public void onZapComplete(){
		if (mySkeleton == null || mySkeleton.sprite == null || !mySkeleton.isAlive()){
			return;
		}

		empower(mySkeleton);

		next();
	}

	protected static boolean needsEmpowering(Mob minion){
		return minion.HP < minion.HT || minion.buff(Adrenaline.class) == null;
	}

	protected void empower(Mob minion){
		if (minion.HP < minion.HT){

			if (sprite.visible || minion.sprite.visible) {
				sprite.parent.add(new Beam.HealthRay(sprite.center(), minion.sprite.center()));
				Sample.INSTANCE.play( Assets.Sounds.RAY );
			}

			minion.HP = Math.min(minion.HP + minion.HT/5, minion.HT);
			if (minion.sprite.visible) {
				minion.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( minion.HT/5 ), FloatingText.HEALING );
			}
		} else if (minion.buff(Adrenaline.class) == null) {

			if (sprite.visible || minion.sprite.visible) {
				sprite.parent.add(new Beam.HealthRay(sprite.center(), minion.sprite.center()));
				Sample.INSTANCE.play( Assets.Sounds.RAY );
			}

			Buff.affect(minion, Adrenaline.class, 3f);
		}
	}

	//소환할 칸에 다른 캐릭터가 있으면 밀어내고 참. 밀리지 않는 캐릭터면 소환물이 그 옆으로 밀려남
	//밀 자리가 없으면 피해를 주고 거짓. 이때는 다음 턴에 다시 소환함
	protected boolean clearSummoningCell(){
		Char blocker = Actor.findChar(summoningPos);
		int pushPos = pos;
		for (int c : PathFinder.NEIGHBOURS8) {
			if (Actor.findChar(summoningPos + c) == null
					&& Dungeon.level.passable[summoningPos + c]
					&& (Dungeon.level.openSpace[summoningPos + c] || !hasProp(blocker, Property.LARGE))
					&& Dungeon.level.trueDistance(pos, summoningPos + c) > Dungeon.level.trueDistance(pos, pushPos)) {
				pushPos = summoningPos + c;
			}
		}

		//push enemy, or wait a turn if there is no valid pushing position
		if (pushPos != pos) {
			if (blocker == null || blocker.staysPut() || blocker.rooted){
				summoningPos = pushPos;
			} else {
				Actor.add(new Pushing(blocker, blocker.pos, pushPos));

				Door.vacate( blocker.pos );
				blocker.pos = pushPos;
				Dungeon.level.occupyCell(blocker);
			}
			return true;
		}

		//attempt to damage the blocker in addition to waiting
		if (blocker != null && blocker.alignment != alignment){
			blocker.damage( Random.NormalIntRange(2, 10), new SummoningBlockDamage( this ) );
			if (blocker == Dungeon.hero && !blocker.isAlive()){
				Dungeon.fail(this);
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize(Messages.get(Char.class, "kill", name())) );
			}
		}
		spend(TICK);
		return false;
	}

	public void summonMinion(){
		int aimed = summoningPos;
		Char existing = Actor.findChar(summoningPos);
		if (((existing != null && existing != mySkeleton) || !Dungeon.level.passable[summoningPos])
				&& !clearSummoningCell()) {
			return;
		}

		summoning = firstSummon = false;

		if (mySkeleton == null || !mySkeleton.isActive()) {
			mySkeleton = new NecroSkeleton();
			mySkeleton.pos = summoningPos;
			GameScene.add(mySkeleton);
			Dungeon.level.occupyCell(mySkeleton);

			for (Buff b : buffs()){
				if (b.revivePersists) {
					Buff.affect(mySkeleton, b.getClass());
				}
			}
		} else {
			ScrollOfTeleportation.appear(mySkeleton, summoningPos);
		}
		if (summoningPos != aimed) Actor.add(new Pushing(mySkeleton, aimed, summoningPos));
		((NecromancerSprite)sprite).finishSummoning();
	}

	public static class SummoningBlockDamage extends AttackSource {
		public SummoningBlockDamage( Char attacker ) {
			super( attacker );
		}
	}
	
	@Override
	protected boolean huntsOwnWayWhileSparing() {
		return summoning;
	}

	private class Hunting extends Mob.Hunting{
		
		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			enemySeen = enemyInFOV;

			if (enemySeen){
				target = enemy.pos;
			}
			
			if (storedSkeletonID != -1){
				Actor ch = Actor.findById(storedSkeletonID);
				storedSkeletonID = -1;
				if (ch instanceof NecroSkeleton){
					mySkeleton = (NecroSkeleton) ch;
				}
			}
			
			if (summoning){
				summonMinion();
				return true;
			}
			
			if (mySkeleton != null &&
					(!mySkeleton.isAlive()
					|| !Dungeon.level.mobs.contains(mySkeleton)
					|| mySkeleton.alignment != alignment)){
				mySkeleton = null;
			}
			
			//if enemy is seen, and enemy is within range, and we have no skeleton, summon a skeleton!
			if (enemySeen && Dungeon.level.distance(pos, enemy.pos) <= 4 && mySkeleton == null){
				
				summoningPos = -1;

				//we can summon around blocking terrain, but not through it, except unlocked doors
				boolean[] passable = BArray.not(Dungeon.level.solid, null);
				BArray.or(Dungeon.level.passable, passable, passable);
				PathFinder.buildDistanceMap(pos, passable, Dungeon.level.distance(pos, enemy.pos)+3);

				for (int c : PathFinder.NEIGHBOURS8){
					if (Actor.findChar(enemy.pos+c) == null
							&& PathFinder.distance[enemy.pos+c] != Integer.MAX_VALUE
							&& Dungeon.level.passable[enemy.pos+c]
							&& (!hasProp(Necromancer.this, Property.LARGE) || Dungeon.level.openSpace[enemy.pos+c])
							&& fieldOfView[enemy.pos+c]
							&& Dungeon.level.trueDistance(pos, enemy.pos+c) < Dungeon.level.trueDistance(pos, summoningPos)){
						summoningPos = enemy.pos+c;
					}
				}
				
				if (summoningPos != -1){
					
					summoning = true;
					sprite.zap( summoningPos );

					if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[summoningPos]){
						Dungeon.hero.interrupt();
					}
					
					spend( firstSummon ? TICK : 2*TICK );
				} else {
					//wait for a turn
					spend(TICK);
				}
				
				return true;
			//otherwise, if enemy is seen, and we have a skeleton...
			} else if (enemySeen && mySkeleton != null){
				
				spend(TICK);

				boolean teleporting = false;
				//teleport our skeleton to the enemy if..
				//we can't see it
				if (!fieldOfView[mySkeleton.pos]){
					teleporting = true;

				//it has a relatively long path to reach the hero (e.g. it's blocked in a tunnelway)
				} else if (!mySkeleton.canAttack(enemy)){
					PathFinder.Path skelePath = Dungeon.findPath(mySkeleton, enemy.pos, Dungeon.level.passable, fieldOfView, true);

					if (skelePath == null || skelePath.size() > 2*Dungeon.level.distance(pos, enemy.pos)){
						teleporting = true;
					}
				}

				if (teleporting){

					//teleport them to the closest spot next to the enemy that can be seen
					if (!Dungeon.level.adjacent(mySkeleton.pos, enemy.pos)){
						int telePos = -1;
						for (int c : PathFinder.NEIGHBOURS8){
							if (Actor.findChar(enemy.pos+c) == null
									&& Dungeon.level.passable[enemy.pos+c]
									&& fieldOfView[enemy.pos+c]
									&& (Dungeon.level.openSpace[enemy.pos+c] || !Char.hasProp(mySkeleton, Property.LARGE))
									&& Dungeon.level.trueDistance(pos, enemy.pos+c) < Dungeon.level.trueDistance(pos, telePos)){
								telePos = enemy.pos+c;
							}
						}
						
						if (telePos != -1){

							if (sprite != null && sprite.visible) {
								summoning = true;
								summoningPos = telePos;
								sprite.zap(telePos);
								if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[summoningPos]) {
									Dungeon.hero.interrupt();
								}
								spend(TICK); //2 ticks total, it can't be the first summon
							}
						}
					}
					
					return true;
					
				} else {
					
					if (needsEmpowering(mySkeleton)) {
						if (sprite != null && sprite.visible){
							sprite.zap(mySkeleton.pos);
							return false;
						} else {
							onZapComplete();
						}
					}
					
				}
				
				return true;
				
			//otherwise, default to regular hunting behaviour
			} else {
				return super.act(enemyInFOV, justAlerted);
			}
		}
	}
	
	public static class NecroSkeleton extends Skeleton {
		
		{
			state = WANDERING;
			
			spriteClass = NecroSkeletonSprite.class;
			
			markSummoned();
			
			//20/25 health to start
			HP = 20;
		}

		@Override
		public float spawningWeight() {
			return 0;
		}

		public static class NecroSkeletonSprite extends SkeletonSprite{
			
			public NecroSkeletonSprite(){
				super();
				brightness(0.75f);
			}
			
			@Override
			public void resetColor() {
				super.resetColor();
				brightness(0.75f);
			}
		}
		
	}
}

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

import com.watabou.utils.BArray;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.actors.buffs.Levitation;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfStealth;
import dev.catailog.vanisheddungeon.actors.blobs.BurstingBodies;
import dev.catailog.vanisheddungeon.actors.blobs.SacrificialFire;
import dev.catailog.vanisheddungeon.actors.blobs.BewilderGas;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Corpse;
import dev.catailog.vanisheddungeon.actors.buffs.Adrenaline;
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Amok;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.ChampionEnemy;
import dev.catailog.vanisheddungeon.actors.buffs.Charm;
import dev.catailog.vanisheddungeon.actors.buffs.Corruption;
import dev.catailog.vanisheddungeon.actors.buffs.Dread;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.buffs.MindVision;
import dev.catailog.vanisheddungeon.actors.buffs.Sleep;
import dev.catailog.vanisheddungeon.actors.buffs.Terror;
import dev.catailog.vanisheddungeon.actors.buffs.Warded;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.RogueTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.TalentAnnounce;
import dev.catailog.vanisheddungeon.actors.hero.WarriorTalents;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.DirectableAlly;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.NPC;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Surprise;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.artifacts.HermitBell;
import dev.catailog.vanisheddungeon.items.artifacts.MasterThievesArmband;
import dev.catailog.vanisheddungeon.items.artifacts.TimekeepersHourglass;
import dev.catailog.vanisheddungeon.items.potions.exotic.ExoticPotion;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.rings.RingOfWealth;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ExoticScroll;
import dev.catailog.vanisheddungeon.items.stones.StoneOfAggression;
import dev.catailog.vanisheddungeon.items.trinkets.DoubleSidedAce;
import dev.catailog.vanisheddungeon.items.trinkets.WatchmanLantern;
import dev.catailog.vanisheddungeon.items.trinkets.ExoticCrystals;
import dev.catailog.vanisheddungeon.items.trinkets.ShardOfOblivion;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.wands.WandOfLivingEarth;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Corrupting;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Lucky;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HarpoonShot;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.Dart;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.VaultLevel;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Swiftthistle;
import dev.catailog.vanisheddungeon.items.artifacts.TalismanOfForesight;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.BurstingSprite;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.gravekeeper.SoulPurge;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.actors.buffs.DeathSentenceMark;
import dev.catailog.vanisheddungeon.actors.buffs.LockedFloor;
import dev.catailog.vanisheddungeon.actors.buffs.WanderingSoulMark;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.ui.SpeakerPortrait;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;

public abstract class Mob extends Char {

	{
		actPriority = MOB_PRIO;
		
		alignment = Alignment.ENEMY;
	}

	public AiState SLEEPING     = new Sleeping();
	public AiState HUNTING		= new Hunting();
	public AiState INVESTIGATING= new Investigating();
	public AiState WANDERING	= new Wandering();
	public AiState FLEEING		= new Fleeing();
	public AiState PASSIVE		= new Passive();
	public AiState state = SLEEPING;
	
	public Class<? extends CharSprite> spriteClass;
	
	protected int target = -1;
	
	public int defenseSkill = 0;
	
	public int EXP = 1;
	public int maxLvl = Hero.MAX_LEVEL-1;
	

	//죽고 나서 터질 때 처치되던 옛 세이브에서, 터지기를 기다리던 몸
	private boolean diedInOldSave = false;

	protected Char enemy;
	protected int enemyID = -1; //used for save/restore
	protected boolean enemySeen;
	protected boolean alerted = false;

	public boolean leftCorpse = false;

	protected static final float TIME_TO_WAKE_UP = 1f;

	protected boolean firstAdded = true;
	protected void onAdd(){
		if (firstAdded) {
			//modify health for ascension challenge if applicable, only on first add
			float percent = HP / (float) HT;
			HT = Math.round(HT * AscensionChallenge.statModifier(this));
			HP = Math.round(HT * percent);
			firstAdded = false;
		}
		if (homePos == -1) homePos = pos;
	}

	private int homePos = -1;

	public int homePos() {
		return homePos;
	}

	public boolean comesBackFromChasms() {
		return false;
	}

	public void backFromChasm( float rest ) {
		postpone( rest );
	}

	private static final String HOME	= "home";
	private static final String STATE	= "state";
	private static final String SEEN	= "seen";
	private static final String TARGET	= "target";
	private static final String MAX_LVL	= "max_lvl";
	private static final String SUMMONED = "summoned";
	private static final String DIED     = "primed";

	private static final String ENEMY_ID	= "enemy_id";

	//for stealth gameplay
	private static final String USING_STEALTH = "using_stealth";
	private static final String INVEST_TURNS = "invest_turns";
	private static final String WANDER_POSITIONS = "wander_positions";
	private static final String WANDER_POS_IDX = "wander_pos_idx";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		
		super.storeInBundle( bundle );

		if (state == SLEEPING) {
			bundle.put( STATE, Sleeping.TAG );
		} else if (state == WANDERING) {
			bundle.put( STATE, Wandering.TAG );
		} else if (state == INVESTIGATING) {
			bundle.put( STATE, Investigating.TAG );
		} else if (state == HUNTING) {
			bundle.put( STATE, Hunting.TAG );
		} else if (state == FLEEING) {
			bundle.put( STATE, Fleeing.TAG );
		} else if (state == PASSIVE) {
			bundle.put( STATE, Passive.TAG );
		}
		bundle.put( SEEN, enemySeen );
		bundle.put( TARGET, target );
		bundle.put( MAX_LVL, maxLvl );
		if (properties.contains( Property.SUMMON )) bundle.put( SUMMONED, true );
		if (diedInOldSave) bundle.put( DIED, true );
		if (comesBackFromChasms()) bundle.put( HOME, homePos );

		if (enemy != null) {
			bundle.put(ENEMY_ID, enemy.id() );
		}

		bundle.put( USING_STEALTH, usingStealthGamePlay );
		if (usingStealthGamePlay){
			bundle.put(INVEST_TURNS, investigatingTurns);
			if (wanderPositions != null) {
				bundle.put(WANDER_POSITIONS, wanderPositions);
				bundle.put(WANDER_POS_IDX, wanderPosIdx);
			}
		}
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		
		super.restoreFromBundle( bundle );

		if (bundle.getBoolean(USING_STEALTH)) {
			activateSteathGameplayBehaviour();

			investigatingTurns = bundle.getInt(INVEST_TURNS);
			if (bundle.contains(WANDER_POSITIONS)) {
				wanderPositions = bundle.getIntArray(WANDER_POSITIONS);
				wanderPosIdx = bundle.getInt(WANDER_POS_IDX);
			}
		}

		String state = bundle.getString( STATE );
		if (state.equals( Sleeping.TAG )) {
			this.state = SLEEPING;
		} else if (state.equals( Wandering.TAG )) {
			this.state = WANDERING;
		} else if (state.equals( Investigating.TAG )) {
			this.state = INVESTIGATING;
		} else if (state.equals( Hunting.TAG )) {
			this.state = HUNTING;
		} else if (state.equals( Fleeing.TAG )) {
			//공포에 걸린 채 저장된 뒤 공포에 면역이 된 몬스터는 공포가 되살아나지 않아 달아나기를 끝낼 것이 없다
			boolean stuck = isImmune( Terror.class ) && !isAfraid();
			this.state = stuck ? HUNTING : FLEEING;
		} else if (state.equals( Passive.TAG )) {
			this.state = PASSIVE;
		}

		enemySeen = bundle.getBoolean( SEEN );

		target = bundle.getInt( TARGET );

		if (bundle.contains(MAX_LVL)) maxLvl = bundle.getInt(MAX_LVL);
		if (bundle.getBoolean(SUMMONED)) properties.add( Property.SUMMON );
		diedInOldSave = this instanceof BurstsAfterDeath && bundle.getBoolean(DIED);
		if (bundle.contains(HOME)) homePos = bundle.getInt(HOME);

		if (bundle.contains(ENEMY_ID)) {
			enemyID = bundle.getInt(ENEMY_ID);
		}

		//no need to actually save this, must be false
		firstAdded = false;
	}

	//mobs need to remember their targets after every actor is added
	public void restoreEnemy(){
		if (enemyID != -1 && enemy == null) enemy = (Char)Actor.findById(enemyID);
	}
	
	public CharSprite sprite() {
		return Reflection.newInstance(spriteClass);
	}
	
	//싸움의 규칙 때문에 지금 공격이 통하지 않는지. 무적 표시가 이것을 따라간다
	protected boolean untouchable() {
		return false;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return untouchable() || super.isInvulnerable( effect );
	}

	private void refreshWarded() {
		Warded shown = buff( Warded.class );
		//놀 병정은 isAlive() 안에서 분노하며 다시 이리로 오므로 나중에 묻는다
		if (untouchable() && isAlive()) {
			if (shown == null) Buff.affect( this, Warded.class ).followsRule = true;
		} else if (shown != null && shown.followsRule) {
			shown.detach();
		}
	}

	@Override
	protected void spend( float time ) {
		super.spend( time );
		refreshWarded();
	}

	@Override
	protected boolean act() {

		if (diedInOldSave) {
			die( null );
			return true;
		}

		if (outOfWater()) {
			if (sprite != null && buff( Levitation.class ) != null) sprite.emitter().burst( Speck.factory( Speck.JET ), 10 );
			leftWater();
			return true;
		}

		super.act();
		refreshWarded();
		
		boolean justAlerted = alerted;
		alerted = false;
		
		if (justAlerted){
			sprite.showAlert();
		} else {
			sprite.hideAlert();
			sprite.hideLost();
			sprite.hideInvestigate();
		}
		
		if (paralysed > 0) {
			enemySeen = false;
			spend( TICK );
			return true;
		}

		if (isAfraid()){
			state = FLEEING;
		}
		
		enemy = chooseEnemy();
		
		boolean enemyInFOV = enemy != null && enemy.isAlive() && fieldOfView[enemy.pos] && enemy.invisible <= 0;
		//헤엄쳐 닿을 수 없는 적은 보이지 않는 것으로 친다
		if (enemyInFOV && aquatic()) {
			PathFinder.buildDistanceMap( enemy.pos, Dungeon.level.water, viewDistance );
			enemyInFOV = PathFinder.distance[pos] != Integer.MAX_VALUE;
		}

		if (BewilderGas.spares( this, enemy )) {
			if (state == HUNTING && !huntsOwnWayWhileSparing()) {
				return ((Hunting) HUNTING).chase( enemyInFOV, justAlerted );
			}
			if (state == FLEEING) {
				return ((Fleeing) FLEEING).runAway( enemyInFOV, justAlerted );
			}
		}

		return state.act( enemyInFOV, justAlerted );
	}

	//현혹 안개 속에서는 몬스터마다 다른 쫓기 대신 다가가기만 하는 기본 쫓기를 한다.
	//이미 예고한 공격이 남았거나, 쫓기에 영웅을 노리는 기술이 없는 몬스터만 true
	protected boolean huntsOwnWayWhileSparing() {
		return false;
	}
	
	//FIXME this is sort of a band-aid correction for allies needing more intelligent behaviour
	protected boolean intelligentAlly = false;
	
	protected Char chooseEnemy() {

		Dread dread = buff( Dread.class );
		if (dread != null) {
			Char source = (Char)Actor.findById( dread.object );
			if (source != null) {
				return source;
			}
		}

		Terror terror = buff( Terror.class );
		if (terror != null) {
			Char source = (Char)Actor.findById( terror.object );
			if (source != null) {
				return source;
			}
		}
		
		//if we are an alert enemy, auto-hunt a target that is affected by aggression, even another enemy
		if ((alignment == Alignment.ENEMY || buff(Amok.class) != null ) && state != PASSIVE && state != SLEEPING) {
			if (enemy != null && enemy.buff(StoneOfAggression.Aggression.class) != null){
				state = HUNTING;
				return enemy;
			}
			for (Char ch : Actor.chars()) {
				if (ch != this && fieldOfView[ch.pos] &&
						ch.buff(StoneOfAggression.Aggression.class) != null) {
					state = HUNTING;
					return ch;
				}
			}
		}

		//find a new enemy if..
		boolean newEnemy = false;
		//we have no enemy, or the current one is dead/missing
		if ( enemy == null || !enemy.isAlive() || !Actor.chars().contains(enemy) || state == WANDERING) {
			newEnemy = true;
		//We are amoked and current enemy is the hero
		} else if (buff( Amok.class ) != null && enemy == Dungeon.hero) {
			newEnemy = true;
		//We are charmed and current enemy is what charmed us
		} else if (buff(Charm.class) != null && buff(Charm.class).object == enemy.id()) {
			newEnemy = true;
		}

		//additionally, if we are an ally, find a new enemy if...
		if (!newEnemy && alignment == Alignment.ALLY){
			//current enemy is also an ally
			if (enemy.alignment == Alignment.ALLY){
				newEnemy = true;
			//current enemy is invulnerable
			} else if (enemy.isInvulnerable(getClass())){
				newEnemy = true;
			}
		}

		if ( newEnemy ) {

			HashSet<Char> enemies = new HashSet<>();

			//if we are amoked...
			if ( buff(Amok.class) != null) {
				//try to find an enemy mob to attack first.
				for (Mob mob : Dungeon.level.mobs)
					if (mob.isFoe() && mob != this
							&& fieldOfView[mob.pos] && mob.invisible <= 0) {
						enemies.add(mob);
					}
				
				if (enemies.isEmpty()) {
					//try to find ally mobs to attack second.
					for (Mob mob : Dungeon.level.mobs)
						if (mob.alignment == Alignment.ALLY && mob != this
								&& fieldOfView[mob.pos] && mob.invisible <= 0) {
							enemies.add(mob);
						}
					
					if (enemies.isEmpty()) {
						//try to find the hero third
						if (fieldOfView[Dungeon.hero.pos] && Dungeon.hero.invisible <= 0) {
							enemies.add(Dungeon.hero);
						}
					}
				}
				
			//if we are an ally...
			} else if ( alignment == Alignment.ALLY ) {
				//look for hostile mobs to attack
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ENEMY && fieldOfView[mob.pos]
							&& mob.invisible <= 0 && !mob.isInvulnerable(getClass()))
						//do not target passive mobs
						//intelligent allies also don't target mobs which are wandering or asleep
						if (mob.state != mob.PASSIVE &&
								(!intelligentAlly || (mob.state != mob.SLEEPING && mob.state != mob.WANDERING))) {
							enemies.add(mob);
						}
				
			//if we are an enemy...
			} else if (alignment == Alignment.ENEMY) {
				//look for ally mobs to attack
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ALLY && fieldOfView[mob.pos] && mob.invisible <= 0)
						enemies.add(mob);

				//and look for the hero
				if (fieldOfView[Dungeon.hero.pos] && Dungeon.hero.invisible <= 0) {
					enemies.add(Dungeon.hero);
				}
				
			}

			//do not target anything that's charming us
			Charm charm = buff( Charm.class );
			if (charm != null){
				Char source = (Char)Actor.findById( charm.object );
				if (source != null && enemies.contains(source) && enemies.size() > 1){
					enemies.remove(source);
				}
			}

			//neutral characters in particular do not choose enemies.
			if (enemies.isEmpty()){
				return null;
			} else {
				//go after the closest potential enemy, preferring enemies that can be reached/attacked, and the hero if two are equidistant
				PathFinder.buildDistanceMap(pos, Dungeon.findPassable(this, Dungeon.level.passable, fieldOfView, true));
				Char closest = null;
				int closestDist = Integer.MAX_VALUE;

				for (Char curr : enemies){
					int currDist = Integer.MAX_VALUE;
					//we aren't trying to move into the target, just toward them
					for (int i : PathFinder.NEIGHBOURS8){
						if (PathFinder.distance[curr.pos+i] < currDist){
							currDist = PathFinder.distance[curr.pos+i];
						}
					}
					if (closest == null){
						closest = curr;
						closestDist = currDist;
					} else if (canAttack(closest) && !canAttack(curr)){
						continue;
					} else if ((canAttack(curr) && !canAttack(closest))
							|| (currDist < closestDist)){
						closest = curr;
					} else if ( curr == Dungeon.hero &&
							(currDist == closestDist) || (canAttack(curr) && canAttack(closest))){
						closest = curr;
					}
				}
				return closest;
			}

		} else
			return enemy;
	}
	
	@Override
	public boolean add( Buff buff ) {
		if (super.add( buff )) {
			if (buff instanceof Amok || buff instanceof AllyBuff) {
				state = HUNTING;
			} else if (buff instanceof Buff.FearBuff) {
				state = FLEEING;
			} else if (buff instanceof Sleep) {
				state = SLEEPING;
				postpone(Sleep.SWS);
			}
			return true;
		}
		return false;
	}
	
	@Override
	public boolean remove( Buff buff ) {
		if (super.remove( buff )) {
			if (state == FLEEING && buff instanceof Buff.FearBuff && !isAfraid()) {
				if (enemySeen) {
					sprite.showStatus(CharSprite.WARNING, Messages.get(this, "rage"));
					state = HUNTING;
				} else {
					state = WANDERING;
				}
			}
			return true;
		}
		return false;
	}
	
	protected boolean canAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )){
			return true;
		}
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			if (buff.canAttackWithExtraReach( enemy )){
				return true;
			}
		}
		return false;
	}

	private boolean cellIsPathable( int cell ){
		if (!Dungeon.level.passable[cell]){
			if (flying){
				if (!Dungeon.level.flyable(cell)){
					return false;
				}
			} else if (buff(Amok.class) != null){
				if (!Dungeon.level.avoid[cell]){
					return false;
				}
			} else {
				return false;
			}
		}
		if (Char.hasProp(this, Char.Property.LARGE) && !Dungeon.level.openSpace[cell]){
			return false;
		}
		if (Actor.findChar(cell) != null){
			return false;
		}

		return true;
	}

	private boolean skirts( int cell ){
		ScatteredTrap lying = ScatteredTrap.at( Dungeon.level, cell );
		return lying != null && lying.avoidedBy( this );
	}

	protected boolean getCloser( int target ) {
		
		if (rooted || staysPut() || target == pos || !Dungeon.level.insideMap(target)) {
			return false;
		}

		if (aquatic()) return swim( Dungeon.findStep( this, target, swimmable(), fieldOfView, true ) );

		int step = -1;

		if (Dungeon.level.adjacent( pos, target )) {

			path = null;

			if (cellIsPathable(target)) {
				step = target;
			}

		} else {

			boolean newPath = false;
			float longFactor = state == WANDERING ? 2f : 1.33f;
			//scrap the current path if it's empty, no longer connects to the current location
			//or if it's quite inefficient and checking again may result in a much better path
			//mobs are much more tolerant of inefficient paths if wandering
			if (path == null || path.isEmpty()
					|| !Dungeon.level.adjacent(pos, path.getFirst())
					|| path.size() > longFactor*Dungeon.level.distance(pos, target))
				newPath = true;
			else if (path.getLast() != target) {
				//if the new target is adjacent to the end of the path, adjust for that
				//rather than scrapping the whole path.
				if (Dungeon.level.adjacent(target, path.getLast())) {
					int last = path.removeLast();

					if (path.isEmpty()) {

						//shorten for a closer one
						if (Dungeon.level.adjacent(target, pos)) {
							path.add(target);
						//extend the path for a further target
						} else {
							path.add(last);
							path.add(target);
						}

					} else {
						//if the new target is simply 1 earlier in the path shorten the path
						if (path.getLast() == target) {

						//if the new target is closer/same, need to modify end of path
						} else if (Dungeon.level.adjacent(target, path.getLast())) {
							path.add(target);

						//if the new target is further away, need to extend the path
						} else {
							path.add(last);
							path.add(target);
						}
					}

				} else {
					newPath = true;
				}

			}

			//checks if the next cell along the current path can be stepped into
			if (!newPath) {
				int nextCell = path.removeFirst();
				if (!cellIsPathable(nextCell) || skirts(nextCell)) {

					newPath = true;
					//If the next cell on the path can't be moved into, see if there is another cell that could replace it
					if (!path.isEmpty()) {
						for (int i : PathFinder.NEIGHBOURS8) {
							if (Dungeon.level.adjacent(pos, nextCell + i) && Dungeon.level.adjacent(nextCell + i, path.getFirst())) {
								if (cellIsPathable(nextCell+i) && !skirts(nextCell+i)){
									path.addFirst(nextCell+i);
									newPath = false;
									break;
								}
							}
						}
					}
				} else {
					path.addFirst(nextCell);
				}
			}

			//generate a new path
			if (newPath) {
				//If we aren't hunting, always take a full path
				PathFinder.Path full = Dungeon.findPath(this, target, Dungeon.level.passable, fieldOfView, true);
				if (state != HUNTING && state != INVESTIGATING){
					path = full;
				} else {
					//otherwise, check if other characters are forcing us to take a very slow route
					// and don't try to go around them yet in response, basically assume their blockage is temporary
					PathFinder.Path ignoreChars = Dungeon.findPath(this, target, Dungeon.level.passable, fieldOfView, false);
					if (ignoreChars != null && (full == null || full.size() > 2*ignoreChars.size())){
						//check if first cell of shorter path is valid. If it is, use new shorter path. Otherwise do nothing and wait.
						path = ignoreChars;
						if (!cellIsPathable(ignoreChars.getFirst())) {
							return false;
						}
					} else {
						path = full;
					}
				}
			}

			if (path != null) {
				step = path.removeFirst();
			} else {
				return false;
			}
		}
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}
	
	protected boolean getFurther( int target ) {
		if (rooted || staysPut() || target == pos) {
			return false;
		}
		
		if (aquatic()) return swim( Dungeon.flee( this, target, swimmable(), fieldOfView, true ) );

		int step = Dungeon.flee( this, target, Dungeon.level.passable, fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	private static boolean[] swimmable() {
		return BArray.and( Dungeon.level.water, Dungeon.level.passable, null );
	}

	private boolean swim( int step ) {
		if (step == -1) return false;
		move( step );
		return true;
	}

	CharSprite movementShadow;
	AlphaTweener shadowFade;

	@Override
	public void move(int step, boolean travelling) {
		int from = pos;
		super.move(step, travelling);
		if (usingStealthGamePlay
				&& travelling
				&& sprite != null
				&& !sprite.visible
				&& Dungeon.level.distance(pos, Dungeon.hero.pos) <= 6){
			if (!Dungeon.level.visited[pos] && !Dungeon.level.mapped[pos]){
				//also reveal this cell in the fog of war if it's within a 6 tile path
				PathFinder.buildDistanceMap(Dungeon.hero.pos, Dungeon.level.passable, 6);
				if (PathFinder.distance[pos] != Integer.MAX_VALUE) {
					Dungeon.level.visited[pos] = true;
					GameScene.updateFog(pos, 1);
				}
			}
			//if we don't have a shadow, or it was removed from the scene (e.g. from scene reset)
			if (movementShadow == null || movementShadow.parent == null){
				movementShadow = sprite();
				sprite.parent.add(movementShadow);
			}
			movementShadow.point(DungeonTilemap.raisedTileCenterToWorld(from));
			movementShadow.x -= movementShadow.width()/2f;
			movementShadow.y -= movementShadow.height()/2f;
			movementShadow.move(from, pos);
			movementShadow.alpha(sprite.alpha());
			if (shadowFade == null){
				shadowFade = new AlphaTweener( movementShadow, 0, 1 ) {
					@Override
					protected void updateValues(float progress) {
						if (sprite.visible){
							elapsed = progress = 1;
						}
						progress = (float)Math.pow(progress, 2); //alpha fades slowly then quickly
						super.updateValues(progress);
					}

					@Override
					protected void onComplete() {
						shadowFade = null;
					}
				};
				sprite.parent.add(shadowFade);
			} else {
				shadowFade.elapsed = 0;
			}
		}
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class) != null
				|| Dungeon.hero.buff(Swiftthistle.TimeBubble.class) != null)
			sprite.add( CharSprite.State.PARALYSED );
	}
	
	public float attackDelay() {
		float delay = 1f;
		if ( buff(Adrenaline.class) != null) delay /= 1.5f;
		return delay;
	}
	
	protected boolean doAttack( Char enemy ) {
		
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.attack( enemy.pos );
			return false;
			
		} else {
			attack( enemy );
			Invisibility.dispel(this);
			spend( attackDelay() );
			return true;
		}
	}
	
	@Override
	public void onAttackComplete() {
		attack( enemy );
		Invisibility.dispel(this);
		spend( attackDelay() );
		super.onAttackComplete();
	}
	
	@Override
	public int defenseSkill( Char enemy ) {
		if ( !surprisedBy(enemy)
				&& paralysed == 0
				&& !(alignment == Alignment.ALLY && enemy == Dungeon.hero)) {
			return this.defenseSkill;
		} else {
			return 0;
		}
	}
	
	@Override
	public int defenseProc( Char enemy, int damage ) {
		
		if (enemy instanceof Hero
				&& ((Hero) enemy).belongings.attackingWeapon() instanceof MissileWeapon){
			Statistics.thrownAttacks++;
			//작살총의 작살은 코드에서만 투척 무기고, 플레이어에게는 작살총의 공격이다
			if (isFoe() && !(((Hero) enemy).belongings.attackingWeapon() instanceof HarpoonShot)) {
				Legacy.count( Legacy.Tally.THROWN_HITS );
			}
		}
		
		if (surprisedBy(enemy)) {
			Statistics.sneakAttacks++;
			Legacy.count( Legacy.Tally.SNEAK_ATTACKS );
			//TODO this is somewhat messy, it would be nicer to not have to manually handle delays here
			// playing the strong hit sound might work best as another property of weapon?
			if (Dungeon.hero.belongings.attackingWeapon() instanceof Dart){
				Sample.INSTANCE.playDelayed(Assets.Sounds.HIT_STRONG, 0.125f);
			} else {
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			}
			Surprise.hit(this);
		}

		//if attacked by something else than current target, and that thing is closer, switch targets
		//or if attacked by target, simply update target position
		if (state != FLEEING) {
			if (state != HUNTING) {
				aggro(enemy);
				target = enemy.pos;
			} else {
				recentlyAttackedBy.add(enemy);
			}
		}

		return super.defenseProc(enemy, damage);
	}

	//자기 차례에 Mob.act를 거치지 않는 몹이 시야와 기습 판정을 갱신함
	protected final void watch( Char ch ){
		updateOwnFieldOfView();
		enemySeen = ch != null && ch.isAlive() && paralysed <= 0 && fieldOfView[ch.pos] && ch.invisible <= 0;
	}

	public final boolean surprisedBy( Char enemy ){
		return surprisedBy( enemy, true);
	}

	public boolean surprisedBy( Char enemy, boolean attacking ){
		return enemy == Dungeon.hero
				&& (enemy.invisible > 0 || !enemySeen || (fieldOfView != null && fieldOfView.length == Dungeon.level.length() && !fieldOfView[enemy.pos])
					|| RogueTalents.chainAmbushActive(enemy))
				&& (!attacking || enemy.canSurpriseAttack());
	}

	//whether the hero should interact with the mob (true) or attack it (false)
	public boolean heroShouldInteract(){
		return alignment != Alignment.ENEMY && buff(Amok.class) == null;
	}

	public void aggro( Char ch ) {
		enemy = ch;
		if (state == SLEEPING) HermitBell.onEnemyWoke( this );
		if (state != PASSIVE){
			state = HUNTING;
		}
	}
	
	public boolean isTargeting( Char ch){
		return enemy == ch;
	}

	//층을 잠그고 싸우는 보스가 체력을 1 잃을 때마다 회복과 충전이 더 이어지는 턴.
	//원작 보스는 damage()에서 직접 늘리므로 0으로 둠
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return 0;
	}

	@Override
	public void damage( int dmg, Object src ) {

		Object by = dealtBy( src );
		if (by == Dungeon.hero || by instanceof Item || by instanceof ArmorAbility) {
			BewilderGas.onHitByHero( this );
		}

		if (!isInvulnerable(src.getClass())) {
			if (state == SLEEPING) {
				HermitBell.onEnemyWoke( this );
				state = WANDERING;
			}
			if (!(src instanceof Corruption) && state != FLEEING) {
				if (state != HUNTING) {
					alerted = true;
					//assume the hero is hitting us in these common cases
					if (src instanceof Wand || src instanceof ArmorAbility) {
						aggro(Dungeon.hero);
						target = Dungeon.hero.pos;
					}
				} else {
					if (src instanceof Wand || src instanceof ArmorAbility) {
						recentlyAttackedBy.add(Dungeon.hero);
					}
				}
			}
		}
		
		int before = HP;
		super.damage( dmg, src );
		LockedFloor.onBossHurt( this, before - Math.max( HP, 0 ) );
	}
	
	
	private Object deathCause;
	//쓰러진 것이 아니라 스스로 사라지는 중. 처치로 치지 않는다
	protected boolean vanishing = false;

	//쓰러져도 조각으로 흩어질 뿐인 몬스터가 흩어지는 중. 처치는 조각을 걷어찰 때다
	protected boolean scattering = false;

	@Override
	public boolean isSlain() {
		return super.isSlain() && !scattering;
	}

	@Override
	public void destroy() {
		
		super.destroy();
		
		Dungeon.level.mobs.remove( this );

		if (Dungeon.hero.buff(MindVision.class) != null){
			Dungeon.observe();
			GameScene.updateFog(pos, 2);
		}

		if (Dungeon.hero.isAlive()) {
			
			if (isFoe() && !vanishing && !scattering) {
				countKill( deathCause );
				rewardHero();
			}
		}
	}

	//거느리던 것이 쓰러지거나 불러낸 저주가 풀려 함께 죽음. 처치로 세지 않을 뿐 전리품과 경험치는 그대로
	private boolean diesWithHost = false;

	public final void dieWithHost( Object cause ) {
		diesWithHost = true;
		die( cause );
	}

	//잠시 다른 것으로 바뀌어 있으면 곧 돌아올 본래 모습, 아니면 자신. 남은 부하를 세거나 함께 치우는 곳은 모두 이것으로 가린다
	public Mob trueForm() {
		return this;
	}

	//쓰러뜨린 것이 아니라 없애기만 함. 처치로 세지 않고 아무것도 주지 않음
	public void clearAway() {
		vanishing = true;
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	private boolean gone = false;

	//쓰러지거나 두려움에 달아나거나 양으로 바뀌어 다시는 돌아오지 않음. 여러 번 불려도 한 번만 알린다
	public final void goForGood() {
		if (gone) return;
		gone = true;
		onGone();
	}

	//없어지면 퀘스트나 층이 달라져야 하는 몬스터는 die()가 아니라 여기서 알린다. die()를 거치지 않고 없어지기도 하기 때문
	protected void onGone() {
	}

	private void countKill( Object cause ) {
		Bestiary.setSeen(getClass());
		if (diesWithHost) return;
		Statistics.enemiesSlain++;
		Iason.onEnemySlain( cause );
		Bestiary.countEncounter(getClass());
	}

	//처치한 영웅이 받는 것: 경험치, 묘지기의 시체
	private void rewardHero() {
		int exp = earnedExp( Dungeon.hero.lvl );

		if (exp > 0) {
			Dungeon.hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(exp), FloatingText.EXPERIENCE);
		}
		//레벨 상한에서는 경험치로 치지 않지만, 역행 중의 처치는 경험치로 충전되는 유물을 계속 충전한다
		int effectiveExp = exp == 0 && Dungeon.hero.lvl >= Hero.MAX_LEVEL ? ascentExp() : exp;
		Dungeon.hero.earnExp(DebtLedger.Debt.repayKill(Dungeon.hero, Dungeon.level.sealsExp() || neverRewards() ? 0 : EXP, effectiveExp), getClass());
		//in the vault level we manually progress ring IDing. 5 enemies defeated to an ID
		//처치 경험치로 이미 진행된 몫은 빼고 채워서, 경험치가 큰 적이어도 한 마리에 20%보다 빨라지지 않는다
		float ringID = 0.2f - exp / (float) Dungeon.hero.maxExp();
		if (ringID > 0 && Dungeon.level instanceof VaultLevel){
			Item ring = Dungeon.hero.belongings.ring();
			if (ring != null){
				ring.onHeroGainExp(ringID, Dungeon.hero);
			}
			Item misc = Dungeon.hero.belongings.misc();
			if (misc instanceof Ring){
				misc.onHeroGainExp(ringID, Dungeon.hero);
			}
		}

		if ((exp > 0 || TestMode.everyKillLeavesCorpse()) && Dungeon.hero.heroClass == HeroClass.GRAVEKEEPER){
			leftCorpse = Corpse.spawn(pos, false, spriteClass);
		}
	}
	
	@Override
	public void die( Object cause ) {

		deathCause = cause;
		if (!scattering) Extras.onMobDied( this );
		WanderingSoulMark.onHostDied( this );
		if (cause instanceof Abomination && alignment == Alignment.ENEMY && !scattering && countsForTalentStacks()) {
			GravekeeperTalents.onAbominationKill( (Abomination) cause );
		}

		if (cause == Chasm.class){
			//50% chance to round up, 50% to round down
			if (EXP % 2 == 1) EXP += Random.Int(2);
			EXP /= 2;
		}

		boolean byHero = cause == Dungeon.hero || cause instanceof Weapon || cause instanceof Weapon.Enchantment;
		if (alignment == Alignment.ENEMY && scattering){
			//걷어찰 때의 몸은 새 개체라, 서약을 건 몸이 쓰러지는 지금이 아니면 피의 서약을 지킬 수 없다
			if (byHero) GamblerTalents.keepOath(Dungeon.hero, this);

		} else if (alignment == Alignment.ENEMY){
			if (buff(Trap.HazardAssistTracker.class) != null){
				Statistics.hazardAssistedKills++;
			}

			DoubleSidedAce.placing( this::rollToDropLoot );

			if (byHero){
				Talent.onEnemyKilled(Dungeon.hero, this);
				if (!WarriorTalents.strikingBack()) rollLethalMomentum();
			} else if (cause instanceof BookOfTheDead || cause instanceof SoulPurge
					|| cause instanceof DeathSentenceMark || cause instanceof WanderingSoulMark){
				GravekeeperTalents.onEnemyKilled(Dungeon.hero, this);
			}

		}

		if (Dungeon.hero.isAlive() && !Dungeon.level.heroFOV[pos]) {
			GLog.i( Messages.get(this, "died") );
		}

		boolean falls = cause == Chasm.class || (Dungeon.level.pit[pos] && !flying);
		//타락은 쓰러진 몸을 아군으로 되살리므로 터질 몸이 남지 않는다. super.die()가 버프를 떼기 전에 묻는다
		boolean bursts = this instanceof BurstsAfterDeath && !falls
				&& buff( Corrupting.CorruptingTracker.class ) == null;
		if (bursts && sprite instanceof BurstingSprite) ((BurstingSprite) sprite).prime( pos );

		super.die( cause );

		if (bursts) BurstingBodies.leave( this, diedInOldSave ? 0 : ((BurstsAfterDeath) this).burstTurns() );

		if (!scattering) goForGood();
		ColosseumLevel.foeDown();
	}

	//흩어진 조각을 영웅이 걷어차 끝낸 것. 그 자리에 쓰러진 몸이 있는 것처럼 보상하지만, 어떤 무기로도 처치한 것이 아니다.
	//전리품은 저마다 따로 떨어뜨린다
	protected final void slainByKick() {
		Extras.onMobDied( this );
		SacrificialFire fire = (SacrificialFire) Dungeon.level.blobs.get( SacrificialFire.class );
		if (fire != null) fire.sacrifice( this );
		Talent.onEnemyKilled(Dungeon.hero, this);
		countKill( Dungeon.hero );
		rewardHero();
		DoubleSidedAce.placing( this::rollToDropLoot );
	}

	private void rollLethalMomentum() {
		if (Dungeon.hero.hasTalent(Talent.LETHAL_MOMENTUM)
				&& Random.Float() < 0.34f + 0.33f* Dungeon.hero.pointsInTalent(Talent.LETHAL_MOMENTUM)){
			Buff.affect(Dungeon.hero, Talent.LethalMomentumTracker.class, 0f);
			TalentAnnounce.show(Dungeon.hero, Talent.LETHAL_MOMENTUM);
		}
	}

	public float lootChance(){
		return withDropBonus( lootChance );
	}

	protected final float withDropBonus( float chance ){
		float dropBonus = RingOfWealth.dropChanceMultiplier( Dungeon.hero );

		dropBonus += ShardOfOblivion.lootChanceMultiplier()-1f;

		return chance * dropBonus;
	}

	//대도의 팔찌로 훔칠 확률과 훔쳐지는 물건. 따로 정하지 않으면 죽을 때의 전리품과 같다
	public float stealChance(){
		return lootChance();
	}

	public Item createStolenItem(){
		return createLoot();
	}

	public void onStolen(){
	}
	
	//처치한 영웅이 받는 경험치. 경험치를 고정하는 층에서는 레벨에 들어가지 않으므로 레벨 차이와 상관없이 준다
	public int killExp(){
		return killExp( Dungeon.hero.lvl );
	}

	private int killExp( int heroLvl ){
		if (neverRewards()) return 0;
		return heroLvl <= maxLvl || Dungeon.level.sealsExp() ? EXP : 0;
	}

	private int earnedExp( int heroLvl ){
		int exp = killExp( heroLvl );

		//during ascent, under-levelled enemies grant 10 xp each until level 30
		return exp == 0 && heroLvl < Hero.MAX_LEVEL ? ascentExp() : exp;
	}

	private int ascentExp(){
		if (Dungeon.hero.buff(AscensionChallenge.class) == null || maxLvl <= 0 || EXP <= 0) return 0;
		return Math.round(10 * spawningWeight());
	}

	//레벨 상한에 닿은 영웅은 경험치를 더 받지 못할 뿐이므로, 상한 바로 아래 레벨이었다면 받았을지로 따진다
	public final boolean givesExp(){
		return earnedExp( Math.min( Dungeon.hero.lvl, Hero.MAX_LEVEL-1 ) ) > 0;
	}

	//복제된 몸은 원본이 훔쳐 든 물건을 갖지 않는다. 물건을 훔치는 몬스터는 여기서 비운다
	public void forgetStolenItem(){
	}

	//다른 몬스터나 함정, 아이템이 불러낸 것. 경험치와 전리품을 주지 않고 특성이 처치로 얻는 중첩, 충전량, 회복, 방어막도 없다
	public final void markSummoned(){
		properties.add( Property.SUMMON );
		maxLvl = -2;
	}

	public final boolean isSummoned(){
		return hasProp( this, Property.SUMMON );
	}

	//소환물처럼 maxLvl이 음수인 적. 영웅의 레벨, 층, 특성과 상관없이 경험치도 전리품도 주지 않는다
	public final boolean neverRewards(){
		return maxLvl < 0 || isSummoned();
	}

	//투기장의 적은 갈라지거나 다시 일어선 것까지 전리품을 주지 않는다
	private static boolean inColosseum(){
		return Dungeon.level instanceof ColosseumLevel;
	}

	//경험의 물약으로 레벨 상한을 넘은 영웅도 상한 레벨인 것처럼 따진다
	public boolean outleveled(){
		if (inColosseum()) return true;
		return Math.min( Dungeon.hero.lvl, Hero.MAX_LEVEL ) > maxLvl + 2;
	}

	public void rollToDropLoot(){
		if (outleveled()) {
			//투기장에서도 행운의 무기로 쓰러뜨린 적은 제 전리품과 행운의 몫을 떨어뜨린다
			if (inColosseum() && !neverRewards() && killedWithLucky()) {
				//투기장에서 떨어진 것은 던전 전체의 한정 전리품 횟수를 쓰지 않는다
				Dungeon.LimitedDrops[] limits = Dungeon.LimitedDrops.values();
				int[] counts = new int[limits.length];
				for (Dungeon.LimitedDrops d : limits) counts[d.ordinal()] = d.count;
				dropOwnLoot();
				dropLuckyLoot();
				for (Dungeon.LimitedDrops d : limits) d.count = counts[d.ordinal()];
			}
			return;
		}

		MasterThievesArmband.StolenTracker stolen = buff(MasterThievesArmband.StolenTracker.class);
		if (stolen == null || !stolen.itemWasStolen()) {
			dropOwnLoot();
		}

		//ring of wealth logic
		if (RingOfWealth.bonusDropLevel(Dungeon.hero) > 0) {
			int rolls = 1;
			if (Char.isBoss(this)) rolls = 15;
			else if (Char.hasProp(this, Property.ELITE)) rolls = 5;
			ArrayList<Item> bonus = RingOfWealth.tryForBonusDrop(Dungeon.hero, rolls);
			if (bonus != null && !bonus.isEmpty()) {
				for (Item b : bonus) {
					dropLoot(b, pos).sprite.drop();
				}
				RingOfWealth.showFlareForBonusDrop(sprite);
			}
		}
		
		//lucky enchant logic
		dropLuckyLoot();

	}

	private void dropOwnLoot(){
		if (Random.Float() < lootChance()) {
			Item loot = createLoot();
			if (loot != null) {
				dropAtBody( loot );
			}
		}
	}

	protected final void dropLuckyLoot(){
		if (buff(Lucky.LuckProc.class) != null){
			for (Item luckyLoot : buff(Lucky.LuckProc.class).genLoot()) dropAtBody( luckyLoot );
			if (sprite != null) Lucky.showFlare(sprite);
		}
	}

	private void dropAtBody( Item item ){
		Heap heap = dropLoot( item, pos );
		if (heap.sprite != null) heap.sprite.drop();
	}

	//몬스터가 떨어뜨리는 아이템은 모두 여기로 바닥에 놓는다. 유품 읽기가 이 표시로 몬스터 드롭을 가린다.
	//몬스터가 훔쳐 간 영웅의 아이템은 돌려받는 것이라 표시하지 않는다
	public static Heap dropLoot( Item item, int cell ){
		if (!item.pickedUp) item.droppedByMonster = true;
		return Dungeon.level.drop( item, cell );
	}

	private boolean killedWithLucky(){
		Object weapon = deathCause == Dungeon.hero ? Dungeon.hero.belongings.attackingWeapon() : deathCause;
		return weapon instanceof Weapon && ((Weapon) weapon).hasEnchant( Lucky.class, Dungeon.hero );
	}

	protected Object loot = null;
	protected float lootChance = 0;
	
	@SuppressWarnings("unchecked")
	public Item createLoot() {
		Item item;
		if (loot instanceof Generator.Category) {

			item = Generator.randomUsingDefaults( (Generator.Category)loot );

		} else if (loot instanceof Class<?>) {

			if (ExoticPotion.regToExo.containsKey(loot)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					return Generator.random(ExoticPotion.regToExo.get(loot));
				}
			} else if (ExoticScroll.regToExo.containsKey(loot)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					return Generator.random(ExoticScroll.regToExo.get(loot));
				}
			}

			item = Generator.random( (Class<? extends Item>)loot );

		} else {

			item = (Item)loot;

		}
		return item;
	}

	public boolean countsForTalentStacks(){
		return !isSummoned();
	}

	public boolean interruptsHero(){
		return true;
	}

	public int talentStackValue(){
		if (Char.isBoss(this)) return 10;
		if (Char.hasProp(this, Char.Property.ELITE)) return 5;
		return 1;
	}

	public float spawningWeight(){
		return 1;
	}
	
	public boolean reset() {
		return false;
	}

	//예고해 둔 행동을 잊음. 겨눈 칸이나 방향을 들고 있는 몬스터가 구현함
	public void forgetForetold() {
	}
	
	public void beckon( int cell ) {
		
		notice();
		
		if (state == SLEEPING) HermitBell.onEnemyWoke( this );
		if (state != HUNTING && state != FLEEING) {
			state = WANDERING;
		}
		target = cell;
	}
	
	public String description() {
		return Messages.get(this, "desc");
	}

	public String info(){
		String desc = description();

		if (elevation() == Elevation.AIR) {
			desc += "\n\n" + Messages.get(Mob.class, "in_air");
		} else if (elevation() == Elevation.UNDERGROUND) {
			desc += "\n\n" + Messages.get(Mob.class, aquatic() ? "underwater" : "underground");
		}

		for (Buff b : buffs(ChampionEnemy.class)){
			desc += "\n\n_" + Messages.titleCase(b.name()) + "_\n" + b.desc();
		}

		return desc;
	}
	
	public void notice() {
		sprite.showAlert();
	}
	
	public void yell( String str ) {
		GLog.say( this instanceof NPC ? GLog.NPC : GLog.MONSTER, SpeakerPortrait.of( this ), name(), str );
	}

	//some mobs have an associated landmark entry, which is added when the hero sees them
	//mobs may also remove this landmark in some cases, such as when a quest is complete or they die
	public Notes.Landmark landmark(){
		return null;
	}

	public interface AiState {
		boolean act( boolean enemyInFOV, boolean justAlerted );
	}

	protected class Sleeping implements AiState {

		public static final String TAG	= "SLEEPING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			//debuffs cause mobs to wake as well
			for (Buff b : buffs()){
				if (b.type == Buff.buffType.NEGATIVE){
					awaken(enemyInFOV);
					if (state == SLEEPING){
						spend(TICK); //wait if we can't wake up for some reason
					}
					return true;
				}
			}

			//can be awoken by the least stealthy hostile present, not necessarily just our target
			if (enemyInFOV || (enemy != null && enemy.invisible > 0)) {

				float highestChance = Float.POSITIVE_INFINITY;
				Char closestHostile = null;

				for (Char ch : Actor.chars()){
					if (ElixirOfStealth.Stealthy.wakesNoOne(ch)) continue;
					if (fieldOfView[ch.pos] && ch.invisible == 0 && ch.alignment != alignment && ch.alignment != Alignment.NEUTRAL){
						float bestChance = detectionChance(ch);
						if (ch instanceof Hero && Dungeon.hero.hasTalent(Talent.SILENT_STEPS)){
							if (distance(ch) >= 4 - Dungeon.hero.pointsInTalent(Talent.SILENT_STEPS)) {
								bestChance = Float.POSITIVE_INFINITY;
							}
						}
						//flying characters are naturally stealthy
						if (ch.flying && distance(ch) >= 2){
							bestChance = Float.POSITIVE_INFINITY;
						}
						if (bestChance < highestChance){
							highestChance = bestChance;
							closestHostile = ch;
						}
					}
				}

				if (closestHostile != null && Random.Float() < detectionChance(closestHostile)) {
					awaken(enemyInFOV);
					if (state == SLEEPING){
						spend(TICK); //wait if we can't wake up for some reason
					}
					return true;
				}

			}

			enemySeen = false;
			spend( TICK );

			return true;
		}

		//chance is 1 in (distance + stealth)
		protected float detectionChance( Char enemy ){
			return WatchmanLantern.detectionMultiplier( enemy ) * ElixirOfStealth.Stealthy.noticeMultiplier( enemy ) / (distance( enemy ) + enemy.stealth());
		}

		protected void awaken( boolean enemyInFOV ){
			HermitBell.onEnemyWoke( Mob.this );

			//enemySeen은 다음 행동 때 켜진다. 깨느라 보내는 1턴 동안은 아직 기습당한다
			if (enemyInFOV) {
				notice();
				state = HUNTING;
				target = enemy.pos;
			} else {
				notice();
				state = WANDERING;
				target = Dungeon.level.randomDestination( Mob.this );
			}

			callSwarm();
			spend(TIME_TO_WAKE_UP);
		}
	}

	private static final int SWARM_RANGE = 12;

	private void callSwarm() {
		if (alignment != Alignment.ENEMY || !Dungeon.isChallenged( Challenges.SWARM_INTELLIGENCE )) return;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.paralysed <= 0
					&& Dungeon.level.distance( pos, mob.pos ) <= SWARM_RANGE
					&& mob.state != mob.HUNTING) {
				mob.beckon( target );
			}
		}
	}

	protected class Wandering implements AiState {

		public static final String TAG	= "WANDERING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && (justAlerted || Random.Float() < detectionChance(enemy))) {

				return noticeEnemy();

			} else {

				return continueWandering();

			}
		}

		//chance is 1 in (distance/2 + stealth)
		protected float detectionChance( Char enemy ){
			return WatchmanLantern.detectionMultiplier( enemy ) * ElixirOfStealth.Stealthy.noticeMultiplier( enemy ) / (distance( enemy ) / 2f + enemy.stealth());
		}

		protected boolean noticeEnemy(){
			enemySeen = true;
			
			notice();
			alerted = true;
			state = HUNTING;
			target = enemy.pos;
			
			callSwarm();
			
			return true;
		}
		
		protected boolean continueWandering(){
			enemySeen = false;
			
			int oldPos = pos;
			if (target != -1 && getCloser( target )) {
				spend( 1 / speed() );
				return moveSprite( oldPos, pos );
			} else {
				target = randomDestination();
				spend( TICK );
			}
			
			return true;
		}

		protected int randomDestination(){
			return Dungeon.level.randomDestination( Mob.this );
		}
		
	}

	//we keep a list of characters we were recently hit by, so we can switch targets if needed
	protected ArrayList<Char> recentlyAttackedBy = new ArrayList<>();

	protected class Hunting implements AiState {

		public static final String TAG	= "HUNTING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			return chase( enemyInFOV, justAlerted );
		}

		final boolean chase( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy ) && !BewilderGas.spares( Mob.this, enemy )) {

				recentlyAttackedBy.clear();
				target = enemy.pos;
				return doAttack( enemy );

			} else {

				//if we cannot attack our target, but were hit by something else that
				// is visible and attackable or closer, swap targets
				if (handleRecentAttackers()){
					return act( true, justAlerted );
				}

				if (enemyInFOV) {
					target = enemy.pos;
				} else if (enemy == null) {
					sprite.showLost();
					state = WANDERING;
					target = ((Mob.Wandering)WANDERING).randomDestination();
					spend( TICK );
					return true;
				}
				
				int oldPos = pos;
				if (target != -1 && getCloser( target )) {
					
					spend( 1 / speed() );
					return moveSprite( oldPos,  pos );

				} else {

					return handleUnreachableTarget(enemyInFOV, justAlerted);
				}
			}
		}

		protected boolean handleRecentAttackers(){
			boolean swapped = false;
			if (!recentlyAttackedBy.isEmpty()){
				for (Char ch : recentlyAttackedBy){
					if (ch != null && ch.isActive() && Actor.chars().contains(ch) && alignment != ch.alignment && fieldOfView[ch.pos] && ch.invisible == 0 && !isCharmedBy(ch) && !BewilderGas.spares(Mob.this, ch)) {
						if (canAttack(ch) || enemy == null || Dungeon.level.distance(pos, ch.pos) < Dungeon.level.distance(pos, enemy.pos)) {
							enemy = ch;
							target = ch.pos;
							swapped = true;
						}
					}
				}
				recentlyAttackedBy.clear();
			}
			return swapped;
		}

		//prevents rare infinite loop cases
		protected boolean recursing = false;

		//Try to switch targets to another enemy that is closer or reachable
		//unless we have already done that and still can't move toward them, then move on.
		protected boolean handleUnreachableTarget(boolean enemyInFOV, boolean justAlerted){
			if (!recursing) {
				Char oldEnemy = enemy;
				enemy = null;
				enemy = chooseEnemy();
				if (enemy != null && enemy != oldEnemy && !BewilderGas.spares(Mob.this, enemy)) {
					recursing = true;
					boolean result = act(enemyInFOV, justAlerted);
					recursing = false;
					return result;
				}
			}

			spend( TICK );
			if (!enemyInFOV) {
				sprite.showLost();
				state = WANDERING;
				target = ((Mob.Wandering)WANDERING).randomDestination();
			}
			return true;
		}
	}

	//essentially a more aggressive version of wandering, where target pos is updated like hunting
	//not currently used directly by mobs outside of the vault, which also add more behaviour here
	protected class Investigating extends Wandering {

		public static final String TAG	= "INVESTIGATING";

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV){
				target = enemy.pos;
			} else {
				//we lose our target BEFORE reaching their last known position
				if (Dungeon.level.distance(pos, target) <= 1){
					sprite.showLost();
					state = WANDERING;
					target = ((Mob.Wandering)WANDERING).randomDestination();
					spend( TICK );
					return true;
				}
			}
			return super.act(enemyInFOV, justAlerted);
		}

		//same detection chance as wandering

	}

	protected class Fleeing implements AiState {

		public static final String TAG	= "FLEEING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			return runAway( enemyInFOV, justAlerted );
		}

		final boolean runAway( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			Terror point = buff( Terror.class );
			if (point != null && point.fleeFrom >= 0) {
				target = point.fleeFrom;
			//triggers escape logic when 0-dist rolls a 6 or greater.
			} else if (enemy == null || !enemyInFOV && 1 + Random.Int(Dungeon.level.distance(pos, target)) >= 6){
				escaped();
				if (state != FLEEING){
					spend( TICK );
					return true;
				}
			
			//if enemy isn't in FOV, keep running from their previous position.
			} else if (enemyInFOV) {
				target = enemy.pos;
			}

			int oldPos = pos;
			if (target != -1 && getFurther( target )) {

				spend( 1 / speed() );
				return moveSprite( oldPos, pos );

			} else {

				spend( TICK );
				nowhereToRun();

				return true;
			}
		}

		protected void escaped(){
			//does nothing by default, some enemies have special logic for this
		}

		//enemies will turn and fight if they have nowhere to run and aren't affect by terror
		protected void nowhereToRun() {
			if (!isAfraid()) {
				if (enemySeen) {
					sprite.showStatus(CharSprite.WARNING, Messages.get(Mob.class, "rage"));
					state = HUNTING;
				} else {
					state = WANDERING;
				}
			}
		}
	}

	protected class Passive implements AiState {

		public static final String TAG	= "PASSIVE";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			spend( TICK );
			return true;
		}
	}
	
	
	private static ArrayList<Mob> heldAllies = new ArrayList<>();

	public static void holdAllies( Level level ){
		holdAllies(level, Dungeon.hero.pos);
	}

	public static void holdAlliesLeavingFloor( Level level, int destDepth, int destBranch ){
		boolean betweenMainFloors = Dungeon.branch == 0 && destBranch == 0;
		recallSummons( level, destDepth, destBranch );
		WandOfLivingEarth.EarthGuardian.recallAll( level );
		holdAllies( level, Dungeon.hero.pos, betweenMainFloors );
		if (betweenMainFloors && Dungeon.level == level) GravekeeperTalents.leaveFloor( level );
	}

	//갈래 층으로 가거나 갈래 층을 떠나면 유령, 망자, 흉물이 사라지고 충전을 돌려받는다.
	//금고와 투기장은 원래 층을 멈춰 둔 채 드나드는 곳이라 그대로 둔다
	public static void recallSummons( Level level, int destDepth, int destBranch ){
		if (Dungeon.branch == 0 && destBranch == 0) return;
		if (EscapeCrystal.pausedPlace() || EscapeCrystal.pausedPlace( destDepth, destBranch )) return;
		DriedRose.recallGhost( level );
		GravekeeperTalents.leaveFloor( level );
	}

	public static void recallLeftSummons( Level level ){
		DriedRose.removeLeftGhosts( level );
		GravekeeperTalents.leaveFloor( level );
	}

	public static void holdAllies( Level level, int holdFromPos ){
		holdAllies( level, holdFromPos, true );
	}

	public static void holdAllies( Level level, int holdFromPos, boolean withMinions ){
		heldAllies.clear();
		ArrayList<DeadMinion> followers = withMinions && Dungeon.hero != null && Dungeon.level == level
				? GravekeeperTalents.followers( level, holdFromPos ) : new ArrayList<DeadMinion>();
		for (DeadMinion minion : followers) {
			if (minion instanceof Abomination) ((Abomination) minion).followHero();
			level.mobs.remove( minion );
			heldAllies.add( minion );
		}
		for (Mob mob : level.mobs.toArray( new Mob[0] )) {
			//preserve directable allies no matter where they are
			if (mob instanceof DirectableAlly) {
				((DirectableAlly) mob).clearDefensingPos();
				level.mobs.remove( mob );
				heldAllies.add(mob);
				
			//preserve other intelligent allies if they are near the hero
			} else if (mob.alignment == Alignment.ALLY
					&& mob.intelligentAlly
					&& Dungeon.level.distance(holdFromPos, mob.pos) <= 5){
				level.mobs.remove( mob );
				heldAllies.add(mob);
			}
		}
	}

	//옮기려고 층에서 잠깐 빼낸 아군인지. 아직 턴에는 남아 있어 Actor.findChar로는 옛 자리에 보인다
	public static boolean isHeld( Char ch ){
		return ch instanceof Mob && heldAllies.contains( ch );
	}

	public static void restoreAllies( Level level, int pos ){
		restoreAllies(level, pos, -1);
	}

	public static void restoreAllies( Level level, int pos, int gravitatePos ){
		if (!heldAllies.isEmpty()){
			
			ArrayList<Integer> candidatePositions = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				if (!Dungeon.level.solid[i+pos] && !Dungeon.level.avoid[i+pos] && level.findMob(i+pos) == null){
					candidatePositions.add(i+pos);
				}
			}

			//gravitate pos sets a preferred location for allies to be closer to
			if (gravitatePos == -1) {
				Collections.shuffle(candidatePositions);
			} else {
				Collections.sort(candidatePositions, new Comparator<Integer>() {
					@Override
					public int compare(Integer t1, Integer t2) {
						return Dungeon.level.distance(gravitatePos, t1) -
								Dungeon.level.distance(gravitatePos, t2);
					}
				});
			}

			for (Mob ally : heldAllies) {

				level.mobs.add(ally);
				ally.state = ally.WANDERING;
				
				if (candidatePositions.isEmpty()) candidatePositions = freeCellsAround( level, pos );
				if (!candidatePositions.isEmpty()){
					ally.pos = candidatePositions.remove(0);
				} else {
					ally.pos = pos;
				}
				if (ally.sprite != null) ally.sprite.place(ally.pos);

				if (ally.fieldOfView == null || ally.fieldOfView.length != level.length()){
					ally.fieldOfView = new boolean[level.length()];
				}
				Dungeon.level.updateFieldOfView( ally, ally.fieldOfView );
				
			}
		}
		heldAllies.clear();
	}
	
	//바로 곁이 다 찼을 때 설 자리. 닫힌 문 너머로 가지 않게 걸어서 닿는 칸만 가까운 순서로 준다
	private static ArrayList<Integer> freeCellsAround( Level level, int pos ){
		PathFinder.buildDistanceMap( pos, level.passable );
		int[] steps = PathFinder.distance.clone();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < level.length(); cell++) {
			if (cell != pos && steps[cell] != Integer.MAX_VALUE
					&& !level.solid[cell] && !level.avoid[cell] && level.findMob( cell ) == null) {
				cells.add( cell );
			}
		}
		Collections.sort( cells, ( a, b ) -> steps[a] - steps[b] );
		return cells;
	}

	public static void clearHeldAllies(){
		heldAllies.clear();
	}


	// *** Alternative investigating, wandering, and sleeping behaviour for stealth gameplay ***
	// Currently exclusively used in the dwarven vault

	//swaps AI logic for stealth gameplay.
	// This is persisted over save/load, mobs with custom AI logic may need to override this
	public void activateSteathGameplayBehaviour(){
		if (!usingStealthGamePlay) {
			usingStealthGamePlay = true;
			AiState oldInvestigate = INVESTIGATING;
			INVESTIGATING = new StealthGameplayInvestigating();
			if (state == oldInvestigate) {
				state = INVESTIGATING;
			}

			AiState oldWander = WANDERING;
			WANDERING = new StealthGameplayWandering();
			if (state == oldWander) {
				state = WANDERING;
			}

			AiState oldSleep = SLEEPING;
			SLEEPING = new StealthGameplaySleeping();
			if (state == oldSleep){
				state = SLEEPING;
			}
		}
	}

	private boolean usingStealthGamePlay;

	//detection chance is lower on the first turn of investigating
	private int investigatingTurns;

	protected class StealthGameplayInvestigating extends Investigating {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV){
				investigatingTurns++;
			} else {
				investigatingTurns = 0;
			}
			return super.act(enemyInFOV, justAlerted);
		}

		@Override
		//chance is 1 in (distance/2 + stealth) at base (classic wandering), but reduced if enemy was only just seen
		protected float detectionChance( Char enemy ){
			float chance = 1 / (distance( enemy ) / 2f + enemy.stealth());
			if (investigatingTurns == 1 && chance <= 1){
				chance -= 0.33f;
			}
			return chance;
		}
	}

	public void setupStealthGameplayWanderPositions(int[] wanderPositions, int startingIdx){
		this.wanderPositions = wanderPositions;
		wanderPosIdx = startingIdx;
	}

	//in stealth gameplay mobs wander to more consistent pre-determined locations
	private int wanderPosIdx = 0;
	private int[] wanderPositions;

	protected class StealthGameplayWandering extends Wandering {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			return super.act(enemyInFOV, justAlerted);
		}

		@Override
		protected float detectionChance( Char enemy ){
			//defaults to 1 in (distance + stealth) (classic sleeping detection)
			if (!Dungeon.level.adjacent(pos, previousPos)){
				return 1 / (distance( enemy ) + enemy.stealth());
			}

			float movementDir = PointF.angle(Dungeon.level.cellToPoint(previousPos), Dungeon.level.cellToPoint(pos))/PointF.G2R;;
			float enemyDir = PointF.angle(Dungeon.level.cellToPoint(pos), Dungeon.level.cellToPoint(enemy.pos))/PointF.G2R;
			//classic wandering detection if enemy is touching a 75 degree cone of vision and within 6 tiles
			if (Math.abs(enemyDir - movementDir) <= 37.5f && Dungeon.level.distance(pos, enemy.pos) <= 6){
				return 1 / (distance( enemy ) / 2f + enemy.stealth());
			//classic sleeping (i.e. default) detection if enemy is touching a 150 degree vision cone
			} else if (Math.abs(enemyDir - movementDir) <= 75f){
				return 1 / (distance( enemy ) + enemy.stealth());
			//otherwise uses very low chance detection (1/8 at 2 tiles, 0% at 3+)
			} else {
				float chance = 1 / (float)Math.pow((distance( enemy ) + enemy.stealth()), 3);
				if (chance < 0.1f){
					return 0;
				} else {
					return chance;
				}
			}
		}

		@Override
		protected boolean noticeEnemy() {
			super.noticeEnemy();
			alerted = false;
			state = INVESTIGATING;
			investigatingTurns = 0;
			sprite.showInvestigate();
			spend(TICK);
			//hero must know if they are detected
			if (!Dungeon.level.heroFOV[pos]){
				Buff.affect(Dungeon.hero, TalismanOfForesight.CharAwareness.class, 1f).charID = id();
			}
			return true;
		}

		@Override
		protected int randomDestination() {
			//stay still by default if given no other wandering behaviour
			if (wanderPositions == null){
				wanderPositions = new int[1];
				wanderPositions[0] = pos;
			}

			int wanderPos = wanderPositions[wanderPosIdx];
			if (wanderPos == pos) {
				if (wanderPositions.length > 1) {
					wanderPosIdx++;
					if (wanderPosIdx == wanderPositions.length) {
						wanderPosIdx = 0;
					}
					wanderPos = wanderPositions[wanderPosIdx];
				} else {
					//reset this, representing the mob looking around in place
					previousPos = pos;
					sprite.idle();
				}
			}
			return wanderPos;
		}
	}

	protected class StealthGameplaySleeping extends Sleeping {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			//stay still by default if given no other wandering behaviour
			if (wanderPositions == null){
				wanderPositions = new int[1];
				wanderPositions[0] = pos;
			}
			return super.act(enemyInFOV, justAlerted);
		}

		protected void awaken(boolean enemyInFOV) {
			super.awaken(enemyInFOV);
			if (state == HUNTING){
				alerted = false;
				state = INVESTIGATING;
				investigatingTurns = 0;
				sprite.showInvestigate();
				//hero must know if they are detected
				if (!Dungeon.level.heroFOV[pos]){
					Buff.affect(Dungeon.hero, TalismanOfForesight.CharAwareness.class, 1f).charID = id();
				}
			}
		}

		//chance is 1 in (distance + stealth)^2
		//set to 0 if below 10% (usually happens at 4+ distance)
		@Override
		protected float detectionChance( Char enemy ){
			float chance = 1 / (float)Math.pow((distance( enemy ) + enemy.stealth()), 2);
			if (chance < 0.1f){
				return 0;
			} else {
				return chance;
			}
		}
	}
}


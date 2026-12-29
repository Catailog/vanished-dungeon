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

package dev.catailog.vanisheddungeon.actors.mobs.npcs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.HarpoonRopes;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.RaiderTalents;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.PirateSailorSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//검은 깃발에 나타나는 선원. 깃발 근처에 들어온 적에게만 덤비고, 깃발이 사라지면 함께 떠난다
public class PirateSailor extends NPC {

	{
		spriteClass = PirateSailorSprite.class;

		alignment = Alignment.ALLY;
		state = HUNTING;

		properties.add( Property.SUMMON );
	}

	//나타날 빈 칸을 찾는 거리
	private static final int BOARDING = 3;

	//CrewGear에서 이 선원의 장비가 있는 자리
	private int number = 0;

	static int health( Hero hero ) {
		return 20 + 2 * hero.lvl;
	}

	//맨손이든 무기든 란의 레벨만큼 더 아프게 때린다. 빠른 무기가 더 자주 받지 않게 공격 간격에 비례한다
	private int levelDamage() {
		return Math.round( Dungeon.hero.lvl / 5f * (weapon() == null ? 1f : weapon().delayFactor( this )) );
	}

	//깃발에서 가까운 빈 칸부터 채운다. 자리가 모자라면 그만큼 덜 나타난다
	public static void board( Hero hero, int flag ) {
		PathFinder.buildDistanceMap( flag, Dungeon.level.passable, BOARDING );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (PathFinder.distance[cell] != Integer.MAX_VALUE && !Dungeon.level.avoid[cell] && Actor.findChar( cell ) == null) cells.add( cell );
		}
		Random.shuffle( cells );
		int[] steps = PathFinder.distance.clone();
		cells.sort( ( a, b ) -> steps[a] - steps[b] );

		for (int i = 0; i < Math.min( RaiderTalents.crewSize( hero ), cells.size() ); i++) {
			PirateSailor sailor = new PirateSailor();
			sailor.number = i;
			sailor.pos = cells.get( i );
			sailor.HP = sailor.HT = health( hero );
			sailor.defenseSkill = 4 + hero.lvl;
			GameScene.add( sailor );
			Dungeon.level.occupyCell( sailor );
			if (Dungeon.level.heroFOV[sailor.pos]) CellEmitter.get( sailor.pos ).burst( Speck.factory( Speck.WOOL ), 4 );
		}
	}

	public static void leave() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (!(mob instanceof PirateSailor)) continue;
			if (Dungeon.level.heroFOV[mob.pos]) CellEmitter.get( mob.pos ).burst( Speck.factory( Speck.WOOL ), 4 );
			mob.clearAway();
		}
	}

	private MeleeWeapon weapon() {
		RaiderTalents.CrewGear gear = RaiderTalents.CrewGear.of( Dungeon.hero );
		return gear == null ? null : gear.weapon( number );
	}

	private Armor armor() {
		RaiderTalents.CrewGear gear = RaiderTalents.CrewGear.of( Dungeon.hero );
		return gear == null ? null : gear.armor( number );
	}

	@Override
	protected boolean act() {
		if (PirateFlag.standing( Dungeon.hero ) == null) {
			clearAway();
			return true;
		}
		return super.act();
	}

	@Override
	public int damageRoll() {
		if (weapon() == null) return Random.NormalIntRange( 1, 8 ) + levelDamage();
		return Math.round( weapon().damageRoll( this ) * RaiderTalents.crewGearFactor( Dungeon.hero ) ) + levelDamage();
	}

	@Override
	public float attackDelay() {
		return weapon() == null ? super.attackDelay() : super.attackDelay() * weapon().delayFactor( this );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || weapon() != null && weapon().canReach( this, enemy.pos );
	}

	@Override
	public void hitSound( float pitch ) {
		if (weapon() == null) super.hitSound( pitch );
		else                  weapon().hitSound( pitch );
	}

	@Override
	public int drRoll() {
		int gear = 0;
		if (armor() != null)  gear += Random.NormalIntRange( armor().DRMin(), armor().DRMax() );
		if (weapon() != null) gear += Random.NormalIntRange( 0, weapon().defenseFactor( this ) );
		return super.drRoll() + Math.round( gear * RaiderTalents.crewGearFactor( Dungeon.hero ) );
	}

	@Override
	public int defenseSkill( Char enemy ) {
		int evasion = super.defenseSkill( enemy );
		return armor() == null || evasion == 0 ? evasion : Math.max( 0, Math.round( armor().evasionFactor( this, evasion ) ) );
	}

	@Override
	public int attackSkill( Char target ) {
		int accuracy = 10 + Dungeon.hero.lvl;
		return weapon() == null ? accuracy : Math.round( accuracy * weapon().accuracyFactor( this, target ) );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (weapon() != null) damage = weapon().proc( this, enemy, damage );
		if (enemy instanceof Mob) ((Mob) enemy).aggro( this );
		return damage;
	}

	private boolean inReach( int cell ) {
		PirateFlag flag = PirateFlag.standing( Dungeon.hero );
		return flag != null && Dungeon.level.distance( flag.pos, cell ) <= RaiderTalents.crewReach( Dungeon.hero );
	}

	private boolean mayFight( Char ch ) {
		return ch != null && ch.isAlive() && ch.isFoe() && ch.invisible == 0 && inReach( ch.pos )
				&& fieldOfView != null && fieldOfView[ch.pos] && !ch.isInvulnerable( getClass() ) && !isCharmedBy( ch );
	}

	//작살이 꽂힌 적, 그다음 가까운 적. 깃발 근처를 벗어난 적은 놓아 준다
	@Override
	protected Char chooseEnemy() {
		Char hooked = HarpoonRopes.stuckFoe( Dungeon.hero );
		if (mayFight( hooked )) return hooked;
		if (mayFight( enemy )) return enemy;
		Char closest = null;
		for (Mob mob : Dungeon.level.mobs) {
			if (mayFight( mob ) && mob.state != mob.PASSIVE && (closest == null || Dungeon.level.trueDistance( pos, mob.pos ) < Dungeon.level.trueDistance( pos, closest.pos ))) closest = mob;
		}
		return closest;
	}

	@Override
	protected boolean getCloser( int target ) {
		PirateFlag flag = PirateFlag.standing( Dungeon.hero );
		if (flag != null && (state == WANDERING || !inReach( target ))) this.target = target = flag.pos;
		return super.getCloser( target );
	}

	@Override
	public String name() {
		return Messages.get( this, "numbered", number + 1 );
	}

	@Override
	public String description() {
		return super.description() + "\n\n" + Messages.get( this, "gear",
				weapon() == null ? Messages.get( this, "none" ) : Messages.titleCase( weapon().trueName() ),
				armor() == null ? Messages.get( this, "none" ) : Messages.titleCase( armor().trueName() ) );
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	private static final String NUMBER = "number";
	private static final String EVASION = "evasion";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( NUMBER, number );
		bundle.put( EVASION, defenseSkill );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		number = bundle.getInt( NUMBER );
		defenseSkill = bundle.getInt( EVASION );
	}
}

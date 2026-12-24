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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.DeadWrath;
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.NPC;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.DeadMinionSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.CellTurns;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class DeadMinion extends NPC implements CellTurns.Source {

	public static final float LIFETIME = 100f;

	//소환수 남은 시간의 HUD 아이콘(talent_icons.png 칸)
	public static final int LIFETIME_ICON = 811;

	{
		spriteClass = DeadMinionSprite.class;

		alignment = Alignment.ALLY;
		state = HUNTING;

		actPriority = MOB_PRIO + 1;

		HP = HT = 8;
		defenseSkill = 4;

		properties.add( Property.UNDEAD );
		properties.add( Property.INORGANIC );

		immunities.add( AllyBuff.class );
	}

	public int level = 0;
	public int temper = 0;
	public int summonCost = 0;
	public float lifetime = LIFETIME;
	//지난 행동부터 흐른 턴. 빨라지거나 느려진 소환수도 같은 턴 뒤에 사라지도록 행동 수로 세지 않음
	private float sinceAct = 1f;
	protected boolean faded = false;
	private boolean reportedGone = false;

	public void setup( BookOfTheDead book, Hero hero, int cost ) {
		level = book.level();
		temper = book.temper;
		summonCost = cost;
		lifetime = LIFETIME;
		applyStats( book );
		HP = HT;
		showLifetime();
	}

	public void refreshStats( BookOfTheDead book ) {
		float share = HP / (float)HT;
		temper = book.temper;
		applyStats( book );
		HP = Math.min( HT, Math.max( 1, Math.round( HT * share ) ) );
	}

	protected float healthScale() {
		return 1f;
	}

	protected float damageScale() {
		return 1f;
	}

	//단련의 의식(흉물은 덧댄 살점도 더함) 한 번마다 체력과 공격력이 GROWTH_STEP씩 늘어남
	protected int growthSteps() {
		return temper;
	}

	private float growth() {
		return 1f + GravekeeperTalents.GROWTH_STEP * growthSteps();
	}

	protected void applyStats( BookOfTheDead book ) {
		HT = Math.max( 1, Math.round( GravekeeperTalents.minionHealth( level ) * healthScale() * growth() ) );
		applyEvasion();
	}

	private void applyEvasion() {
		defenseSkill = 4 + level;
	}

	public boolean isAbomination() {
		return false;
	}

	@Override
	protected boolean act() {
		if (!isAbomination()) {
			lifetime -= sinceAct;
			sinceAct = 0;
			if (lifetime < 0.001f) {
				fade();
				return true;
			}
		}
		return super.act();
	}

	@Override
	protected void spendConstant( float time ) {
		float before = cooldown();
		super.spendConstant( time );
		sinceAct += cooldown() - before;
	}

	@Override
	protected void postpone( float time ) {
		float before = cooldown();
		super.postpone( time );
		sinceAct += cooldown() - before;
	}

	public void fade() {
		faded = true;
		die( null );
	}

	@Override
	public void die( Object cause ) {
		//치명 피해는 여기 올 때 이미 체력이 0이라서, 살아 있다고 첫 호출이라 볼 수 없음
		//이미 한 처리는 따로 기억해 둠
		if (!reportedGone) {
			reportedGone = true;
			GravekeeperTalents.onMinionGone( this, !faded );
		}
		super.die( cause );
	}

	@Override
	public int damageRoll() {
		float damage = Random.NormalIntRange( GravekeeperTalents.minionMinDamage( level ), GravekeeperTalents.minionMaxDamage( level ) )
				* damageScale() * growth();
		if (enemy != null) {
			damage *= GravekeeperTalents.flankingBonus( enemy );
		}
		int rolled = Math.round( damage );
		if (Dungeon.hero != null && Dungeon.hero.buff( DeadWrath.class ) != null) {
			rolled += DeadWrath.BONUS;
		}
		return rolled;
	}

	@Override
	public int attackSkill( Char target ) {
		return 8 + 2 * level;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, level / 2 );
	}

	@Override
	public int turnsAt( int cell ) {
		return !isAbomination() && cell == pos ? (int) Math.ceil( lifetime ) : 0;
	}

	private void showLifetime() {
		if (!isAbomination() && buff( Lifetime.class ) == null) new Lifetime().attachTo( this );
	}

	//조사 창에 남은 턴을 보인다. lifetime에서 다시 만들어지는 표시라 저장하지 않도록 비정적 내부 클래스로 둔다(Bundle이 건너뜀)
	public class Lifetime extends Buff {

		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public int talentIcon() {
			return LIFETIME_ICON;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( turnsAt( pos ) );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, 1f - lifetime / LIFETIME );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", turnsAt( pos ) );
		}
	}

	private static final String LEVEL = "level";
	private static final String TEMPER = "temper";
	private static final String SUMMON_COST = "summon_cost";
	private static final String LIFETIME_LEFT = "lifetime";
	private static final String SINCE_ACT = "since_act";
	private static final String FADED = "faded";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVEL, level );
		bundle.put( TEMPER, temper );
		bundle.put( SUMMON_COST, summonCost );
		bundle.put( LIFETIME_LEFT, lifetime );
		bundle.put( SINCE_ACT, sinceAct );
		bundle.put( FADED, faded );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		level = bundle.getInt( LEVEL );
		applyEvasion();
		temper = bundle.getInt( TEMPER );
		summonCost = bundle.getInt( SUMMON_COST );
		lifetime = Math.min( LIFETIME, bundle.getFloat( LIFETIME_LEFT ) );
		if (bundle.contains( SINCE_ACT )) sinceAct = bundle.getFloat( SINCE_ACT );
		faded = bundle.getBoolean( FADED );
		showLifetime();
	}
}

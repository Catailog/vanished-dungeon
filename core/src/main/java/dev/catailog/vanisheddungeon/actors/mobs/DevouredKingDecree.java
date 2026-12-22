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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingRules.Command;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingRules.Deeds;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingRules.Order;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingRules.Plan;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Restraint;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.potions.exotic.PotionOfCleansing;
import dev.catailog.vanisheddungeon.items.wands.DamageWand;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.SpeakerPortrait;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;

public class DevouredKingDecree extends DevouredKing {

	private static final int FIRST_ORDER = 3;

	private static final float ROOTS    = 1f;
	private static final float CRIPPLE  = 3f;
	private static final float WEAKNESS = 5f;

	private static final int KING_COLOR = 0xFFD75E;
	private static final int YOG_COLOR  = 0xC9A2FF;

	private int orderTimer;
	private final List<Command> commands = new ArrayList<>();
	private int left;
	private Deeds deeds;
	private Trace trace;
	private boolean struckNow;
	private int kept = 0;
	private float cleansedUntil = 0;
	private int soldierTimer;
	private int lastSoldiers;

	@Override
	protected void onStage() {
		endOrder();
		orderTimer = FIRST_ORDER;
		if (inLastPhase()) {
			resetKept();
			Buff.affect( this, DevouredKingSurge.class ).start();
			soldierTimer = 0;
			lastSoldiers = 0;
		}
		if (withSoldiers()) return;
		if (phase == DevouredKingRules.YOG_PHASE)  GLog.w( Messages.get( this, "yog_joins" ) );
		if (phase == DevouredKingRules.PAIR_PHASE) GLog.w( Messages.get( this, "pairs" ) );
	}

	@Override
	protected void onOpened() {
		yell( Messages.get( this, "lucid" ) );
	}

	@Override
	protected boolean fight() {
		watchCleanse();
		if (inLastPhase()) {
			if (--soldierTimer <= 0) {
				soldierTimer = DevouredKingRules.lastSoldierEvery( hard() );
				lastSoldiers = Math.min( DevouredKingRules.lastSoldiersAlive( hard() ), lastSoldiers + 1 );
			}
			for (int i = soldiers().size(); i < lastSoldiers; i++) callSoldier();
			return stroll( buff( DevouredKingSurge.Eruption.class ) != null );
		}
		if (!commands.isEmpty() && !seesHero()) loseHero();
		if (!commands.isEmpty()) {
			watchHero();
			if (--left <= 0) return judge();
			showOrder();
			return waitForHero();
		}

		if (seesHero() && --orderTimer <= 0 && heroCanObey() && give()) return waitForHero();

		if (!withSoldiers()) return chase();
		spend( TICK );
		return true;
	}

	//영웅이 다음에 움직인 바로 뒤에 다시 차례가 오므로, 남은 행동은 영웅이 쓴 행동 수가 된다
	private boolean waitForHero() {
		spendConstant( Math.max( 0.1f, Dungeon.hero.cooldown() ) );
		return true;
	}

	private void loseHero() {
		endOrder();
		orderTimer = FIRST_ORDER;
		for (DevouredKingSoldier soldier : soldiers()) soldier.forget();
		GLog.i( Messages.get( this, "lost_sight" ) );
	}

	void watchCleanse() {
		PotionOfCleansing.Cleanse cleanse = Dungeon.hero.buff( PotionOfCleansing.Cleanse.class );
		float ends = cleanse == null ? 0 : Actor.now() + cleanse.visualcooldown();
		if (ends > cleansedUntil + 0.5f) {
			Buff.affect( Dungeon.hero, FreeWill.class ).left = DevouredKingRules.ORDERS_FORGIVEN;
		}
		if (cleanse != null) cleansedUntil = ends;
	}

	private boolean heroCanObey() {
		return !Dungeon.hero.rooted && Dungeon.hero.paralysed <= 0;
	}

	private Hall hallNow() {
		Hero hero = Dungeon.hero;
		Hall hall = new Hall();
		hall.width = Dungeon.level.width();
		hall.free = new boolean[Dungeon.level.length()];
		for (int cell = 0; cell < hall.free.length; cell++) {
			Char ch = Actor.findChar( cell );
			hall.free[cell] = Dungeon.level.passable[cell] && (ch == null || ch == hero || ch == this);
		}
		hall.hero = hero.pos;
		hall.king = pos;
		hall.mayLinger = hero.buff( Burning.class ) == null;
		hall.kingMoves = !rooted;
		if (withSoldiers()) hall.targets.addAll( soldiers() );
		else                hall.targets.add( this );
		hall.shoots = canShoot( hero );
		return hall;
	}

	private static boolean canShoot( Hero hero ) {
		for (Item item : hero.belongings) {
			if (item instanceof MissileWeapon) return true;
			if (item instanceof DamageWand && ((Wand) item).curCharges > 0) return true;
		}
		return false;
	}

	private class Hall extends DevouredKingRules.Hall {

		final List<Mob> targets = new ArrayList<>();
		boolean shoots;

		@Override
		public boolean canHit( int cell, int king ) {
			for (Mob mob : targets) {
				int at = mob == DevouredKingDecree.this ? king : mob.pos;
				if (Dungeon.hero.isCharmedBy( mob )) continue;
				if (Dungeon.level.adjacent( cell, at )) return true;
				if (shoots && cell == hero && Dungeon.level.heroFOV[at]
						&& new Ballistica( cell, at, Ballistica.PROJECTILE ).collisionPos == at) return true;
			}
			return false;
		}
	}

	private Order[] orders() {
		return phase < DevouredKingRules.YOG_PHASE ? DevouredKingRules.FIRST_ORDERS : Order.values();
	}

	private boolean give() {
		Hall hall = hallNow();
		List<Plan> choices;
		if (phase >= DevouredKingRules.PAIR_PHASE && !withSoldiers()) {
			List<List<Plan>> pairs = DevouredKingRules.pairs( hall );
			choices = pairs.isEmpty() ? new ArrayList<>() : Random.element( pairs );
		} else {
			boolean yog = phase >= DevouredKingRules.YOG_PHASE && Random.Int( 2 ) == 0;
			choices = DevouredKingRules.singles( hall, yog, orders() );
		}
		if (choices.isEmpty()) return false;
		announce( Random.element( choices ) );
		return true;
	}

	private void announce( Plan plan ) {
		Hero hero = Dungeon.hero;
		//여러 칸을 단번에 건너뛰면 다 건너간 자리에서 명령 글을 띄움
		boolean strides = plan.king != pos && sprite != null && sprite.parent != null;
		if (plan.king != pos) stride( plan.king, strides ? this::showOrder : null );

		commands.addAll( plan.commands );
		left = plan.actions;
		deeds = new Deeds();
		trace = new Trace( hero );
		struckNow = false;

		for (Command c : commands) {
			say( c );
			if (c.yog) Buff.affect( this, YogDecree.class );
			else       Buff.affect( this, Decree.class );
		}
		hero.interrupt();
		for (DevouredKingSoldier soldier : soldiers()) soldier.hear( commands.get( 0 ).order, left );
		if (!strides) showOrder();
	}

	private void say( Command c ) {
		String text = Messages.get( this, "say_" + c.key() );
		if (c.yog) sayAsYog( text );
		else       yell( text );
	}

	void sayLast( Order order ) {
		Command c = new Command( order, true );
		say( c );
		sprite.showStatus( YOG_COLOR, Messages.get( this, "status_" + c.key() ) );
	}

	private void sayAsYog( String text ) {
		GLog.say( GLog.MONSTER, SpeakerPortrait.YOG, Messages.get( YogDzewa.class, "name" ), text );
	}

	private void stride( int cell, Callback arrived ) {
		Actor.add( new Pushing( this, pos, cell, arrived ) );
		pos = cell;
		Dungeon.level.occupyCell( this );
		Sample.INSTANCE.play( Assets.Sounds.MISS );
	}

	private void showOrder() {
		for (Command c : commands) {
			sprite.showStatus( c.yog ? YOG_COLOR : KING_COLOR, Messages.get( this, "status_" + c.key() ) + " " + left );
		}
	}

	private void endOrder() {
		commands.clear();
		left = 0;
		Buff.detach( this, Decree.class );
		Buff.detach( this, YogDecree.class );
	}

	@Override
	public boolean commands( boolean yog ) {
		return yog ? buff( YogDecree.class ) != null || buff( DevouredKingSurge.Eruption.class ) != null
				: buff( Decree.class ) != null;
	}

	private Command command( boolean yog ) {
		for (Command c : commands) {
			if (c.yog == yog) return c;
		}
		return null;
	}

	private void watchHero() {
		Hero hero = Dungeon.hero;
		deeds.struck |= struckNow;
		deeds.moved |= hero.pos != trace.pos;
		deeds.rested |= !struckNow && trace.onlyRested( hero );
		trace = new Trace( hero );
		struckNow = false;
	}

	//영웅이 제 행동으로 왕이나 병사를 친 것만 공격으로 친다. 남의 차례에 되돌려준 피해와 불길, 중독은 아니다
	static void noteHeroStrike( Object src ) {
		if (!(src instanceof Hero || src instanceof Wand || src instanceof ArmorAbility)) return;
		if (Actor.curActorPriority() < HERO_PRIO) return;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof DevouredKingDecree) ((DevouredKingDecree) mob).struckNow = true;
		}
	}

	@Override
	public int defenseSkill( Char enemy ) {
		noteHeroStrike( enemy );
		return super.defenseSkill( enemy );
	}

	@Override
	public void damage( int dmg, Object src ) {
		noteHeroStrike( src );
		super.damage( dmg, src );
	}

	private boolean judge() {
		List<Command> given = new ArrayList<>( commands );
		List<Command> broken = new ArrayList<>();
		deeds.distance = Dungeon.level.distance( pos, Dungeon.hero.pos );
		for (Command c : given) {
			if (!c.obeyed( deeds )) broken.add( c );
		}
		endOrder();
		orderTimer = DevouredKingRules.orderEvery( phase, withSoldiers(), hard() );

		FreeWill clear = Dungeon.hero.buff( FreeWill.class );
		if (clear != null) clear.use( given.size() );

		if (broken.isEmpty()) {
			obeyed();
		} else if (clear != null) {
			for (Command c : broken) GLog.i( outcome( "forgiven", c ) );
		} else {
			punish( broken );
		}
		spend( TICK );
		return true;
	}

	private String outcome( String key, Command c ) {
		return Messages.get( this, key + (c.yog ? "_yog" : "_king") );
	}

	private void obeyed() {
		Dungeon.hero.sprite.showStatus( CharSprite.POSITIVE, Messages.get( this, "kept" ) );
		if (withSoldiers()) {
			GLog.p( Messages.get( this, "stiffened" ) );
			Sample.INSTANCE.play( Assets.Sounds.DEGRADE );
			for (DevouredKingSoldier soldier : soldiers()) soldier.stiffen( DevouredKingRules.stiffTurns( hard() ) );
			return;
		}
		if (++kept < DevouredKingRules.ORDERS_TO_OPEN) {
			Buff.affect( this, OrdersObeyed.class );
			return;
		}
		resetKept();
		open();
	}

	private void resetKept() {
		kept = 0;
		Buff.detach( this, OrdersObeyed.class );
	}

	//둘을 한꺼번에 어겨도 피해는 한 번이고, 뒤따르는 벌은 어긴 명령마다 받는다
	private void punish( List<Command> broken ) {
		Hero hero = Dungeon.hero;
		resetKept();
		for (Command c : broken) GLog.n( outcome( "broken", c ) );
		hurtHero( 26, 38 );

		boolean thrown = false;
		for (Command c : broken) {
			if (!hero.isAlive()) return;
			switch (c.order) {
				case STOP:
					Roots.prolong( hero, c.yog ? Restraint.HANDS : Restraint.CROWN, ROOTS );
					break;
				case WAIT:
					Buff.prolong( hero, Cripple.class, CRIPPLE );
					break;
				case HANDS_OFF:
					Buff.prolong( hero, Weakness.class, WEAKNESS );
					break;
				default:
					if (!thrown) {
						if (c.wantsNear()) pull( hero );
						else               push( hero );
					}
					thrown = true;
			}
		}
	}

	private void push( Char hero ) {
		Ballistica line = new Ballistica( pos, hero.pos, Ballistica.STOP_TARGET );
		line = new Ballistica( line.collisionPos, line.path.get( line.path.size() - 1 ), Ballistica.MAGIC_BOLT );
		WandOfBlastWave.throwChar( hero, line, 2, false, false, this );
	}

	private void pull( Char hero ) {
		int best = -1;
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = pos + i;
			if (!Dungeon.level.passable[cell] || Actor.findChar( cell ) != null) continue;
			if (best == -1 || Dungeon.level.trueDistance( cell, hero.pos ) < Dungeon.level.trueDistance( best, hero.pos )) best = cell;
		}
		if (best == -1 || Dungeon.level.adjacent( pos, hero.pos )) return;
		Actor.add( new Pushing( hero, hero.pos, best ) );
		hero.pos = best;
		Dungeon.level.occupyCell( hero );
		Dungeon.observe();
		GameScene.updateFog();
	}

	private static final String KEPT = "kept";
	private static final String SOLDIER_TIMER = "soldier_timer";
	private static final String LAST_SOLDIERS = "last_soldiers";
	private static final String ORDER_TIMER = "order_timer";
	private static final String ORDERS = "orders";
	private static final String YOG_ORDERS = "yog_orders";
	private static final String LEFT = "left";
	private static final String MOVED = "moved";
	private static final String RESTED = "rested";
	private static final String STRUCK = "struck";
	private static final String STRUCK_NOW = "struck_now";
	private static final String CLEANSED_UNTIL = "cleansed_until";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KEPT, kept );
		bundle.put( SOLDIER_TIMER, soldierTimer );
		bundle.put( LAST_SOLDIERS, lastSoldiers );
		bundle.put( ORDER_TIMER, orderTimer );
		bundle.put( CLEANSED_UNTIL, cleansedUntil );
		if (commands.isEmpty()) return;
		String[] orders = new String[commands.size()];
		boolean[] yog = new boolean[commands.size()];
		for (int i = 0; i < orders.length; i++) {
			orders[i] = commands.get( i ).order.name();
			yog[i] = commands.get( i ).yog;
		}
		bundle.put( ORDERS, orders );
		bundle.put( YOG_ORDERS, yog );
		bundle.put( LEFT, left );
		bundle.put( MOVED, deeds.moved );
		bundle.put( RESTED, deeds.rested );
		bundle.put( STRUCK, deeds.struck );
		bundle.put( STRUCK_NOW, struckNow );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		kept = bundle.getInt( KEPT );
		soldierTimer = bundle.getInt( SOLDIER_TIMER );
		lastSoldiers = bundle.getInt( LAST_SOLDIERS );
		orderTimer = bundle.getInt( ORDER_TIMER );
		cleansedUntil = bundle.getFloat( CLEANSED_UNTIL );
		commands.clear();
		if (bundle.contains( ORDERS )) {
			String[] orders = bundle.getStringArray( ORDERS );
			boolean[] yog = bundle.getBooleanArray( YOG_ORDERS );
			for (int i = 0; i < orders.length; i++) commands.add( new Command( Order.valueOf( orders[i] ), yog[i] ) );
			left = bundle.getInt( LEFT );
			deeds = new Deeds();
			deeds.moved = bundle.getBoolean( MOVED );
			deeds.rested = bundle.getBoolean( RESTED );
			deeds.struck = bundle.getBoolean( STRUCK );
			struckNow = bundle.getBoolean( STRUCK_NOW );
			//영웅은 층보다 먼저 불러와 있어, 저장할 때의 영웅 그대로 한 행동 전 모습으로 삼는다
			if (Dungeon.hero != null) trace = new Trace( Dungeon.hero );
		}
		if (commands.isEmpty() || trace == null) endOrder();
	}

	//한 행동 전의 영웅. 자리도 짐도 충전도 그대로인 채 한 턴이 지났으면 대기한 것이다
	private static class Trace {

		final int pos;
		private final int held;
		private final Object[] worn;
		private final IdentityHashMap<Item, Integer> charges = new IdentityHashMap<>();

		Trace( Hero hero ) {
			pos = hero.pos;
			int n = 0;
			for (Item item : hero.belongings) {
				n += item.quantity();
				if (item instanceof Wand)     charges.put( item, ((Wand) item).curCharges );
				if (item instanceof Artifact) charges.put( item, chargeOf( item ) );
			}
			held = n;
			worn = new Object[]{ hero.belongings.weapon, hero.belongings.armor, hero.belongings.artifact,
					hero.belongings.misc, hero.belongings.ring };
		}

		private static int chargeOf( Item artifact ) {
			Bundle bundle = new Bundle();
			artifact.storeInBundle( bundle );
			return bundle.getInt( "charge" );
		}

		boolean onlyRested( Hero hero ) {
			if (Math.abs( hero.cooldown() - TICK ) > 0.01f) return false;
			Trace now = new Trace( hero );
			if (now.pos != pos || now.held != held) return false;
			for (int i = 0; i < worn.length; i++) {
				if (worn[i] != now.worn[i]) return false;
			}
			for (Item item : charges.keySet()) {
				Integer charge = now.charges.get( item );
				if (charge == null || charge < charges.get( item )) return false;
			}
			return true;
		}
	}

	public static class Decree extends Buff {

		{
			type = buffType.NEUTRAL;
		}

		protected boolean yog() {
			return false;
		}

		private DevouredKingDecree king() {
			return target instanceof DevouredKingDecree && ((DevouredKingDecree) target).command( yog() ) != null
					? (DevouredKingDecree) target : null;
		}

		@Override
		public int icon() {
			return BuffIndicator.KING_DECREE;
		}

		@Override
		public String iconTextDisplay() {
			return king() == null ? "" : Integer.toString( king().left );
		}

		@Override
		public String desc() {
			DevouredKingDecree king = king();
			if (king == null) return "";
			String said = Messages.get( DevouredKingDecree.class, "say_" + king.command( yog() ).key() );
			return Messages.get( this, "desc", said, king.left );
		}
	}

	public static class YogDecree extends Decree {

		@Override
		protected boolean yog() {
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.YOG_DECREE;
		}
	}

	public static class FreeWill extends Buff {

		{
			type = buffType.POSITIVE;
		}

		private int left;

		void use( int orders ) {
			left -= orders;
			if (left <= 0) detach();
		}

		@Override
		public int icon() {
			return BuffIndicator.FREE_WILL;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( left );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", left );
		}

		private static final String LEFT = "left";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			left = bundle.getInt( LEFT );
		}
	}

	public static class OrdersObeyed extends Buff {

		{
			type = buffType.NEUTRAL;
		}

		private int kept() {
			return target instanceof DevouredKingDecree ? ((DevouredKingDecree) target).kept : 0;
		}

		@Override
		public int icon() {
			return BuffIndicator.ORDERS_OBEYED;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( kept() );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", kept() );
		}
	}
}

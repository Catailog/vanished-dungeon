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

import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfImmunity;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.HashSet;

public class Buff extends Actor {
	
	public Char target;

	//whether this buff was already extended by the mnemonic prayer spell
	public boolean mnemonicExtended = false;

	{
		actPriority = BUFF_PRIO; //low priority, towards the end of a turn
	}

	//determines how the buff is announced when it is shown.
	public enum buffType {POSITIVE, NEGATIVE, NEUTRAL}
	public buffType type = buffType.NEUTRAL;
	
	//whether or not the buff announces its name
	public boolean announced = false;

	//whether a buff should persist through revive effects or similar (e.g. transmogrify)
	public boolean revivePersists = false;

	//치유의 물약처럼 상처를 낫게 하는 것이 함께 없애는 상태
	public boolean curedByHealing = false;

	//금고와 투기장은 나올 때 버프를 들어가기 전으로 되돌리지만, 이미 쓴 특성 점수의 기록까지 되돌리면 점수가 모자라게 되므로 그대로 둠
	public boolean keptWhenResumed = false;

	//장비 설명에 나오는 수치를 바꾸는 버프. 기록 창의 장비도 판에서 보던 수치로 보이도록 기록에 함께 저장됨
	public boolean affectsGearStats = false;
	
	protected HashSet<Class> resistances = new HashSet<>();
	
	public HashSet<Class> resistances() {
		return new HashSet<>(resistances);
	}
	
	protected HashSet<Class> immunities = new HashSet<>();
	
	public HashSet<Class> immunities() {
		return new HashSet<>(immunities);
	}
	
	public boolean attachTo( Char target ) {

		if (target.isImmune( getClass() )) {
			return false;
		}
		
		this.target = target;

		if (target.add( this )){
			if (target.sprite != null) fx( true );
			return true;
		} else {
			this.target = null;
			return false;
		}
	}
	
	//새로 걸리는 시간이나 세기를 스스로 정하는 버프가 값을 넣기 전에 거친다. 붙기 전에는 누구에게 걸리는지 몰라 줄지 않는다
	protected final float eased( float amount ) {
		return target == null ? amount : amount * ElixirOfImmunity.Immune.durationFactor( target, this );
	}

	public void detach() {
		if (target.remove( this ) && target.sprite != null) fx( false );
	}
	
	@Override
	public boolean act() {
		diactivate();
		return true;
	}
	
	public int icon() {
		return BuffIndicator.NONE;
	}

	public int talentIcon(){
		return -1;
	}

	public int heroIcon(){
		return -1;
	}

	public boolean greyTalentIcon(){
		return false;
	}

	//some buffs may want to tint the base texture color of their icon
	public void tintIcon( Image icon ){
		//do nothing by default
	}

	//percent (0-1) to fade out out the buff icon, usually if buff is expiring
	public float iconFadePercent(){
		return 0;
	}

	//text to display on large buff icons in the desktop UI
	public String iconTextDisplay(){
		return "";
	}

	//숫자 색만 정한다. 정화나 무효화에 걸리지 않게 중립으로 둔 표시용 버프가 이롭고 해로운 색을 낼 때 바꾼다
	public buffType iconTextType(){
		return type;
	}

	//visual effect usually attached to the sprite of the character the buff is attacked to
	public void fx(boolean on) {
		//do nothing by default
	}

	public String heroMessage(){
		String msg = Messages.get(this, "heromsg");
		if (msg.isEmpty()) {
			return null;
		} else {
			return msg;
		}
	}

	public String name() {
		return Messages.get(this, "name");
	}

	public String desc(){
		return Messages.get(this, "desc");
	}

	//정화의 물약이 없애고, 정화된 동안 새로 걸리지 않는 상태
	public boolean cleansable(){
		return type == buffType.NEGATIVE;
	}

	//타락의 마법 막대가 이 상태를 얼마나 센 디버프로 치는지. 센 것일수록 저항을 더 깎는다
	public enum DebuffTier {NONE, MINOR, MAJOR}

	public DebuffTier debuffTier(){
		return type == buffType.NEGATIVE ? DebuffTier.MINOR : DebuffTier.NONE;
	}

	public void hasten( float turns ){
	}

	//to handle the common case of showing how many turns are remaining in a buff description.
	protected String dispTurns(float input){
		return Messages.decimalFormat("#.##", input);
	}

	//buffs act after the hero, so it is often useful to use cooldown+1 when display buff time remaining
	public float visualcooldown(){
		return cooldown()+1f;
	}

	private static final String MNEMONIC_EXTENDED    = "mnemonic_extended";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (mnemonicExtended) bundle.put(MNEMONIC_EXTENDED, mnemonicExtended);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(MNEMONIC_EXTENDED)) {
			mnemonicExtended = bundle.getBoolean(MNEMONIC_EXTENDED);
		}
	}

	//creates a fresh instance of the buff and attaches that, this allows duplication.
	public static<T extends Buff> T append( Char target, Class<T> buffClass ) {
		T buff = Reflection.newInstance(buffClass);
		buff.attachTo( target );
		return buff;
	}

	public static<T extends FlavourBuff> T append( Char target, Class<T> buffClass, float duration ) {
		T buff = append( target, buffClass );
		buff.spend( duration * target.resist(buffClass) * ElixirOfImmunity.Immune.durationFactor(target, buff) );
		return buff;
	}

	//same as append, but prevents duplication.
	public static<T extends Buff> T affect( Char target, Class<T> buffClass ) {
		T buff = target.buff( buffClass );
		if (buff != null) {
			return buff;
		} else {
			return append( target, buffClass );
		}
	}
	
	public static<T extends FlavourBuff> T affect( Char target, Class<T> buffClass, float duration ) {
		T buff = affect( target, buffClass );
		buff.spend( duration * target.resist(buffClass) * ElixirOfImmunity.Immune.durationFactor(target, buff) );
		return buff;
	}

	//postpones an already active buff, or creates & attaches a new buff and delays that.
	public static<T extends FlavourBuff> T prolong( Char target, Class<T> buffClass, float duration ) {
		T buff = affect( target, buffClass );
		buff.postpone( duration * target.resist(buffClass) * ElixirOfImmunity.Immune.durationFactor(target, buff) );
		return buff;
	}

	public static<T extends CounterBuff> T count( Char target, Class<T> buffclass, float count ) {
		T buff = affect( target, buffclass );
		buff.countUp( count );
		return buff;
	}
	
	public static void detach( Char target, Class<? extends Buff> cl ) {
		for ( Buff b : target.buffs( cl )){
			b.detach();
		}
	}

	//여러 턴에 걸쳐 피해를 주는 상태. 지속 피해를 묻는 곳은 모두 이것으로 고른다
	//배고픔은 지우면 안 되므로 넣지 않는다
	public interface DOTbuff {
		//체력 막대에 미리 보여 줄 앞으로의 피해
		int totalIncomingDMG();
	}

	//겁에 질려 달아나게 하는 상태. Char.isAfraid()가 이것으로 고르고, 면역 목록에도 이것을 적는다
	public interface FearBuff {
		//피해를 입으면 정신을 차려 조금 일찍 풀린다
		void recover();
	}

	//마법으로 거는 상태. 항마가 막고 원소의 반지가 줄인다. 버프가 아닌 마법의 목록은 AntiMagic.RESISTS에 있다
	public interface MagicBuff {}

	//불, 냉기, 독처럼 원소의 반지가 줄이는 상태
	public interface ElementalBuff {}

	//이미 입은 피해를 미뤘다가 나눠 주는 상태. 새로 다친 것이 아니라 걸음을 끊지 않는다
	public interface DelayedDamage extends DOTbuff {}

	public static void detachDOT( Char target ) {
		for (Buff b : target.buffs()) {
			if (b instanceof DOTbuff) b.detach();
		}
	}

	public static void detachFear( Char target ) {
		for (Buff b : target.buffs()) {
			if (b instanceof FearBuff) b.detach();
		}
	}
}

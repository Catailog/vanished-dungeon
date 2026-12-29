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

package dev.catailog.vanisheddungeon.actors;

import dev.catailog.vanisheddungeon.actors.buffs.BlobImmunity;
import dev.catailog.vanisheddungeon.actors.blobs.SlowGas;
import dev.catailog.vanisheddungeon.actors.blobs.Freezing;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.BewilderGas;
import dev.catailog.vanisheddungeon.actors.blobs.CorrosiveGas;
import dev.catailog.vanisheddungeon.actors.blobs.Electricity;
import dev.catailog.vanisheddungeon.actors.blobs.Smog;
import dev.catailog.vanisheddungeon.actors.blobs.StormCloud;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.buffs.Adrenaline;
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Amok;
import dev.catailog.vanisheddungeon.actors.buffs.ArcaneArmor;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Barkskin;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Bless;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.buffs.ChampionEnemy;
import dev.catailog.vanisheddungeon.actors.buffs.Charm;
import dev.catailog.vanisheddungeon.actors.buffs.Chill;
import dev.catailog.vanisheddungeon.actors.buffs.Corrosion;
import dev.catailog.vanisheddungeon.actors.buffs.Corruption;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.buffs.Doom;
import dev.catailog.vanisheddungeon.actors.buffs.Dread;
import dev.catailog.vanisheddungeon.actors.buffs.FireImbue;
import dev.catailog.vanisheddungeon.actors.buffs.Frost;
import dev.catailog.vanisheddungeon.actors.buffs.FrostImbue;
import dev.catailog.vanisheddungeon.actors.buffs.Fury;
import dev.catailog.vanisheddungeon.actors.buffs.HarpoonRopes;
import dev.catailog.vanisheddungeon.actors.buffs.Haste;
import dev.catailog.vanisheddungeon.actors.buffs.Hex;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.Invulnerability;
import dev.catailog.vanisheddungeon.actors.buffs.LifeLink;
import dev.catailog.vanisheddungeon.actors.buffs.MagicalSleep;
import dev.catailog.vanisheddungeon.actors.buffs.Levitation;
import dev.catailog.vanisheddungeon.actors.buffs.Ooze;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.Poison;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.buffs.ShieldBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Sleep;
import dev.catailog.vanisheddungeon.actors.buffs.Slow;
import dev.catailog.vanisheddungeon.actors.buffs.Speed;
import dev.catailog.vanisheddungeon.actors.buffs.Stamina;
import dev.catailog.vanisheddungeon.actors.buffs.Terror;
import dev.catailog.vanisheddungeon.actors.buffs.Vertigo;
import dev.catailog.vanisheddungeon.actors.buffs.Vulnerable;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.TalentDamage;
import dev.catailog.vanisheddungeon.actors.hero.HexbladeTalents;
import dev.catailog.vanisheddungeon.actors.hero.PirateTalents;
import dev.catailog.vanisheddungeon.actors.hero.RaiderTalents;
import dev.catailog.vanisheddungeon.actors.hero.RogueTalents;
import dev.catailog.vanisheddungeon.actors.hero.WarriorTalents;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalSpire;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.Elemental;
import dev.catailog.vanisheddungeon.actors.mobs.GnollGeomancer;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Necromancer;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.WatersacToad;
import dev.catailog.vanisheddungeon.actors.mobs.YogDzewa;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.MawBite;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.curses.Bulk;
import dev.catailog.vanisheddungeon.items.armor.glyphs.AntiMagic;
import dev.catailog.vanisheddungeon.items.armor.glyphs.Brimstone;
import dev.catailog.vanisheddungeon.items.armor.glyphs.Flow;
import dev.catailog.vanisheddungeon.items.armor.glyphs.Obfuscation;
import dev.catailog.vanisheddungeon.items.armor.glyphs.Potential;
import dev.catailog.vanisheddungeon.items.armor.glyphs.Swiftness;
import dev.catailog.vanisheddungeon.items.armor.glyphs.Viscosity;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.artifacts.TimekeepersHourglass;
import dev.catailog.vanisheddungeon.items.bombs.FrostBomb;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfAgility;
import dev.catailog.vanisheddungeon.items.potions.exotic.PotionOfCleansing;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.rings.RingOfElements;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRetribution;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfChallenge;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import dev.catailog.vanisheddungeon.items.stones.StoneOfAggression;
import dev.catailog.vanisheddungeon.items.trinkets.FerretTuft;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.items.wands.WandOfFireblast;
import dev.catailog.vanisheddungeon.items.wands.WandOfFrost;
import dev.catailog.vanisheddungeon.items.wands.WandOfLightning;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Blazing;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Grim;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Kinetic;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Shocking;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Vorpal;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.ShockingDart;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.levels.features.Door;
import dev.catailog.vanisheddungeon.levels.traps.GeyserTrap;
import dev.catailog.vanisheddungeon.levels.traps.GnollRockfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.GrimTrap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Earthroot;
import dev.catailog.vanisheddungeon.plants.Swiftthistle;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.MobSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;

public abstract class Char extends Actor {
	
	public int pos = 0;
	
	public CharSprite sprite;
	
	public int HT;
	public int HP;
	
	protected float baseSpeed	= 1;
	protected PathFinder.Path path;

	public int paralysed	    = 0;
	public boolean rooted		= false;
	public boolean flying		= false;
	public int invisible		= 0;

	public enum Elevation {
		AIR,
		GROUND,
		UNDERGROUND
	}

	public final Elevation elevation() {
		if (flying) return Elevation.AIR;
		return isUnderground() ? Elevation.UNDERGROUND : Elevation.GROUND;
	}

	public boolean touchesWater() {
		return !flying && Dungeon.level.water[pos];
	}

	//물에 한 번 닿은 것으로 친다. 물 칸에 서지 않아도, 떠 있어도 불이 꺼지고 산성 점액이 씻긴다
	public void douse() {
		Buff.detach( this, Burning.class );
		Buff.detach( this, Ooze.class );
	}

	protected boolean isUnderground() {
		return aquatic() && Dungeon.level.water[pos];
	}

	public final boolean aquatic() {
		return hasProp( this, Property.AQUATIC );
	}

	//수중 생물이 물 밖에 있거나 물 위로 떠올랐는지
	public final boolean outOfWater() {
		return aquatic() && (flying || !Dungeon.level.water[pos]);
	}

	//수중 생물이 물을 벗어났을 때
	public void leftWater() {
		die( null );
	}

	//these are relative to the hero
	public enum Alignment{
		ENEMY,
		NEUTRAL,
		ALLY
	}
	public Alignment alignment;
	
	public int viewDistance	= 8;
	
	public boolean[] fieldOfView = null;
	
	private LinkedHashSet<Buff> buffs = new LinkedHashSet<>();
	
	@Override
	protected boolean act() {
		updateOwnFieldOfView();

		//throw any items that are on top of an immovable char
		if (properties().contains(Property.IMMOVABLE)){
			throwItems();
		}
		return false;
	}

	protected final void updateOwnFieldOfView(){
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );
	}

	protected void throwItems(){
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null && heap.type == Heap.Type.HEAP && !heap.peek().fixedInPlace) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.passable[pos+n]){
					candidates.add(pos+n);
				}
			}
			if (!candidates.isEmpty()){
				Dungeon.level.drop( heap.pickUp(), Random.element(candidates) ).sprite.drop( pos );
			}
		}
	}

	public String name(){
		return Messages.get(this, "name");
	}

	//조사할 때 이 캐릭터가 차지한 것으로 보는 칸. 여러 칸에 걸친 것만 바꿈
	public boolean covers( int cell ) {
		return pos == cell;
	}

	//체력바와 체력 숫자로 보이는 값. 실제 체력과 다르게 보일 때만 바꿈
	public int barHP() {
		return HP;
	}

	public int barHT() {
		return HT;
	}

	//영웅이 싸울 상대로 세는 적인지. 적이 세운 벽은 적의 편이지만 싸울 상대는 아님
	public boolean isFoe() {
		return alignment == Alignment.ENEMY;
	}

	//영웅이 치면 쓰러뜨렸다는 글이 남는지
	public boolean logsDefeat() {
		return true;
	}

	//마법 피해에서만 줄어드는 몫
	public int magicDrRoll() {
		int dr = AntiMagic.drRoll(this, glyphLevel(AntiMagic.class));
		if (buff(ArcaneArmor.class) != null) {
			dr += Random.NormalIntRange(0, buff(ArcaneArmor.class).level());
		}
		return dr;
	}

	//랭킹에 남는 사인
	public Class<?> rankingsCause() {
		return getClass();
	}

	public boolean showsHealthBar() {
		return !Char.hasProp(this, Property.OBJECT);
	}

	public boolean canInteract(Char c){
		return Dungeon.level.adjacent( pos, c.pos );
	}
	
	//swaps places by default
	public boolean interact(Char c){

		//don't allow char to swap onto hazard unless they're flying
		//you can swap onto a hazard though, as you're not the one instigating the swap
		if (!Dungeon.level.passable[pos] && !c.flying){
			return true;
		}

		//can't swap into a space without room
		if (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[c.pos]
			|| c.properties().contains(Property.LARGE) && !Dungeon.level.openSpace[pos]){
			return true;
		}

		//캐릭터 위치를 직접 조금 섞어서, occupyCell() 같은 로직이 돌 때
		// 두 캐릭터가 같은 칸에 있지 않게 함
		int oldPos = pos;
		int newPos = c.pos;

		//can't swap if either char is immovable
		if (staysPut() || c.staysPut()){
			return true;
		}

		//can't swap places if one char has restricted movement
		if (paralysed > 0 || c.paralysed > 0 || rooted || c.rooted
				|| buff(Vertigo.class) != null || c.buff(Vertigo.class) != null){
			return true;
		}

		c.pos = oldPos;
		slideSprite( oldPos, newPos );
		move( newPos );

		c.pos = newPos;
		c.slideSprite( newPos, oldPos );
		c.move( oldPos );
		
		c.spend( 1 / c.speed() );

		if (c == Dungeon.hero){
			Dungeon.hero.busy();
		}
		
		return true;
	}
	
	//자리를 바꿀 때의 움직임은 여기 한 곳이다
	private void slideSprite( int from, int to ) {
		if (sprite.isVisible() && sprite.parent != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])) sprite.slide( from, to );
		else sprite.place( to );
	}

	protected boolean moveSprite( int from, int to ) {
		
		if (sprite.isVisible() && sprite.parent != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])) {
			sprite.move( from, to );
			return true;
		} else {
			sprite.turnTo(from, to);
			sprite.place( to );
			return true;
		}
	}

	public void hitSound( float pitch ){
		Sample.INSTANCE.play(Assets.Sounds.HIT, 1, pitch);
	}

	public boolean blockSound( float pitch ) {
		return false;
	}
	
	protected static final String POS       = "pos";
	protected static final String PREV_POS  = "prev_pos";
	protected static final String TAG_HP    = "HP";
	protected static final String TAG_HT    = "HT";
	protected static final String TAG_SHLD  = "SHLD";
	protected static final String BUFFS	    = "buffs";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		
		super.storeInBundle( bundle );
		
		bundle.put( POS, pos );
		bundle.put( PREV_POS, previousPos );
		bundle.put( TAG_HP, HP );
		bundle.put( TAG_HT, HT );
		bundle.put( BUFFS, buffs );
	}
	
	//불러온 버프는 저장할 때 이미 걸려 있던 것이라, 상태를 보고 버프를 거절하는 add()도 그대로 받아야 함
	protected boolean restoringBuffs = false;

	//걸려 있던 버프가 다시 붙는 중인지. 버프가 걸리는 순간에 일어나는 일은 이때 일어나면 안 됨
	public boolean restoringBuffs() {
		return restoringBuffs;
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		
		super.restoreFromBundle( bundle );
		
		pos = bundle.getInt( POS );
		previousPos = bundle.getInt( PREV_POS );
		HP = bundle.getInt( TAG_HP );
		HT = bundle.getInt( TAG_HT );
		
		restoringBuffs = true;
		for (Bundlable b : bundle.getCollection( BUFFS )) {
			if (b != null) {
				((Buff)b).attachTo( this );
			}
		}
		restoringBuffs = false;
	}

	private static final String PAUSED_AT = "paused_at";
	private static final String NEXT_TURN = "next_turn";

	public void storeState( Bundle bundle ) {
		bundle.put( BUFFS, buffs );
		bundle.put( PAUSED_AT, Actor.now() );
		bundle.put( NEXT_TURN, Actor.now() + cooldown() );
	}

	//storeState()로 담은 때의 버프로 되돌리고, 그 뒤에 걸린 것은 버린다. 남은 턴은 담은 때 그대로다.
	//장비가 품은 버프도 함께 되돌아오도록, 같은 때 담은 장비를 돌려주는 일은 restoreGear로 받는다
	public void resumeBuffs( Bundle bundle, Runnable restoreGear ) {
		for (Buff b : buffs()) {
			if (!b.keptWhenResumed) b.detach();
		}
		//떨어지며 다른 버프를 남기는 것이 있음
		for (Buff b : buffs()) {
			if (!b.keptWhenResumed) remove( b );
		}

		restoringBuffs = true;
		//떠난 층은 정수 턴만 당겨 저장되므로(Actor.fixTime) 턴의 소수 부분까지 그대로 되돌려야 그 층의 것들과 어긋나지 않는다.
		//예전 세이브는 떠날 때 모두 정수 턴으로 맞췄으므로 다음 턴의 시각이 없다
		boolean midTurn = bundle.contains( NEXT_TURN );
		float pausedAt = bundle.getFloat( PAUSED_AT );
		float wholeTurns = (int) Actor.now() - (int) pausedAt;
		restoredFrom = midTurn ? Actor.now() - wholeTurns : pausedAt;
		try {
			for (Bundlable b : bundle.getCollection( BUFFS )) {
				if (b == null || (((Buff) b).keptWhenResumed && buff( ((Buff) b).getClass() ) != null)) continue;
				((Buff) b).attachTo( this );
			}
			restoreGear.run();
		} finally {
			restoredFrom = 0;
			restoringBuffs = false;
		}
		if (midTurn) setCooldown( bundle.getFloat( NEXT_TURN ) + wholeTurns - Actor.now() );
	}

	//남은 턴의 소수 부분을 버프와 함께 당겨 바로 움직일 차례로 만든다
	public void startTurnNow() {
		float ahead = cooldown();
		for (Actor b : buffs()) b.fixTime( ahead );
		timeToNow();
	}

	final public boolean attack( Char enemy ){
		return attack(enemy, 1f, 0f, 1f);
	}
	
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {

		if (enemy == null) return false;

		if (this instanceof Hero) HexbladeTalents.onHeroAttacks((Hero) this, enemy);
		
		boolean visibleFight = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];

		if (enemy.isInvulnerable(getClass())) {

			enemy.onAttackedWhileInvulnerable( this );

			if (visibleFight) {
				if (enemy.tellsInvulnerable()) enemy.sprite.showStatus( CharSprite.POSITIVE, Messages.get(this, "invulnerable") );

				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, Random.Float(0.96f, 1.05f));
			}

			return false;

		} else if (hit( this, enemy, accMulti, false )) {
			
			int dr = Math.round(enemy.drRoll() * AscensionChallenge.statModifier(enemy));

			boolean ambush = false;
			if (this instanceof Hero){
				Hero h = (Hero)this;
				ambush = enemy instanceof Mob && enemy.alignment == Alignment.ENEMY && ((Mob) enemy).surprisedBy(h);
				h.surpriseAttackHit = ambush;
				if (ambush) dr = RogueTalents.ambushArmor(h, dr);
				dr = PirateTalents.armorAgainst(h, dr);
			}
			dr = RaiderTalents.strippedArmor(enemy, dr);

			//we use a float here briefly so that we don't have to constantly round while
			// potentially applying various multiplier effects
			float dmg = damageRoll();

			TalentDamage talents = this instanceof Hero ? TalentDamage.of((Hero) this, enemy, ambush) : null;
			if (talents != null) dmg += talents.flat();

			dmg = dmg*dmgMulti;

			if (talents != null) dmg *= talents.multiplier();

			dmg += dmgBonus;

			dmg = scaledBlow( dmg, enemy );

			GamblerTalents.Blow blow = enemy instanceof Hero ? GamblerTalents.startBlow( this ) : null;
			int effectiveDamage = enemy.defenseProc( this, Math.round(dmg) );
			int blockedByArmor = 0;
			//defenseProc이 음수를 반환하면 적중 시 로직을 발동하지 않음
			if (effectiveDamage >= 0) {
				blockedByArmor = Math.min(effectiveDamage, dr);
				effectiveDamage = Math.max(effectiveDamage - dr, 0);

				if (enemy.buff(Viscosity.ViscosityTracker.class) != null) {
					effectiveDamage = enemy.buff(Viscosity.ViscosityTracker.class).deferDamage(effectiveDamage);
					enemy.buff(Viscosity.ViscosityTracker.class).detach();
				}

				//vulnerable specifically applies after armor reductions
				if (enemy.buff(Vulnerable.class) != null) {
					effectiveDamage *= 1.33f;
				}

				effectiveDamage = attackProc(enemy, effectiveDamage);
			}
			if (visibleFight) {
				if (effectiveDamage > 0 || !enemy.blockSound(Random.Float(0.96f, 1.05f))) {
					hitSound(Random.Float(0.87f, 1.15f));
				}
			}

			if (this instanceof Hero) GamblerTalents.onHit((Hero) this);

			boolean wasEnemy = HexbladeTalents.wasEnemy(enemy);

			// 적이 이미 죽었으면 공격 중단.
			// 방어 효과가 자기 피해를 줄 때가 있어서 필요함 (갑옷 글리프 등)
			if (!enemy.isAlive()){
				if (blow != null) blow.end((Hero) enemy);
				if (this instanceof Hero) HexbladeTalents.afterSwordHit((Hero) this, enemy, wasEnemy);
				return true;
			}

			if (this instanceof Hero && HexbladeTalents.absolve((Hero) this, enemy, effectiveDamage)){
				return true;
			}

			boolean shieldedHero = enemy instanceof Hero && enemy.shielding() > 0;
			dealScaledBlow( enemy, effectiveDamage, this );
			boolean slewHero = enemy instanceof Hero && ((Hero) enemy).slainByLastBlow();
			if (blow != null) blow.end((Hero) enemy);

			if (this instanceof Hero) HexbladeTalents.afterSwordHit((Hero) this, enemy, wasEnemy);

			if (enemy instanceof Hero) WarriorTalents.onArmorBlocked((Hero) enemy, this, blockedByArmor);
			if (shieldedHero) WarriorTalents.onShieldedHit((Hero) enemy);

			if (buff(FireImbue.class) != null)  buff(FireImbue.class).proc(enemy);
			if (buff(FrostImbue.class) != null) buff(FrostImbue.class).proc(enemy);

			if (ambush) RogueTalents.executeAmbushed((Hero) this, enemy);

			if (enemy.sprite != null) {
				enemy.sprite.bloodBurstA(sprite.center(), effectiveDamage);
				enemy.sprite.flash();
			}

			if (!enemy.isAlive() && visibleFight) {
				if (enemy == Dungeon.hero) {
					
					if (this == Dungeon.hero) {
						return true;
					}

					//반격에 쓰러진 적이 터져 영웅이 죽었으면 그쪽에서 이미 기록했다
					if (slewHero) {
						Dungeon.fail( this );
						GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize(Messages.get(Char.class, "kill", name())) );
					}
					
				} else if (this == Dungeon.hero && enemy.logsDefeat()) {
					GLog.i( GLog.MONSTER, Messages.capitalize(Messages.get(Char.class, "defeat", enemy.name())) );
				}
			}
			
			return true;
			
		} else if (!Char.hasProp(enemy, Property.OBJECT)) {

			ElixirOfAgility.Agility.onDodge(enemy);

			if (enemy.sprite != null){
				if (hitMissIcon != -1){
					//흰담비 털로 피했을 때 가끔 흰담비 소리로 바꿔 띄운다
					if (hitMissIcon == FloatingText.MISS_TUFT && Random.Int(10) == 0) {
						enemy.sprite.showStatusWithIcon(CharSprite.NEUTRAL, Messages.get(Char.class, "dooked"), hitMissIcon);
					} else {
						enemy.sprite.showStatusWithIcon(CharSprite.NEUTRAL, enemy.defenseVerb(), hitMissIcon);
					}
					hitMissIcon = -1;
				} else {
					enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
				}
			}
			if (visibleFight) {
				//TODO enemy.defenseSound? currently miss plays for monks/crab even when they parry
				Sample.INSTANCE.play(Assets.Sounds.MISS);
			}

			if (this instanceof Hero) GamblerTalents.onMiss((Hero) this);
			if (enemy instanceof Hero) HexbladeTalents.onHeroEvaded((Hero) enemy, this);

			return false;
			
		} else {
			return false;
		}

	}

	public static int INFINITE_ACCURACY = 1_000_000;
	public static int INFINITE_EVASION = 1_000_000;

	final public static boolean hit( Char attacker, Char defender, boolean magic ) {
		return hit(attacker, defender, magic ? 2f : 1f, magic);
	}

	public static boolean hit( Char attacker, Char defender, float accMulti, boolean magic ) {
		float acuStat = attacker.attackSkill( defender );
		float defStat = defender.defenseSkill( attacker );

		if (defender instanceof Hero && ((Hero) defender).damageInterrupt){
			((Hero) defender).interrupt();
		}

		//invisible chars always hit (for the hero this is surprise attacking)
		if (attacker.invisible > 0 && attacker.canSurpriseAttack()){
			acuStat = INFINITE_ACCURACY;
		}

		if (!magic && defender instanceof Hero && ((Hero) defender).bladesWillEvades(attacker)){
			defStat = INFINITE_EVASION;
		}

		//if accuracy or evasion are large enough, treat them as infinite.
		//note that infinite evasion beats infinite accuracy
		if (defStat >= INFINITE_EVASION){
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuStat, defender, INFINITE_EVASION);
			return false;
		} else if (acuStat >= INFINITE_ACCURACY){
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, INFINITE_ACCURACY, defender, defStat);
			return true;
		}

		float acuRoll = Random.Float( acuStat );
		if (attacker.buff(Bless.class) != null) acuRoll *= 1.25f;
		if (attacker.buff(  Hex.class) != null) acuRoll *= 0.8f;
		for (ChampionEnemy buff : attacker.buffs(ChampionEnemy.class)){
			acuRoll *= buff.evasionAndAccuracyFactor();
		}
		acuRoll *= AscensionChallenge.statModifier(attacker);
		acuRoll *= accMulti;

		float defRoll = Random.Float( defStat );
		if (defender.buff(Bless.class) != null) defRoll *= 1.25f;
		if (defender.buff(  Hex.class) != null) defRoll *= 0.8f;
		for (ChampionEnemy buff : defender.buffs(ChampionEnemy.class)){
			defRoll *= buff.evasionAndAccuracyFactor();
		}
		defRoll *= AscensionChallenge.statModifier(defender);
		defRoll *= FerretTuft.evasionMultiplier();

		if (acuRoll >= defRoll){
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, acuRoll, defender, defRoll);
			return true;
		} else {
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuRoll, defender, defRoll);
			return false;
		}
	}

	private static int hitMissIcon = -1;

	public int attackSkill( Char target ) {
		return 0;
	}
	
	public int defenseSkill( Char enemy ) {
		return 0;
	}
	
	public String defenseVerb() {
		return Messages.get(this, "def_verb");
	}
	
	public int drRoll() {
		int dr = 0;

		dr += Random.NormalIntRange( 0 , Barkskin.currentLevel(this) );

		return dr;
	}
	
	public int damageRoll() {
		return 1;
	}
	
	//TODO it would be nice to have a pre-armor and post-armor proc.
	// atm attack is always post-armor and defence is already pre-armor
	
	//이 캐릭터의 근접 공격에 붙는 버프와 효과의 배율
	protected final float scaledBlow( float dmg, Char enemy ) {
		if (buff( Fury.class ) != null) {
			dmg *= 1.5f;
		}

		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			dmg *= buff.meleeDamageFactor();
		}

		dmg *= AscensionChallenge.statModifier(this);

		if (enemy.buff(ScrollOfChallenge.ChallengeArena.class) != null){
			dmg *= 0.67f;
		}

		if ( buff(Weakness.class) != null ){
			dmg *= 0.67f;
		}

		//characters influenced by aggression deal 1/2 damage to bosses
		if ( enemy.buff(StoneOfAggression.Aggression.class) != null
				&& enemy.alignment == alignment
				&& Char.isBoss(enemy)){
			dmg *= 0.5f;
			//yog-dzewa specifically takes 1/4 damage
			if (enemy instanceof YogDzewa){
				dmg *= 0.5f;
			}
		}

		return dmg;
	}

	//scaledBlow가 이미 투기장의 몫을 줄인 피해를 받는 중. 영웅이 투기장의 몫을 한 번 더 줄이지 않게 함
	protected boolean takingScaledBlow = false;

	//scaledBlow를 거친 피해는 damage()를 바로 부르지 않고 이것으로 준다
	protected static void dealScaledBlow( Char enemy, int dmg, Object src ) {
		enemy.takingScaledBlow = true;
		enemy.damage( dmg, src );
		enemy.takingScaledBlow = false;
	}

	public int attackProc( Char enemy, int damage ) {
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			alongWithBlow( enemy, () -> buff.onAttackProc( enemy ) );
		}
		return damage;
	}

	//attackProc()에서 타격에 딸려 거는 효과는 모두 이것을 거친다. 영웅이 그 타격을 간발의 차로 피하면 효과도 함께 빗나간다
	protected final void alongWithBlow( Char enemy, Runnable effect ) {
		if (!GamblerTalents.holdWithBlow( this, enemy, effect )) effect.run();
	}

	//마지막 피해를 간발의 차로 피하지 않고 맞아 살아남았는지. damage()로 피해를 준 뒤 거는 효과는 이것을 보고 건다
	public final boolean tookLastHit() {
		return isAlive() && !slippedLastHit;
	}

	//쓰러졌어도 밀려나는 것처럼 살아 있는지를 가리지 않는 효과가 본다
	public final boolean slipped() {
		return slippedLastHit;
	}

	protected boolean slippedLastHit = false;
	
	public int defenseProc( Char enemy, int damage ) {

		Earthroot.Armor armor = buff( Earthroot.Armor.class );
		if (armor != null) {
			damage = armor.absorb( damage );
		}

		return damage;
	}

	//Returns the level a glyph is at for a char, or -1 if they are not benefitting from that glyph
	//This function is needed as (unlike enchantments) many glyphs trigger in a variety of cases
	public int glyphLevel(Class<? extends Armor.Glyph> cls){
		return -1;
	}
	
	public float speed() {
		float speed = baseSpeed;
		//원래 나는 것은 날개를 다친 셈이라 느려지고, 걷던 것이 떠오르면 다리를 쓰지 않아 느려지지 않는다
		if ( buff( Cripple.class ) != null && buff( Levitation.class ) == null ) speed /= 2f;
		if ( buff( Stamina.class ) != null) speed *= 1.5f;
		if ( buff( Adrenaline.class ) != null) speed *= 2f;
		if ( buff( Haste.class ) != null) speed *= 3f;
		if ( buff( Dread.class ) != null) speed *= 2f;

		speed *= Swiftness.speedBoost(this, glyphLevel(Swiftness.class));
		speed *= Flow.speedBoost(this, glyphLevel(Flow.class));
		speed *= Bulk.speedBoost(this, glyphLevel(Bulk.class));

		return speed;
	}

	//currently only used by invisible chars, or by the hero
	public boolean canSurpriseAttack(){
		return true;
	}
	
	//used so that buffs(Shieldbuff.class) isn't called every time unnecessarily
	private int cachedShield = 0;
	public boolean needsShieldUpdate = true;
	
	public int shielding(){
		if (!needsShieldUpdate){
			return cachedShield;
		}
		
		cachedShield = 0;
		for (ShieldBuff s : buffs(ShieldBuff.class)){
			cachedShield += s.shielding();
		}
		needsShieldUpdate = false;
		return cachedShield;
	}
	
	public int sealShielding(){
		BrokenSeal.WarriorShield seal = buff(BrokenSeal.WarriorShield.class);
		return seal == null ? 0 : seal.shielding();
	}
	
	//영웅의 피해로 치는 출처는 영웅으로 바꿔 준다. 처치 특성, 처치 집계, 행운 전리품처럼
	//죽인 쪽이 영웅인지 보는 곳이 지금과 같게 판정하도록
	public static Object dealtBy( Object src ) {
		return src instanceof HexbladeTalents.SwordMagic ? Dungeon.hero : src;
	}

	//공격을 일으킨 것. 마법이나 특수 공격이면 그것을 쓴 캐릭터이고, 함정이나 불처럼 따로 없으면 출처 자신이다.
	//직접 친 공격인지는 출처가 Char인지로 본다
	public static Object attackerOf( Object src ) {
		Char attacker = src instanceof HasAttacker ? ((HasAttacker) src).attacker() : null;
		return attacker != null ? attacker : src;
	}

	//마지막으로 쓰러진 피해에서 남은 체력을 넘친 만큼. 남김없는 포식이 읽는다
	public int lastOverkill = 0;

	public void damage( int dmg, Object src ) {
		
		if (!isAlive() || dmg < 0) {
			return;
		}


		if(isInvulnerable(src.getClass())){
			if (tellsInvulnerable()) sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
			return;
		}

		//유예된 심판으로 나눠 받는 몫은 처음 맞을 때 이미 나누고 늘린 값이다
		boolean deferredShare = src instanceof HexbladeTalents.DeferredJudgment;

		if (!(src instanceof LifeLink || src instanceof Hunger || deferredShare) && buff(LifeLink.class) != null){
			HashSet<LifeLink> links = buffs(LifeLink.class);
			for (LifeLink link : links.toArray(new LifeLink[0])){
				if (Actor.findById(link.object) == null){
					links.remove(link);
					link.detach();
				}
			}
			dmg = (int)Math.ceil(dmg / (float)(links.size()+1));
			for (LifeLink link : links){
				Char ch = (Char)Actor.findById(link.object);
				if (ch != null) {
					ch.damage(dmg, link);
					if (!ch.isAlive()) {
						link.detach();
						if (ch == Dungeon.hero){
							Dungeon.fail(src);
							GLog.n( GLog.HERO, Messages.get(LifeLink.class, "ondeath") );
						}
					}
				}
			}
		}

		//temporarily assign to a float to avoid rounding a bunch
		float damage = dmg;

		for (Buff b : buffs()){
			if (b instanceof Buff.FearBuff) ((Buff.FearBuff) b).recover();
		}
		Charm c = buff(Charm.class);
		if (c != null){
			c.recover(src);
		}
		if (this.buff(Frost.class) != null){
			Buff.detach( this, Frost.class );
		}
		if (this.buff(MagicalSleep.class) != null){
			Buff.detach(this, MagicalSleep.class);
		}
		if (!deferredShare){
			if (this.buff(Doom.class) != null && !isImmune(Doom.class)){
				damage *= 1.67f;
			}
			damage *= HexbladeTalents.incomingFactor(this, src);
		}

		float vorpalBleed = 0;
		float vorpalPower = 0;
		if (buff(Vorpal.VorpalTracker.class) != null){
			if (!isImmune(Bleeding.class)){
				//피해 배율은 출혈에 곱하지 않으므로 여기서 정해 둔다
				vorpalPower = buff(Vorpal.VorpalTracker.class).powerMulti;
				vorpalBleed = vorpalPower*(2+dmg/2f);
			}
			buff(Vorpal.VorpalTracker.class).detach();
		}

		Class<?> srcClass = src.getClass();
		if (isImmune( srcClass )) {
			damage = 0;
		} else {
			damage *= resist( srcClass );
			if (isWeakTo( src )) damage *= WEAKNESS;
		}

		dmg = Math.round(damage);

		//챔피언 피해 감소에서 플레이어에게 유리하게 올림
		// 초반 거대 챔피언 상대로 가장 중요
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			dmg = (int) Math.ceil(dmg * buff.damageTakenFactor());
		}
		
		//TODO improve this when I have proper damage source logic
		if (AntiMagic.isMagical(src)){
			dmg -= magicDrRoll();
			if (dmg < 0) dmg = 0;
		}
		
		int unreduced = dmg;
		dmg = beforeWound( dmg, src );
		if (dmg == NO_WOUND) return;
		//피하거나 미루거나 버틴 만큼은 출혈로도 받지 않는다
		if (dmg < unreduced) vorpalBleed = Math.min( vorpalBleed, vorpalPower*(2+dmg/2f) );

		if (buff( Paralysis.class ) != null) {
			buff( Paralysis.class ).processDamage(dmg);
		}

		BrokenSeal.WarriorShield shield = buff(BrokenSeal.WarriorShield.class);
		if (!(src instanceof Hunger)
				&& dmg > 0
				//either HP is already half or below (ignoring shield)
				// or the hit will reduce it to half or below
				&& (HP <= HT/2 || HP + shielding() - dmg <= HT/2)
				&& shield != null && !shield.coolingDown()){
			sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(buff(BrokenSeal.WarriorShield.class).maxShield()), FloatingText.SHIELDING);
			shield.activate();
		}

		//쓰러뜨릴 수 있는 일격은 출혈로 바꾸지 않는다
		if (vorpalBleed > 0 && dmg < HP + shielding()){
			Bleeding b = buff(Bleeding.class);
			if (b == null){
				b = new Bleeding();
			}
			b.announced = false;
			//정화 중이라 출혈이 붙지 않으면 보통 피해로 받는다
			if (b.attached() || b.attachTo(this)) {
				b.set(vorpalBleed, Vorpal.class);
				sprite.showStatus(CharSprite.WARNING, Messages.titleCase(b.name()) + " " + (int)b.level());
				return;
			}
		}

		int shielded = dmg;
		dmg = ShieldBuff.processDamage(this, dmg, src);
		shielded -= dmg;
		int floor = hpFloor(dmg, src);
		if (floor != NO_HP_FLOOR && HP - dmg < floor) dmg = Math.max(0, HP - floor);
		HP -= dmg;

		if (HP > 0 && src instanceof Char && ((Char) src).buff(Grim.GrimTracker.class) != null){

			float finalChance = ((Char) src).buff(Grim.GrimTracker.class).maxChance;
			finalChance *= (float)Math.pow( ((HT - HP) / (float)HT), 2);

			if (Random.Float() < finalChance) {
				int extraDmg = Math.round(HP*resist(Grim.class));
				if (floor != NO_HP_FLOOR) extraDmg = Math.min(extraDmg, Math.max(0, HP - floor));
				dmg += extraDmg;
				HP -= extraDmg;

				sprite.emitter().burst( ShadowParticle.UP, 5 );
				if (!isAlive()) MawBite.bite( this );
			}
		}

		if (HP < 0 && src instanceof Char && alignment == Alignment.ENEMY && !scatters( dealtBy( src ) )){
			if (((Char) src).buff(Kinetic.KineticTracker.class) != null){
				int dmgToAdd = -HP;
				dmgToAdd -= ((Char) src).buff(Kinetic.KineticTracker.class).conservedDamage;
				dmgToAdd = Math.round(dmgToAdd * Weapon.Enchantment.genericProcChanceMultiplier((Char) src));
				if (dmgToAdd > 0) {
					Buff.affect((Char) src, Kinetic.ConservedDamage.class).setBonus(dmgToAdd);
				}
				((Char) src).buff(Kinetic.KineticTracker.class).detach();
			}
		}
		
		if (sprite != null) {
			//defaults to normal damage icon if no other ones apply
			int                                                         icon = FloatingText.PHYS_DMG;
			if (NO_ARMOR_PHYSICAL_SOURCES.contains(src.getClass()))     icon = FloatingText.PHYS_DMG_NO_BLOCK;
			if (AntiMagic.isMagical(src))             icon = FloatingText.MAGIC_DMG;
			if (src instanceof Pickaxe)                                 icon = FloatingText.PICK_DMG;

			if (src instanceof Hunger)                                  icon = FloatingText.HUNGER;
			if (src instanceof Burning)                                 icon = FloatingText.BURNING;
			if (src instanceof Chill || src instanceof Frost)           icon = FloatingText.FROST;
			if (src instanceof GeyserTrap || src instanceof StormCloud) icon = FloatingText.WATER;
			if (src instanceof Burning)                                 icon = FloatingText.BURNING;
			if (src instanceof Electricity)                             icon = FloatingText.SHOCKING;
			if (src instanceof Bleeding)                                icon = FloatingText.BLEEDING;
			if (src instanceof ToxicGas)                                icon = FloatingText.TOXIC;
			if (src instanceof Corrosion)                               icon = FloatingText.CORROSION;
			if (src instanceof Poison)                                  icon = FloatingText.POISON;
			if (src instanceof Ooze)                                    icon = FloatingText.OOZE;
			if (src instanceof Buff.DelayedDamage)                      icon = FloatingText.DEFERRED;
			if (src instanceof Corruption)                              icon = FloatingText.CORRUPTION;
			if (src instanceof AscensionChallenge)                      icon = FloatingText.AMULET;

			if ((icon == FloatingText.PHYS_DMG || icon == FloatingText.PHYS_DMG_NO_BLOCK) && hitMissIcon != -1){
				if (icon == FloatingText.PHYS_DMG_NO_BLOCK) hitMissIcon += 18; //extra row
				icon = hitMissIcon;
			}
			hitMissIcon = -1;

			sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(dmg + shielded), icon);
		}

		HexbladeTalents.onDamaged(this, dmg + shielded, src);

		lastOverkill = HP < 0 ? -HP : 0;
		if (HP < 0) HP = 0;

		if (!isAlive()) {
			boolean swordMagicKill = src instanceof HexbladeTalents.SwordMagic && HexbladeTalents.wasEnemy( this );
			die( dealtBy( src ) );
			if (swordMagicKill && isSlain()) HexbladeTalents.onSwordMagicKill( this );
		}
	}

	protected static final int NO_WOUND = -1;

	//무적, 면역, 저항을 모두 거친 피해가 방어막과 체력에 닿기 직전에 불린다. 돌려준 값만큼 피해를 받고, NO_WOUND면 받지 않는다.
	//죽을 피해인지는 여기서 따져야 한다. 줄기 전 피해로 따지면 받지도 않을 피해에 살리는 효과를 써 버린다
	protected int beforeWound( int dmg, Object src ) {
		return dmg;
	}

	public static final int NO_HP_FLOOR = Integer.MIN_VALUE;

	//이번 피해로 내려갈 수 있는 가장 낮은 체력(보스의 구간 상한, 단계 문턱). 체력은 아직 맞기 전 값이고 dmg는 방어막을 뺀 피해다.
	//피해를 받은 뒤에 체력을 되돌리면 머리 위 피해 숫자가 실제로 잃은 체력보다 커지므로 여기서 막는다
	protected int hpFloor( int dmg, Object src ) {
		return NO_HP_FLOOR;
	}

	//these are misc. sources of physical damage which do not apply armor, they get a different icon
	private static HashSet<Class> NO_ARMOR_PHYSICAL_SOURCES = new HashSet<>();
	{
		NO_ARMOR_PHYSICAL_SOURCES.add(CrystalSpire.SpireSpike.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.Boulder.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.GnollRockFall.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollRockfallTrap.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.KingDamager.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.Summoning.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(LifeLink.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Chasm.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(WandOfBlastWave.Knockback.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Heap.class); //damage from wraiths attempting to spawn from heaps
		NO_ARMOR_PHYSICAL_SOURCES.add(Necromancer.SummoningBlockDamage.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DriedRose.GhostHero.NoRoseDamage.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Sisyphus.Crush.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Sisyphus.Rockfall.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Sisyphus.Aftershock.class);
	}
	
	public void destroy() {
		HP = 0;
		Actor.remove( this );
		HarpoonRopes.onGone( this );

		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (ch.buff(Charm.class) != null && ch.buff(Charm.class).object == id()){
				ch.buff(Charm.class).detach();
			}
			if (ch.buff(Dread.class) != null && ch.buff(Dread.class).object == id()){
				ch.buff(Dread.class).detach();
			}
			if (ch.buff(Terror.class) != null && ch.buff(Terror.class).object == id()){
				ch.buff(Terror.class).detach();
			}
		}
	}
	
	public void die( Object src ) {
		HexbladeTalents.onCharDied( this );
		destroy();
		if (src != Chasm.class) {
			sprite.die();
			if (!flying && Dungeon.level != null && sprite instanceof MobSprite && Dungeon.level.map[pos] == Terrain.CHASM){
				((MobSprite) sprite).fall();
			}
		}
	}

	//지금 쓰러지면 처치되지 않고 조각으로 흩어지는지. 쓰러지기 전에도 물을 수 있다
	protected boolean scatters( Object cause ) {
		return false;
	}

	//처치된 것인지. 쓰러져도 흩어졌다가 다시 일어서는 몬스터는 살아 있지 않아도 처치된 것이 아니다
	public boolean isSlain() {
		return !isAlive();
	}

	public boolean isAlive() {
		return HP > 0;
	}

	public boolean isActive() {
		return isAlive();
	}

	@Override
	protected void spendConstant(float time) {
		TimekeepersHourglass.timeFreeze freeze = buff(TimekeepersHourglass.timeFreeze.class);
		if (freeze != null) {
			freeze.processTime(time);
			return;
		}

		Swiftthistle.TimeBubble bubble = buff(Swiftthistle.TimeBubble.class);
		if (bubble != null){
			bubble.processTime(time);
			return;
		}

		super.spendConstant(time);
	}

	@Override
	protected void spend( float time ) {
		super.spend( time / timeScale() );
	}

	//1보다 작으면 모든 행동이 그만큼 느림
	public float timeScale() {
		float timeScale = 1f;
		if (buff( Slow.class ) != null) {
			timeScale *= 0.5f;
			//slowed and chilled do not stack
		} else if (buff( Chill.class ) != null) {
			timeScale *= buff( Chill.class ).speedFactor();
		}
		if (buff( Speed.class ) != null) {
			timeScale *= 2.0f;
		}
		return timeScale;
	}
	
	@Override
	public Char snapshot() {
		Char copy = (Char) super.snapshot();
		copy.sprite = null;
		LinkedHashSet<Buff> worn = new LinkedHashSet<>();
		for (Buff buff : buffs()) {
			Buff b = (Buff) buff.snapshot();
			b.target = copy;
			worn.add( b );
		}
		copy.buffs = worn;
		return copy;
	}

	//붙거나 떨어질 때의 일을 하지 않고 버프를 통째로 바꾼다. 기록을 다시 보일 때만 쓴다
	public synchronized void wear( LinkedHashSet<Buff> worn ) {
		buffs = worn;
	}

	public synchronized LinkedHashSet<Buff> buffs() {
		return new LinkedHashSet<>(buffs);
	}

	public int incomingDOT(){
		int total = 0;
		for (Buff b : buffs()){
			if (b instanceof Buff.DOTbuff){
				total += Math.round( resist( b.getClass() ) * ((Buff.DOTbuff) b).totalIncomingDMG() );
			}
		}
		for (ChampionEnemy champion : buffs( ChampionEnemy.class )) {
			total = (int) Math.ceil( total * champion.damageTakenFactor() );
		}
		return total;
	}
	
	@SuppressWarnings("unchecked")
	//returns all buffs assignable from the given buff class
	public synchronized <T extends Buff> HashSet<T> buffs( Class<T> c ) {
		HashSet<T> filtered = new HashSet<>();
		for (Buff b : buffs) {
			if (c.isInstance( b )) {
				filtered.add( (T)b );
			}
		}
		return filtered;
	}

	@SuppressWarnings("unchecked")
	//returns an instance of the specific buff class, if it exists. Not just assignable
	public synchronized  <T extends Buff> T buff( Class<T> c ) {
		for (Buff b : buffs) {
			if (b.getClass() == c) {
				return (T)b;
			}
		}
		return null;
	}

	public boolean isAfraid() {
		for (Buff b : buffs()) {
			if (b instanceof Buff.FearBuff) return true;
		}
		return false;
	}

	public synchronized boolean isCharmedBy( Char ch ) {
		int chID = ch.id();
		for (Buff b : buffs) {
			if (b instanceof Charm && ((Charm)b).object == chID) {
				return true;
			}
		}
		return false;
	}

	public synchronized boolean add( Buff buff ) {

		if (hasProp( this, Property.UNAFFECTED ) && !buff.isOwnState()) return false;

		if (buff(PotionOfCleansing.Cleanse.class) != null) { //cleansing buff
			if (buff.cleansable()) return false;
		}

		buffs.add( buff );
		if (Actor.chars().contains(this)) Actor.add( buff );

		if (sprite != null && buff.announced && !restoringBuffs) {
			switch (buff.type) {
				case POSITIVE:
					sprite.showStatus(CharSprite.POSITIVE, Messages.titleCase(buff.name()));
					break;
				case NEGATIVE:
					sprite.showStatus(CharSprite.WARNING, Messages.titleCase(buff.name()));
					break;
				case NEUTRAL:
				default:
					sprite.showStatus(CharSprite.NEUTRAL, Messages.titleCase(buff.name()));
					break;
			}
		}

		return true;

	}
	
	public synchronized boolean remove( Buff buff ) {
		
		buffs.remove( buff );
		Actor.remove( buff );

		return true;
	}
	
	public synchronized void remove( Class<? extends Buff> buffClass ) {
		for (Buff buff : buffs( buffClass )) {
			remove( buff );
		}
	}
	
	@Override
	protected void onRemove() {
		for (Buff buff : buffs()) {
			buff.detach();
		}
	}
	
	public synchronized void updateSpriteState() {
		for (Buff buff:buffs) {
			buff.fx( true );
		}
	}
	
	public float stealth() {
		float stealth = 0;

		stealth += Obfuscation.stealthBoost(this, glyphLevel(Obfuscation.class));

		return stealth;
	}

	//고정된 유닛은 걷지도, 밀리거나 끌리거나 순간이동되지도 않는다. 유닛을 옮기는 공용 동작은 모두 여기에 묻는다.
	//자기 능력으로 자리를 옮기는 보스만 이것을 거치지 않고 pos를 바꾼다
	public final boolean staysPut() {
		return hasProp( this, Property.IMMOVABLE );
	}

	public final void move( int step ) {
		move( step, true );
	}

	//used in various bits of gameplay logic to determine the direction of movement
	protected int previousPos = -1;

	//순간이동처럼 즉시 움직이면 travelling이 false일 수 있음
	public void move( int step, boolean travelling ) {

		if (travelling && Dungeon.level.adjacent( step, pos ) && buff( Vertigo.class ) != null) {
			sprite.interruptMotion();
			int newPos = pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			if (!(flying ? Dungeon.level.flyable(newPos) : Dungeon.level.passable[newPos] || Dungeon.level.avoid[newPos])
					|| (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[newPos])
					|| Actor.findChar( newPos ) != null)
				return;
			else {
				sprite.move(pos, newPos);
				step = newPos;
			}
		}

		Door.vacate( pos );

		if (travelling){
			previousPos = pos;
		} else {
			previousPos = -1;
		}
		pos = step;
		
		if (this != Dungeon.hero) {
			sprite.visible = visibleToHero();
		}
		
		Dungeon.level.occupyCell(this );
	}
	
	public boolean visibleToHero() {
		return Dungeon.level.heroFOV[pos] && !Smog.hides( this );
	}

	//영웅 눈에 보이지 않게 숨어 있는지. 영웅의 조준과 이동 경로에서 없는 칸처럼 다룸
	public boolean stealthedFromHero() {
		return false;
	}

	//숨어 있는 이 캐릭터의 칸으로 영웅이 걸어 들어오려 할 때
	public void onHeroBump( Hero hero ) {
	}

	public int distance( Char other ) {
		return Dungeon.level.distance( pos, other.pos );
	}

	public boolean[] modifyPassable( boolean[] passable){
		//do nothing by default, but some chars can pass over terrain that others can't
		return passable;
	}
	
	public void onMotionComplete() {
		//기본은 아무것도 안 함
		//메인 액터 스레드가 이미 이동을 처리하므로
		// 여기서 next() 호출은 불필요 (Actor.process 참고)
	}
	
	public void onAttackComplete() {
		next();
	}
	
	public void onOperateComplete() {
		next();
	}
	
	protected final HashSet<Class> resistances = new HashSet<>();
	
	//returns percent effectiveness after resistances
	//TODO currently resistances reduce effectiveness by a static 50%, and do not stack.
	public float resist( Class effect ){
		HashSet<Class> resists = new HashSet<>(resistances);
		for (Property p : properties()){
			resists.addAll(p.resistances());
		}
		for (Buff b : buffs()){
			resists.addAll(b.resistances());
		}
		
		float result = 1f;
		for (Class c : resists){
			if (c.isAssignableFrom(effect)){
				result *= 0.5f;
			}
		}
		return result * RingOfElements.resist(this, effect);
	}
	
	//낭떠러지로 밀려 들어가지 않고, 발밑이 꺼져도 떨어지지 않고 옆 땅으로 비켜선다
	public boolean keepsOffChasms() {
		return false;
	}

	protected final HashSet<Class> immunities = new HashSet<>();
	
	public boolean isImmune(Class effect ){
		HashSet<Class> immunes = new HashSet<>(immunities);
		for (Property p : properties()){
			immunes.addAll(p.immunities());
		}
		for (Buff b : buffs()){
			immunes.addAll(b.immunities());
		}
		if (glyphLevel(Brimstone.class) >= 0){
			immunes.add(Burning.class);
		}
		
		for (Class c : immunes){
			if (c.isAssignableFrom(effect)){
				return true;
			}
		}
		return false;
	}

	//similar to isImmune, but only factors in damage.
	//Is used in AI decision-making
	//무적이면 defenseSkill()도 damage()도 불리지 않는다
	protected void onAttackedWhileInvulnerable( Char attacker ) {
	}

	public boolean isInvulnerable( Class effect ){
		return buff(Invulnerability.class) != null;
	}

	protected boolean tellsInvulnerable(){
		return true;
	}

	protected HashSet<Property> properties = new HashSet<>();

	public HashSet<Property> properties() {
		HashSet<Property> props = new HashSet<>(properties);
		//TODO any more of these and we should make it a property of the buff, like with resistances/immunities
		if (buff(ChampionEnemy.Giant.class) != null) {
			props.add(Property.LARGE);
		}
		return props;
	}

	//강화 개체가 되면서 커진 것은 빼고, 원래 큰 몸인지
	public boolean bornLarge() {
		return properties.contains( Property.LARGE );
	}

	public enum Property{
		//숨겨진 보스와 층의 끝을 지키는 보스. 보스인지는 이것 하나로 묻지 않고 Char.isBoss로 묻는다
		BOSS ( new HashSet<Class>( Arrays.asList(Grim.class, GrimTrap.class, ScrollOfRetribution.class, ScrollOfPsionicBlast.class)),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Buff.FearBuff.class, BewilderGas.class, Paralysis.class, Sleep.class) )),
		//퀘스트의 보스처럼 그 밖의 보스. 저항과 면역은 BOSS의 것을 그대로 쓴다
		SEMIBOSS ( BOSS ),
		//강력한 적. 아군으로 만드는 효과만 듣지 않는다
		ELITE ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class) )),
		//다른 유닛이나 아이템이 불러낸 것. 적이면 경험치, 전리품, 특성의 중첩을 주지 않는다(Mob.isSummoned)
		SUMMON,
		UNDEAD( true ),
		DEMONIC( true ),
		INORGANIC ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Bleeding.class, ToxicGas.class, Poison.class) )),
		FIERY ( new HashSet<Class>( Arrays.asList(WandOfFireblast.class, Elemental.FireElemental.class)),
				new HashSet<Class>( Arrays.asList(Burning.class, Blazing.class)),
				new HashSet<Class>( Arrays.asList(WandOfFrost.class, FrostBomb.class, Elemental.FrostElemental.class, WatersacToad.Coolant.class))),
		ICY ( new HashSet<Class>( Arrays.asList(WandOfFrost.class, Elemental.FrostElemental.class)),
				new HashSet<Class>( Arrays.asList(Frost.class, Chill.class)),
				new HashSet<Class>( Arrays.asList(Burning.class))),
		//풀로 된 적. 불에 약하고 속박되지 않는다
		PLANT ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Roots.class, ToxicGas.class)),
				new HashSet<Class>( Arrays.asList(Burning.class))),
		//종이로 된 적. 불에 약하다
		PAPER ( new HashSet<Class>(),
				new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Burning.class))),
		//벌레. 독성 가스에 약하다
		INSECT ( new HashSet<Class>(),
				new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(ToxicGas.class))),
		//물속에서만 사는 것. 물로만 다니고, 물을 벗어나면 죽는다(Char.outOfWater)
		AQUATIC ( new HashSet<Class>(), aquaticImmunities()),
		//땅속이나 쇳물 찌꺼기 속에 숨는 것. 숨어 있는 때는 저마다 isUnderground로 정한다
		BURROWING,
		//어둠과 연막 속에서 싸우는 적
		ASSASSIN ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Blindness.class, Roots.class, ToxicGas.class))),
		//영웅의 모습을 비춘 분신
		ILLUSION ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(ToxicGas.class, CorrosiveGas.class, Burning.class))),
		ACIDIC ( new HashSet<Class>( Arrays.asList(Corrosion.class)),
				new HashSet<Class>( Arrays.asList(Ooze.class))),
		ELECTRIC ( new HashSet<Class>( Arrays.asList(WandOfLightning.class, Shocking.class, Potential.class,
										Electricity.class, ShockingDart.class, Elemental.ShockElemental.class )),
				new HashSet<Class>()),
		LARGE,
		IMMOVABLE ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Vertigo.class) )),
		//A character that is functionally an interactable object or piece of scenery
		OBJECT ( INORGANIC ),
		//이로운 것이든 해로운 것이든 상태 효과를 하나도 받지 않는다(Char.add)
		UNAFFECTED,
		//A character that acts in an unchanging manner. immune to AI state debuffs or stuns/slows
		STATIC( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Buff.FearBuff.class, Amok.class, Charm.class, Sleep.class,
									Paralysis.class, Frost.class, Chill.class, Slow.class, Speed.class) ));

		private HashSet<Class> resistances;
		private HashSet<Class> immunities;
		//약점인 효과. 피해를 WEAKNESS배로 받는다
		private HashSet<Class> weaknesses;
		//신성한 피해를 더 받는지
		private boolean weakToHoly = false;
		
		Property(){
			this(new HashSet<Class>(), new HashSet<Class>());
		}
		
		Property( boolean weakToHoly ){
			this();
			this.weakToHoly = weakToHoly;
		}

		Property( Property like ){
			this( like.resistances, like.immunities, like.weaknesses );
		}

		Property( HashSet<Class> resistances, HashSet<Class> immunities){
			this( resistances, immunities, new HashSet<Class>() );
		}

		Property( HashSet<Class> resistances, HashSet<Class> immunities, HashSet<Class> weaknesses){
			this.resistances = resistances;
			this.immunities = immunities;
			this.weaknesses = weaknesses;
		}
		
		public HashSet<Class> resistances(){
			return new HashSet<>(resistances);
		}
		
		public HashSet<Class> immunities(){
			return new HashSet<>(immunities);
		}

		public HashSet<Class> weaknesses(){
			return new HashSet<>(weaknesses);
		}

	}

	private static final float WEAKNESS = 2f;

	//물 위에 깔린 가스와 불은 물속에 닿지 않는다. 물을 타고 오는 전기와 냉기, 느려지는 가스는 닿는다
	private static HashSet<Class> aquaticImmunities(){
		HashSet<Class> immune = new HashSet<>( new BlobImmunity().immunities() );
		immune.removeAll( Arrays.asList( Electricity.class, Freezing.class, SlowGas.class ) );
		immune.add( Burning.class );
		return immune;
	}

	//태그가 정한 약점인지. 여러 태그가 같은 약점을 가져도 한 번만 친다
	public boolean isWeakTo( Object effect ){
		for (Property p : properties()) {
			for (Class c : p.weaknesses) if (c.isInstance( effect )) return true;
		}
		return false;
	}

	//신성한 피해를 더 주는 것은 모두 이것으로 묻는다. 여러 태그가 해당해도 한 번만 더 받는다
	public boolean isWeakToHoly(){
		for (Property p : properties()) {
			if (p.weakToHoly) return true;
		}
		return false;
	}

	public static boolean hasProp( Char ch, Property p){
		return (ch != null && ch.properties().contains(p));
	}

	//마음의 눈이나 예지의 부적처럼 멀리서 알아채는 효과가 둘레를 밝힐 수 있는지
	public boolean canBeSensed(){
		return !hasProp( this, Property.OBJECT );
	}

	public static boolean isBoss( Char ch ){
		return hasProp( ch, Property.BOSS ) || hasProp( ch, Property.SEMIBOSS );
	}

	//쥐나 양처럼 다른 것으로 바꾸는 효과가 듣는지. 그런 효과는 모두 이것으로 묻는다
	public static boolean canTransform( Char ch ){
		return ch.transformable();
	}

	protected boolean transformable(){
		return !isBoss( this ) && !hasProp( this, Property.IMMOVABLE );
	}
}

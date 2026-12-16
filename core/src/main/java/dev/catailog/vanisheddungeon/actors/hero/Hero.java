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

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Bones;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blizzard;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.ConfusionGas;
import dev.catailog.vanisheddungeon.actors.blobs.CorrosiveGas;
import dev.catailog.vanisheddungeon.actors.blobs.Electricity;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.actors.blobs.Freezing;
import dev.catailog.vanisheddungeon.actors.blobs.Inferno;
import dev.catailog.vanisheddungeon.actors.blobs.ParalyticGas;
import dev.catailog.vanisheddungeon.actors.blobs.SacrificialFire;
import dev.catailog.vanisheddungeon.actors.blobs.SlowGas;
import dev.catailog.vanisheddungeon.actors.blobs.Smog;
import dev.catailog.vanisheddungeon.actors.buffs.AdrenalineSurge;
import dev.catailog.vanisheddungeon.actors.blobs.StenchGas;
import dev.catailog.vanisheddungeon.actors.blobs.StormCloud;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.buffs.Awareness;
import dev.catailog.vanisheddungeon.actors.buffs.Barkskin;
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Berserk;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Bless;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.buffs.Charm;
import dev.catailog.vanisheddungeon.actors.buffs.Corrosion;
import dev.catailog.vanisheddungeon.actors.buffs.Ooze;
import dev.catailog.vanisheddungeon.actors.buffs.Poison;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.buffs.Combo;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.buffs.Drowsy;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Foresight;
import dev.catailog.vanisheddungeon.actors.buffs.GreaterHaste;
import dev.catailog.vanisheddungeon.actors.buffs.Healing;
import dev.catailog.vanisheddungeon.actors.buffs.HeroDisguise;
import dev.catailog.vanisheddungeon.actors.buffs.HoldFast;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.buffs.Invulnerability;
import dev.catailog.vanisheddungeon.actors.buffs.Levitation;
import dev.catailog.vanisheddungeon.actors.buffs.LostInventory;
import dev.catailog.vanisheddungeon.actors.buffs.MindVision;
import dev.catailog.vanisheddungeon.actors.buffs.Momentum;
import dev.catailog.vanisheddungeon.actors.buffs.MonkEnergy;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.PhysicalEmpower;
import dev.catailog.vanisheddungeon.actors.buffs.Regeneration;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.buffs.SnipersMark;
import dev.catailog.vanisheddungeon.actors.buffs.Terror;
import dev.catailog.vanisheddungeon.actors.buffs.TimeStasis;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.buffs.Vertigo;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.hero.abilities.cleric.AscendedForm;
import dev.catailog.vanisheddungeon.actors.hero.abilities.duelist.Challenge;
import dev.catailog.vanisheddungeon.actors.hero.abilities.duelist.ElementalStrike;
import dev.catailog.vanisheddungeon.actors.hero.abilities.huntress.NaturesPower;
import dev.catailog.vanisheddungeon.actors.hero.abilities.warrior.Endure;
import dev.catailog.vanisheddungeon.actors.hero.spells.BodyForm;
import dev.catailog.vanisheddungeon.actors.hero.spells.HallowedGround;
import dev.catailog.vanisheddungeon.actors.hero.spells.HolyWard;
import dev.catailog.vanisheddungeon.actors.hero.spells.HolyWeapon;
import dev.catailog.vanisheddungeon.actors.hero.spells.Smite;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.ArmorCaptain;
import dev.catailog.vanisheddungeon.actors.mobs.EmptyArmor;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Monk;
import dev.catailog.vanisheddungeon.actors.mobs.Snake;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.FateThread;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.TotemWall;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.SpellSprite;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.Ankh;
import dev.catailog.vanisheddungeon.items.Dewdrop;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Heap.Type;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.KindOfWeapon;
import dev.catailog.vanisheddungeon.items.Waterskin;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ClassArmor;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.armor.glyphs.Stone;
import dev.catailog.vanisheddungeon.items.armor.glyphs.Viscosity;
import dev.catailog.vanisheddungeon.items.artifacts.AlchemistsToolkit;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.items.artifacts.CloakOfShadows;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.artifacts.EtherealChains;
import dev.catailog.vanisheddungeon.items.artifacts.GluttonStomach;
import dev.catailog.vanisheddungeon.items.artifacts.HolyTome;
import dev.catailog.vanisheddungeon.items.artifacts.HornOfPlenty;
import dev.catailog.vanisheddungeon.items.artifacts.MasterThievesArmband;
import dev.catailog.vanisheddungeon.items.artifacts.SecondHeart;
import dev.catailog.vanisheddungeon.items.artifacts.SkeletonKey;
import dev.catailog.vanisheddungeon.items.artifacts.TalismanOfForesight;
import dev.catailog.vanisheddungeon.items.artifacts.TimekeepersHourglass;
import dev.catailog.vanisheddungeon.items.bags.MagicalHolster;
import dev.catailog.vanisheddungeon.items.journal.Guidebook;
import dev.catailog.vanisheddungeon.items.keys.CrystalKey;
import dev.catailog.vanisheddungeon.items.keys.GoldenKey;
import dev.catailog.vanisheddungeon.items.keys.IronKey;
import dev.catailog.vanisheddungeon.items.keys.Key;
import dev.catailog.vanisheddungeon.items.keys.WornKey;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.PotionOfExperience;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfAgility;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfInsight;
import dev.catailog.vanisheddungeon.items.potions.exotic.PotionOfDivineInspiration;
import dev.catailog.vanisheddungeon.items.quest.DarkGold;
import dev.catailog.vanisheddungeon.items.quest.DwarfToken;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.rings.RingOfAccuracy;
import dev.catailog.vanisheddungeon.items.rings.RingOfEvasion;
import dev.catailog.vanisheddungeon.items.rings.RingOfForce;
import dev.catailog.vanisheddungeon.items.rings.RingOfFuror;
import dev.catailog.vanisheddungeon.items.rings.RingOfHaste;
import dev.catailog.vanisheddungeon.items.rings.RingOfMight;
import dev.catailog.vanisheddungeon.items.rings.RingOfTenacity;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMagicMapping;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfChallenge;
import dev.catailog.vanisheddungeon.items.trinkets.ThirteenLeafClover;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.wands.WandOfLivingEarth;
import dev.catailog.vanisheddungeon.items.weapon.SpiritBow;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.Crossbow;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Flail;
import dev.catailog.vanisheddungeon.items.weapon.melee.MagesStaff;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.Quarterstaff;
import dev.catailog.vanisheddungeon.items.weapon.melee.RoundShield;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sai;
import dev.catailog.vanisheddungeon.items.weapon.melee.Scimitar;
import dev.catailog.vanisheddungeon.items.weapon.melee.WornShortsword;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.VaultLevel;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.rooms.special.WeakFloorRoom;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.mechanics.ShadowCaster;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.AlchemyScene;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.sprites.ImpSprite;
import dev.catailog.vanisheddungeon.ui.AttackIndicator;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.ui.StatusPane;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndHero;
import dev.catailog.vanisheddungeon.windows.WndInfoCell;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndResurrect;
import dev.catailog.vanisheddungeon.windows.WndTradeItem;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.function.Supplier;

public class Hero extends Char {

	{
		actPriority = HERO_PRIO;
		
		alignment = Alignment.ALLY;
	}
	
	public static final int MAX_LEVEL = 30;

	public static final int STARTING_STR = 10;
	
	private static final float TIME_TO_REST		    = 1f;
	private static final float TIME_TO_SEARCH	    = 2f;
	private static final float HUNGER_FOR_SEARCH	= 6f;
	
	public HeroClass heroClass = HeroClass.ROGUE;
	public HeroSubClass subClass = HeroSubClass.NONE;
	public ArmorAbility armorAbility = null;
	public HeroMastery mastery = HeroMastery.NONE;
	public ArrayList<LinkedHashMap<Talent, Integer>> talents = new ArrayList<>();
	
	public static final int BASE_DEFENSE_SKILL = 5;

	private int attackSkill = 10;
	private int defenseSkill = BASE_DEFENSE_SKILL;

	public boolean ready = false;
	public boolean damageInterrupt = true;

	//damageRoll()이 무기를 굴리는 동안만 설정됨. 무기 자체가 최댓값을 굴리게 함 (Talent.RESOLVE_CHARGE)
	public boolean rollWeaponMax = false;

	//처리 중인 공격이 기습당한 적에게 명중했는지 여부 (Char.attack에서 설정하고 공격이 끝나면 해제)
	public boolean surpriseAttackHit = false;

	public HeroAction curAction = null;
	public HeroAction lastAction = null;

	//reference to the enemy the hero is currently in the process of attacking
	private Char attackTarget;
	
	public boolean resting = false;
	
	public Belongings belongings;
	
	public int STR;
	
	public float awareness;
	
	public int lvl = 1;
	public int exp = 0;
	
	public int HTBoost = 0;
	
	private ArrayList<Mob> visibleEnemies;

	//This list is maintained so that some logic checks can be skipped
	// for enemies we know we aren't seeing normally, resulting in better performance
	public ArrayList<Mob> mindVisionEnemies = new ArrayList<>();

	public Hero() {
		super();

		HP = HT = 20;
		STR = STARTING_STR;
		
		belongings = new Belongings( this );
		
		visibleEnemies = new ArrayList<>();
	}
	
	public void updateHT( boolean boostHP ){
		int curHT = HT;
		
		HT = 20 + 5*(lvl-1) + HTBoost;
		float multiplier = RingOfMight.HTMultiplier(this);
		HT = Math.round(multiplier * HT);

		if (boostHP){
			HP += Math.max(HT - curHT, 0);
		}
		HP = Math.min(HP, HT);
	}

	public int STR() {
		int strBonus = 0;

		strBonus += RingOfMight.strengthBonus( this );
		
		AdrenalineSurge buff = buff(AdrenalineSurge.class);
		if (buff != null){
			strBonus += buff.boost();
		}

		if (hasTalent(Talent.STRONGMAN)){
			strBonus += (int)Math.floor(STR * (0.03f + 0.05f*pointsInTalent(Talent.STRONGMAN)));
		}


		return STR + strBonus;
	}

	//DEBUFF_TRANSFER: 영웅은 이 디버프를 그대로 받지만, 하나가 걸릴 때마다
	//마검이 시야 안 모든 적에게 복사함 (쿨다운 구간당 한 번).
	//랭크는 누적됨: 랭크 N은 이 목록의 앞 N개를 포함
	private static final Class[] DEBUFF_TRANSFER_TYPES = new Class[]{
			Cripple.class, Roots.class, Weakness.class, Blindness.class
	};
	private static final float DEBUFF_TRANSFER_DURATION = 2f;

	@SuppressWarnings("unchecked")
	private void transferDebuff( Buff buff ) {
		if (!hasTalent(Talent.DEBUFF_TRANSFER) || buff(Talent.DebuffTransferCooldown.class) != null){
			return;
		}
		int rank = pointsInTalent(Talent.DEBUFF_TRANSFER);
		for (int i = 0; i < rank && i < DEBUFF_TRANSFER_TYPES.length; i++){
			if (DEBUFF_TRANSFER_TYPES[i] == buff.getClass()){
				boolean transferred = false;
				for (Char ch : Actor.chars()){
					if (ch.alignment == Alignment.ENEMY && fieldOfView[ch.pos]){
						Buff.affect(ch, (Class<? extends FlavourBuff>) buff.getClass(), DEBUFF_TRANSFER_DURATION);
						transferred = true;
					}
				}
				if (transferred){
					Buff.affect(this, Talent.DebuffTransferCooldown.class, Talent.DebuffTransferCooldown.COOLDOWN);
				}
				return;
			}
		}
	}

	public int debuffCount(){
		int count = 0;
		for (Buff b : buffs()){
			if (b.type == Buff.buffType.NEGATIVE) count++;
		}
		return count;
	}

	private static final String CLASS       = "class";
	private static final String SUBCLASS    = "subClass";
	private static final String ABILITY     = "armorAbility";
	private static final String MASTERY     = "mastery";

	private static final String ATTACK		= "attackSkill";
	private static final String DEFENSE		= "defenseSkill";
	private static final String STRENGTH	= "STR";
	private static final String LEVEL		= "lvl";
	private static final String EXPERIENCE	= "exp";
	private static final String HTBOOST     = "htboost";
	
	@Override
	public void storeInBundle( Bundle bundle ) {

		super.storeInBundle( bundle );

		bundle.put( CLASS, heroClass );
		bundle.put( SUBCLASS, subClass );
		bundle.put( ABILITY, armorAbility );
		bundle.put( MASTERY, mastery );
		Talent.storeTalentsInBundle( bundle, this );
		
		bundle.put( ATTACK, attackSkill );
		bundle.put( DEFENSE, defenseSkill );
		
		bundle.put( STRENGTH, STR );
		
		bundle.put( LEVEL, lvl );
		bundle.put( EXPERIENCE, exp );
		
		bundle.put( HTBOOST, HTBoost );

		belongings.storeInBundle( bundle );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {

		lvl = bundle.getInt( LEVEL );
		exp = bundle.getInt( EXPERIENCE );

		HTBoost = bundle.getInt(HTBOOST);

		super.restoreFromBundle( bundle );

		heroClass = bundle.getEnum( CLASS, HeroClass.class );
		subClass = bundle.getEnum( SUBCLASS, HeroSubClass.class );
		armorAbility = (ArmorAbility)bundle.get( ABILITY );
		//옛 세이브에는 이 필드가 아예 없음. contains()를 쓰면 getEnum()이 던졌다 삼키는 JSONException 로그를 피함
		mastery = bundle.contains( MASTERY ) ? bundle.getEnum( MASTERY, HeroMastery.class ) : HeroMastery.NONE;
		Talent.restoreTalentsFromBundle( bundle, this );
		Talent.attachTrackers( this );
		
		attackSkill = bundle.getInt( ATTACK );
		defenseSkill = bundle.getInt( DEFENSE );
		
		STR = bundle.getInt( STRENGTH );

		belongings.restoreFromBundle( bundle );
		for (Item item : belongings) {
			if (item instanceof BookOfTheDead) ((BookOfTheDead) item).updateCap( this );
		}
	}
	
	public static void preview( GamesInProgress.Info info, Bundle bundle ) {
		info.level = bundle.getInt( LEVEL );
		info.str = bundle.getInt( STRENGTH );
		info.exp = bundle.getInt( EXPERIENCE );
		info.hp = bundle.getInt( Char.TAG_HP );
		info.ht = bundle.getInt( Char.TAG_HT );
		info.shld = bundle.getInt( Char.TAG_SHLD );
		info.heroClass = bundle.getEnum( CLASS, HeroClass.class );
		info.subClass = bundle.getEnum( SUBCLASS, HeroSubClass.class );
		info.mastery = bundle.contains( MASTERY ) ? bundle.getEnum( MASTERY, HeroMastery.class ) : HeroMastery.NONE;
		Belongings.preview( info, bundle );
	}

	public boolean hasTalent( Talent talent ){
		return pointsInTalent(talent) > 0;
	}

	public int pointsInTalent( Talent talent ){
		if (buff(RatForm.class) != null) return 0;
		if (buff(ColosseumLevel.Contender.class) != null) return 0;
		for (LinkedHashMap<Talent, Integer> tier : talents){
			for (Talent f : tier.keySet()){
				if (f == talent) return tier.get(f);
			}
		}
		return 0;
	}

	public void upgradeTalent( Talent talent ){
		for (LinkedHashMap<Talent, Integer> tier : talents){
			for (Talent f : tier.keySet()){
				if (f == talent) tier.put(talent, tier.get(talent)+1);
			}
		}
		Talent.onTalentUpgraded(this, talent);
		//버프 HUD 아이콘은 평소 Hero.act()의 턴별 갱신 때만 다시 그려짐.
		//그래서 랭크가 올라 버프 표시값이 바뀌면(예: Talent.OnenessTracker) 영웅의 다음 실제 턴까지 이전 값이 보임.
		//특성 창이 열려 있는 동안 도는 코드라 refreshHero() 대신 값만 갱신하는 걸 씀.
		//layout() 전체를 돌리면 아이콘 클릭 우선순위가 다시 정해져서
		//뒤쪽 버프 아이콘이 열린 모달의 클릭을 가로챔
		BuffIndicator.refreshHeroIconValues();
	}

	public int talentPointsSpent(int tier){
		int total = 0;
		for (int i : talents.get(tier-1).values()){
			total += i;
		}
		return total;
	}

	public int talentPointsAvailable(int tier){
		if (TestMode.unlockAllTalents()) return 99;
		if (lvl < (Talent.tierLevelThresholds[tier] - 1)
			|| (tier == 3 && subClass == HeroSubClass.NONE)
			|| (tier == 4 && armorAbility == null && (mastery == null || mastery == HeroMastery.NONE))) {
			return 0;
		} else if (lvl >= Talent.tierLevelThresholds[tier+1]){
			return Talent.tierLevelThresholds[tier+1] - Talent.tierLevelThresholds[tier] - talentPointsSpent(tier) + bonusTalentPoints(tier);
		} else {
			return 1 + lvl - Talent.tierLevelThresholds[tier] - talentPointsSpent(tier) + bonusTalentPoints(tier);
		}
	}

	public int bonusTalentPoints(int tier){
		if (TestMode.unlockAllTalents()) return 99;
		if (lvl < (Talent.tierLevelThresholds[tier]-1)
				|| (tier == 3 && subClass == HeroSubClass.NONE)
				|| (tier == 4 && armorAbility == null && (mastery == null || mastery == HeroMastery.NONE))) {
			return 0;
		}
		int bonus = 0;
		if (buff(PotionOfDivineInspiration.DivineInspirationTracker.class) != null
				&& buff(PotionOfDivineInspiration.DivineInspirationTracker.class).isBoosted(tier)) {
			bonus += 2;
		}
		bonus += ElixirOfInsight.bonusPoints(this, tier);
		return bonus;
	}
	
	public String className() {
		if (mastery != null && mastery != HeroMastery.NONE) return mastery.title();
		return subClass == null || subClass == HeroSubClass.NONE ? heroClass.title() : subClass.title();
	}

	@Override
	public String name(){
		if (buff(HeroDisguise.class) != null) {
			return buff(HeroDisguise.class).getDisguise().title();
		} else {
			return ownName();
		}
	}

	//변장과 상관없는 영웅 자신의 이름
	public String ownName(){
		return heroClass.hasHeroName() ? heroClass.heroName() : className();
	}

	@Override
	public void hitSound(float pitch) {
		if (!RingOfForce.fightingUnarmed(this)) {
			belongings.attackingWeapon().hitSound(pitch);
		} else if (RingOfForce.getBuffedBonus(this, RingOfForce.Force.class) > 0) {
			//pitch deepens by 2.5% (additive) per point of strength, down to 75%
			super.hitSound( pitch * GameMath.gate( 0.75f, 1.25f - 0.025f*STR(), 1f) );
		} else {
			super.hitSound(pitch * 1.1f);
		}
	}

	@Override
	public boolean blockSound(float pitch) {
		if ( belongings.weapon() != null && belongings.weapon().defenseFactor(this) >= 4 ){
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1, pitch);
			return true;
		}
		return super.blockSound(pitch);
	}

	public void live() {
		for (Buff b : buffs()){
			if (!b.revivePersists) b.detach();
		}
		DebtLedger.Debt debt = buff( DebtLedger.Debt.class );
		if (debt != null) debt.onRevived();
		Buff.affect( this, Regeneration.class );
		Buff.affect( this, Hunger.class );
		Talent.attachTrackers( this );
	}
	
	public int tier() {
		Armor armor = belongings.armor();
		if (armor instanceof ClassArmor){
			return 6;
		} else if (armor != null){
			return armor.tier;
		} else {
			return 0;
		}
	}
	
	public boolean shoot( Char enemy, MissileWeapon wep ) {

		attackTarget = enemy;
		boolean wasEnemy = enemy.alignment == Alignment.ENEMY
				|| (enemy instanceof Mimic && enemy.alignment == Alignment.NEUTRAL);

		//temporarily set the hero's weapon to the missile weapon being used
		//TODO improve this!
		belongings.thrownWeapon = wep;
		boolean hit = attack( enemy );
		if (!RogueTalents.keepsInvisibility( this, enemy, false )) Invisibility.dispel();
		RogueTalents.afterAttack( this );
		belongings.thrownWeapon = null;

		if (hit && subClass == HeroSubClass.GLADIATOR && wasEnemy){
			Buff.affect( this, Combo.class ).hit( enemy );
		}

		if (hit && heroClass == HeroClass.DUELIST && wasEnemy){
			Buff.affect( this, Sai.ComboStrikeTracker.class).addHit();
		}

		attackTarget = null;
		return hit;
	}
	
	@Override
	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti) {
		boolean result = super.attack(enemy, dmgMulti, dmgBonus, accMulti);
		if (!(belongings.attackingWeapon() instanceof MissileWeapon)){
			if (buff(Talent.PreciseAssaultTracker.class) != null){
				buff(Talent.PreciseAssaultTracker.class).detach();
			} else if (buff(Talent.LiquidAgilACCTracker.class) != null
						&& buff(Talent.LiquidAgilACCTracker.class).uses <= 0){
				buff(Talent.LiquidAgilACCTracker.class).detach();
			}
		}
		return result;
	}

	@Override
	public int attackSkill( Char target ) {
		KindOfWeapon wep = belongings.attackingWeapon();
		
		float accuracy = 1;
		accuracy *= RingOfAccuracy.accuracyMultiplier( this );
		
		//precise assault and liquid agility
		if (!(wep instanceof MissileWeapon)) {
			if ((hasTalent(Talent.PRECISE_ASSAULT) || hasTalent(Talent.LIQUID_AGILITY))
					//does not trigger on ability attacks
					&& belongings.abilityWeapon != wep && buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) == null){

				//non-duelist benefit for precise assault, can stack with liquid agility
				if (heroClass != HeroClass.DUELIST) {
					//persistent +10%/20%/30% ACC for other heroes
					accuracy *= 1f + 0.1f * pointsInTalent(Talent.PRECISE_ASSAULT);
				}

				if (wep instanceof Flail && buff(Flail.SpinAbilityTracker.class) != null){
					//do nothing, this is not a regular attack so don't consume talent fx
				} else if (wep instanceof Crossbow && buff(Crossbow.ChargedShot.class) != null){
					//do nothing, this is not a regular attack so don't consume talent fx
				} else if (buff(Talent.PreciseAssaultTracker.class) != null) {
					// 2x/5x/inf. ACC for duelist if she just used a weapon ability
					switch (pointsInTalent(Talent.PRECISE_ASSAULT)){
						default: case 1:
							accuracy *= 2; break;
						case 2:
							accuracy *= 5; break;
						case 3:
							accuracy *= Float.POSITIVE_INFINITY; break;
					}
				} else if (buff(Talent.LiquidAgilACCTracker.class) != null){
					// 3x/inf. ACC, depending on talent level
					accuracy *= pointsInTalent(Talent.LIQUID_AGILITY) == 2 ? Float.POSITIVE_INFINITY : 3f;
					Talent.LiquidAgilACCTracker buff = buff(Talent.LiquidAgilACCTracker.class);
					buff.uses--;
				}
			}
		} else {
			if (buff(Momentum.class) != null && buff(Momentum.class).freerunning()){
				accuracy *= 1f + pointsInTalent(Talent.PROJECTILE_MOMENTUM)/2f;
			}
		}

		if (buff(Scimitar.SwordDance.class) != null){
			accuracy *= 1.50f;
		}


		if (!RingOfForce.fightingUnarmed(this)) {
			return Math.max(1, Math.round(attackSkill * accuracy * wep.accuracyFactor( this, target )));
		} else {
			return Math.max(1, Math.round(attackSkill * accuracy));
		}
	}
	
	@Override
	public int defenseSkill( Char enemy ) {
		if (TestMode.ignoresHeroBaseDefense(enemy)){
			return defenseSkillIgnoringBase(enemy);
		}
		return defenseSkill(enemy, defenseSkill);
	}

	//defenseSkill()과 같은 회피 계산인데, 영웅의 레벨별 defenseSkill 스탯을 고정된 1레벨 값으로 바꿈.
	//아이템/특성 보너스가 그 위로 실제 기여하는 게 없으면 1레벨 값이 아니라 무조건 명중(0)으로 강제함.
	//그래서 회피 보너스가 없는 영웅은 항상 맞고, 실제 보너스는 전투가 쓰는 회피 수치 그대로 나옴.
	//다만 영웅 레벨이 아닌 고정 기준에서 환산됨.
	//TrainingGroundsLevel의 SkilledDummy가 씀. 캐릭터 레벨과 무관하게 장비/특성 회피를 따로 가늠하는 용도
	public int defenseSkillIgnoringBase( Char enemy ) {
		int withBase = defenseSkill(enemy, BASE_DEFENSE_SKILL);
		return withBase <= BASE_DEFENSE_SKILL ? 0 : withBase;
	}

	private int defenseSkill( Char enemy, float baseSkill ) {

		if (buff(Combo.ParryTracker.class) != null){
			if (canAttack(enemy) && !isCharmedBy(enemy)){
				Buff.affect(this, Combo.RiposteTracker.class).enemy = enemy;
			}
			return INFINITE_EVASION;
		}

		if (buff(RoundShield.GuardTracker.class) != null){
			return INFINITE_EVASION;
		}

		float evasion = baseSkill;

		evasion *= RingOfEvasion.evasionMultiplier( this );

		if (buff(Talent.LiquidAgilEVATracker.class) != null){
			if (pointsInTalent(Talent.LIQUID_AGILITY) == 1){
				evasion *= 3f;
			} else if (pointsInTalent(Talent.LIQUID_AGILITY) == 2){
				return INFINITE_EVASION;
			}
		}

		if (buff(Quarterstaff.DefensiveStance.class) != null){
			evasion *= 3;
		}

		if (buff(ElixirOfAgility.Agility.class) != null){
			evasion *= ElixirOfAgility.Agility.EVASION_MULT;
		}

		if (paralysed > 0) {
			evasion /= 2;
		}

		if (hasTalent(Talent.COUNTERFORCE) && debuffCount() > 0){
			evasion *= 1f + 0.05f*pointsInTalent(Talent.COUNTERFORCE);
		}

		if (belongings.armor() != null) {
			evasion = belongings.armor().evasionFactor(this, evasion);

			//stone specifically overrides to 0 always, guaranteed hit
			if (belongings.armor().hasGlyph(Stone.class, this) && !Stone.testingEvasion()){
				return 0;
			}
		}

		return Math.max(1, Math.round(evasion));
	}

	@Override
	public String defenseVerb() {
		Combo.ParryTracker parry = buff(Combo.ParryTracker.class);
		if (parry != null){
			parry.parried = true;
			if (buff(Combo.class) == null || buff(Combo.class).getComboCount() < 9 || pointsInTalent(Talent.ENHANCED_COMBO) < 2){
				parry.detach();
			}
			return Messages.get(Monk.class, "parried");
		}

		if (buff(RoundShield.GuardTracker.class) != null){
			buff(RoundShield.GuardTracker.class).hasBlocked = true;
			BuffIndicator.refreshHero();
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
			return Messages.get(RoundShield.GuardTracker.class, "guarded");
		}

		if (buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class) != null){
			buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class).detach();
			if (sprite != null && sprite.visible) {
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
			}
			return Messages.get(Monk.class, "parried");
		}

		return super.defenseVerb();
	}

	@Override
	public int drRoll() {
		int dr = super.drRoll();

		if (belongings.armor() != null) {
			int armDr = Random.NormalIntRange( belongings.armor().DRMin(), belongings.armor().DRMax());
			if (STR() < belongings.armor().STRReq()){
				armDr -= 2*(belongings.armor().STRReq() - STR());
			}
			if (armDr > 0) dr += armDr;
		}
		if (belongings.weapon() != null && !RingOfForce.fightingUnarmed(this))  {
			int wepDr = Random.NormalIntRange( 0 , belongings.weapon().defenseFactor( this ) );
			if (STR() < ((Weapon)belongings.weapon()).STRReq()){
				wepDr -= 2*(((Weapon)belongings.weapon()).STRReq() - STR());
			}
			if (wepDr > 0) dr += wepDr;
		}

		if (buff(HoldFast.class) != null){
			dr += buff(HoldFast.class).armorBonus();
		}

		dr += WarriorTalents.sealsBlessingArmor(this);
		dr += WarriorTalents.ironStandoffArmor(this);
		dr += GluttonStomach.armorBonus(this);

		return dr;
	}
	
	@Override
	public int damageRoll() {
		KindOfWeapon wep = belongings.attackingWeapon();
		int dmg;

		boolean maxRoll = false;
		if (!RingOfForce.fightingUnarmed(this)){
			Talent.WrathfulMealTracker wrathful = buff(Talent.WrathfulMealTracker.class);
			if (wrathful != null && wrathful.left > 0){
				maxRoll = true;
				wrathful.left--;
				if (wrathful.left <= 0) wrathful.detach();
			}

			Talent.MaliceCharge malice = buff(Talent.MaliceCharge.class);
			if (malice != null && malice.charge >= 100){
				maxRoll = true;
				malice.charge = 0;
				TalentAnnounce.show(this, Talent.MALICE_CHARGE);
			}

			Talent.ResolveCharge resolve = buff(Talent.ResolveCharge.class);
			if (resolve != null && resolve.charge >= 100){
				maxRoll = true;
				resolve.charge = 0;
				TalentAnnounce.show(this, Talent.RESOLVE_CHARGE);
			}
		}

		if (!RingOfForce.fightingUnarmed(this)) {
			rollWeaponMax = maxRoll;
			try {
				dmg = wep.damageRoll( this );
			} finally {
				rollWeaponMax = false;
			}

			if (!(wep instanceof MissileWeapon)) dmg += RingOfForce.armedDamageBonus(this);
		} else {
			dmg = RingOfForce.damageRoll(this);
			if (RingOfForce.unarmedGetsWeaponAugment(this)){
				dmg = ((Weapon)belongings.attackingWeapon()).augment.damageFactor(dmg);
			}
		}

		PhysicalEmpower emp = buff(PhysicalEmpower.class);
		if (emp != null){
			dmg += emp.dmgBoost;
			emp.left--;
			if (emp.left <= 0) {
				emp.detach();
			}
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG, 0.75f, 1.2f);
		}

		dmg += GluttonStomach.damageBonus(this);

		//특성 퍼센트 보너스는 굴림에 안 들어감. Char.attack()이 TalentDamage에서 전부 합산

		RatForm rat = buff(RatForm.class);
		if (rat != null) dmg = Math.round(dmg * (1f - rat.damageCut));

		if (dmg < 0) dmg = 0;
		return dmg;
	}

	//damage rolls that come from the hero can have their RNG influenced by clover
	public static int heroDamageIntRange(int min, int max ){
		if (Random.Float() < ThirteenLeafClover.alterHeroDamageChance()){
			return ThirteenLeafClover.alterDamageRoll(min, max);
		} else {
			return Random.NormalIntRange(min, max);
		}
	}
	
	@Override
	public float speed() {

		float speed = super.speed();

		speed *= RingOfHaste.speedMultiplier(this);
		
		if (belongings.armor() != null) {
			speed = belongings.armor().speedFactor(this, speed);
		}
		
		HeroSprite heroSprite = sprite instanceof HeroSprite ? (HeroSprite) sprite : null;
		Momentum momentum = buff(Momentum.class);
		if (momentum != null){
			if (heroSprite != null) heroSprite.sprint( momentum.freerunning() ? 1.5f : 1f );
			speed *= momentum.speedMultiplier();
		} else if (heroSprite != null) {
			heroSprite.sprint( 1f );
		}

		NaturesPower.naturesPowerTracker natStrength = buff(NaturesPower.naturesPowerTracker.class);
		if (natStrength != null){
			speed *= (2f + 0.25f*pointsInTalent(Talent.GROWING_POWER));
		}

		speed *= RogueTalents.speedFactor(this);

		return speed;
		
	}

	@Override
	public boolean canSurpriseAttack(){
		KindOfWeapon w = belongings.attackingWeapon();
		if (!(w instanceof Weapon))             return true;
		if (RingOfForce.fightingUnarmed(this))  return true;
		if (STR() < ((Weapon)w).STRReq())       return false;
		if (w instanceof Flail && !((Flail) w).canSurpriseAttack()) return false;

		return super.canSurpriseAttack();
	}

	public boolean canAttack(Char enemy){
		if (enemy == null || pos == enemy.pos || !Actor.chars().contains(enemy)) {
			return false;
		}

		//can always attack adjacent enemies
		if (Dungeon.level.adjacent(pos, enemy.pos)) {
			return true;
		}

		if (RogueTalents.canReachWhileInvisible(this, enemy)) {
			return true;
		}

		KindOfWeapon wep = Dungeon.hero.belongings.attackingWeapon();

		if (wep != null){
			return wep.canReach(this, enemy.pos);
		} else if (buff(AscendedForm.AscendBuff.class) != null) {
			boolean[] passable = BArray.not(Dungeon.level.solid, null);
			for (Char ch : Actor.chars()) {
				if (ch != this) passable[ch.pos] = false;
			}

			PathFinder.buildDistanceMap(enemy.pos, passable, 3);

			return PathFinder.distance[pos] <= 3;
		} else {
			return false;
		}
	}
	
	//BLADES_WILL: 물리 공격은 쿨다운당 한 번 회피하는데, 근접 사거리의 공격자만 반격함.
	//defenseSkill()은 마법과 값만 읽는 쪽에도 답하므로 Char.hit()이 물어봄
	public boolean bladesWillEvades( Char enemy ) {
		if (!hasTalent(Talent.BLADES_WILL) || buff(Talent.BladesWillCooldown.class) != null){
			return false;
		}
		float cooldown;
		switch (pointsInTalent(Talent.BLADES_WILL)){
			case 2:  cooldown = 150f; break;
			case 3:  cooldown = 100f; break;
			default: cooldown = 200f; break;
		}
		if (canAttack(enemy) && !isCharmedBy(enemy)){
			Buff.affect(this, Talent.BladesWillRiposte.class).enemy = enemy;
		}
		Buff.affect(this, Talent.BladesWillCooldown.class, cooldown);
		TalentAnnounce.show(this, Talent.BLADES_WILL);
		return true;
	}

	public float attackDelay() {
		if (buff(Talent.LethalMomentumTracker.class) != null){
			buff(Talent.LethalMomentumTracker.class).detach();
			return 0;
		}

		float delay = 1f;

		if (!RingOfForce.fightingUnarmed(this)) {
			
			return delay * belongings.attackingWeapon().delayFactor( this );
			
		} else {
			//Normally putting furor speed on unarmed attacks would be unnecessary
			//But there's going to be that one guy who gets a furor+force ring combo
			//This is for that one guy, you shall get your fists of fury!
			float speed = RingOfFuror.attackSpeedMultiplier(this);

			//ditto for furor + sword dance!
			if (buff(Scimitar.SwordDance.class) != null){
				speed += 0.6f;
			}

			//and augments + brawler's stance! My goodness, so many options now compared to 2014!
			if (RingOfForce.unarmedGetsWeaponAugment(this)){
				delay = ((Weapon)belongings.weapon).augment.delayFactor(delay);
			}

			return delay/speed;
		}
	}

	@Override
	public void spend( float time ) {
		super.spend(time);
	}

	@Override
	public void spendConstant(float time) {
		super.spendConstant(time);
	}

	public void spendAndNextConstant(float time ) {
		busy();
		spendConstant( time );
		next();
	}

	public void spendAndNext( float time ) {
		busy();
		spend( time );
		next();
	}
	
	@Override
	public boolean act() {
		
		//calls to dungeon.observe will also update hero's local FOV.
		fieldOfView = Dungeon.level.heroFOV;

		Talent.attachTrackers( this );
		TalentAnnounce.onHeroTurn( this );

		if (buff(Endure.EndureTracker.class) != null){
			buff(Endure.EndureTracker.class).endEnduring();
		}
		
		if (!ready) {
			//do a full observe (including fog update) if not resting.
			if (!resting || buff(MindVision.class) != null || buff(Awareness.class) != null) {
				Dungeon.observe();
			} else {
				Dungeon.updateHeroFov();
			}
		}
		
		checkVisibleMobs();
		BuffIndicator.refreshHero();
		BuffIndicator.refreshBoss();
		
		if (paralysed > 0) {
			
			curAction = null;
			
			spendAndNext( TICK );
			return false;
		}
		
		boolean actResult;
		if (autoPickUp()) {
			
			actResult = false;
			
		} else if (curAction == null) {
			
			if (resting) {
				spendConstant( TIME_TO_REST );
				next();
			} else {
				Talent.BladesWrathReservedAttack reserved = buff(Talent.BladesWrathReservedAttack.class);
				if (reserved != null){
					reserved.detach();
					Actor reservedTarget = Actor.findById(reserved.object);
					if (reservedTarget instanceof Char && ((Char) reservedTarget).isAlive()){
						curAction = new HeroAction.Attack((Char) reservedTarget);
					}
				}
				if (curAction == null){
					ready();
				} else {
					//CellSelector/GameScene이 curAction을 설정한 뒤 실제 클릭이 하는 일을 따라함.
					//안 하면 current가 이 actor로 남아 Actor.processing()이 false가 안 되고,
					//GameScene이 멈춰 있는 actor 스레드를 못 깨워서 공격이 처리되지 않음
					next();
				}
			}

			//if we just loaded into a level and have a search buff, make sure to process them
			if(Actor.now() == 0){
				if (buff(Foresight.class) != null){
					search(false);
				} else if (buff(TalismanOfForesight.Foresight.class) != null){
					buff(TalismanOfForesight.Foresight.class).checkAwareness();
				}
			}
			
			actResult = false;
			
		} else {
			
			resting = false;
			
			ready = false;
			
			if (curAction instanceof HeroAction.Move) {
				actResult = actMove( (HeroAction.Move)curAction );
				
			} else if (curAction instanceof HeroAction.Interact) {
				actResult = actInteract( (HeroAction.Interact)curAction );
				
			} else if (curAction instanceof HeroAction.Buy) {
				actResult = actBuy( (HeroAction.Buy)curAction );
				
			}else if (curAction instanceof HeroAction.PickUp) {
				actResult = actPickUp( (HeroAction.PickUp)curAction );
				
			} else if (curAction instanceof HeroAction.OpenChest) {
				actResult = actOpenChest( (HeroAction.OpenChest)curAction );
				
			} else if (curAction instanceof HeroAction.Unlock) {
				actResult = actUnlock((HeroAction.Unlock) curAction);
				
			} else if (curAction instanceof HeroAction.Mine) {
				actResult = actMine( (HeroAction.Mine)curAction );

			}else if (curAction instanceof HeroAction.LvlTransition) {
				actResult = actTransition( (HeroAction.LvlTransition)curAction );
				
			} else if (curAction instanceof HeroAction.Attack) {
				actResult = actAttack( (HeroAction.Attack)curAction );
				
			} else if (curAction instanceof HeroAction.Alchemy) {
				actResult = actAlchemy( (HeroAction.Alchemy)curAction );

			} else if (curAction instanceof HeroAction.Read) {
				actResult = actRead( (HeroAction.Read)curAction );
				
			} else {
				actResult = false;
			}
		}
		
		if(hasTalent(Talent.BARKSKIN) && Dungeon.level.map[pos] == Terrain.FURROWED_GRASS){
			Barkskin.conditionallyAppend(this, (lvl*pointsInTalent(Talent.BARKSKIN))/2, 1 );
		}
		
		return actResult;
	}
	
	public void busy() {
		ready = false;
	}
	
	private void ready() {
		if (sprite.looping()) sprite.idle();
		curAction = null;
		damageInterrupt = true;
		waitOrPickup = false;
		ready = true;
		canSelfTrample = true;

		AttackIndicator.updateState();

		//던진 물건은 날아가는 동안 가방에 남아 있고 낭떠러지에 떨어지면 바로 제단으로 돌아가서, 이때 보면 둘이 되지 않는다
		Dungeon.restoreAltarOrb( true );
		
		GameScene.ready();
		if (Dungeon.level instanceof VaultLevel
				&& HP < HT*0.334f
				&& !Statistics.vaultInjureWarned
				&& buff( EscapeCrystal.PulledOut.class ) == null
				&& VDSettings.vaultInjureWarns() < 3){
			VDSettings.vaultInjureWarns(VDSettings.vaultInjureWarns()+1);
			Statistics.vaultInjureWarned = true;
			VanishedDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					String text = Messages.get(EscapeCrystal.class, "injure_warning_1");
					if (!Dungeon.level.locked) {
						text += "\n\n" + Messages.get(EscapeCrystal.class, "injure_warning_2");
					}
					text += "\n\n" + Messages.get(EscapeCrystal.class, "injure_warning_3");
					GameScene.show(new WndOptions(new ImpSprite(),
							Messages.titleCase(Messages.get(Imp.class, "name")),
							text,
							Messages.get(EscapeCrystal.class, "injure_confirm")){

						@Override
						public void onBackPressed() {
							//do nothing, must close via button
						}

						@Override
						protected boolean hasCloseButton() {
							return false;
						}
					});
				}
			});
		}
	}
	
	public void interrupt() {
		if (isAlive() && curAction != null &&
			((curAction instanceof HeroAction.Move && curAction.dst != pos) ||
			(curAction instanceof HeroAction.LvlTransition))) {
			lastAction = curAction;
		}
		curAction = null;
		GameScene.resetKeyHold();
		resting = false;
	}
	
	public void resume() {
		curAction = lastAction;
		lastAction = null;
		damageInterrupt = false;
		next();
	}

	private boolean canSelfTrample = false;
	public boolean canSelfTrample(){
		return canSelfTrample && !rooted && !flying &&
				//standing in high grass
				(Dungeon.level.map[pos] == Terrain.HIGH_GRASS ||
				//standing in furrowed grass and not huntress
				(heroClass != HeroClass.HUNTRESS && Dungeon.level.map[pos] == Terrain.FURROWED_GRASS) ||
				//standing on a plant
				Dungeon.level.plants.get(pos) != null);
	}
	
	private boolean actMove( HeroAction.Move action ) {

		if (getCloser( action.dst )) {
			canSelfTrample = false;
			return true;

		//Hero moves in place if there is grass to trample
		} else if (pos == action.dst && canSelfTrample()){
			canSelfTrample = false;
			Dungeon.level.pressCell(pos);
			spendAndNext( 1 / speed() );
			return false;
		} else {
			ready();
			return false;
		}
	}
	
	private boolean actInteract( HeroAction.Interact action ) {
		
		Char ch = action.ch;

		if (ch.isAlive() && ch.canInteract(this)) {
			
			ready();
			sprite.turnTo( pos, ch.pos );
			return ch.interact(this);
			
		} else {
			
			if ((fieldOfView[ch.pos] || Char.hasProp(ch, Property.OBJECT)) && getCloser( ch.pos )) {

				return true;

			} else {
				ready();
				return false;
			}
			
		}
	}
	
	private boolean actBuy( HeroAction.Buy action ) {
		int dst = action.dst;
		if (pos == dst) {

			ready();
			
			Heap heap = Dungeon.level.heaps.get( dst );
			if (heap != null && heap.type == Type.FOR_SALE && heap.size() == 1) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new WndTradeItem( heap ) );
					}
				});
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	private boolean actAlchemy( HeroAction.Alchemy action ) {
		int dst = action.dst;
		if (Dungeon.level.distance(dst, pos) <= 1) {

			ready();
			
			AlchemistsToolkit.kitEnergy kit = buff(AlchemistsToolkit.kitEnergy.class);
			if (kit != null && kit.isCursed()){
				GLog.w( Messages.get(AlchemistsToolkit.class, "cursed"));
				return false;
			}

			AlchemyScene.clearToolkit();
			VanishedDungeon.switchScene(AlchemyScene.class);
			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	private boolean actRead( HeroAction.Read action ) {
		final int dst = action.dst;
		if (Dungeon.level.distance( dst, pos ) > 1 && getCloser( dst )) {
			return true;
		}
		ready();
		Game.runOnRenderThread( () -> GameScene.show( new WndInfoCell( dst ) ) );
		return false;
	}

	//대기/줍기 동작을 썼는지 추적.
	//아이템 줍기에 실패해도 영웅이 턴을 쓰게 하려는 용도
	public boolean waitOrPickup = false;

	private boolean actPickUp( HeroAction.PickUp action ) {
		int dst = action.dst;
		if (pos == dst) {
			
			Heap heap = Dungeon.level.heaps.get( pos );
			if (heap != null) {
				Item item = heap.peek();
				if (item.doPickUp( this )) {
					heap.pickUp();

					announcePickUp( item );
					
					curAction = null;
				} else {

					if (waitOrPickup) {
						spendAndNextConstant(TIME_TO_REST);
					}

					//allow the hero to move between levels even if they can't collect the item
					if (Dungeon.level.getTransition(pos) != null){
						throwItems();
					} else {
						heap.sprite.drop();
					}

					if (item instanceof Dewdrop
							|| item instanceof TimekeepersHourglass.sandBag
							|| item instanceof DriedRose.Petal
							|| item instanceof Key) {
						//Do Nothing
					} else {
						GLog.newLine();
						GLog.n(Messages.capitalize(Messages.get(this, "you_cant_have", item.name())));
					}

					ready();
				}
			} else {
				ready();
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private void announcePickUp( Item item ) {
		if (item instanceof Dewdrop
				|| (item instanceof DwarfToken && Imp.Quest.mirrorUsed)
				|| item instanceof TimekeepersHourglass.sandBag
				|| item instanceof DriedRose.Petal
				|| item instanceof Key
				|| item instanceof Guidebook
				|| (item instanceof MissileWeapon && !MissileWeapon.UpgradedSetTracker.pickupValid(this, (MissileWeapon) item))) {
			//Do Nothing
		} else if (item instanceof DarkGold) {
			DarkGold existing = belongings.getItem(DarkGold.class);
			if (existing != null){
				if (existing.quantity() >= 40) {
					Item.gained(Messages.get(existing, "you_now_have", existing.quantity()), true );
				} else {
					Item.gained(Messages.get(existing, "you_now_have", existing.quantity()), false );
				}
			}
		} else {

			//TODO make all unique items important? or just POS / SOU?
			boolean important = item.unique && item.isIdentified() &&
					(item instanceof Scroll || item instanceof Potion);
			if (important) {
				Item.gained( Messages.capitalize(Messages.get(this, "you_now_have", item.name())) , true );
			} else {
				Item.gained( Messages.capitalize(Messages.get(this, "you_now_have", item.name())) , false );
			}
		}
	}

	//걸어서 들어선 칸. 자동 줍기를 모두 꺼 두었거나, 그 칸에서 자동으로 주울 것이 없거나 위협받으면 -1
	private int autoPickUpCell = -1;

	private boolean autoPickUp() {
		if (autoPickUpCell != pos
				|| (curAction instanceof HeroAction.PickUp && curAction.dst == pos)
				|| isThreatened()) {
			autoPickUpCell = -1;
			return false;
		}
		Heap heap = Dungeon.level.heaps.get( pos );
		Item item = heap != null && heap.type == Type.HEAP ? autoPickUpItem( heap ) : null;
		if (item == null || !item.doPickUp( this )) {
			autoPickUpCell = -1;
			return false;
		}
		heap.remove( item );
		announcePickUp( item );
		return true;
	}

	private Item autoPickUpItem( Heap heap ) {
		boolean thrown = VDSettings.pickUpThrown();
		boolean gold = VDSettings.pickUpGold();
		Waterskin flask = VDSettings.pickUpDew() ? belongings.getItem( Waterskin.class ) : null;
		for (Item item : heap.items) {
			if (thrown && item instanceof MissileWeapon && ((MissileWeapon) item).thrownByHero) {
				return item;
			}
			if (gold && item instanceof Gold) {
				return item;
			}
			//물통이 가득이면 자동으로는 마시지도 않는다
			if (item instanceof Dewdrop && flask != null && !flask.isFull()) {
				return item;
			}
		}
		return null;
	}

	private boolean actOpenChest( HeroAction.OpenChest action ) {
		int dst = action.dst;
		if (Dungeon.level.adjacent( pos, dst ) || pos == dst) {
			path = null;
			
			Heap heap = Dungeon.level.heaps.get( dst );
			if (heap != null && (heap.type != Type.HEAP && heap.type != Type.FOR_SALE)) {
				
				boolean noKey = false;
				if (heap.type == Type.LOCKED_CHEST){
					noKey = !keysWorkHere() || (Notes.keyCount(new GoldenKey(heap.keyDepth())) < 1 && !GamblerTalents.canForge( this, GamblerTalents.GOLDEN_KEY ));
				} else if (heap.type == Type.CRYSTAL_CHEST){
					noKey = !keysWorkHere() || (Notes.keyCount(new CrystalKey(heap.keyDepth())) < 1 && !GamblerTalents.canForge( this, GamblerTalents.CRYSTAL_KEY ));
				}

				if (noKey){

						GLog.w( Messages.get(this, "locked_chest") );
						ready();
						return false;

				}
				
				switch (heap.type) {
				case TOMB:
					Sample.INSTANCE.play( Assets.Sounds.TOMB );
					PixelScene.shake( 1, 0.5f );
					break;
				case SKELETON:
				case REMAINS:
					break;
				default:
					Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
				}
				
				sprite.operate( dst );
				
			} else {
				ready();
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actUnlock( HeroAction.Unlock action ) {
		int doorCell = action.dst;
		if (Dungeon.level.adjacent( pos, doorCell )) {
			path = null;
			
			boolean hasKey = false;
			int door = Dungeon.level.map[doorCell];
			
			if (!keysWorkHere() || Dungeon.level.bossLocked( doorCell )) {

				hasKey = false;

			} else if (door == Terrain.LOCKED_DOOR
					&& (Notes.keyCount(new IronKey(Dungeon.depth)) > 0 || GamblerTalents.canForge( this, GamblerTalents.IRON_KEY ))) {
				
				hasKey = true;

			} else if (door == Terrain.HERO_LKD_DR){

				SkeletonKey heldKey = belongings.getItem(SkeletonKey.class);
				if (heldKey != null && (!heldKey.cursed || heldKey.curseNullified())){
					GLog.i(Messages.get(SkeletonKey.class, "locked_with_key"));
					ready();
					return false;
				} else {
					hasKey = true;
				}
				
			} else if (door == Terrain.CRYSTAL_DOOR
					&& (Notes.keyCount(new CrystalKey(Dungeon.depth)) > 0 || GamblerTalents.canForge( this, GamblerTalents.CRYSTAL_KEY ))) {

				hasKey = true;

			} else if (door == Terrain.LOCKED_EXIT
					&& Notes.keyCount(new WornKey(Dungeon.depth)) > 0) {

				hasKey = true;
				
			}
			
			if (hasKey) {
				
				sprite.operate( doorCell );
				
				Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
				
			} else {
				GLog.w( Dungeon.level.bossLocked( doorCell ) ? Dungeon.level.bossDoorDesc() : Messages.get(this, "locked_door") );
				ready();
			}

			return false;

		} else if (getCloser( doorCell )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	private boolean actMine(HeroAction.Mine action){
		if (Dungeon.level.adjacent(pos, action.dst)){
			path = null;
			if (Dungeon.level.isUnlitLantern(action.dst)){
				sprite.attack(action.dst, new Callback() {
					@Override
					public void call() {
						Dungeon.level.lightLantern(action.dst);
						spendAndNext(TICK);
						ready();
					}
				});
				return false;
			}
			if ((Dungeon.level.map[action.dst] == Terrain.WALL
					|| Dungeon.level.map[action.dst] == Terrain.WALL_DECO
					|| Dungeon.level.map[action.dst] == Terrain.MINE_CRYSTAL
					|| Dungeon.level.map[action.dst] == Terrain.MINE_BOULDER)
				&& Dungeon.level.insideMap(action.dst)){
				if (!Dungeon.level.rockGivesWay()){
					GLog.w(Messages.get(this, "rock_holds"));
					ready();
					return false;
				}
				sprite.attack(action.dst, new Callback() {
					@Override
					public void call() {

						int minedTerrain = Dungeon.level.map[action.dst];
						boolean crystalAdjacent = false;
						for (int i : PathFinder.NEIGHBOURS8) {
							if (Dungeon.level.map[action.dst + i] == Terrain.MINE_CRYSTAL){
								crystalAdjacent = true;
								break;
							}
						}

						if (Dungeon.level.map[action.dst] == Terrain.WALL_DECO){
							if (Dungeon.level.veinsYieldOre()) {
								DarkGold gold = Blacksmith.Quest.newOre();
								if (gold.doPickUp( Dungeon.hero )) {
									DarkGold existing = Dungeon.hero.belongings.getItem(DarkGold.class);
									if (existing != null && existing.quantity()%5 == 0){
										if (existing.quantity() >= 40) {
											Item.gained(Messages.get(existing, "you_now_have", existing.quantity()), true );
										} else {
											Item.gained(Messages.get(existing, "you_now_have", existing.quantity()), false );
										}
									}
									spend(-Actor.TICK); //picking up the gold doesn't spend a turn here
								} else {
									Dungeon.level.drop( gold, pos ).sprite.drop();
								}
							}
							PixelScene.shake(0.5f, 0.5f);
							CellEmitter.center( action.dst ).burst( Speck.factory( Speck.STAR ), 7 );
							Sample.INSTANCE.play( Assets.Sounds.EVOKE );
							Level.set( action.dst, Terrain.EMPTY_DECO );

							//mining gold doesn't break crystals
							crystalAdjacent = false;

						//4 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.WALL){
							buff(Hunger.class).affectHunger(-3);
							PixelScene.shake(0.5f, 0.5f);
							CellEmitter.get( action.dst ).burst( Speck.factory( Speck.ROCK ), 2 );
							Sample.INSTANCE.play( Assets.Sounds.MINE );
							Level.set( action.dst, Terrain.EMPTY_DECO );

						//1 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.MINE_CRYSTAL){
							Splash.at(action.dst, 0xFFFFFF, 5);
							Sample.INSTANCE.play( Assets.Sounds.SHATTER );
							Level.set( action.dst, Terrain.EMPTY );

						//1 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.MINE_BOULDER){
							Splash.at(action.dst, 0x555555, 5);
							Sample.INSTANCE.play( Assets.Sounds.MINE, 0.6f );
							Level.set( action.dst, Terrain.EMPTY_DECO );
						}

						Pangaion.onMined( action.dst, minedTerrain );

						for (int i : PathFinder.NEIGHBOURS9) {
							Dungeon.level.discoverable[action.dst + i] = true;
						}
						for (int i : PathFinder.NEIGHBOURS9) {
							GameScene.updateMap( action.dst+i );
						}

						if (crystalAdjacent){
							sprite.parent.add(new Delayer(0.2f){
								@Override
								protected void onComplete() {
									boolean broke = false;
									for (int i : PathFinder.NEIGHBOURS8) {
										if (Dungeon.level.map[action.dst+i] == Terrain.MINE_CRYSTAL){
											Splash.at(action.dst+i, 0xFFFFFF, 5);
											Level.set( action.dst+i, Terrain.EMPTY );
											broke = true;
										}
									}
									if (broke){
										Sample.INSTANCE.play( Assets.Sounds.SHATTER );
									}

									for (int i : PathFinder.NEIGHBOURS9) {
										GameScene.updateMap( action.dst+i );
									}
									spendAndNext(TICK);
									ready();
								}
							});
						} else {
							spendAndNext(TICK);
							ready();
						}

						Dungeon.observe();
					}
				});
			} else {
				ready();
			}
			return false;
		} else if (getCloser( action.dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actTransition(HeroAction.LvlTransition action ) {
		int stairs = action.dst;
		LevelTransition transition = Dungeon.level.getTransition(stairs);
		//출입구 구역 안의 벽 칸(계단 그림이 걸친 윗칸 등)을 누르면 그 출입구의 계단 칸으로 간다
		if (transition != null && !Dungeon.level.passable[stairs] && !Dungeon.level.avoid[stairs]) {
			stairs = transition.cell();
		}

		if (rooted) {
			PixelScene.shake(1, 1f);
			ready();
			return false;

		} else if (!Dungeon.level.locked && transition != null && transition.inside(pos)) {

			if (Dungeon.level.activateTransition(this, transition)){
				curAction = null;
			} else {
				ready();
			}

			return false;

		} else if (Dungeon.level.locked && transition != null && transition.inside(pos)) {

			GLog.w( Messages.get( Level.class, "locked_stairs" ) );
			ready();
			return false;

		} else {
			//계단 위 갑옷 조각은 밟는 걸음에 걷어차므로, 그 걸음에서 멈추고 계단은 다시 눌러야 탄다
			boolean kicks = EmptyArmor.Pieces.at( stairs ) || ArmorCaptain.Pieces.at( stairs );
			if (getCloser( stairs )) {
				if (kicks && pos == stairs) curAction = null;
				return true;
			}
			ready();
			return false;
		}
	}
	
	private boolean actAttack( HeroAction.Attack action ) {

		attackTarget = action.target;

		if (isCharmedBy(attackTarget)){
			GLog.w( Messages.get(Charm.class, "cant_attack"));
			ready();
			return false;
		}

		if (attackTarget.isAlive() && canAttack(attackTarget) && attackTarget.invisible == 0) {

			if (heroClass != HeroClass.DUELIST
					&& hasTalent(Talent.AGGRESSIVE_BARRIER)
					&& buff(Talent.AggressiveBarrierCooldown.class) == null
					&& (HP / (float)HT) <= 0.5f){
				int shieldAmt = 1 + 2*pointsInTalent(Talent.AGGRESSIVE_BARRIER);
				Buff.affect(this, Barrier.class).setShield(shieldAmt);
				sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldAmt), FloatingText.SHIELDING);
				Buff.affect(this, Talent.AggressiveBarrierCooldown.class, 50f);

			}
			//attack target cleared on onAttackComplete
			sprite.attack( attackTarget.pos );

			return false;

		} else {

			if (fieldOfView[attackTarget.pos] && getCloser( attackTarget.pos )) {

				attackTarget = null;
				return true;

			} else {
				ready();
				attackTarget = null;
				return false;
			}

		}
	}

	public Char attackTarget(){
		return attackTarget;
	}
	
	public void rest( boolean fullRest ) {
		spendAndNextConstant( TIME_TO_REST );
		if (hasTalent(Talent.HOLD_FAST)){
			Buff.affect(this, HoldFast.class).pos = pos;
		}
		if (hasTalent(Talent.PATIENT_STRIKE)){
			Buff.affect(Dungeon.hero, Talent.PatientStrikeTracker.class).pos = Dungeon.hero.pos;
		}
		if (hasTalent(Talent.OMINOUS_AURA) && EvilSword.equippedCursedItems(this, true) > 0){
			int rank = pointsInTalent(Talent.OMINOUS_AURA);
			int cap = rank >= 2 ? 6 : 3;
			Barrier b = Buff.affect(this, Barrier.class);
			b.setShield(Math.min(b.shielding() + rank, cap));
		}
		if (!fullRest) {
			if (sprite != null) {
				sprite.showStatus(CharSprite.DEFAULT, Messages.get(this, "wait"));
			}
		}
		resting = fullRest;
	}
	
	@Override
	public int attackProc( final Char enemy, int damage ) {
		if (enemy instanceof TotemWall || enemy instanceof FateThread) return damage;

		damage = super.attackProc( enemy, damage );

		KindOfWeapon wep;
		if (RingOfForce.fightingUnarmed(this) && !RingOfForce.unarmedGetsWeaponEnchantment(this)){
			wep = null;
		} else {
			wep = belongings.attackingWeapon();
		}

		damage = Talent.onAttackProc( this, enemy, damage );

		if (wep != null) {
			damage = wep.proc( this, enemy, damage );
		} else {
			boolean wasEnemy = enemy.alignment == Alignment.ENEMY;
			if (buff(BodyForm.BodyFormBuff.class) != null
					&& buff(BodyForm.BodyFormBuff.class).enchant() != null){
				damage = buff(BodyForm.BodyFormBuff.class).enchant().proc(new WornShortsword(), this, enemy, damage);
			}
			if (!wasEnemy || enemy.alignment == Alignment.ENEMY) {
				if (buff(HolyWeapon.HolyWepBuff.class) != null) {
					int dmg = subClass == HeroSubClass.PALADIN ? 6 : 2;
					enemy.damage(Math.round(dmg * Weapon.Enchantment.genericProcChanceMultiplier(this)), HolyWeapon.INSTANCE);
				}
				if (buff(Smite.SmiteTracker.class) != null) {
					enemy.damage(Smite.bonusDmg(this, enemy), Smite.INSTANCE);
				}
			}
		}
		
		switch (subClass) {
		case SNIPER:
			if (wep instanceof MissileWeapon && !(wep instanceof SpiritBow.SpiritArrow) && enemy != this) {
				Actor.add(new Actor() {
					
					{
						actPriority = VFX_PRIO;
					}
					
					@Override
					protected boolean act() {
						if (enemy.isAlive()) {
							if (hasTalent(Talent.SHARED_UPGRADES)){
								int levelBonus = Math.min( 2*pointsInTalent(Talent.SHARED_UPGRADES), wep.buffedLvl() );
								// bonus dmg is 16.67% x weapon level, max of 2/4/6
								float bonusDmg = levelBonus/6f;
								Buff.prolong(Hero.this, SnipersMark.class, SnipersMark.DURATION + levelBonus).set(enemy.id(), bonusDmg);
							} else {
								Buff.prolong(Hero.this, SnipersMark.class, SnipersMark.DURATION).set(enemy.id(), 0);
							}
						}
						Actor.remove(this);
						return true;
					}
				});
			}
			break;
		default:
		}
		
		return damage;
	}
	
	@Override
	public int defenseProc( Char enemy, int damage ) {
		
		if (damage > 0 && subClass == HeroSubClass.BERSERKER){
			Berserk berserk = Buff.affect(this, Berserk.class);
			berserk.damage(damage);
		}
		
		if (belongings.armor() != null) {
			damage = belongings.armor().proc( enemy, this, damage );
		} else {
			if (buff(BodyForm.BodyFormBuff.class) != null
				&& buff(BodyForm.BodyFormBuff.class).glyph() != null){
				damage = buff(BodyForm.BodyFormBuff.class).glyph().proc(new ClothArmor(), enemy, this, damage);
			}
			if (buff(HolyWard.HolyArmBuff.class) != null){
				int blocking = subClass == HeroSubClass.PALADIN ? 3 : 1;
				damage -= Math.round(blocking * Armor.Glyph.genericProcChanceMultiplier(enemy));
			}
		}

		WandOfLivingEarth.RockArmor rockArmor = buff(WandOfLivingEarth.RockArmor.class);
		if (rockArmor != null) {
			damage = rockArmor.absorb(damage);
		}
		
		return super.defenseProc( enemy, damage );
	}

	@Override
	public int glyphLevel(Class<? extends Armor.Glyph> cls) {
		if (belongings.armor() != null && belongings.armor().hasGlyph(cls, this)){
			return Math.max(super.glyphLevel(cls), belongings.armor.buffedLvl());
		} else if (buff(BodyForm.BodyFormBuff.class) != null
				&& buff(BodyForm.BodyFormBuff.class).glyph() != null
				&& buff(BodyForm.BodyFormBuff.class).glyph().getClass() == cls){
			return belongings.armor() != null ? belongings.armor.buffedLvl() : 0;
		} else {
			return super.glyphLevel(cls);
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (TestMode.invincible() || frozenInTime() || buff( EscapeCrystal.PulledOut.class ) != null) {
			return;
		}

		//regular damage interrupt, triggers on any damage except specific mild DOT effects
		// unless the player recently hit 'continue moving', in which case this is ignored
		if (!(src instanceof Hunger || src instanceof Viscosity.DeferedDamage) && damageInterrupt) {
			interrupt();
		}

		if (this.buff(Drowsy.class) != null){
			Buff.detach(this, Drowsy.class);
			GLog.w( Messages.get(this, "pain_resist") );
		}

		//temporarily assign to a float to avoid rounding a bunch
		float damage = dmg;

		Endure.EndureTracker endure = buff(Endure.EndureTracker.class);
		if (!(src instanceof Char)){
			//reduce damage here if it isn't coming from a character (if it is we already reduced it)
			if (endure != null){
				damage = endure.adjustDamageTaken(dmg);
			}
			//the same also applies to challenge scroll damage reduction
			if (buff(ScrollOfChallenge.ChallengeArena.class) != null){
				damage *= 0.67f;
			}
			//and to monk meditate damage reduction
			if (buff(MonkEnergy.MonkAbility.Meditate.MeditateResistance.class) != null){
				damage *= 0.2f;
			}
		}

		if (buff(Talent.WarriorFoodImmunity.class) != null){
			if (pointsInTalent(Talent.IRON_STOMACH) == 1)       damage /= 4f;
			else if (pointsInTalent(Talent.IRON_STOMACH) == 2)  damage = 0;
		}

		if (hasTalent(Talent.KARMA_TRANSFER)){
			float pct;
			switch (pointsInTalent(Talent.KARMA_TRANSFER)){
				case 2:
					pct = 0.15f;
					break;
				case 3: case 4:
					pct = 0.1f;
					break;
				default:
					pct = 0.2f;
					break;
			}
			damage *= 1f + pct;
		}

		//굶주림 피해는 원작처럼 직업 특성의 피해 감소, 피해 상한, 생존 효과를 거치지 않는다
		if (!(src instanceof Hunger)){
			damage *= GravekeeperTalents.incomingMultiplier( this );
		}

		dmg = Math.round(damage);

		//we ceil this one to avoid letting the player easily take 0 dmg from tenacity early
		dmg = (int)Math.ceil(dmg * RingOfTenacity.damageMultiplier( this ));

		if (!(src instanceof Hunger)){
			dmg = WarriorTalents.capDamage( this, dmg );
		}

		//불사조의 깃털은 영웅을 살리는 것 중 치명타에 가장 먼저 반응
		if (dmg >= HP + (src instanceof Hunger ? 0 : shielding()) && SecondHeart.revive(this)) {
			GamblerTalents.onFallen(this);
			return;
		}

		//치명타는 앙크 같은 걸 쓰기 전에 체력 1이 남도록 깎임
		int survivingDmg = WarriorTalents.lastBulwarkDamage( this, dmg, src );
		boolean lastBulwark = survivingDmg != dmg;
		dmg = survivingDmg;

		if (!(src instanceof Hunger)){
			dmg = GravekeeperTalents.tieToLife( this, dmg );
			dmg = GamblerTalents.byAHair( this, dmg, src );
			dmg = GamblerTalents.narrowEscape( this, dmg );
			dmg = GamblerTalents.insurance( this, dmg );
		}

		int preHP = HP + shielding();
		if (src instanceof Hunger) preHP -= shielding();
		int hpBefore = HP;
		super.damage( dmg, src );
		GravekeeperTalents.restoreAfterTie( this );
		GamblerTalents.onHealthLost( this, hpBefore );
		if (buff( EscapeCrystal.PulledOut.class ) != null) return;
		if (lastBulwark && isAlive()){
			WarriorTalents.onLastBulwark( this );
		}
		int postHP = HP + shielding();
		if (src instanceof Hunger) postHP -= shielding();
		int effectiveDamage = preHP - postHP;

		if (effectiveDamage <= 0) return;

		GravekeeperTalents.onHurt(this, src);

		if (hasTalent(Talent.MALICE_DISCHARGE)
				&& isAlive()
				&& (HP / (float)HT) <= 0.2f
				&& EvilSword.equippedCursedItems(this, true) > 0
				&& buff(Talent.MaliceDischargeCooldown.class) == null){
			int radius = pointsInTalent(Talent.MALICE_DISCHARGE) == 1 ? 1 : 2;
			float fearDuration = pointsInTalent(Talent.MALICE_DISCHARGE) == 1 ? 3f : 5f;
			new Flare(5, 32).color(0xFF0000, true).show(sprite, 2f);
			for (Char ch : Actor.chars()){
				if (ch.alignment == Alignment.ENEMY && Dungeon.level.distance(pos, ch.pos) <= radius){
					Buff.affect(ch, Terror.class, fearDuration).object = id();
				}
			}
			Buff.affect(this, Talent.MaliceDischargeCooldown.class, Talent.MaliceDischargeCooldown.COOLDOWN);
		}

		if (hasTalent(Talent.CHAIN_OF_CONDEMNATION)){
			Talent.ChainOfCondemnationTracker chain = buff(Talent.ChainOfCondemnationTracker.class);
			if (chain != null){
				Actor chained = Actor.findById(chain.object);
				if (chained instanceof Char && ((Char) chained).isAlive()){
					float pct = Talent.chainOfCondemnationShare(pointsInTalent(Talent.CHAIN_OF_CONDEMNATION));
					((Char) chained).damage(Math.round(effectiveDamage * pct), new Talent.ChainOfCondemnationDamage());
				}
			}
		}

		if (hasTalent(Talent.GRUDGE_SMOKESCREEN)
				&& isAlive()
				&& buff(Talent.GrudgeSmokescreenCooldown.class) == null){
			int rank = pointsInTalent(Talent.GRUDGE_SMOKESCREEN);
			float threshold = rank == 4 ? 0.15f : 0.10f;
			if ((HP / (float)HT) <= threshold){
				float invisDuration = rank <= 2 ? 3f : (rank == 3 ? 5f : 7f);
				float cooldown = rank == 1 ? 200f : (rank == 4 ? 150f : 175f);
				Buff.affect(this, Invisibility.class, invisDuration);
				Buff.affect(this, Talent.GrudgeSmokescreenCooldown.class, cooldown);
			}
		}

		if (buff(Challenge.DuelParticipant.class) != null){
			buff(Challenge.DuelParticipant.class).addDamage(effectiveDamage);
		}

		warnOfLostHealth( effectiveDamage, preHP, postHP );
	}

	private boolean frozenInTime() {
		return buff(TimekeepersHourglass.timeStasis.class) != null || buff(TimeStasis.class) != null;
	}

	//내기에 걸었다가 잃는 체력. 건 만큼 그대로 잃는다:
	//방어막도, 피해를 줄이거나 늘리는 것도, 죽을 피해에서 버티게 하는 것도 거치지 않고 무적만이 막는다
	public int loseStakedHealth( int amount, Object cause ) {
		if (!isAlive() || amount <= 0 || TestMode.invincible() || frozenInTime()) {
			return 0;
		}
		if (isInvulnerable( cause.getClass() )) {
			sprite.showStatus( CharSprite.POSITIVE, Messages.get( Char.class, "invulnerable" ) );
			return 0;
		}
		if (damageInterrupt) interrupt();

		int before = HP;
		HP = Math.max( 0, HP - amount );
		int lost = before - HP;
		sprite.showStatusWithIcon( CharSprite.NEGATIVE, Integer.toString( lost ), FloatingText.PHYS_DMG );
		GamblerTalents.onHealthLost( this, before );

		warnOfLostHealth( lost, before, HP );
		if (!isAlive()) die( cause );
		return lost;
	}

	private void warnOfLostHealth( int effectiveDamage, int preHP, int postHP ) {
		//flash red when hit for serious damage.
		float percentDMG = effectiveDamage / (float)preHP; //percent of current HP that was taken
		float percentHP = 1 - ((HT - postHP) / (float)HT); //percent health after damage was taken
		// The flash intensity increases primarily based on damage taken and secondarily on missing HP.
		float flashIntensity = 0.25f * (percentDMG * percentDMG) / percentHP;
		//if the intensity is very low don't flash at all
		if (flashIntensity >= 0.05f){
			flashIntensity = Math.min(1/3f, flashIntensity); //cap intensity at 1/3
			GameScene.flash( (int)(0xFF*flashIntensity) << 16 );
			if (isAlive()) {
				if (flashIntensity >= 1/6f) {
					Sample.INSTANCE.play(Assets.Sounds.HEALTH_CRITICAL, 1/3f + flashIntensity * 2f);
				} else {
					Sample.INSTANCE.play(Assets.Sounds.HEALTH_WARN, 1/3f + flashIntensity * 4f);
				}
				//hero gets interrupted on taking serious damage, regardless of any other factor
				interrupt();
				damageInterrupt = true;
			}
		}
	}
	
	public void checkVisibleMobs() {
		ArrayList<Mob> visible = new ArrayList<>();

		boolean newMob = false;

		Mob target = null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (fieldOfView[ m.pos ] && m.landmark() != null){
				Notes.add(m.landmark());
			}

			if (fieldOfView[ m.pos ] && m.alignment == Alignment.ENEMY && !Smog.hides( m ) && !m.stealthedFromHero()) {
				visible.add(m);
				if (!visibleEnemies.contains( m ) && m.interruptsHero()) {
					newMob = true;
				}

				//only do a simple check for mind visioned enemies, better performance
				if ((!mindVisionEnemies.contains(m) && QuickSlotButton.autoAim(m) != -1)
						|| (mindVisionEnemies.contains(m) && new Ballistica( pos, m.pos, Ballistica.PROJECTILE ).collisionPos == m.pos)) {
					if (target == null) {
						target = m;
					} else if (distance(target) > distance(m)) {
						target = m;
					}
					if (m instanceof Snake && Dungeon.level.distance(m.pos, pos) <= 4
							&& !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_EXAMINING)){
						GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_EXAMINING);
						//we set to read here to prevent this message popping up a bunch
						Document.ADVENTURERS_GUIDE.readPage(Document.GUIDE_EXAMINING);
					}
				}
			}
		}

		Char lastTarget = QuickSlotButton.lastTarget;
		if (target != null && (lastTarget == null ||
							!lastTarget.isAlive() || !lastTarget.isActive() ||
							lastTarget.alignment == Alignment.ALLY ||
							!fieldOfView[lastTarget.pos])){
			QuickSlotButton.target(target);
		}
		
		if (newMob) {
			if (resting){
				Dungeon.observe();
			}
			interrupt();
		}

		visibleEnemies = visible;

		//we also scan for blob landmarks here
		for (Blob b : Dungeon.level.blobs.values().toArray(new Blob[0])){
			if (b.volume > 0 && b.landmark() != null && !Notes.contains(b.landmark())){
				int cell;
				boolean found = false;
				//if a single cell within the blob is visible, we add the landmark
				for (int i=b.area.top; i < b.area.bottom; i++) {
					for (int j = b.area.left; j < b.area.right; j++) {
						cell = j + i* Dungeon.level.width();
						if (fieldOfView[cell] && b.cur[cell] > 0) {
							Notes.add( b.landmark() );
							found = true;
							break;
						}
					}
					if (found) break;
				}

				//Clear blobs that only exist for landmarks.
				// Might want to make this a properly if it's used more
				if (found && b instanceof WeakFloorRoom.WellID){
					b.fullyClear();
				}
			}
		}
	}
	
	public int visibleEnemies() {
		return visibleEnemies.size();
	}
	
	private static final Class<?>[] THREAT_BUFFS = {
			Burning.class, Poison.class, Bleeding.class, Ooze.class, Corrosion.class
	};

	private static final Class<?>[] THREAT_BLOBS = {
			Fire.class, Inferno.class, Blizzard.class, Freezing.class, Electricity.class, StormCloud.class,
			ToxicGas.class, CorrosiveGas.class, ParalyticGas.class, ConfusionGas.class, StenchGas.class, SlowGas.class
	};

	//영웅이 알아서 하는 일(자동 줍기)을 멈출 상황: 보이는 적, 지속 피해 상태, 해로운 가스나 불 위
	public boolean isThreatened() {
		if (!visibleEnemies.isEmpty()) return true;
		for (Buff b : buffs()) {
			for (Class<?> c : THREAT_BUFFS) {
				if (c.isInstance( b )) return true;
			}
		}
		for (Blob blob : Dungeon.level.blobs.values()) {
			if (blob.volume <= 0 || blob.cur[pos] <= 0) continue;
			for (Class<?> c : THREAT_BLOBS) {
				if (c.isInstance( blob )) return true;
			}
		}
		return false;
	}

	public Mob visibleEnemy( int index ) {
		return visibleEnemies.get(index % visibleEnemies.size());
	}

	public ArrayList<Mob> getVisibleEnemies(){
		return new ArrayList<>(visibleEnemies);
	}
	
	private boolean walkingToVisibleTrapInFog = false;
	
	private boolean getCloser( final int target ) {

		if (target == pos)
			return false;

		if (rooted) {
			PixelScene.shake( 1, 1f );
			return false;
		}
		
		int step = -1;
		
		if (Dungeon.level.adjacent( pos, target )) {

			path = null;

			Char occupant = Actor.findChar( target );
			if (occupant == null || occupant.stealthedFromHero()) {
				if (Dungeon.level.passable[target] || Dungeon.level.avoid[target]) {
					step = target;
				}
				if (walkingToVisibleTrapInFog
						&& Dungeon.level.groundTrap(target) != null
						&& Dungeon.level.groundTrap(target).visible
						&& Dungeon.level.groundTrap(target).active){
					return false;
				}
			}
			
		} else {

			boolean newPath = false;
			if (path == null || path.isEmpty() || !Dungeon.level.adjacent(pos, path.getFirst()))
				newPath = true;
			else if (path.getLast() != target)
				newPath = true;
			else {
				if (!Dungeon.level.passable[path.get(0)] || Actor.findChar(path.get(0)) != null) {
					newPath = true;
				}
			}

			if (newPath) {

				int len = Dungeon.level.length();
				boolean[] p = Dungeon.level.passable;
				boolean[] v = Dungeon.level.visited;
				boolean[] m = Dungeon.level.mapped;
				boolean[] passable = new boolean[len];
				for (int i = 0; i < len; i++) {
					passable[i] = p[i] && (v[i] || m[i]);
				}

				PathFinder.Path newpath = Dungeon.findPath(this, target, passable, fieldOfView, true);
				if (newpath != null && path != null && newpath.size() > 2*path.size()){
					path = null;
				} else {
					path = newpath;
				}
			}

			if (path == null) return false;
			step = path.removeFirst();

		}

		if (step != -1) {
			Char hidden = Actor.findChar( step );
			if (hidden != null && hidden.stealthedFromHero()) {
				path = null;
				spend( 1 / speed() );
				hidden.onHeroBump( this );
				return true;
			}
		}

		if (step != -1 && GamblerTalents.omen( this, step )) {
			path = null;
			return false;
		}

		if (step != -1) {

			float delay = 1;

			if (buff(GreaterHaste.class) != null){
				delay = 0;
			}

			boolean freeStep = ElixirOfAgility.Agility.hasFreeStep(this);
			if (freeStep){
				delay = 0;
			}

			if (Dungeon.level.pit[step] && !Dungeon.level.solid[step]
					&& (!flying || buff(Levitation.class) != null && buff(Levitation.class).detachesWithinDelay(delay / speed()))){
				if (!Chasm.jumpConfirmed){
					Chasm.heroJump(this);
					interrupt();
				} else {
					flying = false;
					remove(buff(Levitation.class)); //directly remove to prevent cell pressing
					Chasm.heroFall(target);
				}
				canSelfTrample = false;
				return false;
			}

			if (buff(GreaterHaste.class) != null){
				buff(GreaterHaste.class).spendMove();
			}

			if (freeStep){
				ElixirOfAgility.Agility.spendFreeStep(this);
			}

			if (subClass == HeroSubClass.FREERUNNER){
				Buff.affect(this, Momentum.class).gainStack();
			}
			
			sprite.move(pos, step);
			move(step);
			autoPickUpCell = VDSettings.pickUpThrown() || VDSettings.pickUpDew() || VDSettings.pickUpGold() ? step : -1;

			spend( delay / speed() );
			
			search(false);

			return true;

		} else {

			return false;
			
		}

	}
	
	public boolean handle( int cell ) {
		
		if (cell == -1 || Dungeon.level.ignoresTap( cell )) {
			return false;
		}

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
			Dungeon.level.updateFieldOfView( this, fieldOfView );
		}

		if (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell]
				&& Dungeon.level.groundTrap(cell) != null
				&& Dungeon.level.groundTrap(cell).visible
				&& Dungeon.level.groundTrap(cell).active) {
			walkingToVisibleTrapInFog = true;
		} else {
			walkingToVisibleTrapInFog = false;
		}
		
		//새로 탭하면 새 목적지임. 마지막 행동에서 남은 경로(방금 쓰러뜨린 대상까지의 경로 등)를
		//기준으로 재면 먼 대상이 우회로로 보여 거절당하므로 섞으면 안 됨
		path = null;

		if (cell == pos && (Moirai.cutUnderfoot( this ) || GravekeeperTalents.gatherUnderfoot( this ))) {
			return false;
		}

		Char ch = Actor.findChar( cell );
		Heap heap = Dungeon.level.heaps.get( cell );

		if (Dungeon.level.map[cell] == Terrain.ALCHEMY && cell != pos) {
			
			curAction = new HeroAction.Alchemy( cell );

		} else if (Dungeon.level.readsOnTap( cell ) && (Dungeon.level.visited[cell] || Dungeon.level.mapped[cell])) {

			curAction = new HeroAction.Read( cell );

		} else if (fieldOfView[cell] && ch instanceof Mob && !ch.stealthedFromHero()) {

			if (((Mob) ch).heroShouldInteract()) {
				curAction = new HeroAction.Interact( ch );
			} else {
				curAction = new HeroAction.Attack( ch );
			}
		} else if (Dungeon.level.isUnlitLantern(cell)
				|| (Dungeon.level.allowsMining() &&
					belongings.getItem(Pickaxe.class) != null &&
				(Dungeon.level.map[cell] == Terrain.WALL
						|| Dungeon.level.map[cell] == Terrain.WALL_DECO
						|| Dungeon.level.map[cell] == Terrain.MINE_CRYSTAL
						|| Dungeon.level.map[cell] == Terrain.MINE_BOULDER))){

			curAction = new HeroAction.Mine( cell );

		} else if (heap != null
				&& !GravekeeperTalents.corpseFirst(this, cell)
				&& (visibleEnemies.size() == 0 || cell == pos ||
				//...but only for standard heaps. Chests and similar open as normal.
				(heap.type != Type.HEAP && heap.type != Type.FOR_SALE))) {

			switch (heap.type) {
			case HEAP:
				curAction = new HeroAction.PickUp( cell );
				break;
			case FOR_SALE:
				curAction = heap.size() == 1 && heap.peek().value() > 0 ?
					new HeroAction.Buy( cell ) :
					new HeroAction.PickUp( cell );
				break;
			default:
				curAction = new HeroAction.OpenChest( cell );
			}
			
		} else if (Dungeon.level.map[cell] == Terrain.LOCKED_DOOR
				|| Dungeon.level.map[cell] == Terrain.HERO_LKD_DR
				|| Dungeon.level.map[cell] == Terrain.CRYSTAL_DOOR
				|| Dungeon.level.map[cell] == Terrain.LOCKED_EXIT) {
			
			curAction = new HeroAction.Unlock( cell );
			
		} else if (Dungeon.level.getTransition(cell) != null
				//moving to a transition doesn't automatically trigger it when enemies are near
				//잠긴 층은 계단에 닿아도 옮겨 가지 않고 막혔다고 알리기만 하므로(actTransition) 적이 보여도 계단 행동으로 둔다
				&& (visibleEnemies.size() == 0 || cell == pos || Dungeon.level.locked)
				&& !GravekeeperTalents.corpseFirst(this, cell)
				&& !Dungeon.level.plants.containsKey(cell)
				&& Dungeon.level.takenByTap( Dungeon.level.getTransition(cell) ) ) {

			curAction = new HeroAction.LvlTransition( cell );
			
		}  else {
			
			curAction = new HeroAction.Move( cell );
			lastAction = null;
			
		}

		return true;
	}
	
	public void earnExp( int exp, Class source ) {
		earnExp( exp, source, false );
	}

	public void earnExp( int exp, Class source, boolean pastCap ) {

		exp = DebtLedger.Debt.repayExp(this, exp);
		this.exp += exp;
		float percent = exp/(float)maxExp();

		EtherealChains.chainsRecharge chains = buff(EtherealChains.chainsRecharge.class);
		if (chains != null) chains.gainExp(percent);

		HornOfPlenty.hornRecharge horn = buff(HornOfPlenty.hornRecharge.class);
		if (horn != null) horn.gainCharge(percent);
		
		AlchemistsToolkit.kitEnergy kit = buff(AlchemistsToolkit.kitEnergy.class);
		if (kit != null) kit.gainCharge(percent);

		MasterThievesArmband.Thievery armband = buff(MasterThievesArmband.Thievery.class);
		if (armband != null) armband.gainCharge(percent);

		Berserk berserk = buff(Berserk.class);
		if (berserk != null) berserk.recover(percent);
		
		if (source != PotionOfExperience.class) {
			for (Item i : belongings) {
				i.onHeroGainExp(percent, this);
			}
			if (buff(Talent.RejuvenatingStepsFurrow.class) != null){
				buff(Talent.RejuvenatingStepsFurrow.class).countDown(percent*200f);
				if (buff(Talent.RejuvenatingStepsFurrow.class).count() <= 0){
					buff(Talent.RejuvenatingStepsFurrow.class).detach();
				}
			}
			if (buff(ElementalStrike.ElementalStrikeFurrowCounter.class) != null){
				buff(ElementalStrike.ElementalStrikeFurrowCounter.class).countDown(percent*20f);
				if (buff(ElementalStrike.ElementalStrikeFurrowCounter.class).count() <= 0){
					buff(ElementalStrike.ElementalStrikeFurrowCounter.class).detach();
				}
			}
			if (buff(HallowedGround.HallowedFurrowTracker.class) != null){
				buff(HallowedGround.HallowedFurrowTracker.class).countDown(percent*100f);
				if (buff(HallowedGround.HallowedFurrowTracker.class).count() <= 0){
					buff(HallowedGround.HallowedFurrowTracker.class).detach();
				}
			}
		}
		
		boolean levelUp = false;
		while (this.exp >= maxExp()) {
			this.exp -= maxExp();

			if (buff(Talent.WandPreservationCounter.class) != null
				&& pointsInTalent(Talent.WAND_PRESERVATION) == 2){
				buff(Talent.WandPreservationCounter.class).detach();
			}

			if (lvl < MAX_LEVEL || pastCap) {
				lvl++;
				levelUp = true;

				updateHT( true );
				attackSkill++;
				defenseSkill++;

			} else {
				Buff.prolong(this, Bless.class, Bless.DURATION);
				this.exp = 0;

				GLog.newLine();
				GLog.p( Messages.get(this, "level_cap"));
				Sample.INSTANCE.play( Assets.Sounds.LEVELUP );
			}
			
		}
		
		if (levelUp) {
			
			if (sprite != null) {
				GLog.newLine();
				GLog.p( Messages.get(this, "new_level") );
				sprite.showStatus( CharSprite.POSITIVE, Messages.get(Hero.class, "level_up") );
				Sample.INSTANCE.play( Assets.Sounds.LEVELUP );
				if (lvl < Talent.tierLevelThresholds[Talent.MAX_TALENT_TIERS+1]){
					GLog.newLine();
					GLog.p( Messages.get(this, "new_talent") );
					StatusPane.talentBlink = 10f;
					WndHero.lastIdx = 1;
				}
			}
			
			Item.updateQuickslot();
			
			Badges.validateLevelReached();
		}
	}
	
	public int maxExp() {
		return maxExp( lvl );
	}
	
	public static int maxExp( int lvl ){
		return 5 + lvl * 5;
	}
	
	public boolean isStarving() {
		return Buff.affect(this, Hunger.class).isStarving();
	}
	
	@Override
	public boolean add( Buff buff ) {

		if (buff.type == Buff.buffType.NEGATIVE &&
				(buff(TimekeepersHourglass.timeStasis.class) != null || buff(TimeStasis.class) != null)) {
			return false;
		}

		boolean added = super.add( buff );

		if (sprite != null && added) {
			String msg = buff.heroMessage();
			if (msg != null){
				GLog.w(msg);
			}

			if (buff instanceof Paralysis || buff instanceof Vertigo) {
				interrupt();
			}

			//세이브 복원 중에는 sprite가 null이라 전환을 일으키면 안 됨
			transferDebuff( buff );

		}
		
		BuffIndicator.refreshHero();

		return added;
	}
	
	@Override
	public boolean remove( Buff buff ) {
		if (super.remove( buff )) {
			BuffIndicator.refreshHero();
			return true;
		}
		return false;
	}
	
	@Override
	protected synchronized void onRemove() {
		//same as super, except we retain charger for rankings purposes
		for (Buff buff : buffs()) {
			if (buff instanceof MeleeWeapon.Charger){
				Actor.remove(buff);
			} else {
				buff.detach();
			}
		}
	}

	@Override
	public void die( Object cause ) {
		
		curAction = null;
		GamblerTalents.onFallen( this );

		if (SecondHeart.revive( this )) return;

		if (GamblerTalents.fakeDeath( this )) return;

		Ankh ankh = null;

		//look for ankhs in player inventory, prioritize ones which are blessed.
		for (Ankh i : belongings.getAllItems(Ankh.class)){
			if (ankh == null || i.isBlessed()) {
				ankh = i;
			}
		}

		if (ankh == null && EscapeCrystal.pullOut( this )) {
			Extras.onHeroFell();
			return;
		}

		if (ankh == null && Legacy.canRevive()) {
			interrupt();
			Statistics.legacyReviveUsed = true;
			Statistics.legacyRevivePending = true;
			awaitResurrection( cause, WndResurrect::forLegacy );
			return;
		}

		if (ankh != null) {
			interrupt();

			if (ankh.isBlessed()) {
				this.HP = HT / 4;

				PotionOfHealing.cure(this);
				Buff.prolong(this, Invulnerability.class, Invulnerability.DURATION);

				SpellSprite.show(this, SpellSprite.ANKH);
				GameScene.flash(0x80FFFF40);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				GLog.w(Messages.get(this, "revive"));
				Statistics.ankhsUsed++;
				Catalog.countUse(Ankh.class);

				ankh.detach(belongings.backpack);

				for (Char ch : Actor.chars()) {
					if (ch instanceof DriedRose.GhostHero) {
						((DriedRose.GhostHero) ch).sayAnhk();
						return;
					}
				}
			} else {
				Ankh finalAnkh = ankh;
				awaitResurrection( cause, () -> new WndResurrect( finalAnkh ) );
			}
			return;
		}
		
		Actor.fixTime();
		super.die( cause );
		reallyDie( cause );
	}

	private void awaitResurrection( Object cause, Supplier<WndResurrect> window ) {
		Extras.onHeroFell();
		//편법임. WndResurrect가 만들어지기 전에 존재한다고 먼저 선언해야 함.
		//WndResurrect가 곧 생기므로 게임이 런을 지우거나 랭킹에 올리지 않게 하려는 것.
		//창을 만드는 건 여기서 늦춰지기 때문에 필요함
		WndResurrect.instance = new Object();
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show( window.get() );
			}
		});

		if (cause instanceof Hero.Doom) {
			((Hero.Doom)cause).onDeath();
		}

		SacrificialFire.Marked sacMark = buff(SacrificialFire.Marked.class);
		if (sacMark != null){
			sacMark.detach();
		}
	}

	public static void reallyDie( Object cause ) {
		
		int length = Dungeon.level.length();
		int[] map = Dungeon.level.map;
		boolean[] visited = Dungeon.level.visited;
		boolean[] discoverable = Dungeon.level.discoverable;
		
		for (int i=0; i < length; i++) {
			
			int terr = map[i];
			
			if (discoverable[i]) {
				
				visited[i] = true;
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
					Dungeon.level.discover( i );
				}
			}
		}
		
		Bones.leave();
		
		Dungeon.observe();
		GameScene.updateFog();
				
		Dungeon.hero.belongings.identify();

		int pos = Dungeon.hero.pos;

		ArrayList<Integer> passable = new ArrayList<>();
		for (Integer ofs : PathFinder.NEIGHBOURS8) {
			int cell = pos + ofs;
			if ((Dungeon.level.passable[cell] || Dungeon.level.avoid[cell]) && Dungeon.level.heaps.get( cell ) == null) {
				passable.add( cell );
			}
		}
		Collections.shuffle( passable );

		ArrayList<Item> items = new ArrayList<>(Dungeon.hero.belongings.backpack.items);
		for (Integer cell : passable) {
			if (items.isEmpty()) {
				break;
			}

			Item item = Random.element( items );
			Dungeon.level.drop( item, cell ).sprite.drop( pos );
			items.remove( item );
		}

		for (Char c : Actor.chars()){
			if (c instanceof DriedRose.GhostHero){
				((DriedRose.GhostHero) c).sayHeroKilled();
			}
		}

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.gameOver();
				Sample.INSTANCE.play( Assets.Sounds.DEATH );
			}
		});

		if (cause instanceof Hero.Doom) {
			((Hero.Doom)cause).onDeath();
		}

		Dungeon.deleteGame( GamesInProgress.curSlot, true );
	}

	//이 버프를 캐시해서 buff(...) 호출을 줄임.
	//그리는 중에 isAlive를 부르는데, buff(...)를 자주 부르면 성능과
	//스레드 조율에 문제가 생김
	private Berserk berserk;

	@Override
	public boolean isAlive() {
		
		if (HP <= 0){
			if (berserk == null) berserk = buff(Berserk.class);
			return berserk != null && berserk.berserking();
		} else {
			berserk = null;
			return super.isAlive();
		}
	}

	private boolean stepping = false;

	//제 발로 한 칸 걷는 중인지. 층이 칸에 들어선 영웅을 처리하는 동안만 참이다
	public boolean stepping(){
		return stepping;
	}

	@Override
	public void move(int step, boolean travelling) {
		boolean wasHighGrass = Dungeon.level.map[step] == Terrain.HIGH_GRASS;

		stepping = travelling;
		try {
			super.move( step, travelling);
		} finally {
			stepping = false;
		}

		if (!flying && travelling) {
			if (Dungeon.level.water[pos]) {
				Sample.INSTANCE.play( Assets.Sounds.WATER, 1, Random.Float( 0.8f, 1.25f ) );
			} else if (Dungeon.level.map[pos] == Terrain.EMPTY_SP) {
				Sample.INSTANCE.play( Assets.Sounds.STURDY, 1, Random.Float( 0.96f, 1.05f ) );
			} else if (Dungeon.level.map[pos] == Terrain.GRASS
					|| Dungeon.level.map[pos] == Terrain.EMBERS
					|| Dungeon.level.map[pos] == Terrain.FURROWED_GRASS){
				if (step == pos && wasHighGrass) {
					Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				} else {
					Sample.INSTANCE.play( Assets.Sounds.GRASS, 1, Random.Float( 0.96f, 1.05f ) );
				}
			} else {
				Sample.INSTANCE.play( Assets.Sounds.STEP, 1, Random.Float( 0.96f, 1.05f ) );
			}
		}
	}
	
	@Override
	public void onAttackComplete() {

		if (attackTarget == null){
			curAction = null;
			super.onAttackComplete();
			return;
		}

		AttackIndicator.target(attackTarget);
		final boolean wasEnemy = attackTarget.alignment == Alignment.ENEMY
				|| (attackTarget instanceof Mimic && attackTarget.alignment == Alignment.NEUTRAL);

		final boolean hit = attack(attackTarget);

		Talent.BladesWrathExtraAttack extraAttack = buff(Talent.BladesWrathExtraAttack.class);
		if (extraAttack != null){
			extraAttack.detach();
			if (attackTarget != null && attackTarget.isAlive() && attackTarget.id() == extraAttack.object){
				final Char extraTarget = attackTarget;
				sprite.attack(extraTarget.pos, new Callback() {
					@Override
					public void call() {
						attack(extraTarget);
						finishAttack(extraTarget, hit, wasEnemy);
					}
				});
				return;
			}
		}

		finishAttack(attackTarget, hit, wasEnemy);
	}

	private void finishAttack(Char target, boolean hit, boolean wasEnemy) {

		if (!RogueTalents.keepsInvisibility( this, target, true )) Invisibility.dispel();
		RogueTalents.afterAttack( this );
		spend( attackDelay() );

		if (hit && subClass == HeroSubClass.GLADIATOR && wasEnemy){
			Buff.affect( this, Combo.class ).hit(target);
		}

		if (hit && heroClass == HeroClass.DUELIST && wasEnemy){
			Buff.affect( this, Sai.ComboStrikeTracker.class).addHit();
		}

		if (hit && wasEnemy && !target.isAlive()
				&& hasTalent(Talent.REFINED_MALICE)
				&& belongings.attackingWeapon() instanceof EvilSword){
			int gain, cap;
			switch (pointsInTalent(Talent.REFINED_MALICE)){
				case 2: gain = 2; cap = 6; break;
				case 3: gain = 3; cap = 9; break;
				default: gain = 1; cap = 3; break;
			}
			Barrier b = Buff.affect( this, Barrier.class );
			b.setShield(Math.min(b.shielding() + gain, cap));
		}

		if (hit && wasEnemy && !target.isAlive()
				&& belongings.attackingWeapon() instanceof EvilSword){

			if (hasTalent(Talent.THIRST)){
				float costPct; int healTurns;
				switch (pointsInTalent(Talent.THIRST)){
					case 2:  costPct = 0.03f; healTurns = 4; break;
					case 3:  costPct = 0.03f; healTurns = 3; break;
					case 4:  costPct = 0.03f; healTurns = 2; break;
					default: costPct = 0.04f; healTurns = 4; break;
				}
				HP = Math.max(1, HP - Math.round(HP*costPct));
				int healAmt = Math.round(HT*0.05f);
				//increaseHeal()은 이전 처치의 남은 회복 위에 쌓음. setHeal()은 최댓값만 취함.
				//연속 처치할 때 앞선 회복의 겹치는 부분이 버려지지 않게 함
				Healing healing = Buff.affect(this, Healing.class);
				healing.setHeal(0, 0f, Math.max(1, (int)Math.ceil(healAmt/(float)healTurns)));
				healing.increaseHeal(healAmt);
			}

			boolean countsForStacks = !(target instanceof Mob) || ((Mob) target).countsForTalentStacks();
			if (hasTalent(Talent.SOUL_HARVEST) && countsForStacks){
				int stacksGained = target instanceof Mob ? ((Mob) target).talentStackValue() : 1;
				Buff.affect(this, Talent.SoulHarvestStacks.class).add(stacksGained);
			}
		}

		curAction = null;
		attackTarget = null;

		super.onAttackComplete();
	}
	
	@Override
	public void onMotionComplete() {
		//입력을 기다리는 영웅을 다른 곳에서 옮기면 걷기 동작을 멈출 행동 차례가 오지 않는다
		if (ready && sprite.looping()) sprite.idle();
		GameScene.checkKeyHold();
	}
	
	//열쇠는 깊이로만 구분되어 같은 깊이의 갈림 층(금고 등)에서도 맞아 버리므로 본 층에서만 쓴다
	private static boolean keysWorkHere() {
		return Dungeon.branch == 0;
	}

	@Override
	public void onOperateComplete() {
		
		if (curAction instanceof HeroAction.Unlock) {

			int doorCell = ((HeroAction.Unlock)curAction).dst;
			int door = Dungeon.level.map[doorCell];

			SkeletonKey.keyRecharge skele = buff(SkeletonKey.keyRecharge.class);
			SkeletonKey.KeyReplacementTracker keyUseTrack = buff(SkeletonKey.KeyReplacementTracker.class);

			if (skele != null && skele.isCursed() && Random.Int(6) != 0){
				GLog.n(Messages.get(this, "key_distracted"));
				spendAndNext(2*Key.TIME_TO_UNLOCK);
				Buff.affect(this, Hunger.class).affectHunger(-4);
			} else if (Dungeon.level.distance(pos, doorCell) <= 1) {
				boolean hasKey = true;
				if (!keysWorkHere() || Dungeon.level.bossLocked( doorCell )){
					hasKey = false;
				} else if (door == Terrain.LOCKED_DOOR) {
					hasKey = Notes.remove(new IronKey(Dungeon.depth)) || GamblerTalents.forge( this, GamblerTalents.IRON_KEY );
					if (hasKey) {
						if (keyUseTrack != null){
							keyUseTrack.processIronLockOpened();
						}
						Level.set(doorCell, Terrain.DOOR);
					}
				} else if (door == Terrain.HERO_LKD_DR) {
					hasKey = true;
					Level.set(doorCell, Terrain.DOOR);
					GLog.i( Messages.get(SkeletonKey.class, "force_lock"));
				} else if (door == Terrain.CRYSTAL_DOOR) {
					hasKey = Notes.remove(new CrystalKey(Dungeon.depth)) || GamblerTalents.forge( this, GamblerTalents.CRYSTAL_KEY );
					if (hasKey) {
						if (keyUseTrack != null){
							keyUseTrack.processCrystalLockOpened();
						}
						Level.set(doorCell, Terrain.EMPTY);
						Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
						CellEmitter.get( doorCell ).start( Speck.factory( Speck.DISCOVER ), 0.025f, 20 );
					}
				} else {
					hasKey = Notes.remove(new WornKey(Dungeon.depth));
					if (hasKey) {
						Level.set(doorCell, Terrain.UNLOCKED_EXIT);
					}
				}
				
				if (hasKey) {
					GameScene.updateKeyDisplay();
					GameScene.updateMap(doorCell);
					spend(Key.TIME_TO_UNLOCK);
				}
			}
			
		} else if (curAction instanceof HeroAction.OpenChest) {
			
			Heap heap = Dungeon.level.heaps.get( ((HeroAction.OpenChest)curAction).dst );
			SkeletonKey.keyRecharge skele = buff(SkeletonKey.keyRecharge.class);
			SkeletonKey.KeyReplacementTracker keyUseTrack = buff(SkeletonKey.KeyReplacementTracker.class);

			if (skele != null && skele.isCursed()
					&& (heap.type == Type.LOCKED_CHEST || heap.type == Type.CRYSTAL_CHEST)
					&& Random.Int(6) != 0){
				GLog.n(Messages.get(this, "key_distracted"));
				spend(2*Key.TIME_TO_UNLOCK);
				Buff.affect(this, Hunger.class).affectHunger(-4);
			} else if (Dungeon.level.distance(pos, heap.pos) <= 1){
				boolean hasKey = true;
				if (heap.type == Type.SKELETON || heap.type == Type.REMAINS) {
					Sample.INSTANCE.play( Assets.Sounds.BONES );
				} else if (heap.type == Type.LOCKED_CHEST){
					hasKey = keysWorkHere() && (Notes.remove(new GoldenKey(heap.keyDepth())) || GamblerTalents.forge( this, GamblerTalents.GOLDEN_KEY ));
					if (hasKey && keyUseTrack != null){
						keyUseTrack.processGoldLockOpened();
					}
				} else if (heap.type == Type.CRYSTAL_CHEST){
					hasKey = keysWorkHere() && (Notes.remove(new CrystalKey(heap.keyDepth())) || GamblerTalents.forge( this, GamblerTalents.CRYSTAL_KEY ));
					if (hasKey && keyUseTrack != null){
						keyUseTrack.processCrystalLockOpened();
					}
				}

				if (hasKey) {
					GameScene.updateKeyDisplay();
					heap.open(this);
					spend(Key.TIME_TO_UNLOCK);
				}
			}
			
		}
		curAction = null;

		if (!ready) {
			super.onOperateComplete();
		}
	}

	public boolean search( boolean intentional ) {
		
		if (!isAlive()) return false;
		
		boolean smthFound = false;

		boolean circular = pointsInTalent(Talent.WIDE_SEARCH) == 1;
		int distance = heroClass == HeroClass.ROGUE ? 2 : 1;
		if (hasTalent(Talent.WIDE_SEARCH)) distance++;

		boolean foresight = buff(Foresight.class) != null;
		boolean foresightScan = foresight && !Dungeon.level.mapped[pos];

		if (foresightScan){
			Dungeon.level.mapped[pos] = true;
		}

		if (foresight) {
			distance = Foresight.DISTANCE;
			circular = true;
		}

		Point c = Dungeon.level.cellToPoint(pos);

		TalismanOfForesight.Foresight talisman = buff( TalismanOfForesight.Foresight.class );
		boolean cursed = talisman != null && talisman.isCursed();

		int[] rounding = ShadowCaster.rounding[distance];

		int left, right;
		int curr;
		for (int y = Math.max(0, c.y - distance); y <= Math.min(Dungeon.level.height()-1, c.y + distance); y++) {
			if (!circular){
				left = c.x - distance;
			} else if (rounding[Math.abs(c.y - y)] < Math.abs(c.y - y)) {
				left = c.x - rounding[Math.abs(c.y - y)];
			} else {
				left = distance;
				while (rounding[left] < rounding[Math.abs(c.y - y)]){
					left--;
				}
				left = c.x - left;
			}
			right = Math.min(Dungeon.level.width()-1, c.x + c.x - left);
			left = Math.max(0, left);
			for (curr = left + y * Dungeon.level.width(); curr <= right + y * Dungeon.level.width(); curr++){

				if ((foresight || fieldOfView[curr]) && curr != pos) {

					if ((foresight && (!Dungeon.level.mapped[curr] || foresightScan))){
						GameScene.checkedCell( curr, foresightScan ? pos : curr );
					} else if (intentional) {
						GameScene.checkedCell( curr, pos );
					}

					if (foresight){
						Dungeon.level.mapped[curr] = true;
					}
					
					if (Dungeon.level.secret[curr]){
						
						Trap trap = Dungeon.level.groundTrap( curr );
						float chance;

						//searches aided by foresight always succeed, even if trap isn't searchable
						if (foresight){
							chance = 1f;

						//otherwise if the trap isn't searchable, searching always fails
						} else if (trap != null && !trap.canBeSearched){
							chance = 0f;

						//intentional searches always succeed against regular traps and doors
						} else if (intentional){
							chance = 1f;
						
						//unintentional searches always fail with a cursed talisman
						} else if (cursed) {
							chance = 0f;
							
						//unintentional trap detection scales from 40% at floor 0 to 30% at floor 25
						} else if (Dungeon.level.map[curr] == Terrain.SECRET_TRAP) {
							chance = 0.4f - (Dungeon.depth / 250f);
							
						//unintentional door detection scales from 20% at floor 0 to 0% at floor 20
						} else {
							chance = 0.2f - (Dungeon.depth / 100f);
						}

						if (Random.Float() < chance) {
						
							int oldValue = Dungeon.level.map[curr];
							
							GameScene.discoverTile( curr, oldValue );
							
							Dungeon.level.discover( curr );
							
							ScrollOfMagicMapping.discover( curr );
							
							if (fieldOfView[curr]) smthFound = true;
	
							if (talisman != null){
								if (oldValue == Terrain.SECRET_TRAP){
									talisman.charge(2);
								} else if (oldValue == Terrain.SECRET_DOOR){
									talisman.charge(10);
								}
							}
						}
					}
				}
			}
		}
		
		if (intentional) {
			sprite.showStatus( CharSprite.DEFAULT, Messages.get(this, "search") );
			sprite.operate( pos );
			if (!Dungeon.level.locked) {
				if (cursed) {
					GLog.n(Messages.get(this, "search_distracted"));
					Buff.affect(this, Hunger.class).affectHunger(TIME_TO_SEARCH - (2 * HUNGER_FOR_SEARCH));
				} else {
					Buff.affect(this, Hunger.class).affectHunger(TIME_TO_SEARCH - HUNGER_FOR_SEARCH);
				}
			}
			spendAndNext(TIME_TO_SEARCH);
			
		}
		
		if (smthFound) {
			GLog.w( Messages.get(this, "noticed_smth") );
			Sample.INSTANCE.play( Assets.Sounds.SECRET );
			interrupt();
		}

		if (foresight){
			GameScene.updateFog(pos, Foresight.DISTANCE+1);
		}

		if (talisman != null){
			talisman.checkAwareness();
		}
		
		return smthFound;
	}
	
	public void resurrect() {
		HP = HT;
		live();

		MagicalHolster holster = belongings.getItem(MagicalHolster.class);

		Buff.affect(this, LostInventory.class);
		Buff.affect(this, Invisibility.class, 3f);
		//lost inventory is dropped in interlevelscene

		//activate items that persist after lost inventory
		//FIXME this is very messy, maybe it would be better to just have one buff that
		// handled all items that recharge over time?
		for (Item i : belongings){
			if (i instanceof EquipableItem && i.isEquipped(this)){
				((EquipableItem) i).activate(this);
			} else if (i instanceof CloakOfShadows && i.keptThroughLostInventory() && hasTalent(Talent.LIGHT_CLOAK)) {
				((CloakOfShadows) i).activate(this);
			} else if (i instanceof HolyTome  && i.keptThroughLostInventory() && hasTalent(Talent.LIGHT_READING)) {
				((HolyTome) i).activate(this);
			} else if (i instanceof Wand && i.keptThroughLostInventory()){
				if (holster != null && holster.contains(i)){
					((Wand) i).charge(this, MagicalHolster.HOLSTER_SCALE_FACTOR);
				} else {
					((Wand) i).charge(this);
				}
			} else if (i instanceof MagesStaff && i.keptThroughLostInventory()){
				((MagesStaff) i).applyWandChargeBuff(this);
			}
		}

		updateHT(false);
	}

	@Override
	public void next() {
		if (isAlive())
			super.next();
	}

	public static interface Doom {
		public void onDeath();
	}
}

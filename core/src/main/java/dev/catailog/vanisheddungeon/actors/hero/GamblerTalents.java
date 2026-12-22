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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Bless;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Haste;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.PhysicalEmpower;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Shopkeeper;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.levels.AionLevel;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.levels.IasonLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.MiningLevel;
import dev.catailog.vanisheddungeon.levels.MoiraiLevel;
import dev.catailog.vanisheddungeon.levels.PangaionLevel;
import dev.catailog.vanisheddungeon.levels.SisyphusLevel;
import dev.catailog.vanisheddungeon.levels.VaultLevel;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.HashMap;

public class GamblerTalents {

	private GamblerTalents() {
	}

	private static final float[] LUCKY_MEAL = { 0.15f, 0.30f };
	private static final float[] HUNCH = { 0.20f, 0.40f };
	private static final float[] BEGINNERS_LUCK = { 0.05f, 0.10f };
	public static final float BEGINNERS_LUCK_FACTOR = 2f;
	private static final float[] BY_A_HAIR = { 0.15f, 0.30f };
	public static final float BY_A_HAIR_THRESHOLD = 0.25f;
	public static final int FEAST_SIDES = 6;
	private static final int[] FEAST_READINGS = { 1, 2 };
	private static final float[] STREAK_STEP = { 0.05f, 0.10f };
	public static final int STREAK_MAX = 5;
	private static final float[] WINDFALL = { 0.25f, 0.50f };
	private static final float[] SEE_THROUGH = { 1.10f, 1.20f };

	private static final float[] FORTUNE_COOLDOWN = { 60f, 50f, 40f };
	private static final int[] FORTUNE_COUNT = { 1, 2, 3 };
	private static final float[] BIG_PLAY = { 0.03f, 0.04f, 0.05f };
	public static final int CROWD_MAX = 10;
	private static final float[] JACKPOT = { 0.007f, 0.0085f, 0.01f };
	public static final int BLOOD_TURNS = 5;
	private static final float[] BLOOD_COOLDOWN = { 175f, 150f, 125f };
	private static final int[] BLOOD_GOLD = { 20, 30, 40 };
	public static final float BLOOD_LOSS = 0.25f;
	private static final float[] ONE_MORE_RATE = { 0.10f, 0.15f, 0.20f };
	private static final float[] SLEEVE = { 0.10f, 0.15f, 0.20f };
	private static final float[] SWITCH_CHANCE = { 0.55f, 0.575f, 0.60f };
	private static final float[] SWITCH_COOLDOWN = { 200f, 175f, 150f };
	private static final float[] PEEK_COOLDOWN = { 150f, 125f, 125f };
	private static final float[] BOTTOM_DEAL = { 0.05f, 0.10f, 0.15f };
	private static final float[] OMEN = { 0.25f, 0.50f, 0.75f };


	private static final float[] BOLD_GOLD = { 1.25f, 1.50f, 1.75f, 2.00f };
	private static final float[] BOLD_ITEM = { 0.25f, 0.50f, 0.75f, 1.00f };
	private static final float[] DOUBLE = { 0.15f, 0.20f, 0.25f, 0.30f };
	public static final float DOUBLE_ZERO = 0.15f;
	private static final int[] STEP_BACK_RANGE = { 1, 2, 2, 3 };
	private static final float[] STEP_BACK_TURNS = { 1f, 1f, 2f, 2f };
	public static final float STEP_BACK_COOLDOWN = 100f;
	private static final int[] LIFE_POLICY = { 3500, 3000, 2500, 2000 };
	public static final float INSURANCE_HEAL = 0.5f;
	private static final float[] ROLL_TWICE = { 0.10f, 0.20f, 0.30f, 0.40f };
	private static final float[] ESCAPE = { 0.035f, 0.0475f, 0.06f, 0.0725f };
	public static final float ESCAPE_TURNS = 10f;
	private static final float[] TWO_FOR_ONE = { 0.05f, 0.10f, 0.15f, 0.20f };
	private static final float[] SERENDIPITY = { 0.10f, 0.20f, 0.30f, 0.40f };
	private static final int[] MARKET_LEAST = { 1, 1, 1, 2 };
	private static final int[] MARKET_MOST = { 1, 2, 3, 3 };
	private static final int WORTH_GOLD_STEP = 100;
	private static final int[] WORTH_CAP = { 20, 40, 60, 80 };

	public static final float TEMPT_FATE_COOLDOWN = 100f;
	public static final float TEMPT_FATE_COOLDOWN_PER_TIER = 50f;
	private static final float[] RENEGOTIATE_COOLDOWN = { 800f, 700f, 600f, 500f };
	private static final float[] FORGED_SEAL = { 1.00f, 0.85f, 0.70f, 0.50f };
	public static final int IRON_KEY = 0;
	public static final int GOLDEN_KEY = 1;
	public static final int CRYSTAL_KEY = 2;
	private static final int[] KEY_PRICE = { 50, 100, 200 };
	private static final float[] CREDIT = { 0.25f, 0.50f, 0.75f, 1.00f };
	private static final float[] DOUBLE_LEDGER = { 0.0125f, 0.025f, 0.0375f, 0.05f };
	private static final float[] FAKE_DEATH_COOLDOWN = { 1000f, 900f, 800f, 700f };
	private static final float[] TWIST = { 1.05f, 1.10f, 1.15f, 1.20f };
	private static final float LUCKY_CAP = 0.95f;

	//lucky()로 판정하는 특성을 더하면 여기에도 더해야 설명에 운명 비틀기 몫이 붙는다. 한 번 더는 설명에 금화에 곱하는 비율이 적혀 있다
	private static final java.util.EnumMap<Talent, float[]> TWIST_FIGURES = new java.util.EnumMap<>( Talent.class );
	static {
		TWIST_FIGURES.put( Talent.LUCKY_MEAL, LUCKY_MEAL );
		TWIST_FIGURES.put( Talent.HUNCH, HUNCH );
		TWIST_FIGURES.put( Talent.BEGINNERS_LUCK, BEGINNERS_LUCK );
		TWIST_FIGURES.put( Talent.BY_A_HAIR, BY_A_HAIR );
		TWIST_FIGURES.put( Talent.PICK_UP_STAKES, WINDFALL );
		TWIST_FIGURES.put( Talent.JACKPOT, JACKPOT );
		TWIST_FIGURES.put( Talent.ONE_MORE_ROUND, new float[]{ ONE_MORE_RATE[0] / 100f, ONE_MORE_RATE[1] / 100f, ONE_MORE_RATE[2] / 100f } );
		TWIST_FIGURES.put( Talent.CARD_UP_SLEEVE, SLEEVE );
		TWIST_FIGURES.put( Talent.OMEN_CARD, OMEN );
		TWIST_FIGURES.put( Talent.DOUBLE_OR_NOTHING, DOUBLE );
		TWIST_FIGURES.put( Talent.NARROW_ESCAPE, ESCAPE );
		TWIST_FIGURES.put( Talent.TWO_FOR_ONE, TWO_FOR_ONE );
		TWIST_FIGURES.put( Talent.LOTTERY_WIN, SERENDIPITY );
		TWIST_FIGURES.put( Talent.DOUBLE_LEDGER, DOUBLE_LEDGER );
	}

	public static String withTwistOfFate( Talent talent, String desc ) {
		float[] figures = TWIST_FIGURES.get( talent );
		Hero hero = Dungeon.hero;
		if (figures == null || hero == null || !hero.hasTalent( Talent.LOADED_DICE )) return desc;
		float factor = pick( TWIST, rank( hero, Talent.LOADED_DICE ) );
		String[] paragraphs = desc.split( "\n\n", -1 );
		for (int i = 0; i < paragraphs.length; i++) {
			for (int r = 1; r <= figures.length; r++) {
				if (!paragraphs[i].startsWith( "_+" + r + ":_" )) continue;
				String figure = "_" + Messages.decimalFormat( "#.##", figures[r - 1] * 100f ) + "%_";
				int at = paragraphs[i].indexOf( figure );
				if (at < 0) continue;
				float added = Math.min( LUCKY_CAP, figures[r - 1] * factor ) - figures[r - 1];
				String note = Messages.get( GamblerTalents.class, "loaded_dice_note", Talent.LOADED_DICE.title(),
						Messages.decimalFormat( "#.####", added * 100f ) + "%" );
				//강조 표시 안에 넣어 확률과 함께 강조되게 한다
				at += figure.length() - 1;
				paragraphs[i] = paragraphs[i].substring( 0, at ) + note + paragraphs[i].substring( at );
			}
		}
		return String.join( "\n\n", paragraphs );
	}

	private static int rank( Hero hero, Talent talent ) {
		return hero == null ? 0 : hero.pointsInTalent( talent );
	}

	private static float pick( float[] table, int rank ) {
		return rank <= 0 ? 0f : table[Math.min( rank, table.length ) - 1];
	}

	private static int pick( int[] table, int rank ) {
		return rank <= 0 ? 0 : table[Math.min( rank, table.length ) - 1];
	}

	public static float fortuneCooldown( Hero hero ) {
		return pick( FORTUNE_COOLDOWN, rank( hero, Talent.ROLL_THE_DICE ) );
	}

	public static int fortuneCount( Hero hero ) {
		return pick( FORTUNE_COUNT, rank( hero, Talent.ROLL_THE_DICE ) );
	}

	public static float peekCooldown( Hero hero ) {
		return pick( PEEK_COOLDOWN, rank( hero, Talent.MARKED_CARDS ) );
	}

	public static float switchCooldown( Hero hero ) {
		return pick( SWITCH_COOLDOWN, rank( hero, Talent.SWITCHEROO ) );
	}

	public static float switchChance( Hero hero ) {
		return pick( SWITCH_CHANCE, rank( hero, Talent.SWITCHEROO ) );
	}

	public static int bloodGold( Hero hero ) {
		return pick( BLOOD_GOLD, rank( hero, Talent.BLOOD_STAKES ) );
	}

	public static float bloodCooldown( Hero hero ) {
		return pick( BLOOD_COOLDOWN, rank( hero, Talent.BLOOD_STAKES ) );
	}

	public static float renegotiateCooldown( Hero hero ) {
		return pick( RENEGOTIATE_COOLDOWN, rank( hero, Talent.RENEGOTIATE ) );
	}

	public static float boldGold( Hero hero ) {
		return pick( BOLD_GOLD, rank( hero, Talent.BOLD_BET ) );
	}

	public static float boldItem( Hero hero ) {
		return pick( BOLD_ITEM, rank( hero, Talent.BOLD_BET ) );
	}

	public static int insuranceCost( Hero hero ) {
		return pick( LIFE_POLICY, rank( hero, Talent.LIFE_POLICY ) );
	}

	//바로 앞 tryLuck()에서 다시 점치기가 실패를 성공으로 뒤집었는지
	private static boolean secondReading = false;

	public static boolean lucky( Hero hero, float chance ) {
		boolean success = tryLuck( hero, chance );
		if (secondReading) TalentAnnounce.show( hero, Talent.ROLL_TWICE );
		return success;
	}

	//다시 점치기 이름을 띄우지 않음. 띄울지는 부르는 쪽이 secondReading을 보고 정함
	private static boolean tryLuck( Hero hero, float chance ) {
		secondReading = false;
		if (hero == null) return Random.Float() < chance;
		float p = chance;
		if (hero.hasTalent( Talent.LOADED_DICE )) p *= pick( TWIST, rank( hero, Talent.LOADED_DICE ) );
		p = Math.min( LUCKY_CAP, p );

		boolean success = Random.Float() < p;
		if (!success && hero.hasTalent( Talent.ROLL_TWICE ) && Random.Float() < pick( ROLL_TWICE, rank( hero, Talent.ROLL_TWICE ) )) {
			success = Random.Float() < p;
			secondReading = success;
		}
		return success;
	}

	public static boolean mealKept( Hero hero ) {
		float chance = pick( LUCKY_MEAL, rank( hero, Talent.LUCKY_MEAL ) );
		if (chance > 0f && lucky( hero, chance )) {
			GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "meal_kept" ) );
			TalentAnnounce.show( hero, Talent.LUCKY_MEAL );
			return true;
		}
		return false;
	}

	public static void onItemCollected( Hero hero, Item item ) {
		if (!hero.hasTalent( Talent.HUNCH ) || !Talent.identifiableGear( item ) || item.pickedUp || item.isIdentified()) return;
		if (lucky( hero, pick( HUNCH, hero.pointsInTalent( Talent.HUNCH ) ) )) {
			item.identify();
			GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "hunch", item.name() ) );
			TalentAnnounce.show( hero, Talent.HUNCH );
		}
	}

	public static void damageBonus( Hero hero, Char enemy, TalentDamage bonus ) {
		if (!(enemy instanceof Mob)) return;
		boolean melee = TalentDamage.melee( hero );

		if (hero.hasTalent( Talent.BEGINNERS_LUCK ) && enemy.HP >= enemy.HT
				&& lucky( hero, pick( BEGINNERS_LUCK, hero.pointsInTalent( Talent.BEGINNERS_LUCK ) ) )) {
			bonus.addFactor( BEGINNERS_LUCK_FACTOR );
			TalentAnnounce.show( hero, Talent.BEGINNERS_LUCK );
		}
		LosingStreak losing = hero.buff( LosingStreak.class );
		if (losing != null && hero.hasTalent( Talent.LOSING_STREAK )) {
			bonus.add( losing.bonus( hero ) );
		}
		if (hero.hasTalent( Talent.READ_THE_TABLE )) {
			if (enemy.buff( TableRead.class ) == null) {
				Buff.affect( enemy, TableRead.class );
			} else {
				bonus.addFactor( pick( SEE_THROUGH, hero.pointsInTalent( Talent.READ_THE_TABLE ) ) );
			}
		}
		if (hero.hasTalent( Talent.BIG_PLAY )) {
			BigPlay play = hero.buff( BigPlay.class );
			if (play != null) {
				play.count();
				bonus.add( play.enemies() * pick( BIG_PLAY, rank( hero, Talent.BIG_PLAY ) ) );
			}
		}
		if (melee && hero.hasTalent( Talent.DOUBLE_OR_NOTHING )) {
			//타격마다 판정하는 효과라 다시 점치기 이름도 띄우지 않음
			if (tryLuck( hero, pick( DOUBLE, rank( hero, Talent.DOUBLE_OR_NOTHING ) ) )) {
				bonus.addFactor( 2f );
			} else if (Random.Float() < DOUBLE_ZERO) {
				bonus.nothing();
			}
		}
	}

	public static int byAHair( Hero hero, int dmg, Object src ) {
		if (!hero.hasTalent( Talent.BY_A_HAIR ) || !(src instanceof Char) || dmg < hero.HT * BY_A_HAIR_THRESHOLD) return dmg;
		if (lucky( hero, pick( BY_A_HAIR, hero.pointsInTalent( Talent.BY_A_HAIR ) ) )) {
			TalentAnnounce.show( hero, Talent.BY_A_HAIR );
			return 0;
		}
		return dmg;
	}

	public static float extraAt = -1f;

	public static void extraStrike( Hero hero, Char enemy ) {
		if (!hero.hasTalent( Talent.ONE_MORE_ROUND ) || enemy.alignment != Char.Alignment.ENEMY || !TalentDamage.melee( hero )
				|| Actor.now() == extraAt) {
			return;
		}
		float chance = Dungeon.gold / (float) Math.max( 1, Dungeon.depth ) * pick( ONE_MORE_RATE, rank( hero, Talent.ONE_MORE_ROUND ) ) / 100f;
		if (chance <= 0f || !lucky( hero, chance )) return;
		extraAt = Actor.now();
		Buff.affect( hero, Talent.BladesWrathExtraAttack.class ).object = enemy.id();
		TalentAnnounce.show( hero, Talent.ONE_MORE_ROUND );
	}

	public static int narrowEscape( Hero hero, int dmg ) {
		if (!hero.hasTalent( Talent.NARROW_ESCAPE ) || hero.HP + hero.shielding() > dmg) return dmg;
		if (!lucky( hero, pick( ESCAPE, rank( hero, Talent.NARROW_ESCAPE ) ) )) return dmg;
		Buff.prolong( hero, dev.catailog.vanisheddungeon.actors.buffs.Invulnerability.class, ESCAPE_TURNS );
		TalentAnnounce.show( hero, Talent.NARROW_ESCAPE );
		GLog.p( Messages.get( GamblerTalents.class, "narrow_escape" ) );
		hero.HP = 1;
		return 0;
	}

	public static void twoForOne( Hero hero ) {
		if (!hero.hasTalent( Talent.TWO_FOR_ONE ) || !lucky( hero, pick( TWO_FOR_ONE, rank( hero, Talent.TWO_FOR_ONE ) ) )) return;
		Item extra = new dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade();
		extra.identify();
		if (!extra.collect()) Dungeon.level.drop( extra, hero.pos ).sprite.drop();
		TalentAnnounce.show( hero, Talent.TWO_FOR_ONE );
		GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "two_for_one" ) );
	}

	public static int stepBackRange( Hero hero ) {
		return pick( STEP_BACK_RANGE, rank( hero, Talent.FOLD ) );
	}

	public static float stepBackTurns( Hero hero ) {
		return pick( STEP_BACK_TURNS, rank( hero, Talent.FOLD ) );
	}

	public static final String FIGHT_ZONE = "fight_zone";

	//그 칸으로 옮길 수 없는 까닭의 문구 키(싸움 구역이면 FIGHT_ZONE), 옮길 수 있으면 null
	public static String stepBackRejection( Hero hero, int cell ) {
		if (cell < 0 || cell >= Dungeon.level.length() || cell == hero.pos) return "rejected";
		if (Dungeon.level.distance( hero.pos, cell ) > stepBackRange( hero )) return "rejected_far";
		if (!Dungeon.level.heroFOV[cell]) return "rejected_unseen";
		if (!Dungeon.level.passable[cell] || Dungeon.level.solid[cell] || Actor.findChar( cell ) != null) return "rejected";
		if (dev.catailog.vanisheddungeon.levels.FightZone.keepsIn( hero, cell )) return FIGHT_ZONE;
		com.watabou.utils.PathFinder.buildDistanceMap( cell, com.watabou.utils.BArray.or( Dungeon.level.passable, Dungeon.level.avoid, null ) );
		return com.watabou.utils.PathFinder.distance[hero.pos] == Integer.MAX_VALUE ? "rejected" : null;
	}

	public static boolean stepBack( Hero hero, int cell ) {
		if (stepBackRejection( hero, cell ) != null) return false;
		hero.pos = cell;
		hero.sprite.place( cell );
		Dungeon.level.occupyCell( hero );
		Dungeon.observe();
		Buff.prolong( hero, dev.catailog.vanisheddungeon.actors.buffs.Invisibility.class, stepBackTurns( hero ) );
		return true;
	}

	private static int readFortune( int count ) {
		int best = 0;
		StringBuilder readings = new StringBuilder();
		for (int i = 0; i < count; i++) {
			int fortune = Random.IntRange( 1, FEAST_SIDES );
			if (i > 0) readings.append( ", " );
			readings.append( fortune );
			best = Math.max( best, fortune );
		}
		GLog.i( Messages.get( GamblerTalents.class, count > 1 ? "dice_rolls" : "dice_roll", count > 1 ? readings.toString() : (Object) best ) );
		return best;
	}

	public static void onFoodEaten( Hero hero ) {
		if (!hero.hasTalent( Talent.GAMBLERS_FEAST )) return;

		int fortune = readFortune( pick( FEAST_READINGS, hero.pointsInTalent( Talent.GAMBLERS_FEAST ) ) );
		int kind = Random.Int( BOON_KINDS );
		//버프는 남은 턴보다 1턴 많게 표시되고, 영웅 차례가 오기 전에 식사가 거기서 턴을 가져감.
		//식사 턴(행동마다 드는 1턴 제외)을 더해 준 효과는 식사가 끝나면
		//물약처럼 전체 길이로 표시됨
		applyBoon( hero, fortune, kind, hero.cooldown() - 1f );
	}

	public static final int BOON_KINDS = 4;

	public static void boon( Hero hero, int fortune, int kinds ) {
		for (int i = 0; i < kinds; i++) {
			applyBoon( hero, fortune, Random.Int( BOON_KINDS ), 0f );
		}
	}

	//효과 하나. 0 신속, 1 축복, 2 방어막, 3 물리 피해 보너스. 지속되는 것의 시간은 shift만큼 옮김
	private static void applyBoon( Hero hero, int fortune, int kind, float shift ) {
		switch (kind) {
			case 0:
				Buff.prolong( hero, Haste.class, Math.max( 0f, fortune * 2f + shift ) );
				break;
			case 1:
				Buff.prolong( hero, Bless.class, Math.max( 0f, fortune * 4f + shift ) );
				break;
			case 2:
				Buff.affect( hero, Barrier.class ).incShield( fortune * 2 );
				break;
			default:
				Buff.affect( hero, PhysicalEmpower.class ).set( fortune, 3 );
				break;
		}
	}

	public static int goldAmount( Hero hero, int quantity ) {
		if (hero.hasTalent( Talent.PICK_UP_STAKES )
				&& lucky( hero, pick( WINDFALL, hero.pointsInTalent( Talent.PICK_UP_STAKES ) ) )) {
			TalentAnnounce.show( hero, Talent.PICK_UP_STAKES );
			return quantity * 2;
		}
		return quantity;
	}

	public static void onMiss( Hero hero ) {
		if (hero.hasTalent( Talent.LOSING_STREAK )) {
			Buff.affect( hero, LosingStreak.class ).miss();
		}
	}

	public static void onHit( Hero hero ) {
		LosingStreak streak = hero.buff( LosingStreak.class );
		if (streak != null) streak.detach();
	}

	//피의 서약의 대상이 낭떠러지로 떨어져 층을 떠나면 서약을 지킨 것으로 친다
	public static void onMobLeftFloor( Mob mob ) {
		Hero hero = Dungeon.hero;
		Wager oath = hero == null ? null : hero.buff( Wager.class );
		if (oath != null && oath.on( mob )) oath.win();
	}

	public static void onEnemyKilled( Hero hero, Mob mob ) {
		Wager oath = hero.buff( Wager.class );
		if (oath != null && oath.on( mob )) oath.win();
		if (hero.hasTalent( Talent.JACKPOT ) && mob.countsForTalentStacks() && mob.EXP > 0 && !mob.neverRewards()
				&& lucky( hero, pick( JACKPOT, rank( hero, Talent.JACKPOT ) ) )) {
			Mob.dropLoot( new Gold().random(), mob.pos ).sprite.drop();
			//덱이 아니라 기본값을 씀. 앞으로 나올 층의 내용이 노다지에 좌우되면 안 됨
			Item item = Generator.randomUsingDefaults();
			if (item != null) Mob.dropLoot( item, mob.pos ).sprite.drop();
			GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "jackpot" ) );
			TalentAnnounce.show( hero, Talent.JACKPOT );
		}
	}

	public static void onLevelEnter( Hero hero ) {
		BoldBet vow = hero.buff( BoldBet.class );
		if (vow != null) vow.onFloor( Dungeon.depth );
		if (hero.hasTalent( Talent.LOTTERY_WIN ) && Dungeon.level.firstVisit && !bossFloor( Dungeon.level )
				&& tryLuck( hero, pick( SERENDIPITY, rank( hero, Talent.LOTTERY_WIN ) ) )) {
			if (secondReading) TalentAnnounce.later( Talent.ROLL_TWICE );
			Item item = Generator.randomUsingDefaults();
			//층을 옮기는 중에는 더미에 그림이 없다
			if (item != null) Dungeon.level.drop( item, hero.pos );
			Dungeon.gold += 20 * Math.max( 1, Dungeon.depth );
			GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "lottery" ) );
			TalentAnnounce.later( Talent.LOTTERY_WIN );
		}
	}

	//아이온과 고르곤 상인은 보통 층에 나타나므로 숨겨진 보스는 층 전체가 전투장인 둘만 셈
	private static boolean bossFloor( Level level ) {
		return Dungeon.bossLevel() || level instanceof IasonLevel || level instanceof PangaionLevel
				|| level instanceof SisyphusLevel || level instanceof MoiraiLevel;
	}

	public static void onConsumableUsed( Hero hero, Item item ) {
		if (!(item instanceof dev.catailog.vanisheddungeon.items.potions.Potion
				|| item instanceof dev.catailog.vanisheddungeon.items.scrolls.Scroll)) {
			return;
		}
		if (strengthOrUpgrade( item )) {
			return;
		}
		if (hero.hasTalent( Talent.CARD_UP_SLEEVE ) && lucky( hero, pick( SLEEVE, rank( hero, Talent.CARD_UP_SLEEVE ) ) )) {
			Item copy = item.duplicate();
			copy.quantity( 1 );
			copy.pickedUp = true;
			if (!copy.collect()) Dungeon.level.drop( copy, hero.pos ).sprite.drop();
			TalentAnnounce.show( hero, Talent.CARD_UP_SLEEVE );
		}
	}

	private static boolean strengthOrUpgrade( Item item ) {
		return item instanceof dev.catailog.vanisheddungeon.items.potions.PotionOfStrength
				|| item instanceof dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
	}

	public static boolean switchable( Item item ) {
		return (item instanceof dev.catailog.vanisheddungeon.items.potions.Potion
				|| item instanceof dev.catailog.vanisheddungeon.items.scrolls.Scroll)
				&& !strengthOrUpgrade( item );
	}

	public static boolean sameKind( Item a, Item b ) {
		return a != b && a.getClass() != b.getClass() && switchable( a ) && switchable( b )
				&& (a instanceof dev.catailog.vanisheddungeon.items.potions.Potion) == (b instanceof dev.catailog.vanisheddungeon.items.potions.Potion);
	}

	public static boolean switcheroo( Hero hero, Item first, Item second ) {
		if (!sameKind( first, second )) return false;
		boolean forward = Random.Float() < switchChance( hero );
		Item from = forward ? first : second;
		Item to = forward ? second : first;
		Item gone = from.detach( hero.belongings.backpack );
		if (gone == null) return false;
		Item made = to.duplicate();
		made.quantity( 1 );
		made.pickedUp = true;
		if (!made.collect()) Dungeon.level.drop( made, hero.pos ).sprite.drop();
		GLog.i( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "switched", gone.name(), made.name() ) );
		return true;
	}

	public static boolean isChest( Heap heap ) {
		return heap != null && (heap.type == Heap.Type.CHEST || heap.type == Heap.Type.LOCKED_CHEST
				|| heap.type == Heap.Type.CRYSTAL_CHEST);
	}

	private static String kindOf( Item item ) {
		if (item instanceof Gold) return "gold";
		if (item instanceof dev.catailog.vanisheddungeon.items.weapon.Weapon) return "weapon";
		if (item instanceof dev.catailog.vanisheddungeon.items.armor.Armor) return "armor";
		if (item instanceof dev.catailog.vanisheddungeon.items.potions.Potion) return "potion";
		if (item instanceof dev.catailog.vanisheddungeon.items.scrolls.Scroll) return "scroll";
		if (item instanceof dev.catailog.vanisheddungeon.items.wands.Wand) return "wand";
		if (item instanceof dev.catailog.vanisheddungeon.items.rings.Ring) return "ring";
		if (item instanceof dev.catailog.vanisheddungeon.items.artifacts.Artifact) return "artifact";
		if (item instanceof dev.catailog.vanisheddungeon.items.food.Food) return "food";
		return "other";
	}

	private static String guess( Hero hero, Item item ) {
		int rank = rank( hero, Talent.MARKED_CARDS );
		String kind = Messages.get( GamblerTalents.class, "kind_" + kindOf( item ) );
		if (rank <= 1) return kind;
		if (rank == 2) {
			int tier = item instanceof dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon
					? ((dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon) item).tier
					: item instanceof dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon
					? ((dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon) item).tier
					: item instanceof dev.catailog.vanisheddungeon.items.armor.Armor
					? ((dev.catailog.vanisheddungeon.items.armor.Armor) item).tier : 0;
			if (tier > 0) return Messages.get( GamblerTalents.class, "kind_tier", kind, tier );
			return item.quantity() > 1 ? Messages.get( GamblerTalents.class, "kind_count", kind, item.quantity() ) : kind;
		}
		return item.trueName();
	}

	public static void peekChest( Hero hero, Heap heap ) {
		StringBuilder names = new StringBuilder();
		for (Item item : heap.items) {
			if (names.length() > 0) names.append( ", " );
			names.append( guess( hero, item ) );
		}
		GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "peeked", names.toString() ) );
	}

	public static void readFortune( Hero hero ) {
		int fortune = readFortune( fortuneCount( hero ) );
		if (fortune == 1) {
			Buff.prolong( hero, Weakness.class, 8f );
			GLog.n( Messages.get( GamblerTalents.class, "dice_bad" ) );
		} else if (fortune == 2) {
			GLog.i( Messages.get( GamblerTalents.class, "dice_nothing" ) );
		} else if (fortune <= 4) {
			boon( hero, fortune, 1 );
		} else {
			boon( hero, fortune, fortune - 3 );
		}
	}

	public static final int HEALTH = 0;
	public static final int GOLD = 1;
	public static final int ENERGY = 2;

	public static final float TEMPT_FATE_HEALTH_SHARE = 0.2f;
	public static final int TEMPT_FATE_HEALTH_MIN = 10;
	public static final int TEMPT_FATE_ENERGY_PER_TIER = 10;

	public static int temptFateHealth( Hero hero ) {
		return Math.max( TEMPT_FATE_HEALTH_MIN, Math.round( hero.HT * TEMPT_FATE_HEALTH_SHARE ) );
	}

	public static int temptFateGold() {
		return Shopkeeper.sellPrice( new PotionOfHealing() );
	}

	public static int temptFateEnergy() {
		return TEMPT_FATE_ENERGY_PER_TIER * Shopkeeper.priceTier();
	}

	public static int temptFateAmount( Hero hero, int resource ) {
		return resource == HEALTH ? temptFateHealth( hero ) : resource == GOLD ? temptFateGold() : temptFateEnergy();
	}

	public static int have( Hero hero, int resource ) {
		return resource == HEALTH ? hero.HP : resource == GOLD ? Dungeon.gold : Dungeon.energy;
	}

	//실패하면 체력이 1은 남아야 한다
	public static boolean canTemptFate( Hero hero, int resource ) {
		int amount = temptFateAmount( hero, resource );
		return resource == HEALTH ? hero.HP > amount : have( hero, resource ) >= amount;
	}

	//얻거나 잃는 양이 상점 단계마다 커지므로 대기 시간도 단계마다 늘려, 깊은 층에서 시험하는 횟수를 줄인다
	public static float temptFateCooldown() {
		return TEMPT_FATE_COOLDOWN + TEMPT_FATE_COOLDOWN_PER_TIER * (Shopkeeper.priceTier() - 1);
	}

	public static class HealthStake {
	}

	public static boolean temptFate( Hero hero, int resource ) {
		if (!canTemptFate( hero, resource )) return false;
		int amount = temptFateAmount( hero, resource );
		boolean passed = Random.Int( 2 ) == 0;
		int sign = passed ? 1 : -1;
		String shown = (passed ? "" : "-") + amount;
		int changed = amount;
		switch (resource) {
			case HEALTH:
				//실패한 쪽은 loseFixedHealth가 잃은 숫자를 띄운다
				int before = hero.HP;
				if (passed) {
					hero.HP = Math.min( hero.HT, hero.HP + amount );
					hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( hero.HP - before ), FloatingText.HEALING );
				} else {
					hero.loseFixedHealth( amount, new HealthStake() );
				}
				changed = Math.abs( hero.HP - before );
				break;
			case GOLD:
				Dungeon.gold += sign * amount;
				hero.sprite.showStatusWithIcon( passed ? CharSprite.GOLD : CharSprite.NEGATIVE, shown, FloatingText.GOLD );
				break;
			default:
				Dungeon.energy += sign * amount;
				hero.sprite.showStatusWithIcon( passed ? CharSprite.ENERGY : CharSprite.NEGATIVE, shown, FloatingText.ENERGY );
				break;
		}
		Item.updateQuickslot();
		String what = Messages.get( GamblerTalents.class, resource == HEALTH ? "res_health" : resource == GOLD ? "res_gold" : "res_energy" );
		if (passed) {
			GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "gamble_won", resource == GOLD ? Item.counted( what, changed ) : what + " " + changed ) );
		} else if (changed == 0) {
			GLog.i( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "gamble_lost_nothing", what ) );
		} else {
			GLog.n( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "gamble_lost", resource == GOLD ? Item.counted( what, changed ) : what + " " + changed ) );
		}
		return true;
	}

	public static void onPurchase( Hero hero, int price ) {
		if (hero == null) return;
		WorthEveryCoin worth = hero.buff( WorthEveryCoin.class );
		if (worth != null && hero.hasTalent( Talent.WORTH_EVERY_COIN )) worth.addSpent( price );
		if (!hero.hasTalent( Talent.BOTTOM_DEAL )) return;
		int back = Math.round( price * pick( BOTTOM_DEAL, rank( hero, Talent.BOTTOM_DEAL ) ) );
		if (back <= 0) return;
		Dungeon.gold += back;
		Item.updateQuickslot();
		TalentAnnounce.show( hero, Talent.BOTTOM_DEAL );
		GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "bottom_deal", back ) );
	}

	public static boolean omen( Hero hero, int step ) {
		if (!hero.hasTalent( Talent.OMEN_CARD )) return false;
		dev.catailog.vanisheddungeon.levels.traps.Trap trap = Dungeon.level.groundTrap( step );
		if (trap == null || trap.visible || !trap.active) return false;
		if (!lucky( hero, pick( OMEN, rank( hero, Talent.OMEN_CARD ) ) )) return false;
		Dungeon.level.discover( step );
		TalentAnnounce.show( hero, Talent.OMEN_CARD );
		GLog.w( GLog.HERO | GLog.DUNGEON, Messages.get( GamblerTalents.class, "omen", trap.name() ) );
		return true;
	}

	public static int sealPrice( Hero hero, int key ) {
		return Math.round( KEY_PRICE[key] * Math.max( 1, Dungeon.depth ) * pick( FORGED_SEAL, rank( hero, Talent.FORGED_SEAL ) ) );
	}

	public static boolean canForge( Hero hero, int key ) {
		return hero.hasTalent( Talent.FORGED_SEAL ) && Dungeon.gold >= sealPrice( hero, key );
	}

	public static boolean forge( Hero hero, int key ) {
		if (!canForge( hero, key )) return false;
		int price = sealPrice( hero, key );
		Dungeon.gold -= price;
		Item.updateQuickslot();
		TalentAnnounce.show( hero, Talent.FORGED_SEAL );
		GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "forged", price ) );
		return true;
	}

	public static boolean canAfford( Hero hero, int price ) {
		if (Dungeon.gold >= price) return true;
		if (Dungeon.gold < 0 || hero == null || !hero.hasTalent( Talent.CREDIT )) return false;
		return Dungeon.gold + Math.round( price * pick( CREDIT, rank( hero, Talent.CREDIT ) ) ) >= price;
	}

	public static void onUpgrade( Hero hero, Item upgraded ) {
		if (hero == null || !hero.hasTalent( Talent.DOUBLE_LEDGER )) return;
		if (!lucky( hero, pick( DOUBLE_LEDGER, rank( hero, Talent.DOUBLE_LEDGER ) ) )) return;
		java.util.ArrayList<Item> pool = new java.util.ArrayList<>();
		for (Item item : hero.belongings) {
			if (item != upgraded && item instanceof dev.catailog.vanisheddungeon.items.EquipableItem && item.isUpgradable()) pool.add( item );
		}
		if (pool.isEmpty()) return;
		Item other = Random.element( pool );
		other.upgrade();
		TalentAnnounce.show( hero, Talent.DOUBLE_LEDGER );
		GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "double_ledger", other.name() ) );
	}

	//재협상: 생성기 분류에 없는 물건(가방, 앙크, 폭탄 등)은 그대로 둠. 덱이 아니라 생성기 기본값을 써서
	//앞으로 나올 층의 내용이 바뀌지 않음
	public static boolean canRenegotiate() {
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			if (heap.type == Heap.Type.FOR_SALE) return true;
		}
		return false;
	}

	private static Item freshLike( Item old, Generator.Category category ) {
		if (old instanceof dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon) {
			int tier = ((dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon) old).tier;
			if (tier >= 1 && tier <= Generator.wepTiers.length) return Generator.randomUsingDefaults( Generator.wepTiers[tier - 1] );
		}
		if (old instanceof dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon) {
			int tier = ((dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon) old).tier;
			if (tier >= 1 && tier <= Generator.misTiers.length) return Generator.randomUsingDefaults( Generator.misTiers[tier - 1] );
		}
		if (old instanceof dev.catailog.vanisheddungeon.items.armor.Armor) {
			int tier = ((dev.catailog.vanisheddungeon.items.armor.Armor) old).tier;
			for (int tries = 0; tries < 100; tries++) {
				Item armor = Generator.randomUsingDefaults( category );
				if (armor instanceof dev.catailog.vanisheddungeon.items.armor.Armor
						&& ((dev.catailog.vanisheddungeon.items.armor.Armor) armor).tier == tier) {
					return armor;
				}
			}
		}
		return Generator.randomUsingDefaults( category );
	}

	public static void renegotiate() {
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			if (heap.type != Heap.Type.FOR_SALE) continue;
			Item old = heap.peek();
			int order = old == null ? -1 : Generator.Category.order( old );
			if (order < 0 || order >= Short.MAX_VALUE) continue;
			Generator.Category category = Generator.Category.values()[order / 100];
			//폭탄과 연금화처럼 정렬 순서만 빌려 쓰는 물건은 그 분류가 아니므로 그대로 둠
			if (!category.superClass.isInstance( old )) continue;
			Item fresh = freshLike( old, category );
			if (fresh == null) continue;
			fresh.cursed = false;
			fresh.cursedKnown = true;
			heap.replace( old, fresh );
			if (heap.sprite != null) heap.sprite.view( heap ).place( heap.pos );
		}
		GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "renegotiated" ) );
	}

	public static int worthCap( Hero hero ) {
		return pick( WORTH_CAP, rank( hero, Talent.WORTH_EVERY_COIN ) );
	}

	//재물의 반지 배율에 반지 하나처럼 곱해진다
	public static float lootFactor( Char who ) {
		if (!(who instanceof Hero) || !((Hero) who).hasTalent( Talent.WORTH_EVERY_COIN )) return 1f;
		WorthEveryCoin worth = who.buff( WorthEveryCoin.class );
		return worth == null ? 1f : 1f + worth.percent() / 100f;
	}

	public static int marketShards( Hero hero ) {
		return hero.hasTalent( Talent.DICE_MARKET ) ? Random.IntRange( pick( MARKET_LEAST, rank( hero, Talent.DICE_MARKET ) ), pick( MARKET_MOST, rank( hero, Talent.DICE_MARKET ) ) ) : 0;
	}

	public static int wealthBonus( Char who ) {
		if (!(who instanceof Hero) || !((Hero) who).hasTalent( Talent.DICE_MARKET )) return 0;
		dev.catailog.vanisheddungeon.items.ClassTool tool = ((Hero) who).belongings.getItem( dev.catailog.vanisheddungeon.items.ClassTool.class );
		return tool == null ? 0 : tool.level() / 2;
	}

	public static int insurance( Hero hero, int dmg ) {
		if (!hero.hasTalent( Talent.LIFE_POLICY ) || hero.HP + hero.shielding() > dmg) return dmg;
		if (Dungeon.level instanceof VaultLevel) return dmg;
		int cost = insuranceCost( hero );
		if (Dungeon.gold < cost) return dmg;
		Dungeon.gold -= cost;
		Item.updateQuickslot();
		hero.HP = Math.min( hero.HT, hero.HP + Math.round( hero.HT * INSURANCE_HEAL ) );
		TalentAnnounce.show( hero, Talent.LIFE_POLICY );
		GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "insured", cost ) );
		return 0;
	}

	public static Runnable onFakeDeath = null;

	public static boolean fakeDeath( Hero hero ) {
		if (!hero.hasTalent( Talent.FAKE_DEATH_CERT ) || hero.buff( FakeDeathCooldown.class ) != null) return false;
		Level level = Dungeon.level;
		if (level instanceof VaultLevel || level instanceof ColosseumLevel || level instanceof MiningLevel) return false;
		if (!hiddenBossFloor( level ) && (Dungeon.depth <= 1 || Dungeon.branch != 0)) return false;

		hero.HP = 1;
		hero.interrupt();
		Buff.affect( hero, FakeDeathCooldown.class, pick( FAKE_DEATH_COOLDOWN, rank( hero, Talent.FAKE_DEATH_CERT ) ) );
		GLog.w( Messages.get( GamblerTalents.class, "fake_death" ) );
		if (onFakeDeath != null) {
			onFakeDeath.run();
		} else {
			//보스를 치우는 일은 그 보스가 행동하는 도중일 수 있어 층을 옮기기 직전에 한다
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					leaveAfterFakeDeath();
				}
			} );
		}
		return true;
	}

	//숨겨진 보스층이나 숨겨진 보스와 싸우는 중이면 이전 층 대신 그 보스를 이긴 뒤의 출구로 나간다
	private static boolean hiddenBossFloor( Level level ) {
		return level instanceof IasonLevel || level instanceof PangaionLevel || level instanceof SisyphusLevel
				|| level instanceof MoiraiLevel || level instanceof AionLevel || Smintheus.fightActive();
	}

	//숨겨진 보스와의 싸움은 포기한 것으로 끝내고, 잠긴 보스층은 보스전을 처음부터 다시 하도록 새로 짓는다
	private static void leaveAfterFakeDeath() {
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		int depth = Dungeon.depth;

		if (level instanceof IasonLevel || level instanceof PangaionLevel) {
			LevelTransition exit;
			if (level instanceof IasonLevel) {
				if (Iason.fightActive()) Iason.endFightForGood();
				exit = level.getTransition( LevelTransition.Type.REGULAR_EXIT );
			} else {
				if (Pangaion.fightActive()) Pangaion.endFightForGood();
				exit = level.getTransition( LevelTransition.Type.BRANCH_ENTRANCE );
			}
			level.unseal();
			TalentAnnounce.later( Talent.FAKE_DEATH_CERT, exit.destDepth );
			level.activateTransition( hero, exit );
			return;
		}

		int toDepth = depth - 1, toBranch = 0, toPos = -2;
		if (level instanceof MoiraiLevel) {
			toDepth = depth;
			toPos = ((MoiraiLevel) level).returnCell();
			if (Moirai.fightActive()) Moirai.endFightForGood();
		} else if (level instanceof AionLevel) {
			toDepth = depth;
			toBranch = ((AionLevel) level).returnBranch();
			toPos = ((AionLevel) level).returnCell();
			if (Aion.fightActive()) Aion.endFightForGood();
		} else if (level instanceof SisyphusLevel) {
			if (Sisyphus.fightActive()) Sisyphus.endFightForGood();
		} else if (Smintheus.fightActive()) {
			Smintheus.endFightForGood();
		} else if (level.locked) {
			InterlevelScene.resetLeftLevel = true;
		}

		TalentAnnounce.later( Talent.FAKE_DEATH_CERT, toDepth );
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = toDepth;
		InterlevelScene.returnBranch = toBranch;
		InterlevelScene.returnPos = toPos;
		Game.switchScene( InterlevelScene.class );
	}

	//되살아난 체력이 쓰러지기 전보다 많을 수 있어 체력만 보아서는 알 수 없음
	public static void onFallen( Hero hero ) {
		BoldBet vow = hero.buff( BoldBet.class );
		if (vow != null) vow.lose();
	}

	public static void onHealthLost( Hero hero, int hpBefore ) {
		BoldBet vow = hero.buff( BoldBet.class );
		if (vow != null && hero.HP < hpBefore) vow.lose();
		else if (vow != null) vow.look();
	}

	public static class LosingStreak extends Buff {
		@Override
		public int talentIcon() {
			return Talent.LOSING_STREAK.icon();
		}


		{
			type = buffType.POSITIVE;
		}

		private int misses = 0;

		public void miss() {
			misses = Math.min( STREAK_MAX, misses + 1 );
			BuffIndicator.refreshHero();
		}

		public float bonus( Hero hero ) {
			return misses * pick( STREAK_STEP, hero.pointsInTalent( Talent.LOSING_STREAK ) );
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( misses );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", misses, STREAK_MAX, Math.round( bonus( (Hero) target ) * 100 ) );
		}

		private static final String MISSES = "misses";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( MISSES, misses );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			misses = bundle.getInt( MISSES );
		}
	}

	public static class TableRead extends Buff {

		{
			type = buffType.NEGATIVE;
		}

		@Override
		public int talentIcon() {
			return Talent.READ_THE_TABLE.icon();
		}


		@Override
		public int icon() {
			return BuffIndicator.MARK;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( (pick( SEE_THROUGH, Dungeon.hero.pointsInTalent( Talent.READ_THE_TABLE ) ) - 1f) * 100 ) );
		}
	}

	public static int bloodLoss( Hero hero ) {
		return Math.max( 1, Math.round( hero.HT * BLOOD_LOSS ) );
	}

	public static class Wager extends Buff {
		@Override
		public int talentIcon() {
			return Talent.BLOOD_STAKES.icon();
		}

		{
			type = buffType.POSITIVE;
		}

		private int enemy = -1;
		private int turns = 0;
		private int depth = -1;
		private int branch = 0;

		public void set( Mob mob ) {
			enemy = mob.id();
			turns = BLOOD_TURNS;
			depth = Dungeon.depth;
			branch = Dungeon.branch;
			BuffIndicator.refreshHero();
		}

		private Char enemyChar() {
			Actor found = Actor.findById( enemy );
			return found instanceof Char ? (Char) found : null;
		}

		public boolean on( Char mob ) {
			return mob.id() == enemy;
		}

		public void win() {
			Hero hero = (Hero) target;
			int gold = bloodGold( hero ) * Math.max( 1, Dungeon.depth );
			Dungeon.gold += gold;
			GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "wager_won", gold ) );
			hero.sprite.showStatusWithIcon( CharSprite.GOLD, Integer.toString( gold ), FloatingText.GOLD );
			detach();
		}

		@Override
		public boolean act() {
			//스쿨드가 그 층을 떠나면 서약을 지키지 못한 것으로 친다
			boolean left = Dungeon.depth != depth || Dungeon.branch != branch;
			if (!left) {
				Char mob = enemyChar();
				if (mob == null || !mob.isAlive()) {
					detach();
					return true;
				}
				turns--;
				if (turns > 0) {
					BuffIndicator.refreshHero();
					spend( TICK );
					return true;
				}
			}
			Hero hero = (Hero) target;
			detach();
			int lost = hero.loseFixedHealth( bloodLoss( hero ), this );
			if (lost > 0) GLog.n( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "wager_lost", lost ) );
			else GLog.i( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "wager_lost_nothing" ) );
			if (!hero.isAlive()) {
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "ondeath" ) );
			}
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( turns );
		}

		@Override
		public String desc() {
			Char mob = enemyChar();
			return Messages.get( this, "desc", mob == null ? "" : mob.name(), turns,
					bloodGold( (Hero) target ) * Math.max( 1, Dungeon.depth ), Math.round( BLOOD_LOSS * 100 ) );
		}

		private static final String ENEMY = "enemy";
		private static final String TURNS = "turns";
		private static final String DEPTH = "depth";
		private static final String BRANCH = "branch";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( ENEMY, enemy );
			bundle.put( TURNS, turns );
			bundle.put( DEPTH, depth );
			bundle.put( BRANCH, branch );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			enemy = bundle.getInt( ENEMY );
			turns = bundle.getInt( TURNS );
			//옛 세이브는 서약을 건 층을 모르므로 지금 층으로 친다
			depth = bundle.contains( DEPTH ) ? bundle.getInt( DEPTH ) : Dungeon.depth;
			branch = bundle.contains( BRANCH ) ? bundle.getInt( BRANCH ) : Dungeon.branch;
		}
	}

	public static class BigPlay extends Buff {
		@Override
		public int talentIcon() {
			return Talent.BIG_PLAY.icon();
		}

		{
			type = buffType.POSITIVE;
		}

		private int enemies = 0;

		public int enemies() {
			return enemies;
		}

		public void count() {
			int n = 0;
			for (Mob mob : Dungeon.level.mobs) {
				if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive() && Dungeon.level.heroFOV[mob.pos]) n++;
			}
			n = Math.min( CROWD_MAX, n );
			if (n != enemies) {
				enemies = n;
				BuffIndicator.refreshHero();
			}
		}

		@Override
		public boolean act() {
			if (!((Hero) target).hasTalent( Talent.BIG_PLAY )) {
				detach();
				return true;
			}
			count();
			spend( TICK );
			return true;
		}

		private int percent() {
			return Math.round( enemies * pick( BIG_PLAY, rank( (Hero) target, Talent.BIG_PLAY ) ) * 100 );
		}

		@Override
		public int icon() {
			return enemies > 0 ? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}

		@Override
		public String iconTextDisplay() {
			return "+" + percent() + "%";
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", enemies, CROWD_MAX, percent() );
		}
	}

	//없어진 보증금 특성으로 맡긴 금화가 남은 세이브에서만 불러와진다. 이름을 바꾸면 그 금화를 불러오지 못한다
	public static class Deposit extends Buff {
		{
			revivePersists = true;
		}

		private int amount = 0;

		@Override
		public boolean act() {
			if (amount > 0) {
				Dungeon.gold += amount;
				Item.updateQuickslot();
				GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "deposit_returned", amount ) );
			}
			detach();
			return true;
		}

		private static final String AMOUNT = "amount";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( AMOUNT, amount );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			amount = bundle.getInt( AMOUNT );
		}
	}

	public static class WorthEveryCoin extends Buff {
		@Override
		public int talentIcon() {
			return Talent.WORTH_EVERY_COIN.icon();
		}

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		private int spent = 0;

		public int spent() {
			return spent;
		}

		public void addSpent( int gold ) {
			if (gold <= 0) return;
			spent += gold;
			BuffIndicator.refreshHero();
		}

		public int percent() {
			return Math.min( spent / WORTH_GOLD_STEP, worthCap( (Hero) target ) );
		}

		@Override
		public int icon() {
			return ((Hero) target).hasTalent( Talent.WORTH_EVERY_COIN ) ? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}

		@Override
		public String iconTextDisplay() {
			return "+" + percent() + "%";
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", spent, percent(), worthCap( (Hero) target ) );
		}

		private static final String SPENT = "spent";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( SPENT, spent );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			spent = bundle.getInt( SPENT );
		}
	}

	public static class BoldBet extends Buff {
		@Override
		public int talentIcon() {
			return Talent.BOLD_BET.icon();
		}

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		public static final int GOLD = 0;
		public static final int UPGRADE = 1;
		public static final int STRENGTH = 2;

		private int kind = GOLD;
		private int amount = 0;
		private int floor = 0;
		private int stage = 0;
		private int health = 0;
		private boolean over = false;

		public void set( int kind, int amount, int floor ) {
			this.kind = kind;
			this.amount = amount;
			this.floor = floor;
			this.stage = 0;
			this.health = ((Hero) target).HP;
			BuffIndicator.refreshHero();
		}

		public void look() {
			if (over) return;
			Hero hero = (Hero) target;
			//최대 체력이 줄어 함께 깎인 것은 다친 것이 아님
			if (hero.HP < health && hero.HP < hero.HT) {
				lose();
			} else {
				health = hero.HP;
			}
		}

		public void onFloor( int depth ) {
			look();
			if (over) return;
			//금고와 투기장은 층을 옮긴 것으로 치지 않음. 나왔을 때와 이어 할 때는 있던 층 그대로임
			if (Dungeon.level instanceof VaultLevel || Dungeon.level instanceof ColosseumLevel
					|| (depth == floor + stage && Dungeon.branch == 0)) {
				return;
			}
			if (depth == floor + 1 && stage == 0) {
				stage = 1;
				BuffIndicator.refreshHero();
			} else if (depth == floor + 2 && stage == 1) {
				win();
			} else {
				lose();
			}
		}

		public void win() {
			if (over) return;
			over = true;
			Hero hero = (Hero) target;
			if (kind == GOLD) {
				int gold = Math.round( amount * boldGold( hero ) );
				Dungeon.gold += gold;
				Item.updateQuickslot();
				GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "bold_won_gold", gold ) );
			} else {
				Item back = kind == UPGRADE ? new dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade()
						: new dev.catailog.vanisheddungeon.items.potions.PotionOfStrength();
				//돌려줄 것은 배낭에 넣기 전에 셈. 넣으면 기존 것과 합쳐지기 때문
				int count = amount + (Random.Float() < boldItem( hero ) ? 1 : 0);
				back.quantity( count );
				back.identify();
				String name = back.name();
				//층을 옮기는 중에는 더미에 그림이 없다
				if (!back.collect()) Dungeon.level.drop( back, hero.pos );
				GLog.p( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "bold_won_item", Item.counted( name, count ) ) );
			}
			TalentAnnounce.later( Talent.BOLD_BET );
			detach();
		}

		public String vowText() {
			return kind == GOLD ? Messages.get( GamblerTalents.class, "bold_gold", amount )
					: Messages.get( GamblerTalents.class, kind == UPGRADE ? "bold_upgrade" : "bold_strength", amount );
		}

		public void lose() {
			if (over) return;
			over = true;
			GLog.n( GLog.ITEM | GLog.HERO, Messages.get( GamblerTalents.class, "bold_lost" ) );
			detach();
		}

		@Override
		public boolean act() {
			look();
			spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( stage );
		}

		@Override
		public String desc() {
			Hero hero = (Hero) target;
			return Messages.get( this, "desc", vowText(), floor + 2 );
		}

		private static final String KIND = "kind";
		private static final String AMOUNT = "amount";
		private static final String FLOOR = "floor";
		private static final String STAGE = "stage";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( KIND, kind );
			bundle.put( AMOUNT, amount );
			bundle.put( FLOOR, floor );
			bundle.put( STAGE, stage );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			kind = bundle.getInt( KIND );
			amount = bundle.getInt( AMOUNT );
			floor = bundle.getInt( FLOOR );
			stage = bundle.getInt( STAGE );
		}
	}

	public static class FakeDeathCooldown extends FlavourBuff {
		@Override
		public int talentIcon() {
			return Talent.FAKE_DEATH_CERT.icon();
		}

		@Override
		public boolean greyTalentIcon() {
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, visualcooldown() / pick( FAKE_DEATH_COOLDOWN, rank( Dungeon.hero, Talent.FAKE_DEATH_CERT ) ) );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns() );
		}
	}
}

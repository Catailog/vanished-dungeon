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

import dev.catailog.vanisheddungeon.levels.CityLevel;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.abilities.Ratmogrify;
import dev.catailog.vanisheddungeon.actors.mobs.BarrelMimic;
import dev.catailog.vanisheddungeon.actors.mobs.Bat;
import dev.catailog.vanisheddungeon.actors.mobs.BottleCrab;
import dev.catailog.vanisheddungeon.actors.mobs.Brute;
import dev.catailog.vanisheddungeon.actors.mobs.Crab;
import dev.catailog.vanisheddungeon.actors.mobs.DM100;
import dev.catailog.vanisheddungeon.actors.mobs.DM200;
import dev.catailog.vanisheddungeon.actors.mobs.DriftingTome;
import dev.catailog.vanisheddungeon.actors.mobs.DrunkDwarf;
import dev.catailog.vanisheddungeon.actors.mobs.EarthenTotemist;
import dev.catailog.vanisheddungeon.actors.mobs.Elemental;
import dev.catailog.vanisheddungeon.actors.mobs.EmptyArmor;
import dev.catailog.vanisheddungeon.actors.mobs.Eye;
import dev.catailog.vanisheddungeon.actors.mobs.FlamePriest;
import dev.catailog.vanisheddungeon.actors.mobs.Gastar;
import dev.catailog.vanisheddungeon.levels.IasonLevel;
import dev.catailog.vanisheddungeon.levels.MoiraiLevel;
import dev.catailog.vanisheddungeon.levels.PandoraLevel;
import dev.catailog.vanisheddungeon.levels.SisyphusLevel;
import dev.catailog.vanisheddungeon.actors.mobs.Ghoul;
import dev.catailog.vanisheddungeon.actors.mobs.Gnoll;
import dev.catailog.vanisheddungeon.actors.mobs.Golem;
import dev.catailog.vanisheddungeon.actors.mobs.Guard;
import dev.catailog.vanisheddungeon.actors.mobs.Hercules;
import dev.catailog.vanisheddungeon.actors.mobs.InvisibleCloak;
import dev.catailog.vanisheddungeon.actors.mobs.LavaCrab;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.MoltenFigure;
import dev.catailog.vanisheddungeon.actors.mobs.Monk;
import dev.catailog.vanisheddungeon.actors.mobs.Necromancer;
import dev.catailog.vanisheddungeon.actors.mobs.Quartermaster;
import dev.catailog.vanisheddungeon.actors.mobs.QuartzBolas;
import dev.catailog.vanisheddungeon.actors.mobs.QuartzGolem;
import dev.catailog.vanisheddungeon.actors.mobs.Rat;
import dev.catailog.vanisheddungeon.actors.mobs.RipperDemon;
import dev.catailog.vanisheddungeon.actors.mobs.Scorpio;
import dev.catailog.vanisheddungeon.actors.mobs.Searchlight;
import dev.catailog.vanisheddungeon.actors.mobs.Shaman;
import dev.catailog.vanisheddungeon.actors.mobs.Skeleton;
import dev.catailog.vanisheddungeon.actors.mobs.Slime;
import dev.catailog.vanisheddungeon.actors.mobs.SmokeSpirit;
import dev.catailog.vanisheddungeon.actors.mobs.Snake;
import dev.catailog.vanisheddungeon.actors.mobs.Spinner;
import dev.catailog.vanisheddungeon.actors.mobs.SpoolRat;
import dev.catailog.vanisheddungeon.actors.mobs.StillGolem;
import dev.catailog.vanisheddungeon.actors.mobs.StrawDummy;
import dev.catailog.vanisheddungeon.actors.mobs.Succubus;
import dev.catailog.vanisheddungeon.actors.mobs.Swarm;
import dev.catailog.vanisheddungeon.actors.mobs.Thief;
import dev.catailog.vanisheddungeon.actors.mobs.Warlock;
import dev.catailog.vanisheddungeon.actors.mobs.WatersacToad;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.ImpShopkeeper;
import dev.catailog.vanisheddungeon.items.FakeKingsCrown;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Shopkeeper;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.journal.DocumentPage;
import dev.catailog.vanisheddungeon.items.journal.VanishedHintPage;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;

public class AscensionChallenge extends Buff {

	private static HashMap<Class<?extends Mob>, Float> modifiers = new HashMap<>();
	static {
		modifiers.put(Rat.class,            10f);
		modifiers.put(Snake.class,          9f);
		modifiers.put(Gnoll.class,          9f);
		modifiers.put(Swarm.class,          8.5f);
		modifiers.put(Crab.class,           8f);
		modifiers.put(Slime.class,          8f);

		modifiers.put(Skeleton.class,       5f);
		modifiers.put(Thief.class,          5f);
		modifiers.put(DM100.class,          4.5f);
		modifiers.put(Guard.class,          4f);
		modifiers.put(Necromancer.class,    4f);

		modifiers.put(Bat.class,            2.5f);
		modifiers.put(Brute.class,          2.25f);
		modifiers.put(Shaman.class,         2.25f);
		modifiers.put(Spinner.class,        2f);
		modifiers.put(DM200.class,          2f);

		modifiers.put(Ghoul.class,          1.67f);
		modifiers.put(Elemental.class,      1.67f);
		modifiers.put(Warlock.class,        1.5f);
		modifiers.put(Monk.class,           1.5f);
		modifiers.put(Golem.class,          1.33f);

		modifiers.put(RipperDemon.class,    1.2f);
		modifiers.put(Succubus.class,       1.2f);
		modifiers.put(Eye.class,            1.1f);
		modifiers.put(Scorpio.class,        1.1f);

		//다른 갈래 지역의 몬스터는 그 층에서 대신하는 원작 몬스터와 같은 배율
		modifiers.put(EmptyArmor.class,     5f);
		modifiers.put(DriftingTome.class,   5f);
		modifiers.put(SpoolRat.class,       5f);
		modifiers.put(Searchlight.class,    4.5f);
		modifiers.put(StrawDummy.class,     4f);
		modifiers.put(Quartermaster.class,  4f);

		modifiers.put(QuartzGolem.class,    2.5f);
		modifiers.put(Gastar.class,         2.25f);
		modifiers.put(QuartzBolas.class,    2.25f);
		modifiers.put(EarthenTotemist.class, 2f);
		modifiers.put(Hercules.class,       2f);

		modifiers.put(InvisibleCloak.class, 1.67f);
		modifiers.put(BottleCrab.class,     1.67f);
		modifiers.put(BarrelMimic.class,    1.5f);
		modifiers.put(StillGolem.class,     1.5f);
		modifiers.put(DrunkDwarf.class,     1.33f);

		modifiers.put(SmokeSpirit.class,    1.2f);
		modifiers.put(LavaCrab.class,       1.1f);
		modifiers.put(WatersacToad.class,   1.1f);
		modifiers.put(MoltenFigure.class,   1.1f);
		modifiers.put(FlamePriest.class,    1.1f);
	}

	//물려받은 클래스는 가장 가까운 조상의 배율을 씀: 불꽃 사제는 사령술사의 4배가 아니라 자기 배율
	private static Float tableModifier( Char ch ){
		for (Class<?> c = ch.getClass(); c != null && c != Mob.class; c = c.getSuperclass()){
			Float mod = modifiers.get( c );
			if (mod != null) return mod;
		}
		return null;
	}

	public static float statModifier(Char ch){
		if (Dungeon.hero == null || Dungeon.hero.buff(AscensionChallenge.class) == null){
			return 1;
		}

		if (ch instanceof Ratmogrify.TransmogRat){
			ch = ((Ratmogrify.TransmogRat) ch).getOriginal();
		}

		if (ch.buff(AscensionBuffBlocker.class) != null){
			return 1f;
		}

		Float mod = tableModifier( ch );
		return mod == null ? 1 : mod;
	}

	public static int AscensionCorruptResist(Mob m){
		//default to just using their EXP value if no ascent challenge is happening
		if (Dungeon.hero.buff(AscensionChallenge.class) == null){
			return m.EXP;
		}

		if (m instanceof Ratmogrify.TransmogRat){
			m = ((Ratmogrify.TransmogRat) m).getOriginal();
		}

		if (m.buff(AscensionBuffBlocker.class) != null){
			return m.EXP;
		}

		if (m instanceof RipperDemon){
			return 10; //reduced due to their numbers
		} else if (m instanceof Ghoul){
			return 7; //half of 13, rounded up
		} else if (tableModifier( m ) != null){
			return Math.max(13, m.EXP); //same exp as an eye
		}
		return m.EXP;
	}

	{
		revivePersists = true;
	}

	public void onLevelSwitch(){
		if (Dungeon.level instanceof IasonLevel || Dungeon.level instanceof SisyphusLevel
				|| Dungeon.level instanceof MoiraiLevel || Dungeon.level instanceof PandoraLevel) return;

		if (Dungeon.depth < Statistics.highestAscent){
			Statistics.highestAscent = Dungeon.depth;
			justAscended = true;
			if (Dungeon.bossLevel()){
				Dungeon.hero.buff(Hunger.class).satisfy(Hunger.STARVING);
				Buff.affect(Dungeon.hero, Healing.class).setHeal(Dungeon.hero.HT, 0, 20);
			} else {
				//doors locked by the hero are reset, to prevent blocking out enemies
				for (int i = 0; i < Dungeon.level.length(); i++){
					if (Dungeon.level.map[i] == Terrain.HERO_LKD_DR){
						Level.set(i, Terrain.DOOR, Dungeon.level);
					}
				}

				//clears any existing mobs from the level and adds one initial one
				//this helps balance difficulty between levels with lots of mobs left, and ones with few
				for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
					if (!mob.reset()) {
						Dungeon.level.mobs.remove( mob );
					}
				}
				Dungeon.level.spawnMob(12);

			}
		}
		if (Statistics.highestAscent < 20){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (!(m instanceof Shopkeeper)) continue;
				if (m instanceof ImpShopkeeper || m instanceof GorgonMerchant) continue;

				if (Dungeon.depth == GorgonMerchant.gorgonFloor() && !gorgonGone){
					GorgonMerchant gorgon = new GorgonMerchant();
					gorgon.pos = m.pos;
					Dungeon.level.mobs.remove(m);
					Dungeon.level.mobs.add(gorgon);
					GorgonMerchant.convertToGorgonStock(gorgon);
				} else {
					((Shopkeeper) m).flee();
				}
			}
		}

		FakeKingsCrown.stockImpShop();

		dropVanishedPage();

	}

	private boolean gorgonGone = false;

	public void gorgonGone(){
		gorgonGone = true;
	}

	public boolean isGorgonGone(){
		return gorgonGone;
	}

	private boolean vanishedPageDropped = false;
	private int vanishedHintFloor = -1;

	private Document resolveActiveHintDoc(){
		Document first = Document.HIDDEN_BOSS_HINTS[0];
		if (!first.allPagesFound()) return first;

		Document active = Document.activeHintBoss();
		if (active != null && !active.allPagesFound()) return active;

		ArrayList<Document> remaining = new ArrayList<>();
		for (int i = 1; i < Document.HIDDEN_BOSS_HINTS.length; i++){
			if (!Document.HIDDEN_BOSS_HINTS[i].allPagesFound()){
				remaining.add(Document.HIDDEN_BOSS_HINTS[i]);
			}
		}
		if (remaining.isEmpty()) return null;

		Document chosen = Random.element(remaining);
		Document.setActiveHintBoss(chosen);
		return chosen;
	}

	private void dropVanishedPage(){
		if (vanishedPageDropped) return;

		Document activeDoc = resolveActiveHintDoc();
		if (activeDoc == null) return;

		String nextPage = null;
		for (String page : activeDoc.pageNames()){
			if (!activeDoc.isPageFound(page)){
				nextPage = page;
				break;
			}
		}
		if (nextPage == null) return;

		int targetFloor;
		if (activeDoc == Document.HIDDEN_BOSS_HINTS[0] && nextPage.equals(Document.VANISHED_GORGON_HINT_1)){
			targetFloor = 24;
		} else {
			if (vanishedHintFloor == -1){
				vanishedHintFloor = Random.IntRange(1, 24);
			}
			targetFloor = vanishedHintFloor;
		}

		if (Dungeon.depth != targetFloor) return;
		//출입구가 없는 층에는 떨어뜨릴 자리가 없으니, 이 깊이에 다시 들어올 때로 미룬다
		if (Dungeon.level.transitions.isEmpty()) return;

		int cell = Dungeon.level.exit();
		int dropCell = -1;
		for (int i : PathFinder.NEIGHBOURS8){
			int c = cell + i;
			if (Dungeon.level.passable[c] && Dungeon.level.heaps.get(c) == null){
				dropCell = c;
				break;
			}
		}
		if (dropCell == -1) dropCell = cell;

		DocumentPage page = VanishedHintPage.pageForDoc(activeDoc);
		page.page(nextPage);
		Dungeon.level.drop(page, dropCell);
		vanishedPageDropped = true;
	}

	private static final String GORGON_GONE = "gorgon_gone";
	private static final String VANISHED_PAGE_DROPPED = "vanished_page_dropped";
	private static final String VANISHED_HINT_FLOOR   = "vanished_hint_floor";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GORGON_GONE, gorgonGone);
		bundle.put(VANISHED_PAGE_DROPPED, vanishedPageDropped);
		bundle.put(VANISHED_HINT_FLOOR, vanishedHintFloor);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		gorgonGone = bundle.getBoolean(GORGON_GONE);
		vanishedPageDropped = bundle.getBoolean(VANISHED_PAGE_DROPPED);
		vanishedHintFloor = bundle.contains(VANISHED_HINT_FLOOR) ? bundle.getInt(VANISHED_HINT_FLOOR) : -1;
	}

	//messages at boss levels only trigger on first ascent
	private boolean justAscended = false;

	private static boolean gorgonWaits(){
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof GorgonMerchant) return true;
		}
		return false;
	}

	public void saySwitch(){
		if (Dungeon.bossLevel()){
			if (justAscended) {
				GLog.p(Messages.get(this, "break"));
				for (Char ch : Actor.chars()){
					if (ch instanceof DriedRose.GhostHero){
						((DriedRose.GhostHero) ch).sayAppeared();
					}
				}
			}
		} else {
			if (Dungeon.depth == 1){
				GLog.p(Messages.get(this, "almost"));
			}
		}
		if (Legacy.active( Legacy.Upgrade.GORGON_FLOOR ) > 0 && gorgonWaits()){
			GLog.w(GLog.DUNGEON, Messages.get(this, "gorgon_floor"));
		}
		if (Legacy.active( Legacy.Upgrade.MOIRAI_FLOOR ) > 0
				&& Dungeon.level instanceof CityLevel && ((CityLevel) Dungeon.level).fateWaits()){
			GLog.w(GLog.DUNGEON, Messages.get(this, "moirai_floor"));
		}
		justAscended = false;
	}

	@Override
	public int icon() {
		return BuffIndicator.AMULET;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc");
	}

	//chars with this buff are not boosted by the ascension challenge
	public static class AscensionBuffBlocker extends Buff{};
}

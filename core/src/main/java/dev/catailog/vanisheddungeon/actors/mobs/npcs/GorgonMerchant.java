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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.ArmoredStatue;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.GorgonMonocle;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ScaleArmor;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRetribution;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.GorgonMerchantSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedList;

public class GorgonMerchant extends Shopkeeper {

	{
		spriteClass = GorgonMerchantSprite.class;
	}

	private static final int[] CANDIDATE_FLOORS = {6, 11, 16};

	//이번 판에서 어느 지역 경계 층의 상점 주인이 남을지 정함. 첫 후보 층 기준 시드라
	//따로 저장하지 않아도 판 내내 같음. 던전 시드가 같으면 항상 같은 선택.
	public static int gorgonFloor(){
		Random.pushGenerator(Dungeon.seedForDepth(CANDIDATE_FLOORS[0], 0));
			int floor = CANDIDATE_FLOORS[Random.Int(CANDIDATE_FLOORS.length)];
		Random.popGenerator();
		return floor;
	}

	public static boolean satisfyCondition(){
		Hero hero = Dungeon.hero;
		if (hero == null) return false;
		AscensionChallenge ascent = hero.buff(AscensionChallenge.class);
		if (ascent != null && ascent.isGorgonGone()) return false;

		Amulet.beginAscension(hero);
		ScrollOfRetribution scroll = new ScrollOfRetribution();
		scroll.identify(false);
		if (!scroll.collect()) Dungeon.level.drop(scroll, hero.pos).sprite.drop();
		return true;
	}

	private static final int STOCK_SIZE = 20;
	private static final int STRONGER_ARMOR_LEVEL = 2;

	public static boolean[] fightRoom(){
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof GorgonMerchant && ((GorgonMerchant) m).revealed && m.isAlive()){
				return ((GorgonMerchant) m).shopZone();
			}
		}
		return null;
	}

	public static boolean holds(Char ch){
		boolean[] room = fightRoom();
		return room != null && room[ch.pos];
	}

	private static boolean isDoor(int terrain){
		return terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR
				|| terrain == Terrain.LOCKED_DOOR || terrain == Terrain.HERO_LKD_DR;
	}

	//문을 건너지 않고 fromPos에서 걸어서 닿는 방의 실제 내부.
	//거리 제한 flood fill과 달리 방 자체의 벽과 문에서 알아서 멈추고 바깥으로 새지 않음.
	//Room 객체도 필요 없음(세이브 후 불러오면 사라지는 객체라서).
	private static boolean[] roomInterior(int fromPos){
		boolean[] mask = Dungeon.level.passable.clone();
		for (int i = 0; i < mask.length; i++){
			if (isDoor(Dungeon.level.map[i])){
				mask[i] = false;
			}
		}
		PathFinder.buildDistanceMap(fromPos, mask);
		boolean[] interior = new boolean[Dungeon.level.length()];
		for (int i = 0; i < interior.length; i++){
			interior[i] = PathFinder.distance[i] < Integer.MAX_VALUE;
		}
		return interior;
	}

	//이 상점 주인이 파는 것을 티어 5 무기 20개로 교체. 여러 번 불러도 안전함.
	//같은 시드로 같은 칸을 다시 굴리므로 호출이 반복돼도(예: 영웅이 이 층에 있는 동안
	//층 전환마다) 흔들리지 않고 같은 결과가 나옴.
	public static void convertToGorgonStock(Shopkeeper keeper){
		boolean[] interior = roomInterior(keeper.pos);

		ArrayList<Integer> saleCells = new ArrayList<>();
		for (int i = 0; i < interior.length; i++){
			if (interior[i]){
				Heap heap = Dungeon.level.heaps.get(i);
				if (heap != null && heap.type == Heap.Type.FOR_SALE){
					if (saleCells.size() < STOCK_SIZE) saleCells.add(i);
					heap.destroy();
				}
			}
		}
		for (int i = 0; i < interior.length && saleCells.size() < STOCK_SIZE; i++){
			if (i != keeper.pos
					&& interior[i]
					&& Dungeon.level.heaps.get(i) == null
					&& Actor.findChar(i) == null){
				saleCells.add(i);
			}
		}

		Random.pushGenerator(Dungeon.seedCurDepth());
			for (int cell : saleCells){
				MeleeWeapon weapon = (MeleeWeapon) Generator.random(Generator.wepTiers[4]);
				weapon.enchant(null);
				weapon.cursed = false;
				weapon.level(0);
				weapon.identify(false);
				Dungeon.level.drop(weapon, cell).type = Heap.Type.FOR_SALE;
			}
		Random.popGenerator();
	}

	private boolean revealed = false;
	private boolean statuesSpawned = false;

	private int[] doorCells = new int[0];
	private int[] doorTerrain = new int[0];

	{
		properties.add(Property.BOSS);
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return revealed || super.isInvulnerable(effect);
	}

	//Shopkeeper.damage()가 Char.damage()를 통째로 덮어씀(processHarm()으로 바로 가고
	//isInvulnerable() 검사가 전혀 없음). 그래서 정체가 드러난 뒤에는 super.damage()를 못 부름.
	//다른 무적 캐릭터에게 Char.damage()가 띄우는 무적 문구를 똑같이 직접 띄움(DwarfKing 참고).
	//이 보스만 쓰는 GLog 한 줄은 따로 두지 않음.
	@Override
	public void damage(int dmg, Object src) {
		if (!revealed) return;
		if (isAlive() && dmg >= 0){
			sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
		}
	}

	@Override
	public boolean add(Buff buff) {
		if (buff.type == Buff.buffType.NEGATIVE) return false;
		return super.add(buff);
	}

	@Override
	public void flee() {}

	@Override
	public boolean comesBackFromChasms() {
		return true;
	}

	private boolean[] shopZone(){
		return roomInterior(pos);
	}

	public boolean inShop(int cell){
		return shopZone()[cell];
	}

	public boolean revealed(){
		return revealed;
	}

	@Override
	public boolean holdsGround() {
		return !revealed;
	}

	//도감에 보여 줄 사본 전용. 실제 전투 준비는 revealAndFight()가 함
	public void showTrueForm(){
		revealed = true;
	}

	//불러온 판과 도감에서는 처음부터 정체를 드러낸 그림이다
	@Override
	public CharSprite sprite(){
		CharSprite sprite = super.sprite();
		if (revealed && sprite instanceof GorgonMerchantSprite) ((GorgonMerchantSprite) sprite).reveal();
		return sprite;
	}

	@Override
	public String name(){
		return revealed ? Messages.get(this, "name") : Messages.get(Shopkeeper.class, "name");
	}

	@Override
	public String description(){
		return revealed ? Messages.get(this, "desc") : Messages.get(Shopkeeper.class, "desc");
	}

	@Override
	public boolean interact(Char c) {
		if (revealed) return true;
		return super.interact(c);
	}

	public void revealAndFight(){
		if (revealed) return;
		revealed = true;

		Document.unlock(Document.GORGON_MERCHANT_HINTS);
		Legacy.onHiddenBossMet(GorgonMerchant.class);

		if (sprite instanceof GorgonMerchantSprite){
			((GorgonMerchantSprite) sprite).reveal();
			CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 10);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
		}

		alignment = Alignment.ENEMY;

		boolean[] interior = shopZone();
		ArrayList<MeleeWeapon> weapons = new ArrayList<>();
		ArrayList<Integer> origins = new ArrayList<>();
		for (Heap heap : new ArrayList<>(Dungeon.level.heaps.valueList())){
			if (!interior[heap.pos]) continue;
			for (Item item : new LinkedList<>(heap.items)){
				if (item instanceof MeleeWeapon){
					heap.items.remove(item);
					weapons.add((MeleeWeapon) item);
					origins.add(heap.pos);
				}
			}
			if (heap.items.isEmpty()){
				heap.destroy();
			} else if (heap.type == Heap.Type.FOR_SALE){
				heap.type = Heap.Type.HEAP;
			}
		}

		wallInDoors(interior);

		int totalHT = 0;
		ArrayList<Integer> taken = new ArrayList<>();
		for (int i = 0; i < weapons.size(); i++){
			int cell = statueCell(origins.get(i), interior, taken);
			if (cell == -1){
				Dungeon.level.drop(weapons.get(i), origins.get(i));
				continue;
			}
			taken.add(cell);

			LinkedStatue statue = new LinkedStatue();
			statue.pos = cell;
			statue.levelGenStatue = false;
			statue.setWeapon(weapons.get(i));
			Armor armor = new ScaleArmor();
			armor.cursed = false;
			armor.identify(false);
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) armor.level(STRONGER_ARMOR_LEVEL);
			statue.setArmor(armor);
			statue.state = statue.HUNTING;
			statue.link(this);
			GameScene.add(statue);
			totalHT += statue.HT;
		}

		statuesSpawned = true;
		HT = Math.max(totalHT, 1);
		syncHealthToStatues();
		BossHealthBar.assignBoss(this);
		yell(Messages.get(this, "intro"));
		GLog.w(GLog.NPC | GLog.DUNGEON, Messages.get(this, "reveal"));

		Dungeon.level.seal();
		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();
	}

	private int statueCell(int origin, boolean[] interior, ArrayList<Integer> taken){
		int best = -1;
		for (int i = 0; i < interior.length; i++){
			if (!interior[i] || !Dungeon.level.passable[i] || Dungeon.level.avoid[i]
					|| i == pos || taken.contains(i) || Actor.findChar(i) != null){
				continue;
			}
			if (best == -1 || Dungeon.level.distance(i, origin) < Dungeon.level.distance(best, origin)){
				best = i;
			}
		}
		return best;
	}

	private void wallInDoors(boolean[] interior){
		Level level = Dungeon.level;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < level.length(); i++){
			if (!isDoor(level.map[i])) continue;
			for (int n : PathFinder.NEIGHBOURS4){
				if (interior[i + n]){
					cells.add(i);
					break;
				}
			}
		}

		doorCells = new int[cells.size()];
		doorTerrain = new int[cells.size()];
		for (int i = 0; i < doorCells.length; i++){
			doorCells[i] = cells.get(i);
			doorTerrain[i] = level.map[doorCells[i]];

			Char caught = Actor.findChar(doorCells[i]);
			if (caught instanceof Mob && caught.alignment != Alignment.ALLY){
				((Mob) caught).clearAway();
			}

			Level.set(doorCells[i], Terrain.WALL);
		}
		refreshDoors();
	}

	private void restoreDoors(){
		for (int i = 0; i < doorCells.length; i++){
			Level.set(doorCells[i], doorTerrain[i] == Terrain.OPEN_DOOR ? Terrain.DOOR : doorTerrain[i]);
		}
		refreshDoors();
		doorCells = new int[0];
		doorTerrain = new int[0];
	}

	//Level.set()은 그 칸 하나만 고침. 벽 시야와 다시 그리기는 따로 따라가야 함
	private void refreshDoors(){
		Dungeon.level.cleanWalls();
		for (int cell : doorCells){
			GameScene.updateMap(cell);
		}
		Dungeon.observe();
	}

	//LinkedStatue가 피해를 입거나 죽는 즉시 호출. 상인이 자기 차례에 알아채길 기다리지 않음.
	//한 턴 늦으면 체력바가 한 대 뒤처지고, 마지막 석상이 죽어도 전투가 바로 안 끝나서 꽤 눈에 띔.
	private void onStatueChanged(){
		if (!revealed || !statuesSpawned) return;
		if (!anyStatueAlive()){
			die(null);
		} else {
			syncHealthToStatues();
		}
	}

	private ArrayList<LinkedStatue> livingStatues(){
		ArrayList<LinkedStatue> statues = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs){
			if (!m.isAlive()) continue;
			Mob statue = m.trueForm();
			if (statue instanceof LinkedStatue && ((LinkedStatue) statue).linkedTo(this)){
				statues.add((LinkedStatue) statue);
			}
		}
		return statues;
	}

	private boolean anyStatueAlive(){
		return !livingStatues().isEmpty();
	}

	//현재 HP를 서 있는 모든 석상의 HP 합과 맞춤. 공용 BossHealthBar가 독립된 석상 여러 개인데도
	//보스 하나처럼 보이게 함(상인 본체는 피해를 안 받음). 최대 HP는 정체를 드러낼 때
	//한 번 정하고(revealAndFight() 참고) 다시 계산하지 않음.
	//죽은 석상이 Dungeon.level.mobs에서 빠져도 줄어들면 안 됨.
	private void syncHealthToStatues(){
		int hp = 0;
		for (LinkedStatue statue : livingStatues()){
			hp += statue.HP;
		}
		HP = hp;
	}

	@Override
	public void die(Object cause) {
		GameScene.bossSlain();
		super.die(cause);
		Notes.remove( landmark() );

		Dungeon.level.unseal();
		restoreDoors();
		Legacy.onHiddenBossSlain( GorgonMerchant.class );
		dropLoot( new GorgonMonocle(), pos ).sprite.drop();

		yell(Messages.get(this, "death_quote"));
	}

	//ScrollOfRage에서 호출. 서 있는 석상 전부에 방어구 +1 인챈트를 영구 부여.
	//이걸 써서 석상끼리 공짜로 서로 쓰러뜨리게 하는 수를 막음.
	public void onHeroReadRage(){
		if (!revealed) return;

		int affected = 0;
		for (LinkedStatue statue : livingStatues()){
			Armor armor = statue.armor();
			if (armor != null){
				armor.level(armor.level() + 1);
				affected++;
			}
		}
		if (affected > 0){
			Buff.affect(this, RageStacks.class).stacks++;
			BuffIndicator.refreshBoss();
			yell(Messages.get(this, "rage_reinforce"));
		}
	}

	@Override
	protected boolean act() {
		if (revealed && !BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
		}
		if (revealed && statuesSpawned){
			if (!anyStatueAlive()){
				die(null);
				return true;
			}
			syncHealthToStatues();
		}
		return super.act();
	}

	private static final String REVEALED         = "revealed";
	private static final String STATUES_SPAWNED  = "statues_spawned";
	private static final String DOOR_CELLS       = "door_cells";
	private static final String DOOR_TERRAIN     = "door_terrain";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(REVEALED, revealed);
		bundle.put(STATUES_SPAWNED, statuesSpawned);
		bundle.put(DOOR_CELLS, doorCells);
		bundle.put(DOOR_TERRAIN, doorTerrain);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		revealed = bundle.getBoolean(REVEALED);
		statuesSpawned = bundle.getBoolean(STATUES_SPAWNED);
		doorCells = bundle.getIntArray(DOOR_CELLS);
		doorTerrain = bundle.getIntArray(DOOR_TERRAIN);
		if (revealed){
			alignment = Alignment.ENEMY;
			BossHealthBar.assignBoss(this);
		}
	}

	public static class RageStacks extends Buff {

		public int stacks = 0;

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(stacks);
		}

		//횟수를 이 버프가 들고 있어 무효화에 지워지지 않게 중립으로 두고 숫자 색만 이롭게
		@Override
		public buffType iconTextType() {
			return buffType.POSITIVE;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", stacks);
		}

		private static final String STACKS = "stacks";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(STACKS, stacks);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stacks = bundle.getInt(STACKS);
		}
	}

	public static class LinkedStatue extends ArmoredStatue {

		//고르곤 상인은 6, 11, 16층 중 시드로 고른 층에 나오지만 상대는 언제나 역행 중인 영웅이라 세기를 한 층에 고정한다
		private static final int STAT_DEPTH = 11;
		//석상 체력의 합이 상인의 체력이다
		private static final int STATUE_HT = 70;

		{
			HP = HT = STATUE_HT;
			properties.add( Property.SUMMON );
			//아군이 되면 때릴 수 없어, 석상이 모두 부서져야 끝나는 싸움이 끝나지 않는다
			immunities.add( AllyBuff.class );
		}

		@Override
		protected int statDepth() {
			return STAT_DEPTH;
		}

		private int gorgonId = -1;

		public void link(GorgonMerchant g){
			gorgonId = g.id();
		}

		@Override
		public boolean comesBackFromChasms() {
			return true;
		}

		public boolean linkedTo(GorgonMerchant g){
			return gorgonId == g.id();
		}

		private GorgonMerchant gorgon(){
			Actor a = Actor.findById(gorgonId);
			return a instanceof GorgonMerchant ? (GorgonMerchant) a : null;
		}

		@Override
		public float lockedFloorTimePerHealth( boolean strongerBosses ) {
			return strongerBosses ? 1/3f : 1/2f;
		}

		@Override
		public void damage(int dmg, Object src){
			super.damage(dmg, src);
			GorgonMerchant g = gorgon();
			if (g != null) g.onStatueChanged();
		}

		@Override
		public void die(Object cause){
			super.die(cause);
			GorgonMerchant g = gorgon();
			if (g != null) g.onStatueChanged();
		}

		private static final String GORGON_ID = "gorgon_id";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(GORGON_ID, gorgonId);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			gorgonId = bundle.getInt(GORGON_ID);
		}
	}
}

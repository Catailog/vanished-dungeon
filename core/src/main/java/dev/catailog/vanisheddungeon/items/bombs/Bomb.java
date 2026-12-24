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

package dev.catailog.vanisheddungeon.items.bombs;

import dev.catailog.vanisheddungeon.items.potions.PotionOfPurity;
import dev.catailog.vanisheddungeon.items.potions.PotionOfParalyticGas;
import dev.catailog.vanisheddungeon.items.potions.PotionOfToxicGas;
import dev.catailog.vanisheddungeon.items.potions.PotionOfMindVision;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.HasAttacker;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.effects.particles.SmokeParticle;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.Recipe;
import dev.catailog.vanisheddungeon.items.potions.PotionOfFrost;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHaste;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.PotionOfInvisibility;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLevitation;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLiquidFlame;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMirrorImage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMagicMapping;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRetribution;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTerror;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfLullaby;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRecharging;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRemoveCurse;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Languages;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class Bomb extends Item implements HasAttacker {
	
	{
		image = ItemSpriteSheet.BOMB;

		defaultAction = AC_LIGHTTHROW;
		usesTargeting = true;

		stackable = true;
	}

	public Fuse fuse;
	//영웅이 불을 붙여 던졌는지. 그 밖의 폭발은 누가 일으켰는지 모른다
	private boolean litByHero = false;

	@Override
	public Char attacker() {
		return litByHero ? Dungeon.hero : null;
	}

	//FIXME using a static variable for this is kinda gross, should be a better way
	private static boolean lightingFuse = false;

	private static final String AC_LIGHTTHROW = "LIGHTTHROW";

	@Override
	public boolean isSimilar(Item item) {
		return super.isSimilar(item) && this.fuse == ((Bomb) item).fuse;
	}
	
	@Override
	public String throwLabel( Hero hero ) {
		return lightingFuse ? actionName( AC_LIGHTTHROW, hero ) : super.throwLabel( hero );
	}

	public boolean explodesDestructively(){
		return true;
	}

	//피해를 주면서 장애물, 문, 바닥의 아이템까지 부수는지(폭파)
	protected boolean demolishes(){
		return explodesDestructively();
	}

	private static int minDamage(){
		return 4 + damageDepth();
	}

	private static int maxDamage(){
		return 12 + 3*damageDepth();
	}

	private static int damageDepth(){
		return Dungeon.hero == null ? 1 : Dungeon.scalingDepth();
	}

	protected static int damageRoll(){
		return Random.NormalIntRange( minDamage(), maxDamage() );
	}

	public String blastPropsDesc(){
		ArrayList<String> lines = new ArrayList<>();
		if (explodesDestructively()) {
			lines.add( Messages.get( Bomb.class, "prop_damage", 2*explosionRange() + 1, minDamage(), maxDamage() ) );
		}
		if (demolishes()) {
			lines.add( Messages.get( Bomb.class, "prop_demolish" ) );
		}
		return String.join( "\n\n", lines );
	}

	//가운데 칸은 원작 폭발 그대로 30개이고, 범위의 나머지 칸에도 같은 불꽃을 조금씩 터뜨려 범위가 보이게 한다
	private static final int BLAST_PER_CELL = 6;

	protected int explosionRange(){
		return 1;
	}

	public static boolean[] reach( int cell, boolean[] passable, int range ){
		PathFinder.buildDistanceMap( cell, passable, range );
		boolean[] area = new boolean[PathFinder.distance.length];
		for (int i = 0; i < area.length; i++) area[i] = PathFinder.distance[i] != Integer.MAX_VALUE;
		return area;
	}

	protected boolean[] effectArea( int cell ){
		return reach( cell, BArray.not( Dungeon.level.solid, null ), explosionRange() );
	}

	//폭발 피해는 벽이어도 탈 것이면 건너간다. 부서지는 장애물은 막힌 칸이라 길로는 닿지 않으므로,
	//폭발이 닿은 칸 바로 옆에 있으면 그 장애물까지 넣는다(그 너머로는 번지지 않는다)
	private boolean[] damageArea( int cell ){
		boolean[] explodable = BArray.not( Dungeon.level.solid, null );
		BArray.or( Dungeon.level.flamable, explodable, explodable );
		int range = explosionRange();
		boolean[] area = reach( cell, explodable, range );
		boolean[] withObstacles = area.clone();
		for (int i = 0; i < area.length; i++) {
			if (!area[i] || PathFinder.distance[i] >= range) continue;
			for (int n : PathFinder.NEIGHBOURS8) {
				int c = i + n;
				if (c >= 0 && c < area.length && Dungeon.level.breakable( c )) withObstacles[c] = true;
			}
		}
		return withObstacles;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions( hero );
		actions.add ( AC_LIGHTTHROW );
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {

		if (action.equals(AC_LIGHTTHROW)) {
			lightingFuse = true;
			action = AC_THROW;
		} else
			lightingFuse = false;

		super.execute(hero, action);
	}

	protected Fuse createFuse(){
		return new Fuse();
	}

	@Override
	protected void onThrow( int cell ) {
		if (!Dungeon.level.pit[ cell ] && lightingFuse) {
			Actor.addDelayed(fuse = createFuse().ignite(this), 2);
			litByHero = true;
		}
		super.onThrow( cell );
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		if (fuse != null) {
			GLog.i( Messages.get(this, "snuff_fuse") );
			fuse.snuff();
			fuse = null;
		}
		litByHero = false;
		return super.doPickUp(hero, pos);
	}

	public void explode(int cell){
		//We're blowing up, so no need for a fuse anymore.
		if (fuse != null) {
			fuse.snuff();
			this.fuse = null;
		}

		Chain.begin();
		try {
			blast( cell );
		} finally {
			Chain.end();
		}
	}

	//폭발에 휘말려 터지는 것(쌓인 폭탄, 폭약 상자 등)은 이것으로 터뜨린다
	public static void setOff( int cell, Runnable blast ) {
		Chain.setOff( cell, blast );
	}

	//저장하기 전에 부른다. 반쯤 터진 연쇄 폭발이 저장되지 않게 남은 겹을 바로 모두 터뜨린다
	public static void resolveChain() {
		Chain.resolveAll();
	}

	private void blast( int cell ){
		Sample.INSTANCE.play( Assets.Sounds.BLAST );

		if (explodesDestructively()) {

			ArrayList<Integer> affectedCells = new ArrayList<>();
			ArrayList<Char> affectedChars = new ArrayList<>();
			
			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.center(cell).burst(BlastParticle.FACTORY, 30);
			}
			
			boolean terrainAffected = false;
			boolean[] area = damageArea( cell );
			for (int i = 0; i < area.length; i++) {
				if (area[i]) {
					affectedCells.add(i);
					Char ch = Actor.findChar(i);
					if (ch != null) {
						affectedChars.add(ch);
					}
				}
			}

			Dungeon.level.holdDrops();
			try {
				for (int i : affectedCells){
					if (Dungeon.level.heroFOV[i]) {
						if (i != cell) CellEmitter.center(i).burst(BlastParticle.FACTORY, BLAST_PER_CELL);
						CellEmitter.get(i).burst(SmokeParticle.FACTORY, 4);
					}

					if (!demolishes()) continue;

					//destroys items / triggers bombs caught in the blast.
					//장애물보다 먼저 터뜨린다: 부서진 장애물에서 나온 것까지 이 폭발에 휘말리면 안 된다
					Heap heap = Dungeon.level.heaps.get(i);
					if (heap != null) {
						heap.explode();
					}

					if (Dungeon.level.flamable[i]) {
						Dungeon.level.destroy(i);
						GameScene.updateMap(i);
						terrainAffected = true;
					} else if (Dungeon.level.breakable(i)) {
						Dungeon.level.shatter(i);
						terrainAffected = true;
					}
				}
			} finally {
				Dungeon.level.releaseDrops();
			}
			
			for (Char ch : affectedChars){

				//if they have already been killed by another bomb
				if(!ch.isAlive()){
					continue;
				}

				int dmg = damageRoll() - ch.drRoll();

				if (dmg > 0) {
					ch.damage(dmg, this);
				}
				
				if (ch == Dungeon.hero && !ch.isAlive()) {
					GLog.n(GLog.ITEM | GLog.HERO, Messages.get(this, "ondeath"));
					Dungeon.fail(this);
				}
			}
			
			if (terrainAffected) {
				Dungeon.observe();
			}
		}
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	@Override
	public Item random() {
		switch(Random.Int( 4 )){
			case 0:
				return new DoubleBomb();
			default:
				return this;
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return fuse != null ? new ItemSprite.Glowing( 0xFF0000, 0.6f) : null;
	}

	@Override
	public int value() {
		return 15 * quantity;
	}
	
	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		String props = blastPropsDesc();
		if (!props.isEmpty()) desc += "\n\n" + props;
		if (fuse == null) {
			return desc + "\n\n" + Messages.get(this, "desc_fuse");
		} else {
			return desc + "\n\n" + Messages.get(this, "desc_burning");
		}
	}

	private static final String FUSE = "fuse";
	private static final String LIT_BY_HERO = "lit_by_hero";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( FUSE, fuse );
		bundle.put( LIT_BY_HERO, litByHero );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains( FUSE ))
			Actor.add( fuse = ((Fuse)bundle.get(FUSE)).ignite(this) );
		litByHero = bundle.getBoolean( LIT_BY_HERO );
	}

	//used to track the death from friendly magic badge, if an explosion was conjured by magic
	public static class ConjuredBomb extends Bomb{};

	//폭발 함정의 폭발. 누가 쓴 폭탄이 아니다
	public static class TrapBlast extends Bomb {}

	//터지는 장애물(폭약 상자, 석탄 보관함, 술통 더미)의 폭발. 폭탄과 같은 피해만 준다
	public static class ObstacleBlast extends Bomb {
		@Override
		protected boolean demolishes() {
			return false;
		}
	}

	public static class Fuse extends Actor{

		{
			actPriority = BLOB_PRIO+1; //after hero, before other actors
		}

		protected Bomb bomb;

		public Fuse ignite(Bomb bomb){
			this.bomb = bomb;
			return this;
		}

		@Override
		protected boolean act() {

			//something caused our bomb to explode early, or be defused. Do nothing.
			if (bomb.fuse != this){
				snuff();
				return true;
			}

			//look for our bomb, remove it from its heap, and blow it up.
			for (Heap heap : Dungeon.level.heaps.valueList()) {
				if (heap.items.contains(bomb)) {

					trigger(heap);
					return true;
				}
			}

			//can't find our bomb, something must have removed it, do nothing.
			bomb.fuse = null;
			snuff();
			return true;
		}

		protected void trigger(Heap heap){
			heap.remove(bomb);
			Catalog.countUse(bomb.getClass());
			bomb.explode(heap.pos);
			snuff();
		}

		public boolean freeze(){
			bomb.fuse = null;
			snuff();
			return true;
		}

		public void snuff(){
			Actor.remove( this );
		}
	}

	//연쇄 폭발은 게임 안에서는 같은 턴에 모두 끝난다. 다만 폭발이 휘말리게 한 것을 다음 겹으로 모아 두고
	//겹마다 잠깐씩 기다렸다 터뜨려, 가운데부터 바깥으로 차례대로 터지는 것이 보이게 한다.
	//기다리는 동안 이 액터가 차례를 쥐고 있어 영웅도 다른 누구도 움직이지 않는다
	private static class Chain extends Actor {

		{
			actPriority = VFX_PRIO;
		}

		//앞 겹의 불꽃이 아직 남아 있을 때 다음 겹이 터진다
		private static final float WAVE_DELAY = 0.2f;

		private static Chain active;
		private static int depth = 0;

		private final Level level = Dungeon.level;
		private ArrayList<Integer> cells = new ArrayList<>();
		private ArrayList<Runnable> blasts = new ArrayList<>();
		private boolean scheduled = false;
		private volatile boolean due = false;
		private boolean stopped = false;

		private Chain() {
			//연쇄가 끝날 때까지 부서진 장애물의 물건을 붙잡아 둔다. 다음 겹이 앞 겹에서 나온 물건을 휩쓸지 않는다
			level.holdDrops();
		}

		static void begin() {
			depth++;
		}

		static void end() {
			if (--depth > 0 || active == null || active.scheduled) return;
			active.scheduled = true;
			if (canShow()) {
				Actor.add( active );
			} else {
				active.finish();
			}
		}

		static void setOff( int cell, Runnable blast ) {
			if (depth == 0) {
				blast.run();
				return;
			}
			if (active == null || active.level != Dungeon.level) active = new Chain();
			active.cells.add( cell );
			active.blasts.add( blast );
		}

		static void resolveAll() {
			if (active != null && depth == 0) active.finish();
		}

		@Override
		protected boolean act() {
			while (!blasts.isEmpty() && level == Dungeon.level) {
				if (!due && showsNextWave()) {
					waitForWave();
					return false;
				}
				due = false;
				nextWave();
			}
			stop();
			return true;
		}

		private void nextWave() {
			ArrayList<Runnable> wave = blasts;
			blasts = new ArrayList<>();
			cells = new ArrayList<>();
			depth++;
			try {
				for (Runnable blast : wave) blast.run();
			} finally {
				depth--;
			}
		}

		private void finish() {
			while (!blasts.isEmpty() && level == Dungeon.level) nextWave();
			stop();
		}

		private void stop() {
			if (stopped) return;
			stopped = true;
			blasts.clear();
			cells.clear();
			if (active == this) active = null;
			Actor.remove( this );
			if (level == Dungeon.level) level.releaseDrops();
			next();
		}

		private static boolean canShow() {
			return Dungeon.hero != null && Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null;
		}

		//보이지 않는 곳의 연쇄, 영웅이 쓰러졌거나 층을 떠나는 중(발파 폭탄으로 떨어짐 등)이면 기다리지 않고 바로 터뜨린다
		private boolean showsNextWave() {
			if (!canShow() || !Dungeon.hero.isAlive() || Game.switchingScene()) return false;
			for (int cell : cells) {
				if (level.heroFOV[cell]) return true;
			}
			return false;
		}

		private void waitForWave() {
			Dungeon.hero.sprite.parent.add( new Delayer( WAVE_DELAY ) {
				@Override
				protected void onComplete() {
					due = true;
					Chain.this.next();
				}
			} );
		}
	}


	public static class DoubleBomb extends Bomb{

		{
			image = ItemSpriteSheet.DBL_BOMB;
			stackable = false;
		}

		@Override
		public boolean doPickUp(Hero hero, int pos) {
			Bomb bomb = new Bomb();
			bomb.quantity(2);
			if (bomb.doPickUp(hero, pos)) {
				//isaaaaac.... (don't bother doing this when not in english)
				if (VDSettings.language() == Languages.ENGLISH)
					hero.sprite.showStatus(CharSprite.NEUTRAL, "1+1 free!");
				return true;
			}
			return false;
		}
	}
	
	public static class EnhanceBomb extends Recipe {
		
		public static final LinkedHashMap<Class<?extends Item>, Class<?extends Bomb>> validIngredients = new LinkedHashMap<>();
		static {
			validIngredients.put(PotionOfFrost.class,           FrostBomb.class);
			validIngredients.put(ScrollOfMirrorImage.class,     WoollyBomb.class);
			
			validIngredients.put(PotionOfLiquidFlame.class,     Firebomb.class);
			validIngredients.put(ScrollOfRage.class,            Noisemaker.class);
			
			validIngredients.put(PotionOfInvisibility.class,    SmokeBomb.class);
			validIngredients.put(ScrollOfRecharging.class,      ShockBomb.class);
			
			validIngredients.put(PotionOfHealing.class,         RegrowthBomb.class);
			validIngredients.put(ScrollOfRemoveCurse.class,     HolyBomb.class);
			
			
			validIngredients.put(PotionOfHaste.class,          GlueBomb.class);
			validIngredients.put(PotionOfLevitation.class,     LiftBomb.class);
			validIngredients.put(PotionOfMindVision.class,     TrackingBomb.class);
			validIngredients.put(PotionOfToxicGas.class,       GasBomb.class);
			validIngredients.put(PotionOfParalyticGas.class,   ParalysisBomb.class);
			validIngredients.put(PotionOfPurity.class,         NullifyingBomb.class);
			validIngredients.put(ScrollOfIdentify.class,       AppraisalBomb.class);
			validIngredients.put(ScrollOfTeleportation.class,  ScatterBomb.class);
			validIngredients.put(ScrollOfLullaby.class,        SlumberBomb.class);
			validIngredients.put(ScrollOfRetribution.class,    FlashBomb.class);
			validIngredients.put(ScrollOfTerror.class,         PanicBomb.class);
			validIngredients.put(ScrollOfMagicMapping.class,   BreachBomb.class);
		}
		
		public static final int COST = 3;

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			boolean bomb = false;
			boolean ingredient = false;
			
			for (Item i : ingredients){
				if (!i.isIdentified()) return false;
				if (i.getClass().equals(Bomb.class)){
					bomb = true;
				} else if (validIngredients.containsKey(i.getClass())){
					ingredient = true;
				}
			}
			
			return bomb && ingredient;
		}
		
		@Override
		public int cost(ArrayList<Item> ingredients) {
			return COST;
		}
		
		@Override
		public Item brew(ArrayList<Item> ingredients) {
			Item result = null;

			for (Item i : ingredients){
				i.quantity(i.quantity()-1);
				if (validIngredients.containsKey(i.getClass())){
					result = Reflection.newInstance(validIngredients.get(i.getClass()));
				}
			}

			return result;
		}
		
		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			for (Item i : ingredients){
				if (validIngredients.containsKey(i.getClass())){
					return Reflection.newInstance(validIngredients.get(i.getClass()));
				}
			}
			return null;
		}
	}
}

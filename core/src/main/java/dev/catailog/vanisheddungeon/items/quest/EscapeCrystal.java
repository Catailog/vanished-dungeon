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

package dev.catailog.vanisheddungeon.items.quest;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.Invulnerability;
import dev.catailog.vanisheddungeon.actors.buffs.Regeneration;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.VaultTokenDoor;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultBossElemental;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.wands.WandOfLivingEarth;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.VaultLevel;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.rooms.quest.vault.VaultFinalRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.ImpSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.ui.SpeakerPortrait;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndError;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class EscapeCrystal extends Item {

	{
		image = ItemSpriteSheet.ESCAPE;

		unique = true;
		staysOnFloor = true;

		defaultAction = AC_USE;
	}

	public static final String AC_USE = "USE";

	private static final int SCORE_CONSUMABLE = 1000;
	private static final int SCORE_PLAIN_GEAR = 2000;
	private static final int SCORE_ANYTHING = 4000;
	private static final int COLOSSEUM_KEEP_PARTWAY = 1;
	private static final int COLOSSEUM_KEEP_FAR = 2;

	private static Item keepsakeToDrop = null;

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {

		super.execute(hero, action);

		if (action.equals( AC_USE )) {

			if (Dungeon.level instanceof ColosseumLevel) {

				escapeColosseum( (ColosseumLevel) Dungeon.level );

			} else if (Dungeon.level instanceof VaultLevel){

				int score = vaultScore( hero );

				if (score < 50){
					GameScene.show(new WndTitledMessage(new ImpSprite(),
							Messages.titleCase(Messages.get(Imp.class, "name")),
							Messages.get(EscapeCrystal.class, "leaving_start")));
				} else {
					String message;
					if (score < 500)        message = Messages.get(EscapeCrystal.class, "leaving_early");
					else if (score <= SCORE_CONSUMABLE) message = Messages.get(EscapeCrystal.class, "leaving_partly_explored");
					else if (score <= SCORE_PLAIN_GEAR) message = Messages.get(EscapeCrystal.class, "leaving_fully_explored");
					else if (score < SCORE_ANYTHING) message = Messages.get(EscapeCrystal.class, "leaving_partial_victory");
					else                    message = Messages.get(EscapeCrystal.class, "leaving_victory");

					int finalScore = score;
					GameScene.show(new WndOptions(new ImpSprite(),
							Messages.titleCase(Messages.get(Imp.class, "name")),
							message,
							Messages.get(EscapeCrystal.class, "leaving_yes"),
							Messages.get(EscapeCrystal.class, "leaving_no")) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								if (finalScore >= 500) {
									GameScene.selectItem(new WndBag.ItemSelector(){

										@Override
										public String textPrompt() {
											return Messages.get(EscapeCrystal.class, "prompt");
										}

										@Override
										public boolean itemSelectable(Item item) {
											if (item instanceof EscapeCrystal){
												return false;
											}
											return vaultKeepable(item, finalScore);
										}

										@Override
										public void onSelect(Item item) {
											if (item != null){

												String desc = Messages.get(EscapeCrystal.class, "leaving_item");

												if (item instanceof Armor && ((Armor) item).checkSeal() != null){
													desc += "\n\n" + Messages.get(EscapeCrystal.class, "leaving_seal");
												}
												//can only take 1 of a consumable item
												if (item.quantity() > 0 && !(item instanceof EquipableItem)){
													item = item.duplicate().quantity(1);
												}

												Item finalItem = item;
												GameScene.show(new WndOptions(
														new ItemSprite(finalItem),
														Messages.titleCase(finalItem.title()),
														desc,
														Messages.get(EscapeCrystal.class, "leaving_yes"),
														Messages.get(EscapeCrystal.class, "leaving_no")){
													@Override
													protected void onSelect(int index) {
														if (index == 0){
															leaveVault(finalItem, finalScore);
														}
														super.onSelect(index);
													}
												});

											}
										}
									});
								} else {
									leaveVault(null, finalScore);
								}
							}
						}
					});
				}

			} else {
				if (storedItems == null || !storedItems.contains(BELONGINGS)){
					GameScene.show(new WndError(Messages.get(EscapeCrystal.class, "error_start") + "\n\n" +
							Messages.get(EscapeCrystal.class, "error_no_items")));
					detachAll(hero.belongings.backpack);
				} else {
					GameScene.show(new WndError(Messages.get(EscapeCrystal.class, "error_start") + "\n\n" +
							Messages.get(EscapeCrystal.class, "error_with_items")));
				}

			}

		}

	}

	private static int vaultScore( Hero hero ) {
		int score = 0;

		//firstly, score is always a full 4k if the hero had the statue
		if (hero.belongings.getItem(ImpStatue.class) != null){
			score = SCORE_ANYTHING;
		} else {
			//otherwise there is partial score, to a max of 3k:

			//1,000 for exploring up to 80% of the level
			score += (int) (1000 * Dungeon.level.levelExplorePercent(Dungeon.depth));

			//1,000 for collecting tokens (100 each), plus a 250 bonus for opening the door
			boolean doorOpened = true;
			for (Char ch : Dungeon.level.mobs){
				if (ch instanceof VaultTokenDoor){
					doorOpened = false;
					break;
				}
			}
			if (doorOpened){
				score += 1250; //1000 for tokens, 250 for door
			} else {
				Item tokens = hero.belongings.getItem(DwarfToken.class);
				if (tokens != null){
					score += Math.min(1000, 100*tokens.quantity());
				}
			}

			//up to 750 for damaging/killing the boss elemental
			VaultFinalRoom r = (VaultFinalRoom) ((VaultLevel) Dungeon.level).room(VaultFinalRoom.class);
			if (r.elementalWasSummoned()){
				boolean elementalFound = false;
				for (Char ch : Dungeon.level.mobs){
					if (ch instanceof VaultBossElemental){
						elementalFound = true;
						score += (int) (750 * (1f - ch.HP/(float)ch.HT));
						break;
					}
				}
				if (!elementalFound){
					//some poor sucker is absolutely going to kill the boss, not take the statue,
					// and then be forced to leave by a golem or something
					score += 750;
				}
			}

			//finally, score is rounded down to the nearest 50 points
			score = (score/50)*50;

		}

		return score;
	}

	private void leaveVault( Item preserve, int score ){
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);

		//logic for removing Warrior's Seal
		if (preserve instanceof Armor && ((Armor) preserve).checkSeal() != null){
			BrokenSeal seal = ((Armor) preserve).checkSeal();
			Armor.Glyph attached = seal.getGlyph();
			((Armor) preserve).detachSeal();
			//glyph always gets preserved
			if (((Armor) preserve).glyph == null && attached != null){
				((Armor) preserve).inscribe(attached);
			}
		}

		//떠나는 층에서 끝낼 일은 바깥의 버프가 돌아오기 전에 끝내야 그 버프에 닿지 않음
		Level.beforeTransition();
		returnHero(Dungeon.hero, preserve);
		detachAll(Dungeon.hero.belongings.backpack);
		Imp.Quest.complete(score);

		returnFromVault();
	}

	private static void returnFromVault() {
		InterlevelScene.curTransition = new LevelTransition(Dungeon.level,
				Dungeon.hero.pos,
				LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth,
				0,
				LevelTransition.Type.BRANCH_EXIT);
		InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
		Game.switchScene(InterlevelScene.class);
	}

	private void escapeColosseum( ColosseumLevel colosseum ) {
		String imp = Messages.titleCase( Messages.get( Imp.class, "name" ) );

		if (colosseum.stagesCleared() == 0) {
			GameScene.show( new WndTitledMessage( new ImpSprite(), imp, Messages.get( this, "colosseum_start" ) ) );
			return;
		}

		final int score = colosseum.score();
		String message;
		if (score <= SCORE_CONSUMABLE)      message = Messages.get( this, "colosseum_early" );
		else if (score <= SCORE_PLAIN_GEAR) message = Messages.get( this, "colosseum_partway" );
		else if (score < SCORE_ANYTHING)    message = Messages.get( this, "colosseum_far" );
		else                                message = Messages.get( this, "colosseum_victory" );

		GameScene.show( new WndOptions( new ImpSprite(), imp, message,
				Messages.get( this, "colosseum_yes" ),
				Messages.get( this, "colosseum_empty" ),
				Messages.get( this, "colosseum_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) chooseKeepsake( score );
				else if (index == 1) confirmLeavingEmpty( imp, score );
			}
		} );
	}

	private void confirmLeavingEmpty( String imp, int score ) {
		GameScene.show( new WndOptions( new ImpSprite(), imp,
				Messages.get( this, "colosseum_empty_confirm" ),
				Messages.get( this, "colosseum_yes" ),
				Messages.get( this, "colosseum_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) leaveColosseum( Dungeon.hero, null, score );
			}
		} );
	}

	//유물의 강화 수치는 유물마다 최대가 달라, 화면에 보이는 10단계로 고쳐 견준다
	private static int keepLevel( Item item ) {
		return item instanceof Artifact ? ((Artifact) item).shownLevel( item.level() ) : item.level();
	}

	static boolean vaultKeepable( Item item, int score ) {
		//lowest reward, just a consumable
		if (score <= SCORE_CONSUMABLE) {
			return !item.unique && !(item instanceof EquipableItem || item instanceof Wand);
		//mid rewards, item at a max of +0 or +1
		} else if (score < SCORE_ANYTHING) {
			int maxLevel = score > SCORE_PLAIN_GEAR ? 1 : 0;
			if (item instanceof Armor && ((Armor) item).checkSeal() != null) {
				return item.level() <= maxLevel+1; //+1 to account for seal's level
			} else {
				return keepLevel( item ) <= maxLevel && !item.unique;
			}
		} else {
			return !item.unique;
		}
	}

	static boolean colosseumKeepable( Item item, int score ) {
		if (item instanceof EscapeCrystal || item.unique || item.cursed) return false;
		if (score <= SCORE_CONSUMABLE) {
			return !(item instanceof EquipableItem || item instanceof Wand);
		} else if (score < SCORE_ANYTHING) {
			return keepLevel( item ) <= (score > SCORE_PLAIN_GEAR ? COLOSSEUM_KEEP_FAR : COLOSSEUM_KEEP_PARTWAY);
		} else {
			return true;
		}
	}

	private void chooseKeepsake( final int score ) {
		GameScene.selectItem( new WndBag.ItemSelector() {

			@Override
			public String textPrompt() {
				return Messages.get( EscapeCrystal.class, "prompt" );
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return colosseumKeepable( item, score );
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null) return;
				final Item keepsake = item.quantity() > 1 && !(item instanceof EquipableItem)
						? item.duplicate().quantity( 1 ) : item;
				GameScene.show( new WndOptions( new ItemSprite( keepsake ),
						Messages.titleCase( keepsake.title() ),
						Messages.get( EscapeCrystal.class, "colosseum_item" ),
						Messages.get( EscapeCrystal.class, "colosseum_yes" ),
						Messages.get( EscapeCrystal.class, "colosseum_no" ) ) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) leaveColosseum( Dungeon.hero, keepsake, score );
					}
				} );
			}
		} );
	}

	private void leaveColosseum( Hero hero, Item keepsake, int score ) {
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );

		int depth = storedItems.getInt( RETURN_DEPTH );
		int pos = storedItems.getInt( RETURN_POS );

		if (keepsake instanceof EquipableItem && ((EquipableItem) keepsake).isEquipped( hero )) {
			ColosseumLevel.takeOff( hero, (EquipableItem) keepsake );
		}

		if (keepsake != null) keepsake.detachAll( hero.belongings.backpack );
		Level.beforeTransition();
		returnHero( hero, null );
		if (keepsake != null && !keepsake.collect()) keepsakeToDrop = keepsake;
		((ColosseumLevel) Dungeon.level).rememberWayOut( pos, keepsakeToDrop );
		detachAll( hero.belongings.backpack );

		Imp.Quest.complete( score );

		returnFromColosseum( depth, pos );
	}

	private static void returnFromColosseum( int depth, int pos ) {
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = 0;
		InterlevelScene.returnPos = pos;
		Game.switchScene( InterlevelScene.class );
	}

	//금고나 투기장에서 소지품을 맡긴 영웅이 쓰러지면 죽는 대신 임프가 끌어낸다. 끌어냈으면 참이다
	public static boolean pullOut( Hero hero ) {
		if (hero.buff( PulledOut.class ) != null) {
			hero.HP = 1;
			return true;
		}
		if (held( hero ) == null) return false;

		hero.HP = 1;
		hero.interrupt();
		Buff.affect( hero, PulledOut.class ).leave();

		GLog.say( GLog.NPC, SpeakerPortrait.IMP, Messages.get( Imp.class, "name" ), Messages.get( EscapeCrystal.class, "pulled_out" ) );
		return true;
	}

	//밖의 일이 멈춰 있는 곳
	public static boolean pausedPlace( int depth, int branch ) {
		return branch == ColosseumLevel.BRANCH || branch == 1 && depth >= 16 && depth <= 19;
	}

	public static boolean pausedPlace() {
		return Dungeon.level instanceof VaultLevel || Dungeon.level instanceof ColosseumLevel;
	}

	//소지품을 맡기고 그곳으로 들어가는 중인지
	public static boolean pausing( Hero hero ) {
		return !pausedPlace() && holding( hero ) != null;
	}

	private static EscapeCrystal held( Hero hero ) {
		return pausedPlace() ? holding( hero ) : null;
	}

	private static EscapeCrystal holding( Hero hero ) {
		EscapeCrystal crystal = hero.belongings.getItem( EscapeCrystal.class );
		return crystal != null && crystal.storedItems != null && crystal.storedItems.contains( BELONGINGS ) ? crystal : null;
	}

	//소지품을 돌려받고 퀘스트가 끝난 채 아직 안에 있다. 나가다 게임이 꺼졌을 때이고, 수정이 없어 스스로 나갈 수 없다
	private static boolean leftBehind( Hero hero ) {
		return pausedPlace()
				&& Imp.Quest.isCompleted() && held( hero ) == null;
	}

	//끌려 나가는 영웅의 소지품과 퀘스트를 정리한다. 액터가 모두 멈춘 뒤, 떠나는 층을 저장하기 전에 부른다
	public static void finishPullOut() {
		Hero hero = Dungeon.hero;
		if (hero == null || hero.buff( PulledOut.class ) == null) return;
		EscapeCrystal crystal = held( hero );
		if (crystal != null) {
			int score;
			if (Dungeon.level instanceof ColosseumLevel) {
				ColosseumLevel colosseum = (ColosseumLevel) Dungeon.level;
				score = colosseum.score();
				colosseum.rememberWayOut( crystal.storedItems.getInt( RETURN_POS ), null );
			} else {
				score = vaultScore( hero );
			}
			crystal.returnHero( hero, null );
			hero.HP = 1;
			Buff.prolong( hero, Invulnerability.class, Invulnerability.DURATION );
			Imp.Quest.complete( score );
		}
		Buff.detach( hero, PulledOut.class );
	}

	//끌려 나가는 동안 붙어 있다. 그동안은 다치지 않고, 나가기 전에 저장했다 이어 해도 가장 먼저 움직여 바로 나간다
	public static class PulledOut extends Buff {

		{
			actPriority = VFX_PRIO;
		}

		private boolean leaving = false;

		//쓰러진 순간은 액터 스레드일 수도 화면 스레드일 수도 있어 장면은 화면 스레드에서 바꾼다
		void leave() {
			if (leaving) return;
			leaving = true;
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					EscapeCrystal crystal = held( Dungeon.hero );
					if (Dungeon.hero != target || (crystal == null && !leftBehind( Dungeon.hero ))) return;
					Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
					Level.beforeTransition();
					if (Dungeon.level instanceof ColosseumLevel) {
						if (crystal != null) {
							returnFromColosseum( crystal.storedItems.getInt( RETURN_DEPTH ), crystal.storedItems.getInt( RETURN_POS ) );
						} else {
							ColosseumLevel colosseum = (ColosseumLevel) Dungeon.level;
							keepsakeToDrop = colosseum.keepsakeLeft();
							returnFromColosseum( Dungeon.depth, colosseum.wayOut() );
						}
					} else {
						returnFromVault();
					}
				}
			} );
		}

		@Override
		public boolean act() {
			leave();
			spend( TICK );
			return true;
		}
	}

	//도착할 층을 읽지 못해 나가면 떨구지 못한 채 남으므로, 다른 판에 떨어지지 않게 판을 열 때 비운다
	public static void forgetKeepsake() {
		keepsakeToDrop = null;
	}

	public static void onLevelSwitched( Level level, int pos ) {
		if (keepsakeToDrop != null) {
			level.drop( keepsakeToDrop, pos );
			keepsakeToDrop = null;
		}
		EscapeCrystal crystal = held( Dungeon.hero );
		//안에서 이어 할 때도 불리므로 처음 들어온 때만 맞춘다
		if (crystal != null && !crystal.storedItems.contains( ARRIVED )) {
			crystal.storedItems.put( ARRIVED, true );
			Dungeon.hero.startTurnNow();
		}
		if (leftBehind( Dungeon.hero )) Buff.affect( Dungeon.hero, PulledOut.class );
	}

	@Override
	public String desc() {
		if (Dungeon.level instanceof ColosseumLevel) return Messages.get( this, "colosseum_desc" );
		return super.desc();
	}

	public static String BELONGINGS = "belongings";
	public static String QUICKSLOTS = "quickslots";
	public static String GOLD       = "gold";
	public static String ENERGY     = "energy";
	public static String RETURN_DEPTH = "return_depth";
	public static String RETURN_POS   = "return_pos";
	private static final String STATE = "hero_state";
	private static final String ARRIVED = "arrived";

	//수정을 쥐여 주고 소지품을 맡는다. 들어가다 게임이 꺼져 소지품이 든 수정을 이미 쥐고 있으면 그대로 쓰고,
	//그 뒤에 주운 것은 맡지 않고 들고 들어간다. 이번에 맡았으면 참이다
	public static boolean entrustBelongings( Hero hero ){
		EscapeCrystal crystal = hero.belongings.getItem( EscapeCrystal.class );
		if (crystal == null) {
			crystal = new EscapeCrystal();
		} else {
			crystal.detachAll( hero.belongings.backpack );
		}
		boolean stored = crystal.storedItems == null;
		if (stored) crystal.storeHeroBelongings( hero );
		crystal.collect();
		return stored;
	}

	public void storeHeroBelongings( Hero hero ){
		MissileWeapon.Returning.landAll( hero );

		storedItems = new Bundle();

		Bundle belongings = new Bundle();
		hero.belongings.storeInBundle(belongings);
		storedItems.put(BELONGINGS, belongings);

		Bundle quickslots = new Bundle();
		Dungeon.quickslot.storePlaceholders(quickslots);
		storedItems.put(QUICKSLOTS, quickslots);

		storedItems.put(GOLD, Dungeon.gold);
		storedItems.put(ENERGY, Dungeon.energy);
		DebtLedger.Debt.stash(hero, storedItems);

		Bundle state = new Bundle();
		hero.storeState(state);
		storedItems.put(STATE, state);

		Dungeon.quickslot.reset();
		QuickSlotButton.reset();
		Dungeon.gold = Dungeon.energy = 0;
		hero.belongings.clear();
	}

	public void storeReturn( int depth, int pos ){
		storedItems.put(RETURN_DEPTH, depth);
		storedItems.put(RETURN_POS, pos);
	}

	//금고와 투기장에 있는 동안 밖의 일은 멈춘 것으로 친다. 소지품과 버프를 들어가기 직전으로 되돌리고, 체력은 채운다
	public void returnHero( Hero hero, Item preserve ){
		//버프를 맡지 않던 때의 세이브는 담은 것이 없어, 지나가는 버프만 지운다
		Bundle state = storedItems.contains(STATE) ? storedItems.getBundle(STATE) : null;
		//안에서 부른 수호자가 버프를 되돌린 뒤에 암석 장갑으로 바뀌면 바깥까지 남는다
		WandOfLivingEarth.EarthGuardian.recallAll(Dungeon.level);
		hero.live();
		//안에서 입은 갑옷이 막는 버프도 되돌아와야 하므로 장비부터 벗긴다
		if (preserve != null) preserve.detachAll(hero.belongings.backpack);
		hero.belongings.clear();
		if (state != null) hero.resumeBuffs(state, () -> restoreHeroBelongings(hero, preserve));
		else restoreHeroBelongings(hero, preserve);

		Buff.affect(hero, Regeneration.class);
		Buff.affect(hero, Hunger.class);
		Talent.attachTrackers(hero);
		hero.updateHT(false);
		hero.HP = hero.HT;
	}

	//we detach the item being preserved first, to cancel any equip-based buffs (e.g. wand charging)
	public void restoreHeroBelongings( Hero hero, Item preserve ){
		if (preserve != null) {
			preserve.detachAll(hero.belongings.backpack);
		}

		hero.belongings.clear();

		Dungeon.quickslot.reset();
		Dungeon.quickslot.restorePlaceholders(storedItems.getBundle(QUICKSLOTS));
		QuickSlotButton.reset();

		Dungeon.hero.belongings.restoreFromBundle(storedItems.getBundle(BELONGINGS));
		Dungeon.quickslot.clearPagesCutSince(storedItems.getBundle(QUICKSLOTS));

		Dungeon.gold = storedItems.getInt(GOLD);
		Dungeon.energy = storedItems.getInt(ENERGY);
		DebtLedger.Debt.unstash(hero, storedItems);

		if (preserve != null){
			if (!preserve.collect()) {
				//if hero's inventory is full, the Imp drops the reward
				Imp.Quest.reward = preserve;
			}
		}

		storedItems = null;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public Bundle storedItems;

	public static String STORED_ITEMS = "stored_items";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (storedItems != null) bundle.put(STORED_ITEMS, storedItems);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		storedItems = bundle.contains(STORED_ITEMS) ? bundle.getBundle(STORED_ITEMS) : null;
	}
}

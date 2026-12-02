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

package dev.catailog.vanisheddungeon.debug;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Combo;
import dev.catailog.vanisheddungeon.actors.buffs.MonkEnergy;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.abilities.cleric.Trinity;
import dev.catailog.vanisheddungeon.actors.hero.spells.BodyForm;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Ghost;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Wandmaker;
import dev.catailog.vanisheddungeon.items.Ankh;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.artifacts.HolyTome;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHaste;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.PotionOfInvisibility;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLevitation;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.potions.PotionOfToxicGas;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMagicMapping;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRemoveCurse;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.items.spells.Alchemize;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.items.wands.WandOfCorrosion;
import dev.catailog.vanisheddungeon.items.wands.WandOfFireblast;
import dev.catailog.vanisheddungeon.items.wands.WandOfFrost;
import dev.catailog.vanisheddungeon.items.wands.WandOfLightning;
import dev.catailog.vanisheddungeon.items.wands.WandOfMagicMissile;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dagger;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.ui.CustomNoteButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndBlacksmith;
import dev.catailog.vanisheddungeon.windows.WndChooseAbility;
import dev.catailog.vanisheddungeon.windows.WndCombo;
import dev.catailog.vanisheddungeon.windows.WndDocument;
import dev.catailog.vanisheddungeon.windows.WndKeyBindings;
import dev.catailog.vanisheddungeon.windows.WndError;
import dev.catailog.vanisheddungeon.windows.WndHardNotification;
import dev.catailog.vanisheddungeon.windows.WndHero;
import dev.catailog.vanisheddungeon.windows.WndHeroInfo;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import dev.catailog.vanisheddungeon.windows.WndJournal;
import dev.catailog.vanisheddungeon.windows.WndMessage;
import dev.catailog.vanisheddungeon.windows.WndMonkAbilities;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndQuickBag;
import dev.catailog.vanisheddungeon.windows.WndRanking;
import dev.catailog.vanisheddungeon.windows.WndResurrect;
import dev.catailog.vanisheddungeon.windows.WndSadGhost;
import dev.catailog.vanisheddungeon.windows.WndSettings;
import dev.catailog.vanisheddungeon.windows.WndStory;
import dev.catailog.vanisheddungeon.windows.WndSupport;
import dev.catailog.vanisheddungeon.windows.WndTextInput;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.windows.WndTradeItem;
import dev.catailog.vanisheddungeon.windows.WndUpgrade;
import dev.catailog.vanisheddungeon.windows.WndWandmaker;
import com.watabou.noosa.Group;

import java.util.ArrayList;

public class ModalParade extends Group {

	private static boolean running = false;

	public static boolean isRunning(){
		return running;
	}

	public abstract static class Demo {
		public final String name;
		Demo(String name){ this.name = name; }
		public abstract Window build();
	}

	private final ArrayList<Demo> demos = buildDemos();
	private int index = -1;
	private Window current;

	private static final int TOGGLE = 3;

	private final ParadeNav nav;

	public ModalParade(){
		running = true;
		nav = new ParadeNav(new String[]{"< 이전", "목록", "다음 >", "정지"},
				new Runnable[]{() -> step(-1), this::openList, () -> step(1), this::toggleStopped}, 4, 36);
		VanishedDungeon.scene().add(nav);
		step(1);
	}

	@Override
	public void destroy(){
		running = false;
		super.destroy();
	}

	private boolean stopped = false;

	@Override
	public void update(){
		super.update();
		if (!stopped && current != null && current.parent == null){
			current = null;
			step(1);
		}
	}

	private void toggleStopped(){
		if (stopped){
			stopped = false;
			step(1);
		} else {
			stopped = true;
			if (current != null && current.parent != null) current.hide();
			current = null;
			nav.setLabel(TOGGLE, "재생");
		}
	}

	private void step(int dir){
		stopped = false;
		nav.setLabel(TOGGLE, "정지");
		if (demos.isEmpty()) return;
		int n = index;
		for (int tries = 0; tries < demos.size(); tries++){
			n += dir;
			if (tryShow(((n % demos.size()) + demos.size()) % demos.size())) return;
		}
	}

	private boolean tryShow(int n){
		if (current != null && current.parent != null){
			current.hide();
		}
		current = null;

		//build()만이 아니라 add()/toFront()까지 감쌈.
		//거기서 난 실패도 build() 실패처럼 건너뜀
		try {
			Window w = demos.get(n).build();
			index = n;
			current = w;
			VanishedDungeon.scene().add(w);
		} catch (Throwable t){
			t.printStackTrace();
			current = null;
			return false;
		}
		nav.toFront();
		return true;
	}

	private void openList(){
		stopped = false;
		nav.setLabel(TOGGLE, "정지");
		String[] names = new String[demos.size()];
		for (int i = 0; i < demos.size(); i++){
			names[i] = i + ". " + demos.get(i).name;
		}
		VanishedDungeon.scene().add(new WndOptions("모달 데모 목록", "", names){
			@Override
			protected void onSelect(int i){
				tryShow(i);
			}
		});
		nav.toFront();
	}

	private static ArrayList<Demo> buildDemos(){
		ArrayList<Demo> d = new ArrayList<>();

		d.add(new Demo("제목 창 - 버그 제보 메일 실패"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.scenes.TitleScene.feedbackFailedWindow(); }
		});
		d.add(new Demo("제목 창 - 직업 도구 능력 설명"){
			@Override public Window build(){
				ArrayList<dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbility> abilities = new ArrayList<>();
				dev.catailog.vanisheddungeon.actors.hero.ability.GamblerAbilities.addTo(abilities);
				return dev.catailog.vanisheddungeon.items.ClassTool.abilityInfoWindow(new dev.catailog.vanisheddungeon.items.ClassTool(), abilities.get(0));
			}
		});
		d.add(new Demo("제목 창 - 부활 창 저주 마검"){
			@Override public Window build(){ return WndResurrect.swordLockedWindow(new dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword()); }
		});
		d.add(new Demo("제목 창 - 층 생성 실패: 메일 열림"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.windows.WndLevelGenFailed.resultWindow(Icons.BUG, "email", "opened_mail"); }
		});
		d.add(new Demo("제목 창 - 층 생성 실패: 메일 앱 없음"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.windows.WndLevelGenFailed.resultWindow(Icons.BUG, "email", "copied_fallback"); }
		});
		d.add(new Demo("제목 창 - 층 생성 실패: 복사"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.windows.WndLevelGenFailed.resultWindow(Icons.COPY, "copy", "copied"); }
		});
		d.add(new Demo("제목 창 - 새 소식 너무 먼 버전"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.scenes.ChangesScene.spanClampedWindow(); }
		});
		d.add(new Demo("제목 창 - 1층 입구"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.levels.SewerLevel.leaveWindow(); }
		});
		d.add(new Demo("제목 창 - 연금 재료 없음"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.scenes.AlchemyScene.noItemsWindow(); }
		});
		d.add(new Demo("제목 창 - 알 수 없는 대상"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.scenes.GameScene.unknownObjectWindow(); }
		});
		d.add(new Demo("제목 창 - 빈 가방"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.ui.Toolbar.emptyBagWindow(new dev.catailog.vanisheddungeon.items.bags.VelvetPouch()); }
		});
		d.add(new Demo("제목 창 - 필수 조작키"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.windows.WndKeyBindings.cantUnbindWindow(); }
		});
		d.add(new Demo("제목 창 - 시드 중복"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.scenes.HeroSelectScene.seedDuplicateWindow(); }
		});
		d.add(new Demo("제목 창 - 일일 도전 불가"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.scenes.HeroSelectScene.dailyUnavailableWindow(2); }
		});
		d.add(new Demo("제목 창 - 일일 도전 진행 중"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.scenes.HeroSelectScene.dailyExistingWindow(); }
		});
		d.add(new Demo("제목 창 - 도전 정보"){
			@Override public Window build(){ return dev.catailog.vanisheddungeon.windows.WndChallenges.infoWindow(0); }
		});
		d.add(new Demo("WndMessage - 긴 텍스트"){
			@Override public Window build(){ return new WndMessage(lorem(30)); }
		});
		d.add(new Demo("WndTitledMessage - 헤더 + 긴 텍스트"){
			@Override public Window build(){
				return new WndTitledMessage(Icons.get(Icons.WARNING), longTitle(), lorem(30));
			}
		});
		d.add(new Demo("WndError - 긴 텍스트"){
			@Override public Window build(){ return new WndError(lorem(30)); }
		});
		d.add(new Demo("WndHardNotification - 헤더 + 긴 텍스트 + 카운트다운 버튼"){
			@Override public Window build(){
				return new WndHardNotification(Icons.get(Icons.WARNING), longTitle(), lorem(25), "확인", 3);
			}
		});
		d.add(new Demo("WndStory - 긴 텍스트"){
			@Override public Window build(){ return new WndStory(lorem(40)); }
		});
		d.add(new Demo("WndOptions - 메시지 + 옵션 14개"){
			@Override public Window build(){
				return new WndOptions(Icons.get(Icons.PREFS), "옵션 데모", lorem(6), longOptions(14));
			}
		});
		d.add(new Demo("WndInfoItem - info() 30배"){
			@Override public Window build(){
				return new WndInfoItem(new Food(){
					@Override public String info(){ return lorem(30); }
				});
			}
		});
		d.add(new Demo("WndTextInput - 긴 본문 + 입력"){
			@Override public Window build(){
				return new WndTextInput("입력 데모", lorem(15), "", 200, true, "확인", "취소"){
					@Override public void onSelect(boolean positive, String text){ }
				};
			}
		});
		d.add(new Demo("WndSupport - 링크 8개"){
			@Override public Window build(){
				String[] labels = new String[8];
				String[] urls = new String[8];
				for (int i = 0; i < labels.length; i++){
					labels[i] = "링크 버튼 " + (i + 1);
					urls[i] = "https://example.com";
				}
				return new WndSupport(Icons.get(Icons.GOLD), "후원 데모", lorem(10), labels, urls);
			}
		});
		d.add(new Demo("WndHeroInfo - 전사"){
			@Override public Window build(){ return new WndHeroInfo(HeroClass.WARRIOR); }
		});
		d.add(new Demo("WndCombo - 결투가 콤보 5종"){
			@Override public Window build(){
				//ComboMove.desc()는 영웅을 인자로 받지 않고 Dungeon.hero를 직접 읽음.
				//demoHero()가 Dungeon.hero도 그 영웅으로 맞춤, 자바독 참고
				demoHero();
				return new WndCombo(new Combo());
			}
		});
		d.add(new Demo("WndMonkAbilities - 몽크 능력 5종"){
			@Override public Window build(){
				demoHero();
				return new WndMonkAbilities(new MonkEnergy());
			}
		});
		d.add(new Demo("WndChooseAbility - 방어구 어빌리티 선택"){
			@Override public Window build(){
				return new WndChooseAbility(new ClothArmor(), demoHero());
			}
		});
		d.add(new Demo("WndBlacksmith - 대장장이 퀘스트 6종"){
			@Override public Window build(){
				return new WndBlacksmith(new Blacksmith(), demoHero());
			}
		});
		d.add(new Demo("WndSadGhost - 슬픈 유령 보상(확인/취소)"){
			@Override public Window build(){
				demoHero();
				Ghost.Quest.weapon = new Dagger();
				Ghost.Quest.armor = new ClothArmor();
				return new WndSadGhost(new Ghost(), 1);
			}
		});
		d.add(new Demo("WndWandmaker - 완드메이커 보상(확인/취소)"){
			@Override public Window build(){
				demoHero();
				Wandmaker.Quest.wand1 = new WandOfMagicMissile();
				Wandmaker.Quest.wand2 = new WandOfFrost();
				return new WndWandmaker(new Wandmaker(), new Dagger());
			}
		});
		d.add(new Demo("WndBlacksmith.WndSmith - 제련 보상(확인/취소)"){
			@Override public Window build(){
				demoHero();
				return new WndBlacksmith.WndSmith(new Blacksmith());
			}
		});
		d.add(new Demo("TrinketCatalyst.WndTrinket - 장신구 촉매(확인/취소)"){
			@Override public Window build(){
				demoHero();
				return new TrinketCatalyst.WndTrinket(new TrinketCatalyst());
			}
		});
		d.add(new Demo("Alchemize.WndAlchemizeItem - 판매/에너지화 버튼"){
			@Override public Window build(){
				demoHero();
				return new Alchemize.WndAlchemizeItem(new ScrollOfIdentify().quantity(3), null);
			}
		});
		d.add(new Demo("WndTradeItem - 상점 구매"){
			@Override public Window build(){
				//판매 생성자의 hide()는 항상 실제 Shopkeeper.sell() -> GameScene.selectItem()을 부르는데,
				//실제 GameScene 밖(타이틀 화면엔 cellSelector 없음)에서는 NPE가 남.
				//구매 생성자만 데모에 안전
				demoHero();
				Heap heap = new Heap();
				heap.type = Heap.Type.FOR_SALE;
				heap.drop(new Dagger());
				return new WndTradeItem(heap);
			}
		});
		d.add(new Demo("Trinity.WndItemtypeSelect - 각인 아이템 종류 격자"){
			@Override public Window build(){
				demoHero();
				return new Trinity.WndItemtypeSelect(new HolyTome(), BodyForm.INSTANCE);
			}
		});
		d.add(new Demo("Trinity.WndItemConfirm - 각인 확인"){
			@Override public Window build(){
				//trinityItemUseText()가 Dungeon.hero.armorAbility를 읽으므로 데모 영웅에게 하나 줘야 함.
				//안 주면 본문의 충전 사용 줄에서 NPE
				//getName()/getText()는 MeleeWeapon/Armor에 인챈트/글리프가 이미 붙어 있다고 가정함 (이 확인 화면의 용도).
				//맨 단검은 둘 다 없어서 NPE라 마법 막대로 데모함. 막대는 일반 item.desc() 분기로 빠짐
				demoHero().armorAbility = new Trinity();
				return new Trinity.WndItemConfirm(null, new WandOfMagicMissile(), new HolyTome(), BodyForm.INSTANCE);
			}
		});
		d.add(new Demo("CustomNoteButton.CustomNoteWindow - 메모 편집(긴 본문)"){
			@Override public Window build(){
				demoHero();
				return new CustomNoteButton.CustomNoteWindow(new Notes.CustomRecord(longTitle(), lorem(10)), null);
			}
		});
		d.add(new Demo("WndResurrect - 앵크 부활 아이템 선택"){
			@Override public Window build(){
				demoHero();
				return new WndResurrect(new Ankh());
			}
		});
		d.add(new Demo("WndUpgrade - 강화 미리보기"){
			@Override public Window build(){
				demoHero();
				return new WndUpgrade(new ScrollOfUpgrade(), new Dagger(), false);
			}
		});
		d.add(new Demo("WndDocument - 안내서 페이지 목록"){
			//WndDocument는 게임 안에서 부르는 곳이 전혀 없음 (업스트림 SPD도 같음).
			//이 퍼레이드 항목이 볼 수 있는 유일한 경로
			@Override public Window build(){
				return new WndDocument(Document.ADVENTURERS_GUIDE);
			}
		});
		d.add(new Demo("WndKeyBindings - 키 설정 목록"){
			@Override public Window build(){
				return new WndKeyBindings(false);
			}
		});
		d.add(new Demo("WndQuickBag - 퀵슬롯 가방(격자, extends Window 유지)"){
			@Override public Window build(){
				Hero hero = demoHero();
				stockDemoBackpack(hero);
				return new WndQuickBag(null);
			}
		});
		d.add(new Demo("WndHero - 히어로 상태 탭"){
			@Override public Window build(){
				demoHero();
				return new WndHero();
			}
		});
		d.add(new Demo("WndJournal - 저널 탭"){
			@Override public Window build(){
				demoHero();
				return new WndJournal();
			}
		});
		d.add(new Demo("WndSettings - 설정 탭"){
			@Override public Window build(){
				return new WndSettings();
			}
		});
		d.add(new Demo("WndBag - 가방 탭(Group 콘텐츠, addTab 미적용)"){
			@Override public Window build(){
				Hero hero = demoHero();
				stockDemoBackpack(hero);
				return new WndBag(hero.belongings.backpack);
			}
		});
		d.add(new Demo("WndRanking - 랭킹 상세"){
			//loadGameData()/saveGameData()는 디스크가 아니라 Record 안의 메모리 Bundle로 왕복함.
			//새 Record에 데모 영웅 상태를 저장해 두면 실제 생성자가 복원해서 모든 탭이 보임.
			//안 그러면 통계 탭 하나짜리 오류 상태만 나옴
			@Override public Window build(){
				Hero hero = demoHero();
				Rankings.Record rec = new Rankings.Record();
				rec.version = "v" + VanishedDungeon.version;
				rec.date = "2026-01-01";
				rec.win = false;
				rec.heroClass = hero.heroClass;
				rec.armorTier = hero.tier();
				rec.herolevel = hero.lvl;
				rec.depth = 10;
				rec.score = 12345;
				rec.customSeed = "";
				rec.daily = false;
				rec.gameID = "demo";
				Rankings.INSTANCE.saveGameData(rec);
				return new WndRanking(rec);
			}
		});

		return d;
	}

	private static boolean backpackStocked = false;
	private static void stockDemoBackpack(Hero hero){
		if (backpackStocked) return;
		new Food().collect(hero.belongings.backpack);
		new ScrollOfIdentify().collect(hero.belongings.backpack);
		new ScrollOfUpgrade().collect(hero.belongings.backpack);
		new ScrollOfMagicMapping().collect(hero.belongings.backpack);
		new ScrollOfRemoveCurse().collect(hero.belongings.backpack);
		new ScrollOfTeleportation().collect(hero.belongings.backpack);
		new WandOfMagicMissile().collect(hero.belongings.backpack);
		new WandOfFrost().collect(hero.belongings.backpack);
		new WandOfCorrosion().collect(hero.belongings.backpack);
		new WandOfFireblast().collect(hero.belongings.backpack);
		new WandOfLightning().collect(hero.belongings.backpack);
		new PotionOfHealing().collect(hero.belongings.backpack);
		new PotionOfHaste().collect(hero.belongings.backpack);
		new PotionOfInvisibility().collect(hero.belongings.backpack);
		new PotionOfLevitation().collect(hero.belongings.backpack);
		new PotionOfStrength().collect(hero.belongings.backpack);
		new PotionOfToxicGas().collect(hero.belongings.backpack);
		backpackStocked = true;
	}

	//맨 Hero로 이 데모엔 충분함. talents 기본값이 빈 리스트고 belongings는 생성자에서 설정되므로
	//pointsInTalent()/STR() 등이 HeroClass.initHero()의 아이템 지급 없이도 안전하게 동작함.
	//몇몇 호출처는 hero 파라미터 대신 Dungeon.hero를 직접 씀.
	//생성할 때(ComboMove.desc(), MonkAbility.desc())만이 아니라 창 안쪽 버튼 클릭
	//(WndChooseAbility의 능력별 정보 버튼, WndBlacksmith의 아이템 선택기)에서도 그럼.
	//그래서 생성자가 끝나자마자 복원하지 않고, 데모 창이 화면에 남아 있는 동안 Dungeon.hero를 데모 영웅으로 유지함.
	//wndParade는 데스크탑 전용이고 실제 게임은 Dungeon.init()이 Dungeon.hero를 새로 덮어쓰므로 문제없음
	private static Hero demoHero(){
		if (demoHero == null) {
			demoHero = new Hero();
			demoHero.heroClass = HeroClass.WARRIOR;
			//이게 없으면 hero.talents가 빈 채(size 0)로 남음. HeroClass.initHero()는 빈 맵을 MAX_TALENT_TIERS개 만들어 줌.
			//특성만 읽는 데모는 괜찮지만 Talent.storeTalentsInBundle()은 hero.talents.get(i)를 바로 인덱싱해서
			//비어 있으면 예외가 남. WndRanking 데모가 쓰는 Rankings.saveGameData()가 여기에 걸림
			Talent.initClassTalents(demoHero);
		}
		Dungeon.hero = demoHero;

		//Notes.records는 Dungeon.init()이 Notes.reset()을 부르기 전까지 null. item.info()(WndInfoItem의 아이템 생성자)가
		//findCustomRecord()로 읽으므로 아이템 설명을 보여주는 데모는 초기화가 필요함.
		//Scroll/Potion/Ring의 static `handler` 필드도 같음. Dungeon.init()이 initLabels()/initColors()/initGems()를
		//부르기 전까지 null이고, WndRanking 데모의 Rankings.saveGameData()가 Scroll.saveSelectively() 등으로 건드림.
		//앱 실행당 한 번만 돌고, 실제 게임의 Dungeon.init()이 다시 리셋함
		if (!notesInitialized) {
			Notes.reset();
			Scroll.initLabels();
			Potion.initColors();
			Ring.initGems();
			notesInitialized = true;
		}

		return demoHero;
	}

	private static Hero demoHero;
	private static boolean notesInitialized = false;

	private static final String PARA =
			"이것은 스크롤과 오버플로우 동작을 확인하기 위한 더미 문단입니다. "
			+ "창의 자연 높이가 화면을 넘어가면 스크롤이 생겨야 하고, 헤더와 푸터는 "
			+ "고정되어야 합니다. 지금은 내용이 길수록 창이 화면 위아래로 잘려 나갑니다. ";

	static String lorem(int n){
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < n; i++){
			sb.append(i + 1).append(") ").append(PARA);
			if (i % 3 == 2) sb.append("\n\n");
		}
		return sb.toString();
	}

	static String longTitle(){
		return "아주 긴 제목 예시 - 헤더가 한 줄을 넘어갈 때 어떻게 처리되는지 확인용 제목";
	}

	static String[] longOptions(int n){
		String[] o = new String[n];
		for (int i = 0; i < n; i++){
			o[i] = (i + 1) + ") 이 선택지는 한 줄을 넘기도록 일부러 길게 쓴 옵션 문장입니다";
		}
		return o;
	}
}

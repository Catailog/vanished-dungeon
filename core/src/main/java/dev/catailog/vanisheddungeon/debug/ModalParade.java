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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Combo;
import dev.catailog.vanisheddungeon.actors.buffs.MonkEnergy;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.KingsCrown;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.WndBlacksmith;
import dev.catailog.vanisheddungeon.windows.WndChooseAbility;
import dev.catailog.vanisheddungeon.windows.WndCombo;
import dev.catailog.vanisheddungeon.windows.WndError;
import dev.catailog.vanisheddungeon.windows.WndHardNotification;
import dev.catailog.vanisheddungeon.windows.WndHeroInfo;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import dev.catailog.vanisheddungeon.windows.WndMessage;
import dev.catailog.vanisheddungeon.windows.WndMonkAbilities;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndStory;
import dev.catailog.vanisheddungeon.windows.WndSupport;
import dev.catailog.vanisheddungeon.windows.WndTextInput;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.PointerArea;

import java.util.ArrayList;

public class ModalParade extends Group {

	public abstract static class Demo {
		public final String name;
		Demo(String name){ this.name = name; }
		public abstract Window build();
	}

	private final ArrayList<Demo> demos = buildDemos();
	private int index = -1;
	private Window current;

	private final Nav nav;

	public ModalParade(){
		nav = new Nav(this);
		ShatteredPixelDungeon.scene().add(nav);
		step(1);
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
			nav.refreshToggle(true);
		}
	}

	private void step(int dir){
		stopped = false;
		nav.refreshToggle(false);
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

		Window w;
		try {
			w = demos.get(n).build();
		} catch (Throwable t){
			t.printStackTrace();
			return false;
		}
		index = n;
		current = w;
		ShatteredPixelDungeon.scene().add(w);
		nav.toFront();
		return true;
	}

	private void openList(){
		stopped = false;
		nav.refreshToggle(false);
		String[] names = new String[demos.size()];
		for (int i = 0; i < demos.size(); i++){
			names[i] = i + ". " + demos.get(i).name;
		}
		ShatteredPixelDungeon.scene().add(new WndOptions("모달 데모 목록", "", names){
			@Override
			protected void onSelect(int i){
				tryShow(i);
			}
		});
		nav.toFront();
	}

	private static class Nav extends Window {

		private final RedButton btnPrev;
		private final RedButton btnList;
		private final RedButton btnNext;
		private final RedButton btnToggle;

		Nav(final ModalParade parade){
			super(0, 0, Chrome.get(Chrome.Type.TOAST));
			blocker.blockLevel = PointerArea.NEVER_BLOCK;

			final int bw = 36;
			final int bh = 15;

			btnPrev = new RedButton("< 이전", 6){
				@Override
				protected void onClick(){ parade.step(-1); }
			};
			btnList = new RedButton("목록", 6){
				@Override
				protected void onClick(){ parade.openList(); }
			};
			btnNext = new RedButton("다음 >", 6){
				@Override
				protected void onClick(){ parade.step(1); }
			};
			btnToggle = new RedButton("정지", 6){
				@Override
				protected void onClick(){ parade.toggleStopped(); }
			};

			btnPrev.setRect(0, 0, bw, bh);
			btnList.setRect(btnPrev.right() + 1, 0, bw, bh);
			btnNext.setRect(btnList.right() + 1, 0, bw, bh);
			btnToggle.setRect(btnNext.right() + 1, 0, bw, bh);
			add(btnPrev);
			add(btnList);
			add(btnNext);
			add(btnToggle);

			resize((int) btnToggle.right(), bh);
		}

		void refreshToggle(boolean stopped){
			btnToggle.text(stopped ? "재생" : "정지");
		}

		@Override
		public void onBackPressed(){
		}

		void toFront(){
			Camera.remove(camera);
			Camera.add(camera);
			camera.x = Math.round(4 * camera.zoom);
			camera.y = Math.round(4 * camera.zoom);
			btnPrev.givePointerPriority();
			btnList.givePointerPriority();
			btnNext.givePointerPriority();
			btnToggle.givePointerPriority();
		}
	}


	private static ArrayList<Demo> buildDemos(){
		ArrayList<Demo> d = new ArrayList<>();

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
		d.add(new Demo("WndChooseAbility - 방어구 어빌리티 4종 + 셔플"){
			@Override public Window build(){
				return new WndChooseAbility(new KingsCrown(), new ClothArmor(), demoHero());
			}
		});
		d.add(new Demo("WndBlacksmith - 대장장이 퀘스트 6종"){
			@Override public Window build(){
				return new WndBlacksmith(new Blacksmith(), demoHero());
			}
		});

		return d;
	}

	private static Hero demoHero(){
		if (demoHero == null) {
			demoHero = new Hero();
			demoHero.heroClass = HeroClass.WARRIOR;
		}
		Dungeon.hero = demoHero;
		return demoHero;
	}

	private static Hero demoHero;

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

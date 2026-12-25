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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.particles.BloodParticle;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.windows.WndInfoMob;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;

public class BossHealthBar extends Component {

	private static final int HP_X_SMALL = 19;
	private static final int HP_X_LARGE = 34;
	private static final int HP_WIDTH_SMALL = 43;
	private static final int HP_WIDTH_LARGE = 92;

	private Image bar;

	private Image shieldHP;
	private Image hp;
	private BitmapText hpText;

	private Button bossInfo;
	private BuffIndicator buffs;

	private static Mob boss;

	private Image skull;
	private Emitter blood;


	private static BossHealthBar instance;
	private static boolean bleeding;

	private boolean large;

	public BossHealthBar() {
		super();
		visible = active = (boss != null);
		instance = this;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (instance == this) instance = null;
		if (buffs != null) BuffIndicator.setBossInstance(null);
	}

	@Override
	protected void createChildren() {
		this.large = VDSettings.interfaceSize() != 0;

		String asset = Chrome.themed( Assets.Interfaces.BOSSHP );
		bar = large ? new Image(asset, 0, 16, 128, 30) : new Image(asset, 0, 0, 64, 16);
		add(bar);

		width = bar.width;
		height = bar.height;

		shieldHP = large ? new Image(asset, 0, 55, HP_WIDTH_LARGE, 9) : new Image(asset, 71, 5, HP_WIDTH_SMALL, 5);
		add(shieldHP);

		hp =  large ? new Image(asset, 0, 46, HP_WIDTH_LARGE, 9) : new Image(asset, 71, 0, HP_WIDTH_SMALL, 5);
		add(hp);

		hpText = new BitmapText(PixelScene.pixelFont);
		hpText.alpha(0.6f);
		add(hpText);

		bossInfo = new Button(){
			@Override
			protected void onClick() {
				super.onClick();
				if (boss != null){
					GameScene.show(new WndInfoMob(boss));
				}
			}

			@Override
			protected String hoverText() {
				if (boss != null){
					return boss.name();
				}
				return super.hoverText();
			}
		};
		add(bossInfo);

		if (boss != null) {
			buffs = new BuffIndicator(boss, large);
			BuffIndicator.setBossInstance(buffs);
			add(buffs);
		}

		if (boss != null && large) {
			skull = boss.sprite();
		} else {
			skull = new Image(asset, 64, 0, 6, 6);
		}
		add(skull);

		blood = new Emitter();
		blood.pos(skull);
		blood.pour(BloodParticle.FACTORY, 0.3f);
		blood.autoKill = false;
		blood.on = false;
		add( blood );
	}

	@Override
	protected void layout() {
		bar.x = x;
		bar.y = y;

		hp.x = shieldHP.x = bar.x+(large ? HP_X_LARGE : HP_X_SMALL);
		hp.y = shieldHP.y = bar.y+2;

		if (!large) hpText.scale.set(PixelScene.align(0.5f));
		hpText.x = hp.x + (large ? (HP_WIDTH_LARGE-hpText.width())/2f : 1);
		hpText.y = hp.y + (hp.height - (hpText.baseLine()+hpText.scale.y))/2f;
		hpText.y -= 0.001f; //prefer to be slightly higher
		PixelScene.align(hpText);

		bossInfo.setRect(x, y, bar.width, bar.height);

		if (buffs != null) {
			buffs.maxBuffs = 12;
			if (large) {
				//little extra width here for a 6th column
				buffs.setRect(hp.x+1, hp.y + 12, 102, 34);
			} else {
				buffs.setRect(hp.x, hp.y + 6, 47, 16);
			}
		}

		int paneSize = large ? 30 : 16;
		//프레임 전체가 아니라 보스 그림이 실제로 그려진 범위 기준 가운데
		float drawn = Math.max( CharSprite.drawnColumns( skull )[1], CharSprite.drawnRows( skull )[1] );
		if (drawn > paneSize) {
			skull.scale.scale( PixelScene.align( (paneSize - 6) / drawn ) );
		}
		float[] columns = CharSprite.drawnColumns( skull );
		skull.x = bar.x + (paneSize - columns[1])/2f - columns[0];
		float[] rows = CharSprite.drawnRows( skull );
		skull.y = bar.y + (paneSize - rows[1])/2f - rows[0];
	}

	@Override
	public void update() {
		super.update();
		if (boss != null){
			if (!boss.isAlive() || !Dungeon.level.mobs.contains(boss)){
				boss = null;
				visible = active = false;
				if (buffs != null) {
					BuffIndicator.setBossInstance(null);
					remove(buffs);
					buffs.destroy();
					buffs = null;
				}
			} else {

				int health = boss.barHP();
				int shield = boss.shielding();
				int max = boss.barHT();

				float healthPercent = health/(float)max;
				float shieldPercent = shield/(float)max;

				if (healthPercent + shieldPercent > 1f){
					float excess = healthPercent + shieldPercent;
					healthPercent /= excess;
					shieldPercent /= excess;
				}

				hp.scale.x = healthPercent;
				shieldHP.scale.x = healthPercent + shieldPercent;

				if (bleeding != blood.on){
					if (bleeding)   skull.tint( 0xcc0000, large ? 0.3f : 0.6f );
					else            skull.resetColor();
					bringToFront(blood);
					blood.pos(skull);
					blood.on = bleeding;
				}

				if (shield <= 0){
					hpText.text(health + "/" + max);
				} else {
					hpText.text(health + "+" + shield +  "/" + max);
				}
				hpText.measure();
				hpText.x = hp.x + (large ? (HP_WIDTH_LARGE-hpText.width())/2f : 1);

			}
		}
	}

	public static void assignBoss(Mob boss){
		assignBoss(boss, false);
	}

	public static void assignBoss(Mob boss, boolean forceSpriteRefresh){
		Extras.onBossMet( boss );
		if (BossHealthBar.boss == boss && instance != null) {
			//re-assign sprite if it has changed
			if (forceSpriteRefresh && instance.large){
				VanishedDungeon.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						//그사이 던전 화면을 떠났을 수 있다
						if (instance == null) return;
						instance.remove(instance.skull);
						instance.skull.destroy();
						instance.skull = boss.sprite();
						instance.add(instance.skull);
						instance.layout();
					}
				});
			}
			return;
		}
		show(boss);
	}

	private static void show(Mob boss){
		BossHealthBar.boss = boss;
		bleed(false);
		if (instance != null) {
			VanishedDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					//그사이 던전 화면을 떠났을 수 있다
					if (instance == null) return;
					instance.visible = instance.active = true;
					if (boss != null){
						if (instance.large){
							if (instance.skull != null){
								instance.remove(instance.skull);
								instance.skull.destroy();
							}
							instance.skull = boss.sprite();
							instance.add(instance.skull);
						}
						if (instance.buffs != null){
							instance.remove(instance.buffs);
							instance.buffs.destroy();
						}
						instance.buffs = new BuffIndicator(boss, instance.large);
						BuffIndicator.setBossInstance(instance.buffs);
						instance.add(instance.buffs);
						instance.layout();
					}
				}
			});
		}
	}
	
	//싸움을 새로 만난 것으로 치지 않고 보이는 보스만 바꾼다
	public static void show(Mob boss, boolean bleeding){
		if (BossHealthBar.boss != boss) show(boss);
		bleed(bleeding);
	}

	public static boolean isAssigned(){
		return boss != null && boss.isAlive() && Dungeon.level.mobs.contains(boss);
	}

	public static Mob boss(){
		return isAssigned() ? boss : null;
	}

	public static void bleed(boolean value){
		bleeding = value;
	}

	public static boolean isBleeding(){
		return isAssigned() && bleeding;
	}

}

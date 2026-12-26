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

package dev.catailog.vanisheddungeon.items.scrolls.exotic;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Charm;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndConfirmWaste;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;

public class ScrollOfSirensSong extends ExoticScroll {
	
	{
		icon = ItemSpriteSheet.Icons.SCROLL_SIREN;
	}

	protected static boolean identifiedByUse = false;
	
	@Override
	public void doRead() {
		if (!isKnown()) {
			identify();
			curItem = detach(curUser.belongings.backpack);
			identifiedByUse = true;
		} else {
			identifiedByUse = false;
		}
		if (echo) GameScene.selectCellWhenReady(targeter);
		else      GameScene.selectCell(targeter);
	}

	private CellSelector.Listener targeter = new CellSelector.Listener() {

		//취소를 알리는 일은 한 번 취소할 때 두 번, 칸을 고른 뒤에도 한 번 온다
		private boolean showingWindow = false;
		private boolean sung = false;

		@Override
		public void onSelect(Integer cell) {
			if (showingWindow) return;
			if (cell == null){
				//마법책과 메아리가 읽은 것은 이미 쓰인 것이다
				if (identifiedByUse || (anonymous && !sung)) {
					showingWindow = true;
					Game.runOnRenderThread( () -> GameScene.show( new WndConfirmWaste( ScrollOfSirensSong.this, ScrollOfSirensSong.class, () -> {
						showingWindow = false;
						if (!echo) curUser.spendAndNext( TIME_TO_READ );
						identifiedByUse = false;
					}, () -> {
						showingWindow = false;
						GameScene.selectCell( targeter );
					} ) ) );
				}
				return;
			}

			Mob target = null;
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment != Char.Alignment.ALLY && ch instanceof Mob){
				target = (Mob)ch;
			}

			if (target == null && !anonymous && !identifiedByUse){
				GLog.w(GLog.MONSTER | GLog.ITEM, Messages.get(ScrollOfSirensSong.class, "cancel"));
				return;

			} else {

				curUser.sprite.centerEmitter().start( Speck.factory( Speck.HEART ), 0.2f, 5 );
				Sample.INSTANCE.play( Assets.Sounds.CHARMS );
				Sample.INSTANCE.playDelayed( Assets.Sounds.LULLABY, 0.1f );

				for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
					if (Dungeon.level.heroFOV[mob.pos] && mob != target && mob.alignment != Char.Alignment.ALLY) {
						Charm charm = Buff.affect( mob, Charm.class, Charm.DURATION );
						charm.object = curUser.id();
						if (charm.attached()) mob.sprite.centerEmitter().start( Speck.factory( Speck.HEART ), 0.2f, 5 );
					}
				}

				if (target != null){
					if (!target.isImmune(Enthralled.class)){
						AllyBuff.affectAndLoot(target, curUser, Enthralled.class);

					} else {
						Buff.affect( target, Charm.class, Charm.DURATION ).object = curUser.id();

					}
					boolean won = target.buff( Enthralled.class ) != null || target.buff( Charm.class ) != null;
					if (won) target.sprite.centerEmitter().burst( Speck.factory( Speck.HEART ), 10 );
				} else {
					GLog.w(GLog.MONSTER | GLog.ITEM, Messages.get(ScrollOfSirensSong.class, "no_target"));
				}

				if (!identifiedByUse) {
					curItem.detach(curUser.belongings.backpack);
				}
				identifiedByUse = false;
				sung = true;

				readAnimation();

			}
		}

		@Override
		public String prompt() {
			return Messages.get(ScrollOfSirensSong.class, "prompt");
		}

	};

	public static class Enthralled extends AllyBuff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public void fx(boolean on) {
			if (on) target.sprite.add(CharSprite.State.HEARTS);
			else    target.sprite.remove(CharSprite.State.HEARTS);
		}

		@Override
		public int icon() {
			return BuffIndicator.HEART;
		}
	}
	
}

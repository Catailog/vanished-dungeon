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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.HealthBar;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

public class WndInfoMob extends WndTitledMessage {
	
	public WndInfoMob( Mob mob ) {
		this( mob, mob.sprite().standing(), null );
	}

	public WndInfoMob( Mob mob, Image icon, CellNotes notes ) {

		super( new MobTitle( mob, icon ), mob.info(), notes, true );
		
	}
	
	public static class MobTitle extends Component {

		private static final int GAP	= 2;
		
		private Image image;
		private RenderedTextBlock name;
		private HealthBar health;
		private BuffIndicator buffs;
		
		public MobTitle( Mob mob, Image icon ) {
			this( icon, mob.name(), mob.showsHealthBar() ? new HealthBar() : null,
					new BuffIndicator( mob, false ), !Char.hasProp(mob, Char.Property.OBJECT) );
			if (health != null) health.level(mob);
		}

		//칸에 쓰러진 것(시체, 흩어진 빈 갑옷)은 다 줄어든 체력바와 남은 턴 버프 하나를 몬스터처럼 보인다
		public MobTitle( Image icon, String name, Buff turns ) {
			this( icon, name, new HealthBar(), new BuffIndicator( turns ), true );
			health.level(0f);
		}

		private MobTitle( Image icon, String name, HealthBar health, BuffIndicator buffs, boolean showBuffs ) {

			this.name = PixelScene.renderTextBlock( Messages.titleCase( name ), 9 );
			this.name.hardlight( TITLE_COLOR );
			add( this.name );

			image = icon;
			add( image );

			this.health = health;
			if (health != null) add( health );

			this.buffs = buffs;
			if (showBuffs) add( buffs );
		}
		
		@Override
		protected void layout() {
			
			float[] columns = CharSprite.drawnColumns( image );
			float imageWidth = columns[1];
			image.x = -columns[0];
			float[] rows = CharSprite.drawnRows( image );
			float imageHeight = rows[1];
			float w = width - imageWidth - GAP;
			//한 줄에 들어가는 이름은 줄바꿈용으로 다시 나누지 않는다. 나누면 띄어쓰기 폭이 달라진다
			if (w > 0 && (name.width() > w || name.nLines > 1)) name.maxWidth((int) w);

			float healthHeight = health != null ? health.height() : 0;
			float imageTop = Math.max( 0, name.height() + healthHeight - imageHeight );
			image.y = imageTop - rows[0];

			name.setPos(x + imageWidth + GAP,
					imageHeight > name.height() ? y +(imageHeight - name.height()) / 2 : y);

			if (health != null) {
				health.setRect(imageWidth + GAP, name.bottom() + GAP, w, health.height());
			}
			float titleBottom = health != null ? health.bottom() : name.bottom();

			buffs.maxBuffs = 50; //infinite, effectively
			//버프는 늘 체력 막대 바로 밑에 둔다. 작은 아이콘은 칸 안에서 2픽셀 아래에 그려지므로 그만큼 올려
			//막대와 1픽셀만 띄운다. 그림 옆에 다 들어가지 않으면 큰 몬스터 그림과 겹치지 않게 그림 밑으로 내린다
			buffs.setRect(imageWidth + GAP, titleBottom - 1, w, 8);
			if (!buffs.allBuffsVisible()){
				buffs.setRect(0, Math.max(titleBottom, imageTop + imageHeight) - 1, width, 8);
			}
			height = Math.max(imageTop + imageHeight, !buffs.hasIcons() ? titleBottom : buffs.top() + 2 + BuffIndicator.SIZE_SMALL);
		}
	}
}

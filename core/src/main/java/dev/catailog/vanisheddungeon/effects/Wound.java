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

package dev.catailog.vanisheddungeon.effects;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;

public class Wound extends Image {

	private static final float TIME_TO_FADE = 1f;
	
	private float time;
	
	public Wound() {
		super();
	}
	
	public void reset( int p ) {
		dress();

		x = (p % Dungeon.level.width()) * DungeonTilemap.SIZE + (DungeonTilemap.SIZE - width) / 2;
		y = (p / Dungeon.level.width()) * DungeonTilemap.SIZE + (DungeonTilemap.SIZE - height) / 2;
		
		time = TIME_TO_FADE;
	}

	private boolean moving;
	//아직 걸어오는 중인 유닛. 다 온 뒤에 그 자리에서 벤다
	private CharSprite coming;

	private void dress() {
		revive();
		coming = null;
		visible = true;
		moving = MarkStrip.moving();
		if (moving) {
			MarkStrip.WOUND.start( this );
			return;
		}
		copy( Effects.get( Effects.Type.WOUND ) );
		hardlight( 1f, 0f, 0f );
		origin.set( width / 2, height / 2 );
	}

	public void reset(Visual v) {
		dress();

		point(v.center(this));

		time = TIME_TO_FADE;
		if (v instanceof CharSprite && ((CharSprite) v).isMoving) {
			coming = (CharSprite) v;
			visible = false;
		}
	}
	
	@Override
	public void update() {
		if (coming != null) {
			if (coming.isMoving && coming.parent != null) return;
			point( coming.center( this ) );
			coming = null;
			visible = true;
		}
		super.update();
		
		if (moving) {
			time -= Game.elapsed;
			if (!MarkStrip.WOUND.show( this, TIME_TO_FADE - time )) kill();
			return;
		}
		if ((time -= Game.elapsed) <= 0) {
			kill();
		} else {
			float p = time / TIME_TO_FADE;
			alpha((float) Math.sqrt(p));
			scale.x = 1 + p;
		}
	}
	
	public static void hit( Char ch ) {
		hit( ch, 0 );
	}
	
	public static void hit( Char ch, float angle ) {
		if (ch.sprite.parent != null) {
			Replay.on( ch, c -> hit( c, angle ) );
			Wound w = (Wound) ch.sprite.parent.recycle(Wound.class);
			ch.sprite.parent.bringToFront(w);
			w.reset(ch.sprite);
			w.angle = angle;
		}
	}
	
	public static void hit( int pos ) {
		hit( pos, 0 );
	}
	
	public static void hit( int pos, float angle ) {
		Replay.effect( () -> hit( pos, angle ) );
		Group parent = Dungeon.hero.sprite.parent;
		Wound w = (Wound)parent.recycle( Wound.class );
		parent.bringToFront( w );
		w.reset( pos );
		w.angle = angle;
	}
}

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

import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.sprites.MissileSprite;
import com.watabou.noosa.Game;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.PseudoPixel;
import com.watabou.utils.PointF;

//영웅과 꽂힌 작살을 잇는 밧줄. 끝에 꽂힌 작살 그림도 함께 옮긴다
public class HarpoonRope extends PseudoPixel {

	private static final int COLOR = 0xFF8A6A42;

	//날아가는 작살이나 아이템을 따라 늘고 주는 밧줄. 날아가는 그림과 같은 시간 동안만 있다
	private static class Flight extends PseudoPixel {

		private final CharSprite hero;
		private final PointF from, to;
		private final float time;
		private float passed = 0f;

		private Flight( CharSprite hero, PointF from, PointF to, float time ) {
			super( 0, 0, COLOR );
			this.hero = hero;
			this.from = from;
			this.to = to;
			this.time = time;
			origin.set( 0, 0.5f );
			span( this, hero.center(), from );
			visible = hero.visible;
		}

		@Override
		public void update() {
			super.update();
			passed += Game.elapsed;
			if (passed >= time) {
				killAndErase();
				return;
			}
			span( this, hero.center(), PointF.inter( from, to, passed / time ) );
			visible = hero.visible;
		}
	}

	public static void fly( Char hero, PointF from, PointF to, Item item ) {
		PointF start = from.clone(), end = to.clone();
		float time = PointF.distance( start, end ) / MissileSprite.speedOf( item );
		if (time <= 0f) return;
		hero.sprite.parent.add( new Flight( hero.sprite, start, end, time ) );
		Replay.effect( () -> {
			CharSprite again = ReplayStage.sprite( hero );
			if (again != null && again.parent != null) again.parent.add( new Flight( again, start, end, time ) );
		} );
	}

	private static void span( PseudoPixel line, PointF from, PointF to ) {
		float dx = to.x - from.x, dy = to.y - from.y;
		line.point( from );
		line.angle = (float) Math.toDegrees( Math.atan2( dy, dx ) );
		line.scale.set( (float) Math.sqrt( dx * dx + dy * dy ), 1f );
	}

	private final CharSprite hero;
	private final CharSprite stuck;
	private final PointF spot;
	private final ItemSprite harpoon;

	private HarpoonRope( CharSprite hero, CharSprite stuck, int cell ) {
		super( 0, 0, COLOR );
		this.hero = hero;
		this.stuck = stuck;
		spot = DungeonTilemap.raisedTileCenterToWorld( cell );
		origin.set( 0, 0.5f );
		harpoon = new ItemSprite( ItemSpriteSheet.BARBED_HARPOON );
		harpoon.originToCenter();
		stretch();
	}

	public static HarpoonRope show( Char hero, Char stuck, int cell ) {
		HarpoonRope rope = new HarpoonRope( hero.sprite, stuck == null ? null : stuck.sprite, cell );
		hero.sprite.parent.add( rope );
		hero.sprite.parent.add( rope.harpoon );
		Replay.mark( rope, () -> {
			CharSprite again = ReplayStage.sprite( hero );
			CharSprite in = stuck == null ? null : ReplayStage.sprite( stuck );
			return again == null || (stuck != null && in == null) ? null : new HarpoonRope( again, in, cell );
		} );
		return rope;
	}

	private void stretch() {
		PointF from = hero.center();
		PointF to = stuck == null ? spot : stuck.center();
		float dx = to.x - from.x, dy = to.y - from.y;
		span( this, from, to );
		visible = hero.visible && (stuck == null || stuck.visible);

		harpoon.flipHorizontal = false;
		harpoon.angle = 135 - (float) Math.toDegrees( Math.atan2( dx, dy ) );
		harpoon.point( new PointF( to.x - harpoon.width() / 2f, to.y - harpoon.height() / 2f ) );
		harpoon.visible = visible;
	}

	@Override
	public void update() {
		super.update();
		stretch();
	}

	//재생 화면에는 밧줄만 올라가므로 작살도 여기서 그린다
	@Override
	public void draw() {
		super.draw();
		if (harpoon.parent != null) return;
		harpoon.camera = camera();
		harpoon.draw();
	}

	@Override
	public void kill() {
		Replay.unmark( this );
		harpoon.killAndErase();
		super.kill();
		if (parent != null) parent.erase( this );
	}
}
